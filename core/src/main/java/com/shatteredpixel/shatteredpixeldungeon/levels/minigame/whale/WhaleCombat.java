package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.Objects;

/** The Boss's action slots and world-clock economy. Only the combat thread advances them. */
public final class WhaleCombat implements Bundlable {

    // Endgame tuning: between BSOmega and the tower knights, with lighter innate
    // armor to account for the separate bubble shield.
    public static final int MAX_HP = 1500;
    public static final int PHASE_TWO_HP = MAX_HP / 2;
    public static final int ACCURACY = 70;
    public static final int EVASION = 25;
    public static final int MIN_ARMOR = 12;
    public static final int MAX_ARMOR = 24;
    public static final int JAB_MIN = 28;
    public static final int JAB_MAX = 42;
    public static final int MAX_COMPUTE = 100;
    public static final int INITIAL_COMPUTE = MAX_COMPUTE;
    public static final int THROTTLE_BELOW = 5;
    public static final int THROTTLE_RECOVERY = 20;
    static final int MEAL_TURNS = 3;
    static final int SHIELD_TURNS = 2;
    static final int MIRAGE_TURNS = 5, MIRAGE_EVASION_MULTIPLIER = 5;
    private static final int DAMAGE_ACTION_GAP = 2;

    static int mealHealing(int maxHp) { return Math.max(1, maxHp / 10); }

    public enum Skill {
        PUNCH(8, 3, 50, 70, false), PREDICT_PUNCH(8, 3, 50, 70, true),
        TAIL_SWEEP(0, 4, 36, 50, true), // legacy save/animation identifier, never cast in battle
        MIRAGE(12, 10, 0, 0, false), LEAP(4, 4, 0, 0, false),
        SHIELD(5, 3, 0, 0, false), RICE(10, 0, 0, 0, false);

        public final int computeCost, cooldown, minDamage, maxDamage;
        private final boolean needsPhaseTwo;

        Skill(int computeCost, int cooldown, int minDamage, int maxDamage, boolean needsPhaseTwo) {
            this.computeCost = computeCost;
            this.cooldown = cooldown;
            this.minDamage = minDamage;
            this.maxDamage = maxDamage;
            this.needsPhaseTwo = needsPhaseTwo;
        }

        public boolean dealsDamage() { return minDamage > 0; }
        public boolean isPunch() { return this == PUNCH || this == PREDICT_PUNCH; }
        public boolean requiresExactMovement() { return isPunch() || this == LEAP; }
        Skill cooldownGroup() { return isPunch() ? PUNCH : this; }
    }

    public enum Turn { FREE, FORCED, RECOIL }
    public enum Result { RELEASE, CANCEL, FIZZLE }
    public enum SchoolPhase { LOCKED, PENDING, SPENT }

    /** A locally validated intent; cells must come from the shared geometry/legality checks. */
    public static final class Cast {
        private final Skill skill;
        private final Direction direction;
        private final int origin, landing, targetId, firstStaticStop, predictedCell;
        private final int trackingCell;
        private final boolean reefStop;
        private final int[] dangerCells;

        private Cast(Skill skill, int origin, Direction direction, int landing, int targetId,
                     int[] dangerCells, int firstStaticStop, boolean reefStop, int predictedCell) {
            this(skill, origin, direction, landing, targetId, dangerCells, firstStaticStop, reefStop, predictedCell, -1);
        }

        private Cast(Skill skill, int origin, Direction direction, int landing, int targetId,
                     int[] dangerCells, int firstStaticStop, boolean reefStop, int predictedCell, int trackingCell) {
            this.skill = skill;
            this.origin = origin;
            this.direction = direction;
            this.landing = landing;
            this.targetId = targetId;
            this.dangerCells = dangerCells.clone();
            this.firstStaticStop = firstStaticStop;
            this.reefStop = reefStop;
            this.predictedCell = predictedCell;
            this.trackingCell = trackingCell;
        }

        static Cast trackingPunch(int targetId, int aim, WhaleGeometry.PunchLine line) {
            return new Cast(Skill.PUNCH, line.origin(), line.direction(), -1, targetId, line.dangerCells(),
                    line.firstStaticStop(), line.reefStop(), -1, aim);
        }

