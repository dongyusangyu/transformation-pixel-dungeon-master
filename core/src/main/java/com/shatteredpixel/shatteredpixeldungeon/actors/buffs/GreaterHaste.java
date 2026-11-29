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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//currently only applies to the hero
public class GreaterHaste extends Buff {

	{
		type = buffType.POSITIVE;
	}

	private int left;
	private int displayDuration = 1;

	@Override
	public boolean act() {

		spendMove();

		spend(TICK);
		return true;
	}

	@Override
	public void shortenDuration(int turns) {
		left = (int) shortenedDuration(left, turns);
	}

	public void spendMove(){
		left--;
		if (left <= 0){
			detach();
		}
	}

	public void set(int time){
		left = BronzeWatch.adjustDuration(target, time);
		displayDuration = Math.max(1, left);
	}

	public void extend( float duration ) {
		left += Math.round(BronzeWatch.adjustDuration(target, duration));
		displayDuration = Math.max(displayDuration, left);
	}

	@Override
	public int icon() {
		return BuffIndicator.HASTE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 0.3f, 0f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (displayDuration - left) / (float) displayDuration);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(left);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", left);
	}

	private static final String LEFT	= "left";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( LEFT, left );
		bundle.put("display_duration", displayDuration);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);
		left = bundle.getInt( LEFT );
		displayDuration = Math.max(1, bundle.contains("display_duration")
				? bundle.getInt("display_duration") : left);
	}

}
