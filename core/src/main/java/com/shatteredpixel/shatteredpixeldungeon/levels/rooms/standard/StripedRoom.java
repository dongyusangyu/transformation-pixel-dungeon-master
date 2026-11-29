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
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

public class StripedRoom extends StandardRoom {
	
	
	@Override
	public void paint(Level level) {
		paint(level.map, level.width(), null);
	}

	public void paint(int[] map, int width, java.util.Random generator) {
		paint(this, map, width, generator);
	}

	public static void paint(StandardRoom room, int[] map, int width, java.util.Random generator) {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		
		if (room.sizeCat == SizeCategory.NORMAL) {
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY_SP);
			if (room.width() > room.height() || (room.width() == room.height() && Random.Int(2, generator) == 0)) {
				for (int i = room.left + 2; i < room.right; i += 2) {
					Painter.fill(map, width, i, room.top + 1, 1, room.height() - 2, Terrain.HIGH_GRASS);
				}
			} else {
				for (int i = room.top + 2; i < room.bottom; i += 2) {
					Painter.fill(map, width, room.left + 1, i, room.width() - 2, 1, Terrain.HIGH_GRASS);
				}
			}
			
		} else if (room.sizeCat == SizeCategory.LARGE){
			int layers = (Math.min(room.width(), room.height())-1)/2;
			for (int i = 1; i <= layers; i++){
				Painter.fill(map, width, room.left + i, room.top + i, room.width() - i*2, room.height() - i*2,
						(i % 2 == 1) ? Terrain.EMPTY_SP : Terrain.HIGH_GRASS);
			}
		}
	}
}
