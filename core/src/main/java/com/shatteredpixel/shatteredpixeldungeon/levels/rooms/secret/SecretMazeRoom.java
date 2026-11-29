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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Maze;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.function.IntSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class SecretMazeRoom extends SecretRoom {
	
	@Override
	public int minWidth() {
		return 14;
	}
	
	@Override
	public int minHeight() {
		return 14;
	}
	
	@Override
	public int maxWidth() {
		return 18;
	}
	
	@Override
	public int maxHeight() {
		return 18;
	}
	
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::height, level::pointToCell,
				() -> level.contentBuild != null ? level.contentBuild.takeOne(this, 0) : prize(level),
				(item, cell) -> level.drop(item, cell).type = Heap.Type.CHEST,
				null, true);
	}

	public static <T> void paint(Room room, int[] map, int width, Supplier<T> prize,
			ObjIntConsumer<T> chest, java.util.Random common) {
		paint(room, () -> map, () -> width, () -> 0, point -> point.x + point.y * width,
				prize, chest, common, false);
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			IntSupplier height, ToIntFunction<Point> cell, Supplier<T> prize,
			ObjIntConsumer<T> chest, java.util.Random common, boolean live) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			fill(room, map, width, 0, Terrain.WALL);
			fill(room, map, width, 1, Terrain.EMPTY);
			boolean[][] maze;
			if (live) {
				Maze.allowDiagonals = false;
				maze = Maze.generate(room);
			} else {
				maze = Maze.generate(room, common, false);
			}
			boolean[] passable = new boolean[room.width()*room.height()];
			fill(room, map, width, 1, Terrain.EMPTY);
			for (int x = 0; x < maze.length; x++) {
				for (int y = 0; y < maze[0].length; y++) {
					if (maze[x][y] == Maze.FILLED) {
						int wallX = x + room.left, wallY = y + room.top;
						Painter.fill(map, width.getAsInt(), wallX, wallY, 1, 1, Terrain.WALL);
					}
					passable[x + room.width()*y] = maze[x][y] == Maze.EMPTY;
				}
			}

			int pathWidth = room.width(), pathHeight = room.height();
			if (live) PathFinder.setMapSize(pathWidth, pathHeight);
			Point entrance = entrance(room);
			int entrancePos = (entrance.x - room.left) + room.width()*(entrance.y - room.top);
			int[] distances;
			if (live) {
				PathFinder.buildDistanceMap(entrancePos, passable);
				distances = PathFinder.distance;
			} else {
				distances = new int[pathWidth * pathHeight];
				PathFinder.buildDistanceMap(entrancePos, passable, pathWidth, distances, new int[distances.length]);
			}

			int bestDist = 0;
			Point bestDistP = new Point();
			for (int i = 0; i < distances.length; i++){
				if (distances[i] != Integer.MAX_VALUE && distances[i] > bestDist){
					bestDist = distances[i];
					bestDistP.x = (i % room.width()) + room.left;
					bestDistP.y = (i / room.width()) + room.top;
				}
			}

			chest.accept(prize.get(), cell.applyAsInt(bestDistP));
			if (live) PathFinder.setMapSize(width.getAsInt(), height.getAsInt());
			entrance(room).set(Door.Type.HIDDEN);
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static void fill(Room room, Supplier<int[]> map, IntSupplier width, int margin, int terrain) {
		int x = room.left + margin, y = room.top + margin;
		int w = room.width() - margin * 2, h = room.height() - margin * 2;
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}

	private static Door entrance(Room room) {
		return room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
	}

	private static Item prize(Level level) {
		if (Dungeon.generationVersion >= 4) {
			return plannedEquipment(level);
		}
		Item prize;
		//1 floor set higher in probability, never cursed
		if (Random.Int(2) == 0) {
			prize = Generator.randomWeapon((Dungeon.depth / 5) + 1, true);
			if (((Weapon)prize).hasCurseEnchant()){
				((Weapon) prize).enchant(null);
			}
		} else {
			prize = Generator.randomArmor((Dungeon.depth / 5) + 1);
			if (((Armor)prize).hasCurseGlyph()){
				((Armor) prize).inscribe(null);
			}
		}
		prize.cursed = false;
		prize.cursedKnown = true;
		
		//33% chance for an extra update.
		if (Random.Int(3) == 0){
			prize.upgrade();
		}
		
		return prize;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedEquipment(Level level) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomEquipment(SecretMazeRoom.class, GenerationPlan.Context.capture(), state, source).create();
		if (state != null) Generator.restore(state);
		return result;
	}
}
