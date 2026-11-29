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
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

public abstract class StandardBridgeRoom extends StandardRoom {



	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return canPlaceItem(this, p, spaceRect);
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return canPlaceCharacter(this, p, spaceRect);
	}

	public static boolean canPlaceItem(Room room, Point p, Rect spaceRect) {
		return room.inside(p) && (spaceRect == null || !spaceRect.inside(p));
	}

	public static boolean canPlaceCharacter(Room room, Point p, Rect spaceRect) {
		return canPlaceItem(room, p, spaceRect);
	}

	//keep these so that subclasses can use them in their methods
	protected Rect spaceRect;
	protected Rect bridgeRect;

	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, null, this::maxBridgeWidth, this::spaceTile, this::bridgeTile,
				value -> spaceRect = value, value -> bridgeRect = value);
	}

	public void paint(int[] map, int width, java.util.Random generator) {
		paint(this, map, width, generator, this::maxBridgeWidth, this::spaceTile, this::bridgeTile,
				value -> spaceRect = value, value -> bridgeRect = value);
	}

	static void paint(Room room, int[] map, int width, java.util.Random generator,
			IntUnaryOperator maxBridgeWidth, IntSupplier spaceTile, IntSupplier bridgeTile,
			Consumer<Rect> cacheSpace, Consumer<Rect> cacheBridge) {
		paint(room, () -> map, () -> width, generator, maxBridgeWidth, spaceTile, bridgeTile, cacheSpace, cacheBridge);
	}

	private static void paint(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random generator,
			IntUnaryOperator maxBridgeWidth, IntSupplier spaceTile, IntSupplier bridgeTile,
			Consumer<Rect> cacheSpace, Consumer<Rect> cacheBridge) {
		// Subclass hooks can call center(), so give them the same local stream.
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			paintBridge(room, map, width, generator, maxBridgeWidth, spaceTile, bridgeTile, cacheSpace, cacheBridge);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintBridge(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random generator,
			IntUnaryOperator maxBridgeWidth, IntSupplier spaceTile, IntSupplier bridgeTile,
			Consumer<Rect> cacheSpace, Consumer<Rect> cacheBridge) {
		fill(map, width, room, 0, Terrain.WALL);
		fill(map, width, room, 1, Terrain.EMPTY);
		Rect spaceRect, bridgeRect;

		//prefer to place the bridge space to segment the most doors, or the most space in the room
		int doorsXY = 0;
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			if (door.x == room.left || door.x == room.right){
				doorsXY++;
			} else {
				doorsXY--;
			}
		}
		doorsXY += (room.width() - room.height())/2;

		if (doorsXY > 0 || (doorsXY == 0 && Random.Int(2, generator) == 0)){

			ArrayList<Point> spacePoints = new ArrayList<>();
			for (Door door : room.connected.values()) {
				if (door.y == room.top || door.y == room.bottom){
					spacePoints.add(door);
				}
			}

			//add fake doors for very left/right
			spacePoints.add(new Point(room.left+1, 0));
			spacePoints.add(new Point(room.right-1, 0));

			Collections.sort(spacePoints, new Comparator<Point>() {
				@Override
				public int compare(Point d1, Point d2) {
					return d1.x - d2.x;
				}
			});

			int spaceStart = -1;
			int spaceEnd = -1;
			for (int i = 0; i < spacePoints.size()-1; i++){
				if (spaceEnd - spaceStart < spacePoints.get(i+1).x - spacePoints.get(i).x){
					spaceStart = spacePoints.get(i).x;
					spaceEnd = spacePoints.get(i+1).x;
				}
			}

			while (spaceEnd - spaceStart > maxBridgeWidth.applyAsInt(room.width())+1){
				if (Random.Int(2, generator) == 0){
					spaceStart++;
				} else {
					spaceEnd--;
				}
			}

			spaceRect = new Rect(spaceStart+1, room.top+1, spaceEnd, room.bottom);
			cacheSpace.accept(spaceRect);
			if (room instanceof StandardBridgeRoom) spaceRect = ((StandardBridgeRoom) room).spaceRect;

			int bridgeY = Random.NormalIntRange(spaceRect.top+1, spaceRect.bottom-2, generator);
			if (room instanceof StandardBridgeRoom) spaceRect = ((StandardBridgeRoom) room).spaceRect;
			bridgeRect = new Rect(spaceRect.left, bridgeY, spaceRect.right, bridgeY+1);
			cacheBridge.accept(bridgeRect);

		} else {

			ArrayList<Point> spacePoints = new ArrayList<>();
			for (Door door : room.connected.values()) {
				if (door.x == room.left || door.x == room.right){
					spacePoints.add(door);
				}
			}

			//add fake doors for very top/bottom
			spacePoints.add(new Point(0, room.top+1));
			spacePoints.add(new Point(0, room.bottom-1));

			Collections.sort(spacePoints, new Comparator<Point>() {
				@Override
				public int compare(Point d1, Point d2) {
					return d1.y - d2.y;
				}
			});

			int spaceStart = -1;
			int spaceEnd = -1;
			for (int i = 0; i < spacePoints.size()-1; i++){
				if (spaceEnd - spaceStart < spacePoints.get(i+1).y - spacePoints.get(i).y){
					spaceStart = spacePoints.get(i).y;
					spaceEnd = spacePoints.get(i+1).y;
				}
			}

			while (spaceEnd - spaceStart > maxBridgeWidth.applyAsInt(room.height())+1){
				if (Random.Int(2, generator) == 0){
					spaceStart++;
				} else {
					spaceEnd--;
				}
			}

			spaceRect = new Rect(room.left+1, spaceStart+1, room.right, spaceEnd);
			cacheSpace.accept(spaceRect);
			if (room instanceof StandardBridgeRoom) spaceRect = ((StandardBridgeRoom) room).spaceRect;

			int bridgeX = Random.NormalIntRange(spaceRect.left+1, spaceRect.right-2, generator);
			if (room instanceof StandardBridgeRoom) spaceRect = ((StandardBridgeRoom) room).spaceRect;
			bridgeRect = new Rect(bridgeX, spaceRect.top, bridgeX+1, spaceRect.bottom);
			cacheBridge.accept(bridgeRect);

		}

		if (room instanceof StandardBridgeRoom) spaceRect = ((StandardBridgeRoom) room).spaceRect;
		fill(map, width, spaceRect, 0, spaceTile.getAsInt());
		// The space hook may replace the live bridge cache before the second fill.
		if (room instanceof StandardBridgeRoom) bridgeRect = ((StandardBridgeRoom) room).bridgeRect;
		fill(map, width, bridgeRect, 0, bridgeTile.getAsInt());

	}

	// Resolve rectangle fields after argument-side hooks, then width, then the live map.
	static void fill(Supplier<int[]> map, IntSupplier width, Rect rect, int margin, int terrain) {
		fill(map, width, rect.left+margin, rect.top+margin,
				rect.width()-2*margin, rect.height()-2*margin, terrain);
	}

	static void fill(Supplier<int[]> map, IntSupplier width, int x, int y, int w, int h, int terrain) {
		int stride = width.getAsInt();
		Painter.fill(map, stride, x, y, w, h, terrain);
	}

	static void set(Supplier<int[]> map, IntSupplier width, Point point, int terrain) {
		int x = point.x, y = point.y;
		int cell = x + y * width.getAsInt();
		map.get()[cell] = terrain;
	}

	static void drawInside(Room room, Point from, ObjIntConsumer<Point> set, int terrain) {
		// The no-paint path preserves Painter's side selection without capturing map/width.
		Point point = Painter.drawInside((int[]) null, 0, room, from, 0, -1);
		Point step = new Point(point.x-from.x, point.y-from.y);
		for (int i = 0; i < 2; i++) {
			set.accept(point, terrain);
			point.offset(step);
		}
	}

	protected abstract int maxBridgeWidth( int roomDimension );

	protected abstract int spaceTile();

	protected static int spaceTile(Class<?> type) {
		for (Class<?> current = type; current != null; current = current.getSuperclass()) {
			if (current == WaterBridgeRoom.class) return Terrain.WATER;
			if (current == ChasmBridgeRoom.class) return Terrain.CHASM;
			if (current == RegionDecoBridgeRoom.class) return Terrain.REGION_DECO_ALT;
			try {
				current.getDeclaredMethod("spaceTile");
				throw new IllegalArgumentException("Unsupported bridge space hook: " + type);
			} catch (NoSuchMethodException inherited) {
				// Inherit a known rule, but never ignore a more-specific virtual hook.
			}
		}
		throw new IllegalArgumentException("Unknown bridge space tile: " + type);
	}

	//defaults to special terrain
	protected int bridgeTile(){
		return Terrain.EMPTY_SP;
	}

}
