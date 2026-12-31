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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.lang.reflect.Field;
import java.util.HashSet;

public class Buff extends Actor {
	
	public Char target;
    public static float DURATION;
    public float left;


	//whether this buff was already extended by the mnemonic prayer spell
	public boolean mnemonicExtended = false;

	{
		actPriority = BUFF_PRIO; //low priority, towards the end of a turn
	}

	//determines how the buff is announced when it is shown.
	public enum buffType {POSITIVE, NEGATIVE, NEUTRAL}
	public buffType type = buffType.NEUTRAL;
	
	//whether or not the buff announces its name
	public boolean announced = false;

	//whether a buff should persist through revive effects or similar (e.g. transmogrify)
	public boolean revivePersists = false;
	
	protected HashSet<Class> resistances = new HashSet<>();
	
	public HashSet<Class> resistances() {
		return new HashSet<>(resistances);
	}
	
	protected HashSet<Class> immunities = new HashSet<>();
	
	public HashSet<Class> immunities() {
		return new HashSet<>(immunities);
	}
	
	public boolean attachTo( Char target ) {

		if (target.isImmune( getClass() )) {
			return false;
		}
		
		this.target = target;

		if (target.add( this )){
			if (target.sprite != null) fx( true );
			return true;
		} else {
			this.target = null;
			return false;
		}
	}
	
	public void detach() {
		if (target.remove( this ) && target.sprite != null) fx( false );
	}
	
	@Override
	public boolean act() {
		diactivate();
		return true;
	}

	/** Shortens a finite turn duration without running the effect or expiring it early. */
	public void shortenDuration(int turns) {
		// Permanent effects, charges and periodic timers have no duration to shorten.
	}

	protected static float shortenedDuration(float remaining, int turns) {
		return remaining > 0f ? Math.max(TICK, remaining - turns) : remaining;
	}
	
	public int icon() {
		return BuffIndicator.NONE;
	}

	//some buffs may want to tint the base texture color of their icon
	public void tintIcon( Image icon ){
		//do nothing by default
	}

	//percent (0-1) to fade out out the buff icon, usually if buff is expiring
	public float iconFadePercent(){
		return 0;
	}

	//text to display on large buff icons in the desktop UI
	public String iconTextDisplay(){
		return "";
	}

	// Opt in to showing the fade mask alongside text on large buff icons.
	public boolean showIconFadeWithText(){
		return false;
	}

	//visual effect usually attached to the sprite of the character the buff is attacked to
	public void fx(boolean on) {
		//do nothing by default
	}

	public String heroMessage(){
		String msg = Messages.get(this, "heromsg");
		if (msg.isEmpty()) {
			return null;
		} else {
			return msg;
		}
	}

	public String name() {
		return Messages.get(this, "name");
	}

	public String desc(){
		return Messages.get(this, "desc");
	}

	//to handle the common case of showing how many turns are remaining in a buff description.
	protected String dispTurns(float input){
		return Messages.decimalFormat("#.##", input);
	}

	//buffs act after the hero, so it is often useful to use cooldown+1 when display buff time remaining
	public float visualcooldown(){
		return cooldown()+1f;
	}

