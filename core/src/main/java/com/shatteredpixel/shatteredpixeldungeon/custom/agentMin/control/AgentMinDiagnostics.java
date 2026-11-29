package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Bounded, sanitized request diagnostics. Readers never advance the service. */
public final class AgentMinDiagnostics {
    private static final int CAPACITY = 1024;
    private static final Set<String> ERRORS = new HashSet<>(Arrays.asList((
            "ACTION_SCENE_CHANGED ACTIVE_SLOT ALREADY_RUNNING CHARMED CLASS_LOCKED CLI_NOT_ENABLED "
            + "CONFIRM_REQUIRED CONTINUE_NOT_AVAILABLE CONTROL_BUSY CONTROL_NOT_FOUND CONTROL_UNAVAILABLE DELETE_NOT_AVAILABLE "
            + "DISABLED DUPLICATE_UNSEEDED_RUN EFFECTS_STARTED GAME_ERROR HERO_CONTROLLED HERO_DEAD HIDDEN "
            + "INCOMPATIBLE_SAVE IN_PROGRESS INVALID_ABILITY INVALID_ARGUMENTS INVALID_CELL INVALID_CLIENT INVALID_CONFIGURATION "
            + "INVALID_CONFIRMATION INVALID_IDENTIFIER INVALID_RANDOM_MODE INVALID_RUN_OPTIONS INVALID_SELECTION "
            + "INVALID_SLOT INVALID_STEP INVALID_TARGET ITEM_ACTION_UNAVAILABLE ITEM_UNAVAILABLE LEVEL_LOCKED "
            + "MANUAL_INPUT_REQUIRED MANUAL_TAKEOVER MODAL_BLOCKED MOVE_BLOCKED NEW_RUN_NOT_AVAILABLE NO_CONTROL NO_CHOOSER NO_ALTERNATIVES "
            + "NOT_CANCELLABLE NOT_ON_OFFER NOT_ON_STAIRS NOT_OWNED NOT_READY NOT_RUNNING NOTHING_TO_PICK_UP OPTIONS_LOCKED "
            + "PROFILE_MISMATCH QUIT_FAILED QUIT_NOT_AVAILABLE RANDOM_CONFIRMATION_REQUIRED REQUEST_CAPACITY "
            + "REQUEST_CONFLICT REQUEST_EXPIRED ROOTED RUN_ACTIVE RUN_LOAD_FAILED RUN_START_FAILED "
            + "SAVE_DELETE_INCOMPLETE SAVE_FAILED SAVE_METADATA_UNAVAILABLE SAVE_SCENE_CHANGED "
            + "SELECTION_ACTIVE SELECTION_CALLBACK_FAILED SELECTION_REQUIRED SESSION_CHANGED SKIN_LOCKED SLOT_EMPTY SLOT_NOT_EMPTY "
            + "SLOT_NOT_LOADABLE SOURCE_BINDING_UNKNOWN STALE_RANKING STALE_RUN STALE_SCENE STALE_SLOT STALE_STATE STALE_UI "
            + "STALE_WORLD START_SCENE_CHANGED TARGET_NOT_ADJACENT TARGET_NOT_ATTACKABLE TARGET_NOT_INTERACTABLE "
            + "TARGET_NOT_VISIBLE TARGET_OUT_OF_REACH TRADE_CHANGED QUOTE_CHANGED TRANSITION_NOT_ALLOWED TRANSITION "
            + "UI_CALLBACK_FAILED UNSAFE_SLOT UNSUPPORTED_OPERATION UNSUPPORTED_UI UNUSABLE VALIDATION_FAILED "
            + "WRONG_SELECTION WRONG_STAIRS WRONG_THREAD INVALID_TALENT NO_TALENT_POINTS TALENT_LOCKED TALENT_MAXED").split(" ")));
    private static final Set<String> OUTCOMES = new HashSet<>(Arrays.asList(
            "completed", "hero_dead", "changed_level", "reached_surface", "item_action_returned", "ability_action_returned", "ability_choice_returned", "talent_upgrade_returned", "action_returned",
            "attacked", "not_attacked", "waited", "rested", "rest_stopped", "not_moved", "moved",
            "amulet_stayed", "amulet_victory"));
    private static final Set<String> OPERATIONS = new HashSet<>(Arrays.asList(
            "act.wait", "act.rest", "act.move", "act.attack", "act.pickup", "act.interact", "act.search", "act.stop",
            "act.ascend", "act.descend", "item.use", "ability.use", "ability.choose", "talent.upgrade", "ui.activate", "ui.open", "ui.tab", "ui.scroll", "ui.input", "ui.set", "ui.back", "selection.cell", "selection.item",
            "selection.option", "selection.tab", "selection.scroll", "selection.cancel", "run.new", "run.new-cycle", "run.continue", "run.save", "run.menu",
            "run.quit", "save.delete"));

