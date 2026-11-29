package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.DeepSeekWhale;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

/** The whale's persistent charge clock and its entry in the native boss buff display. */
public final class WhaleComputeBuff extends Buff {
    // Settle equal timestamps before the hero or boss can act on stale stats.
    { actPriority = HERO_PRIO + 1; }

    /** Also called at exact action boundaries, which can fall between the periodic ticks. */
    public void settle() {
        if (target instanceof DeepSeekWhale) ((DeepSeekWhale) target).syncComputeFromBuff();
    }

    @Override public boolean act() {
        settle();
        spendConstant(TICK);
        return true;
    }

    @Override public int icon() {
        return BuffIndicator.RECHARGING;
    }

    @Override public String iconTextDisplay() {
        return Integer.toString(currentCompute());
    }

    @Override public float iconFadePercent() {
        return (WhaleCombat.MAX_COMPUTE - currentCompute()) / (float) WhaleCombat.MAX_COMPUTE;
    }

    @Override public boolean showIconFadeWithText() {
        return true;
    }

    private int currentCompute() {
        return target instanceof DeepSeekWhale ? ((DeepSeekWhale) target).compute() : 0;
    }

    @Override public void tintIcon(Image icon) {
        if (target instanceof DeepSeekWhale && ((DeepSeekWhale) target).throttled()) {
            icon.tint(0x353535, 0.94f);
        } else {
            // Add blue to the yellow source glyph rather than multiplying away its brightness.
            icon.tint(0x268BFF, 0.78f);
        }
    }

    @Override public String desc() {
        DeepSeekWhale boss = target instanceof DeepSeekWhale ? (DeepSeekWhale) target : null;
        String mode = boss != null && boss.overclocked() ? "overclocked"
                : boss != null && boss.throttled() ? "throttled" : "normal";
        return Messages.get(this, "desc", currentCompute(), Messages.get(this, mode));
    }
}
