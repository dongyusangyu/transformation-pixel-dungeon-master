package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class PositiveBuffProhibition extends FlavourBuff {
    private static final String REMAINING_AFTER_TICK = "prohibition_remaining_after_tick";
    private static final String TICK_DELAY = "prohibition_tick_delay";

    // Actor.time schedules the next scan, while cooldown() still exposes the full duration.
    private float remainingAfterTick;
    private float tickDelay;
    private boolean legacySave;

    {
        type = buffType.NEUTRAL;
        announced = true;
    }

    @Override
    public int icon() {
        return BuffIndicator.DEGRADE;
    }

    @Override
    public void tintIcon(Image icon) {
        super.tintIcon(icon);
        icon.hardlight(0f, 1f, 0f);
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc", dispTurns());
    }

    @Override
    public boolean attachTo(Char target) {
        if (!super.attachTo(target)) {
            return false;
        }
        if (legacySave) {
            scheduleDuration(Math.max(0, cooldown()));
            legacySave = false;
        }
        if (!timeStopped()) {
            clearPositives();
        }
        return true;
    }

    private boolean timeStopped() {
        return target != null && (target.buff(TimekeepersHourglass.timeFreeze.class) != null
                || target.buff(Swiftthistle.TimeBubble.class) != null);
    }

    private void clearPositives() {
        for (Buff b : target.buffs()) {
            if (b.type == buffType.POSITIVE && !b.revivePersists) {
                b.detach();
            }
        }
    }

    @Override
    public boolean act() {
        if (timeStopped()) {
            // Do not consume the elapsed scan interval while the target's time is stopped.
            remainingAfterTick += tickDelay;
        } else {
            clearPositives();
            if (remainingAfterTick <= 0) {
                detach();
                return true;
            }
        }
        tickDelay = remainingAfterTick > 0 ? Math.min(TICK, remainingAfterTick) : TICK;
        remainingAfterTick -= tickDelay;
        super.spend(tickDelay);
        return true;
    }

    @Override
    public float cooldown() {
        return remainingAfterTick + super.cooldown();
    }

    @Override
    protected void spend(float time) {
        // Keep legacy Buff.affect additive; radiation uses Buff.prolong for a max refresh.
        scheduleDuration(Math.max(0, Math.max(0, cooldown()) + time));
    }

    @Override
    protected void postpone(float time) {
        scheduleDuration(Math.max(0, Math.max(cooldown(), time)));
    }

    private void scheduleDuration(float duration) {
        float delay = Math.min(Math.max(0, super.cooldown()), Math.min(TICK, duration));
        super.timeToNow();
        super.spend(delay);
        remainingAfterTick = duration - delay;
        tickDelay = delay;
    }

    @Override
    public void timeToNow() {
        super.timeToNow();
        remainingAfterTick = 0;
        tickDelay = 0;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(REMAINING_AFTER_TICK, remainingAfterTick);
        bundle.put(TICK_DELAY, tickDelay);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        remainingAfterTick = bundle.getFloat(REMAINING_AFTER_TICK);
        tickDelay = bundle.getFloat(TICK_DELAY);
        legacySave = !bundle.contains(REMAINING_AFTER_TICK);
    }
}
