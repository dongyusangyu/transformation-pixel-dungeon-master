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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public class GardenRoom extends SpecialRoom {

	public void paint( Level level ) {
		if (level.contentBuild != null) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.HIGH_GRASS);
			Painter.fill(level, this, 2, Terrain.GRASS);
			entrance().set(Door.Type.LOCKED);
			int count = level.contentBuild.source(this).rewards.size();
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : level.contentBuild.take(this, 0, count - 1)) {
				level.plant((Plant.Seed) item, plantPos(this, level.width(), cell -> level.plants.get(cell) != null));
			}
			level.addItemToSpawn(level.contentBuild.takeOne(this, count - 1));
			Foliage light = (Foliage) level.blobs.get(Foliage.class);
			if (light == null) light = new Foliage();
			for (int y = top + 1; y < bottom; y++) {
				for (int x = left + 1; x < right; x++) light.seed(level, x + level.width() * y, 1);
			}
			level.blobs.put(Foliage.class, light);
			return;
		}
		GardenRoom.<Plant.Seed, Foliage>paint(this, level.map, level.width(), Dungeon.depth,
				ignored -> level.addItemToSpawn(new IronKey(Dungeon.depth)), Sungrass.Seed::new, BlandfruitBush.Seed::new,
				cell -> level.plants.get(cell) != null, level::plant,
				() -> {
					Foliage light = (Foliage) level.blobs.get(Foliage.class);
					return light == null ? new Foliage() : light;
				}, (light, cell) -> light.seed(level, cell, 1),
				light -> level.blobs.put(Foliage.class, light), null);
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static <T, F> void paint(Room room, int[] map, int width, int depth, IntConsumer key,
			Supplier<T> sungrass, Supplier<T> blandfruit, IntPredicate occupied, ObjIntConsumer<T> plant,
			Supplier<F> foliage, ObjIntConsumer<F> seed, Consumer<F> store, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.HIGH_GRASS);
			Painter.fill(map, width, room.left + 2, room.top + 2, room.width() - 4, room.height() - 4, Terrain.GRASS);

			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.LOCKED);
			key.accept(depth);

			int bushes = Random.Int(3, common);
			if (bushes == 0) {
				plant.accept(sungrass.get(), plantPos(room, width, occupied));
			} else if (bushes == 1) {
				plant.accept(blandfruit.get(), plantPos(room, width, occupied));
			} else if (Random.Int(5, common) == 0) {
				plant.accept(sungrass.get(), plantPos(room, width, occupied));
				plant.accept(blandfruit.get(), plantPos(room, width, occupied));
			}

			F light = foliage.get();
			for (int y = room.top + 1; y < room.bottom; y++) {
				for (int x = room.left + 1; x < room.right; x++) {
					seed.accept(light, x + width * y);
				}
			}
			store.accept(light);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}
	
	private static int plantPos(Room room, int width, IntPredicate occupied) {
		int pos;
		do {
			Point point = room.random();
			pos = point.x + point.y * width;
		} while (occupied.test(pos));
		return pos;
	}
}
