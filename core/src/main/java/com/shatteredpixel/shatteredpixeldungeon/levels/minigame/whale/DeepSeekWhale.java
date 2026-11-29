package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.WhaleComputeBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommandExecutor;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommandRules;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleObservationBuilder;
import com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleTacticalHistory.Action;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleTacticalHistory.Result;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DeepSeekWhaleSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/** Native actor for one explicitly bound whale encounter; not registered as a dungeon mob. */
public class DeepSeekWhale extends Mob {
    private static final int TRAINING_PREVIEW_HP = 72;
    private static final float RICE_TIME = WhaleCombat.MEAL_TURNS * TICK;
    private static final String COMBAT = "whale_combat";
    private static final String TREND = "whale_trend";
    private static final String TACTICAL_HISTORY = "whale_tactical_history";
    private static final String PUNCH_MEMORY = "whale_punch_memory";
    private static final String PUNCH_KNOWN_OPEN = "whale_punch_known_open";
    private static final String ROLL_STATE = "whale_roll_state";
    private static final String AI_STATE = "whale_ai";
    private static final String LAST_ORDER = "whale_school_last_order";
    private static final int SCHOOL_ORDER_GAP = 4;
    static final int MEAL_MAX_VISIBLE_HOSTILES = 3;
    static final int OVERCLOCK_WALK_MULTIPLIER = 3;
    static final int OVERCLOCK_ACCURACY_MULTIPLIER = 3;
    static final int OVERCLOCK_DAMAGE_MULTIPLIER = 2;
    static final float OVERCLOCK_ATTACK_DELAY_FACTOR = .5f;

    private final WhaleCombat combat = new WhaleCombat();
    private final WhaleVisibleTrend trend = new WhaleVisibleTrend();
    private final WhaleTacticalHistory tacticalHistory = new WhaleTacticalHistory();
    private final WhalePunchMemory punchMemory = new WhalePunchMemory();
    private final WhalePunchAdvisor punchAdvisor = new WhalePunchAdvisor(this::modelPunchAdviceEnabled, this::sessionId);
    private boolean[] punchKnownOpen = new boolean[0];
    private final WhaleAbilities abilities = new WhaleAbilities(combat);
    private final ArenaAdapter arena = new ArenaAdapter();
    private final CommandWorld commands = new CommandWorld();
    private final WhaleAiRuntime ai;
    private Level boundLevel;
    private WhaleEncounter encounter;
    private long boundSession;
    private boolean slotOpened;
    private boolean ordinaryHunting;
    private boolean phaseTwoDamageClamped;
    private transient boolean schoolPlacementOpen;
    private long lastSchoolOrder = -SCHOOL_ORDER_GAP;
    private boolean restored;
    private WhaleCombat.Skill rollingSkill;
    private boolean resolvingOverclock;
    private long rollState;
    private volatile WindupYell windupYell;
    private transient volatile WhaleCombat.Windup finalPunchWarning;

    private static final class WindupYell {
        final WhaleCombat.Windup ticket;
        final String text;
        final long profileVersion;
        final long elapsedMillis;

        WindupYell(WhaleCombat.Windup ticket, String text, long profileVersion, long elapsedMillis) {
            this.ticket = ticket;
            this.text = text;
            this.profileVersion = profileVersion;
            this.elapsedMillis = elapsedMillis;
        }
    }

    public DeepSeekWhale() { this(new WhaleAiRuntime()); }

    DeepSeekWhale(WhaleAiRuntime ai) { this.ai = ai; }

    {
        HT = HP = WhaleCombat.MAX_HP;
        defenseSkill = WhaleCombat.EVASION;
        viewDistance = 16;
        EXP = 0;
        properties.add(Property.BOSS);
        properties.add(Property.INORGANIC);
        spriteClass = DeepSeekWhaleSprite.class;
        HUNTING = new WhaleHunting();
    }

    public WhaleCombat combat() { return combat; }
    public boolean mirageActive() { return buff(Mirage.class) != null; }
    public int compute() { return combat.compute(); }
    public boolean throttled() { return combat.throttled(); }
    public boolean overclocked() { return combat.overclocked(); }
    public WhaleVisibleTrend trend() { return trend; }
    WhaleTacticalHistory tacticalHistory() { return tacticalHistory; }
    public long sessionId() { return boundSession; }
    WhaleAiRuntime ai() { return ai; }

    @Override public String description() {
        return super.description() + "\n\n" + Messages.get(DeepSeekWhale.class, "resources", compute(), combat.rice());
    }

    boolean modelCanPlan() {
        if (!activeEncounter() || !encounter.openingReady(this) || state != HUNTING || paralysed > 0
                || buff(Amok.class) != null || buff(Terror.class) != null || buff(Dread.class) != null
                || buff(TimeStasis.class) != null || buff(Feint.AfterImage.FeintConfusion.class) != null
                || !combat.freeChoiceNext()) return false;
        if (combat.schoolPhase() == WhaleCombat.SchoolPhase.PENDING
                && !combat.forecastNext(Actor.absoluteTime() + Math.max(0f, cooldown())).throttled()) return false;
        for (Char ch : Actor.chars()) {
            if (!WhaleSchool.sameSchool(this, ch) && ch.buff(StoneOfAggression.Aggression.class) != null) return false;
        }
        return true;
    }

    boolean modelTargetEligible(Char target) {
        return legalTarget(target) && !WarCommander.protects(target) && target.invisible <= 0;
    }

    int visibleHostileCount(boolean[] sight) {
        if (sight == null) return 0;
        int count = 0;
        for (Char ch : Actor.chars()) {
            if (ch.pos >= 0 && ch.pos < sight.length && sight[ch.pos] && ch.invisible <= 0
                    && ch.isAlive() && ch.isActive() && Actor.isHostile(this, ch)
                    && !WhaleSchool.sameSchool(this, ch)) count++;
        }
        return count;
    }

    boolean canEatRice(int visibleHostiles) {
        return visibleHostiles <= MEAL_MAX_VISIBLE_HOSTILES && HT - HP >= WhaleCombat.mealHealing(HT);
    }

    void recordBubbleFact(Char target, int cell, boolean hit) {
        if (!activeEncounter() || !boundLevel.insideMap(cell)
                || boundLevel.distance(pos, cell) > WhaleObservationBuilder.RADIUS) return;
        boolean[] sight = new boolean[boundLevel.length()];
        boundLevel.updateFieldOfView(this, sight);
        if (!sight[cell]) return;
        boolean visible = modelTargetEligible(target) && boundLevel.insideMap(target.pos) && sight[target.pos]
                && boundLevel.distance(pos, target.pos) <= WhaleObservationBuilder.RADIUS;
        Result result = !visible ? Result.MISSED : hit ? Result.HIT : Result.DODGED;
        tacticalHistory.record(Action.BUBBLE, result, combat.slot(), null);
    }

