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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeGirlArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnchantmentChoice;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;

import java.util.concurrent.Callable;

public class ScrollOfEnchantment extends ExoticScroll {
	
	{
		icon = ItemSpriteSheet.Icons.SCROLL_ENCHANT;

		unique = true;

		talentFactor = 2f;
	}

	@Override
	public void doRead() {
		Hero user = curUser;
		boolean identifiedByUse = !isKnown();
		ScrollOfEnchantment paid = null;
		if (identifiedByUse) {
			identify();
			paid = (ScrollOfEnchantment) detach(user.belongings.backpack);
			if (paid == null) return;
		}
		GameScene.selectItem(new EnchantmentRead(user, this, paid));
	}

	public static boolean enchantable(Item item) {
		return (item instanceof Weapon || item instanceof Armor)
				&& (item.isUpgradable() || item instanceof SpiritBow
				|| item instanceof Tatteki || item instanceof SlimeArmor || item instanceof SlimeGirlArmor)
				|| item instanceof RingOfKing || item instanceof RitualDagger;
	}

	private static final class EnchantmentRead extends WndBag.ItemSelector {
		private final Hero user;
		private final Level level = Dungeon.level;
		private final ScrollOfEnchantment source;
		private final ScrollOfEnchantment paid;
		private final boolean requiresSource;

		EnchantmentRead(Hero user, ScrollOfEnchantment source, ScrollOfEnchantment paid) {
			this.user = user;
			this.source = source;
			this.paid = paid;
			requiresSource = paid == null && user.belongings.contains(source);
		}

		boolean current() {
			return Dungeon.hero == user && Dungeon.level == level && user.isAlive();
		}

		@Override
		public String textPrompt() {
			return Messages.get(ScrollOfEnchantment.class, "inv_title");
		}

		@Override
		public Class<? extends Bag> preferredBag() {
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return current() && (!requiresSource || user.belongings.contains(source)) && enchantable(item);
		}

		@Override
		public void onSelect(Item item) {
			if (!current()) return;
			if (item == null) {
				if (paid != null) GameScene.show(new ConfirmReadCancellation(this));
				return;
			}
			if (!itemSelectable(item) || !user.belongings.contains(item)) return;
			ScrollOfEnchantment scroll = paid != null ? paid
					: (ScrollOfEnchantment) source.detach(user.belongings.backpack);
			if (scroll == null) return;

			if (item instanceof RingOfKing) {
				((RingOfKing) item).enchant(user, scroll);
			} else if (item instanceof Weapon) {
				Weapon weapon = (Weapon) item;
				Class<? extends Weapon.Enchantment> existing = weapon.enchantment == null ? null : weapon.enchantment.getClass();
				Weapon.Enchantment common = Weapon.Enchantment.randomCommon(existing);
				Weapon.Enchantment uncommon = Weapon.Enchantment.randomUncommon(existing);
				Weapon.Enchantment extra = Weapon.Enchantment.random(existing, common.getClass(), uncommon.getClass());
				GameScene.show(WndEnchantmentChoice.weapon(user, weapon, scroll,
						new Weapon.Enchantment[]{common, uncommon, extra}, weapon::enchant));
			} else if (item instanceof Armor) {
				Armor armor = (Armor) item;
				Class<? extends Armor.Glyph> existing = armor.glyph == null ? null : armor.glyph.getClass();
				Armor.Glyph common = Armor.Glyph.randomCommon(existing);
				Armor.Glyph uncommon = Armor.Glyph.randomUncommon(existing);
				Armor.Glyph extra = Armor.Glyph.random(existing, common.getClass(), uncommon.getClass());
				GameScene.show(WndEnchantmentChoice.glyph(user, armor, scroll,
						new Armor.Glyph[]{common, uncommon, extra}, armor::inscribe));
			}
			if (user.pointsNegative(Talent.CURSEDMAN) == 2) {
				if (item instanceof Weapon) {
					((Weapon) item).enchant(Weapon.Enchantment.randomCurse());
				} else if (item instanceof Armor) {
					((Armor) item).inscribe(Armor.Glyph.randomCurse());
				}
				item.cursed = true;
			}
		}
	}

	private static final class ConfirmReadCancellation extends WndOptions {
		private final EnchantmentRead read;

		ConfirmReadCancellation(EnchantmentRead read) {
			super(new ItemSprite(read.paid), Messages.titleCase(read.paid.name()),
					Messages.get(InventoryScroll.class, "warning"),
					Messages.get(InventoryScroll.class, "yes"),
					Messages.get(InventoryScroll.class, "no"));
			this.read = read;
			shareSceneRestoreIdentity(read);
		}

		@Override
		protected boolean optionCurrent(int index) {
			return read.current();
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0) read.user.spendAndNext(TIME_TO_READ);
			else GameScene.selectItem(read);
		}

		@Override
		public void onBackPressed() {}

		@Override
		public Callable<? extends Window> sceneRestoreFactory() {
			EnchantmentRead pending = read;
			return () -> pending.current() ? new ConfirmReadCancellation(pending) : null;
		}
	}
}
