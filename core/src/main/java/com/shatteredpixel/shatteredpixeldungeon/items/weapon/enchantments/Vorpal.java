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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** A weapon enchantment which converts one physical attack into non-stacking bleed. */
public class Vorpal extends Weapon.Enchantment {

    private static final ItemSprite.Glowing RED = new ItemSprite.Glowing(0xAA6666);

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
        if (attacker == null || defender == null || defender.isImmune(Bleeding.class)) {
            return damage;
        }

        float procChance = 1 / 4f * procChanceMultiplier(attacker);
        if (procChance(procChance)) {
            VorpalTracker tracker = Buff.affect(attacker, VorpalTracker.class);
            if (tracker != null) {
                tracker.targetId = defender.id();
                tracker.powerMulti = Math.max(1f, procChance);
            }
        }
        return damage;
    }

    /**
     * A short-lived marker consumed by the main physical attack damage path.
     * Target matching prevents an unrelated hit from consuming the marker.
     */
    public static class VorpalTracker extends Buff {
        {
            actPriority = Actor.VFX_PRIO;
        }

        public float powerMulti = 1f;
        public int targetId = -1;

        public boolean matches(Char source, Char defender, DamageTag... tags) {
            if (target != source || defender == null || defender.id() != targetId) {
                return false;
            }
            java.util.EnumSet<DamageTag> tagSet = DamageTag.of(tags);
            return DamageTag.physicalDelivery(tagSet) != DamageTag.Delivery.NONE
                    && !tagSet.contains(DamageTag.BLEEDING);
        }

        @Override
        public boolean act() {
            detach();
            return true;
        }
    }

    /** Applies the converted bleed while preserving this fork's existing damage pipeline. */
    public static boolean convertDamage(Char defender, VorpalTracker tracker, int damage) {
        return convertDamage(defender, tracker, damage, damage);
    }

    /**
     * Applies the converted bleed using the original hit for its strength and
     * a post-mitigation value to decide whether the hit would have been lethal.
     */
    public static boolean convertDamage(
            Char defender, VorpalTracker tracker, int damage, int damageForLethalCheck) {
        if (defender == null || tracker == null || defender.isImmune(Bleeding.class)) {
            return false;
        }
        if (damageForLethalCheck > defender.HP + defender.shielding()) {
            return false;
        }
        Bleeding bleeding = defender.buff(Bleeding.class);
        if (bleeding == null) {
            bleeding = new Bleeding();
        }
        bleeding.announced = false;
        bleeding.set(tracker.powerMulti * (2f + damage / 2f), Vorpal.class);
        if (bleeding.target == null) {
            bleeding.attachTo(defender);
        }
        if (defender.sprite != null) {
            defender.sprite.showStatus(CharSprite.WARNING,
                    Messages.titleCase(bleeding.name()) + " " + Math.round(bleeding.level()));
        }
        return bleeding.target == defender;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return RED;
    }
}
