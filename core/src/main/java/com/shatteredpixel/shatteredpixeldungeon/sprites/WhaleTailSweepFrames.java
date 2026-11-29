package com.shatteredpixel.shatteredpixeldungeon.sprites;

/** Display-only playback of rebuild-v7/tail-spin.json. Indices are local to the two sheets. */
final class WhaleTailSweepFrames {
    private static final int[] END_MS = {150, 250, 335, 420, 525, 705};

    static int bodyFrame(int elapsedMs) {
        for (int i = 0; i < END_MS.length; i++) if (elapsedMs < END_MS[i]) return i;
        return -1;
    }

    static int bladeFrame(int bodyFrame) {
        return bodyFrame >= 2 && bodyFrame <= 4 ? bodyFrame - 2 : -1;
    }

    private WhaleTailSweepFrames() { }
}
