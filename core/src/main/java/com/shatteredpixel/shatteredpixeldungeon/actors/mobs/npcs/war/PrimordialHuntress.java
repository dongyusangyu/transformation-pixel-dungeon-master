package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhysicalRangedAttack;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Gungnir;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Slot.MISSILE;

public class PrimordialHuntress extends PrimordialHero implements PhysicalRangedAttack {
    private long sequence;
    private Commit pending;
    private transient Commit invocation;
    private transient MissileWeapon.CharExecution entryPermit;
    private transient boolean rangedFrame, removed;

    public PrimordialHuntress() { super(HeroClass.HUNTRESS); }

    @Override public float attackDelay() { return stagnationDelay(2f); }
    @Override public int damageRoll() {
        return rangedFrame ? Random.NormalIntRange(5, 30) : Random.NormalIntRange(3, 15);
    }

    @Override public boolean canMeleeAttack(Char target) {
        return canCommitAgainst(target) && Dungeon.level.adjacent(pos, target.pos);
    }

    @Override public boolean canRangedAttack(Char target) {
        if (!canCommitAgainst(target) || !canSeeTarget(target)
                || !PhysicalRangedAttack.super.canRangedAttack(target)) return false;
        Item item = heldEquipment(MISSILE);
        return !(item instanceof Gungnir) || Gungnir.canThrowWithCurrentHP(HP);
    }

    /** Only metadata is saved. The loan book remains the sole owner of the original item. */
    private static class Commit {
        static final int PENDING = 0, RESOLVING = 1, TERMINAL = 2;
        long id;
        int target, cell, level, depth, branch, stage = PENDING;
        boolean ranged, spent;
        MissileWeapon.SourceScope source;
        transient Level sourceLevel;
        transient MissileWeapon.CharExecution execution;
        transient boolean entered, awaiting, settled, physicalCompleted;

        void store(Bundle b) {
            b.put("id", id); b.put("target", target); b.put("cell", cell); b.put("level", level);
            b.put("depth", depth); b.put("branch", branch); b.put("stage", stage);
            b.put("ranged", ranged); b.put("spent", spent);
            Bundle scope = new Bundle(); source.storeInBundle(scope); b.put("source", scope);
        }

        void restore(Bundle b) {
            id = b.getLong("id"); target = b.getInt("target"); cell = b.getInt("cell");
            level = b.getInt("level"); depth = b.getInt("depth"); branch = b.getInt("branch");
            stage = b.getInt("stage"); ranged = b.getBoolean("ranged"); spent = b.getBoolean("spent");
            source = new MissileWeapon.SourceScope(); source.restoreFromBundle(b.getBundle("source"));
            // No replay of a checkpoint taken inside native onThrow/proc instructions.
            if (stage != PENDING || spent) { stage = TERMINAL; settled = true; }
        }
    }

    private Char target(Commit commit) {
        Actor actor = Actor.findById(commit.target);
        return actor instanceof Char ? (Char) actor : null;
    }

    private boolean valid(Commit commit) {
        if (pending != commit || commit.id != sequence || commit.stage != Commit.PENDING
                || commit.settled || removed || !isAlive() || Actor.findById(id()) != this
                || !Actor.chars().contains(this) || Dungeon.level == null
                || Dungeon.depth != commit.depth || Dungeon.branch != commit.branch
                || commit.sourceLevel != null && commit.sourceLevel != Dungeon.level) return false;
        WarBattleController battle = combatSource();
        MissileWeapon.SourceScope source = commit.source;
        if (battle == null || !battle.controls(this) || source == null || source.casterId() != id()
                || source.ownerId() != battle.ownerId() || !battle.encounterToken().equals(source.encounterToken())
                || source.waveIndex() != battle.waveIndex() || source.heldLoanId() != loanId(MISSILE)) return false;
        Char victim = target(commit);
        if (victim == null || victim.pos != commit.cell || !canCommitAgainst(victim)
                || !canSeeTarget(victim)) return false;
        return commit.ranged ? canRangedAttack(victim) : canMeleeAttack(victim);
    }

    @Override protected boolean doAttack(Char target) {
        if (removed || !isAlive() || !canCommitAgainst(target)) return true;
        if (pending != null && !pending.settled) return false;
        boolean ranged = !soulMarkBlocksRangedAttack(target) && canRangedAttack(target);
        if (!ranged && !canMeleeAttack(target)) return true;
        WarBattleController battle = combatSource();
        Commit commit = new Commit();
        commit.id = ++sequence; commit.target = target.id(); commit.cell = target.pos;
        commit.ranged = ranged; commit.depth = Dungeon.depth; commit.branch = Dungeon.branch;
        commit.sourceLevel = Dungeon.level;
        commit.source = new MissileWeapon.SourceScope(battle.ownerId(), battle.encounterToken(),
                battle.waveIndex(), id(), loanId(MISSILE));
        Item item = heldEquipment(MISSILE);
        commit.level = item instanceof MissileWeapon ? item.level() + 3 : 0;
        pending = commit;
        return invokeNative(commit);
    }

