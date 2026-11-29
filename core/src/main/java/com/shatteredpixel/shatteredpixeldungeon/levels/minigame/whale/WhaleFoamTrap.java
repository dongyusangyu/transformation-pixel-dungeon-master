package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;

/** Training-only trap; native Trap.trigger must never award bestiary or Reason effects. */
public final class WhaleFoamTrap extends Trap {
    public static final boolean GENERATION_CAN_BE_HIDDEN = false;

    public WhaleFoamTrap() {
        color = WHITE;
        shape = WAVES;
        visible = true;
        canBeHidden = false;
    }

    @Override public WhaleFoamTrap set(int pos) {
        super.set(pos);
        return this;
    }

    @Override public boolean triggersOnEntry() { return false; }
    @Override public void trigger() { } // Only the explicit ordinary-step entrance may activate it.
    @Override public void activate() { }

    /** Native movement entrance: no effect unless the live arena admits this participant. */
    public static float onLiveOrdinaryStep(Char actor, int from, boolean wasFlying) {
        if (!(Dungeon.level instanceof WhaleArenaLevel)) return 0f;
        WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
        return arena.encounterActive() && arena.isRegisteredParticipant(actor)
                ? onOrdinaryStep(actor, from, actor.pos, wasFlying, true) : 0f;
    }

    /** Called after actual ordinary movement, before the movement's time is spent. */
    public static float onOrdinaryStep(Char actor, int from, int actualTo,
                                       boolean wasFlying, boolean registered) {
        if (!(Dungeon.level instanceof WhaleArenaLevel) || !registered || actor == null
                || wasFlying || actor.flying || from == actualTo || actor.pos != actualTo
                || !Dungeon.level.adjacent(from, actualTo)) return 0f;

        float now = Actor.absoluteTime();
        WhaleFoamDebt debt = actor.buff(WhaleFoamDebt.class);
        boolean hadDebt = debt != null && debt.pendingAt(now);
        float surcharge = debt == null ? 0f : debt.consumeForStep(now, true);

        Trap destination = Dungeon.level.traps.get(actualTo);
        if (destination instanceof WhaleFoamTrap && destination.active) {
            destination.disarm();
            if (Dungeon.level == arenaFor(actor)) WhaleTelegraph.trapSplash(Dungeon.level, actualTo);
            if (!hadDebt) Buff.affect(actor, WhaleFoamDebt.class).armAt(now);
        }
        return surcharge;
    }

    private static WhaleArenaLevel arenaFor(Char actor) {
        WhaleArenaLevel level = (WhaleArenaLevel) Dungeon.level;
        return level.encounterActive() && level.isRegisteredParticipant(actor) ? level : null;
    }

    /** The Level action entrance performs the one-TICK spend after this succeeds. */
    public boolean tryDisarmAdjacent(Char actor, boolean registered) {
        if (!(Dungeon.level instanceof WhaleArenaLevel) || !registered || !active
                || actor == null || actor.flying || !Dungeon.level.adjacent(actor.pos, pos)) return false;
        disarm();
        return true;
    }
}
