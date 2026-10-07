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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WeaponSpecialAction;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Tier-six Jianmu-core staff. Casting prepares extra reach for one normal
 * attack; the Duelist technique independently attacks an explored enemy.
 */
public class DivineWoodStaff extends MeleeWeapon implements WeaponSpecialAction {

	public static final int TIER = 6;
	public static final float ACCURACY = 1f;
	public static final float DELAY = 1f;
	public static final int RANGE = 2;
	public static final String AC_CAST = "CAST";
	private static final int ABILITY_CHARGE_COST = 1;

	private transient boolean abilityMaxDamage;
	private transient Cast activeCast;
	private transient int displayedRange = -1;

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

	@Override
	public void activate(Char owner) {
		super.activate(owner);
		if (owner instanceof Hero) WoodPower.sync((Hero) owner);
	}

	@Override
	public String specialActionId() {
		return AC_CAST;
	}

	@Override
	public boolean specialActionAvailable(Hero hero) {
		if (hero == null || !hero.isAlive() || activeCast != null) return false;
		int range = accumulatedRange(hero);
		if (displayedRange != range) {
			displayedRange = range;
			ActionIndicator1.refresh();
		}
		return true;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (hero != null && hero.belongings.weapon() == this && specialActionAvailable(hero)) {
			actions.add(AC_CAST);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		return AC_CAST.equals(action) ? Messages.get(this, "cast_name") : super.actionName(action, hero);
	}

	@Override
	public Visual secondaryVisual() {
		Hero hero = Dungeon.hero;
		BitmapText range = new BitmapText(PixelScene.pixelFont);
		range.text(Integer.toString(hero == null ? RANGE : accumulatedRange(hero)));
		range.hardlight(rangeColor(Dungeon.hero == null ? RANGE : accumulatedRange(Dungeon.hero)));
		range.measure();
		return range;
	}

	@Override
	public int indicatorColor() {
		return 0x91E159;
	}

	private static int rangeColor(int range) {
		return range < 5 ? 0x00FF00 : range < 10 ? 0xFF8000 : 0xFF0000;
	}

	@Override
	public void execute(Hero hero, String action) {
		if (!AC_CAST.equals(action)) {
			super.execute(hero, action);
			return;
		}
		usesTargeting = false;
		if (hero == null || !hero.ready || hero.belongings.weapon() != this
				|| !specialActionAvailable(hero)) return;
		if (!hasEnoughStrength(hero)) {
			GLog.w(Messages.get(WeaponSpecialAction.class, "insufficient_strength"));
			return;
		}
		super.execute(hero, action);
		WoodPower power = Buff.affect(hero, WoodPower.class);
		if (power.target != hero) return;
		if (power.extraDistance >= WoodPower.MAX_EXTRA_DISTANCE) {
			power.charge(this);
			GLog.w(Messages.get(this, "growth_max"));
		} else {
			power.charge(this);
			GLog.i(Messages.get(this, "growth"));
		}
		// Preparation is a separate paid action, never a query of Hero.attackDelay().
		hero.busy();
		hero.spendConstant(Actor.TICK);
		try {
			final CharSprite sprite = hero.sprite;
			if (sprite != null && sprite.parent != null) {
				// The cosmetic callback must not complete a later hero action.
				sprite.operate(hero.pos, sprite::finishOperateAnimation);
			}
		} finally {
			hero.next();
			BuffIndicator.refreshHero();
			ActionIndicator1.refresh();
		}
	}

	private WoodPower power(Hero hero) {
		WoodPower power = hero.buff(WoodPower.class);
		return hero.belongings.weapon() == this && power != null && power.source == this ? power : null;
	}

	private int accumulatedRange(Hero hero) {
		WoodPower power = power(hero);
		return super.reachFactor(hero) + (power == null ? 0 : power.extraDistance);
	}

	private boolean usesPower(Hero hero) {
		return hero.belongings.attackingWeapon() == this && hero.belongings.abilityWeapon == null
				&& activeCast == null && !hero.isCheckingAbilityRange()
				&& !RingOfForce.fightingUnarmed(hero) && power(hero) != null;
	}

	@Override
	public int reachFactor(Char owner) {
		return owner instanceof Hero && usesPower((Hero) owner)
				? accumulatedRange((Hero) owner) : super.reachFactor(owner);
	}

	@Override
	public boolean canReach(Char owner, int target) {
		return canReach(owner, target, 0);
	}

	@Override
	public boolean canReach(Char owner, int target, int extraReach) {
		if (Dungeon.level == null || target < 0 || target >= Dungeon.level.length()) return false;
		if (!(owner instanceof Hero) || !usesPower((Hero) owner)) {
			return super.canReach(owner, target, extraReach);
		}
		if (owner.pos == target || Dungeon.level.heroFOV == null
				|| !Dungeon.level.heroFOV[target]
				|| Dungeon.level.distance(owner.pos, target) > reachFactor(owner) + extraReach) return false;
		Char enemy = Actor.findChar(target);
		return enemy != null && enemy.isAlive() && enemy.invisible == 0 && isHostile(enemy, (Hero) owner);
	}



	@Override
	public String defaultAction() {
		return canUseWeaponAbilityAction(Dungeon.hero) ? AC_ABILITY : defaultAction;
	}

	@Override
	public void afterHeroAttack(Hero hero, Char target, boolean hit) {
		if (target != null && hero.isResolvingAttackAction() && usesPower(hero)) {
			power(hero).detach();
		}
	}

	@Override
	public boolean guaranteesHit(Hero hero, Char target) {
		return activeCast != null && !activeCast.finished
				&& activeCast.hero == hero && activeCast.target == target;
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

	public static class WoodPower extends FlavourBuff {
		public static final int MAX_EXTRA_DISTANCE = 15;
		public static final float DURATION = 3f;
		private static final String EXTRA_DISTANCE = "extra_distance";
		private static final String INITIAL_DURATION = "initial_duration";
		private int extraDistance;
		private float initialDuration = DURATION;
		private transient DivineWoodStaff source;

		{
			type = buffType.POSITIVE;
		}

		private void charge(DivineWoodStaff staff) {
			if (source != null && source != staff) extraDistance = 0;
			source = staff;
			extraDistance = Math.min(MAX_EXTRA_DISTANCE, extraDistance + 1);
			initialDuration = BronzeWatch.adjustDuration(target, DURATION) * target.resist(getClass());
			timeToNow();
			spend(initialDuration);
		}

		public static void sync(Hero hero) {
			if (hero == null || hero.belongings == null) return;
			WoodPower power = hero.buff(WoodPower.class);
			if (power == null) return;
			if (!(hero.belongings.weapon instanceof DivineWoodStaff)) {
				power.detach();
			} else if (power.source == null) {
				// Buffs are restored before belongings; bind after the main hand is loaded.
				power.source = (DivineWoodStaff) hero.belongings.weapon;
			} else if (power.source != hero.belongings.weapon) {
				power.detach();
			}
			ActionIndicator1.refresh();
		}

		@Override
		public int icon() {
			return BuffIndicator.DIVINEWOOD;
		}

		@Override
		public void tintIcon(Image icon) {
			int range = source != null && target instanceof Hero
					? source.accumulatedRange((Hero) target) : RANGE + extraDistance;
			icon.hardlight(rangeColor(range));
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0f, Math.min(1f, 1f - visualcooldown() / initialDuration));
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", extraDistance, dispTurns());
		}

		@Override
		public void detach() {
			if (target != null) super.detach();
			BuffIndicator.refreshHero();
			ActionIndicator1.refresh();
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(EXTRA_DISTANCE, extraDistance);
			bundle.put(INITIAL_DURATION, initialDuration);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			extraDistance = Math.max(0, Math.min(MAX_EXTRA_DISTANCE, bundle.getInt(EXTRA_DISTANCE)));
			initialDuration = bundle.getFloat(INITIAL_DURATION);
			if (!(initialDuration > 0f) || Float.isInfinite(initialDuration)) initialDuration = DURATION;
			source = null;
		}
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
