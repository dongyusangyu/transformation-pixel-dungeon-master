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
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.AlchemyPage;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class LaboratoryRoom extends SpecialRoom {

	public void paint( Level level ) {
		LaboratoryRoom.<Item>paint(this, level.map, level.width(), null, () -> {
			if (level.contentBuild != null) return level.contentBuild.take(this, 0,
					level.contentBuild.source(this).rewards.size() - 2);
			java.util.Random source = level.itemGenerationRandom();
			if (source == null) return null;
			Generator.State state = Generator.snapshot();
			List<Item> rewards = GenerationPlan.roomRewards(LaboratoryRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			Generator.restore(state);
			return rewards;
		}, () -> Random.NormalIntRange(1, 2, level.itemGenerationRandom()), i -> prize(level),
				pos -> level.heaps.get(pos) != null, (item, pos) -> level.drop(item, pos),
				() -> 1 + Dungeon.depth / 5, pos -> Blob.seed(pos, 1, Alchemy.class, level),
				() -> level.contentBuild == null ? new EnergyCrystal().quantity(5)
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 2), () -> {
			ArrayList<String> missingPages = new ArrayList<>();
			for (String page : Document.ALCHEMY_GUIDE.pageNames()) {
				if (!Document.ALCHEMY_GUIDE.isPageFound(page)) missingPages.add(page);
			}
			return missingPages;
		}, name -> {
			AlchemyPage page = new AlchemyPage();
			page.page(name);
			return page;
		}, () -> level.addItemToSpawn(level.contentBuild == null ? new IronKey(Dungeon.depth)
				: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)));
	}

	/** Journal data is read after rewards; each page is created before its landing search. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<T>> preparedRewards, IntSupplier legacyCount, IntFunction<T> legacyReward,
			IntPredicate occupied, BiConsumer<T, Integer> drop, IntSupplier chapter,
			IntConsumer seedAlchemy, Supplier<T> energy, Supplier<List<String>> missingPages,
			Function<String, T> page, Runnable supply) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.EMPTY_SP);
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			Point pot = null;
			if (entrance.x == room.left) {
				pot = new Point(room.right - 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.x == room.right) {
				pot = new Point(room.left + 1, Random.Int(2, common) == 0 ? room.top + 1 : room.bottom - 1);
			} else if (entrance.y == room.top) {
				pot = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.bottom - 1);
			} else if (entrance.y == room.bottom) {
				pot = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.top + 1);
			}
			map[pot.x + width * pot.y] = Terrain.ALCHEMY;
			int currentChapter = chapter.getAsInt();
			seedAlchemy.accept(pot.x + width * pot.y);
			int pos = landing(room, map, width, occupied);
			drop.accept(energy.get(), pos);
			List<T> rewards = preparedRewards == null ? null : preparedRewards.get();
			int n = rewards == null ? legacyCount.getAsInt() : rewards.size();
			for (int i = 0; i < n; i++) {
				pos = landing(room, map, width, occupied);
				drop.accept(rewards == null ? legacyReward.apply(i) : rewards.get(i), pos);
			}
			List<String> pages = missingPages.get();
			int chapterTarget = pages.size() <= 5 ? 2 : 1;
			if (!pages.isEmpty() && currentChapter >= chapterTarget) {
				int pagesToDrop = Math.min(pages.size(), currentChapter - chapterTarget + 1);
				for (int i = 0; i < pagesToDrop; i++) {
					T reward = page.apply(pages.get(i));
					pos = landing(room, map, width, occupied);
					drop.accept(reward, pos);
				}
			}
			entrance.set(Door.Type.LOCKED);
			supply.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static int landing(Room room, int[] map, int width, IntPredicate occupied) {
		int attempts = 8 * (room.width() - 2) * (room.height() - 2);
		for (int i = 0; i < attempts; i++) {
			Point point = room.random();
			int pos = point.x + point.y * width;
			if (map[pos] == Terrain.EMPTY_SP && !occupied.test(pos)) return pos;
		}

		// Small rooms can run out of empty cells when many guide pages are missing.
		int stackCell = -1;
		for (int y = room.top + 1; y < room.bottom; y++) {
			for (int x = room.left + 1; x < room.right; x++) {
				int pos = x + y * width;
				if (map[pos] != Terrain.EMPTY_SP) continue;
				if (!occupied.test(pos)) return pos;
				if (stackCell == -1) stackCell = pos;
			}
		}
		if (stackCell == -1) throw new IllegalStateException("Laboratory has no floor for rewards");
		return stackCell;
	}

	public void ensureTowerRewards(Level level) {
		ensureTowerRewards(level, 5);
	}

	public void ensureTowerRewards(Level level, int requiredEnergy) {
		int energyQuantity = 0;
		boolean hasNonStrengthPotion = false;
		for (Heap heap : level.heaps.valueList()) {
			if (!inside(level.cellToPoint(heap.pos))) continue;
			for (Item item : heap.items) {
				if (item instanceof EnergyCrystal) {
					energyQuantity += item.quantity();
				} else if (item instanceof Potion && !(item instanceof PotionOfStrength)) {
					hasNonStrengthPotion = true;
				}
			}
		}

		if (energyQuantity < requiredEnergy) {
			dropReward(level, new EnergyCrystal().quantity(requiredEnergy - energyQuantity));
		}
		if (!hasNonStrengthPotion) {
			Item potion;
			if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
				java.util.Random source = level.itemGenerationRandom();
				Generator.State state = source == null ? null : Generator.snapshot();
				potion = GenerationPlan.roomRewards(LaboratoryRoom.class, GenerationPlan.Context.capture(),
						Dungeon.challenges, state, source).get(0).create();
				if (state != null) Generator.restore(state);
			} else {
				do {
					potion = Generator.randomUsingDefaults(Generator.Category.POTION);
				} while (potion instanceof PotionOfStrength);
			}
			dropReward(level, potion);
		}
	}

	private void dropReward(Level level, Item reward) {
		ArrayList<Integer> emptyCells = new ArrayList<>();
		ArrayList<Integer> occupiedCells = new ArrayList<>();
		for (Point point : itemPlaceablePoints(level)) {
			int cell = level.pointToCell(point);
			if (level.map[cell] != Terrain.EMPTY_SP) continue;
			if (level.heaps.get(cell) == null) {
				emptyCells.add(cell);
			} else {
				occupiedCells.add(cell);
			}
		}
		if (!emptyCells.isEmpty()) {
			level.drop(reward, Random.element(emptyCells));
		} else if (!occupiedCells.isEmpty()) {
			level.drop(reward, Random.element(occupiedCells));
		}
	}
	
	private static Item prize( Level level ) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Item reward = GenerationPlan.roomPrize(LaboratoryRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
			return reward;
		}

		Item prize = level.findPrizeItem( TrinketCatalyst.class );
		if (prize == null){
			prize = level.findPrizeItem( PotionOfStrength.class );
			if (prize == null) {
				prize = Generator.random(Random.oneOf(Generator.Category.POTION, Generator.Category.STONE));
			}
		}

		return prize;
	}
}