        public static Cast directional(Skill skill, int origin, Direction direction, int targetId,
                                       int[] dangerCells, int firstStaticStop, boolean reefStop) {
            Objects.requireNonNull(direction);
            if (!skill.dealsDamage() || skill == Skill.PREDICT_PUNCH || dangerCells.length == 0
                    || (skill == Skill.TAIL_SWEEP && (direction.dx != 0 && direction.dy != 0))) {
                throw new IllegalArgumentException("Invalid damage cast geometry");
            }
            return new Cast(skill, origin, direction, -1, targetId, dangerCells, firstStaticStop, reefStop, -1);
        }

        public static Cast prediction(int origin, Direction direction, int targetId, int predictedCell,
                                      int[] dangerCells, int firstStaticStop, boolean reefStop) {
            Objects.requireNonNull(direction);
            if (targetId >= 0 && predictedCell >= 0) {
                for (int cell : dangerCells) {
                    if (cell == predictedCell) {
                        return new Cast(Skill.PREDICT_PUNCH, origin, direction, -1, targetId, dangerCells,
                                firstStaticStop, reefStop, predictedCell);
                    }
                }
            }
            throw new IllegalArgumentException("Prediction must mark a cell on its committed line");
        }

        public static Cast shield(int origin, Direction direction) {
            return new Cast(Skill.SHIELD, origin, Objects.requireNonNull(direction), -1, -1, new int[0], -1, false, -1);
        }

        public static Cast rice(int origin) {
            return new Cast(Skill.RICE, origin, null, -1, -1, new int[0], -1, false, -1);
        }

        static Cast mirage(int origin) {
            return new Cast(Skill.MIRAGE, origin, null, -1, -1, new int[0], -1, false, -1);
        }

        public static Cast leap(int origin, int landing) {
            return new Cast(Skill.LEAP, origin, null, landing, -1, new int[0], -1, false, -1);
        }

        public Skill skill() { return skill; }
        public Direction direction() { return direction; }
        public int origin() { return origin; }
        public int landing() { return landing; }
        public int targetId() { return targetId; }
        public boolean isTrackingPunch() { return skill == Skill.PUNCH && trackingCell >= 0; }
        public int trackingCell() { return trackingCell; }
        public int predictedCell() { return predictedCell; }
        public int firstStaticStop() { return firstStaticStop; }
        public boolean reefStop() { return reefStop; }
        public int[] dangerCells() { return dangerCells.clone(); }

        private Bundle store() {
            Bundle data = new Bundle();
            data.put("skill", skill);
            if (direction != null) data.put("direction", direction);
            data.put("origin", origin);
            data.put("landing", landing);
            data.put("target", targetId);
            if (predictedCell >= 0) data.put("prediction", predictedCell);
            if (isTrackingPunch()) data.put("tracking_cell", trackingCell);
            data.put("cells", dangerCells);
            data.put("stop", firstStaticStop);
            data.put("reef", reefStop);
            return data;
        }

        private static Cast restore(Bundle data) {
            return new Cast(data.getEnum("skill", Skill.class), data.getInt("origin"),
                    data.contains("direction") ? data.getEnum("direction", Direction.class) : null,
                    data.getInt("landing"), data.getInt("target"), data.getIntArray("cells"),
                    data.getInt("stop"), data.getBoolean("reef"),
                    data.contains("prediction") ? data.getInt("prediction") : -1,
                    data.contains("tracking_cell") ? data.getInt("tracking_cell") : -1);
        }
    }

    /** Identity is scoped to one live state instance, so stale rendering/input callbacks cannot acknowledge it. */
    public static final class Windup implements WhaleReactionWindow.Ticket {
        private final Cast cast;
        private final long actionId, startSlot;
        private final boolean phaseTwoAtCast, overclockedAtCast;

        private Windup(Cast cast, long actionId, long startSlot, boolean phaseTwoAtCast, boolean overclockedAtCast) {
            this.cast = cast;
            this.actionId = actionId;
            this.startSlot = startSlot;
            this.phaseTwoAtCast = phaseTwoAtCast;
            this.overclockedAtCast = overclockedAtCast;
        }

        public Cast cast() { return cast; }
        @Override public boolean damaging() { return cast.skill().dealsDamage(); }
        public long actionId() { return actionId; }
        public long startSlot() { return startSlot; }
        public boolean phaseTwoAtCast() { return phaseTwoAtCast; }
        public boolean overclockedAtCast() { return overclockedAtCast; }
    }

