package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MagicalRangedAttack;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LittleWhaleSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayDeque;
import java.util.Arrays;

/** An enemy in one whale arena, not a transferable ally or a natural spawn. */
public class LittleWhale extends Mob implements MagicalRangedAttack, AllyBuff.NoConversionRewards {
    private static final int OLD_MAX_HP = 70;
    private static final int MAX_HP = 300;
    private long sessionId;
    private int bossId, slot = -1;
    private boolean firstActionPending = true;
    private transient boolean firstActionRestricted;
    private volatile WhaleSchoolOrder order;

    {
        HT = HP = MAX_HP;
        defenseSkill = 15;
        viewDistance = 16;
        baseSpeed = 1f;
        EXP = 0;
        loot = null;
        lootChance = 0f;
        alignment = Alignment.ENEMY;
        properties.add(Property.BOSS);
        properties.add(Property.INORGANIC);
        spriteClass = LittleWhaleSprite.class;
        firstAdded = false; // Arena stats do not scale with normal dungeon ascension.
        state = HUNTING = new SchoolHunting();
    }

    public LittleWhale() {} // Bundle; not an admission to any level.

    LittleWhale(long sessionId, int bossId, int slot) {
        this.sessionId = sessionId;
        this.bossId = bossId;
        this.slot = slot;
    }

    public long sessionId() { return sessionId; }
    public int bossId() { return bossId; }
    public int slot() { return slot; }
    public boolean firstActionPending() { return firstActionPending; }

    @Override public String name() { return Messages.get(LittleWhale.class, "name", Math.max(0, slot) + 1); }

    @Override public int attackSkill(Char target) { return 40; }
    @Override public int drRoll() {
        return (Dungeon.hero == null ? 0 : super.drRoll()) + Random.NormalIntRange(0, 5);
    }

    protected WhaleArenaLevel activeArena() {
        if (!(Dungeon.level instanceof WhaleArenaLevel) || !isAlive() || Actor.findCharById(id()) != this) return null;
        WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
        return arena.encounterActive() && arena.isSchoolMember(this) && arena.mobs.contains(this) ? arena : null;
    }

    protected boolean legalTarget(Char target) {
        WhaleArenaLevel arena = activeArena();
        return arena != null && target != null && target.isAlive() && target.isActive()
                && Actor.findCharById(target.id()) == target && !WhaleSchool.sameSchool(this, target)
                && Actor.isHostile(this, target) && arena.isRegisteredParticipant(target)
                && !WarCommander.protects(target) && !isCharmedBy(target) && !target.isInvulnerable(getClass())
                && target.buff(TimeStasis.class) == null;
    }

    @Override protected boolean canSeeTarget(Char target) {
        return !WhaleSchool.sameSchool(this, target) && super.canSeeTarget(target);
    }

    @Override protected Char chooseEnemy() {
        if (WhaleSchool.sameSchool(this, enemy)) enemy = null;
        Char chosen = super.chooseEnemy();
        if (state == FLEEING) return WhaleSchool.sameSchool(this, chosen) ? null : chosen;
        if (legalTarget(chosen) && canSeeTarget(chosen)) return chosen;
        Char closest = null;
        for (Char candidate : Actor.chars()) {
            if (!legalTarget(candidate) || !canSeeTarget(candidate)) continue;
            int distance = Dungeon.level.distance(pos, candidate.pos);
            int bestDistance = closest == null ? Integer.MAX_VALUE : Dungeon.level.distance(pos, closest.pos);
            if (distance < bestDistance || distance == bestDistance && candidate.id() < closest.id()) {
                closest = candidate;
            }
        }
        return closest;
    }

    @Override public boolean canMeleeAttack(Char target) { return false; }

    @Override protected boolean canAttack(Char target) { return canRangedAttack(target); }

    @Override public boolean canRangedAttack(Char target) {
        if (!legalTarget(target) || !canSeeTarget(target) || soulMarkBlocksRangedAttack(target)) return false;
        int distance = Dungeon.level.distance(pos, target.pos);
        return distance >= 2 && distance <= 5
                && new Ballistica(pos, target.pos, rangedAttackBallisticaMode()).collisionPos == target.pos;
    }

    @Override public boolean doRangedAttack(Char target) {
        WhaleArenaLevel arena = activeArena();
        if (arena == null || WarCommander.protects(this) || buff(TimeStasis.class) != null
                || firstActionRestricted || (firstActionPending && slot == 1)
                || !canRangedAttack(target)) {
            return false;
        }
        int cell = target.pos;
        spendConstant(TICK);
        WhaleTelegraph.bubbleShot(arena, this, cell);
        boolean hit = rangedHit(target);
        arena.boss().recordBubbleFact(target, cell, hit);
        if (hit) target.damage(Random.NormalIntRange(30, 40), new BubbleBolt(this), DamageTag.MAGICAL);
        else showRangedMiss(target);
        return true;
    }

