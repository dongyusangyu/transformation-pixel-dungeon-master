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

package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

public abstract class Trinket extends Item {

	{
		levelKnown = true;

		unique = true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	protected abstract int upgradeEnergyCost();

	protected static int trinketLevel(Class<? extends Trinket> trinketType ){
		if (Dungeon.hero == null || Dungeon.hero.belongings == null){
			return -1;
		}

		Trinket trinket = Dungeon.hero.belongings.getItem(trinketType);

		if (trinket != null){
			return trinket.buffedLvl();
		} else {
			return -1;
		}
	}

	@Override
	public String info() {
		String info = super.info();
		info += "\n\n" + statsDesc();
		return info;
	}

	public abstract String statsDesc();

	/** Owned six-floor sequence shared by atmosphere-changing trinkets. */
	public static final class LevelFeelings {
		private final ArrayList<Boolean> cards = new ArrayList<>();
		private int shuffles;

		public boolean next(long seed, int positiveCount) {
			if (cards.isEmpty()) {
				for (int i = 0; i < 6; i++) cards.add(i < positiveCount);
				java.util.Random generator = Random.seeded(seed + 1);
				for (int i = 0; i <= shuffles; i++) Collections.shuffle(cards, generator);
				shuffles++;
			}
			return cards.remove(0);
		}

		public boolean nextLegacy(long seed, int positiveCount) {
			if (cards.isEmpty()) {
				for (int i = 0; i < 6; i++) cards.add(i < positiveCount);
				Random.pushGenerator(seed + 1);
				for (int i = 0; i <= shuffles; i++) Random.shuffle(cards);
				Random.popGenerator();
				shuffles++;
			}
			return cards.remove(0);
		}

		public LevelFeelings copy() {
			LevelFeelings result = new LevelFeelings();
			result.copyFrom(this);
			return result;
		}

		public void copyFrom(LevelFeelings source) {
			if (source == this) return;
			cards.clear();
			cards.addAll(source.cards);
			shuffles = source.shuffles;
		}

		public void storeInBundle(Bundle bundle) {
			if (!cards.isEmpty()) {
				boolean[] feels = new boolean[cards.size()];
				for (int i = 0; i < feels.length; i++) feels[i] = cards.get(i);
				bundle.put("feels", feels);
			}
			bundle.put("shuffles", shuffles);
		}

		public void restoreFromBundle(Bundle bundle) {
			cards.clear();
			if (bundle.contains("feels")) {
				for (boolean value : bundle.getBooleanArray("feels")) cards.add(value);
			}
			shuffles = bundle.getInt("shuffles");
		}
	}

	public int energyVal() {
		return 5;
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		levelKnown = cursedKnown = true; //for pre-2.5 saves
	}

	public static class PlaceHolder extends Trinket {

		{
			image = ItemSpriteSheet.TRINKET_HOLDER;
		}

		@Override
		protected int upgradeEnergyCost() {
			return 0;
		}

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof Trinket;
		}

		@Override
		public String info() {
				return "";
			}

		@Override
		public String statsDesc() {
			return "";
		}

	}

	public static class UpgradeTrinket extends Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			return ingredients.size() == 1 && ingredients.get(0) instanceof Trinket && ingredients.get(0).level() < 3;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return ((Trinket)ingredients.get(0)).upgradeEnergyCost();
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			Item result = ingredients.get(0).duplicate();
			ingredients.get(0).quantity(0);
			result.upgrade();

			Catalog.countUse(result.getClass());

			return result;
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			return ingredients.get(0).duplicate().upgrade();
		}
	}
}
