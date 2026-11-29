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
import com.watabou.utils.Point;
import com.watabou.utils.Rect;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.Supplier;
import java.util.function.IntSupplier;
import java.util.function.Consumer;

public class CircleBasinRoom extends PatchRoom {

	//cannot roll even numbers

	@Override
	protected float fill() {
		return 0.5f;
	}

	@Override
	protected int clustering() {
		return 5;
	}

	@Override
	protected boolean ensurePath() {
		return false;
	}

	@Override
	protected boolean cleanEdges() {
		return false;
	}

	@Override
	public void paint(Level level) {
		paintBasin(this, () -> level.map, level::width, () -> setupPatch(level), () -> patch);
	}

	public void paint(int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : swapLayoutRandom(source);
		try {
			paintBasin(this, () -> map, () -> width,
					() -> setupPatch(width, map.length/width, source), () -> patch);
		} finally {
			if (source != null) swapLayoutRandom(previous);
		}
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source, Consumer<boolean[]> storePatch) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		boolean[][] patch = new boolean[1][];
		try {
			paintBasin(room, () -> map, () -> width, () -> {
				if (room instanceof CircleBasinRoom) {
					CircleBasinRoom basin = (CircleBasinRoom) room;
					basin.setupPatch(width, map.length/width, source);
					patch[0] = basin.patch;
					storePatch.accept(patch[0]);
				} else {
					setupPatch(room, width, source, () -> 0.5f, () -> 5, () -> false,
							value -> { patch[0] = value; storePatch.accept(value); }, () -> false, () -> {});
				}
			}, () -> patch[0]);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintBasin(Room room, Supplier<int[]> map, IntSupplier width, Runnable setup,
			Supplier<boolean[]> patch) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);

		ellipse(room, map, width, 1, Terrain.EMPTY);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			if (door.x == room.left || door.x == room.right){
				Painter.drawInside(map, width, room, door, room.width()/2, Terrain.EMPTY);
			} else {
				Painter.drawInside(map, width, room, door, room.height()/2, Terrain.EMPTY);
			}
		}

		ellipse(room, map, width, 3, Terrain.CHASM);

		Point start = new Point(room.left + room.width()/2, room.top + 3);
		Point end = new Point(room.left + room.width()/2, room.bottom - 3);
		Painter.drawLine(map, width, start, end, Terrain.EMPTY_SP);

		start.set(room.left+3, room.top + room.height()/2);
		end.set(room.right-3, room.top + room.height()/2);
		Painter.drawLine(map, width, start, end, Terrain.EMPTY_SP);

		if (room.width() > 11 || room.height() > 11){
			Point center = room.center();
			StandardBridgeRoom.fill(map, width, center.x-1, center.y-1, 3, 3, Terrain.EMPTY_SP);
			StandardBridgeRoom.set(map, width, center, Terrain.WALL);
		}

		setup.run();
		for (int i = room.top + 1; i < room.bottom; i++) {
			for (int j = room.left + 1; j < room.right; j++) {
				int cell = i * width.getAsInt() + j;
				if (map.get()[cell] == Terrain.EMPTY && patch.get()[room instanceof PatchRoom
						? ((PatchRoom) room).xyToPatchCoords(j, i)
						: j-room.left-1 + (i-room.top-1)*(room.width()-2)]) {
					map.get()[cell] = Terrain.WATER;
					if (map.get()[cell-width.getAsInt()] == Terrain.WALL){
						map.get()[cell-width.getAsInt()] = Terrain.WALL_DECO;
					}
				}
			}
		}

	}

	private static void ellipse(Room room, Supplier<int[]> map, IntSupplier width, int margin, int terrain) {
		int x = room.left+margin, y = room.top+margin;
		int w = room.width()-2*margin, h = room.height()-2*margin;
		Painter.fillEllipse(map, width, x, y, w, h, terrain);
	}

}
