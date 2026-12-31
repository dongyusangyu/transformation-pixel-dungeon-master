package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Slot.WEAPON;

public class PrimordialRogue extends PrimordialHero {
    private boolean cycleEnabled;
    private long sequence;
    private Commit pending;
    private transient Commit invocation;
    private transient Frame frame;
    private transient boolean removed;

    public PrimordialRogue() { super(HeroClass.ROGUE); baseSpeed = 2f; }

    private Weapon weaponView() {
        return nativeWeaponView();
    }

    @Override public int damageRoll() {
        Weapon weapon = weaponView();
        return weapon == null ? Random.NormalIntRange(10, 40) : weapon.damageRoll(this);
    }

    @Override public int attackSkill(Char target) {
        Weapon weapon = weaponView();
        return weapon == null ? super.attackSkill(target)
                : Math.round(super.attackSkill(target) * weapon.accuracyFactor(this, target));
    }

    @Override public float attackDelay() {
        Weapon weapon = weaponView();
        return super.attackDelay() * (weapon == null ? 1f : weaponAttackDelay(weapon));
    }

    @Override protected boolean canAttack(Char target) {
        if (!canCommitAgainst(target)) return false;
        Weapon weapon = weaponView();
        return weapon != null && weapon.canReach(this, target.pos) || super.canAttack(target);
    }

    @Override public int attackProc(Char target, int damage, DamageTag... tags) {
        damage = super.attackProc(target, damage, tags);
        Weapon weapon = weaponView();
        return weapon == null ? damage : weapon.proc(this, target, damage);
    }

    @Override public int drRoll() {
        int dr = super.drRoll();
        Weapon weapon = weaponView();
        return weapon == null ? dr : dr + Random.NormalIntRange(0, Math.max(0, weapon.defenseFactor(this)));
    }

    /** Saved identity, not another Actor, item, authority lambda or equipment book. */
    private static class Source {
        int owner, caster, wave = -1, depth, branch;
        String token = "";

        static Source capture(PrimordialRogue rogue) {
            Source result = new Source();
            WarOwned owned = rogue.buff(WarOwned.class);
            WarBattleController battle = rogue.combatSource();
            if (battle != null) {
                result.owner = battle.ownerId(); result.token = battle.encounterToken(); result.wave = battle.waveIndex();
            } else if (owned != null) {
                // Deployment is admitted by the base during preparation, when combatSource is
                // deliberately unavailable. Read the existing marker's saved identity only;
                // subsequent authorization still comes exclusively from combatSource.
                Bundle identity = new Bundle(); owned.storeInBundle(identity);
                result.owner = identity.getInt("war_owner"); result.token = identity.getString("war_token");
            }
            result.caster = rogue.id(); result.depth = Dungeon.depth; result.branch = Dungeon.branch;
            return result;
        }

        private boolean identityMatches(PrimordialRogue rogue) {
            return !rogue.removed && rogue.isAlive() && Actor.findById(caster) == rogue
                    && Actor.chars().contains(rogue) && caster == rogue.id()
                    && Dungeon.depth == depth && Dungeon.branch == branch;
        }

        boolean preparing(PrimordialRogue rogue) {
            if (wave >= 0 || !identityMatches(rogue)) return false;
            Actor actor = Actor.findById(owner);
            if (!(actor instanceof WarKnight)) return false;
            WarKnight boss = (WarKnight) actor;
            WarBattleController battle = boss.controller();
            return battle != null && battle.liveOwner() == boss && battle.controls(rogue)
                    && battle.phase() == WarBattleRules.Phase.PREPARATION
                    && owner == battle.ownerId() && token.equals(battle.encounterToken());
        }

        boolean matches(PrimordialRogue rogue) {
            WarBattleController battle = rogue.combatSource();
            return identityMatches(rogue) && battle != null
                    && owner == battle.ownerId() && token.equals(battle.encounterToken())
                    && (wave < 0 || wave == battle.waveIndex());
        }

        void store(Bundle b) {
            b.put("owner", owner); b.put("caster", caster); b.put("token", token); b.put("wave", wave);
            b.put("depth", depth); b.put("branch", branch);
        }

        void restore(Bundle b) {
            owner = b.getInt("owner"); caster = b.getInt("caster"); token = b.getString("token");
            wave = b.contains("wave") ? b.getInt("wave") : -1; depth = b.getInt("depth"); branch = b.getInt("branch");
        }
    }

    /** Native scheduled timer. Movement speed and action frequency do not tick it. */
    public static class StealthCycle extends Buff {
        private Source source = new Source();

        private void begin(PrimordialRogue rogue) {
            source = Source.capture(rogue);
            if (attachTo(rogue)) spend(10f);
        }

