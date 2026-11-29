package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** Applied only to continuous charge increments, never armor or immediate charge. */
public class MagicDisruption extends FlavourBuff {
    private long encounterId;
    { type = buffType.NEGATIVE; }
    public long encounterId() { return encounterId; }
    public static MagicDisruption apply(Char target, long id, float duration) {
        MagicDisruption old = target.buff(MagicDisruption.class);
        if (old != null && old.encounterId != id) return old;
        MagicDisruption result = Buff.prolong(target, MagicDisruption.class, duration);
        if (result.target == target) result.encounterId = id;
        return result;
    }
    public static float multiplier(Char target) {
        return target == null || target.buff(MagicDisruption.class) == null
                ? 1f : Math.max(0f, 1f - Radiation.level(target) / 100f);
    }
    @Override public int icon() { return BuffIndicator.RECHARGING; }
    @Override public void tintIcon(Image icon) { icon.hardlight(0xCC6622); }
    @Override public String desc() { return Messages.get(this, "desc", Math.round(multiplier(target) * 100), dispTurns()); }
    @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("encounter_id", encounterId); }
    @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); encounterId = b.getLong("encounter_id"); }
}
