/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** A weapon enchantment which frightens enemies that can witness the attack. */
public class Eldritch extends Weapon.Enchantment {

    private static final ItemSprite.Glowing GREY = new ItemSprite.Glowing(0x222222);

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
        if (weapon == null || attacker == null || defender == null) {
            return damage;
        }

        int level = Math.max(0, weapon.buffedLvl());
        float procChance = baseProcChance(level) * procChanceMultiplier(attacker);
        if (procChance(procChance)) {
            float powerMulti = Math.max(1f, procChance);
            for (Char ch : Actor.chars()) {
                if (ch == attacker || ch == defender || ch.alignment == attacker.alignment
                        || !canSeeAttack(ch, attacker, defender)) {
                    continue;
                }
                if (ch == Dungeon.hero) {
                    //The witness is the hero; do not apply the effect to the primary target.
                    Buff.affect(ch, Vertigo.class, 5f);
                } else {
                    Terror terror = Buff.affect(ch, Terror.class, powerMulti * 5f);
                    if (terror != null) {
                        terror.object = attacker.id();
                    }
                }
            }
            if (attacker.sprite != null) {
                new Flare(5, 24).color(0xFF0000, true).show(attacker.sprite, 1f);
            }
        }
        return damage;
    }

	public static float baseProcChance(int level) {
		level = Math.max(0, level);
		return (level + 1f) / (level + 4f);
	}

    private static boolean canSeeAttack(Char witness, Char attacker, Char defender) {
        if (witness.fieldOfView == null || attacker.pos < 0 || defender.pos < 0
                || attacker.pos >= witness.fieldOfView.length
                || defender.pos >= witness.fieldOfView.length) {
            return false;
        }
        return witness.fieldOfView[attacker.pos] || witness.fieldOfView[defender.pos];
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return GREY;
    }
}
