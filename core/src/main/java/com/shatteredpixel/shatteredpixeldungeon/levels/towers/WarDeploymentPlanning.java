package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.PlagueMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.Sewage;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.WallOfLight.LightWall;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey.KeyWall;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController.DeploymentFailure;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.watabou.utils.PathFinder;
import java.util.*;
import java.util.function.Consumer;

import static com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController.DeploymentFailure.*;

/** Finite read-only native geometry planning. No actors, constructors, draws or world writes. */
final class WarDeploymentPlanning {
    private static final int EYE_OFFSET = 5;
    private WarDeploymentPlanning() { }

    static WarDeploymentPlan preflight(TowerBossLevel level, Hero hero, WarKnight owner,
            int ownerId, String encounterToken, TowerBossLayout.ArenaBounds bounds,
            List<WarShadowTemplates.WavePlan> savedWaves, Consumer<DeploymentFailure> failure) {
        if (!identity(level, hero, owner, ownerId, encounterToken) || !bounds(level, bounds)
                || savedWaves == null || savedWaves.size() != 3) return null;
        for (int i = 0; i < 3; i++) if (savedWaves.get(i) == null || savedWaves.get(i).wave() != i + 1) return null;
        int distance = (bounds.right - bounds.left + 1) % 2 == 1 ? 6 : 7;
        int left = (bounds.left + bounds.right - distance) / 2;
        if (2 * left + distance != bounds.left + bounds.right) return null;
        List<Integer> rows = new ArrayList<>();
        for (int y = bounds.top; y <= bounds.bottom; y++) rows.add(y);
        rows.sort(Comparator.comparingInt((Integer y) -> Math.abs(2 * y - (level.height() - 1)))
                .thenComparingInt(y -> y));
        DeploymentFailure furthest = GENERAL;
        for (int y : rows) {
            int[] seats = {left + y * level.width(), left + distance + y * level.width()};
            Context context = new Context(level, hero, owner, bounds, true, true, seats, true, false);
            if (!context.living.isEmpty()) return null;
            WarDeploymentPlan first = context.seatsValid(seats, true)
                    ? context.solve(seats, null, savedWaves.get(0), savedWaves, true) : null;
            if (first != null) return first;
            if (rank(context.failure) > rank(furthest)) furthest = context.failure;
        }
        failure.accept(furthest);
        return null;
    }

    private static int rank(DeploymentFailure failure) {
        switch (failure) {
            case SIGHT: return 1;
            case EYE_PAD: return 2;
            case ROUTE: return 3;
            default: return 0;
        }
    }

    static WarDeploymentPlan planWaveDeployment(TowerBossLevel level, Hero hero,
            WarKnight owner, TowerBossLayout.ArenaBounds bounds, int[] savedSeats,
            WarShadowTemplates.WavePlan savedWave, Consumer<DeploymentFailure> failure) {
        if (owner == null || owner.controller() == null || savedWave == null
                || !identity(level, hero, owner, owner.controller().ownerId(), owner.encounterToken())
                || !bounds(level, bounds)) return null;
        Context context = new Context(level, hero, owner, bounds, false, false, savedSeats, true, false);
        WarDeploymentPlan plan = planWave(context, savedSeats, savedWave);
        if (plan == null) {
            // A waiting hint is warranted only when ordinary web decay alone would make
            // this same deployment legal. This second projection is never committed.
            Blob web = level.blobs.get(Web.class);
            Context afterDecay = web != null && web.volume > 0
                    ? new Context(level, hero, owner, bounds, false, false, savedSeats, true, true) : null;
            failure.accept(afterDecay != null && planWave(afterDecay, savedSeats, savedWave) != null
                    ? TEMPORARY : context.failure);
        }
        return plan;
    }

    private static WarDeploymentPlan planWave(Context context, int[] seats, WarShadowTemplates.WavePlan wave) {
        if (!context.seatsValid(seats, false)) return null;
        if (!context.makeRoom(seats, eyeCell(context.level, context.bounds, seats))) {
            context.failure = EYE_PAD;
            return null;
        }
        int[] cells = new int[context.living.size()];
        for (int i = 0; i < cells.length; i++) cells[i] = context.position(context.living.get(i));
        return context.solve(seats, cells, wave, Collections.singletonList(wave), false);
    }

    static boolean stillValid(TowerBossLevel level, Hero hero, WarKnight owner, WarDeploymentPlan plan) {
        return stillValid(level, hero, owner, plan, plan != null && plan.initial, true);
    }

