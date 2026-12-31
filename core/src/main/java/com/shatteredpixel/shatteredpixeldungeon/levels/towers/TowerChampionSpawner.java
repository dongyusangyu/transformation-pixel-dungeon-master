package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Both champion periods advance on the same successful natural spawns, across floors. */
public final class TowerChampionSpawner {
	private static final long SEED_SALT = 0x4f7c17a09bc93d12L;
	private static final String SPAWNED = "spawned";
	private long spawned;

	public void onSpawn(Mob mob, boolean openSpace) {
		spawned++;
		int affixes = (spawned % 9 == 0 ? 1 : 0) + (spawned % 10 == 0 ? 1 : 0);
		if (affixes == 0) return;

		long seed = TowerBossGenerator.mix64(Dungeon.seed ^ SEED_SALT ^ ((long) Dungeon.depth << 32)
				^ Dungeon.branch ^ TowerBossGenerator.mix64(spawned));
		java.util.Random local = Random.seeded(seed);
		Random.pushGenerator(local);
		try {
			ChampionEnemy.addTowerAffixes(mob, affixes, local, openSpace);
		} finally {
			Random.popGenerator();
		}
	}

	public Bundle snapshot() {
		Bundle bundle = new Bundle();
		bundle.put(SPAWNED, spawned);
		return bundle;
	}

	public static TowerChampionSpawner restore(Bundle bundle) {
		TowerChampionSpawner spawner = new TowerChampionSpawner();
		// Legacy turns and pending flags do not represent a number of spawned enemies.
		if (!bundle.isNull() && bundle.contains(SPAWNED)) {
			spawner.spawned = Math.max(0, bundle.getLong(SPAWNED));
		}
		return spawner;
	}
}
