package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;

/** Shared map/decoration update for the debug terrain and trap tools. */
public final class TerrainEditService {
    private TerrainEditService() {}

    public static boolean replace(Level level, int cell, int terrain) {
        if (level == null || !level.insideMap(cell)
                || terrain < 0 || terrain >= Terrain.flags.length) return false;
        Level.set(cell, terrain, level);
        if (level.map[cell] != terrain) return false;
        level.plants.remove(cell);
        clearVisuals(level, cell);
        GameScene.updateMap(cell);
        return true;
    }

    public static void clearVisuals(Level level, int cell) {
        if (level == null || cell < 0 || cell >= level.length()) return;
        if (level.customTiles != null)
            for (CustomTilemap tile : level.customTiles) tile.onTerrainEdited(level, cell);
        if (level.customTerrain != null)
            for (CustomTilemap tile : level.customTerrain) tile.onTerrainEdited(level, cell);
        if (level.customWalls != null)
            for (CustomTilemap tile : level.customWalls) tile.onTerrainEdited(level, cell);
    }
}
