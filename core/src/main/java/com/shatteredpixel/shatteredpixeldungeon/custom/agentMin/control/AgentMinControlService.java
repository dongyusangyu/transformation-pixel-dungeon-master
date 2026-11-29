package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.LongSupplier;

/** Transport-independent coordinator. Only the game thread may take and finish work. */
public final class AgentMinControlService {
    private final LongSupplier clock;
    private final int capacity;
    private final long windowMillis;
    private final long leaseMillis;
    private final String sessionId = UUID.randomUUID().toString();
    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private final AgentMinDiagnostics diagnostics;
    private final AgentMinGameplayDiagnostics gameplayDiagnostics;
    private String windowId = UUID.randomUUID().toString();
    private long windowExpires;
    private String owner = "manual";
    private String controlToken;
    private long leaseExpires;
    private Entry active;
    private Entry suspendedParent;
    private String lastProgressMillis = "";

    public AgentMinControlService() {
        this(null);
    }

    public AgentMinControlService(AgentMinGameplayDiagnostics gameplayDiagnostics) {
        this(() -> System.nanoTime() / 1_000_000L, 256, 300_000, 30_000, gameplayDiagnostics);
    }

    public AgentMinControlService(LongSupplier clock, int capacity, long windowMillis, long leaseMillis) {
        this(clock, capacity, windowMillis, leaseMillis, null);
    }

    private AgentMinControlService(LongSupplier clock, int capacity, long windowMillis, long leaseMillis,
                                   AgentMinGameplayDiagnostics gameplayDiagnostics) {
        if (clock == null || capacity < 1 || windowMillis < 1 || leaseMillis < 1) {
            throw new IllegalArgumentException("INVALID_CONFIGURATION");
        }
        this.clock = clock;
        this.capacity = capacity;
        this.windowMillis = windowMillis;
        this.leaseMillis = leaseMillis;
        long now = clock.getAsLong();
        windowExpires = now + windowMillis;
        diagnostics = new AgentMinDiagnostics(now);
        this.gameplayDiagnostics = gameplayDiagnostics;
    }

    public String sessionId() { return sessionId; }

    public AgentMinDiagnostics diagnostics() { return diagnostics; }
    public AgentMinGameplayDiagnostics gameplayDiagnostics() { return gameplayDiagnostics; }

    /** Copies the last observed state without lease/window maintenance or reading the clock. */
    public synchronized Map<String, String> diagnosticState() {
        Map<String, String> state = new LinkedHashMap<>();
        state.put("activeRequestId", active == null ? "" : active.command.requestId);
        state.put("activeOperation", active == null ? "" : AgentMinDiagnostics.publicOperation(active.command.operation));
        state.put("activeState", active == null ? "idle" : active.result.state);
        state.put("effectsStarted", Boolean.toString(active != null && active.result.effectsStarted));
        state.put("parentRequestId", active == null ? "" : active.parentRequestId);
        state.put("lastProgressMillis", active == null ? lastProgressMillis : active.lastProgressMillis);
        return state;
    }

    public synchronized String requestWindowId() {
        maintain();
        return windowId;
    }

    public synchronized String owner() {
        maintain();
        return owner;
    }

    public synchronized boolean holdsControl(AgentMinCommand command) {
        maintain();
        return owns(command.controlToken);
    }

    public synchronized String restRequestId() {
        return runningRest() && owns(active.command.controlToken) ? active.command.requestId : "";
    }

    private boolean runningRest() {
        return active != null && active.result.state.equals("running") && active.result.effectsStarted
                && active.command.operation.equals("act.rest");
    }

    public int capacity() { return capacity; }
    public long leaseMillis() { return leaseMillis; }
    public long windowMillis() { return windowMillis; }

    public synchronized String acquire(String client) {
        maintain();
        if (client == null || client.trim().isEmpty() || client.length() > 128) {
            throw new IllegalArgumentException("INVALID_CLIENT");
        }
        if (controlToken != null) throw new IllegalStateException("CONTROL_BUSY");
        owner = "cli";
        controlToken = UUID.randomUUID().toString();
        leaseExpires = clock.getAsLong() + leaseMillis;
        diagnostics.control("controlAcquired", owner, clock.getAsLong());
        return controlToken;
    }

    public synchronized void renew(String token) {
        requireControl(token);
        long previous = leaseExpires;
        leaseExpires = clock.getAsLong() + leaseMillis;
        if (leaseExpires != previous) diagnostics.control("leaseRenewed", owner, clock.getAsLong());
    }

    public synchronized void release(String token) {
        requireControl(token);
        relinquishControl("controlReleased");
    }

    public synchronized void manualTakeover() {
        relinquishControl("manualTakeover");
    }

