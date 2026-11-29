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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

public class RitualSiteRoom extends StandardRoom {
	
	

	public void paint( Level level ) {
		java.util.Iterator<com.shatteredpixel.shatteredpixeldungeon.items.Item> planned = level.contentBuild == null
				? null : level.contentBuild.take(this).iterator();
		CeremonialCandle.ritualPos = paint(this, level.map, level.width(), null, p -> {
			Table table = new Table();
			table.pos(p.x, p.y);
			level.customTerrain.add(table);
		}, p -> {
			RitualMarker marker = new RitualMarker();
			marker.pos(p.x, p.y);
			level.customTiles.add(marker);
		}, () -> level.addItemToSpawn(planned == null ? new CeremonialCandle() : planned.next()));
		if (planned != null && planned.hasNext()) throw new IllegalStateException("Unexpected planned ritual supply");
	}

	public static int paint(Room room, int[] map, int width, java.util.Random generator,
			Consumer<Point> table, Consumer<Point> marker, Runnable candle) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			return paintContent(room, map, width, generator, table, marker, candle);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static int paintContent(Room room, int[] map, int width, java.util.Random generator,
			Consumer<Point> table, Consumer<Point> marker, Runnable candle) {
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);

		boolean[] validTopRowCells = new boolean[room.width()];
		Arrays.fill(validTopRowCells, true);
		for (int i = 0; i < validTopRowCells.length; i++) {
			if (i % 3 == 0 || i == validTopRowCells.length-1) validTopRowCells[i] = false;
		}
		for (Door d : room.connected.values()) {
			if (d.y == room.top) {
				validTopRowCells[d.x-room.left] = false;
			} else if (d.y <= room.top+2) {
				validTopRowCells[d.x == room.left ? 1 : room.width()-2] = false;
			}
		}

		Point topRow = new Point(room.left, room.top);
		int cageRow = Random.Int(2, generator);
		for (int i = room.left; i + 2 < room.right; i += 3) {
			topRow.x = i;
			Painter.drawInside(map, width, room, topRow, 2, Terrain.WALL);
			if (!validTopRowCells[i+1-room.left] && !validTopRowCells[i+2-room.left]) continue;
			if (!validTopRowCells[i+2-room.left]) topRow.x += 1;
			else if (!validTopRowCells[i+1-room.left]) topRow.x += 2;
			else topRow.x += Random.Int(1, 3, generator);
			validTopRowCells[topRow.x-room.left] = false;
			if (cageRow == 0) {
				Painter.drawInside(map, width, room, topRow, 2, Terrain.REGION_DECO);
			} else {
				Painter.drawInside(map, width, room, topRow, 2, Terrain.CUSTOM_DECO);
				table.accept(new Point(topRow.x, topRow.y+1));
			}
			cageRow--;
		}
		int tries = 100;
		do {
			int i = Random.Int(1, room.width(), generator);
			if (validTopRowCells[i]) {
				topRow.x = room.left+i;
				Painter.drawInside(map, width, room, topRow, 1, Terrain.REGION_DECO);
				tries = 0;
			}
		} while (tries-- > 0);

		Point c = room.center();
		c.y++;
		marker.accept(new Point(c.x-2, c.y-2));
		
		Painter.fill(map, width, c.x-1, c.y-1, 3, 3, Terrain.CUSTOM_DECO_EMPTY);

		for (int i = 0; i < 4; i++) candle.run();
		return c.x + width * c.y;
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return canPlaceItem(this, p, point -> l.distance(CeremonialCandle.ritualPos, l.pointToCell(point)));
	}

	public static boolean canPlaceItem(Room room, Point p, ToIntFunction<Point> distance) {
		return room.inside(p) && distance.applyAsInt(p) >= 2;
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return canPlaceCharacter(this, p, point -> l.distance(CeremonialCandle.ritualPos, l.pointToCell(point)));
	}

	public static boolean canPlaceCharacter(Room room, Point p, ToIntFunction<Point> distance) {
		return room.inside(p) && distance.applyAsInt(p) >= 2;
	}


	public static class RitualMarker extends CustomTilemap {
		
		{
			texture = Assets.Environment.PRISON_QUEST_SPD40;
			
			tileW = tileH = 5;
		}
		
		final int TEX_WIDTH = 256;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 2, TEX_WIDTH), 5);
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (tileX == 0 || tileY == 0 || tileX == tileW-1 || tileY == tileH-1) {
				return null;
			}
			return super.image(tileX, tileY);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (tileW == 3 && tileH == 3) {
				tileW = tileH = 5;
				tileX--;
				tileY--;
			}
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, "desc");
		}
	}

	public static class Table extends CustomTilemap {
		{
			texture = Assets.Environment.PRISON_QUEST_SPD40;
			tileW = 1;
			tileH = 2;
		}

		@Override public Tilemap create() {
			Tilemap v = super.create();
			v.map(mapSimpleImage(0, 0, 256), 1);
			return v;
		}

		@Override public String name(int x, int y) { return Messages.get(this, "name"); }
		@Override public String desc(int x, int y) { return Messages.get(this, "desc"); }
	}

}
