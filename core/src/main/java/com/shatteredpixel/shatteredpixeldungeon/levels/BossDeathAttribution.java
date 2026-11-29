package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.MeditationKarma;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatShoper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HuntressBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RogueBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WarriorBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GreatImp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BSOmega;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.GnollChieftain;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.MeditationBoss;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossDeathAttribution;

/** Attributes skill, summon and damage-over-time deaths to the ongoing boss encounter. */
public final class BossDeathAttribution {
    private BossDeathAttribution() {
    }

    /** Use a specific fatal effect when the encounter should not claim unrelated deaths. */
    public static Class<?> deathMessageCause(Object cause) {
        if (cause == MeditationKarma.class) return MeditationKarma.class;
        if (cause instanceof MeditationBoss || cause == MeditationBoss.class) return MeditationBoss.class;
        return activeBossCause();
    }

    public static Class<? extends Mob> activeBossCause() {
        Class<? extends Mob> towerBoss = TowerBossDeathAttribution.rankingCause(
                TowerBossDeathAttribution.activeBossId());
        if (towerBoss != null) return towerBoss;

        Level level = Dungeon.level;
        if (level == null || !level.locked || level.mobs == null) return null;

        BlacksmithEncounter blacksmith = BlacksmithEncounter.current();
        if (blacksmith != null && blacksmith.active()) {
            return blacksmith.phase() == BlacksmithEncounter.PHASE_ONE
                    ? GnollChieftain.class : BSOmega.class;
        }

        for (Mob mob : level.mobs.toArray(new Mob[0])) {
            if (!mob.isAlive()) continue;
            // The demon encounter starts with the imp's disciples, before its transformation.
            if (level instanceof HallsBossLevel && mob instanceof GreatImp) {
                return GreatDemon.class;
            }
            if (mob.alignment != Char.Alignment.ENEMY) continue;
            if (mob instanceof WarriorBoss) return WarriorBoss.class;
            if (mob instanceof RogueBoss) return RogueBoss.class;
            if (mob instanceof HuntressBoss) return HuntressBoss.class;
            if (mob instanceof GreatDemon) return GreatDemon.class;
            if (mob instanceof GreatShoper) return GreatShoper.class;
        }
        return null;
    }
}
