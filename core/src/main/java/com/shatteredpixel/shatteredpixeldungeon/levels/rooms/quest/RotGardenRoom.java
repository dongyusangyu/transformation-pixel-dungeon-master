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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotHeart;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotLasher;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.function.IntPredicate;

public class RotGardenRoom extends SpecialRoom {
	
	public void paint( Level level ) {
		paint(this, level.map, level.width(), null,
				() -> level.addItemToSpawn(level.contentBuild == null ? new IronKey(Dungeon.depth)
						: level.contentBuild.takeOne(this, 0)),
				pos -> level.findMob(pos) != null, (type, pos) -> {
			Mob plant = type == RotHeart.class ? new RotHeart() : new RotLasher();
			plant.pos = pos;
			level.mobs.add(plant);
		});
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator,
			Runnable addIronKey, IntPredicate mobOccupied,
			BiConsumer<Class<? extends Mob>, Integer> spawnPlant) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			paintContent(room, map, width, generator, addIronKey, mobOccupied, spawnPlant);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintContent(Room room, int[] map, int width, java.util.Random generator,
			Runnable addIronKey, IntPredicate mobOccupied,
			BiConsumer<Class<? extends Mob>, Integer> spawnPlant) {

		Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
		entrance.set(Door.Type.LOCKED);
		addIronKey.run();

		//define basic terrain, mostly high grass with some chaotically placed wall tiles
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		map[entrance.x + entrance.y * width] = Terrain.LOCKED_DOOR;

		ArrayList<Integer> candidates = new ArrayList<>();
		boolean[] passable = new boolean[map.length];
		int[] distance = new int[map.length], queue = new int[map.length];
		int[] neighbours4 = {-width, -1, 1, width};
		int[] neighbours8 = {-width-1, -width, -width+1, -1, 1, width-1, width, width+1};
		int[] neighbours9 = {-width-1, -width, -width+1, -1, 0, 1, width-1, width, width+1};
		int entryPos = entrance.x + entrance.y * width;
		int openCells;
		do {
			Painter.fill(map, width, room.left+1, room.top+1,
					room.width()-2, room.height()-2, Terrain.HIGH_GRASS);
			for (int i = 0; i < 12; i++) {
				Point p = room.random(1);
				map[p.x + p.y * width] = Terrain.WALL;
			}
			for (int i = 0; i < 8; i++) {
				Point p = room.random(2);
				map[p.x + p.y * width] = Terrain.WALL;
			}
			for (int i = 0; i < 4; i++) {
				Point p = room.random(3);
				map[p.x + p.y * width] = Terrain.WALL;
			}
			Painter.drawInside(map, width, room, entrance, 3, Terrain.HIGH_GRASS);

			for (int i = 0; i < passable.length; i++) {
				passable[i] = map[i] != Terrain.WALL;
			}

			//place the heart in a slightly random location sufficiently far from the entrance
			PathFinder.buildDistanceMap(entryPos, passable, width, distance, queue);
			candidates.clear();
			openCells = 0;
			for (Point p : room.getPoints()) {
				int i = p.x + p.y * width;
				if (distance[i] != Integer.MAX_VALUE) {
					openCells++;
					if (distance[i] >= 7) {
						candidates.add(i);
					}
				} else {
					//fill in grass tiles that are enclosed
					if (map[i] == Terrain.HIGH_GRASS) {
						map[i] = Terrain.WALL;
					}
				}
			}
			Random.shuffle(candidates, generator);
			int closestPos = 7;
			while (candidates.size() > 5) {
				for (Integer i : candidates.toArray(new Integer[0])) {
					if (candidates.size() > 5 && distance[i] == closestPos) {
						candidates.remove(i);
					}
				}
				closestPos++;
			}

		//retry if there are no distanc candidates, or more than ~half the room is closed off
		} while (candidates.isEmpty() || openCells < 35);
		int heartPos = Random.element(candidates, generator);
		spawnPlant.accept(RotHeart.class, heartPos);
		map[heartPos] = Terrain.GRASS;

		//place up to 6 lashers in such a way that there is always a safe path to the heart
		boolean[] newPassable = Arrays.copyOf(passable, passable.length);
		int maxLashers = 6;
		for (int i = 1; i <= maxLashers; i++){
			int pos;
			int tries = 50;
			do {
				Point p = room.random();
				pos = p.x + p.y * width;
				tries--;
			} while (tries > 0 && !validPlantPos(passable, newPassable, map, width,
					pos, heartPos, entryPos, mobOccupied, neighbours4, neighbours8, neighbours9, distance, queue));
			if (tries <= 0){
				break;
			}
			spawnPlant.accept(RotLasher.class, pos);
			map[pos] = Terrain.GRASS;
		}

		//look for open diagonals near the hard and create open cardinals near them.
		//This is important so that the heart can spread gas
		int[] circle8 = {-width-1, -width, -width+1, 1, width+1, width, width-1, -1};
		for (int i = 0; i < circle8.length; i+=2){
			if (map[heartPos + circle8[i]] != Terrain.WALL){
				map[heartPos + circle8[i+1]] = Terrain.HIGH_GRASS;
			}
		}

	}

	private static boolean validPlantPos(boolean[] passable, boolean[] newPassable, int[] map, int width,
			int pos, int heartPos, int entryPos, IntPredicate mobOccupied,
			int[] neighbours4, int[] neighbours8, int[] neighbours9, int[] distance, int[] queue) {
		if (map[pos] != Terrain.HIGH_GRASS){
			return false;
		}

		for (int i : neighbours9){
			if (mobOccupied.test(pos+i)){
				return false;
			}
		}

		newPassable[pos] = false;

		//if lasher isn't near heart, we can just use cardinal directions
		if (Math.max(Math.abs(pos % width - heartPos % width), Math.abs(pos / width - heartPos / width)) > 2){
			for (int i : neighbours4){
				newPassable[pos+i] = false;
			}
		//if it is near, has to count as blocking all adjacent
		// so that we can guarantee a safe tile to stay still in next to the heart
		} else {
			for (int i : neighbours8){
				newPassable[pos+i] = false;
			}
		}

		PathFinder.buildDistanceMap(heartPos, newPassable, width, distance, queue);

		if (distance[entryPos] == Integer.MAX_VALUE){
			System.arraycopy(passable, 0, newPassable, 0, passable.length);
			return false;
		} else {
			System.arraycopy(newPassable, 0, passable, 0, passable.length);
			return true;
		}
	}

}
