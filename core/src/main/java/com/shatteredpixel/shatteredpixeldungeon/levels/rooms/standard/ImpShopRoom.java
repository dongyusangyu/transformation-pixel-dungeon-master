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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ImpShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentBuild;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.HikingBackpack;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

//shops probably shouldn't extend special room, because of cases like this.
public class ImpShopRoom extends ShopRoom {

	private boolean impSpawned = false;

	//force a certain size here to guarantee enough room for 48 items, and the same center space
	@Override
	public int minWidth() {
		return 9;
	}
	public int minHeight() {
		return 9;
	}
	public int maxWidth() { return 9; }
	public int maxHeight() { return 9; }


	@Override
	public void paint(Level level) {
		//this room isn't actually filled in until the city boss is defeated, at the earliest
		//but we want to decide the items as part of levelgen
		if (itemsToSpawn == null && level.contentBuild == null) {
			itemRandom = level.itemGenerationRandom();
			itemsToSpawn = generateItems();
		}
	}

	public boolean preparePlannedStock() {
		if (itemsToSpawn != null) {
			plannedStock = true;
			return true;
		}
		if (Dungeon.contentProfile == null) return false;
		ContentPlan.Floor floor = Dungeon.contentProfile.floor(20);
		ContentPlan.Source source = floor.impShopSource();
		if (source == null) return false;
		new ContentBuild(floor).bind(this, source);
		return true;
	}

	public static void appendHikingBackpackIfNeeded(ArrayList<Item> stock, Belongings belongings) {
		if (shouldOfferHikingBackpack(belongings)) {
			stock.add(new HikingBackpack());
			Dungeon.LimitedDrops.HIKING_BACKPACK.drop();
		}
	}

	public static boolean shouldOfferHikingBackpack(Belongings belongings) {
		return shouldOfferHikingBackpack(Dungeon.LimitedDrops.HIKING_BACKPACK.dropped(),
				belongings != null && belongings.getItem(HikingBackpack.class) != null);
	}

	public static boolean shouldOfferHikingBackpack(boolean generated, boolean owned) {
		return !generated && !owned;
	}

	@Override
	protected ArrayList<Item> generateItems() {
		ArrayList<Item> stock = super.generateItems();
		appendHikingBackpackIfNeeded(stock,
				Dungeon.hero == null ? null : Dungeon.hero.belongings);
		return stock;
	}

	@Override
	protected void placeShopkeeper(Level level) {

		int pos = level.pointToCell(center());

		for (Point p : getPoints()){
			if (level.map[level.pointToCell(p)] == Terrain.PEDESTAL){
				pos = level.pointToCell(p);
				break;
			}
		}

		Mob shopkeeper = new ImpShopkeeper();
		shopkeeper.pos = pos;
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.add(shopkeeper);
		} else {
			level.mobs.add(shopkeeper);
		}

	}

	//fix for connections not being bundled normally
	@Override
	public Door entrance() {
		return connected.isEmpty() ? unconnectedEntrance(this) : super.entrance();
	}

	public static Door unconnectedEntrance(Room room) {
		return new Door((room.left + room.right) / 2 + 1, room.bottom - 1);
	}

	public void spawnShop(Level level){
		impSpawned = true;
		placeShopkeeper(level);
		placeItems(level);
	}

	@Override
	protected void placeItems(Level level) {
		ArrayList<Item> existing = new ArrayList<>();

		//check if there are existing items and remove them
		for (Heap h : level.heaps.valueList()){
			if (inside(level.cellToPoint(h.pos))){
				existing.addAll(h.items);
				level.heaps.remove(h.pos);
				if (h.sprite != null) h.sprite.kill();
			}
		}

		super.placeItems(level);

		//place any existing items below the room
		if (!existing.isEmpty()){
			int pos = level.pointToCell(new Point(left+2, bottom+2));
			for (Item i :existing){
				level.drop(i, pos + Random.Int(5));
			}
		}

	}

	public boolean shopSpawned(){
		return impSpawned;
	}

	private static final String IMP = "imp_spawned";
	private static final String ITEMS = "items";

	public static boolean hallsShopPreviouslyOpened() {
		if (!Dungeon.levelHasBeenGenerated(21, 0)) return false;
		int slot = GamesInProgress.curSlot;
		if (slot < 1 || slot > SaveManager.MAX_SLOTS) return true;
		try {
			// Inspect the saved room flag without loading the level or running its onLevelLoad hooks.
			Bundle level = SaveManager.loadLevel(slot, 21, 0).getBundle("level");
			if (level.isNull() || !level.contains("rooms")) return true;
			Bundle[] rooms = level.getBundleArray("rooms");
			if (rooms == null) return true;
			for (Bundle room : rooms) {
				if (room.getBoolean(IMP)) return true;
			}
			return false;
		} catch (IOException e) {
			// Do not create a second stock if the existing shop state cannot be verified.
			ShatteredPixelDungeon.reportException(e);
			return true;
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(IMP, impSpawned);
		if (itemsToSpawn != null) bundle.put(ITEMS, itemsToSpawn);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		impSpawned = bundle.getBoolean(IMP);
		if (bundle.contains( ITEMS )) {
			itemsToSpawn = new ArrayList<>((Collection<Item>) ((Collection<?>) bundle.getCollection(ITEMS)));
		}
	}

	@Override
	public void onLevelLoad(Level level) {
		super.onLevelLoad(level);

		if (!Imp.Quest.earnedShop() || impSpawned) return;
		if (Dungeon.depth == 21 && Dungeon.branch == 0 && (!Imp.Quest.isOld()
				|| (level instanceof HallsLevel && Dungeon.generationVersion >= ContentPlan.VERSION))) {
			// A modern vault result only opens new stock in the city.
			return;
		}
		spawnShop(level);
	}
}
