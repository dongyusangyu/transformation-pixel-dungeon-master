package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class Neurotoxin extends Buff implements Hero.Doom, Buff.TotalDamage {

	public static final float DURATION = 4f;

	private static final String REMAINING = "remaining";
	private static final String ELAPSED = "elapsed";
	private static final float EPSILON = 0.0001f;

	private float remaining;
	private float elapsed;

	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	public static Neurotoxin apply(Char target, float turns) {
		if (!canAffect(target)) return null;
		float adjusted = BronzeWatch.adjustDuration(target, Math.max(0f, turns));
		return addDuration(target, adjusted * target.resist(Neurotoxin.class));
	}

	public static Neurotoxin applyUnadjusted(Char target, float turns) {
		if (!canAffect(target)) return null;
		return addDuration(target, Math.max(0f, turns) * target.resist(Neurotoxin.class));
	}

	private static boolean canAffect(Char target) {
		return target != null && target.isAlive()
				&& !target.properties().contains(Char.Property.INORGANIC)
				&& !target.isImmune(Neurotoxin.class)
				&& !target.isImmune(Poison.class)
				&& !target.isImmune(ToxicGas.class);
	}

	private static Neurotoxin addDuration(Char target, float turns) {
		if (turns <= EPSILON) return target.buff(Neurotoxin.class);
		Neurotoxin toxin = Buff.affect(target, Neurotoxin.class);
		if (toxin != null) toxin.remaining += turns;
		return toxin;
	}

	public static int damageForDepth(int scalingDepth) {
		return 1 + Math.max(0, scalingDepth) / 5;
	}

	public void extend(float duration) {
		remaining += BronzeWatch.adjustDuration(target, duration);
	}

	@Override
	public void shortenDuration(int turns) {
		remaining = shortenedDuration(remaining, turns);
	}

	public float remaining() {
		return remaining;
	}

	public float elapsed() {
		return elapsed;
	}

	public float paralysisBaseDuration() {
		return elapsed / 2f;
	}

	@Override
	public boolean act() {
		Char affected = target;
		if (affected == null || !affected.isAlive()) {
			detach();
			return true;
		}
		if (isToxinImmune(affected)) {
			detach();
			return true;
		}

		float activeTime = Math.min(TICK, remaining);
		if (activeTime <= EPSILON) {
			expireNaturally(affected);
			return true;
		}

		affected.damageFromDebuff(damageForDepth(Dungeon.scalingDepth()), this,
				DamageTag.PHYSICAL, DamageTag.TOXIC);
		// Reactive effects may cleanse the toxin during damage resolution. Such
		// removal is not natural expiry, even when this would have been its last tick.
		if (affected.buff(Neurotoxin.class) != this) return true;
		remaining = Math.max(0f, remaining - activeTime);
		elapsed += activeTime;

		if (!affected.isAlive()) {
			detach();
		} else if (remaining <= EPSILON) {
			expireNaturally(affected);
		} else {
			spend(TICK);
		}
		return true;
	}

	@Override
	public Buff.DamageEvent[] totalDamage() {
		return Buff.repeatDamage(nextTurnDamage(), (int)Math.ceil(remaining / TICK));
	}

	@Override
	public Buff.DamageEvent[] nextTurnDamage() {
		if (target == null || !target.isAlive() || remaining <= EPSILON || isToxinImmune(target)) {
			return new Buff.DamageEvent[0];
		}
		return new Buff.DamageEvent[]{new Buff.DamageEvent(
				damageForDepth(Dungeon.scalingDepth()), this,
				DamageTag.PHYSICAL, DamageTag.TOXIC)};
	}

	private static boolean isToxinImmune(Char target) {
		return target.properties().contains(Char.Property.INORGANIC)
				|| target.isImmune(Neurotoxin.class)
				|| target.isImmune(Poison.class)
				|| target.isImmune(ToxicGas.class);
	}

	private void expireNaturally(Char affected) {
		float paralysisDuration = paralysisBaseDuration();
		detach();
		if (affected.isAlive() && paralysisDuration > 0f
				&& !affected.isImmune(Paralysis.class)) {
			Buff.prolong(affected, Paralysis.class, paralysisDuration);
		}
	}

	@Override
	public void onDeath() {
		Badges.validateDeathFromPoison();
		if (Dungeon.fail(this)) GLog.n(Messages.get(this, "ondeath"));
	}

	@Override
	public int icon() {
		return BuffIndicator.NEUROTOXIN;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.086f, 0.651f, 0.259f);
	}

	@Override
	public String iconTextDisplay() {
		return Messages.decimalFormat("#.##", remaining);
	}

	@Override
	public float iconFadePercent() {
		float total = elapsed + remaining;
		return total > 0f ? Math.max(0f, Math.min(1f, elapsed / total)) : 0f;
	}

	@Override
	public boolean showIconFadeWithText() {
		return true;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", dispTurns(remaining));
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(REMAINING, remaining);
		bundle.put(ELAPSED, elapsed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		remaining = Math.max(0f, bundle.getFloat(REMAINING));
		elapsed = Math.max(0f, bundle.getFloat(ELAPSED));
	}
}
