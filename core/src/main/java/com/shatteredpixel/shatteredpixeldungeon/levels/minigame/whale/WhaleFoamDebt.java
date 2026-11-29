package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.watabou.utils.Bundle;

/** One fixed movement surcharge, expiring on the persistent world clock. */
public class WhaleFoamDebt extends Buff {
    private static final String EXPIRES_AT = "expires_at";
    private static final String PENDING = "pending";
    private float expiresAt;
    private boolean pending;

    public void armAt(float worldTime) {
        if (pending && worldTime < expiresAt) return;
        pending = true;
        expiresAt = worldTime + 2f * Actor.TICK;
        spendConstant(2f * Actor.TICK);
    }

    public boolean pendingAt(float worldTime) {
        return pending && worldTime < expiresAt;
    }

    public float consumeForStep(float worldTime, boolean ordinaryStepCompleted) {
        if (!pending) return 0f;
        if (worldTime >= expiresAt) {
            clearDebt();
            return 0f;
        }
        if (!ordinaryStepCompleted) return 0f;
        clearDebt();
        return .5f * Actor.TICK;
    }

    private void clearDebt() {
        pending = false;
        if (target != null) detach();
    }

    @Override public boolean act() {
        if (Actor.absoluteTime() >= expiresAt || !pending) clearDebt();
        else spendConstant(expiresAt - Actor.absoluteTime());
        return true;
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(EXPIRES_AT, expiresAt);
        bundle.put(PENDING, pending);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        expiresAt = bundle.getFloat(EXPIRES_AT);
        pending = bundle.getBoolean(PENDING);
    }
}
