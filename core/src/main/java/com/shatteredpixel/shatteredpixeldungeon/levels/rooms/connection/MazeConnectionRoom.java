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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Maze;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

public class MazeConnectionRoom extends ConnectionRoom {
	
	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, () -> Maze.allowDiagonals = false,
				() -> Maze.generate(this));
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source) {
		paint(room, () -> map, () -> width, () -> { }, () -> Maze.generate(room, source, false));
	}

	private static void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, Runnable beforeGenerate,
			java.util.function.Supplier<boolean[][]> generate) {
		fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		beforeGenerate.run();
		boolean[][] maze = generate.get();

		//if we're a small maze, ensure we generated a pattern with a filled center
		// this increases the likelihood of things looking mazey
		while (room.width() >= 5 && room.height() >= 5
				&& (room.width() <= 7 || room.height() <= 7)
				&& maze[room.width() / 2][room.height() / 2] == Maze.EMPTY) {
			maze = generate.get();
		}

		fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		for (int x = 0; x < maze.length; x++){
			for (int y = 0; y < maze[0].length; y++) {
				if (maze[x][y] == Maze.FILLED) {
					fill(map, width, x + room.left, y + room.top, 1, 1, Terrain.WALL);
				}
			}
		}

		for (Door door : room.connected.values()) {
			door.set( Door.Type.HIDDEN );
		}
	}

	private static void fill(java.util.function.Supplier<int[]> map, java.util.function.IntSupplier width,
			int x, int y, int w, int h, int terrain) {
		Painter.fill(map, width.getAsInt(), x, y, w, h, terrain);
	}
	
	@Override
	public int maxConnections(int direction) {
		return 2;
	}
}
