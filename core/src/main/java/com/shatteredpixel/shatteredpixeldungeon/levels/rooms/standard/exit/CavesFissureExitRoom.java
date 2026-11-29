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
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CavesFissureRoom;
import com.watabou.utils.PathFinder;

import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import com.watabou.utils.Point;

public class CavesFissureExitRoom extends CavesFissureRoom {

	public static void paint(Room room,
			int[] map, int width, java.util.Random generator,
			IntPredicate occupied,
			BiConsumer<Integer, LevelTransition.Type> transition) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			CavesFissureRoom.paint(room, map, width, generator);
			int exit;
			do {
				Point point = room.random(2);
				exit = point.x + point.y * width;
			} while (map[exit] == Terrain.CHASM || map[exit] == Terrain.EMPTY_SP
					|| occupied.test(exit));

			for (int offset : new int[]{-width, -1, 1, width}) {
				if (map[exit + offset] == Terrain.CHASM) map[exit + offset] = Terrain.EMPTY;
			}
			map[exit] = Terrain.EXIT;
			transition.accept(exit, LevelTransition.Type.REGULAR_EXIT);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}




	@Override
	public void paint(Level level) {
		super.paint(level);

		int exit;
		do {
			exit = level.pointToCell(random(2));

		} while (level.map[exit] == Terrain.CHASM
				|| level.map[exit] == Terrain.EMPTY_SP
				|| level.findMob(exit) != null);


		for (int i : PathFinder.NEIGHBOURS4){
			if (level.map[exit+i] == Terrain.CHASM) {
				Painter.set(level, exit + i, Terrain.EMPTY);
			}
		}

		Painter.set( level, exit, Terrain.EXIT );
		level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));

	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
