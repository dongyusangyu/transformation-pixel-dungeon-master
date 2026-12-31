package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

/** Common timing, damage and reach rules for the cavalry lance family. */
public abstract class SpeedLance extends MeleeWeapon {

	{
		hitSound = Assets.Sounds.HIT_STAB;
	}

	protected abstract float damagePerExcessSpeed();

	@Override
	public float delayFactor(Char owner, int attackDistance) {
		// DLY is 1: add 0.5 before augment, attack speed and encumbrance modifiers.
		return super.delayFactor(owner) * (attackDistance == 1 ? 1.5f : 1f);
	}

	@Override
	public int damageRoll(Char owner) {
		return Math.round(super.damageRoll(owner) * (1f + Math.min(3f, damagePerExcessSpeed() * speedAboveNormal(owner))));
	}

	@Override
	public int reachFactor(Char owner) {
		return super.reachFactor(owner) + Math.min(2, (int) (2f * speedAboveNormal(owner)));
	}

	private static float speedAboveNormal(Char owner) {
		return Math.max(0f, owner.speed() - 1f);
	}
}
