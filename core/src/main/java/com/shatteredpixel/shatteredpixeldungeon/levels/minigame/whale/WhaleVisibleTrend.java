package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.Arrays;

/** A three-window tape of one admitted target's observed movement. */
public final class WhaleVisibleTrend implements Bundlable {

    // 0 is unknown; 1..9 encode the signed (dx, dy) pair, including HOLD.
    private static final int UNKNOWN = 0;
    private static final int HOLD = 5;
    private static final int WINDOW_COUNT = 3;

    private final int[] completed = new int[WINDOW_COUNT]; // oldest first
    private boolean active;
    private double anchor;
    private double lastObservedAt;
    private long window;
    private int owner = -1;
    private int x, y;
    private int startX, startY;
    private boolean visible;
    private boolean knownStart;
    private boolean lostSight;

    void beginIfNeeded(double absoluteWorldTime) {
        if (!active) begin(absoluteWorldTime);
    }

    public void begin(double absoluteWorldTime) {
        if (!Double.isFinite(absoluteWorldTime)) {
            throw new IllegalArgumentException("Non-finite trend start time");
        }
        active = true;
        anchor = lastObservedAt = absoluteWorldTime;
        window = 0;
        owner = -1;
        visible = knownStart = lostSight = false;
        Arrays.fill(completed, UNKNOWN);
    }

    /**
     * Supplies what is visible from this exact simulation timestamp onward.
     * Advance before applying the new snapshot: an event exactly at the end
     * of [start, end) belongs to the next window. The pre-event position then
     * serves as that next window's baseline if the same target was visible.
     * Report intervening movement and sight changes at their actual times.
     */
    public void observe(double absoluteWorldTime, int targetId, int x, int y, boolean visible) {
        if (!active || !Double.isFinite(absoluteWorldTime) || absoluteWorldTime < lastObservedAt) {
            return;
        }
        long nextWindow = windowAt(absoluteWorldTime);
        if (nextWindow > window) {
            advance(nextWindow);
        }
        lastObservedAt = absoluteWorldTime;

        if (!visible || targetId < 0) {
            // Neither absent targets nor hidden coordinates supply a new owner.
            this.visible = false;
            lostSight = true;
            return;
        }
        if (owner != targetId) {
            owner = targetId;
            Arrays.fill(completed, UNKNOWN);
            knownStart = lostSight = false;
        }
        if (!knownStart && !lostSight && absoluteWorldTime == anchor + window) {
            startX = x;
            startY = y;
            knownStart = true;
        }
        this.visible = true;
        this.x = x;
        this.y = y;
    }

    private long windowAt(double time) {
        long index = (long) (time - anchor);
        // Use the actual boundary as represented by anchor + n: subtraction
        // can place an exact boundary just below an integer for a decimal anchor.
        if (index > 0 && time < anchor + index) return index - 1;
        if (index < Long.MAX_VALUE && time >= anchor + (index + 1)) return index + 1;
        return index;
    }

    private void advance(long nextWindow) {
        long elapsed = nextWindow - window;
        int first = visible && knownStart && !lostSight
                ? encode(Integer.compare(x, startX), Integer.compare(y, startY))
                : UNKNOWN;
        // For subsequent completed windows the held snapshot is unchanged.
        int rest = visible ? HOLD : UNKNOWN;
        if (elapsed >= WINDOW_COUNT) {
            Arrays.fill(completed, rest);
            if (elapsed == WINDOW_COUNT) completed[0] = first;
        } else {
            int shift = (int) elapsed;
            System.arraycopy(completed, shift, completed, 0, WINDOW_COUNT - shift);
            completed[WINDOW_COUNT - shift] = first;
            Arrays.fill(completed, WINDOW_COUNT - shift + 1, WINDOW_COUNT, rest);
        }
        window = nextWindow;
        startX = x;
        startY = y;
        knownStart = visible;
        lostSight = false;
    }

    /** Returns a fresh projected {x, y}, or null without current sight or two matching votes. */
    public int[] project(int targetId) {
        if (!visible || owner != targetId) return null;
        for (int i = WINDOW_COUNT - 1; i > 0; i--) {
            int vote = completed[i];
            if (vote == UNKNOWN) continue;
            for (int j = i - 1; j >= 0; j--) {
                if (completed[j] == vote) {
                    int pair = vote - 1;
                    return new int[]{x + pair / 3 - 1, y + pair % 3 - 1};
                }
            }
        }
        return null;
    }

    String[] publicDirections(boolean targetVisible) {
        String[] result = {"UNKNOWN", "UNKNOWN", "UNKNOWN"};
        if (!visible || !targetVisible) return result;
        for (int i = 0; i < completed.length; i++) {
            if (completed[i] == UNKNOWN) continue;
            int code = completed[i] - 1;
            int dx = code / 3 - 1, dy = code % 3 - 1;
            if (dx == 0 && dy == 0) result[i] = "HOLD";
            for (WhaleGeometry.Direction d : WhaleGeometry.Direction.values()) {
                if (d.dx == dx && d.dy == dy) result[i] = d.name();
            }
        }
        return result;
    }

    private static int encode(int dx, int dy) {
        return HOLD + dx * 3 + dy;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        bundle.put("active", active);
        if (!active) return;
        bundle.put("anchor", anchor);
        bundle.put("last_observed_at", lastObservedAt);
        bundle.put("owner", owner);
        bundle.put("visible", visible);
        if (visible) {
            bundle.put("x", x);
            bundle.put("y", y);
        }
        bundle.put("known_start", knownStart);
        bundle.put("lost_sight", lostSight);
        if (knownStart && !lostSight) {
            bundle.put("start_x", startX);
            bundle.put("start_y", startY);
        }
        bundle.put("completed", completed);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        active = bundle.getBoolean("active");
        visible = false;
        Arrays.fill(completed, UNKNOWN);
        if (!active) return;
        anchor = bundle.getDouble("anchor");
        lastObservedAt = bundle.getDouble("last_observed_at");
        window = windowAt(lastObservedAt);
        owner = bundle.getInt("owner");
        visible = bundle.getBoolean("visible");
        x = bundle.getInt("x");
        y = bundle.getInt("y");
        knownStart = bundle.getBoolean("known_start");
        lostSight = bundle.getBoolean("lost_sight");
        startX = bundle.getInt("start_x");
        startY = bundle.getInt("start_y");
        int[] saved = bundle.getIntArray("completed");
        if (saved != null && saved.length == WINDOW_COUNT) {
            System.arraycopy(saved, 0, completed, 0, WINDOW_COUNT);
        }
    }
}
