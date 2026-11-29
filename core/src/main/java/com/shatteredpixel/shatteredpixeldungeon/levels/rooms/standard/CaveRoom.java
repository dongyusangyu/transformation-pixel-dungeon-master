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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

public class CaveRoom extends PatchRoom {

	public static void placeTransition(Room room, int[] map, int width, java.util.Random generator,
			boolean entrance, IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			int cell, tries = 30;
			boolean valid;
			do {
				Point point = room.random(2);
				cell = point.x + point.y * width;
				if (tries-- > 0) {
					valid = map[cell] != Terrain.WALL && !occupied.test(cell);
				} else {
					valid = false;
					for (int offset : new int[]{-width, -1, 1, width})
						if (map[cell + offset] != Terrain.WALL) valid = true;
					valid = valid && !occupied.test(cell);
				}
			} while (!valid);
			map[cell] = entrance ? Terrain.ENTRANCE : Terrain.EXIT;
			for (int offset : new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1})
				map[cell + offset] = Terrain.EMPTY;
			transition.accept(cell, entrance ? LevelTransition.Type.REGULAR_ENTRANCE : LevelTransition.Type.REGULAR_EXIT);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	public void paint(int[] map, int width, java.util.Random generator) {
		paint(this, map, width, generator);
	}

	public static void paint(Room room,
			int[] map, int width, java.util.Random generator) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1,
					room.width() - 2, room.height() - 2, Terrain.EMPTY);
			for (Door door : room.connected.values()) door.set(Door.Type.REGULAR);
			final boolean[][] patch = new boolean[1][];
			CaveRoom cave = room instanceof CaveRoom ? (CaveRoom) room : null;
			PatchRoom.setupPatch(room, width, generator,
					() -> cave != null ? cave.fill() : 0.30f + Math.min(room.width() * room.height(), 18 * 18) / 1024f,
					() -> cave != null ? cave.clustering() : 3,
					() -> cave != null ? cave.ensurePath() : !room.connected.isEmpty(), value -> {
						patch[0] = value;
						if (cave != null) cave.patch = value;
					}, () -> cave == null || cave.cleanEdges(),
						() -> {
							if (cave != null) cave.cleanDiagonalEdges();
							else PatchRoom.cleanDiagonalEdges(patch[0], room.width() - 2);
						});
			boolean[] paintedPatch = cave == null ? patch[0] : cave.patch;
			for (int y = room.top + 1; y < room.bottom; y++) {
				for (int x = room.left + 1; x < room.right; x++) {
					if (paintedPatch[x - room.left - 1 + (y - room.top - 1) * (room.width() - 2)]) {
						map[x + y * width] = Terrain.WALL;
					}
				}
			}
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}
	@Override
	protected float fill() {
		//fill scales from ~30% at 4x4, to ~60% at 18x18
		// normal   ~30% to ~40%
		// large    ~40% to ~50%
		// giant    ~50% to ~60%
		int scale = Math.min(width()*height(), 18*18);
		return 0.30f + scale/1024f;
	}

	@Override
	protected int clustering() {
		return 3;
	}

	@Override
	protected boolean ensurePath() {
		return connected.size() > 0;
	}

	@Override
	protected boolean cleanEdges() {
		return true;
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY);
		for (Door door : connected.values()) door.set(Door.Type.REGULAR);
		setupPatch(level);
		fillPatch(level, Terrain.WALL);
	}
}
