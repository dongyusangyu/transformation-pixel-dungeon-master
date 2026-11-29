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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatuesRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Point;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.BiConsumer;

public class StatuesEntranceRoom extends StatuesRoom {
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
			int entrance = c.x + c.y * width;
			clearStairSurroundings(room, map, width, entrance, cityCarpet);
			map[entrance] = Terrain.ENTRANCE_SP;
			transition.accept(entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}



	@Override
	public void paint(Level level) {
		super.paint(level);

		int entrance = level.pointToCell(center());
		boolean cityCarpet = EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex());

		clearStairSurroundings(level, entrance);

		Painter.set( level, entrance, Terrain.ENTRANCE_SP );
		level.transitions.add(new LevelTransition(level, entrance, LevelTransition.Type.REGULAR_ENTRANCE));

		// The room paints its own statues first; this small overlay only marks the
		// actual entrance and leaves the existing map and room layout untouched.
		if (cityCarpet) {
			Point c = level.cellToPoint(entrance);
			for (CustomTilemap visual : level.customTiles) {
				if (visual instanceof Carpet && c.x >= visual.tileX && c.y >= visual.tileY
						&& c.x < visual.tileX + visual.tileW && c.y < visual.tileY + visual.tileH) {
					((Carpet) visual).overrideTile(entrance, level, Carpet.CITY_ENTRANCE);
					return;
				}
			}
			Carpet carpet = new Carpet();
			carpet.setRect(c.x-1, c.y-1, 3, 3);
			carpet.overrideTile(entrance, level, Carpet.CITY_ENTRANCE);
			level.customTiles.add(0, carpet);
		}

	}
}
