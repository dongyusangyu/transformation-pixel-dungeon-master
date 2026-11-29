package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** A tower minion that commits to its predicted landing before pouncing. */
public class EnticedRipperDemon extends RipperDemon {

    private static final String LEAP_READY_AT = "enticed_leap_ready_at";
    private float leapReadyAt;

    {
        HP = HT = 200;
        defenseSkill = 30;
        viewDistance = 8;
        baseSpeed = 2f;
        EXP = 0;
        state = HUNTING;
        properties.add(Property.MINIBOSS);
        properties.add(Property.BOSS_MINION);
        properties.add(Property.UNSLEEP);
    }

    @Override public int attackSkill(Char target) {
        return 50;
    }

    @Override public int drRoll() {
        return 0;
    }

    @Override public void rollToDropLoot() {
        // Summoned minions do not generate standard loot or bonus rolls.
    }

    @Override protected boolean leapReady(Char target) {
        return Actor.absoluteTime() >= leapReadyAt && !canAttack(target) && !isCharmedBy(target);
    }

    @Override protected boolean cancelLeapWhenTurnSkipped() {
        return true;
    }

    @Override protected int predictLeapTarget(Char target) {
        return EnticedTargetMotion.project(previousLeapTargetPosition(target), target.pos);
    }

    @Override protected boolean canLeapTo(int cell) {
        return super.canLeapTo(cell) && !Dungeon.level.solid[cell];
    }

    @Override protected int resolveLeapLanding(int warnedCell) {
        // If terrain changes in the warning interval, don't hit an unmarked square.
        return canLeapTo(warnedCell) ? warnedCell : -1;
    }

    @Override protected float spendLeapWarning(Char target) {
        spendConstant(TICK);
        return TICK;
    }

    @Override protected void onLeapExecution() {
        leapReadyAt = Actor.absoluteTime() + Random.NormalIntRange(2, 4) * TICK;
        spendConstant(TICK);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LEAP_READY_AT, leapReadyAt);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        leapReadyAt = bundle.getFloat(LEAP_READY_AT);
    }
}
