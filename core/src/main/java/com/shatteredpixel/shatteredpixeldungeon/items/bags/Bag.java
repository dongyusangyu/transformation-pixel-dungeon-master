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

package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestBag;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestBag1;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestItem;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.ArcaneResin;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.Waterskin;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.TowerPotionRules;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuickBag;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Iterator;

public class Bag extends Item implements Iterable<Item> {

	public static final String AC_OPEN	= "OPEN";
	private static final ThreadLocal<Bag> confirmedHealingPickup = new ThreadLocal<>();
	
	{
		image = image(getClass());
		
		defaultAction = AC_OPEN;

		unique = true;
	}
	
	public Char owner;

	public ArrayList<Item> items = new ArrayList<>();

	public int capacity(){
		return capacity(getClass());
	}

	/** Base metadata only; instance initializers and dynamic capacity adjustments remain separate. */
	public static int image(Class<? extends Bag> bag) {
		if (bag == null || !Bag.class.isAssignableFrom(bag)) throw new IllegalArgumentException("A bag type is required");
		if (VelvetPouch.class.isAssignableFrom(bag)) return ItemSpriteSheet.POUCH;
		if (ScrollHolder.class.isAssignableFrom(bag)) return ItemSpriteSheet.HOLDER;
		if (PotionBandolier.class.isAssignableFrom(bag)) return ItemSpriteSheet.BANDOLIER;
		if (MagicalHolster.class.isAssignableFrom(bag)) return ItemSpriteSheet.HOLSTER;
		if (HikingBackpack.class.isAssignableFrom(bag)) return EXItemSpriteSheet.HIKING_BACKPACK;
		if (TestBag.class.isAssignableFrom(bag)) return ItemSpriteSheet.LOCKED_CHEST;
		if (TestBag1.class.isAssignableFrom(bag)) return ItemSpriteSheet.CRYSTAL_CHEST;
		return 11;
	}

	public static int capacity(Class<? extends Bag> bag) {
		if (bag == null || !Bag.class.isAssignableFrom(bag)) throw new IllegalArgumentException("A bag type is required");
		if (TestBag1.class.isAssignableFrom(bag)) return 24;
		if (VelvetPouch.class.isAssignableFrom(bag) || ScrollHolder.class.isAssignableFrom(bag)
				|| PotionBandolier.class.isAssignableFrom(bag) || MagicalHolster.class.isAssignableFrom(bag)
				|| HikingBackpack.class.isAssignableFrom(bag) || TestBag.class.isAssignableFrom(bag)) return 19;
		return 20;
	}

	//if an item is being quick-used from the bag, the bag should take on its targeting properties
	public Item quickUseItem;

	@Override
	public int targetingPos(Hero user, int dst) {
		if (quickUseItem != null){
			return quickUseItem.targetingPos(user, dst);
		} else {
			return super.targetingPos(user, dst);
		}
	}

	@Override
	public void execute( Hero hero, String action ) {
		quickUseItem = null;

		super.execute( hero, action );

		if (action.equals( AC_OPEN ) && !items.isEmpty()) {
			
			GameScene.show( new WndQuickBag( this ) );
			
		}
	}
	
	@Override
	public boolean collect( Bag container ) {
		if (!TowerPotionRules.canCollectBag(this, container) && confirmedHealingPickup.get() != this) {
			return false;
		}

		if (container != null && container.owner instanceof Hero) {
			MissileWeapon.prepareIncomingBag((Hero) container.owner, this);
		}

		if (autoGrabOnCollect()) {
			grabItems(container);
		}

		//if there are any quickslot placeholders that match items in this bag, assign them
		for (Item item : items) {
			Dungeon.quickslot.replacePlaceholder(item);
		}

		if (super.collect( container )) {
			
			owner = container.owner;
			
			Badges.validateAllBagsBought( this );

			if (owner instanceof Hero) {
				MissileWeapon.sanitizeInventorySets((Hero) owner, this);
				((Hero) owner).belongings.backpack.rebalanceFallbackStorage();
			}
			
			return true;
		} else {
			return false;
		}
	}

	public boolean pickUpWithHealingLimit(Hero hero, Heap heap) {
		if (hero == null || Dungeon.hero != hero || Dungeon.level == null || !hero.isAlive()
				|| heap == null || Dungeon.level.heaps.get(hero.pos) != heap || heap.peek() != this
				|| !hero.belongings.backpack.canHold(this)) {
			return false;
		}

		confirmedHealingPickup.set(this);
		try {
			if (!collect(hero.belongings.backpack)) return false;
		} finally {
			confirmedHealingPickup.remove();
		}

		// Dropping the excess first would put it on top of the bag in this heap.
		heap.pickUp();
		TowerPotionRules.moveExcessToGround(hero, this);
		finishPickup(hero, heap.pos);
		return true;
	}

	@Override
	public void onDetach( ) {
		this.owner = null;
		for (Item item : items) {
			Dungeon.quickslot.clearItem(item);
		}
		updateQuickslot();
	}