    private void prepare(Commit commit) {
        if (commit.ranged && commit.source.heldLoanId() != 0 && commit.execution == null)
            commit.execution = WarMissileAdapter.prepare(this, commit.source, commit.level, commit.cell, cancelled -> { });
    }

    private boolean invokeNative(Commit commit) {
        if (!valid(commit)) { finish(commit, false); return true; }
        commit.sourceLevel = Dungeon.level;
        Commit previous = invocation; invocation = commit;
        boolean synchronous = false, returned = false;
        try {
            prepare(commit);
            synchronous = super.doAttack(target(commit));
            returned = true;
            return synchronous;
        } finally {
            // The native block owns normal spend/next. Only cancellation/exception needs a fallback.
            if (!returned || synchronous || commit.entered || commit.stage == Commit.TERMINAL) finish(commit, false);
            invocation = previous;
        }
    }

    @Override protected Callback physicalAttackCompletionCallback(Char committedTarget) {
        Commit commit = invocation;
        if (commit == null || pending != commit) return null;
        commit.awaiting = true;
        return () -> deliver(commit);
    }

    private void deliver(Commit commit) {
        if (pending != commit || commit.settled || commit.stage != Commit.PENDING) return;
        if (!valid(commit)) { finish(commit, false); return; }
        Commit previous = invocation; invocation = commit;
        boolean completed = false;
        try {
            super.onPhysicalAttackComplete(target(commit));
            completed = true;
        } finally {
            finish(commit, completed);
            invocation = previous;
        }
    }

    @Override protected void spend(float amount) {
        if (invocation != null && invocation.physicalCompleted && amount == 2f) invocation.spent = true;
        super.spend(amount);
    }

    private void finish(Commit commit, boolean nativeReleased) {
        if (pending != commit || commit.settled) return;
        commit.stage = Commit.TERMINAL; commit.settled = true;
        if (commit.execution != null) commit.execution.cancel();
        if (!commit.spent) {
            commit.spent = true;
            super.completePhysicalAttack(target(commit), false);
            spend(2f);
        }
        boolean release = commit.awaiting && !nativeReleased;
        commit.awaiting = false;
        if (release) next();
    }

    @Override public void onAttackComplete() {
        // Only the closure carrying its original Commit may release an asynchronous action.
    }

    @Override protected void completePhysicalAttack(Char target, boolean hit) {
        Commit commit = invocation;
        if (commit != null) commit.physicalCompleted = true;
        super.completePhysicalAttack(target,
                commit != null && commit.ranged && commit.source.heldLoanId() != 0 ? false : hit);
    }

    @Override protected DamageTag physicalAttackDeliveryTag() {
        return rangedFrame ? DamageTag.RANGED : DamageTag.MELEE;
    }

    @Override protected boolean attackIgnoresArmor(Char target) { return rangedFrame; }

    @Override public boolean attackWithMissileExecution(Char target, MissileWeapon.CharExecution execution) {
        if (execution == null || !execution.canAttackFrom(this) || target == null) return false;
        MissileWeapon.CharExecution previous = entryPermit;
        entryPermit = execution;
        try {
            boolean hit = super.attackWithMissileExecution(target, execution);
            if (hit) onRangedAttackHit(target);
            return hit;
        } finally { entryPermit = previous; }
    }

    @Override public boolean attack(Char target, float multiplier, float bonus, float accuracy, DamageTag... tags) {
        boolean item = entryPermit != null;
        entryPermit = null; // Immediate native delegate only; nested ordinary attacks get no permit.
        Commit commit = invocation;
        boolean owns = !item && commit != null && !commit.entered && valid(commit) && target == target(commit);
        boolean previous = rangedFrame;
        rangedFrame = item || owns && commit.ranged;
        if (owns) { commit.entered = true; commit.stage = Commit.RESOLVING; }
        try {
            if (owns && commit.ranged && commit.source.heldLoanId() != 0) {
                if (commit.execution != null) commit.execution.impact();
                return false; // Synthetic dispatcher is not a hit or an extra ordinary attack.
            }
            return super.attack(target, multiplier, bonus, accuracy, tags);
        } finally { rangedFrame = previous; }
    }

    @Override protected boolean act() {
        if (pending != null && !pending.settled) {
            if (pending.awaiting) {
                if (!valid(pending)) finish(pending, false);
                else return false;
            } else return invokeNative(pending);
        }
        return super.act();
    }

    private void cancelPending() {
        if (pending == null || pending.settled) return;
        if (invocation == pending) pending.stage = Commit.TERMINAL;
        else finish(pending, false);
    }

    @Override protected void onWaveEffectsReset() { cancelPending(); }

    @Override protected synchronized void onRemove() {
        removed = true; cancelPending(); super.onRemove();
    }

    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b); b.put("huntress_sequence", sequence);
        if (pending != null) { Bundle commit = new Bundle(); pending.store(commit); b.put("huntress_commit", commit); }
    }

    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); sequence = b.getLong("huntress_sequence");
        pending = null;
        if (b.contains("huntress_commit")) { pending = new Commit(); pending.restore(b.getBundle("huntress_commit")); }
        invocation = null; entryPermit = null; rangedFrame = removed = false;
    }
}
