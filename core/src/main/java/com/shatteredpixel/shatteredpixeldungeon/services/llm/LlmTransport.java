package com.shatteredpixel.shatteredpixeldungeon.services.llm;

import javax.net.ssl.HttpsURLConnection;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.CookieHandler;
import java.net.Proxy;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.zip.GZIPInputStream;

/** A strict one-in-flight asynchronous HTTPS client. It never sees an Actor or saved game. */
public final class LlmTransport {
    public enum Kind { OK, AUTH, CONFIGURATION, RATE_LIMIT, TIMEOUT, UNAVAILABLE, INVALID_RESPONSE, CANCELLED }

    public static final class Reply {
        private final Kind kind;
        private final int httpStatus;
        private final long retryAfterMillis;
        private final String visibleText;
        private final String diagnosticCode;

        private Reply(Kind kind, int status, long retryAfterMillis, String visibleText) {
            this(kind, status, retryAfterMillis, visibleText, null);
        }

        private Reply(Kind kind, int status, long retryAfterMillis, String visibleText, LlmAdapter.DiagnosticCode code) {
            this.kind = kind;
            this.httpStatus = status;
            this.retryAfterMillis = retryAfterMillis;
            this.visibleText = visibleText;
            this.diagnosticCode = code == null ? kind.name() : code.name();
        }

        public Kind kind() { return kind; }
        public int httpStatus() { return httpStatus; }
        public long retryAfterMillis() { return retryAfterMillis; }
        public String visibleText() { return visibleText; }
        /** Closed code only; never an upstream message, finish string, or response fragment. */
        public String diagnosticCode() { return diagnosticCode; }
    }

    public interface Request { void cancel(); }
    interface Connection { HttpsURLConnection open(URI endpoint) throws IOException; }

    private final LlmSecretStore secrets;
    private final BooleanSupplier allowed;
    private final Connection connection;
    private final ScheduledExecutorService io = thread("Whale model HTTPS");
    private final ScheduledExecutorService clock = thread("Whale model deadline");
    private final AtomicReference<Call> current = new AtomicReference<>();

    public LlmTransport(LlmSecretStore secrets, BooleanSupplier allowed) {
        this(secrets, allowed, url -> (HttpsURLConnection) url.toURL().openConnection(Proxy.NO_PROXY));
    }

    LlmTransport(LlmSecretStore secrets, BooleanSupplier allowed, Connection connection) {
        this.secrets = secrets;
        this.allowed = allowed;
        this.connection = connection;
    }

