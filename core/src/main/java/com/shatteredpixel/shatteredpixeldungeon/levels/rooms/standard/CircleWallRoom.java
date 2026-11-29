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
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.Consumer;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class CircleWallRoom extends StandardRoom {


	@Override
	public void paint(Level level) {
		paintCircle(this, () -> level.map, level::width, Terrain.WALL);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		paintCircle(room, () -> map, () -> width, Terrain.WALL);
	}

	static void paintCircle(Room room, Supplier<int[]> map, IntSupplier width, int innerTile) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);

		Painter.fillEllipse(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			if (door.x == room.left || door.x == room.right){
				Painter.drawInside(map, width, room, door, room.width()/2, Terrain.EMPTY);
			} else {
				Painter.drawInside(map, width, room, door, room.height()/2, Terrain.EMPTY);
			}
		}

		Painter.fillEllipse(map, width, room.left+3, room.top+3, room.width()-6, room.height()-6, innerTile);
	}

	protected static void paintStair(Room room, Supplier<int[]> map, ToIntFunction<Point> cell,
			Supplier<int[]> neighbours, ObjIntConsumer<Point> set, Consumer<Point> transition,
			int tile, java.util.Random generator) {
		Point p = room.center();
		int center = cell.applyAsInt(p);
		for (int offset : neighbours.get()) {
			if (map.get()[center+2*offset] == Terrain.WALL) {
				// This write uses the precomputed cell, not another point-to-cell callback.
				map.get()[center+offset] = Terrain.EMPTY;
			}
		}
		set.accept(p, tile);
		transition.accept(p);
		int xDir = 0, yDir = 0;
		if (Random.Int(2, generator) == 0) xDir = Random.Int(2, generator) == 0 ? 1 : -1;
		else yDir = Random.Int(2, generator) == 0 ? 1 : -1;
		p.x += 2*xDir;
		p.y += 2*yDir;
		while (map.get()[cell.applyAsInt(p)] == Terrain.WALL) {
			set.accept(p, Terrain.EMPTY);
			p.x += xDir;
			p.y += yDir;
		}
	}
}
