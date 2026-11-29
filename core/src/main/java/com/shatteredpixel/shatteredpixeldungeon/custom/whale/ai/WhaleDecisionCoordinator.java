package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import com.watabou.utils.Bundle;

import java.util.Objects;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleDecisionTrace.Rejection;

/** Async, single-flight policy selection only. Never executes an Actor action. */
public final class WhaleDecisionCoordinator {
    public static final long DIRECT_TIMEOUT_MILLIS = 30_000L;

    public enum Status { PENDING, MODEL, LOCAL, RETIRED }
    public interface Clock { long millis(); }
    public interface Wake { void wake(); }
    public interface Cancellable { void cancel(); }
    public interface Completion { void done(Outcome result); }
    public interface Transport {
        Cancellable submit(Ticket ticket, String observationJson, long deadlineMillis, Completion completion);
    }
    public static final class Ticket {
        public final long sessionId, bossId, decisionId, snapshotVersion, profileVersion;
        public final WhaleCommand.Mode mode;
        public Ticket(long sessionId, long bossId, long decisionId, long snapshotVersion,
                      long profileVersion, WhaleCommand.Mode mode) {
            if (sessionId == 0 || bossId == 0 || decisionId <= 0 || snapshotVersion < 0 || profileVersion < 0)
                throw new IllegalArgumentException("invalid decision identity");
            this.sessionId = sessionId; this.bossId = bossId; this.decisionId = decisionId;
            this.snapshotVersion = snapshotVersion; this.profileVersion = profileVersion;
            this.mode = Objects.requireNonNull(mode);
        }
        @Override public boolean equals(Object other) {
            if (!(other instanceof Ticket)) return false;
            Ticket t = (Ticket) other;
            return sessionId == t.sessionId && bossId == t.bossId && decisionId == t.decisionId
                    && snapshotVersion == t.snapshotVersion && profileVersion == t.profileVersion && mode == t.mode;
        }
        @Override public int hashCode() { return Objects.hash(sessionId,bossId,decisionId,snapshotVersion,profileVersion,mode); }
    }
    public static final class Decision {
        private final Status status;
        private final WhaleCommand command;
        private final Rejection rejection;
        private final RequestTiming timing;
        private final String diagnosticCode;
        private final int httpStatus;
        private Decision(Status status, WhaleCommand command, Rejection rejection) {
            this(status, command, rejection, null, null, 0);
        }
        private Decision(Status status, WhaleCommand command, Rejection rejection, RequestTiming timing,
                         String diagnosticCode, int httpStatus) {
            this.status = status; this.command = command; this.rejection = rejection;
            this.timing = timing;
            this.diagnosticCode = diagnosticCode;
            this.httpStatus = httpStatus;
        }
        public Status status() { return status; }
        public WhaleCommand command() { return command; }
        public Rejection rejection() { return rejection; }
        public RequestTiming timing() { return timing; }
        public String diagnosticCode() { return diagnosticCode; }
        public int httpStatus() { return httpStatus; }
    }
    /** Monotonic request timing, independent of when the actor picks up the result. */
    public static final class RequestTiming {
        private final long startedAt, deadline;
        private volatile long finishedAt = Long.MAX_VALUE;
        private boolean dispatched;

