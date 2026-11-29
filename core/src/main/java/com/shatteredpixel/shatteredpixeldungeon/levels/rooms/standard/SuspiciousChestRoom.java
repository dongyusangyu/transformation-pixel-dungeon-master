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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Random;

public class SuspiciousChestRoom extends StandardRoom {



	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			paint(this, () -> level.map, level::width, level::pointToCell, null, () -> Boolean.TRUE,
					() -> 0f, (ignored, center) -> { throw new IllegalStateException("Unexpected reroll"); },
					(ignored, center) -> level.contentBuild.placeContainer(level, this, 0, center));
			return;
		}
		paint(this, () -> level.map, level::width, level::pointToCell, null, () -> {
		Item i;
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			i = plannedPrize(level, GenerationPlan.Context.capture(), level::findPrizeItem);
		} else {
			i = level.findPrizeItem();
			if ( i == null ){
				i = new Gold().random();
			}
		}

		return i;
		}, () -> 1/3f * MimicTooth.mimicChanceMultiplier(), (item, center) ->
				level.mobs.add(Mimic.spawnAt(center, Mimic.class, true, level, item)),
				(item, center) -> level.drop(item, center).type = Heap.Type.CHEST);
	}

	public static <T> void paint(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			java.util.function.Supplier<int[]> map, java.util.function.IntSupplier width,
			java.util.Random source, java.util.function.Supplier<T> reward,
			java.util.function.Supplier<Float> mimicChance,
			java.util.function.ObjIntConsumer<T> mimic, java.util.function.ObjIntConsumer<T> chest) {
		paint(room, map, width, point -> point.x + point.y * width.getAsInt(), source,
				reward, mimicChance, mimic, chest);
	}

	private static <T> void paint(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			java.util.function.Supplier<int[]> map, java.util.function.IntSupplier width,
			java.util.function.ToIntFunction<com.watabou.utils.Point> cell, java.util.Random source,
			java.util.function.Supplier<T> reward, java.util.function.Supplier<Float> mimicChance,
			java.util.function.ObjIntConsumer<T> mimic, java.util.function.ObjIntConsumer<T> chest) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		for (Door door : room.connected.values()) door.set(Door.Type.REGULAR);
		T i = reward.get();
		com.watabou.utils.Point point = room.center();
		int center = cell.applyAsInt(point);

		map.get()[center] = Terrain.PEDESTAL;

		float chance = mimicChance.get();
		if (Random.Float(source) < chance) {
			mimic.accept(i, center);
		} else {
			chest.accept(i, center);
		}
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(SuspiciousChestRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
