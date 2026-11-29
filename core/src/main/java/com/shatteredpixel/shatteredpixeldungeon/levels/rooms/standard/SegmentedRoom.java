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
import com.watabou.utils.Rect;

public class SegmentedRoom extends StandardRoom {




	@Override
	public void paint( Level level ) {
		paint(level.map, level.width(), null);
	}

	public void paint(int[] map, int width, java.util.Random generator) {
        paint(this, map, width, generator);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			//set door areas to be empty to help with create walls logic
			map[door.x + door.y*width] = Terrain.EMPTY;
		}

		createWalls(map, width, new Rect(room.left+1, room.top+1, room.right-1, room.bottom-1), generator);

        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

	private static void createWalls(int[] map, int width, Rect area, java.util.Random generator) {
		if (Math.max(area.width()+1, area.height()+1) < 5
				|| Math.min(area.width()+1, area.height()+1) < 3){
			return;
		}

		int tries = 10;

		//splitting top/bottom
		if (area.width() > area.height() || (area.width() == area.height() && Random.Int(2, generator) == 0)){

			do{
				int splitX = Random.Int(area.left+2, area.right-1, generator);

				if (map[splitX + width*(area.top-1)] == Terrain.WALL
						&& map[splitX + width*(area.bottom+1)] == Terrain.WALL){
					tries = 0;

					Painter.drawLine(map, width, new Point(splitX, area.top), new Point(splitX, area.bottom), Terrain.WALL);

					int spaceTop = Random.Int(area.top, area.bottom, generator);
					map[splitX + spaceTop*width] = Terrain.EMPTY;
					map[splitX + (spaceTop+1)*width] = Terrain.EMPTY;

					createWalls(map, width, new Rect(area.left, area.top, splitX-1, area.bottom), generator);
					createWalls(map, width, new Rect(splitX+1, area.top, area.right, area.bottom), generator);
				}

			} while (--tries > 0);

		//splitting left/right
		} else {

			do{
				int splitY = Random.Int(area.top+2, area.bottom-1, generator);

				if (map[area.left-1 + width*splitY] == Terrain.WALL
						&& map[area.right+1 + width*splitY] == Terrain.WALL){
					tries = 0;

					Painter.drawLine(map, width, new Point(area.left, splitY), new Point(area.right, splitY), Terrain.WALL);

					int spaceLeft = Random.Int(area.left, area.right, generator);
					map[spaceLeft + splitY*width] = Terrain.EMPTY;
					map[spaceLeft+1 + splitY*width] = Terrain.EMPTY;

					createWalls(map, width, new Rect(area.left, area.top, area.right, splitY-1), generator);
					createWalls(map, width, new Rect(area.left, splitY+1, area.right, area.bottom), generator);
				}

			} while (--tries > 0);

		}
	}
}
