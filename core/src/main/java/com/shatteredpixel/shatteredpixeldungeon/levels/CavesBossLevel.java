/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithArena;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PylonSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;

public class CavesBossLevel extends Level implements com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithArena {

    private static final String ORDINARY_BOSS_COMPLETED = "ordinary_boss_completed";
    private boolean ordinaryBossCompleted;
    private com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter returnEncounter =
            new com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter(this);

    @Override public Level level() { return this; }
    @Override public com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter blacksmithEncounter() { return returnEncounter; }
    @Override public boolean ordinaryBossDefeated() {
        // Old saves only recorded the open gate, which may since have grown grass.
        int cell = gate.left + gate.top * width();
        if (returnEncounter.phase() != com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter.AVAILABLE
                || map != null && cell >= 0 && cell < map.length
                && (Terrain.flags[map[cell]] & (Terrain.PASSABLE | Terrain.SOLID)) == Terrain.PASSABLE) {
            ordinaryBossCompleted = true;
        }
        return ordinaryBossCompleted;
    }
    @Override public boolean containsCombatCell(int cell) {
        if (cell < 0 || cell >= length()) return false;
        int x = cell % width(), y = cell / width();
        return x >= diggableArea.left && x < diggableArea.right && y >= diggableArea.top && y < diggableArea.bottom;
    }
    @Override public int safeArrivalCell() { return 16 + 36 * width(); }
    @Override public void lockReturnArena() {
        super.reseal();
        if (customArenaVisuals != null) customArenaVisuals.updateState();
    }
    @Override public void unlockReturnArena() {
        super.reunseal();
        if (customArenaVisuals != null) customArenaVisuals.updateState();
    }
    @Override public int unblessedAnkhSafeRespawnCell(Char ch) {
        return returnEncounter.active() ? resurrectionCell(ch) : super.unblessedAnkhSafeRespawnCell(ch);
    }
    @Override public Rect ironGate() { return gate; }
    @Override public int[] returnGateCells() {
        int[] cells = new int[gate.width()];
        for (int i = 0; i < cells.length; i++) cells[i] = gate.left + i + gate.top * width();
        return cells;
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(ORDINARY_BOSS_COMPLETED, ordinaryBossDefeated());
        bundle.put("return_blacksmith", returnEncounter);
    }

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	@Override
	public void playLevelMusic() {

		if (returnEncounter.playMusicIfActive()) return;
		if (locked){
			if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		//if wall isn't broken
		} else if (map[14 + 13*width()] == Terrain.CUSTOM_DECO){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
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

	private static int WIDTH = 33;
	private static int HEIGHT = 42;

	public static Rect diggableArea = new Rect(2, 11, 31, 40);
	public static Rect mainArena = new Rect(5, 14, 28, 37);
	public static Rect gate = new Rect(14, 13, 19, 14);

	static String gateDescription(Level level, int cell, Class<? extends Level> ordinaryBoss) {
		if (level instanceof BlacksmithArena) {
			BlacksmithEncounter encounter = ((BlacksmithArena) level).blacksmithEncounter();
			if (encounter.active()) return Messages.get(CavesBossLevel.class, "gate_desc_blacksmith");
			if (encounter.phase() == BlacksmithEncounter.COMPLETED) {
				return Messages.get(CavesBossLevel.class, "gate_desc_blacksmith_broken");
			}
		}
		return Messages.get(ordinaryBoss, level.solid[cell] ? "gate_desc" : "gate_desc_broken");
	}
	public static int[] pylonPositions = new int[]{ 4 + 13*WIDTH, 28 + 13*WIDTH, 4 + 37*WIDTH, 28 + 37*WIDTH };

	private ArenaVisuals customArenaVisuals;

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		buildArena(map, width, height, Dungeon.challenges, null);

		buildEntrance();
		buildCorners();

		new CavesPainter().paint(this, null);

		buildExit(map, width());

		int exitCell = 16 + 2*width();
		LevelTransition exit = new LevelTransition(this, exitCell, LevelTransition.Type.REGULAR_EXIT);
		exit.set(14, 0, 18, 2);
		transitions.add(exit);

		CustomTilemap customVisuals = new CityEntrance();
		customVisuals.setRect(0, 0, width(), 11);
		customTiles.add(customVisuals);

		customVisuals = new EntranceTerrain();
		customVisuals.setRect(WIDTH/2-2, 0, 5, 11);
		customTerrain.add(customVisuals);

		customVisuals = new EntranceOverhang();
		customVisuals.setRect(0, 0, width(), 11);
		customWalls.add(customVisuals);

		customVisuals = customArenaVisuals = new ArenaVisuals();
		customVisuals.setRect(0, 12, width(), 27);
		customTiles.add(customVisuals);

		//ensures that all pylons can be reached without stepping over water or wires
		boolean[] pass = new boolean[length];
		for (int i = 0; i < length; i++){
			pass[i] = map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_SP || map[i] == Terrain.EMPTY_DECO;
		}
		PathFinder.buildDistanceMap(16 + 25*width(), pass);
		for (int i : pylonPositions){
			if (PathFinder.distance[i] == Integer.MAX_VALUE){
				return false;
			}
		}
		return true;

	}
	/**
	 * Builds the fixed 33x42 boss geometry using only caller-owned state.
	 * The supplied stream advances through every build attempt, including failures.
	 * Transition bounds and all live objects remain the caller's responsibility.
	 * Callbacks run before connectivity validation; discard their results on failure.
	 */
	public static boolean build(int[] map, int width, int height, int challenges,
			java.util.Random rng, java.util.function.BiConsumer<Integer, LevelTransition.Type> transition) {
		if (map == null || width != WIDTH || height != HEIGHT || map.length != width * height
				|| rng == null || transition == null) {
			throw new IllegalArgumentException("Expected a 33x42 map, explicit RNG and transition callback");
		}
		java.util.Arrays.fill(map, Terrain.WALL);
		buildArena(map, width, height, challenges, rng);
		buildEntrance(map, width, rng, transition);
		buildCorners(map, width, rng);

		// RegularPainter owns one child stream for decoration, not the common stream.
		java.util.Random decoration = Random.seeded(rng.nextLong());
		CavesPainter.decorate(map, width, 15, new ArrayList<>(), cell -> {}, decoration);
		CavesPainter.generateGold(map, width, decoration);
		buildExit(map, width);
		transition.accept(16 + 2 * width, LevelTransition.Type.REGULAR_EXIT);

		boolean[] pass = new boolean[map.length];
		for (int i = 0; i < map.length; i++) {
			pass[i] = map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_SP || map[i] == Terrain.EMPTY_DECO;
		}
		int[] distance = new int[map.length];
		PathFinder.buildDistanceMap(16 + 25 * width, pass, width, distance, new int[map.length]);
		for (int cell : pylonPositions) {
			if (distance[cell] == Integer.MAX_VALUE) return false;
		}
		return true;
	}

	private static void buildArena(int[] map, int width, int height, int challenges, java.util.Random rng) {
		Painter.fill(map, width, gate.left, gate.top, gate.width(), gate.height(), Terrain.CUSTOM_DECO);

		//set up main boss arena
		Painter.fillEllipse(map, width, mainArena.left, mainArena.top, mainArena.width(), mainArena.height(), Terrain.EMPTY);

		boolean[] patch = Patch.generate( width, height-14, 0.15f, 2, true, rng );
		for (int i= 14*width; i < map.length; i++) {
			if (map[i] == Terrain.EMPTY) {
				if (patch[i - 14*width]){
					map[i] = Terrain.WATER;
				} else if (Random.Int((challenges & Challenges.STRONGER_BOSSES) != 0 ? 4 : 8, rng) == 0){
					map[i] = Terrain.INACTIVE_TRAP;
				}
			}
		}

	}

	private static void buildExit(int[] map, int width) {
		//setup exit area above main boss arena
		Painter.fill(map, width, 0, 3, width, 4, Terrain.CHASM);
		Painter.fill(map, width, 6, 7, 21, 1, Terrain.CHASM);
		Painter.fill(map, width, 9, 3, 1, 6, Terrain.REGION_DECO_ALT);
		Painter.fill(map, width, 23, 3, 1, 6, Terrain.REGION_DECO_ALT);
		Painter.fill(map, width, 10, 8, 13, 1, Terrain.CHASM);
		Painter.fill(map, width, 12, 9, 9, 1, Terrain.CHASM);
		Painter.fill(map, width, 13, 10, 7, 1, Terrain.CHASM);
		Painter.fill(map, width, 14, 3, 5, 10, Terrain.EMPTY);

		//fill in special floor, statues, and exits
		Painter.fill(map, width, 15, 2, 3, 3, Terrain.EMPTY_SP);
		Painter.fill(map, width, 15, 5, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, 15, 7, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, 15, 9, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, 16, 5, 1, 6, Terrain.EMPTY_SP);
		Painter.fill(map, width, 15, 0, 3, 3, Terrain.EXIT);

	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
        ordinaryBossCompleted = bundle.getBoolean(ORDINARY_BOSS_COMPLETED);

        if (bundle.contains("return_blacksmith")) {
            returnEncounter = (com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter) bundle.get("return_blacksmith");
            returnEncounter.bind(this);
            returnEncounter.restoreRuntimeLinks();
        }

		for (CustomTilemap c : customTiles){
			if (c instanceof ArenaVisuals){
				customArenaVisuals = (ArenaVisuals) c;
			}
		}
	}

	@Override
	protected void createMobs() {
		for (int i : pylonPositions) {
			Pylon pylon = new Pylon();
			pylon.pos = i;
			mobs.add(pylon);
		}
	}

	@Override
	public Actor addRespawner() {

        returnEncounter.ensureNpc();
		return null;
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public boolean setCellToWater(boolean includeTraps, int cell) {
		for (int i : pylonPositions){
			if (Dungeon.level.distance(cell, i) <= 1){
				return false;
			}
		}

		return super.setCellToWater(includeTraps, cell);
	}

	@Override
	public boolean invalidHeroPos(int tile) {
		//hero cannot be above gate, or above arena, when gate is closed
		if (map[gate.left + gate.top*width()] == Terrain.CUSTOM_DECO){
			Point p = cellToPoint(tile);
			if (p.y < diggableArea.top){
				return true;
			} else if (p.y < gate.bottom && p.x >= gate.left && p.x < gate.right){
				return true;
			}
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell(Char ch) {
		//seal the level when the hero moves near to a pylon, the level isn't already sealed, and the gate hasn't been destroyed
		int gatePos = pointToCell(new Point(gate.left, gate.top));
		if (ch == Dungeon.hero && !locked && solid[gatePos]){
			for (int pos : pylonPositions){
				if (Dungeon.level.distance(ch.pos, pos) <= 3){
					seal();
					break;
				}
			}
		}

		super.occupyCell(ch);
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;

		int entrance = entrance();
		set( entrance, Terrain.WALL );

		Heap heap = Dungeon.level.heaps.get( entrance );
		while (heap != null && !heap.isEmpty()) {
			int n;
			do {
				n = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
			} while (!Dungeon.level.passable[n]);
			Heap dropped = Dungeon.level.drop(heap.pickUp(), n);
			dropped.seen = heap.seen;
		}

		Char ch = Actor.findChar( entrance );
		if (ch != null) {
			int n;
			do {
				n = entrance + PathFinder.NEIGHBOURS8[Random.Int( 8 )];
			} while (!Dungeon.level.passable[n]);
			ch.pos = n;
			ch.sprite.place(n);
		}

		GameScene.updateMap( entrance );
		Dungeon.observe();

		CellEmitter.get( entrance ).start( Speck.factory( Speck.ROCK ), 0.07f, 10 );
		PixelScene.shake( 3, 0.7f );
		Sample.INSTANCE.play( Assets.Sounds.ROCKS );

		DM300 boss = new DM300();
		boss.state = boss.WANDERING;
		do {
			boss.pos = pointToCell(Random.element(mainArena.getPoints()));
		} while (!openSpace[boss.pos] || map[boss.pos] == Terrain.EMPTY_SP || Actor.findChar(boss.pos) != null);
		GameScene.add( boss );

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		});

	}

	@Override
	public void unseal() {
		super.unseal();
        ordinaryBossCompleted = true;

        if (blobs.get(PylonEnergy.class) != null) blobs.get(PylonEnergy.class).fullyClear();

		set( entrance(), Terrain.ENTRANCE );
		int i = gate.top*width();
		for (int j = gate.left; j < gate.right; j++){
			set( i+j, Terrain.EMPTY );
			if (Dungeon.level.heroFOV[i+j]){
				CellEmitter.get(i+j).burst(BlastParticle.FACTORY, 10);
			}
		}
		GameScene.updateMap();

		if (customArenaVisuals != null) customArenaVisuals.updateState();

        returnEncounter.ensureNpc();

		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});

	}

