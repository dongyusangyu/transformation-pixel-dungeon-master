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

package com.shatteredpixel.shatteredpixeldungeon.levels.painters;

import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;

public class CavesPainter extends RegularPainter {
	
	@Override
	protected void decorate(Level level, ArrayList<Room> rooms) {
		decorate(level.map, level.width(), Dungeon.depth, rooms, cell -> level.traps.remove(cell), cell -> {
			Heap heap = level.heaps == null ? null : level.heaps.get(cell);
			return (heap != null && heap.type == Heap.Type.TOMB)
					|| (level.plants != null && level.plants.get(cell) != null);
		}, null);
		generateGold(level, rooms);
	}

	// Gold remains separate so the live wrapper preserves MiningLevelPainter's override.
	public static void decorate(int[] map, int w, int depth, ArrayList<Room> rooms,
			IntConsumer removeTrap, java.util.Random generator) {
		decorate(map, w, depth, rooms, removeTrap, cell -> false, generator);
	}

	private static void decorate(int[] map, int w, int depth, ArrayList<Room> rooms,
			IntConsumer removeTrap, IntPredicate hasProtectedContent, java.util.Random generator) {
		int l = map.length;

		for (Room r : rooms) {
			for (Room n : r.neigbours) {
				if (!r.connected.containsKey( n )) {
					mergeRooms(map, w, depth, r, n, null, Random.Int(3, generator) == 0 ? Terrain.REGION_DECO : Terrain.CHASM, generator);
				}
			}
		}

		for (Room room : rooms) {
			if (!(room instanceof StandardRoom) || BlacksmithRoom.class.isAssignableFrom(room.layoutType())) {
				continue;
			}
			
			if (room.width() <= 4 || room.height() <= 4) {
				continue;
			}
			
			int s = room.square();

			// Preserve plants, tombs, and connections when rounding corners.
			if (Random.Int( s, generator ) > 8) {
				int corner = (room.left + 1) + (room.top + 1) * w;
				if (!hasProtectedContent.test(corner) && (Terrain.flags[map[corner]] & Terrain.SOLID) == 0
						&& map[corner-1] == Terrain.WALL && !room.connected.containsValue(new Point((corner-1)%w, (corner-1)/w))
						&& map[corner-w] == Terrain.WALL && !room.connected.containsValue(new Point((corner-w)%w, (corner-w)/w))
						&& map[corner+1] != Terrain.TRAP && map[corner+w] != Terrain.TRAP) {
					map[corner] = Terrain.WALL;
					removeTrap.accept(corner);
				}
			}
			
			if (Random.Int( s, generator ) > 8) {
				int corner = (room.right - 1) + (room.top + 1) * w;
				if (!hasProtectedContent.test(corner) && (Terrain.flags[map[corner]] & Terrain.SOLID) == 0
						&& map[corner+1] == Terrain.WALL && !room.connected.containsValue(new Point((corner+1)%w, (corner+1)/w))
						&& map[corner-w] == Terrain.WALL && !room.connected.containsValue(new Point((corner-w)%w, (corner-w)/w))
						&& map[corner-1] != Terrain.TRAP && map[corner+w] != Terrain.TRAP) {
					map[corner] = Terrain.WALL;
					removeTrap.accept(corner);
				}
			}
			
			if (Random.Int( s, generator ) > 8) {
				int corner = (room.left + 1) + (room.bottom - 1) * w;
				if (!hasProtectedContent.test(corner) && (Terrain.flags[map[corner]] & Terrain.SOLID) == 0
						&& map[corner-1] == Terrain.WALL && !room.connected.containsValue(new Point((corner-1)%w, (corner-1)/w))
						&& map[corner+w] == Terrain.WALL && !room.connected.containsValue(new Point((corner+w)%w, (corner+w)/w))
						&& map[corner+1] != Terrain.TRAP && map[corner-w] != Terrain.TRAP) {
					map[corner] = Terrain.WALL;
					removeTrap.accept(corner);
				}
			}
			
			if (Random.Int( s, generator ) > 8) {
				int corner = (room.right - 1) + (room.bottom - 1) * w;
				if (!hasProtectedContent.test(corner) && (Terrain.flags[map[corner]] & Terrain.SOLID) == 0
						&& map[corner+1] == Terrain.WALL && !room.connected.containsValue(new Point((corner+1)%w, (corner+1)/w))
						&& map[corner+w] == Terrain.WALL && !room.connected.containsValue(new Point((corner+w)%w, (corner+w)/w))
						&& map[corner-1] != Terrain.TRAP && map[corner-w] != Terrain.TRAP) {
					map[corner] = Terrain.WALL;
					removeTrap.accept(corner);
				}
			}

		}

		for (int i=w + 1; i < l - w; i++) {
			if (map[i] == Terrain.EMPTY) {
				int n = 0;
				if (map[i+1] == Terrain.WALL) {
					n++;
				}
				if (map[i-1] == Terrain.WALL) {
					n++;
				}
				if (map[i+w] == Terrain.WALL) {
					n++;
				}
				if (map[i-w] == Terrain.WALL) {
					n++;
				}
				if (Random.Int( 6, generator ) <= n) {
					map[i] = Terrain.EMPTY_DECO;
				}
			}
		}
	}

	protected void generateGold(Level level, ArrayList<Room> rooms){
		generateGold(level.map, level.width(), null);
	}

	public static void generateGold(int[] map, int w, java.util.Random generator){
		int l = map.length;

		for (int i=0; i < l - w; i++) {
			if (map[i] == Terrain.WALL &&
					DungeonTileSheet.floorTile(map[i + w])
					&& Random.Int( 4, generator ) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
		}
	}
}
