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
import com.shatteredpixel.shatteredpixeldungeon.levels.Patch;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

//This room type uses the patch system to fill itself in in some manner
//it's still up to the specific room to implement paint, but utility methods are provided
public abstract class PatchRoom extends StandardRoom {
	
	protected boolean[] patch;

	protected abstract float fill();
	protected abstract int clustering();
	protected abstract boolean ensurePath();
	protected abstract boolean cleanEdges();
	
	protected void setupPatch(Level level){

		int attempts = 0;
		if (ensurePath()){
			float fill = fill();
			PathFinder.setMapSize(width()-2, height()-2);
			boolean valid;
			do {
				patch = Patch.generate(width()-2, height()-2, fill, clustering(), true);
				int startPoint = level.pointToCell(center());
				for (Door door : connected.values()) {
					if (door.x == left) {
						startPoint = xyToPatchCoords(door.x + 1, door.y);
						patch[xyToPatchCoords(door.x + 1, door.y)] = false;
						patch[xyToPatchCoords(door.x + 2, door.y)] = false;
					} else if (door.x == right) {
						startPoint = xyToPatchCoords(door.x - 1, door.y);
						patch[xyToPatchCoords(door.x - 1, door.y)] = false;
						patch[xyToPatchCoords(door.x - 2, door.y)] = false;
					} else if (door.y == top) {
						startPoint = xyToPatchCoords(door.x, door.y + 1);
						patch[xyToPatchCoords(door.x, door.y + 1)] = false;
						patch[xyToPatchCoords(door.x, door.y + 2)] = false;
					} else if (door.y == bottom) {
						startPoint = xyToPatchCoords(door.x, door.y - 1);
						patch[xyToPatchCoords(door.x, door.y - 1)] = false;
						patch[xyToPatchCoords(door.x, door.y - 2)] = false;
					}
				}
				
				PathFinder.buildDistanceMap(startPoint, BArray.not(patch, null));
				
				valid = true;
				for (int i = 0; i < patch.length; i++){
					if (!patch[i] && PathFinder.distance[i] == Integer.MAX_VALUE){
						valid = false;
						break;
					}
				}
				attempts++;
				if (attempts > 100){
					fill -= 0.01f;
					attempts = 0;
				}
			} while (!valid);
			PathFinder.setMapSize(level.width(), level.height());
		} else {
			patch = Patch.generate(width()-2, height()-2, fill(), clustering(), true);
		}
		if (cleanEdges()){
			cleanDiagonalEdges();
		}
	}

	/** Generates this room's patch without reading or changing global level/pathfinder state. */
	protected void setupPatch(int mapWidth, int mapHeight, java.util.Random generator){
		java.util.Random previous = generator == null ? null : swapLayoutRandom(generator);
		try {
			setupPatch(this, mapWidth, generator, this::fill, this::clustering, this::ensurePath,
					value -> patch = value, this::cleanEdges, this::cleanDiagonalEdges);
		} finally {
			if (generator != null) swapLayoutRandom(previous);
		}
	}