        private RequestTiming(long startedAt, long duration) {
            this.startedAt = startedAt;
            this.deadline = saturatingAdd(startedAt, duration);
        }
        public long deadlineMillis() { return deadline; }
        public boolean dispatched() { return dispatched; }
        public long elapsedMillis(long now) {
            return Math.max(0L, Math.min(Math.min(now, finishedAt), deadline) - startedAt);
        }
    }
    public enum OutcomeKind { SUCCESS, ERROR, RATE_LIMIT, TIMEOUT, MALFORMED, CANCELLED }
    public static final class Outcome {
        final OutcomeKind kind;
        final String visibleText;
        final long retryAfterMillis;
        final String diagnosticCode;
        final int httpStatus;
        private Outcome(OutcomeKind kind, String text, long retry, String diagnosticCode, int httpStatus) {
            this.kind = kind; this.visibleText = text; this.retryAfterMillis = retry;
            // Callers supply only fixed internal labels, never provider text. Also reject arbitrary-form strings.
            this.diagnosticCode = diagnosticCode != null && diagnosticCode.matches("[A-Z][A-Z0-9_]{0,63}")
                    ? diagnosticCode : null;
            this.httpStatus = httpStatus >= 100 && httpStatus <= 599 ? httpStatus : 0;
        }
        public static Outcome success(String visibleText) { return success(visibleText, 0); }
        public static Outcome success(String visibleText, int httpStatus) {
            return new Outcome(OutcomeKind.SUCCESS, visibleText, 0, null, httpStatus);
        }
        public static Outcome error() { return error(null, 0); }
        public static Outcome error(String diagnosticCode) { return error(diagnosticCode, 0); }
        public static Outcome error(String diagnosticCode, int httpStatus) {
            return new Outcome(OutcomeKind.ERROR, null, 0, diagnosticCode, httpStatus);
        }
        public static Outcome rateLimited(long retryAfterMillis) { return rateLimited(retryAfterMillis, 0); }
        public static Outcome rateLimited(long retryAfterMillis, int httpStatus) {
            return new Outcome(OutcomeKind.RATE_LIMIT, null, retryAfterMillis, null, httpStatus);
        }
        public static Outcome timeout() { return new Outcome(OutcomeKind.TIMEOUT, null, 0, null, 0); }
        public static Outcome malformed() { return malformed(null, 0); }
        public static Outcome malformed(String diagnosticCode) { return malformed(diagnosticCode, 0); }
        public static Outcome malformed(String diagnosticCode, int httpStatus) {
            return new Outcome(OutcomeKind.MALFORMED, null, 0, diagnosticCode, httpStatus);
        }
        public static Outcome cancelled() { return new Outcome(OutcomeKind.CANCELLED, null, 0, null, 0); }
    }
    private static final String TACTICAL = "whale_tactical_attempts", DIRECT = "whale_direct_attempts";
    private static final String COOLDOWN = "whale_rate_cooldown";
    private final Clock clock;
    private final Transport transport;
    private final Wake wake;
    private Ticket current, delivered;
    private long boundSession, boundBoss, highestDecision;
    private Cancellable inFlight;
    private WhaleCommand ready;
    private Status state;
    private Rejection fallback = Rejection.NONE;
    private String diagnosticCode;
    private int httpStatus;
    private RequestTiming timing;
    private long cooldownUntil;
    private int tacticalAttempts, directAttempts;

    public WhaleDecisionCoordinator(Clock clock, Transport transport, Wake wake) {
        this.clock = Objects.requireNonNull(clock);
        this.transport = Objects.requireNonNull(transport);
        this.wake = Objects.requireNonNull(wake);
    }
    public synchronized Decision begin(Ticket ticket, String immutableObservationJson) {
        return begin(ticket, immutableObservationJson, true);
    }

    /** Phase is authoritative local combat state, never supplied by the model. */
    public synchronized Decision begin(Ticket ticket, String immutableObservationJson, boolean phaseTwo) {
        return begin(ticket, immutableObservationJson, phaseTwo, true);
    }

