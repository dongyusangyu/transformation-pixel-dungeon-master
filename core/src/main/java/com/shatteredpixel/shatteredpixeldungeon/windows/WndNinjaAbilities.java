package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.LinkedHashMap;
import java.util.Locale;

public class WndNinjaAbilities extends Window implements AgentMinQuestOptions {

    private static final int WIDTH_P = 120;
    private static final int WIDTH_L = 180;

    private static final int MARGIN  = 2;
    private final Ninja_Energy energyBuff;
    private final LinkedHashMap<Button, Ninja_Energy.NinjaAbility> moves = new LinkedHashMap<>();

    public WndNinjaAbilities( Ninja_Energy energyBuff ){
        super();
        this.energyBuff = energyBuff;

        int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

        float pos = MARGIN;
        RenderedTextBlock title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(this, "title")), 9);
        title.hardlight(TITLE_COLOR);
        title.setPos((width-title.width())/2, pos);
        title.maxWidth(width - MARGIN * 2);
        add(title);

        pos = title.bottom() + 3*MARGIN;

        for (Ninja_Energy.NinjaAbility abil : Ninja_Energy.NinjaAbility.abilities) {
            String text = "_" + Messages.titleCase(abil.name(energyBuff)) + " " + Messages.get(this, "energycost", abil.energyCost(energyBuff)) + ":_ " + abil.desc(energyBuff);
            RedButton moveBtn = new RedButton(text, 6){
                @Override
                protected void onClick() {
                    super.onClick();
                    hide();
                    if (abil.targetingPrompt() != null) {
                        abilityBeingUsed = abil;
                        GameScene.selectCell(listener);
                    } else {
                        abil.doAbility(Dungeon.hero, null);
                    }
                }
            };
            moveBtn.leftJustify = true;
            moveBtn.multiline = true;
            moveBtn.setSize(width, moveBtn.reqHeight());
            moveBtn.setRect(0, pos, width, moveBtn.reqHeight());
            moveBtn.enable(abil.usable(energyBuff));
            moveBtn.agentMinControlId("selection.ninja." + abil.getClass().getSimpleName().toLowerCase(Locale.ROOT));
            moves.put(moveBtn, abil);
            add(moveBtn);
            pos = moveBtn.bottom() + MARGIN;
        }
        resize(width, (int)pos);

    }

    @Override
    public Button[] agentMinCliOptionButtons() {
        return moves.keySet().toArray(new Button[0]);
    }

    @Override
    public boolean agentMinCliQuestOptionCurrent(Button button) {
        Ninja_Energy.NinjaAbility move = moves.get(button);
        return move != null && Dungeon.hero != null && Dungeon.hero.buff(Ninja_Energy.class) == energyBuff
                && energyBuff.usable() && move.usable(energyBuff);
    }

    Ninja_Energy.NinjaAbility abilityBeingUsed;

    private CellSelector.Listener listener = new CellSelector.Listener() {

        @Override
        public void onSelect(Integer cell) {
            abilityBeingUsed.doAbility(Dungeon.hero, cell);
        }

        @Override
        public String prompt() {
            return abilityBeingUsed.targetingPrompt();
        }
    };

}
