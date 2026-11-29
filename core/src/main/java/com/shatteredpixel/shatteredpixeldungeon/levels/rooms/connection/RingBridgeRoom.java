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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import java.util.function.IntSupplier;

public class RingBridgeRoom extends RingTunnelRoom {

	@Override
	public void paint(Level level) {
		paintLive(this, RingBridgeRoom.class, level);
	}

	public static void paint(Room room, int[] map, int width, IntSupplier floor, java.util.Random source) {
		paintArray(room, RingBridgeRoom.class, map, width, floor, source);
	}

	@Override
	public boolean canMerge(int[] map, int width, int depth, Room other, Point p, int mergeTerrain) {
		return mergeTerrain == Terrain.CHASM;
	}
}
