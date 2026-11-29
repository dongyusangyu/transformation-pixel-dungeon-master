package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Cast;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Resolution;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Skill;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.PunchLine;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.PunchResult;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleTacticalHistory.Result;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/** Validates local casts and applies their committed effects before the current boss action ends. */
public final class WhaleAbilities {

    public interface Arena extends WhaleGeometry.Board {
        int origin();
        boolean active();
        boolean exactMovementAllowed();
        boolean shallowWater(int cell);
        boolean visibleCell(int cell);
        int visibleTargetCell(int actor);
        boolean canHurt(int actor);

        /** Local safety veto; do not publish the answer as a model-observation flag. */
        boolean canRespondTo(int[] cells);
        default boolean canRespondToPunch(int[] cells) { return canRespondTo(cells); }
        default int observedTargetCell(int actor) { return visibleTargetCell(actor); }
        default int observedPunchTargetCell(int actor) { return observedTargetCell(actor); }
        default int trackedPunchAim(WhaleCombat.Windup windup) { return visibleTargetCell(windup.cast().targetId()); }
        default boolean isPlayer(int actor) { return false; }
        default boolean mirageActive() { return false; }
        default boolean canEatRice() { return true; }
        default void applyMirage() { }
        default void recordSkillFact(Skill skill, Result result, Direction detail) { }
        void moveBoss(int cell, boolean charge);

        /** Uses a single normal hit/armor check and returns whether the strike hit. */
        boolean strike(int actor, Skill skill);
        boolean canPush(int actor, int cell);
        void push(int actor, int cell);
    }

    private final WhaleCombat combat;

    public WhaleAbilities(WhaleCombat combat) { this.combat = combat; }

    public boolean punch(Arena arena, Direction direction, int targetId) {
        return commit(arena, Skill.PUNCH, direction, targetId, -1, -1);
    }

    /** The predicted cell must be computed from the local visible trend, never from a command payload. */
    public boolean predictedPunch(Arena arena, Direction direction, int targetId, int prediction) {
        return commit(arena, Skill.PREDICT_PUNCH, direction, targetId, -1, prediction);
    }

    public boolean commit(Arena arena, Skill skill, Direction direction, int targetId, int landing, int prediction) {
        Cast cast = validate(arena, skill, direction, targetId, landing, prediction);
        if (cast == null || !combat.start(cast)) return false;
        if (skill == Skill.MIRAGE) arena.applyMirage();
        return true;
    }

    /** Forecast only: no ticket, resource or RNG mutation. Commit rechecks the same rules. */
    public Cast validate(Arena arena, Skill skill, Direction direction, int targetId, int landing, int prediction) {
        return validate(arena, skill, direction, targetId, landing, prediction, null);
    }

    Cast validate(Arena arena, Skill skill, Direction direction, int targetId, int landing, int prediction,
                  Boolean requestedOverclock) {
        if (skill == null || !arena.active() || !combat.canStart(skill, requestedOverclock)
                || (skill.requiresExactMovement() && !arena.exactMovementAllowed())) return null;
        switch (skill) {
            case PUNCH:
            case PREDICT_PUNCH:
                return validatePunch(arena, skill, direction, targetId, prediction);
            case MIRAGE:
                return direction == null && targetId < 0 && landing < 0 && !arena.mirageActive()
                        ? Cast.mirage(arena.origin()) : null;
            case LEAP:
                return validLanding(arena, arena.origin(), landing) && arena.visibleCell(landing)
                        ? Cast.leap(arena.origin(), landing) : null;
            case SHIELD:
                return direction == null ? null : Cast.shield(arena.origin(), direction);
            case RICE:
                return arena.canEatRice() ? Cast.rice(arena.origin()) : null;
            default:
                throw new AssertionError(skill);
        }
    }

    private Cast validatePunch(Arena arena, Skill skill, Direction direction, int targetId, int prediction) {
        if (targetId < 0) return null;
        int visibleTarget = arena.visibleTargetCell(targetId);
        if (visibleTarget < 0 || !arena.canHurt(targetId)) return null;
        int origin = arena.origin();
        if (skill == Skill.PUNCH) {
            PunchLine line = trackingLine(arena, visibleTarget);
            if (line == null || (direction != null && line.direction() != direction)
                    || !arena.canRespondToPunch(line.dangerCells())) return null;
            return Cast.trackingPunch(targetId, visibleTarget, line);
        }
        if (direction == null || prediction < 0) return null;
        PunchLine line = WhaleGeometry.lockPunch(arena, origin, direction);
        int[] cells = line.dangerCells();
        if (!contains(cells, prediction) || !arena.canRespondToPunch(cells)) return null;
        return Cast.prediction(origin, direction, targetId, prediction, cells,
                line.firstStaticStop(), line.reefStop());
    }

