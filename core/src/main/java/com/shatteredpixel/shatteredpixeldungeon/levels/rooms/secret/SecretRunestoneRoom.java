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
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;

import java.util.Arrays;
import java.util.List;
import java.util.function.*;

public class SecretRunestoneRoom extends SecretRoom {
	
	@Override
	public void paint(Level level) {
		GenerationPlan.Context[] context = new GenerationPlan.Context[1];
		paint(this, () -> level.map, level::width, level::pointToCell, null,
				() -> {
					if (level.contentBuild != null) return level.contentBuild.take(this, 0, 2);
					context[0] = Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
							? GenerationPlan.Context.capture() : null;
					return level.itemGenerationRandom() == null ? null : Arrays.asList(
							plannedPrize(level, context[0], ignored -> null), plannedPrize(level, context[0], ignored -> null));
				}, () -> context[0] == null ? Generator.randomUsingDefaults(Generator.Category.STONE)
						: plannedPrize(level, context[0], ignored -> null),
				() -> level.contentBuild != null ? level.contentBuild.takeOne(this, 2) : new StoneOfEnchantment(),
				() -> level.addItemToSpawn(level.contentBuild != null
						? level.contentBuild.takeOne(this, 3) : new PotionOfLiquidFlame()),
				cell -> level.heaps.get(cell) != null, (item, cell) -> level.drop(item, cell));
	}

	/** The supply runs before reward preparation; the initial entrance remains cached until the end. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<T>> prepared, Supplier<T> stone, Supplier<T> enchantment, Runnable flame,
			IntPredicate occupied, ObjIntConsumer<T> drop) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, common,
				prepared, stone, enchantment, flame, occupied, drop);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, Supplier<List<T>> prepared, Supplier<T> stone, Supplier<T> enchantment,
			Runnable flame, IntPredicate occupied, ObjIntConsumer<T> drop) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			Point center = room.center();
			if (entrance.x == room.left || entrance.x == room.right) {
				line(map, width, new Point(center.x, room.top + 1), new Point(center.x, room.bottom - 1), Terrain.BOOKSHELF);
				if (entrance.x == room.left)
					fill(map, width, center.x + 1, room.top + 1, room.right - center.x - 1, room.height() - 2, Terrain.EMPTY_SP);
				else fill(map, width, room.left + 1, room.top + 1, center.x - room.left - 1, room.height() - 2, Terrain.EMPTY_SP);
			} else {
				line(map, width, new Point(room.left + 1, center.y), new Point(room.right - 1, center.y), Terrain.BOOKSHELF);
				if (entrance.y == room.top)
					fill(map, width, room.left + 1, center.y + 1, room.width() - 2, room.bottom - center.y - 1, Terrain.EMPTY_SP);
				else fill(map, width, room.left + 1, room.top + 1, room.width() - 2, center.y - room.top - 1, Terrain.EMPTY_SP);
			}
			flame.run();
			List<T> stones = prepared.get();
			int pos;
			do { pos = cell.applyAsInt(room.random()); } while (map.get()[pos] != Terrain.EMPTY);
			drop.accept(stones != null ? stones.get(0) : stone.get(), pos);
			do { pos = cell.applyAsInt(room.random()); }
			while (map.get()[pos] != Terrain.EMPTY || occupied.test(pos));
			drop.accept(stones != null ? stones.get(1) : stone.get(), pos);
			do { pos = cell.applyAsInt(room.random()); } while (map.get()[pos] != Terrain.EMPTY_SP);
			drop.accept(enchantment.get(), pos);
			entrance.set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static void line(Supplier<int[]> map, IntSupplier width, Point from, Point to, int terrain) {
		Painter.drawLine(map, width, from, to, terrain);
	}
	
	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}
	
	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}
	
	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && l.map[l.pointToCell(p)] != Terrain.EMPTY_SP;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(SecretRunestoneRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
