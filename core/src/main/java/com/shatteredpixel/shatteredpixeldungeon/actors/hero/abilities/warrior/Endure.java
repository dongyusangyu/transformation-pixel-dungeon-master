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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.warrior;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class Endure extends ArmorAbility {

	{
		baseChargeUse = 50f;
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {

		if (hero.buff(EndureTracker.class) != null){
			hero.buff(EndureTracker.class).detach();
		}
		Buff.affect(hero, EndureTracker.class);

		Combo combo = hero.buff(Combo.class);
		if (combo != null){
			combo.addTime(3f);
		}
		hero.sprite.operate(hero.pos);

		armor.charge -= chargeUse(hero);
		Talent.onArmorAbility(hero, chargeUse(hero));
		armor.updateQuickslot();
		Invisibility.dispel();
		hero.spendAndNext(3f);
	}

	public static class EndureTracker extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		public boolean enduring = true;

		public int damageBonus = 0;
		public int hitsLeft = 0;
		private double recordedDamage = 0;
		private int remainingBonus = 0;

		@Override
		public boolean act() {
			// Only the hero resuming their turn ends enduring, not a shortened buff timer.
			if (enduring) {
				spend(TICK);
				return true;
			}
			return super.act();
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon) {
			if (enduring) icon.hardlight(0.3f, 0.7f, 1f);
			else icon.hardlight(1, 0, 0);
		}

		@Override
		public float iconFadePercent() {
			return enduring ? 0 : Math.max(0, (10f - visualcooldown()) / 10f);
		}

		@Override
		public String iconTextDisplay() {
			return enduring ? "" : super.iconTextDisplay();
		}

		@Override
		public String desc() {
		return Messages.get(this, "desc", damageBonus, hitsLeft);
		}

		public float adjustDamageTaken(float damage){
			if (enduring) {
				recordedDamage += Math.max(0, damage) / 2.0;
				damageBonus = (int) Math.min(Integer.MAX_VALUE, Math.round(recordedDamage));

				float damageMulti = 0.5f;
				if (Dungeon.hero.hasTalent(Talent.SHRUG_IT_OFF)){
					//total damage reduction is 60%/68%/74%/80%, based on points in talent
					damageMulti *= Math.pow(0.8f, Dungeon.hero.pointsInTalent(Talent.SHRUG_IT_OFF));
				}

				return damage*damageMulti;
			}
			return damage;
		}

		public void endEnduring(){
			if (!enduring){
				return;
			}

			enduring = false;
			double bonus = recordedDamage * (1 + 0.15 * Dungeon.hero.pointsInTalent(Talent.SUSTAINED_RETRIBUTION));

			int nearby = 0;
			for (Char ch : Actor.chars()){
				if (ch.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(target.pos, ch.pos) <= 2){
					nearby ++;
				}
			}
			bonus *= 1 + nearby * 0.05 * Dungeon.hero.pointsInTalent(Talent.EVEN_THE_ODDS);

			hitsLeft = 1+Dungeon.hero.pointsInTalent(Talent.SUSTAINED_RETRIBUTION);
			remainingBonus = (int) Math.min(Integer.MAX_VALUE, Math.round(bonus));
			updateDamageBonus();

			if (remainingBonus > 0) {
				// Start a fresh retaliation window, retaining the watch's normal duration penalty.
				timeToNow();
				spend(Math.max(0, BronzeWatch.adjustDuration(target, 10f) * target.resist(EndureTracker.class) - 1));
				BuffIndicator.refreshHero();
				if (target.sprite != null) {
					target.sprite.centerEmitter().start( Speck.factory( Speck.SCREAM ), 0.3f, 3 );
					Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
					SpellSprite.show(target, SpellSprite.BERSERK);
				}
			} else {
				detach();
			}
		}

		public float damageFactor(float damage){
			if (enduring || hitsLeft <= 0){
				return damage;
			} else {
				int bonusDamage = damageBonus;
				remainingBonus -= bonusDamage;
				hitsLeft--;
				updateDamageBonus();

				if (hitsLeft <= 0){
					detach();
				}
				return damage + bonusDamage;
			}
		}

		private void updateDamageBonus() {
			// Distribute the remaining total without discarding remainders on small hits.
			damageBonus = hitsLeft <= 0 ? 0 : remainingBonus / hitsLeft + (remainingBonus % hitsLeft > 0 ? 1 : 0);
		}

		public static String ENDURING       = "enduring";
		public static String DAMAGE_BONUS   = "damage_bonus";
		public static String HITS_LEFT      = "hits_left";
		private static final String RECORDED_DAMAGE = "recorded_damage";
		private static final String REMAINING_BONUS = "remaining_bonus";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(ENDURING, enduring);
			bundle.put(DAMAGE_BONUS, damageBonus);
			bundle.put(HITS_LEFT, hitsLeft);
			bundle.put(RECORDED_DAMAGE, recordedDamage);
			bundle.put(REMAINING_BONUS, remainingBonus);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			enduring = bundle.getBoolean(ENDURING);
			damageBonus = bundle.getInt(DAMAGE_BONUS);
			hitsLeft = bundle.getInt(HITS_LEFT);
			recordedDamage = bundle.contains(RECORDED_DAMAGE) ? bundle.getDouble(RECORDED_DAMAGE) : damageBonus;
			// Older retaliation saves stored a per-hit bonus instead of a remaining total.
			remainingBonus = bundle.contains(REMAINING_BONUS) ? bundle.getInt(REMAINING_BONUS)
					: (int) Math.min(Integer.MAX_VALUE, (long) damageBonus * hitsLeft);
			if (!enduring) updateDamageBonus();
		}
	};

	@Override
	public int icon() {
		return HeroIcon.ENDURE;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.SUSTAINED_RETRIBUTION, Talent.SHRUG_IT_OFF, Talent.EVEN_THE_ODDS, Talent.HEROIC_ENERGY};
	}
}
