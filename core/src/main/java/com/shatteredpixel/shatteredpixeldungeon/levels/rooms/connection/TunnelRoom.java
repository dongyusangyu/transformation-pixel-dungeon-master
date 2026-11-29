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
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

//tunnels along the rooms center, with straight lines
public class TunnelRoom extends ConnectionRoom {

	private java.util.Random explicitConnectionRandom;

	public void paint(Level level) {
		paintLive(this, TunnelRoom.class, level);
	}

	public static void paint(Room room, int[] map, int width, IntSupplier floor, java.util.Random source) {
		paintArray(room, TunnelRoom.class, map, width, floor, source);
	}

	static Rect paintPaths(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cellAt,
			IntSupplier tunnelTile, java.util.Random source, boolean live) {

		int floor = tunnelTile.getAsInt();

		Rect c = getConnectionSpace(room, source);

		for (Door door : room.connected.values()) {

			Point start;
			Point mid;
			Point end;

			start = new Point(door);
			if (start.x == room.left)        start.x++;
			else if (start.y == room.top)    start.y++;
			else if (start.x == room.right)  start.x--;
			else if (start.y == room.bottom) start.y--;

			int rightShift;
			int downShift;

			if (start.x < c.left)           rightShift = c.left - start.x;
 			else if (start.x > c.right)     rightShift = c.right - start.x;
			else                            rightShift = 0;

			if (start.y < c.top)            downShift = c.top - start.y;
			else if (start.y > c.bottom)    downShift = c.bottom - start.y;
			else                            downShift = 0;

			//always goes inward first
			if (door.x == room.left || door.x == room.right){
				mid = new Point(start.x + rightShift, start.y);
				end = new Point(mid.x, mid.y + downShift);

			} else {
				mid = new Point(start.x, start.y + downShift);
				end = new Point(mid.x + rightShift, mid.y);

			}

			Painter.drawLine(map, width, start, mid, floor);
			Painter.drawLine(map, width, mid, end, floor);
		}

		//fill in an extra diagonal tile at center randomly if we're a larger room with many connections
		//this makes the shape a bit more varied in these cases
		if (room.width() >= 7 && room.height() >= 7 && room.connected.size() >= 4 && c.square() == 0){
			int cell = cellAt.applyAsInt(new Point(c.left, c.top));
			int ofs = 2*Random.Int(4, source);
			int[] circle = null;
			if (!live) {
				int stride = width.getAsInt();
				circle = new int[]{-stride-1, -stride, -stride+1, 1, stride+1, stride, stride-1, -1};
			}

			//check that it doesn't create and extra tile of tunnel before doing so
			if (map.get()[cell + (live ? PathFinder.CIRCLE8 : circle)[(ofs+7)%8]] == floor
				&& map.get()[cell + (live ? PathFinder.CIRCLE8 : circle)[(ofs+1)%8]] == floor){
				int target = cell + (live ? PathFinder.CIRCLE8 : circle)[ofs];
				map.get()[target] = floor;
			}
		}

		for (Door door : room.connected.values()) {
			door.set( Door.Type.TUNNEL );
		}
		return c;
	}

	static Rect getConnectionSpace(Room room, java.util.Random source) {
		if (room instanceof TunnelRoom) {
			TunnelRoom tunnel = (TunnelRoom) room;
			java.util.Random previous = tunnel.explicitConnectionRandom;
			tunnel.explicitConnectionRandom = source;
			try { return tunnel.getConnectionSpace(); }
			finally { tunnel.explicitConnectionRandom = previous; }
		}
		if (RingTunnelRoom.class.isAssignableFrom(room.layoutType())) return RingTunnelRoom.connectionSpace(room, source);
		Point c = getDoorCenter(room, source);
		return new Rect(c.x, c.y, c.x, c.y);
	}

	//returns the space which all doors must connect to (usually 1 cell, but can be more)
	//Note that, like rooms, this space is inclusive to its right and bottom sides
	protected Rect getConnectionSpace(){
		Point c = getDoorCenter();

		return new Rect(c.x, c.y, c.x, c.y);
	}

	//returns a point equidistant from all doors this room has
	protected final Point getDoorCenter(){
		return getDoorCenter(this, connectionRandom());
	}

	protected final java.util.Random connectionRandom() {
		return explicitConnectionRandom;
	}

	static Point getDoorCenter(Room room, java.util.Random source) {
		PointF doorCenter = new PointF(0, 0);

		for (Door door : room.connected.values()) {
			doorCenter.x += door.x;
			doorCenter.y += door.y;
		}

		Point c = new Point((int)doorCenter.x / room.connected.size(), (int)doorCenter.y / room.connected.size());
		if (Random.Float(source) < doorCenter.x % 1) c.x++;
		if (Random.Float(source) < doorCenter.y % 1) c.y++;
		c.x = (int)GameMath.gate(room.left+1, c.x, room.right-1);
		c.y = (int)GameMath.gate(room.top+1, c.y, room.bottom-1);

		return c;
	}
}
