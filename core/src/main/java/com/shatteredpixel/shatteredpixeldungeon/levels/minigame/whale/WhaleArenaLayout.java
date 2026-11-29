package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import java.util.Arrays;

/** Immutable, row-major arena plan. Terrain is projected into Level.map by the caller. */
public final class WhaleArenaLayout {
    public static final int WIDTH = 33, HEIGHT = 33, SIZE = WIDTH * HEIGHT;
    public static final byte WALL = 0, FLOOR = 1, REEF = 2, WATER = 3, FOAM = 4;

    private final byte[] terrain;
    private final int[][] reefGroups, waterPatches;
    private final int hero, boss, exit, attempts;
    private final boolean fallback;

    WhaleArenaLayout(byte[] terrain, int[][] reefGroups, int[][] waterPatches,
                     int hero, int boss, int exit, int attempts, boolean fallback) {
        this.terrain = terrain.clone();
        this.reefGroups = copy(reefGroups);
        this.waterPatches = copy(waterPatches);
        this.hero = hero; this.boss = boss; this.exit = exit;
        this.attempts = attempts; this.fallback = fallback;
    }

    private static int[][] copy(int[][] src) {
        int[][] result = new int[src.length][];
        for (int i = 0; i < src.length; i++) result[i] = src[i].clone();
        return result;
    }

    public static int cell(int x, int y) { return x + y * WIDTH; }
    public static int x(int cell) { return cell % WIDTH; }
    public static int y(int cell) { return cell / WIDTH; }
    public int heroCell() { return hero; }
    public int bossCell() { return boss; }
    public int exitCell() { return exit; }
    public int candidateAttempts() { return attempts; }
    public boolean fallbackUsed() { return fallback; }
    public byte terrainAt(int cell) { return terrain[cell]; }
    public byte[] terrain() { return terrain.clone(); }
    public boolean passable(int cell) { return cell >= 0 && cell < SIZE && terrain[cell] != WALL && terrain[cell] != REEF; }
    public int passableCount() { int n = 0; for (int i = 0; i < SIZE; i++) if (passable(i)) n++; return n; }
    public int[][] reefGroups() { return copy(reefGroups); }
    public int[][] waterPatches() { return copy(waterPatches); }
    public int[] reefCells() { return cells(REEF); }
    public int[] waterCells() { return cells(WATER); }
    public int[] trapCells() { return cells(FOAM); }
    private int[] cells(byte kind) {
        int[] temp = new int[SIZE]; int n = 0;
        for (int i = 0; i < SIZE; i++) if (terrain[i] == kind) temp[n++] = i;
        return Arrays.copyOf(temp, n);
    }
    /** Stable FNV-1a hash of version-independent geometric content. */
    public String layoutHash() {
        long hash = 0xcbf29ce484222325L;
        for (byte value : terrain) { hash ^= value; hash *= 0x100000001b3L; }
        for (int value : new int[]{hero, boss, exit}) {
            for (int shift = 0; shift < 32; shift += 8) { hash ^= (value >>> shift) & 255; hash *= 0x100000001b3L; }
        }
        return String.format(java.util.Locale.ROOT, "%016x", hash);
    }
}
