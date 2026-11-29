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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;

public class SecretGardenRoom extends SecretRoom {
	
	@Override
	public void paint(Level level) {
		java.util.Iterator<com.shatteredpixel.shatteredpixeldungeon.items.Item> planned =
				level.contentBuild == null ? null : level.contentBuild.take(this).iterator();
		SecretGardenRoom.<Plant.Seed, Foliage>paint(this, () -> level.map, level::width,
				level::pointToCell, this::entrance, this::xyToPatchCoords,
				kind -> planned != null ? (Plant.Seed) planned.next() : kind == 0 ? new Starflower.Seed()
						: kind == 1 ? new WandOfRegrowth.Seedpod.Seed() : new WandOfRegrowth.Dewcatcher.Seed(),
				cell -> level.plants.get(cell) != null, (seed, cell) -> level.plant(seed, cell),
				() -> {
					Foliage light = (Foliage) level.blobs.get(Foliage.class);
					return light == null ? new Foliage() : light;
				}, (light, cell) -> light.seed(level, cell, 1),
				light -> level.blobs.put(Foliage.class, light), null);
	}

	/** Seed kinds: 0 starflower, 1 seedpod, 2 dewcatcher. Foliage is resolved last. */
	public static <S, F> void paint(Room room, int[] map, int width, IntFunction<S> seed,
			IntPredicate occupied, ObjIntConsumer<S> plant, Supplier<F> foliage,
			ObjIntConsumer<F> lightSeed, Consumer<F> publish, java.util.Random common) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width,
				() -> room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
						: room.connected.values().iterator().next(),
				(x, y) -> room instanceof SecretGardenRoom ? ((SecretGardenRoom) room).xyToPatchCoords(x, y)
						: (x - room.left - 1) + (y - room.top - 1) * (room.width() - 2),
				seed, occupied, plant, foliage, lightSeed, publish, common);
	}

	private static <S, F> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			ToIntFunction<Point> cell, Supplier<Door> entrance, ToIntBiFunction<Integer, Integer> patch,
			IntFunction<S> seed, IntPredicate occupied, ObjIntConsumer<S> plant, Supplier<F> foliage,
			ObjIntConsumer<F> lightSeed, Consumer<F> publish, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.GRASS);
			boolean[] grass = Patch.generate(room.width() - 2, room.height() - 2, .5f, 0, true, common);
			for (int y = room.top + 1; y < room.bottom; y++) {
				for (int x = room.left + 1; x < room.right; x++) {
					if (grass[patch.applyAsInt(x, y)]) map.get()[y * width.getAsInt() + x] = Terrain.HIGH_GRASS;
				}
			}
			entrance.get().set(Door.Type.HIDDEN);
			plant(room, seed.apply(0), cell, occupied, plant);
			plant(room, seed.apply(1), cell, occupied, plant);
			plant(room, seed.apply(2), cell, occupied, plant);
			plant(room, seed.apply(Random.Int(2, common) == 0 ? 1 : 2), cell, occupied, plant);
			F light = foliage.get();
			for (int y = room.top + 1; y < room.bottom; y++) {
				for (int x = room.left + 1; x < room.right; x++) {
					lightSeed.accept(light, x + width.getAsInt() * y);
				}
			}
			publish.accept(light);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static <S> void plant(Room room, S seed, ToIntFunction<Point> cell,
			IntPredicate occupied, ObjIntConsumer<S> plant) {
		int pos;
		do { pos = cell.applyAsInt(room.random()); } while (occupied.test(pos));
		plant.accept(seed, pos);
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}
	
	protected int xyToPatchCoords(int x, int y){
		return (x-left-1) + ((y-top-1) * (width()-2));
	}
}