	public void grabItems(){
		if (owner instanceof Hero) {
			com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings.Backpack backpack =
					((Hero) owner).belongings.backpack;
			if (this != backpack && !isFallbackStorage()) {
				grabItems(backpack);
			}
			backpack.rebalanceFallbackStorage();
		}
	}

	public boolean isFallbackStorage() {
		return false;
	}

	protected boolean autoGrabOnCollect() {
		return true;
	}

	public void grabItems( Bag container ){
		for (Item item : container.items.toArray( new Item[0] )) {
			if (canHold( item )) {
				int slot = Dungeon.quickslot.getSlot(item);
				item.detachAll(container);
				if (!item.collect(this)) {
					item.collect(container);
				}
				if (slot != -1) {
					Dungeon.quickslot.setSlot(slot, item);
				}
			}
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	public void clear() {
		items.clear();
	}
	
	public void resurrect() {
		for (Item item : items.toArray(new Item[0])){
			if (!item.unique) items.remove(item);
		}
	}
	
	private static final String ITEMS	= "inventory";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( ITEMS, items );
	}

	//temp variable so that bags can load contents even with lost inventory debuff
	private boolean loading;

	public boolean isLoading() {
		return loading;
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );

		loading = true;
		for (Bundlable item : bundle.getCollection( ITEMS )) {
			if (item != null){
				if (!((Item)item).collect( this )){
					//force-add the item if necessary, such as if its item category changed after an update
					items.add((Item) item);
				}
			}
		}
		loading = false;
	}
	
	public boolean contains( Item item ) {
		for (Item i : items) {
			if (i == item) {
				return true;
			} else if (i instanceof Bag && ((Bag)i).contains( item )) {
				return true;
			}
		}
		return false;
	}

	/** Type compatibility only; live capacity, stacking and lost-inventory checks remain separate. */
	public static boolean canHold(Class<? extends Bag> bag, Class<?> item) {
		if (bag == null || !Bag.class.isAssignableFrom(bag)) throw new IllegalArgumentException("A bag type is required");
		if (item == null) return false;
		if (!Item.class.isAssignableFrom(item)) throw new IllegalArgumentException("An item type is required");
		if (TestBag.class.isAssignableFrom(bag)) return TestItem.class.isAssignableFrom(item);
		if (TestBag1.class.isAssignableFrom(bag)) {
			Package itemPackage = item.getPackage();
			return !Bag.class.isAssignableFrom(item) && itemPackage != null
					&& itemPackage.getName().startsWith("com.shatteredpixel.shatteredpixeldungeon.custom.testmode");
		}
		if (VelvetPouch.class.isAssignableFrom(bag)) {
			return Plant.Seed.class.isAssignableFrom(item) || Runestone.class.isAssignableFrom(item)
					|| GooBlob.class.isAssignableFrom(item) || MetalShard.class.isAssignableFrom(item);
		}
		if (ScrollHolder.class.isAssignableFrom(bag)) {
			return Scroll.class.isAssignableFrom(item) || Spell.class.isAssignableFrom(item)
					|| ArcaneResin.class.isAssignableFrom(item) || Stylus.class.isAssignableFrom(item)
					|| ScrollOfSublimation.class.isAssignableFrom(item);
		}
		if (PotionBandolier.class.isAssignableFrom(bag)) {
			return Potion.class.isAssignableFrom(item) || LiquidMetal.class.isAssignableFrom(item)
					|| Waterskin.class.isAssignableFrom(item);
		}
		if (MagicalHolster.class.isAssignableFrom(bag)) {
			return Wand.class.isAssignableFrom(item) || MissileWeapon.class.isAssignableFrom(item)
					|| Bomb.class.isAssignableFrom(item) || RubbingsTome.class.isAssignableFrom(item);
		}
		return !HikingBackpack.class.isAssignableFrom(bag) || !Bag.class.isAssignableFrom(item);
	}

	public boolean canHold( Item item ){
		if (!loading && owner != null && owner.buff(LostInventory.class) != null
			&& !item.keptThroughLostInventory()){
			return false;
		}

		if (items.contains(item) || item instanceof Bag || items.size() < capacity()){
			return true;
		} else if (item.stackable) {
			for (Item i : items) {
				if (item.hasSameExtractionRaidOrigin(i) && item.isSimilar( i )) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public Iterator<Item> iterator() {
		return new ItemIterator();
	}
	
	private class ItemIterator implements Iterator<Item> {

		private int index = 0;
		private Iterator<Item> nested = null;
		
		@Override
		public boolean hasNext() {
			if (nested != null) {
				return nested.hasNext() || index < items.size();
			} else {
				return index < items.size();
			}
		}

		@Override
		public Item next() {
			if (nested != null && nested.hasNext()) {
				
				return nested.next();
				
			} else {
				
				nested = null;
				
				Item item = items.get( index++ );
				if (item instanceof Bag) {
					nested = ((Bag)item).iterator();
				}
				
				return item;
			}
		}

		@Override
		public void remove() {
			if (nested != null) {
				nested.remove();
			} else {
				items.remove( index );
			}
		}
	}
}
