package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;

/** Projects one cell along the target's last observed line of movement. */
final class EnticedTargetMotion {
    private EnticedTargetMotion() {
    }

    static int project(int previous, int current) {
        Level level = Dungeon.level;
        if (level == null || previous == current || !level.insideMap(previous) || !level.insideMap(current)) {
            return current;
        }

        Ballistica motion = new Ballistica(previous, current, Ballistica.WONT_STOP);
        int index = motion.path.indexOf(current);
        return index >= 0 && index + 1 < motion.path.size() ? motion.path.get(index + 1) : current;
    }
}
