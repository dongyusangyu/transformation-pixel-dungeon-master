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

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//buff whose only internal logic is to wait and detach after a time.
public class FlavourBuff extends Buff {

	@Override
	public boolean act() {
		detach();
		return true;
	}

	@Override
	public void shortenDuration(int turns) {
		// With BUFF_PRIO, zero cooldown still leaves the effect for the hero's current turn.
		float remaining = cooldown();
		if (remaining > 0f && remaining < Float.MAX_VALUE) {
			spendConstant(-Math.min(remaining, turns));
		}
	}

    public float getturns(){
        return cooldown()+1f;
    }

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns());
	}

	//flavour buffs can all just rely on cooldown()
	protected String dispTurns() {
		return dispTurns(visualcooldown());
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int)visualcooldown());
	}
}
