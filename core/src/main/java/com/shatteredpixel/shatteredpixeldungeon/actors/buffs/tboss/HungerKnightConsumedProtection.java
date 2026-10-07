package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.watabou.utils.Bundle;

/** Internal five-turn protection granted after consuming a non-hero target. */
public class HungerKnightConsumedProtection extends FlavourBuff implements TowerBoss.InternalState {

    private static final String OWNER_ID = "owner_id";
    private int ownerId = -1;

    {
        type = buffType.NEUTRAL;
        announced = false;
        revivePersists = true;
    }

    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public int ownerId() { return ownerId; }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(OWNER_ID, ownerId);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt(OWNER_ID);
    }
}
