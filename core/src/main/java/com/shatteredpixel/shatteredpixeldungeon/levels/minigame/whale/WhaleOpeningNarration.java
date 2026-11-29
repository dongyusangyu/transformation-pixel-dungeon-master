package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;
import com.watabou.noosa.Game;

import java.text.BreakIterator;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/** A one-shot cosmetic request, owned by the confirmed battle window on the render thread. */
public final class WhaleOpeningNarration {
    private static final long TIMEOUT_MILLIS = 5_000L;
    private static final String OBSERVATION = "{\"scene\":\"reef_sparring_arena\",\"moment\":\"before_first_action\"}";

    public enum Status { MODEL, UNAVAILABLE, SKIPPED }
    public static final class Result {
        public final Status status;
        public final String line;
        public final long requestMillis;
        private Result(Status status, String line, long requestMillis) {
            this.status = status;
            this.line = line;
            this.requestMillis = requestMillis;
        }
    }

    interface Transport {
        LlmTransport.Request submit(long revision, String instructions, String observation, long timeout,
                                    Consumer<String> completion);
    }

    private final Transport transport;
    private final Consumer<Runnable> render;
    private final LongSupplier clock, revision;
    private final Supplier<Languages> language;
    private boolean started, finished;
    private long began, profileRevision;
    private Languages locale;
    private LlmTransport.Request request;
    private BooleanSupplier current;
    private Consumer<Result> done;

    public WhaleOpeningNarration() {
        this((revision, instructions, observation, timeout, completion) -> LlmNetworkSettings.submitNarrationCurrent(
                        revision, instructions, observation, timeout,
                        reply -> completion.accept(reply.kind() == LlmTransport.Kind.OK ? reply.visibleText() : null)),
                work -> Game.runOnRenderThread(work::run), () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime()),
                LlmNetworkSettings::revision, Messages::lang);
    }

    WhaleOpeningNarration(Transport transport, Consumer<Runnable> render, LongSupplier clock,
                          LongSupplier revision, Supplier<Languages> language) {
        this.transport = transport;
        this.render = render;
        this.clock = clock;
        this.revision = revision;
        this.language = language;
    }

    public static boolean requested(WhaleChallengeSession.Mode mode, boolean yell) {
        return mode != WhaleChallengeSession.Mode.LOCAL || yell;
    }

    public void start(String card, BooleanSupplier current, Consumer<Result> completion) {
        if (started || finished || !current.getAsBoolean()) return;
        started = true;
        this.current = current;
        done = completion;
        profileRevision = revision.getAsLong();
        locale = language.get();
        String prompt = "你是大肥鱼。玩家初到礁场，切磋尚未开始。以角色口吻打个招呼或俏皮地约战，"
                + "只输出一句简短台词，不要引号、标签、解释或换行，不提接口或模型，不编造战况。"
                + WhaleAiRuntime.yellLanguageRule(locale) + card;
        began = clock.getAsLong();
        LlmTransport.Request booked;
        try {
            booked = transport.submit(profileRevision, prompt, OBSERVATION, TIMEOUT_MILLIS, raw -> {
                long received = clock.getAsLong();
                render.accept(() -> {
                    poll();
                    if (finished) return;
                    String line = firstSentence(raw);
                    finish(line == null ? Status.UNAVAILABLE : Status.MODEL, line, Math.max(0, received - began));
                });
            });
        } catch (RuntimeException unavailable) {
            if (!finished) finish(Status.UNAVAILABLE, null, 0);
            return;
        }
        if (finished) {
            if (booked != null) booked.cancel();
        } else if (booked != null) {
            request = booked;
        } else {
            finish(Status.UNAVAILABLE, null, 0);
        }
    }

    private String firstSentence(String raw) {
        String line = WhaleCommand.sanitizeYell(raw);
        if (line == null) return null;
        String[] parts = (locale == null ? "zh" : locale.code()).split("[-_]", 2);
        // The Android build still supports devices older than Locale.forLanguageTag.
        BreakIterator sentences = BreakIterator.getSentenceInstance(new Locale(parts[0], parts.length > 1 ? parts[1] : ""));
        sentences.setText(line);
        int end = sentences.next();
        return end == BreakIterator.DONE ? line : WhaleCommand.sanitizeYell(line.substring(0, end).trim());
    }

    public void poll() {
        if (!started || finished) return;
        if (!current.getAsBoolean()) close();
        else if (clock.getAsLong() - began >= TIMEOUT_MILLIS
                || revision.getAsLong() != profileRevision || language.get() != locale)
            finish(Status.UNAVAILABLE, null, 0);
    }

    public void skip() {
        if (started && !finished && current.getAsBoolean()) finish(Status.SKIPPED, null, 0);
    }

    public void close() {
        if (finished) return;
        finished = true;
        if (request != null) request.cancel();
        request = null;
        current = null;
        done = null;
    }

    private void finish(Status status, String line, long elapsed) {
        Consumer<Result> completion = done;
        close();
        completion.accept(new Result(status, line, elapsed));
    }
}
