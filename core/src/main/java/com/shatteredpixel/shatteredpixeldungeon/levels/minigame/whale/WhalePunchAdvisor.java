package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Optional advice for one tracked punch. No transport callback reads the game world. */
final class WhalePunchAdvisor {
    static final int DECLINE = -2;
    private static final long TIMEOUT_MS = 2_000L;
    private static final int MAX_PUBLIC_BYTES = 4_096, MAX_OPTIONS = 16;
    // Android's ICU requires both literal JSON braces to be escaped.
    private static final Pattern CHOICE = Pattern.compile("\\s*\\{\\s*\"choice\"\\s*:\\s*(-1|0|[1-9][0-9]?)\\s*\\}\\s*");
    private static final String INSTRUCTIONS = "Choose one estimated aim cell for a whale boss's straight punch dash "
            + "toward a target it cannot currently see. Use only the supplied public facts, including last-seen "
            + "position, observed pace and elapsed time when provided. Aim cells are an ordered list of candidate "
            + "row-major board cells. Choosing an index aims at that candidate, not a hit guarantee; terrain and "
            + "occupants can block the dash. Output exactly one JSON object {\"choice\":N}, where N is a zero-based "
            + "index into aimCells, or -1 for no plausible aim. Never report or invent the target's actual position.";

    @FunctionalInterface
    interface Submitter {
        LlmTransport.Request submit(long profile, String observation, Consumer<String> reply);
    }

    private final BooleanSupplier enabled;
    private final LongSupplier session, revision, clock;
    private final Submitter submitter;
    private Attempt pending;

    WhalePunchAdvisor(BooleanSupplier enabled, LongSupplier session) {
        this(enabled, session, LlmNetworkSettings::revision, System::nanoTime, WhalePunchAdvisor::submit);
    }

    WhalePunchAdvisor(BooleanSupplier enabled, LongSupplier session, LongSupplier revision,
                      LongSupplier clock, Submitter submitter) {
        this.enabled = Objects.requireNonNull(enabled);
        this.session = Objects.requireNonNull(session);
        this.revision = Objects.requireNonNull(revision);
        this.clock = Objects.requireNonNull(clock);
        this.submitter = Objects.requireNonNull(submitter);
    }

    synchronized void prefetch(WhaleCombat.Windup ticket, String publicJson, int[] aimCells) {
        prefetch(ticket, publicJson, aimCells, false);
    }

    synchronized void prefetch(WhaleCombat.Windup ticket, String publicJson, int[] aimCells, boolean observedLoss) {
        long currentSession = session.getAsLong(), currentRevision = revision.getAsLong();
        if (ticket == null || !ticket.cast().isTrackingPunch() || currentSession <= 0 || !enabled.getAsBoolean()) {
            clear();
            return;
        }
        if (pending != null && pending.ticket == ticket
                && pending.session == currentSession && pending.revision == currentRevision
                && (!observedLoss || pending.observedLoss
                || pending.facts.equals(publicJson) && Arrays.equals(pending.cells, aimCells))) return;
        clear();
        if (!validInput(publicJson, aimCells)) return;

        Attempt next = new Attempt(ticket, currentSession, currentRevision, publicJson, aimCells,
                clock.getAsLong() + TimeUnit.MILLISECONDS.toNanos(TIMEOUT_MS), observedLoss);
        next.request = submitter.submit(currentRevision,
                "{\"facts\":" + publicJson + ",\"aimCells\":" + Arrays.toString(next.cells) + "}",
                reply -> {
                    if (next.deadline - clock.getAsLong() > 0) next.choice = choice(reply, next.cells);
                });
        if (next.request != null) pending = next;
    }

    /** Consumes only an already-completed matching reply; the actor never awaits inference. */
    synchronized int take(WhaleCombat.Windup ticket, String publicJson, int[] aimCells) {
        Attempt attempt = pending;
        if (attempt == null || attempt.ticket != ticket) return -1;
        pending = null;
        int choice = attempt.choice;
        attempt.request.cancel();
        if (attempt.session != session.getAsLong() || attempt.revision != revision.getAsLong()
                || !enabled.getAsBoolean() || !attempt.facts.equals(publicJson) || !Arrays.equals(attempt.cells, aimCells)) {
            return -1;
        }
        return choice;
    }

    synchronized void clear() {
        Attempt old = pending;
        pending = null;
        if (old != null) old.request.cancel();
    }

    private static LlmTransport.Request submit(long revision, String observation, Consumer<String> completion) {
        return LlmNetworkSettings.submitCurrent(revision, INSTRUCTIONS, observation, TIMEOUT_MS,
                reply -> completion.accept(reply.kind() == LlmTransport.Kind.OK ? reply.visibleText() : null));
    }

    private static boolean validInput(String facts, int[] cells) {
        if (facts == null || facts.length() > MAX_PUBLIC_BYTES || cells == null || cells.length == 0
                || cells.length > MAX_OPTIONS || facts.getBytes(StandardCharsets.UTF_8).length > MAX_PUBLIC_BYTES) return false;
        String trimmed = facts.trim();
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return false;
        for (int cell : cells) if (cell < 0) return false;
        return true;
    }

    private static int choice(String answer, int[] cells) {
        if (answer == null || answer.length() > 64) return -1;
        Matcher matcher = CHOICE.matcher(answer);
        if (!matcher.matches()) return -1;
        int index = Integer.parseInt(matcher.group(1));
        if (index == -1) return DECLINE;
        return index >= 0 && index < cells.length ? cells[index] : -1;
    }

    private static final class Attempt {
        final WhaleCombat.Windup ticket;
        final long session, revision, deadline;
        final boolean observedLoss;
        final String facts;
        final int[] cells;
        LlmTransport.Request request;
        volatile int choice = -1;

        Attempt(WhaleCombat.Windup ticket, long session, long revision, String facts, int[] cells,
                long deadline, boolean observedLoss) {
            this.ticket = ticket;
            this.session = session;
            this.revision = revision;
            this.facts = facts;
            this.cells = cells.clone();
            this.deadline = deadline;
            this.observedLoss = observedLoss;
        }
    }
}
