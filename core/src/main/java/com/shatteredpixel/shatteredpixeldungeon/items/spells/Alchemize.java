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

package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnergizeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.concurrent.Callable;

public class Alchemize extends Spell {
	
	{
		image = ItemSpriteSheet.ALCHEMIZE;

		talentChance = 1/(float)Recipe.OUT_QUANTITY;
	}

	private int castRevision;
	
	@Override
	protected void onCast(Hero hero) {
		if (hero == Dungeon.hero && hero.isAlive() && hero.belongings.contains(this)) {
			new CastChoice(hero, Dungeon.level, ++castRevision).openPicker();
		}
	}
	
	@Override
    public int value() {
        return value(quantity);
    }

    public static int value(int quantity) {
		//lower value, as it's very cheap to make (and also sold at shops)
		return (int)(20 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	@Override
	public int energyVal() {
		return (int)(4 * (quantity/(float)Recipe.OUT_QUANTITY));
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		private static final int OUT_QUANTITY = 8;

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			if (ingredients.size() != 2) return false;

			if (ingredients.get(0) instanceof Plant.Seed && ingredients.get(1) instanceof Runestone){
				return true;
			}

			if (ingredients.get(0) instanceof Runestone && ingredients.get(1) instanceof Plant.Seed){
				return true;
			}

			return false;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 2;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			ingredients.get(0).quantity(ingredients.get(0).quantity()-1);
			ingredients.get(1).quantity(ingredients.get(1).quantity()-1);
			return sampleOutput(null);
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			try {
				Item result = new Alchemize();
				int outQuantity = OUT_QUANTITY;
				result.quantity(outQuantity + Talent.miracleAlchemyBonus(hero, result));
				return result;
			} catch (Exception e) {
				ShatteredPixelDungeon.reportException( e );
				return null;
			}
		}
	}

	private final class CastChoice extends WndBag.ItemSelector {
		private final Hero owner;
		private final Level floor;
		private final int revision;
		private boolean modalPicker, closed;
		private Quote quote;

		private CastChoice(Hero owner, Level floor, int revision) {
			this.owner = owner;
			this.floor = floor;
			this.revision = revision;
		}

		private boolean current() {
			return !closed && revision == castRevision && Dungeon.hero == owner && Dungeon.level == floor
					&& owner.isAlive() && owner.buff(MagicImmune.class) == null && quantity() > 0
					&& owner.belongings.contains(Alchemize.this);
		}

		private void openPicker() {
			if (current()) modalPicker = GameScene.selectItem(this) != null;
			else closed = true;
		}

		@Override public String textPrompt() {
			return Messages.get(Alchemize.class, "prompt");
		}

		@Override public boolean itemSelectable(Item item) {
			return quote == null && current() && item != null && !(item instanceof Alchemize)
					&& item.quantity() > 0 && owner.belongings.contains(item)
					&& (Shopkeeper.canSell(item) || item.energyVal() > 0);
		}

		@Override public void onSelect(Item item) {
			if (quote != null) return;
			if (itemSelectable(item)) {
				quote = new Quote(this, item);
				GameScene.show(quote.openWindow());
			} else {
				closed = true;
			}
		}
	}

	private enum Conversion {
		SELL_ONE("sell.one", true), SELL_ALL("sell.all", true),
		ENERGIZE_ONE("energize.one", false), ENERGIZE_ALL("energize.all", false);

		final String id;
		final boolean sell;

		Conversion(String id, boolean sell) {
			this.id = id;
			this.sell = sell;
		}
	}

	private final class Quote {
		private final CastChoice cast;
		private final Item item;
		private final int crystalCount, count, value, energy;
		private final boolean sellable, equipped, wholeSale;
		private WndAlchemizeItem window;

		private Quote(CastChoice cast, Item item) {
			this.cast = cast;
			this.item = item;
			crystalCount = quantity();
			count = item.quantity();
			value = item.value();
			energy = item.energyVal();
			sellable = Shopkeeper.canSell(item);
			equipped = item.isEquipped(cast.owner);
			wholeSale = count == 1 || item instanceof MissileWeapon && item.isUpgradable();
		}

		private WndAlchemizeItem openWindow() {
			return window = new WndAlchemizeItem(this);
		}

		private boolean valid(Conversion conversion) {
			return cast.quote == this && cast.current() && quantity() == crystalCount
					&& item.quantity() == count && cast.owner.belongings.contains(item)
					&& item.isEquipped(cast.owner) == equipped && (!equipped || !item.cursed)
					&& (conversion.sell ? sellable && Shopkeeper.canSell(item) && item.value() == value
					: energy > 0 && item.energyVal() == energy);
		}

		private void dismiss() {
			if (cast.quote != this) return;
			cast.quote = null;
			if (cast.modalPicker) cast.openPicker();
			else cast.closed = true;
		}

		private void choose(Conversion conversion) {
			if (!valid(conversion)) return;
			if (!conversion.sell && count == 1) {
				WndEnergizeItem.confirmEnergize(item, () -> valid(conversion), () -> convert(conversion));
			} else {
				convert(conversion);
			}
		}

		private void convert(Conversion conversion) {
			if (!valid(conversion)) return;
			switch (conversion) {
				case SELL_ONE: WndTradeItem.sellOne(item); break;
				case SELL_ALL: WndTradeItem.sell(item); break;
				case ENERGIZE_ONE: WndEnergizeItem.energizeOne(item); break;
				case ENERGIZE_ALL: WndEnergizeItem.energizeAll(item); break;
			}
			if (cast.owner.belongings.contains(item) && item.quantity() == count) return;

			cast.quote = null;
			window.hide();
			detach(cast.owner.belongings.backpack);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			Catalog.countUse(Alchemize.class);
			if (Random.Float() < talentChance) {
				Talent.onScrollUsed(cast.owner, cast.owner.pos, talentFactor, Alchemize.class);
			}
			cast.openPicker();
		}
	}

	public static class WndAlchemizeItem extends WndInfoItem {
		private static final float GAP = 2;
		private static final int BTN_HEIGHT = 18;
		private final Quote quote;
		private final LinkedHashMap<Button, Conversion> options = new LinkedHashMap<>();

		private WndAlchemizeItem(Quote quote) {
			super(quote.item);
			this.quote = quote;
			float pos = height;
			if (quote.sellable) {
				if (quote.wholeSale) {
					if (quote.item instanceof MissileWeapon && ((MissileWeapon) quote.item).extraThrownLeft) {
						RenderedTextBlock warn = PixelScene.renderTextBlock(Messages.get(WndUpgrade.class, "thrown_dust"), 6);
						warn.hardlight(CharSprite.WARNING);
						warn.maxWidth(width);
						warn.setPos(0, pos + GAP);
						add(warn);
						pos = warn.bottom();
					}
					pos = addOption(Conversion.SELL_ALL, "sell", quote.value, pos + GAP);
				} else {
					pos = addOption(Conversion.SELL_ONE, "sell_1", quote.value / quote.count, pos + GAP);
					pos = addOption(Conversion.SELL_ALL, "sell_all", quote.value, pos + 1);
				}
			}

			if (quote.energy > 0) {
				if (quote.count == 1) {
					pos = addOption(Conversion.ENERGIZE_ALL, "energize", quote.energy, pos + GAP);
				} else {
					pos = addOption(Conversion.ENERGIZE_ONE, "energize_1", quote.energy / quote.count, pos + GAP);
					pos = addOption(Conversion.ENERGIZE_ALL, "energize_all", quote.energy, pos + 1);
				}
			}

			resize(width, (int) pos);
		}

		private float addOption(Conversion conversion, String key, int amount, float y) {
			RedButton button = new RedButton(Messages.get(this, key, amount)) {
				@Override protected void onClick() {
					if (quote.window == WndAlchemizeItem.this) quote.choose(conversion);
				}
			};
			button.setRect(0, y, width, BTN_HEIGHT);
			button.icon(new ItemSprite(conversion.sell ? ItemSpriteSheet.GOLD : ItemSpriteSheet.ENERGY));
			button.agentMinControlId("selection.alchemize." + conversion.id);
			button.enable(quote.valid(conversion));
			add(button);
			options.put(button, conversion);
			return button.bottom();
		}

		public Button[] agentMinCliOptionButtons() {
			return options.keySet().toArray(new Button[0]);
		}

		public boolean agentMinCliOptionCurrent(Button button) {
			Conversion conversion = options.get(button);
			return quote.window == this && conversion != null && quote.valid(conversion);
		}

		@Override protected Callable<? extends WndAlchemizeItem> sceneRestoreFactory() {
			return quote::openWindow;
		}

		@Override public void onBackPressed() {
			hide();
			if (quote.window == this) quote.dismiss();
		}
	}
}
