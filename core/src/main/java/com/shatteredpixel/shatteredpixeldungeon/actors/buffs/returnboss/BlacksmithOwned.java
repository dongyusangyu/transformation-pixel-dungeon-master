package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BlacksmithBossMob;
import com.watabou.utils.Bundle;

/** Ownership survives allegiance changes; it is not a combat benefit or debuff. */
public class BlacksmithOwned extends Buff {
    public long encounterId;
    { revivePersists = true; }

    public static long encounterId(Char target) {
        if (target instanceof BlacksmithBossMob) return ((BlacksmithBossMob) target).encounterId;
        BlacksmithOwned marker = target == null ? null : target.buff(BlacksmithOwned.class);
        return marker == null ? 0 : marker.encounterId;
    }

    public static void inherit(Mob successor, long encounterId) {
        if (encounterId == 0) return;
        Buff.affect(successor, BlacksmithOwned.class).encounterId = encounterId;
        successor.EXP = 0;
        successor.maxLvl = -2;
    }

    @Override public boolean attachTo(Char target) {
        if (!super.attachTo(target)) return false;
        if (encounterId != 0 && target instanceof Mob) {
            ((Mob) target).EXP = 0;
            ((Mob) target).maxLvl = -2;
        }
        return true;
    }

    @Override public void detach() {
        // Char removes buffs in attachment order, so the ownership marker may go first.
        if (target != null) for (ChampionEnemy champion : target.buffs(ChampionEnemy.class)) {
            champion.rememberBlacksmithOwnership(this);
        }
        super.detach();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("blacksmith_encounter", encounterId);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        encounterId = bundle.getLong("blacksmith_encounter");
    }
}