    static boolean stillValidAfterOpeningCleanup(TowerBossLevel level, Hero hero, WarKnight owner, WarDeploymentPlan plan) {
        return stillValid(level, hero, owner, plan, false, true);
    }

    static boolean stillValidAfterLocalCleanup(TowerBossLevel level, Hero hero, WarKnight owner, WarDeploymentPlan plan) {
        return stillValid(level, hero, owner, plan, false, false);
    }

    private static boolean stillValid(TowerBossLevel level, Hero hero, WarKnight owner, WarDeploymentPlan plan,
            boolean projectOpeningCleanup, boolean localCleanup) {
        if (plan == null || plan.level != level || plan.hero != hero || plan.owner != owner
                || !identity(level, hero, owner, plan.ownerId, plan.encounterToken)
                || level.width() != plan.width || level.height() != plan.height || !bounds(level, plan.bounds)) return false;
        int[] seats = {plan.preparation().heroCell, plan.preparation().bossCell};
        int eye = eyeCell(level, plan.bounds, seats);
        Context c = new Context(level, hero, owner, plan.bounds, plan.initial, projectOpeningCleanup, seats, localCleanup, false);
        if (!c.seatsValid(seats, plan.initial) || !c.living.equals(plan.living)) return false;
        if (localCleanup && (!matchesTerrainEdits(c, plan) || !c.webCells.equals(plan.webCells)
                || !c.smokeCells.equals(plan.smokeCells))) return false;
        int[] primordial = plan.primordialCells();
        if (!plan.initial) {
            if (!c.makeRoom(seats, eye) || !c.moves.equals(plan.moves) || primordial.length != c.living.size()) return false;
            for (int i = 0; i < primordial.length; i++) if (c.position(c.living.get(i)) != primordial[i]) return false;
        } else if (!Arrays.equals(primordial, c.openingFormation(seats[0])) || !c.living.isEmpty()) return false;
        WarShadowTemplates.WavePlan recipe = plan.recipes.get(0);
        if (recipe.wave() != plan.waveIndex() || !c.complete(seats, primordial, plan.eyeCell(), plan.shadowCells(), recipe, plan.initial)) return false;
        if (plan.initial) for (int i = 1; i < plan.recipes.size(); i++)
            if (c.solve(seats, primordial, plan.recipes.get(i), Collections.singletonList(plan.recipes.get(i)), false) == null) return false;
        return true;
    }

    private static boolean matchesTerrainEdits(Context context, WarDeploymentPlan plan) {
        if (!plan.initial || context.projectOpeningCleanup) return context.terrainChanges.equals(plan.terrainChanges);
        // Original occupants can trample cover during their death/drop effects. Accept
        // edits already satisfied, but not a newly changed blocker that wasn't planned.
        Map<Integer, Integer> pending = new LinkedHashMap<>(plan.terrainChanges);
        pending.entrySet().removeIf(edit -> context.level.map[edit.getKey()] == edit.getValue());
        return context.terrainChanges.equals(pending);
    }

    private static boolean identity(TowerBossLevel level, Hero hero, WarKnight owner, int ownerId, String token) {
        // Check controller first: id() on a fresh unbound actor would itself allocate an ID.
        if (level == null || level != Dungeon.level || hero == null || hero != Dungeon.hero || !hero.isAlive()
                || owner == null || !owner.isAlive() || owner.controller() == null || ownerId <= 0
                || token == null || token.isEmpty() || level.mobs == null) return false;
        WarBattleController controller = owner.controller();
        return controller.phase() != WarBattleRules.Phase.FINISHED && controller.ownerId() == ownerId && owner.id() == ownerId
                && token.equals(owner.encounterToken()) && token.equals(controller.encounterToken());
    }

    private static boolean bounds(TowerBossLevel l, TowerBossLayout.ArenaBounds b) {
        return b != null && b.left > 0 && b.top > 0 && b.right < l.width() - 1 && b.bottom < l.height() - 1;
    }

    private static int eyeCell(Level level, TowerBossLayout.ArenaBounds bounds, int[] seats) {
        if (seats == null || seats.length != 2 || seats[1] < 0 || seats[1] >= level.length()
                || seats[1] % level.width() + EYE_OFFSET > bounds.right) return -1;
        return seats[1] + EYE_OFFSET;
    }

