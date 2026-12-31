package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CursedFlame;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;

public class CatalyticReagent extends Trinket {
	{
		image = EXItemSpriteSheet.CATALYTIC_REAGENT;
	}

	@Override
	protected int upgradeEnergyCost() {
		return 10 + 5 * level();
	}

	@Override
	public String statsDesc() {
		boolean identified = isIdentified();
		return Messages.get(this, identified ? "stats_desc" : "typical_stats_desc",
				Messages.decimalFormat("0.#", 100f * (multiplier(identified ? buffedLvl() : 0) - 1f)));
	}

	private static float multiplier(int level) {
		return level < 0 ? 1f : 1f + 0.125f * (Math.min(3, level) + 1);
	}

	public static float damageMultiplier(Char victim, Object source) {
		// Class-token sources may refer to a live status, e.g. an Infection rupture.
		if (source instanceof Class<?> && Buff.class.isAssignableFrom((Class<?>) source)) {
			source = victim.buff(((Class<?>) source).asSubclass(Buff.class));
		}
		// Deferred damage is a payment on damage already processed.
		if (source instanceof Viscosity.DeferedDamage) return 1f;
		if ((source instanceof Buff && ((Buff) source).type == Buff.buffType.NEGATIVE)
				|| source instanceof ToxicGas || source instanceof CursedFlame) {
			return multiplier(trinketLevel(CatalyticReagent.class));
		}
		return 1f;
	}
}
