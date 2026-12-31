package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;

import java.util.Collections;
import java.util.EnumSet;

/** Recent physical impacts reduce the upper damage-reduction bound of worn armor. */
public final class TowerArmorWear extends FlavourBuff {

	private static final int MAX_STACKS = 10;
	private static final float DURATION = 10f;
	private static final String STACKS = "stacks";
	private static final EnumSet<DamageTag> INDIRECT_DAMAGE = EnumSet.of(DamageTag.FIRE, DamageTag.CURSED_FIRE,
			DamageTag.BLEEDING, DamageTag.TOXIC, DamageTag.CORROSION, DamageTag.POISON, DamageTag.OOZE,
			DamageTag.CORRUPTION, DamageTag.AMULET, DamageTag.PLAGUE);
	private int stacks;

	private static boolean applies(Hero hero) {
		return hero != null && hero == Dungeon.hero && Dungeon.isTowerChallenged(NewCycleChallenges.Option.NO_ARMOR);
	}

	public static void onHit(Hero hero, int effectiveDamage, DamageTag... resolvedTags) {
		if (effectiveDamage <= 0 || !applies(hero)) return;
		EnumSet<DamageTag> tags = DamageTag.of(resolvedTags);
		if (!tags.contains(DamageTag.PHYSICAL) || tags.contains(DamageTag.MAGICAL)
				|| tags.contains(DamageTag.HUNGER) || tags.contains(DamageTag.DEFERRED)) return;
		if (DamageTag.physicalDelivery(tags) == DamageTag.Delivery.NONE && !Collections.disjoint(tags, INDIRECT_DAMAGE)) return;

		TowerArmorWear wear = Buff.affect(hero, TowerArmorWear.class);
		if (wear.cooldown() <= 0f) wear.stacks = 0;
		wear.stacks = Math.min(MAX_STACKS, wear.stacks + 1);
		wear.postpone(DURATION);
	}

	public static int adjustMaximum(Hero hero, int minimum, int maximum) {
		if (!applies(hero)) return maximum;
		TowerArmorWear wear = hero.buff(TowerArmorWear.class);
		if (wear == null || wear.cooldown() <= 0f) return maximum;
		return Math.max(minimum, (int) Math.floorDiv((long) maximum * (MAX_STACKS - wear.stacks), (long) MAX_STACKS));
	}

	public static void updateForCurrentFloor(Hero hero) {
		if (hero != null && !applies(hero)) Buff.detach(hero, TowerArmorWear.class);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STACKS, stacks);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stacks = Math.max(0, Math.min(MAX_STACKS, bundle.getInt(STACKS)));
	}
}