    /** Only actual harmful/warning effects, not beneficial water, foliage, steam or smoke. */
    private static boolean harmful(Blob b) {
        return b instanceof Fire || b instanceof Inferno || b instanceof CursedFlame || b instanceof SacrificialFire
                || b instanceof ToxicGas || b instanceof CorrosiveGas || b instanceof StenchGas
                || b instanceof ParalyticGas || b instanceof ConfusionGas || b instanceof Freezing
                || b instanceof Blizzard || b instanceof Electricity || b instanceof Web || b instanceof RuneWeb
                || b instanceof BlacksmithWebAnchor || b instanceof Pheromone || b instanceof GooWarn
                || b instanceof PlagueMiasma || b instanceof Sewage || b instanceof VaultFlameTraps
                || b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.blobs.vault.VaultFlameTraps;
    }

    private static boolean affects(Blob blob, int cell) {
        return blob != null && blob.volume > 0 && blob.cur != null && cell < blob.cur.length && blob.cur[cell] > 0;
    }

    private static final class Context {
        final TowerBossLevel level;
        final Hero hero;
        final WarKnight owner;
        final TowerBossLayout.ArenaBounds bounds;
        final Mob[] mobs;
        final boolean[] terrain, free, openSpace, projectedBlocking;
        final boolean opening, projectOpeningCleanup;
        final List<PrimordialHero> living = new ArrayList<>();
        final Map<Mob, Integer> moves = new LinkedHashMap<>();
        final Map<Integer, Integer> terrainChanges = new LinkedHashMap<>();
        final Set<Integer> webCells = new LinkedHashSet<>(), smokeCells = new LinkedHashSet<>();
        DeploymentFailure failure = GENERAL;
        Context(TowerBossLevel level, Hero hero, WarKnight owner, TowerBossLayout.ArenaBounds bounds,
                boolean opening, boolean projectOpeningCleanup, int[] seats, boolean localCleanup, boolean expiredWeb) {
            this.level = level; this.hero = hero; this.owner = owner; this.bounds = bounds;
            this.opening = opening; this.projectOpeningCleanup = projectOpeningCleanup;
            mobs = level.mobs.toArray(new Mob[0]);
            boolean[] passable = level.passable, solid = level.solid, avoid = level.avoid;
            boolean[] clearance = level.openSpace, blocking = null;
            Blob web = level.blobs.get(Web.class);
            Blob smoke = level.blobs.get(SmokeScreen.class);
            Blob key = level.blobs.get(KeyWall.class);
            Blob light = level.blobs.get(LightWall.class);
            if (localCleanup) {
                for (int cell : cleanupFootprint(seats)) {
                    if (protectedOverlay(cell)) continue;
                    boolean removeWeb = affects(web, cell);
                    if (!opening) {
                        if (removeWeb) webCells.add(cell);
                        if (affects(smoke, cell)) smokeCells.add(cell);
                    }
                    int terrain = level.map[cell];
                    if (TowerBossLayout.isDestructibleTerrain(terrain) && clearableTerrain(cell, removeWeb ? web : null))
                        terrainChanges.put(cell, terrain == Terrain.BARRICADE ? Terrain.EMPTY : Terrain.GRASS);
                }
            }
            // Rebuild only scratch flags. Outside this footprint keep terrain and effects intact;
            // opening simply previews the independently existing full combat-blob cleanup.
            for (int cell = 0; cell < level.length(); cell++) {
                boolean removeWeb = affects(web, cell)
                        && (projectOpeningCleanup || webCells.contains(cell) || (expiredWeb && !protectedOverlay(cell)));
                boolean removeKey = projectOpeningCleanup && affects(key, cell);
                boolean removeLight = projectOpeningCleanup && affects(light, cell);
                Integer replacement = terrainChanges.get(cell);
                if (!removeWeb && !removeKey && !removeLight && replacement == null) continue;
                if (solid == level.solid) {
                    passable = passable.clone(); solid = solid.clone(); avoid = avoid.clone();
                    blocking = level.losBlocking.clone(); clearance = clearance.clone();
                }
                int flags = Terrain.flags[replacement == null ? level.map[cell] : replacement];
                boolean keepsKey = !removeKey && affects(key, cell), keepsLight = !removeLight && affects(light, cell);
                solid[cell] = (flags & Terrain.SOLID) != 0 || keepsKey || keepsLight || !removeWeb && affects(web, cell);
                blocking[cell] = (flags & Terrain.LOS_BLOCKING) != 0 || keepsKey;
                passable[cell] = (flags & Terrain.PASSABLE) != 0 && !keepsKey && !keepsLight;
                avoid[cell] = (flags & Terrain.AVOID) != 0 && !keepsKey && !keepsLight;
            }
            if (solid != level.solid) {
                Blob eternalFire = level.blobs.get(EternalFire.class);
                if (eternalFire != null && eternalFire.cur != null)
                    EternalFire.onBuildFlagMaps(level.length(), eternalFire.cur, eternalFire.volume, passable);
                Level.buildFlagMaps(level.width(), level.length(), passable, avoid, blocking, solid, clearance);
            }
            openSpace = clearance; projectedBlocking = blocking;
            terrain = new boolean[level.length()]; free = new boolean[level.length()];
            for (int cell = 0; cell < terrain.length; cell++) {
                int x = cell % level.width(), y = cell / level.width();
                if (x < bounds.left || x > bounds.right || y < bounds.top || y > bounds.bottom
                        || !passable[cell] || solid[cell] || level.pit[cell] || avoid[cell]) continue;
                int t = level.map[cell];
                if (t == Terrain.ENTRANCE || t == Terrain.ENTRANCE_SP || t == Terrain.EXIT || t == Terrain.UNLOCKED_EXIT
                        || t == Terrain.LOCKED_EXIT || t == Terrain.LOCKED_DOOR || t == Terrain.HERO_LKD_DR
                        || t == Terrain.SECRET_TRAP || t == Terrain.TRAP) continue;
                Trap trap = level.traps == null ? null : level.traps.get(cell);
                if (trap != null && trap.active) continue;
                boolean danger = false;
                if (level.blobs != null) for (Blob b : level.blobs.values())
                    if (harmful(b) && !(projectOpeningCleanup && WarBattlefield.clearsOpeningBlob(b))
                            && !(b == web && (webCells.contains(cell) || (expiredWeb && !protectedOverlay(cell))))
                            && affects(b, cell)) { danger = true; break; }
                terrain[cell] = free[cell] = !danger;
            }
            for (Mob mob : mobs) {
                if (!projectOpeningCleanup && mob != owner && mob.pos >= 0 && mob.pos < free.length) free[mob.pos] = false;
                WarOwned marker = mob.buff(WarOwned.class);
                if (mob instanceof PrimordialHero && mob.isAlive() && mob.isActive()
                        && !((PrimordialHero) mob).removalRequested() && marker != null
                        && marker.role() == WarOwned.Role.PRIMORDIAL && marker.belongsTo(owner.id(), owner.encounterToken()))
                    living.add((PrimordialHero) mob);
            }
            // Stable ordering without assigning IDs to unrelated/uninitialized actors.
            living.sort(Comparator.comparingInt(p -> p.heroClass().ordinal()));
            if (!opening && hero.pos >= 0 && hero.pos < free.length) free[hero.pos] = false;
            if (!projectOpeningCleanup) for (Char ch : Actor.chars())
                if (ch != owner && ch != hero && ch.pos >= 0 && ch.pos < free.length) free[ch.pos] = false;
        }

