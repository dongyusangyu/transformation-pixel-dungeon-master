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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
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
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SecretLaboratoryRoom extends SecretRoom {
	
	private static final HashMap<Class<? extends Potion>, Float> potionChances = new LinkedHashMap<>();
	static{
		potionChances.put(PotionOfHealing.class,        1f);
		potionChances.put(PotionOfMindVision.class,     2f);
		potionChances.put(PotionOfFrost.class,          3f);
		potionChances.put(PotionOfLiquidFlame.class,    3f);
		potionChances.put(PotionOfToxicGas.class,       3f);
		potionChances.put(PotionOfHaste.class,          4f);
		potionChances.put(PotionOfInvisibility.class,   4f);
		potionChances.put(PotionOfLevitation.class,     4f);
		potionChances.put(PotionOfParalyticGas.class,   4f);
		potionChances.put(PotionOfPurity.class,         4f);
		potionChances.put(PotionOfExperience.class,     6f);
	}

	public static LinkedHashMap<Class<? extends Potion>, Float> potionWeights() {
		return new LinkedHashMap<>(potionChances);
	}
	
	public void paint( Level level ) {
		if (level.contentBuild != null) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY_SP);
			entrance().set(Door.Type.HIDDEN);
			int center = level.pointToCell(center());
			level.map[center] = Terrain.ALCHEMY;
			Blob.seed(center, 1, Alchemy.class, level);
			for (Item item : level.contentBuild.take(this)) {
				int pos;
				do { pos = level.pointToCell(random()); }
				while (level.map[pos] != Terrain.EMPTY_SP || level.heaps.get(pos) != null);
				level.drop(item, pos);
			}
			return;
		}
		SecretLaboratoryRoom.<Item>paint(this, () -> level.map, level::width, level::pointToCell,
				cell -> Blob.seed(cell, 1, Alchemy.class, level), EnergyCrystal::new,
				(item, count) -> item.quantity(count), Reflection::newInstance,
				cell -> level.heaps.get(cell) != null, (item, cell) -> level.drop(item, cell),
				() -> Dungeon.generationVersion, ExoticCrystals::consumableExoticChance,
				level::itemGenerationRandom, null);
	}

	public static <T> void paint(Room room, int[] map, int width, IntConsumer alchemy,
			Supplier<T> crystal, ObjIntConsumer<T> quantity, Function<Class<? extends Potion>, T> potion,
			IntPredicate occupied, ObjIntConsumer<T> drop, IntSupplier version, DoubleSupplier exoticChance,
			Supplier<java.util.Random> items, java.util.Random common) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, alchemy, crystal, quantity,
				potion, occupied, drop, version, exoticChance, items, common);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			IntConsumer alchemy, Supplier<T> crystal, ObjIntConsumer<T> quantity,
			Function<Class<? extends Potion>, T> potion, IntPredicate occupied, ObjIntConsumer<T> drop,
			IntSupplier version, DoubleSupplier exoticChance, Supplier<java.util.Random> items, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(room, map, width, 0, Terrain.WALL);
			fill(room, map, width, 1, Terrain.EMPTY_SP);
			entrance(room).set(Door.Type.HIDDEN);
			Point pot = room.center();
			int x = pot.x, y = pot.y;
			int position = x + y * width.getAsInt();
			map.get()[position] = Terrain.ALCHEMY;
			x = pot.x;
			int stride = width.getAsInt();
			alchemy.accept(x + stride * pot.y);
			for (int i = 0; i < 2; i++) {
				position = position(room, map, cell, occupied);
				T energy = crystal.get();
				quantity.accept(energy, 3 + Random.Int(3, items.get()));
				drop.accept(energy, position);
			}
			int count = 2 + Random.Int(2, items.get());
			HashMap<Class<? extends Potion>, Float> chances = version.getAsInt() >= 3
					? new LinkedHashMap<>(potionChances) : new HashMap<>(potionChances);
			for (int i = 0; i < count; i++) {
				position = position(room, map, cell, occupied);
				Class<? extends Potion> type = Random.chances(chances, items.get());
				chances.put(type, 0f);
				if (ExoticPotion.regToExo.containsKey(type)) {
					if (Random.Float(items.get()) < exoticChance.getAsDouble()) type = ExoticPotion.regToExo.get(type);
				}
				drop.accept(potion.apply(type), position);
			}
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Room room, Supplier<int[]> map, IntSupplier width, int margin, int terrain) {
		int x = room.left + margin, y = room.top + margin;
		int w = room.width() - margin * 2, h = room.height() - margin * 2;
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static int position(Room room, Supplier<int[]> map, ToIntFunction<Point> cell, IntPredicate occupied) {
		int position;
		do { position = cell.applyAsInt(room.random()); }
		while (map.get()[position] != Terrain.EMPTY_SP || occupied.test(position));
		return position;
	}

	private static Door entrance(Room room) {
		return room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
	}
	
}
