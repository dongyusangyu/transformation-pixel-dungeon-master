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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public class ToxicGasRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {

		int[] prizeIndex = {1};
		paint(this, level.map, level.width(), null,
				cell -> Blob.seed(cell, 30, ToxicGas.class, level),
				cell -> level.setTrap(new ToxicVent().reveal(), cell),
				cell -> Blob.seed(cell, 12, ToxicGasSeed.class, level),
				() -> level.contentBuild == null ? mainGold(level) : level.contentBuild.takeOne(this, 0),
				(item, cell) -> level.drop(item, cell).type = Heap.Type.SKELETON,
				() -> level.contentBuild == null ? prize(level) : level.contentBuild.takeOne(this, prizeIndex[0]++),
				(item, cell) -> level.drop(item, cell).type = Heap.Type.CHEST,
				() -> level.addItemToSpawn(level.contentBuild == null ? new PotionOfPurity()
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)));
	}

	/** Full array-only scheduling; gold supplies the doubled reward, without requiring live entities. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random generator,
			IntConsumer gas, IntConsumer vent, IntConsumer seedGas, Supplier<T> gold,
			ObjIntConsumer<T> skeleton, Supplier<T> prize, ObjIntConsumer<T> chest, Runnable purity) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			ArrayList<Integer> goldPositions = paint(room, map, width, generator, gas, vent, seedGas);
			int furthestPos = goldPositions.remove(0);
			skeleton.accept(gold.get(), furthestPos);
			for (int i = 0; i < 2; i++) {
				T item = prize.get();
				chest.accept(item, goldPositions.remove(0));
			}
			purity.run();
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.REGULAR);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static Item mainGold(Level level) {
		java.util.Random goldSource = level.itemGenerationRandom();
		Generator.State goldState = goldSource == null ? null : Generator.snapshot();
		Item mainGold = goldSource == null ? new Gold().random()
				: GenerationPlan.randomItem(Gold.class, GenerationPlan.Context.capture(), goldState, goldSource).create();
		if (goldState != null) Generator.restore(goldState);
		mainGold.quantity(mainGold.quantity()*2);
		return mainGold;
	}

	private static Item prize(Level level) {
		Item item;
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			item = GenerationPlan.roomPrize(ToxicGasRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
		} else {
			item = level.findPrizeItem(TrinketCatalyst.class);
			if (item == null) item = new Gold().random();
		}
		return item;
	}

	public static ArrayList<Integer> paint(Room room, int[] map, int width, java.util.Random generator,
			IntConsumer gas, IntConsumer vent, IntConsumer seedGas) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
			Point center = room.center();
			map[center.x + center.y * width] = Terrain.STATUE;

			for (Point p : room.getPoints()) {
				int cell = p.x + p.y * width;
				//as if gas has been spreading in the room for a while
				if (map[cell] == Terrain.EMPTY) gas.accept(cell);
			}

			int traps = Math.min(room.width()-2, room.height()-2);
			for (int i = 0; i < traps; i++) {
				int cell;
				do {
					Point p = room.random(2);
					cell = p.x + p.y * width;
				} while (map[cell] != Terrain.EMPTY);
				vent.accept(cell);
				seedGas.accept(cell);
				map[cell] = Terrain.INACTIVE_TRAP;
			}

			//skeleton with 2x gold, somewhat far from entry
			//then 2 chests with regular gold (no mimics, chance for trinket catalyst)
			//we generate excess positions to ensure skull is far from entrance
			ArrayList<Integer> goldPositions = new ArrayList<>();
			for (int i = 0; i < 8; i++) {
				int posToAdd;
				do {
					Point p = room.random(2);
					posToAdd = p.x + p.y * width;
				} while (map[posToAdd] == Terrain.STATUE || goldPositions.contains(posToAdd));
				goldPositions.add(posToAdd);
			}

			int furthestPos = -1;
			Point furthest = null;
			Point entry = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			for (int cell : goldPositions) {
				Point p = new Point(cell % width, cell / width);
				if (furthestPos == -1 || Point.distance(entry, p) > Point.distance(entry, furthest)) {
					furthestPos = cell;
					furthest = p;
				}
			}
			goldPositions.remove((Integer) furthestPos);
			goldPositions.add(0, furthestPos);
			return goldPositions;
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		if (!super.canPlaceCharacter(p, l)) {
			return false;
		}
		Blob gas = l.blobs.get(ToxicGas.class);
		return canPlaceCharacter(gas == null ? null : gas.cur, gas == null ? 0 : gas.volume,
				() -> l.pointToCell(p));
	}

	public static boolean canPlaceCharacter(int[] gas, int volume, IntSupplier cell) {
		return volume == 0 || gas[cell.getAsInt()] == 0;
	}

	public static class ToxicGasSeed extends Blob {

		@Override
		protected void evolve() {
			int cell;
			ToxicGas gas = (ToxicGas) Dungeon.level.blobs.get(ToxicGas.class);
			for (int i=area.top-1; i <= area.bottom; i++) {
				for (int j = area.left-1; j <= area.right; j++) {
					cell = j + i* Dungeon.level.width();
					if (Dungeon.level.insideMap(cell)) {
						if (Dungeon.level.map[cell] != Terrain.INACTIVE_TRAP){
							off[cell] = 0;
							continue;
						}

						off[cell] = cur[cell];
						volume += off[cell];

						if (gas == null || gas.volume == 0){
							GameScene.add(Blob.seed(cell, off[cell], ToxicGas.class));
						} else if (gas.cur[cell] <= 9*off[cell]){
							GameScene.add(Blob.seed(cell, off[cell], ToxicGas.class));
						}
					}
				}
			}
		}

	}

	public static class ToxicVent extends Trap {

		{
			color = BLACK;
			shape = GRILL;

			canBeHidden = false;
			active = false;
		}

		@Override
		public void activate() {
			//does nothing, this trap is just decoration and is always deactivated
		}

	}
}
