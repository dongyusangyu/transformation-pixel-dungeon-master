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

package com.shatteredpixel.shatteredpixeldungeon.items.rings;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class RingOfSharpshooting extends Ring {

	private static final double DURABILITY_MULTIPLIER = 1.25;

	{
		icon = ItemSpriteSheet.Icons.RING_SHARPSHOOT;
		buffClass = Aim.class;
	}

	public String statsInfo() {
		if (isIdentified()){
			String info = Messages.get(this, "stats",
					soloBuffedBonus(), durabilityBonusText(soloBonus()));
			if (isEquipped(Dungeon.hero)){
				int damageBonus = levelDamageBonus(Dungeon.hero);
				int durabilityBonus = getBonus(Dungeon.hero, Aim.class);
				if (soloBuffedBonus() != damageBonus || soloBonus() != durabilityBonus){
					info += "\n\n" + Messages.get(this, "combined_stats",
							damageBonus, durabilityBonusText(durabilityBonus));
				}
			}
			return info;
		} else {
			return Messages.get(this, "typical_stats", 1, durabilityBonusText(1));
		}
	}

	private static String durabilityBonusText(int bonus) {
		return Messages.decimalFormat("#.##", 100 * (Math.pow(DURABILITY_MULTIPLIER, bonus) - 1));
	}

	@Override
	public String upgradeStat1(int level) {
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return Integer.toString(level+1);
	}

	@Override
	public String upgradeStat2(int level) {
		if (cursed && cursedKnown) level = Math.min(-1, level-3);
		return durabilityBonusText(level+1) + "%";
	}
	
	@Override
	protected RingBuff buff( ) {
		return new Aim();
	}
	
	public static int levelDamageBonus( Char target ){
		return getBuffedBonus(target, RingOfSharpshooting.Aim.class);
	}
	
	public static float durabilityMultiplier( Char target ){
		return (float)Math.pow(DURABILITY_MULTIPLIER, getBonus(target, Aim.class));
	}

	public class Aim extends RingBuff {
	}
}
