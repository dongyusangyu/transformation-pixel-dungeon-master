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
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class CirclePitRoom extends StandardRoom {




	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, null);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		paint(room, () -> map, () -> width, generator);
	}

	private static void paint(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random generator) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			paintPit(room, map, width, generator);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintPit(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random generator) {
		CircleWallRoom.paintCircle(room, map, width, Terrain.CHASM);

		//50/100% chance based on size
		if (((StandardRoom)room).sizeCat != SizeCategory.NORMAL && Random.Int(4-((StandardRoom)room).sizeFactor(), generator) == 0) {
			while (true){
				//draw line from center (plus or minus one in each DIR) to side
				Point center = room.center();
				center.x += Random.Int(-1, 2, generator);
				center.y += Random.Int(-1, 2, generator);

				Point edge = new Point(center);
				switch (Random.Int(4, generator)){
					case 0:
						edge.x = room.left;
						break;
					case 1:
						edge.y = room.top;
						break;
					case 2:
						edge.x  = room.right;
						break;
					case 3:
						edge.y = room.bottom;
						break;
				}

				boolean valid = true;
				for (Point door : room.connected.values()){
					if (door.equals(edge)){
						valid = false;
					}
				}

				if (valid) {
					Painter.drawLine(map, width, edge, center, Terrain.REGION_DECO_ALT);
					Painter.drawInside(map, width, room, edge, 1, Terrain.EMPTY_SP);
					StandardBridgeRoom.set(map, width, edge, Terrain.WALL);

					//TODO pick a random cell to make empty_sp?
				}
				break;
			}
		}
	}
}
