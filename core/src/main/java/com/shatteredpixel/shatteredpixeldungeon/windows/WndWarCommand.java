package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController.DeploymentFailure;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.Phase;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.Locale;

/** Commands install orders; the ally acts on its own native turn. */
public class WndWarCommand extends WndOptions {
    private final WarBattleController battle;
    private final PrimordialHero unit;
    private final Phase phase;
    private final int wave;
    private final boolean hasEquipment;
    public WndWarCommand(WarBattleController battle, PrimordialHero unit) {
        super(unit.heroClass().title(),text("current",text(unit.orderKind().name().toLowerCase(Locale.ROOT))),
                options(battle,unit));
        this.battle=battle; this.unit=unit; phase=battle.phase(); wave=battle.waveIndex();
        int count = agentMinOptionCount();
        hasEquipment = count == 4;
        optionControlId(0, "selection.war.order");
        optionControlId(1, "selection.war.inspect");
        if (hasEquipment) optionControlId(2, "selection.war.equipment");
        if (count > 2) optionControlId(count - 1, "selection.war.start_wave");
    }
    private static String[] options(WarBattleController battle,PrimordialHero unit) {
        if (!battle.loans().canPrepare(unit.id())) return new String[]{text("order"),text("inspect")};
        return battle.loans().canConfigure(unit.id())
                ? new String[]{text("order"),text("inspect"),text("equipment"),text("start_wave")}
                : new String[]{text("order"),text("inspect"),text("start_wave")};
    }
    private boolean current() {
        return WarCommander.source(Dungeon.hero)==battle && battle.controls(unit)
                && battle.phase()==phase && battle.waveIndex()==wave;
    }
    private static String text(String key,Object... args) { return Messages.get(WndWarCommand.class,key,args); }
    public static void warnDeploymentBlocked(DeploymentFailure failure) {
        String key;
        switch (failure) {
            case SIGHT: key = "wave_blocked_sight"; break;
            case EYE_PAD: key = "wave_blocked_eye_pad"; break;
            case ROUTE: key = "wave_blocked_route"; break;
            case TEMPORARY: key = "wave_blocked_temporary"; break;
            default: key = "wave_blocked"; break;
        }
        GLog.w(text(key));
    }
    @Override protected boolean optionCurrent(int index) {
        if (!current() || index < 0 || index >= agentMinOptionCount()) return false;
        return index < 2 || battle.loans().canPrepare(unit.id())
                && (battle.loans().canConfigure(unit.id()) == hasEquipment);
    }

    @Override protected void onSelect(int index) {
        if (!optionCurrent(index)) return;
        if (index == 0) GameScene.selectCell(new CellSelector.Listener() {
            @Override public void onSelect(Integer cell) {
                if (cell != null && current()) unit.orderToCell(cell);
            }
            @Override public String prompt() {return text("prompt");}
        });
        else if (index == 1) GameScene.show(new WndInfoMob(unit));
        else if (battle.loans().canPrepare(unit.id())) {
            if (index == 2 && hasEquipment) GameScene.show(new WndWarEquipment(battle,unit));
            else if (index == (hasEquipment ? 3 : 2) && !battle.startWave())
                warnDeploymentBlocked(battle.deploymentFailure());
        }
    }
}
