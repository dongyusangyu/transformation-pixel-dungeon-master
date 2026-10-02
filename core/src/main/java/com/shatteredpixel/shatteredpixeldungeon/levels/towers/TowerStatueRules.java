package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GuardianTrap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public final class TowerStatueRules {

	private static final int HIDDEN_GUARDIAN_TRAPS = 10;

	private TowerStatueRules() {
	}

	static int hiddenGuardianTrapCount() {
		return HIDDEN_GUARDIAN_TRAPS;
	}

	static void populate(Level level, Room exitRoom, List<? extends Room> rooms) {
		if (level == null || level.feeling != Level.Feeling.STATUES) {
			return;
		}

		placeExitStatue(level, exitRoom);
		placeActiveStatues(level, rooms, 3);
		placeGuardianTraps(level, rooms, HIDDEN_GUARDIAN_TRAPS);
	}

	private static void placeExitStatue(Level level, Room exitRoom) {
		ArrayList<Integer> cells = legalCells(level, exitRoom);
		if (cells.isEmpty()) return;
		AntiMagicStatue statue = new AntiMagicStatue();
		statue.createWeapon(false);
		statue.state = statue.WANDERING;
		statue.pos = Random.element(cells);
		level.mobs.add(statue);
	}

	private static void placeActiveStatues(Level level, List<? extends Room> rooms, int count) {
		ArrayList<Integer> cells = legalCells(level, rooms);
		for (int i = 0; i < count && !cells.isEmpty(); i++) {
			Statue statue = new Statue();
			statue.createWeapon(false);
			statue.state = statue.WANDERING;
			statue.pos = takeCell(cells);
			level.mobs.add(statue);
		}
	}

	private static void placeGuardianTraps(Level level, List<? extends Room> rooms, int count) {
		ArrayList<Integer> cells = legalCells(level, rooms);
		for (int i = 0; i < count && !cells.isEmpty(); i++) {
			int cell = takeCell(cells);
			GuardianTrap trap = new GuardianTrap();
			trap.set(cell);
			trap.hide();
			level.setTrap(trap, cell);
			Level.set(cell, Terrain.SECRET_TRAP, level);
		}
	}

	private static ArrayList<Integer> legalCells(Level level, Room room) {
		ArrayList<Integer> cells = new ArrayList<>();
		if (room == null) return cells;
		for (Point point : room.charPlaceablePoints(level)) {
			addIfLegal(level, cells, level.pointToCell(point));
		}
		return cells;
	}

	private static ArrayList<Integer> legalCells(Level level, List<? extends Room> rooms) {
		ArrayList<Integer> cells = new ArrayList<>();
		HashSet<Integer> seen = new HashSet<>();
		for (Room room : rooms) {
			if (!(room instanceof StandardRoom || room instanceof ConnectionRoom)
					|| room.isEntrance() || room.isExit()) continue;
			for (Point point : room.charPlaceablePoints(level)) {
				int cell = level.pointToCell(point);
				if (seen.add(cell)) addIfLegal(level, cells, cell);
			}
		}
		Random.shuffle(cells);
		return cells;
	}

	private static void addIfLegal(Level level, ArrayList<Integer> cells, int cell) {
		if (cell < 0 || cell >= level.length()
				|| !level.passable[cell]
				|| level.pit[cell]
				|| level.getTransition(cell) != null
				|| level.findMob(cell) != null
				|| level.heaps.get(cell) != null
				|| level.traps.get(cell) != null
				|| level.plants.get(cell) != null
				|| level.map[cell] == Terrain.WATER) {
			return;
		}
		cells.add(cell);
	}

	private static int takeCell(ArrayList<Integer> cells) {
		return cells.remove(cells.size() - 1);
	}

	public static final class AntiMagicStatue extends ArmoredStatue {
		public AntiMagicStatue() {
		}

		@Override
		public void createWeapon(boolean useDecks) {
			super.createWeapon(useDecks);
			armor.inscribe(new AntiMagic());
		}
	}
}
