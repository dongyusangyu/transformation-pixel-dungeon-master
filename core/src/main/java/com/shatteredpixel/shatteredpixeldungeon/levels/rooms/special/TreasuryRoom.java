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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentCarriers;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

public class TreasuryRoom extends SpecialRoom {

	public void paint( Level level ) {
		if (level.contentBuild != null) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);
			Painter.set(level, center(), Terrain.STATUE);
			int size = level.contentBuild.source(this).rewards.size();
			List<ContentCarriers.Role> roles = ContentCarriers.roles(level.contentBuild.source(this));
			List<Integer> cells = new ArrayList<>();
			for (int y = top + 1; y < bottom; y++) {
				for (int x = left + 1; x < right; x++) {
					int cell = x + y * level.width();
					if (level.map[cell] == Terrain.EMPTY && level.heaps.get(cell) == null
							&& level.findMob(cell) == null) cells.add(cell);
				}
			}
			int containers = 0;
			for (ContentCarriers.Role role : roles) {
				if (role == ContentCarriers.Role.CONTAINER) containers++;
			}
			if (cells.size() < containers + (size - 1 > containers ? 1 : 0)) {
				throw new IllegalStateException("Insufficient room capacity for planned treasury rewards");
			}
			for (int i = 0; i < size - 1; i++) {
				int index = Random.Int(cells.size());
				if (roles.get(i) == ContentCarriers.Role.CONTAINER) {
					level.contentBuild.placeContainer(level, this, i, cells.remove(index));
				} else {
					// Scattered coins may share a floor heap, but never a main reward or mimic.
					level.drop(level.contentBuild.takeOne(this, i), cells.get(index));
				}
			}
			entrance().set(Door.Type.LOCKED);
			level.addItemToSpawn(level.contentBuild.takeOne(this, size - 1));
			return;
		}
		java.util.Random source = level.itemGenerationRandom();
		TreasuryRoom.<Item>paint(this, level.map, level.width(), Dungeon.depth,
				(count, rewards) -> prizes(level, source, count, rewards),
				() -> new Gold(5 + Random.Int(8, source)),
				() -> 1/5f * MimicTooth.mimicChanceMultiplier(),
				pos -> level.heaps.get(pos) != null || level.findMob(pos) != null,
				(item, pos) -> level.drop(item, pos).type = Heap.Type.CHEST,
				(item, pos) -> level.drop(item, pos).type = Heap.Type.HEAP,
				(item, pos) -> level.mobs.add(Mimic.spawnAt(pos, Mimic.class, true, level, item)),
				(item, pos) -> level.drop(item, pos),
				depth -> level.addItemToSpawn(new IronKey(depth)), null, source);
	}

	/** Reward batches retain separate-stream prefetching and shared-stream item/landing order. */
	public static <T> void paint(Room room, int[] map, int width, int depth,
			BiConsumer<Integer, List<T>> prizes, Supplier<T> gold, Supplier<Float> mimicChance,
			IntPredicate occupied, BiConsumer<T, Integer> chest, BiConsumer<T, Integer> heap,
			BiConsumer<T, Integer> mimic, BiConsumer<T, Integer> scattered, IntConsumer key,
			java.util.Random common, java.util.Random items) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Point center = room.center();
			map[center.x + center.y * width] = Terrain.STATUE;

			Heap.Type heapType = Random.Int(2, common) == 0 ? Heap.Type.CHEST : Heap.Type.HEAP;
			int n = 2 + Random.Int(2, items == null ? common : items);
			List<T> rewards = null;
			List<T> scatteredGold = null;
			if (items != null) {
				rewards = new ArrayList<>();
				prizes.accept(n, rewards);
				// The bonus request belongs to items, independently of the common-stream heap form.
				scatteredGold = new ArrayList<>();
				if (Random.Int(2, items) == 0) {
					for (int i = 0; i < 6; i++) scatteredGold.add(gold.get());
				}
			}
			float chance = mimicChance.get();
			for (int i = 0; i < n; i++) {
				T item;
				if (rewards != null) {
					item = rewards.get(i);
				} else {
					List<T> reward = new ArrayList<>();
					prizes.accept(1, reward);
					item = reward.get(0);
				}

				int pos;
				do {
					Point point = room.random();
					pos = point.x + point.y * width;
				} while (map[pos] != Terrain.EMPTY || occupied.test(pos));
				if (heapType == Heap.Type.CHEST && depth > 1 && Random.Float(common) < chance) {
					mimic.accept(item, pos);
				} else if (heapType == Heap.Type.CHEST) {
					chest.accept(item, pos);
				} else {
					heap.accept(item, pos);
				}
			}

			if (scatteredGold != null || heapType == Heap.Type.HEAP) {
				for (int i = 0; i < (scatteredGold == null ? 6 : scatteredGold.size()); i++) {
					int pos;
					do {
						Point point = room.random();
						pos = point.x + point.y * width;
					} while (map[pos] != Terrain.EMPTY);
					scattered.accept(scatteredGold == null ? gold.get() : scatteredGold.get(i), pos);
				}
			}

			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			entrance.set(Door.Type.LOCKED);
			key.accept(depth);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void prizes(Level level, java.util.Random source, int n, List<Item> rewards) {
		if (source != null) {
			GenerationPlan.Context context = GenerationPlan.Context.capture();
			Generator.State state = Generator.snapshot();
			for (int i = 0; i < n; i++) {
				rewards.add(GenerationPlan.roomPrize(TreasuryRoom.class, context,
						level::findPrizeItem, GenerationPlan.Drop::create, state, source));
			}
			Generator.restore(state);
			return;
		}
		for (int i = 0; i < n; i++) {
			Item item;
			if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
				item = GenerationPlan.roomPrize(TreasuryRoom.class, GenerationPlan.Context.capture(),
						level::findPrizeItem, GenerationPlan.Drop::create, null, null);
			} else {
				item = level.findPrizeItem(TrinketCatalyst.class);
				if (item == null) item = new Gold().random();
			}
			rewards.add(item);
		}
	}
}
