package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.DeathKnightBombardment.Band;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/** A visual-only sword wave drawn along the committed bombardment route. */
public class DeathKnightSlash extends Image {

    private static final int FRAME_COUNT = 4;
    private static final int FRAMES_PER_SECOND = 12;
    private static final float TRAVEL_DURATION = 0.28f;
    private static final float FRAME_DURATION = (float) FRAME_COUNT / FRAMES_PER_SECOND;
    private static final float DURATION = Math.max(TRAVEL_DURATION, FRAME_DURATION);

    public enum WaveShape {
        LINE, CONE, CROSS, RING, EXECUTION
    }

    private final Level level;
    private final Entry[] entries;
    private final RectF[] frames = new RectF[FRAME_COUNT];
    private final int originX;
    private final int originY;
    private final float duration;
    private float elapsed;

    static final class Entry {
        final int cell;
        final float delay;
        final float angle;

        Entry(int cell, float delay) {
            this(cell, delay, 0f);
        }

        Entry(int cell, float delay, float angle) {
            this.cell = cell;
            this.delay = delay;
            this.angle = angle;
        }
    }

    private DeathKnightSlash(Level level, int from, Entry[] entries) {
        this.level = level;
        this.entries = entries;
        originX = from % level.width();
        originY = from / level.width();
        float lastDelay = 0f;
        for (Entry entry : entries) lastDelay = Math.max(lastDelay, entry.delay);
        duration = DURATION + lastDelay;

        texture(Assets.Effects.DEATH_KNIGHT_SLASH);
        TextureFilm film = new TextureFilm(texture, 16, 16);
        for (int i = 0; i < FRAME_COUNT; i++) frames[i] = film.get(i);
        frame(frames[0]);
        originToCenter();
        if (entries.length > 0) position(entries[0]);
    }

    public static void show(int from, int[] affectedCells, Band[] bands) {
        show(from, -1, WaveShape.LINE, affectedCells, bands);
    }

    public static void show(int from, int targetCell, WaveShape shape,
                            int[] affectedCells, Band[] bands) {
        Level level = Dungeon.level;
        if (level == null || !SPDSettings.charAnimations()) return;
        Entry[] entries = directionalPlan(level.width(), level.length(), from, targetCell,
                shape == null ? WaveShape.LINE : shape, affectedCells, bands);
        if (entries.length > 0) GameScene.effect(new DeathKnightSlash(level, from, entries));
    }

    static Entry[] directionalPlan(int width, int length, int from, int targetCell,
                                   WaveShape shape, int[] affectedCells, Band[] bands) {
        if (width <= 0 || length <= 0 || from < 0 || from >= length
                || affectedCells == null) return new Entry[0];

        ArrayList<Integer> cells = validCells(length, from, affectedCells);
        if (cells.isEmpty()) return new Entry[0];

        int aimedCell = validTarget(length, targetCell) && targetCell != from
                ? targetCell : farthestCell(width, from, cells);
        switch (shape) {
            case CROSS:
                return crossPlan(width, from, cells);
            case CONE:
                return conePlan(width, from, aimedCell, cells);
            case RING:
                return ringPlan(width, from, cells);
            case EXECUTION:
                return executionPlan(width, from, aimedCell, cells, affectedCells, bands);
            case LINE:
            default:
                return singleRoutePlan(width, from, aimedCell, cells);
        }
    }

    private static ArrayList<Integer> validCells(int length, int from, int[] affectedCells) {
        boolean[] seen = new boolean[length];
        ArrayList<Integer> cells = new ArrayList<>();
        for (int cell : affectedCells) {
            if (cell < 0 || cell >= length || cell == from || seen[cell]) continue;
            seen[cell] = true;
            cells.add(cell);
        }
        return cells;
    }

    private static boolean validTarget(int length, int targetCell) {
        return targetCell >= 0 && targetCell < length;
    }

    private static int farthestCell(int width, int from, ArrayList<Integer> cells) {
        int fromX = from % width;
        int fromY = from / width;
        int result = cells.get(0);
        int distance = -1;
        for (int cell : cells) {
            int current = Math.max(Math.abs(cell % width - fromX),
                    Math.abs(cell / width - fromY));
            if (current > distance) {
                distance = current;
                result = cell;
            }
        }
        return result;
    }