    public static final class Resolution {
        private final Windup windup;
        private final Result result;
        private final boolean punchBraced;
        private Cast releasedCast;

        private Resolution(Windup windup, Result result, boolean punchBraced) {
            this.windup = windup;
            this.result = result;
            this.punchBraced = punchBraced;
            releasedCast = windup.cast;
        }

        public Windup windup() { return windup; }
        public Result result() { return result; }
        boolean punchBraced() { return punchBraced; }
        void releasedCast(Cast cast) { releasedCast = cast; }
        public Cast releasedCast() { return releasedCast; }
    }

    private static final class ComputeState {
        int amount = INITIAL_COMPUTE;
        boolean overclocked, throttled;
        // A mode pauses rather than erases progress when it is inactive.
        double rechargeProgress, drainProgress, throttleProgress;

        ComputeState copy() {
            ComputeState copy = new ComputeState();
            copy.amount = amount;
            copy.overclocked = overclocked;
            copy.throttled = throttled;
            copy.rechargeProgress = rechargeProgress;
            copy.drainProgress = drainProgress;
            copy.throttleProgress = throttleProgress;
            return copy;
        }

        void spend(int cost) {
            amount -= cost;
            if (amount < THROTTLE_BELOW) {
                throttled = true;
                overclocked = false;
            }
        }

        void advance(double elapsed) {
            if (!(elapsed > 0) || !Double.isFinite(elapsed)) return;
            if (overclocked) {
                int untilThrottle = amount - THROTTLE_BELOW + 1;
                double toThrottle = untilThrottle - drainProgress;
                if (elapsed < toThrottle) {
                    double progress = drainProgress + elapsed;
                    int turns = (int) progress;
                    drainProgress = progress - turns;
                    spend(turns);
                    return;
                }
                elapsed -= toThrottle;
                drainProgress = 0;
                spend(untilThrottle);
            }
            if (throttled) {
                int untilRecovery = (THROTTLE_RECOVERY - amount + 1) / 2;
                double toRecovery = untilRecovery - throttleProgress;
                if (elapsed < toRecovery) {
                    double progress = throttleProgress + elapsed;
                    int turns = (int) progress;
                    throttleProgress = progress - turns;
                    amount += 2 * turns;
                    return;
                }
                elapsed -= toRecovery;
                throttleProgress = 0;
                amount += 2 * untilRecovery;
                throttled = false;
            }
            double progress = rechargeProgress + elapsed;
            amount += Math.min(MAX_COMPUTE - amount, (int) (progress / 3));
            rechargeProgress = progress % 3;
        }
    }

    static final class ComputeForecast {
        final int afterCost, afterTurns;
        final boolean throttledAfterCost, throttledAfterTurns, overclockedAfterTurns;

        private ComputeForecast(int afterCost, boolean throttledAfterCost, ComputeState afterTurns) {
            this.afterCost = afterCost;
            this.throttledAfterCost = throttledAfterCost;
            this.afterTurns = afterTurns.amount;
            this.throttledAfterTurns = afterTurns.throttled;
            this.overclockedAfterTurns = afterTurns.overclocked;
        }
    }

    private final ComputeState compute = new ComputeState();
    private double computeTime = Double.NaN;
    private int rice = 2, voluntary;
    private int reefImpacts, deniedLandings, predictions, correctPredictions;
    private long slot, nextActionId;
    private boolean actionOpen, recoil, dining, finishedMealThisSlot;
    private volatile SchoolPhase schoolPhase = SchoolPhase.LOCKED;
    private volatile boolean response;
    private volatile boolean punchBraced;
    private Direction shield;
    private long shieldExpiresAt;
    private volatile Windup windup;
    private Resolution recoilEligible;
    private long punchReady, mirageReady, leapReady, shieldReady;

    public int compute() { return compute.amount; }
    public boolean throttled() { return compute.throttled; }
    public boolean overclocked() { return compute.overclocked; }
    public boolean maySetOverclock(boolean desired) { return !desired || !throttled(); }

    public boolean setOverclock(boolean desired) {
        if (!maySetOverclock(desired)) return false;
        compute.overclocked = desired;
        return true;
    }

    /** Advances only on the world clock; the active buff owns synchronization. */
    public void syncComputeTime(double now) {
        if (!Double.isFinite(now) || now <= computeTime) return;
        if (!Double.isNaN(computeTime)) compute.advance(now - computeTime);
        computeTime = now;
    }