    // Only immutable, already-sanitized JSON is retained, never command/result objects.
    private final String[] events = new String[CAPACITY];
    private final long originMillis;
    private long latestSequence;
    private long lastTimeMillis;

    AgentMinDiagnostics(long originMillis) {
        this.originMillis = originMillis;
    }

    /** Non-consuming snapshot; after is an exclusive cursor, including when history was evicted. */
    public synchronized String read(long after, int limit) {
        if (after < 0 || after > latestSequence || limit < 1 || limit > 256) {
            throw new IllegalArgumentException("INVALID_EVENT_CURSOR_OR_LIMIT");
        }
        long oldest = latestSequence == 0 ? 0 : Math.max(1, latestSequence - CAPACITY + 1);
        long next = after;
        int count = 0;
        StringBuilder json = new StringBuilder("{\"events\":[");
        for (long sequence = Math.max(after + 1, oldest); sequence <= latestSequence && count < limit; sequence++) {
            if (count++ > 0) json.append(',');
            json.append(events[(int) ((sequence - 1) % CAPACITY)]);
            next = sequence;
        }
        return json.append("],\"oldestSequence\":").append(oldest)
                .append(",\"latestSequence\":").append(latestSequence)
                .append(",\"nextCursor\":").append(next)
                .append(",\"gap\":").append(after < oldest - 1)
                .append(",\"hasMore\":").append(next < latestSequence).append('}').toString();
    }

    public synchronized String recent(int limit) {
        return read(Math.max(0, latestSequence - limit), limit);
    }

    synchronized long request(String type, String requestId, String operation, AgentMinCommandResult result,
                              String parentRequestId, long nowMillis) {
        JsonValue event = event(type, nowMillis);
        event.addChild("requestId", new JsonValue(requestId));
        event.addChild("operation", new JsonValue(publicOperation(operation)));
        event.addChild("state", new JsonValue(result.state));
        event.addChild("error", new JsonValue(publicError(result.error)));
        event.addChild("effectsStarted", new JsonValue(result.effectsStarted));
        event.addChild("parentRequestId", new JsonValue(parentRequestId));
        for (Map.Entry<String, String> field : publicData(result.data).entrySet()) {
            event.addChild(field.getKey(), new JsonValue(field.getValue()));
        }
        return append(event);
    }

    synchronized void control(String type, String state, long nowMillis) {
        JsonValue event = event(type, nowMillis);
        event.addChild("state", new JsonValue(state));
        append(event);
    }

    private JsonValue event(String type, long nowMillis) {
        lastTimeMillis = Math.max(lastTimeMillis, Math.max(0, nowMillis - originMillis));
        JsonValue event = new JsonValue(JsonValue.ValueType.object);
        event.addChild("sequence", new JsonValue(++latestSequence));
        event.addChild("timeMillis", new JsonValue(lastTimeMillis));
        event.addChild("type", new JsonValue(type));
        return event;
    }

    private long append(JsonValue event) {
        events[(int) ((latestSequence - 1) % CAPACITY)] = event.toJson(JsonWriter.OutputType.json);
        return lastTimeMillis;
    }

    static String publicError(String error) {
        return error == null || error.isEmpty() ? "" : ERRORS.contains(error) ? error : "REDACTED";
    }

    static String publicOperation(String operation) {
        return OPERATIONS.contains(operation) ? operation : "REDACTED";
    }

    static Map<String, String> publicData(Map<String, String> data) {
        Map<String, String> result = new LinkedHashMap<>();
        String elapsed = data.get("elapsed");
        if (elapsed != null && elapsed.length() <= 32 && elapsed.matches("[0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")
                && !Double.isInfinite(Double.parseDouble(elapsed))) result.put("elapsed", elapsed);
        for (String key : new String[]{"pos", "worldRevision"}) {
            String value = data.get(key);
            if (value != null && value.matches("[0-9]{1,19}")) {
                try {
                    Long.parseLong(value);
                    result.put(key, value);
                } catch (NumberFormatException ignored) { /* Not a public numeric result. */ }
            }
        }
        String outcome = data.get("outcome");
        if (OUTCOMES.contains(outcome)) result.put("outcome", outcome);
        return result;
    }
}
