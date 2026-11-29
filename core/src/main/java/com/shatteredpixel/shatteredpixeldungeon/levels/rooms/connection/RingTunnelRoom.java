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
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class RingTunnelRoom extends TunnelRoom {

	@Override
	public int minWidth() {
		return Math.max(5, super.minWidth());
	}

	@Override
	public int minHeight() {
		return Math.max(5, super.minHeight());
	}

	@Override
	public void paint(Level level) {
		paintLive(this, RingTunnelRoom.class, level);
	}

	public static void paint(Room room, int[] map, int width, IntSupplier floor, java.util.Random source) {
		paintArray(room, RingTunnelRoom.class, map, width, floor, source);
	}

	static void paintRing(Room room, Supplier<int[]> map, IntSupplier width, IntSupplier tunnelTile,
			java.util.Random source, Rect space) {
		int floor = tunnelTile.getAsInt();

		Rect ring = room instanceof ConnectionRoom ? getConnectionSpace(room, source) : space;

		int x = ring.left, y = ring.top;
		Painter.fill(map, width.getAsInt(), x, y, 3, 3, floor);
		x = ring.left + 1; y = ring.top + 1;
		Painter.fill(map, width.getAsInt(), x, y, 1, 1, Terrain.WALL);
	}

	@Override
	protected Rect getConnectionSpace() {
		return connectionSpace(this, connectionRandom());
	}

	static Rect connectionSpace(Room room, java.util.Random source) {
		ConnectionRoom connection = room instanceof ConnectionRoom ? (ConnectionRoom) room : null;
		Rect cached = connection == null ? null : connection.connSpace;
		if (cached == null) {
			Point c = getDoorCenter(room, source);

			c.x = (int) GameMath.gate(room.left + 2, c.x, room.right - 2);
			c.y = (int) GameMath.gate(room.top + 2, c.y, room.bottom - 2);


			cached = new Rect(c.x-1, c.y-1, c.x+1, c.y+1);
			if (connection != null) connection.connSpace = cached;
		}

		return cached;
	}
}
