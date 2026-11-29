package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import java.util.List;

/** One native batch, placed on the Boss's reserved summon action. */
public final class WhaleSchool {
    private WhaleSchool() {}

    // Only the synchronous placement entry point can issue a roster admission.
    static final class Admission {
        final WhaleArenaLevel arena;
        final DeepSeekWhale boss;

        private Admission(WhaleArenaLevel arena, DeepSeekWhale boss) {
            this.arena = arena;
            this.boss = boss;
        }
    }

    public static int summon(WhaleArenaLevel arena, DeepSeekWhale boss) {
        if (arena == null || boss == null || !arena.isActive(boss) || !boss.takeSchoolPlacement(arena)) return 0;
        Admission admission = new Admission(arena, boss);
        LandingBoard board = new LandingBoard(arena, boss);
        int count = 0;
        for (int cell : board.bestLandingCells(arena.schoolSummonCount())) {
            LittleWhale fish = new LittleWhale(arena.sessionId(), boss.id(), count);
            fish.pos = cell;
            if (!arena.registerSchoolMember(fish, admission)) continue;
            GameScene.add(fish, Actor.TICK);
            if (arena.mobs.contains(fish)) count++;
        }
        return count;
    }

    public static boolean sameSchool(Char a, Char b) {
        if (a == null || b == null || a == b || !(Dungeon.level instanceof WhaleArenaLevel)) return false;
        WhaleArenaLevel arena = (WhaleArenaLevel) Dungeon.level;
        return arena.encounterActive() && arena.isSchoolMember(a) && arena.isSchoolMember(b);
    }

    static boolean friendlyDamage(Char victim, Object source) {
        Char responsible = source instanceof Char ? (Char) source : source instanceof Char.DeathAttribution
                ? ((Char.DeathAttribution) source).responsibleChar(victim) : null;
        return sameSchool(victim, responsible);
    }

    /** End-of-encounter cleanup also works on a saved arena that has never been bound or scheduled. */
    static void clear(WhaleArenaLevel arena) {
        if (arena != null) arena.clearSchool();
    }

    /** Release existing pins from a live fish without invoking a trap, chasm, or loot roll. */
    static void releasePins(WhaleArenaLevel arena, LittleWhale fish) {
        if (arena == null || fish == null || Dungeon.level != arena || fish.sessionId() != arena.sessionId()
                || Actor.findCharById(fish.id()) != fish || !arena.mobs.contains(fish)) return;
        PinCushion pins = fish.buff(PinCushion.class);
        if (pins == null || pins.getStuckItems().isEmpty()) return;
        int cell = fish.pos;
        if (!arena.insideMap(cell) || arena.pit[cell] || arena.solid[cell] || arena.getTransition(cell) != null) {
            cell = arena.heroCell();
        }
        if (!arena.insideMap(cell) || arena.pit[cell] || arena.solid[cell]) return;
        Heap heap = arena.heaps.get(cell);
        boolean created = heap == null;
        // Keep original stack identities: the return ledger still owns only the items brought in.
        for (MissileWeapon projectile : pins.getStuckItems()) {
            if (!pins.takeStuck(projectile) || !arena.ownsPlayerAsset(projectile)) continue;
            if (heap == null) {
                heap = new Heap();
                heap.pos = cell;
                heap.seen = arena.heroFOV[cell];
            }
            heap.items.addLast(projectile);
        }
        if (heap == null) return;
        if (created) {
            arena.heaps.put(cell, heap);
            GameScene.add(heap);
        } else if (heap.sprite != null) {
            heap.sprite.view(heap).place(cell);
        }
    }

    private static final class LandingBoard {
        final WhaleArenaLevel arena;
        final DeepSeekWhale boss;
        final boolean[] occupied, warned;
        final int[] walkDistance;

        LandingBoard(WhaleArenaLevel arena, DeepSeekWhale boss) {
            this.arena = arena;
            this.boss = boss;
            int length = arena.length();
            occupied = new boolean[length];
            warned = new boolean[length];
            walkDistance = new int[length];

            markOccupied(boss);
            markOccupied(Dungeon.hero);
            for (Char actor : Actor.chars()) markOccupied(actor);
            for (Mob mob : arena.mobs.toArray(new Mob[0])) markOccupied(mob);
            for (TargetedCell warning : TargetedCell.all()) markWarning(warning.pos);
            WhaleCombat.Windup windup = boss.combat().windup();
            if (windup != null) {
                for (int cell : windup.cast().dangerCells()) markWarning(cell);
            }

            boolean[] walkable = new boolean[length];
            for (int cell = 0; cell < length; cell++) {
                walkable[cell] = arena.insideMap(cell) && arena.passable[cell] && !arena.pit[cell]
                        && !arena.solid[cell] && !arena.avoid[cell];
            }
            // Use a private distance map: choosing a landing neither modifies the active actor's path nor rolls RNG.
            PathFinder.buildDistanceMap(boss.pos, walkable, arena.width(), walkDistance, new int[length]);
        }

