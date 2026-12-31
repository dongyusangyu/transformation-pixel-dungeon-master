package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;

/** The encounter owns all changes to this persistent status, including removal. */
public class MeditationKarma extends Buff {
    private static final int FULL_ICON_STACKS = 100;

    private int ownerId;
    private int stacks;

    {
        type = buffType.NEGATIVE;
        revivePersists = true;
    }

    public int ownerId() { return ownerId; }
    public int stacks() { return stacks; }
    public boolean exceedsWarningThreshold() { return stacks > FULL_ICON_STACKS; }

    public void setStacks(int ownerId, int stacks) {
        boolean wasAboveThreshold = exceedsWarningThreshold();
        this.ownerId = ownerId;
        this.stacks = Math.max(0, stacks);
        if (!wasAboveThreshold && exceedsWarningThreshold() && target != null && target == Dungeon.hero) {
            // Match the strongest low-health flash without applying damage or interrupting the hero.
            GameScene.flash(0x550000);
        }
        if (this.stacks == 0) super.detach();
        BuffIndicator.refreshHero();
        BuffIndicator.refreshBoss();
    }

    public void clearEncounter() {
        setStacks(ownerId, 0);
    }

    @Override public void detach() {
        if (target == null) return;
        if (target.HP <= 0 || !MeditationEncounter.activeOwner(ownerId)) {
            clearEncounter();
        }
    }

    @Override public int icon() { return stacks > 0 ? BuffIndicator.MEDITATION_KARMA : BuffIndicator.NONE; }
    @Override public float iconFadePercent() {
        return Math.max(0f, (FULL_ICON_STACKS - stacks) / (float) FULL_ICON_STACKS);
    }
    @Override public boolean showIconFadeWithText() { return true; }
    @Override public String iconTextDisplay() { return Integer.toString(stacks); }
    @Override public String desc() { return Messages.get(this, "desc", stacks); }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("owner", ownerId);
        bundle.put("karma", stacks);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt("owner");
        stacks = Math.max(0, bundle.getInt("karma"));
    }
}
