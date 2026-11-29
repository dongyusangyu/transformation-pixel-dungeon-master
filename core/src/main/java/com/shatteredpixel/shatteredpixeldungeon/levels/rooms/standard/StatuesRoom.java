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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.tiles.EnvironmentVisualProfile;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.utils.Random;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import java.util.function.Supplier;
import java.util.function.IntSupplier;

public class StatuesRoom extends StandardRoom {

	protected void clearStairSurroundings(Level level, int stair) {
		clearStairSurroundings(this, () -> level.map, level::width, stair,
				EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex()), () -> PathFinder.NEIGHBOURS8);
	}

	protected static void clearStairSurroundings(Room room, Supplier<int[]> map, IntSupplier width,
			int stair, boolean cityCarpet, Supplier<int[]> neighbours) {
		ArrayList<Integer> pedestalCells = new ArrayList<>();
		if (cityCarpet) {
			for (int y = room.top + 1; y < room.bottom; y++) {
				for (int x = room.left + 1; x < room.right; x++) {
					int cell = x + y * width.getAsInt();
					if (map.get()[cell] == Terrain.REGION_DECO_ALT && cell != stair) {
						pedestalCells.add(cell);
					}
				}
			}
		}
		if (room.width() <= 10 && room.height() <= 10) {
			int left = room.left+3, top = room.top+3, w = room.width()-6, h = room.height()-6;
			Painter.fill(map, width.getAsInt(), left, top, w, h, Terrain.EMPTY_SP);
		}
		for (int offset : neighbours.get()) {
			if (map.get()[stair + offset] != Terrain.STATUE_SP) {
				map.get()[stair + offset] = Terrain.EMPTY_SP;
			}
		}
		// Carpet pedestal overrides only contain the base; preserve the terrain that supplies its cap.
		for (int cell : pedestalCells) map.get()[cell] = Terrain.REGION_DECO_ALT;
	}

	protected static void clearStairSurroundings(Room room, int[] map, int width, int stair, boolean cityCarpet) {
		clearStairSurroundings(room, () -> map, () -> width, stair, cityCarpet,
				() -> new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1});
	}




	@Override
	public void paint(Level level) {
		Painter.fill( level, this, Terrain.WALL );
		Painter.fill( level, this, 1 , Terrain.EMPTY );
		paintStatues(this, () -> level.map, level::width, null, level);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator) {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		paintStatues(room, () -> map, () -> width, generator, null);
	}

	private static void paintStatues(Room room, Supplier<int[]> map, IntSupplier width,
			java.util.Random generator, Level level) {

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}


		int rows = (room.width() + 1)/6;
		int cols = (room.height() + 1)/6;

		int w = (room.width() - 4 - (rows-1))/rows;
		int h = (room.height() - 4 - (cols-1))/cols;

		int Wspacing = rows % 2 == room.width() % 2 ? 2 : 1;
		int Hspacing = cols % 2 == room.height() % 2 ? 2 : 1;
		boolean cityCarpet = level != null && EnvironmentVisualProfile.usesSpdCityCarpet(level.tilesTex());

		for (int x = 0; x < rows; x++){
			for (int y = 0; y < cols; y++){
				int left = room.left + 2 + (x * (w + Wspacing));
				int top = room.top + 2 + (y * (h + Hspacing));

				Painter.fill(map, width.getAsInt(), left, top, w, h, Terrain.EMPTY_SP);

				set(map, width, left, top, Terrain.STATUE_SP);
				set(map, width, left+w-1, top, Terrain.STATUE_SP);
				set(map, width, left, top+h-1, Terrain.STATUE_SP);
				set(map, width, left+w-1, top+h-1, Terrain.STATUE_SP);

				Carpet carpet = null;
				if (cityCarpet) {
					carpet = new Carpet();
					carpet.setRect(left, top, w, h);
					carpet.overrideTile(0, 0, Carpet.CITY_STATUE_TL);
					carpet.overrideTile(w - 1, 0, Carpet.CITY_STATUE_TR);
					carpet.overrideTile(0, h - 1, Carpet.CITY_STATUE_BL);
					carpet.overrideTile(w - 1, h - 1, Carpet.CITY_STATUE_BR);
					level.customTiles.add(carpet);
				}

				//place a flaming pedestal in the center
				if (w >= 5 && h >= 5){
					int cx = left + w/2;
					if (w % 2 == 0 && Random.Int(2, generator) == 0){
						cx--;
					}
					int cy = top + h/2;
					if (h % 2 == 0 && Random.Int(2, generator) == 0){
						cy--;
					}
					set(map, width, cx, cy, Terrain.REGION_DECO_ALT);
					if (cityCarpet) {
						carpet.overrideTile(level, cx, cy, Carpet.CITY_PEDESTAL);
					}
				}
			}
		}

	}

	private static void set(Supplier<int[]> map, IntSupplier width, int x, int y, int terrain) {
		int cell = x + y * width.getAsInt();
		map.get()[cell] = terrain;
	}
}