    /** Pressure is an engine forecast of a decisive attack or escape, never a model claim. */
    public synchronized Decision begin(Ticket ticket, String immutableObservationJson, boolean phaseTwo, boolean pressure) {
        Objects.requireNonNull(ticket);
        if (boundSession != 0 && (ticket.sessionId != boundSession || ticket.bossId != boundBoss))
            return decision(Status.RETIRED,null);
        if (current != null) return current.equals(ticket) ? currentDecision() : decision(Status.LOCAL, null);
        if (ticket.decisionId <= highestDecision || ticket.equals(delivered)) return decision(Status.RETIRED,null);
        if (boundSession == 0) { boundSession = ticket.sessionId; boundBoss = ticket.bossId; }
        highestDecision = ticket.decisionId;
        int reserve = phaseTwo ? 0 : 2;
        int tacticalLimit = !phaseTwo && !pressure ? 2 : 6 - reserve;
        // A direct controller gets more opening choices, but ordinary movement
        // must not consume all ten first-phase posts before an actual threat arrives.
        int directLimit = !phaseTwo && !pressure ? 4 : 12 - reserve;
        if (ticket.mode == WhaleCommand.Mode.LOCAL || clock.millis() < cooldownUntil
                || tacticalAttempts + directAttempts >= 12 - reserve
                || ticket.mode == WhaleCommand.Mode.TACTICAL && tacticalAttempts >= tacticalLimit
                || ticket.mode == WhaleCommand.Mode.DIRECT && directAttempts >= directLimit
                || immutableObservationJson == null) {
            return decision(Status.LOCAL,null);
        }
        long duration = ticket.mode == WhaleCommand.Mode.DIRECT ? DIRECT_TIMEOUT_MILLIS : 8_000L;
        timing = new RequestTiming(clock.millis(), duration);
        current = ticket; state = Status.PENDING; ready = null; fallback = Rejection.NONE;
        diagnosticCode = null; httpStatus = 0;
        // An attempted dispatch consumes budget even if the async operation fails immediately.
        if (ticket.mode == WhaleCommand.Mode.TACTICAL) tacticalAttempts++; else directAttempts++;
        try {
            Cancellable request = transport.submit(ticket, immutableObservationJson, timing.deadline,
                    outcome -> complete(ticket,outcome));
            if (current != null && current.equals(ticket)) {
                inFlight = request;
                timing.dispatched = request != null;
            }
            if (request == null && state == Status.PENDING) {
                if (ticket.mode == WhaleCommand.Mode.TACTICAL) tacticalAttempts--; else directAttempts--;
                state = Status.LOCAL;
                fallback = Rejection.TRANSPORT;
                diagnosticCode = "NOT_DISPATCHED";
                wake.wake();
            }
        } catch (RuntimeException failure) {
            if (current != null && current.equals(ticket) && state == Status.PENDING)
                failCurrent(Rejection.TRANSPORT, "TRANSPORT", 0, 0);
        }
        return currentDecision();
    }
    public synchronized Decision take(Ticket ticket) {
        if (ticket == null || ticket.equals(delivered)) return decision(Status.RETIRED,null);
        if (!ticket.equals(current)) return decision(Status.RETIRED,null);
        // DIRECT cuts off the reply, not the actor's next opportunity to read an already timely reply.
        if (clock.millis() >= timing.deadline && (state == Status.PENDING
                || (state == Status.MODEL && ticket.mode == WhaleCommand.Mode.TACTICAL)))
            failCurrent(Rejection.TIMEOUT, "TIMEOUT", 0, 0);
        if (state == Status.PENDING) return decision(Status.PENDING,null);
        Decision result = currentDecision();
        if (state == Status.MODEL) delivered = ticket;
        current = null; inFlight = null; ready = null; state = null; timing = null;
        return result;
    }
    public synchronized boolean cancel(Ticket ticket) {
        if (ticket == null || !ticket.equals(current)) return false;
        if (inFlight != null) inFlight.cancel();
        current = null; inFlight = null; ready = null; state = null; timing = null;
        wake.wake();
        return true;
    }
    public synchronized boolean accepted(Ticket ticket) {
        if (ticket == null || !ticket.equals(delivered)) return false;
        delivered = null;
        return true;
    }
    public synchronized boolean reject(Ticket ticket) {
        if (ticket == null || !ticket.equals(delivered)) return false;
        delivered = null;
        return true;
    }

