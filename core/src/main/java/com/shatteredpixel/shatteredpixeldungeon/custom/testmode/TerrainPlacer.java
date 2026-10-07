package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SuperNovaTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TestItem;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.TrapPlacer;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoCell;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Image;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class TerrainPlacer extends TestItem {
    {
        image = ItemSpriteSheet.PICKAXE;
        defaultAction = AC_PLACE;
    }

    public int chosen;
    public RenderedTextBlock name;
    private Class<? extends WellWater> chosenWellWater;
    private boolean chosenSacrificialFire;
    private static final String AC_PLACE = "place";
    private static final String AC_SET = "set";
    private static final int OPTION_COLS = 4;
    private static final int OPTION_STEP = 29;
    private static final int WINDOW_WIDTH = 120;
    private static final int GRID_TOP = 21;
    private static final int NAME_TOP = 126;
    private int palettePage;

    private static final int[][] TERRAIN_PAGES = {
            {Terrain.CHASM, Terrain.EMPTY, Terrain.GRASS, Terrain.EMPTY_WELL,
                    Terrain.EMBERS, Terrain.EMPTY_SP, Terrain.EMPTY_DECO, Terrain.WATER,
                    Terrain.HIGH_GRASS, Terrain.FURROWED_GRASS},
            {Terrain.WALL, Terrain.WALL_DECO, Terrain.DOOR, Terrain.OPEN_DOOR,
                    Terrain.LOCKED_DOOR, Terrain.SECRET_DOOR, Terrain.CRYSTAL_DOOR,
                    Terrain.HERO_LKD_DR, Terrain.BARRICADE, Terrain.BOOKSHELF},
            {Terrain.ENTRANCE, Terrain.EXIT, Terrain.ENTRANCE_SP,
                    Terrain.LOCKED_EXIT, Terrain.UNLOCKED_EXIT, Terrain.PEDESTAL,
                    Terrain.STATUE, Terrain.STATUE_SP, Terrain.ALCHEMY},
            {Terrain.REGION_DECO, Terrain.REGION_DECO_ALT,
                    Terrain.MINE_CRYSTAL, Terrain.MINE_BOULDER}
    };

    static int[] terrainOptions() {
        int count = 0;
        for (int[] page : TERRAIN_PAGES) count += page.length;
        int[] options = new int[count];
        int index = 0;
        for (int[] page : TERRAIN_PAGES) {
            System.arraycopy(page, 0, options, index, page.length);
            index += page.length;
        }
        return options;
    }

    static boolean usesStandaloneFlatPreview(int terrain) {
        return terrain == Terrain.HIGH_GRASS || terrain == Terrain.FURROWED_GRASS
                || terrain == Terrain.BARRICADE || terrain == Terrain.ALCHEMY;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_PLACE);
        actions.add(AC_SET);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_PLACE)) {
            GameScene.selectCell(new CellSelector.Listener() {
                @Override
                public void onSelect(final Integer cell) {
                    if (cell != null) {
                        placeTerrain(cell);
                    }
                    curUser.next();
                }
                @Override
                public String prompt() {
                    return M.L(TerrainPlacer.class,"prompt");
                }
            });
        }

        if (action.equals(AC_SET)) {
            GameScene.show(new SettingsWindow());
        }
    }

