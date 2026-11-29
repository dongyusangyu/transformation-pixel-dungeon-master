package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntConsumer;

final class WarBombardmentGeometry {
    private WarBombardmentGeometry() {}

    static boolean isInsideInnerArea(Level level, int origin, int cell) {
        return isInsideInnerArea(level.width(), level.length(), origin, cell);
    }

    private static boolean isInsideInnerArea(int width, int length, int origin, int cell) {
        if (origin < 0 || origin >= length || cell < 0 || cell >= length) return false;
        int dx = cell % width - origin % width;
        int dy = cell / width - origin / width;
        // An even-sized square needs a one-cell bias. Do not shift it at the map edge.
        return dx >= -4 && dx <= 5 && dy >= -4 && dy <= 5;
    }

    static Plan plan(Level level, int origin) {
        int width = level.width(), length = level.length();
        List<Integer> centers = new ArrayList<>();
        if (origin >= 0 && origin < length) {
            for (int center = 0; center < length; center++) {
                if (!level.insideMap(center) || level.solid[center]
                        || isInsideInnerArea(width, length, origin, center)) continue;
                centers.add(center);
            }
        }
        return new Plan(width, length, origin, centers);
    }

    static Plan restore(Level level, int origin, int[] lockedCenters) {
        List<Integer> centers = new ArrayList<>(lockedCenters.length);
        int previous = -1;
        for (int center : lockedCenters) {
            if (center <= previous || !level.insideMap(center)
                    || isInsideInnerArea(level, origin, center)) return null;
            centers.add(center);
            previous = center;
        }
        return level.insideMap(origin) ? new Plan(level.width(), level.length(), origin, centers) : null;
    }

    static final class Plan {
        private final int width;
        private final int origin;
        private final List<Integer> centers;
        private final byte[] coverage;

        private Plan(int width, int length, int origin, List<Integer> centers) {
            this.width = width;
            this.origin = origin;
            this.centers = Collections.unmodifiableList(centers);
            this.coverage = new byte[length];
            for (int center : centers) forEachImpactCell(center, cell -> coverage[cell]++);
        }

        void forEachImpactCell(int center, IntConsumer consumer) {
            int x = center % width, y = center / width;
            int height = coverage.length / width;
            for (int cy = Math.max(1, y - 1); cy <= Math.min(height - 2, y + 1); cy++) {
                for (int cx = Math.max(1, x - 1); cx <= Math.min(width - 2, x + 1); cx++) {
                    int cell = cx + cy * width;
                    if (!isInsideInnerArea(cell)) consumer.accept(cell);
                }
            }
        }

        boolean isInsideInnerArea(int cell) {
            return WarBombardmentGeometry.isInsideInnerArea(width, coverage.length, origin, cell);
        }

        List<Integer> centers() { return centers; }

        int coverageAt(int cell) {
            return cell >= 0 && cell < coverage.length ? coverage[cell] : 0;
        }
    }
}
