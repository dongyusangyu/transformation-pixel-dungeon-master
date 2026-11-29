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
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfMastery;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfExtraction;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SurfaceShopkeeper extends Shopkeeper {
	public static final String CLI_QUERY_INPUT = "surface.shop.query";

	public static final int QUERY_LIMIT = 5;
	public static final int QUERY_PRICE_DEPTH = 25;

	private static final Pattern QUANTITY_SUFFIX =
			Pattern.compile("^(.*?)\\s+[xX](\\d+)\\s*$");

	private static LinkedHashSet<Class<? extends Item>> queryItems() {
		LinkedHashSet<Class<? extends Item>> result = new LinkedHashSet<>();
		addGeneratorCategory(result, Generator.Category.POTION);
		addGeneratorCategory(result, Generator.Category.SCROLL);
		addGeneratorCategory(result, Generator.Category.SEED);
		addGeneratorCategory(result, Generator.Category.STONE);
		result.addAll(ExoticPotion.exoToReg.keySet());
		result.addAll(ExoticScroll.exoToReg.keySet());

		addClasses(result,
				UnstableBrew.class, InfernalBrew.class, BlizzardBrew.class,
				ShockingBrew.class, CausticBrew.class, AquaBrew.class,
				ElixirOfHoneyedHealing.class, ElixirOfAquaticRejuvenation.class,
				ElixirOfArcaneArmor.class, ElixirOfDragonsBlood.class,
				ElixirOfIcyTouch.class, ElixirOfToxicEssence.class,
				ElixirOfMight.class, ElixirOfFeatherFall.class,
				ScrollOfExtraction.class, SmallRation.class
		);
		return result;
	}

	private final HashMap<String, Integer> queryPurchases = new HashMap<>();

	@SuppressWarnings("unchecked")
	private static void addGeneratorCategory(LinkedHashSet<Class<? extends Item>> result,
											 Generator.Category category) {
		for (Class<?> itemClass : category.classes) {
			result.add((Class<? extends Item>) itemClass);
		}
	}

	@SafeVarargs
	private static void addClasses(LinkedHashSet<Class<? extends Item>> result,
								   Class<? extends Item>... classes) {
		for (Class<? extends Item> itemClass : classes) {
			result.add(itemClass);
		}
	}

	public static class Query {
		public final String itemName;
		public final int quantity;

		Query(String itemName, int quantity) {
			this.itemName = itemName;
			this.quantity = quantity;
		}
	}

	public static Query parseQuery(String text) {
		String trimmed = text == null ? "" : text.trim();
		Matcher matcher = QUANTITY_SUFFIX.matcher(trimmed);
		if (!matcher.matches()) {
			return new Query(trimmed, 1);
		}
		try {
			return new Query(matcher.group(1).trim(), Integer.parseInt(matcher.group(2)));
		} catch (NumberFormatException ignored) {
			return new Query(matcher.group(1).trim(), -1);
		}
	}

	public static boolean canQueryBuy(Item item) {
		if (item == null || item.value() <= 0) {
			return false;
		}
		if (!(item instanceof Potion
				|| item instanceof Scroll
				|| item instanceof Runestone
				|| item instanceof Plant.Seed
				|| item instanceof SmallRation)) {
			return false;
		}
		return !(item instanceof PotionOfStrength
				|| item instanceof PotionOfMastery
				|| item instanceof ElixirOfMight
				|| item instanceof Rotberry.Seed
				|| item instanceof ScrollOfUpgrade
				|| item instanceof ScrollOfEnchantment
				|| item instanceof StoneOfEnchantment);
	}

	public static boolean canQueryBuyClass(Class<? extends Item> itemClass) {
		boolean allowedType = Potion.class.isAssignableFrom(itemClass)
				|| Scroll.class.isAssignableFrom(itemClass)
				|| Runestone.class.isAssignableFrom(itemClass)
				|| Plant.Seed.class.isAssignableFrom(itemClass)
				|| itemClass == SmallRation.class;
		return allowedType && !(itemClass == PotionOfStrength.class
				|| itemClass == PotionOfMastery.class
				|| itemClass == ElixirOfMight.class
				|| itemClass == Rotberry.Seed.class
				|| itemClass == ScrollOfUpgrade.class
				|| itemClass == ScrollOfEnchantment.class
				|| itemClass == StoneOfEnchantment.class);
	}

	public static Item findQueryItem(String requestedName) {
		String normalized = normalize(requestedName);
		if (normalized.isEmpty()) {
			return null;
		}
		for (Class<? extends Item> itemClass : queryItems()) {
			Item item = Reflection.newInstance(itemClass);
			if (item != null && canQueryBuyClass(itemClass) && canQueryBuy(item)
					&& normalize(Messages.get(item, "name")).equals(normalized)) {
				return item;
			}
		}
		return null;
	}

	private static String normalize(String value) {
		return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
	}

	public int purchasedCount(Class<? extends Item> itemClass) {
		Integer count = queryPurchases.get(itemClass.getName());
		return count == null ? 0 : count;
	}

	public boolean canPurchase(Class<? extends Item> itemClass, int quantity) {
		return quantity > 0 && purchasedCount(itemClass) + quantity <= QUERY_LIMIT;
	}

	public void recordQueryPurchase(Class<? extends Item> itemClass, int quantity) {
		queryPurchases.put(itemClass.getName(),
				Math.min(QUERY_LIMIT, purchasedCount(itemClass) + quantity));
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		Hero visitor = Dungeon.hero;
		Level level = Dungeon.level;
		showConversation(() -> merchantMenu(visitor, level));
		return true;
	}

	private WndOptions merchantMenu(Hero visitor, Level level) {
		Item[] offered = buybackItems.toArray(new Item[0]);
		int[] prices = new int[offered.length];
		int[] quantities = new int[offered.length];
		int wallet = Dungeon.gold;
		String[] options = new String[4 + offered.length];
		options[0] = Messages.get(this, "sell");
		options[1] = Messages.get(this, "query");
		options[2] = Messages.get(this, "raid");
		options[3] = Messages.get(this, "talk");
		for (int i = 0; i < offered.length; i++) {
			prices[i] = offered[i].value();
			quantities[i] = offered[i].quantity();
			options[i + 4] = Messages.get(Heap.class, "for_sale", prices[i], Messages.titleCase(offered[i].title()));
		}

		return new WndOptions(sprite(), Messages.titleCase(name()), description(), options) {
			{
				optionControlId(1, "surface.shop.menu.query");
				optionControlId(2, "surface.shop.menu.raid");
			}

			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (index == 0) {
					sell();
				} else if (index == 1) {
					showQueryInput();
				} else if (index == 2) {
					showRaidOffer();
				} else if (index == 3) {
					GameScene.show(new WndTitledMessage(sprite(),
							Messages.titleCase(name()), Messages.get(SurfaceShopkeeper.this, "talk_text")));
				} else if (index > 3) {
					buyBack(index - 4, prices[index - 4], visitor, level);
				}
			}

			@Override
			protected boolean enabled(int index) {
				return index < 4 || wallet >= prices[index - 4];
			}

			@Override
			protected boolean optionCurrent(int index) {
				if (!canContinueConversation(visitor, level)) return false;
				if (index < 4) return true;
				int slot = index - 4;
				return Dungeon.gold == wallet && slot < buybackItems.size()
						&& buybackItems.get(slot) == offered[slot] && offered[slot].value() == prices[slot]
						&& offered[slot].quantity() == quantities[slot];
			}

			@Override
			protected boolean hasIcon(int index) {
				return index > 3;
			}

			@Override
			protected Image getIcon(int index) {
				return index > 3 ? new ItemSprite(offered[index - 4]) : null;
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		};
	}

	private void showRaidOffer() {
		GameScene.show(new WndOptions(
				sprite(),
				Messages.get(this, "raid_title"),
				Messages.get(this, "raid_body",
						ExtractionRaidRun.ENTRY_FEE,
						ExtractionRaidRun.EXTRA_CRYSTAL_KEY_BONUS),
				Messages.get(this, "raid_enter"),
				Messages.get(this, "raid_cancel")) {
			{
				optionControlId(0, "surface.shop.raid.enter");
				optionControlId(1, "surface.shop.raid.cancel");
			}

			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (index != 0) return;
				if (!ExtractionRaidRun.canPayEntry(Dungeon.gold)) {
					GLog.n(Messages.get(SurfaceShopkeeper.this, "raid_no_gold",
							ExtractionRaidRun.ENTRY_FEE));
				} else if (!ExtractionRaidRun.beginFromSurfaceShop()) {
					GLog.n(Messages.get(SurfaceShopkeeper.this, "raid_unavailable"));
				}
			}

			@Override
			protected boolean enabled(int index) {
				return index != 0 || ExtractionRaidRun.canPayEntry(Dungeon.gold);
			}
		});
	}

	private void buyBack(int buybackIndex, int price, Hero visitor, Level level) {
		GLog.i(Messages.get(this, "buyback"));
		Item returned = buybackItems.remove(buybackIndex);
		Dungeon.gold -= price;
		Statistics.goldCollected -= price;
		if (returned instanceof MissileWeapon) {
			MissileWeapon.UpgradedSetTracker.restoreFromMerchant(
					visitor, (MissileWeapon) returned);
		}
		if (!returned.doPickUp(visitor)) {
			level.drop(returned, visitor.pos);
		}
	}

	private void showQueryInput() {
		WndTextInput input = new WndTextInput(
				Messages.get(this, "query_title"),
				Messages.get(this, "query_body"),
				"", 80, false,
				Messages.get(this, "query_confirm"),
				Messages.get(this, "query_cancel")) {
			@Override
			public void onSelect(boolean positive, String text) {
				if (positive) {
					handleQuery(text);
				}
			}
		};
		input.agentMinCliExpose(CLI_QUERY_INPUT, "cancel");
		GameScene.show(input);
	}

	@SuppressWarnings("unchecked")
	private void handleQuery(String text) {
		Query query = parseQuery(text);
		if (query.quantity <= 0) {
			GLog.n(Messages.get(this, "invalid_quantity"));
			return;
		}
		Item item = findQueryItem(query.itemName);
		if (item == null) {
			GLog.n(Messages.get(this, "not_found"));
			return;
		}
		Class<? extends Item> itemClass = (Class<? extends Item>) item.getClass();
		if (!canPurchase(itemClass, query.quantity)) {
			GLog.n(Messages.get(this, "limit_reached", QUERY_LIMIT,
					purchasedCount(itemClass)));
			return;
		}

		int unitPrice = sellPrice(item, QUERY_PRICE_DEPTH);
		int totalPrice = unitPrice * query.quantity;
		int remaining = QUERY_LIMIT - purchasedCount(itemClass);
		GameScene.show(new WndOptions(new ItemSprite(item),
				Messages.titleCase(Messages.get(item, "name")),
				Messages.get(this, "query_offer", query.quantity, unitPrice, totalPrice, remaining),
				Messages.get(this, "buy"),
				Messages.get(this, "query_cancel")) {
			{
				optionControlId(0, "surface.shop.offer.buy");
				optionControlId(1, "surface.shop.offer.cancel");
			}

			@Override
			protected void onSelect(int index) {
				super.onSelect(index);
				if (index == 0) {
					completeQueryPurchase(itemClass, query.quantity, totalPrice);
				}
			}

			@Override
			protected boolean enabled(int index) {
				return index != 0 || Dungeon.gold >= totalPrice;
			}
		});
	}

	private void completeQueryPurchase(Class<? extends Item> itemClass, int quantity, int totalPrice) {
		if (!canPurchase(itemClass, quantity)) {
			GLog.n(Messages.get(this, "limit_reached", QUERY_LIMIT, purchasedCount(itemClass)));
			return;
		}
		if (Dungeon.gold < totalPrice) {
			GLog.n(Messages.get(this, "not_enough_gold"));
			return;
		}

		Item bought = Reflection.newInstance(itemClass);
		if (bought == null || !canQueryBuy(bought)) {
			GLog.n(Messages.get(this, "not_found"));
			return;
		}
		bought.identify(false).quantity(quantity);
		Dungeon.gold -= totalPrice;
		Catalog.countUses(Gold.class, totalPrice);
		recordQueryPurchase(itemClass, quantity);
		if (!bought.doPickUp(Dungeon.hero)) {
			Dungeon.level.drop(bought, Dungeon.hero.pos).sprite.drop();
		}
	}

	private static final String QUERY_CLASSES = "query_classes";
	private static final String QUERY_COUNTS = "query_counts";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		String[] classes = new String[queryPurchases.size()];
		int[] counts = new int[queryPurchases.size()];
		int i = 0;
		for (Map.Entry<String, Integer> entry : queryPurchases.entrySet()) {
			classes[i] = entry.getKey();
			counts[i] = entry.getValue();
			i++;
		}
		bundle.put(QUERY_CLASSES, classes);
		bundle.put(QUERY_COUNTS, counts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		queryPurchases.clear();
		String[] classes = bundle.getStringArray(QUERY_CLASSES);
		int[] counts = bundle.getIntArray(QUERY_COUNTS);
		for (int i = 0; i < Math.min(classes.length, counts.length); i++) {
			if (counts[i] > 0) {
				queryPurchases.put(classes[i], Math.min(QUERY_LIMIT, counts[i]));
			}
		}
	}
}
