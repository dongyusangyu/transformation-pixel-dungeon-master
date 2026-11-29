package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Cast;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleCombat.Skill;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleGeometry.Direction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/** Ranks only read-only, locally legal casts. Ordinary combat is the engine fallback. */
final class WhaleLocalPolicy {
    private static final int OVERCLOCK_RESERVE = 20;
    private static final int OVERCLOCK_START = 32;

    private static final class Ranked {
        final Cast cast;
        final int rank;
        Ranked(Cast cast, int rank) { this.cast = cast; this.rank = rank; }
    }

    /** Hysteresis leaves enough compute for another cast and avoids flipping every walking action. */
    static Boolean overclock(WhaleCombat combat, int distance, boolean canWalk, Skill skill, boolean crowded) {
        boolean crowdPressure = crowded && (skill == Skill.MIRAGE
                || distance >= 1 && (skill == null || skill.isPunch()));
        if (crowdPressure) {
            int cost = skill == null ? 0 : skill.computeCost;
            if (combat.overclocked()) return combat.compute() <= OVERCLOCK_RESERVE ? Boolean.FALSE : null;
            return !combat.throttled() && combat.compute() >= Math.max(OVERCLOCK_START, OVERCLOCK_RESERVE + cost)
                    ? Boolean.TRUE : null;
        }
        boolean defensive = skill == Skill.RICE || skill == Skill.SHIELD || skill == Skill.MIRAGE;
        if (combat.overclocked()) {
            return combat.compute() <= OVERCLOCK_RESERVE || distance < 0 || defensive ? Boolean.FALSE : null;
        }
        boolean chasing = canWalk && distance >= 4 && (skill == null || skill.isPunch());
        boolean fighting = combat.phaseTwo() && distance >= 1 && distance <= 3 && !defensive;
        return !combat.throttled() && (chasing && combat.compute() >= OVERCLOCK_START || fighting && combat.compute() >= 40)
                ? Boolean.TRUE : null;
    }

    static Cast pick(WhaleAbilities abilities, WhaleAbilities.Arena arena, int targetId,
                     int targetCell, boolean crowded, IntUnaryOperator pickTiedIndex) {
        List<Ranked> options = new ArrayList<>();
        int origin = arena.origin(), width = arena.width();
        int distance = targetCell < 0 ? Integer.MAX_VALUE : distance(width, origin, targetCell);
        if (crowded) {
            Cast mirage = abilities.validate(arena, Skill.MIRAGE, null, -1, -1, -1);
            if (mirage != null) return mirage;
            // Take the immediate melee action while the active evasion window protects it.
            if (distance == 1 && arena.mirageActive()) return null;
        }
        add(options, abilities.validate(arena, Skill.RICE, null, -1, -1, -1), distance > 1 ? 100 : 10);
        Direction facing = fromTo(width, origin, targetCell);
        if (facing != null) {
            // Mirage competes for the melee slot or bridges a shield cooldown.
            if (distance <= 1 || arena.exactMovementAllowed()) {
                add(options, abilities.validate(arena, Skill.MIRAGE, null, -1, -1, -1),
                        distance <= 1 ? 72 : distance <= 3 ? 18 : 14);
            }
            if (distance > 2) {
                for (int dy = -6; dy <= 6; dy++) for (int dx = -6; dx <= 6; dx++) {
                    int x = origin % width + dx, y = origin / width + dy;
                    if (x < 0 || x >= width || y < 0 || y >= arena.height()) continue;
                    int landing = x + y * width;
                    int gain = distance - distance(width, landing, targetCell);
                    if (gain >= 2) add(options, abilities.validate(arena, Skill.LEAP, null, -1, landing, -1), 80 + gain);
                }
            }
            add(options, abilities.validate(arena, Skill.PUNCH, null, targetId, -1, -1), distance > 5 ? 95 : 60);
            if (distance > 1) add(options, abilities.validate(arena, Skill.SHIELD, facing, -1, -1, -1), 20);
        }
        if (options.isEmpty()) return null;
        int best = Integer.MIN_VALUE;
        List<Cast> ties = new ArrayList<>();
        for (Ranked option : options) {
            if (option.rank > best) {
                best = option.rank;
                ties.clear();
            }
            if (option.rank == best) ties.add(option.cast);
        }
        return ties.get(ties.size() == 1 ? 0 : pickTiedIndex.applyAsInt(ties.size()));
    }

    private static void add(List<Ranked> options, Cast cast, int rank) {
        if (cast != null) options.add(new Ranked(cast, rank));
    }

    static Direction fromTo(int width, int from, int to) {
        if (to < 0 || to == from) return null;
        int dx = Integer.compare(to % width, from % width), dy = Integer.compare(to / width, from / width);
        for (Direction direction : Direction.values()) {
            if (direction.dx == dx && direction.dy == dy) return direction;
        }
        return null;
    }

    private static int distance(int width, int a, int b) {
        return Math.max(Math.abs(a % width - b % width), Math.abs(a / width - b / width));
    }
}
