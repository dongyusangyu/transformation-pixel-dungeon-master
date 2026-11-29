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
import com.watabou.utils.Rect;

public class ChasmRoom extends PatchRoom {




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
		paintGeometry(() -> level.map, level::width, () -> {
			setupPatch(level);
			fillPatch(level, Terrain.CHASM);
		});
	}

	public void paint(int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : swapLayoutRandom(source);
		try {
			paintGeometry(() -> map, () -> width, () -> {
				setupPatch(width, map.length / width, source);
				fillPatch(map, width, Terrain.CHASM);
			});
		} finally {
			if (source != null) swapLayoutRandom(previous);
		}
	}

	private void paintGeometry(java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, Runnable patchPainter) {
		StandardBridgeRoom.fill(map, width, this, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, this, 1, Terrain.EMPTY);
		for (Room.Door door : connected.values()) {
			door.set( Room.Door.Type.REGULAR );
		}

		patchPainter.run();
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		if (room instanceof ChasmRoom) {
			((ChasmRoom) room).paint(map, width, source);
			return;
		}
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
			for (Room.Door door : room.connected.values()) door.set(Room.Door.Type.REGULAR);
			boolean[][] mask = new boolean[1][];
			setupPatch(room, width, source, () -> 0.30f + Math.min(room.width()*room.height(), 18*18)/1024f,
					() -> 1, () -> !room.connected.isEmpty(), value -> mask[0] = value,
					() -> true, () -> cleanDiagonalEdges(mask[0], room.width()-2));
			for (int y=room.top+1; y<room.bottom; y++) for (int x=room.left+1; x<room.right; x++)
				if (mask[0][x-room.left-1 + (y-room.top-1)*(room.width()-2)]) map[x+y*width] = Terrain.CHASM;
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

}
