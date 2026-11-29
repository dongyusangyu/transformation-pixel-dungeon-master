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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public class SecretWellRoom extends SecretRoom {
	
	private static final Class<?>[] WATERS =
			{WaterOfAwareness.class, WaterOfHealth.class};
	
	@Override
	public boolean canConnect(Point p) {
		//refuses connections next to corners
		return super.canConnect(p) && ((p.x > left+1 && p.x < right-1) || (p.y > top+1 && p.y < bottom-1));
	}
	
	public void paint( Level level ) {
		paint(this, () -> level.map, level::width,
				(type, cell) -> WellWater.seed(cell, 1, type, level), null);
	}

	public static void paint(Room room, int[] map, int width,
			ObjIntConsumer<Class<? extends WellWater>> water, java.util.Random common) {
		paint(room, () -> map, () -> width, water, common);
	}

	private static void paint(Room room, Supplier<int[]> map, IntSupplier width,
			ObjIntConsumer<Class<? extends WellWater>> water, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			int left = room.left, top = room.top, w = room.width(), h = room.height();
			Painter.fill(map, width.getAsInt(), left, top, w, h, Terrain.WALL);
			Point door = entrance(room);
			Point well;
			if (door.x == room.left) {
				well = new Point(room.right - 2, door.y);
			} else if (door.x == room.right) {
				well = new Point(room.left + 2, door.y);
			} else if (door.y == room.top) {
				well = new Point(door.x, room.bottom - 2);
			} else {
				well = new Point(door.x, room.top + 2);
			}

			int x = well.x - 1, y = well.y - 1;
			Painter.fill(map, width.getAsInt(), x, y, 3, 3, Terrain.CHASM);
			Painter.drawLine(map, width, door, well, Terrain.EMPTY);
			x = well.x;
			y = well.y;
			int cell = x + y * width.getAsInt();
			map.get()[cell] = Terrain.WELL;

			@SuppressWarnings("unchecked")
			Class<? extends WellWater> type = (Class<? extends WellWater>) WATERS[Random.Int(WATERS.length, common)];
			x = well.x;
			int mapWidth = width.getAsInt();
			water.accept(type, x + mapWidth * well.y);
			entrance(room).set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static Door entrance(Room room) {
		return room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
	}
}
