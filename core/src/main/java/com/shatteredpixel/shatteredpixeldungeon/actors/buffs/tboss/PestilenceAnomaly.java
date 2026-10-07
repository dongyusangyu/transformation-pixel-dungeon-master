package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.IncubatingMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.OutbreakMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.PaleMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PestilenceKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/** One anomaly roll per world tick, even when several plague gases overlap. */
public class PestilenceAnomaly extends Buff {
    private static final String OWNER_ID = "owner_id";
    private static final String LAST_ALLY_MIASMA_ABSOLUTE_TICK = "last_ally_miasma_absolute_tick";
    private static final String LAST_ALLY_MIASMA_TICK = "last_ally_miasma_tick";
    private static final String LAST_ALLY_INFECTION_TIME = "last_ally_infection_time";
    private int ownerId = -1;
    private float lastAllyMiasmaAbsoluteTick;

    {
        type = buffType.NEUTRAL;
        announced = false;
    }

    public static void acquire(Hero hero, int ownerId) {
        acquire((Char) hero, ownerId);
    }

    public static void acquire(Char character, int ownerId) {
        if (!isPlayerSideTarget(character) || !character.isAlive() || !TowerBoss.towerRulesActive()
                || !Infection.infectionTargetAllowed(character.getClass())) return;
        for (PestilenceAnomaly anomaly : character.buffs(PestilenceAnomaly.class)) {
            if (anomaly.ownerId == ownerId) return;
        }
        PestilenceAnomaly anomaly = new PestilenceAnomaly();
        anomaly.ownerId = ownerId;
        anomaly.lastAllyMiasmaAbsoluteTick = Actor.absoluteTime() - Actor.TICK;
        anomaly.attachTo(character);
    }

    public static void release(Hero hero, int ownerId) {
        release((Char) hero, ownerId);
    }

    public static void release(Char character, int ownerId) {
        if (character == null) return;
        for (PestilenceAnomaly anomaly : character.buffs(PestilenceAnomaly.class)) {
            if (anomaly.ownerId == ownerId) anomaly.detach();
        }
    }

    public static void acquirePlayerSide(int ownerId) {
        if (!TowerBoss.towerRulesActive()) return;
        if (Dungeon.hero != null) acquire(Dungeon.hero, ownerId);
        for (Char character : new ArrayList<>(Actor.chars())) {
            if (character != Dungeon.hero) acquire(character, ownerId);
        }
    }

    public static boolean isPlayerSideTarget(Char character) {
        return TowerBoss.isPlayerSideTarget(character);
    }

    public static boolean inMiasma(int cell) {
        return cell >= 0 && Dungeon.level != null && cell < Dungeon.level.length()
                && (Blob.volumeAt(cell, IncubatingMiasma.class) > 0
                || Blob.volumeAt(cell, OutbreakMiasma.class) > 0
                || Blob.volumeAt(cell, PaleMiasma.class) > 0);
    }

    static Class<? extends Buff> effectForRoll(int roll) {
        switch (roll) {
            case 0: return Burning.class;
            case 1: return Chill.class;
            case 2: return Drowsy.class;
            default: return PlagueFrailty.class;
        }
    }

    static boolean allyMiasmaTickReady(float now, float lastTick) {
        return now >= lastTick + Actor.TICK;
    }

    @Override
    public boolean act() {
        Char owner = Actor.findCharById(ownerId);
        if (!TowerBoss.towerRulesActive() || !(owner instanceof PestilenceKnight)
                || !owner.isAlive() || !isPlayerSideTarget(target)
                || !Infection.infectionTargetAllowed(target.getClass())
                || target != Dungeon.hero && !Actor.chars().contains(target)
                || Dungeon.level == null || !Dungeon.level.mobs.contains(owner)) {
            detach();
            return true;
        }
        boolean exposed = inMiasma(target.pos);
        boolean allyTickReady = target == Dungeon.hero
                || allyMiasmaTickReady(Actor.absoluteTime(), lastAllyMiasmaAbsoluteTick);
        if (target != Dungeon.hero && exposed && allyTickReady) {
            Infection.addStacks(target, 1);
            lastAllyMiasmaAbsoluteTick = Actor.absoluteTime();
        }
        if (exposed && allyTickReady && Random.Int(3) == 0) {
            Class<? extends Buff> effect = effectForRoll(Random.Int(4));
            if (effect == Burning.class) {
                Burning burning = Buff.affect(target, Burning.class);
                if (burning != null) burning.reignite(target);
            } else if (effect == Chill.class) {
                Buff.prolong(target, Chill.class, 5f);
            } else if (effect == Drowsy.class) {
                Buff.prolong(target, Drowsy.class, Drowsy.DURATION);
            } else {
                Buff.prolong(target, PlagueFrailty.class, 10f);
            }
        }
        spend(TICK);
        return true;
    }

    @Override public int icon() { return BuffIndicator.NONE; }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(OWNER_ID, ownerId);
        bundle.put(LAST_ALLY_MIASMA_ABSOLUTE_TICK, lastAllyMiasmaAbsoluteTick);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt(OWNER_ID);
        if (bundle.contains(LAST_ALLY_MIASMA_ABSOLUTE_TICK)) {
            lastAllyMiasmaAbsoluteTick = bundle.getFloat(LAST_ALLY_MIASMA_ABSOLUTE_TICK);
        } else if (bundle.contains(LAST_ALLY_MIASMA_TICK) || bundle.contains(LAST_ALLY_INFECTION_TIME)) {
            float legacyTick = bundle.getFloat(bundle.contains(LAST_ALLY_MIASMA_TICK)
                    ? LAST_ALLY_MIASMA_TICK : LAST_ALLY_INFECTION_TIME);
            // A legacy local timestamp may predate save-time rebasing; never keep it in the future.
            float elapsed = Math.max(0, Math.min(TICK, Actor.now() - legacyTick));
            lastAllyMiasmaAbsoluteTick = Actor.absoluteTime() - elapsed;
        } else {
            lastAllyMiasmaAbsoluteTick = Actor.absoluteTime() - Actor.TICK;
        }
    }
}
