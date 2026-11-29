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
import com.watabou.utils.Rect;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import java.util.function.Consumer;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ChasmBridgeRoom;
import com.watabou.utils.Point;

public class ChasmBridgeExitRoom extends ChasmBridgeRoom {




    @Override public void paint(Level level) {
        paint(this, level.map, level.width(), null, cell -> level.findMob(cell) != null, (cell, type) -> level.transitions.add(new LevelTransition(level, cell, type)));
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            BiConsumer<Integer, LevelTransition.Type> transition) {
        paint(room, map, width, generator, ignored -> false, transition);
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
        paint(room, map, width, generator, occupied, transition, ignored -> {});
    }

    public static void paint(Room room, int[] map, int width, java.util.Random generator,
            IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition, Consumer<Rect> cacheSpace) {
        java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
        try {
            Rect[] space = new Rect[1];
            ChasmBridgeRoom.paint(room, map, width, generator, value -> { space[0] = value; cacheSpace.accept(value); });

		int exit;
		do {
			exit = cell(room.random(2), width);

		} while (space[0].inside(new Point(exit % width, exit / width)) || occupied.test(exit));

		for (int i : new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1}){
			map[exit + i] = Terrain.EMPTY;
		}

		map[exit] = Terrain.EXIT ;
		transition.accept(exit, LevelTransition.Type.REGULAR_EXIT);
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
