package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.function.IntSupplier;

/** A massive tier-six blade that converts strength above its requirement into damage. */
public class HeavyBlade extends MeleeWeapon {

	public static final int TIER = 6;
	public static final float ACCURACY = 1f;
	public static final float DELAY = 1.5f;
	public static final int RANGE = 2;
	private static final float SPIN_SLASH_DAMAGE_MULTIPLIER = 0.6f;
	private static final int SPIN_SLASH_RANGE = 2;
	private transient Cast activeCast;
	private transient boolean spinSlashStrike;

	{
		image = EXItemSpriteSheet.HEAVY_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.8f;
		tier = TIER;
		ACC = ACCURACY;
		DLY = DELAY;
		RCH = RANGE;
	}

	@Override
	public int min(int level) {
		return 6 + level;
	}

	@Override
	public int max(int level) {
		return 40 + 6 * level;
	}

	@Override
	public int STRReq(int level) {
		int requirement = Math.max(1, 22 - Math.floorDiv(level, 2));
		return Math.max(1, requirement - (masteryPotionBonus ? 2 : 0));
	}

	@Override
	public int excessStrengthDamage(Hero owner) {
		return extraStrengthDamage(owner.STR() - STRReq(), () -> Hero.heroDamageIntRange(1, 6));
	}

	static int extraStrengthDamage(int excessStrength, IntSupplier independentRoll) {
		int bonus = 0;
		for (int i = 0; i < Math.max(0, excessStrength); i++) {
			bonus += independentRoll.getAsInt();
		}
		return bonus;
	}

	public static int spinSlashAttackCount(int level) {
		return Math.max(1, Math.floorDiv(level, 3));
	}

	public static int spinSlashMinimumDamage(int level) {
		return roundUpSixtyPercent(6 + level);
	}

	public static int spinSlashMaximumDamage(int level) {
		return roundUpSixtyPercent(40 + 6 * level);
	}

	private static int roundUpSixtyPercent(int damage) {
		return Math.floorDiv(damage * 3 + 4, 5);
	}

	static boolean spinSlashTargetAllowed(boolean visible, boolean alive,
			Char.Alignment alignment, boolean charmed, int distance) {
		return visible && alive && alignment == Char.Alignment.ENEMY
				&& !charmed && distance <= SPIN_SLASH_RANGE;
	}

	private boolean isSpinSlashTarget(Hero hero, Char target) {
		return target != null && Dungeon.level != null
				&& Dungeon.level.heroFOV != null && Actor.chars().contains(target)
				&& target.pos >= 0 && target.pos < Dungeon.level.length()
				&& spinSlashTargetAllowed(Dungeon.level.heroFOV[target.pos], target.isAlive(),
					target.alignment, hero.isCharmedBy(target),
					Dungeon.level.distance(hero.pos, target.pos));
	}

	@Override
	public boolean guaranteesHit(Hero hero, Char target) {
		return spinSlashStrike && hero.belongings.abilityWeapon == this;
	}

	@Override
	public int roundAttackDamage(float damage) {
		return spinSlashStrike ? (int) Math.ceil(damage) : super.roundAttackDamage(damage);
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc");
	}

	@Override
	protected String excessStrengthInfo(int excessStrength) {
		return Messages.get(this, "excess_str", excessStrength,
				excessStrength, excessStrength * 6);
	}

	@Override
	public String abilityInfo() {
		int level = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc",
				spinSlashAttackCount(level), abilityMinimumDamage(level),
				abilityMaximumDamage(level));
	}

	private int abilityMinimumDamage(int level) {
		return roundUpSixtyPercent(augment.damageFactor(min(level)));
	}

	private int abilityMaximumDamage(int level) {
		return roundUpSixtyPercent(augment.damageFactor(max(level)));
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return abilityMinimumDamage(level) + "-" + abilityMaximumDamage(level);
	}

	@Override
	public ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		ArrayList<UpgradeAbilityStat> result = new ArrayList<>();
		result.add(abilityStat(UpgradeAbilityStatType.ATTACK_COUNT,
				Integer.toString(spinSlashAttackCount(level))));
		result.add(abilityStat(UpgradeAbilityStatType.DAMAGE, upgradeAbilityStat(level)));
		return result;
	}

	@Override
	protected void duelistAbility(final Hero hero, Integer ignored) {
		if (activeCast != null) return;
		final ArrayList<Char> targets = spinSlashTargets(hero);
		if (targets.isEmpty()) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		final Cast cast = new Cast(hero, Dungeon.level, targets, spinSlashAttackCount(buffedLvl()));
		activeCast = cast;
		try {
			beforeAbilityUsed(hero, targets.get(0));
			hero.busy();
			Callback resolve = () -> resolveWhirlwind(cast);
			if (hero.sprite == null || hero.sprite.parent == null) resolve.call();
			else hero.sprite.attack(targets.get(0).pos, resolve);
		} catch (RuntimeException | Error failure) {
			finishWhirlwind(cast);
			throw failure;
		}
	}

	private void resolveWhirlwind(Cast cast) {
		if (cast.resolved || cast.finished) return;
		cast.resolved = true;
		try {
			if (Dungeon.level != cast.level || !cast.hero.isAlive()) return;
			for (Char target : cast.targets) {
				for (int i = 0; i < cast.attacks && Dungeon.level == cast.level
						&& cast.hero.isAlive() && isSpinSlashTarget(cast.hero, target); i++) {
					cast.hero.chooseEnemy(target);
					spinSlashStrike = true;
					try {
						if (cast.hero.attack(target, SPIN_SLASH_DAMAGE_MULTIPLIER,
								0f, Char.INFINITE_ACCURACY) && !target.isAlive()) {
							onAbilityKill(cast.hero, target);
						}
					} finally {
						spinSlashStrike = false;
					}
				}
			}
		} finally {
			finishWhirlwind(cast);
		}
	}

	private void finishWhirlwind(Cast cast) {
		if (cast.finished) return;
		cast.finished = true;
		spinSlashStrike = false;
		if (activeCast == cast) activeCast = null;
		float delay = DELAY;
		try {
			// Capture the ability weapon's delay before clearing it, including secondary-slot casts.
			delay = cast.hero.attackDelay();
			Invisibility.dispel();
			Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
		} finally {
			try {
				// Shared ability talents use cooldown(), so record time before creating their trackers.
				cast.hero.spend(delay);
				afterAbilityUsed(cast.hero);
			} finally {
				cast.hero.belongings.abilityWeapon = null;
				cast.hero.next();
			}
		}
	}

	private static class Cast {
		final Hero hero;
		final Level level;
		final ArrayList<Char> targets;
		final int attacks;
		boolean resolved, finished;
		Cast(Hero hero, Level level, ArrayList<Char> targets, int attacks) {
			this.hero = hero;
			this.level = level;
			this.targets = targets;
			this.attacks = attacks;
		}
	}

	private ArrayList<Char> spinSlashTargets(Hero hero) {
		ArrayList<Char> targets = new ArrayList<>();
		if (Dungeon.level == null || Dungeon.level.heroFOV == null) return targets;
		for (Char target : Actor.chars()) {
			if (target != hero && isSpinSlashTarget(hero, target)) {
				targets.add(target);
			}
		}
		return targets;
	}
}
