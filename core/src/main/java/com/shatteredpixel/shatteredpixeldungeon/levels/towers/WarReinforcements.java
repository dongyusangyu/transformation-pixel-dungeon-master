package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.HashSet;
import java.util.Set;

/** Passive duel shadow batches and last-stand tower reinforcements. */
final class WarReinforcements {
    private static final String DEADLINE = "war_reinforcement_deadline";
    private static final String DUEL_SHADOW_POOL = "war_duel_shadow_pool";
    private static final String LAST_STAND_DAMAGE_REMAINDER = "war_last_stand_damage_remainder";
    private static final Emitter.Factory SUMMON_SMOKE = SmokeParticle.colored(0xE43D40);

    private WarBattleRules.Profile profile;
    private float nextBatchAt;
    private int duelShadowPool, damageRemainder;

    void startDuel(float time, WarBattleRules.Profile profile) {
        clear();
        this.profile = profile;
        nextBatchAt = time + profile.timedReinforcementInterval;
    }

    void startLastStand(WarBattleRules.Profile profile) {
        clear();
        this.profile = profile;
    }

    void clear() {
        profile = null;
        nextBatchAt = 0;
        duelShadowPool = 0;
        damageRemainder = 0;
    }

    void tickDuel(WarBattleController battle, TowerBossLevel level, WarKnight owner, float time) {
        if (profile == null || !WarBattleRules.deadlineReached(time, nextBatchAt)
                || !active(battle, level, owner, WarBattleRules.Phase.DUEL)) return;
        // All births in this batch share one pool. Even a blocked batch consumes the interval and pool.
        int pool = duelShadowPool;
        duelShadowPool = (pool + 1) % 3;
        nextBatchAt = time + profile.timedReinforcementInterval;
        int count = profile.timedReinforcementCount;
        for (int i = 0; i < count && active(battle, level, owner, WarBattleRules.Phase.DUEL); i++)
            level.trySummonDuelShadow(battle, Dungeon.hero, pool);
    }

    void onLastStandHpLoss(WarBattleController battle, TowerBossLevel level, WarKnight owner, int amount) {
        if (profile == null || amount <= 0 || !active(battle, level, owner, WarBattleRules.Phase.LAST_STAND)) return;
        int step = profile.reinforcementDamageStep;
        long total = (long) damageRemainder + amount;
        int batches = (int) (total / step);
        // Consume thresholds before native births, which can call back into the encounter.
        damageRemainder = (int) (total % step);
        if (batches > 0) summonLastStand(battle, level, owner, batches * profile.damageReinforcementCount);
    }

    void summonLastStand(WarBattleController battle, TowerBossLevel level, WarKnight owner, int count) {
        Set<Integer> usedCells = new HashSet<>();
        for (int attempt = 0; attempt < count; attempt++) {
            if (!active(battle, level, owner, WarBattleRules.Phase.LAST_STAND)
                    || birthCell(level, owner.pos, null, usedCells) < 0) return;

            // Roll exactly one native type per attempt, even when that type cannot fit.
            Mob mob = TowerMobRules.createNaturalSpawn();
            int cell = birthCell(level, owner.pos, mob, usedCells);
            if (cell < 0) continue;
            mob.pos = cell;
            if (WarOwned.install(mob, battle.ownerId(), battle.encounterToken(), battle.waveIndex(),
                    WarOwned.Role.REINFORCEMENT) == null) continue;
            if (!active(battle, level, owner, WarBattleRules.Phase.LAST_STAND)) return;
            usedCells.add(cell);
            GameScene.add(mob);
            showSummon(mob);
        }
    }

    static void showSummon(Mob mob) {
        if (mob.sprite == null || !mob.sprite.visible) return;
        Emitter emitter = mob.sprite.emitter();
        if (emitter != null) emitter.burst(SUMMON_SMOKE, 10);
    }

    private static int birthCell(TowerBossLevel level, int origin, Mob mob, Set<Integer> usedCells) {
        int open = -1;
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = origin + offset;
            if (!level.insideMap(cell) || !level.isBossArenaCell(cell) || !level.adjacent(origin, cell)
                    || usedCells.contains(cell) || !level.isWarBirthCellAvailable(cell, mob)) continue;
            // Preserve open tiles for later LARGE rolls when this mob fits elsewhere.
            if (!level.openSpace[cell]) return cell;
            if (open < 0) open = cell;
        }
        return open;
    }

    private static boolean active(WarBattleController battle, TowerBossLevel level, WarKnight owner,
                                  WarBattleRules.Phase phase) {
        return level == Dungeon.level && Dungeon.hero != null && Dungeon.hero.isAlive()
                && owner != null && battle.liveOwner() == owner && battle.acceptsCallback(owner.encounterToken(), phase);
    }

    void storeDuel(Bundle bundle) {
        bundle.put(DEADLINE, nextBatchAt);
        bundle.put(DUEL_SHADOW_POOL, duelShadowPool);
    }

    void restoreDuel(Bundle bundle, float time, WarBattleRules.Profile profile) {
        // Old saves retain the deadline but have no shadow cursor; their damage remainder is obsolete.
        startDuel(time, profile);
        if (bundle.contains(DEADLINE)) {
            float savedDeadline = bundle.getFloat(DEADLINE);
            if (savedDeadline > 0 && Float.isFinite(savedDeadline)) nextBatchAt = savedDeadline;
        }
        int savedPool = bundle.getInt(DUEL_SHADOW_POOL);
        if (savedPool >= 0 && savedPool < 3) duelShadowPool = savedPool;
    }

    void storeLastStand(Bundle bundle) {
        bundle.put(LAST_STAND_DAMAGE_REMAINDER, damageRemainder);
    }

    void restoreLastStand(Bundle bundle, WarBattleRules.Profile profile) {
        startLastStand(profile);
        int savedRemainder = bundle.getInt(LAST_STAND_DAMAGE_REMAINDER);
        if (savedRemainder >= 0 && savedRemainder < profile.reinforcementDamageStep)
            damageRemainder = savedRemainder;
    }
}