    private static ScheduledExecutorService thread(String name) {
        return Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, name);
            t.setDaemon(true);
            return t;
        });
    }

    /** Caller can distinguish a local skip from an accepted transport attempt without waiting. */
    public boolean available(LlmProfile profile) {
        return profile != null && profile.enabled() && current.get() == null && allowed.getAsBoolean()
                && CookieHandler.getDefault() == null
                && (profile.auth() == LlmProfile.Auth.ANONYMOUS || secrets.hasKey(profile));
    }

    /** Null: no accepted attempt; otherwise one locally booked attempt with no retry. Callback is off-thread. */
    public Request submit(LlmProfile profile, String instructions, String observationJson, long timeoutMillis, Consumer<Reply> callback) {
        return timeoutMillis <= 0 ? null : submitBefore(profile, instructions, observationJson,
                deadlineAfter(Math.min(8_000L, timeoutMillis)), callback, LlmAdapter.Purpose.STANDARD);
    }

    /** DIRECT shares an absolute monotonic cutoff with the actor and waiting UI. */
    Request submitDirect(LlmProfile profile, String instructions, String observationJson, long deadlineNanos, Consumer<Reply> callback) {
        return submitBefore(profile, instructions, observationJson, deadlineNanos, callback, LlmAdapter.Purpose.DIRECT);
    }

    Request submitNarration(LlmProfile profile, String instructions, String observationJson, long timeoutMillis, Consumer<Reply> callback) {
        return timeoutMillis <= 0 ? null : submitBefore(profile, instructions, observationJson,
                deadlineAfter(Math.min(8_000L, timeoutMillis)), callback, LlmAdapter.Purpose.NARRATION);
    }

    Request submitBattleNarration(LlmProfile profile, String instructions, String observationJson, Consumer<Reply> callback) {
        return submitBefore(profile, instructions, observationJson, deadlineAfter(30_000L), callback, LlmAdapter.Purpose.NARRATION);
    }

    private static long deadlineAfter(long millis) {
        return System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(millis);
    }

    private Request submitBefore(LlmProfile profile, String instructions, String observationJson, long deadlineNanos,
            Consumer<Reply> callback, LlmAdapter.Purpose purpose) {
        if (callback == null || deadlineNanos - System.nanoTime() <= 0 || !available(profile)) return null;
        byte[] request;
        try {
            String body = LlmAdapter.requestBody(profile, instructions, observationJson, purpose);
            request = body.getBytes(StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return null;
        }
        char[] key = secrets.copyFor(profile);
        if (key == null && profile.auth() != LlmProfile.Auth.ANONYMOUS) return null;
        Call call = new Call(callback, deadlineNanos);
        if (deadlineNanos - System.nanoTime() <= 0) {
            wipe(key);
            return null;
        }
        if (!current.compareAndSet(null, call)) {
            wipe(key);
            return null;
        }
        call.alarm = clock.schedule(() -> call.abort(Kind.TIMEOUT), deadlineNanos - System.nanoTime(), TimeUnit.NANOSECONDS);
        io.execute(() -> {
            Reply result;
            try {
                result = execute(call, profile, request, key);
            } catch (SocketTimeoutException ex) {
                result = of(Kind.TIMEOUT, 0);
            } catch (IOException | RuntimeException ex) {
                result = of(Kind.UNAVAILABLE, 0);
            } finally {
                wipe(key);
                HttpsURLConnection conn = call.conn;
                call.conn = null;
                disconnect(conn);
                current.compareAndSet(call, null);
            }
            call.finish(result);
        });
        return call;
    }

    public void cancel() {
        Call call = current.get();
        if (call != null) call.cancel();
    }

    private Reply execute(Call call, LlmProfile profile, byte[] request, char[] key) throws IOException {
        if (call.completed.get()) throw new SocketTimeoutException();
        HttpsURLConnection conn = connection.open(profile.endpoint());
        call.conn = conn;
        if (call.completed.get()) throw new SocketTimeoutException();
        conn.setInstanceFollowRedirects(false);
        conn.setUseCaches(false);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setFixedLengthStreamingMode(request.length); // Prevent redirect/auth challenge replay of the POST.
        conn.setConnectTimeout(Math.min(3000, call.msRemaining()));
        conn.setReadTimeout(call.msRemaining());
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Accept-Encoding", "gzip");
        if (profile.protocol() == LlmProfile.Protocol.CLAUDE_MESSAGES) {
            conn.setRequestProperty("anthropic-version", LlmAdapter.CLAUDE_VERSION);
        }
        if (key != null) {
            if (profile.protocol() == LlmProfile.Protocol.GEMINI) conn.setRequestProperty("x-goog-api-key", new String(key));
            else if (profile.auth() == LlmProfile.Auth.CLAUDE_X_API_KEY) conn.setRequestProperty("x-api-key", new String(key));
            else conn.setRequestProperty("Authorization", "Bearer " + new String(key));
        }
        call.msRemaining(); // Recheck after applying credentials, before first network I/O.
        try (OutputStream out = conn.getOutputStream()) { out.write(request); }
        conn.setReadTimeout(call.msRemaining());
        int status = conn.getResponseCode();
        if (status == 401 || status == 403) return of(Kind.AUTH, status);
        if (status == 429) return new Reply(Kind.RATE_LIMIT, status, retryAfter(conn.getHeaderField("Retry-After"), System.currentTimeMillis()), null);
        if (status >= 300 && status < 500) return of(Kind.CONFIGURATION, status);
        if (status < 200 || status >= 300) return of(Kind.UNAVAILABLE, status);
        conn.setReadTimeout(call.msRemaining());
        try (InputStream raw = conn.getInputStream()) {
            String encoding = conn.getContentEncoding();
            if (encoding != null && !"identity".equalsIgnoreCase(encoding) && !"gzip".equalsIgnoreCase(encoding)) {
                return invalid(status, LlmAdapter.DiagnosticCode.INVALID_ENCODING);
            }
            try (InputStream decoded = "gzip".equalsIgnoreCase(encoding) ? new GZIPInputStream(raw) : raw) {
                String body = readCapped(decoded, () -> !call.completed.get() && call.deadlineNanos - System.nanoTime() > 0L);
                LlmAdapter.VisibleResponse response = LlmAdapter.visibleResponse(profile.protocol(), body);
                return response.text == null ? invalid(status, response.code) : new Reply(Kind.OK, status, 0, response.text);
            }
        } catch (InvalidResponse ex) {
            return invalid(status, ex.code);
        }
    }

    /** Checks decompressed bytes, not a server-supplied length or number of Java chars. */
    static String readCapped(InputStream in, BooleanSupplier running) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(2048);
        byte[] chunk = new byte[2048];
        for (;;) {
            if (!running.getAsBoolean()) throw new SocketTimeoutException();
            int count = in.read(chunk, 0, Math.min(chunk.length, LlmAdapter.HTTP_BYTES - out.size() + 1));
            if (count < 0) break;
            if (out.size() + count > LlmAdapter.HTTP_BYTES) throw new InvalidResponse(LlmAdapter.DiagnosticCode.CONTENT_TOO_LARGE);
            out.write(chunk, 0, count);
        }
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(out.toByteArray())).toString();
        } catch (java.nio.charset.CharacterCodingException ex) {
            throw new InvalidResponse(LlmAdapter.DiagnosticCode.INVALID_ENCODING);
        }
    }

    static long retryAfter(String raw, long now) {
        long fallback = 60_000;
        if (raw == null || raw.length() > 96) return fallback;
        String value = raw.trim();
        if (value.matches("[0-9]+")) {
            try {
                long seconds = Long.parseLong(value);
                return seconds > Long.MAX_VALUE / 1000L ? Long.MAX_VALUE : seconds * 1000L;
            } catch (NumberFormatException ex) { return Long.MAX_VALUE; }
        }
        SimpleDateFormat date = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        date.setTimeZone(TimeZone.getTimeZone("GMT"));
        date.setLenient(false);
        ParsePosition pos = new ParsePosition(0);
        Date parsed = date.parse(value, pos);
        return parsed == null || pos.getIndex() != value.length() ? fallback : Math.max(0, parsed.getTime() - now);
    }

    private static void wipe(char[] key) { if (key != null) Arrays.fill(key, '\0'); }
    private static void disconnect(HttpsURLConnection conn) {
        // Cleanup failure must not leak the reservation or include connection details in logs.
        if (conn != null) try { conn.disconnect(); } catch (RuntimeException ignored) { }
    }
    private static Reply of(Kind kind, int status) { return new Reply(kind, status, 0, null); }
    private static Reply invalid(int status, LlmAdapter.DiagnosticCode code) {
        return new Reply(Kind.INVALID_RESPONSE, status, 0, null, code);
    }
    private static final class InvalidResponse extends IOException {
        final LlmAdapter.DiagnosticCode code;
        InvalidResponse(LlmAdapter.DiagnosticCode code) { this.code = code; }
    }

    private final class Call implements Request {
        final AtomicBoolean completed = new AtomicBoolean();
        final long deadlineNanos;
        final Consumer<Reply> callback;
        volatile ScheduledFuture<?> alarm;
        volatile HttpsURLConnection conn;

        Call(Consumer<Reply> callback, long deadlineNanos) {
            this.callback = callback;
            this.deadlineNanos = deadlineNanos;
        }

        int msRemaining() throws SocketTimeoutException {
            long ms = TimeUnit.NANOSECONDS.toMillis(deadlineNanos - System.nanoTime());
            if (ms <= 0 || completed.get()) throw new SocketTimeoutException();
            return (int) ms;
        }

        @Override public void cancel() { abort(Kind.CANCELLED); }

        void abort(Kind reason) {
            if (!completed.compareAndSet(false, true)) return;
            if (alarm != null) alarm.cancel(false);
            clock.execute(() -> {
                try { callback.accept(of(reason, 0)); }
                finally { disconnect(conn); }
            });
        }

        void finish(Reply reply) {
            if (deadlineNanos - System.nanoTime() <= 0) reply = of(Kind.TIMEOUT, 0);
            if (!completed.compareAndSet(false, true)) return;
            if (alarm != null) alarm.cancel(false);
            callback.accept(reply);
        }
    }
}
