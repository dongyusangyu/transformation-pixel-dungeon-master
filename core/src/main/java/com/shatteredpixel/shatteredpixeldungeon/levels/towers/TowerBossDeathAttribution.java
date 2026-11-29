package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.DeathKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElf;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PestilenceKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;

/** Resolves the ranking cause for a death during an active tower boss encounter. */
public final class TowerBossDeathAttribution {

    private TowerBossDeathAttribution() {
    }

    public static String activeBossId() {
        if (Dungeon.level instanceof TowerBossLevel) {
            return ((TowerBossLevel) Dungeon.level).activeBossIdForDeath();
        }
        return null;
    }

    public static String resolveActiveBossId(String selectedBossId,
                                             boolean encounterStarted,
                                             boolean encounterDefeated,
                                             String aliveBossId) {
        if (!encounterStarted || encounterDefeated
                || selectedBossId == null || !selectedBossId.equals(aliveBossId)) {
            return null;
        }
        return selectedBossId;
    }

    public static Class<? extends TowerBoss> rankingCause(String bossId) {
        if (TowerBossGenerator.PESTILENCE_KNIGHT_ID.equals(bossId)) {
            return PestilenceKnight.class;
        }
        if (TowerBossGenerator.DEATH_KNIGHT_ID.equals(bossId)) {
            return DeathKnight.class;
        }
        if (TowerBossGenerator.GENTLEMAN_ELF_ID.equals(bossId)) {
            return GentlemanElf.class;
        }
        if (TowerBossGenerator.HUNGER_KNIGHT_ID.equals(bossId)) {
            return HungerKnight.class;
        }
        if (TowerBossGenerator.WAR_KNIGHT_ID.equals(bossId)) {
            return WarKnight.class;
        }
        return null;
    }
}
