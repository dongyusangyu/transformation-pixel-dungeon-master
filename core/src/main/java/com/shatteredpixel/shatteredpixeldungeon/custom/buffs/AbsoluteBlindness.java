package com.shatteredpixel.shatteredpixeldungeon.custom.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

public class AbsoluteBlindness extends Buff {
    {
        actPriority = VFX_PRIO;
        announced = true;
        type=buffType.NEGATIVE;
        immunities.add(Blindness.class);
    }

    // Time remaining after the next scheduled vision update.
    protected float left=0f;
    private int storedViewDistance;
    @Override
    public boolean act(){
        if (left <= 0) {
            detach();
            return true;
        }
        if(target.viewDistance>0 && storedViewDistance != target.viewDistance){
            storedViewDistance = target.viewDistance;
        }
        target.viewDistance = 0;
        float delay = Math.min(TICK, left);
        left -= delay;
        spend(delay);
        return true;
    }

    private float remainingDuration() {
        return Math.max(0, left + cooldown());
    }

    private void scheduleDuration(float duration) {
        float delay = Math.min(Math.max(0, cooldown()), Math.min(TICK, duration));
        timeToNow();
        spend(delay);
        left = duration - delay;
    }

    @Override
    public void storeInBundle(Bundle b){
        super.storeInBundle(b);
        b.put("stroedVD", storedViewDistance);
        b.put("blindLeft", remainingDuration());
        b.put("blindAfterTick", left);
    }

    @Override
    public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);
        storedViewDistance = b.getInt("stroedVD");
        left = b.getFloat(b.contains("blindAfterTick") ? "blindAfterTick" : "blindLeft");
    }
    //deprecate
    public AbsoluteBlindness storeVD(int vd){
        if(vd>0) {
            storedViewDistance = vd;
        }
        return this;
    }

    public AbsoluteBlindness addLeft(float left){
        scheduleDuration(Math.max(0, remainingDuration() + left));
        return this;
    }

    /** The caller has already applied duration modifiers. */
    public AbsoluteBlindness refresh(float duration) {
        scheduleDuration(Math.max(remainingDuration(), Math.max(0, duration)));
        return this;
    }

    @Override
    public void detach(){
        if (target == null) return;
        if (target.viewDistance == 0) target.viewDistance = storedViewDistance;
        super.detach();
        if (target == Dungeon.hero && Dungeon.level != null) Dungeon.observe();
    }
    @Override
    public int icon(){
        return BuffIndicator.BLINDNESS;
    }
    @Override
    public void tintIcon(Image icon){
        icon.hardlight(0x3366D4);
    }

    @Override
    public String toString() {
        return M.L(this, "name");
    }

    @Override
    public String heroMessage() {
        return M.L(this, "heromsg");
    }

    @Override
    public String desc() {
        return M.L(this, "desc",Float.toString(remainingDuration()));
    }
}
