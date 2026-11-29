package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CorrosionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DigestionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisarmingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FrostTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.InfernalTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.MaliceTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RedCrossTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RimeTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RoastSheepTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.StormTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TransformationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.List;

public final class TowerTrapRoomTraps {
	private static final List<Class<? extends Trap>> UNIFORM_TRAPS = Arrays.asList(
			MaliceTrap.class, RimeTrap.class, StormTrap.class, GrimTrap.class);
	// The last weight selects a mixed layout.
	private static final float[] LAYOUT_WEIGHTS = {3, 2, 1, 2, 3};
	// Ordinary floor placement matches this order to TowerLevel.trapChances().
	private static final List<Class<? extends Trap>> GROUND_TRAPS = Arrays.asList(
			FrostTrap.class, StormTrap.class, CorrosionTrap.class, GuardianTrap.class,
			DisarmingTrap.class, SummoningTrap.class, WarpingTrap.class, MaliceTrap.class,
			InfernalTrap.class, RimeTrap.class, RedCrossTrap.class, DigestionTrap.class,
			TransformationTrap.class, RoastSheepTrap.class);
	private static final int ENTRANCE_BUFFER = 2;

	private TowerTrapRoomTraps() {
	}

	static Class<?>[] groundTrapClasses() {
		return GROUND_TRAPS.toArray(new Class<?>[0]);
	}

	public static Class<? extends Trap>[] denseTraps(List<Point> cells, Point entrance) {
		return denseTraps(cells, entrance, null);
	}

	/** The returned classes follow the supplied order of the trap cells. */
	@SuppressWarnings("unchecked")
	public static Class<? extends Trap>[] denseTraps(List<Point> cells, Point entrance, java.util.Random random) {
		Class<? extends Trap>[] traps = new Class[cells.size()];
		int layout = Random.chances(LAYOUT_WEIGHTS, random);
		if (layout < UNIFORM_TRAPS.size()) {
			Arrays.fill(traps, UNIFORM_TRAPS.get(layout));
		} else {
			fillMixedTraps(cells, entrance, random, traps);
		}
		return traps;
	}

	private static void fillMixedTraps(List<Point> cells, Point entrance, java.util.Random random,
			Class<? extends Trap>[] traps) {
		float[] weights = new float[GROUND_TRAPS.size()];
		boolean[] used = new boolean[GROUND_TRAPS.size()];
		int distinctNeeded = Math.min(3, traps.length);
		boolean chainPlaced = false;
		int cellIndex = 0;
		for (Point cell : cells) {
			boolean nearEntrance = Math.max(Math.abs(cell.x - entrance.x), Math.abs(cell.y - entrance.y))
					<= ENTRANCE_BUFFER;
			// Reserve the last cells for unused types if the earlier draws lacked variety.
			boolean needsNewType = traps.length - cellIndex == distinctNeeded;
			for (int i = 0; i < weights.length; i++) {
				weights[i] = needsNewType && used[i] ? 0 : mixedWeight(GROUND_TRAPS.get(i), nearEntrance, chainPlaced);
			}
			int selected = Random.chances(weights, random);
			Class<? extends Trap> trap = GROUND_TRAPS.get(selected);
			traps[cellIndex++] = trap;
			if (!used[selected] && distinctNeeded > 0) distinctNeeded--;
			used[selected] = true;
			chainPlaced |= isChainTrap(trap);
		}
	}

	private static float mixedWeight(Class<? extends Trap> trap, boolean nearEntrance, boolean chainPlaced) {
		if (isChainTrap(trap)) {
			return nearEntrance || chainPlaced ? 0 : 0.5f;
		}
		if (trap == GuardianTrap.class || trap == DigestionTrap.class) {
			return nearEntrance ? 0 : 0.25f;
		}
		if (trap == FrostTrap.class) return 4;
		if (trap == CorrosionTrap.class || trap == MaliceTrap.class) return 3;
		if (trap == DisarmingTrap.class || trap == StormTrap.class) return 2;
		return 1;
	}

	private static boolean isChainTrap(Class<? extends Trap> trap) {
		return trap == SummoningTrap.class || trap == RoastSheepTrap.class;
	}
}
