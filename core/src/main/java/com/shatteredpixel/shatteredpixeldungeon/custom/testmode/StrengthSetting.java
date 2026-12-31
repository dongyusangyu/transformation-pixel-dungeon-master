package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class StrengthSetting extends TestItem {

    {
        image = ItemSpriteSheet.SEED_STARFLOWER;
    }

    private static final String AC_SET = "set";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_SET);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_SET)) {
            GameScene.show(new SettingsWindow());
        }
    }

    public static class SettingsWindow extends Window {
        private OptionSlider str;
        private OptionSlider level;

        private RenderedTextBlock text;
        private RedButton confirm;
        private RedButton cancel;

        public SettingsWindow() {
            super();
            str = new OptionSlider(Messages.get(StrengthSetting.class, "strength"),"1","30",1,30) {
                @Override
                protected void onChange() {
                    text.text(Messages.get(StrengthSetting.class, "summary", str.getSelectedValue(), level.getSelectedValue()));
                }
            };
            str.setSelectedValue(Dungeon.hero.STR);
            str.setRect(0,0,120,24);
            add(str);

            level = new OptionSlider(Messages.get(StrengthSetting.class, "level"),"1","30",1,30) {
                @Override
                protected void onChange() {
                    text.text(Messages.get(StrengthSetting.class, "summary", str.getSelectedValue(), level.getSelectedValue()));
                }
            };
            level.setSelectedValue(Dungeon.hero.lvl);
            level.setRect(0,str.bottom() + 5,120,24);
            add(level);

            text = PixelScene.renderTextBlock(Messages.get(StrengthSetting.class, "summary", Dungeon.hero.STR, Dungeon.hero.lvl),6);
            text.setPos((120 - text.width()) / 2,level.bottom() + 5);
            add(text);

            confirm = new RedButton(Messages.get(StrengthSetting.class, "ac_set")) {
                @Override
                public void onClick() {
                    super.onClick();
                    Dungeon.hero.STR = str.getSelectedValue();
                    //Dungeon.hero.lvl = level.getSelectedValue();
                    Dungeon.hero.upLevel(level.getSelectedValue()-Dungeon.hero.lvl);
                    GLog.i(Messages.get(StrengthSetting.class, "done"));
                    hide();
                }
            };
            confirm.setRect(2,text.bottom() + 5,53,15);
            add(confirm);

            cancel = new RedButton(Messages.get(StrengthSetting.class, "cancel")) {
                @Override
                public void onClick() {
                    super.onClick();
                    hide();
                }
            };
            cancel.setRect(confirm.right() + 10,confirm.top(),53,15);
            add(cancel);

            resize(120, (int) (confirm.bottom()));

        }

    }
}