    ComputeForecast forecastCompute(int cost, Boolean requestedOverclock, double elapsedWorldTurns) {
        ComputeState forecast = compute.copy();
        if (cost >= 0 && cost <= forecast.amount && (cost == 0 || !forecast.throttled)
                && (requestedOverclock == null || maySetOverclock(requestedOverclock))) {
            if (requestedOverclock != null) forecast.overclocked = requestedOverclock;
            forecast.spend(cost);
        }
        int afterCost = forecast.amount;
        boolean throttledAfterCost = forecast.throttled;
        forecast.advance(elapsedWorldTurns);
        return new ComputeForecast(afterCost, throttledAfterCost, forecast);
    }

    public int rice() { return rice; }
    int damageActionsRemaining() { return Math.max(0, DAMAGE_ACTION_GAP - voluntary); }
    int forecastDamageActionsAfter(Skill cast, boolean voluntaryAction) {
        if (cast != null && cast.dealsDamage()) return DAMAGE_ACTION_GAP;
        return Math.max(0, damageActionsRemaining() - (voluntaryAction ? 1 : 0));
    }
    public long slot() { return slot; }
    public boolean phaseTwo() { return schoolPhase != SchoolPhase.LOCKED; }
    public SchoolPhase schoolPhase() { return schoolPhase; }
    public Windup windup() { return windup; }
    public Direction shieldDirection() { return shield; }
    public boolean dining() { return dining; }
    public boolean recoiling() { return recoil; }
    public int reefImpacts() { return reefImpacts; }
    public int deniedLandings() { return deniedLandings; }
    public int predictions() { return predictions; }
    public int correctPredictions() { return correctPredictions; }

    void noteDeniedLanding() { deniedLandings++; }
    void noteCorrectPrediction() { correctPredictions++; }

    boolean freeChoiceNext() { return !recoil && !dining && windup == null; }
    boolean freeActionOpen() { return actionOpen && windup == null; }

    WhaleCombat forecastNext() {
        return forecastNext(Double.NaN);
    }

    WhaleCombat forecastNext(double decisionTime) {
        Bundle bundled = new Bundle();
        storeInBundle(bundled);
        WhaleCombat result = new WhaleCombat();
        result.restoreFromBundle(bundled);
        result.syncComputeTime(decisionTime);
        result.beginTurn(true);
        return result;
    }

    public boolean observeHealth(int hp) {
        if (schoolPhase != SchoolPhase.LOCKED || hp <= 0 || hp > PHASE_TWO_HP) return false;
        schoolPhase = SchoolPhase.PENDING;
        return true;
    }

    /** Spends the free action, but does not charge resources or count as a voluntary move. */
    public boolean takeSchoolSummon() {
        if (throttled() || schoolPhase != SchoolPhase.PENDING || finishedMealThisSlot || !waitTurn()) return false;
        schoolPhase = SchoolPhase.SPENT;
        return true;
    }

    boolean expireShieldBeforeNextSlot() {
        if (shield != null && slot + 1 >= shieldExpiresAt) {
            shield = null;
            shieldExpiresAt = 0;
            return true;
        }
        return false;
    }

    /** Called once per actual native Boss slot, never by renderer/network callbacks. */
    public Turn beginTurn(boolean free) {
        expireShieldBeforeNextSlot();
        slot++;
        recoilEligible = null;
        actionOpen = free && !recoil;
        finishedMealThisSlot = free && dining;
        if (dining) {
            dining = false;
            if (free) rice--;
        }
        boolean wasRecoiling = recoil;
        recoil = false;
        if (!free) {
            interrupt();
            return Turn.FORCED;
        }
        return wasRecoiling ? Turn.RECOIL : Turn.FREE;
    }

    public long readyAt(Skill skill) {
        switch (skill.cooldownGroup()) {
            case PUNCH: return punchReady;
            case MIRAGE: return mirageReady;
            case LEAP: return leapReady;
            case SHIELD: return shieldReady;
            case TAIL_SWEEP: case RICE: return 0;
            default: throw new AssertionError(skill);
        }
    }

    public boolean canStart(Skill skill) {
        return canStart(skill, null);
    }

