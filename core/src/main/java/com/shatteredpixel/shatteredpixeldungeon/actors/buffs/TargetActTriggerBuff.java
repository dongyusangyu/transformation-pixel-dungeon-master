/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

import com.watabou.utils.Bundle;

/** A timed effect that must also cover the wearer's next scheduled turn boundary.
 * Existing duration bonuses and longer outstanding timers remain a lower bound. */
public abstract class TargetActTriggerBuff extends FlavourBuff {
	private boolean waiting;
	private boolean timerElapsed;
	private float extraTime;

	{ actPriority = HERO_PRIO + 1; }

	public final void untilNextAction(float extra) {
		waiting = true;
		extraTime = Math.max(extraTime, extra);
	}

	@Override public boolean act() {
		if (!waiting) return super.act();
		// The owner's turn may have been postponed after the original timer was set.
		timerElapsed = true;
		diactivate();
		return true;
	}

	public final void onTargetAct() {
		if (!waiting) return;
		waiting = false;
		// Rebasing timers on a level change can round the inactive time to an integer.
		if (timerElapsed) timeToNow();
		timerElapsed = false;
		if (extraTime > 0) postpone(extraTime);
		extraTime = 0;
		if (cooldown() <= 0) detach();
		onActionStarted();
	}

	protected void onActionStarted() {}

	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("waiting_for_action", waiting);
		bundle.put("timer_elapsed", timerElapsed);
		bundle.put("action_extra_time", extraTime);
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		// Old timed effects finish at their existing deadline.
		waiting = bundle.getBoolean("waiting_for_action");
		timerElapsed = bundle.getBoolean("timer_elapsed");
		extraTime = bundle.getFloat("action_extra_time");
	}
}
