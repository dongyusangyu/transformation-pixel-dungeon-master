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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.IntPredicate;
import java.util.function.BiConsumer;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RuinsRoom;
import com.watabou.utils.Point;
import com.watabou.utils.PathFinder;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class RuinsExitRoom extends RuinsRoom {





	public static void placeTransition(Room room, int[] map, int width, java.util.Random generator,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
		placeTransition(room, () -> map, p -> p.x + p.y * width, generator,
				() -> new int[]{-width, -1, 1, width},
				() -> new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1},
				occupied, transition);
	}

	private static void placeTransition(Room room, Supplier<int[]> map, ToIntFunction<Point> toCell,
			java.util.Random generator, Supplier<int[]> neighbours4, Supplier<int[]> neighbours8,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			int cell;
			int tries = 30;
			boolean valid;
			do {
				Point point = room.random(2);
				cell = toCell.applyAsInt(point);

				//need extra logic here as these rooms can spawn small and cramped in very rare cases
				if (tries-- > 0){
					valid = map.get()[cell] != Terrain.WALL && !occupied.test(cell);
				} else {
					valid = false;
					for (int i : neighbours4.get()){
						if (map.get()[cell+i] != Terrain.WALL && map.get()[cell+i] != Terrain.REGION_DECO){
							valid = true;
						}
					}
					valid = valid && !occupied.test(cell);
				}
			} while (!valid);
			map.get()[cell] = Terrain.EXIT;

			for (int i : neighbours8.get()){
				map.get()[cell+i] = Terrain.EMPTY;
			}

			transition.accept(cell, LevelTransition.Type.REGULAR_EXIT);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	@Override
	public void paint(Level level) {
		super.paint(level);

		placeTransition(this, () -> level.map, level::pointToCell, null,
				() -> PathFinder.NEIGHBOURS4, () -> PathFinder.NEIGHBOURS8,
				cell -> level.findMob(cell) != null,
				(cell, type) -> level.transitions.add(new LevelTransition(level, cell, type)));
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
