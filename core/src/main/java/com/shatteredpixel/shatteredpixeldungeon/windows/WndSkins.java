/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.watabou.noosa.Image;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class WndSkins extends Window {

    private final int WIDTH = 80;
    private final int HEIGHT = 80;
    private static final int TTL_HEIGHT = 15;
    private static final int GAP = 5;

    private boolean editable;
    private HeroClass heroClass;

    public static int value=0;
    public RenderedTextBlock SkinText;
    public RenderedTextBlock title;
    ScrollPane pane;
    protected static final int BUTTON_WIDTH	= 20;
    private ArrayList<StyledButton> SkinBtns = new ArrayList<>();

    public WndSkins(HeroClass heroClass) {

        super();

        this.editable = editable;
        resize(WIDTH, HEIGHT);

        title = PixelScene.renderTextBlock(Messages.get(this, "title"), 10);

        title.hardlight(TITLE_COLOR);
        title.setPos(
                (WIDTH - title.width()) / 2,
                (TTL_HEIGHT - title.height()) / 2
        );
        PixelScene.align(title);
        add(title);
        if(heroClass==null){
            heroClass=HeroClass.WARRIOR;
        }
        this.heroClass = heroClass;
        GamesInProgress.skin = validSkin(heroClass, GamesInProgress.skin);
        float pos = title.bottom()+GAP;
        if(GamesInProgress.skin==0){
            SkinText = PixelScene.renderTextBlock(Messages.get(this, "cur0"), 6);
        }else{
            SkinText = PixelScene.renderTextBlock(Messages.get(this, "cur", skinName(heroClass, GamesInProgress.skin)), 6);

        }

        SkinText.text();
        updateText();

        pane = new ScrollPane(new Component()){
            public void onClick(float x, float y) { WndSkins.this.onClick(x, y);}
        };
        add(pane);
        pane.setRect(0, pos,WIDTH,60);
        Component content = pane.content();
        float x = 0;
        pos=0;
        for (int sk=0 ; sk<heroClass.getSkinNums();sk++) {
            SkinBtn button = new SkinBtn(heroClass,sk){
                @Override
                protected void onClick() {
                    super.onClick();
                    updateText();
                }
            };
            content.add(button);
            //button.setPos(x,pos);
            button.setRect(x, pos, SkinBtn.WIDTH, SkinBtn.HEIGHT);
            x += BUTTON_WIDTH;
            if(x>= WIDTH){
                x=0;
                pos+=BUTTON_WIDTH;
            }

            SkinBtns.add(button);
            //pos = button.right() + GAP;
        }
        content.setRect(0,0,WIDTH, pos+BUTTON_WIDTH);
        pane.setRect(0, title.bottom()+GAP,WIDTH,60);
        pane.scrollTo(0, 0);
        pane.update();

        add(SkinText);
        layout();
    }
    public ScrollPane agentMinCliScrollPane() { return pane; }

    public boolean agentMinCliOwns(HeroClass owner) {
        if (!exists || parent == null || !isVisible() || !isActive() || heroClass != owner
                || parent != ShatteredPixelDungeon.scene()) return false;
        for (int i = parent.members.size() - 1; i >= 0; i--) {
            com.watabou.noosa.Gizmo child = parent.members.get(i);
            if (child instanceof Window && child.exists && child.isVisible()) return child == this;
        }
        return false;
    }

    public boolean agentMinCliOptionCurrent(com.shatteredpixel.shatteredpixeldungeon.ui.Button button) {
        return agentMinCliOwns(GamesInProgress.selectedClass) && SkinBtns.contains(button)
                && button.parent == pane.content() && button.exists && button.isVisible()
                && button.isActive() && isSkinUnlocked(heroClass, ((SkinBtn) button).sk);
    }

    public String agentMinCliSelectedControlId() {
        return "hero.skin." + heroClass.name().toLowerCase(Locale.ROOT) + "." + GamesInProgress.skin;
    }

    private void updateText() {
        if(GamesInProgress.skin==0){
            SkinText.text(Messages.get(this, "cur0"));
        }else{
            SkinText.text(Messages.get(this, "cur", skinName(heroClass, GamesInProgress.skin)));
        }
        PixelScene.align(SkinText);

        layout();
    }
    private void layout() {
        SkinText.setPos(GAP, HEIGHT-GAP-SkinText.height());
    }

    @Override
    public void onBackPressed() {
        SPDSettings.Skin(heroClass, GamesInProgress.skin);
        super.onBackPressed();
    }
    @Override
    public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        // refresh the scrollbar pane
        pane.setPos(pane.left(), pane.top());
    }
    protected void onClick(float x, float y) {/* do nothing */}

    private static class SkinBtn extends StyledButton {

        private int sk;
        private HeroClass heroClass;

        private static final int WIDTH = 20;
        private static final int HEIGHT = 20;
        ScrollPane pane;

        SkinBtn(HeroClass heroClass,int sk) {
            super(Chrome.Type.GREY_BUTTON_TR, "");
            this.heroClass = heroClass;
            this.sk = sk;
            agentMinControlId("hero.skin." + heroClass.name().toLowerCase(Locale.ROOT) + "." + sk);
            icon(new Image(heroClass.spritesheet(sk), 0, 90, 12, 15));
        }
        @Override
        public String agentMinControlText() { return skinName(heroClass, sk); }
        @Override
        protected void onClick() {

            if(!isSkinUnlocked(heroClass, sk)){
                showUnlockMessage(heroClass, sk);
                return;
            }else{
                GamesInProgress.skin = sk;
                SPDSettings.Skin(heroClass, GamesInProgress.skin);
                SPDSettings.Skin(GamesInProgress.skin);
            }
            super.onClick();
        }


        @Override
        public void update() {
            super.update();
            if (sk != GamesInProgress.skin){
                icon.brightness(0.3f);
            } else {
                icon.brightness(1f);
            }
        }
    }

    public static int validSkin(HeroClass heroClass, int skin) {
        if (heroClass == null || skin < 0 || skin >= heroClass.getSkinNums() || !isSkinUnlocked(heroClass, skin)) {
            return 0;
        }
        return skin;
    }

    public static int savedSkin(HeroClass heroClass) {
        return validSkin(heroClass, SPDSettings.Skin(heroClass));
    }

    public static String skinNameKey(HeroClass heroClass, int skin) {
        return "skin_" + heroClass.name().toLowerCase(Locale.ENGLISH) + "_" + skin;
    }

    public static String fallbackSkinName(int skin) {
        return "皮肤" + skin;
    }

    public static String skinName(HeroClass heroClass, int skin) {
        if (heroClass != null && skin > 0 && Messages.canget(WndSkins.class, skinNameKey(heroClass, skin))) {
            return Messages.get(WndSkins.class, skinNameKey(heroClass, skin));
        }
        if (Messages.canget(WndSkins.class, "skin_default")) {
            return Messages.get(WndSkins.class, "skin_default", skin);
        }
        return fallbackSkinName(skin);
    }

    public static boolean isSkinUnlocked(HeroClass heroClass, int skin) {
        if (heroClass == null || skin < 0 || skin >= heroClass.getSkinNums()) {
            return false;
        }
        Badges.Badge required = skinRequiredBadge(heroClass, skin);
        return required == null || Badges.isUnlocked(required);
    }

    private static Badges.Badge skinRequiredBadge(HeroClass heroClass, int skin) {
        if (heroClass == HeroClass.SLIMEGIRL && skin == 4) return Badges.Badge.HEROBOSS_COUNTER_1;
        if (heroClass == HeroClass.NINJA && skin == 2) return Badges.Badge.HEROBOSS_COUNTER_2;
        if (heroClass == HeroClass.DM400 && skin == 2) return Badges.Badge.HEROBOSS_COUNTER_3;
        if (heroClass == HeroClass.FREEMAN && skin == 2) return Badges.Badge.BETTER_TALENT;
        return null;
    }

    public static String skinLockedReason(HeroClass heroClass, int skin) {
        if (isSkinUnlocked(heroClass, skin)) return "";
        Badges.Badge required = skinRequiredBadge(heroClass, skin);
        return required == null ? "INVALID_SKIN" : required.name() + "_REQUIRED";
    }

    public static String skinUnlockMessage(HeroClass heroClass, int skin) {
        if (isSkinUnlocked(heroClass, skin)) return "";
        Badges.Badge required = skinRequiredBadge(heroClass, skin);
        if (required == null) return "";
        String key;
        switch (required) {
            case HEROBOSS_COUNTER_1: key = "unlock1"; break;
            case HEROBOSS_COUNTER_2: key = "unlock2"; break;
            case HEROBOSS_COUNTER_3: key = "unlock3"; break;
            case BETTER_TALENT: key = "unlock4"; break;
            default: throw new IllegalStateException("Missing skin unlock message: " + required);
        }
        return Messages.get(WndSkins.class, key);
    }

    private static void showUnlockMessage(HeroClass heroClass, int skin) {
        String message = skinUnlockMessage(heroClass, skin);
        if (!message.isEmpty()) {
            ShatteredPixelDungeon.scene().addToFront(new WndMessage(message));
        }
    }
}