    WhaleObservationBuilder.Snapshot modelSnapshot(WhaleCommand.Mode mode, long snapshotId) {
        return WhaleModelView.capture(this, boundLevel, encounter, mode, snapshotId, exactMovementAllowed());
    }

    String narrationContext() { return WhaleModelView.narration(this, boundLevel, encounter); }

    boolean canGiveSchoolOrder(long slot) {
        return canGiveSchoolOrder(slot, throttled());
    }

    boolean canGiveSchoolOrder(long slot, boolean throttledForSlot) {
        return activeEncounter() && boundLevel instanceof WhaleArenaLevel && combat.phaseTwo()
                && combat.schoolPhase() == WhaleCombat.SchoolPhase.SPENT
                && !throttledForSlot && slot >= lastSchoolOrder + SCHOOL_ORDER_GAP;
    }

    public void bindEncounter(Level level, WhaleEncounter context) {
        if (level == null || context == null || context.sessionId() == 0) {
            throw new IllegalArgumentException("A live arena and nonzero session are required");
        }
        boundLevel = level;
        encounter = context;
        boundSession = context.sessionId();
        tacticalHistory.bind(boundSession);
        if (!restored) state = HUNTING;
        if (rollState == 0) {
            rollState = boundSession ^ (level instanceof WhaleArenaLevel
                    ? ((WhaleArenaLevel) level).arenaSeed() : 0x4A8D392167CAB195L);
            if (rollState == 0) rollState = 0x6A09E667F3BCC909L;
        }
        trend.beginIfNeeded(Actor.absoluteTime());
        Buff.affect(this, WhaleComputeBuff.class).settle();
    }

    void settleCompute() {
        WhaleComputeBuff charge = buff(WhaleComputeBuff.class);
        if (charge != null) charge.settle();
    }

    /** Called by the attached compute buff, on the game's world clock. */
    public void syncComputeFromBuff() {
        if (!activeEncounter()) return;
        boolean wasOverclocked = overclocked(), wasThrottled = throttled();
        int previousCompute = compute();
        combat.syncComputeTime(Actor.absoluteTime());
        if (compute() != previousCompute) BuffIndicator.refreshBoss();
        powerStateChanged(wasOverclocked, wasThrottled);
    }

    private void powerStateChanged(boolean wasOverclocked, boolean wasThrottled) {
        if (wasOverclocked == overclocked() && wasThrottled == throttled()) return;
        if (sprite != null && sprite.visible && activeEncounter()) {
            if (wasOverclocked != overclocked()) {
                GLog.i(Messages.get(DeepSeekWhale.class, overclocked() ? "overclock_start" : "overclock_end"));
            }
            if (wasThrottled != throttled()) {
                GLog.w(Messages.get(DeepSeekWhale.class, throttled() ? "throttle_start" : "throttle_end"));
            }
        }
        WhaleTelegraph.syncStance(this);
    }

    public boolean activeEncounter() {
        return encounter != null && boundLevel == Dungeon.level && isAlive()
                && encounter.sessionId() == boundSession && encounter.isActive(this);
    }

    /** Called only after an actual player input opportunity for this exact live ticket. */
    public boolean recordPlayerResponse(WhaleCombat.Windup ticket) {
        return activeEncounter() && combat.recordResponse(ticket);
    }

    public boolean recordPunchBrace(WhaleCombat.Windup ticket) {
        return activeEncounter() && combat.recordPunchBrace(ticket);
    }

    public boolean isShowingFinalPunch(WhaleCombat.Windup ticket) {
        return finalPunchWarning == ticket;
    }

    @Override protected int limitHealthLoss(int amount, Object cause) {
        int loss = super.limitHealthLoss(amount, cause);
        if (!activeEncounter() || !combat.tryShield(loss)) return loss;
        tacticalHistory.record(Action.SHIELD, Result.BROKEN, combat.slot(), null);
        if (sprite != null && sprite.visible) GLog.i(Messages.get(DeepSeekWhale.class, "shield_broken"));
        WhaleTelegraph.syncStance(this);
        return 0;
    }

    @Override protected int limitDamageHealthLoss(int amount, Object cause) {
        int loss = super.limitDamageHealthLoss(amount, cause);
        if (loss <= 0 || combat.phaseTwo() || !activeEncounter()) return loss;
        int untilPhaseTwo = Math.max(0, HP - WhaleCombat.PHASE_TWO_HP);
        if (loss <= untilPhaseTwo) return loss;

        // Preserve the transition even if the triggering hit would otherwise be lethal.
        phaseTwoDamageClamped = true;
        return untilPhaseTwo;
    }

    @Override protected boolean preventsPreparationExecution(Char attacker) {
        return limitHealthLoss(HP, attacker) == 0;
    }

    @Override public int damageRoll() {
        WhaleCombat.Skill skill = rollingSkill;
        int raw = skill == null ? normalRoll(WhaleCombat.JAB_MIN, WhaleCombat.JAB_MAX)
                : normalRoll(skill.minDamage, skill.maxDamage);
        return scaledDamage(raw, skill != null ? resolvingOverclock : overclocked(), skill == null && throttled());
    }

    static int scaledDamage(int raw, boolean boosted, boolean reduced) {
        return reduced ? raw / 2 : boosted ? raw * OVERCLOCK_DAMAGE_MULTIPLIER : raw;
    }

    @Override public float attackDelay() {
        return attackDelay(overclocked());
    }

    float attackDelay(boolean boosted) {
        return super.attackDelay() * (boosted ? OVERCLOCK_ATTACK_DELAY_FACTOR : 1f);
    }

    @Override public int attackSkill(Char target) {
        // Geometry selects skill targets. Native infinite evasion still takes priority.
        if (rollingSkill != null && rollingSkill.dealsDamage()) return INFINITE_ACCURACY;
        return overclocked() ? WhaleCombat.ACCURACY * OVERCLOCK_ACCURACY_MULTIPLIER
                : throttled() ? WhaleCombat.ACCURACY / 2 : WhaleCombat.ACCURACY;
    }

    @Override public int defenseSkill(Char attacker) {
        int base = super.defenseSkill(attacker);
        if (base <= 0 || base >= INFINITE_EVASION) return base;
        // An evasion bonus is not the engine's guaranteed-evasion sentinel.
        long value = mirageActive() ? (long) base * WhaleCombat.MIRAGE_EVASION_MULTIPLIER : base;
        return (int) Math.min(INFINITE_EVASION - 1L, throttled() ? value / 2 : value);
    }

