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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.IntConsumer;
import java.util.function.Consumer;

public class WeakFloorRoom extends SpecialRoom {

	public void paint( Level level ) {
		paint(this, level.map, level.width(), null, well -> {
			CustomTilemap vis = new HiddenWell();
			vis.pos(well.x, well.y);
			level.customTiles.add(vis);
		}, well -> Blob.seed(well.x + level.width() * well.y, 1, WellID.class, level));
	}

	/** Null common retains the room binding and caller RNG stack. */
	public static void paint(Room room, int[] map, int width, IntConsumer tile,
			IntConsumer blob, java.util.Random common) {
		paint(room, map, width, common, well -> tile.accept(well.x + width * well.y),
				well -> blob.accept(well.x + width * well.y));
	}

	private static void paint(Room room, int[] map, int width, java.util.Random common,
			Consumer<Point> tile, Consumer<Point> blob) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.CHASM);
			Door door = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			door.set(Door.Type.REGULAR);
			Point well = null;
			if (door.x == room.left) {
				for (int i = room.top + 1; i < room.bottom; i++) {
					Painter.drawInside(map, width, room, new Point(room.left, i), Random.Int(1, room.width() - 3, common), Terrain.EMPTY_SP);
				}
				well = new Point(room.right - 1, Random.Int(2, common) == 0 ? room.top + 2 : room.bottom - 1);
			} else if (door.x == room.right) {
				for (int i = room.top + 1; i < room.bottom; i++) {
					Painter.drawInside(map, width, room, new Point(room.right, i), Random.Int(1, room.width() - 3, common), Terrain.EMPTY_SP);
				}
				well = new Point(room.left + 1, Random.Int(2, common) == 0 ? room.top + 2 : room.bottom - 1);
			} else if (door.y == room.top) {
				for (int i = room.left + 1; i < room.right; i++) {
					Painter.drawInside(map, width, room, new Point(i, room.top), Random.Int(1, room.height() - 3, common), Terrain.EMPTY_SP);
				}
				well = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.bottom - 1);
			} else if (door.y == room.bottom) {
				for (int i = room.left + 1; i < room.right; i++) {
					Painter.drawInside(map, width, room, new Point(i, room.bottom), Random.Int(1, room.height() - 3, common), Terrain.EMPTY_SP);
				}
				well = new Point(Random.Int(2, common) == 0 ? room.left + 1 : room.right - 1, room.top + 2);
			}
			int cell = well.x + width * well.y;
			map[cell] = Terrain.CHASM;
			tile.accept(well);
			blob.accept(well);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	public static class HiddenWell extends CustomTilemap {

		{
			texture = Assets.Environment.WEAK_FLOOR;
			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( new int[]{Dungeon.depth/5}, 1);
			return v;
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

	//we use a blob to track visibility of the well, yes this sucks
	public static class WellID extends Blob {

		@Override
		public Notes.Landmark landmark() {
			return Notes.Landmark.DISTANT_WELL;
		}

		@Override
		protected void evolve() {
			int cell;
			for (int i=area.top-1; i <= area.bottom; i++) {
				for (int j = area.left-1; j <= area.right; j++) {
					cell = j + i* Dungeon.level.width();
					if (Dungeon.level.insideMap(cell)) {
						off[cell] = cur[cell];

						volume += off[cell];
					}
				}
			}
		}

	}
}
