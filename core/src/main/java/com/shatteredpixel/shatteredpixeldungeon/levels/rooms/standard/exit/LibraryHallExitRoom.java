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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LibraryHallRoom;
import com.watabou.utils.Point;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.*;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;

public class LibraryHallExitRoom extends LibraryHallRoom {



	@Override
	public void paint(Level level) {
		super.paint(level);

		while (true){
			Point p = random(2);

			if (level.map[level.pointToCell(p)] == Terrain.REGION_DECO){
				int exit = level.pointToCell(p);
				Painter.set( level, exit, Terrain.EXIT );

				level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
				return;
			}
		}

	}


    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            BiConsumer<Integer, LevelTransition.Type> transition) {
        EntranceRoom.paintTransition(room, map, width, generator,
                () -> LibraryHallRoom.paint(room, map, width, generator),
                p -> p.x+p.y*width, cell -> map[cell] == Terrain.REGION_DECO,
                Terrain.EXIT, false, false,
                cell -> transition.accept(cell, LevelTransition.Type.REGULAR_EXIT));
    }

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
