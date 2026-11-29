package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

/** Opt-in producer for immutable scheduler and combat observations. */
public final class AgentMinGameplayDiagnostics implements AutoCloseable {
    private static final int CAPACITY = 512;
    private static final AtomicReference<AgentMinGameplayDiagnostics> active = new AtomicReference<>();

    public static AgentMinGameplayDiagnostics current() { return active.get(); }

    public void install() {
        if (!active.compareAndSet(null, this)) throw new IllegalStateException("DIAGNOSTICS_ALREADY_ENABLED");
    }

    @Override public void close() { active.compareAndSet(this, null); }

    private final long startedNanos = System.nanoTime();
    private final String[] events = new String[CAPACITY];
    private long sequence;
    private String requestId;
    private String parentRequestId;
    private volatile SchedulerMark scheduler = new SchedulerMark("not_started", 0, null, 0, false);

    public synchronized void request(String id, String parentId) {
        requestId = id;
        parentRequestId = parentId;
    }

    public synchronized void actor(String phase, int id, Class<?> actorType, float time) {
        scheduler = new SchedulerMark(phase, id, actorType == null ? null : className(actorType), time, false);
    }

    public synchronized void actorRemoved(int id) {
        SchedulerMark previous = scheduler;
        if (id > 0 && previous.id == id) {
            scheduler = new SchedulerMark(previous, true);
        }
    }

    public synchronized JsonValue actors(boolean playerInput, boolean inGame, long frameAgeMillis) {
        SchedulerMark mark = scheduler;
        JsonValue result = object();
        result.addChild("view", new JsonValue("debug"));
        boolean idle = playerInput && (mark.phase.equals("scheduler_idle") || mark.phase.equals("waiting_callback")
                || mark.phase.equals("not_started"));
        result.addChild("phase", new JsonValue(!inGame ? "outside_game" : idle ? "player_input" : mark.phase));
        result.addChild("actorId", inGame && mark.id > 0 && !idle ? new JsonValue(mark.id) : nil());
        result.addChild("actorType", new JsonValue(!inGame || idle ? null : mark.actorType));
        result.addChild("actorTime", Float.isNaN(mark.time) || Float.isInfinite(mark.time)
                || !inGame || mark.phase.equals("not_started") || mark.phase.equals("stopped") ? nil() : new JsonValue(mark.time));
        result.addChild("actorRemoved", new JsonValue(inGame && !idle && mark.removed));
        result.addChild("phaseAgeMillis", inGame ? new JsonValue(Math.max(0, System.nanoTime() - mark.nanos) / 1_000_000L) : nil());
        result.addChild("frameAgeMillis", frameAgeMillis < 0 ? nil() : new JsonValue(frameAgeMillis));
        result.addChild("requestId", new JsonValue(requestId));
        result.addChild("parentRequestId", new JsonValue(parentRequestId));
        return result;
    }

    public synchronized void combat(String outcome, int targetId, Object source, int requested,
                                    int preShield, int absorbed, int hpLost, Set<DamageTag> tags) {
        JsonValue event = event("damage", targetId);
        event.addChild("outcome", new JsonValue(outcome));
        Class<?> sourceType = source instanceof Class ? (Class<?>) source : source == null ? null : source.getClass();
        event.addChild("source", new JsonValue(sourceType == null ? null : className(sourceType)));
        int sourceId = source instanceof Actor ? ((Actor) source).diagnosticId() : 0;
        event.addChild("sourceId", sourceId > 0 ? new JsonValue(sourceId) : nil());
        event.addChild("requested", new JsonValue(requested));
        event.addChild("preShield", preShield < 0 ? nil() : new JsonValue(preShield));
        event.addChild("absorbed", new JsonValue(absorbed));
        event.addChild("hpLost", new JsonValue(hpLost));
        JsonValue labels = new JsonValue(JsonValue.ValueType.array);
        if (tags != null) for (DamageTag tag : tags) labels.addChild(new JsonValue(tag.name()));
        event.addChild("tags", labels);
        append(event);
    }

    public synchronized void death(int targetId) { append(event("death", targetId)); }

    public synchronized void knockback(int targetId, int from, int to) {
        JsonValue event = event("knockback", targetId);
        event.addChild("from", new JsonValue(from));
        event.addChild("to", new JsonValue(to));
        append(event);
    }

    public synchronized String recentDamage(int limit) {
        return damage(Math.max(0, sequence - limit), limit);
    }

    public synchronized String damage(long after, int limit) {
        if (after < 0 || after > sequence || limit < 1 || limit > 256) {
            throw new IllegalArgumentException("INVALID_EVENT_CURSOR_OR_LIMIT");
        }
        long oldest = sequence == 0 ? 0 : Math.max(1, sequence - CAPACITY + 1);
        long next = after;
        StringBuilder json = new StringBuilder("{\"view\":\"debug\",\"events\":[");
        long first = Math.max(after + 1, oldest);
        for (long i = first; i <= sequence && i - first < limit; i++) {
            if (next != after) json.append(',');
            json.append(events[(int) ((i - 1) % CAPACITY)]);
            next = i;
        }
        return json.append("],\"oldestSequence\":").append(oldest)
                .append(",\"latestSequence\":").append(sequence)
                .append(",\"nextCursor\":").append(next)
                .append(",\"gap\":").append(after < oldest - 1)
                .append(",\"hasMore\":").append(next < sequence).append('}').toString();
    }

    private JsonValue event(String type, int targetId) {
        JsonValue event = object();
        event.addChild("sequence", new JsonValue(sequence + 1));
        event.addChild("timeMillis", new JsonValue((System.nanoTime() - startedNanos) / 1_000_000L));
        event.addChild("type", new JsonValue(type));
        event.addChild("targetId", targetId > 0 ? new JsonValue(targetId) : nil());
        event.addChild("requestId", new JsonValue(requestId));
        event.addChild("parentRequestId", new JsonValue(parentRequestId));
        return event;
    }

    private void append(JsonValue event) {
        events[(int) (sequence % CAPACITY)] = event.toJson(JsonWriter.OutputType.json);
        sequence++;
    }

    private static String className(Class<?> type) {
        String name = type.getName();
        return name.substring(name.lastIndexOf('.') + 1);
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static JsonValue nil() { return new JsonValue(JsonValue.ValueType.nullValue); }

    private static final class SchedulerMark {
        final String phase;
        final int id;
        final String actorType;
        final float time;
        final long nanos;
        final boolean removed;

        SchedulerMark(String phase, int id, String actorType, float time, boolean removed) {
            this(phase, id, actorType, time, removed, System.nanoTime());
        }

        SchedulerMark(SchedulerMark previous, boolean removed) {
            this(previous.phase, previous.id, previous.actorType, previous.time, removed, previous.nanos);
        }

        private SchedulerMark(String phase, int id, String actorType, float time, boolean removed, long nanos) {
            this.phase = phase;
            this.id = id;
            this.actorType = actorType;
            this.time = time;
            this.removed = removed;
            this.nanos = nanos;
        }
    }
}
