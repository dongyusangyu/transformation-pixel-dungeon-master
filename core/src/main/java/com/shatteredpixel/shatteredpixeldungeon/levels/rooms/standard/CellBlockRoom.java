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
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

public class CellBlockRoom extends StandardRoom {


	@Override
    public void paint(Level level) {
        paint(this, level.map, level.width(), null);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		Painter.fill(map, width, room.left+3, room.top+3, room.width()-6, room.height()-6, Terrain.WALL);

		Rect internal = StandardRoom.forLayout(EmptyRoom.class,
                StandardRoom.selectSize(EmptyRoom.class, 0, SizeCategory.values().length - 1, generator), false);
		internal.set(room.left+3, room.top+3, room.right-3, room.bottom-3);

		int rows = (internal.width() - 1)/3;
		int cols = (internal.height() - 1)/3;

		if (internal.height() == 11) cols--;
		if (internal.width() == 11) rows--;

		int w = (internal.width() - 2 - (rows-1))/rows;
		int h = (internal.height() - 2 - (cols-1))/cols;

		int Wspacing = (rows * w + (rows+1)) == internal.width() ? 1 : 2;
		int Hspacing = (cols * h + (cols+1)) == internal.height() ? 1 : 2;

		Boolean topBottomDoors = rows > cols || (rows == cols && Random.Int(2, generator) == 0);

		if (rows == 1 || cols == 1){
			topBottomDoors = !topBottomDoors;
		}

		if (rows == 1 && cols == 1){
			topBottomDoors = null;
		}

		int openRooms = rows*cols;
		if (openRooms == 9) openRooms--;
		//if we're an entrance or exit, one room must be open
		boolean guaranteeOpenRoom = room.isEntrance() || room.isExit();

		for (int x = 0; x < rows; x++){
			for (int y = 0; y < cols; y++){
				//no center room
				if (rows == 3 && cols == 3 && x == 1 && y == 1) continue;

				int left = internal.left + 1 + (x * (w + Wspacing));
				int top = internal.top + 1 + (y * (h + Hspacing));

				if (Random.Int(w*h, generator) == 0 && (!guaranteeOpenRoom || openRooms > 1)){
					Painter.fill(map, width, left, top, w, h, Terrain.REGION_DECO);
					openRooms--;
				} else {
					Painter.fill(map, width, left, top, w, h, Terrain.EMPTY_SP);
				}

				if (topBottomDoors == null) {
					switch (Random.Int(4, generator)){
						case 0: Painter.fill(map, width, internal.left, internal.top + internal.height()/2, 1, 1, Terrain.DOOR); break;
						case 1: Painter.fill(map, width, internal.left + internal.width()/2, internal.top, 1, 1, Terrain.DOOR); break;
						case 2: Painter.fill(map, width, internal.right, internal.top + internal.height()/2, 1, 1, Terrain.DOOR);break;
						case 3: Painter.fill(map, width, internal.left + internal.width()/2, internal.bottom, 1, 1, Terrain.DOOR); break;
					}
				} else if (topBottomDoors){
					if (y == 0){
						Painter.fill(map, width, left + w/2, top-1, 1, 1, Terrain.DOOR);
					} else if (y == cols-1){
						Painter.fill(map, width, left + w/2-1, top+h, 1, 1, Terrain.DOOR);
					} else if (x == 0) {
						Painter.fill(map, width, left-1, top+h/2-1, 1, 1, Terrain.DOOR);
					} else if (x == rows-1){
						Painter.fill(map, width, left+w, top+h/2, 1, 1, Terrain.DOOR);
					}
				} else if (!topBottomDoors) {
					if (x == 0){
						Painter.fill(map, width, left-1, top+h/2-1, 1, 1, Terrain.DOOR);
					} else if (x == rows-1){
						Painter.fill(map, width, left+w, top+h/2, 1, 1, Terrain.DOOR);
					} else if (y == 0) {
						Painter.fill(map, width, left + w/2, top-1, 1, 1, Terrain.DOOR);
					} else if (y == cols-1){
						Painter.fill(map, width, left + w/2-1, top+h, 1, 1, Terrain.DOOR);
					}
				}
			}
		}

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

}
