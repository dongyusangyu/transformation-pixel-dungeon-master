package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.watabou.utils.Bundle;

/** Intelligence may choose an order; only its recipient's native actor action ages it. */
public final class WhaleSchoolOrder {
    private static final int DURATION = 3;

    public enum Kind { MOVE_TO, FOCUS }

    private final Kind kind;
    private final int value;
    private int remaining;

    private WhaleSchoolOrder(Kind kind, int value, int remaining) {
        this.kind = kind;
        this.value = value;
        this.remaining = remaining;
    }

    public static WhaleSchoolOrder moveTo(int cell) {
        if (cell < 0) throw new IllegalArgumentException("Invalid movement cell");
        return new WhaleSchoolOrder(Kind.MOVE_TO, cell, DURATION);
    }

    public static WhaleSchoolOrder focus(int targetId) {
        if (targetId <= 0) throw new IllegalArgumentException("Invalid focus target");
        return new WhaleSchoolOrder(Kind.FOCUS, targetId, DURATION);
    }

    public Kind kind() { return kind; }
    public int cell() { return kind == Kind.MOVE_TO ? value : -1; }
    public int targetId() { return kind == Kind.FOCUS ? value : -1; }
    public int remaining() { return remaining; }
    public void afterFishAction() { if (remaining > 0) remaining--; }

    public boolean sameInstruction(WhaleSchoolOrder other) {
        return other != null && kind == other.kind && value == other.value;
    }

    public void storeInBundle(Bundle data) {
        data.put("kind", kind.name());
        data.put("value", value);
        data.put("remaining", remaining);
    }

    public static WhaleSchoolOrder restoreFromBundle(Bundle data) {
        if (data == null) return null;
        String rawKind = data.getTyped("kind", String.class);
        Integer value = data.getTyped("value", Integer.class);
        Integer left = data.getTyped("remaining", Integer.class);
        if (rawKind == null || value == null || left == null || left < 1 || left > DURATION) return null;
        Kind kind;
        try {
            kind = Kind.valueOf(rawKind);
        } catch (IllegalArgumentException unknownOrder) {
            return null;
        }
        if (value < 0 || kind == Kind.FOCUS && value == 0) return null;
        return new WhaleSchoolOrder(kind, value, left);
    }
}
