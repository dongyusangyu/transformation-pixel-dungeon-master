package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import java.util.Arrays;
import java.util.Objects;

/** Grid geometry only; targeting, damage and movement policy belong to the encounter. */
public final class WhaleGeometry {

    private static final int PUNCH_RANGE = 5;
    public static final int TRACKED_PUNCH_RANGE = 16;
    // On diagonals the two half-step bridges keep the three lanes connected on the square grid.
    private static final int MAX_PUNCH_CELLS = PUNCH_RANGE * 5;

    private WhaleGeometry() {}

    /** Cells are row-major IDs. Queries are only made for in-bounds cells. */
    public interface Board {
        int width();
        int height();
        boolean solid(int cell);
        boolean reef(int cell);
        /** Returns -1 for an empty cell. */
        int occupantId(int cell);
        /** Ground safety, including traps; this must not depend on occupancy. */
        boolean safeLanding(int cell);
    }

    public enum Direction {
        N(0, -1), NE(1, -1), E(1, 0), SE(1, 1),
        S(0, 1), SW(-1, 1), W(-1, 0), NW(-1, -1);

        public final int dx;
        public final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    public static final class PunchLine {
        private final int origin;
        private final Direction direction;
        private final int[] dangerCells;
        private final int firstStaticStop;
        private final boolean reefStop;
        private final int aim;
        private final int[] centerCells;
        private final int[] cellDepths;

        private PunchLine(int origin, Direction direction, int[] dangerCells,
                          int firstStaticStop, boolean reefStop) {
            this(origin, direction, dangerCells, firstStaticStop, reefStop, -1, null, null);
        }

        private PunchLine(int origin, Direction direction, int[] dangerCells,
                          int firstStaticStop, boolean reefStop, int aim, int[] centerCells, int[] cellDepths) {
            this.origin = origin;
            this.direction = Objects.requireNonNull(direction);
            this.dangerCells = dangerCells.clone();
            this.firstStaticStop = firstStaticStop;
            this.reefStop = reefStop;
            this.aim = aim;
            this.centerCells = centerCells;
            this.cellDepths = cellDepths;
        }

        public int origin() { return origin; }
        public Direction direction() { return direction; }
        public int[] dangerCells() { return dangerCells.clone(); }
        /** First blocked cell on the centerline, or -1 for range, map edge or a closed corner. */
        public int firstStaticStop() { return firstStaticStop; }
        public boolean reefStop() { return reefStop; }
    }

    public static final class PunchResult {
        private final int lastPassableCell;
        private final int actorId;
        private final boolean reefRecoil;
        private final int reachedSteps;

        private PunchResult(int lastPassableCell, int actorId, boolean reefRecoil, int reachedSteps) {
            this.lastPassableCell = lastPassableCell;
            this.actorId = actorId;
            this.reefRecoil = reefRecoil;
            this.reachedSteps = reachedSteps;
        }

        /** Last clear cell before a wall or actor; the origin if no step was clear. */
        public int lastPassableCell() { return lastPassableCell; }
        /** First live blocking actor, regardless of their alignment, or -1. */
        public int actorId() { return actorId; }
        public boolean reefRecoil() { return reefRecoil; }
    }

    /** Freezes the warning without considering actors, who can move before release. */
    public static PunchLine lockPunch(Board board, int origin, Direction direction) {
        Objects.requireNonNull(direction);
        if (!inside(board, origin)) return new PunchLine(origin, direction, new int[0], -1, false);
        int[] cells = new int[MAX_PUNCH_CELLS];
        int dx = direction.dx, dy = direction.dy;
        boolean diagonal = dx != 0 && dy != 0;
        int[] wings = {step(board, origin, dy, -dx), step(board, origin, -dy, dx)};
        int count = 0;
        int stop = -1;
        int last = origin;
        for (int depth = 0; depth < PUNCH_RANGE; depth++) {
            int next = step(board, last, dx, dy);
            if (next < 0 || !cornerOpen(board, last, dx, dy)) break;
            if (!open(board, next)) {
                stop = next;
                break;
            }
            cells[count++] = next;
            if (diagonal) {
                cells[count++] = step(board, last, dx, 0);
                cells[count++] = step(board, last, 0, dy);
            }
            for (int i = 0; i < wings.length; i++) {
                int side = i == 0 ? -1 : 1;
                int wing = step(board, next, -side * dy, side * dx);
                if (open(board, wings[i]) && open(board, wing) && cornerOpen(board, wings[i], dx, dy)) {
                    cells[count++] = wing;
                    wings[i] = wing;
                } else wings[i] = -1;
            }
            last = next;
        }
        return new PunchLine(origin, direction, Arrays.copyOf(cells, count),
                stop, stop >= 0 && board.reef(stop));
    }

