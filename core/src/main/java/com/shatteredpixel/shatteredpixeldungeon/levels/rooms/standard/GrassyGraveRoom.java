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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.List;

public class GrassyGraveRoom extends StandardRoom {

	@Override
	public void onLevelLoad(Level level) {
		// Older layouts could place tombs on tiles later turned into walls.
		int width = level.width();
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				int cell = x + y * width;
				Heap heap = level.heaps.get(cell);
				if (heap == null || heap.type != Heap.Type.TOMB || walkableGround(level.map[cell])) continue;
				int destination = nearestFreeGround(level, cell);
				if (destination != -1) {
					level.heaps.remove(cell);
					heap.pos = destination;
					level.heaps.put(destination, heap);
				}
			}
		}
	}

	private int nearestFreeGround(Level level, int origin) {
		int bestCell = -1, bestDistance = Integer.MAX_VALUE, width = level.width();
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				int cell = x + y * width;
				int distance = level.distance(origin, cell);
				if (distance < bestDistance && level.insideMap(cell) && walkableGround(level.map[cell])
						&& level.heaps.get(cell) == null && level.traps.get(cell) == null
						&& level.plants.get(cell) == null && level.findMob(cell) == null) {
					bestCell = cell;
					bestDistance = distance;
				}
			}
		}
		return bestCell;
	}

	private static boolean walkableGround(int terrain) {
		return (Terrain.flags[terrain] & (Terrain.PASSABLE | Terrain.SOLID | Terrain.PIT)) == Terrain.PASSABLE;
	}

	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			paintPlanned(level);
			return;
		}
		final GenerationPlan.Context[] context = new GenerationPlan.Context[1];
		final Item[] planned = new Item[1];
		paint(this, () -> level.map, level::width, null, () -> {
			context[0] = Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
					? GenerationPlan.Context.capture() : null;
			planned[0] = level.itemGenerationRandom() == null ? null
					: plannedPrize(level, context[0], ignored -> null);
		}, prize -> prize ? (planned[0] != null ? planned[0] : context[0] == null
				? Generator.random() : plannedPrize(level, context[0], ignored -> null))
				: (context[0] == null ? new Gold().random() : plannedGold(level, context[0])),
				(item, pos) -> level.drop(item, pos).type = Heap.Type.TOMB);
	}

	private void paintPlanned(Level level) {
		int w = width() - 2, h = height() - 2;
		if (w < 2 || h < 2) {
			throw new IllegalStateException("Insufficient room capacity for planned graves");
		}
		int count = graveCount(w, h);
		List<Item> rewards = level.contentBuild.take(this);
		Item prize = rewards.get(0);
		List<Item> gold = rewards.subList(1, rewards.size());
		ArrayDeque<Item> piles = new ArrayDeque<>();
		if (gold.size() == count - 1) {
			piles.addAll(gold);
		} else {
			// Fit the seeded gold to the available graves without changing its total or source IDs.
			Item remaining = gold.get(0);
			for (int i = 1; i < gold.size(); i++) remaining.merge(gold.get(i));
			for (int slots = count - 1; slots > 1; slots--) {
				piles.add(remaining.split(remaining.quantity() / slots));
			}
			piles.add(remaining);
		}
		paint(this, () -> level.map, level::width, null, () -> {},
				isPrize -> isPrize ? prize : piles.removeFirst(),
				(item, cell) -> {
					if (count == 1) level.drop(piles.removeFirst(), cell);
					level.drop(item, cell).type = Heap.Type.TOMB;
				});
	}

	private static int graveCount(int interiorWidth, int interiorHeight) {
		return Math.max(interiorWidth, interiorHeight) / 2;
	}

	public static <T> void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.Random source, Runnable prepareReward,
			java.util.function.Function<Boolean, T> reward, java.util.function.ObjIntConsumer<T> drop) {
		
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.GRASS);
		
		int w = room.width() - 2;
		int h = room.height() - 2;
		int nGraves = graveCount(w, h);
		
		int index = Random.Int(nGraves, source);
		
		int shift = Random.Int(2, source);
		prepareReward.run();
		for (int i=0; i < nGraves; i++) {
			int pos = w > h ?
					room.left + 1 + shift + i * 2 + (room.top + 2 + Random.Int(h-2, source)) * width.getAsInt() :
					(room.left + 2 + Random.Int(w-2, source)) + (room.top + 1 + shift + i * 2) * width.getAsInt();
			drop.accept(reward.apply(i == index), pos);
		}
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(GrassyGraveRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedGold(Level level, GenerationPlan.Context context) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.randomItem(Gold.class, context, state, source).create();
		if (state != null) Generator.restore(state);
		return result;
	}
}
