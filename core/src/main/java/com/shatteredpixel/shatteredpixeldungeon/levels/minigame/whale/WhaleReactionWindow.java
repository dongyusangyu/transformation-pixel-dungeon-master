package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

/**
 * Joins evidence from the renderer and the player input boundary for one committed warning.
 * Paint acknowledgement is not input; queued or forced actions must not be passed as manual.
 * The actor still owns the combat response bit and calls recordResponse only after choose succeeds.
 */
public final class WhaleReactionWindow {
    interface Ticket {
        boolean damaging();
    }

    private Ticket active;
    private long latestInput;
    private boolean painted, offered, accepted;

    /** World-time offsets only. A voluntary step changes position before spending its time. */
    public static boolean fitsBeforeRelease(float heroDue, float releaseDue, boolean heroWinsTie) {
        return Float.isFinite(heroDue) && Float.isFinite(releaseDue) && heroDue >= 0f && releaseDue >= 0f
                && (heroDue < releaseDue || heroWinsTie && heroDue == releaseDue);
    }

    /** ordinarySafeSteps excludes blocked, dangerous and otherwise illegal native steps. */
    public static boolean hasSafeChoice(int heroCell, int[] threatened, int[] ordinarySafeSteps) {
        if (heroCell >= 0 && !contains(threatened, heroCell)) return true;
        for (int cell : ordinarySafeSteps) {
            if (cell >= 0 && !contains(threatened, cell)) return true;
        }
        return false;
    }

    /** Actor thread: replaces any earlier commitment and invalidates its callbacks. */
    public synchronized void publish(Ticket warning, long previousInput) {
        if (warning == null || !warning.damaging()) {
            throw new IllegalArgumentException("A damaging warning is required");
        }
        active = warning;
        latestInput = previousInput;
        painted = offered = accepted = false;
    }

    /** Render thread: call after the visible warning has actually been drawn. */
    public synchronized boolean painted(Ticket warning) {
        if (active == null || active != warning) return false;
        painted = true;
        return true;
    }

    /** Input boundary: at this generation the actual hero must be free to choose a safe reply. */
    public synchronized boolean offer(Ticket warning, long generation, boolean hasSafeChoice) {
        if (active == null || active != warning || !painted || accepted || generation < latestInput) return false;
        if (generation > latestInput) {
            latestInput = generation;
            offered = hasSafeChoice;
        } else if (!hasSafeChoice) {
            // A forced effect may revoke the opportunity before any new action was chosen.
            offered = false;
        }
        return offered;
    }

    /** A deliberate new command may be an attack, a move or explicit waiting, even on the line. */
    public synchronized boolean choose(Ticket warning, long generation, boolean manual) {
        if (!manual || !offered || accepted || active != warning || generation != latestInput) return false;
        accepted = true;
        offered = false;
        return true;
    }

    /** A fresh explicit Wait can brace even if an earlier action acknowledged the warning. */
    synchronized boolean chooseFreshWait(Ticket warning, long generation) {
        if (active == null || active != warning || !painted || generation < latestInput
                || generation == latestInput && (!offered || accepted)) return false;
        latestInput = generation;
        accepted = true;
        offered = false;
        return true;
    }

    public synchronized void clear(Ticket expected) {
        if (active != expected) return;
        active = null;
        painted = offered = accepted = false;
    }

    private static boolean contains(int[] cells, int key) {
        for (int cell : cells) {
            if (key == cell) return true;
        }
        return false;
    }
}