    static PunchLine trackingLine(Arena arena, int aim) {
        return trackingLine(arena, arena.origin(), aim);
    }

    static PunchLine trackingLine(WhaleGeometry.Board board, int origin, int aim) {
        if (aim < 0 || aim >= board.width() * board.height() || aim == origin) return null;
        PunchLine line = WhaleGeometry.aimPunch(board, origin, aim);
        return contains(line.dangerCells(), aim) ? line : null;
    }

    public boolean leap(Arena arena, int landing) {
        return commit(arena, Skill.LEAP, null, -1, landing, -1);
    }

    public boolean shield(Arena arena, Direction facing) {
        return commit(arena, Skill.SHIELD, facing, -1, -1, -1);
    }

    public boolean rice(Arena arena) {
        return commit(arena, Skill.RICE, null, -1, -1, -1);
    }

    /** Freeze the final aim once, so the warning and the actual charge use the same line. */
    static final class PreparedRelease {
        final WhaleCombat.Windup ticket;
        final Cast cast;
        final PunchLine tracked;

        PreparedRelease(WhaleCombat.Windup ticket, Cast cast, PunchLine tracked) {
            this.ticket = ticket;
            this.cast = cast;
            this.tracked = tracked;
        }
    }

    PreparedRelease prepareRelease(Arena arena) {
        WhaleCombat.Windup windup = combat.windup();
        if (windup == null || !arena.active()) return null;
        Cast cast = windup.cast();
        int aim = cast.isTrackingPunch() && cast.origin() == arena.origin() && arena.exactMovementAllowed()
                ? arena.trackedPunchAim(windup) : -1;
        PunchLine tracked = cast.isTrackingPunch() ? trackingLine(arena, aim) : null;
        if (tracked != null) cast = Cast.trackingPunch(cast.targetId(), aim, tracked);
        return new PreparedRelease(windup, cast, tracked);
    }

    boolean willReleasePunch(Arena arena, PreparedRelease prepared) {
        return prepared != null && prepared.ticket == combat.windup() && prepared.cast.skill().isPunch()
                && combat.pendingResult(arena.origin(), arena.exactMovementAllowed(), legalRelease(arena, prepared))
                == WhaleCombat.Result.RELEASE;
    }

    private boolean legalRelease(Arena arena, PreparedRelease prepared) {
        Cast cast = prepared.cast;
        if (cast.isTrackingPunch()) return prepared.tracked != null;
        if (cast.skill() == Skill.LEAP) return validLanding(arena, cast.origin(), cast.landing());
        return cast.targetId() < 0 || arena.canHurt(cast.targetId());
    }

    public Resolution release(Arena arena) {
        return release(arena, prepareRelease(arena), null);
    }

    /** A resolution ticket is consumed before effects, so re-entrant damage cannot release it again. */
    Resolution release(Arena arena, PreparedRelease prepared, Consumer<Cast> beginPunchAnimation) {
        if (!arena.active()) {
            combat.interrupt();
            return null;
        }
        if (prepared == null || prepared.ticket != combat.windup()) return null;
        Cast cast = prepared.cast;
        boolean legal = legalRelease(arena, prepared);
        Resolution resolution = combat.resolve(arena.origin(), arena.exactMovementAllowed(), legal);
        if (resolution == null) return null;
        if (cast.skill() == Skill.LEAP && !legal && arena.occupantId(cast.landing()) >= 0)
            combat.noteDeniedLanding();
        if (resolution.result() != WhaleCombat.Result.RELEASE) {
            if (cast.skill() == Skill.LEAP) arena.recordSkillFact(cast.skill(), Result.FAILED, null);
            if (cast.isTrackingPunch()) arena.recordSkillFact(cast.skill(), Result.FAILED, null);
            return resolution;
        }
        if (cast.skill() == Skill.PREDICT_PUNCH && cast.predictedCell() >= 0
                && arena.occupantId(cast.predictedCell()) == cast.targetId()) combat.noteCorrectPrediction();

        if (cast.skill().isPunch()) {
            if (prepared.tracked != null) resolution.releasedCast(cast);
            if (beginPunchAnimation != null) beginPunchAnimation.accept(cast);
            releasePunch(arena, resolution, prepared.tracked);
        } else if (cast.skill() == Skill.LEAP) {
            arena.moveBoss(cast.landing(), false);
            if (arena.active()) arena.recordSkillFact(cast.skill(),
                    arena.origin() == cast.landing() ? Result.LANDED : Result.FAILED, null);
        }
        return resolution;
    }

