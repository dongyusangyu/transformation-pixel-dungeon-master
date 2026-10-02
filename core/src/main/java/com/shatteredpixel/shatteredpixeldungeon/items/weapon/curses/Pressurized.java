/*
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GeyserTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** A curse which creates a water geyser and pushes characters away. */
public class Pressurized extends Weapon.Enchantment {

    private static final ItemSprite.Glowing BLACK = new ItemSprite.Glowing(0x000000);

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
        if (attacker == null || defender == null || Dungeon.level == null) {
            return damage;
        }

        float procChance = 1 / 8f * procChanceMultiplier(attacker);
        if (procChance(procChance)) {
            GeyserTrap geyser = new GeyserTrap();
            geyser.pos = defender.pos;
            if (weapon instanceof MeleeWeapon) {
                Ballistica aim = new Ballistica(attacker.pos, defender.pos, Ballistica.STOP_TARGET);
                if (aim.path != null && aim.path.size() > aim.dist + 1) {
                    geyser.centerKnockBackDirection = aim.path.get(aim.dist + 1);
                }
            }
            geyser.source = this;
            geyser.activate();
        }
        return damage;
    }

    @Override
    public boolean curse() {
        return true;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return BLACK;
    }
}
