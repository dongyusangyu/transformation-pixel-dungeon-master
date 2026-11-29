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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;

//doesn't look much like a bridge, but can easily use it internally
public class RegionDecoBridgeRoom extends StandardBridgeRoom {

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		paint(room, map, width, generator, ignored -> {});
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator, Consumer<Rect> cacheSpace) {
		if (room instanceof RegionDecoBridgeRoom) {
			RegionDecoBridgeRoom live = (RegionDecoBridgeRoom)room;
			StandardBridgeRoom.paint(room, map, width, generator, live::maxBridgeWidth, live::spaceTile, live::bridgeTile,
					value -> { live.spaceRect = value; cacheSpace.accept(value); }, value -> live.bridgeRect = value);
		} else {
			StandardBridgeRoom.paint(room, map, width, generator, dimension -> 1,
					() -> Terrain.REGION_DECO_ALT, () -> Terrain.EMPTY_SP, cacheSpace, ignored -> {});
		}
	}

	protected static int stairCell(Room room, Supplier<Rect> space, Supplier<int[]> map,
			ToIntFunction<Point> cell, IntFunction<Point> point, Supplier<int[]> neighbours, IntPredicate occupied) {
		int stair;
		boolean valid;
		do {
			valid = true;
			stair = cell.applyAsInt(room.random(2));
			if (space.get().inside(point.apply(stair))) {
				valid = false;
			} else {
				for (int offset : neighbours.get()) {
					if (map.get()[stair+offset] == Terrain.REGION_DECO_ALT) valid = false;
				}
			}
		} while (!valid || occupied.test(stair));
		return stair;
	}

	protected int maxBridgeWidth( int roomDimension ) {
		return 1;
	}

	protected int spaceTile(){
		return spaceTile(RegionDecoBridgeRoom.class);
	}

	@Override
	protected int bridgeTile() {
		return Terrain.EMPTY_SP;
	}
}
