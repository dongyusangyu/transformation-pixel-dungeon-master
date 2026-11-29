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
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.function.Supplier;
import java.util.function.IntSupplier;

public class PlatformRoom extends StandardRoom {
	
	
	
	
	@Override
	public void paint(Level level) {
		paintPlatforms(this, () -> level.map, level::width, null);
	}

	public void paint(int[] map, int width, java.util.Random source) {
		paint(this, map, width, source);
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintPlatforms(room, () -> map, () -> width, source);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintPlatforms(Room room, Supplier<int[]> map, IntSupplier width, java.util.Random source) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.CHASM);
		
		ArrayList<Rect> platforms = new ArrayList<>();
		splitPlatforms(new Rect(room.left+2, room.top+2, room.right-2, room.bottom-2), platforms, source);
		
		for (Rect platform : platforms){
			StandardBridgeRoom.fill(map, width, platform.left, platform.top, platform.width()+1, platform.height()+1, Terrain.EMPTY_SP);
		}
		
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			StandardBridgeRoom.drawInside(room, door,
					(point, terrain) -> StandardBridgeRoom.set(map, width, point, terrain), Terrain.EMPTY_SP);
		}
		
	}
	
	private static void splitPlatforms(Rect curPlatform, ArrayList<Rect> allPlatforms, java.util.Random source){
		int curArea = (curPlatform.width()+1) * (curPlatform.height()+1);
		
		//chance to split scales between 0% and 100% between areas of 25 and 36
		if (Random.Float(source) < (curArea-25)/11f){
			if (curPlatform.width() > curPlatform.height() ||
					(curPlatform.width() == curPlatform.height() && Random.Int(2, source) == 0)){
				
				//split the platform
				int splitX = Random.Int(curPlatform.left+2, curPlatform.right-1, source);
				splitPlatforms(new Rect(curPlatform.left, curPlatform.top, splitX-1, curPlatform.bottom), allPlatforms, source);
				splitPlatforms(new Rect(splitX+1, curPlatform.top, curPlatform.right, curPlatform.bottom), allPlatforms, source);
				
				//add a bridge between
				int bridgeY = Random.NormalIntRange(curPlatform.top, curPlatform.bottom, source);
				allPlatforms.add( new Rect( splitX - 1, bridgeY, splitX + 1, bridgeY));
				
			} else {
				
				//split the platform
				int splitY = Random.Int(curPlatform.top+2, curPlatform.bottom-1, source);
				splitPlatforms(new Rect(curPlatform.left, curPlatform.top, curPlatform.right, splitY-1), allPlatforms, source);
				splitPlatforms(new Rect(curPlatform.left, splitY+1, curPlatform.right, curPlatform.bottom), allPlatforms, source);
				
				//add a bridge between
				int bridgeX = Random.NormalIntRange(curPlatform.left, curPlatform.right, source);
				allPlatforms.add( new Rect( bridgeX, splitY-1, bridgeX, splitY+1));
				
			}
		} else {
			allPlatforms.add(curPlatform);
		}
	}
	
}
