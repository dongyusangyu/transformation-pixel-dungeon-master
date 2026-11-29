package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Read-only plan for deploying the four members of the Meditation encounter. */
final class MeditationDeployment {
    final int bossCell;
    final int[] guardCells;
    final List<Integer> clear;
    final Char displaced;
    final int destination;

    private MeditationDeployment(int bossCell, int[] guardCells, List<Integer> clear,
            Char displaced, int destination) {
        this.bossCell = bossCell;
        this.guardCells = guardCells;
        this.clear = clear;
        this.displaced = displaced;
        this.destination = destination;
    }

    static MeditationDeployment plan(TowerBossLevel level, Char hero, long seed) {
        int exit = level.exit();
        if (hero == null || exit < 0 || exit >= level.length()) return null;
        int fixedCell = exit + 6 * level.width();
        if (!arena(level, fixedCell) || !arena(level, hero.pos)) return null;
        Char[] occupants = new Char[level.length()];
        for (Mob mob : level.mobs) {
            if (mob.isAlive() && arena(level, mob.pos)) occupants[mob.pos] = mob;
        }
        for (Char ch : Actor.chars()) {
            if (ch.isAlive() && arena(level, ch.pos)) occupants[ch.pos] = ch;
        }
        occupants[hero.pos] = hero;

        int bossCell = fixedCell;
        List<Integer> clear = new ArrayList<>();
        int[] reachable = flood(level, hero.pos, Collections.emptyList(), false);
        if (usable(level, fixedCell) || removable(level, fixedCell)) {
            if (reachable[fixedCell] < 0) {
                int[] route = flood(level, hero.pos, Collections.emptyList(), true);
                if (route[fixedCell] < 0) return null;
                for (int cell = fixedCell; cell != hero.pos; cell = route[cell]) {
                    if (!usable(level, cell)) clear.add(cell);
                }
                reachable = flood(level, hero.pos, clear, false);
            }
        } else {
            // A structural obstacle stays intact; any other obstruction means retry.
            if (!level.solid[fixedCell] || level.traps.get(fixedCell) != null) return null;
            int bestDistance = Integer.MAX_VALUE;
            bossCell = -1;
            for (int cell = 0; cell < level.length(); cell++) {
                if (reachable[cell] < 0 || occupants[cell] != null) continue;
                int distance = level.distance(fixedCell, cell);
                if (distance < bestDistance) {
                    bossCell = cell;
                    bestDistance = distance;
                }
            }
            if (bossCell < 0) return null;
        }

        Char displaced = occupants[bossCell];
        int destination = -1;
        if (displaced != null) {
            for (int next : neighbors(level, bossCell)) {
                if (reachable[next] >= 0 && occupants[next] == null
                        && (!Char.hasProp(displaced, Char.Property.LARGE) || level.openSpace[next])) {
                    destination = next;
                    break;
                }
            }
            if (destination < 0) return null;
        }
        List<Integer> candidates = new ArrayList<>();
        for (int cell = 0; cell < level.length(); cell++) {
            if (reachable[cell] >= 0 && cell != bossCell && cell != destination && occupants[cell] == null)
                candidates.add(cell);
        }
        if (candidates.size() < 3) return null;
        Collections.shuffle(candidates, new Random(seed));
        return new MeditationDeployment(bossCell,
                new int[]{candidates.get(0), candidates.get(1), candidates.get(2)}, clear, displaced, destination);
    }

    private static int[] flood(TowerBossLevel level, int start, List<Integer> clear, boolean allowRemoval) {
        int[] predecessor = new int[level.length()];
        Arrays.fill(predecessor, -1);
        predecessor[start] = start;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            for (int next : neighbors(level, cell)) {
                if (predecessor[next] >= 0 || !(usable(level, next) || clear.contains(next)
                        || allowRemoval && removable(level, next))) continue;
                predecessor[next] = cell;
                queue.add(next);
            }
        }
        return predecessor;
    }

    private static List<Integer> neighbors(TowerBossLevel level, int cell) {
        List<Integer> cells = new ArrayList<>(8);
        for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) {
            int next = cell + y * level.width() + x;
            if ((x != 0 || y != 0) && arena(level, next)
                    && Math.abs(next % level.width() - cell % level.width()) <= 1) cells.add(next);
        }
        return cells;
    }

    private static boolean arena(TowerBossLevel level, int cell) {
        return cell >= 0 && cell < level.length() && level.isBossArenaCell(cell);
    }

    private static boolean usable(TowerBossLevel level, int cell) {
        return level.passable[cell] && !level.solid[cell] && !level.avoid[cell]
                && level.traps.get(cell) == null
                && cell != level.entrance() && cell != level.exit();
    }

    private static boolean removable(TowerBossLevel level, int cell) {
        return TowerBossLayout.isDestructibleTerrain(level.map[cell])
                && level.traps.get(cell) == null;
    }
}
