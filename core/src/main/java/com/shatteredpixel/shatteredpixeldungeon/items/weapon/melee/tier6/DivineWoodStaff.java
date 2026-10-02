/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Tier-six Jianmu-core staff.  Its normal attacks may reach any currently
 * visible enemy, while the Duelist technique targets an explored enemy and
 * ejects it from the surrounding space.
 */
public class DivineWoodStaff extends MeleeWeapon {

	public static final int TIER = 6;
	public static final float ACCURACY = 1f;
	public static final float DELAY = 1f;
	public static final int RANGE = 2;
	private static final int ABILITY_CHARGE_COST = 1;

	private transient boolean abilityMaxDamage;
	private transient Cast activeCast;
	private transient int normalAttackDistance = -1;

	{
		image = EXItemSpriteSheet.DIVINE_WOOD_STAFF;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;
		tier = TIER;
		ACC = ACCURACY;
		DLY = DELAY;
		RCH = RANGE;
	}

	@Override
	public int min(int level) {
		return 6 + Math.max(0, level);
	}

	@Override
	public int max(int level) {
		return 35 + 7 * Math.max(0, level);
	}

	/** The delay multiplier for a normal attack at the given Chebyshev distance. */
	static float attackDelayForDistance(int distance) {
		return attackDelayForDistance(distance, RANGE);
	}

	static float attackDelayForDistance(int distance, int reach) {
		return 1f + Math.max(0, distance - reach);
	}

	@Override
	public boolean canReach(Char owner, int target) {
		return canReach(owner, target, 0);
	}

	@Override
	public boolean canReach(Char owner, int target, int extraReach) {
		if (Dungeon.level == null || target < 0 || target >= Dungeon.level.length()) return false;
		if (!(owner instanceof Hero)) return super.canReach(owner, target, extraReach);
		if (owner.pos == target || Dungeon.level.heroFOV == null
				|| !Dungeon.level.heroFOV[target]) return false;
		Char enemy = Actor.findChar(target);
		return enemy != null && enemy.isAlive() && enemy.invisible == 0 && isHostile(enemy, (Hero) owner);
	}



	@Override
	public String defaultAction() {
		return canUseWeaponAbilityAction(Dungeon.hero) ? AC_ABILITY : defaultAction;
	}

	@Override
	public void beforeHeroAttack(Hero hero, Char target) {
		if (activeCast == null && hero.isResolvingAttackAction() && target != null
				&& hero.belongings.thrownWeapon == null) {
			normalAttackDistance = Dungeon.level.distance(hero.pos, target.pos);
		}
	}

	@Override
	public void afterHeroAttackDelayResolved(Hero hero) {
		normalAttackDistance = -1;
	}

	@Override
	public boolean guaranteesHit(Hero hero, Char target) {
		return activeCast != null && !activeCast.finished
				&& activeCast.hero == hero && activeCast.target == target;
	}

	/* Normal attacks use the existing HeroAction.Attack flow, not a projectile action. */
	private boolean currentMeleeAttack(Hero hero) {
		return hero.belongings.attackingWeapon() == this && hero.belongings.thrownWeapon == null;
	}

	@Override
	public float delayFactor(Char owner) {
		float delay = super.delayFactor(owner);
		if (activeCast == null && owner instanceof Hero && currentMeleeAttack((Hero) owner)) {
			Hero hero = (Hero) owner;
			Char target = hero.enemy();
			if (Dungeon.level != null && (normalAttackDistance >= 0 || target != null)) {
				int distance = normalAttackDistance >= 0 ? normalAttackDistance
						: Dungeon.level.distance(owner.pos, target.pos);
				return delay * attackDelayForDistance(distance, reachFactor(owner));
			}
		}
		return delay;
	}

	@Override
	public int damageRoll(Char owner) {
		if (!abilityMaxDamage) return super.damageRoll(owner);
		int damage = augment.damageFactor(max(buffedLvl()));
		if (owner instanceof Hero) {
			int extraStrength = ((Hero) owner).STR() - STRReq();
			if (extraStrength > 0) damage += extraStrength;
		}
		return damage;
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return ABILITY_CHARGE_COST;
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public String abilityInfo() {
		int level = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc",
				augment.damageFactor(min(level)), augment.damageFactor(max(level)));
	}

	@Override
	public String statsInfo() {
		return Messages.get(this, "stats_desc");
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return augment.damageFactor(min(level)) + "-" + augment.damageFactor(max(level));
	}

