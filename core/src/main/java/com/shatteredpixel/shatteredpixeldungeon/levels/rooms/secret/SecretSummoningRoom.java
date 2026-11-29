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
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.watabou.utils.Point;

import java.util.function.*;

public class SecretSummoningRoom extends SecretRoom {
	
	//minimum of 3x3 traps, max of 6x6 traps
	
	@Override
	public int maxWidth() {
		return 8;
	}
	
	@Override
	public int maxHeight() {
		return 8;
	}
	
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell, null,
				() -> level.contentBuild != null ? level.contentBuild.takeOne(this, 0)
						: Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
						? plannedRewards(level).get(0).create() : Generator.random(),
				(item, cell) -> level.drop(item, cell).setHauntedIfCursed().type = Heap.Type.SKELETON,
				TrapMechanism::revealHiddenTrapChance,
				(cell, visible) -> level.setTrap(visible ? new SummoningTrap().reveal() : new SummoningTrap().hide(), cell));
	}

	/** The percentage is sampled only after the reward publication and haunting complete. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<T> reward, ObjIntConsumer<T> skeleton, Supplier<Float> revealedChance,
			BiConsumer<Integer, Boolean> trap) {
		paint(room, () -> map, () -> width, p -> p.x + p.y * width, common,
				reward, skeleton, revealedChance, trap);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, ToIntFunction<Point> cell,
			java.util.Random common, Supplier<T> reward, ObjIntConsumer<T> skeleton,
			Supplier<Float> revealedChance, BiConsumer<Integer, Boolean> trap) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.SECRET_TRAP);
			Point center = room.center();
			skeleton.accept(reward.get(), cell.applyAsInt(center));
			float chance = revealedChance.get();
			float revealInc = 0;
			for (Point p : room.getPoints()) {
				int pos = cell.applyAsInt(p);
				if (map.get()[pos] == Terrain.SECRET_TRAP) {
					revealInc += chance;
					if (revealInc >= 1) {
						trap.accept(pos, true);
						map.get()[pos] = Terrain.TRAP;
						revealInc--;
					} else {
						trap.accept(pos, false);
					}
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
	

	private static java.util.List<GenerationPlan.Drop> plannedRewards(Level level) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		java.util.List<GenerationPlan.Drop> result = GenerationPlan.roomRewards(SecretSummoningRoom.class, GenerationPlan.Context.capture(), Dungeon.challenges, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
