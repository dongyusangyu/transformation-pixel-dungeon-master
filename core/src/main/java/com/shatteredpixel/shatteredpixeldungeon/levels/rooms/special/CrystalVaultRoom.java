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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class CrystalVaultRoom extends SpecialRoom {

	//fixed size to improve presentation and provide space for crystal mimics
	@Override
	public int minHeight() { return 7; }
	public int maxHeight() { return 7; }
	public int minWidth() { return 7; }
	public int maxWidth() { return 7; }

	public void paint( Level level ) {
		if (level.contentBuild != null) {
			paint(this, level.map, level.width(), () -> Arrays.asList(0, 1),
					(index, cell) -> level.contentBuild.placeContainer(level, this, index, cell),
					() -> 0d, (index, cell) -> { throw new IllegalStateException("Unexpected reroll"); },
					() -> { }, () -> false, () -> {
						for (Item key : level.contentBuild.take(this, 2, level.contentBuild.source(this).rewards.size()))
							level.addItemToSpawn(key);
					}, null, level::pointToCell, level::adjacent, () -> PathFinder.CIRCLE8);
			return;
		}
		paint(this, level.map, level.width(), () -> prizes(level),
				(item, cell) -> level.drop(item, cell).type = Heap.Type.CRYSTAL_CHEST,
				CrystalVaultRoom::mimicChance,
				(item, cell) -> level.mobs.add(Mimic.spawnAt(cell, CrystalMimic.class, true, level, item)),
				() -> level.addItemToSpawn(new CrystalKey(Dungeon.depth)),
				() -> hero != null && hero.hasTalent(Talent.WANT_ALL),
				() -> level.addItemToSpawn(new IronKey(Dungeon.depth)), null,
				level::pointToCell, level::adjacent, () -> PathFinder.CIRCLE8);
	}

	/** Array-only content scheduling; null common preserves the existing room binding. */
	public static <T> void paint(Room room, int[] map, int width, Supplier<List<T>> prizes,
			ObjIntConsumer<T> chest, DoubleSupplier mimicChance, ObjIntConsumer<T> mimic,
			Runnable crystalKey, BooleanSupplier wantAll, Runnable ironKey, java.util.Random common) {
		int[] circle = {-width - 1, -width, -width + 1, 1, width + 1, width, width - 1, -1};
		paint(room, map, width, prizes, chest, mimicChance, mimic, crystalKey, wantAll, ironKey,
				common, point -> point.x + width * point.y,
				(a, b) -> Math.max(Math.abs(a % width - b % width), Math.abs(a / width - b / width)) == 1,
				() -> circle);
	}

	private static <T> void paint(Room room, int[] map, int width, Supplier<List<T>> prizes,
			ObjIntConsumer<T> chest, DoubleSupplier mimicChance, ObjIntConsumer<T> mimic,
			Runnable crystalKey, BooleanSupplier wantAll, Runnable ironKey, java.util.Random common,
			ToIntFunction<Point> pointToCell, BiPredicate<Integer, Integer> adjacent, Supplier<int[]> circle) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY_SP);
			Painter.fill(map, width, room.left + 2, room.top + 2, room.width() - 4, room.height() - 4, Terrain.EMPTY);
			int c = pointToCell.applyAsInt(room.center());
			List<T> pair = prizes.get();
			T first = pair.get(0), second = pair.get(1);
			Door door = entrance(room);
			int doorPos = pointToCell.applyAsInt(door);
			int firstPos, secondPos;
			do {
				int index = Random.Int(circle.get().length, common);
				firstPos = c + circle.get()[index];
				secondPos = c + circle.get()[(index + 4) % 8];
			} while (adjacent.test(firstPos, doorPos) || adjacent.test(secondPos, doorPos));
			chest.accept(first, firstPos);
			double chance = mimicChance.getAsDouble();
			if (Random.Float(common) < chance) mimic.accept(second, secondPos);
			else chest.accept(second, secondPos);
			map[firstPos] = Terrain.PEDESTAL;
			map[secondPos] = Terrain.PEDESTAL;
			crystalKey.run();
			if (wantAll.getAsBoolean()) crystalKey.run();
			entrance(room).set(Door.Type.LOCKED);
			ironKey.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static Door entrance(Room room) {
		return room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
	}

	private List<Item> prizes(Level level) {
		Item i1, i2;
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			List<GenerationPlan.Drop> prizes = GenerationPlan.crystalVault(GenerationPlan.Context.capture(),
					Dungeon.challenges, prizeClasses, state, source);
			if (state != null) Generator.restore(state);
			i1 = prizes.get(0).create();
			i2 = prizes.get(1).create();
		} else {
			Random.shuffle(prizeClasses);
			i1 = prize();
			i2 = prize();
		}

		return Arrays.asList(i1, i2);
	}

	/** Plans the rewards of one fresh room without constructing items or accessing the level. */
	public static List<GenerationPlan.Drop> prizes(GenerationPlan.Context context, int challenges,
			Generator.State state, java.util.Random generator) {
		return GenerationPlan.crystalVault(context, challenges, prizeClasses(), state, generator);
	}

	private static float mimicChance() {
		if (Dungeon.hero != null && Dungeon.hero.randomMode) {
			return mimicChance(true, RatSkull.exoticChanceMultiplier(), 1f);
		}
		return mimicChance(false, RatSkull.exoticChanceMultiplier(), MimicTooth.mimicChanceMultiplier());
	}

	public static float mimicChance(boolean randomMode, float mobExoticMultiplier, float toothMultiplier) {
		float altChance;
		if (randomMode) {
			altChance = 0.4f * Math.max(1f, mobExoticMultiplier/2f);
		} else {
			altChance = 1/10f * mobExoticMultiplier;
			if (altChance > 0.1f) altChance = (altChance+0.1f)/2f; //rat skull is 1/2 as effective here
			altChance *= toothMultiplier; //mimic tooth has full effectiveness
		}
		return altChance;
	}
	
	private Item prize() {
		Generator.Category cat = prizeClasses.remove(0);
		prizeClasses.add(cat);
		Item prize;
		do {
			prize = Generator.random(cat);
		} while (prize == null || Challenges.isItemBlocked(prize));
		return prize;
	}
	
	private ArrayList<Generator.Category> prizeClasses = prizeClasses();

	private static ArrayList<Generator.Category> prizeClasses() {
		return new ArrayList<>(Arrays.asList(Generator.Category.WAND,
					Generator.Category.RING,
					Generator.Category.ARTIFACT));
	}
}
