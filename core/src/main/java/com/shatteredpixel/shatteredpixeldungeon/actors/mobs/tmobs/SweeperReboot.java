package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;

/** Persistent, non-occupying reboot of one and only one detached drone. */
public class SweeperReboot extends Actor {
    private Sweeper sweeper;
    private int deathCell;
    private int enemyId = -1;
    private int remainingTurns = 3;
    private boolean consumed;
    private boolean readyAnnounced;

    public SweeperReboot() { actPriority = MOB_PRIO; }
    public SweeperReboot(Sweeper sweeper, int cell, int enemyId) {
        this(); this.sweeper = sweeper; this.deathCell = cell; this.enemyId = enemyId;
    }
    public Sweeper sweeper() { return sweeper; }
    public int remainingTurns() { return remainingTurns; }
    public boolean isPending() { return !consumed && sweeper != null && sweeper.isRebooting(); }

    @Override protected boolean act() {
        if (!isPending()) { cancel(); return true; }
        if (remainingTurns > 0) {
            remainingTurns--;
            if (remainingTurns > 0) Sweeper.announceReboot(sweeper, "rebooting", remainingTurns);
        }
        if (remainingTurns == 0 && tryRestore()) return true;
        if (remainingTurns == 0 && !readyAnnounced) {
            readyAnnounced = Sweeper.announceReboot(sweeper, "reboot_ready");
        }
        GameScene.showSweeperReboot(this);
        spendConstant(TICK);
        return true;
    }

    public boolean tryRestore() {
        if (!isPending() || remainingTurns > 0 || Dungeon.level == null
                || !Dungeon.level.sweeperReboots.contains(this)) return false;
        int cell = usable(deathCell) ? deathCell : -1;
        if (cell == -1) {
            for (int delta : PathFinder.NEIGHBOURS8) {
                int candidate = deathCell + delta;
                if (usable(candidate) && Dungeon.level.adjacent(deathCell, candidate)) { cell = candidate; break; }
            }
        }
        if (cell == -1) return false;
        consumed = true;
        Dungeon.level.sweeperReboots.remove(this);
        sweeper.restoreAfterReboot(cell);
        GameScene.restoreSweeperSprite(sweeper);
        Dungeon.level.mobs.add(sweeper);
        sweeper.queueRebootCountershot(enemyId);
        // The restored drone's own action owns the projectile callback and scheduler pause.
        Actor.add(sweeper);
        Actor.remove(this);
        Sweeper.announceReboot(sweeper, "rebooted");
        return true;
    }
    private boolean usable(int cell) {
        return cell >= 0 && cell < Dungeon.level.length() && !Dungeon.level.solid[cell]
                && (Dungeon.level.passable[cell] || (sweeper.flying && Dungeon.level.avoid[cell]))
                && Actor.findChar(cell) == null;
    }
    public void cancel() {
        consumed = true;
        if (sweeper != null && sweeper.isRebooting() && sweeper.sprite != null) sweeper.sprite.killAndErase();
        if (Dungeon.level != null) Dungeon.level.sweeperReboots.remove(this);
        Actor.remove(this);
    }
    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("sweeper", sweeper);
        bundle.put("death_cell", deathCell);
        bundle.put("enemy_id", enemyId);
        bundle.put("remaining_turns", remainingTurns);
        bundle.put("consumed", consumed);
        bundle.put("ready_announced", readyAnnounced);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        sweeper = (Sweeper) bundle.get("sweeper");
        deathCell = bundle.getInt("death_cell");
        enemyId = bundle.contains("enemy_id") ? bundle.getInt("enemy_id") : -1;
        remainingTurns = Math.max(0, Math.min(3, bundle.getInt("remaining_turns")));
        consumed = bundle.getBoolean("consumed");
        readyAnnounced = bundle.getBoolean("ready_announced");
    }
}
