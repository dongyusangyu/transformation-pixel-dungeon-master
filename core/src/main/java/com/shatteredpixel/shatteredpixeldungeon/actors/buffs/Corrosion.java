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

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorrosion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Corrosion extends Buff implements Hero.Doom, Buff.TotalDamage, Char.DeathAttribution {

	private float damage = 1;
	protected float left;

	//used in specific cases where the source of the corrosion is important for death logic
	private Class source;
	private int casterId;
	private boolean nonHeroSource;
	private int provenCasterId;

	private static final String DAMAGE	= "damage";
	private static final String LEFT	= "left";
	private static final String SOURCE	= "source";

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( DAMAGE, damage );
		bundle.put( LEFT, left );
		bundle.put( SOURCE, source);
		bundle.put("caster_id", casterId); bundle.put("non_hero_source", nonHeroSource);
		bundle.put("proven_caster_id", provenCasterId);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		damage = bundle.getFloat( DAMAGE );
		left = bundle.getFloat( LEFT );
		source = bundle.getClass( SOURCE );
		casterId = bundle.getInt("caster_id"); nonHeroSource = bundle.getBoolean("non_hero_source");
		provenCasterId = bundle.getInt("proven_caster_id");
	}

	public void set(float duration, int damage){
		set(duration, damage, null);
	}

	public void set(float duration, int damage, Class source) {
		set(duration, damage, source, 0, false);
	}

	public void set(float duration, int damage, Class source, int casterId, boolean nonHeroSource) {
		set(duration, damage, source, casterId, nonHeroSource, 0);
	}

	public void set(float duration, int damage, Class source, int casterId, boolean nonHeroSource,
	                int provenCasterId) {
		duration = BronzeWatch.adjustDuration(target, duration);
		if (left <= 0) this.provenCasterId = provenCasterId;
		else if (this.provenCasterId != provenCasterId) this.provenCasterId = 0;
		this.left = Math.max(duration, left);
		if (this.damage < damage) this.damage = damage;
		this.source = source;
		this.casterId = casterId; this.nonHeroSource = nonHeroSource;
	}

	/** Restores a saved state without applying BronzeWatch or changing Actor id. */
	void setUnadjusted(float duration, float damage) {
		left = Math.max(duration, left);
		this.damage = Math.max(this.damage, damage);
		source = null;
		casterId = 0; nonHeroSource = false;
		provenCasterId = 0;
	}

	@Override
	public void shortenDuration(int turns) {
		left = shortenedDuration(left, turns);
	}

	public void extend( float duration ) {
		left += BronzeWatch.adjustDuration(target, duration);
		if (duration > 0) provenCasterId = 0;
	}

	@Override
	public Char responsibleChar(Char victim) {
		Actor caster = provenCasterId <= 0 ? null : Actor.findById(provenCasterId);
		return caster instanceof Char ? (Char) caster : null;
	}
	
	@Override
	public int icon() {
		return BuffIndicator.POISON;
	}
	
	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 0.5f, 0f);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString((int)damage);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns(left), (int)damage);
	}

	@Override
	public boolean act() {
		if (target.isAlive()) {
			target.damageFromDebuff((int)damage, this, DamageTag.PHYSICAL, DamageTag.CORROSION);
			if (damage < (Dungeon.scalingDepth()/2)+2) {
				damage++;
			} else {
				damage += 0.5f;
			}
			
			spend( TICK );
			if ((left -= TICK) <= 0) {
				detach();
			}
		} else {
			detach();
		}

		return true;
	}

	@Override
	public Buff.DamageEvent[] totalDamage() {
		if (nextTurnDamage().length == 0) return new Buff.DamageEvent[0];
		java.util.ArrayList<Buff.DamageEvent> events = new java.util.ArrayList<>();
		float current = damage;
		for (float duration = left; duration > 0; duration -= TICK) {
			events.add(new Buff.DamageEvent((int)current, this, DamageTag.PHYSICAL, DamageTag.CORROSION));
			current += current < Dungeon.scalingDepth()/2 + 2 ? 1f : 0.5f;
		}
		return events.toArray(new Buff.DamageEvent[0]);
	}

	@Override
	public Buff.DamageEvent[] nextTurnDamage() {
		if (target == null || !target.isAlive() || left <= 0 || damage <= 0) {
			return new Buff.DamageEvent[0];
		}
		return new Buff.DamageEvent[]{new Buff.DamageEvent(
				(int)damage, this, DamageTag.PHYSICAL, DamageTag.CORROSION)};
	}
	
	@Override
	public void onDeath() {
		if (!nonHeroSource && source == WandOfCorrosion.class){
			Badges.validateDeathFromFriendlyMagic();
		}

		if (Dungeon.fail( this )) {
			GLog.n(Messages.get(this, "ondeath"));
		}
	}

}
