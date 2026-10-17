package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class ChaosMagicFury extends FlavourBuff {
    { type = buffType.NEGATIVE; }
    private boolean pending;
    private static boolean applyingCurse;

    public static void onCompletedAttack(Char attacker, Char defender) {
        if (defender != null) onCompletedCast(attacker, defender.pos);
    }

    public static void onCompletedCast(Char caster, int targetCell) {
        if (applyingCurse || caster == null || !caster.isAlive()
                || Dungeon.hero == null || Dungeon.level == null) return;
        ChaosMagicFury fury = caster.buff(ChaosMagicFury.class);
        if (fury == null || fury.pending || targetCell < 0
                || targetCell >= Dungeon.level.length()) return;
        fury.pending = true;
        Level level = Dungeon.level;
        // Coalesce all hits in this action, then resolve before the next actor.
        // No animation callback and no additional next()/spend() are involved.
        Actor.add(new Actor() {
            { actPriority = VFX_PRIO; }
            @Override protected boolean act() {
                Actor.remove(this);
                fury.pending = false;
                if (Dungeon.level != level || Dungeon.hero == null
                        || !Dungeon.hero.isAlive() || !caster.isAlive()
                        || caster.buff(ChaosMagicFury.class) != fury) return true;
                if (Random.Int(2) == 0) {
                    applyingCurse = true;
                    try { CursedWand.additionalChaosEffect(caster, targetCell); }
                    finally { applyingCurse = false; }
                }
                return true;
            }
        });
    }

    @Override public int icon() { return BuffIndicator.VERTIGO; }
    @Override public void tintIcon(Image icon) { icon.hardlight(0.706f, 0.498f, 0.996f); }
    @Override public float iconFadePercent() {
        return Math.max(0, (50 - visualcooldown()) / 50);
    }
}