//    @Override
//    public void storeInBundle(Bundle bundle) {
//        super.storeInBundle(bundle);
//        bundle.put("chosen", chosen);
//    }
//
//    @Override
//    public void restoreFromBundle(Bundle bundle) {
//        super.restoreFromBundle(bundle);
//        chosen = bundle.getInt("chosen");
//    }

    private class SettingsWindow extends Window {

        private final ArrayList<TerrainButton> buttons = new ArrayList<>();
        private final RenderedTextBlock categoryTitle;

        public SettingsWindow() {
            RedButton previous = new RedButton("<", 8) {
                @Override protected void onClick() { changePage(-1); }
            };
            previous.setRect(3, 2, 18, 16);
            add(previous);

            RedButton next = new RedButton(">", 8) {
                @Override protected void onClick() { changePage(1); }
            };
            next.setRect(WINDOW_WIDTH - 21, 2, 18, 16);
            add(next);

            categoryTitle = PixelScene.renderTextBlock(9);
            add(categoryTitle);

            name = PixelScene.renderTextBlock(Dungeon.level.tileName(chosen), 9);
            name.maxWidth(WINDOW_WIDTH - 4);
            name.setPos((WINDOW_WIDTH - name.width()) / 2, NAME_TOP);
            add(name);
            rebuildPage();
            resize(WINDOW_WIDTH, NAME_TOP + 4 + (int)name.height());
        }

        private void changePage(int step) {
            palettePage = (palettePage + step + TERRAIN_PAGES.length) % TERRAIN_PAGES.length;
            rebuildPage();
        }

        private void rebuildPage() {
            for (TerrainButton button : buttons) {
                remove(button);
                button.destroy();
            }
            buttons.clear();
            categoryTitle.text(M.L(TerrainPlacer.class, "category_" + palettePage));
            categoryTitle.setPos((WINDOW_WIDTH - categoryTitle.width()) / 2, 5);

            for (int terrain : TERRAIN_PAGES[palettePage]) {
                addOption(new TerrainButton(terrain, null, false));
            }
            if (palettePage == TERRAIN_PAGES.length - 1) {
                addOption(new TerrainButton(Terrain.WELL, WaterOfHealth.class, false));
                addOption(new TerrainButton(Terrain.WELL, WaterOfAwareness.class, false));
                addOption(new TerrainButton(Terrain.PEDESTAL, null, true));
            }
        }

        private void addOption(TerrainButton button) {
            int index = buttons.size();
            button.setRect(4 + index % OPTION_COLS * OPTION_STEP,
                    GRID_TOP + index / OPTION_COLS * (OPTION_STEP + 5), 26, 32);
            add(button);
            buttons.add(button);
        }
    }

    private class TerrainButton extends IconButton {

        public int terrain = -1;
        public Class<? extends WellWater> wellWater;
        public boolean sacrificialFire;
        private Image feature;
        private Image upper;
        private ColorBlock marker;
        private ColorBlock backdrop;

        public TerrainButton(int terrain, Class<? extends WellWater> wellWater, boolean sacrificialFire) {
            this.terrain = terrain;
            this.wellWater = wellWater;
            this.sacrificialFire = sacrificialFire;
            backdrop = new ColorBlock(26, 32, 0xFF303239);
            addToBack(backdrop);
            if (terrain == Terrain.WATER) {
                icon(new Image(Dungeon.level.waterTex(), 0, 0, DungeonTilemap.SIZE, DungeonTilemap.SIZE));
            } else {
                icon(DungeonTerrainTilemap.tile(Dungeon.hero != null ? Dungeon.hero.pos : 0, terrain));
            }
            feature = usesStandaloneFlatPreview(terrain) ? null : TerrainFeaturesTilemap.preview(terrain);
            if (feature != null) add(feature);
            upper = usesStandaloneFlatPreview(terrain) ? null : upperPreview(terrain);
            if (upper != null) add(upper);
            if (wellWater != null || sacrificialFire) {
                marker = new ColorBlock(5, 5, sacrificialFire ? 0xFFFF6030
                        : wellWater == WaterOfHealth.class ? 0xFF48E477 : 0xFF58A9FF);
                add(marker);
            }
        }

        @Override
        protected void layout() {
            super.layout();
            if (backdrop != null) { backdrop.x = x; backdrop.y = y; }
            if (icon != null) {
                icon.y = y + (upper == null ? 8 : 16);
                if (feature != null) { feature.x = icon.x; feature.y = icon.y; }
                if (upper != null) { upper.x = icon.x; upper.y = y; }
            }
            if (marker != null) { marker.x = x + width - 6; marker.y = y + height - 6; }
        }

        private Image upperPreview(int terrain) {
            int tile = -1;
            switch (terrain) {
                case Terrain.WALL: case Terrain.WALL_DECO: tile = DungeonTileSheet.WALLS_INTERNAL; break;
                case Terrain.BOOKSHELF: tile = DungeonTileSheet.WALLS_INTERNAL + 32; break;
                case Terrain.DOOR: case Terrain.LOCKED_DOOR: case Terrain.HERO_LKD_DR:
                case Terrain.SECRET_DOOR: tile = DungeonTileSheet.DOOR_OVERHANG; break;
                case Terrain.OPEN_DOOR: tile = DungeonTileSheet.DOOR_OVERHANG_OPEN; break;
                case Terrain.CRYSTAL_DOOR: tile = DungeonTileSheet.DOOR_OVERHANG_CRYSTAL; break;
                case Terrain.STATUE: tile = DungeonTileSheet.STATUE_OVERHANG; break;
                case Terrain.STATUE_SP: tile = DungeonTileSheet.STATUE_SP_OVERHANG; break;
                case Terrain.REGION_DECO: tile = DungeonTileSheet.REGION_DECO_OVERHANG; break;
                case Terrain.REGION_DECO_ALT: tile = DungeonTileSheet.REGION_DECO_ALT_OVERHANG; break;
                case Terrain.MINE_CRYSTAL: tile = DungeonTileSheet.MINE_CRYSTAL_OVERHANG; break;
                case Terrain.MINE_BOULDER: tile = DungeonTileSheet.MINE_BOULDER_OVERHANG; break;
                case Terrain.BARRICADE: tile = DungeonTileSheet.BARRICADE_OVERHANG; break;
                case Terrain.ALCHEMY: tile = DungeonTileSheet.ALCHEMY_POT_OVERHANG; break;
                case Terrain.HIGH_GRASS: tile = DungeonTileSheet.HIGH_GRASS_OVERHANG; break;
                case Terrain.FURROWED_GRASS: tile = DungeonTileSheet.FURROWED_OVERHANG; break;
            }
            if (tile < 0) return null;
            String texture = Dungeon.level.tilesTex();
            Image image = new Image(texture);
            image.frame(new TextureFilm(texture, DungeonTilemap.SIZE, DungeonTilemap.SIZE).get(tile));
            return image;
        }

        @Override
        public void onClick() {
            chosen = terrain;
            chosenWellWater = wellWater;
            chosenSacrificialFire = sacrificialFire;
            if (wellWater == WaterOfHealth.class) {
                name.text(Messages.get(WaterOfHealth.class, "name"));
                name.setPos((WINDOW_WIDTH - name.width()) / 2, NAME_TOP);
                return;
            } else if (wellWater == WaterOfAwareness.class) {
                name.text(Messages.get(WaterOfAwareness.class, "name"));
                name.setPos((WINDOW_WIDTH - name.width()) / 2, NAME_TOP);
                return;
            } else if (sacrificialFire) {
                name.text(Messages.get(SacrificialFire.class, "name"));
                name.setPos((WINDOW_WIDTH - name.width()) / 2, NAME_TOP);
                return;
            }
            name.text(Dungeon.level.tileName(terrain));
            name.setPos((WINDOW_WIDTH - name.width()) / 2, NAME_TOP);
        }
    }

    private void placeTerrain(int cell) {
        if (chosenSacrificialFire) {
            placeSacrificialFire(cell);
            return;
        }
        if (Dungeon.level == null || !Dungeon.level.insideMap(cell)) return;
        clearSpecialBlobs(cell);
        if (!TerrainEditService.replace(Dungeon.level, cell, chosen)) return;
        if (chosenWellWater != null) {
            GameScene.add(Blob.seed(cell, 1, chosenWellWater));
        }
        GameScene.updateMap(cell);
    }

    private void placeSacrificialFire(int cell) {
        if (!Dungeon.level.insideMap(cell)) {
            return;
        }
        clearSacrificialFire();
        for (int offset : PathFinder.NEIGHBOURS9) {
            int target = cell + offset;
            if (!Dungeon.level.insideMap(target)) {
                continue;
            }
            clearSpecialBlobs(target);
            TerrainEditService.replace(Dungeon.level, target, Terrain.EMBERS);
        }

        TerrainEditService.replace(Dungeon.level, cell, Terrain.PEDESTAL);
        SacrificialFire fire = Blob.seed(cell, 6 + Dungeon.scalingDepth() * 4, SacrificialFire.class);
        fire.setPrize(SacrificeRoom.prize(Dungeon.level));
        GameScene.add(fire);
        GameScene.updateMap(cell);
    }

    private void clearSpecialBlobs(int cell) {
        clearWellWater(cell);
        clearBlob(cell, SacrificialFire.class);
    }

    private void clearWellWater(int cell) {
        clearWellWater(cell, WaterOfHealth.class);
        clearWellWater(cell, WaterOfAwareness.class);
    }

    private void clearWellWater(int cell, Class<? extends WellWater> waterClass) {
        WellWater water = (WellWater)Dungeon.level.blobs.get(waterClass);
        if (water != null && water.volume > 0 && water.cur[cell] > 0) {
            water.clear(cell);
        }
    }

    private void clearSacrificialFire() {
        Blob fire = Dungeon.level.blobs.get(SacrificialFire.class);
        if (fire != null && fire.volume > 0) {
            for (int cell = 0; cell < fire.cur.length; cell++) {
                if (fire.cur[cell] > 0) {
                    fire.clear(cell);
                }
            }
        }
    }

    private void clearBlob(int cell, Class<? extends Blob> blobClass) {
        Blob blob = Dungeon.level.blobs.get(blobClass);
        if (blob != null && blob.volume > 0 && blob.cur[cell] > 0) {
            blob.clear(cell);
        }
    }

}
