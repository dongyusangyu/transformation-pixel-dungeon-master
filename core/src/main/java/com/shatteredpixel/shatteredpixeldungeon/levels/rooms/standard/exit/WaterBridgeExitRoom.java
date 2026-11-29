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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.WaterBridgeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.EntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.WaterBridgeEntranceRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Rect;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

public class WaterBridgeExitRoom extends WaterBridgeRoom {




	@Override
	public void paint(Level level) {
		EntranceRoom.paintTransition(this, level, () -> super.paint(level),
				WaterBridgeEntranceRoom.validPlacement(() -> spaceRect, level::cellToPoint,
						cell -> level.findMob(cell) != null), Terrain.EXIT, true, false,
				cell -> level.transitions.add(new LevelTransition(level, cell, LevelTransition.Type.REGULAR_EXIT)));
	}

	public void paint(int[] map, int width, java.util.Random source, IntPredicate occupied,
			BiConsumer<Integer, LevelTransition.Type> transition) {
		paint(this, map, width, source, occupied, transition);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source, IntPredicate occupied,
			BiConsumer<Integer, LevelTransition.Type> transition) {
		paint(room, map, width, source, occupied, transition, ignored -> {});
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source, IntPredicate occupied,
			BiConsumer<Integer, LevelTransition.Type> transition, Consumer<Rect> cacheSpace) {
		Rect[] space = new Rect[1];
		EntranceRoom.paintTransition(room, map, width, source,
				() -> WaterBridgeRoom.paint(room, map, width, source, value -> { space[0] = value; cacheSpace.accept(value); }),
				point -> point.x + point.y * width,
				WaterBridgeEntranceRoom.validPlacement(() -> room instanceof WaterBridgeExitRoom ? ((WaterBridgeExitRoom) room).spaceRect
						: space[0], cell -> new Point(cell % width, cell / width), occupied), Terrain.EXIT, true, false,
				cell -> transition.accept(cell, LevelTransition.Type.REGULAR_EXIT));
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