    private static Entry[] singleRoutePlan(int width, int from, int aimedCell,
                                           ArrayList<Integer> cells) {
        int endpoint = farthestAtAngle(width, from, cells,
                directionAngle(width, from, aimedCell), 22.5f);
        if (endpoint < 0) endpoint = farthestCell(width, from, cells);
        return new Entry[]{wave(endpoint, width, from, 0f)};
    }

    private static Entry[] crossPlan(int width, int from, ArrayList<Integer> cells) {
        int fromX = from % width;
        int fromY = from / width;
        int[] endpoints = {from, from, from, from};
        for (int cell : cells) {
            if (cell / width == fromY) {
                if (cell % width > endpoints[0] % width) endpoints[0] = cell;
                if (cell % width < endpoints[1] % width) endpoints[1] = cell;
            }
            if (cell % width == fromX) {
                if (cell / width > endpoints[2] / width) endpoints[2] = cell;
                if (cell / width < endpoints[3] / width) endpoints[3] = cell;
            }
        }
        ArrayList<Entry> result = new ArrayList<>();
        for (int endpoint : endpoints) {
            if (endpoint == from) continue;
            result.add(wave(endpoint, width, from, 0f));
        }
        return result.toArray(new Entry[0]);
    }

    private static Entry[] conePlan(int width, int from, int aimedCell,
                                    ArrayList<Integer> cells) {
        float direction = directionAngle(width, from, aimedCell);
        float left = 0f;
        float right = 0f;
        for (int cell : cells) {
            float offset = normalizeAngle(directionAngle(width, from, cell) - direction);
            if (Math.abs(offset) <= 90f) {
                left = Math.min(left, offset);
                right = Math.max(right, offset);
            }
        }
        ArrayList<Entry> result = new ArrayList<>();
        for (float offset : new float[]{left, 0f, right}) {
            int endpoint = farthestAtAngle(width, from, cells, direction + offset, 22.5f);
            addWave(result, endpoint, width, from, 0f);
        }
        return result.toArray(new Entry[0]);
    }

    private static Entry[] ringPlan(int width, int from, ArrayList<Integer> cells) {
        ArrayList<Entry> result = new ArrayList<>();
        for (int angle = 0; angle < 360; angle += 45) {
            int endpoint = farthestAtAngle(width, from, cells, angle, 22.5f);
            addWave(result, endpoint, width, from, 0f);
        }
        return result.toArray(new Entry[0]);
    }

    private static Entry[] executionPlan(int width, int from, int aimedCell,
                                         ArrayList<Integer> cells, int[] affectedCells,
                                         Band[] bands) {
        float direction = directionAngle(width, from, aimedCell);
        ArrayList<Entry> result = new ArrayList<>();
        Band[] orderedBands = {Band.CORE, Band.INNER, Band.OUTER};
        for (int bandIndex = 0; bandIndex < orderedBands.length; bandIndex++) {
            Band wanted = orderedBands[bandIndex];
            ArrayList<Integer> bandCells = new ArrayList<>();
            if (bands != null) {
                for (int i = 0; i < Math.min(affectedCells.length, bands.length); i++) {
                    if (bands[i] == wanted && cells.contains(affectedCells[i])) {
                        bandCells.add(affectedCells[i]);
                    }
                }
            }
            if (bandCells.isEmpty()) continue;
            int endpoint = farthestAtAngle(width, from, bandCells, direction, 90f);
            addWave(result, endpoint, width, from, bandIndex * 0.04f);
            endpoint = farthestAtAngle(width, from, bandCells, direction + 180f, 90f);
            addWave(result, endpoint, width, from, bandIndex * 0.04f);
        }
        if (result.isEmpty()) return singleRoutePlan(width, from, aimedCell, cells);
        return result.toArray(new Entry[0]);
    }

    private static void addWave(ArrayList<Entry> entries, int cell, int width,
                                 int from, float delay) {
        if (cell < 0) return;
        for (Entry entry : entries) if (entry.cell == cell) return;
        entries.add(wave(cell, width, from, delay));
    }

