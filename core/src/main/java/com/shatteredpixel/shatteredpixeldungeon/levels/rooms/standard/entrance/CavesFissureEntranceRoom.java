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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CavesFissureRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

public class CavesFissureEntranceRoom extends CavesFissureRoom {

	public static void paint(Room room,
			int[] map, int width, java.util.Random generator,
			IntPredicate occupied,
			BiConsumer<Integer, LevelTransition.Type> transition) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			CavesFissureRoom.paint(room, map, width, generator);
			int entrance;
			do {
				Point point = room.random(2);
				entrance = point.x + point.y * width;
			} while (map[entrance] == Terrain.CHASM || map[entrance] == Terrain.EMPTY_SP
					|| occupied.test(entrance));

			for (int offset : new int[]{-width, -1, 1, width}) {
				if (map[entrance + offset] == Terrain.CHASM) map[entrance + offset] = Terrain.EMPTY;
			}
			map[entrance] = Terrain.ENTRANCE;
			transition.accept(entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}




	@Override
	public void paint(Level level) {
		super.paint(level);

		int entrance;
		do {
			entrance = level.pointToCell(random(2));

		} while (level.map[entrance] == Terrain.CHASM || level.map[entrance] == Terrain.EMPTY_SP || level.findMob(entrance) != null);


		for (int i : PathFinder.NEIGHBOURS4){
			if (level.map[entrance+i] == Terrain.CHASM) {
				Painter.set(level, entrance + i, Terrain.EMPTY);
			}
		}

		Painter.set( level, entrance, Terrain.ENTRANCE );
		level.transitions.add(new LevelTransition(level, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

	}
}
