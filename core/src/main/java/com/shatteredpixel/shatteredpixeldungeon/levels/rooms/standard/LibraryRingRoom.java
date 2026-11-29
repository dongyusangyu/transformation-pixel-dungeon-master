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
import com.watabou.utils.Rect;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.*;

public class LibraryRingRoom extends StandardRoom {




	//cannot roll odd numbers if it is giant


    @Override
    public void paint(Level level) {
        paintRing(this, () -> level.map, level::width);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        paintRing(room, () -> map, () -> width);
    }

    private static void paintRing(Room room, Supplier<int[]> map, IntSupplier width) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.BOOKSHELF);
		StandardBridgeRoom.fill(map, width, room, 2, Terrain.EMPTY);

		StandardBridgeRoom.fill(map, width, room, 4, Terrain.BOOKSHELF);

		if (((StandardRoom) room).sizeCat == SizeCategory.GIANT){
			Point c = new Point((room.left + room.right) / 2, (room.top + room.bottom) / 2); //always round down
			Painter.fill(map, width.getAsInt(), c.x-4, c.y, 10, 2, Terrain.EMPTY);
			Painter.fill(map, width.getAsInt(), c.x, c.y-4, 2, 10, Terrain.EMPTY);
		}

		for (Room.Door door : room.connected.values()) {
			door.set( Room.Door.Type.REGULAR );
			Painter.drawInside(map, width, room, door, 2, Terrain.EMPTY);
		}
    }
}
