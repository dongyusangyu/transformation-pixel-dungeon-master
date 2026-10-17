package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

/** Independent, non-decaying shielding. ShieldBuff handles absorption and persistence. */
public class ChaosShield extends ShieldBuff {
    @Override public void setShield(int shield) {
        incShield(Math.max(0, shield) - shielding());
    }

    @Override public boolean act() {
        spend(TICK);
        return true;
    }
}
