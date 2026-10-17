package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerChaosController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** A persistent readout of the magic energy stored by the current chaos cycle. */
public class ChaosMagicEnergy extends Buff {

    public static final float DISPLAY_THRESHOLD = 25f;
    private static final String ENERGY = "energy";

    private float energy;

    {
        type = buffType.POSITIVE;
        revivePersists = true;
    }

    public float energy() {
        return energy;
    }

    public ChaosMagicEnergy setEnergy(float energy) {
        this.energy = Math.max(0, energy);
        BuffIndicator.refreshHero();
        return this;
    }

    public static boolean isChaosFloor() {
        return Dungeon.level instanceof TowerLevel
                && !(Dungeon.level instanceof TowerBossLevel)
                && Dungeon.level.feeling == Level.Feeling.CHAOS;
    }

    /** Synchronizes the display with the floor controller and removes it elsewhere. */
    public static void syncForCurrentFloor() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;

        if (!isChaosFloor()) {
            Buff.detach(hero, ChaosMagicEnergy.class);
            return;
        }

        TowerChaosController controller = ((TowerLevel) Dungeon.level).chaosController();
        if (controller == null) {
            Buff.detach(hero, ChaosMagicEnergy.class);
            return;
        }
        Buff.affect(hero, ChaosMagicEnergy.class).setEnergy(controller.energy());
    }

    @Override public boolean act() {
        if (!isChaosFloor()) {
            detach();
            return true;
        }

        TowerChaosController controller = ((TowerLevel) Dungeon.level).chaosController();
        if (controller == null) {
            detach();
            return true;
        }
        setEnergy(controller.energy());
        spend(TICK);
        return true;
    }

    @Override public int icon() {
        return BuffIndicator.WAND;
    }

    @Override public void tintIcon(Image icon) {
        icon.hardlight(0.706f, 0.498f, 0.996f);
    }

    @Override public float iconFadePercent() {
        return Math.max(0f, 1f - Math.min(1f, energy / DISPLAY_THRESHOLD));
    }

    @Override public String iconTextDisplay() {
        return Messages.decimalFormat("#.##", energy);
    }

    @Override public boolean showIconFadeWithText() {
        return true;
    }

    @Override public String desc() {
        return Messages.get(this, "desc", iconTextDisplay());
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ENERGY, energy);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        energy = Math.max(0, bundle.getFloat(ENERGY));
    }
}