	public void activatePylon(){
		ArrayList<Pylon> pylons = new ArrayList<>();
		for (Mob m : mobs){
			if (m instanceof Pylon && m.alignment == Char.Alignment.NEUTRAL){
				pylons.add((Pylon) m);
			}
		}

		if (pylons.size() == 1){
			pylons.get(0).activate();
		} else if (!pylons.isEmpty()) {
			Pylon closest = null;
			for (Pylon p : pylons){
				if (closest == null || trueDistance(p.pos, Dungeon.hero.pos) < trueDistance(closest.pos, Dungeon.hero.pos)){
					closest = p;
				}
			}
			pylons.remove(closest);
			Random.element(pylons).activate();
		}

		for( int i = (mainArena.top-1)*width; i <length; i++){
			if (map[i] == Terrain.INACTIVE_TRAP || map[i] == Terrain.WATER || map[i] == Terrain.CUSTOM_DECO){
				GameScene.add(Blob.seed(i, 1, PylonEnergy.class));
			}
		}

	}

	public void eliminatePylon(){
		if (customArenaVisuals != null) customArenaVisuals.updateState();
		int pylonsRemaining = 0;
		for (Mob m : mobs){
			if (m instanceof DM300){
				((DM300) m).loseSupercharge();
				PylonEnergy.energySourceSprite = m.sprite;
			} else if (m instanceof Pylon){
				pylonsRemaining++;
			}
		}
		int finalPylonsRemaining = 2;
		if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
			finalPylonsRemaining = 1;
			if(Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
				finalPylonsRemaining = 0;
			}
		}
		if (pylonsRemaining > finalPylonsRemaining) {
			blobs.get(PylonEnergy.class).fullyClear();
		}
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.GRASS:
				return Messages.get(CavesLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CavesLevel.class, "high_grass_name");
			case Terrain.WATER:
				return Messages.get(CavesLevel.class, "water_name");
			case Terrain.STATUE:
				//city statues are used
				return Messages.get(CityLevel.class, "statue_name");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CavesLevel.class, "region_deco_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return super.tileDesc( tile ) + "\n\n" + Messages.get(CavesBossLevel.class, "water_desc");
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(CavesLevel.class, "entrance_desc");
			case Terrain.EXIT:
				//city exit is used
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.HIGH_GRASS:
				return Messages.get(CavesLevel.class, "high_grass_desc");
			case Terrain.WALL_DECO:
				return Messages.get(CavesLevel.class, "wall_deco_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(CavesLevel.class, "bookshelf_desc");
			//city statues are used
			case Terrain.STATUE:
				return Messages.get(CityLevel.class, "statue_desc");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CavesLevel.class, "region_deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	/**
	 * semi-randomized setup for entrance and corners
	 */

	private static final short n = -1; //used when a tile shouldn't be changed
	private static final short W = Terrain.WALL;
	private static final short e = Terrain.EMPTY;
	private static final short s = Terrain.EMPTY_SP;

	private static short[] entrance1 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, W, e, W, W,
			n, n, n, W, W, e, W, W,
			n, n, W, W, e, e, e, e,
			n, n, e, e, e, W, W, e,
			n, n, W, W, e, W, e, e,
			n, n, W, W, e, e, e, e
	};

