package com.shatteredpixel.shatteredpixeldungeon.levels.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Rect;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Geometry supplied by an already completed ordinary floor-15 boss arena. */
public interface BlacksmithArena {
    Level level();
    BlacksmithEncounter blacksmithEncounter();
    boolean ordinaryBossDefeated();
    boolean containsCombatCell(int cell);
    int safeArrivalCell();
    void lockReturnArena();
    void unlockReturnArena();
    /** An opt-in test-mode participant; campaign arenas use the hero. */
    default Char standaloneCombatant() { return null; }
    /** Only the metal gate has its own artwork; other sealed entrances remain walls. */
    default Rect ironGate() { return null; }
    default int[] returnGateCells() { return new int[0]; }

    default boolean emptyCell(int cell, boolean large, Set<Integer> reserved) {
        Level level = level();
        if (cell < 0 || cell >= level.length() || !containsCombatCell(cell)
                || !level.passable[cell] || level.pit[cell] || reserved.contains(cell)
                || large && !level.openSpace[cell]) return false;
        int tile = level.map[cell];
        if (tile == Terrain.ENTRANCE || tile == Terrain.EXIT || tile == Terrain.DOOR
                || tile == Terrain.OPEN_DOOR || tile == Terrain.LOCKED_DOOR
                || Actor.findChar(cell) != null) return false;
        for (int gate : returnGateCells()) if (cell == gate) return false;
        if (level.transitions != null)
            for (LevelTransition transition : level.transitions) if (cell == transition.cell()) return false;
        for (Mob mob : level.mobs.toArray(new Mob[0])) if (mob.pos == cell && mob.isAlive()) return false;
        return true;
    }

    default int findSpawnCell(int near, boolean large) {
        return findSpawnCell(near, large, Collections.emptySet());
    }

    default int findSpawnCell(int near, boolean large, Set<Integer> reserved) {
        Level level = level();
        Set<Integer> closed = new HashSet<>();
        for (int gate : returnGateCells()) closed.add(gate);
        if (level.transitions != null)
            for (LevelTransition transition : level.transitions) closed.add(transition.cell());
        boolean[] traversable = new boolean[level.length()];
        int origin = -1;
        float originDistance = Float.MAX_VALUE;
        for (int cell = 0; cell < level.length(); cell++) {
            if (!containsCombatCell(cell) || !level.passable[cell] || level.pit[cell]
                    || closed.contains(cell)) continue;
            traversable[cell] = !large || level.openSpace[cell];
            float distance = level.trueDistance(cell, safeArrivalCell());
            if (distance < originDistance) { originDistance = distance; origin = cell; }
        }
        if (origin < 0) return -1;

        // Ignore temporary occupants for connectivity, but never route through a sealed gate.
        boolean[] reachable = new boolean[level.length()];
        int[] queue = new int[level.length()];
        int head = 0, tail = 0;
        queue[tail++] = origin;
        reachable[origin] = true;
        while (head < tail) {
            int from = queue[head++];
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                int x = from % level.width() + dx, y = from / level.width() + dy;
                if (x < 0 || x >= level.width() || y < 0 || y >= level.height()) continue;
                int to = x + y * level.width();
                if (reachable[to] || !traversable[to]) continue;
                reachable[to] = true;
                queue[tail++] = to;
            }
        }
        int result = -1;
        float best = Float.MAX_VALUE;
        for (int cell = 0; cell < level.length(); cell++) {
            if (!reachable[cell] || !emptyCell(cell, large, reserved)) continue;
            float distance = level.trueDistance(cell, near);
            if (distance < best) { best = distance; result = cell; }
        }
        return result;
    }

    default int resurrectionCell(Char ch) {
        return findSpawnCell(safeArrivalCell(), Char.hasProp(ch, Char.Property.LARGE));
    }
}
