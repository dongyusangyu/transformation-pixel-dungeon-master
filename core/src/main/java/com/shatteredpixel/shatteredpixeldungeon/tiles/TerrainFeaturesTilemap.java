/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastShopLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SurfaceTownLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.ScaleTweener;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;
import com.watabou.utils.SparseArray;

public class TerrainFeaturesTilemap extends DungeonTilemap {
	/** A representative feature layer for the terrain editor's composite preview. */
	public static Image preview(int tile) {
		if (Dungeon.level == null) return null;
		String texture = EnvironmentVisualProfile.terrainFeaturesTexture(Dungeon.level.tilesTex());
		int visual = regionalVegetationVisual(tile, vegetationStage(Dungeon.level, Dungeon.depth), 0,
				Dungeon.branch == TowerLevel.BRANCH,
				EnvironmentVisualProfile.usesSpdTerrainPalette(Dungeon.level.tilesTex()));
		if (visual < 0) return null;
		Image image = new Image(texture);
		image.frame(new TextureFilm(texture, SIZE, SIZE).get(visual));
		return image;
	}

	private static TerrainFeaturesTilemap instance;

	private SparseArray<Plant> plants;
	private SparseArray<Trap> traps;

	public TerrainFeaturesTilemap(SparseArray<Plant> plants, SparseArray<Trap> traps) {
		super(EnvironmentVisualProfile.terrainFeaturesTexture(
				Dungeon.level == null ? null : Dungeon.level.tilesTex()));

		this.plants = plants;
		this.traps = traps;

		if (Dungeon.level != null) {
			map(Dungeon.level.map, Dungeon.level.width());
		}

		instance = this;
	}

	protected int getTileVisual(int pos, int tile, boolean flat){
		if (traps.get(pos) != null){
			Trap trap = traps.get(pos);
			if (!trap.visible)
				return -1;
			else
				return (trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16);
		}

		if (plants.get(pos) != null){
			return plants.get(pos).image + 7*16;
		}

		int stage = vegetationStage(Dungeon.level, Dungeon.depth);
		return regionalVegetationVisual(
				tile,
				stage,
				DungeonTileSheet.tileVariance[pos],
				Dungeon.branch == TowerLevel.BRANCH,
				Dungeon.level != null && EnvironmentVisualProfile.usesSpdTerrainPalette(Dungeon.level.tilesTex()));
	}

	static int vegetationStage(Level level, int depth) {
		int stage = (depth - 1) / 5;
		if (depth == 21 && level instanceof LastShopLevel) stage--;
		// Surface and raid grass use the sewer palette, independent of location depth.
		if (level instanceof ExtractionRaidLevel || level instanceof SurfaceTownLevel) {
			stage = 0;
		}
		return Math.max(0, Math.min(stage, 4));
	}

	static int regionalVegetationVisual(int tile, int stage, int variance, boolean towerTheme) {
		return regionalVegetationVisual(tile, stage, variance, towerTheme, false);
	}

	static int regionalVegetationVisual(int tile, int stage, int variance,
			boolean towerTheme, boolean spdPalette) {
		if (towerTheme && (tile == Terrain.GRASS
				|| tile == Terrain.HIGH_GRASS
				|| tile == Terrain.FURROWED_GRASS
				|| tile == Terrain.EMBERS)) {
			return -1;
		}

		if (spdPalette) {
			if (tile == Terrain.HIGH_GRASS) {
				return 128 + 16 * stage + (variance >= 50 ? 1 : 0);
			} else if (tile == Terrain.FURROWED_GRASS) {
				return 130 + 16 * stage + (variance >= 50 ? 1 : 0);
			} else if (tile == Terrain.GRASS) {
				return 132 + 16 * stage + (variance >= 50 ? 1 : 0);
			} else if (tile == Terrain.BARRICADE) {
				return 134 + 16 * stage;
			} else if (tile == Terrain.ALCHEMY) {
				return 135 + 16 * stage;
			} else if (tile == Terrain.STATUE || tile == Terrain.STATUE_SP) {
				return 136 + 16 * stage;
			} else if (tile == Terrain.REGION_DECO) {
				return 137 + 16 * stage;
			} else if (tile == Terrain.REGION_DECO_ALT) {
				return 138 + 16 * stage;
			} else if (tile == Terrain.EMBERS) {
				return 208 + (variance >= 50 ? 1 : 0);
			} else if (tile == Terrain.MINE_CRYSTAL) {
				return 210 + EnvironmentVisualProfile.crystalVariant(variance);
			} else if (tile == Terrain.MINE_BOULDER) {
				return 216 + EnvironmentVisualProfile.mineVariant(variance);
			}
		}

		if (tile == Terrain.HIGH_GRASS){
			return 9 + 16*stage + (variance >= 50 ? 1 : 0);
		} else if (tile == Terrain.FURROWED_GRASS){
			return 11 + 16*stage + (variance >= 50 ? 1 : 0);
		} else if (tile == Terrain.GRASS) {
			return 13 + 16*stage + (variance >= 50 ? 1 : 0);
		} else if (tile == Terrain.EMBERS) {
			return 9 + (16*5) + (variance >= 50 ? 1 : 0);
		}

		return -1;
	}

	public static Image getTrapVisual( Trap trap ){
		if (instance == null) instance = new TerrainFeaturesTilemap(null, null);

		RectF uv = instance.tileset.get((trap.active ? trap.color : Trap.BLACK) + (trap.shape * 16));
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public static Image getPlantVisual( Plant plant ){
		if (instance == null) instance = new TerrainFeaturesTilemap(null, null);

		RectF uv = instance.tileset.get(plant.image + 7*16);
		if (uv == null) return null;

		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public static Image tile(int pos, int tile ) {
		RectF uv = instance.tileset.get( instance.getTileVisual( pos, tile, true ) );
		if (uv == null) return null;
		
		Image img = new Image( instance.texture );
		img.frame(uv);
		return img;
	}

	public void growPlant( final int pos ){
		final Image plant = tile( pos, map[pos] );
		if (plant == null) return;
		
		plant.origin.set( 8, 12 );
		plant.scale.set( 0 );
		plant.point( DungeonTilemap.tileToWorld( pos ) );

		parent.add( plant );

		parent.add( new ScaleTweener( plant, new PointF(1, 1), 0.2f ) {
			protected void onComplete() {
				plant.killAndErase();
				killAndErase();
				updateMapCell(pos);
			}
		} );
	}

}