    /** Freezes a three-lane ray through the aim cell, up to 16 grid steps from the origin. */
    public static PunchLine aimPunch(Board board, int origin, int aim) {
        if (!inside(board, origin) || !inside(board, aim) || aim == origin) {
            return new PunchLine(origin, Direction.E, new int[0], -1, false);
        }
        int dx = xDelta(board, origin, aim), dy = yDelta(board, origin, aim);
        int span = Math.max(Math.abs(dx), Math.abs(dy));
        int[] center = new int[TRACKED_PUNCH_RANGE];
        int[] cells = new int[TRACKED_PUNCH_RANGE * 3];
        int[] depths = new int[cells.length];
        int sideX = Math.abs(dy) > Math.abs(dx) ? 1 : 0, sideY = 1 - sideX;
        int[] wings = {step(board, origin, -sideX, -sideY), step(board, origin, sideX, sideY)};
        int count = 0, reached = 0, last = origin, stop = -1;
        for (int depth = 1; depth <= TRACKED_PUNCH_RANGE; depth++) {
            int next = step(board, origin, scaledStep(dx, depth, span), scaledStep(dy, depth, span));
            if (next < 0) break;
            int sx = xDelta(board, last, next), sy = yDelta(board, last, next);
            if (!cornerOpen(board, last, sx, sy)) break;
            if (!open(board, next)) {
                stop = next;
                break;
            }
            center[reached++] = next;
            cells[count] = next;
            depths[count++] = depth;
            for (int i = 0; i < wings.length; i++) {
                int side = i == 0 ? -1 : 1;
                int wing = step(board, next, side * sideX, side * sideY);
                if (open(board, wings[i]) && open(board, wing) && cornerOpen(board, wings[i], sx, sy)) {
                    cells[count] = wing;
                    depths[count++] = depth;
                    wings[i] = wing;
                } else {
                    wings[i] = -1;
                }
            }
            last = next;
        }
        return new PunchLine(origin, directionOf(dx, dy), Arrays.copyOf(cells, count), stop,
                stop >= 0 && board.reef(stop), aim, Arrays.copyOf(center, reached), Arrays.copyOf(depths, count));
    }

    private static int scaledStep(int offset, int depth, int span) {
        long magnitude = (2L * Math.abs(offset) * depth + span) / (2L * span);
        return Integer.signum(offset) * (int) magnitude;
    }

    private static Direction directionOf(int dx, int dy) {
        // Quantize only the animation direction, never the grid ray itself.
        double diagonalThreshold = Math.sqrt(2) - 1;
        int sx = Math.abs(dx) < Math.abs(dy) * diagonalThreshold ? 0 : Integer.signum(dx);
        int sy = Math.abs(dy) < Math.abs(dx) * diagonalThreshold ? 0 : Integer.signum(dy);
        for (Direction direction : Direction.values()) {
            if (direction.dx == sx && direction.dy == sy) return direction;
        }
        throw new IllegalArgumentException("Aim must differ from origin");
    }

    /** Rebuilds the saved warning without consulting changed terrain or occupancy. */
    public static PunchLine restorePunch(int origin, Direction direction, int[] dangerCells,
                                         int firstStaticStop, boolean reefStop) {
        if (dangerCells.length > MAX_PUNCH_CELLS) {
            throw new IllegalArgumentException("Punch warning exceeds its range");
        }
        return new PunchLine(origin, direction, dangerCells, firstStaticStop, reefStop);
    }

    public static PunchResult tracePunch(Board board, PunchLine line) {
        int last = line.origin;
        if (!inside(board, last)) return new PunchResult(-1, -1, false, 0);
        if (line.centerCells != null) {
            int depth = 0;
            for (int next : line.centerCells) {
                if (!open(board, next) || !cornerOpen(board, last, xDelta(board, last, next), yDelta(board, last, next))) {
                    return new PunchResult(last, -1, false, depth);
                }
                depth++;
                int actor = board.occupantId(next);
                if (actor != -1) return new PunchResult(last, actor, false, depth);
                last = next;
            }
            return new PunchResult(last, -1, stillAtPunchReef(board, line, last), depth);
        }
        int dx = line.direction.dx;
        int dy = line.direction.dy;
        int reached = 0;
        while (reached < PUNCH_RANGE) {
            int next = step(board, last, dx, dy);
            // The body follows only the original centerline. The wings are swept damage.
            if (next < 0 || !contains(line.dangerCells, next)) break;
            if (!open(board, next) || !cornerOpen(board, last, dx, dy))
                return new PunchResult(last, -1, false, reached);
            reached++;
            int actor = board.occupantId(next);
            if (actor != -1) return new PunchResult(last, actor, false, reached);
            last = next;
        }
        int stop = line.firstStaticStop;
        boolean recoil = line.reefStop && reached < PUNCH_RANGE
                && stop >= 0 && stop == step(board, last, dx, dy)
                && cornerOpen(board, last, dx, dy) && board.reef(stop);
        return new PunchResult(last, -1, recoil, reached);
    }