    @Override protected void onAttackEvaded(Char attacker) {
        if (legalTarget(attacker)) maybeBanter(WhaleYells.Banter.DODGE);
    }

    @Override protected void onAttackResolved(Char target, boolean hit, int damageDealt, DamageTag... tags) {
        super.onAttackResolved(target, hit, damageDealt, tags);
        if (rollingSkill != null || !hit || !activeEncounter() || target == null
                || target.invisible > 0 || !Actor.isHostile(this, target)
                || !boundLevel.insideMap(target.pos)
                || boundLevel.distance(pos, target.pos) > WhaleObservationBuilder.RADIUS) return;
        boolean[] sight = new boolean[boundLevel.length()];
        boundLevel.updateFieldOfView(this, sight);
        if (sight[target.pos]) {
            tacticalHistory.record(Action.ATTACK, damageDealt > 0 ? Result.DAMAGED : Result.NO_DAMAGE,
                    combat.slot(), null);
        }
    }

    @Override public float speed() {
        return super.speed() * (overclocked() ? OVERCLOCK_WALK_MULTIPLIER : 1);
    }

    public static final class Mirage extends FlavourBuff {
        { type = buffType.POSITIVE; }

        @Override public int icon() { return BuffIndicator.INVISIBLE; }

        @Override public void fx(boolean on) {
            if (target instanceof DeepSeekWhale) WhaleTelegraph.syncStance((DeepSeekWhale) target);
        }
    }

    @Override public int drRoll() {
        return (Dungeon.hero == null ? 0 : super.drRoll()) + normalRoll(WhaleCombat.MIN_ARMOR, WhaleCombat.MAX_ARMOR);
    }

    private long nextRoll() {
        long x = rollState == 0 ? 0x6A09E667F3BCC909L : rollState;
        x ^= x << 13;
        x ^= x >>> 7;
        return rollState = x ^ (x << 17);
    }

    private int normalRoll(int min, int max) {
        double sample = (nextRoll() >>> 40) * 0x1.0p-24 + (nextRoll() >>> 40) * 0x1.0p-24;
        return min + (int) (sample * (max - min + 1) * 0.5d);
    }

    @Override protected boolean act() {
        if (!activeEncounter()) {
            cancelCommitment();
            spendConstant(TICK);
            return true;
        }
        settleCompute();
        slotOpened = false;
        // A forced native action can deal synchronous damage before it enters slot bookkeeping.
        if (combat.expireShieldBeforeNextSlot()) tacticalHistory.record(Action.SHIELD, Result.INTACT, combat.slot(), null);
        try {
            return super.act();
        } finally {
            // Paralysis, feint, fleeing, sleeping and any native state which did not
            // reach Hunting still consumes exactly one Boss slot and cancels locks.
            if (!slotOpened) {
                boolean wasDining = combat.dining();
                combat.beginTurn(false);
                if (wasDining && activeEncounter()) tacticalHistory.record(Action.RICE, Result.INTERRUPTED, combat.slot(), null);
            }
            ai.afterSlot(combat.slot());
            publishWindupIfChanged();
            if (finalPunchWarning == null) prefetchPunchAim();
            WhaleTelegraph.syncStance(this);
        }
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        if (WhaleSchool.friendlyDamage(this, source)) return;
        int before = HP;
        super.damage(damage, source, tags);
        boolean crossedPhaseTwo = phaseTwoDamageClamped;
        phaseTwoDamageClamped = false;
        if (crossedPhaseTwo && activeEncounter() && combat.observeHealth(WhaleCombat.PHASE_TWO_HP)) {
            HP = WhaleCombat.PHASE_TWO_HP;
            Buff.affectUnadjusted(this, Invulnerability.class, Invulnerability.DURATION);
            // An already prefetched action for the upcoming slot is no longer eligible.
            ai.afterSlot(combat.slot() + 1);
            encounter.phaseTwoStarted(this);
            // The first phase's queued lines can still supply the transition yell above.
            ai.clearNarration();
        } else if (HP < before) {
            maybeBanter(WhaleYells.Banter.HURT);
        }
        WhaleTelegraph.syncStance(this);
        if (!isAlive()) cancelCommitment();
    }

    @Override public void die(Object cause) {
        cancelCommitment();
        ai.detach();
        if (!WhaleChallengeRun.onBossDefeated(this)) super.die(cause);
    }

    @Override public boolean add(Buff buff) {
        if (!super.add(buff)) return false;
        if (encounter != null && (buff instanceof Paralysis || buff instanceof Terror
                || buff instanceof Dread || buff instanceof Sleep || buff instanceof TimeStasis)) {
            cancelCommitment();
        }
        return true;
    }

    @Override protected boolean doAttack(Char target) {
        if (WhaleSchool.sameSchool(this, target)) {
            spendConstant(TICK);
            return true;
        }
        if (canAttack(target) && legalTarget(target)) {
            if (ordinaryHunting && combat.ordinaryAction()) applyLocalOverclock(target, null);
            maybeBanter(WhaleYells.Banter.ATTACK);
        }
        return super.doAttack(target);
    }

    @Override public boolean rejectsAttackDelivery(Char attacker) {
        return WhaleSchool.sameSchool(this, attacker) || super.rejectsAttackDelivery(attacker);
    }

    @Override protected boolean canAttack(Char target) {
        return target != null && !WhaleSchool.sameSchool(this, target) && super.canAttack(target);
    }

    @Override protected boolean canSeeTarget(Char target) {
        return !WhaleSchool.sameSchool(this, target) && super.canSeeTarget(target);
    }

    @Override protected Char chooseEnemy() {
        if (WhaleSchool.sameSchool(this, enemy)) enemy = null;
        Char chosen = super.chooseEnemy();
        if (!WhaleSchool.sameSchool(this, chosen)) return chosen;
        // Native taunts and fear targets may bypass canSeeTarget; a school member is never a valid fallback.
        if (state == FLEEING) return null;
        Char closest = null;
        for (Char candidate : Actor.chars()) {
            if (!legalTarget(candidate) || !canSeeTarget(candidate)) continue;
            int distance = boundLevel.distance(pos, candidate.pos);
            int bestDistance = closest == null ? Integer.MAX_VALUE : boundLevel.distance(pos, closest.pos);
            if (distance < bestDistance || distance == bestDistance && candidate.id() < closest.id()) {
                closest = candidate;
            }
        }
        return closest;
    }

