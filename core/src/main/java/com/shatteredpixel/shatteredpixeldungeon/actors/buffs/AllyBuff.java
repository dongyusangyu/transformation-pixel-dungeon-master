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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;

//generic class for buffs which convert an enemy into an ally
// There is a decent amount of logic that ties into this, which is why it has its own abstract class
public abstract class AllyBuff extends Buff {
	private Char.Alignment conversionAlignment = Char.Alignment.ALLY;
	@Override public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle); bundle.put("conversion_alignment", conversionAlignment.name());
	}
	@Override public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		conversionAlignment = bundle.contains("conversion_alignment")
				? Char.Alignment.valueOf(bundle.getString("conversion_alignment")) : Char.Alignment.ALLY;
	}

	public interface NoConversionRewards {
	}

	{
		revivePersists = true;
	}

	@Override
	public boolean attachTo(Char target) {
		if (target instanceof Mob
				&& target.alignment != Char.Alignment.ALLY
				&& MyriadEcho.resistsConversion((Mob) target)) {
			return false;
		}
		if (super.attachTo(target)){
			target.alignment = conversionAlignment;
			if (target instanceof Mob) {
				((Mob) target).onAllyConversion(this);
			}
            target.updateSpriteState();
			if (target.buff(PinCushion.class) != null){
				target.buff(PinCushion.class).detach();
			}
			return true;
		} else {
			return false;
		}
	}

	//for when applying an ally buff should also cause that enemy to give exp/loot as if they had died
	//consider that chars with the ally alignment do not drop items or award exp on death
	public static boolean affectAndLoot(Mob enemy, Hero hero, Class<?extends AllyBuff> buffCls){
		return affectAndLoot(enemy, hero, Char.Alignment.ALLY, buffCls);
	}

	public static boolean affectAndLoot(Mob enemy, Char caster, Class<?extends AllyBuff> buffCls){
		Hero beneficiary = caster instanceof Hero ? (Hero)caster
				: caster.alignment == Char.Alignment.ALLY ? Dungeon.hero : null;
		return affectAndLoot(enemy, beneficiary, caster.alignment, buffCls);
	}

	private static boolean affectAndLoot(Mob enemy, Hero hero, Char.Alignment alignment, Class<?extends AllyBuff> buffCls){
		// A target may die while its conversion pre-processing is running (for example,
		// Corpse turns positive healing into damage). Do not convert or reward it again.
		if (enemy == null || !enemy.isAlive()) return false;
		boolean wasEnemy = isConversionRewardEligible(enemy)
				&& (enemy.alignment == Char.Alignment.ENEMY || enemy instanceof Mimic);
		if (alignment == Char.Alignment.ALLY) Buff.affect(enemy, buffCls);
		else if (enemy.buff(buffCls) == null) {
			AllyBuff conversion = com.watabou.utils.Reflection.newInstance(buffCls);
			conversion.conversionAlignment = alignment;
			conversion.attachTo(enemy);
		}

		if (hero != null && enemy.buff(buffCls) != null && wasEnemy){
			enemy.resolveLootDrops();

			Statistics.enemiesSlain++;
			Badges.validateMonstersSlain();
			Statistics.invalidateNoKillingForBranch(Dungeon.branch);
			Bestiary.setSeen(enemy.getClass());
			Bestiary.countEncounter(enemy.getClass());

			AscensionChallenge.processEnemyKill(enemy);

			int exp = hero.lvl <= enemy.maxLvl ? enemy.EXP : 0;
			if (exp > 0) {
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
			}
			hero.earnExp(exp, enemy.getClass());

			if (hero.subClass.is(HeroSubClass.MONK)){
				Buff.affect(hero, MonkEnergy.class).gainEnergy(enemy);
			}
			if (hero.subClass.is(HeroSubClass.NINJA_MASTER)){
				Buff.affect(hero, Ninja_Energy.class).gainEnergy(enemy);
			}
		}
		return enemy.buff(buffCls) != null;
	}

	public static boolean isConversionRewardEligible(Mob mob) {
		return !(mob instanceof NoConversionRewards) && !MyriadEcho.isMarked(mob);
	}

}
