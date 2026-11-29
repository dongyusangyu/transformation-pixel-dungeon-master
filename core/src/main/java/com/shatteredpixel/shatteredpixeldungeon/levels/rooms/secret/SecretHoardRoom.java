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
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;

import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

public class SecretHoardRoom extends SecretRoom {

	private int contentMinimum;

	public void prepareContentCapacity(int count) {
		if (count < 0) throw new IllegalArgumentException("Negative hoard budget");
		contentMinimum = (int) Math.ceil(Math.sqrt(count)) + 2;
	}

	@Override public int minWidth() { return Math.max(super.minWidth(), contentMinimum); }
	@Override public int minHeight() { return Math.max(super.minHeight(), contentMinimum); }
	
	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			int budget = level.contentBuild.source(this).rewards.size();
			if (width() <= 2 || height() <= 2 || (long) (width() - 2) * (height() - 2) < budget) {
				throw new IllegalStateException("Insufficient room capacity for planned hoard");
			}
			paint(this, () -> level.map, level::width, level::pointToCell, null, () -> Dungeon.depth,
					ignored -> level.contentBuild.take(this), () -> { throw new IllegalStateException("Unexpected reroll"); },
					(item, ratio) -> item, cell -> level.heaps.get(cell) != null,
					(item, cell) -> level.drop(item, cell), type -> {
						Trap trap = Reflection.newInstance(type).reveal();
						return cell -> level.setTrap(trap, cell);
					}, true);
			return;
		}
		GenerationPlan.Context[] context = new GenerationPlan.Context[1];
		paint(this, () -> level.map, level::width, level::pointToCell, null, () -> Dungeon.depth,
				count -> {
					context[0] = Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
							? GenerationPlan.Context.capture() : null;
					if (level.itemGenerationRandom() == null) return null;
					List<Item> rewards = new ArrayList<>();
					for (int i = 0; i < count; i++) rewards.add(plannedPrize(level, context[0], ignored -> null));
					return rewards;
				}, () -> context[0] == null ? new Gold().random() : plannedPrize(level, context[0], ignored -> null),
				(gold, ratio) -> gold.quantity(Math.round(gold.quantity() * ratio)),
				cell -> level.heaps.get(cell) != null, (item, cell) -> level.drop(item, cell),
				type -> {
					Trap trap = Reflection.newInstance(type).reveal();
					return cell -> level.setTrap(trap, cell);
				});
	}

	/** The scaling callback may mutate an Item or return a new pure reward description. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common, IntSupplier depth,
			Supplier<List<T>> prepared, Supplier<T> prize, BiFunction<T, Float, T> scale,
			IntPredicate occupied, ObjIntConsumer<T> drop, ObjIntConsumer<Class<? extends Trap>> trap) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, common, depth,
				ignored -> prepared.get(), prize, scale, occupied, drop,
				type -> cell -> trap.accept(type, cell));
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, IntSupplier depth, IntFunction<List<T>> prepared, Supplier<T> prize,
			BiFunction<T, Float, T> scale, IntPredicate occupied, ObjIntConsumer<T> drop,
			Function<Class<? extends Trap>, IntConsumer> trap) {
		paint(room, map, width, cell, common, depth, prepared, prize, scale, occupied, drop, trap, false);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, IntSupplier depth, IntFunction<List<T>> prepared, Supplier<T> prize,
			BiFunction<T, Float, T> scale, IntPredicate occupied, ObjIntConsumer<T> drop,
			Function<Class<? extends Trap>, IntConsumer> trap, boolean content) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Class<? extends Trap> trapClass = Random.Int(2, common) == 0 ? RockfallTrap.class
					: depth.getAsInt() >= 10 ? DisintegrationTrap.class : PoisonDartTrap.class;
			int totalGold = (room.width() - 2) * (room.height() - 2) / 2;
			float ratio = 8 / (float) totalGold;
			List<T> rewards = prepared.apply(totalGold);
			if (content) totalGold = rewards.size();
			for (int i = 0; i < totalGold; i++) {
				int pos;
				do { pos = cell.applyAsInt(room.random()); } while (occupied.test(pos));
				T gold = rewards != null ? rewards.get(i) : prize.get();
				gold = scale.apply(gold, ratio);
				drop.accept(gold, pos);
			}
			for (Point p : room.getPoints()) {
				if (Random.Int(2, common) == 0 && map.get()[cell.applyAsInt(p)] == Terrain.EMPTY) {
					// Construct and reveal before the second virtual conversion, as in the original call.
					IntConsumer publish = trap.apply(trapClass);
					publish.accept(cell.applyAsInt(p));
					int pos = p.x + p.y * width.getAsInt();
					map.get()[pos] = Terrain.TRAP;
				}
			}
			(room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next()).set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}
	
	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		return false;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(SecretHoardRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
