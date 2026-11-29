package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import java.util.regex.Pattern;

/** Unsaved cosmetic lines, consumed only by the native event they are intended for. */
final class WhaleYells {
    static final String COMMAND_MOVE = "command_move", COMMAND_FOCUS = "command_focus";
    static final long UNKNOWN_ELAPSED_MILLIS = -1L;

    enum Banter {
        MOVE("move", 5), ATTACK("attack", 4), HURT("hurt", 4), DODGE("dodge", 4);

        final String key;
        final int chance;

        Banter(String key, int chance) {
            this.key = key;
            this.chance = chance;
        }
    }

    private static final List<String> CUES = Arrays.asList("windup_punch", "windup_predict", "windup_leap",
            "shield_up", "mirage_up", "rice_start", "rice_done", "rice_interrupted", "reef_stagger", "phase_two",
            COMMAND_MOVE, COMMAND_FOCUS, Banter.MOVE.key, Banter.ATTACK.key, Banter.HURT.key, Banter.DODGE.key);

    static boolean isSchoolCue(String cue) { return COMMAND_MOVE.equals(cue) || COMMAND_FOCUS.equals(cue); }
    private static final int MAX_LINES_PER_CUE = 3, BANTER_SPACING = 3;
    private static final Pattern PUNCTUATION = Pattern.compile("[\\p{P}\\p{Z}\\s]+");

    private static final class CachedYell {
        final String text;
        final long elapsedMillis;

        CachedYell(String text, long elapsedMillis) {
            this.text = text;
            this.elapsedMillis = elapsedMillis;
        }
    }

    private final Map<String, LinkedHashMap<String, CachedYell>> pending = new HashMap<>();
    private final Set<String> heard = new LinkedHashSet<>();
    private long revision = -1;
    private long nextBanterSlot;

    synchronized boolean offer(String json, long revision, long elapsedMillis) {
        if (json == null || json.length() > 2048) return false;
        Map<String, List<String>> available = new HashMap<>();
        Set<String> keys = new LinkedHashSet<>();
        try {
            JsonValue root = new JsonReader().parse(json);
            if (root == null || !root.isObject() || root.size > CUES.size()) return false;
            for (JsonValue line : root) {
                if (!keys.add(line.name)) return false;
                if (!CUES.contains(line.name)) continue;
                List<String> lines = new ArrayList<>();
                if (line.isArray()) {
                    for (JsonValue item : line) addLine(lines, item);
                } else {
                    addLine(lines, line);
                }
                if (!lines.isEmpty()) available.put(line.name, lines);
            }
        } catch (RuntimeException malformed) {
            return false;
        }
        if (this.revision != revision) pending.clear();
        this.revision = revision;
        boolean added = false;
        for (Map.Entry<String, List<String>> entry : available.entrySet()) {
            LinkedHashMap<String, CachedYell> queue = pending.computeIfAbsent(entry.getKey(), key -> new LinkedHashMap<>());
            queue.keySet().removeIf(heard::contains);
            for (String line : entry.getValue()) {
                if (queue.size() == MAX_LINES_PER_CUE) break;
                String key = signature(line);
                if (!heard.contains(key) && queue.putIfAbsent(key, new CachedYell(line, elapsedMillis)) == null) added = true;
            }
        }
        return added;
    }

    private static void addLine(List<String> lines, JsonValue value) {
        if (!value.isString()) return;
        String safe = WhaleCommand.sanitizeYell(value.asString());
        if (safe != null) lines.add(safe);
    }

    synchronized String take(String cue, String generated, String fallback, long revision) {
        return take(cue, generated, fallback, revision, UNKNOWN_ELAPSED_MILLIS);
    }

    synchronized String take(String cue, String generated, String fallback, long revision, long proposedElapsedMillis) {
        if (CUES.contains(cue)) {
            String candidate = WhaleCommand.sanitizeYell(generated);
            if (fresh(candidate, fallback)) return remember(candidate, proposedElapsedMillis);
            LinkedHashMap<String, CachedYell> queue = this.revision == revision ? pending.get(cue) : null;
            if (queue != null) {
                for (Iterator<CachedYell> lines = queue.values().iterator(); lines.hasNext(); ) {
                    CachedYell line = lines.next();
                    lines.remove();
                    if (fresh(line.text, fallback)) return remember(line.text, line.elapsedMillis);
                }
            }
        }
        return fallback;
    }

    synchronized boolean hasBanter() {
        for (Banter cue : Banter.values()) {
            LinkedHashMap<String, CachedYell> queue = pending.get(cue.key);
            if (queue == null) continue;
            for (String key : queue.keySet()) if (!heard.contains(key)) return true;
        }
        return false;
    }

    synchronized boolean shouldBanter(Banter cue, long slot, IntUnaryOperator roll) {
        return slot >= nextBanterSlot && roll.applyAsInt(cue.chance) == 0;
    }

    synchronized void noteSpoken(long slot) {
        nextBanterSlot = Math.max(nextBanterSlot, slot + BANTER_SPACING);
    }

    synchronized void clearPending() {
        pending.clear();
        revision = -1;
    }

    private boolean fresh(String candidate, String fallback) {
        if (candidate == null) return false;
        String key = signature(candidate);
        return !heard.contains(key) && (fallback == null || !key.equals(signature(fallback)));
    }

    private String remember(String line, long elapsedMillis) {
        heard.add(signature(line));
        if (heard.size() > 40) heard.remove(heard.iterator().next());
        return elapsedMillis < 0 ? line : Messages.get(DeepSeekWhale.class, "ai_yell_elapsed", line, elapsedMillis);
    }

    private static String signature(String text) { return PUNCTUATION.matcher(text).replaceAll(""); }

    /** Per-phase pacing survives saves; the transient lines themselves do not. */
    static final class Budget {
        private static final String PHASE = "yell_prefetched_phase", ATTEMPTS = "yell_phase_attempts",
                DISABLED = "yell_stopped";
        private int phase, attempts;
        private boolean refill, disabled;

        boolean canRequest(int current) {
            return !disabled && (current > phase || (current == phase && refill && attempts < 2));
        }

        void attempted(int current) {
            if (current != phase) { phase = current; attempts = 0; }
            attempts++;
            refill = false;
        }

        void lostLines() { refill = phase > 0 && attempts < 2; }
        void stop() { disabled = true; }

        void store(Bundle bundle) {
            bundle.put(PHASE, phase);
            bundle.put(ATTEMPTS, attempts);
            bundle.put(DISABLED, disabled);
        }

        void restore(Bundle bundle) {
            phase = Math.max(0, Math.min(2, bundle.getInt(PHASE)));
            attempts = phase == 0 ? 0 : Math.max(1, Math.min(2, bundle.getInt(ATTEMPTS)));
            disabled = bundle.getBoolean(DISABLED);
            lostLines();
        }
    }
}