    public boolean canStart(Skill skill, Boolean requestedOverclock) {
        return skill != Skill.TAIL_SWEEP && !throttled() && actionOpen && windup == null
                && (requestedOverclock == null || maySetOverclock(requestedOverclock))
                && slot >= readyAt(skill) && compute() >= skill.computeCost
                && (!skill.needsPhaseTwo || phaseTwo()) && (!skill.dealsDamage() || damageActionsRemaining() == 0)
                && (skill != Skill.RICE || rice > 0);
    }

    public boolean start(Cast cast) {
        Skill skill = cast.skill;
        if (!canStart(skill)) return false;
        actionOpen = false;
        boolean overclockedAtCast = overclocked();
        compute.spend(skill.computeCost);
        if (skill == Skill.SHIELD) {
            shield = cast.direction;
            shieldExpiresAt = slot + SHIELD_TURNS;
            // The three-slot cooldown also leaves a whole following interval
            // unshielded even if the bubble is consumed just before expiry.
            startCooldown(skill);
        } else if (skill == Skill.RICE) {
            dining = true;
        } else if (skill == Skill.MIRAGE) {
            startCooldown(skill);
        } else {
            windup = new Windup(cast, ++nextActionId, slot, phaseTwo(), overclockedAtCast);
            response = false;
            punchBraced = false;
            if (skill == Skill.PREDICT_PUNCH) predictions++;
        }
        if (skill.dealsDamage()) voluntary = 0;
        else countVoluntary();
        return true;
    }

    public boolean ordinaryAction() {
        if (!waitTurn()) return false;
        countVoluntary();
        return true;
    }

    public boolean waitTurn() {
        if (!freeActionOpen()) return false;
        actionOpen = false;
        return true;
    }

    /** Called only after an actionable, presented hero input boundary. */
    public boolean recordResponse(Windup forWindup) {
        if (windup == null || forWindup != windup || !windup.cast.skill.dealsDamage() || response) return false;
        response = true;
        return true;
    }

    boolean recordPunchBrace(Windup forWindup) {
        if (forWindup == null || windup != forWindup || !forWindup.cast.isTrackingPunch() || punchBraced) return false;
        punchBraced = true;
        response = true;
        return true;
    }

    /** Cancels a commitment removed between slots, without granting or consuming a native action. */
    public void interrupt() {
        dining = false;
        if (windup != null) clearWindup();
    }

    Result pendingResult(int currentCell, boolean canMoveExactly, boolean targetStillLegal) {
        if (!actionOpen || windup == null || slot <= windup.startSlot) return null;
        if (windup.cast.origin != currentCell || !targetStillLegal
                || windup.cast.skill.requiresExactMovement() && !canMoveExactly) {
            return Result.CANCEL;
        }
        return windup.cast.skill.dealsDamage() && !response ? Result.FIZZLE : Result.RELEASE;
    }

    public Resolution resolve(int currentCell, boolean canMoveExactly, boolean targetStillLegal) {
        Result result = pendingResult(currentCell, canMoveExactly, targetStillLegal);
        if (result == null) return null;
        actionOpen = false;
        Windup released = windup;
        Resolution resolution = new Resolution(released, result, punchBraced);
        clearWindup();
        if (result == Result.RELEASE && released.cast.skill.isPunch()
                && (released.cast.reefStop || released.cast.isTrackingPunch())) {
            recoilEligible = resolution;
        }
        return resolution;
    }

    public boolean recordReefImpact(Resolution resolution) {
        if (recoilEligible == null || recoilEligible != resolution) return false;
        recoilEligible = null;
        recoil = true;
        reefImpacts++;
        return true;
    }

    public boolean tryShield(int damage) {
        if (shield == null || damage <= 0) return false;
        shield = null;
        shieldExpiresAt = 0;
        return true;
    }

    private void countVoluntary() { voluntary = Math.min(DAMAGE_ACTION_GAP, voluntary + 1); }

    private void clearWindup() {
        startCooldown(windup.cast.skill);
        windup = null;
        response = false;
        punchBraced = false;
    }

    private void startCooldown(Skill skill) {
        long next = slot + skill.cooldown + 1;
        switch (skill.cooldownGroup()) {
            case PUNCH: punchReady = next; break;
            case MIRAGE: mirageReady = next; break;
            case LEAP: leapReady = next; break;
            case SHIELD: shieldReady = next; break;
            default: throw new AssertionError(skill);
        }
    }