    /** Only the original warning, clipped by current terrain and the centerline's stop. */
    public static int[] reachedPunchCells(Board board, PunchLine line, PunchResult result) {
        int[] live = line.centerCells == null ? lockPunch(board, line.origin, line.direction).dangerCells
                : aimPunch(board, line.origin, line.aim).dangerCells;
        int[] cells = new int[line.dangerCells.length];
        if (line.centerCells != null) {
            int count = 0;
            for (int i = 0; i < line.dangerCells.length && line.cellDepths[i] <= result.reachedSteps; i++) {
                int cell = line.dangerCells[i];
                if (contains(live, cell)) cells[count++] = cell;
            }
            return Arrays.copyOf(cells, count);
        }
        int width = board.width(), count = 0;
        int dx = line.direction.dx, dy = line.direction.dy;
        int stride = dx * dx + dy * dy;
        for (int cell : line.dangerCells) {
            if (!contains(live, cell)) continue;
            int projection = (cell % width - line.origin % width) * dx
                    + (cell / width - line.origin / width) * dy;
            if (projection <= result.reachedSteps * stride) cells[count++] = cell;
        }
        return Arrays.copyOf(cells, count);
    }

    /** Rechecks the frozen reef and its final approach from the boss's current cell. */
    public static boolean stillAtPunchReef(Board board, PunchLine line, int last) {
        int reef = line.firstStaticStop;
        if (!line.reefStop || !inside(board, last) || !inside(board, reef) || !board.reef(reef)) return false;
        if (line.centerCells == null) {
            return reef == step(board, last, line.direction.dx, line.direction.dy)
                    && cornerOpen(board, last, line.direction.dx, line.direction.dy);
        }
        int endpoint = line.centerCells.length == 0 ? line.origin : line.centerCells[line.centerCells.length - 1];
        return last == endpoint && cornerOpen(board, last, xDelta(board, last, reef), yDelta(board, last, reef));
    }

    private static int xDelta(Board board, int from, int to) { return to % board.width() - from % board.width(); }

    private static int yDelta(Board board, int from, int to) { return to / board.width() - from / board.width(); }

    private static boolean contains(int[] cells, int cell) {
        for (int candidate : cells) if (candidate == cell) return true;
        return false;
    }

    /** Nearby open cells in the cardinal front row, ordered from left to right. */
    public static int[] tailCells(Board board, int origin, Direction direction) {
        if (!inside(board, origin) || (direction.dx != 0 && direction.dy != 0)) return new int[0];
        int[] cells = new int[3];
        int count = 0;
        for (int side = -1; side <= 1; side++) {
            int dx = direction.dx - side * direction.dy;
            int dy = direction.dy + side * direction.dx;
            int cell = step(board, origin, dx, dy);
            if (open(board, cell) && cornerOpen(board, origin, dx, dy)) cells[count++] = cell;
        }
        return Arrays.copyOf(cells, count);
    }

    /** One step away from the boss; callers determine whether the actor can be pushed. */
    public static int tailPushCell(Board board, int origin, int struckCell) {
        if (!inside(board, origin) || !inside(board, struckCell)) return -1;
        int dx = struckCell % board.width() - origin % board.width();
        int dy = struckCell / board.width() - origin / board.width();
        if (Math.max(Math.abs(dx), Math.abs(dy)) != 1) return -1;
        return pushCell(board, struckCell, dx, dy);
    }

    /** One step away from the punch origin, without taking a shortcut through a corner. */
    static int punchPushCell(Board board, int origin, int struckCell) {
        if (!inside(board, origin) || !inside(board, struckCell) || origin == struckCell) return -1;
        return pushCell(board, struckCell, Integer.signum(xDelta(board, origin, struckCell)),
                Integer.signum(yDelta(board, origin, struckCell)));
    }

    private static int pushCell(Board board, int struckCell, int dx, int dy) {
        int pushCell = step(board, struckCell, dx, dy);
        return emptySafeGround(board, pushCell) && cornerOpen(board, struckCell, dx, dy)
                ? pushCell : -1;
    }

    /** Checks current landing conditions; visibility and shallow water are arena policy. */
    public static boolean canLeap(Board board, int origin, int landing) {
        if (!inside(board, origin) || !inside(board, landing)) return false;
        int dx = landing % board.width() - origin % board.width();
        int dy = landing / board.width() - origin / board.width();
        int distance = Math.max(Math.abs(dx), Math.abs(dy));
        return distance >= 2 && distance <= 6 && emptySafeGround(board, landing);
    }

    private static int step(Board board, int cell, int dx, int dy) {
        int x = cell % board.width() + dx;
        int y = cell / board.width() + dy;
        if (x < 0 || y < 0 || x >= board.width() || y >= board.height()) return -1;
        long next = (long) y * board.width() + x;
        return next <= Integer.MAX_VALUE ? (int) next : -1;
    }

    private static boolean inside(Board board, int cell) {
        return cell >= 0 && board.width() > 0 && cell / board.width() < board.height();
    }

    private static boolean open(Board board, int cell) {
        return cell >= 0 && !board.solid(cell) && !board.reef(cell);
    }

    private static boolean cornerOpen(Board board, int cell, int dx, int dy) {
        return dx == 0 || dy == 0
                || (open(board, step(board, cell, dx, 0)) && open(board, step(board, cell, 0, dy)));
    }

    private static boolean emptySafeGround(Board board, int cell) {
        return open(board, cell) && board.occupantId(cell) == -1 && board.safeLanding(cell);
    }
}
