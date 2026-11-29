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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RegionDecoBridgeRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

public class RegionDecoBridgeExitRoom extends RegionDecoBridgeRoom {




	@Override
	public void paint(Level level) {
		super.paint(level);

		int exit = stairCell(this, () -> spaceRect, () -> level.map, level::pointToCell,
				level::cellToPoint, () -> PathFinder.NEIGHBOURS8, ignored -> false);

		Painter.set( level, exit, Terrain.EXIT );
		level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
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
			RegionDecoBridgeRoom.paint(room, map, width, generator, value -> { space[0] = value; cacheSpace.accept(value); });
			int exit = stairCell(room, () -> space[0], () -> map, p -> p.x+p.y*width,
					cell -> new Point(cell%width, cell/width),
					() -> new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1}, occupied);
			map[exit] = Terrain.EXIT;
			transition.accept(exit, LevelTransition.Type.REGULAR_EXIT);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
