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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.HallwayRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.watabou.utils.Point;

public class HallwayExitRoom extends HallwayRoom {
	public static void paint(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			int[] map, int width, java.util.Random generator,
			java.util.function.BiConsumer<Integer, LevelTransition.Type> transition) {
		HallwayRoom.paint(room, map, width, generator);
		for (Point p : room.getPoints()) {
			int cell = p.x + p.y * width;
			if (map[cell] == Terrain.EXIT) {
				transition.accept(cell, LevelTransition.Type.REGULAR_EXIT);
				return;
			}
		}
		throw new IllegalStateException("Missing hallway exit");
	}


	@Override
	public void paint(Level level) {
		super.paint(level);

		int exit = -1;
		boolean cityCarpet = EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex());
		for ( Point p : getPoints()){
			int tile = level.map[level.pointToCell(p)];
			if ((cityCarpet && tile == Terrain.EXIT)
					|| (!cityCarpet && (tile == Terrain.STATUE_SP || tile == Terrain.REGION_DECO_ALT))){
				exit = level.pointToCell(p);
				break;
			}
		}
		if (!cityCarpet) {
			Painter.set(level, exit, Terrain.EXIT);
		}
		level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));

	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