    @Override public void storeInBundle(Bundle data) {
        data.put("compute", compute());
        data.put("compute_throttled", throttled());
        data.put("compute_overclocked", overclocked());
        data.put("compute_recharge_progress", compute.rechargeProgress);
        data.put("compute_drain_progress", compute.drainProgress);
        data.put("compute_throttle_progress", compute.throttleProgress);
        if (Double.isFinite(computeTime)) data.put("compute_time", computeTime);
        data.put("rice", rice);
        data.put("voluntary", voluntary);
        data.put("slot", slot);
        data.put("next_action", nextActionId);
        data.put("phase_two", phaseTwo());
        data.put("school_phase", schoolPhase);
        data.put("recoil", recoil);
        data.put("dining", dining);
        data.put("reef_impacts", reefImpacts);
        data.put("denied_landings", deniedLandings);
        data.put("predictions", predictions);
        data.put("correct_predictions", correctPredictions);
        data.put("punch_ready", punchReady);
        data.put("mirage_ready", mirageReady);
        data.put("leap_ready", leapReady);
        data.put("shield_ready", shieldReady);
        if (shield != null) {
            data.put("shield", shield);
            data.put("shield_expires_at", shieldExpiresAt);
        }
        if (windup != null) {
            data.put("cast", windup.cast.store());
            data.put("windup_action", windup.actionId);
            data.put("windup_slot", windup.startSlot);
            data.put("windup_phase_two", windup.phaseTwoAtCast);
            if (windup.overclockedAtCast) data.put("windup_overclocked", true);
            data.put("response", response);
            if (punchBraced) data.put("punch_braced", true);
        }
    }

    @Override public void restoreFromBundle(Bundle data) {
        // Legacy saves keep their action state but start on the new economy's default pool.
        compute.amount = data.contains("compute") ? Math.max(0, Math.min(MAX_COMPUTE, data.getInt("compute")))
                : INITIAL_COMPUTE;
        compute.throttled = compute() < THROTTLE_BELOW
                || compute() < THROTTLE_RECOVERY && data.getBoolean("compute_throttled");
        compute.overclocked = !throttled() && data.getBoolean("compute_overclocked");
        compute.rechargeProgress = data.getDouble("compute_recharge_progress");
        compute.drainProgress = data.getDouble("compute_drain_progress");
        compute.throttleProgress = data.getDouble("compute_throttle_progress");
        computeTime = data.contains("compute_time") ? data.getDouble("compute_time") : Double.NaN;
        rice = data.getInt("rice");
        voluntary = data.getInt("voluntary");
        slot = data.getLong("slot");
        nextActionId = data.getLong("next_action");
        schoolPhase = data.contains("school_phase") ? data.getEnum("school_phase", SchoolPhase.class)
                : (data.getBoolean("phase_two") ? SchoolPhase.SPENT : SchoolPhase.LOCKED);
        recoil = data.getBoolean("recoil");
        dining = data.getBoolean("dining");
        reefImpacts = data.getInt("reef_impacts");
        deniedLandings = data.getInt("denied_landings");
        predictions = data.getInt("predictions");
        correctPredictions = data.getInt("correct_predictions");
        punchReady = data.getLong("punch_ready");
        mirageReady = data.contains("mirage_ready") ? data.getLong("mirage_ready") : 0;
        leapReady = data.getLong("leap_ready");
        shieldReady = data.getLong("shield_ready");
        shield = data.contains("shield") ? data.getEnum("shield", Direction.class) : null;
        shieldExpiresAt = shield == null ? 0
                : data.contains("shield_expires_at") ? data.getLong("shield_expires_at") : slot + 1;
        windup = null;
        response = false;
        punchBraced = false;
        if (data.contains("cast")) {
            Cast cast = Cast.restore(data.getBundle("cast"));
            if (cast.skill != Skill.TAIL_SWEEP) {
                windup = new Windup(cast, data.getLong("windup_action"),
                        data.getLong("windup_slot"), data.getBoolean("windup_phase_two"),
                        data.getBoolean("windup_overclocked"));
                response = data.getBoolean("response");
                punchBraced = response && cast.isTrackingPunch() && data.getBoolean("punch_braced");
            }
        }
        actionOpen = false;
        finishedMealThisSlot = false;
        recoilEligible = null;
    }
}
