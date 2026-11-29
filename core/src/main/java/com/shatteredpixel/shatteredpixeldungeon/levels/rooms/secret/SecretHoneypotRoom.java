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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;

import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SecretHoneypotRoom extends SecretRoom {
	
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell, this::entrance,
				kind -> level.contentBuild != null ? level.contentBuild.takeOne(this, kind)
						: kind == 0 ? new Honeypot.ShatteredPot() : kind == 1 ? new Honeypot() : randomBomb(level),
				(item, cell) -> level.drop(item, cell), cell -> level.heaps.get(cell) != null,
				Bee::new, (bee, depth) -> { bee.spawn(depth); bee.HP = bee.HT; }, Dungeon::scalingDepth,
				(bee, cell) -> { bee.pos = cell; level.mobs.add(bee); },
				(bee, cell) -> bee.setPotInfo(cell, null), null);
	}

	/** Item kinds: 0 shattered pot, 1 honeypot, 2 random bomb. */
	public static <T, B> void paint(Room room, int[] map, int width, IntFunction<T> item,
			ObjIntConsumer<T> drop, IntPredicate occupied, Supplier<B> bee,
			ObjIntConsumer<B> spawn, IntSupplier depth, ObjIntConsumer<B> add,
			ObjIntConsumer<B> potInfo, java.util.Random common) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width,
				() -> room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
						: room.connected.values().iterator().next(),
				item, drop, occupied, bee, spawn, depth, add, potInfo, common);
	}

	private static <T, B> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			ToIntFunction<Point> cell, Supplier<Door> entrance, IntFunction<T> item,
			ObjIntConsumer<T> drop, IntPredicate occupied, Supplier<B> bee,
			ObjIntConsumer<B> spawn, IntSupplier depth, ObjIntConsumer<B> add,
			ObjIntConsumer<B> potInfo, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Point p = room.center();
			p.x = (p.x + entrance.get().x) / 2;
			p.y = (p.y + entrance.get().y) / 2;
			T pot = item.apply(0);
			drop.accept(pot, cell.applyAsInt(p));
			B guardian = bee.get();
			spawn.accept(guardian, depth.getAsInt());
			add.accept(guardian, cell.applyAsInt(p));
			potInfo.accept(guardian, cell.applyAsInt(p));
			placeItem(room, item.apply(1), cell, occupied, drop);
			placeItem(room, item.apply(2), cell, occupied, drop);
			entrance.get().set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static <T> void placeItem(Room room, T item, ToIntFunction<Point> cell,
			IntPredicate occupied, ObjIntConsumer<T> drop) {
		int pos;
		do { pos = cell.applyAsInt(room.random()); } while (occupied.test(pos));
		drop.accept(item, pos);
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static Item randomBomb(Level level) {
		java.util.Random source = level.itemGenerationRandom();
		if (source == null) return new Bomb().random();
		Generator.State state = Generator.snapshot();
		Item result = GenerationPlan.randomItem(Bomb.class, GenerationPlan.Context.capture(), state, source).create();
		Generator.restore(state);
		return result;
	}
}
