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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PillarsRoom;

import com.watabou.utils.Point;

public class PillarsEntranceRoom extends PillarsRoom {



    @Override public void paint(Level level) {
        paint(this, level.map, level.width(), null, cell -> level.findMob(cell) != null, (cell, type) -> level.transitions.add(new LevelTransition(level, cell, type)));
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            BiConsumer<Integer, LevelTransition.Type> transition) {
        paint(room, map, width, generator, ignored -> false, transition);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            PillarsRoom.paint(room, map, width, generator);

		int entrance;
		boolean valid;
		do {
			entrance = cell(room.random(2), width);
			valid = true;

			for (int i : new int[]{-width, -1, 1, width}){
				if (i == -width) continue;
				if (map[entrance+i] == Terrain.WALL){
					valid = false;
				}
			}

		} while (occupied.test(entrance) || map[entrance] == Terrain.WALL || !valid);
		map[entrance] = Terrain.ENTRANCE ;

		transition.accept(entrance, LevelTransition.Type.REGULAR_ENTRANCE);
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

    private static int cell(Point point, int width) {
        return point.x + point.y * width;
    }

}
