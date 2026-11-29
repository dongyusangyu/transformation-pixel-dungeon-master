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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.SoulBlade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SacrificeRoom extends SpecialRoom {

	private static final float SOUL_BLADE_CHANCE = 0.10f;

	@Override
	public int minWidth() { return 7; }
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell,
				cell -> {
					SacrificialFire fire = Blob.seed(cell, 6 + Dungeon.scalingDepth() * 4,
							SacrificialFire.class, level);
					return reward -> fire.setPrize(reward);
				}, () -> level.contentBuild == null ? prize(level) : level.contentBuild.takeOne(this, 0), null);
	}

	/** Establish the fire before rolling its reward; only callbacks publish entities. */
	public static <T> void paint(Room room, int[] map, int width,
			IntFunction<Consumer<T>> fire, Supplier<T> prize, java.util.Random common) {
		paint(room, () -> map, () -> width, point -> point.x + point.y * width, fire, prize, common);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			IntFunction<Consumer<T>> fire, Supplier<T> prize, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.CHASM);

			Point c = room.center();
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			if (door.x == room.left || door.x == room.right) {
				if (door.y == c.y) c.y += Random.Int(2, common) == 0 ? -1 : +1;
				int distance = Math.abs(door.x - c.x) - 2;
				Point p = Painter.drawInside(map, width, room, door, distance, Terrain.EMPTY_SP);
				for (; p.y != c.y; p.y += p.y < c.y ? +1 : -1) {
					set(map, width, p, Terrain.EMPTY_SP);
				}
			} else {
				if (door.x == c.x) c.x += Random.Int(2, common) == 0 ? -1 : +1;
				int distance = Math.abs(door.y - c.y) - 2;
				Point p = Painter.drawInside(map, width, room, door, distance, Terrain.EMPTY_SP);
				for (; p.x != c.x; p.x += p.x < c.x ? +1 : -1) {
					set(map, width, p, Terrain.EMPTY_SP);
				}
			}

			Point statue = new Point(c);
			statue.x -= 2;
			if (statue.x > room.left) set(map, width, statue, Terrain.STATUE);
			statue.x += 2; statue.y -= 2;
			if (statue.y > room.top) set(map, width, statue, Terrain.STATUE);
			statue.y += 2; statue.x += 2;
			if (statue.x < room.right) set(map, width, statue, Terrain.STATUE);
			statue.x -= 2; statue.y += 2;
			if (statue.y < room.bottom) set(map, width, statue, Terrain.STATUE);

			fill(map, width, c.x - 1, c.y - 1, 3, 3, Terrain.EMBERS);
			set(map, width, c, Terrain.PEDESTAL);
			Consumer<T> receiver = fire.apply(cell.applyAsInt(c));
			receiver.accept(prize.get());
			door.set(Door.Type.EMPTY);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static void set(Supplier<int[]> map, IntSupplier width, Point point, int terrain) {
		int pos = point.x + point.y * width.getAsInt();
		map.get()[pos] = terrain;
	}

	public static Item prize( Level level ) {
		return prize(() -> Random.Float(level.itemGenerationRandom()),
				SacrificeRoom::soulBladePrize, () -> equipmentPrize(level));
	}

	/** Roll once, then request only the selected reward; callbacks may return pure descriptors. */
	public static <T> T prize(Supplier<Float> roll, Supplier<T> soulBlade, Supplier<T> equipment) {
		return roll.get() < SOUL_BLADE_CHANCE ? soulBlade.get() : equipment.get();
	}

	// The roll is passed separately so reward selection can be regression-tested
	// without changing the saved-floor behavior.
	static Item prize(Level level, float soulBladeRoll) {
		return prize(() -> soulBladeRoll, SacrificeRoom::soulBladePrize, () -> equipmentPrize(level));
	}

	private static Item equipmentPrize(Level level) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			GenerationPlan.Drop reward = GenerationPlan.roomEquipment(SacrificeRoom.class, GenerationPlan.Context.capture(), state, source);
			if (state != null) Generator.restore(state);
			return reward.create();
		}

		//1 floor set higher than normal
		Weapon prize = Generator.randomWeapon( (Dungeon.depth / 5) + 1);

		if (Challenges.isItemBlocked(prize)){
			return Generator.random(Gold.class);
		}

		//always generate the curse to prevent parchment scrap from altering levelgen
		Weapon.Enchantment curse = Weapon.Enchantment.randomCurse();

		//if it isn't already cursed, give it a free upgrade
		if (!prize.cursed){
			prize.upgrade();
			//curse the weapon, unless it has a glyph
			if (!prize.hasGoodEnchant()){
				prize.enchant(curse);
			}
		}
		prize.cursed = prize.cursedKnown = true;

		return prize;
	}

	private static SoulBlade soulBladePrize() {
		SoulBlade prize = new SoulBlade();
		prize.level(0);
		prize.enchant(null);
		prize.cursed = false;
		prize.cursedKnown = false;
		prize.levelKnown = false;
		prize.upgradeScrollUses = 0;
		return prize;
	}

}
