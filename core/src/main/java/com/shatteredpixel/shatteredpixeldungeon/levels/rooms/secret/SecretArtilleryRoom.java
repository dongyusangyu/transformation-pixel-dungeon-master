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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Point;

import java.util.Arrays;
import java.util.List;
import java.util.function.*;

public class SecretArtilleryRoom extends SecretRoom {
	
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell, null,
				() -> {
					if (level.contentBuild != null) return level.contentBuild.take(this, 0, 2);
					GenerationPlan.Context context = level.itemGenerationRandom() == null
							? null : GenerationPlan.Context.capture();
					return context == null ? null : Arrays.asList(
							plannedPrize(level, context, ignored -> null), plannedPrize(level, context, ignored -> null));
				}, () -> Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
						? plannedPrize(level, GenerationPlan.Context.capture(), ignored -> null)
						: Generator.randomMissile(true),
				() -> level.contentBuild != null ? level.contentBuild.takeOne(this, 2) : new Bomb.DoubleBomb(),
				cell -> level.heaps.get(cell) != null, (item, cell) -> level.drop(item, cell));
	}

	/** Null prepared rewards retain per-position reward generation. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<T>> prepared, Supplier<T> missile, Supplier<T> bomb,
			IntPredicate occupied, ObjIntConsumer<T> drop) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, common,
				prepared, missile, bomb, occupied, drop);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, Supplier<List<T>> prepared, Supplier<T> missile, Supplier<T> bomb,
			IntPredicate occupied, ObjIntConsumer<T> drop) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY_SP);
			Point center = room.center();
			int statue = center.x + center.y * width.getAsInt();
			map.get()[statue] = Terrain.STATUE_SP;
			List<T> missiles = prepared.get();
			for (int i = 0; i < 3; i++) {
				int pos;
				do { pos = cell.applyAsInt(room.random()); }
				while (map.get()[pos] != Terrain.EMPTY_SP || occupied.test(pos));
				T item = i == 0 ? bomb.get() : missiles != null ? missiles.get(i - 1) : missile.get();
				drop.accept(item, pos);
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

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(SecretArtilleryRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
