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

package com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SprayGun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RitualDagger;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.concurrent.Callable;

public class PotionOfMastery extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_MASTERY;

		unique = true;

		talentFactor = 2f;
	}

	@Override
	protected void drink(Hero hero) {
		if (Dungeon.hero != hero || !hero.isAlive() || !hero.belongings.contains(this)) return;
		boolean paid = !isKnown();
		if (paid) {
			identify();
			if (detach(hero.belongings.backpack) == null) return;
		}
		GameScene.selectItem(new MasteryChoice(hero, Dungeon.level, paid));
	}

	private final class MasteryChoice extends WndBag.ItemSelector {
		private final Hero hero;
		private final Level floor;
		private final boolean paid;
		private boolean finished;

		private MasteryChoice(Hero hero, Level floor, boolean paid) {
			this.hero = hero;
			this.floor = floor;
			this.paid = paid;
		}

		private boolean current() {
			return !finished && Dungeon.hero == hero && Dungeon.level == floor && hero.isAlive()
					&& (paid || hero.belongings.contains(PotionOfMastery.this));
		}

		@Override
		public String textPrompt() {
			return Messages.get(PotionOfMastery.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return current() && (item instanceof Weapon && !((Weapon) item).masteryPotionBonus
					&& !(item instanceof SpiritBow) && !(item instanceof SprayGun)
					&& !(item instanceof RitualDagger) && !(item instanceof Tatteki)
					|| item instanceof Armor && !((Armor) item).masteryPotionBonus);
		}

		@Override
		public void onSelect(Item item) {
			if (item == null) {
				if (paid && current()) GameScene.show(warning());
				else finished = true;
				return;
			}
			if (!itemSelectable(item) || !hero.belongings.contains(item)) return;
			if (!paid && detach(hero.belongings.backpack) == null) return;
			finished = true;

			if (item instanceof Weapon) {
				((Weapon) item).masteryPotionBonus = true;
				GLog.p(Messages.get(PotionOfMastery.class, "weapon_easier"));
			} else {
				((Armor) item).masteryPotionBonus = true;
				GLog.p(Messages.get(PotionOfMastery.class, "armor_easier"));
			}
			updateQuickslot();
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.sprite.operate(hero.pos);
			if (!anonymous) {
				Catalog.countUse(PotionOfMastery.class);
				if (Random.Float() < talentChance) Talent.onPotionUsed(hero, hero.pos, talentFactor);
			}
		}

		private WndOptions warning() {
			return new WndOptions(new ItemSprite(PotionOfMastery.this), Messages.titleCase(name()),
					Messages.get(ExoticPotion.class, "warning"),
					Messages.get(ExoticPotion.class, "yes"), Messages.get(ExoticPotion.class, "no")) {
				@Override protected boolean optionCurrent(int index) { return current(); }
				@Override public void onBackPressed() {}

				@Override protected void onSelect(int index) {
					if (!current()) return;
					if (index == 0) {
						finished = true;
						hero.spendAndNext(1f);
					} else {
						GameScene.selectItem(MasteryChoice.this);
					}
				}

				@Override protected Callable<? extends WndOptions> sceneRestoreFactory() {
					return MasteryChoice.this::warning;
				}
			};
		}
	}
}
