package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;

/** Temporary strength loss from the Pestilence Knight's miasma. */
public class PlagueFrailty extends FlavourBuff {
    {
        type = buffType.NEGATIVE;
        announced = true;
    }

    public static int strengthPenaltyForStacks(int stacks) {
        return Math.max(0, Math.min(Infection.MAX_STACKS, stacks));
    }

    public static int strengthPenalty(Char target) {
        return target == null || target.buff(PlagueFrailty.class) == null
                ? 0 : strengthPenaltyForStacks(Infection.stacks(target));
    }

    @Override public int icon() { return BuffIndicator.WEAKNESS; }

    @Override
    public String desc() {
        return Messages.get(this, "desc", strengthPenalty(target), dispTurns());
    }
}
