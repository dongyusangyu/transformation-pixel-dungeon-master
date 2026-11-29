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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlashingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.FlockTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrimTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.TeleportationTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.WarpingTrap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class TrapsRoom extends SpecialRoom {

	//size is a bit limited to prevent too many or too few traps
	@Override
	public int minWidth() { return 6; }
	public int maxWidth() { return 8; }

	@Override
	public int minHeight() { return 6; }
	public int maxHeight() { return 8; }

	public void paint( Level level ) {
		paint(level, null);
	}

	@FunctionalInterface
	protected interface TrapLayout {
		void paint(boolean chasm, Door door, int prizeCell);
	}

	protected final void paint(Level level, TrapLayout layout) {
		paint(this, () -> level.map, level::width, () -> Dungeon.depth,
				(type, cell) -> level.setTrap(Reflection.newInstance(type).reveal(), cell),
				() -> level.contentBuild == null ? prize(level) : level.contentBuild.takeOne(this, 0),
				(item, cell) -> level.drop(item, cell).type = Heap.Type.CHEST,
				() -> level.addItemToSpawn(level.contentBuild == null ? new PotionOfLevitation()
						: level.contentBuild.takeOne(this, 1)), null, level::pointToCell, layout);
	}

	/** Array-only scheduling; null common retains the room binding and the global RNG stack. */
	public static <T> void paint(Room room, int[] map, int width, IntSupplier depth,
			ObjIntConsumer<Class<? extends Trap>> trap, Supplier<T> prize, ObjIntConsumer<T> chest,
			Runnable levitation, java.util.Random common) {
		paint(room, () -> map, () -> width, depth, trap, prize, chest, levitation, common,
				point -> point.x + point.y * width, null);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width, IntSupplier depth,
			ObjIntConsumer<Class<? extends Trap>> trap, Supplier<T> prize, ObjIntConsumer<T> chest,
			Runnable levitation, java.util.Random common, ToIntFunction<Point> pointToCell, TrapLayout layout) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			boolean chasm = Random.Int(4, common) == 0;
			Class<? extends Trap> trapClass = null;
			if (!chasm && layout == null) {
				int region = Math.min(depth.getAsInt() / 5, levelTraps.length - 1);
				Class<? extends Trap>[] pool = levelTraps[region];
				trapClass = pool[Random.Int(pool.length, common)];
			}
			fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2,
					chasm ? Terrain.CHASM : Terrain.TRAP);
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.REGULAR);
			int lastRow = map.get()[room.left + 1 + (room.top + 1) * width.getAsInt()] == Terrain.CHASM
					? Terrain.CHASM : Terrain.EMPTY;
			int x = -1, y = -1;
			if (door.x == room.left) {
				x = room.right - 1;
				y = room.top + room.height() / 2;
				fill(map, width, x, room.top + 1, 1, room.height() - 2, lastRow);
			} else if (door.x == room.right) {
				x = room.left + 1;
				y = room.top + room.height() / 2;
				fill(map, width, x, room.top + 1, 1, room.height() - 2, lastRow);
			} else if (door.y == room.top) {
				x = room.left + room.width() / 2;
				y = room.bottom - 1;
				fill(map, width, room.left + 1, y, room.width() - 2, 1, lastRow);
			} else if (door.y == room.bottom) {
				x = room.left + room.width() / 2;
				y = room.top + 1;
				fill(map, width, room.left + 1, y, room.width() - 2, 1, lastRow);
			}
			if (layout == null) {
				// Preserve getPoints order and interleave conversion with each trap publication.
				for (Point point : room.getPoints()) {
					int cell = pointToCell.applyAsInt(point);
					if (map.get()[cell] == Terrain.TRAP) trap.accept(trapClass, cell);
				}
			}
			int pos = x + y * width.getAsInt();
			if (Random.Int(3, common) == 0) {
				if (lastRow == Terrain.CHASM) map.get()[pos] = Terrain.EMPTY;
			} else {
				map.get()[pos] = Terrain.PEDESTAL;
			}
			if (layout != null) layout.paint(chasm, door, pos);
			chest.accept(prize.get(), pos);
			levitation.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	// Read the live array and stride after evaluating room geometry, as Painter.fill(Level, ...) does.
	private static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}
	
	private static Item prize( Level level ) {
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Item reward = GenerationPlan.roomPrize(TrapsRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
			return reward;
		}

		Item prize;

		//67% chance for prize item
		if (Random.Int(3) != 0){
			prize = level.findPrizeItem();
			if (prize != null)
				return prize;
		}
		
		//1 floor set higher in probability, never cursed
		if (Random.Int(2) == 0) {
			prize = Generator.randomWeapon((Dungeon.depth / 5) + 1);
			if (((Weapon)prize).hasCurseEnchant()){
				((Weapon) prize).enchant(null);
			}
		} else {
			prize = Generator.randomArmor((Dungeon.depth / 5) + 1);
			if (((Armor)prize).hasCurseGlyph()){
				((Armor) prize).inscribe(null);
			}
		}
		prize.cursed = false;
		prize.cursedKnown = true;

		//33% chance for an extra update.
		if (Random.Int(3) == 0){
			prize.upgrade();
		}
		
		return prize;
	}

	@SuppressWarnings("unchecked")
	private static Class<?extends Trap>[][] levelTraps = new Class[][]{
			//sewers
			{GrippingTrap.class, TeleportationTrap.class, FlockTrap.class},
			//prison
			{PoisonDartTrap.class, GrippingTrap.class, ExplosiveTrap.class},
			//caves
			{PoisonDartTrap.class, FlashingTrap.class, ExplosiveTrap.class},
			//city
			{WarpingTrap.class, FlashingTrap.class, DisintegrationTrap.class},
			//halls, muahahahaha
			{GrimTrap.class}
	};
}