        private void markOccupied(Char actor) {
            if (actor != null && actor.isAlive() && actor.pos >= 0 && actor.pos < occupied.length) {
                occupied[actor.pos] = true;
            }
        }

        private void markWarning(int cell) {
            if (cell >= 0 && cell < warned.length) warned[cell] = true;
        }

        boolean legal(int cell) {
            if (Dungeon.hero == null || !Dungeon.hero.isAlive() || !arena.isActive(boss)
                    || !arena.insideMap(cell) || occupied[cell] || warned[cell]
                    || !arena.passable[cell] || arena.pit[cell] || arena.solid[cell] || arena.avoid[cell]
                    || walkDistance[cell] == Integer.MAX_VALUE || arena.distance(cell, Dungeon.hero.pos) < 2
                    || arena.traps.get(cell) != null || arena.getTransition(cell) != null) return false;
            int terrain = arena.map[cell];
            return terrain != Terrain.TRAP && terrain != Terrain.SECRET_TRAP && terrain != Terrain.INACTIVE_TRAP;
        }

        List<Integer> bestLandingCells(int limit) {
            List<Integer> visible = new ArrayList<>(), reserve = new ArrayList<>(), selected = new ArrayList<>();
            for (int cell = 0; cell < arena.length(); cell++) {
                if (!legal(cell)) continue;
                if (arena.heroFOV[cell] && boss.fieldOfView != null && boss.fieldOfView[cell]) visible.add(cell);
                else reserve.add(cell);
            }
            // Keep the original two-fish formation when possible. Use less visible cells only if needed.
            if (visible.size() >= 2) {
                for (int cell : bestPair(visible)) {
                    selected.add(cell);
                    visible.remove(Integer.valueOf(cell));
                }
            }
            fillLandings(selected, visible, limit);
            fillLandings(selected, reserve, limit);
            return selected;
        }

        private int[] bestPair(List<Integer> legal) {
            int first = -1, second = -1, bestPreferred = -1, bestSeparation = -1, bestDistance = Integer.MAX_VALUE;
            for (int i = 0; i < legal.size() - 1; i++) {
                int a = legal.get(i), aDistance = arena.distance(boss.pos, a);
                for (int j = i + 1; j < legal.size(); j++) {
                    int b = legal.get(j), bDistance = arena.distance(boss.pos, b);
                    int preferred = inPreferredRing(aDistance) + inPreferredRing(bDistance);
                    int separation = arena.distance(a, b);
                    int distance = aDistance + bDistance;
                    // Iteration is in ascending cell order, so retaining a tie gives stable cell-id ordering.
                    if (preferred > bestPreferred || preferred == bestPreferred && (separation > bestSeparation
                            || separation == bestSeparation && distance < bestDistance)) {
                        bestPreferred = preferred;
                        bestSeparation = separation;
                        bestDistance = distance;
                        first = a;
                        second = b;
                    }
                }
            }
            return new int[]{first, second};
        }

        private void fillLandings(List<Integer> selected, List<Integer> candidates, int limit) {
            while (selected.size() < limit && !candidates.isEmpty()) {
                int best = -1, preferred = -1, separation = -1, closest = Integer.MAX_VALUE;
                for (int cell : candidates) {
                    int distance = arena.distance(boss.pos, cell);
                    int ring = inPreferredRing(distance);
                    int spread = selected.isEmpty() ? 0 : Integer.MAX_VALUE;
                    for (int other : selected) spread = Math.min(spread, arena.distance(cell, other));
                    if (ring > preferred || ring == preferred && (spread > separation
                            || spread == separation && distance < closest)) {
                        best = cell;
                        preferred = ring;
                        separation = spread;
                        closest = distance;
                    }
                }
                selected.add(best);
                candidates.remove(Integer.valueOf(best));
            }
        }

        private int inPreferredRing(int distance) {
            return distance >= 2 && distance <= 3 ? 1 : 0;
        }
    }
}