	private static short[] entrance2 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, e, e, e,
			n, n, n, W, e, W, W, e,
			n, n, n, e, e, e, e, e,
			n, n, e, W, e, W, W, e,
			n, n, e, W, e, W, e, e,
			n, n, e, e, e, e, e, e
	};

	private static short[] entrance3 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, n,
			n, n, n, W, W, e, W, W,
			n, n, n, W, W, e, W, W,
			n, n, n, e, e, e, e, e,
			n, n, n, W, W, e, W, e,
			n, n, n, W, W, e, e, e
	};

	private static short[] entrance4 = {
			n, n, n, n, n, n, n, n,
			n, n, n, n, n, n, n, e,
			n, n, n, n, n, n, W, e,
			n, n, n, n, n, W, W, e,
			n, n, n, n, W, W, W, e,
			n, n, n, W, W, W, W, e,
			n, n, W, W, W, W, e, e,
			n, e, e, e, e, e, e, e
	};

	private static short[][] entranceVariants = {
			entrance1,
			entrance2,
			entrance3,
			entrance4
	};

	private void buildEntrance(){
		buildEntrance(map, width(), null, (cell, type) -> transitions.add(new LevelTransition(this, cell, type)));
	}

	private static void buildEntrance(int[] map, int width, java.util.Random rng,
			java.util.function.BiConsumer<Integer, LevelTransition.Type> transition) {
		int entrance = 16 + 25*width;

		//entrance area
		int NW = entrance - 7 - 7*width;
		int NE = entrance + 7 - 7*width;
		int SE = entrance + 7 + 7*width;
		int SW = entrance - 7 + 7*width;

		short[] entranceTiles = entranceVariants[Random.Int(entranceVariants.length, rng)];
		for (int i = 0; i < entranceTiles.length; i++){
			if (i % 8 == 0 && i != 0){
				NW += (width - 8);
				NE += (width + 8);
				SE -= (width - 8);
				SW -= (width + 8);
			}

			if (entranceTiles[i] != n) map[NW] = map[NE] = map[SE] = map[SW] = entranceTiles[i];
			NW++; NE--; SW++; SE--;
		}

		map[entrance] = Terrain.ENTRANCE;
		transition.accept(entrance, LevelTransition.Type.REGULAR_ENTRANCE);
	}

	private static short[] corner1 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, e, e, e, W, W, W,
			W, s, s, s, W, W, e, e, W, W,
			W, s, s, s, W, W, W, e, e, W,
			W, e, W, W, W, W, W, W, e, n,
			W, e, W, W, W, W, W, n, n, n,
			W, e, e, W, W, W, n, n, n, n,
			W, W, e, e, W, n, n, n, n, n,
			W, W, W, e, e, n, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[] corner2 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, e, e, W,
			W, s, s, s, W, W, W, W, e, e,
			W, W, e, W, W, W, W, W, W, e,
			W, W, e, W, W, W, W, n, n, n,
			W, W, e, W, W, W, n, n, n, n,
			W, W, e, W, W, n, n, n, n, n,
			W, W, e, e, W, n, n, n, n, n,
			W, W, W, e, e, n, n, n, n, n,
	};

	private static short[] corner3 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, e, W, W,
			W, s, s, s, W, W, W, e, W, W,
			W, W, e, W, W, W, W, e, W, n,
			W, W, e, W, W, W, W, e, e, n,
			W, W, e, W, W, W, n, n, n, n,
			W, W, e, e, e, e, n, n, n, n,
			W, W, W, W, W, e, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[] corner4 = {
			W, W, W, W, W, W, W, W, W, W,
			W, s, s, s, W, W, W, W, W, W,
			W, s, s, s, e, e, e, W, W, W,
			W, s, s, s, W, W, e, W, W, W,
			W, W, e, W, W, W, e, W, W, n,
			W, W, e, W, W, W, e, e, n, n,
			W, W, e, e, e, e, e, n, n, n,
			W, W, W, W, W, e, n, n, n, n,
			W, W, W, W, W, n, n, n, n, n,
			W, W, W, W, n, n, n, n, n, n,
	};

	private static short[][] cornerVariants = {
			corner1,
			corner2,
			corner3,
			corner4
	};

	private void buildCorners(){
		buildCorners(map, width(), null);
	}

	private static void buildCorners(int[] map, int width, java.util.Random rng) {
		int NW = 2 + 11*width;
		int NE = 30 + 11*width;
		int SE = 30 + 39*width;
		int SW = 2 + 39*width;

		short[] cornerTiles = cornerVariants[Random.Int(cornerVariants.length, rng)];
		for(int i = 0; i < cornerTiles.length; i++){
			if (i % 10 == 0 && i != 0){
				NW += (width - 10);
				NE += (width + 10);
				SE -= (width - 10);
				SW -= (width + 10);
			}

			if (cornerTiles[i] != n) map[NW] = map[NE] = map[SE] = map[SW] = cornerTiles[i];
			NW++; NE--; SW++; SE--;
		}
	}

	/**
	 * Visual Effects
	 */

	public static class CityEntrance extends CustomTilemap{

		{
			texture = Assets.Environment.CAVES_BOSS_SPD40;
		}

		private static short[] entryWay = new short[]{
				-1,  7,  7,  7, -1,
				-1,  1,  2,  3, -1,
				 8,  1,  2,  3, 12,
				16,  9, 10, 11, 20,
				16, 16, 22, 20, 20,
				16, 17, 18, 19, 20,
				16, 16, 18, 20, 20,
				16, 17, 18, 19, 20,
				16, 16, 18, 20, 20,
				16, 17, 18, 19, 20,
				24, 25, 26, 27, 28
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			int entryPos = 0;
			for (int i = 0; i < data.length; i++){

				//override the entryway
				if (i % tileW == tileW/2 - 2){
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i] = entryWay[entryPos++];

				//otherwise check if we are on row 2 or 3, in which case we need to override walls
				} else {
					if (i / tileW == 2) {
						data[i] = 13;
					} else if (i / tileW == 3) {
						//except on two columns specifically, where we have metal structures
						if (i % tileW == tileW/2 - 7 || i % tileW == tileW/2 + 7){
							data[i] = -1;
						} else {
							data[i] = 21;
						}
					} else {
						data[i] = -1;
					}
				}
			}
			for (int y = 0; y < tileH; y++) {
				for (int x = 0; x < tileW; x++) {
					data[x + y*tileW] = tileVisual(x, y, data[x + y*tileW]);
				}
			}
			v.map( data, tileW );
			return v;
		}

		protected boolean hideTile(int x, int y) {
			return false;
		}

		protected int tileVisual(int x, int y, int visual) {
			return hideTile(x, y) ? -1 : visual;
		}

	}

	/** The new entrance rail details sit between the floor and the overhang. */
	public static class EntranceTerrain extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_BOSS_SPD40;
		}

		private static final short[] entryWay = new short[]{
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
				 8, -1, -1, -1, 12,
				30, -1, -1, -1, 31,
				-1, -1, -1, -1, -1,
				-1, 17, -1, 19, -1,
				-1, -1, -1, -1, -1,
				-1, 17, -1, 19, -1,
				-1, -1, -1, -1, -1,
				-1, 17, -1, 19, -1,
				-1, -1, -1, -1, -1
		};

		static int tileAt(int x, int y) {
			return entryWay[x + 5*y];
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW * tileH];
			for (int i = 0; i < data.length; i++) {
				data[i] = tileAt(i % tileW, i / tileW);
			}
			v.map(data, tileW);
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			return null;
		}
	}

	public static class EntranceOverhang extends CustomTilemap{

		{
			texture = Assets.Environment.CAVES_BOSS_SPD40;
		}

		private static short[] entryWay = new short[]{
				 0,  7,  7,  7,  4,
				 0, 15, 15, 15,  4,
				-1, 23, 23, 23, -1,
				-1, -1, -1, -1, -1,
				-1,  6, -1, 14, -1,
				-1, -1, -1, -1, -1,
				-1,  6, -1, 14, -1,
				-1, -1, -1, -1, -1,
				-1,  6, -1, 14, -1,
				-1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			int entryPos = 0;
			for (int i = 0; i < data.length; i++){

				//copy over this row of the entryway
				if (i % tileW == tileW/2 - 2){
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i++] = entryWay[entryPos++];
					data[i] = entryWay[entryPos++];
				} else {
					data[i] = -1;
				}
			}
			for (int y = 0; y < tileH; y++) {
				for (int x = 0; x < tileW; x++) {
					if (hideTile(x, y)) data[x + y*tileW] = -1;
				}
			}
			v.map( data, tileW );
			return v;
		}

		protected boolean hideTile(int x, int y) {
			return false;
		}

	}

	public static class ArenaVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_BOSS_SPD40;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			updateState( );

			return v;
		}

		public void updateState( ){
			if (vis != null){
				int[] data = new int[tileW*tileH];
				int j = Dungeon.level.width() * tileY;
				for (int i = 0; i < data.length; i++){

					if (Dungeon.level.map[j] == Terrain.EMPTY_SP) {
						for (int k : pylonPositions) {
							if (k == j) {
								if (Dungeon.level.locked
										&& !(Actor.findChar(k) instanceof Pylon)) {
									data[i] = 38;
								} else {
									data[i] = -1;
								}
							} else if (Dungeon.level.adjacent(k, j)) {
								int w = Dungeon.level.width;
								data[i] = 54 + (j % w + 8 * (j / w)) - (k % w + 8 * (k / w));
							}
						}
					} else if (Dungeon.level.map[j] == Terrain.INACTIVE_TRAP){
						data[i] = 37;
					} else if (gate.inside(Dungeon.level.cellToPoint(j))){
						int idx = Dungeon.level.solid[j] ? 40 : 32;
						data[i++] = idx++;
						data[i++] = idx++;
						data[i++] = idx++;
						data[i++] = idx++;
						data[i] = idx;
						j += 4;
					} else {
						data[i] = -1;
					}

					j++;
				}
				vis.map(data, tileW);
			}
		}

		@Override
		public String name(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			if (Dungeon.level.map[i] == Terrain.INACTIVE_TRAP){
				return Messages.get(CavesBossLevel.class, "wires_name");
			} else if (gate.inside(Dungeon.level.cellToPoint(i))){
				return Messages.get(CavesBossLevel.class, "gate_name");
			}

			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			if (Dungeon.level.map[i] == Terrain.INACTIVE_TRAP){
				return Messages.get(CavesBossLevel.class, "wires_desc");
			} else if (gate.inside(Dungeon.level.cellToPoint(i))){
				return gateDescription(Dungeon.level, i, CavesBossLevel.class);
			}
			return super.desc(tileX, tileY);
		}

		@Override
		public Image image(int tileX, int tileY) {
			int i = tileX + tileW*(tileY + this.tileY);
			for (int k : pylonPositions){
				if (Dungeon.level.distance(i, k) <= 1){
					return null;
				}
			}

			return super.image(tileX, tileY);

		}
	}

	public static class PylonEnergy extends Blob {

		@Override
		protected void evolve() {
			for (int cell = 0; cell < Dungeon.level.length(); cell++) {
				if (Dungeon.level.insideMap(cell)) {
					off[cell] = cur[cell];

					//instantly spreads to water cells
					if (off[cell] == 0 && Dungeon.level.water[cell]){
						off[cell]++;
					}

					volume += off[cell];

					if (off[cell] > 0){

						Char ch = Actor.findChar(cell);
						if (ch != null && !(ch instanceof DM300) && !ch.flying) {
							if (ch instanceof Mob){
								//incredibly specific but I'll 100% get a bug report in a year if I don't add this
								Buff.prolong(ch, Trap.HazardAssistTracker.class, Trap.HazardAssistTracker.DURATION);
							}

							Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );
							ch.damage( Random.NormalIntRange(6, 12), new Electricity(), DamageTag.PHYSICAL, DamageTag.ELECTRIC);
							ch.sprite.flash();

							if (ch == Dungeon.hero){
								if (energySourceSprite != null && energySourceSprite instanceof PylonSprite){
									//took damage while DM-300 was supercharged
									Statistics.qualifiedForBossChallengeBadge = false;
								}
								Statistics.bossScores[2] -= 200;
								if ( !ch.isAlive()) {
									Dungeon.fail(DM300.class);
									GLog.n(Messages.get(Electricity.class, "ondeath"));
								}
							}
						}
					}
				}
			}
		}

		@Override
		public void fullyClear() {
			super.fullyClear();
			energySourceSprite = null;
		}

		private static CharSprite energySourceSprite = null;

		private static Emitter.Factory DIRECTED_SPARKS = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				if (energySourceSprite == null){
					for (Char c : Actor.chars()){
						if (c instanceof Pylon && c.alignment != Char.Alignment.NEUTRAL){
							energySourceSprite = c.sprite;
							break;
						} else if (c instanceof DM300){
							energySourceSprite = c.sprite;
						}
					}
					if (energySourceSprite == null){
						return;
					}
				}

				float dist = (float)Math.max( Math.abs(energySourceSprite.x - x), Math.abs(energySourceSprite.y - y) );
				dist = GameMath.gate(0, dist-40, 320);
				//more sparks closer up
				if (Random.Float(360) > dist) {

					SparkParticle s = ((SparkParticle) emitter.recycle(SparkParticle.class));
					s.resetAttracting(x, y, energySourceSprite);
				}
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		@Override
		public String tileDesc() {
			return Messages.get(CavesBossLevel.class, "energy_desc");
		}

		@Override
		public void use( BlobEmitter emitter ) {
			super.use( emitter );
			energySourceSprite = null;
			emitter.pour(DIRECTED_SPARKS, 0.08f);
		}

	}
}
