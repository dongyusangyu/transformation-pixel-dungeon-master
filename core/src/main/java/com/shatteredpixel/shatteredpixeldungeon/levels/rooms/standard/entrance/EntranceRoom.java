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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.GuidePage;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.CircleWallEntranceRoom;
import com.watabou.utils.Point;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ToIntFunction;
import java.util.function.Supplier;

public class EntranceRoom extends StandardRoom {
	
	



	public void paint(Level level) {
		paintTransition(this, level,
				() -> paintEmpty(this, level),
				cell -> level.findMob(cell) == null, Terrain.ENTRANCE, false, false,
				cell -> publishEntrance(level, this, cell));
	}

	public void paint(int[] map, int width, int depth, long depthSeed,
			boolean introRead, boolean searchingFound, boolean intro, java.util.Random source,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition,
			BiConsumer<Integer, String> guide) {
		paint(this, map, width, depth, depthSeed, introRead, searchingFound, intro, source, occupied, transition, guide);
	}

	public static void paint(Room room, int[] map, int width, int depth, long depthSeed,
			boolean introRead, boolean searchingFound, boolean intro, java.util.Random source,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition,
			BiConsumer<Integer, String> guide) {
		paintTransition(room, map, width, source, () -> paintEmpty(room, map, width),
				point -> point.x + point.y * width, cell -> !occupied.test(cell), Terrain.ENTRANCE, false, false,
				cell -> publishEntrance(room, map, width, depth, depthSeed, introRead, searchingFound, intro,
						cell, transition, guide));
	}

	public static void paintEmpty(Room room, int[] map, int width) {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		for (Room.Door door : room.connected.values()) door.set(Room.Door.Type.REGULAR);
	}

	public static void paintEmpty(Room room, Level level) {
		Painter.fill(level, room, Terrain.WALL);
		Painter.fill(level, room, 1, Terrain.EMPTY);
		for (Room.Door door : room.connected.values()) door.set(Room.Door.Type.REGULAR);
	}

	/** Keeps the room binding active through geometry, virtual sampling, and publication. */
	public static void paintTransition(Room room, int[] map, int width, java.util.Random source,
			Runnable geometry, ToIntFunction<Point> pointToCell, IntPredicate valid,
			int terrain, boolean clearBefore, boolean clearAfter, IntConsumer publish) {
		paintTransition(room, source, geometry, pointToCell, valid,
				cell -> map[cell] = terrain, cell -> clearNeighbours(map, width, cell),
				clearBefore, clearAfter, publish);
	}

	public static void paintTransition(Room room, Level level, Runnable geometry, IntPredicate valid,
			int terrain, boolean clearBefore, boolean clearAfter, IntConsumer publish) {
		paintTransition(room, null, geometry, level::pointToCell, valid,
				cell -> Painter.set(level, cell, terrain), cell -> {
					for (int offset : PathFinder.NEIGHBOURS8) Painter.set(level, cell+offset, Terrain.EMPTY);
				}, clearBefore, clearAfter, publish);
	}

