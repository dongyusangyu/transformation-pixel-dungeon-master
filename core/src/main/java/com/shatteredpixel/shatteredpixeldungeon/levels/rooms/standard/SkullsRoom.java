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

public class SkullsRoom extends StandardRoom {




	@Override
	public void paint(Level level) {

		Painter.fill( level, this, Terrain.WALL );
		paintSkulls(this, () -> level.map, level::width);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		paintSkulls(room, () -> map, () -> width);
	}

	private static void paintSkulls(Room room, Supplier<int[]> map, IntSupplier width) {

		Painter.fillEllipse(map, width, room.left+2, room.top+2, room.width()-4, room.height()-4, Terrain.EMPTY);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			if (door.x == room.left || door.x == room.right){
				Painter.drawInside(map, width, room, door, room.width()/2, Terrain.EMPTY);
			} else {
				Painter.drawInside(map, width, room, door, room.height()/2, Terrain.EMPTY);
			}
		}

		Painter.fillEllipse(map, width, room.left+4, room.top+4, room.width()-8, room.height()-8, Terrain.STATUE);
		Painter.fillEllipse(map, width, room.left+6, room.top+6, room.width()-12, room.height()-12, Terrain.WALL);

	}
}
