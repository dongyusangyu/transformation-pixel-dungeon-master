package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag.Delivery;

import java.util.EnumSet;

/** Pure numbers only; callers own scheduling, phase guards and actual HP-loss bookkeeping. */
public final class BlacksmithRules {

	public static final int CHIEFTAIN_HT = 500;
	public static final int SPIDER_HT = 500;
	public static final int MECH_HT = 1500;
	public static final int BAT_HT = 500;
	public static final int TURRET_HT = 500;
	public static final int FLESH_HT = 25;

	public static final int CHIEFTAIN_DAMAGE_CAP = 75;
	public static final int SPIDER_DAMAGE_CAP = 75;
	public static final int MECH_DAMAGE_CAP = 150;
	public static final int BAT_DAMAGE_CAP = 100;
	public static final int TURRET_DAMAGE_CAP = 100;
	public static final int FLESH_DAMAGE_CAP = Integer.MAX_VALUE;

	public static final int OVERLOAD_SUPPORTS_HP = 1000;
	public static final int OVERLOAD_FORCED_HP = 500;
	public static final int OVERLOAD_MIN_HP = 1000;
	public static final int SINGLE_FORCEFIELD_HP = 300;
	public static final int DOUBLE_FORCEFIELD_HP = 600;
	public static final int TURRET_FORCEFIELD_HP = 100;
	public static final int SINGLE_FORCEFIELD_RANGED_PERCENT = 30;
	public static final int SINGLE_FORCEFIELD_MELEE_PERCENT = 70;
	public static final int DOUBLE_FORCEFIELD_RANGED_PERCENT = 0;
	public static final int DOUBLE_FORCEFIELD_MELEE_PERCENT = 30;

	public static final int JUMP_RANGE = 8;
	public static final int WEB_ANCHOR_LIMIT = 3;
	public static final int CHIEFTAIN_BRUTE_LIMIT = 4;
	public static final int CHIEFTAIN_SHAMAN_LIMIT = 2;
	public static final int CHIEFTAIN_BRUTES_PER_SUMMON = 2;
	public static final int CHIEFTAIN_SHAMANS_PER_SUMMON = 1;
	public static final int MECH_SLAM_KNOCKBACK = 2;
	public static final int MECH_EXHAUST_RANGE = 4;
	public static final int MECH_EXHAUST_ARC_DEGREES = 90;

	// All durations, delays and cooldowns are world turns, not actor actions or animation frames.
	public static final int CHIEFTAIN_INITIAL_SPELL_DELAY = 0;
	public static final int CHIEFTAIN_SPELL_COOLDOWN = 8;
	public static final int CHIEFTAIN_SPELL_DEBUFF_DURATION = 5;
	public static final int CHIEFTAIN_INITIAL_SUMMON_DELAY = 15;
	public static final int CHIEFTAIN_SUMMON_COOLDOWN = 15;
	public static final int CHIEFTAIN_RAGE_DURATION = 7;
	public static final int SPIDER_INITIAL_POUNCE_DELAY = 1;
	public static final int SPIDER_POUNCE_COOLDOWN = 9;
	public static final int SPIDER_POUNCE_WARNING = 1;
	public static final int SPIDER_RETURN_DELAY = 1;
	public static final int SPIDER_NEUROTOXIN_DURATION = 5;
	public static final int BAT_SCREECH_COOLDOWN = 10;
	public static final int BAT_VERTIGO_DURATION = 3;
	public static final int MECH_INITIAL_SLAM_DELAY = 12;
	public static final int MECH_SLAM_COOLDOWN = 12;
	public static final int MECH_SLAM_WARNING = 1;
	public static final int WALL_PARALYSIS_DURATION = 2;
	public static final int MECH_INITIAL_EXHAUST_DELAY = 10;
	public static final int MECH_EXHAUST_COOLDOWN = 10;
	public static final int MECH_EXHAUST_ACTION_COST = 1;
	public static final int RADIATION_TICK_INTERVAL = 1;
	public static final int RADIATION_SYMPTOM_INTERVAL = 5;
	public static final int RADIATION_SYMPTOM_DURATION = 5;
	public static final int RADIATION_SEVERE_SYMPTOM_DURATION = 3;
	public static final int COLLAPSE_TICK_INTERVAL = 1;

	public static final int RADIATION_MAX = 100;
	public static final int RADIATION_TIER_ONE_THRESHOLD = 11;
	public static final int RADIATION_TIER_TWO_THRESHOLD = 29;
	public static final int RADIATION_TIER_THREE_THRESHOLD = 55;
	public static final int RADIATION_DECAY_PER_TICK = 1;
	public static final int DUST_RADIATION_PER_TICK = 1;
	public static final int RADIATION_INITIAL_BLEEDING = 5;
	public static final int RADIATION_CONTINUOUS_BLEEDING = 4;
	public static final int ALLY_RESISTANCE_MAX = 10;

	public static final int RECOVERY_INITIAL = 50;
	public static final int RECOVERY_STRONGER_INITIAL = 20;
	public static final int RECOVERY_MAX = 50;
	public static final float RECOVERY_PER_HP = 0.33f;

