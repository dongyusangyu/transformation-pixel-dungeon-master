package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Local-RNG-only arena sampling with a verified literal fallback. */
public final class WhaleArenaGenerator {
    public static final int VERSION = 1, MAX_CANDIDATES = 32;
    private static final long SALT = 0x5748414C455F5631L;

    public interface Validator {
        WhaleArenaValidator.Report validate(WhaleArenaLayout layout, WhaleArenaValidator.MovementProfile profile);
    }
    /** A test/diagnostic acceptance gate; production uses unconditional acceptance. */
    public interface CandidateGate { boolean accept(WhaleArenaLayout layout, int attempt); }
    private final Validator validator;
    private final CandidateGate gate;

    public WhaleArenaGenerator(Validator validator, CandidateGate gate) {
        this.validator = java.util.Objects.requireNonNull(validator);
        this.gate = java.util.Objects.requireNonNull(gate);
    }
    public static WhaleArenaLayout generate(long arenaSeed, int generatorVersion) {
        return new WhaleArenaGenerator(WhaleArenaValidator::validate, (layout, attempt) -> true)
                .generateWithGate(arenaSeed, generatorVersion);
    }
    public WhaleArenaLayout generateWithGate(long arenaSeed, int generatorVersion) {
        if (generatorVersion != VERSION) throw new IllegalArgumentException("unsupported arena generator version: " + generatorVersion);
        Random random = new Random(arenaSeed);
        for (int attempt = 1; attempt <= MAX_CANDIDATES; attempt++) {
            WhaleArenaLayout layout = candidate(random, attempt);
            if (layout != null && gate.accept(layout, attempt) && validForBoth(layout)) return layout;
        }
        WhaleArenaLayout fixed = fallback(MAX_CANDIDATES);
        WhaleArenaValidator.Report normal = validator.validate(fixed, WhaleArenaValidator.MovementProfile.NORMAL);
        WhaleArenaValidator.Report large = validator.validate(fixed, WhaleArenaValidator.MovementProfile.LARGE);
        if (!normal.valid() || !large.valid())
            throw new IllegalStateException("invalid arena fallback: " + normal.rejection() + ", " + large.rejection());
        return fixed;
    }
    private boolean validForBoth(WhaleArenaLayout layout) {
        return validator.validate(layout, WhaleArenaValidator.MovementProfile.NORMAL).valid()
                && validator.validate(layout, WhaleArenaValidator.MovementProfile.LARGE).valid();
    }
    public static long arenaSeed(long runSeed, long challengeSerial) {
        if (challengeSerial <= 0) throw new IllegalArgumentException("challengeSerial must be positive");
        return mix64(runSeed ^ SALT ^ challengeSerial);
    }
    public static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }
    private static byte[] circle() {
        byte[] terrain = new byte[WhaleArenaLayout.SIZE];
        for (int y = 0; y < 33; y++) for (int x = 0; x < 33; x++)
            if ((x - 16) * (x - 16) + (y - 16) * (y - 16) <= 225)
                terrain[WhaleArenaLayout.cell(x, y)] = WhaleArenaLayout.FLOOR;
        return terrain;
    }
    private static int[] cells(int... xy) {
        int[] result = new int[xy.length / 2];
        for (int i = 0; i < result.length; i++) result[i] = WhaleArenaLayout.cell(xy[i * 2], xy[i * 2 + 1]);
        return result;
    }
    public static WhaleArenaLayout fallback() { return fallback(MAX_CANDIDATES); }
    private static WhaleArenaLayout fallback(int attempts) {
        byte[] t = circle();
        int[][] reefs = {
                cells(10,12,11,12), cells(20,12,21,12),
                cells(11,20,12,20), cells(21,20,22,20)
        };
        int[][] water = {
                cells(9,16,10,16,9,17,10,17),
                cells(22,15,23,15,22,16,23,16)
        };
        for (int[] group : reefs) for (int c : group) t[c] = WhaleArenaLayout.REEF;
        for (int[] patch : water) for (int c : patch) t[c] = WhaleArenaLayout.WATER;
        t[WhaleArenaLayout.cell(13,16)] = WhaleArenaLayout.FOAM;
        t[WhaleArenaLayout.cell(19,16)] = WhaleArenaLayout.FOAM;
        return new WhaleArenaLayout(t, reefs, water, WhaleArenaLayout.cell(16,22),
                WhaleArenaLayout.cell(16,10), WhaleArenaLayout.cell(16,23), attempts, true);
    }
    private static WhaleArenaLayout candidate(Random random, int attempt) {
        WhaleArenaLayout base = fallback(0);
        byte[] t = base.terrain();
        for (int c : base.reefCells()) t[c] = WhaleArenaLayout.FLOOR;
        List<int[]> groups = new ArrayList<>();
        int count = 4 + random.nextInt(3);
        for (int i = 0; i < count; i++) {
            int x = 5 + random.nextInt(23), y = 5 + random.nextInt(23);
            boolean horizontal = random.nextBoolean();
            int size = 2 + random.nextInt(2);
            int[] group = new int[size];
            for (int j = 0; j < size; j++) {
                int cx = x + (horizontal ? j : 0), cy = y + (horizontal ? 0 : j);
                group[j] = WhaleArenaLayout.cell(cx, cy);
            }
            boolean okay = true;
            for (int c : group) {
                int cx = WhaleArenaLayout.x(c), cy = WhaleArenaLayout.y(c);
                if (t[c] != WhaleArenaLayout.FLOOR ||
                        (Math.abs(cx - 16) <= 1 && (Math.abs(cy - 22) <= 1 || Math.abs(cy - 10) <= 1)) ||
                        c == base.exitCell()) okay = false;
            }
            if (!okay) return null;
            for (int c : group) t[c] = WhaleArenaLayout.REEF;
            groups.add(group);
        }
        return new WhaleArenaLayout(t, groups.toArray(new int[0][]), base.waterPatches(),
                base.heroCell(), base.bossCell(), base.exitCell(), attempt, false);
    }
}