    private void releasePunch(Arena arena, Resolution resolution, PunchLine tracked) {
        Cast cast = resolution.releasedCast();
        PunchLine line = tracked == null ? WhaleGeometry.restorePunch(cast.origin(), cast.direction(), cast.dangerCells(),
                cast.firstStaticStop(), cast.reefStop()) : tracked;
        PunchResult stop = WhaleGeometry.tracePunch(arena, line);
        int[] cells = WhaleGeometry.reachedPunchCells(arena, line, stop);
        // Capture sight before the charge moves the boss. Never infer the
        // direction of a target that is no longer visible.
        int visibleTarget = cast.targetId() < 0 ? -1 : tracked != null
                ? arena.observedPunchTargetCell(cast.targetId()) : arena.observedTargetCell(cast.targetId());
        int[] threatened = cast.dangerCells();
        boolean dodged = visibleTarget >= 0 && !contains(threatened, visibleTarget);
        Direction dodgeSide = dodged ? nearestThreatDirection(arena.width(), threatened, visibleTarget) : null;
        int[] occupants = new int[cells.length];
        boolean[] observed = new boolean[cells.length];
        for (int i = 0; i < cells.length; i++) {
            occupants[i] = arena.occupantId(cells[i]);
            observed[i] = occupants[i] >= 0 && (tracked != null
                    ? arena.observedPunchTargetCell(occupants[i]) : arena.observedTargetCell(occupants[i])) == cells[i];
        }
        if (stop.lastPassableCell() >= 0 && stop.lastPassableCell() != cast.origin()) {
            arena.moveBoss(stop.lastPassableCell(), true);
        }
        Set<Integer> struck = new HashSet<>();
        boolean hit = false;
        for (int i = 0; i < cells.length; i++) {
            if (!arena.active() || arena.origin() != stop.lastPassableCell()) return;
            int actor = occupants[i], cell = cells[i];
            // Native moves and strike callbacks may change the board. Never hit an
            // actor who appeared after the charge began, or beyond its original stop.
            if (actor >= 0 && arena.occupantId(cell) == actor && arena.canHurt(actor)
                    && !struck.contains(actor) && contains(WhaleGeometry.reachedPunchCells(arena, line, stop), cell)) {
                struck.add(actor);
                if (resolution.punchBraced() && arena.isPlayer(actor)) {
                    dodged |= observed[i];
                    continue;
                }
                boolean connected = arena.strike(actor, cast.skill());
                hit |= observed[i] && connected;
                dodged |= observed[i] && !connected;
                if (connected && tracked != null && arena.active() && arena.origin() == stop.lastPassableCell()
                        && arena.occupantId(cell) == actor) {
                    int push = WhaleGeometry.punchPushCell(arena, cast.origin(), cell);
                    if (push >= 0 && arena.canPush(actor, push)) arena.push(actor, push);
                }
            }
        }
        if (struck.isEmpty() && stop.reefRecoil() && arena.active() && arena.origin() == stop.lastPassableCell()) {
            if (WhaleGeometry.stillAtPunchReef(arena, line, arena.origin()) && combat.recordReefImpact(resolution)) {
                arena.recordSkillFact(cast.skill(), Result.REEF, null);
                return;
            }
        }
        if (arena.active()) arena.recordSkillFact(cast.skill(),
                hit ? Result.HIT : dodged ? Result.DODGED : Result.MISSED, dodgeSide);
    }

    /** Coarse side of the telegraphed strip, not a reconstruction of the target's path. */
    private static Direction nearestThreatDirection(int width, int[] threatened, int target) {
        long bestDistance = Long.MAX_VALUE;
        int closest = -1;
        for (int cell : threatened) {
            long dx = cell % width - target % width, dy = cell / width - target / width;
            long distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                bestDistance = distance;
                closest = cell;
            }
        }
        return closest < 0 ? null : WhaleLocalPolicy.fromTo(width, closest, target);
    }

    private static boolean validLanding(Arena arena, int origin, int landing) {
        return WhaleGeometry.canLeap(arena, origin, landing) && arena.shallowWater(landing);
    }

    private static boolean contains(int[] cells, int cell) {
        for (int candidate : cells) if (candidate == cell) return true;
        return false;
    }
}
