package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/** Tracks continuous exposure to a swamp floor's water, independently of movement speed. */
public class SwampEntanglement extends Buff {

    private static final float INTERVAL = 13f;
    private static final float ROOT_DURATION = 3f;
    private static final String REMAINING = "remaining";
    private static final String FLOOR_DEPTH = "floor_depth";
    private static final String FLOOR_BRANCH = "floor_branch";

    private float remaining = INTERVAL;
    private int floorDepth;
    private int floorBranch;
    private Level floor;

    public static boolean isSwamp(Level level) {
        return level instanceof TowerLevel && !(level instanceof TowerBossLevel)
                && level.feeling == Level.Feeling.SWAMP;
    }

    public static boolean isSubmerged(Char ch, Level level) {
        return ch != null && !ch.flying && isSwamp(level)
                && level.water != null && ch.pos >= 0 && ch.pos < level.water.length
                && level.water[ch.pos];
    }

    public static float movementMultiplier(Char ch) {
        return isSubmerged(ch, Dungeon.level) ? 0.5f : 1f;
    }

    /** Occupancy and floor switches share this entry detection, including restored saves. */
    public static void sync(Char ch, Level level) {
        if (ch == null) return;
        SwampEntanglement tracker = ch.buff(SwampEntanglement.class);
        if (!ch.isAlive() || !isSubmerged(ch, level)) {
            if (tracker != null) tracker.detach();
            return;
        }

        if (tracker != null && !tracker.belongsTo(level)) {
            tracker.detach();
            tracker = null;
        }
        if (tracker != null) return;

        tracker = new SwampEntanglement();
        tracker.floor = level;
        tracker.floorDepth = Dungeon.depth;
        tracker.floorBranch = Dungeon.branch;
        if (tracker.attachTo(ch)) {
            tracker.timeToNow();
            tracker.spend(TICK);
            Ooze ooze = ch.buff(Ooze.class);
            if (ooze != null) ooze.extendForSwampEntry();
            if (ch == Dungeon.hero) GLog.w(Messages.get(tracker, "enter"));
        }
    }

    private boolean belongsTo(Level level) {
        if (floorDepth != Dungeon.depth || floorBranch != Dungeon.branch) return false;
        // A restored tracker has no object reference until its saved floor is loaded.
        if (floor == null) floor = level;
        return floor == level;
    }

    @Override public boolean act() {
        if (target == null) return true;
        if (!target.isAlive() || !isSubmerged(target, Dungeon.level)
                || !belongsTo(Dungeon.level)) {
            detach();
            return true;
        }

        remaining -= TICK;
        if (remaining == 5f && target == Dungeon.hero) {
            GLog.w(Messages.get(this, "warning"));
        }
        if (remaining <= 0) {
            Roots roots = Buff.prolong(target, Roots.class, ROOT_DURATION);
            if (target == Dungeon.hero && roots != null && roots.target == target
                    && target.buff(Roots.class) == roots) {
                GLog.n(Messages.get(this, "rooted"));
            }
            remaining = INTERVAL;
        }
        spend(TICK);
        return true;
    }

    @Override public int icon() {
        return BuffIndicator.ROOTS;
    }

    @Override public void tintIcon(Image icon) {
        icon.hardlight(0.35f, 0.8f, 0.3f);
    }

    @Override public String iconTextDisplay() {
        return Integer.toString((int) Math.ceil(remaining));
    }

    @Override public float iconFadePercent() {
        return Math.max(0, (INTERVAL - remaining) / INTERVAL);
    }

    @Override public boolean showIconFadeWithText() {
        return true;
    }

    @Override public String heroMessage() {
        return null;
    }

    @Override public String desc() {
        return Messages.get(this, "desc", dispTurns(remaining), dispTurns(ROOT_DURATION));
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(REMAINING, remaining);
        bundle.put(FLOOR_DEPTH, floorDepth);
        bundle.put(FLOOR_BRANCH, floorBranch);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        remaining = bundle.getFloat(REMAINING);
        floorDepth = bundle.getInt(FLOOR_DEPTH);
        floorBranch = bundle.getInt(FLOOR_BRANCH);
        floor = null;
    }
}
