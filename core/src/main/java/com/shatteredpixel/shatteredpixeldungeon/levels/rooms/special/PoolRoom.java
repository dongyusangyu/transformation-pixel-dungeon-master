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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class PoolRoom extends SpecialRoom {

	private static final int NPIRANHAS	= 3;
	
	@Override
	public int minWidth() {
		return 6;
	}
	
	@Override
	public int minHeight() {
		return 6;
	}
	
	public void paint(Level level ) {
		PoolRoom.<Mob>paint(this, level.map, level.width(),
				() -> hero.pointsInTalent(Talent.FISHING_TIME),
				pos -> level.drop(level.contentBuild == null ? prize(level)
						: level.contentBuild.takeOne(this, 0), pos).type = Heap.Type.CHEST,
				() -> level.addItemToSpawn(level.contentBuild == null ? new PotionOfInvisibility()
						: level.contentBuild.takeOne(this, 1)), Piranha::random,
				(fish, cell) -> fish.pos = cell, fish -> level.findMob(fish.pos) != null,
				level.mobs::add, null);
	}

	/** Array-only content scheduling; null common retains the room binding and caller RNG stack. */
	public static <T> void paint(Room room, int[] map, int width, int fishingTime,
			IntConsumer reward, Runnable invisibility, Supplier<T> create, ObjIntConsumer<T> position,
			Predicate<T> occupied, Consumer<T> accept, java.util.Random common) {
		paint(room, map, width, () -> fishingTime, reward, invisibility, create, position, occupied, accept, common);
	}

	private static <T> void paint(Room room, int[] map, int width, IntSupplier fishingTime,
			IntConsumer reward, Runnable invisibility, Supplier<T> create, ObjIntConsumer<T> position,
			Predicate<T> occupied, Consumer<T> accept, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.WATER);
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.REGULAR);
			int x = -1, y = -1;
			if (door.x == room.left) {
				x = room.right - 1; y = room.top + room.height() / 2;
				Painter.fill(map, width, room.left + 1, room.top + 1, 1, room.height() - 2, Terrain.EMPTY_SP);
			} else if (door.x == room.right) {
				x = room.left + 1; y = room.top + room.height() / 2;
				Painter.fill(map, width, room.right - 1, room.top + 1, 1, room.height() - 2, Terrain.EMPTY_SP);
			} else if (door.y == room.top) {
				x = room.left + room.width() / 2; y = room.bottom - 1;
				Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, 1, Terrain.EMPTY_SP);
			} else if (door.y == room.bottom) {
				x = room.left + room.width() / 2; y = room.top + 1;
				Painter.fill(map, width, room.left + 1, room.bottom - 1, room.width() - 2, 1, Terrain.EMPTY_SP);
			}
			int pos = x + y * width;
			reward.accept(pos);
			map[pos] = Terrain.PEDESTAL;
			invisibility.run();
			for (int i = 0; i < NPIRANHAS; i++) {
				placeFish(room, map, width, create, position, occupied, accept);
			}
			if (fishingTime.getAsInt() == 2) {
				placeFish(room, map, width, create, position, occupied, accept);
			}
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static <T> void placeFish(Room room, int[] map, int width, Supplier<T> create,
			ObjIntConsumer<T> position, Predicate<T> occupied, Consumer<T> accept) {
		T fish = create.get();
		int cell;
		do {
			Point point = room.random();
			cell = point.x + point.y * width;
			position.accept(fish, cell);
		} while (map[cell] != Terrain.WATER || occupied.test(fish));
		accept.accept(fish);
	}
	
	private static Item prize( Level level ) {
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Item reward = GenerationPlan.roomPrize(PoolRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
			return reward;
		}

		Item prize;

		//33% chance for prize item
		if (Random.Int(3) == 0){
			prize = level.findPrizeItem();
			if (prize != null)
				return prize;
		}

		//1 floor set higher in probability, never cursed
		switch (Random.Int(5)){
			case 0: case 1: default:
				prize = Generator.randomWeapon((Dungeon.depth / 5) + 1);
				if (((Weapon)prize).hasCurseEnchant()){
					((Weapon) prize).enchant(null);
				}
				break;
			case 2:
				prize = Generator.randomMissile((Dungeon.depth / 5) + 1);
				if (((Weapon)prize).hasCurseEnchant()){
					((Weapon) prize).enchant(null);
				}
				break;
			case 3: case 4:
				prize = Generator.randomArmor((Dungeon.depth / 5) + 1);
				if (((Armor)prize).hasCurseGlyph()){
					((Armor) prize).inscribe(null);
				}
				break;
		}
		prize.cursed = false;
		prize.cursedKnown = true;
		
		//33% chance for an extra update.
		if (Random.Int(3) == 0){
			prize.upgrade();
		}

		return prize;
	}
}
