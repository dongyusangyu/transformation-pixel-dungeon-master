/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HuntressBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.BlindingDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

public class HuntressBossLevel extends Level implements com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithArena {

    private com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter returnEncounter =
            new com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter(this);

    @Override public Level level() { return this; }
    @Override public com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter blacksmithEncounter() { return returnEncounter; }
    @Override public boolean ordinaryBossDefeated() { return state == State.WON; }
    @Override public boolean containsCombatCell(int cell) { return isArenaCell(cell); }
    @Override public int safeArrivalCell() { return arenaCell(BOSS_X, BOSS_Y + 5); }
    @Override public void lockReturnArena() {
        super.reseal();
        refreshReturnGateVisuals();
    }
    @Override public void unlockReturnArena() {
        super.reunseal();
        refreshReturnGateVisuals();
    }
    private void refreshReturnGateVisuals() {
        for (CustomTilemap tile : customTiles)
            if (tile instanceof CityFence) ((CityFence) tile).updateState(this);
    }
    @Override public Rect ironGate() { return arenaOffset() == 0 ? null : CITY_GATE; }
    @Override public int[] returnGateCells() {
        int lowerGate = arenaCell(GATE_X, GATE_Y);
        Rect gate = ironGate();
        if (gate == null) return new int[]{lowerGate};
        int[] cells = new int[1 + gate.width()];
        cells[0] = lowerGate;
        for (int i = 0; i < gate.width(); i++) cells[i + 1] = gate.left + i + gate.top * width();
        return cells;
    }
	private boolean bossPlantClaimInProgress;

	private static final int WIDTH = 31;
	private static final int HEIGHT = 32;
	private static final int CITY_HEIGHT = 11;
	private static final int ENTRANCE_X = 15;
	private static final int ENTRANCE_Y = 29;
	private static final int EXIT_X = 15;
	private static final int EXIT_Y = 2;
	private static final int TRIGGER_X = 15;
	private static final int TRIGGER_Y = 22;
	private static final int GATE_X = 15;
	private static final int GATE_Y = 23;
	private static final Rect CITY_GATE = new Rect(13, 12, 18, 13);
	private static final int BOSS_X = 15;
	private static final int BOSS_Y = 5;
	static final int MIN_OPENING_SPAWN_DISTANCE = 6;
	static final int MAX_OPENING_SPAWN_DISTANCE = 9;
	private static final int TRIGGER_SPAWN_BUFFER = 2;
	private static final int PREFERRED_FADELEAF_SEPARATION = 6;
	private static final Rect ARENA = new Rect(3, 2, 28, 24);
	private static final String STATE = "huntress_boss_state";
	private static final String CITY_APPROACH_VERSION = "huntress_city_approach_version";
	private static final int CURRENT_CITY_APPROACH_VERSION = 3;
	private static final String COVER_CLUSTER_CELLS = "cover_cluster_cells";
	private static final String COVER_CLUSTER_SIZES = "cover_cluster_sizes";
	static final int COVER_CLUSTER_COUNT = 8;
	static final int COVER_CELLS_PER_CLUSTER = 4;
	private static final long COVER_SEED_SALT = 150032L;
	private static final int COVER_LAYOUT_ATTEMPTS = 64;
	private static final int[][] COVER_ANCHORS = {
			{6, 6}, {11, 9}, {20, 6}, {24, 10},
			{6, 15}, {11, 18}, {20, 15}, {24, 19}
	};
	private static final int[][][] COVER_SHAPES = {
			{{0, 0}, {1, 0}, {0, 1}, {1, 1}},
			{{0, 0}, {0, 1}, {0, 2}, {1, 2}},
			{{0, 0}, {1, 0}, {2, 0}, {1, 1}},
			{{0, 0}, {1, 0}, {1, 1}, {2, 1}},
			{{0, 1}, {1, 1}, {1, 0}, {2, 0}},
			{{0, 0}, {1, 0}, {2, 0}, {0, 1}},
			{{0, 0}, {1, 0}, {2, 0}, {2, 1}},
			{{0, 0}, {0, 1}, {1, 1}, {2, 1}}
	};

	public enum State {
		START,
		INTRO,
		FIGHT,
		WON
	}

	enum WardenFeature {
		NONE,
		FURROW,
		PLANT,
		TENTACLE
	}

	static final class WardenArenaAllocation {
		final Set<Integer> furrowCells;
		final Set<Integer> plantCells;
		final Set<Integer> tentacleCells;

		WardenArenaAllocation(Set<Integer> furrowCells,
				Set<Integer> plantCells, Set<Integer> tentacleCells) {
			this.furrowCells = furrowCells;
			this.plantCells = plantCells;
			this.tentacleCells = tentacleCells;
		}
	}

	private static final class WardenArenaApplication {
		final WardenArenaAllocation allocation;
		final List<Plant> plants;
		final List<HuntressBoss.HuntressTentacle> tentacles;

		WardenArenaApplication(WardenArenaAllocation allocation,
				List<Plant> plants, List<HuntressBoss.HuntressTentacle> tentacles) {
			this.allocation = allocation;
			this.plants = plants;
			this.tentacles = tentacles;
		}
	}

	static final class FadeleafDestinations {
		final int bossCell;
		final int targetCell;

		FadeleafDestinations(int bossCell, int targetCell) {
			this.bossCell = bossCell;
			this.targetCell = targetCell;
		}
	}

	private State state = State.START;
	private List<Set<Integer>> coverClusters = new ArrayList<>();

	// Map dimensions identify the layout, keeping pre-expansion saves unmodified.
	int arenaOffset() {
		return height() == HEIGHT + CITY_HEIGHT ? CITY_HEIGHT : 0;
	}

	private int arenaCell(int x, int y) {
		return x + (y + arenaOffset()) * width();
	}

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	static WardenFeature wardenFeatureForRoll(float roll) {
		if (roll < 0.02f) {
			return WardenFeature.TENTACLE;
		}
		if (roll < 0.12f) {
			return WardenFeature.PLANT;
		}
		if (roll < 0.62f) {
			return WardenFeature.FURROW;
		}
		return WardenFeature.NONE;
	}

	static int arenaSeedClassCount() {
		return HuntressBoss.wardenSeedClassCount();
	}

	static Class<? extends Plant.Seed> arenaSeedClassForIndex(int index) {
		return HuntressBoss.wardenSeedClassForIndex(index);
	}

	private static Class<? extends Plant.Seed> arenaSeedClassForCurrentGenerator() {
		return arenaSeedClassForIndex(Random.Int(arenaSeedClassCount()));
	}

	static boolean isLegalVegetationTerrain(int terrain) {
		return terrain == Terrain.EMPTY
				|| terrain == Terrain.EMPTY_DECO
				|| terrain == Terrain.FURROWED_GRASS;
	}

	static boolean isPreferredBossSpawnDistance(int distance) {
		return distance >= MIN_OPENING_SPAWN_DISTANCE
				&& distance <= MAX_OPENING_SPAWN_DISTANCE;
	}

	static int preferredRangeDeviation(int distance) {
		if (distance < MIN_OPENING_SPAWN_DISTANCE) {
			return MIN_OPENING_SPAWN_DISTANCE - distance;
		}
		if (distance > MAX_OPENING_SPAWN_DISTANCE) {
			return distance - MAX_OPENING_SPAWN_DISTANCE;
		}
		return 0;
	}

	boolean isBasicBossSpawnCell(int cell) {
		return isBasicArenaDestinationCell(cell) && Actor.findChar(cell) == null;
	}

	private boolean isBasicArenaDestinationCell(int cell) {
		return isArenaCell(cell)
				&& passable[cell]
				&& isLegalVegetationTerrain(map[cell])
				&& cell != entrance()
				&& cell != exit()
				&& cell != arenaCell(GATE_X, GATE_Y)
				&& distance(cell, triggerCell()) > TRIGGER_SPAWN_BUFFER
				&& plants.get(cell) == null
				&& heaps.get(cell) == null;
	}

	boolean hasBossSpawnProjectileLine(int from, int target) {
		return new Ballistica(from, target, Ballistica.PROJECTILE)
				.collisionPos.intValue() == target;
	}

