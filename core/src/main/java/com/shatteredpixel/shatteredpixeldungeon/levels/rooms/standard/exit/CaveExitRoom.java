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
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.CaveRoom;
import com.watabou.utils.Point;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

public class CaveExitRoom extends CaveRoom {





	@Override
	public void paint(Level level) {
		super.paint(level);
		placeTransition(this, level.map, level.width(), null, false,
				cell -> level.findMob(cell) != null,
				(cell, type) -> level.transitions.add(new LevelTransition(level, cell, type)));
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator,
			IntPredicate occupied, BiConsumer<Integer, LevelTransition.Type> transition) {
		CaveRoom.paint(room, map, width, generator);
		placeTransition(room, map, width, generator, false, occupied, transition);
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