    @Override protected boolean doAttack(Char target) {
        return doRangedAttack(target) || moveOrWait(target);
    }

    WhaleSchoolOrder currentOrder() { return order; }

    boolean mayReceive(WhaleSchoolOrder next) {
        WhaleArenaLevel arena = activeArena();
        if (arena == null || next == null || next.remaining() <= 0 || next.sameInstruction(order)) return false;
        switch (next.kind()) {
            case FOCUS:
                Char target = Actor.findCharById(next.targetId());
                if (!legalTarget(target) || target.invisible > 0 || !arena.insideMap(target.pos)) return false;
                boolean[] sight = new boolean[arena.length()];
                arena.updateFieldOfView(this, sight);
                return sight[target.pos];
            case MOVE_TO:
                return !rooted && buff(Vertigo.class) == null && routeStep(arena, next.cell(), next.remaining()) >= 0;
            default: return false;
        }
    }

    void acceptOrder(WhaleSchoolOrder next) {
        order = next;
        WhaleTelegraph.fishAcknowledges(Dungeon.level, this);
        republishOrder();
    }

    void republishOrder() {
        WhaleSchoolOrder state = order;
        WhaleArenaLevel arena = activeArena();
        if (state == null || arena == null) return;
        boolean focus = state.kind() == WhaleSchoolOrder.Kind.FOCUS;
        WhaleTelegraph.schoolOrder(arena, this, focus, () -> {
            if (!focus) return state.cell();
            Char target = Actor.findCharById(state.targetId());
            return target != null && target.isAlive() && canSeeTarget(target) ? target.pos : -1;
        }, () -> order == state && arena.encounterActive());
    }

    public static final class BubbleBolt implements Char.DeathAttribution {
        private final LittleWhale caster;

        BubbleBolt(LittleWhale caster) { this.caster = caster; }

        @Override public Char responsibleChar(Char victim) { return caster; }
    }

    @Override public boolean attack(Char target, float multiplier, float bonus, float accuracy, DamageTag... tags) {
        return false;
    }

    @Override public boolean rejectsAttackDelivery(Char attacker) {
        return WhaleSchool.sameSchool(this, attacker) || super.rejectsAttackDelivery(attacker);
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        if (!WhaleSchool.friendlyDamage(this, source)) super.damage(damage, source, tags);
    }

    @Override public boolean isImmune(Class effect) {
        return AllyBuff.class.isAssignableFrom(effect) || super.isImmune(effect);
    }

    @Override public void die(Object cause) {
        if (Dungeon.level instanceof WhaleArenaLevel) WhaleSchool.releasePins((WhaleArenaLevel) Dungeon.level, this);
        dieWithoutRewards(cause);
    }

    @Override protected void destroyForRewardFreeDeath() {
        WhaleArenaLevel arena = Dungeon.level instanceof WhaleArenaLevel ? (WhaleArenaLevel) Dungeon.level : null;
        boolean defeatedInBattle = arena != null && arena.encounterActive()
                && arena.isSchoolMember(this) && arena.mobs.contains(this) && alignment == Alignment.ENEMY;
        super.destroyForRewardFreeDeath();
        if (defeatedInBattle) WhaleChallengeRun.awardMonkEnergy(this);
    }

    @Override protected boolean act() {
        if (activeArena() == null) {
            spendConstant(TICK);
            return true;
        }
        WhaleSchoolOrder atStart = order;
        firstActionRestricted = firstActionPending && slot == 1;
        firstActionPending = false;
        try {
            return super.act();
        } finally {
            if (atStart != null) {
                atStart.afterFishAction();
                if (atStart == order && atStart.remaining() == 0) order = null;
            }
            firstActionRestricted = false;
        }
    }

    /** Only slot two's first native action is movement-only. The persisted bit advances on native skips too. */
    protected boolean firstActionRestricted() { return firstActionRestricted; }

