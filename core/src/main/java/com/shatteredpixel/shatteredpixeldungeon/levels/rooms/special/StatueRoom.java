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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.List;

public class StatueRoom extends SpecialRoom {

	public void paint( Level level ) {
		if (level.contentBuild != null) {
			ContentPlan.Source planned = level.contentBuild.source(this);
			boolean armored = planned.guardianType == ArmoredStatue.class;
			if ((!armored && planned.guardianType != Statue.class) || planned.rewards.size() != (armored ? 3 : 2)) {
				throw new IllegalStateException("Missing planned statue carrier");
			}
			paint(this, level.map, level.width(), null,
					() -> level.addItemToSpawn(level.contentBuild.takeOne(this, planned.rewards.size() - 1)),
					(IntConsumer) cell -> {
						List<Item> equipment =
								level.contentBuild.take(this, 0, planned.rewards.size() - 1);
						level.mobs.add(Statue.fromContent(cell, level.contentBuild.floor.context.scalingDepth,
								(Weapon) equipment.get(0), armored ? (Armor) equipment.get(1) : null));
					});
			return;
		}
		paint(this, level.map, level.width(), null,
				() -> level.addItemToSpawn(new IronKey(Dungeon.depth)), (cx, cy) -> {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Statue statue = source == null ? Statue.random()
					: Statue.random(true, GenerationPlan.Context.capture(), state, source);
			if (state != null) Generator.restore(state);
			statue.pos = cx + cy * level.width();
			level.mobs.add(statue);
		});
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static void paint(Room room, int[] map, int width, java.util.Random common,
			Runnable key, IntConsumer spawn) {
		paint(room, map, width, common, key, (cx, cy) -> spawn.accept(cx + cy * width));
	}

	// Keep live coordinate conversion after statue construction without duplicating the schedule.
	private static void paint(Room room, int[] map, int width, java.util.Random common,
			Runnable key, BiConsumer<Integer, Integer> spawn) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY);
			Point c = room.center();
			int cx = c.x;
			int cy = c.y;
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.LOCKED);
			key.run();
			if (door.x == room.left) {
				Painter.fill(map, width, room.right - 1, room.top + 1, 1, room.height() - 2, Terrain.STATUE);
				cx = room.right - 2;
			} else if (door.x == room.right) {
				Painter.fill(map, width, room.left + 1, room.top + 1, 1, room.height() - 2, Terrain.STATUE);
				cx = room.left + 2;
			} else if (door.y == room.top) {
				Painter.fill(map, width, room.left + 1, room.bottom - 1, room.width() - 2, 1, Terrain.STATUE);
				cy = room.bottom - 2;
			} else if (door.y == room.bottom) {
				Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, 1, Terrain.STATUE);
				cy = room.top + 2;
			}
			spawn.accept(cx, cy);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}
}
