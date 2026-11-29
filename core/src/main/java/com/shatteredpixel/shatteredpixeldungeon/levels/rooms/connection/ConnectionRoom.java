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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public abstract class ConnectionRoom extends Room {

	// Ring layouts retain this across paints, including partially failed paints.
	protected Rect connSpace;

	public static ConnectionRoom forLayout(Class<?> type) {
		if (!rooms.contains(type)) throw new IllegalArgumentException("Unsupported connection layout: " + type);
		Class<? extends ConnectionRoom> layout = type.asSubclass(ConnectionRoom.class);
		return new ConnectionRoom() {
			@Override public Class<? extends Room> layoutType() { return layout; }
			@Override public int minWidth() { return RingTunnelRoom.class.isAssignableFrom(layout) ? 5 : 3; }
			@Override public int minHeight() { return RingTunnelRoom.class.isAssignableFrom(layout) ? 5 : 3; }
			@Override public void paint(Level level) { paintLive(this, layout, level); }
			@Override public boolean canMerge(int[] map, int width, int depth, Room other, Point p, int terrain) {
				return isBridge(layout) ? terrain == Terrain.CHASM : super.canMerge(map, width, depth, other, p, terrain);
			}
		};
	}

	static boolean isBridge(Class<?> type) {
		return BridgeRoom.class.isAssignableFrom(type) || RingBridgeRoom.class.isAssignableFrom(type)
				|| WalkwayRoom.class.isAssignableFrom(type);
	}

	static void paintLive(Room room, Class<?> type, Level level) {
		paint(room, type, () -> level.map, level::width, level::pointToCell, level::tunnelTile, null, true);
	}

	static void paintArray(Room room, Class<?> type, int[] map, int width, IntSupplier floor, java.util.Random source) {
		paint(room, type, () -> map, () -> width, p -> p.x + p.y * width, floor, source, false);
	}

	private static void paint(Room room, Class<?> type, Supplier<int[]> map, IntSupplier width,
			ToIntFunction<Point> cell, IntSupplier floor, java.util.Random source, boolean live) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			if (isBridge(type) && (RingBridgeRoom.class.isAssignableFrom(type) || Math.min(room.width(), room.height()) > 3))
				fill(room, map, width, 1, Terrain.CHASM);
			if (PerimeterRoom.class.isAssignableFrom(type)) {
				PerimeterRoom.paintPaths(room, map, width, floor);
			} else {
				Rect space = TunnelRoom.paintPaths(room, map, width, cell, floor, source, live);
				if (RingTunnelRoom.class.isAssignableFrom(type)) RingTunnelRoom.paintRing(room, map, width, floor, source, space);
			}
			if (isBridge(type)) fillBridgeNeighbours(room, map, width);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	static void fill(Room room, Supplier<int[]> map, IntSupplier width, int margin, int terrain) {
		int x = room.left + margin, y = room.top + margin;
		int w = room.width() - margin * 2, h = room.height() - margin * 2;
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static void fillBridgeNeighbours(Room room, Supplier<int[]> map, IntSupplier width) {
		for (Room r : room.neigbours) {
			if (isBridge(r.layoutType())) {
				Rect i = room.intersect(r);
				if (i.width() != 0) { i.left++; i.right--; }
				else { i.top++; i.bottom--; }
				int x = i.left, y = i.top, w = i.width() + 1, h = i.height() + 1;
				Painter.fill(map, width.getAsInt(), x, y, w, h, Terrain.CHASM);
			}
		}
	}
	
	@Override
	public int minWidth() { return 3; }
	public int maxWidth() { return 10; }
	
	@Override
	public int minHeight() { return 3; }
	public int maxHeight() { return 10; }
	
	@Override
	public int minConnections(int direction) {
		if (direction == ALL)   return 2;
		else                    return 0;
	}
	
	//FIXME this is a very messy way of handing variable connection rooms
	private static ArrayList<Class<?extends ConnectionRoom>> rooms = new ArrayList<>();
	static {
		rooms.add(TunnelRoom.class);
		rooms.add(BridgeRoom.class);
		
		rooms.add(PerimeterRoom.class);
		rooms.add(WalkwayRoom.class);
		
		rooms.add(RingTunnelRoom.class);
		rooms.add(RingBridgeRoom.class);
	}
	
	private static float[][] chances = new float[27][];
	static {
		chances[1] =  new float[]{20, 1,    0, 2,       2, 1};
		chances[4] =  chances[3] = chances[2] = chances[1];
		chances[5] =  new float[]{20, 0,    0, 0,       0, 0};
		
		chances[6] =  new float[]{0, 0,     22, 3,      0, 0};
		chances[10] = chances[9] = chances[8] = chances[7] = chances[6];
		
		chances[11] = new float[]{12, 0,    0, 5,       5, 3};
		chances[15] = chances[14] = chances[13] = chances[12] = chances[11];
		
		chances[16] = new float[]{0, 0,     18, 3,      3, 1};
		chances[20] = chances[19] = chances[18] = chances[17] = chances[16];
		
		chances[21] = chances[5];
		
		chances[22] = new float[]{15, 4,    0, 2,       3, 2};
		chances[26] = chances[25] = chances[24] = chances[23] = chances[22];
	}
	
	public static ConnectionRoom createRoom(){
		return createRoom(Dungeon.depth, null);
	}

	public static ConnectionRoom createRoom(int depth, java.util.Random generator) {
		depth = Math.max(1, Math.min(depth, chances.length - 1));
		return Reflection.newInstance(rooms.get(Random.chances(chances[depth], generator)));
	}
}