    private void relinquishControl(String type) {
        boolean changed = controlToken != null || !owner.equals("manual");
        owner = "manual";
        controlToken = null;
        if (changed) diagnostics.control(type, owner, clock.getAsLong());
        if (active != null && active.result.state.equals("accepted")) {
            finish(active, AgentMinCommandResult.status(active.command.requestId, "cancelled", "NO_CONTROL", false));
        }
    }

    public synchronized AgentMinCommandResult submit(AgentMinCommand command) {
        maintain();
        if (!sessionId.equals(command.sessionId)) return reject(command, "SESSION_CHANGED");
        Entry known = entries.get(command.requestId);
        if (known != null) {
            return known.command.samePayload(command) ? known.result : reject(command, "REQUEST_CONFLICT");
        }
        if (!windowId.equals(command.requestWindowId)) return reject(command, "REQUEST_EXPIRED");
        if (!owns(command.controlToken)) return reject(command, "NO_CONTROL");
        boolean stop = command.operation.equals("act.stop");
        boolean child = active != null && suspendedParent == null
                && active.command.requestId.equals(command.arguments.get("parentRequestId"))
                && (stop ? runningRest() && active.command.controlToken.equals(command.controlToken)
                         : active.result.state.equals("awaiting_input") && isInputOperation(command.operation));
        if (!child && (active != null || stop && command.arguments.containsKey("parentRequestId"))) return reject(command, "NOT_READY");
        if (entries.size() >= capacity) return reject(command, "REQUEST_CAPACITY");
        if (active != null) suspendedParent = active;
        active = new Entry(command, windowExpires, suspendedParent == null ? "" : suspendedParent.command.requestId);
        entries.put(command.requestId, active);
        record(active, "accepted", active.result);
        return active.result;
    }

    private static boolean isInputOperation(String operation) {
        return isUiInputOperation(operation) || operation.equals("selection.cell")
                || operation.equals("selection.item") || operation.equals("selection.option") || operation.equals("selection.tab")
                || operation.equals("selection.scroll") || operation.equals("selection.cancel");
    }

    public static boolean isUiInputOperation(String operation) {
        return operation.equals("ui.activate") || operation.equals("ui.scroll")
                || operation.equals("ui.input") || operation.equals("ui.back");
    }

    /** Guard checks the actual run/scene/world revision immediately before dispatch. */
    public synchronized AgentMinCommand takeNext(Function<AgentMinCommand, String> guard) {
        maintain();
        if (active == null || !active.result.state.equals("accepted")) return null;
        Entry entry = active;
        String error;
        try {
            error = guard.apply(entry.command);
        } catch (RuntimeException failure) {
            finish(entry, AgentMinCommandResult.status(entry.command.requestId, "failed", "VALIDATION_FAILED", false));
            throw failure;
        }
        if (error != null) {
            finish(entry, AgentMinCommandResult.status(entry.command.requestId, "rejected", error, false));
            return null;
        }
        transition(entry, AgentMinCommandResult.status(entry.command.requestId, "running", null, false), "running");
        return entry.command;
    }

    public synchronized AgentMinCommandResult request(String id) {
        maintain();
        Entry entry = entries.get(id);
        return entry == null ? AgentMinCommandResult.status(id, "rejected", "REQUEST_EXPIRED", false) : entry.result;
    }

    /** Validates a diagnostic export receipt without releasing leases or advancing request state. */
    public synchronized String completedSaveRevision(String id) {
        Entry entry = entries.get(id);
        if (entry == null || !"run.save".equals(entry.command.operation) || !"completed".equals(entry.result.state)
                || clock.getAsLong() >= entry.retainUntil) return null;
        return entry.result.data.get("saveRevision");
    }

    public synchronized AgentMinCommandResult cancel(String id, String token) {
        requireControl(token);
        Entry entry = entries.get(id);
        if (entry == null) return request(id);
        if (!entry.command.controlToken.equals(token)) {
            return AgentMinCommandResult.status(id, "rejected", "NO_CONTROL", false);
        }
        if (entry.result.terminal()) return entry.result;
        if (!entry.result.state.equals("accepted")) {
            return AgentMinCommandResult.status(id, "rejected", "ALREADY_RUNNING", entry.result.effectsStarted);
        }
        finish(entry, AgentMinCommandResult.status(id, "cancelled", null, false));
        return entry.result;
    }

    public synchronized void complete(String id, Map<String, String> data) {
        Entry entry = running(id);
        finish(entry, new AgentMinCommandResult(id, "completed", null, true, data));
    }

    public synchronized void awaitInput(String id, Map<String, String> data) {
        if (awaitingChild(id)) return;
        Entry entry = running(id);
        transition(entry, new AgentMinCommandResult(id, "awaiting_input", null, true, data), "awaiting");
    }