    @Override protected void spendOrdinaryMovement(int from, boolean wasFlying) {
        if (pos != from) {
            if (ordinaryHunting && combat.ordinaryAction()) applyLocalOverclock(enemy, null);
            maybeBanter(WhaleYells.Banter.MOVE);
        }
        super.spendOrdinaryMovement(from, wasFlying);
    }

    /** Called at actual world-time changes; never reads hidden target coordinates into the tape. */
    public void sampleVisibleTrend() {
        if (!activeEncounter()) return;
        Char target = enemy != null ? enemy : Dungeon.hero;
        if (fieldOfView == null || fieldOfView.length != boundLevel.length()) {
            fieldOfView = new boolean[boundLevel.length()];
        }
        boundLevel.updateFieldOfView(this, fieldOfView);
        double now = Actor.absoluteTime();
        if (punchKnownOpen.length != boundLevel.length()) punchKnownOpen = new boolean[boundLevel.length()];
        for (int cell = 0; cell < fieldOfView.length; cell++) {
            if (fieldOfView[cell]) punchKnownOpen[cell] = boundLevel.passable[cell] && !boundLevel.pit[cell];
        }
        for (Char candidate : Actor.chars()) {
            if (!modelTargetEligible(candidate) || !canSeeTarget(candidate)) continue;
            punchMemory.observe(now, candidate.id(), candidate.pos, boundLevel.width());
        }
        if (legalTarget(target) && target.invisible <= 0 && canSeeTarget(target)) {
            trend.observe(now, target.id(), target.pos % boundLevel.width(),
                    target.pos / boundLevel.width(), true);
        } else {
            trend.observe(now, -1, 0, 0, false);
        }
    }

    private boolean modelPunchAdviceEnabled() {
        return activeEncounter() && boundLevel instanceof WhaleArenaLevel
                && ((WhaleArenaLevel) boundLevel).mode() != WhaleChallengeSession.Mode.LOCAL;
    }

    void prefetchPunchAim() {
        prefetchPunchAim(false);
    }

    void prefetchPunchAim(boolean afterMovement) {
        WhaleCombat.Windup ticket = combat.windup();
        if (ticket == null || !ticket.cast().isTrackingPunch() || !modelPunchAdviceEnabled()) {
            punchAdvisor.clear();
            return;
        }
        // Ask during the existing windup what to do *if* this opponent disappears.
        // Its actual release can then use the answer, or fall back without a network wait.
        boolean lost = arena.visibleTargetCell(ticket.cast().targetId()) < 0;
        if (afterMovement && !lost) return;
        PunchChoices choices = punchChoices(ticket, Actor.absoluteTime() + Math.max(0f, cooldown()));
        if (choices.cells.length > 1) punchAdvisor.prefetch(ticket, choices.json, choices.cells, lost);
    }

    int choosePunchAim(WhaleCombat.Windup ticket) {
        int visible = arena.visibleTargetCell(ticket.cast().targetId());
        if (visible >= 0 && WhaleAbilities.trackingLine(arena, visible) != null) {
            punchAdvisor.clear();
            return visible;
        }
        PunchChoices choices = punchChoices(ticket, Actor.absoluteTime());
        int suggested = punchAdvisor.take(ticket, choices.json, choices.cells);
        if (suggested == WhalePunchAdvisor.DECLINE) return -1;
        return suggested >= 0 ? suggested : choices.cells.length > 0 ? choices.cells[0] : -1;
    }

    private PunchChoices punchChoices(WhaleCombat.Windup ticket, double releaseTime) {
        int original = ticket.cast().targetId(), width = boundLevel.width();
        // Tick rounding avoids noise from scheduler rebases but preserves fast movement.
        double time = Math.rint(releaseTime * 16) / 16;
        WhalePunchMemory.Observation memory = punchMemory.snapshot(time, original);
        LinkedHashMap<Integer, String> options = new LinkedHashMap<>();
        if (memory != null) {
            WhaleGeometry.Board remembered = new WhaleGeometry.Board() {
                @Override public int width() { return width; }
                @Override public int height() { return boundLevel.height(); }
                @Override public boolean solid(int cell) { return !wasKnownOpen(cell); }
                @Override public boolean reef(int cell) { return false; }
                @Override public int occupantId(int cell) { return -1; }
                @Override public boolean safeLanding(int cell) { return wasKnownOpen(cell); }
            };
            int[] hypotheses = memory.aims(width, boundLevel.height(), this::wasKnownOpen);
            for (int cell : hypotheses) {
                if (WhaleAbilities.trackingLine(remembered, pos, cell) != null) options.put(cell, "estimated");
            }
        }
        // Only current visible alternatives are eligible. Sort them independently of actor order.
        ArrayList<Integer> visible = new ArrayList<>();
        for (Char candidate : Actor.chars()) {
            if (candidate.id() == original || !modelTargetEligible(candidate)) continue;
            int cell = arena.visibleTargetCell(candidate.id());
            if (WhaleAbilities.trackingLine(arena, cell) != null) visible.add(cell);
        }
        visible.sort((a, b) -> {
            int distance = Integer.compare(boundLevel.distance(pos, a), boundLevel.distance(pos, b));
            return distance != 0 ? distance : Integer.compare(a, b);
        });
        for (int cell : visible) options.put(cell, "visible opponent");
        StringBuilder json = new StringBuilder("{\"width\":").append(width)
                .append(",\"bossCell\":").append(pos);
        if (memory != null) json.append(",\"lastSeenCell\":").append(memory.cell)
                .append(",\"directionX\":").append(memory.dx).append(",\"directionY\":").append(memory.dy)
                .append(",\"observedTilesPerTurn\":").append(memory.speed)
                .append(",\"turnsSinceSeen\":").append(memory.elapsed);
        json.append(",\"options\":[");
        int[] cells = new int[Math.min(8, options.size())];
        int i = 0;
        for (Map.Entry<Integer, String> option : options.entrySet()) {
            if (i == cells.length) break;
            if (i > 0) json.append(',');
            cells[i++] = option.getKey();
            json.append("{\"cell\":").append(option.getKey()).append(",\"kind\":\"")
                    .append(option.getValue()).append("\"}");
        }
        return new PunchChoices(json.append("]}").toString(), cells);
    }

    private boolean wasKnownOpen(int cell) {
        return cell >= 0 && cell < punchKnownOpen.length && punchKnownOpen[cell];
    }

    private static final class PunchChoices {
        final String json;
        final int[] cells;
        PunchChoices(String json, int[] cells) { this.json = json; this.cells = cells; }
    }

