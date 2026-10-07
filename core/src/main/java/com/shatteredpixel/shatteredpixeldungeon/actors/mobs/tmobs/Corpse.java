/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.CorpseSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class Corpse extends Mob {
	private static final String TOWER_ATTACKS = "tower_corpse_attacks";
	static final int TOWER_ATTACK_LIFETIME = 50;
	private int towerAttacks;
	private boolean deathRecorded;

	private enum HealingDamage {
		INSTANCE
	}

	{
		spriteClass = CorpseSprite.class;

		HP = HT = 1;
		defenseSkill = 20;

		EXP = 13;
		maxLvl = 30;

		loot = PotionOfToxicGas.class;
		lootChance = 1f / 8f;

		properties.add(Property.UNDEAD);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(5, 20);
	}

	@Override
	public int attackSkill(Char target) {
		return 40;
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public void damage(int damage, Object source, DamageTag... damageTags) {
		// Ordinary damage cannot harm a corpse.
	}

	@Override
	public int heal(int amount, boolean visual) {
		if (amount > 0 && isAlive()) {
			super.damage(amount, HealingDamage.INSTANCE,
					DamageTag.UNAVOIDABLE, DamageTag.NO_ARMOR);
		}
		return 0;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (!deathRecorded && !isAlive()) {
			deathRecorded = true;
			Badges.validateCorpseSlain();
		}
	}

	@Override
    protected void completePhysicalAttack(Char target, boolean hit) {
        super.completePhysicalAttack(target, hit);
        if (TowerBoss.towerRulesActive() && target != null && isAlive()) {
            towerAttacks = Math.min(TOWER_ATTACK_LIFETIME, towerAttacks + 1);
		}
	}

    @Override
    protected boolean doAttack(Char target) {
        boolean completed = super.doAttack(target);
        if (completed) finishTowerAttack();
        return completed;
    }

    @Override
    public void onAttackComplete() {
        super.onAttackComplete();
        finishTowerAttack();
    }

    private void finishTowerAttack() {
        if (TowerBoss.towerRulesActive() && isAlive()
                && attacksUntilTowerExpiry(towerAttacks) == 0) die(null);
    }

	static int attacksUntilTowerExpiry(int attacks) {
		return Math.max(0, TOWER_ATTACK_LIFETIME - attacks);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TOWER_ATTACKS, towerAttacks);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		towerAttacks = Math.max(0, Math.min(TOWER_ATTACK_LIFETIME,
				bundle.getInt(TOWER_ATTACKS)));
	}

}