	private BlacksmithRules() {
	}

	/** Only query this gate during phase two; applying the transition is a one-shot controller action. */
	public static boolean shouldOverload(int hp, boolean batDead, boolean turretDead) {
		return hp < OVERLOAD_FORCED_HP || (batDead && turretDead && hp <= OVERLOAD_SUPPORTS_HP);
	}

	public static int overloadHealth(int hp) {
		return Math.max(hp, OVERLOAD_MIN_HP);
	}

	/** Apply after forcefield reduction, separately for every damage packet passed to the parent. */
	public static int clampDamage(int damage, int cap) {
		return Math.max(0, Math.min(damage, cap));
	}

	/**
	 * Zero layers means broken/no field, one means single, and two or more means double.
	 * Untagged damage bypasses the field. Round half up using integer arithmetic.
	 */
	public static int forcefieldDamage(int damage, int layers, Delivery delivery) {
		if (damage <= 0) return 0;
		if (layers <= 0 || delivery == null || delivery == Delivery.NONE) return damage;
		int percent;
		if (delivery == Delivery.RANGED) {
			percent = layers >= 2 ? DOUBLE_FORCEFIELD_RANGED_PERCENT : SINGLE_FORCEFIELD_RANGED_PERCENT;
		} else {
			percent = layers >= 2 ? DOUBLE_FORCEFIELD_MELEE_PERCENT : SINGLE_FORCEFIELD_MELEE_PERCENT;
		}
		return (int) ((damage * (long) percent + 50) / 100);
	}

	public static int forcefieldDamage(int damage, int layers, EnumSet<DamageTag> tags) {
		// physicalDelivery deliberately excludes magic, but forcefields apply to direct spells too.
		Delivery delivery = DamageTag.has(tags, DamageTag.RANGED) ? Delivery.RANGED
				: DamageTag.has(tags, DamageTag.MELEE) ? Delivery.MELEE : Delivery.NONE;
		return forcefieldDamage(damage, layers, delivery);
	}

	/** Describes an unbroken mech field; it must not recreate a field already broken by HP loss. */
	public static int mechForcefieldLayers(boolean overload, boolean turretAlive) {
		return !overload && turretAlive ? 2 : 1;
	}

	public static int mechForcefieldThreshold(boolean overload, boolean turretAlive) {
		return mechForcefieldLayers(overload, turretAlive) == 2 ? DOUBLE_FORCEFIELD_HP : SINGLE_FORCEFIELD_HP;
	}

	public static int allyResistance(int ht) {
		return Math.max(0, Math.min(ALLY_RESISTANCE_MAX, ht / 5 - 3));
	}

	/** Integer percent. Non-allies pass zero resistance; zero radiation never causes a roll. */
	public static int radiationDeathChance(int radiation, int resistance) {
		if (radiation <= 0) return 0;
		return (int) Math.max(0L, Math.min(100L, 1L + radiation - resistance));
	}

	public static int radiationFleshChance(int radiation) {
		if (radiation <= 0) return 0;
		return (int) Math.min(100L, 20L + radiation);
	}

	/** Direct health loss, not a damage packet subject to armor, fields, resistance or damage caps. */
	public static int collapseLoss(int ht) {
		return (int) Math.max(1L, (ht * 8L + 99) / 100);
	}

	public static int clampRadiation(int radiation) {
		return Math.max(0, Math.min(RADIATION_MAX, radiation));
	}

	public static int unblessedRadiationReduction(int radiation) {
		return 8 + (RADIATION_MAX - clampRadiation(radiation)) / 4;
	}

	/** Call once after successful unblessed revival; collapse remains independently latched. */
	public static int radiationAfterUnblessedRevival(int radiation) {
		int current = clampRadiation(radiation);
		return Math.max(0, current - unblessedRadiationReduction(current));
	}

	/** Highest active symptom tier, 0..3. All lower tiers stay active; collapse is a separate latch. */
	public static int radiationTier(int radiation) {
		if (radiation >= RADIATION_TIER_THREE_THRESHOLD) return 3;
		if (radiation >= RADIATION_TIER_TWO_THRESHOLD) return 2;
		if (radiation >= RADIATION_TIER_ONE_THRESHOLD) return 1;
		return 0;
	}

	/** Only use while magic disruption is active, once per continuous charge increment. */
	public static float radiationChargeMultiplier(int radiation) {
		return (RADIATION_MAX - clampRadiation(radiation)) / (float) RADIATION_MAX;
	}

	/** Distance bound only; callers still check walls, arena membership and legal landing space. */
	public static boolean withinJumpRange(int distance) {
		return distance >= 0 && distance <= JUMP_RANGE;
	}

	public static int chieftainKillHealing(int victimHt, boolean elite) {
		int base = (int) Math.max(15L, (Math.max(0, victimHt) + 4L) / 5);
		return elite ? base * 2 : base;
	}

	public static int chieftainRageExtension(boolean elite) {
		return elite ? 2 : 1;
	}
}
