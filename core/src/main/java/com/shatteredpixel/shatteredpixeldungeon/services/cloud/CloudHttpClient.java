package com.shatteredpixel.shatteredpixeldungeon.services.cloud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

final class CloudHttpClient {
    private static final int MAX_ATTEMPTS = 3;
    private static final long REQUEST_TIMEOUT_MS = 15000;
    private static final long REQUEST_BUDGET_MS = 60000;

    enum Failure { NETWORK, BUSY, SERVER, REJECTED, STALE, INVALID_RESPONSE }

    interface Listener {
        void onResponse(int status, String body);
        void onFailure(Failure failure);
    }

    interface ScheduledTask { void cancel(); }
    interface Scheduler { ScheduledTask schedule(Runnable runnable, long delayMillis); }
    // Keep the transport usable below Android API 24 without library desugaring.
    interface Network { Net get(); }
    interface Dispatcher { void post(Runnable runnable); }
    interface Guard { boolean isCurrent(); }
    interface Clock { long now(); }
    interface Jitter { int millis(); }

    private final Network network;
    private final Dispatcher dispatch;
    private final Scheduler scheduler;
    private final Clock clock;
    private final Jitter jitter;

    CloudHttpClient(Network network, Dispatcher dispatch, Scheduler scheduler,
                    Clock clock, Jitter jitter) {
        this.network = network;
        this.dispatch = dispatch;
        this.scheduler = scheduler;
        this.clock = clock;
        this.jitter = jitter;
    }

    static CloudHttpClient create() {
        ScheduledThreadPoolExecutor timer = new ScheduledThreadPoolExecutor(1, runnable -> {
            Thread thread = new Thread(runnable, "Cloud request timer");
            thread.setDaemon(true);
            return thread;
        });
        return new CloudHttpClient(() -> Gdx.net, runnable -> Gdx.app.postRunnable(runnable),
                (runnable, delay) -> {
                    java.util.concurrent.ScheduledFuture<?> future = timer.schedule(runnable, delay, TimeUnit.MILLISECONDS);
                    return () -> {
                        future.cancel(false);
                        timer.purge();
                    };
                }, () -> TimeUnit.NANOSECONDS.toMillis(System.nanoTime()),
                () -> (int) (Math.random() * 251));
    }

    void send(Net.HttpRequest template, boolean retryNetwork, Guard current, Listener listener) {
        new Call(template, retryNetwork, current, listener).attempt();
    }

    static boolean successful(int status) { return status >= 200 && status < 300; }

    static Failure failureForStatus(int status) {
        if (status == 429 || status == 503) return Failure.BUSY;
        return status >= 500 ? Failure.SERVER : Failure.REJECTED;
    }

    private final class Call {
        final Net.HttpRequest template;
        final Net net;
        final boolean retryNetwork;
        final Guard current;
        final Listener listener;
        final long started = clock.now();
        int attempts;
        int lastStatus;
        boolean completed;

        Call(Net.HttpRequest template, boolean retryNetwork, Guard current, Listener listener) {
            this.template = template;
            this.net = network.get();
            this.retryNetwork = retryNetwork;
            this.current = current;
            this.listener = listener;
        }