	private static void paintTransition(Room room, java.util.Random source, Runnable geometry,
			ToIntFunction<Point> pointToCell, IntPredicate valid, IntConsumer write, IntConsumer clear,
			boolean clearBefore, boolean clearAfter, IntConsumer publish) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			geometry.run();
			int cell;
			do { cell = pointToCell.applyAsInt(room.random(2)); } while (!valid.test(cell));
			if (clearBefore) clear.accept(cell);
			write.accept(cell);
			if (clearAfter) clear.accept(cell);
			publish.accept(cell);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void clearNeighbours(int[] map, int width, int cell) {
		for (int offset : new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1}) {
			map[cell+offset] = Terrain.EMPTY;
		}
	}

	public static void publishEntrance(Level level, Room room, int cell) {
		level.transitions.add(new LevelTransition(level, cell,
				Dungeon.depth == 1 ? LevelTransition.Type.SURFACE : LevelTransition.Type.REGULAR_ENTRANCE));
		placeEarlyGuidePages(level, room);
	}

	public static void publishEntrance(Room room, int[] map, int width, int depth, long depthSeed,
			boolean introRead, boolean searchingFound, boolean intro, int cell,
			BiConsumer<Integer, LevelTransition.Type> transition, BiConsumer<Integer, String> guide) {
		transition.accept(cell, depth == 1 ? LevelTransition.Type.SURFACE : LevelTransition.Type.REGULAR_ENTRANCE);
		placeEarlyGuidePages(map, width, room, depth, cell, depthSeed, introRead, searchingFound, intro, guide);
	}

	public static void placeEarlyGuidePages(Level level, Room room) {
		boolean introRead = Dungeon.depth == 1 && Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_INTRO);
		boolean intro = Dungeon.depth == 1 && introRead && SPDSettings.intro();
		boolean searchingFound = Dungeon.depth == 2 && Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_SEARCHING);
		placeEarlyGuidePages(() -> level.map, room, Dungeon.depth, level::entrance, Dungeon.seedCurDepth(),
				introRead, searchingFound, intro, level::pointToCell, (cell, page) -> {
					if (Document.GUIDE_INTRO.equals(page)) {
						level.drop(new Guidebook(), cell);
						Document.ADVENTURERS_GUIDE.deletePage(Document.GUIDE_INTRO);
					} else {
						GuidePage item = new GuidePage();
						item.page(page);
						level.drop(item, cell);
					}
				});
	}

	public static void placeEarlyGuidePages(int[] map, int width, Room room, int depth, int entrance,
			long depthSeed, boolean introRead, boolean searchingFound, boolean intro,
			BiConsumer<Integer, String> publish) {
		placeEarlyGuidePages(() -> map, room, depth, () -> entrance, depthSeed, introRead, searchingFound, intro,
				point -> point.x + point.y * width, publish);
	}

	private static void placeEarlyGuidePages(Supplier<int[]> map, Room room, int depth, IntSupplier entrance,
			long depthSeed, boolean introRead, boolean searchingFound, boolean intro,
			ToIntFunction<Point> pointToCell, BiConsumer<Integer, String> publish) {
		String page = depth == 1 && (!introRead || intro) ? Document.GUIDE_INTRO
				: depth == 2 && !searchingFound ? Document.GUIDE_SEARCHING : null;
		if (page == null) return;
		java.util.Random source = Random.seeded(depthSeed ^ 0x4755494445504147L);
		int cell;
		do {
			// The bottom interior row is deliberately excluded.
			cell = pointToCell.applyAsInt(new Point(Random.Int(room.left+1, room.right, source),
					Random.Int(room.top+1, room.bottom-1, source)));
		} while (cell == entrance.getAsInt() || map.get()[cell] == Terrain.REGION_DECO);
		publish.accept(cell, page);
	}

	private static ArrayList<Class<?extends StandardRoom>> rooms = new ArrayList<>();
	static {
		rooms.add(WaterBridgeEntranceRoom.class);
		rooms.add(RegionDecoPatchEntranceRoom.class);
		rooms.add(RingEntranceRoom.class);
		rooms.add(CircleBasinEntranceRoom.class);

		rooms.add(RegionDecoLineEntranceRoom.class);
		rooms.add(ChasmBridgeEntranceRoom.class);
		rooms.add(PillarsEntranceRoom.class);
		rooms.add(CellBlockEntranceRoom.class);

		rooms.add(CaveEntranceRoom.class);
		rooms.add(RegionDecoBridgeEntranceRoom.class);
		rooms.add(CavesFissureEntranceRoom.class);
		rooms.add(CircleWallEntranceRoom.class);

		rooms.add(HallwayEntranceRoom.class);
		rooms.add(StatuesEntranceRoom.class);
		rooms.add(LibraryHallEntranceRoom.class);
		rooms.add(LibraryRingEntranceRoom.class);

		rooms.add(RegionDecoPatchEntranceRoom.class);
		rooms.add(RuinsEntranceRoom.class);
		rooms.add(ChasmEntranceRoom.class);
		rooms.add(RitualEntranceRoom.class);
	}

	private static float[][] chances = new float[27][];
	static {
		//first 2 floors only use simpler entrance rooms
		chances[1] =  new float[]{4,3,0,0, 0,0,0,0, 0,0,0,0, 0,0,0,0, 0,0,0,0};
		chances[2] =  chances[1];
		chances[3] =  new float[]{4,3,2,1, 0,0,0,0, 0,0,0,0, 0,0,0,0, 0,0,0,0};
		chances[5] =  chances[4] = chances[3];

		chances[6] = new float[]{0,0,0,0,  4,3,2,1, 0,0,0,0, 0,0,0,0, 0,0,0,0};
		chances[10] = chances[9] = chances[8] = chances[7] = chances[6];

		chances[11] = new float[]{0,0,0,0, 0,0,0,0, 4,3,2,1, 0,0,0,0, 0,0,0,0};
		chances[15] = chances[14] = chances[13] = chances[12] = chances[11];

		chances[16] = new float[]{0,0,0,0, 0,0,0,0, 0,0,0,0, 4,3,2,1, 0,0,0,0};
		chances[20] = chances[19] = chances[18] = chances[17] = chances[16];

		chances[21] = new float[]{0,0,0,0, 0,0,0,0, 0,0,0,0, 0,0,0,0, 4,3,2,1};
		chances[26] = chances[25] = chances[24] = chances[23] = chances[22] = chances[21];
	}

	public static StandardRoom createEntrance(){
		return Reflection.newInstance(selectEntrance(Dungeon.depth, null));
	}

	public static Class<? extends StandardRoom> selectEntrance(int depth, java.util.Random generator) {
		if (depth < 1 || depth >= chances.length) throw new IllegalArgumentException("Invalid entrance depth: " + depth);
		return rooms.get(Random.chances(chances[depth], generator));
	}

}
