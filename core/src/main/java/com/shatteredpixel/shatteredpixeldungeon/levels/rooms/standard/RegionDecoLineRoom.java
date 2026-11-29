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

import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class RegionDecoLineRoom extends StatueLineRoom {

    @Override public void paint(Level level) {
        paint(this, level.map, level.width(), null);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
            Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
            float[] preferences = {1, 1, 1, 1};
            for (Door door : room.connected.values()) {
                door.set(Door.Type.REGULAR);
                if (door.y == room.top) preferences[0] -= 2;
                if (door.y == room.top+1) preferences[0]--;
                if (door.y == room.bottom) preferences[2] -= 2;
                if (door.y == room.bottom-1) preferences[2]--;
                if (door.x == room.left) preferences[3] -= 2;
                if (door.x == room.left+1) preferences[3]--;
                if (door.x == room.right) preferences[1] -= 2;
                if (door.x == room.right-1) preferences[1]--;
            }
            int side = Random.chances(preferences, generator);
            while (side == -1) {
                for (int i = 0; i < preferences.length; i++) preferences[i]++;
                side = Random.chances(preferences, generator);
            }
            int terrain = room instanceof RegionDecoLineRoom ? ((RegionDecoLineRoom) room).decoTerrain() : Terrain.REGION_DECO;
            switch (side) {
                case 0: Painter.drawLine(map, width, new Point(room.left+1, room.top+1), new Point(room.right-1, room.top+1), terrain); break;
                case 1: Painter.drawLine(map, width, new Point(room.right-1, room.top+1), new Point(room.right-1, room.bottom-1), terrain); break;
                case 2: Painter.drawLine(map, width, new Point(room.left+1, room.bottom-1), new Point(room.right-1, room.bottom-1), terrain); break;
                case 3: Painter.drawLine(map, width, new Point(room.left+1, room.top+1), new Point(room.left+1, room.bottom-1), terrain); break;
            }
            for (Door door : room.connected.values()) {
                door.set(Door.Type.REGULAR);
                Painter.drawInside(map, width, room, door, 1, Terrain.EMPTY);
            }
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

	@Override
	protected int decoTerrain() {
		return Terrain.REGION_DECO;
	}

}