	@Override
	public java.util.ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		java.util.ArrayList<UpgradeAbilityStat> result = new java.util.ArrayList<>();
		result.add(abilityStat(UpgradeAbilityStatType.DAMAGE, upgradeAbilityStat(level)));
		return result;
	}

	@Override
	protected void duelistAbility(final Hero hero, Integer targetCell) {
		if (activeCast != null || !canUseWeaponAbilityAction(hero)
				|| !isEquipped(hero) || targetCell == null || !validAbilityTarget(hero, targetCell)) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		Charger charger = Buff.affect(hero, Charger.class);
		if (!canPayAbilityCost(hero, charger, abilityChargeUse(hero, Actor.findChar(targetCell)))) {
			GLog.w(Messages.get(MeleeWeapon.class, "ability_no_charge"));
			return;
		}
		final Cast cast = new Cast(hero, Actor.findChar(targetCell), Dungeon.level);
		activeCast = cast;
		try {
			beforeAbilityUsed(hero, cast.target);
			hero.chooseEnemy(cast.target);
			hero.busy();
			Callback resolve = () -> resolveAbility(cast);
			if (hero.sprite == null || hero.sprite.parent == null) resolve.call();
			else hero.sprite.attack(cast.position, resolve);
		} catch (RuntimeException | Error failure) {
			finishAbility(cast);
			throw failure;
		}
	}

	private void resolveAbility(final Cast cast) {
		if (cast.finished || cast.resolved) return;
		cast.resolved = true;
		try {
			resolveAbilityEffects(cast);
		} catch (RuntimeException | Error failure) {
			// Landing/trap and visual callbacks must not leave the hero's turn held either.
			finishAbility(cast);
			throw failure;
		}
	}

	private void resolveAbilityEffects(final Cast cast) {
		Hero hero = cast.hero;
		Char target = cast.target;
		if (Dungeon.level != cast.level || !hero.isAlive()
				|| !isValidExploredTarget(hero, target) || target.pos != cast.position) {
			finishAbility(cast);
			return;
		}
		if (hero.sprite != null && hero.sprite.parent != null && target instanceof Mob) {
			AttackIndicator.target(target);
		}
		ArrayList<Integer> destinations = legalKnockbackCells(target);
		boolean hit;
		abilityMaxDamage = destinations.isEmpty();
		try {
			// Use the normal attack pipeline so talents, enchantments and on-hit hooks survive.
			DamageTag[] tags = abilityMaxDamage
					? new DamageTag[]{DamageTag.PHYSICAL, DamageTag.MELEE, DamageTag.NO_ARMOR, DamageTag.UNAVOIDABLE}
					: new DamageTag[]{DamageTag.PHYSICAL, DamageTag.MELEE};
			hit = hero.attack(target, 1f, 0f, Char.INFINITE_ACCURACY, tags);
		} finally {
			abilityMaxDamage = false;
		}
		if (hit && !target.isAlive()) onAbilityKill(hero, target);
		if (!hit || !target.isAlive() || !isHostile(target, hero) || destinations.isEmpty()
				|| target.pos != cast.position || Dungeon.level != cast.level) {
			finishAbility(cast);
			return;
		}
		// Effects from enchantments may have changed the occupancy since the attack.
		destinations = legalKnockbackCells(target);
		if (destinations.isEmpty() || Pushing.pushingExistsForChar(target)) {
			finishAbility(cast);
			return;
		}
		int destination = Random.element(destinations);
		int oldPosition = target.pos;
		target.pos = destination;
		if (cast.level.map[oldPosition] == Terrain.OPEN_DOOR) Door.leave(oldPosition);
		cast.level.occupyCell(target);
		if (Game.instance != null && Game.scene() instanceof GameScene) {
			Dungeon.observe();
			GameScene.updateFog();
		}
		if (target.sprite != null && target.sprite.parent != null && target.isAlive()) {
			new Pushing(target, oldPosition, destination, () -> finishAbility(cast)).startImmediately();
		} else {
			if (target.sprite != null) target.sprite.place(target.pos);
			finishAbility(cast);
		}
	}

	private void finishAbility(Cast cast) {
		if (cast.finished) return;
		cast.finished = true;
		abilityMaxDamage = false;
		activeCast = null;
		normalAttackDistance = -1;
		// Clear the ability weapon and all local state before waking the actor scheduler.
		try {
			Invisibility.dispel();
			cast.hero.spend(Actor.TICK);
			afterAbilityUsed(cast.hero);
		} finally {
			cast.hero.belongings.abilityWeapon = null;
			cast.hero.next();
		}
	}

	boolean validAbilityTarget(Hero hero, Integer cell) {
		return cell != null && Dungeon.level != null
				&& cell >= 0 && cell < Dungeon.level.length()
				&& isValidExploredTarget(hero, Actor.findChar(cell));
	}

	private boolean isValidExploredTarget(Hero hero, Char target) {
		if (hero == null || target == null || target == hero || !target.isAlive()
				|| Dungeon.level == null || !Actor.chars().contains(target) || !isHostile(target, hero)
				|| target.pos < 0 || target.pos >= Dungeon.level.length()) return false;
		boolean visited = Dungeon.level.visited != null && Dungeon.level.visited[target.pos];
		boolean mapped = Dungeon.level.mapped != null && Dungeon.level.mapped[target.pos];
		return visited || mapped;
	}

	private boolean isHostile(Char target, Hero hero) {
		return (target.alignment == Char.Alignment.ENEMY
				|| (target instanceof Mimic && target.alignment == Char.Alignment.NEUTRAL))
				&& !hero.isCharmedBy(target);
	}

	ArrayList<Integer> legalKnockbackCells(Char target) {
		ArrayList<Integer> result = new ArrayList<>();
		if (target == null || Dungeon.level == null || target.rooted
				|| target.properties().contains(Char.Property.IMMOVABLE)) return result;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = target.pos + offset;
			if (cell < 0 || cell >= Dungeon.level.length()
					|| !Dungeon.level.insideMap(cell)
					|| Dungeon.level.distance(target.pos, cell) != 1
					|| Dungeon.level.solid[cell] || Dungeon.level.pit[cell]
					|| (!Dungeon.level.passable[cell] && !Dungeon.level.avoid[cell])
					|| (Char.hasProp(target, Char.Property.LARGE) && !Dungeon.level.openSpace[cell])
					|| Actor.findChar(cell) != null) continue;
			result.add(cell);
		}
		return result;
	}

	private static final class Cast {
		final Hero hero;
		final Char target;
		final Level level;
		final int position;
		boolean resolved;
		boolean finished;

		Cast(Hero hero, Char target, Level level) {
			this.hero = hero;
			this.target = target;
			this.level = level;
			this.position = target.pos;
		}
	}
}
