package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Tracks loose seeds without owning or recreating their heap items. */
final class TowerSeedbeds {
	private static final float GROWTH_TIME = 20f;
	private static final float ROOTS_TIME = 10f;

	private final TowerLevel level;
	private final SparseArray<List<Batch>> pending = new SparseArray<>();
	private Growth growth;
	private float pausedTime;
	private float activeSince;
	private boolean active;

	private static final class Batch {
		final Class<?> seedType;
		final int quantity;
		final float due;
		final boolean sown;
		boolean rootsAttempted;

		Batch(Class<?> seedType, int quantity, float due, boolean sown, boolean rootsAttempted) {
			this.seedType = seedType;
			this.quantity = quantity;
			this.due = due;
			this.sown = sown;
			this.rootsAttempted = rootsAttempted;
		}
	}

	TowerSeedbeds(TowerLevel level) {
		this.level = level;
	}

	void resume() {
		if (active) return;
		active = true;
		activeSince = Actor.absoluteTime();
		for (Heap heap : level.heaps.valueList()) {
			syncCell(heap.pos, pausedTime, true, false);
		}
		schedule();
	}

	void pause() {
		if (!active) return;
		pausedTime = time();
		active = false;
		if (growth != null) {
			Actor.remove(growth);
			growth = null;
		}
	}

	private float time() {
		return active ? pausedTime + Actor.absoluteTime() - activeSince : pausedTime;
	}

	void heapChanged(int cell, boolean deposited, boolean sown) {
		if (!active) return;
		float now = time();
		syncCell(cell, now, deposited, sown);
		if (deposited && Dungeon.hero != null && Dungeon.hero.pos == cell) rootHero(cell, now);
		schedule();
	}

	void heroEntered(int cell) {
		if (!active || pending.get(cell) == null) return;
		float now = time();
		syncCell(cell, now, false, false);
		rootHero(cell, now);
	}

	private void rootHero(int cell, float now) {
		List<Batch> batches = pending.get(cell);
		if (batches == null || !Dungeon.hero.isAlive()) return;
		boolean attempted = false;
		for (Batch batch : batches) {
			if (batch.due > now && !batch.rootsAttempted) {
				batch.rootsAttempted = true;
				attempted = true;
			}
		}
		if (attempted) Buff.prolong(Dungeon.hero, Roots.class, ROOTS_TIME);
	}

	void syncCell(int cell, float now, boolean deposited, boolean sown) {
		Map<Class<?>, Integer> seeds = looseSeeds(cell);
		List<Batch> batches = retainedBatches(pending.get(cell), seeds);
		if (deposited) {
			for (Map.Entry<Class<?>, Integer> seed : seeds.entrySet()) {
				if (seed.getValue() > 0) {
					batches.add(new Batch(seed.getKey(), seed.getValue(), now + GROWTH_TIME, sown, false));
				}
			}
		}
		if (batches.isEmpty()) pending.remove(cell);
		else pending.put(cell, batches);
	}

	private Map<Class<?>, Integer> looseSeeds(int cell) {
		Map<Class<?>, Integer> seeds = new LinkedHashMap<>();
		Heap heap = level.heaps.get(cell);
		if (heap == null || heap.type != Heap.Type.HEAP || level.pit[cell] || level.solid[cell]
				|| level.map[cell] == Terrain.ALCHEMY || level.traps.get(cell) != null) return seeds;
		for (Item item : heap.items) {
			if (item instanceof Plant.Seed && item.quantity() > 0) {
				Class<?> type = item.getClass();
				seeds.put(type, seeds.getOrDefault(type, 0) + item.quantity());
			}
		}
		return seeds;
	}

	// Keep the newest quantities first so pickup, fire and departure all remove the oldest batches.
	private static List<Batch> retainedBatches(List<Batch> previous, Map<Class<?>, Integer> remaining) {
		List<Batch> kept = new ArrayList<>();
		if (previous == null) return kept;
		for (int i = previous.size() - 1; i >= 0; i--) {
			Batch batch = previous.get(i);
			int available = remaining.getOrDefault(batch.seedType, 0);
			int retained = Math.min(batch.quantity, available);
			if (retained <= 0) continue;
			kept.add(retained == batch.quantity ? batch
					: new Batch(batch.seedType, retained, batch.due, batch.sown, batch.rootsAttempted));
			remaining.put(batch.seedType, available - retained);
		}
		Collections.reverse(kept);
		return kept;
	}

	void mature(float now) {
		for (int cell : pending.keyArray()) {
			syncCell(cell, now, false, false);
			List<Batch> batches = pending.get(cell);
			if (batches == null || level.plants.get(cell) != null || batches.get(0).due > now) continue;
			Batch batch = batches.get(0);
			Heap heap = level.heaps.get(cell);
			Plant.Seed seed = null;
			for (Item item : heap.items) {
				if (item.getClass() == batch.seedType && item.quantity() > 0) {
					seed = (Plant.Seed) item;
					break;
				}
			}
			if (seed == null) continue;
			if (seed.quantity() == 1) heap.remove(seed);
			else seed.quantity(seed.quantity() - 1);
			syncCell(cell, now, false, false);
			if (batch.sown) seed.sproutSownSeed(level, cell);
			else level.plant(seed, cell);
		}
	}

	private float nextGrowth(float now, float overdueDelay) {
		float delay = Float.POSITIVE_INFINITY;
		for (List<Batch> batches : pending.valueList()) {
			float remaining = batches.get(0).due - now;
			delay = Math.min(delay, remaining > 0 ? remaining : overdueDelay);
		}
		return delay;
	}

	private void schedule() {
		if (growth == null && pending.size > 0) {
			growth = new Growth();
			Actor.addDelayed(growth, nextGrowth(time(), 0));
		}
	}

	private final class Growth extends Actor {
		{
			actPriority = HERO_PRIO + 1;
		}

		@Override protected boolean act() {
			float now = time();
			mature(now);
			if (pending.size == 0) {
				Actor.remove(this);
				growth = null;
			} else {
				spendConstant(nextGrowth(now, TICK));
			}
			return true;
		}
	}

	Bundle store() {
		return store(time());
	}

	Bundle store(float now) {
		Bundle result = new Bundle();
		int count = 0;
		for (int cell : pending.keyArray()) {
			for (Batch batch : retainedBatches(pending.get(cell), looseSeeds(cell))) {
				Bundle entry = new Bundle();
				entry.put("cell", cell);
				entry.put("seed", batch.seedType);
				entry.put("quantity", batch.quantity);
				entry.put("remaining", Math.max(0, batch.due - now));
				entry.put("roots_attempted", batch.rootsAttempted);
				entry.put("sown", batch.sown);
				result.put(Integer.toString(count++), entry);
			}
		}
		result.put("count", count);
		return result;
	}

	void restore(Bundle bundle) {
		for (int i = 0; i < bundle.getInt("count"); i++) {
			Bundle entry = bundle.getBundle(Integer.toString(i));
			int cell = entry.getInt("cell");
			Class<?> type = entry.getClass("seed");
			int amount = entry.getInt("quantity");
			if (cell < 0 || cell >= level.length() || type == null || !Plant.Seed.class.isAssignableFrom(type)
					|| amount <= 0) continue;
			List<Batch> batches = pending.get(cell);
			if (batches == null) {
				batches = new ArrayList<>();
				pending.put(cell, batches);
			}
			batches.add(new Batch(type, amount, entry.getFloat("remaining"), entry.getBoolean("sown"),
					entry.getBoolean("roots_attempted")));
		}
	}
}
