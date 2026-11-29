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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoPatchRoom;
import com.watabou.utils.Point;
import com.watabou.utils.PathFinder;

import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

public class RegionDecoPatchEntranceRoom extends RegionDecoPatchRoom {





	@Override
	public void paint(Level level) {
		EntranceRoom.paintTransition(this, level, () -> super.paint(level),
				validPlacement(level, cell -> level.findMob(cell) != null),
				Terrain.ENTRANCE, false, true, cell -> EntranceRoom.publishEntrance(level, this, cell));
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
		EntranceRoom.paintTransition(room, map, width, source, () -> RegionDecoPatchRoom.paint(room, map, width, source),
				point -> point.x + point.y * width, validPlacement(map, width, occupied), Terrain.ENTRANCE, false, true,
				cell -> EntranceRoom.publishEntrance(room, map, width, depth, depthSeed, introRead, searchingFound,
						intro, cell, transition, guide));
	}

	public static IntPredicate validPlacement(int[] map, int width, IntPredicate occupied) {
		return validPlacement(() -> map, () -> new int[]{-width, -1, 1, width}, occupied);
	}

	public static IntPredicate validPlacement(Level level, IntPredicate occupied) {
		return validPlacement(() -> level.map, () -> PathFinder.NEIGHBOURS4, occupied);
	}

	private static IntPredicate validPlacement(Supplier<int[]> map, Supplier<int[]> neighbours, IntPredicate occupied) {
		int[] tries = {30};
		return cell -> {
			if (tries[0]-- > 0) return map.get()[cell] != Terrain.REGION_DECO && !occupied.test(cell);
			boolean valid = false;
			for (int offset : neighbours.get()) {
				if (map.get()[cell+offset] != Terrain.REGION_DECO) valid = true;
			}
			return valid && !occupied.test(cell);
		};
	}

}
