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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.TowerPotionRules;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class WndTradeItem extends WndInfoItem {

	private static final float GAP		= 2;
	private static final int BTN_HEIGHT	= 18;

	private WndBag owner;

	private boolean selling = false;
	private final java.util.ArrayList<Button> agentMinCliButtons = new java.util.ArrayList<>();
	private final Hero tradeHero = Dungeon.hero;
	private final com.shatteredpixel.shatteredpixeldungeon.levels.Level tradeLevel = Dungeon.level;
	private final int tradeGold = Dungeon.gold;
	private Item tradeItem;
	private Heap tradeHeap;
	private int tradeQuantity, tradePrice;

	//selling
	public WndTradeItem( final Item item, WndBag owner ) {

		super(item);

		selling = true;

		this.owner = owner;
		tradeItem = item;
		tradeQuantity = item.quantity();
		tradePrice = item.value();

		float pos = height;

		//find the shopkeeper in the current level
		Shopkeeper shop = null;
		for (Char ch : Actor.chars()){
			if (ch instanceof Shopkeeper){
				shop = (Shopkeeper) ch;
				break;
			}
		}
		final Shopkeeper finalShop = shop;

		if (item.quantity() == 1 || (item instanceof MissileWeapon && item.isUpgradable())) {

			if (item instanceof MissileWeapon && ((MissileWeapon) item).extraThrownLeft){
				RenderedTextBlock warn = PixelScene.renderTextBlock(Messages.get(WndUpgrade.class, "thrown_dust"), 6);
				warn.hardlight(CharSprite.WARNING);
				warn.maxWidth(this.width);
				warn.setPos(0, pos + GAP);
				add(warn);
				pos = warn.bottom();
			}

			RedButton btnSell = new RedButton( Messages.get(this, "sell", item.value()) ) {
				@Override
				protected void onClick() {
					sell( item, finalShop);
					hide();
				}
			};
			btnSell.setRect( 0, pos + GAP, width, BTN_HEIGHT );
			btnSell.icon(new ItemSprite(ItemSpriteSheet.GOLD));
			registerCliButton(btnSell, "sell");
			add( btnSell );

			pos = btnSell.bottom();

		} else {

			int priceAll= item.value();
			RedButton btnSell1 = new RedButton( Messages.get(this, "sell_1", priceAll / item.quantity()) ) {
				@Override
				protected void onClick() {
					sellOne( item, finalShop );
					hide();
				}
			};
			btnSell1.setRect( 0, pos + GAP, width, BTN_HEIGHT );
			btnSell1.icon(new ItemSprite(ItemSpriteSheet.GOLD));
			registerCliButton(btnSell1, "sell_one");
			add( btnSell1 );
			RedButton btnSellAll = new RedButton( Messages.get(this, "sell_all", priceAll ) ) {
				@Override
				protected void onClick() {
					sell( item, finalShop );
					hide();
				}
			};
			btnSellAll.setRect( 0, btnSell1.bottom() + 1, width, BTN_HEIGHT );
			btnSellAll.icon(new ItemSprite(ItemSpriteSheet.GOLD));
			registerCliButton(btnSellAll, "sell_all");
			add( btnSellAll );

			pos = btnSellAll.bottom();

		}

		resize( width, (int)pos );
	}

	//buying
	public WndTradeItem( final Heap heap ) {

		super(heap);

		selling = false;

		Item item = heap.peek();

		float pos = height;

		final int price = heap.salePrice();
		tradeHeap = heap;
		tradeItem = item;
		tradeQuantity = item.quantity();
		tradePrice = price;
		final boolean duplicateBag = ownsSameBag(heroBackpack(), item);

		RedButton btnBuy = new RedButton( Messages.get(this, "buy", price) ) {
			@Override
			protected void onClick() {
				hide();
				buy( heap );
			}
		};
		btnBuy.setRect( 0, pos + GAP, width, BTN_HEIGHT );
		btnBuy.icon(new ItemSprite(ItemSpriteSheet.GOLD));
		registerCliButton(btnBuy, "buy");
		btnBuy.enable( price <= Dungeon.gold && !duplicateBag
				&& TowerPotionRules.canCollect(item, heroBackpack()) );
		add( btnBuy );

		pos = btnBuy.bottom();

		final MasterThievesArmband.Thievery thievery = Dungeon.hero.buff(MasterThievesArmband.Thievery.class);
		if (!duplicateBag && thievery != null && !thievery.isCursed() && thievery.chargesToUse(item) > 0) {
			final float chance = thievery.stealChance(item);
			final int chargesToUse = thievery.chargesToUse(item);
			RedButton btnSteal = new RedButton(Messages.get(this, "steal", Math.min(100, (int) (chance * 100)), chargesToUse), 6) {
				@Override
				protected void onClick() {
					if (chance >= 1){
						thievery.steal(item);
						Hero hero = Dungeon.hero;
						Item item = heap.pickUp();
						hide();

						if (!item.doPickUp(hero)) {
							Dungeon.level.drop(item, heap.pos).sprite.drop();
						}
					} else {
						GameScene.show(new WndOptions(new ItemSprite(ItemSpriteSheet.ARTIFACT_ARMBAND),
								Messages.titleCase(Messages.get(MasterThievesArmband.class, "name")),
								Messages.get(WndTradeItem.class, "steal_warn"),
								Messages.get(WndTradeItem.class, "steal_warn_yes"),
								Messages.get(WndTradeItem.class, "steal_warn_no")){
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0){
									if (thievery.steal(item)) {
										Hero hero = Dungeon.hero;
										Item item = heap.pickUp();
										WndTradeItem.this.hide();

										if (!item.doPickUp(hero)) {
											Dungeon.level.drop(item, heap.pos).sprite.drop();
										}
									} else {
										for (Mob mob : Dungeon.level.mobs) {
											if (mob instanceof Shopkeeper) {
												mob.yell(Messages.get(mob, "thief"));
												((Shopkeeper) mob).flee();
												break;
											}
										}
										WndTradeItem.this.hide();
									}
								}
							}
						});
					}
				}
			};
			btnSteal.setRect(0, pos + 1, width, BTN_HEIGHT);
			btnSteal.icon(new ItemSprite(ItemSpriteSheet.ARTIFACT_ARMBAND));
			registerCliButton(btnSteal, "steal");
			add(btnSteal);

			pos = btnSteal.bottom();

		}

		resize(width, (int) pos);
	}

	private void registerCliButton(Button button, String action) {
		button.agentMinControlId("selection.trade." + action);
		agentMinCliButtons.add(button);
	}

	public Button[] agentMinCliOptionButtons() {
		return agentMinCliButtons.toArray(new Button[0]);
	}

	/** Recheck only before a CLI transaction; observation uses the already-rendered quote. */
	public boolean agentMinCliTradeValid() {
		if (Dungeon.hero != tradeHero || Dungeon.level != tradeLevel || tradeHero == null
				|| !tradeHero.isAlive() || Dungeon.gold != tradeGold || tradeItem.quantity() != tradeQuantity) return false;
		if (selling) return tradeHero.belongings.contains(tradeItem)
				&& Shopkeeper.canSell(tradeItem) && tradeItem.value() == tradePrice;
		return tradeLevel.heaps.get(tradeHeap.pos) == tradeHeap && tradeHeap.type == Heap.Type.FOR_SALE
				&& tradeHeap.size() == 1 && tradeHeap.peek() == tradeItem && tradeHeap.salePrice() == tradePrice
				&& !ownsSameBag(heroBackpack(), tradeItem) && TowerPotionRules.canCollect(tradeItem, heroBackpack());
	}
	
	@Override
	public void hide() {
		
		super.hide();
		CurrencyIndicator.showGold = false;

		if (owner != null) {
			owner.hide();
		}
		if (selling) Shopkeeper.sell();
	}

	public static void sell( Item item ) {
		sell(item, null);
	}

	public static void sell( Item item, Shopkeeper shop ) {
		
		Hero hero = Dungeon.hero;
		if (item == null || hero == null || !hero.isAlive() || !hero.belongings.contains(item)) return;
		
		if (item.isEquipped( hero ) && !((EquipableItem)item).doUnequip( hero, false )) {
			return;
		}
		item.detachAll( hero.belongings.backpack );
		if (item instanceof MissileWeapon) {
			MissileWeapon.UpgradedSetTracker.markSold(hero, (MissileWeapon) item, shop != null);
			MissileWeapon.sanitizeInventorySets(hero, null);
		}

		//selling items in the sell interface doesn't spend time
		hero.spend(-hero.cooldown());

		new Gold( item.value() ).doPickUp( hero );

		if (shop != null){
			shop.buybackItems.add(item);
			while (shop.buybackItems.size() > Shopkeeper.MAX_BUYBACK_HISTORY){
				shop.buybackItems.remove(0);
			}
		}
	}

	public static void sellOne( Item item ) {
		sellOne( item, null );
	}

	public static void sellOne( Item item, Shopkeeper shop ) {
		Hero hero = Dungeon.hero;
		if (item == null || hero == null || !hero.isAlive() || !hero.belongings.contains(item)) return;
		
		if (item.quantity() <= 1) {
			sell( item, shop );
		} else {
			
			item = item.detach( hero.belongings.backpack );
			if (item instanceof MissileWeapon) {
				MissileWeapon.UpgradedSetTracker.markSold(hero, (MissileWeapon) item, shop != null);
				MissileWeapon.sanitizeInventorySets(hero, null);
			}

			//selling items in the sell interface doesn't spend time
			hero.spend(-hero.cooldown());

			new Gold( item.value() ).doPickUp( hero );

			if (shop != null){
				shop.buybackItems.add(item);
				while (shop.buybackItems.size() > Shopkeeper.MAX_BUYBACK_HISTORY){
					shop.buybackItems.remove(0);
				}
			}
		}
	}
	
	private void buy( Heap heap ) {
		if (ownsSameBag(heroBackpack(), heap.peek())
				|| !TowerPotionRules.canCollect(heap.peek(), heroBackpack())) return;

		int price = heap.salePrice();
		Item item = heap.pickUp();
		if (item == null) return;

		if(hero.pointsNegative(Talent.COWBOY)*3> Random.Int(20) && hero.pointsNegative(Talent.COWBOY)>0){
			item.detach(hero.belongings.backpack);
			item =new ThrowingStone();
			//Dungeon.level.drop(item,hero.pos).sprite.drop(hero.pos);
			//item =null;
		}
		if(hero.hasTalent(Talent.THRID_HAND)){
			if(hero.pointsInTalent(Talent.THRID_HAND)<=Random.Int(10)){
				Dungeon.gold -= price;
				Catalog.countUses(Gold.class, price);
			}else{
				//GLog.p("你趁老板不注意，拾走了这件商品");
				GLog.p(Messages.get(WndTradeItem.class, "hand_steal"));
			}

		}else{
			Dungeon.gold -= price;
			Catalog.countUses(Gold.class, price);
		}

		
		if (!item.doPickUp( hero )) {
			Dungeon.level.drop( item, heap.pos ).sprite.drop();
		}
	}

	private static Bag heroBackpack() {
		return Dungeon.hero == null || Dungeon.hero.belongings == null
				? null : Dungeon.hero.belongings.backpack;
	}

	static boolean ownsSameBag(Bag backpack, Item candidate) {
		if (backpack == null || !(candidate instanceof Bag)) return false;
		for (Item owned : backpack) {
			if (owned != null && owned.getClass() == candidate.getClass()) return true;
		}
		return false;
	}
}
