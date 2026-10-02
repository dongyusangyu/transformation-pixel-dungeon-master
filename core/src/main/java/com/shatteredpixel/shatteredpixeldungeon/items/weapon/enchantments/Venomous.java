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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PoisonParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** A weapon enchantment which applies delayed, stacking poison. */
public class Venomous extends Weapon.Enchantment {

    private static final ItemSprite.Glowing PURPLE = new ItemSprite.Glowing(0x4400AA);

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
        if (weapon == null || attacker == null || defender == null) {
            return damage;
        }

        int level = Math.max(0, weapon.buffedLvl());
        float procChance = 1 / 3f * procChanceMultiplier(attacker);
        if (procChance(procChance)) {
            float powerMulti = Math.max(1f, procChance);
            Poison poison = defender.buff(Poison.class);
            if (poison == null) {
                poison = Buff.affect(defender, Poison.class);
                if (poison != null) {
                    poison.delay(3f);
                    poison = defender.buff(Poison.class);
                }
            }
            if (poison != null) {
                poison.extend(powerMulti * (level / 2f + 3));
                if (defender.sprite != null) {
                    CellEmitter.center(defender.pos).burst(PoisonParticle.SPLASH, 5);
                }
            }
        }
        return damage;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return PURPLE;
    }
}
