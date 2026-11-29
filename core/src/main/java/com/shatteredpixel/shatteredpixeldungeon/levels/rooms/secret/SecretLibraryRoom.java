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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.function.DoubleSupplier;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SecretLibraryRoom extends SecretRoom {
	
	@Override
	public int minWidth() {
		return Math.max(7, super.minWidth());
	}
	
	@Override
	public int minHeight() {
		return Math.max(7, super.minHeight());
	}
	
	private static final HashMap<Class<? extends Scroll>, Float> scrollChances = new LinkedHashMap<>();
	static{
		scrollChances.put( ScrollOfIdentify.class,      1f );
		scrollChances.put( ScrollOfRemoveCurse.class,   2f );
		scrollChances.put( ScrollOfMirrorImage.class,   3f );
		scrollChances.put( ScrollOfRecharging.class,    3f );
		scrollChances.put( ScrollOfTeleportation.class, 3f );
		scrollChances.put( ScrollOfLullaby.class,       4f );
		scrollChances.put( ScrollOfMagicMapping.class,  4f );
		scrollChances.put( ScrollOfRage.class,          4f );
		scrollChances.put( ScrollOfRetribution.class,   4f );
		scrollChances.put( ScrollOfTerror.class,        4f );
		scrollChances.put( ScrollOfTransmutation.class, 6f );
	}

	public static LinkedHashMap<Class<? extends Scroll>, Float> scrollWeights() {
		return new LinkedHashMap<>(scrollChances);
	}
	
	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.BOOKSHELF);
			Painter.fillEllipse(() -> level.map, level::width, left + 2, top + 2,
					width() - 4, height() - 4, Terrain.EMPTY_SP);
			Door door = entrance();
			Painter.drawInside(() -> level.map, level::width, this, door,
					(door.x == left || door.x == right ? width() - 3 : height() - 3) / 2, Terrain.EMPTY_SP);
			door.set(Door.Type.HIDDEN);
			for (Item item : level.contentBuild.take(this)) {
				int pos;
				do { pos = level.pointToCell(random()); }
				while (level.map[pos] != Terrain.EMPTY_SP || level.heaps.get(pos) != null);
				level.drop(item, pos);
			}
			return;
		}
		SecretLibraryRoom.<Item>paint(this, () -> level.map, level::width, level::pointToCell,
				() -> Dungeon.generationVersion, level::itemGenerationRandom,
				ExoticCrystals::consumableExoticChance,
				type -> type == RubbingsTome.class ? new RubbingsTome() : Reflection.newInstance(type),
				cell -> level.heaps.get(cell) != null, (item, cell) -> level.drop(item, cell), null);
	}

	/** Creation may return GenerationPlan descriptors; a null item source still uses the global RNG. */
	public static <T> void paint(Room room, int[] map, int width, IntSupplier version,
			Supplier<java.util.Random> source, DoubleSupplier exotic,
			Function<Class<? extends Item>, T> create, IntPredicate occupied,
			ObjIntConsumer<T> drop, java.util.Random common) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width,
				version, source, exotic, create, occupied, drop, common);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			ToIntFunction<Point> cell, IntSupplier version, Supplier<java.util.Random> source,
			DoubleSupplier exotic, Function<Class<? extends Item>, T> create,
			IntPredicate occupied, ObjIntConsumer<T> drop, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.BOOKSHELF);
			ellipse(map, width, room.left + 2, room.top + 2, room.width() - 4, room.height() - 4);

			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			if (entrance.x == room.left || entrance.x == room.right) {
				drawInside(map, width, room, entrance, (room.width() - 3) / 2);
			} else {
				drawInside(map, width, room, entrance, (room.height() - 3) / 2);
			}
			entrance.set(Door.Type.HIDDEN);

			int n = 2 + Random.Int(2, source.get());
			HashMap<Class<? extends Scroll>, Float> chances = version.getAsInt() >= 3
					? new LinkedHashMap<>(scrollChances) : new HashMap<>(scrollChances);
			for (int i = 0; i < n; i++) {
				int pos;
				do { pos = cell.applyAsInt(room.random()); }
				while (map.get()[pos] != Terrain.EMPTY_SP || occupied.test(pos));

				Class<? extends Scroll> scrollCls = Random.chances(chances, source.get());
				chances.put(scrollCls, 0f);
				if (ExoticScroll.regToExo.containsKey(scrollCls)) {
					if (Random.Float(source.get()) < exotic.getAsDouble()) {
						scrollCls = ExoticScroll.regToExo.get(scrollCls);
					}
				}
				drop.accept(create.apply(scrollCls), pos);
			}
			int pos;
			do { pos = cell.applyAsInt(room.random()); }
			while (map.get()[pos] != Terrain.EMPTY_SP || occupied.test(pos));
			drop.accept(create.apply(RubbingsTome.class), pos);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static void ellipse(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h) {
		Painter.fillEllipse(map, width, x, y, w, h, Terrain.EMPTY_SP);
	}

	private static void drawInside(Supplier<int[]> map, IntSupplier width, Room room, Door entrance, int n) {
		Painter.drawInside(map, width, room, entrance, n, Terrain.EMPTY_SP);
	}
}