    public synchronized void resume(String id) {
        if (awaitingChild(id)) return;
        Entry entry = running(id);
        transition(entry, AgentMinCommandResult.status(id, "running", null, entry.result.effectsStarted), "resume");
    }

    private boolean awaitingChild(String id) {
        // HTTP may enqueue a child between the render thread's queue check and parent publication.
        return suspendedParent != null && suspendedParent.command.requestId.equals(id)
                && suspendedParent.result.state.equals("awaiting_input");
    }

    public synchronized void markEffectsStarted(String id) {
        Entry entry = running(id);
        transition(entry, AgentMinCommandResult.status(id, "running", null, true),
                entry.result.effectsStarted && entry.result.state.equals("awaiting_input") ? "resume" : "effectsStarted");
        if (gameplayDiagnostics != null) gameplayDiagnostics.request(id, entry.parentRequestId);
    }

    public synchronized void rejectBeforeEffects(String id, String error) {
        Entry entry = running(id);
        if (entry.result.effectsStarted) throw new IllegalStateException("EFFECTS_STARTED");
        finish(entry, AgentMinCommandResult.status(id, "rejected", error, false));
    }

    public synchronized void fail(String id, String error, boolean effectsStarted) {
        Entry entry = running(id);
        finish(entry, AgentMinCommandResult.status(id, "failed", error, effectsStarted));
    }

    private Entry running(String id) {
        if (active == null || !active.command.requestId.equals(id)
                || !(active.result.state.equals("running") || active.result.state.equals("awaiting_input"))) {
            throw new IllegalStateException("NOT_RUNNING");
        }
        return active;
    }

    private boolean owns(String token) {
        return controlToken != null && controlToken.equals(token);
    }

    private void requireControl(String token) {
        maintain();
        if (!owns(token)) throw new IllegalStateException("NO_CONTROL");
    }

    private void finish(Entry entry, AgentMinCommandResult result) {
        transition(entry, result, "terminal");
        // Retain both the original retry window and a full query period after completion.
        entry.retainUntil = Math.max(entry.windowExpires, clock.getAsLong() + windowMillis);
        if (active == entry) {
            active = suspendedParent;
            suspendedParent = null;
            if (gameplayDiagnostics != null) gameplayDiagnostics.request(
                    active == null ? null : active.command.requestId, active == null ? null : active.parentRequestId);
        }
    }

    private void transition(Entry entry, AgentMinCommandResult result, String type) {
        AgentMinCommandResult previous = entry.result;
        entry.result = result;
        boolean started = !previous.effectsStarted && result.effectsStarted;
        if (started) {
            record(entry, "effectsStarted", new AgentMinCommandResult(result.requestId, previous.state,
                    previous.error, true, previous.data));
        }
        // Ignore private/per-frame selection details, but preserve the actual latest command result.
        boolean changed = !previous.state.equals(result.state) || previous.effectsStarted != result.effectsStarted
                || !AgentMinDiagnostics.publicError(previous.error).equals(AgentMinDiagnostics.publicError(result.error))
                || !AgentMinDiagnostics.publicData(previous.data).equals(AgentMinDiagnostics.publicData(result.data));
        if (changed && !(started && type.equals("effectsStarted"))) record(entry, type, result);
    }

    private void record(Entry entry, String type, AgentMinCommandResult result) {
        long time = diagnostics.request(type, entry.command.requestId, entry.command.operation, result,
                entry.parentRequestId, clock.getAsLong());
        entry.lastProgressMillis = lastProgressMillis = Long.toString(time);
    }

    private void maintain() {
        long now = clock.getAsLong();
        if (controlToken != null && now >= leaseExpires) relinquishControl("leaseExpired");
        if (now >= windowExpires) {
            if (active != null && active.result.state.equals("accepted")) {
                finish(active, AgentMinCommandResult.status(active.command.requestId, "cancelled", "REQUEST_EXPIRED", false));
            }
            windowId = UUID.randomUUID().toString();
            windowExpires = now + windowMillis;
        }
        Iterator<Entry> iterator = entries.values().iterator();
        while (iterator.hasNext()) {
            Entry entry = iterator.next();
            if (entry.result.terminal() && now >= entry.retainUntil) iterator.remove();
        }
    }

    private AgentMinCommandResult reject(AgentMinCommand command, String error) {
        return AgentMinCommandResult.status(command.requestId, "rejected", error, false);
    }

    private static final class Entry {
        final AgentMinCommand command;
        final long windowExpires;
        final String parentRequestId;
        String lastProgressMillis = "";
        long retainUntil;
        AgentMinCommandResult result;

        Entry(AgentMinCommand command, long windowExpires, String parentRequestId) {
            this.command = command;
            this.windowExpires = windowExpires;
            this.parentRequestId = parentRequestId;
            this.result = AgentMinCommandResult.status(command.requestId, "accepted", null, false);
        }
    }
}
