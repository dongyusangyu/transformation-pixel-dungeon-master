package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;

/**
 * Selects the drawing rules from the atlas actually used by a level.
 *
 * <p>The project has several custom tile families which intentionally keep
 * the pre-SPD-4.0 grass and terrain coordinates.  Comparing the texture path
 * keeps those families isolated from the normal dungeon migration and avoids
 * using a temporary Dungeon.depth value as a visual selector.</p>
 */
public final class EnvironmentVisualProfile {

    private EnvironmentVisualProfile() {
    }

    public static boolean usesSpdRaisedTerrain(String texture) {
        return usesSpdBaseTerrain(texture);
    }

    public static boolean usesSpdTerrainPalette(String texture) {
        return usesSpdBaseTerrain(texture);
    }

    public static String terrainFeaturesTexture(String terrainTexture) {
        return terrainTexture == null || usesSpdTerrainPalette(terrainTexture)
                ? Assets.Environment.TERRAIN_FEATURES
                : Assets.Environment.TERRAIN_FEATURES_LEGACY;
    }

    public static boolean usesSpdCityCarpet(String texture) {
        return Assets.Environment.TILES_CITY.equals(texture);
    }

    /**
     * Wall occlusion is an independent overlay atlas.  It is selected from
     * terrain values, rather than from the floor texture, so custom themes
     * and boss arenas can use the same SPD 4.0 corner/edge shadows.
     *
     * <p>The boss argument is retained for source compatibility with the
     * earlier profile API.  It must not disable the overlay: a boss map can
     * still use the normal wall and door terrain values.</p>
     */
    public static boolean usesSpdWallOcclusion(String texture, boolean bossLevel) {
        return texture != null;
    }

    /** SPD's six equally likely crystal appearances, ordered by atlas index. */
    static int crystalVariant(int variance) {
        if (variance < 17) return 5;
        if (variance < 34) return 4;
        if (variance < 50) return 3;
        if (variance < 67) return 2;
        if (variance < 84) return 1;
        return 0;
    }

    /** SPD's three equally likely mine rock or crystal colour groups. */
    static int mineVariant(int variance) {
        if (variance < 34) return 2;
        if (variance < 67) return 1;
        return 0;
    }

    public static boolean usesSpdBaseTerrain(String texture) {
        return Assets.Environment.TILES_SEWERS.equals(texture)
                || Assets.Environment.TILES_PRISON.equals(texture)
                || Assets.Environment.TILES_CAVES.equals(texture)
                || Assets.Environment.TILES_CITY.equals(texture)
                || Assets.Environment.TILES_HALLS.equals(texture)
                || Assets.Environment.TILES_CAVES_CRYSTAL.equals(texture)
                || Assets.Environment.TILES_CAVES_GNOLL.equals(texture);
    }
}
