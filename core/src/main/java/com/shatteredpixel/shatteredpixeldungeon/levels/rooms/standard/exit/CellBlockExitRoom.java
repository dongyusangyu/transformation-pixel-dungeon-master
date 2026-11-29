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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.BiConsumer;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CellBlockRoom;
import com.watabou.utils.Point;

public class CellBlockExitRoom extends CellBlockRoom {



    @Override public void paint(Level level) {
        paint(this, level.map, level.width(), null,
                (cell, type) -> level.transitions.add(new LevelTransition(level, cell, type)));
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            BiConsumer<Integer, LevelTransition.Type> transition) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            CellBlockRoom.paint(room, map, width, generator);

		while (true){
			Point p = room.random(3);

			if (map[cell(p, width)] == Terrain.EMPTY_SP){
				boolean valid = true;
				for (int i : new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1}){
					if (map[cell(p, width)+i] == Terrain.DOOR){
						valid = false;
					}
				}

				if (valid){
					int entrance = cell(p, width);
					map[entrance] = Terrain.EXIT ;

					transition.accept(entrance, LevelTransition.Type.REGULAR_EXIT);
					return;
				}
			}
		}
        } finally {
            if (generator != null) room.swapLayoutRandom(previous);
        }
    }

    private static int cell(Point point, int width) {
        return point.x + point.y * width;
    }


	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
