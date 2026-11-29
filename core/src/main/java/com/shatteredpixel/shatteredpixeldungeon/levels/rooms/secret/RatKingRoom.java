/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.RatKing;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.SewerBossEntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.custom.Carpet;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import java.util.Collections;
import java.util.Comparator;
import java.util.function.Supplier;
import java.util.function.IntSupplier;
import java.util.function.IntConsumer;
import java.util.function.BiConsumer;
import java.util.function.ToIntFunction;
import java.util.function.IntBinaryOperator;

public class RatKingRoom extends SecretRoom {

	public static final int PLANNED_GOLD_PILES = 17;
	
	@Override
	public boolean canConnect(Room r) {
		//never connects at the entrance
		return !(r instanceof SewerBossEntranceRoom) && super.canConnect(r);
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return false;
	}

	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		return false;
	}

	//force internal size to 5x5 for consistency of layout
	@Override
	public int minWidth() { return 7; }
	public int maxWidth() { return 7; }
	public int minHeight() { return 7; }
	public int maxHeight() { return 7; }
	
	public void paint(Level level ) {
		paint(this, () -> level.map, level::width, level::pointToCell, level::distance, this::center,
				level::itemGenerationRandom, () -> paintVisuals(level), center -> {
			RatKing king = new RatKing();
			king.pos = center;
			level.mobs.add(king);
		}, (amount, cell) -> level.drop(new Gold(amount), cell),
				level.contentBuild == null ? null : level.contentBuild.take(this),
				(item, cell) -> level.drop(item, cell));
	}

	public static void paint(Room room, int[] map, int width, java.util.Random common,
	                         java.util.Random item, Runnable visuals, IntConsumer ratKing,
	                         BiConsumer<Integer, Integer> gold) {
		paint(room, () -> map, () -> width, common, () -> item, visuals, ratKing, gold);
	}

	public static void paint(Room room, Supplier<int[]> map, IntSupplier width,
	                         java.util.Random common, Supplier<java.util.Random> item,
	                         Runnable visuals, IntConsumer ratKing, BiConsumer<Integer, Integer> gold) {
		paint(room, map, width, p -> p.x + p.y * width.getAsInt(), (a, b) -> {
			int stride = width.getAsInt();
			return Math.max(Math.abs(a % stride - b % stride), Math.abs(a / stride - b / stride));
		}, () -> room.center(common), item, visuals, ratKing, gold);
	}

	private static void paint(Room room, Supplier<int[]> map, IntSupplier width,
	                          ToIntFunction<Point> pointToCell, IntBinaryOperator distance,
	                          Supplier<Point> centerPoint, Supplier<java.util.Random> item,
	                          Runnable visuals, IntConsumer ratKing, BiConsumer<Integer, Integer> gold) {
		paint(room, map, width, pointToCell, distance, centerPoint, item, visuals, ratKing, gold, null, null);
	}

	private static void paint(Room room, Supplier<int[]> map, IntSupplier width,
	                          ToIntFunction<Point> pointToCell, IntBinaryOperator distance,
	                          Supplier<Point> centerPoint, Supplier<java.util.Random> item,
	                          Runnable visuals, IntConsumer ratKing, BiConsumer<Integer, Integer> gold,
	                          java.util.List<com.shatteredpixel.shatteredpixeldungeon.items.Item> content,
	                          java.util.function.ObjIntConsumer<com.shatteredpixel.shatteredpixeldungeon.items.Item> drop) {
		for (int margin = 0; margin < 3; margin++) {
			Painter.fill(map, width.getAsInt(), room.left + margin, room.top + margin,
					room.width() - 2*margin, room.height() - 2*margin,
					margin == 0 ? Terrain.WALL : margin == 1 ? Terrain.EMPTY : Terrain.EMPTY_SP);
		}
		Door entrance = room instanceof RatKingRoom ? ((RatKingRoom) room).entrance()
				: room.connected.values().iterator().next();
		entrance.set(Door.Type.HIDDEN);
		int door = pointToCell.applyAsInt(entrance);
		Point pCenter = centerPoint.get();
		int center = pointToCell.applyAsInt(pCenter);
		int w = width.getAsInt();
		int[] positions = {center-2-2*w, center-2*w, center+2-2*w, center+2,
				center+2+2*w, center+2*w, center-2+2*w, center-2};
		for (int cell : positions) {
			if (distance.applyAsInt(door, cell) >= 2) map.get()[cell] = Terrain.CUSTOM_DECO;
		}
		if (visuals != null) visuals.run();
		ratKing.accept(center);
		java.util.List<Integer> contentCells = content == null ? null : new java.util.ArrayList<>();
		for (Point p : room.getPoints()) {
			int cell = pointToCell.applyAsInt(p);
			if (cell != center && (map.get()[cell] == Terrain.EMPTY || map.get()[cell] == Terrain.EMPTY_SP)) {
				if (contentCells != null) contentCells.add(cell);
				else gold.accept(5 + Random.Int(16, item.get()), cell);
			}
		}
		if (content != null) {
			if (content.size() != PLANNED_GOLD_PILES
					|| contentCells.size() < content.size() || contentCells.size() > content.size() + 1) {
				throw new IllegalStateException("Unexpected rat king treasury capacity");
			}
			if (contentCells.size() > content.size()) {
				Item largest = Collections.max(content, Comparator.comparingInt(Item::quantity));
				drop.accept(largest.split(largest.quantity() / 2), contentCells.get(content.size()));
			}
			for (int i = 0; i < content.size(); i++) drop.accept(content.get(i), contentCells.get(i));
		}
	}

	private void paintVisuals(Level level) {

		Carpet c = new Carpet();
		c.setRect(left+2, top+2, width()-4, height()-4);
		level.customTiles.add(c);

		RatKingRoomDeco deco = new RatKingRoomDeco();
		deco.setRect(left+1, top+1, width()-2, height()-2);
		level.customTiles.add(deco);

		RatKingStatues statues = new RatKingStatues();
		statues.setRect(left+1, top, width()-2, height());
		level.customTerrain.add(statues);

		StatueOverhang overhang = new StatueOverhang();
		overhang.setRect(left+1, top, width()-2, height());
		level.customWalls.add(overhang);

	}

	public static class RatKingRoomDeco extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(tileData(Dungeon.level), tileW);
			return v;
		}

		public int[] tileData(Level level) {
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*level.width();
				for (int x = 0; x < tileW; x++){
					if (x == 2 && y == 2){
						//center, pillow
						data[i] = 3;
					} else if (level.map[cell] == Terrain.CUSTOM_DECO){
						//statue
						data[i] = 0;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			return applyTerrainEdits(data);
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (isTileErased(tileX, tileY)) return null;
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				//custom visual for rat king statue examine
				//TODO should make a method for this if we have to do it with any frequency
				Image img = new Image(texture);
				img.frame(64, 0, 16, 16);
				return img;
			} else {
				return super.image(tileX, tileY);
			}
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				return Messages.get(this, "statue_name");
			} else if (tileX == 2 && tileY == 2){
				return Messages.get(this, "pillow_name");
			} else {
				return super.name(tileX, tileY);
			}
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = this.tileX+tileX + (this.tileY + tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
				return Messages.get(this, "statue_desc");
			} else if (tileX == 2 && tileY == 2){
				return Messages.get(this, "pillow_desc");
			} else {
				return super.desc(tileX, tileY);
			}
		}
	}

	public static class RatKingStatues extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(tileData(Dungeon.level), tileW);
			return v;
		}

		public int[] tileData(Level level) {
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*level.width();
				for (int x = 0; x < tileW; x++){
					if (level.map[cell] == Terrain.CUSTOM_DECO){
						//statue
						data[i] = 1;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			return applyTerrainEdits(data);
		}

	}

	public static class StatueOverhang extends CustomTilemap {

		{
			texture = Assets.Environment.RAT_KING_ROOM;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(tileData(Dungeon.level), tileW);
			return v;
		}

		@Override
		public void onTerrainEdited(Level level, int cell) {
			super.onTerrainEdited(level, cell);
			eraseCell(level, cell - level.width());
		}

		public int[] tileData(Level level) {
			int[] data = new int[tileW*tileH];
			int i = 0;
			for (int y = 0; y < tileH; y++){
				int cell = tileX + (tileY+y)*level.width();
				for (int x = 0; x < tileW; x++){
					if (cell + level.width() < level.length()
							&& level.map[cell + level.width()] == Terrain.CUSTOM_DECO){
						//statue overhang
						data[i] = 2;
					} else {
						data[i] = -1;
					}
					cell++;
					i++;
				}
			}
			return applyTerrainEdits(data);
		}

	}
}