    private static int farthestAtAngle(int width, int from, ArrayList<Integer> cells,
                                       float targetAngle, float tolerance) {
        int endpoint = -1;
        float bestDistance = -1f;
        float bestDifference = Float.MAX_VALUE;
        int rayEndpoint = -1;
        float longestForward = -1f;
        float rayDifference = Float.MAX_VALUE;
        float ux = (float) Math.cos(Math.toRadians(targetAngle));
        float uy = (float) Math.sin(Math.toRadians(targetAngle));
        for (int cell : cells) {
            float angle = directionAngle(width, from, cell);
            float difference = Math.abs(normalizeAngle(angle - targetAngle));
            if (difference > tolerance) continue;
            float dx = cell % width - from % width;
            float dy = cell / width - from / width;
            float distance = dx * dx + dy * dy;
            if (difference < bestDifference - 0.001f
                    || (Math.abs(difference - bestDifference) <= 0.001f && distance > bestDistance)) {
                bestDifference = difference;
                bestDistance = distance;
                endpoint = cell;
            }
            // Prefer the far end of the locked ray over a nearer, perfectly aligned cell.
            float forward = dx * ux + dy * uy;
            float perpendicular = Math.abs(dx * uy - dy * ux);
            if (forward > 0f && perpendicular <= 0.501f
                    && (forward > longestForward + 0.001f
                    || (Math.abs(forward - longestForward) <= 0.001f
                    && difference < rayDifference))) {
                longestForward = forward;
                rayDifference = difference;
                rayEndpoint = cell;
            }
        }
        return rayEndpoint >= 0 ? rayEndpoint : endpoint;
    }

    private static float directionAngle(int width, int from, int to) {
        float dx = to % width - from % width;
        float dy = to / width - from / width;
        return (float) (Math.atan2(dy, dx) * 180d / Math.PI);
    }

    private static float normalizeAngle(float angle) {
        while (angle > 180f) angle -= 360f;
        while (angle < -180f) angle += 360f;
        return angle;
    }

    private static Entry wave(int cell, int width, int from, float delay) {
        return new Entry(cell, delay, directionAngle(width, from, cell));
    }

    static int frameIndex(float elapsed, float delay) {
        float localTime = elapsed - delay;
        if (localTime < 0 || localTime >= (float) FRAME_COUNT / FRAMES_PER_SECOND) return -1;
        return (int) (localTime * FRAMES_PER_SECOND);
    }

    @Override
    public void update() {
        super.update();
        elapsed += Game.elapsed;
        if (Dungeon.level != level || elapsed >= duration) killAndErase();
    }

    @Override
    public boolean isVisible() {
        Camera camera = camera();
        if (!visible || !exists || camera == null || Dungeon.level != level || level.heroFOV == null) return false;
        // Cull each wave at its current position, rather than at its distant endpoint.
        for (Entry entry : entries) {
            if (!visibleAtCurrentPosition(entry)) continue;
            float centerX = x + width / 2f;
            float centerY = y + height / 2f;
            float radius = (float) Math.sqrt(width * width + height * height) / 2f;
            if (centerX - radius <= camera.scroll.x + camera.width
                    && centerX + radius >= camera.scroll.x
                    && centerY - radius <= camera.scroll.y + camera.height
                    && centerY + radius >= camera.scroll.y) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void draw() {
        if (Dungeon.level != level || level.heroFOV == null) return;
        for (Entry entry : entries) {
            if (!visibleAtCurrentPosition(entry)) continue;
            flipHorizontal = false;
            flipVertical = false;
            frame(frames[frameIndex(elapsed, entry.delay)]);
            super.draw();
        }
    }

    private boolean visibleAtCurrentPosition(Entry entry) {
        if (frameIndex(elapsed, entry.delay) < 0) return false;
        position(entry);
        int cellX = (int) ((x + width / 2f) / DungeonTilemap.SIZE);
        int cellY = (int) ((y + height / 2f) / DungeonTilemap.SIZE);
        int cell = cellX + cellY * level.width();
        return cell >= 0 && cell < level.heroFOV.length && level.heroFOV[cell];
    }

    private void position(Entry entry) {
        float progress = Math.min(1f, Math.max(0f,
                (elapsed - entry.delay) / TRAVEL_DURATION));
        float currentX = originX + (entry.cell % level.width() - originX) * progress;
        float currentY = originY + (entry.cell / level.width() - originY) * progress;
        angle = entry.angle;
        x = (currentX + 0.5f) * DungeonTilemap.SIZE - width / 2f;
        y = (currentY + 0.5f) * DungeonTilemap.SIZE - height / 2f;
    }
}
