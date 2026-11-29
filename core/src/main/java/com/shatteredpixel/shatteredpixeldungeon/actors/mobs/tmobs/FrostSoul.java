/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CursedFlame;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CursedBurning;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blazing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.FrostSoulSprite;

import java.util.EnumSet;

public class FrostSoul extends PowerfulWraith implements Char.DamagePreviewModifier {

	private static final float CHILL_PER_HIT = 3f;
	private static final int FIRE_DAMAGE_MULTIPLIER = 2;

	{
		spriteClass = FrostSoulSprite.class;
		properties.add(Property.ICY);
		immunities.add(Freezing.class);
		immunities.add(WandOfFrost.class);
	}

	@Override
	public int attackProc(Char target, int damage, DamageTag... damageTags) {
		damage = processBaseAttackProc(target, damage, damageTags);
		if (target.isAlive() && !target.isImmune(Chill.class)) {
			float resistance = target.resist(Chill.class);
			Chill existing = target.buff(Chill.class);
			float remaining = existing == null ? 0f : Math.max(0f, existing.cooldown());
			if (resistance > 0f && remaining < Chill.DURATION) {
				float added = BronzeWatch.adjustDuration(target, CHILL_PER_HIT) * resistance;
				float duration = Math.min(Chill.DURATION, remaining + added);
				// This duration already reflects Bronze Watch and the cap; the buff helper applies resistance.
				Buff.affectUnadjusted(target, Chill.class, duration / resistance);
			}
		}
		return damage;
	}

	@Override
	protected int modifyFinalDamage(int damage, Object source, DamageTag... damageTags) {
		int remaining = super.modifyFinalDamage(damage, source, damageTags);
		if (remaining > 0 && isFireDamage(source, damageTags)) {
			return (int) Math.min(Integer.MAX_VALUE, (long) remaining * FIRE_DAMAGE_MULTIPLIER);
		}
		return remaining;
	}

	@Override
	public float previewPreShieldDamage(float damage, Object source, DamageTag... damageTags) {
		return damage;
	}

	@Override
	public float previewFinalDamage(float damage, Object source, DamageTag... damageTags) {
		return isFireDamage(source, damageTags) ? damage * FIRE_DAMAGE_MULTIPLIER : damage;
	}

	private static boolean isFireDamage(Object source, DamageTag... damageTags) {
		EnumSet<DamageTag> tags = DamageTag.of(damageTags);
		if (tags.contains(DamageTag.FIRE) || tags.contains(DamageTag.CURSED_FIRE)
				|| tags.contains(DamageTag.CURSED_FIRE_RESOLVED)) {
			return true;
		}
		if (source == null) return false;
		Class<?> type = source instanceof Class<?> ? (Class<?>) source : source.getClass();
		// Some direct fire packets, such as Fireblast and Blazing, don't supply the FIRE tag.
		return WandOfFireblast.class.isAssignableFrom(type) || Fire.class.isAssignableFrom(type)
				|| Burning.class.isAssignableFrom(type) || CursedFlame.class.isAssignableFrom(type)
				|| CursedBurning.class.isAssignableFrom(type) || Blazing.class.isAssignableFrom(type);
	}
}
