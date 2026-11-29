package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.watabou.utils.Bundle;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.function.IntPredicate;

/** Bounded observations of visible targets. No actor or live-position access. */
final class WhalePunchMemory {
    private static final double MAX_AGE = 3, MAX_SPEED = 8, STATIONARY_AFTER = 1;
    private static final int MAX_TARGETS = 16, MAX_LEAD = 8;
    private final LinkedHashMap<Integer, Sample> samples = new LinkedHashMap<>(16, 0.75f, true);

    void observe(double time, int actor, int cell, int width) {
        if (!finite(time) || actor < 0 || cell < 0 || width <= 0) return;
        Sample before = samples.get(actor);
        int dx = 0, dy = 0;
        double speed = 0, movedAt = time;
        if (before != null && time >= before.time && time - before.time <= MAX_AGE) {
            if (cell != before.cell) {
                int x = cell % width - before.cell % width, y = cell / width - before.cell / width;
                dx = Integer.signum(x);
                dy = Integer.signum(y);
                double tiles = Math.max(Math.abs(x), Math.abs(y));
                speed = Math.min(MAX_SPEED, tiles / Math.max(0.125, time - before.time));
            } else if (time - before.movedAt <= STATIONARY_AFTER) {
                movedAt = before.movedAt;
                dx = before.dx;
                dy = before.dy;
                speed = before.speed;
            }
        }
        samples.put(actor, new Sample(cell, dx, dy, speed, time, movedAt));
        if (samples.size() > MAX_TARGETS) samples.remove(samples.keySet().iterator().next());
    }

    Observation snapshot(double time, int actor) {
        // A decision must not update observation recency.
        for (Map.Entry<Integer, Sample> entry : samples.entrySet()) {
            if (entry.getKey() != actor) continue;
            Sample last = entry.getValue();
            double elapsed = time - last.time;
            if (!finite(elapsed) || elapsed < -0.063 || elapsed > MAX_AGE) return null;
            return new Observation(last, Math.max(0, elapsed));
        }
        return null;
    }

    void storeInBundle(Bundle bundle) {
        int[] actors = new int[samples.size()], cells = actors.clone(), dx = actors.clone(), dy = actors.clone();
        double[] speed = new double[samples.size()], time = speed.clone(), movedAt = speed.clone();
        int i = 0;
        for (Map.Entry<Integer, Sample> entry : samples.entrySet()) {
            Sample s = entry.getValue();
            actors[i] = entry.getKey();
            cells[i] = s.cell;
            dx[i] = s.dx;
            dy[i] = s.dy;
            speed[i] = s.speed;
            time[i] = s.time;
            movedAt[i++] = s.movedAt;
        }
        bundle.put("actors", actors);
        bundle.put("cells", cells);
        bundle.put("dx", dx);
        bundle.put("dy", dy);
        bundle.put("speed", speed);
        bundle.put("time", time);
        bundle.put("moved_at", movedAt);
    }

    void restoreFromBundle(Bundle bundle) {
        samples.clear();
        if (!bundle.contains("actors") || !bundle.contains("cells") || !bundle.contains("dx")
                || !bundle.contains("dy") || !bundle.contains("speed") || !bundle.contains("time")) return;
        int[] actors = bundle.getIntArray("actors"), cells = bundle.getIntArray("cells");
        int[] dx = bundle.getIntArray("dx"), dy = bundle.getIntArray("dy");
        double[] speed = bundle.getDoubleArray("speed"), time = bundle.getDoubleArray("time");
        double[] movedAt = bundle.contains("moved_at") ? bundle.getDoubleArray("moved_at") : time;
        if (actors == null || cells == null || dx == null || dy == null || speed == null || time == null) return;
        int n = actors.length;
        if (n > MAX_TARGETS || cells.length != n || dx.length != n || dy.length != n
                || speed.length != n || time.length != n || movedAt == null || movedAt.length != n) return;
        for (int i = 0; i < n; i++) {
            if (actors[i] < 0 || cells[i] < 0 || !finite(time[i]) || !finite(speed[i])
                    || speed[i] < 0 || speed[i] > MAX_SPEED) continue;
            double movementTime = finite(movedAt[i]) && movedAt[i] <= time[i] ? movedAt[i] : time[i];
            samples.put(actors[i], new Sample(cells[i], Integer.signum(dx[i]), Integer.signum(dy[i]),
                    speed[i], time[i], movementTime));
        }
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static final class Sample {
        final int cell, dx, dy;
        final double speed, time, movedAt;

        Sample(int cell, int dx, int dy, double speed, double time, double movedAt) {
            this.cell = cell;
            this.dx = dx;
            this.dy = dy;
            this.speed = speed;
            this.time = time;
            this.movedAt = movedAt;
        }
    }

    static final class Observation {
        final int cell, dx, dy;
        final double speed, elapsed;

        Observation(Sample sample, double elapsed) {
            cell = sample.cell;
            dx = sample.dx;
            dy = sample.dy;
            speed = sample.speed;
            this.elapsed = elapsed;
        }

        int[] aims(int width, int height, IntPredicate known) {
            if (width <= 0 || height <= 0 || cell / width >= height || !known.test(cell)) return new int[0];
            LinkedHashSet<Integer> result = new LinkedHashSet<>();
            int projected = cell, behind = cell;
            int lead = dx == 0 && dy == 0 ? 0 : Math.min(MAX_LEAD, (int) Math.round(speed * elapsed));
            for (int i = 0; i < lead; i++) {
                int x = projected % width, y = projected / width;
                if (!knownCell(x + dx, y + dy, width, height, known)
                        || dx != 0 && dy != 0 && (!knownCell(x + dx, y, width, height, known)
                        || !knownCell(x, y + dy, width, height, known))) break;
                behind = projected;
                projected = (y + dy) * width + x + dx;
            }
            result.add(projected);
            result.add(behind);
            result.add(cell);
            if (projected != cell) {
                int x = projected % width, y = projected / width;
                if (knownCell(x - dy, y + dx, width, height, known)) result.add((y + dx) * width + x - dy);
                if (knownCell(x + dy, y - dx, width, height, known)) result.add((y - dx) * width + x + dy);
            }
            int[] aims = new int[result.size()];
            int i = 0;
            for (int option : result) aims[i++] = option;
            return aims;
        }

        private static boolean knownCell(int x, int y, int width, int height, IntPredicate known) {
            return x >= 0 && x < width && y >= 0 && y < height && known.test(y * width + x);
        }
    }
}
