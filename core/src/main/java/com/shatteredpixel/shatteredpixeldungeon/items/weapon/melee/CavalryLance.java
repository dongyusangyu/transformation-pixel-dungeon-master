package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class CavalryLance extends SpeedLance {

	{
		tier = 3;
		image = EXItemSpriteSheet.CAVALRY_LANCE;
	}

	private transient Char piercingTarget;

	@Override
	public int max(int level) {
		return 18 + 3 * level;
	}

	@Override
	protected float damagePerExcessSpeed() {
		return 0.33f;
	}

	@Override
	public boolean canReach(Char owner, int target, int extraReach) {
		if (owner instanceof Hero) {
			Hero hero = (Hero) owner;
			if (hero.isCheckingAbilityRange() && hero.belongings.abilityWeapon == this) {
				extraReach += pierceReach(pierceLevel());
			}
		}
		return super.canReach(owner, target, extraReach);
	}

	protected int pierceReach(int level) {
		return 2 + Math.floorDiv(level, 4);
	}

	protected int pierceLevel() {
		return buffedLvl();
	}

	@Override
	public boolean guaranteesHit(Hero hero, Char target) {
		return piercingTarget != null && piercingTarget == target;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer cell) {
		if (cell == null || Dungeon.level == null || !canUseWeaponAbilityAction(hero)
				|| !isEquipped(hero) || effectiveEncumbrance(hero) > 0) return;
		Level level = Dungeon.level;
		Char target = Actor.findChar(cell);
		if (!validPierceTarget(hero, target)) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		if (!canPierce(hero, target)) {
			GLog.w(Messages.get(this, "ability_target_range"));
			return;
		}
		if (!canPayAbilityCost(hero, Buff.affect(hero, Charger.class), abilityChargeUse(hero, target))) {
			GLog.w(Messages.get(this, "ability_no_charge"));
			return;
		}

		hero.busy();
		Callback strike = new Callback() {
			private boolean resolved;

			@Override public void call() {
				if (resolved) return;
				resolved = true;
				resolvePierce(hero, level, target);
			}
		};
		if (hero.sprite == null || hero.sprite.parent == null) strike.call();
		else hero.sprite.attack(target.pos, strike);
	}

	private void resolvePierce(Hero hero, Level level, Char target) {
		if (Dungeon.hero != hero || Dungeon.level != level || !hero.isAlive()) return;
		try {
			if (!validPierceTarget(hero, target) || !canPierce(hero, target)
					|| !isEquipped(hero) || !canUseWeaponAbilityAction(hero) || effectiveEncumbrance(hero) > 0
					|| !canPayAbilityCost(hero, Buff.affect(hero, Charger.class), abilityChargeUse(hero, target))) return;
			hero.chooseEnemy(target);
			if (hero.sprite != null && hero.sprite.parent != null && target instanceof Mob) {
				AttackIndicator.target(target);
			}
			beforeAbilityUsed(hero, target);
			try {
				piercingTarget = target;
				try {
					if (hero.attack(target, 1f, 0f, 1f, DamageTag.PHYSICAL, DamageTag.NO_ARMOR)
							&& !target.isAlive()) onAbilityKill(hero, target);
				} finally {
					piercingTarget = null;
				}
				Invisibility.dispel();
				hero.spend(hero.attackDelay()); // No normal-attack distance for Pierce.
			} finally {
				afterAbilityUsed(hero);
			}
		} finally {
			hero.next();
		}
	}

	private boolean validPierceTarget(Hero hero, Char target) {
		return target != null && target != hero && target.isAlive() && Actor.findChar(target.pos) == target
				&& (target.alignment == Char.Alignment.ENEMY
					|| target instanceof Mimic && target.alignment == Char.Alignment.NEUTRAL)
				&& Dungeon.level.heroFOV[target.pos] && !hero.isCharmedBy(target);
	}

	private boolean canPierce(Hero hero, Char target) {
		KindOfWeapon previous = hero.belongings.abilityWeapon;
		hero.belongings.abilityWeapon = this;
		try {
			return hero.canAttackWithAbility(target);
		} finally {
			hero.belongings.abilityWeapon = previous;
		}
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc");
	}

	@Override
	public String abilityInfo() {
		boolean identified = isIdentified();
		return Messages.get(this, identified ? "ability_desc" : "typical_ability_desc",
				pierceReach(identified ? pierceLevel() : 0));
	}

	@Override
	public ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		ArrayList<UpgradeAbilityStat> stats = new ArrayList<>();
		stats.add(abilityStat(UpgradeAbilityStatType.EXTRA_ATTACK_RANGE,
				Integer.toString(pierceReach(isIdentified() ? level : Math.max(0, Math.min(1, level))))));
		return stats;
	}
}
