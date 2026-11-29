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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfUpTier;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class CrystalPathRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			int[] nextKey = {6};
			paint(this, level.map, level.width(), () -> level.contentBuild.take(this, 0, 6),
					level::drop, heap -> heap.autoExplored = true,
					() -> level.addItemToSpawn(level.contentBuild.takeOne(this, nextKey[0]++)),
					level.contentBuild.source(this).rewards.size() == 10, null);
			return;
		}
		paint(this, level.map, level.width(),
				(potions, scrolls) -> rewardItems(level, potions, scrolls),
				level::drop, heap -> heap.autoExplored = true,
				() -> level.addItemToSpawn(new CrystalKey(Dungeon.depth)),
				() -> hero != null && hero.hasTalent(Talent.WANT_ALL),
				this::entrance, level::pointToCell, EmptyRoom::new, null);
	}

	/** Rewards alternate potion/scroll in rarity order; null common retains existing RNG bindings. */
	public static <T, H> void paint(Room room, int[] map, int width, Supplier<List<T>> rewards,
			BiFunction<T, Integer, H> drop, Consumer<H> explore, Runnable key,
			boolean wantAll, java.util.Random common) {
		paint(room, map, width, (potions, scrolls) -> {
			List<T> items = rewards.get();
			for (int i = 0; i < items.size(); i++) {
				if ((i & 1) == 0) potions.add(items.get(i)); else scrolls.add(items.get(i));
			}
		}, drop, explore, key, () -> wantAll,
				() -> room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
						: room.connected.values().iterator().next(),
				point -> point.x + point.y * width,
				() -> StandardRoom.forLayout(EmptyRoom.class,
						StandardRoom.selectSize(EmptyRoom.class, 0, 2, common), false), common);
	}

	private static <T, H> void paint(Room room, int[] map, int width,
			BiConsumer<ArrayList<T>, ArrayList<T>> rewards, BiFunction<T, Integer, H> drop,
			Consumer<H> explore, Runnable key, BooleanSupplier wantAll,
			Supplier<Door> entrance, ToIntFunction<Point> pointToCell,
			Supplier<Room> innerRoom, java.util.Random common) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);

			//rooms are ordered from closest to furthest from the entrance
			Room[] rooms = new Room[6];
			for( int i=0; i<rooms.length; i++){
				rooms[i] = innerRoom.get();
				if (common != null) rooms[i].swapLayoutRandom(common);
			}

			Point entry = new Point(entrance.get());
			int left = room.left, right = room.right, top = room.top, bottom = room.bottom;

			int prize1 = 0, prize2 = 0;
			if (entry.x == left || entry.x == right){

				Painter.drawInside(map, width, room, entry, room.width() > 8 ? 5 : 3, Terrain.EMPTY);

				int roomW1 = room.width() >= 9 ? 2 : 1;
				int roomW2 = room.width() % 2 == 0 ? 2 : 1;
				int roomH = room.height() >= 9 ? 2 : 1;

				if (entry.x == left){
					rooms[0].setPos(left+1, entry.y-roomH-1).resize(roomW1-1, roomH-1);
					map[rooms[0].left + (rooms[0].bottom+1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[1].setPos(left+1, entry.y+2).resize(roomW1-1, roomH-1);
					map[rooms[1].left + (rooms[1].top-1) * width] = Terrain.CRYSTAL_DOOR;

					rooms[2].setPos(rooms[1].right+2, entry.y-roomH-1).resize(roomW1-1, roomH-1);
					map[rooms[2].left + (rooms[2].bottom+1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[3].setPos(rooms[1].right+2, entry.y+2).resize(roomW1-1, roomH-1);
					map[rooms[3].left + (rooms[3].top-1) * width] = Terrain.CRYSTAL_DOOR;

					rooms[4].setPos(rooms[3].right+2, entry.y-roomH-1).resize(roomW2-1, roomH);
					map[rooms[4].left-1 + (rooms[4].bottom-1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[5].setPos(rooms[3].right+2, entry.y+1).resize(roomW2-1, roomH);
					map[rooms[5].left-1 + (rooms[5].top+1) * width] = Terrain.CRYSTAL_DOOR;

					prize1 = pointToCell.applyAsInt(new Point(rooms[4].left, rooms[4].bottom));
					prize2 = pointToCell.applyAsInt(new Point(rooms[5].left, rooms[5].top));
				} else {
					rooms[0].setPos(right-roomW1, entry.y-roomH-1).resize(roomW1-1, roomH-1);
					map[rooms[0].right + (rooms[0].bottom+1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[1].setPos(right-roomW1, entry.y+2).resize(roomW1-1, roomH-1);
					map[rooms[1].right + (rooms[1].top-1) * width] = Terrain.CRYSTAL_DOOR;

					rooms[2].setPos(rooms[1].left-roomW1-1, entry.y-roomH-1).resize(roomW1-1, roomH-1);
					map[rooms[2].right + (rooms[2].bottom+1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[3].setPos(rooms[1].left-roomW1-1, entry.y+2).resize(roomW1-1, roomH-1);
					map[rooms[3].right + (rooms[3].top-1) * width] = Terrain.CRYSTAL_DOOR;

					rooms[4].setPos(rooms[3].left-roomW2-1, entry.y-roomH-1).resize(roomW2-1, roomH);
					map[rooms[4].right+1 + (rooms[4].bottom-1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[5].setPos(rooms[3].left-roomW2-1, entry.y+1).resize(roomW2-1, roomH);
					map[rooms[5].right+1 + (rooms[5].top+1) * width] = Terrain.CRYSTAL_DOOR;

					prize1 = pointToCell.applyAsInt(new Point(rooms[4].right, rooms[4].bottom));
					prize2 = pointToCell.applyAsInt(new Point(rooms[5].right, rooms[5].top));
				}

			} else {
				Painter.drawInside(map, width, room, entry, room.height() > 8 ? 5 : 3, Terrain.EMPTY);

				int roomW = room.width() >= 9 ? 2 : 1;
				int roomH1 = room.height() >= 9 ? 2 : 1;
				int roomH2 = room.height() % 2 == 0 ? 2 : 1;

				if (entry.y == top){
					rooms[0].setPos(entry.x-roomW-1, top+1).resize(roomW-1, roomH1-1);
					map[rooms[0].right+1 + rooms[0].top * width] = Terrain.CRYSTAL_DOOR;
					rooms[1].setPos(entry.x+2, top+1).resize(roomW-1, roomH1-1);
					map[rooms[1].left-1 + rooms[1].top * width] = Terrain.CRYSTAL_DOOR;

					rooms[2].setPos(entry.x-roomW-1, rooms[1].bottom+2).resize(roomW-1, roomH1-1);
					map[rooms[2].right+1 + rooms[2].top * width] = Terrain.CRYSTAL_DOOR;
					rooms[3].setPos(entry.x+2,  rooms[1].bottom+2).resize(roomW-1, roomH1-1);
					map[rooms[3].left-1 + rooms[3].top * width] = Terrain.CRYSTAL_DOOR;

					rooms[4].setPos(entry.x-roomW-1, rooms[3].bottom+2).resize(roomW, roomH2-1);
					map[rooms[4].right-1 + (rooms[4].top-1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[5].setPos(entry.x+1, rooms[3].bottom+2).resize(roomW, roomH2-1);
					map[rooms[5].left+1 + (rooms[5].top-1) * width] = Terrain.CRYSTAL_DOOR;

					prize1 = pointToCell.applyAsInt(new Point(rooms[4].right, rooms[4].top));
					prize2 = pointToCell.applyAsInt(new Point(rooms[5].left, rooms[5].top));
				} else {
					rooms[0].setPos(entry.x-roomW-1, bottom-roomH1).resize(roomW-1, roomH1-1);
					map[rooms[0].right+1 + rooms[0].bottom * width] = Terrain.CRYSTAL_DOOR;
					rooms[1].setPos(entry.x+2, bottom-roomH1).resize(roomW-1, roomH1-1);
					map[rooms[1].left-1 + rooms[1].bottom * width] = Terrain.CRYSTAL_DOOR;

					rooms[2].setPos(entry.x-roomW-1, rooms[1].top-roomH1-1).resize(roomW-1, roomH1-1);
					map[rooms[2].right+1 + rooms[2].bottom * width] = Terrain.CRYSTAL_DOOR;
					rooms[3].setPos(entry.x+2, rooms[1].top-roomH1-1).resize(roomW-1, roomH1-1);
					map[rooms[3].left-1 + rooms[3].bottom * width] = Terrain.CRYSTAL_DOOR;

					rooms[4].setPos(entry.x-roomW-1, rooms[3].top-roomH2-1).resize(roomW, roomH2-1);
					map[rooms[4].right-1 + (rooms[4].bottom+1) * width] = Terrain.CRYSTAL_DOOR;
					rooms[5].setPos(entry.x+1,  rooms[3].top-roomH2-1).resize(roomW, roomH2-1);
					map[rooms[5].left+1 + (rooms[5].bottom+1) * width] = Terrain.CRYSTAL_DOOR;

					prize1 = pointToCell.applyAsInt(new Point(rooms[4].right, rooms[4].bottom));
					prize2 = pointToCell.applyAsInt(new Point(rooms[5].left, rooms[5].bottom));
				}

			}

			for (Room inner : rooms) {
				Painter.fill(map, width, inner.left, inner.top, inner.width(), inner.height(), Terrain.EMPTY_SP);
			}
			map[prize1] = Terrain.PEDESTAL;
			map[prize2] = Terrain.PEDESTAL;

			ArrayList<T> potions = new ArrayList<>(), scrolls = new ArrayList<>();
			rewards.accept(potions, scrolls);

			// Keep each center draw after the preceding drop callback.
			int shuffle = Random.Int(2, common);
			drop.apply(potions.remove(0), pointToCell.applyAsInt(rooms[shuffle == 1 ? 2 : 3].center()));
			drop.apply(scrolls.remove(0), pointToCell.applyAsInt(rooms[shuffle == 1 ? 3 : 2].center()));
			drop.apply(potions.remove(0), pointToCell.applyAsInt(rooms[shuffle == 1 ? 0 : 1].center()));
			drop.apply(scrolls.remove(0), pointToCell.applyAsInt(rooms[shuffle == 1 ? 1 : 0].center()));
			explore.accept(drop.apply(potions.remove(0), shuffle == 1 ? prize1 : prize2));
			explore.accept(drop.apply(scrolls.remove(0), shuffle == 1 ? prize2 : prize1));

			key.run();
			key.run();
			key.run();
			if (wantAll.getAsBoolean()) key.run();
			entrance.get().set(Door.Type.UNLOCKED);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private void rewardItems(Level level, ArrayList<Item> potions, ArrayList<Item> scrolls) {
		//random potion/scroll in rooms 1-4, with lower value ones going into earlier rooms
		if (Dungeon.generationVersion >= 4) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			List<GenerationPlan.Drop> planned = GenerationPlan.crystalPath(
					GenerationPlan.Context.capture(), state, source);
			if (state != null) Generator.restore(state);
			for (int i = 0; i < planned.size(); i++) {
				Item item = planned.get(i).create();
				if ((i & 1) == 0) potions.add(item); else scrolls.add(item);
			}
		} else {
			ArrayList<Item> duplicates = new ArrayList<>();

			if (Random.Int(2) == 0){
				addRewardItem(Generator.Category.POTION, potions, duplicates);
				scrolls.add(Random.Float() < ExoticCrystals.consumableExoticChance()
						? new ScrollOfUpTier() : new ScrollOfTransmutation());
			} else {
				potions.add(Random.Float() < ExoticCrystals.consumableExoticChance()
						? new PotionOfDivineInspiration() : new PotionOfExperience());
				addRewardItem(Generator.Category.SCROLL, scrolls, duplicates);
			}
			addRewardItem(Generator.Category.POTION, potions, duplicates);
			addRewardItem(Generator.Category.SCROLL, scrolls, duplicates);
			addRewardItem(Generator.Category.POTION, potions, duplicates);
			addRewardItem(Generator.Category.SCROLL, scrolls, duplicates);

			//need to undo the changes to spawn chances that the duplicates created
			for (Item i : duplicates){
				if (i instanceof ExoticPotion){
					Generator.undoDrop(ExoticPotion.exoToReg.get(i.getClass()));
				} else if (i instanceof ExoticScroll){
					Generator.undoDrop(ExoticScroll.exoToReg.get(i.getClass()));
				} else {
					Generator.undoDrop(i);
				}
			}

			//rarer potions/scrolls go later in the order
			Collections.sort(potions, new Comparator<Item>() {
				@Override
				public int compare(Item a, Item b) {
					int aVal = 0, bVal = 0;
					Class aCls = a.getClass(), bCls = b.getClass();
					if (a instanceof ExoticPotion){
						aCls = ExoticPotion.exoToReg.get(aCls);
					}
					if (b instanceof ExoticPotion){
						bCls = ExoticPotion.exoToReg.get(bCls);
					}
					for (int i = 0; i < Generator.Category.POTION.classes.length; i++){
						if (aCls == Generator.Category.POTION.classes[i]) aVal = (int)Generator.Category.POTION.defaultProbsTotal[i];
						if (bCls == Generator.Category.POTION.classes[i]) bVal = (int)Generator.Category.POTION.defaultProbsTotal[i];
					}
					return bVal - aVal;
				}
			});
			Collections.sort(scrolls, new Comparator<Item>() {
				@Override
				public int compare(Item a, Item b) {
					int aVal = 0, bVal = 0;
					Class aCls = a.getClass(), bCls = b.getClass();
					if (a instanceof ExoticScroll){
						aCls = ExoticScroll.exoToReg.get(aCls);
					}
					if (b instanceof ExoticScroll){
						bCls = ExoticScroll.exoToReg.get(bCls);
					}
					for (int i = 0; i < Generator.Category.SCROLL.classes.length; i++){
						if (aCls == Generator.Category.SCROLL.classes[i]) aVal = (int)Generator.Category.SCROLL.defaultProbsTotal[i];
						if (bCls == Generator.Category.SCROLL.classes[i]) bVal = (int)Generator.Category.SCROLL.defaultProbsTotal[i];
					}
					return bVal - aVal;
				}
			});
		}
	}

	//this prevents duplicates
	public void addRewardItem(Generator.Category cat, ArrayList<Item> items, ArrayList<Item> dupes){
		while (true) {
			Item reward = Generator.random(cat);

			//we have to de-exotify for comparison here to weed out duplicates
			Class rewardClass = reward.getClass();
			if (reward instanceof ExoticPotion){
				rewardClass = ExoticPotion.exoToReg.get(rewardClass);
			} else if (reward instanceof ExoticScroll){
				rewardClass = ExoticScroll.exoToReg.get(rewardClass);
			}

			boolean dupe = false;
			for (Item i : items){
				Class iClass = i.getClass();
				if (i instanceof ExoticPotion){
					iClass = ExoticPotion.exoToReg.get(iClass);
				} else if (i instanceof ExoticScroll){
					iClass = ExoticScroll.exoToReg.get(iClass);
				}
				if (iClass == rewardClass){
					dupes.add(reward);
					dupe = true;
					break;
				}
			}

			if (!dupe){
				items.add(reward);
				return;
			}
		}
	}

	@Override
	public boolean canConnect(Point p) {
		if (!super.canConnect(p)){
			return false;
		}
		//only place doors in the center
		if (Math.abs(p.x - (right - (width()-1)/2f)) < 1f){
			return true;
		}
		if (Math.abs(p.y - (bottom - (height()-1)/2f)) < 1f){
			return true;
		}
		return false;
	}

}
