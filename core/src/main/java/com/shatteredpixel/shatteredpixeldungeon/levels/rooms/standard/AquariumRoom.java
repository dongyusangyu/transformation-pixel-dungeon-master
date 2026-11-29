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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

public class AquariumRoom extends StandardRoom {
	
	
	

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return super.canPlaceItem(p, l) && l.map[l.pointToCell(p)] != Terrain.WATER;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.map[l.pointToCell(p)] != Terrain.WATER;
	}

	public static boolean canPlaceItem(Room room, Point p, int[] map, int width) {
		return room.inside(p) && map[p.x + p.y * width] != Terrain.WATER;
	}

	public static boolean canPlaceCharacter(Room room, Point p, int[] map, int width) {
		return canPlaceItem(room, p, map, width);
	}

	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell, null, Piranha::random,
				pos -> level.findMob(pos) != null, (fish, pos) -> {
			fish.pos = pos;
			level.mobs.add(fish);
		});
	}

	public static <T> void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.Random source,
			java.util.function.Supplier<T> fishFactory, java.util.function.IntPredicate occupied,
			java.util.function.ObjIntConsumer<T> addFish) {
		paint(room, map, width, point -> point.x + point.y * width.getAsInt(), source,
				fishFactory, occupied, addFish);
	}

	private static <T> void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.function.ToIntFunction<Point> cell,
			java.util.Random source, java.util.function.Supplier<T> fishFactory,
			java.util.function.IntPredicate occupied, java.util.function.ObjIntConsumer<T> addFish) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		StandardBridgeRoom.fill(map, width, room, 2, Terrain.EMPTY_SP);
		StandardBridgeRoom.fill(map, width, room, 3, Terrain.WATER);
		
		int minDim = Math.min(room.width(), room.height());
		int numFish = (minDim - 4)/3; //1-3 fish, depending on room size
		
		for (int i=0; i < numFish; i++) {
			T piranha = fishFactory.get();
			int pos;
			do {
				Point point = room.random(3);
				pos = cell.applyAsInt(point);
			} while (map.get()[pos] != Terrain.WATER || occupied.test(pos));
			addFish.accept(piranha, pos);
		}
		
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}
	
}
