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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

public class PillarsRoom extends StandardRoom {




	@Override
	public void paint(Level level) {
		paint(level.map, level.width(), null);
	}

	public void paint(int[] map, int width, java.util.Random generator) {
        paint(this, map, width, generator);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
		Painter.fill( map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL );
		Painter.fill( map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY );

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int minDim = Math.min(room.width(), room.height());

		//2 pillars
		if (minDim == 7 || (((StandardRoom) room).sizeCat == SizeCategory.NORMAL && Random.Int(2, generator) == 0)){

			int pillarInset = minDim >= 11 ? 2 : 1;
			int pillarSize = ((minDim-3)/2) - pillarInset;

			int pillarX, pillarY;
			if (Random.Int(2, generator) == 0) {
				pillarX = Random.Int(room.left + 1 + pillarInset, room.right - pillarSize - pillarInset + 1, generator);
				pillarY = room.top + 1 + pillarInset;
			} else {
				pillarX = room.left + 1 + pillarInset;
				pillarY = Random.Int(room.top + 1 + pillarInset, room.bottom - pillarSize - pillarInset + 1, generator);
			}

			//first pillar
			Painter.fill(map, width, pillarX, pillarY, pillarSize, pillarSize, Terrain.WALL);

			//invert for second pillar
			pillarX = room.right - (pillarX - room.left + pillarSize - 1);
			pillarY = room.bottom - (pillarY - room.top + pillarSize - 1);
			Painter.fill(map, width, pillarX, pillarY, pillarSize, pillarSize, Terrain.WALL);

		//4 pillars
		} else {

			int pillarInset = minDim >= 12 ? 2 : 1;
			int pillarSize = (minDim - 6)/(pillarInset + 1);

			float xSpaces = room.width() - 2*pillarInset - pillarSize - 2;
			float ySpaces = room.height() - 2*pillarInset - pillarSize - 2;
			float minSpaces = Math.min(xSpaces, ySpaces);

			float percentSkew = Math.round(Random.Float(generator) * minSpaces) / minSpaces;

			//room.top-room.left, skews room.right
			Painter.fill(map, width, room.left + 1 + pillarInset + Math.round(percentSkew*xSpaces), room.top + 1 + pillarInset, pillarSize, pillarSize, Terrain.WALL);

			//room.top-room.right, skews down
			Painter.fill(map, width, room.right - pillarSize - pillarInset, room.top + 1 + pillarInset + Math.round(percentSkew*ySpaces), pillarSize, pillarSize, Terrain.WALL);

			//room.bottom-room.right, skews room.left
			Painter.fill(map, width, room.right - pillarSize - pillarInset - Math.round(percentSkew*xSpaces), room.bottom - pillarSize - pillarInset, pillarSize, pillarSize, Terrain.WALL);

			//room.bottom-room.left, skews up
			Painter.fill(map, width, room.left + 1 + pillarInset, room.bottom - pillarSize - pillarInset - Math.round(percentSkew*ySpaces), pillarSize, pillarSize, Terrain.WALL);

		}

        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }
}
