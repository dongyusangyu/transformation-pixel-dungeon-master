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

package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.RockfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashSet;

class TowerPainter extends CityPainter {

	@Override
	protected void paintTraps(Level level, ArrayList<Room> rooms) {
		int before = level.traps.valueList().size();
		super.paintTraps(level, rooms);
		if (!(level instanceof TowerLevel) || level instanceof TowerBossLevel
				|| level.feeling != Level.Feeling.CONSTRUCTION) return;

		int extras = 4 * (level.traps.valueList().size() - before);
		LinkedHashSet<Integer> candidates = new LinkedHashSet<>();
		for (Room room : rooms) {
			if (!(room instanceof StandardRoom) || room.isEntrance() || room.isExit()) continue;
			for (Point point : room.trapPlaceablePoints()) {
				int cell = level.pointToCell(point);
				if (cell >= 0 && cell < level.length() && level.map[cell] == Terrain.EMPTY
						&& level.traps.get(cell) == null && level.getTransition(cell) == null) {
					candidates.add(cell);
				}
			}
		}
		ArrayList<Integer> cells = new ArrayList<>(candidates);
		Random.shuffle(cells);
		int index = 0;
		for (int i = 0; i < extras && index < cells.size(); i++) {
			int cell = cells.get(index++);
			Trap trap = Random.Int(2) == 0 ? new RockfallTrap() : new PitfallTrap();
			trap.visible = true;
			level.setTrap(trap, cell);
			level.map[cell] = Terrain.TRAP;
		}
		for (int i = 0; i < extras && index < cells.size(); i++) {
			int cell = cells.get(index++);
			Trap trap = new PitfallTrap();
			trap.visible = true;
			trap.active = false;
			level.setTrap(trap, cell);
			level.map[cell] = Terrain.INACTIVE_TRAP;
		}
	}

	@Override
	protected void decorate(Level level, ArrayList<Room> rooms) {
		int[] map = level.map;
		int width = level.width();

		for (int i = 0; i < level.length() - width; i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(12) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			} else if (map[i] == Terrain.WALL
					&& !DungeonTileSheet.wallStitcheable(map[i + width])
					&& Random.Int(8) == 0) {
				map[i] = Terrain.WALL_DECO;
			}
		}
	}
}
