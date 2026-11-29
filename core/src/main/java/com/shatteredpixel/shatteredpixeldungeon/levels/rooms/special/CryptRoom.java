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
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

public class CryptRoom extends SpecialRoom {

	public void paint( Level level ) {
		paint(this, level.map, level.width(), Dungeon.depth,
				depth -> level.addItemToSpawn(level.contentBuild == null ? new IronKey(depth)
						: level.contentBuild.takeOne(this, 1)),
				(pos, type) -> level.drop(level.contentBuild == null ? prize(level)
						: level.contentBuild.takeOne(this, 0), pos).type = type, null);
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static void paint(Room room, int[] map, int width, int depth, IntConsumer key,
			BiConsumer<Integer, Heap.Type> tomb, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);

			Point c = room.center();
			int cx = c.x;
			int cy = c.y;
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			entrance.set(Door.Type.LOCKED);
			key.accept(depth);

			if (entrance.x == room.left) {
				map[room.right - 1 + (room.top + 1) * width] = Terrain.STATUE;
				map[room.right - 1 + (room.bottom - 1) * width] = Terrain.STATUE;
				cx = room.right - 2;
			} else if (entrance.x == room.right) {
				map[room.left + 1 + (room.top + 1) * width] = Terrain.STATUE;
				map[room.left + 1 + (room.bottom - 1) * width] = Terrain.STATUE;
				cx = room.left + 2;
			} else if (entrance.y == room.top) {
				map[room.left + 1 + (room.bottom - 1) * width] = Terrain.STATUE;
				map[room.right - 1 + (room.bottom - 1) * width] = Terrain.STATUE;
				cy = room.bottom - 2;
			} else if (entrance.y == room.bottom) {
				map[room.left + 1 + (room.top + 1) * width] = Terrain.STATUE;
				map[room.right - 1 + (room.top + 1) * width] = Terrain.STATUE;
				cy = room.top + 2;
			}

			tomb.accept(cx + cy * width, Heap.Type.TOMB);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}
	
	private static Item prize( Level level ) {
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			GenerationPlan.Drop reward = GenerationPlan.roomEquipment(CryptRoom.class,
					GenerationPlan.Context.capture(), state, source);
			if (state != null) Generator.restore(state);
			return reward.create();
		}
		
		//1 floor set higher than normal
		Armor prize = Generator.randomArmor( (Dungeon.depth / 5) + 1);
		
		if (Challenges.isItemBlocked(prize)){
			return Generator.random(Gold.class);
		}

		//always generate the curse to prevent parchment scrap from altering levelgen
		Armor.Glyph curse = Armor.Glyph.randomCurse();

		//if it isn't already cursed, give it a free upgrade
		if (!prize.cursed){
			prize.upgrade();
			//curse the armor, unless it has a glyph
			if (!prize.hasGoodGlyph()){
				prize.inscribe(curse);
			}
		}
		prize.cursed = prize.cursedKnown = true;
		
		return prize;
	}
}
