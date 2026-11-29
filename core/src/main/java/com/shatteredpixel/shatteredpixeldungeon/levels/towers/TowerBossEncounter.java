package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

/** Headless encounter state machine used by {@link TowerBossLevel}. */
final class TowerBossEncounter {

    static final class ArenaUnavailable extends IllegalStateException {
        ArenaUnavailable(String bossId) {
            super("Unable to prepare arena for tower boss " + bossId);
        }

        ArenaUnavailable(String bossId, RuntimeException cause) {
            this(bossId);
            initCause(cause);
        }
    }

    private static final String BOSS_SPAWNED = "boss_spawned";
    private static final String BOSS_DEFEATED = "boss_defeated";
    private static final String TOWER_BOSS_ID = "tower_boss_id";
    private static final String DEBUG_SELECTION = "tower_boss_debug_selection";

    interface Host {
        TowerBoss createBoss(String id);
        int selectBossSpawnCell();
        boolean prepareArena(TowerBoss boss, int spawnCell);
        void sealArena();
        void launchBoss(TowerBoss boss);
        void cleanupArena(TowerBoss boss);
        void unsealArena();
    }

    private String selectedBossId;
    private boolean debugSelection;
    private boolean bossSpawned;
    private boolean bossDefeated;

    void ensureSelected(long dungeonSeed, int depth, int branch) {
        if (selectedBossId == null || selectedBossId.isEmpty()) {
            String forcedId = Dungeon.towerBossOverrideAt(depth, branch);
            debugSelection = forcedId != null;
            selectedBossId = debugSelection ? forcedId : TowerBossGenerator.selectId(dungeonSeed, depth, branch);
        }
    }

    TowerBoss start(Host host) {
        if (bossSpawned || bossDefeated) {
            throw new IllegalStateException("Tower boss encounter has already started");
        }
        if (selectedBossId == null || selectedBossId.isEmpty()) {
            throw new IllegalStateException("Tower boss encounter has no selected boss");
        }

        TowerBoss boss = host.createBoss(selectedBossId);
        if (boss == null) throw new IllegalStateException("Tower boss factory returned null");
        boss.pos = host.selectBossSpawnCell();
        if (!host.prepareArena(boss, boss.pos)) {
            throw new ArenaUnavailable(selectedBossId);
        }

        Generator.State beforeReward = Generator.snapshot();
        Item reservedHere = null;
        try {
            reservedHere = boss.prepareReward();
            host.sealArena();
            host.launchBoss(boss);
            bossSpawned = true;
        } finally {
            if (!bossSpawned) {
                boss.cancelPreparedReward(reservedHere);
                Generator.restore(beforeReward);
            }
        }
        return boss;
    }

    void onBossDefeated(TowerBoss boss, Host host) {
        if (bossDefeated) return;
        bossDefeated = true;
        Statistics.recordTowerBossDefeated(Dungeon.depth);
        host.cleanupArena(boss);
        host.unsealArena();
    }

    void storeInBundle(Bundle bundle) {
        bundle.put(TOWER_BOSS_ID, selectedBossId);
        if (debugSelection) bundle.put(DEBUG_SELECTION, true);
        bundle.put(BOSS_SPAWNED, bossSpawned);
        bundle.put(BOSS_DEFEATED, bossDefeated);
    }

    void restoreFromBundle(Bundle bundle, long dungeonSeed, int depth, int branch,
            boolean levelLocked, boolean restoredTowerBoss, boolean exitUnlocked) {
        restoreFromBundle(bundle, dungeonSeed, depth, branch, levelLocked,
                restoredTowerBoss, exitUnlocked, null);
    }

    void restoreFromBundle(Bundle bundle, long dungeonSeed, int depth, int branch,
            boolean levelLocked, boolean restoredTowerBoss, boolean exitUnlocked, String restoredBossId) {
        selectedBossId = savedBossId(bundle);
        if (selectedBossId == null || selectedBossId.isEmpty()) {
            selectedBossId = restoredBossId == null || restoredBossId.isEmpty()
                    ? TowerBossGenerator.selectLegacyId(dungeonSeed, depth, branch) : restoredBossId;
        }
        bossSpawned = bundle.contains(BOSS_SPAWNED)
                ? bundle.getBoolean(BOSS_SPAWNED)
                : levelLocked || restoredTowerBoss || exitUnlocked;
        bossDefeated = bundle.contains(BOSS_DEFEATED)
                ? bundle.getBoolean(BOSS_DEFEATED) : exitUnlocked;
        debugSelection = bundle.getBoolean(DEBUG_SELECTION);
        // Older saves could have rolled a now debug-only boss before ever starting its fight.
        if (!debugSelection && !bossSpawned && !bossDefeated && !restoredTowerBoss
                && TowerBossGenerator.isDebugOnly(selectedBossId)) {
            selectedBossId = null;
            ensureSelected(dungeonSeed, depth, branch);
        }
    }

    static String savedBossId(Bundle bundle) {
        return bundle.contains(TOWER_BOSS_ID) ? bundle.getString(TOWER_BOSS_ID) : null;
    }

    String selectedBossId() {
        return selectedBossId;
    }

    void retainSelection(TowerBossEncounter previous) {
        retainSelection(previous.selectedBossId, previous.debugSelection);
    }

    void retainSelection(String previousBossId, boolean wasDebugSelection) {
        if (!bossSpawned && !bossDefeated && previousBossId != null && !previousBossId.isEmpty()) {
            selectedBossId = previousBossId;
            debugSelection = wasDebugSelection;
        }
    }

    boolean bossEncounterStarted() {
        return bossSpawned;
    }

    boolean bossEncounterDefeated() {
        return bossDefeated;
    }
}
