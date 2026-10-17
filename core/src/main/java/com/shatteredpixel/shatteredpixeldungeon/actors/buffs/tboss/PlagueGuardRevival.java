package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PlagueGuard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** Encounter-owned countdown for a plague guard's next revival. */
public class PlagueGuardRevival extends Buff {

    private static final String REMAINING = "remaining";
    private float remaining;

    {
        type = buffType.NEUTRAL;
        announced = false;
    }

    public static void begin(PlagueGuard guard, int turns) {
        begin(guard, turns, TowerBoss.towerRulesActive() ? TICK : 0);
    }

    public static void begin(PlagueGuard guard, int turns, float firstDelay) {
        PlagueGuardRevival revival = Buff.affect(guard, PlagueGuardRevival.class);
        if (revival != null) {
            revival.remaining = Math.max(1, turns);
            revival.spend(Math.max(0, firstDelay));
        }
    }

    int remainingTurns() {
        return Math.max(0, (int) Math.ceil(remaining));
    }

    @Override
    public boolean act() {
        if (!(target instanceof PlagueGuard) || !((PlagueGuard) target).recovering()) {
            detach();
            return true;
        }
        remaining = Math.max(0, remaining - TICK);
        if (remaining <= 0) {
            ((PlagueGuard) target).finishTimedRevival();
            detach();
        } else {
            spend(TICK);
        }
        return true;
    }

    @Override public int icon() { return BuffIndicator.TIME; }

    @Override public void tintIcon(Image icon) { icon.hardlight(0x587B32); }

    @Override
    public String iconTextDisplay() {
        return Integer.toString(remainingTurns());
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", remainingTurns());
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(REMAINING, remaining);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        remaining = Math.max(0, bundle.getFloat(REMAINING));
    }
}
