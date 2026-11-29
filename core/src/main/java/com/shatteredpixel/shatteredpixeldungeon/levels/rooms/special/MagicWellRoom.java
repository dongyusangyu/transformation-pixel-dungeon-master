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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.IntConsumer;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public class MagicWellRoom extends SpecialRoom {

	private static final Class<?>[] WATERS =
		{WaterOfAwareness.class, WaterOfHealth.class};
	
	public Class<?extends WellWater> overrideWater = null;
	
	public void paint( Level level ) {
		if (level.contentBuild != null) {
			paint(this, level.map, level.width(), () -> overrideWater,
					(water, cell) -> WellWater.seed(cell, 1, water, level), Dungeon.depth,
					ignored -> level.addItemToSpawn(level.contentBuild.takeOne(this, 0)), null);
			return;
		}
		paint(this, level.map, level.width(), () -> overrideWater,
				(water, cell) -> WellWater.seed(cell, 1, water, level), Dungeon.depth,
				ignored -> level.addItemToSpawn(new IronKey(Dungeon.depth)), null);
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static void paint(Room room, int[] map, int width, Class<? extends WellWater> overrideWater,
			ObjIntConsumer<Class<? extends WellWater>> seed, int depth, IntConsumer key, java.util.Random common) {
		paint(room, map, width, () -> overrideWater, seed, depth, key, common);
	}

	private static void paint(Room room, int[] map, int width, Supplier<Class<? extends WellWater>> overrideWater,
			ObjIntConsumer<Class<? extends WellWater>> seed, int depth, IntConsumer key, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);

			Point c = room.center();
			int cell = c.x + width * c.y;
			map[cell] = Terrain.WELL;
			Class<? extends WellWater> override = overrideWater.get();
			Class<? extends WellWater> waterClass = override != null ? override
					: WATERS[Random.Int(WATERS.length, common)].asSubclass(WellWater.class);
			seed.accept(waterClass, cell);

			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.LOCKED);
			key.accept(depth);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}
}
