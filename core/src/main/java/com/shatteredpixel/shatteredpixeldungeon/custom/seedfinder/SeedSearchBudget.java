package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.watabou.noosa.Game;

import java.util.concurrent.TimeUnit;

/** Per-search admission budget; changing it never cancels or reorders candidate seeds. */
class SeedSearchBudget {
    private static final long MB = 1024L * 1024;
    private static final long SAMPLE_INTERVAL = TimeUnit.SECONDS.toNanos(1);
    private final int maximum;
    private int workers = 1;
    private int healthySamples;
    private int pauseMillis;
    private boolean sampled;
    private long lastSample;
    private volatile float frameMillis;
    private volatile long lastFrame;
    private volatile boolean hasFrames;

    SeedSearchBudget(boolean parallel) {
        this(parallel, Runtime.getRuntime().availableProcessors(), Runtime.getRuntime().maxMemory());
    }

    SeedSearchBudget(boolean parallel, int processors, long maxHeap) {
        int capacity = parallel ? Math.max(1, Math.min(4, processors - 1)) : 1;
        if (maxHeap <= 128 * MB) capacity = 1;
        else if (maxHeap <= 256 * MB) capacity = Math.min(capacity, 2);
        maximum = capacity;
    }

    int maximum() { return maximum; }
    int pauseMillis() { return pauseMillis; }

    void recordFrame(float seconds, long now) {
        if (!(seconds > 0) || Float.isInfinite(seconds)) return;
        float millis = seconds * 1000f;
        frameMillis = hasFrames ? frameMillis * 0.9f + millis * 0.1f : millis;
        lastFrame = now;
        hasFrames = true;
    }

    int refresh() {
        long now = System.nanoTime();
        if (sampled && now - lastSample < SAMPLE_INTERVAL) return workers;
        Runtime runtime = Runtime.getRuntime();
        boolean restricted = Game.platform != null && Game.platform.isBackgroundWorkRestricted();
        return update(now, runtime.maxMemory(), runtime.totalMemory() - runtime.freeMemory(), restricted);
    }

    int update(long now, long maxHeap, long usedHeap, boolean platformRestricted) {
        if (sampled && now - lastSample < SAMPLE_INTERVAL) return workers;
        sampled = true;
        lastSample = now;
        long remaining = Math.max(0, maxHeap - usedHeap);
        boolean memoryPressure = remaining < Math.max(32 * MB, maxHeap / 8);
        // A stable 30 FPS device is healthy; sustained sub-20 FPS or suspended rendering is not.
        boolean framePressure = hasFrames && (frameMillis > 50 || now - lastFrame > 2 * SAMPLE_INTERVAL);
        if (platformRestricted || memoryPressure || framePressure) {
            workers = 1;
            healthySamples = 0;
            pauseMillis = 25;
        } else {
            pauseMillis = 0;
            int memoryLimit = (int) Math.max(1, Math.min(maximum, (remaining - 32 * MB) / (32 * MB)));
            if (workers > memoryLimit) {
                workers = memoryLimit;
                healthySamples = 0;
            } else if (++healthySamples >= 3) {
                workers = Math.min(memoryLimit, workers + 1);
                healthySamples = 0;
            }
        }
        return workers;
    }
}