	static void setupPatch(Room room, int mapWidth, java.util.Random generator, Supplier<Float> fillRule,
			IntSupplier clustering, BooleanSupplier ensurePath, Consumer<boolean[]> storePatch,
			BooleanSupplier cleanEdges, Runnable clean) {
		int attempts = 0;
		if (ensurePath.getAsBoolean()){
			float fill = fillRule.get();
			int patchWidth = room.width() - 2;
			int patchHeight = room.height() - 2;
			int[] distance = new int[patchWidth * patchHeight];
			int[] queue = new int[patchWidth * patchHeight];
			boolean valid;
			do {
				boolean[] patch = Patch.generate(patchWidth, patchHeight, fill, clustering.getAsInt(), true, generator);
				storePatch.accept(patch);
				Point center = room.center();
				if (room instanceof PatchRoom) patch = ((PatchRoom) room).patch;
				int startPoint = center.x + center.y * mapWidth;
				for (Door door : room.connected.values()) {
					if (door.x == room.left) {
						startPoint = xyToPatchCoords(room, door.x + 1, door.y);
						patch[xyToPatchCoords(room, door.x + 1, door.y)] = false;
						patch[xyToPatchCoords(room, door.x + 2, door.y)] = false;
					} else if (door.x == room.right) {
						startPoint = xyToPatchCoords(room, door.x - 1, door.y);
						patch[xyToPatchCoords(room, door.x - 1, door.y)] = false;
						patch[xyToPatchCoords(room, door.x - 2, door.y)] = false;
					} else if (door.y == room.top) {
						startPoint = xyToPatchCoords(room, door.x, door.y + 1);
						patch[xyToPatchCoords(room, door.x, door.y + 1)] = false;
						patch[xyToPatchCoords(room, door.x, door.y + 2)] = false;
					} else if (door.y == room.bottom) {
						startPoint = xyToPatchCoords(room, door.x, door.y - 1);
						patch[xyToPatchCoords(room, door.x, door.y - 1)] = false;
						patch[xyToPatchCoords(room, door.x, door.y - 2)] = false;
					}
				}
				PathFinder.buildDistanceMap(startPoint, BArray.not(patch, null), patchWidth, distance, queue);
				valid = true;
				for (int i = 0; i < patch.length; i++){
					if (!patch[i] && distance[i] == Integer.MAX_VALUE){
						valid = false;
						break;
					}
				}
				attempts++;
				if (attempts > 100){
					fill -= 0.01f;
					attempts = 0;
				}
			} while (!valid);
		} else {
			storePatch.accept(Patch.generate(room.width()-2, room.height()-2,
					fillRule.get(), clustering.getAsInt(), true, generator));
		}
		if (cleanEdges.getAsBoolean()) clean.run();
	}

	//convenience method for the common case of just setting all terrain in the patch to a value
	protected void fillPatch(Level level, int terrain){
		for (int i = top + 1; i < bottom; i++) {
			for (int j = left + 1; j < right; j++) {
				if (patch[xyToPatchCoords(j, i)]) {
					int cell = i * level.width() + j;
					level.map[cell] = terrain;
				}
			}
		}
	}

	protected void fillPatch(int[] map, int mapWidth, int terrain){
		for (int y = top + 1; y < bottom; y++) {
			for (int x = left + 1; x < right; x++) {
				if (patch[xyToPatchCoords(x, y)]) map[x + y * mapWidth] = terrain;
			}
		}
	}
	
	//removes all diagonal-only adjacent filled patch areas, handy for making things look cleaner
	//note that this will reduce the fill rate very slightly
	protected void cleanDiagonalEdges(){
		if (patch == null) return;
		cleanDiagonalEdges(patch, width()-2);
	}

	static void cleanDiagonalEdges(boolean[] patch, int pWidth){
		if (patch == null) return;
		
		for (int i = 0; i < patch.length - pWidth; i++){
			if (!patch[i]) continue;
			
			//we don't need to check above because we are either at the top
			// or have already dealt with those tiles
			
			//down-left
			if (i % pWidth != 0){
				if (patch[i - 1 + pWidth] && !(patch[i - 1] || patch[i + pWidth])){
					patch[i - 1 + pWidth] = false;
				}
			}
			
			//down-right
			if ((i + 1) % pWidth != 0){
				if (patch[i + 1 + pWidth] && !(patch[i + 1] || patch[i + pWidth])){
					patch[i + 1 + pWidth] = false;
				}
			}
			
		}
	}
	
	protected int xyToPatchCoords(int x, int y){
		return (x-left-1) + ((y-top-1) * (width()-2));
	}

	private static int xyToPatchCoords(Room room, int x, int y) {
		if (room instanceof PatchRoom) {
			return ((PatchRoom) room).xyToPatchCoords(x, y);
		}
		return (x-room.left-1) + ((y-room.top-1) * (room.width()-2));
	}
}
