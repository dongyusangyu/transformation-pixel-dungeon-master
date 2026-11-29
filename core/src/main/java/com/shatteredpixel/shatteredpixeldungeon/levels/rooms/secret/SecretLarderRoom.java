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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.watabou.utils.Point;

import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SecretLarderRoom extends SecretRoom {
	
	@Override
	public int minHeight() {
		return 6;
	}
	
	@Override
	public int minWidth() {
		return 6;
	}
	
	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY_SP);
			Point c = center();
			Painter.fill(level, c.x - 1, c.y - 1, 3, 3, Terrain.WATER);
			int center = level.pointToCell(c);
			level.map[center] = Terrain.GRASS;
			level.plant((com.shatteredpixel.shatteredpixeldungeon.plants.Plant.Seed)
					level.contentBuild.takeOne(this, 0), center);
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : level.contentBuild.take(this)) {
				int pos;
				do { pos = level.pointToCell(random()); }
				while (level.map[pos] != Terrain.EMPTY_SP || level.heaps.get(pos) != null);
				level.drop(item, pos);
			}
			entrance().set(Door.Type.HIDDEN);
			return;
		}
		paint(this, () -> level.map, level::width, level::pointToCell, this::entrance,
				BlandfruitBush.Seed::new, (seed, cell) -> level.plant(seed, cell), Dungeon::scalingDepth,
				kind -> kind == 1 ? new Pasty() : new ChargrilledMeat(),
				cell -> level.heaps.get(cell) != null, (food, cell) -> level.drop(food, cell), null);
	}

	/** Food kinds: 0 is meat, 1 is a pasty. Factories run before placement searches. */
	public static <S, T> void paint(Room room, int[] map, int width, Supplier<S> seed,
			ObjIntConsumer<S> plant, IntSupplier depth, IntFunction<T> food,
			IntPredicate occupied, ObjIntConsumer<T> drop, java.util.Random common) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width,
				() -> room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
						: room.connected.values().iterator().next(), seed, plant, depth, food, occupied, drop, common);
	}

	private static <S, T> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			ToIntFunction<Point> cell, Supplier<Door> entrance, Supplier<S> seed,
			ObjIntConsumer<S> plant, IntSupplier depth, IntFunction<T> food,
			IntPredicate occupied, ObjIntConsumer<T> drop, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY_SP);
			Point c = room.center();
			fill(map, width, c.x - 1, c.y - 1, 3, 3, Terrain.WATER);
			int center = c.x + c.y * width.getAsInt();
			map.get()[center] = Terrain.GRASS;
			plant.accept(seed.get(), cell.applyAsInt(c));
			int extraFood = (int) (Hunger.STARVING - Hunger.HUNGRY) * (1 + depth.getAsInt() / 5);
			while (extraFood > 0) {
				T item;
				if (extraFood >= Hunger.STARVING) {
					item = food.apply(1); extraFood -= Hunger.STARVING;
				} else {
					item = food.apply(0); extraFood -= Hunger.STARVING - Hunger.HUNGRY;
				}
				int pos;
				do { pos = cell.applyAsInt(room.random()); }
				while (map.get()[pos] != Terrain.EMPTY_SP || occupied.test(pos));
				drop.accept(item, pos);
			}
			entrance.get().set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}
}
