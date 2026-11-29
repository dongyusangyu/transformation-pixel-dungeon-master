package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Desktop-only read-only evidence. Never copies files from the game profile. */
final class AgentMinCliEvidence implements AutoCloseable {
    static final int MAX_EXPORT_BYTES = 40 * 1024 * 1024;
    private static final int MAX_PIXELS = 8_388_608;
    private static final int LOG_CAPACITY = 256;
    private static final int MAX_LOG_INPUT_CHARS = 4096;
    private static final Pattern SENSITIVE_KEY = Pattern.compile(
            "(?i)\\b(bearer|token|password|secret|authorization|cookie)\\b");
    private static final Pattern PRIVATE_TEXT = Pattern.compile(
            "(?i)(bearer|token|password|secret|authorization|cookie)\\s*[:= ]\\s*[^\\s,;]+"
            + "|[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}"
            + "|https?://[^\\s]+|[A-Z]:[\\\\/][^\\r\\n]+");
    private final String profileId = UUID.randomUUID().toString();
    private final String token;
    private final LogRing log = new LogRing();
    private final LogRing playerLog = new LogRing();
    private volatile Thread render;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final AtomicReference<Capture> pending = new AtomicReference<>();
    private final ExecutorService encoder = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "AgentMin CLI PNG");
        thread.setDaemon(true);
        return thread;
    });

    AgentMinCliEvidence(String token) { this.token = token; }

    void install(Thread renderThread) {
        render = renderThread;
        GLog.setDiagnosticSink(this::recordLog);
        AgentMinVisibleObjects.setSurpriseHitSink(this::recordSurpriseHit);
    }

    synchronized void recordLog(String line) {
        if (line == null) return;
        String level = "info";
        if (line.startsWith(GLog.POSITIVE)) level = "positive";
        else if (line.startsWith(GLog.NEGATIVE) || line.startsWith(GLog.BLUE)) level = "negative";
        else if (line.startsWith(GLog.WARNING)) level = "warning";
        else if (line.startsWith(GLog.HIGHLIGHT)) level = "highlight";
        JsonValue event = object();
        put(event, "level", level);
        String safe;
        // Bound work on the game thread; never truncate a secret before redaction.
        if (line.length() > MAX_LOG_INPUT_CHARS) safe = "[oversized log omitted]";
        // Treat the whole input as one fragment, including JSON and multiline values.
        else if (SENSITIVE_KEY.matcher(line).find()) safe = "[sensitive log omitted]";
        else {
            if (!level.equals("info")) line = line.substring(3);
            safe = PRIVATE_TEXT.matcher(line.replace(token, "[redacted]")).replaceAll("[redacted]");
        }
        put(event, "text", safe.substring(0, safe.offsetByCodePoints(0, Math.min(512, safe.codePointCount(0, safe.length())))));
        put(event, "timeMillis", System.currentTimeMillis());
        log.append(event);
        playerLog.append(event);
    }

    synchronized void recordException(Throwable failure) {
        JsonValue event = object();
        put(event, "level", "error");
        put(event, "type", failure.getClass().getName());
        event.addChild("frames", frames(failure.getStackTrace()));
        put(event, "timeMillis", System.currentTimeMillis());
        log.append(event);
    }

    private synchronized void recordSurpriseHit(int cell) {
        JsonValue event = object();
        put(event, "level", "visual");
        put(event, "kind", "surprise_hit");
        put(event, "cell", cell);
        put(event, "timeMillis", System.currentTimeMillis());
        log.append(event);
        playerLog.append(event);
    }

    JsonValue logTail(Long after, int limit) {
        return logTail(after, limit, false);
    }

    synchronized JsonValue logTail(Long after, int limit, boolean playerOnly) {
        return (playerOnly ? playerLog : log).tail(after, limit);
    }

    private static final class LogRing {
        private final String[] rows = new String[LOG_CAPACITY];
        private long latest;

        void append(JsonValue event) {
            event.remove("sequence");
            put(event, "sequence", ++latest);
            rows[(int) ((latest - 1) % LOG_CAPACITY)] = event.toJson(JsonWriter.OutputType.json);
        }

        JsonValue tail(Long after, int limit) {
            if (limit < 1 || limit > LOG_CAPACITY || after != null && (after < 0 || after > latest)) {
                throw new IllegalArgumentException("INVALID_LOG_CURSOR_OR_LIMIT");
            }
            long oldest = latest == 0 ? 0 : Math.max(1, latest - LOG_CAPACITY + 1);
            long next = after == null ? Math.max(0, latest - limit) : after;
            JsonValue result = object();
            JsonValue entries = new JsonValue(JsonValue.ValueType.array);
            for (long seq = Math.max(next + 1, oldest); seq <= latest && entries.size < limit; seq++) {
                entries.addChild(new com.badlogic.gdx.utils.JsonReader().parse(
                        rows[(int) ((seq - 1) % LOG_CAPACITY)]));
                next = seq;
            }
            result.addChild("events", entries);
            result.addChild("gap", new JsonValue(after != null && after < oldest - 1));
            result.addChild("hasMore", new JsonValue(next < latest));
            put(result, "oldestSequence", oldest);
            put(result, "latestSequence", latest);
            put(result, "nextCursor", next);
            return result;
        }
    }

    JsonValue threads() {
        JsonValue result = object();
        put(result, "sampledAtMillis", System.currentTimeMillis());
        JsonValue threads = new JsonValue(JsonValue.ValueType.array);
        result.addChild("threads", threads);
        addThread(threads, "render", render);
        addThread(threads, "actor", GameScene.agentMinActorThread());
        return result;
    }

    private static void addThread(JsonValue threads, String role, Thread thread) {
        JsonValue result = object();
        threads.addChild(result);
        put(result, "role", role);
        ThreadInfo info = thread == null ? null : ManagementFactory.getThreadMXBean()
                .getThreadInfo(thread.getId(), 24);
        put(result, "state", info == null ? "unavailable" : info.getThreadState().name());
        if (info != null) result.addChild("frames", frames(info.getStackTrace()));
    }

    private static JsonValue frames(StackTraceElement[] stack) {
        JsonValue frames = new JsonValue(JsonValue.ValueType.array);
        for (int i = 0; i < Math.min(24, stack.length); i++) {
            StackTraceElement element = stack[i];
            // No Throwable messages, source paths, monitor names or thread names.
            frames.addChild(new JsonValue(element.getClassName() + "." + element.getMethodName()
                    + ":" + element.getLineNumber()));
        }
        return frames;
    }

    private static final class Capture {
        final AtomicBoolean started = new AtomicBoolean();
        final CompletableFuture<Frame> result = new CompletableFuture<>();
    }

    static final class Frame {
        final byte[] png;
        final JsonValue metadata;
        Frame(byte[] png, JsonValue metadata) {
            this.png = png;
            this.metadata = metadata;
        }
    }

    /** Called by an HTTP worker, never waits on or schedules an Actor turn. */
    Frame screenshot() {
        Capture capture = new Capture();
        if (closed.get() || !pending.compareAndSet(null, capture)) return null;
        try {
            return capture.result.get(650, TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return null;
        } catch (ExecutionException | TimeoutException unavailable) {
            return null;
        } finally {
            // Do not leave a late capture queued on an unresponsive render thread.
            if (capture.started.compareAndSet(false, true)) pending.compareAndSet(capture, null);
        }
    }

    void afterDraw(Supplier<JsonValue> describeFrame) {
        Capture capture = pending.get();
        if (capture == null || !capture.started.compareAndSet(false, true)) return;
        try {
            int width = Gdx.graphics.getBackBufferWidth(), height = Gdx.graphics.getBackBufferHeight();
            if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS) {
                complete(capture, null);
                return;
            }
            JsonValue info = describeFrame.get();
            put(info, "captureId", UUID.randomUUID().toString());
            put(info, "width", width);
            put(info, "height", height);
            put(info, "capturedAtMillis", System.currentTimeMillis());
            IntBuffer pack = BufferUtils.newIntBuffer(1);
            Gdx.gl.glGetIntegerv(GL20.GL_PACK_ALIGNMENT, pack);
            byte[] rgba;
            try { rgba = ScreenUtils.getFrameBufferPixels(0, 0, width, height, false); }
            finally { Gdx.gl.glPixelStorei(GL20.GL_PACK_ALIGNMENT, pack.get(0)); }
            encoder.execute(() -> {
                Frame frame = null;
                try { frame = new Frame(png(rgba, width, height), info); }
                catch (IOException | RuntimeException unavailable) { /* Report absence instead of breaking the frame. */ }
                finally { complete(capture, frame); }
            });
        } catch (RuntimeException unavailable) {
            complete(capture, null);
        }
    }

    private void complete(Capture capture, Frame frame) {
        pending.compareAndSet(capture, null);
        capture.result.complete(frame);
    }

    private static byte[] png(byte[] rgba, int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int[] rgb = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        for (int y = 0; y < height; y++) {
            for (int x = 0, i = (height - 1 - y) * width * 4; x < width; x++, i += 4) {
                rgb[y * width + x] = (rgba[i] & 255) << 16 | (rgba[i + 1] & 255) << 8 | (rgba[i + 2] & 255);
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (MemoryCacheImageOutputStream output = new MemoryCacheImageOutputStream(bytes)) {
            if (!ImageIO.write(image, "png", output)) throw new IOException("PNG_UNAVAILABLE");
        }
        return bytes.toByteArray();
    }

    byte[] bundle(JsonValue manifest, String state, JsonValue status, String requests, String damage,
                  boolean includeThreads, boolean includeScreenshot, AgentMinCliReplay.Copy save) throws IOException {
        JsonValue stacks = includeThreads ? threads() : null;
        Frame frame = includeScreenshot ? screenshot() : null;
        put(manifest, "profileId", profileId);
        put(manifest, "screenshot", !includeScreenshot ? "not_requested"
                : frame == null ? "SCREENSHOT_UNAVAILABLE" : "available");
        if (frame != null) manifest.addChild("frame", frame.metadata);
        if (save != null) {
            JsonValue replay = object();
            put(replay, "requestId", save.requestId);
            put(replay, "slot", save.commit.slot);
            put(replay, "revision", save.commit.revision);
            put(replay, "files", save.files.size());
            put(replay, "bytes", save.bytes);
            manifest.addChild("replaySave", replay);
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes, StandardCharsets.UTF_8)) {
            write(zip, "manifest.json", manifest.toJson(JsonWriter.OutputType.json));
            write(zip, "status.json", status.toJson(JsonWriter.OutputType.json));
            write(zip, "state.json", state);
            write(zip, "requests.json", requests);
            write(zip, "damage.json", damage);
            if (stacks != null) write(zip, "threads.json", stacks.toJson(JsonWriter.OutputType.json));
            if (frame != null) write(zip, "frame.png", frame.png);
            if (save != null) {
                for (java.util.Map.Entry<String, byte[]> entry : save.files.entrySet()) {
                    write(zip, "save/" + entry.getKey(), entry.getValue());
                }
            }
        }
        return bytes.toByteArray();
    }

    private static void write(ZipOutputStream zip, String name, String value) throws IOException {
        write(zip, name, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void write(ZipOutputStream zip, String name, byte[] value) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(value);
        zip.closeEntry();
    }

    @Override public void close() {
        if (!closed.compareAndSet(false, true)) return;
        if (render != null) {
            GLog.setDiagnosticSink(null);
            AgentMinVisibleObjects.setSurpriseHitSink(null);
        }
        Capture capture = pending.getAndSet(null);
        if (capture != null) capture.result.complete(null);
        encoder.shutdownNow();
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    static void put(JsonValue value, String name, String text) { value.addChild(name, new JsonValue(text)); }
    static void put(JsonValue value, String name, long number) { value.addChild(name, new JsonValue(number)); }
}
