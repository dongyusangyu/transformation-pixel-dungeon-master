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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

public class Charm extends FlavourBuff {

	public int object = 0;
	public boolean ignoreHeroAllies = false;
	private int recoveryCasterId;
	private Char.Alignment recoveryAlignment;

	/** Optional actual-caster binding; legacy public-field callers retain their original semantics. */
	public void ignoreAlliesOf(Char caster) {
		object = caster.id();
		ignoreHeroAllies = true;
		recoveryCasterId = object;
		recoveryAlignment = caster.alignment;
	}

	public static final float DURATION = 10f;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private static final String OBJECT          = "object";
	private static final String IGNORE_ALLIES    = "ignore_allies";
	private static final String RECOVERY_CASTER = "recovery_caster";
	private static final String RECOVERY_ALIGNMENT = "recovery_alignment";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( OBJECT, object );
		bundle.put( IGNORE_ALLIES, ignoreHeroAllies );
		if (recoveryCasterId != 0 && recoveryAlignment != null) {
			bundle.put(RECOVERY_CASTER, recoveryCasterId);
			bundle.put(RECOVERY_ALIGNMENT, recoveryAlignment.name());
		}
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		object = bundle.getInt( OBJECT );
		ignoreHeroAllies = bundle.getBoolean( IGNORE_ALLIES );
		recoveryCasterId = bundle.getInt(RECOVERY_CASTER);
		recoveryAlignment = bundle.contains(RECOVERY_ALIGNMENT)
				? Char.Alignment.valueOf(bundle.getString(RECOVERY_ALIGNMENT)) : null;
	}

	@Override
	public int icon() {
		return BuffIndicator.HEART;
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	public boolean ignoreNextHit = false;

	public void recover(Object src) {
		if (ignoreHeroAllies && src instanceof Char){
			Char attacker = (Char)src;
			if (recoveryCasterId != 0 && object == recoveryCasterId && recoveryAlignment != null) {
				if (attacker.id() != recoveryCasterId && attacker.alignment == recoveryAlignment) return;
			} else if (src != Dungeon.hero && attacker.alignment == Char.Alignment.ALLY){
				return;
			}
		}

		if (ignoreNextHit){
			ignoreNextHit = false;
			return;
		}
		spend(-5f);
		if (cooldown() <= 0){
			detach();
		}
	}
}
