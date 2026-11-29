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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatuesRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.BiConsumer;

public class StatuesExitRoom extends StatuesRoom {
	public static void paint(Room room, int[] map, int width, java.util.Random generator,
			BiConsumer<Integer, LevelTransition.Type> transition) {
		paint(room, map, width, generator, false, transition);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator,
			boolean cityCarpet, BiConsumer<Integer, LevelTransition.Type> transition) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			StatuesRoom.paint(room, map, width, generator);
			Point c = room.center();
			int exit = c.x + c.y * width;
			clearStairSurroundings(room, map, width, exit, cityCarpet);
			map[exit] = Terrain.EXIT;
			transition.accept(exit, LevelTransition.Type.REGULAR_EXIT);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}



	@Override
	public void paint(Level level) {
		super.paint(level);

		int exit = level.pointToCell(center());
		boolean cityCarpet = EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex());

		clearStairSurroundings(level, exit);

		Painter.set( level, exit, Terrain.EXIT );
		level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));

		if (cityCarpet) {
			Point c = level.cellToPoint(exit);
			for (CustomTilemap visual : level.customTiles) {
				if (visual instanceof Carpet && c.x >= visual.tileX && c.y >= visual.tileY
						&& c.x < visual.tileX + visual.tileW && c.y < visual.tileY + visual.tileH) {
					((Carpet) visual).overrideTile(exit, level, Carpet.SKIP);
					return;
				}
			}
			Carpet carpet = new Carpet();
			carpet.setRect(c.x-1, c.y-1, 3, 3);
			carpet.overrideTile(exit, level, Carpet.SKIP);
			level.customTiles.add(0, carpet);
		}

	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.pointToCell(p) != l.exit();
	}

}
