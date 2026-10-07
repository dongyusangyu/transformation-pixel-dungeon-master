package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;

/** Draws the SPD 4.0 wall-corner overlay from the current level's terrain map. */
public class WallOcclusionTilemap extends DungeonTilemap {

    private static final int CLEARED = 0;
    private static final int DOOR_VERT = 6;
    private static final int DOOR_HORIZ = 7;
    private static final int WALL_ABOVE = 40;
    private static final int WALL_LEFT_BELOW = 1;
    private static final int WALL_LEFT = 2;
    private static final int WALL_LEFT_ABOVE = 3;
    private static final int WALL_LEFT_BOTH = 4;
    private static final int WALL_RIGHT_BELOW = 8;
    private static final int WALL_RIGHT = 16;
    private static final int WALL_RIGHT_ABOVE = 24;
    private static final int WALL_RIGHT_BOTH = 32;

    private final boolean enabled;

    public WallOcclusionTilemap() {
        super(Assets.Environment.OCCLUSION_SHADOWS);
        enabled = Dungeon.level != null
                && EnvironmentVisualProfile.usesSpdWallOcclusion(
                        Dungeon.level.tilesTex(), Dungeon.bossLevel());
        map(Dungeon.level.map, Dungeon.level.width());
    }

    @Override
    protected int getTileVisual(int pos, int tile, boolean flat) {
        if (!enabled) return CLEARED;
        return visualAt(map, Dungeon.level.discoverable, Dungeon.level.pit,
                mapWidth, pos, flat);
    }

    /** Pure tile selection, shared by the renderer and boundary regression tests. */
    static int visualAt(int[] terrain, boolean[] discoverable, boolean[] pit,
                        int width, int pos, boolean flat) {
        if (terrain == null || discoverable == null || pit == null || width <= 0
                || terrain.length != discoverable.length || terrain.length != pit.length
                || pos < 0 || pos >= terrain.length) {
            return CLEARED;
        }
        int height = terrain.length / width;
        if (height <= 0 || terrain.length % width != 0) return CLEARED;
        int x = pos % width;
        int y = pos / width;
        if (flat || x == 0 || x == width - 1 || y == 0 || y == height - 1
                || !discoverable[pos]) {
            return CLEARED;
        }

        int tile = terrain[pos];
        if (DungeonTileSheet.doorTile(tile)) {
            return wallAt(terrain, width, pos, -1, 0)
                    && wallAt(terrain, width, pos, 1, 0) ? DOOR_HORIZ : DOOR_VERT;
        }
        if (DungeonTileSheet.wallStitcheable(tile) || pit[pos]) {
            return CLEARED;
        }

        int visual = CLEARED;
        if (wallAt(terrain, width, pos, 0, -1) && tile != Terrain.ALCHEMY) {
            visual += WALL_ABOVE;
            visual += leftModifier(terrain, width, pos, true);
            visual += rightModifier(terrain, width, pos, true);
        } else {
            visual += leftModifier(terrain, width, pos, false);
            visual += rightModifier(terrain, width, pos, false);
        }
        return visual;
    }

    private static int leftModifier(int[] terrain, int width, int pos, boolean aboveWall) {
        if (wallAt(terrain, width, pos, -1, 0)) return WALL_LEFT;
        if (wallAt(terrain, width, pos, -1, 1)) {
            return !aboveWall && wallAt(terrain, width, pos, -1, -1)
                    ? WALL_LEFT_BOTH : WALL_LEFT_BELOW;
        }
        return !aboveWall && wallAt(terrain, width, pos, -1, -1)
                ? WALL_LEFT_ABOVE : CLEARED;
    }

    private static int rightModifier(int[] terrain, int width, int pos, boolean aboveWall) {
        if (wallAt(terrain, width, pos, 1, 0)) return WALL_RIGHT;
        if (wallAt(terrain, width, pos, 1, 1)) {
            return !aboveWall && wallAt(terrain, width, pos, 1, -1)
                    ? WALL_RIGHT_BOTH : WALL_RIGHT_BELOW;
        }
        return !aboveWall && wallAt(terrain, width, pos, 1, -1)
                ? WALL_RIGHT_ABOVE : CLEARED;
    }

    private static boolean wallAt(int[] terrain, int width, int pos, int dx, int dy) {
        int x = pos % width + dx;
        int y = pos / width + dy;
        if (x < 0 || x >= width || y < 0 || y >= terrain.length / width) return false;
        return DungeonTileSheet.wallStitcheable(terrain[x + y * width]);
    }
}