        private boolean protectedOverlay(int cell) {
            for (Blob blob : level.blobs.values()) if (!(projectOpeningCleanup && WarBattlefield.clearsOpeningBlob(blob)) && affects(blob, cell)
                    && (blob instanceof BlacksmithWebAnchor || blob instanceof LightWall || blob instanceof KeyWall
                       || blob instanceof EternalFire)) return true;
            return false;
        }

        private boolean clearableTerrain(int cell, Blob projectedWeb) {
            if (level.traps != null && level.traps.get(cell) != null) return false;
            for (Blob blob : level.blobs.values())
                if (blob != projectedWeb && !(projectOpeningCleanup && WarBattlefield.clearsOpeningBlob(blob))
                        && harmful(blob) && affects(blob, cell)) return false;
            return true;
        }

        private Set<Integer> cleanupFootprint(int[] seats) {
            Set<Integer> cells = new LinkedHashSet<>();
            if (seats == null || seats.length != 2) return cells;
            int a = seats[0], b = seats[1], w = level.width();
            if (a < 0 || b < a || b >= level.length() || a / w != b / w
                    || a % w < bounds.left || b % w > bounds.right
                    || a / w < bounds.top || a / w > bounds.bottom) return cells;
            for (int cell = a; cell <= b; cell++) cells.add(cell);
            cells.addAll(pad(eyeCell(level, bounds, seats), true));
            return cells;
        }

