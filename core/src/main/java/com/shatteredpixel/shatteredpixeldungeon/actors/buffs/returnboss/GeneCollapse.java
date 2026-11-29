package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** A persistent healing blocker; Radiation alone advances its loss interval. */
public class GeneCollapse extends Buff implements Char.HealingBlocker, Hero.Doom {
    private long encounterId;
    private float remaining = TICK;

    {
        type = buffType.NEUTRAL;
        revivePersists = true;
    }

    public long encounterId() { return encounterId; }
    public float remaining() { return remaining; }
    public static int loss(int maxHp) { return (int)Math.max(1L, ((long)Math.max(0, maxHp) * 8 + 99) / 100); }

    static GeneCollapse apply(Char target, long id) {
        GeneCollapse existing = target.buff(GeneCollapse.class);
        if (existing != null) return existing;
        GeneCollapse collapse = new GeneCollapse(); collapse.encounterId = id;
        return collapse.attachTo(target) ? collapse : null;
    }

    void advance(float elapsed) { remaining = Math.max(0, remaining - elapsed); }
    void restartInterval() { remaining = TICK; }
    void resolveDue() {
        if (remaining > .0001f || Radiation.timePaused(target)) return;
        remaining = TICK;
        target.loseHealth(loss(target.HT), this);
    }

    @Override public boolean blocksIncomingHealing() { return true; }
    @Override public int icon() { return BuffIndicator.CORRUPT; }
    @Override public void tintIcon(Image icon) { icon.hardlight(0xCC2222); }
    @Override public String iconTextDisplay() { return Integer.toString(loss(target == null ? 0 : target.HT)); }
    @Override public String desc() { return Messages.get(this, "desc", loss(target.HT), dispTurns(remaining)); }
    @Override public void onDeath() {
        // Hero.die invokes Doom before the unblessed selection as well as at final death.
        if (WndResurrect.instance == null && Dungeon.fail(this)) GLog.n(Messages.get(this, "ondeath"));
    }

    @Override public void storeInBundle(Bundle b) {
        Radiation radiation = target == null ? null : target.buff(Radiation.class);
        if (radiation != null) radiation.synchronizeTimers();
        super.storeInBundle(b); b.put("encounter_id", encounterId); b.put("loss_left", remaining);
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); encounterId = b.getLong("encounter_id");
        remaining = b.contains("loss_left") ? Math.max(0, b.getFloat("loss_left")) : TICK;
    }
}
