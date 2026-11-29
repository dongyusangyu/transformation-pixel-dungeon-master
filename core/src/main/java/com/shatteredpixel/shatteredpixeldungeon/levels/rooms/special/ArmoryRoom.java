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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.List;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public class ArmoryRoom extends SpecialRoom {

	public void paint( Level level ) {
		ArmoryRoom.<Item>paint(this, level.map, level.width(), cell -> level.heaps.get(cell) != null,
				() -> {
					if (level.contentBuild != null) return level.contentBuild.take(this, 0,
							level.contentBuild.source(this).rewards.size() - 1);
					java.util.Random source = level.itemGenerationRandom();
					if (source == null) return null;
					Generator.State state = Generator.snapshot();
					List<Item> rewards = GenerationPlan.roomRewards(ArmoryRoom.class, GenerationPlan.Context.capture(),
							level::findPrizeItem, GenerationPlan.Drop::create, state, source);
					Generator.restore(state);
					return rewards;
				}, cats -> prize(level, cats), () -> level.findPrizeItem(TrinketCatalyst.class),
				level::drop, () -> level.addItemToSpawn(level.contentBuild == null ? new IronKey(Dungeon.depth)
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)), null,
				() -> 2 + Random.Int(2, level.itemGenerationRandom()));
	}

	/** A null prepared batch preserves legacy reward draws after each accepted landing. */
	public static <T> void paint(Room room, int[] map, int width, IntPredicate occupied,
			Supplier<List<T>> prepareRewards, Function<float[], T> prize, Supplier<T> catalyst,
			ObjIntConsumer<T> drop, Runnable key, java.util.Random common) {
		paint(room, map, width, occupied, prepareRewards, prize, catalyst, drop, key, common,
				() -> 2 + Random.Int(2, common));
	}

	private static <T> void paint(Room room, int[] map, int width, IntPredicate occupied,
			Supplier<List<T>> prepareRewards, Function<float[], T> prize, Supplier<T> catalyst,
			ObjIntConsumer<T> drop, Runnable key, java.util.Random common, IntSupplier legacyCount) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			Point statue = null;
			if (entrance.x == room.left) {
				statue = new Point(room.right - 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.x == room.right) {
				statue = new Point(room.left + 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.y == room.top) {
				statue = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.bottom - 1);
			} else if (entrance.y == room.bottom) {
				statue = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.top + 1);
			}
			if (statue != null) map[statue.x + statue.y * width] = Terrain.STATUE;
			List<T> rewards = prepareRewards.get();
			int n = rewards == null ? legacyCount.getAsInt() : rewards.size();
			float[] prizeCats = {1, 1, 1, 1};
			for (int i = 0; i < n; i++) {
				int cell = landing(room, map, width, occupied);
				drop.accept(rewards == null ? prize.apply(prizeCats) : rewards.get(i), cell);
			}
			T extra = rewards == null ? catalyst.get() : null;
			if (extra != null) drop.accept(extra, landing(room, map, width, occupied));
			entrance.set(Door.Type.LOCKED);
			key.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static int landing(Room room, int[] map, int width, IntPredicate occupied) {
		int cell;
		do {
			Point point = room.random();
			cell = point.x + point.y * width;
		} while (map[cell] != Terrain.EMPTY || occupied.test(cell));
		return cell;
	}

	//only a max of 1 prize from each category can be dropped at a time
	private static Item prize( Level level, float[] prizeCats ) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			GenerationPlan.Drop reward = GenerationPlan.armoryReward(GenerationPlan.Context.capture(), prizeCats, state, source);
			if (state != null) Generator.restore(state);
			return reward.create();
		}
		int index = Random.chances(prizeCats);
		prizeCats[index] = 0;
		switch (index){
			case 0:
				return new Bomb().random();
			case 1:
				return Generator.randomWeapon();
			case 2:
				return Generator.randomArmor();
			case 3: default:
				return Generator.randomMissile();
		}
	}
}
