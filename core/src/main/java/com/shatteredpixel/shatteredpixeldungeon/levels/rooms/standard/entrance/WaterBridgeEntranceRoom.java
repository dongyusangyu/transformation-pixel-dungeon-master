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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.WaterBridgeRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

public class WaterBridgeEntranceRoom extends WaterBridgeRoom {





	@Override
	public void paint(Level level) {
		EntranceRoom.paintTransition(this, level, () -> super.paint(level),
				validPlacement(() -> spaceRect, level::cellToPoint,
						cell -> level.findMob(cell) != null), Terrain.ENTRANCE, true, false,
				cell -> EntranceRoom.publishEntrance(level, this, cell));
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
		paint(room, map, width, depth, depthSeed, introRead, searchingFound, intro, source,
				occupied, transition, guide, ignored -> {});
	}

	public static void paint(Room room, int[] map, int width, int depth, long depthSeed,
			boolean introRead, boolean searchingFound, boolean intro, java.util.Random source,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition,
			BiConsumer<Integer, String> guide, Consumer<Rect> cacheSpace) {
		Rect[] space = new Rect[1];
		EntranceRoom.paintTransition(room, map, width, source,
				() -> WaterBridgeRoom.paint(room, map, width, source, value -> { space[0] = value; cacheSpace.accept(value); }),
				point -> point.x + point.y * width,
				validPlacement(() -> room instanceof WaterBridgeEntranceRoom ? ((WaterBridgeEntranceRoom) room).spaceRect
						: space[0], cell -> new Point(cell % width, cell / width), occupied), Terrain.ENTRANCE, true, false,
				cell -> EntranceRoom.publishEntrance(room, map, width, depth, depthSeed, introRead, searchingFound,
						intro, cell, transition, guide));
	}

	public static IntPredicate validPlacement(Supplier<Rect> space, IntFunction<Point> cellToPoint, IntPredicate occupied) {
		return cell -> !space.get().inside(cellToPoint.apply(cell)) && !occupied.test(cell);
	}
}
