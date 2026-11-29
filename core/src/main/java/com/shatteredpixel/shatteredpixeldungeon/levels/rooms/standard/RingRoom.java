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

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class RingRoom extends StandardRoom {
	
	
	
	
	@Override
	public void paint(Level level) {
		paintRing(this, () -> level.map, level::width, null,
				pos -> placeCenterDetail(level, pos), this::centerDecoTiles, level::pointToCell);
		// Small rings have no inner chamber; their manifest still needs a reachable landing cell.
		if (level.contentBuild != null && getClass() == RingRoom.class && Math.min(width(), height()) < 10) {
			placeCenterDetail(level, left + 1 + (top + 1) * level.width());
		}
	}

	public void paint(int[] map, int width, java.util.Random source, IntConsumer centerDetail) {
		paint(this, map, width, source, centerDetail);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source, IntConsumer centerDetail) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintRing(room, () -> map, () -> width, source, centerDetail,
					room instanceof RingRoom ? ((RingRoom) room)::centerDecoTiles : () -> centerDecoTiles(room.layoutType()),
					point -> point.x + point.y * width);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintRing(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random source,
			IntConsumer centerDetail, IntSupplier centerDecoTiles, ToIntFunction<Point> pointToCell) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		
		int minDim = Math.min(room.width(), room.height());
		int passageWidth = (int)Math.floor(0.2f*(minDim+3));
		StandardBridgeRoom.fill(map, width, room, passageWidth+1, Terrain.WALL);

		if (minDim >= 10){
			StandardBridgeRoom.fill(map, width, room, passageWidth+2, centerDecoTiles.getAsInt());
			Point center = room.center();
			int xDir = 0, yDir = 0;

			//prefer to make the door further away if possible
			if (Random.Int(2, source) == 0) {
				if (center.x < (room.left+room.right)/2f){
					xDir = 1;
				} else if (center.x > (room.left+room.right)/2f){
					xDir = -1;
				} else {
					xDir = Random.Int(2, source) == 0 ? 1 : -1;
				}
			} else {
				if (center.y < (room.top+room.bottom)/2f){
					yDir = 1;
				} else if (center.y > (room.top+room.bottom)/2f){
					yDir = -1;
				} else {
					yDir = Random.Int(2, source) == 0 ? 1 : -1;
				}
			}

			StandardBridgeRoom.set(map, width, center, Terrain.EMPTY_SP);
			centerDetail.accept(pointToCell.applyAsInt(center));

			center.x += xDir;
			center.y += yDir;
			while (map.get()[pointToCell.applyAsInt(center)] != Terrain.WALL){
				StandardBridgeRoom.set(map, width, center, Terrain.EMPTY_SP);
				center.x += xDir;
				center.y += yDir;
			}
			StandardBridgeRoom.set(map, width, center, Terrain.DOOR);
		}
		
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	protected int centerDecoTiles(){
		return Terrain.REGION_DECO_ALT;
	}

	private static int centerDecoTiles(Class<?> type) {
		for (Class<?> current = type; current != null; current = current.getSuperclass()) {
			if (current == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.RingEntranceRoom.class
					|| current == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.RingExitRoom.class) {
				return Terrain.EMPTY_SP;
			}
			if (current == RingRoom.class) return Terrain.REGION_DECO_ALT;
			try {
				current.getDeclaredMethod("centerDecoTiles");
				throw new IllegalArgumentException("Unsupported ring decoration hook: " + type);
			} catch (NoSuchMethodException inherited) {
				// Only known inherited decoration rules can be represented without an entity.
			}
		}
		throw new IllegalArgumentException("Unknown ring decoration: " + type);
	}

	protected void placeCenterDetail(Level level, int pos){
		if (level.contentBuild != null) {
			for (com.shatteredpixel.shatteredpixeldungeon.items.Item item : level.contentBuild.take(this)) {
				level.drop(item, pos);
			}
			return;
		}
		level.drop(level.findPrizeItem(), pos);
	}
}