        int[] openingFormation(int seat) {
            int west = seat - 3, rowOffset = 3 * level.width();
            if (seat % level.width() - 3 < bounds.left) return null;
            return new int[]{seat + 3, west - rowOffset, west, west + rowOffset};
        }

        private List<Integer> pad(int eye, boolean includeEye) {
            List<Integer> cells = new ArrayList<>(9);
            if (eye < 0) return cells;
            int ex = eye % level.width(), ey = eye / level.width();
            for (int y = Math.max(ey - 1, bounds.top); y <= Math.min(ey + 1, bounds.bottom); y++)
                for (int x = Math.max(ex - 1, bounds.left); x <= Math.min(ex + 1, bounds.right); x++) {
                    int cell = x + y * level.width();
                    if (includeEye || cell != eye) cells.add(cell);
                }
            return cells;
        }

        int position(Mob mob) {
            return moves.getOrDefault(mob, mob.pos);
        }

        boolean makeRoom(int[] seats, int eye) {
            if (eye < 0) return false;
            List<Integer> reserved = pad(eye, true);
            List<Mob> blockers = new ArrayList<>();
            for (int cell : reserved) {
                Mob occupant = null;
                for (Mob mob : mobs) if (mob.pos == cell) {
                    if (occupant != null || mob == owner || !mob.isAlive()) return false;
                    occupant = mob;
                }
                Char actor = Actor.findChar(cell);
                if (hero.pos == cell || (actor != null && actor != occupant)) return false;
                if (occupant != null) {
                    blockers.add(occupant);
                    free[cell] = terrain[cell];
                }
            }
            if (blockers.isEmpty()) return true;
            int[] distances = new int[free.length], queue = new int[free.length];
            for (Mob mob : blockers) {
                boolean[] walk = free.clone();
                for (int cell = seats[0]; cell <= seats[1]; cell++) walk[cell] = false;
                if (Char.hasProp(mob, Char.Property.LARGE))
                    for (int cell = 0; cell < walk.length; cell++) walk[cell] &= openSpace[cell];
                PathFinder.buildDistanceMap(mob.pos, walk, level.width(), distances, queue);
                int best = -1, distance = Integer.MAX_VALUE;
                for (int cell = 0; cell < free.length; cell++)
                    if (walk[cell] && !reserved.contains(cell) && distances[cell] < distance) {
                        best = cell; distance = distances[cell];
                    }
                if (best < 0) return false;
                moves.put(mob, best);
                free[best] = false;
            }
            return true;
        }

        boolean seatsValid(int[] seats, boolean initial) {
            if (seats == null || seats.length != 2) return false;
            int a = seats[0], b = seats[1], w = level.width();
            int distance = (bounds.right - bounds.left + 1) % 2 == 1 ? 6 : 7;
            if (a < 0 || b < 0 || a >= free.length || b >= free.length || a / w != b / w
                    || b - a != distance || a % w + b % w != bounds.left + bounds.right) return false;
            for (int cell = a; cell <= b; cell++) {
                if (!terrain[cell] || (!opening && cell != a && hero.pos == cell)) {
                    failure = SIGHT;
                    return false;
                }
                // Existing combatants can stand between the fixed seats after a wave.
                // They do not obstruct the native sight check; only the seats must stay free.
                if (!projectOpeningCleanup && (initial || cell == a || cell == b))
                    for (Mob m : mobs) if (m != owner && m.pos == cell) {
                        failure = SIGHT;
                        return false;
                    }
            }
            if (seatSight(hero, a, distance)[b] && seatSight(owner, b, distance)[a]) return true;
            failure = SIGHT;
            return false;
        }

        private boolean[] seatSight(Char observer, int source, int distance) {
            return level.warSeatFieldOfView(observer, source, distance, projectedBlocking,
                    cell -> projectOpeningCleanup || smokeCells.contains(cell));
        }