    /** A delivered answer was not executed. Retire the ticket without trying it again. */
    public synchronized void discard(Ticket ticket) {
        if (ticket != null && ticket.equals(delivered)) delivered = null;
    }
    private synchronized void complete(Ticket ticket, Outcome outcome) {
        if (ticket == null || !ticket.equals(current) || state != Status.PENDING) return;
        timing.finishedAt = clock.millis();
        if (timing.finishedAt >= timing.deadline) { failCurrent(Rejection.TIMEOUT, "TIMEOUT", 0, 0); return; }
        if (outcome == null) { failCurrent(Rejection.TRANSPORT, "TRANSPORT", 0, 0); return; }
        switch (outcome.kind) {
            case ERROR:
                failCurrent(Rejection.TRANSPORT, outcome.diagnosticCode == null ? "TRANSPORT" : outcome.diagnosticCode,
                        outcome.httpStatus, 0);
                break;
            case RATE_LIMIT:
                failCurrent(Rejection.TRANSPORT, "RATE_LIMIT", outcome.httpStatus, Math.max(60000, outcome.retryAfterMillis));
                break;
            case TIMEOUT:
                failCurrent(Rejection.TIMEOUT, "TIMEOUT", 0, 0);
                break;
            case MALFORMED:
                failCurrent(Rejection.MALFORMED, outcome.diagnosticCode == null ? "ENVELOPE_INVALID" : outcome.diagnosticCode,
                        outcome.httpStatus, 0);
                break;
            case CANCELLED:
                state = Status.LOCAL;
                fallback = Rejection.CANCELLED;
                diagnosticCode = "CANCELLED";
                wake.wake();
                break;
            case SUCCESS:
                try {
                    ready = WhaleCommand.Codec.decode(ticket.mode, outcome.visibleText);
                    state = Status.MODEL;
                    wake.wake();
                } catch (WhaleCommand.Invalid invalid) {
                    failCurrent(Rejection.MALFORMED, "COMMAND_PARSE_" + invalid.reason().name(), outcome.httpStatus, 0);
                }
                break;
        }
    }
    private void failCurrent(Rejection reason, String diagnosticCode, int httpStatus, long cooldown) {
        state = Status.LOCAL; ready = null;
        fallback = reason;
        this.diagnosticCode = diagnosticCode;
        this.httpStatus = httpStatus;
        if (inFlight != null) inFlight.cancel();
        if (cooldown > 0) cooldownUntil = saturatingAdd(clock.millis(), cooldown);
        wake.wake();
    }
    private Decision currentDecision() {
        return new Decision(state, ready, fallback, timing, diagnosticCode, httpStatus);
    }
    private static Decision decision(Status status, WhaleCommand command) {
        return new Decision(status, command, status == Status.PENDING ? Rejection.TIMEOUT
                : status == Status.RETIRED ? Rejection.STALE : status == Status.LOCAL ? Rejection.BUDGET : Rejection.NONE);
    }
    private static long saturatingAdd(long left, long right) {
        return left > Long.MAX_VALUE-right ? Long.MAX_VALUE : left+right;
    }
    public synchronized int tacticalAttempts() { return tacticalAttempts; }
    public synchronized int directAttempts() { return directAttempts; }
    public synchronized void storeInBundle(Bundle bundle) {
        bundle.put(TACTICAL,tacticalAttempts); bundle.put(DIRECT,directAttempts);
        bundle.put(COOLDOWN,Math.max(0,cooldownUntil-clock.millis()));
    }
    public synchronized void restoreFromBundle(Bundle bundle) {
        if (inFlight != null) inFlight.cancel();
        current = null; inFlight = null; delivered = null; ready = null; state = null; timing = null;
        boundSession = boundBoss = highestDecision = 0;
        tacticalAttempts = clamp(bundle.getInt(TACTICAL),0,6);
        directAttempts = clamp(bundle.getInt(DIRECT),0,12);
        cooldownUntil = saturatingAdd(clock.millis(),Math.max(0,bundle.getLong(COOLDOWN)));
    }
    private static int clamp(int value, int min, int max) { return Math.max(min,Math.min(max,value)); }
}
