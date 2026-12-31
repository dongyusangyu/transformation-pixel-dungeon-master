package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Independent of ordinary chill: heat does not remove it, but cursed fire does. */
public class Rime extends FlavourBuff {
	{
		type = buffType.NEGATIVE;
		announced = true;
	}

	private boolean restoring;

	@Override public boolean attachTo(Char target) {
		if (!super.attachTo(target)) return false;
		if (!restoring) {
			Buff.detach(target, CursedBurning.class);
			if (target instanceof Elemental.FireElemental) {
				bite();
				if (target.isAlive()) Buff.affect(target, FirePulse.class).start();
			}
		}
		return true;
	}

	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		restoring = true;
	}

	@Override public void detach() {
		super.detach();
		if (target instanceof Elemental.FireElemental) Buff.detach(target, FirePulse.class);
	}

	private void bite() {
		target.damageFromDebuff(Random.NormalIntRange(target.HT/2, target.HT*3/5), this,
				DamageTag.MAGICAL, DamageTag.FROST);
	}

	// Keep the actual debuff on the normal FlavourBuff timer, including fractional turns.
	public static class FirePulse extends Buff {
		private void start() { postpone(TICK); }

		@Override public boolean act() {
			Rime rime = target.buff(Rime.class);
			if (rime == null || rime.cooldown() <= 0 || !target.isAlive()) detach();
			else {
				rime.bite();
				spend(TICK);
			}
			return true;
		}
	}

	public float speedFactor() {
		return Char.hasProp(target, Char.Property.ICY) ? 0.75f : 0.5f;
	}

	@Override public int icon() { return BuffIndicator.RIME; }

	@Override public void fx(boolean on) {
		if (on) target.sprite.add(CharSprite.State.RIMED);
		else target.sprite.remove(CharSprite.State.RIMED);
	}

	/** The source may apply chill in attackProc, before damage breaks any existing ice. */
	public static class FreezeAfterHit extends FlavourBuff {
		{ actPriority = VFX_PRIO; }

		@Override public boolean act() {
			Chill chill = target.buff(Chill.class);
			if (target.isAlive() && chill != null && chill.cooldown() > 0) {
				Buff.affectUnadjusted(target, Frost.class, chill.cooldown());
			}
			return super.act();
		}
	}
}
