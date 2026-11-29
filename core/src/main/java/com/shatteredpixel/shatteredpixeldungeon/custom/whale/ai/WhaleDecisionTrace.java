package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Bounded in-memory diagnostic tape. No raw supplier text, credentials or observation JSON. */
public final class WhaleDecisionTrace {
    public enum Rejection { NONE, STALE, MALFORMED, ILLEGAL, TIMEOUT, TRANSPORT, BUDGET, CANCELLED }
    public enum Executed { NONE, MOVE, ATTACK, CAST, WAIT, FORCED, COMMAND }
    public static final int CAPACITY = 64;
    public static final class Entry {
        private final long decisionId, observationHash;
        private final WhaleCommand.Mode mode;
        private final WhaleCommand command;
        private final boolean accepted;
        private final Rejection rejection;
        private final Executed executed;
        private final int computeDelta;
        private final float worldTimeDelta;
        private Entry(long decisionId, WhaleCommand.Mode mode, long observationHash, WhaleCommand command,
                      boolean accepted, Rejection rejection, Executed executed, int computeDelta, float worldTimeDelta) {
            this.decisionId = decisionId; this.mode = mode; this.observationHash = observationHash;
            this.command = command; this.accepted = accepted; this.rejection = rejection;
            this.executed = executed; this.computeDelta = computeDelta; this.worldTimeDelta = worldTimeDelta;
        }
        public long decisionId() { return decisionId; }
        public WhaleCommand.Mode mode() { return mode; }
        public long observationHash() { return observationHash; }
        public WhaleCommand command() { return command; }
        public boolean accepted() { return accepted; }
        public Rejection rejection() { return rejection; }
        public Executed executed() { return executed; }
        public int computeDelta() { return computeDelta; }
        public float worldTimeDelta() { return worldTimeDelta; }
    }
    private final ArrayDeque<Entry> entries = new ArrayDeque<>(CAPACITY);
    public synchronized void add(long decisionId, WhaleCommand.Mode mode, long observationHash,
                                 WhaleCommand command, boolean accepted, Rejection rejection,
                                 Executed executed, int computeDelta, float worldTimeDelta) {
        if (decisionId <= 0 || Float.isNaN(worldTimeDelta) || Float.isInfinite(worldTimeDelta))
            throw new IllegalArgumentException("invalid trace metrics");
        Objects.requireNonNull(mode); Objects.requireNonNull(rejection); Objects.requireNonNull(executed);
        if (entries.size() == CAPACITY) entries.removeFirst();
        entries.addLast(new Entry(decisionId,mode,observationHash,command,accepted,rejection,
                executed,computeDelta,worldTimeDelta));
    }
    public synchronized List<Entry> entries() {
        return Collections.unmodifiableList(new ArrayList<>(entries));
    }
}
