package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.EnumSet;

public class ChaosNegativeTalent extends FlavourBuff {
    { type = buffType.NEGATIVE; }
    private Talent talent;

    // Query-time effects only. Creation/upgrade effects and HP/FOV initialization
    // talents are excluded so expiration never leaves permanent changes behind.
    private static final EnumSet<Talent> REVERSIBLE = EnumSet.of(
            Talent.MALNUTRITION, Talent.MYOPIA, Talent.LAND_SWIMMING,
            Talent.LIFE_SPORT, Talent.WEAKEN_CHALICE, Talent.PHOTOPHOBY,
            Talent.OUTCONTROL_MAGIC, Talent.WINTER_SWIMMING, Talent.FIRE_WOOD,
            Talent.UNBEAR_HUNGER, Talent.VIP_MEAL, Talent.WASH_HAND,
            Talent.FULLFIGHTING, Talent.HAND_SLIP, Talent.HUNGRY_GHOST,
            Talent.UNABLE_REST, Talent.STEAM_BEAN, Talent.SHELL_CRY);

    public void choose() {
        ArrayList<Talent> pool = new ArrayList<>(
                Talent.talentsByTierAndType(0, Talent.TalentType.NEGATIVE));
        pool.retainAll(REVERSIBLE);
        talent = Random.element(pool);
        if (talent != null) {
            GLog.n(Messages.get(this, "gained", talent.title()));
        }
        BuffIndicator.refreshHero();
    }
    public boolean matches(Talent queried) { return talent == queried; }
    @Override public int icon() { return BuffIndicator.NEGATIVE_TALENT; }
    @Override public float iconFadePercent() {
        return Math.max(0, (200 - visualcooldown()) / 200);
    }
    @Override public String desc() {
        return Messages.get(this, "desc", talent == null ? "" : talent.title(), dispTurns())
                + (talent == null ? "" : "\n\n" + talent.desc());
    }
    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (talent != null) bundle.put("talent", talent.name());
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        try { talent = Talent.valueOf(bundle.getString("talent")); }
        catch (IllegalArgumentException e) { talent = null; }
    }
}
