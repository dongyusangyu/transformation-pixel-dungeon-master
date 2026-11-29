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
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.GameMath;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

public class HallwayRoom extends StandardRoom {



	//FIXME lots of copy-pasta from tunnel rooms here
	@Override
	public void paint(Level level) {

		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );

		Rect c = getConnectionSpace();
		paintPaths(this, () -> level.map, level::width, c);
		boolean statueCenter = Random.Int(2) == 0;
		if (EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex())) {
			Carpet carpet = new Carpet();
			carpet.setRect(c.left, c.top, 3, 3);
			if (isEntrance()) {
				Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.ENTRANCE_SP);
				carpet.overrideTile(1, 1, Carpet.CITY_ENTRANCE);
			} else if (isExit()) {
				Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.EXIT);
				carpet.overrideTile(1, 1, Carpet.SKIP);
			} else if (statueCenter) {
				Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.STATUE_SP);
				carpet.overrideTile(1, 1, Carpet.CITY_STATUE);
			} else {
				Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.REGION_DECO_ALT);
				carpet.overrideTile(1, 1, Carpet.CITY_PEDESTAL);
			}
			level.customTiles.add(carpet);
		} else if (statueCenter) {
			Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.STATUE_SP);
		} else {
			Painter.fill(level, c.left + 1, c.top + 1, 1, 1, Terrain.REGION_DECO_ALT);
		}
		for (Door door : connected.values()) door.set(Door.Type.REGULAR);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
			Rect center = connectionSpace(room);
			paintPaths(room, () -> map, () -> width, center);
			boolean statue = Random.Int(2, generator) == 0;
			int tile = room.isEntrance() ? Terrain.ENTRANCE_SP : room.isExit() ? Terrain.EXIT
					: statue ? Terrain.STATUE_SP : Terrain.REGION_DECO_ALT;
			Painter.fill(map, width, center.left+1, center.top+1, 1, 1, tile);
			for (Door door : room.connected.values()) door.set(Door.Type.REGULAR);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintPaths(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, Rect c) {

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

			Painter.drawLine( map, width, start, mid, Terrain.EMPTY_SP );
			Painter.drawLine( map, width, mid, end, Terrain.EMPTY_SP );

		}

		Painter.fill(map, width.getAsInt(), c.left, c.top, 3, 3, Terrain.EMPTY_SP);
	}

	//returns the space which all doors must connect to (usually 1 cell, but can be more)
	//Note that, like rooms, this space is inclusive to its right and bottom sides
	protected Rect getConnectionSpace(){
		return connectionSpace(this);
	}

	private static Rect connectionSpace(Room room) {
		Point c = room.center();

		c.x = (int) GameMath.gate(room.left + 2, c.x, room.right - 2);
		c.y = (int) GameMath.gate(room.top + 2, c.y, room.bottom - 2);

		return new Rect(c.x-1, c.y-1, c.x+1, c.y+1);
	}

	//returns a point equidistant from all doors this room has
	protected final Point getDoorCenter(){
		PointF doorCenter = new PointF(0, 0);

		for (Door door : connected.values()) {
			doorCenter.x += door.x;
			doorCenter.y += door.y;
		}

		Point c = new Point((int)doorCenter.x / connected.size(), (int)doorCenter.y / connected.size());
		if (Random.Float() < doorCenter.x % 1) c.x++;
		if (Random.Float() < doorCenter.y % 1) c.y++;
		c.x = (int) GameMath.gate(left+2, c.x, right-2);
		c.y = (int)GameMath.gate(top+2, c.y, bottom-2);

		return c;
	}

}