	ArrayList<Integer> strictBossSpawnCandidates(int heroPos) {
		ArrayList<Integer> result = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (isBasicBossSpawnCell(cell)
					&& isPreferredBossSpawnDistance(distance(cell, heroPos))
					&& hasBossSpawnProjectileLine(cell, heroPos)) {
				result.add(cell);
			}
		}
		return result;
	}

	int selectBossSpawnCell(int heroPos) {
		ArrayList<Integer> strict = strictBossSpawnCandidates(heroPos);
		if (!strict.isEmpty()) {
			return Random.element(strict);
		}
		throw new IllegalStateException("No strict Huntress boss opening spawn cell");
	}

	static List<Set<Integer>> coverClustersForSeed(long dungeonSeed) {
		Random.pushGenerator(dungeonSeed + COVER_SEED_SALT);
		try {
			ArrayList<Set<Integer>> result = new ArrayList<>();
			for (int i = 0; i < COVER_ANCHORS.length; i++) {
				int[][] shape = COVER_SHAPES[Random.Int(COVER_SHAPES.length)];
				LinkedHashSet<Integer> cluster = new LinkedHashSet<>();
				for (int[] offset : shape) {
					int x = COVER_ANCHORS[i][0] + offset[0];
					int y = COVER_ANCHORS[i][1] + offset[1];
					cluster.add(x + y * WIDTH);
				}
				result.add(cluster);
			}
			return result;
		} finally {
			Random.popGenerator();
		}
	}

	static Set<Integer> coverCellsForSeed(long dungeonSeed) {
		LinkedHashSet<Integer> result = new LinkedHashSet<>();
		for (Set<Integer> cluster : coverClustersForSeed(dungeonSeed)) {
			result.addAll(cluster);
		}
		return result;
	}

	public List<Set<Integer>> coverClusters() {
		ArrayList<Set<Integer>> copy = new ArrayList<>();
		for (Set<Integer> cluster : coverClusters) {
			copy.add(new LinkedHashSet<>(cluster));
		}
		return copy;
	}

	static boolean isOrthogonallyConnected(Set<Integer> cells) {
		if (cells.isEmpty()) {
			return false;
		}
		Set<Integer> visited = new HashSet<>();
		ArrayList<Integer> pending = new ArrayList<>();
		pending.add(cells.iterator().next());
		while (!pending.isEmpty()) {
			int cell = pending.remove(pending.size() - 1);
			if (!visited.add(cell)) {
				continue;
			}
			int x = cell % WIDTH;
			int[] neighbours = {cell - WIDTH, cell + WIDTH, cell - 1, cell + 1};
			for (int neighbour : neighbours) {
				if ((neighbour == cell - 1 && x == 0)
						|| (neighbour == cell + 1 && x == WIDTH - 1)) {
					continue;
				}
				if (cells.contains(neighbour) && !visited.contains(neighbour)) {
					pending.add(neighbour);
				}
			}
		}
		return visited.size() == cells.size();
	}

	boolean isReservedEncounterCell(int cell) {
		int entrance = arenaCell(ENTRANCE_X, ENTRANCE_Y);
		int exit = exit();
		int trigger = triggerCell();
		int gate = arenaCell(GATE_X, GATE_Y);
		int boss = arenaCell(BOSS_X, BOSS_Y);
		return cell == entrance || cell == exit || cell == gate || cell == boss
				|| distance(cell, trigger) <= 2;
	}

	boolean hasCriticalArenaPaths(Set<Integer> blockedCoverCells) {
		boolean[] traversable = new boolean[length()];
		for (int cell = 0; cell < length(); cell++) {
			traversable[cell] = (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0
					&& !blockedCoverCells.contains(cell);
		}
		int entrance = arenaCell(ENTRANCE_X, ENTRANCE_Y);
		int exit = arenaOffset() > 0 ? arenaCell(EXIT_X, EXIT_Y) : exit();
		int trigger = triggerCell();
		int boss = arenaCell(BOSS_X, BOSS_Y);
		PathFinder.buildDistanceMap(entrance, traversable);
		boolean entrancePaths = PathFinder.distance[trigger] < Integer.MAX_VALUE
				&& PathFinder.distance[exit] < Integer.MAX_VALUE;
		PathFinder.buildDistanceMap(trigger, traversable);
		return entrancePaths && PathFinder.distance[boss] < Integer.MAX_VALUE;
	}

	private boolean validCoverLayout(List<Set<Integer>> clusters) {
		return validCoverLayout(clusters, cell -> isArenaCell(cell) && !isReservedEncounterCell(cell)
				&& (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0, this::hasCriticalArenaPaths);
	}

	private static boolean validCoverLayout(List<Set<Integer>> clusters, IntPredicate legal,
			Predicate<Set<Integer>> paths) {
		if (clusters.size() != COVER_CLUSTER_COUNT) {
			return false;
		}
		Set<Integer> all = new HashSet<>();
		for (Set<Integer> cluster : clusters) {
			if (cluster.size() != COVER_CELLS_PER_CLUSTER
					|| !isOrthogonallyConnected(cluster)) {
				return false;
			}
			for (int cell : cluster) {
				if (!legal.test(cell) || !all.add(cell)) {
					return false;
				}
			}
		}
		return all.size() == COVER_CLUSTER_COUNT * COVER_CELLS_PER_CLUSTER
				&& paths.test(all);
	}

	private List<Set<Integer>> clustersUsingShape(int shapeIndex) {
		return clustersUsingShape(shapeIndex, width(), arenaOffset());
	}

	private static List<Set<Integer>> clustersUsingShape(int shapeIndex, int width, int offsetY) {
		ArrayList<Set<Integer>> result = new ArrayList<>();
		for (int[] anchor : COVER_ANCHORS) {
			LinkedHashSet<Integer> cluster = new LinkedHashSet<>();
			for (int[] offset : COVER_SHAPES[shapeIndex]) {
				cluster.add(anchor[0] + offset[0] + (anchor[1] + offset[1] + offsetY) * width);
			}
			result.add(cluster);
		}
		return result;
	}

	private List<Set<Integer>> validatedCoverClusters(long dungeonSeed) {
		return validatedCoverClusters(dungeonSeed, width(), arenaOffset(), this::validCoverLayout);
	}

	private static List<Set<Integer>> validatedCoverClusters(long dungeonSeed, int width, int offsetY,
			Predicate<List<Set<Integer>>> valid) {
		for (int attempt = 0; attempt < COVER_LAYOUT_ATTEMPTS; attempt++) {
			List<Set<Integer>> candidate = coverClustersForSeed(
					dungeonSeed + attempt * 0x9E3779B9L);
			if (offsetY > 0) {
				List<Set<Integer>> shifted = new ArrayList<>();
				for (Set<Integer> cluster : candidate) {
					Set<Integer> cells = new LinkedHashSet<>();
					for (int cell : cluster) cells.add(cell + offsetY * width);
					shifted.add(cells);
				}
				candidate = shifted;
			}
			if (valid.test(candidate)) {
				return candidate;
			}
		}
		List<Set<Integer>> fallback = clustersUsingShape(0, width, offsetY);
		if (!valid.test(fallback)) {
			throw new IllegalStateException("Huntress arena fallback cover layout is invalid");
		}
		return fallback;
	}

	static WardenArenaAllocation allocateWardenArena(List<Integer> legalCells,
			Set<Integer> blockedCells) {
		Set<Integer> furrows = new LinkedHashSet<>();
		Set<Integer> plants = new LinkedHashSet<>();
		Set<Integer> tentacles = new LinkedHashSet<>();
		for (int cell : legalCells) {
			if (blockedCells.contains(cell)) {
				continue;
			}
			Random.pushGenerator(Dungeon.seed + cell);
			try {
				WardenFeature feature = wardenFeatureForRoll(Random.Float());
				if (feature == WardenFeature.FURROW) {
					furrows.add(cell);
				} else if (feature == WardenFeature.PLANT) {
					plants.add(cell);
				} else if (feature == WardenFeature.TENTACLE) {
					tentacles.add(cell);
				}
			} finally {
				Random.popGenerator();
			}
		}
		return new WardenArenaAllocation(furrows, plants, tentacles);
	}

	static int terrainForWardenFeature(int baseTerrain, WardenFeature feature) {
		if (feature == WardenFeature.NONE) {
			return baseTerrain;
		}
		if (feature == WardenFeature.FURROW) {
			return Terrain.FURROWED_GRASS;
		}
		return baseTerrain == Terrain.EMPTY_DECO ? Terrain.EMPTY_DECO : Terrain.EMPTY;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT + CITY_HEIGHT);
		paintShell(map, width(), height(), arenaOffset());
		buildCityApproach();

		int entrance = arenaCell(ENTRANCE_X, ENTRANCE_Y);
		int exit = EXIT_X + EXIT_Y * width();
		Painter.set(this, entrance, Terrain.ENTRANCE);
		Painter.set(this, exit, Terrain.EXIT);
		transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		LevelTransition exitTransition = new LevelTransition(this, exit, LevelTransition.Type.REGULAR_EXIT);
		exitTransition.set(EXIT_X - 2, 0, EXIT_X + 2, EXIT_Y);
		transitions.add(exitTransition);

		coverClusters = validatedCoverClusters(Dungeon.seedForDepth(15, 0));
		for (Set<Integer> cluster : coverClusters) {
			for (int cell : cluster) {
				Painter.set(this, cell, Terrain.WALL);
			}
		}

		ArrayList<Integer> vegetation = vegetationCells();
		paintFurrows(map, vegetation, Dungeon.seedForDepth(15, 0));

		decorateArena();
		state = State.START;
		return true;
	}

	private static void paintShell(int[] map, int width, int height, int offset) {
		Painter.fill(map, width, 0, 0, WIDTH, height, Terrain.WALL);
		Painter.fill(map, width, 2, 1 + offset, 27, 24, Terrain.WALL);
		Painter.fill(map, width, ARENA.left, ARENA.top + offset, ARENA.width(), ARENA.height(), Terrain.EMPTY);
		Painter.fill(map, width, 12, 23 + offset, 7, 8, Terrain.WALL);
		Painter.fill(map, width, 13, 24 + offset, 5, 6, Terrain.EMPTY);
		map[15 + (23 + offset) * width] = Terrain.EMPTY;
	}

	private static void paintFurrows(int[] map, ArrayList<Integer> vegetation, long depthSeed) {
		Random.pushGenerator(depthSeed + 150015L);
		try {
			Random.shuffle(vegetation);
			int initialFurrows = Math.round(vegetation.size() * 0.10f);
			for (int i = 0; i < initialFurrows; i++) {
				map[vegetation.get(i)] = Terrain.FURROWED_GRASS;
			}
		} finally {
			Random.popGenerator();
		}
	}

	/** Expanded arena geometry, without creating a level or touching the caller's pathfinder. */
	public static void planGeometry(int[] map, int width, int height, long depthSeed) {
		if (width != WIDTH || height != HEIGHT + CITY_HEIGHT || map.length != width * height)
			throw new IllegalArgumentException("Expected the expanded Huntress arena");
		int offset = CITY_HEIGHT;
		int entrance = ENTRANCE_X + (ENTRANCE_Y + offset) * width;
		int exit = EXIT_X + EXIT_Y * width;
		int trigger = TRIGGER_X + (TRIGGER_Y + offset) * width;
		int gate = GATE_X + (GATE_Y + offset) * width;
		int boss = BOSS_X + (BOSS_Y + offset) * width;
		IntPredicate arena = cell -> isArenaCell(cell, width, map.length, offset);
		IntPredicate reserved = cell -> cell == entrance || cell == exit || cell == gate || cell == boss
				|| distance(cell, trigger, width) <= 2;
		paintShell(map, width, height, offset);
		paintCityApproach(map, width, false);
		map[entrance] = Terrain.ENTRANCE;
		map[exit] = Terrain.EXIT;
		List<Set<Integer>> clusters = validatedCoverClusters(depthSeed, width, offset,
				candidate -> validCoverLayout(candidate, cell -> arena.test(cell) && !reserved.test(cell)
						&& (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0,
						blocked -> hasCriticalArenaPaths(map, width, entrance,
								EXIT_X + (EXIT_Y + offset) * width, trigger, boss, blocked)));
		for (Set<Integer> cluster : clusters) for (int cell : cluster) map[cell] = Terrain.WALL;
		paintFurrows(map, vegetationCells(map, arena, reserved,
				cell -> distance(cell, trigger, width) > 2 && distance(cell, exit, width) > 2), depthSeed);
		decorateArena(map, width, offset, depthSeed, reserved, arena);
	}

	private static int distance(int a, int b, int width) {
		return Math.max(Math.abs(a % width - b % width), Math.abs(a / width - b / width));
	}

	private static boolean hasCriticalArenaPaths(int[] map, int width, int entrance, int exit,
			int trigger, int boss, Set<Integer> blocked) {
		boolean[] traversable = new boolean[map.length];
		for (int cell = 0; cell < map.length; cell++)
			traversable[cell] = (Terrain.flags[map[cell]] & Terrain.PASSABLE) != 0 && !blocked.contains(cell);
		int[] distance = new int[map.length], queue = new int[map.length];
		PathFinder.buildDistanceMap(entrance, traversable, width, distance, queue);
		boolean entrancePaths = distance[trigger] < Integer.MAX_VALUE && distance[exit] < Integer.MAX_VALUE;
		PathFinder.buildDistanceMap(trigger, traversable, width, distance, queue);
		return entrancePaths && distance[boss] < Integer.MAX_VALUE;
	}

	public static int[] entranceSupplyCells(int width, int height) {
		int offset = height == HEIGHT + CITY_HEIGHT ? CITY_HEIGHT : 0;
		return new int[]{ENTRANCE_X - 2 + (ENTRANCE_Y - 2 + offset) * width,
				ENTRANCE_X + 2 + (ENTRANCE_Y - 2 + offset) * width};
	}

	@Override
	protected void createMobs() {
	}

	private void buildCityApproach() {
		paintCityApproach(false);
		addCityApproachTiles();
	}

	private void paintCityApproach(boolean gateOpen) {
		paintCityApproach(map, width(), gateOpen);
	}

	private static void paintCityApproach(int[] map, int width, boolean gateOpen) {
		// DM-300's city frontage, centered on this narrower map; the arena starts below row 12.
		Painter.fill(map, width, 0, 0, width, 13, Terrain.WALL);
		Painter.fill(map, width, 0, 3, width, 4, Terrain.CHASM);
		Painter.fill(map, width, 5, 7, 21, 1, Terrain.CHASM);
		Painter.fill(map, width, 8, 3, 1, 6, Terrain.REGION_DECO_ALT);
		Painter.fill(map, width, 22, 3, 1, 6, Terrain.REGION_DECO_ALT);
		Painter.fill(map, width, 9, 8, 13, 1, Terrain.CHASM);
		Painter.fill(map, width, 11, 9, 9, 1, Terrain.CHASM);
		Painter.fill(map, width, 12, 10, 7, 1, Terrain.CHASM);
		Painter.fill(map, width, 13, 3, 5, 10, Terrain.EMPTY);
		Painter.fill(map, width, 14, 2, 3, 3, Terrain.EMPTY_SP);
		for (int y : new int[]{5, 7, 9}) {
			map[14 + y * width] = Terrain.CUSTOM_DECO;
			map[16 + y * width] = Terrain.CUSTOM_DECO;
		}
		Painter.fill(map, width, 15, 5, 1, 6, Terrain.EMPTY_SP);
		Painter.fill(map, width, 14, 0, 3, 3, Terrain.EXIT);
		Painter.fill(map, width, 13, 12, 5, 1, gateOpen ? Terrain.EMPTY : Terrain.CUSTOM_DECO);
	}

	private void addCityApproachTiles() {
		CustomTilemap road = new HuntressCityEntrance();
		road.setRect(0, 0, width(), 11);
		customTiles.add(road);
		CustomTilemap overhang = new HuntressEntranceOverhang();
		overhang.setRect(0, 0, width(), 11);
		customWalls.add(overhang);
		CustomTilemap statues = new HuntressCityStatues();
		statues.setRect(0, 0, width(), height());
		customTiles.add(statues);
		CustomTilemap statueOverhang = new HuntressCityStatueOverhang();
		statueOverhang.setRect(0, 0, width(), height());
		customWalls.add(statueOverhang);
		CityFence fence = new CityFence();
		fence.setRect(CITY_GATE.left, CITY_GATE.top, CITY_GATE.width(), CITY_GATE.height());
		customTiles.add(fence);
	}

	private void decorateArena() {
		decorateArena(map, width(), arenaOffset(), Dungeon.seedForDepth(15, 0),
				this::isReservedEncounterCell, this::isArenaCell);
	}

	private static void decorateArena(int[] map, int width, int offset, long depthSeed,
			IntPredicate reserved, IntPredicate arena) {
		Random.pushGenerator(depthSeed + 150016L);
		try {
			for (int cell = 0; cell < map.length - width; cell++) {
				int y = cell / width - offset;
				if (y < 1 || y >= ARENA.bottom || reserved.test(cell)) continue;
				if (arena.test(cell) && map[cell] == Terrain.EMPTY && Random.Float() < 0.20f) {
					map[cell] = Terrain.EMPTY_DECO;
				} else if (map[cell] == Terrain.WALL && arena.test(cell + width)
						&& (Terrain.flags[map[cell + width]] & Terrain.PASSABLE) != 0
						&& Random.Float() < 0.25f) {
					map[cell] = Terrain.WALL_DECO;
				}
			}
		} finally {
			Random.popGenerator();
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	static boolean isDwarfStatueLowerCell(int x, int y) {
		return (x == 14 || x == 16) && (y == 5 || y == 7 || y == 9);
	}

	static boolean isDwarfStatueUpperCell(int x, int y) {
		return (x == 14 || x == 16) && (y == 4 || y == 6 || y == 8);
	}

	static int dwarfStatueLowerTile(boolean rightSide) {
		return rightSide ? 15 * 8 + 4 : 128;
	}

	static int dwarfStatueLowerTile() {
		return dwarfStatueLowerTile(true);
	}

	static int dwarfStatueUpperTile(boolean rightSide) {
		return rightSide ? 14 * 8 + 4 : 129;
	}

	static int dwarfStatueUpperTile() {
		return dwarfStatueUpperTile(true);
	}

	private static boolean isDwarfStatueCell(int x, int y) {
		return isDwarfStatueLowerCell(x, y) || isDwarfStatueUpperCell(x, y);
	}

	private static int approachCell(int x, int y) {
		return Dungeon.level == null ? -1 : x + y * Dungeon.level.width();
	}

	private static String approachName(int x, int y) {
		if (isDwarfStatueCell(x, y)) return Messages.get(CityLevel.class, "statue_name");
		int cell = approachCell(x, y);
		return cell < 0 || cell >= Dungeon.level.length() ? null : Dungeon.level.tileName(Dungeon.level.map[cell]);
	}

	private static String approachDesc(int x, int y) {
		if (isDwarfStatueCell(x, y)) return Messages.get(CityLevel.class, "statue_desc");
		int cell = approachCell(x, y);
		if (cell < 0 || cell >= Dungeon.level.length()) return null;
		int terrain = Dungeon.level.map[cell];
		if (terrain == Terrain.CUSTOM_DECO_EMPTY || terrain == Terrain.EMPTY_SP) {
			return Messages.get(CityLevel.class, "sp_desc");
		}
		return Dungeon.level.tileDesc(terrain);
	}

	public abstract static class HuntressDwarfStatueTilemap extends CustomTilemap {
		@Override
		protected TextureFilm createTextureFilm() {
			TextureFilm film = super.createTextureFilm();
			// Column 5 contains skull piles, not a second dwarf direction.
			for (boolean upper : new boolean[]{false, true}) {
				int source = upper ? dwarfStatueUpperTile(true) : dwarfStatueLowerTile(true);
				int mirrored = upper ? dwarfStatueUpperTile(false) : dwarfStatueLowerTile(false);
				RectF frame = film.get(source);
				film.add(mirrored, new RectF(frame.right, frame.top, frame.left, frame.bottom));
			}
			return film;
		}

		@Override
		public Image image(int tileX, int tileY) {
			Image icon = super.image(tileX, tileY);
			if (icon != null && icon.width < 0) {
				RectF frame = icon.frame();
				icon.flipHorizontal = true;
				icon.frame(new RectF(frame.right, frame.top, frame.left, frame.bottom));
			}
			return icon;
		}
	}

	/** Replaces the cave statues with inward-facing, two-layer city statues. */
	public static class HuntressCityStatues extends HuntressDwarfStatueTilemap {
		{
			texture = Assets.Environment.CITY_BOSS_SPD40;
			tileW = WIDTH;
			tileH = HEIGHT;
		}

		@Override
		public Tilemap create() {
			Tilemap result = super.create();
			int[] data = new int[tileW * tileH];
			java.util.Arrays.fill(data, -1);
			for (int y : new int[]{5, 7, 9}) {
				data[14 + y * tileW] = dwarfStatueLowerTile(false);
				data[16 + y * tileW] = dwarfStatueLowerTile(true);
			}
			result.map(data, tileW);
			return result;
		}

		@Override
		public String name(int tileX, int tileY) {
			return isDwarfStatueCell(this.tileX + tileX, this.tileY + tileY)
					? Messages.get(CityLevel.class, "statue_name") : null;
		}

		@Override
		public String desc(int tileX, int tileY) {
			return isDwarfStatueCell(this.tileX + tileX, this.tileY + tileY)
					? Messages.get(CityLevel.class, "statue_desc") : null;
		}
	}

	public static class HuntressCityStatueOverhang extends HuntressDwarfStatueTilemap {
		{
			texture = Assets.Environment.CITY_BOSS_SPD40;
			tileW = WIDTH;
			tileH = HEIGHT;
		}

		@Override
		public Tilemap create() {
			Tilemap result = super.create();
			int[] data = new int[tileW * tileH];
			java.util.Arrays.fill(data, -1);
			for (int y : new int[]{5, 7, 9}) {
				data[14 + (y - 1) * tileW] = dwarfStatueUpperTile(false);
				data[16 + (y - 1) * tileW] = dwarfStatueUpperTile(true);
			}
			result.map(data, tileW);
			return result;
		}

		@Override
		public String name(int tileX, int tileY) {
			return isDwarfStatueCell(this.tileX + tileX, this.tileY + tileY)
					? Messages.get(CityLevel.class, "statue_name") : null;
		}

		@Override
		public String desc(int tileX, int tileY) {
			return isDwarfStatueCell(this.tileX + tileX, this.tileY + tileY)
					? Messages.get(CityLevel.class, "statue_desc") : null;
		}
	}

	public static class HuntressCityEntrance extends CavesBossLevel.CityEntrance {
		@Override
		protected int tileVisual(int x, int y, int visual) {
			// Replace the rat bodies with plain city floor, not a hole revealing cave tiles.
			if ((x == 14 || x == 16) && y >= 4 && y <= 9) return x == 14 ? 16 : 20;
			return visual;
		}

		@Override
		public String name(int tileX, int tileY) {
			return approachName(this.tileX + tileX, this.tileY + tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			return approachDesc(this.tileX + tileX, this.tileY + tileY);
		}
	}

	public static class HuntressEntranceOverhang extends CavesBossLevel.EntranceOverhang {
		@Override
		protected boolean hideTile(int x, int y) {
			return (x == 14 || x == 16) && y >= 4 && y <= 9;
		}

		@Override
		public String name(int tileX, int tileY) {
			return approachName(this.tileX + tileX, this.tileY + tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			return approachDesc(this.tileX + tileX, this.tileY + tileY);
		}
	}

	public static class CityFence extends CustomTilemap {
		{ texture = Assets.Environment.CAVES_BOSS; }

		@Override public String name(int tileX, int tileY) {
			if (tileX < 0 || tileX >= tileW || tileY < 0 || tileY >= tileH) return null;
			return Messages.get(CavesBossLevel.class, "gate_name");
		}

		@Override public String desc(int tileX, int tileY) {
			if (tileX < 0 || tileX >= tileW || tileY < 0 || tileY >= tileH) return null;
			Level level = Dungeon.level;
			if (level == null) return null;
			int cell = this.tileX + tileX + (this.tileY + tileY) * level.width();
			if (cell < 0 || cell >= level.length()) return null;
			return CavesBossLevel.gateDescription(level, cell, HuntressBossLevel.class);
		}

		@Override public Tilemap create() {
			Tilemap result = super.create();
			updateState(Dungeon.level);
			return result;
		}

		void updateState(Level level) {
			if (vis == null) return;
			int[] data = new int[tileW];
			for (int i = 0; i < tileW; i++) {
				data[i] = (level.solid[tileX + i + tileY * level.width()] ? 40 : 32) + i;
			}
			vis.map(data, tileW);
		}
	}

	@Override
	protected void createItems() {
		Item darts = contentBuild == null ? null
				: contentBuild.takeLevelObjective(HuntressBossLevel.class, entranceSupplyItemClass());
		int[] cells = entranceSupplyCells(width(), height());
		if (darts != null && darts.quantity() != cells.length) {
			throw new IllegalStateException("Entrance supply count does not match the planned budget");
		}
		for (int cell : cells) {
			drop(darts == null ? createEntranceDart().quantity(1) : darts.quantity() == 1 ? darts : darts.split(1), cell);
		}
		Random.pushGenerator(Random.Long());
		try {
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int cell = safeArrivalCell(null);
				if (cell == -1) cell = entrance();
				for (Item item : bonesItems) drop(item, cell).setHauntedIfCursed().type = Heap.Type.REMAINS;
			}
		} finally {
			Random.popGenerator();
		}
	}

	Item createEntranceDart() {
		return com.watabou.utils.Reflection.newInstance(entranceSupplyItemClass());
	}

	static Class<? extends Item> entranceSupplyItemClass() {
		return BlindingDart.class;
	}

	@Override
	public Actor addRespawner() {
        returnEncounter.ensureNpc();
		return null;
	}

	@Override
	public void playLevelMusic() {
		if (returnEncounter.playMusicIfActive()) return;
		if (state == State.FIGHT) {
			Music.INSTANCE.play(BossHealthBar.isBleeding()
					? Assets.Music.CAVES_BOSS_FINALE : Assets.Music.CAVES_BOSS, true);
		} else if (state == State.WON) {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST,
					CavesLevel.CAVES_TRACK_CHANCES, false);
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST,
					CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.STATUE || tile == Terrain.STATUE_SP) {
			return Messages.get(CityLevel.class, "statue_name");
		} else if (tile == Terrain.REGION_DECO || tile == Terrain.REGION_DECO_ALT) {
			return Messages.get(CavesLevel.class, "region_deco_name");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		if (tile == Terrain.STATUE || tile == Terrain.STATUE_SP) {
			return Messages.get(CityLevel.class, "statue_desc");
		} else if (tile == Terrain.REGION_DECO || tile == Terrain.REGION_DECO_ALT) {
			return Messages.get(CavesLevel.class, "region_deco_desc");
		} else if (tile == Terrain.EXIT) {
			return Messages.get(CityLevel.class, "exit_desc");
		}
		return super.tileDesc(tile);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
        bundle.put("return_blacksmith", returnEncounter);
		bundle.put(STATE, state);
		if (arenaOffset() > 0) bundle.put(CITY_APPROACH_VERSION, CURRENT_CITY_APPROACH_VERSION);
		int total = 0;
		for (Set<Integer> cluster : coverClusters) total += cluster.size();
		int[] cells = new int[total];
		int[] sizes = new int[coverClusters.size()];
		int index = 0;
		for (int i = 0; i < coverClusters.size(); i++) {
			Set<Integer> cluster = coverClusters.get(i);
			sizes[i] = cluster.size();
			for (int cell : cluster) cells[index++] = cell;
		}
		bundle.put(COVER_CLUSTER_CELLS, cells);
		bundle.put(COVER_CLUSTER_SIZES, sizes);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
        if (bundle.contains("return_blacksmith")) {
            returnEncounter = (com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter) bundle.get("return_blacksmith");
            returnEncounter.bind(this);
            returnEncounter.restoreRuntimeLinks();
        }
		state = bundle.contains(STATE) ? bundle.getEnum(STATE, State.class) : State.START;
		if (arenaOffset() > 0 && bundle.getInt(CITY_APPROACH_VERSION) < CURRENT_CITY_APPROACH_VERSION) {
			restoreCityApproach();
		}
		coverClusters = bundle.contains(COVER_CLUSTER_CELLS)
				&& bundle.contains(COVER_CLUSTER_SIZES)
				? restoreCoverClusters(bundle.getIntArray(COVER_CLUSTER_CELLS),
				bundle.getIntArray(COVER_CLUSTER_SIZES))
				: rebuildCoverClustersFromMap();
		for (Mob mob : mobs) {
			if (mob instanceof HuntressBoss) {
				((HuntressBoss) mob).finishLevelRestore(this);
			}
		}
	}

	private void restoreCityApproach() {
		paintCityApproach(state == State.WON);
		customTiles.removeIf(tile -> tile instanceof CavesBossLevel.CityEntrance || tile instanceof CityFence
				|| tile instanceof HuntressCityStatues);
		customWalls.removeIf(tile -> tile instanceof CavesBossLevel.EntranceOverhang
				|| tile instanceof HuntressCityStatueOverhang);
		addCityApproachTiles();
		LevelTransition exit = getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (exit != null) exit.set(EXIT_X - 2, 0, EXIT_X + 2, EXIT_Y);
		buildFlagMaps();
		cleanWalls();

		// Do not lose items or strand actors on the old passable edges that are now real walls.
		Set<Integer> heapCells = new HashSet<>();
		for (Heap heap : heaps.valueList()) heapCells.add(heap.pos);
		for (Heap heap : heaps.valueList()) {
			int cell = relocatedCityCell(heap.pos, heapCells);
			if (cell != heap.pos) {
				heaps.remove(heap.pos);
				heap.pos = cell;
				heaps.put(cell, heap);
				heapCells.add(cell);
			}
		}
		Set<Integer> mobCells = new HashSet<>();
		for (Mob mob : mobs) mobCells.add(mob.pos);
		for (Mob mob : mobs) {
			if (mob.flying && mob.pos >= 0 && mob.pos < length() && !solid[mob.pos]) continue;
			mob.pos = relocatedCityCell(mob.pos, mobCells);
			mobCells.add(mob.pos);
		}
	}

	private int relocatedCityCell(int from, Set<Integer> occupied) {
		if (from < 0 || from >= 13 * width() || passable[from]) return from;
		int closest = from;
		int bestDistance = Integer.MAX_VALUE;
		for (int cell = width(); cell < 12 * width(); cell++) {
			if (!passable[cell] || occupied.contains(cell)) continue;
			int distance = Math.abs(cell % width() - from % width())
					+ Math.abs(cell / width() - from / width());
			if (distance < bestDistance) {
				closest = cell;
				bestDistance = distance;
			}
		}
		return closest;
	}

	private List<Set<Integer>> restoreCoverClusters(int[] cells, int[] sizes) {
		ArrayList<Set<Integer>> restored = new ArrayList<>();
		HashSet<Integer> used = new HashSet<>();
		int index = 0;
		for (int size : sizes) {
			if (size <= 0 || index + size > cells.length) break;
			LinkedHashSet<Integer> cluster = new LinkedHashSet<>();
			boolean valid = true;
			for (int i = 0; i < size; i++) {
				int cell = cells[index++];
				if (!isStoredCoverCell(cell) || used.contains(cell) || !cluster.add(cell)) {
					valid = false;
				}
			}
			if (valid) {
				used.addAll(cluster);
				restored.add(cluster);
			}
		}
		return restored;
	}

	private boolean isStoredCoverCell(int cell) {
		return cell >= 0 && cell < length() && isArenaCell(cell)
				&& !isReservedEncounterCell(cell)
				&& (map[cell] == Terrain.WALL || map[cell] == Terrain.WALL_DECO);
	}

	private List<Set<Integer>> rebuildCoverClustersFromMap() {
		ArrayList<Set<Integer>> rebuilt = new ArrayList<>();
		HashSet<Integer> visited = new HashSet<>();
		for (int start = 0; start < length(); start++) {
			if (visited.contains(start) || !isStoredCoverCell(start)) continue;
			LinkedHashSet<Integer> cluster = new LinkedHashSet<>();
			ArrayList<Integer> pending = new ArrayList<>();
			pending.add(start);
			while (!pending.isEmpty()) {
				int cell = pending.remove(pending.size() - 1);
				if (!visited.add(cell) || !isStoredCoverCell(cell)) continue;
				cluster.add(cell);
				int x = cell % width();
				for (int neighbour : new int[]{cell - width(), cell + width(),
						cell - 1, cell + 1}) {
					if (neighbour < 0 || neighbour >= length()
							|| neighbour == cell - 1 && x == 0
							|| neighbour == cell + 1 && x == width() - 1) continue;
					if (!visited.contains(neighbour) && isStoredCoverCell(neighbour)) {
						pending.add(neighbour);
					}
				}
			}
			if (!cluster.isEmpty()) rebuilt.add(cluster);
		}
		return rebuilt;
	}

	@Override
	public void occupyCell(Char ch) {
		if (ch instanceof HuntressBoss) {
			int plantCell = ch.pos;
			Plant plant = plants.get(plantCell);
			HuntressBoss boss = (HuntressBoss) ch;
			HuntressBoss.WardenBoon boon = HuntressBoss.boonForPlant(plant);
			if (plant != null && boss.phase() == HuntressBoss.Phase.WARDEN
					&& boon != null) {
				bossPlantClaimInProgress = true;
				try {
					uproot(plantCell);
				} finally {
					bossPlantClaimInProgress = false;
				}
				set(plantCell, Terrain.FURROWED_GRASS, this);
				boss.onPlantClaimed(plantCell, boon);
			}
		}

		if (ch == Dungeon.hero && state == State.START && triggersFightAt(ch.pos)) {
			startFight();
		}
		completeOccupyCell(ch);
	}

	@Override
	public void uproot(int pos) {
		boolean removedPlant = plants.get(pos) != null;
		super.uproot(pos);
		if (removedPlant && !bossPlantClaimInProgress) {
			for (Char ch : Actor.chars()) {
				if (ch instanceof HuntressBoss && ch.isAlive()) {
					((HuntressBoss) ch).onPlantRemoved(pos);
				}
			}
		}
	}

	public int selectMarkedPlant(HuntressBoss boss) {
		if (boss == null || boss.pos < 0 || boss.pos >= length()) {
			return -1;
		}
		buildPlantDistanceMap(boss);
		ArrayList<Integer> preferred = new ArrayList<>();
		ArrayList<Integer> fallback = new ArrayList<>();
		for (int cell : plants.keyArray()) {
			int path = PathFinder.distance[cell];
			if (path == Integer.MAX_VALUE || path <= 2 || Actor.findChar(cell) != null) {
				continue;
			}
			fallback.add(cell);
			if (path >= 4 && path <= 8) {
				preferred.add(cell);
			}
		}
		ArrayList<Integer> pool = preferred.isEmpty() ? fallback : preferred;
		return pool.isEmpty() ? -1 : pool.get(Random.Int(pool.size()));
	}

	public boolean hasPlantAt(int cell) {
		return cell >= 0 && cell < length() && plants.get(cell) != null;
	}

	public boolean hasReachablePlant(HuntressBoss boss) {
		if (boss == null || boss.pos < 0 || boss.pos >= length()) {
			return false;
		}
		buildPlantDistanceMap(boss);
		for (int cell : plants.keyArray()) {
			if (PathFinder.distance[cell] != Integer.MAX_VALUE
					&& PathFinder.distance[cell] > 2 && Actor.findChar(cell) == null) {
				return true;
			}
		}
		return false;
	}

	public boolean isMarkedPlantReachable(HuntressBoss boss, int cell) {
		if (boss == null || boss.pos < 0 || boss.pos >= length()
				|| !hasPlantAt(cell) || Actor.findChar(cell) != null) {
			return false;
		}
		buildPlantDistanceMap(boss);
		return PathFinder.distance[cell] != Integer.MAX_VALUE;
	}

	private void buildPlantDistanceMap(HuntressBoss boss) {
		boolean[] plantPassable = passable.clone();
		for (Char ch : Actor.chars()) {
			if (ch != boss && ch.pos >= 0 && ch.pos < plantPassable.length) {
				plantPassable[ch.pos] = false;
			}
		}
		if (Char.hasProp(boss, Char.Property.LARGE)) {
			for (int cell = 0; cell < plantPassable.length; cell++) {
				plantPassable[cell] &= openSpace[cell];
			}
		}
		plantPassable[boss.pos] = true;
		PathFinder.buildDistanceMap(boss.pos, plantPassable);
	}

	void completeOccupyCell(Char ch) {
		super.occupyCell(ch);
	}

	private void startFight() {
		if (state != State.START) {
			return;
		}
		state = State.INTRO;
		sealEncounter();
		Statistics.qualifiedForBossChallengeBadge = true;

		int gate = arenaCell(GATE_X, GATE_Y);

		Heap heap = heaps.get(gate);
		while (heap != null && !heap.isEmpty()) {
			int destination = randomArenaCell(null, gate);
			if (destination == -1) {
				break;
			}
			Heap moved = drop(heap.pickUp(), destination);
			moved.seen = heap.seen;
		}

		Char gateOccupant = Actor.findChar(gate);
		if (gateOccupant != null) {
			int destination = randomArenaCell(gateOccupant, gate);
			if (destination != -1) {
				ScrollOfTeleportation.appear(gateOccupant, destination);
			}
		}
		relocateSafeZoneAllies();

		set(gate, Terrain.WALL, this);
		afterOpeningGateClosed(gate);

		HuntressBoss boss = createOpeningBoss();
		boss.pos = selectBossSpawnCell(Dungeon.hero.pos);
		boss.startEncounter();
		scheduleEncounterMob(boss, 1f);
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero)
				((com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero) mob).sayBoss();
		}

		for (int i = 0; i < HuntressBoss.hawksSpawnedAtFightStart(); i++) {
			spawnHawk(boss);
		}

		state = State.FIGHT;
		startFightMusic();
	}

	private void relocateSafeZoneAllies() {
		for (Mob mob : new ArrayList<>(mobs)) {
			if (mob.alignment != Char.Alignment.ALLY || isArenaCell(mob.pos)) {
				continue;
			}
			int destination = selectEncounterAllyCell(mob);
			if (destination != -1) {
				teleportEncounterAlly(mob, destination);
			}
		}
	}

	protected int selectEncounterAllyCell(Mob ally) {
		return randomArenaCell(ally, Dungeon.hero.pos);
	}

	protected void teleportEncounterAlly(Mob ally, int destination) {
		ScrollOfTeleportation.appear(ally, destination);
	}

	HuntressBoss createOpeningBoss() {
		return new HuntressBoss();
	}

	void afterOpeningGateClosed(int gate) {
		GameScene.updateMap(gate);
		Dungeon.observe();
	}

	void scheduleEncounterMob(Mob mob, float delay) {
		GameScene.add(mob, delay);
	}

	void startFightMusic() {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		});
	}

	void sealEncounter() {
		super.seal();
	}

	public void onWardenPhase(HuntressBoss boss) {
		populateWardenArena(boss);
		for (int i = 0; i < HuntressBoss.hawksSpawnedAtWardenTransition(); i++) {
			spawnHawk(boss);
		}
		startWardenPhaseMusic();
	}

	void startWardenPhaseMusic() {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
			}
		});
	}

	private void spawnHawk(HuntressBoss boss) {
		HuntressBoss.DistractingHawk hawk =
				new HuntressBoss.DistractingHawk(boss.alignment);
		hawk.pos = randomArenaCell(hawk, boss.pos);
		if (hawk.pos == -1) {
			return;
		}
		hawk.aggro(Dungeon.hero);
		scheduleEncounterMob(hawk, 1f);
	}

	public void spawnChallengeHawk(HuntressBoss boss) {
		spawnHawk(boss);
	}

	private void populateWardenArena(HuntressBoss boss) {
		WardenArenaApplication application = applyWardenArenaFeatures(
				boss == null ? Char.Alignment.ENEMY : boss.alignment);
		for (Plant plant : application.plants) {
			submitWardenPlant(plant);
		}
		for (HuntressBoss.HuntressTentacle tentacle : application.tentacles) {
			submitWardenTentacle(tentacle);
		}
		finishWardenArenaUpdate();
	}

	void submitWardenPlant(Plant plant) {
		GameScene.add(plant);
	}

	void submitWardenTentacle(HuntressBoss.HuntressTentacle tentacle) {
		GameScene.add(tentacle, 1f);
	}

	void finishWardenArenaUpdate() {
		GameScene.updateMap();
		Dungeon.observe();
	}

	WardenArenaAllocation populateWardenArenaForTest() {
		return applyWardenArenaFeatures(Char.Alignment.ENEMY).allocation;
	}

	private WardenArenaApplication applyWardenArenaFeatures(
			Char.Alignment huntressAlignment) {
		ArrayList<Integer> legal = vegetationCells();

		Set<Integer> blocked = new HashSet<>();
		for (int cell : legal) {
			if (Actor.findChar(cell) != null || plants.get(cell) != null
					|| heaps.get(cell) != null || isReservedEncounterCell(cell)) {
				blocked.add(cell);
			}
		}
		for (Set<Integer> cluster : coverClusters) {
			blocked.addAll(cluster);
		}
		for (int heapCell : heaps.keyArray()) {
			blocked.add(heapCell);
		}
		for (int plantCell : plants.keyArray()) {
			blocked.add(plantCell);
		}
		for (Char ch : Actor.chars()) {
			blocked.add(ch.pos);
		}

		WardenArenaAllocation allocation =
				allocateWardenArena(legal, blocked);

		for (int cell : allocation.furrowCells) {
			if (map[cell] != Terrain.FURROWED_GRASS) {
				set(cell, terrainForWardenFeature(map[cell], WardenFeature.FURROW), this);
			}
		}

		ArrayList<Plant> newPlants = new ArrayList<>();
		ArrayList<HuntressBoss.HuntressTentacle> newTentacles = new ArrayList<>();
		for (int cell : allocation.plantCells) {
			Random.pushGenerator(Dungeon.seed + cell);
			try {
				int baseTerrain = map[cell];
				Random.Float();
				Plant plant = createWardenArenaPlant(
						cell, arenaSeedClassForCurrentGenerator());
				plants.put(cell, plant);
				set(cell, terrainForWardenFeature(baseTerrain, WardenFeature.PLANT), this);
				newPlants.add(plant);
			} finally {
				Random.popGenerator();
			}
		}
		for (int cell : allocation.tentacleCells) {
			set(cell, terrainForWardenFeature(map[cell], WardenFeature.TENTACLE), this);
			HuntressBoss.HuntressTentacle tentacle =
					new HuntressBoss.HuntressTentacle(huntressAlignment);
			tentacle.pos = cell;
			tentacle.aggro(Dungeon.hero);
			newTentacles.add(tentacle);
		}
		return new WardenArenaApplication(allocation, newPlants, newTentacles);
	}

	protected Plant createWardenArenaPlant(int cell,
			Class<? extends Plant.Seed> seedClass) {
		Plant.Seed seed = com.watabou.utils.Reflection.newInstance(
				seedClass);
		return seed.couch(cell, this);
	}

	public boolean teleportBossAndHero(HuntressBoss boss) {
		return Dungeon.hero != null && teleportBossAndTargetApart(boss, Dungeon.hero);
	}

	public boolean teleportBossAndTargetApart(HuntressBoss boss, Char target) {
		if (boss == null || target == null) {
			return false;
		}
		int previousDistance = distance(boss.pos, target.pos);
		FadeleafDestinations destinations =
				selectRandomFadeleafDestinations(boss, target);
		if (destinations == null) {
			return false;
		}
		int oldBossPos = boss.pos;
		int oldTargetPos = target.pos;
		boolean succeeded = false;
		try {
			boolean bossMoved = teleportFadeleafChar(boss, destinations.bossCell);
			if (bossMoved && boss.pos == destinations.bossCell) {
				boolean targetMoved = teleportFadeleafChar(target, destinations.targetCell);
				succeeded = targetMoved
						&& boss.pos == destinations.bossCell
						&& target.pos == destinations.targetCell
						&& distance(boss.pos, target.pos) > previousDistance;
			}
		} catch (RuntimeException error) {
			succeeded = false;
		}
		if (!succeeded) {
			restoreFadeleafPair(boss, oldBossPos, target, oldTargetPos);
		}
		finishFadeleafTeleportSafely();
		if (succeeded && (boss.pos != destinations.bossCell
				|| target.pos != destinations.targetCell
				|| distance(boss.pos, target.pos) <= previousDistance)) {
			succeeded = false;
		}
		if (!succeeded) {
			restoreFadeleafPair(boss, oldBossPos, target, oldTargetPos);
		}
		return succeeded;
	}

	public int selectHuntressEscapeCell(HuntressBoss boss, Char target) {
		if (boss == null || target == null) {
			return -1;
		}
		ArrayList<Integer> legal = new ArrayList<>();
		ArrayList<Integer> preferredRange = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (!isLegalHuntressEscapeCell(boss, target, cell)) {
				continue;
			}
			legal.add(cell);
			int distance = distance(cell, target.pos);
			if (distance >= 3 && distance <= 5) {
				preferredRange.add(cell);
			}
		}
		if (preferredRange.isEmpty()) {
			return farthestCellFromTarget(legal, target);
		}

		boolean hasBallisticCell = false;
		for (int cell : preferredRange) {
			if (hasProjectileLine(cell, target.pos)) {
				hasBallisticCell = true;
				break;
			}
		}
		int nearestCoverDistance = Integer.MAX_VALUE;
		for (int cell : preferredRange) {
			if (!hasBallisticCell || hasProjectileLine(cell, target.pos)) {
				nearestCoverDistance = Math.min(nearestCoverDistance,
						distanceToNearestCover(cell));
			}
		}
		int farthestTargetDistance = -1;
		for (int cell : preferredRange) {
			if ((!hasBallisticCell || hasProjectileLine(cell, target.pos))
					&& distanceToNearestCover(cell) == nearestCoverDistance) {
				farthestTargetDistance = Math.max(farthestTargetDistance,
						distance(cell, target.pos));
			}
		}
		ArrayList<Integer> finalists = new ArrayList<>();
		for (int cell : preferredRange) {
			if ((!hasBallisticCell || hasProjectileLine(cell, target.pos))
					&& distanceToNearestCover(cell) == nearestCoverDistance
					&& distance(cell, target.pos) == farthestTargetDistance) {
				finalists.add(cell);
			}
		}
		return finalists.isEmpty() ? -1 : Random.element(finalists);
	}

	boolean isLegalHuntressEscapeCell(HuntressBoss boss, Char target, int cell) {
		if (boss == null || target == null || cell < 0 || cell >= length()
				|| !isBasicArenaDestinationCell(cell)
				|| isReservedEncounterCell(cell) || isCoverCell(cell)) {
			return false;
		}
		Char occupant = Actor.findChar(cell);
		return (occupant == null || occupant == boss)
				&& (!Char.hasProp(boss, Char.Property.LARGE) || openSpace[cell])
				&& distance(cell, target.pos) > distance(boss.pos, target.pos);
	}

	public boolean moveHuntressToEscapeCell(HuntressBoss boss, int destination) {
		if (boss == null || destination < 0 || destination >= length()
				|| !isBasicArenaDestinationCell(destination)
				|| isReservedEncounterCell(destination) || isCoverCell(destination)
				|| Actor.findChar(destination) != null
				|| Char.hasProp(boss, Char.Property.LARGE) && !openSpace[destination]) {
			return false;
		}
		int origin = boss.pos;
		boolean succeeded = false;
		try {
			succeeded = teleportFadeleafChar(boss, destination)
					&& boss.pos == destination;
		} catch (RuntimeException error) {
			succeeded = false;
		}
		if (!succeeded) {
			restoreFadeleafPosition(boss, origin);
		}
		finishFadeleafTeleportSafely();
		if (succeeded && boss.pos != destination) {
			succeeded = false;
		}
		if (!succeeded) {
			restoreFadeleafPosition(boss, origin);
		}
		return succeeded;
	}

	private int farthestCellFromTarget(ArrayList<Integer> cells, Char target) {
		int farthest = -1;
		ArrayList<Integer> finalists = new ArrayList<>();
		for (int cell : cells) {
			int candidateDistance = distance(cell, target.pos);
			if (candidateDistance > farthest) {
				farthest = candidateDistance;
				finalists.clear();
			}
			if (candidateDistance == farthest) {
				finalists.add(cell);
			}
		}
		return finalists.isEmpty() ? -1 : Random.element(finalists);
	}

	private boolean hasProjectileLine(int from, int target) {
		return new Ballistica(from, target, Ballistica.PROJECTILE).collisionPos == target;
	}

	private boolean isCoverCell(int cell) {
		for (Set<Integer> cluster : coverClusters) {
			if (cluster.contains(cell)) {
				return true;
			}
		}
		return false;
	}

	private int distanceToNearestCover(int cell) {
		int result = Integer.MAX_VALUE;
		for (Set<Integer> cluster : coverClusters) {
			for (int cover : cluster) {
				result = Math.min(result, distance(cell, cover));
			}
		}
		return result;
	}

	private void restoreFadeleafPair(HuntressBoss boss, int bossPos,
			Char target, int targetPos) {
		restoreFadeleafPosition(target, targetPos);
		restoreFadeleafPosition(boss, bossPos);
	}

	private void restoreFadeleafPosition(Char ch, int origin) {
		if (ch == null) {
			return;
		}
		ch.pos = origin;
		if (ch.sprite != null) {
			try {
				ch.sprite.interruptMotion();
			} catch (RuntimeException ignored) {
				// The actor position is authoritative; visual recovery is best-effort.
			}
			try {
				ch.sprite.place(origin);
			} catch (RuntimeException ignored) {
				// Keep restoring the other actor even if one sprite is unavailable.
			}
		}
	}

	private void finishFadeleafTeleportSafely() {
		try {
			finishFadeleafTeleport();
		} catch (RuntimeException ignored) {
			// Observation is presentation cleanup and cannot change transaction result.
		}
	}

	FadeleafDestinations selectFadeleafDestinations(
			Char boss, Char target, int selection) {
		return selectFadeleafDestinations(boss, target, Integer.valueOf(selection));
	}

	private FadeleafDestinations selectRandomFadeleafDestinations(
			Char boss, Char target) {
		return selectFadeleafDestinations(boss, target, null);
	}

	private FadeleafDestinations selectFadeleafDestinations(
			Char boss, Char target, Integer selection) {
		if (boss == null || target == null) {
			return null;
		}
		ArrayList<Integer> bossCells = fadeleafCellsFor(boss);
		ArrayList<Integer> targetCells = fadeleafCellsFor(target);
		int previousDistance = distance(boss.pos, target.pos);
		int preferredCount = 0;
		int maximumDistance = previousDistance;
		int maximumCount = 0;
		for (int bossCell : bossCells) {
			for (int targetCell : targetCells) {
				int separation = distance(bossCell, targetCell);
				if (separation <= previousDistance) {
					continue;
				}
				if (separation >= PREFERRED_FADELEAF_SEPARATION) {
					preferredCount++;
				}
				if (separation > maximumDistance) {
					maximumDistance = separation;
					maximumCount = 1;
				} else if (separation == maximumDistance) {
					maximumCount++;
				}
			}
		}
		if (preferredCount == 0 && maximumCount == 0) {
			return null;
		}
		int candidateCount = preferredCount > 0 ? preferredCount : maximumCount;
		int chosen = selection == null ? Random.Int(candidateCount)
				: Math.floorMod(selection, candidateCount);
		for (int bossCell : bossCells) {
			for (int targetCell : targetCells) {
				int separation = distance(bossCell, targetCell);
				boolean candidate = preferredCount > 0
						? separation >= PREFERRED_FADELEAF_SEPARATION
						: separation == maximumDistance;
				if (candidate && separation > previousDistance && chosen-- == 0) {
					return new FadeleafDestinations(bossCell, targetCell);
				}
			}
		}
		return null;
	}

	boolean isLegalFadeleafCell(Char ch, int cell) {
		Char occupant = Actor.findChar(cell);
		return isBasicArenaDestinationCell(cell)
				&& (occupant == null || occupant == ch)
				&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell]);
	}

	private ArrayList<Integer> fadeleafCellsFor(Char ch) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell : vegetationCells()) {
			if (isLegalFadeleafCell(ch, cell)) {
				cells.add(cell);
			}
		}
		return cells;
	}

	protected boolean teleportFadeleafChar(Char ch, int destination) {
		ScrollOfTeleportation.appear(ch, destination);
		return ch.pos == destination;
	}

	protected void restoreFadeleafChar(Char ch, int origin) {
		ScrollOfTeleportation.appear(ch, origin);
	}

	protected void finishFadeleafTeleport() {
		Dungeon.observe();
		GameScene.updateFog();
	}

	private int randomArenaCell(Char ch, int oldPos) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell : vegetationCells()) {
			if (!passable[cell] || Actor.findChar(cell) != null
					|| plants.get(cell) != null || distance(cell, oldPos) < 4
					|| (ch != null && Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])) {
				continue;
			}
			candidates.add(cell);
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return randomArenaCell(ch, Dungeon.hero == null ? -1000 : Dungeon.hero.pos);
	}

	@Override
	public int safeArrivalCell(Char ch) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = entrance() + offset;
			if (cell >= 0 && cell < length() && passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])) {
				candidates.add(cell);
			}
		}
		if (!candidates.isEmpty()) {
			return Random.element(candidates);
		}
		return passable[entrance()] && Actor.findChar(entrance()) == null
				&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[entrance()])
				? entrance() : -1;
	}

	@Override
	public int unblessedAnkhSafeRespawnCell(Char ch) {
        if (returnEncounter.active()) return resurrectionCell(ch);
		return state == State.START ? safeArrivalCell(ch) : -1;
	}

	@Override
	public void onSealedResurrectionReset() {
		int leftSupply = arenaCell(ENTRANCE_X - 2, ENTRANCE_Y - 2);
		int rightSupply = arenaCell(ENTRANCE_X + 2, ENTRANCE_Y - 2);
		for (int cell : new int[]{leftSupply, rightSupply}) {
			Heap heap = heaps.get(cell);
			if (heap == null || heap.type != Heap.Type.HEAP) {
				continue;
			}
			for (Item item : heap.items.toArray(new Item[0])) {
				if (item.getClass() == entranceSupplyItemClass()) {
					heap.items.remove(item);
				}
			}
			if (heap.items.isEmpty()) {
				heap.destroy(this);
			}
		}
	}

	@Override
	public boolean shouldResetForSafeArrival() {
		return locked && state != State.WON;
	}

	public void onBossDefeated() {
		state = State.WON;
		runWithoutEncounterCounting(() -> {
			for (Mob mob : new ArrayList<>(mobs)) {
				if (mob instanceof HuntressBoss.DistractingHawk
						|| mob instanceof HuntressBoss.HuntressTentacle) {
					mob.die(null);
				}
			}
		});
		super.unseal();
		int gate = arenaCell(GATE_X, GATE_Y);
		set(gate, Terrain.EMPTY, this);
		GameScene.updateMap(gate);
		if (arenaOffset() > 0) {
			for (int x = CITY_GATE.left; x < CITY_GATE.right; x++) {
				int cell = x + CITY_GATE.top * width();
				set(cell, Terrain.EMPTY, this);
				GameScene.updateMap(cell);
			}
			for (CustomTilemap tile : customTiles) {
				if (tile instanceof CityFence) ((CityFence) tile).updateState(this);
			}
		}
		Dungeon.observe();

        returnEncounter.ensureNpc();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(3f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST,
								CavesLevel.CAVES_TRACK_CHANCES, false);
					}
				});
			}
		});
	}

	static void runWithoutEncounterCounting(Runnable cleanup) {
		boolean previousSkipCountingEncounters = Bestiary.skipCountingEncounters;
		Bestiary.skipCountingEncounters = true;
		try {
			cleanup.run();
		} finally {
			Bestiary.skipCountingEncounters = previousSkipCountingEncounters;
		}
	}

	State state() {
		return state;
	}

	int triggerCell() {
		return arenaCell(TRIGGER_X, TRIGGER_Y);
	}

	boolean triggersFightAt(int cell) {
		return isArenaCell(cell) && cell / width() <= TRIGGER_Y + arenaOffset();
	}

	boolean isArenaCell(int cell) {
		return isArenaCell(cell, width(), length(), arenaOffset());
	}

	private static boolean isArenaCell(int cell, int width, int length, int offset) {
		if (cell < 0 || cell >= length) {
			return false;
		}
		int x = cell % width;
		int y = cell / width - offset;
		return x >= ARENA.left && x < ARENA.right
				&& y >= ARENA.top && y < ARENA.bottom;
	}

	ArrayList<Integer> vegetationCells() {
		return vegetationCells(map, this::isArenaCell, this::isReservedEncounterCell,
				cell -> distance(cell, triggerCell()) > 2 && distance(cell, exit()) > 2);
	}

	private static ArrayList<Integer> vegetationCells(int[] map, IntPredicate arena,
			IntPredicate reserved, IntPredicate distant) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i = 0; i < map.length; i++) {
			if (!arena.test(i)
					|| (Terrain.flags[map[i]] & Terrain.PASSABLE) == 0
					|| !isLegalVegetationTerrain(map[i])
					|| reserved.test(i)) {
				continue;
			}
			if (!distant.test(i)) {
				continue;
			}
			cells.add(i);
		}
		return cells;
	}
}