        @Override public boolean act() {
            if (!(target instanceof PrimordialRogue)) { detach(); return true; }
            PrimordialRogue rogue = (PrimordialRogue) target;
            if (rogue.buff(StealthCycle.class) != this) return true;
            if (rogue.cycleEnabled && source.preparing(rogue)) { spend(10f); return true; }
            if (!rogue.cycleEnabled || !source.matches(rogue)) {
                detach(); rogue.clearOwnedStealth(); rogue.cancelPending(); return true;
            }
            // Deployment can occur during preparation; bind its first authorized command wave here.
            source.wave = rogue.combatSource().waveIndex();
            rogue.clearOwnedStealth();
            SkillStealth stealth = new SkillStealth(); stealth.begin(rogue);
            Buff.affect(rogue, Barrier.class).incShield(30);
            spend(10f);
            return true;
        }

        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); source.store(b); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); source.restore(b); }
    }

    /** Only this source-bound instance rejects delivery; native Invisibility owns its counter/FX/expiry. */
    public static class SkillStealth extends Invisibility {
        private Source source = new Source();

        private void begin(PrimordialRogue rogue) {
            source = Source.capture(rogue);
            if (attachTo(rogue)) spend(3f);
        }

        private boolean valid(PrimordialRogue rogue) {
            return target == rogue && rogue.buff(SkillStealth.class) == this && cooldown() > 0f
                    && source.wave >= 0 && source.matches(rogue);
        }

        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); source.store(b); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); source.restore(b); }
    }

    private SkillStealth ownedStealth() {
        SkillStealth stealth = buff(SkillStealth.class);
        return stealth != null && stealth.valid(this) ? stealth : null;
    }

    @Override public boolean rejectsAttackDelivery(Char attacker) { return ownedStealth() != null; }

    private void clearOwnedStealth() { Buff.detach(this, SkillStealth.class); }

    @Override protected void onFirstDeployment() {
        cycleEnabled = true;
        if (buff(StealthCycle.class) == null) new StealthCycle().begin(this);
    }

    private void synchronizeEffects() {
        if (combatSource() == null || removed) {
            clearOwnedStealth(); cancelPending();
            StealthCycle cycle = buff(StealthCycle.class);
            if (cycle != null && !cycle.source.preparing(this)) cycle.detach();
            return;
        }
        SkillStealth stealth = buff(SkillStealth.class);
        if (stealth != null && !stealth.valid(this)) stealth.detach();
        StealthCycle cycle = buff(StealthCycle.class);
        if (cycle != null && !cycle.source.matches(this)) cycle.detach();
        if (cycleEnabled && buff(StealthCycle.class) == null) new StealthCycle().begin(this);
    }

    private static class Commit {
        static final int PENDING = 0, RESOLVING = 1, COMPLETED = 2, CANCELLED = 3;
        Source source = new Source();
        long id, loan;
        int target, stage = PENDING;
        boolean skill;
        transient boolean entered, awaiting, settled;

        boolean active() { return stage == PENDING || stage == RESOLVING; }

        void store(Bundle b) {
            source.store(b); b.put("action", id); b.put("loan", loan); b.put("target", target);
            b.put("stage", stage); b.put("skill", skill);
        }

        void restore(Bundle b) {
            source.restore(b); id = b.getLong("action"); loan = b.getLong("loan"); target = b.getInt("target");
            stage = b.getInt("stage"); skill = b.getBoolean("skill");
            // A checkpoint taken inside native effects must never re-enter their partially applied work.
            if (stage == RESOLVING) stage = CANCELLED;
        }
    }

    private static class Frame {
        final Char target;
        final boolean skill;
        Frame(Char target, boolean skill) { this.target = target; this.skill = skill; }
    }

    private Char target(Commit commit) {
        Actor actor = Actor.findById(commit.target);
        return actor instanceof Char ? (Char) actor : null;
    }

    private boolean valid(Commit commit) {
        return pending == commit && commit.active() && !commit.settled && commit.id == sequence && commit.source.wave >= 0
                && commit.source.matches(this) && canCommitAgainst(target(commit)) && loanId(WEAPON) == commit.loan;
    }

    @Override protected boolean doAttack(Char target) {
        if (!canCommitAgainst(target) || removed) return true;
        if (pending != null && (pending.active() || invocation == pending || pending.awaiting)) return false;
        Commit commit = new Commit();
        commit.source = Source.capture(this);
        commit.id = ++sequence; commit.target = target.id(); commit.loan = loanId(WEAPON);
        SkillStealth stealth = ownedStealth(); commit.skill = stealth != null;
        pending = commit;
        // Consume exactly the captured generation before FX, defense, damage or proc callbacks.
        if (stealth != null) stealth.detach();
        return invokeNative(commit);
    }

    private boolean invokeNative(Commit commit) {
        if (!valid(commit)) { cancelPending(); return true; }
        Commit previous = invocation; invocation = commit;
        try {
            boolean synchronous = super.doAttack(target(commit));
            if (synchronous || !commit.active()) finish(commit, false);
            return synchronous;
        } catch (RuntimeException | Error failure) {
            commit.stage = Commit.CANCELLED; finish(commit, true); throw failure;
        } finally { invocation = previous; }
    }

    @Override protected Callback physicalAttackCompletionCallback(Char committedTarget) {
        Commit commit = invocation;
        if (commit == null || pending != commit) return null;
        commit.awaiting = true;
        return () -> deliver(commit);
    }

    private void deliver(Commit commit) {
        if (pending != commit || commit.settled || commit.stage != Commit.PENDING) return;
        if (!valid(commit)) { commit.stage = Commit.CANCELLED; finish(commit, true); return; }
        commit.stage = Commit.RESOLVING;
        Commit previous = invocation; invocation = commit;
        boolean completed = false;
        try {
            super.onPhysicalAttackComplete(target(commit));
            completed = true;
        } finally {
            if (commit.active()) commit.stage = completed ? Commit.COMPLETED : Commit.CANCELLED;
            finish(commit, !completed);
            invocation = previous;
        }
    }

    private void finish(Commit commit, boolean release) {
        if (pending != commit || commit.settled) return;
        if (commit.active()) commit.stage = Commit.CANCELLED;
        commit.settled = true;
        boolean wake = release && commit.awaiting;
        commit.awaiting = false;
        if (wake) next();
    }

    private void cancelPending() {
        Commit commit = pending;
        if (commit == null || !commit.active()) return;
        commit.stage = Commit.CANCELLED;
        // A native block already running owns its own normal completion/finally release.
        if (invocation != commit) finish(commit, true);
    }

    @Override public void onAttackComplete() {
        // Rogue visible attacks always carry the real Commit closure. An unidentified old
        // sprite notification must not consume whichever newer action happens to be pending.
    }

    @Override protected void dispelAfterPhysicalAttack() {
        // The exact committed skill was detached before delivery. A newer skill generation,
        // ordinary Invisibility and unrelated player time/preparation buffs are not ours to strip.
    }

    @Override protected boolean attackAlwaysHits(Char target, DamageTag... tags) {
        return frame != null && frame.target == target && frame.skill || super.attackAlwaysHits(target, tags);
    }

    @Override public boolean attack(Char target, float multiplier, float bonus, float accuracy, DamageTag... tags) {
        Frame previous = frame;
        Commit commit = invocation;
        boolean owns = commit != null && pending == commit && !commit.entered && valid(commit)
                && target == target(commit);
        frame = new Frame(target, owns && commit.skill);
        if (owns) { commit.entered = true; commit.stage = Commit.RESOLVING; }
        boolean completed = false;
        try {
            if (removed || !canCommitAgainst(target)) return false;
            boolean hit = super.attack(target, frame.skill ? multiplier * 2f : multiplier, bonus, accuracy, tags);
            completed = true;
            return hit;
        } finally {
            frame = previous;
            if (owns && commit.stage == Commit.RESOLVING)
                commit.stage = completed ? Commit.COMPLETED : Commit.CANCELLED;
        }
    }

    @Override protected boolean act() {
        synchronizeEffects();
        if (pending != null && pending.active()) {
            if (!valid(pending)) { cancelPending(); return super.act(); }
            if (pending.awaiting) return false;
            return invokeNative(pending);
        }
        return super.act();
    }

    @Override protected void onWaveEffectsReset() {
        cancelPending(); clearOwnedStealth(); Buff.detach(this, StealthCycle.class);
    }

    @Override protected synchronized void onRemove() {
        removed = true;
        cancelPending(); clearOwnedStealth(); Buff.detach(this, StealthCycle.class);
        super.onRemove();
    }

    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b); b.put("rogue_cycle_enabled", cycleEnabled); b.put("rogue_sequence", sequence);
        if (pending != null) { Bundle commit = new Bundle(); pending.store(commit); b.put("rogue_commit", commit); }
    }

    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); cycleEnabled = b.getBoolean("rogue_cycle_enabled"); sequence = b.getLong("rogue_sequence");
        pending = null;
        if (b.contains("rogue_commit")) { pending = new Commit(); pending.restore(b.getBundle("rogue_commit")); }
        invocation = null; frame = null; removed = false;
    }
}
