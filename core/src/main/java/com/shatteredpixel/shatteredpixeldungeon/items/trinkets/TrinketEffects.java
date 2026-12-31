package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

/** Resolves passive/active effects. Item ownership still belongs to Belongings. */
public final class TrinketEffects {

	private TrinketEffects() {}

	public static <T extends Trinket> T bestPhysical(Hero hero, Class<T> kind) {
		if (hero == null || hero.belongings == null) return null;
		T best = null;
		int highest = Integer.MIN_VALUE;
		for (T item : hero.belongings.getAllItems(kind)) {
			if (item.quantity() <= 0) continue;
			int level = item.buffedLvl();
			if (best == null || level > highest) {
				best = item;
				highest = level;
			}
		}
		return best;
	}

	public static int level(Hero hero, Class<? extends Trinket> kind) {
		Trinket effect = activeSource(hero, kind);
		return effect == null ? -1 : effect.buffedLvl();
	}

	/**
	 * For existing effects which also need their mode or other state. A source is
	 * not proof of ownership: it must never be collected, equipped or consumed.
	 */
	public static <T extends Trinket> T activeSource(Hero hero, Class<T> kind) {
		T physical = bestPhysical(hero, kind);
		if (physical != null || hero == null || !hero.randomMode) return physical;
		T best = null;
		for (MagicDice.RolledEffect buff : hero.buffs(MagicDice.RolledEffect.class)) {
			T candidate = buff.source(kind);
			if (candidate != null && (best == null || candidate.buffedLvl() > best.buffedLvl())) {
				best = candidate;
			}
		}
		return best;
	}
}