    @Override protected Callback physicalAttackCompletionCallback(Char target) {
        final Char committed = target;
        return () -> {
            if (activeEncounter() && legalTarget(committed) && canAttack(committed)) {
                onPhysicalAttackComplete(committed);
            } else {
                spend(attackDelay());
                next();
            }
        };
    }

    @Override public void onAttackComplete() {
        // Any sprite path lacking the captured callback must never use mutable Mob.enemy.
        spend(attackDelay());
        next();
    }

    private final class WhaleHunting extends Hunting {
        @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (!slotOpened) {
                slotOpened = true;
                int servings = combat.rice();
                WhaleCombat.Turn turn = combat.beginTurn(true);
                if (combat.rice() < servings) {
                    tacticalHistory.record(Action.RICE, Result.COMPLETED, combat.slot(), null);
                    heal(WhaleCombat.mealHealing(HT));
                    cue("rice_done", false);
                }
                if (turn == WhaleCombat.Turn.RECOIL) {
                    cue("reef_stagger", false);
                    WhaleTelegraph.reefImpact(DeepSeekWhale.this);
                    spendConstant(TICK);
                    return true;
                }
            }
            if (!encounter.openingReady(DeepSeekWhale.this)) {
                combat.waitTurn();
                spendConstant(TICK);
                return true;
            }
            sampleVisibleTrend();
            if (ordinaryHunting) return super.act(enemyInFOV, justAlerted);
            WhaleCombat.Windup ticket = combat.windup();
            if (ticket != null) {
                WhaleLiveEncounter.beforeRelease(DeepSeekWhale.this, ticket);
                WhaleAbilities.PreparedRelease prepared = abilities.prepareRelease(arena);
                if (abilities.willReleasePunch(arena, prepared) && WhaleTelegraph.canShowFinalPunch(DeepSeekWhale.this)) {
                    finalPunchWarning = ticket;
                    WhaleTelegraph.finalPunch(DeepSeekWhale.this, ticket, prepared.cast,
                            live -> finishFinalPunch(ticket, prepared, live));
                    return false;
                }
                resolveWindup(ticket, prepared, false);
                spendConstant(TICK);
                return true;
            }
            boolean schoolPending = combat.schoolPhase() == WhaleCombat.SchoolPhase.PENDING;
            if (schoolPending && !hasNativeTargetPriority() && buff(TimeStasis.class) == null
                    && combat.takeSchoolSummon()) {
                summonSchool();
                spendConstant(TICK);
                return true;
            }
            Char visibleEnemy = enemyInFOV && legalTarget(enemy) ? enemy : null;
            if (tryLongRangePunch(visibleEnemy)
                    || ((!schoolPending || throttled()) && ai.take(DeepSeekWhale.this))
                    || chooseLocal(visibleEnemy)) {
                return commands.continues;
            }
            ordinaryHunting = true;
            try {
                return super.act(enemyInFOV, justAlerted);
            } finally {
                ordinaryHunting = false;
                combat.waitTurn();
            }
        }
    }

    private void finishFinalPunch(WhaleCombat.Windup ticket, WhaleAbilities.PreparedRelease prepared, boolean live) {
        if (finalPunchWarning != ticket) return;
        try {
            if (live && activeEncounter() && combat.windup() == ticket) {
                resolveWindup(ticket, prepared, true);
                spendConstant(TICK);
            }
        } finally {
            finalPunchWarning = null;
            publishWindupIfChanged();
            next();
        }
    }

    private void resolveWindup(WhaleCombat.Windup ticket, WhaleAbilities.PreparedRelease prepared, boolean reaimed) {
        WhaleCombat.Resolution released;
        resolvingOverclock = ticket.overclockedAtCast();
        try {
            released = abilities.release(arena, prepared,
                    reaimed ? cast -> WhaleTelegraph.beginPunchRelease(this, cast) : null);
        } finally {
            resolvingOverclock = false;
        }
        if (released != null && released.result() == WhaleCombat.Result.RELEASE) {
            if (reaimed) WhaleTelegraph.punchImpact(this);
            else WhaleTelegraph.release(this, released);
        }
    }

    private void summonSchool() {
        if (!(boundLevel instanceof WhaleArenaLevel) || encounter != boundLevel) return;
        schoolPlacementOpen = true;
        try {
            WhaleSchool.summon((WhaleArenaLevel) boundLevel, this);
        } finally {
            schoolPlacementOpen = false;
        }
    }

    boolean takeSchoolPlacement(WhaleArenaLevel arena) {
        if (!schoolPlacementOpen || arena != boundLevel || arena != encounter) return false;
        schoolPlacementOpen = false;
        return true;
    }

    private boolean chooseLocal(Char target) {
        int targetId = target == null ? -1 : target.id();
        WhaleCombat.Cast chosen = WhaleLocalPolicy.pick(abilities, arena, targetId, target == null ? -1 : target.pos,
                visibleHostileCount(fieldOfView) > MEAL_MAX_VISIBLE_HOSTILES,
                count -> (int) Long.remainderUnsigned(nextRoll(), count));
        // Do not preempt a strong cast for a minor adjustment. A command competes with
        // ordinary actions and low-priority defense, and cannot be issued every slot.
        if (target != null && canGiveSchoolOrder(combat.slot())
                && (chosen == null || chosen.skill() == WhaleCombat.Skill.SHIELD)) {
            for (WhaleCommandRules.Intent intent : WhaleModelView.localSchoolOrders(this, boundLevel, encounter)) {
                if (WhaleCommandExecutor.commit(commands, intent, () -> true)) return true;
            }
        }
        if (chosen == null) return false;
        WhaleCommand.Direction direction = chosen.direction() == null ? null
                : WhaleCommand.Direction.valueOf(chosen.direction().name());
        int castTarget = chosen.skill().isPunch() ? targetId : -1;
        return WhaleCommandExecutor.commit(commands, WhaleCommandRules.Intent.cast(
                WhaleCommand.Skill.valueOf(chosen.skill().name()), direction, chosen.landing(), castTarget, -1)
                .withOverclock(localOverclock(target, chosen.skill())), () -> true);
    }

    private boolean tryLongRangePunch(Char focus) {
        if (focus == null || boundLevel.distance(pos, focus.pos) <= WhaleObservationBuilder.RADIUS) return false;
        return WhaleCommandExecutor.commit(commands, WhaleCommandRules.Intent.cast(
                WhaleCommand.Skill.PUNCH, null, -1, focus.id(), -1)
                .withOverclock(localOverclock(focus, WhaleCombat.Skill.PUNCH)), () -> true);
    }

    private Boolean localOverclock(Char focus, WhaleCombat.Skill skill) {
        int distance = focus != null && canSeeTarget(focus) ? boundLevel.distance(pos, focus.pos) : -1;
        return WhaleLocalPolicy.overclock(combat, distance, exactMovementAllowed(), skill,
                visibleHostileCount(fieldOfView) > MEAL_MAX_VISIBLE_HOSTILES);
    }

    private void applyLocalOverclock(Char focus, WhaleCombat.Skill skill) {
        Boolean mode = localOverclock(focus, skill);
        if (mode == null) return;
        boolean wasOverclocked = overclocked(), wasThrottled = throttled();
        combat.setOverclock(mode);
        powerStateChanged(wasOverclocked, wasThrottled);
    }

    int modelPrediction(Char target) {
        if (target == null || !combat.phaseTwo()) return -1;
        int[] projected = trend.project(target.id());
        if (projected == null || projected[0] < 0 || projected[0] >= boundLevel.width()
                || projected[1] < 0 || projected[1] >= boundLevel.height()) return -1;
        return projected[0] + projected[1] * boundLevel.width();
    }

    private boolean hasNativeTargetPriority() {
        return buff(Amok.class) != null || enemy != null && enemy.buff(StoneOfAggression.Aggression.class) != null;
    }

    boolean acceptModel(WhaleObservationBuilder.Snapshot snapshot, WhaleCommand command, long profileVersion) {
        return acceptModel(snapshot, command, profileVersion, WhaleYells.UNKNOWN_ELAPSED_MILLIS);
    }

    boolean acceptModel(WhaleObservationBuilder.Snapshot snapshot, WhaleCommand command, long profileVersion,
                        long elapsedMillis) {
        // At this point Mob.act has already rechecked status, field of view and native target priority.
        if (hasNativeTargetPriority()) return false;
        commands.modelYell = ai.currentYell(profileVersion) ? command.yell() : null;
        commands.modelRevision = profileVersion;
        commands.modelYellElapsedMillis = elapsedMillis;
        try {
            return WhaleCommandExecutor.commit(commands, WhaleCommandRules.validate(commands, snapshot, command), () -> true);
        } finally {
            commands.modelYell = null;
            commands.modelYellElapsedMillis = WhaleYells.UNKNOWN_ELAPSED_MILLIS;
        }
    }

    private final class CommandWorld implements WhaleCommandExecutor.World {
        boolean continues;
        String modelYell;
        long modelRevision;
        long modelYellElapsedMillis = WhaleYells.UNKNOWN_ELAPSED_MILLIS;

        @Override public int origin() { return pos; }
        @Override public boolean mayFocus(int id) {
            Char ch = Actor.findCharById(id);
            return modelTargetEligible(ch) && canSeeTarget(ch)
                    && boundLevel.distance(pos, ch.pos) <= WhaleObservationBuilder.RADIUS;
        }
        @Override public boolean mayStep(int cell) {
            if (!exactMovementAllowed() || cell < 0 || cell >= boundLevel.length()
                    || !boundLevel.adjacent(pos, cell) || !boundLevel.passable[cell] || boundLevel.pit[cell]
                    || Actor.findChar(cell) != null || !arena.visibleCell(cell)) return false;
            int width = boundLevel.width(), dx = cell % width - pos % width, dy = cell / width - pos / width;
            return dx == 0 || dy == 0 || !boundLevel.solid[pos + dx] && !boundLevel.solid[pos + dy * width];
        }
        @Override public boolean mayAttack(int id) {
            return mayFocus(id) && canAttack(Actor.findCharById(id));
        }
        @Override public boolean mayCast(WhaleCommand.Skill skill, WhaleCommand.Direction direction, int cell, int id) {
            return mayCast(skill, direction, cell, id, null);
        }
        @Override public boolean mayCast(WhaleCommand.Skill skill, WhaleCommand.Direction direction, int cell, int id,
                                         Boolean requestedOverclock) {
            return cast(skill, direction, cell, id, false, requestedOverclock);
        }
        @Override public boolean maySetOverclock(boolean enabled) {
            return combat.maySetOverclock(enabled);
        }

        private LittleWhale commandRecipient(int id) {
            if (!canGiveSchoolOrder(combat.slot())) return null;
            for (LittleWhale fish : ((WhaleArenaLevel) boundLevel).schoolMembers()) {
                // Combat visibility intentionally excludes friendlies. Command visibility is separate.
                if (fish.id() == id && fish.invisible <= 0 && arena.visibleCell(fish.pos)
                        && !WarCommander.protects(fish) && Actor.findCharById(id) == fish) return fish;
            }
            return null;
        }

        private WhaleSchoolOrder orderFor(WhaleCommand.Order order, int cell, int id) {
            if (order == WhaleCommand.Order.MOVE_TO && cell >= 0 && id == -1 && arena.visibleCell(cell)) {
                return WhaleSchoolOrder.moveTo(cell);
            }
            if (order == WhaleCommand.Order.FOCUS && cell == -1 && id > 0 && mayFocus(id)) {
                return WhaleSchoolOrder.focus(id);
            }
            return null;
        }

        @Override public boolean mayCommand(int fishId, WhaleCommand.Order order, int cell, int targetId) {
            LittleWhale fish = commandRecipient(fishId);
            return fish != null && fish.mayReceive(orderFor(order, cell, targetId));
        }

        private boolean cast(WhaleCommand.Skill request, WhaleCommand.Direction direction, int cell,
                             int id, boolean commit, Boolean requestedOverclock) {
            WhaleCombat.Skill skill = WhaleCombat.Skill.valueOf(request.name());
            // Legacy fixed predictions can finish on load, but are no longer new battle actions.
            if (skill == WhaleCombat.Skill.PREDICT_PUNCH) return false;
            WhaleGeometry.Direction dir = direction == null ? null : WhaleGeometry.Direction.valueOf(direction.name());
            return commit ? abilities.commit(arena, skill, dir, id, cell, -1)
                    : abilities.validate(arena, skill, dir, id, cell, -1, requestedOverclock) != null;
        }

        @Override public boolean implement(WhaleCommandRules.Intent intent) {
            if (!combat.freeActionOpen()) return false;
            continues = true;
            Char focus = intent.focus < 0 ? null : Actor.findCharById(intent.focus);
            boolean wasOverclocked = overclocked(), wasThrottled = throttled();
            Boolean requestedMode = intent.overclock;
            if (requestedMode != null && !combat.maySetOverclock(requestedMode)) return false;
            switch (intent.action) {
                case COMMAND:
                    LittleWhale fish = commandRecipient(intent.fishId);
                    WhaleSchoolOrder order = orderFor(intent.order, intent.cell, intent.target);
                    if (fish == null || !fish.mayReceive(order) || !combat.ordinaryAction()) return false;
                    if (requestedMode != null) combat.setOverclock(requestedMode);
                    fish.acceptOrder(order);
                    lastSchoolOrder = combat.slot();
                    spendConstant(TICK);
                    if (boundLevel.heroFOV != null && boundLevel.heroFOV[fish.pos]) {
                        String key = order.kind() == WhaleSchoolOrder.Kind.MOVE_TO
                                ? WhaleYells.COMMAND_MOVE : WhaleYells.COMMAND_FOCUS;
                        GLog.i(Messages.get(LittleWhale.class, key, fish.slot() + 1));
                        if (((WhaleArenaLevel) boundLevel).aiYell() && sprite != null && sprite.visible) {
                            playYell(key, ai.currentYell(modelRevision) ? modelYell : null, modelYellElapsedMillis);
                        }
                    }
                    focus = null; // This order never changes the Boss's own target.
                    break;
                case CAST:
                    if (requestedMode != null) combat.setOverclock(requestedMode);
                    if (!cast(intent.skill, intent.direction, intent.cell, intent.target, true, null)) {
                        if (requestedMode != null) combat.setOverclock(wasOverclocked);
                        return false;
                    }
                    BuffIndicator.refreshBoss();
                    String acceptedText = ai.currentYell(modelRevision) ? modelYell : null;
                    boolean meal = intent.skill == WhaleCommand.Skill.RICE;
                    if (meal) {
                        cue("rice_start", false, acceptedText, modelYellElapsedMillis);
                        WhaleTelegraph.riceStart(DeepSeekWhale.this);
                    } else if (intent.skill == WhaleCommand.Skill.SHIELD) {
                        cue("shield_up", true, acceptedText, modelYellElapsedMillis);
                    } else if (intent.skill == WhaleCommand.Skill.MIRAGE) {
                        cue("mirage_up", true, acceptedText, modelYellElapsedMillis);
                    } else if (combat.windup() != null && acceptedText != null) {
                        windupYell = new WindupYell(combat.windup(), acceptedText, modelRevision, modelYellElapsedMillis);
                    }
                    // One continuous action: the next native slot settles the meal, never the sprite.
                    spendConstant(meal ? RICE_TIME : TICK);
                    break;
                case MOVE:
                    int oldPos = pos;
                    boolean wasFlying = flying;
                    move(intent.cell);
                    if (pos == oldPos) return false;
                    combat.ordinaryAction();
                    if (requestedMode != null) combat.setOverclock(requestedMode);
                    spendOrdinaryMovement(oldPos, wasFlying);
                    continues = moveSprite(oldPos, pos);
                    break;
                case ATTACK:
                    Char victim = Actor.findCharById(intent.target);
                    if (victim == null) return false;
                    combat.ordinaryAction();
                    if (requestedMode != null) combat.setOverclock(requestedMode);
                    continues = doAttack(victim);
                    if (focus == null) focus = victim;
                    break;
                case WAIT:
                    if (!combat.waitTurn()) return false;
                    if (requestedMode != null) combat.setOverclock(requestedMode);
                    spendConstant(TICK);
                    break;
                default: return false;
            }
            powerStateChanged(wasOverclocked, wasThrottled);
            if (focus != null && focus.isAlive()) {
                enemy = focus;
                target = focus.pos;
            }
            return true;
        }
    }

    private boolean exactMovementAllowed() { return !rooted && buff(Vertigo.class) == null; }

    private boolean legalTarget(Char target) {
        return target != null && target != this && target.isAlive() && target.isActive()
                && !WhaleSchool.sameSchool(this, target)
                && Actor.chars().contains(target) && !isCharmedBy(target)
                && !target.isInvulnerable(getClass()) && target.buff(TimeStasis.class) == null
                && (buff(Amok.class) != null || Actor.isHostile(this, target)
                    || target == enemy && alignment == Alignment.ENEMY
                        && target.buff(StoneOfAggression.Aggression.class) != null);
    }

    private WhaleCombat.Windup lastPublished;

    private void publishWindupIfChanged() {
        WhaleCombat.Windup current = combat.windup();
        WindupYell prepared = windupYell;
        if (prepared != null && prepared.ticket != current) windupYell = null;
        if (current != lastPublished && encounter != null) {
            encounter.windupChanged(this, lastPublished, current);
            lastPublished = current;
        }
    }

    private void cancelCommitment() {
        boolean wasDining = combat.dining();
        combat.interrupt();
        punchAdvisor.clear();
        if (wasDining && activeEncounter()) tacticalHistory.record(Action.RICE, Result.INTERRUPTED, combat.slot(), null);
        if (wasDining && isAlive()) cue("rice_interrupted", false);
        publishWindupIfChanged();
    }

    private void cue(String key, boolean warning) {
        cue(key, warning, null, WhaleYells.UNKNOWN_ELAPSED_MILLIS);
    }

    private void cue(String key, boolean warning, String proposed, long elapsedMillis) {
        if (sprite != null && sprite.visible) {
            playYell(key, proposed, elapsedMillis);
            String log = Messages.get(DeepSeekWhale.class, key);
            if (warning) GLog.w(log);
            else GLog.i(log);
        }
    }

    /** Called only by an existing, visible native warning or phase transition. */
    public void yellAtCue(String key, WhaleCombat.Windup ticket) {
        WindupYell prepared = windupYell;
        if (prepared != null && prepared.ticket == ticket && ai.currentYell(prepared.profileVersion)) {
            playYell(key, prepared.text, prepared.elapsedMillis);
        } else {
            playYell(key, null, WhaleYells.UNKNOWN_ELAPSED_MILLIS);
        }
    }

    private void playYell(String key, String proposed, long elapsedMillis) {
        yell(ai.yellFor(key, proposed, Messages.get(DeepSeekWhale.class, key + "_yell"), elapsedMillis));
        ai.noteSpoken(combat.slot());
    }

    @Override protected String yellLogPrefix() {
        return GLog.BLUE;
    }

    private void maybeBanter(WhaleYells.Banter cue) {
        if (!activeEncounter() || !isAlive() || sprite == null || !sprite.visible) return;
        String text = ai.incidentalYell(cue, combat.slot());
        if (text != null) yell(text);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        Bundle state = new Bundle();
        combat.storeInBundle(state);
        bundle.put(COMBAT, state);
        Bundle history = new Bundle();
        trend.storeInBundle(history);
        bundle.put(TREND, history);
        Bundle lostTarget = new Bundle();
        punchMemory.storeInBundle(lostTarget);
        bundle.put(PUNCH_MEMORY, lostTarget);
        bundle.put(PUNCH_KNOWN_OPEN, punchKnownOpen);
        Bundle tactics = new Bundle();
        tacticalHistory.storeInBundle(tactics);
        bundle.put(TACTICAL_HISTORY, tactics);
        bundle.put(ROLL_STATE, rollState);
        bundle.put(LAST_ORDER, lastSchoolOrder);
        Bundle preferences = new Bundle();
        ai.store(preferences);
        bundle.put(AI_STATE, preferences);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        // Upgrade only the old 72 HP preview fights. Keep partial progress and
        // don't revive a boss whose terminal result has already been locked.
        if (HT == TRAINING_PREVIEW_HP) {
            HP = HP <= 0 ? 0 : Math.min(WhaleCombat.MAX_HP,
                    Math.round((float) HP * WhaleCombat.MAX_HP / TRAINING_PREVIEW_HP));
            HT = WhaleCombat.MAX_HP;
        }
        restored = true;
        if (bundle.contains(COMBAT)) combat.restoreFromBundle(bundle.getBundle(COMBAT));
        lastSchoolOrder = bundle.contains(LAST_ORDER)
                ? Math.max(-SCHOOL_ORDER_GAP, Math.min(combat.slot(), bundle.getLong(LAST_ORDER))) : -SCHOOL_ORDER_GAP;
        if (bundle.contains(TREND)) trend.restoreFromBundle(bundle.getBundle(TREND));
        punchAdvisor.clear();
        if (bundle.contains(PUNCH_MEMORY)) punchMemory.restoreFromBundle(bundle.getBundle(PUNCH_MEMORY));
        boolean[] known = bundle.contains(PUNCH_KNOWN_OPEN) ? bundle.getBooleanArray(PUNCH_KNOWN_OPEN) : null;
        punchKnownOpen = known == null ? new boolean[0] : known;
        if (bundle.contains(TACTICAL_HISTORY)) {
            tacticalHistory.restoreFromBundle(bundle.getBundle(TACTICAL_HISTORY), combat.slot());
        } else {
            tacticalHistory.bind(0);
        }
        rollState = bundle.getLong(ROLL_STATE);
        if (bundle.contains(AI_STATE)) ai.restore(bundle.getBundle(AI_STATE));
        boundLevel = null;
        encounter = null;
        boundSession = 0;
        lastPublished = null;
        finalPunchWarning = null;
    }

    private final class ArenaAdapter implements WhaleAbilities.Arena {
        @Override public int width() { return boundLevel.width(); }
        @Override public int height() { return boundLevel.height(); }
        @Override public int origin() { return pos; }
        @Override public boolean active() { return activeEncounter(); }
        @Override public boolean exactMovementAllowed() { return DeepSeekWhale.this.exactMovementAllowed(); }
        @Override public boolean solid(int cell) { return boundLevel.solid[cell] || boundLevel.pit[cell]; }
        @Override public boolean reef(int cell) { return encounter.isReef(cell); }
        @Override public int occupantId(int cell) {
            Char occupant = Actor.findChar(cell);
            return occupant == null ? -1 : occupant.id();
        }
        @Override public boolean safeLanding(int cell) {
            return boundLevel.passable[cell] && !boundLevel.avoid[cell] && !boundLevel.pit[cell]
                    && (boundLevel.traps == null || boundLevel.traps.get(cell) == null)
                    && encounter.isSafeLanding(cell);
        }
        @Override public boolean shallowWater(int cell) { return encounter.isShallowWater(cell); }
        @Override public boolean visibleCell(int cell) {
            return fieldOfView != null && cell >= 0 && cell < fieldOfView.length && fieldOfView[cell];
        }
        @Override public int visibleTargetCell(int actor) {
            Char target = Actor.findCharById(actor);
            return target != null && legalTarget(target) && target.invisible <= 0 && visibleCell(target.pos)
                    ? target.pos : -1;
        }
        @Override public boolean canHurt(int actor) { return legalTarget(Actor.findCharById(actor)); }
        @Override public int trackedPunchAim(WhaleCombat.Windup ticket) { return choosePunchAim(ticket); }
        @Override public boolean isPlayer(int actor) { return Dungeon.hero != null && Dungeon.hero.id() == actor; }
        @Override public boolean mirageActive() { return DeepSeekWhale.this.mirageActive(); }
        @Override public boolean canEatRice() {
            return DeepSeekWhale.this.canEatRice(visibleHostileCount(fieldOfView));
        }
        @Override public void applyMirage() {
            Buff.affectUnadjusted(DeepSeekWhale.this, Mirage.class, WhaleCombat.MIRAGE_TURNS * TICK);
        }
        @Override public boolean canRespondTo(int[] cells) {
            return encounter.canHeroRespond(DeepSeekWhale.this, cells);
        }
        @Override public boolean canRespondToPunch(int[] cells) {
            return encounter.canHeroRespondToPunch(DeepSeekWhale.this, cells);
        }
        @Override public void moveBoss(int cell, boolean charge) {
            if (!active() || cell == pos) return;
            move(cell, false);
            if (sprite != null) sprite.place(pos);
        }
        @Override public boolean strike(int actor, WhaleCombat.Skill skill) {
            Char target = Actor.findCharById(actor);
            if (!active() || !legalTarget(target)) return false;
            rollingSkill = skill;
            try { return attack(target); }
            finally { rollingSkill = null; }
        }
        @Override public int observedTargetCell(int actor) {
            int cell = visibleTargetCell(actor);
            return cell >= 0 && boundLevel.distance(pos, cell) <= WhaleObservationBuilder.RADIUS ? cell : -1;
        }
        @Override public int observedPunchTargetCell(int actor) { return visibleTargetCell(actor); }
        @Override public void recordSkillFact(WhaleCombat.Skill skill, Result result, WhaleGeometry.Direction detail) {
            tacticalHistory.record(Action.valueOf(skill.name()), result, combat.slot(), detail);
        }
        @Override public boolean canPush(int actor, int cell) {
            Char target = Actor.findCharById(actor);
            return active() && legalTarget(target) && !target.properties().contains(Property.IMMOVABLE)
                    && (!target.properties().contains(Property.LARGE) || boundLevel.openSpace[cell])
                    && occupantId(cell) < 0 && safeLanding(cell);
        }
        @Override public void push(int actor, int cell) {
            Char target = Actor.findCharById(actor);
            if (!canPush(actor, cell)) return;
            target.move(cell, false);
            if (target.sprite != null) target.sprite.place(target.pos);
        }
    }
}
