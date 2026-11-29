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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class CrystalChoiceRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			List<GenerationPlan.Drop> planned = level.contentBuild.source(this).rewards;
			int firstKey = 0;
			while (firstKey < planned.size()
					&& !com.shatteredpixel.shatteredpixeldungeon.items.keys.Key.class.isAssignableFrom(planned.get(firstKey).type)) firstKey++;
			final int candidates = firstKey;
			paint(this, level.map, level.width(), null, () -> {
				List<Supplier<Item>> rewards = new ArrayList<>();
				for (Item item : level.contentBuild.take(this, 0, candidates)) rewards.add(() -> item);
				return rewards;
			}, pos -> level.heaps.get(pos) != null, level::drop, (item, pos) -> {
				Heap chest = level.drop(item, pos);
				chest.type = Heap.Type.CHEST;
				chest.autoExplored = true;
			}, () -> {
				for (Item key : level.contentBuild.take(this, candidates, planned.size() - 1)) level.addItemToSpawn(key);
			}, () -> level.addItemToSpawn(level.contentBuild.takeOne(this, planned.size() - 1)),
					EmptyRoom::new, level::pointToCell);
			return;
		}
		paint(this, level.map, level.width(), null, () -> {
			GenerationPlan.Context context = null;
			List<GenerationPlan.Drop> planned = null;
			java.util.Random source = level.itemGenerationRandom();
			int count;
			if (source != null) {
				Generator.State state = Generator.snapshot();
				planned = GenerationPlan.crystalChoice(GenerationPlan.Context.capture(), state, source);
				Generator.restore(state);
				count = planned.size() - 1;
			} else if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
				context = GenerationPlan.Context.capture();
				count = GenerationPlan.crystalChoiceCount(level.itemGenerationRandom());
			} else {
				count = Random.NormalIntRange(3, 4);
			}
			List<Supplier<Item>> rewards = new ArrayList<>();
			for (int i = 0; i <= count; i++) {
				if (planned != null) {
					GenerationPlan.Drop reward = planned.get(i);
					rewards.add(reward::create);
				} else {
					GenerationPlan.Context captured = context;
					boolean hidden = i == count;
					rewards.add(() -> prize(level, captured, hidden));
				}
			}
			return rewards;
		}, pos -> level.heaps.get(pos) != null, level::drop, (item, pos) -> {
			Heap chest = level.drop(item, pos);
			chest.type = Heap.Type.CHEST;
			chest.autoExplored = true;
		}, () -> {
			level.addItemToSpawn(new CrystalKey(Dungeon.depth));
			if (hero != null && hero.pointsInTalent(Talent.WANT_ALL) == 2) {
				level.addItemToSpawn(new CrystalKey(Dungeon.depth));
			}
		}, () -> level.addItemToSpawn(new IronKey(Dungeon.depth)), EmptyRoom::new, level::pointToCell);
	}

	/** Rewards remain lazy so shared-stream construction precedes each landing search. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<Supplier<T>>> rewards, IntPredicate occupied, BiConsumer<T, Integer> drop,
			BiConsumer<T, Integer> chest, Runnable crystalKeys, Runnable ironKey) {
		paint(room, map, width, common, rewards, occupied, drop, chest, crystalKeys, ironKey,
				() -> StandardRoom.forLayout(EmptyRoom.class,
						StandardRoom.selectSize(EmptyRoom.class, 0, 2, common), false),
				point -> point.x + point.y * width);
	}

	private static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<Supplier<T>>> rewards, IntPredicate occupied, BiConsumer<T, Integer> drop,
			BiConsumer<T, Integer> chest, Runnable crystalKeys, Runnable ironKey,
			Supplier<Room> rooms, ToIntFunction<Point> cell) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			Room entry = rooms.get(), room1 = rooms.get(), room2 = rooms.get();
			entry.swapLayoutRandom(common);
			room1.swapLayoutRandom(common);
			room2.swapLayoutRandom(common);

			if (entrance.x == room.left) {
				entry.set(room.left+1, room.top+1, room.left+2, room.bottom-1);
				room1.set(entry.right+2, room.top+1, room.right-1, room.center().y-1);
				room2.set(entry.right+2, room1.bottom+2, room.right-1, room.bottom-1);
				map[entry.right+1 + (room1.top+room1.bottom+1)/2 * width] = Terrain.CRYSTAL_DOOR;
				map[entry.right+1 + (room2.top+room2.bottom)/2 * width] = Terrain.CRYSTAL_DOOR;
			} else if (entrance.y == room.top) {
				entry.set(room.left+1, room.top+1, room.right-1, room.top+2);
				room1.set(room.left+1, entry.bottom+2, room.center().x-1, room.bottom-1);
				room2.set(room1.right+2, entry.bottom+2, room.right-1, room.bottom-1);
				map[(room1.left+room1.right+1)/2 + (entry.bottom+1) * width] = Terrain.CRYSTAL_DOOR;
				map[(room2.left+room2.right)/2 + (entry.bottom+1) * width] = Terrain.CRYSTAL_DOOR;
			} else if (entrance.x == room.right) {
				entry.set(room.right-2, room.top+1, room.right-1, room.bottom-1);
				Painter.drawLine(map, width, new Point(room.right-1, room.top+1), new Point(room.right-1, room.bottom-1), Terrain.EMPTY);
				room1.set(room.left+1, room.top+1, entry.left-2, room.center().y-1);
				room2.set(room.left+1, room1.bottom+2, entry.left-2, room.bottom-1);
				map[entry.left-1 + (room1.top+room1.bottom+1)/2 * width] = Terrain.CRYSTAL_DOOR;
				map[entry.left-1 + (room2.top+room2.bottom)/2 * width] = Terrain.CRYSTAL_DOOR;
			} else if (entrance.y == room.bottom) {
				entry.set(room.left+1, room.bottom-2, room.right-1, room.bottom-1);
				room1.set(room.left+1, room.top+1, room.center().x-1, entry.top-2);
				room2.set(room1.right+2, room.top+1, room.right-1, entry.top-2);
				map[(room1.left+room1.right+1)/2 + (entry.top-1) * width] = Terrain.CRYSTAL_DOOR;
				map[(room2.left+room2.right)/2 + (entry.top-1) * width] = Terrain.CRYSTAL_DOOR;
			}
			Painter.fill(map, width, entry.left, entry.top, entry.width(), entry.height(), Terrain.EMPTY);
			Painter.fill(map, width, room1.left, room1.top, room1.width(), room1.height(), Terrain.EMPTY_SP);
			Painter.fill(map, width, room2.left, room2.top, room2.width(), room2.height(), Terrain.EMPTY_SP);
			if (Random.Int(2, common) == 0) {
				Room swap = room1; room1 = room2; room2 = swap;
			}

			List<Supplier<T>> prepared = rewards.get();
			int count = prepared.size()-1;
			for (int i = 0; i < count; i++) {
				T reward = prepared.get(i).get();
				int pos;
				do { pos = cell.applyAsInt(room1.random(room1.square() >= 16 ? 1 : 0)); }
				while (occupied.test(pos));
				drop.accept(reward, pos);
			}
			T hidden = prepared.get(count).get();
			chest.accept(hidden, cell.applyAsInt(room2.center()));
			crystalKeys.run();
			(room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next()).set(Door.Type.LOCKED);
			ironKey.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static Item prize(Level level, GenerationPlan.Context context, boolean hidden) {
		if (context == null) {
			return Generator.random(hidden
					? Random.oneOf(Generator.Category.WAND, Generator.Category.RING, Generator.Category.ARTIFACT)
					: Random.oneOf(Generator.Category.POTION, Generator.Category.SCROLL));
		}
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		GenerationPlan.Drop reward = GenerationPlan.crystalChoiceReward(context, hidden, state, source);
		if (state != null) Generator.restore(state);
		return reward.create();
	}
}
