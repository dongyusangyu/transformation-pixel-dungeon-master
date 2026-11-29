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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.*;

public class SecretChestChasmRoom extends SecretRoom {
	
	//width and height are controlled here so that this room always requires 2 levitation potions
	
	@Override
	public int minWidth() {
		return 8;
	}
	
	@Override
	public int maxWidth() {
		return 9;
	}
	
	@Override
	public int minHeight() {
		return 8;
	}
	
	@Override
	public int maxHeight() {
		return 9;
	}

	public static boolean containsCell(Level level, int cell) {
		return level instanceof RegularLevel
				&& ((RegularLevel) level).room(cell) instanceof SecretChestChasmRoom;
	}

	private static int keyDepth(Level level) {
		return level instanceof TowerLevel
				? ((TowerLevel) level).secretRoomKeyDepth()
				: Dungeon.depth;
	}
	
	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			if (level.contentBuild.source(this).rewards.size() != 9
					|| level.contentBuild.source(this).containers.size() != 9) {
				throw new IllegalStateException("Incomplete chasm-room content package");
			}
			int[] keyIndex = {4};
			SecretChestChasmRoom.<Integer>paint(this, () -> level.map, level::width, level::pointToCell, null,
					() -> java.util.Arrays.asList(() -> 0, () -> 1, () -> 2, () -> 3),
					() -> { throw new IllegalStateException("Unplanned chasm reward"); }, () -> keyIndex[0]++,
					() -> level.addItemToSpawn(level.contentBuild.takeOne(this, 8)),
					cell -> level.heaps.get(cell) != null,
					(index, cell) -> level.contentBuild.placeContainer(level, this, index, cell),
					(index, cell) -> level.drop(level.contentBuild.takeOne(this, index), cell));
			return;
		}
		paint(this, () -> level.map, level::width, level::pointToCell, null,
				() -> {
					if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) return null;
					List<Supplier<Item>> rewards = new ArrayList<>();
					for (GenerationPlan.Drop reward : plannedRewards(level)) rewards.add(reward::create);
					return rewards;
				}, Generator::randomUsingDefaults, () -> new GoldenKey(keyDepth(level)),
				() -> level.addItemToSpawn(new PotionOfLevitation()), cell -> level.heaps.get(cell) != null,
				(item, cell) -> level.drop(item, cell).type = Heap.Type.LOCKED_CHEST,
				(item, cell) -> level.drop(item, cell));
	}

	/** Prepared recipes are created one at a time, before each placement conversion. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<Supplier<T>>> prepared, Supplier<T> reward, Supplier<T> key, Runnable levitation,
			IntPredicate occupied, ObjIntConsumer<T> chest, ObjIntConsumer<T> drop) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, common,
				prepared, reward, key, levitation, occupied, chest, drop);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, Supplier<List<Supplier<T>>> prepared, Supplier<T> reward, Supplier<T> key,
			Runnable levitation, IntPredicate occupied, ObjIntConsumer<T> chest, ObjIntConsumer<T> drop) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.CHASM);
			int chests = 0;
			List<Supplier<T>> recipes = prepared.get();
			Iterator<Supplier<T>> rewards = recipes == null ? null : recipes.iterator();
			Point p = new Point(room.left + 3, room.top + 3);
			for (int i = 0; i < 4; i++) {
				if (i == 1) p.x = room.right - 3;
				if (i == 2) p.y = room.bottom - 3;
				if (i == 3) p.x = room.left + 3;
				set(map, width, p, Terrain.EMPTY_SP);
				chest.accept(rewards == null ? reward.get() : rewards.next().get(), cell.applyAsInt(p));
				// Publication need not retain a heap; query again using the original virtual conversion.
				if (occupied.test(cell.applyAsInt(p))) chests++;
			}
			p = new Point(room.left + 1, room.top + 1);
			for (int i = 0; i < 4; i++) {
				if (i == 1) p.x = room.right - 1;
				if (i == 2) p.y = room.bottom - 1;
				if (i == 3) p.x = room.left + 1;
				set(map, width, p, Terrain.EMPTY_SP);
				if (chests > 0) {
					drop.accept(key.get(), cell.applyAsInt(p));
					chests--;
				}
			}
			levitation.run();
			(room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next()).set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static void set(Supplier<int[]> map, IntSupplier width, Point p, int terrain) {
		int pos = p.x + p.y * width.getAsInt();
		map.get()[pos] = terrain;
	}

	private static java.util.List<GenerationPlan.Drop> plannedRewards(Level level) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		java.util.List<GenerationPlan.Drop> result = GenerationPlan.roomRewards(SecretChestChasmRoom.class, GenerationPlan.Context.capture(), Dungeon.challenges, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