	private static final String MNEMONIC_EXTENDED    = "mnemonic_extended";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (mnemonicExtended) bundle.put(MNEMONIC_EXTENDED, mnemonicExtended);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(MNEMONIC_EXTENDED)) {
			mnemonicExtended = bundle.getBoolean(MNEMONIC_EXTENDED);
		}
	}

	//creates a fresh instance of the buff and attaches that, this allows duplication.
	public static<T extends Buff> T append( Char target, Class<T> buffClass ) {
		T buff = Reflection.newInstance(buffClass);
		buff.attachTo( target );
		return buff;
	}

	public static<T extends FlavourBuff> T append( Char target, Class<T> buffClass, float duration ) {
		T buff = append( target, buffClass );
		buff.spend( duration * target.resist(buffClass) );
		return buff;
	}

	//same as append, but prevents duplication.
	public static<T extends Buff> T affect( Char target, Class<T> buffClass ) {
		T buff = target.buff( buffClass );
		if (buff != null) {
			return buff;
		} else {
			return append( target, buffClass );
		}
	}
	
	public static<T extends FlavourBuff> T affect( Char target, Class<T> buffClass, float duration ) {
		duration = BronzeWatch.adjustDuration(target, duration);
		T buff = affect( target, buffClass );
		buff.spend( duration * target.resist(buffClass) );
		return buff;
	}

	// Applies a duration without the Bronze Watch adjustment. This is used by
	// effects that already store a final duration value, such as Eternal Power.
	public static<T extends FlavourBuff> T affectUnadjusted( Char target, Class<T> buffClass, float duration ) {
		T buff = affect( target, buffClass );
		float effectiveDuration = Math.max(0, duration) * target.resist(buffClass);
		if (buff.cooldown() < effectiveDuration) {
			buff.timeToNow();
			buff.spend(effectiveDuration);
		}
		return buff;
	}

	//postpones an already active buff, or creates & attaches a new buff and delays that.
	public static<T extends FlavourBuff> T prolong( Char target, Class<T> buffClass, float duration ) {
		duration = BronzeWatch.adjustDuration(target, duration);
		T buff = affect( target, buffClass );
		buff.postpone( duration * target.resist(buffClass) );
		return buff;
	}
    public static<T extends FlavourBuff> T extend( Char target, Class<T> buffClass, float duration ) {
        float staticDuration;
        try {
            Field field = buffClass.getField("DURATION");
            staticDuration = field.getFloat(null); // null 表示取静态属性
        } catch (NoSuchFieldException e) {
            throw new RuntimeException("Failed to get static DURATION from " + buffClass, e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to get static DURATION from " + buffClass, e);
        }
        return extend(target, buffClass,duration, staticDuration);
    }
    public static<T extends FlavourBuff> T extend( Char target, Class<T> buffClass, float duration, float Duration) {
        if(target.buff(Virtue.Fearless.class)!=null && buffClass== Panic.class) return null;
        T buff = affect( target, buffClass );
        duration = Math.min(duration,Duration-buff.cooldown());
        duration = BronzeWatch.adjustDuration(target, duration);

        buff.spend( duration * target.resist(buffClass) );
        return buff;
    }



	public static<T extends CounterBuff> T count( Char target, Class<T> buffclass, float count ) {
		T buff = affect( target, buffclass );
		buff.countUp( count );
		return buff;
	}
	
	public static void detach( Char target, Class<? extends Buff> cl ) {
		for ( Buff b : target.buffs( cl )){
			b.detach();
		}
	}

	/**
	 * Read-only damage events expected to resolve during the next game turn.
	 * Report raw debuff damage; use Char.damageFromDebuff to deliver the actual hit.
	 */
	public interface NextTurnDamage {
		DamageEvent[] nextTurnDamage();
	}

	public interface TotalDamage extends NextTurnDamage {
		DamageEvent[] totalDamage();
	}

	public static DamageEvent[] repeatDamage(DamageEvent[] tick, int count) {
		if (tick.length == 0 || count <= 0) return new DamageEvent[0];
		DamageEvent[] result = new DamageEvent[tick.length * count];
		for (int i = 0; i < count; i++) System.arraycopy(tick, 0, result, i * tick.length, tick.length);
		return result;
	}

	/** One expected damage hit before target resistance and shield handling. */
	public static final class DamageEvent {
		private final float damage;
		private final Object source;
		private final DamageTag[] tags;

		public DamageEvent(float damage, Object source, DamageTag... tags) {
			this.damage = Math.max(0f, damage);
			this.source = source;
			this.tags = tags == null ? new DamageTag[0] : tags.clone();
		}

		public float damage() { return damage; }
		public Object source() { return source; }
		public DamageTag[] tags() { return tags.clone(); }
	}
}
