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
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class RuinsRoom extends PatchRoom {
	

	@Override
	protected float fill() {
		//fill scales from ~30% at 4x4, to ~60% at 18x18
		// normal   ~30% to ~40%
		// large    ~40% to ~50%
		// giant    ~50% to ~60%
		return fill(this);
	}

	private static float fill(Room room) {
		int scale = Math.min(room.width()*room.height(), 18*18);
		return 0.30f + scale/1024f;
	}

	@Override
	protected int clustering() {
		return 0;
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
		paintGeometry(this, () -> level.map, level::width, () -> setupPatch(level), () -> patch, null);
	}

	public void paint(int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : swapLayoutRandom(source);
		try {
			paintGeometry(this, () -> map, () -> width,
					() -> setupPatch(width, map.length / width, source), () -> patch, source);
		} finally {
			if (source != null) swapLayoutRandom(previous);
		}
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		if (room instanceof RuinsRoom) {
			((RuinsRoom) room).paint(map, width, source);
			return;
		}
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			boolean[][] mask = new boolean[1][];
			paintGeometry(room, () -> map, () -> width,
					() -> setupPatch(room, width, source, () -> fill(room), () -> 0,
							() -> !room.connected.isEmpty(), value -> mask[0] = value,
							() -> true, () -> cleanDiagonalEdges(mask[0], room.width()-2)),
					() -> mask[0], source);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static int coords(Room room, int x, int y) {
		return room instanceof RuinsRoom ? ((RuinsRoom) room).xyToPatchCoords(x, y)
				: x-room.left-1 + (y-room.top-1)*(room.width()-2);
	}

	private static void paintGeometry(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, Runnable setup,
			java.util.function.Supplier<boolean[]> mask, java.util.Random source) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		
		setup.run();
		for (int i = room.top + 1; i < room.bottom; i++) {
			for (int j = room.left + 1; j < room.right; j++) {
				if (mask.get()[coords(room, j, i)]) {

					//isolated bits of wall are turned into rubble
					boolean wall;
					if (i > room.top+1 && i < room.bottom-1 && j >room.left+1 && j<room.right-1){
						int adjacent = 0;
						if (mask.get()[coords(room, j-1, i)]) adjacent++;
						if (mask.get()[coords(room, j+1, i)]) adjacent++;
						if (mask.get()[coords(room, j, i-1)]) adjacent++;
						if (mask.get()[coords(room, j, i+1)]) adjacent++;
						wall = Random.Int(2, source) < adjacent;
					} else {
						wall = true;
					}

					int cell = i * width.getAsInt() + j;
					map.get()[cell] = wall ? Terrain.WALL : Terrain.REGION_DECO;
				}
			}
		}
	}
}
