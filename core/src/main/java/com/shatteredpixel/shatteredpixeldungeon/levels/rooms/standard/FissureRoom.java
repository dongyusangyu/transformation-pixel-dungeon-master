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
import com.watabou.utils.Random;
import java.util.function.Supplier;
import java.util.function.IntSupplier;

public class FissureRoom extends StandardRoom {

	@Override
	public void paint(Level level) {
		paintFissure(this, () -> level.map, level::width, null);
	}

	public void paint(int[] map, int width, java.util.Random source) {
		paint(this, map, width, source);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintFissure(room, () -> map, () -> width, source);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintFissure(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random source) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		
		if (room.square() <= 25){
			//just fill in one tile if the room is tiny
			Point p = room.center();
			StandardBridgeRoom.set(map, width, p, Terrain.CHASM);
			
		} else {
			int smallestDim = Math.min(room.width(), room.height());
			int floorW = (int)Math.sqrt(smallestDim);
			//chance for a tile at the edge of the floor to remain a floor tile
			float edgeFloorChance = (float)Math.sqrt(smallestDim) % 1;
			//the wider the floor the more edge chances tend toward 50%
			edgeFloorChance = (edgeFloorChance + (floorW-1)*0.5f) / (float)floorW;
			
			for (int i=room.top + 2; i <= room.bottom - 2; i++) {
				for (int j=room.left + 2; j <= room.right - 2; j++) {
					int v = Math.min( i - room.top, room.bottom - i );
					int h = Math.min( j - room.left, room.right - j );
					if (Math.min( v, h ) > floorW
							|| (Math.min( v, h ) == floorW && Random.Float(source) > edgeFloorChance)) {
						StandardBridgeRoom.set(map, width, new Point(j, i), Terrain.CHASM);
					}
				}
			}
		}
	}
	
}
