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
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.Supplier;
import java.util.function.IntSupplier;

public class RegionDecoPatchRoom extends PatchRoom {



	@Override
	protected float fill() {
		return fill(this);
	}

	private static float fill(Room room) {
		//fill scales from ~20% at 4x4, to ~30% at 10x10
		int scale = Math.min(room.width()*room.height(), 10*10);
		return 0.20f + scale/1024f;
	}

	@Override
	protected int clustering() {
		return 1;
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
		paintGeometry(this, () -> level.map, level::width, () -> {
			setupPatch(level);
			fillPatch(level, Terrain.REGION_DECO);
		});
	}

	public void paint(int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : swapLayoutRandom(source);
		try {
			paintGeometry(this, () -> map, () -> width, () -> {
				setupPatch(width, map.length / width, source);
				fillPatch(map, width, Terrain.REGION_DECO);
			});
		} finally {
			if (source != null) swapLayoutRandom(previous);
		}
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		if (room instanceof RegionDecoPatchRoom) {
			((RegionDecoPatchRoom) room).paint(map, width, source);
			return;
		}
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintGeometry(room, () -> map, () -> width, () -> {
				boolean[][] mask = new boolean[1][];
				setupPatch(room, width, source, () -> fill(room), () -> 1,
						() -> !room.connected.isEmpty(), value -> mask[0] = value,
						() -> true, () -> cleanDiagonalEdges(mask[0], room.width()-2));
				for (int y = room.top+1; y < room.bottom; y++) {
					for (int x = room.left+1; x < room.right; x++) {
						if (mask[0][x-room.left-1 + (y-room.top-1)*(room.width()-2)]) {
							map[x+y*width] = Terrain.REGION_DECO;
						}
					}
				}
			});
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintGeometry(Room room, Supplier<int[]> map, IntSupplier width, Runnable patch) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		for (Room.Door door : room.connected.values()) door.set(Room.Door.Type.REGULAR);
		patch.run();
	}
}
