package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElf;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/** Displays the cup reward using the boss's existing encounter clock. */
public class ElfCupEmpowerment extends Buff {
    public static final float DURATION = 5f;
    public static final float SPEED_MULTIPLIER = 2.5f;
    public static final int DAMAGE_CAP = 20;

    { type = buffType.POSITIVE; announced = false; }

    private float remaining() {
        return target instanceof GentlemanElf ? ((GentlemanElf) target).cupBoostRemaining() : 0;
    }

    @Override public boolean act() {
        if (target instanceof GentlemanElf) ((GentlemanElf) target).updateEncounterClock();
        if (target == null || !target.isAlive() || remaining() <= 0) {
            if (target != null) detach();
        } else {
            spend(TICK);
        }
        return true;
    }

    @Override public int icon() { return BuffIndicator.HASTE; }
    @Override public void tintIcon(Image icon) { icon.hardlight(0x6FEA65); }
    @Override public String iconTextDisplay() { return Integer.toString((int) Math.ceil(remaining())); }
    @Override public float iconFadePercent() { return Math.max(0, Math.min(1, 1 - remaining() / DURATION)); }
    @Override public String desc() {
        return Messages.get(this, "desc", SPEED_MULTIPLIER, DAMAGE_CAP, dispTurns(remaining()));
    }
}
