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
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.HashSet;

public abstract class CustomTilemap implements Bundlable {

	protected static final int SIZE = DungeonTilemap.SIZE;

	public int tileX, tileY;   //x and y coords for texture within a level
	public int tileW = 1, tileH = 1; //width and height in tiles
	
	protected Object texture;
	protected Tilemap vis = null;
	private final HashSet<Integer> terrainEdits = new HashSet<>();
	private int[] renderedData;

	/** Debug terrain replacements erase only the affected part of a saved decoration. */
	public void onTerrainEdited(Level level, int cell) {
		eraseCell(level, cell);
	}

	protected final void eraseCell(Level level, int cell) {
		if (cell < 0 || cell >= level.length()) return;
		int x = cell % level.width() - tileX;
		int y = cell / level.width() - tileY;
		if (x < 0 || y < 0 || x >= tileW || y >= tileH) return;
		int index = x + y * tileW;
		terrainEdits.add(index);
		if (renderedData != null && index < renderedData.length) {
			renderedData[index] = -1;
			if (vis != null) vis.updateMapCell(index);
		}
	}

	public final boolean isTileErased(int x, int y) {
		return terrainEdits.contains(x + y * tileW);
	}

	protected final int[] applyTerrainEdits(int[] data) {
		for (int index : terrainEdits) {
			if (index >= 0 && index < data.length) data[index] = -1;
		}
		return data;
	}

	/** Derived visuals can rebuild from the terrain instead of retaining erase masks. */
	protected final void refreshDerivedTiles(int[] data) {
		terrainEdits.clear();
		if (vis != null) vis.map(data, tileW);
	}

	public void pos(int pos) {
		pos( pos, Dungeon.level );
	}

	public void pos(int pos, Level level) {
		pos( pos%level.width(), pos/level.width() );
	}

	public void pos(int tileX, int tileY){
		this.tileX = tileX;
		this.tileY = tileY;
	}

	public void setRect(int topLeft, int bottomRight){
		setRect( topLeft%Dungeon.level.width(),
				topLeft/Dungeon.level.width(),
				bottomRight%Dungeon.level.width() - topLeft%Dungeon.level.width(),
				bottomRight/Dungeon.level.width() - topLeft/Dungeon.level.width()
		);
	}

	public void setRect(int tileX, int tileY, int tileW, int tileH){
		this.tileX = tileX;
		this.tileY = tileY;
		this.tileW = tileW;
		this.tileH = tileH;
	}
	
	//utility method for getting data for a simple image
	//assumes tileW and tileH have already been set
	protected int[] mapSimpleImage(int txX, int txY, int texW){
		int[] data = new int[tileW * tileH];
		int texTileWidth = texW/SIZE;
		int x = txX, y = txY;
		for (int i = 0; i < data.length; i++){
			data[i] = x + (texTileWidth*y);
			
			x++;
			if ((x - txX) == tileW){
				x = txX;
				y++;
			}
		}
		return data;
	}
	
	protected TextureFilm createTextureFilm() {
		return new TextureFilm(texture, SIZE, SIZE);
	}

	public Tilemap create(){
		if (vis != null && vis.alive) vis.killAndErase();
		vis = new Tilemap(texture, createTextureFilm()){
			@Override
			public void map(int[] data, int cols) {
				renderedData = applyTerrainEdits(data);
				super.map(renderedData, cols);
			}
			@Override
			protected NoosaScript script() {
				//allow lighting for custom tilemaps
				return NoosaScript.get();
			}
		};
		vis.x = tileX*SIZE;
		vis.y = tileY*SIZE;
		return vis;
	}

	//x and y here are the coordinates tapped within the tile visual
	public Image image(int tileX, int tileY){
		if (vis == null || isTileErased(tileX, tileY)){
			return null;
		} else {
			return vis.image(tileX, tileY);
		}
	}

	public String name(int tileX, int tileY){
		return null;
	}

	public String desc(int tileX, int tileY){
		return null;
	}

	/**
	 * Whether water may replace the terrain under this custom visual.
	 * Transparent cells keep the old behavior; visible cells are protected.
	 */
	public boolean allowWater(int tileX, int tileY){
		return image(tileX, tileY) == null;
	}

	private static final String TILE_X  = "tileX";
	private static final String TILE_Y  = "tileY";

	private static final String TILE_W  = "tileW";
	private static final String TILE_H  = "tileH";

	@Override
	public void restoreFromBundle(Bundle bundle) {
		tileX = bundle.getInt(TILE_X);
		tileY = bundle.getInt(TILE_Y);

		tileW = bundle.getInt(TILE_W);
		tileH = bundle.getInt(TILE_H);
		terrainEdits.clear();
		if (bundle.contains("terrain_edits")) {
			for (int index : bundle.getIntArray("terrain_edits")) {
				if (index >= 0 && index < tileW * tileH) terrainEdits.add(index);
			}
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put(TILE_X, tileX);
		bundle.put(TILE_Y, tileY);

		bundle.put(TILE_W, tileW);
		bundle.put(TILE_H, tileH);
		int[] edits = new int[terrainEdits.size()];
		int index = 0;
		for (int cell : terrainEdits) edits[index++] = cell;
		java.util.Arrays.sort(edits);
		bundle.put("terrain_edits", edits);
	}
}
