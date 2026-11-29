package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai.WhaleCommand;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

import static com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeSession.Outcome;

/** One cosmetic request owned by a single result window. */
final class WhaleResultNarration {
    interface Transport {
        LlmTransport.Request submit(long revision, String instructions, String recap, Consumer<String> completion);
    }

    private final Transport transport;
    private final Consumer<Runnable> render;
    private final LongSupplier revision;
    private final Supplier<Languages> language;
    private LlmTransport.Request request;
    private boolean started, closed, received;

    WhaleResultNarration(Transport transport, Consumer<Runnable> render, LongSupplier revision, Supplier<Languages> language) {
        this.transport = transport;
        this.render = render;
        this.revision = revision;
        this.language = language;
    }

    void start(boolean enabled, Outcome outcome, WhaleCombat stats, String card,
               BooleanSupplier current, Consumer<String> showLine) {
        if (!enabled || outcome == null || closed || started || !current.getAsBoolean()) return;
        started = true;
        long profileRevision = revision.getAsLong();
        Languages locale = language.get();
        String instructions = "这是礁场切磋结束后大肥鱼亲口说的收尾台词。只返回一句台词。"
                + "用户消息是实际战绩；VICTORY 表示玩家赢了，大肥鱼俏皮认输；"
                + "DEFEAT 表示玩家落败，大肥鱼可以安慰或邀请再战；ABANDON 表示主动停战，不判输赢。"
                + "可以借一个确实发生的细节打趣，不列数字，不虚构战况或奖励，也不提系统或模型。"
                + WhaleAiRuntime.yellLanguageRule(locale) + card;
        JsonValue recap = new JsonValue(JsonValue.ValueType.object);
        recap.addChild("outcome", new JsonValue(outcome.name()));
        if (stats != null) {
            recap.addChild("bossActions", new JsonValue(stats.slot()));
            recap.addChild("phaseTwo", new JsonValue(stats.phaseTwo()));
            recap.addChild("reefImpacts", new JsonValue((long) stats.reefImpacts()));
            recap.addChild("deniedLandings", new JsonValue((long) stats.deniedLandings()));
            recap.addChild("predictions", new JsonValue((long) stats.predictions()));
            recap.addChild("correctPredictions", new JsonValue((long) stats.correctPredictions()));
        }
        request = transport.submit(profileRevision, instructions, recap.toJson(JsonWriter.OutputType.json),
                raw -> render.accept(() -> {
                    if (closed || received || !current.getAsBoolean()
                            || revision.getAsLong() != profileRevision || language.get() != locale) return;
                    received = true;
                    String safe = WhaleCommand.sanitizeYell(raw);
                    if (safe != null) showLine.accept(safe);
                }));
    }

    void close() {
        closed = true;
        if (request != null) request.cancel();
        request = null;
    }
}
