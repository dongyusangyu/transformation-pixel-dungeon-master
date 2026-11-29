package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Structural safety check. Diagonals require both orthogonal side cells open. */
public final class WhaleArenaValidator {
    public enum MovementProfile { NORMAL, LARGE }
    public enum Rejection {
        NONE, SHAPE_INVALID, CONTENT_INVALID, EXIT_INVALID, SPAWN_INVALID,
        DISCONNECTED, TRAP_BRIDGE, SINGLE_ROUTE, DISTANCE_INVALID,
        WATER_UNSAFE, REEF_UNSAFE, LARGE_BLOCKED
    }
    public static final class Report {
        private final Rejection rejection;
        private final int reachable, safeReachable, distance, independentRoutes;
        private Report(Rejection rejection, int reachable, int safeReachable, int distance, int routes) {
            this.rejection = rejection; this.reachable = reachable;
            this.safeReachable = safeReachable; this.distance = distance; this.independentRoutes = routes;
        }
        public static Report rejected(Rejection reason) { return new Report(reason, 0, 0, -1, 0); }
        public boolean valid() { return rejection == Rejection.NONE; }
        public Rejection rejection() { return rejection; }
        public int reachableCells() { return reachable; }
        public int safeReachableCells() { return safeReachable; }
        public int spawnDistance() { return distance; }
        public int independentRoutes() { return independentRoutes; }
    }
    private WhaleArenaValidator() {}
    public static Report validate(WhaleArenaLayout a, MovementProfile profile) {
        if (a == null || profile == null) return Report.rejected(Rejection.SHAPE_INVALID);
        int floor = 0;
        for (int i = 0; i < WhaleArenaLayout.SIZE; i++) {
            int x = WhaleArenaLayout.x(i), y = WhaleArenaLayout.y(i);
            boolean inside = (x-16)*(x-16)+(y-16)*(y-16) <= 225;
            if (inside && a.terrainAt(i) == WhaleArenaLayout.WALL ||
                    !inside && a.terrainAt(i) != WhaleArenaLayout.WALL)
                return Report.rejected(Rejection.SHAPE_INVALID);
            if (a.passable(i)) floor++;
        }
        int reefCount = a.reefCells().length;
        int[][] reefs = a.reefGroups();
        if (reefs.length < 4 || reefs.length > 6 || reefCount < 8 || reefCount > 18 ||
                a.trapCells().length != 2)
            return Report.rejected(Rejection.CONTENT_INVALID);
        if (a.waterCells().length != 8) return Report.rejected(Rejection.WATER_UNSAFE);
        Set<Integer> uniqueReefs = new HashSet<>();
        for (int[] group : reefs) {
            if (group.length < 2 || group.length > 3) return Report.rejected(Rejection.CONTENT_INVALID);
            for (int c : group) {
                if (c < 0 || c >= WhaleArenaLayout.SIZE || a.terrainAt(c) != WhaleArenaLayout.REEF || !uniqueReefs.add(c))
                    return Report.rejected(Rejection.CONTENT_INVALID);
            }
        }
        if (uniqueReefs.size() != reefCount) return Report.rejected(Rejection.CONTENT_INVALID);
        int[][] patches = a.waterPatches();
        if (patches.length != 2) return Report.rejected(Rejection.WATER_UNSAFE);
        Set<Integer> uniqueWater = new HashSet<>();
        for (int[] patch : patches) {
            if (patch.length != 4) return Report.rejected(Rejection.WATER_UNSAFE);
            int minX = 33, minY = 33, maxX = 0, maxY = 0;
            for (int c : patch) {
                if (c < 0 || c >= WhaleArenaLayout.SIZE || a.terrainAt(c) != WhaleArenaLayout.WATER || !uniqueWater.add(c))
                    return Report.rejected(Rejection.WATER_UNSAFE);
                minX = Math.min(minX, WhaleArenaLayout.x(c)); maxX = Math.max(maxX, WhaleArenaLayout.x(c));
                minY = Math.min(minY, WhaleArenaLayout.y(c)); maxY = Math.max(maxY, WhaleArenaLayout.y(c));
            }
            if (maxX-minX != 1 || maxY-minY != 1) return Report.rejected(Rejection.WATER_UNSAFE);
        }
        if (uniqueWater.size() != 8) return Report.rejected(Rejection.WATER_UNSAFE);
        for (int c : patches[0]) for (int d : patches[1])
            if (Math.abs(WhaleArenaLayout.x(c)-WhaleArenaLayout.x(d)) <= 1 &&
                    Math.abs(WhaleArenaLayout.y(c)-WhaleArenaLayout.y(d)) <= 1)
                return Report.rejected(Rejection.WATER_UNSAFE);
        if (!a.passable(a.exitCell()) || a.terrainAt(a.exitCell()) != WhaleArenaLayout.FLOOR ||
                Math.abs(WhaleArenaLayout.x(a.exitCell())-WhaleArenaLayout.x(a.heroCell())) > 1 ||
                Math.abs(WhaleArenaLayout.y(a.exitCell())-WhaleArenaLayout.y(a.heroCell())) > 1)
            return Report.rejected(Rejection.EXIT_INVALID);
        if (a.heroCell() == a.bossCell() || !zone(a, a.heroCell()) || !zone(a, a.bossCell()))
            return Report.rejected(Rejection.SPAWN_INVALID);
        boolean[] normal = walkable(a, MovementProfile.NORMAL, false);
        boolean[] safe = walkable(a, MovementProfile.NORMAL, true);
        int reachable = countReachable(normal, a.heroCell());
        if (reachable != floor) return Report.rejected(Rejection.DISCONNECTED);
        int safeCount = floor - 2;
        int safeReachable = countReachable(safe, a.heroCell());
        if (safeReachable != safeCount) return Report.rejected(Rejection.TRAP_BRIDGE);
        int distance = distance(safe, a.heroCell(), a.bossCell());
        if (distance < 10 || distance > 18) return Report.rejected(Rejection.DISTANCE_INVALID);
        if (!twoRoutes(safe, a.heroCell(), a.bossCell())) return Report.rejected(Rejection.SINGLE_ROUTE);
        for (int[] patch : patches) {
            int directions = 0;
            for (int d = 0; d < 4; d++) {
                boolean accessible = false;
                for (int c : patch) {
                    int n = adjacent(c, d);
                    if (n >= 0 && safe[n] && a.terrainAt(n) != WhaleArenaLayout.WATER) accessible = true;
                }
                if (accessible) directions++;
            }
            if (directions < 2) return Report.rejected(Rejection.WATER_UNSAFE);
        }
        for (int[] group : reefs) {
            int sides = 0;
            for (int c : group) for (int d = 0; d < 4; d++) {
                int n = adjacent(c, d);
                if (n >= 0 && safe[n]) sides++;
            }
            if (sides < 2) return Report.rejected(Rejection.REEF_UNSAFE);
        }
        if (profile == MovementProfile.LARGE) {
            boolean[] large = walkable(a, MovementProfile.LARGE, true);
            for (int waterCell : a.waterCells()) if (!large[waterCell])
                return Report.rejected(Rejection.WATER_UNSAFE);
            if (!large[a.bossCell()] || distance(large, a.bossCell(), a.heroCell()) < 0 ||
                    !twoRoutes(large, a.heroCell(), a.bossCell()))
                return Report.rejected(Rejection.LARGE_BLOCKED);
        }
        return new Report(Rejection.NONE, reachable, safeReachable, distance, 2);
    }
    private static boolean zone(WhaleArenaLayout a, int center) {
        if (center < 0 || center >= WhaleArenaLayout.SIZE) return false;
        int x = WhaleArenaLayout.x(center), y = WhaleArenaLayout.y(center);
        if (x < 1 || x > 31 || y < 1 || y > 31) return false;
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++)
            if (a.terrainAt(WhaleArenaLayout.cell(x+dx,y+dy)) != WhaleArenaLayout.FLOOR) return false;
        return true;
    }
    private static boolean[] walkable(WhaleArenaLayout a, MovementProfile profile, boolean avoidTraps) {
        boolean[] p = new boolean[WhaleArenaLayout.SIZE];
        for (int i = 0; i < p.length; i++) p[i] = a.passable(i) && (!avoidTraps || a.terrainAt(i) != WhaleArenaLayout.FOAM);
        if (profile == MovementProfile.LARGE) {
            for (int i = 0; i < p.length; i++) {
                if (!p[i]) continue;
                int x = WhaleArenaLayout.x(i), y = WhaleArenaLayout.y(i);
                boolean open = false;
                for (int dx : new int[]{-1,1}) for (int dy : new int[]{-1,1})
                    if (x+dx >= 0 && x+dx < 33 && y+dy >= 0 && y+dy < 33 &&
                            a.passable(WhaleArenaLayout.cell(x+dx,y)) &&
                            a.passable(WhaleArenaLayout.cell(x,y+dy)) &&
                            a.passable(WhaleArenaLayout.cell(x+dx,y+dy))) open = true;
                p[i] = open;
            }
        }
        return p;
    }
    private static int adjacent(int c, int d) {
        int x = WhaleArenaLayout.x(c), y = WhaleArenaLayout.y(c);
        if (d == 0) y--; else if (d == 1) x++; else if (d == 2) y++; else x--;
        return x < 0 || x >= 33 || y < 0 || y >= 33 ? -1 : WhaleArenaLayout.cell(x,y);
    }
    private static int[] neighbors(boolean[] p, int c) {
        int x = WhaleArenaLayout.x(c), y = WhaleArenaLayout.y(c), n = 0;
        int[] out = new int[8];
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0 || x+dx < 0 || x+dx >= 33 || y+dy < 0 || y+dy >= 33) continue;
            int target = WhaleArenaLayout.cell(x+dx,y+dy);
            if (!p[target] || dx != 0 && dy != 0 &&
                    (!p[WhaleArenaLayout.cell(x+dx,y)] || !p[WhaleArenaLayout.cell(x,y+dy)])) continue;
            out[n++] = target;
        }
        return Arrays.copyOf(out,n);
    }
    private static int distance(boolean[] p, int start, int end) {
        if (!p[start] || !p[end]) return -1;
        int[] d = new int[p.length]; Arrays.fill(d,-1);
        int[] queue = new int[p.length]; int head = 0, tail = 0;
        queue[tail++] = start; d[start] = 0;
        while (head < tail) {
            int c = queue[head++]; if (c == end) return d[c];
            for (int n : neighbors(p,c)) if (d[n] < 0) { d[n] = d[c]+1; queue[tail++] = n; }
        }
        return -1;
    }
    private static int countReachable(boolean[] p, int start) {
        if (!p[start]) return 0;
        boolean[] seen = new boolean[p.length]; int[] queue = new int[p.length];
        int head = 0, tail = 0; queue[tail++] = start; seen[start] = true;
        while (head < tail) for (int n : neighbors(p,queue[head++]))
            if (!seen[n]) { seen[n] = true; queue[tail++] = n; }
        return tail;
    }
    /** Two augmenting paths in a vertex-split unit-capacity residual graph. */
    private static boolean twoRoutes(boolean[] p, int start, int end) {
        if (!p[start] || !p[end]) return false;
        int[][] graph = new int[p.length * 2][];
        for (int c = 0; c < p.length; c++) if (p[c]) {
            int[] ns = neighbors(p,c);
            graph[c*2] = new int[]{c*2+1};
            graph[c*2+1] = new int[ns.length];
            for (int i = 0; i < ns.length; i++) graph[c*2+1][i] = ns[i]*2;
        }
        Set<Long> used = new HashSet<>();
        int source = start*2+1, sink = end*2;
        for (int flow = 0; flow < 2; flow++) {
            int[] prev = new int[graph.length]; Arrays.fill(prev,-1);
            ArrayDeque<Integer> queue = new ArrayDeque<>(); queue.add(source); prev[source] = source;
            while (!queue.isEmpty() && prev[sink] < 0) {
                int u = queue.remove();
                if (graph[u] != null) for (int v : graph[u])
                    if (prev[v] < 0 && !used.contains(edge(u,v))) { prev[v] = u; queue.add(v); }
                // Traverse reverse arcs of the first flow, including vertex-capacity arcs.
                for (long arc : used) {
                    int v = (int)(arc >>> 32), destination = (int)arc;
                    if (destination == u && prev[v] < 0) { prev[v] = u; queue.add(v); }
                }
            }
            if (prev[sink] < 0) return false;
            for (int v = sink; v != source; v = prev[v]) {
                int u = prev[v]; long reverse = edge(v,u);
                if (!used.remove(reverse)) used.add(edge(u,v));
            }
        }
        return true;
    }
    private static long edge(int u, int v) { return ((long)u << 32) | (v & 0xffffffffL); }
}