        WarDeploymentPlan solve(int[] seats, int[] fixedPrimordials, WarShadowTemplates.WavePlan wave,
                List<WarShadowTemplates.WavePlan> recipes, boolean initial) {
            int[] primordial = initial ? openingFormation(seats[0]) : fixedPrimordials;
            if (primordial == null) {
                failure = ROUTE;
                return null;
            }
            int eye = eyeCell(level, bounds, seats);
            failure = EYE_PAD;
            if (eye < 0 || !free[eye] || contains(primordial, eye)) return null;
            int[] shadows = allocate(primordial, eye, wave);
            if (shadows == null) return null;
            if (initial) for (int i = 1; i < recipes.size(); i++)
                if (allocate(primordial, eye, recipes.get(i)) == null) return null;
            failure = ROUTE;
            if (!complete(seats, primordial, eye, shadows, wave, initial)) return null;
            return new WarDeploymentPlan(level, hero, owner, owner.id(), owner.encounterToken(), bounds,
                    new WarBattleController.Preparation(seats[0], seats[1]), primordial, wave.wave(), eye, shadows,
                    recipes, living, initial, moves, terrainChanges, webCells, smokeCells);
        }

        private boolean[] walking(int[] seats, int eye) {
            boolean[] walk = free.clone();
            for (PrimordialHero p : living) {
                int cell = position(p);
                if (cell >= 0 && cell < walk.length && terrain[cell]) walk[cell] = true;
            }
            walk[seats[0]] = walk[seats[1]] = walk[eye] = false;
            return walk;
        }

        private boolean primordialsValid(int[] cells, int[] distance, boolean initial, int[] seats, int eye) {
            Set<Integer> seen = new HashSet<>();
            for (int cell : cells) {
                if (cell < 0 || cell >= terrain.length || !terrain[cell] || !seen.add(cell)
                        || distance[cell] == Integer.MAX_VALUE || (initial && !free[cell])) return false;
                for (PrimordialHero p : living) if (position(p) == cell && Char.hasProp(p, Char.Property.LARGE)) {
                    if (!openSpace[cell]) return false;
                    boolean[] largeWalk = walking(seats, eye);
                    for (int i = 0; i < largeWalk.length; i++) largeWalk[i] &= openSpace[i];
                    int[] largeDistance = new int[free.length], queue = new int[free.length];
                    PathFinder.buildDistanceMap(eye, largeWalk, level.width(), largeDistance, queue);
                    if (largeDistance[cell] == Integer.MAX_VALUE) return false;
                }
                if (!initial && !projectOpeningCleanup)
                    for (Mob m : mobs) if (m != owner && position(m) == cell && !living.contains(m)) return false;
            }
            return true;
        }

        private int[] allocate(int[] primordial, int eye, WarShadowTemplates.WavePlan wave) {
            int[] cells = new int[wave.slots().size()]; Arrays.fill(cells, -1);
            boolean[] available = free.clone(); available[eye] = false;
            for (int p : primordial) {
                if (p < 0 || p >= available.length) return null;
                available[p] = false;
            }
            List<Integer> candidates = pad(eye, false);
            for (int pass = 0; pass < 2; pass++) for (int i = 0; i < cells.length; i++) {
                boolean large = wave.slots().get(i).requiresOpenSpace();
                if (large != (pass == 0)) continue;
                for (int cell : candidates) if (available[cell] && (!large || openSpace[cell])) {
                    cells[i] = cell; available[cell] = false; break;
                }
                if (cells[i] < 0) return null;
            }
            return cells;
        }

        boolean complete(int[] seats, int[] primordial, int eye, int[] shadows, WarShadowTemplates.WavePlan recipe, boolean initial) {
            if (eye < 0 || eye != eyeCell(level, bounds, seats) || !free[eye]
                    || shadows.length != recipe.slots().size()) return false;
            Set<Integer> used = new HashSet<>(); used.add(seats[0]); used.add(seats[1]);
            if (!used.add(eye)) return false;
            boolean[] walk = walking(seats, eye);
            int[] distances = new int[free.length], queue = new int[free.length];
            PathFinder.buildDistanceMap(eye, walk, level.width(), distances, queue);
            if (!primordialsValid(primordial, distances, initial, seats, eye)) return false;
            for (int p : primordial) if (!used.add(p)) return false;
            for (int i = 0; i < shadows.length; i++) {
                int s = shadows[i];
                if (s < 0 || s >= free.length || !free[s] || level.distance(s, eye) != 1 || !used.add(s)
                        || (recipe.slots().get(i).requiresOpenSpace() && !openSpace[s])) return false;
            }
            return true;
        }
    }

    private static boolean contains(int[] cells, int cell) {
        if (cells != null) for (int c : cells) if (c == cell) return true;
        return false;
    }
}
