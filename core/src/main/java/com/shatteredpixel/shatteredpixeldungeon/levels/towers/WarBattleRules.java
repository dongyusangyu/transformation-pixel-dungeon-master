package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import java.util.Objects;

/** Pure encounter rules; actor scheduling and phase transitions belong to the controller. */
public final class WarBattleRules {

	public enum Phase {
		PREPARATION, COMMAND, WAVE_BREAK, DUEL_READY, DUEL, TRANSITION, LAST_STAND, FINISHED
	}

	public enum OrderKind {
		HOLD, ATTACK, WANDER
	}

	public enum BalancePreset {
		ORIGINAL, VICTORY_SCALED
	}

	// All timing values use world turns, not hero actions or wall-clock time.
	public static final int COMMAND_COST = 0;
	public static final int MAGE_CAST_SPEND = 1;
	public static final int MAGE_SPELL_COOLDOWN = 4;
	public static final int MAGE_HURT_SHIELD_COOLDOWN = 30;
	public static final int CHARGE_WARNING = 1;
	public static final int CHARGE_COOLDOWN = 15;
	public static final int BOMBARD_WARNING = 2;
	public static final int BOMBARD_COOLDOWN = 20;
	public static final int LAST_STAND_PASSIVE_INTERVAL = 5;
	public static final int LAST_STAND_SHIELD = 10;
	public static final int LIFE_LINK_COOLDOWN = 15;
	public static final int LIFE_LINK_DURATION = 100;
	public static final int TELEPORT_COOLDOWN = 20;

	private WarBattleRules() {
	}

	static boolean deadlineReached(float elapsed, float deadline) {
		// Match the native Actor clock's tolerance for fractional-turn rounding.
		return deadline - elapsed <= .001f;
	}

	public static int phaseTwoMaxHp(int wins) {
		validateWins(wins);
		return wins >= 2 ? 1500 : 3000;
	}

	public static int lastStandThreshold(int wins) {
		validateWins(wins);
		return wins >= 2 ? 500 : 1000;
	}

	public static int eyeReductionPercent(int remaining) {
		if (remaining < 0) throw new IllegalArgumentException("Negative hostile shadow count: " + remaining);
		return remaining >= 3 ? 95 : 5 + 30 * remaining;
	}

	/** The default summon cadence is the same at every victory count. */
	public static Profile profile(int wins) {
		return profile(wins, BalancePreset.ORIGINAL);
	}

	public static Profile profile(int wins, BalancePreset preset) {
		validateWins(wins);
		Objects.requireNonNull(preset, "preset");
		boolean scaled = preset == BalancePreset.VICTORY_SCALED;
		int interval = scaled && wins > 0 ? 20 : 10;
		int count = scaled && wins >= 2 ? 4 - wins : 3;
		return new Profile(interval, count, 1, 50, wins >= 2 ? 2 : 1);
	}

	private static void validateWins(int wins) {
		if (wins < 0 || wins > 3) throw new IllegalArgumentException("Victories outside 0..3: " + wins);
	}

	/**
	 * Immutable spawn quantities, not mutable encounter state. There is no unit cap or
	 * failed-spawn debt. Consumers count actual HP lost, and discard failed spawn attempts.
	 */
	public static final class Profile {
		// The timed fields describe duel shadows; the damage fields describe last-stand reinforcements.
		public final int timedReinforcementInterval;
		public final int timedReinforcementCount;
		public final int damageReinforcementCount;
		public final int reinforcementDamageStep;
		public final int conversionDamageMultiplier;

		private Profile(int timedReinforcementInterval, int timedReinforcementCount,
		                int damageReinforcementCount, int reinforcementDamageStep,
		                int conversionDamageMultiplier) {
			this.timedReinforcementInterval = timedReinforcementInterval;
			this.timedReinforcementCount = timedReinforcementCount;
			this.damageReinforcementCount = damageReinforcementCount;
			this.reinforcementDamageStep = reinforcementDamageStep;
			this.conversionDamageMultiplier = conversionDamageMultiplier;
		}
	}
}
