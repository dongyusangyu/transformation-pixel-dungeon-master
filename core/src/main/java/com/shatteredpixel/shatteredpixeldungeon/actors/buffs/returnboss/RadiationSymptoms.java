package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.AbsoluteBlindness;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.ConsistBleeding;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.PositiveBuffProhibition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.BronzeWatch;

/** Exact original classes are required: Char.buff(Class) deliberately does not match subclasses. */
public final class RadiationSymptoms {
    private RadiationSymptoms() { }

    public static void apply(Char target, int tier, int choice, long encounterId) {
        if (target == null || tier < 0 || tier > 2 || choice < 0 || choice > 2) return;
        if (tier == 0) {
            if (choice == 0) Buff.prolong(target, Daze.class, 5);
            else if (choice == 1) Buff.prolong(target, Weakness.class, 5);
            else Buff.prolong(target, Slow.class, 5);
        } else if (tier == 1) {
            if (choice == 0) Buff.prolong(target, Blindness.class, 5);
            else if (choice == 1) {
                Bleeding bleeding = Buff.affect(target, Bleeding.class);
                if (bleeding.target == target) bleeding.set(5);
            } else MagicDisruption.apply(target, encounterId, 5);
        } else if (choice == 0) {
            AbsoluteBlindness blindness = Buff.affect(target, AbsoluteBlindness.class);
            if (blindness.target == target) blindness.refresh(
                    BronzeWatch.adjustDuration(target, 3) * target.resist(AbsoluteBlindness.class));
        } else if (choice == 1) {
            ConsistBleeding bleeding = Buff.affect(target, ConsistBleeding.class);
            if (bleeding.target == target) bleeding.refreshRadiation(encounterId,
                    BronzeWatch.adjustDuration(target, 3) * target.resist(ConsistBleeding.class), 4);
        } else {
            Buff.prolong(target, PositiveBuffProhibition.class, 3);
        }
    }
}