    protected class SchoolHunting extends Hunting {
        @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
            enemySeen = enemyInFOV;
            Char priority = enemyInFOV ? enemy : null;
            if (order != null && order.kind() == WhaleSchoolOrder.Kind.MOVE_TO) {
                int step = !rooted && buff(Vertigo.class) == null
                        ? routeStep((WhaleArenaLevel) Dungeon.level, order.cell(), order.remaining()) : -1;
                if (step >= 0) {
                    boolean done = moveOne(step);
                    if (pos == order.cell()) order = null;
                    return done;
                }
                if (!rooted && buff(Vertigo.class) == null) order = null;
            } else if (order != null) {
                Char focused = Actor.findCharById(order.targetId());
                if (legalTarget(focused) && canSeeTarget(focused)) priority = focused;
                else order = null;
            }
            if (doRangedAttack(priority)) return true;
            return moveOrWait(priority);
        }
    }

    protected boolean moveOrWait(Char visibleTarget) {
        if (legalTarget(visibleTarget) && canSeeTarget(visibleTarget) && !rooted && buff(Vertigo.class) == null) {
            WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
            int width = arena.width(), best = -1, value = aimValue(arena, pos, visibleTarget);
            for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
                int candidate = pos + x + y * width;
                if (!legalStep(arena, pos, candidate)) continue;
                int rank = aimValue(arena, candidate, visibleTarget);
                if (rank > value) {
                    best = candidate;
                    value = rank;
                }
            }
            if (best >= 0) return moveOne(best);
        }
        spendConstant(TICK);
        return true;
    }

    private int aimValue(WhaleArenaLevel arena, int start, Char target) {
        int range = arena.distance(start, target.pos);
        boolean firingAngle = range >= 2 && range <= 5
                && new Ballistica(start, target.pos, rangedAttackBallisticaMode()).collisionPos == target.pos;
        return (firingAngle ? 100 : 0) - Math.abs(range - 3);
    }

    private boolean moveOne(int step) {
        int from = pos;
        boolean wasFlying = flying;
        move(step);
        if (from == pos) {
            spendConstant(TICK);
            return true;
        }
        spendOrdinaryMovement(from, wasFlying);
        return sprite == null || moveSprite(from, pos);
    }

    private boolean legalStep(WhaleArenaLevel arena, int from, int to) {
        if (from == to || !arena.insideMap(to) || !arena.adjacent(from, to)
                || !arena.passable[to] || arena.avoid[to] || arena.pit[to] || arena.solid[to]
                || arena.getTransition(to) != null || Actor.findChar(to) != null
                || arena.traps.get(to) != null && arena.traps.get(to).active) return false;
        int w = arena.width(), dx = to % w - from % w, dy = to / w - from / w;
        return dx == 0 || dy == 0 || !arena.solid[from + dx] && !arena.solid[from + dy * w];
    }

    /** Shortest legal route the order could finish within its remaining native actions. */
    private int routeStep(WhaleArenaLevel arena, int goal, int limit) {
        if (!arena.insideMap(goal) || goal == pos || limit < 1) return -1;
        int[] distance = new int[arena.length()], first = new int[arena.length()];
        Arrays.fill(distance, -1);
        ArrayDeque<Integer> work = new ArrayDeque<>();
        distance[pos] = 0;
        work.add(pos);
        while (!work.isEmpty()) {
            int from = work.remove();
            if (distance[from] >= limit) continue;
            for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
                int cell = from + x + y * arena.width();
                if (!legalStep(arena, from, cell) || distance[cell] >= 0) continue;
                distance[cell] = distance[from] + 1;
                first[cell] = from == pos ? cell : first[from];
                if (cell == goal) return first[cell];
                work.add(cell);
            }
        }
        return -1;
    }

    @Override public void storeInBundle(Bundle data) {
        super.storeInBundle(data);
        data.put("school_session", sessionId);
        data.put("school_boss", bossId);
        data.put("school_slot", slot);
        data.put("school_first_action", firstActionPending);
        if (order != null) {
            Bundle state = new Bundle();
            order.storeInBundle(state);
            data.put("school_order", state);
        }
    }

    @Override public void restoreFromBundle(Bundle data) {
        super.restoreFromBundle(data);
        if (HT == OLD_MAX_HP) {
            HT = MAX_HP;
            if (HP > 0) HP = Math.min(HT, Math.round((float) HP * HT / OLD_MAX_HP));
        }
        sessionId = data.getLong("school_session");
        bossId = data.getInt("school_boss");
        slot = data.contains("school_slot") ? data.getInt("school_slot") : -1;
        firstActionPending = !data.contains("school_first_action") || data.getBoolean("school_first_action");
        firstActionRestricted = false;
        order = data.contains("school_order") ? WhaleSchoolOrder.restoreFromBundle(data.getBundle("school_order")) : null;
        // Legacy school_bubble_* keys described an unfinished aim, never a completed attack.
    }
}
