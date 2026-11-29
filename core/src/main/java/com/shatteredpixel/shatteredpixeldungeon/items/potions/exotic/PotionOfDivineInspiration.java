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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.concurrent.Callable;

public class PotionOfDivineInspiration extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_DIVINE;

		talentFactor = 2f;
	}

	@Override
	protected void drink(Hero hero) {
		if (Dungeon.hero != hero || !hero.isAlive() || !hero.belongings.contains(this)) return;
		if (!hasAvailableTier(hero)) {
			GLog.w(Messages.get(this, "no_more_points"));
			return;
		}

		Item paid = null;
		if (!isKnown()) {
			identify();
			paid = detach(hero.belongings.backpack);
			if (paid == null) return;
		}
		GameScene.show(new InspirationChoice(hero, Dungeon.level, paid).window());
	}

	private static boolean hasAvailableTier(Hero hero) {
		DivineInspirationTracker tracker = hero.buff(DivineInspirationTracker.class);
		if (tracker == null) return true;
		for (int tier = 1; tier <= 4; tier++) {
			if (!tracker.isBoosted(tier)) return true;
		}
		return false;
	}

	private final class InspirationChoice {
		private final Hero hero;
		private final Level floor;
		private final Item paid;
		private boolean finished;

		private InspirationChoice(Hero hero, Level floor, Item paid) {
			this.hero = hero;
			this.floor = floor;
			this.paid = paid;
		}

		private boolean sameFloor() {
			return Dungeon.hero == hero && Dungeon.level == floor && hero.isAlive();
		}

		private boolean canBoost(int tier) {
			if (finished || !sameFloor() || paid == null && !hero.belongings.contains(PotionOfDivineInspiration.this)) {
				return false;
			}
			DivineInspirationTracker tracker = hero.buff(DivineInspirationTracker.class);
			return tracker == null || !tracker.isBoosted(tier);
		}

		private boolean canDismiss() {
			return paid == null || !sameFloor() || !hasAvailableTier(hero);
		}

		private WndOptions window() {
			return new WndOptions(
					new ItemSprite(PotionOfDivineInspiration.this),
					Messages.titleCase(trueName()),
					Messages.get(PotionOfDivineInspiration.class, "select_tier"),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 1)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 2)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 3)),
					Messages.titleCase(Messages.get(TalentsPane.class, "tier", 4))) {
				@Override protected boolean enabled(int index) { return canBoost(index + 1); }
				@Override protected boolean optionCurrent(int index) { return enabled(index); }
				@Override public boolean agentMinCliCanCancel() { return canDismiss(); }

				@Override protected void onSelect(int index) { boost(index + 1); }

				@Override public void onBackPressed() {
					if (!canDismiss()) return;
					if (paid != null && !finished && sameFloor() && !paid.collect(hero.belongings.backpack)) {
						floor.drop(paid, hero.pos).sprite.drop();
					}
					finished = true;
					super.onBackPressed();
				}

				@Override protected Callable<? extends WndOptions> sceneRestoreFactory() {
					return InspirationChoice.this::window;
				}
			};
		}

		private void boost(int tier) {
			if (!canBoost(tier) || paid == null && detach(hero.belongings.backpack) == null) return;
			finished = true;
			Buff.affect(hero, DivineInspirationTracker.class).setBoosted(tier);

			hero.busy();
			hero.sprite.operate(hero.pos);
			hero.spendAndNext(1f);

			int preciousExperience = hero.pointsInTalent(Talent.PRECIOUS_EXPERIENCE);
			if (preciousExperience > 0) hero.earnExp((int)(hero.maxExp() * 0.5), PotionOfDivineInspiration.class);
			if (preciousExperience == 2) Buff.affect(hero, Bless.class, 50);

			for (int i = 1; i <= hero.talents.size(); i++) {
				if (hero.talentPointsAvailable(i) > 0) {
					StatusPane.talentBlink = 10f;
					WndHero.lastIdx = 1;
					break;
				}
			}

			GameScene.showlevelUpStars();
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.3f, 0.7f, 1.2f);
			Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.6f, 0.7f, 1.2f);
			new Flare(6, 32).color(0xFFFF00, true).show(hero.sprite, 2f);
			GLog.p(Messages.get(PotionOfDivineInspiration.class, "bonus"));

			if (!anonymous) {
				Catalog.countUse(PotionOfDivineInspiration.class);
				if (Random.Float() < talentChance) Talent.onPotionUsed(hero, hero.pos, talentFactor);
			}
		}
	}

	public static class DivineInspirationTracker extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		private boolean[] boostedTiers = new boolean[5];

		private static final String BOOSTED_TIERS = "boosted_tiers";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(BOOSTED_TIERS, boostedTiers);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			boostedTiers = bundle.getBooleanArray(BOOSTED_TIERS);
		}

		public void setBoosted( int tier ){
			boostedTiers[tier] = true;
		}

		public boolean isBoosted( int tier ){
			return boostedTiers[tier];
		}

	}
	
}
