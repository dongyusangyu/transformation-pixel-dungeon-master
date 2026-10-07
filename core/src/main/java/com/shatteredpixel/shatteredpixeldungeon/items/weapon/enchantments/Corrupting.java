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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Corrupting extends Weapon.Enchantment {
	
	private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x440066 );
	
	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max( 0, weapon.buffedLvl() );

		// lvl 0 - 25%
		// lvl 1 ~ 29%
		// lvl 2 ~ 32%
		float procChance = baseProcChance(level) * procChanceMultiplier(attacker);
		if (procChance(procChance)
				&& attacker.alignment == Char.Alignment.ALLY
				&& !defender.isImmune(Corruption.class)
				&& defender.buff(Corruption.class) == null
				&& defender instanceof Mob
				&& defender.isAlive()){
			CorruptingTracker tracker = Buff.affect(defender, CorruptingTracker.class);
			tracker.hero = (attacker instanceof Hero) ? (Hero) attacker : Dungeon.hero;
			tracker.powerMulti = Math.max(1f, procChance);
		}

		return damage;
	}

	public static float baseProcChance(int level) {
		level = Math.max(0, level);
		return (level + 5f) / (level + 20f);
	}

	public static class CorruptingTracker extends Buff {

		{
			actPriority = com.shatteredpixel.shatteredpixeldungeon.actors.Actor.VFX_PRIO;
		}

		private Hero hero;
		private float powerMulti = 1f;

		public boolean resolveLethalHit() {
			if (!target.isAlive() || !(target instanceof Mob)) {
				detach();
				return false;
			}
			Mob enemy = (Mob) target;
			Hero owner = hero != null ? hero : Dungeon.hero;
			if (!AllyBuff.affectAndLoot(enemy, owner, Corruption.class)) {
				detach();
				return false;
			}
			Corruption.corruptionHeal(enemy);
			if (powerMulti > 1.1f) {
				Buff.affect(enemy, Adrenaline.class, Math.round(5 * (powerMulti - 1f)));
			}
			detach();
			return true;
		}

		@Override
		public boolean act() {
			detach();
			return true;
		}
	}
	
	@Override
	public ItemSprite.Glowing glowing() {
		return BLACK;
	}
}