        void attempt() {
            if (completed) return;
            if (!current.isCurrent()) { fail(Failure.STALE); return; }
            long remaining = REQUEST_BUDGET_MS - (clock.now() - started);
            if (remaining <= 0) { fail(Failure.NETWORK); return; }
            attempts++;
            Net.HttpRequest request = new Net.HttpRequest(template.getMethod());
            request.setUrl(template.getUrl());
            request.setContent(template.getContent());
            for (Map.Entry<String, String> header : template.getHeaders().entrySet()) {
                request.setHeader(header.getKey(), header.getValue());
            }
            request.setTimeOut((int) Math.min(REQUEST_TIMEOUT_MS, remaining));
            AtomicBoolean answered = new AtomicBoolean();
            ScheduledTask timeout = scheduler.schedule(() -> {
                if (!answered.compareAndSet(false, true)) return;
                try {
                    net.cancelHttpRequest(request);
                } catch (Exception ignored) {
                    // Cancellation is best effort; the watchdog still owns completion.
                } finally {
                    dispatch.post(() -> retry(Failure.NETWORK, -1, retryNetwork));
                }
            }, request.getTimeOut());
            try {
                net.sendHttpRequest(request, new Net.HttpResponseListener() {
                    @Override public void handleHttpResponse(Net.HttpResponse response) {
                        if (answered.get()) return;
                        final int status;
                        final String body;
                        final String retryAfter;
                        try {
                            status = response.getStatus().getStatusCode();
                            body = response.getResultAsString();
                            retryAfter = response.getHeader("Retry-After");
                        } catch (Exception error) {
                            if (answered.compareAndSet(false, true)) {
                                timeout.cancel();
                                dispatch.post(() -> fail(Failure.INVALID_RESPONSE));
                            }
                            return;
                        }
                        if (!answered.compareAndSet(false, true)) return;
                        timeout.cancel();
                        dispatch.post(() -> {
                            if (completed) return;
                            if (!current.isCurrent()) { fail(Failure.STALE); return; }
                            lastStatus = status;
                            if (status == 429 || status == 502 || status == 503 || status == 504) {
                                retry(failureForStatus(status), retryAfterMillis(retryAfter), true);
                            } else {
                                completed = true;
                                if (!successful(status)) log(failureForStatus(status));
                                listener.onResponse(status, body);
                            }
                        });
                    }

                    @Override public void failed(Throwable error) {
                        if (!answered.compareAndSet(false, true)) return;
                        timeout.cancel();
                        dispatch.post(() -> retry(Failure.NETWORK, -1, retryNetwork));
                    }

                    @Override public void cancelled() {
                        if (!answered.compareAndSet(false, true)) return;
                        timeout.cancel();
                        dispatch.post(() -> fail(Failure.NETWORK));
                    }
                });
            } catch (Exception error) {
                if (answered.compareAndSet(false, true)) {
                    timeout.cancel();
                    dispatch.post(() -> retry(Failure.NETWORK, -1, retryNetwork));
                }
            }
        }

        void retry(Failure failure, long retryAfter, boolean allowed) {
            if (completed) return;
            if (!current.isCurrent()) { fail(Failure.STALE); return; }
            long backoff = (1000L << (attempts - 1)) + Math.max(0, Math.min(250, jitter.millis()));
            long delay = Math.max(backoff, retryAfter);
            if (!allowed || attempts >= MAX_ATTEMPTS
                    || delay >= REQUEST_BUDGET_MS - (clock.now() - started)) {
                fail(failure);
                return;
            }
            scheduler.schedule(() -> dispatch.post(this::attempt), delay);
        }

        void fail(Failure failure) {
            if (completed) return;
            completed = true;
            log(failure);
            listener.onFailure(failure);
        }

        void log(Failure failure) {
            if (Gdx.app != null) {
                String path = template.getUrl().split("\\?", 2)[0];
                Gdx.app.log("CloudSync", template.getMethod() + " " + path + " failed: " + failure
                        + ", http_status=" + lastStatus + ", attempts=" + attempts
                        + ", elapsed_ms=" + (clock.now() - started));
            }
        }
    }

    private static long retryAfterMillis(String value) {
        if (value == null) return -1;
        try {
            long seconds = Long.parseLong(value.trim());
            return seconds < 0 ? -1 : Math.min(seconds, REQUEST_BUDGET_MS / 1000 + 1) * 1000;
        } catch (NumberFormatException ignored) {
            try {
                SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
                format.setLenient(false);
                Date date = format.parse(value.trim());
                return date == null ? -1 : Math.max(0, date.getTime() - System.currentTimeMillis());
            } catch (Exception invalidDate) {
                return -1;
            }
        }
    }
}
