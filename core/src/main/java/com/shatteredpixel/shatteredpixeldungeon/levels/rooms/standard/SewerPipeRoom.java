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
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.function.IntSupplier;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

public class SewerPipeRoom extends StandardRoom {





	//FIXME this class is a total mess, lots of copy-pasta from tunnel and perimeter rooms here
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, null, this::getConnectionSpace,
				() -> corners, value -> corners = value, level::pointToCell, () -> PathFinder.NEIGHBOURS8);
	}

	public void paint(int[] map, int width, java.util.Random source) {
		paint(this, () -> map, () -> width, source, this::getConnectionSpace,
				() -> corners, value -> corners = value, p -> p.x+p.y*width,
				() -> new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1});
	}

	public static void paint(StandardRoom room, int[] map, int width, java.util.Random source,
			Supplier<Point[]> corners, Consumer<Point[]> cache) {
		paint(room, () -> map, () -> width, source,
				room instanceof SewerPipeRoom ? ((SewerPipeRoom) room)::getConnectionSpace
						: () -> connectionSpace(room, source),
				corners, cache, p -> p.x+p.y*width,
				() -> new int[]{-width-1, -width, -width+1, -1, 1, width-1, width, width+1});
	}

	private static void paint(StandardRoom room, Supplier<int[]> map, IntSupplier width, java.util.Random source,
			Supplier<Rect> space, Supplier<Point[]> corners, Consumer<Point[]> cache,
			ToIntFunction<Point> pointToCell, Supplier<int[]> neighbours) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		SewerPipeRoom pipe = room instanceof SewerPipeRoom ? (SewerPipeRoom) room : null;
		java.util.Random previousPipe = pipe == null ? null : pipe.pipeRandom;
		if (pipe != null) pipe.pipeRandom = source;
		try {
			paintPipe(room, map, width, source, space, corners, cache, pointToCell, neighbours);
		} finally {
			if (pipe != null) pipe.pipeRandom = previousPipe;
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintPipe(StandardRoom room, Supplier<int[]> map, IntSupplier width, java.util.Random source,
			Supplier<Rect> space, Supplier<Point[]> corners, Consumer<Point[]> cache,
			ToIntFunction<Point> pointToCell, Supplier<int[]> neighbours) {

		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);

		Rect c = space.get();

		//connect via center with 1 door or 2 doors on standard size, otherwise use edges
		if (room.connected.size() == 1 || (room.connected.size() == 2 && room.sizeCat == SizeCategory.NORMAL)) {
			for (Door door : room.connected.values()) {
				
				Point start;
				Point mid;
				Point end;
				
				start = new Point(door);
				if (start.x == room.left) start.x += 2;
				else if (start.y == room.top) start.y += 2;
				else if (start.x == room.right) start.x -= 2;
				else if (start.y == room.bottom) start.y -= 2;
				
				int rightShift;
				int downShift;
				
				if (start.x < c.left) rightShift = c.left - start.x;
				else if (start.x > c.right) rightShift = c.right - start.x;
				else rightShift = 0;
				
				if (start.y < c.top) downShift = c.top - start.y;
				else if (start.y > c.bottom) downShift = c.bottom - start.y;
				else downShift = 0;
				
				//always goes inward first
				if (door.x == room.left || door.x == room.right) {
					mid = new Point(start.x + rightShift, start.y);
					end = new Point(mid.x, mid.y + downShift);
					
				} else {
					mid = new Point(start.x, start.y + downShift);
					end = new Point(mid.x + rightShift, mid.y);
					
				}
				
				Painter.drawLine(map, width, start, mid, Terrain.WATER);
				Painter.drawLine(map, width, mid, end, Terrain.WATER);
				
			}
		} else {
			ArrayList<Point> doorPoints = new ArrayList<>(room.connected.values());

			//if we only have two doors, add a phantom 3rd door along an empty wall
			//This guarantees a minimum open space for larger pipe rooms
			if (doorPoints.size() == 2){
				Point p = new Point();
				boolean valid;

				do {
					valid = true;
					if (Random.Int(2, source) == 0){
						p.x = Random.Int(2, source) == 0 ? room.left : room.right;
						p.y = Random.Int(room.top+2, room.bottom-1, source);
					} else {
						p.x = Random.Int(room.left+2, room.right-1, source);
						p.y = Random.Int(2, source) == 0 ? room.top : room.bottom;
					}

					for (Point door : room.connected.values()) {
						if (door.x == p.x || door.y == p.y){
							valid = false;
						}
					}

				} while (!valid);
				doorPoints.add(p);
			}

			ArrayList<Point> pointsToFill = new ArrayList<>();
			for (Point door : doorPoints) {
				Point p = new Point(door);
				if (p.y == room.top){
					p.y+=2;
				} else if (p.y == room.bottom) {
					p.y-=2;
				} else if (p.x == room.left){
					p.x+=2;
				} else {
					p.x-=2;
				}
				pointsToFill.add( p );
			}
			
			ArrayList<Point> pointsFilled = new ArrayList<>();
			pointsFilled.add(pointsToFill.remove(0));
			
			Point from = null, to = null;
			int shortestDistance;
			while(!pointsToFill.isEmpty()){
				shortestDistance = Integer.MAX_VALUE;
				for (Point f : pointsFilled){
					for (Point t : pointsToFill){
						int dist = distanceBetweenPoints(room, f, t);
						if (dist < shortestDistance){
							from = f;
							to = t;
							shortestDistance = dist;
						}
					}
				}
				fillBetweenPoints(room, map, width, from, to, Terrain.WATER, corners, cache);
				pointsFilled.add(to);
				pointsToFill.remove(to);
			}
		}

		for(Point p : room.getPoints()){
			int cell = pointToCell.applyAsInt(p);
			if (map.get()[cell] == Terrain.WATER){
				for (int i : neighbours.get()){
					if (map.get()[cell + i] == Terrain.WALL){
						map.get()[cell+i] = Terrain.EMPTY;
					}
				}
			}
		}

		for (Room r : room.connected.keySet()) {
			if (SewerPipeRoom.class.isAssignableFrom(r.layoutType())){
				Point door = room.connected.get(r);
				StandardBridgeRoom.fill(map, width, door.x-1, door.y-1, 3, 3, Terrain.EMPTY);
				if (door.x == room.left || door.x == room.right){
					StandardBridgeRoom.fill(map, width, door.x-1, door.y, 3, 1, Terrain.WATER);
				} else {
					StandardBridgeRoom.fill(map, width, door.x, door.y-1, 1, 3, Terrain.WATER);
				}
				room.connected.get(r).set( Door.Type.WATER );
			} else {
				room.connected.get(r).set( Door.Type.REGULAR );
			}
		}
	}

	//returns the space which all doors must connect to (usually 1 cell, but can be more)
	//Note that, like rooms, this space is inclusive to its right and bottom sides
	protected Rect getConnectionSpace(){
		Point c = connected.size() <= 1 ? center() : getDoorCenter();

		return new Rect(c.x, c.y, c.x, c.y);
	}

	//returns a point equidistant from all doors this room has
	protected final Point getDoorCenter(){
		return getDoorCenter(this, pipeRandom);
	}

	private static Rect connectionSpace(Room room, java.util.Random source) {
		Point c = room.connected.size() <= 1 ? room.center() : getDoorCenter(room, source);
		return new Rect(c.x, c.y, c.x, c.y);
	}

	private static Point getDoorCenter(Room room, java.util.Random source){
		PointF doorCenter = new PointF(0, 0);

		for (Door door : room.connected.values()) {
			doorCenter.x += door.x;
			doorCenter.y += door.y;
		}

		Point c = new Point((int)doorCenter.x / room.connected.size(), (int)doorCenter.y / room.connected.size());
		if (Random.Float(source) < doorCenter.x % 1) c.x++;
		if (Random.Float(source) < doorCenter.y % 1) c.y++;
		c.x = (int) GameMath.gate(room.left+2, c.x, room.right-2);
		c.y = (int)GameMath.gate(room.top+2, c.y, room.bottom-2);

		return c;
	}

	private static int spaceBetween(int a, int b){
		return Math.abs(a - b)-1;
	}

	//gets the path distance between two points
	private static int distanceBetweenPoints(Room room, Point a, Point b){
		//on the same side
		if (((a.x == room.left+2 || a.x == room.right-2) && a.y == b.y)
				|| ((a.y == room.top+2 || a.y == room.bottom-2) && a.x == b.x)){
			return Math.max(spaceBetween(a.x, b.x), spaceBetween(a.y, b.y));
		}

		//otherwise...
		//subtract 1 at the end to account for overlap
		return
				Math.min(spaceBetween(room.left, a.x) + spaceBetween(room.left, b.x),
						spaceBetween(room.right, a.x) + spaceBetween(room.right, b.x))
						+
						Math.min(spaceBetween(room.top, a.y) + spaceBetween(room.top, b.y),
								spaceBetween(room.bottom, a.y) + spaceBetween(room.bottom, b.y))
						-
						1;
	}

	private Point[] corners;
	private java.util.Random pipeRandom;

	//picks the smallest path to fill between two points
	private static void fillBetweenPoints(Room room, Supplier<int[]> map, IntSupplier width, Point from, Point to,
			int floor, Supplier<Point[]> cached, Consumer<Point[]> cache){

		//doors are along the same side
		if (((from.x == room.left+2 || from.x == room.right-2) && from.x == to.x)
				|| ((from.y == room.top+2 || from.y == room.bottom-2) && from.y == to.y)){
			StandardBridgeRoom.fill(map, width,
					Math.min(from.x, to.x),
					Math.min(from.y, to.y),
					spaceBetween(from.x, to.x) + 2,
					spaceBetween(from.y, to.y) + 2,
					floor);
			return;
		}

		//set up corners
		Point[] corners = cached.get();
		if (corners == null){
			corners = new Point[4];
			cache.accept(corners);
			corners[0] = new Point(room.left+2, room.top+2);
			corners[1] = new Point(room.right-2, room.top+2);
			corners[2] = new Point(room.right-2, room.bottom-2);
			corners[3] = new Point(room.left+2, room.bottom-2);
		}

		//doors on adjacent sides
		for (Point c : corners){
			if ((c.x == from.x || c.y == from.y) && (c.x == to.x || c.y == to.y)){
				Painter.drawLine(map, width, from, c, floor);
				Painter.drawLine(map, width, c, to, floor);
				return;
			}
		}

		//doors on opposite sides
		Point side;
		if (from.y == room.top+2 || from.y == room.bottom-2){
			//connect along the left, or right side
			if (spaceBetween(room.left, from.x) + spaceBetween(room.left, to.x) <=
						spaceBetween(room.right, from.x) + spaceBetween(room.right, to.x)){
				side = new Point(room.left+2, room.top + room.height()/2);
			} else {
				side = new Point(room.right-2, room.top + room.height()/2);
			}

		} else {
			//connect along the top, or bottom side
			if (spaceBetween(room.top, from.y) + spaceBetween(room.top, to.y) <=
						spaceBetween(room.bottom, from.y) + spaceBetween(room.bottom, to.y)){
				side = new Point(room.left + room.width()/2, room.top+2);
			} else {
				side = new Point(room.left + room.width()/2, room.bottom-2);
			}
		}
		//treat this as two connections with adjacent sides
		fillBetweenPoints(room, map, width, from, side, floor, cached, cache);
		fillBetweenPoints(room, map, width, side, to, floor, cached, cache);
	}

}
