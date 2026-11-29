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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.IntConsumer;
import java.util.function.ToIntFunction;

public class PitRoom extends SpecialRoom {

	@Override //increase min size slightly to prevent tiny 3x3 wraith fights
	public int minWidth() { return 6; }
	public int minHeight() { return 6; }

	@Override //reduce max size to ensure well is visible in normal circumstances
	public int maxWidth() { return 9; }
	public int maxHeight() { return 9; }

	public void paint( Level level ) {
		if (level.contentBuild != null) {
			paint(this, level.map, level.width(), level::pointToCell, cell -> {
				for (Item item : level.contentBuild.take(this)) {
					level.drop(item, cell).setHauntedIfCursed().type = Heap.Type.SKELETON;
				}
			}, cell -> { }, null);
			return;
		}
		paint(this, level.map, level.width(), level::pointToCell, cell -> dropRewards(level, cell),
				cell -> level.drop(new CrystalKey(Dungeon.depth), cell), null);
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static void paint(Room room, int[] map, int width, IntConsumer rewards,
			IntConsumer key, java.util.Random common) {
		paint(room, map, width, point -> point.x + width * point.y, rewards, key, common);
	}

	private static void paint(Room room, int[] map, int width, ToIntFunction<Point> pointToCell,
			IntConsumer rewards, IntConsumer key, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			entrance.set(Door.Type.CRYSTAL);
			Point well = null;
			if (entrance.x == room.left) {
				well = new Point(room.right - 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.x == room.right) {
				well = new Point(room.left + 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.y == room.top) {
				well = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.bottom - 1);
			} else if (entrance.y == room.bottom) {
				well = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.top + 1);
			}
			map[well.x + width * well.y] = Terrain.EMPTY_WELL;
			Point center = room.center();
			int remains = pointToCell.applyAsInt(center);
			rewards.accept(remains);
			key.accept(remains);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void dropRewards(Level level, int remains) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			java.util.List<GenerationPlan.Drop> rewards = GenerationPlan.roomRewards(PitRoom.class,
					GenerationPlan.Context.capture(), Dungeon.challenges, state, source);
			if (state != null) Generator.restore(state);
			for (GenerationPlan.Drop reward : rewards) {
				level.drop(reward.create(), remains).setHauntedIfCursed().type = Heap.Type.SKELETON;
			}
		} else {
			Item mainLoot = null;
			do {
				switch (Random.Int(3)){
					case 0:
						mainLoot = Generator.random(Generator.Category.RING);
						break;
					case 1:
						mainLoot = Generator.random(Generator.Category.ARTIFACT);
						break;
					case 2:
						mainLoot = Generator.random(Random.oneOf(
								Generator.Category.WEAPON,
								Generator.Category.WEAPON,
								Generator.Category.MISSILE,
								Generator.Category.ARMOR,
								Generator.Category.ARMOR));
						break;
				}
			} while ( mainLoot == null || Challenges.isItemBlocked(mainLoot));
			level.drop(mainLoot, remains).setHauntedIfCursed().type = Heap.Type.SKELETON;

			int n = Random.IntRange( 1, 2 );
			for (int i=0; i < n; i++) {
				level.drop( prize( level ), remains ).setHauntedIfCursed();
			}
		}
	}
	
	private static Item prize( Level level ) {
		return Generator.random( Random.oneOf(
			Generator.Category.POTION,
			Generator.Category.SCROLL,
			Generator.Category.FOOD,
			Generator.Category.GOLD
		) );
	}
	
	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		//the player is already weak after landing, and will likely need to kite the ghost.
		//having traps here just seems unfair
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false; //We want the player to be able to see the well through the door
	}
}
