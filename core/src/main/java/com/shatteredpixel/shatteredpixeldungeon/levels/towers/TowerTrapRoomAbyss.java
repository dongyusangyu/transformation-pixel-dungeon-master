package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public final class TowerTrapRoomAbyss {

	private static final int MAX_LAYOUT_ATTEMPTS = 64;
	// Eight steps each way leave four turns for the chest, pickup and landing.
	private static final int MAX_FLIGHT_STEPS = 8;
	private static final float TRAP_DENSITY = 0.4f;

	private TowerTrapRoomAbyss() {
	}

	/** Picks visible mine positions in a 6–8 tile trap room with an opposite-side prize. */
	public static int[] trapCells(Room room, Point entrance, int prizeCell, int mapWidth) {
		int width = room.width();
		int height = room.height();
		int entranceX = entrance.x - room.left;
		int entranceY = entrance.y - room.top;
		int prizeX = prizeCell % mapWidth - room.left;
		int prizeY = prizeCell / mapWidth - room.top;
		int entranceIndex = entranceX + entranceY * width;
		int prizeIndex = prizeX + prizeY * width;
		boolean[] flight = new boolean[width * height];
		flight[entranceIndex] = true;
		ArrayList<Integer> possibleMines = new ArrayList<>();
		for (int y = 1; y < height - 1; y++) {
			for (int x = 1; x < width - 1; x++) {
				int cell = x + y * width;
				flight[cell] = true;
				if (distance(x - entranceX, y - entranceY) > 1 && distance(x - prizeX, y - prizeY) > 1) {
					possibleMines.add(cell);
				}
			}
		}

		int dx = prizeX - entranceX;
		int dy = prizeY - entranceY;
		int directDistance = distance(dx, dy);
		ArrayList<Integer> straightFlight = new ArrayList<>();
		for (int step = 1; step < directDistance; step++) {
			int x = entranceX + lineOffset(dx, step, directDistance);
			int y = entranceY + lineOffset(dy, step, directDistance);
			int cell = x + y * width;
			if (possibleMines.contains(cell)) straightFlight.add(cell);
		}

		java.util.Random random = Random.seeded(Random.Long());
		int[] distances = new int[flight.length];
		int[] queue = new int[flight.length];
		int[] fallback = null;
		int preferredDistance = directDistance + (Math.min(width, height) >= 7 ? 1 : 0);
		for (int attempt = 0; attempt < MAX_LAYOUT_ATTEMPTS; attempt++) {
			boolean[] safe = flight.clone();
			for (int cell : possibleMines) {
				if (random.nextFloat() < TRAP_DENSITY) safe[cell] = false;
			}
			int blocker = straightFlight.get(random.nextInt(straightFlight.size()));
			safe[blocker] = false;
			PathFinder.buildDistanceMap(prizeIndex, safe, width, distances, queue, MAX_FLIGHT_STEPS);
			int steps = distances[entranceIndex];
			if (steps > MAX_FLIGHT_STEPS) continue;
			if (steps >= preferredDistance) return mapCells(room, mapWidth, possibleMines, safe);
			if (fallback == null) fallback = mapCells(room, mapWidth, possibleMines, safe);
		}
		if (fallback != null) return fallback;

		// Every supported room has room to go around one mine on the straight flight.
		int blocker = straightFlight.get(random.nextInt(straightFlight.size()));
		return new int[]{mapCell(room, mapWidth, blocker)};
	}

	private static int lineOffset(int difference, int step, int length) {
		return Integer.signum(difference) * ((Math.abs(difference) * step + length / 2) / length);
	}

	private static int distance(int dx, int dy) {
		return Math.max(Math.abs(dx), Math.abs(dy));
	}

	private static int[] mapCells(Room room, int mapWidth, ArrayList<Integer> possibleMines, boolean[] safe) {
		int[] mines = new int[possibleMines.size()];
		int count = 0;
		for (int local : possibleMines) {
			if (!safe[local]) mines[count++] = mapCell(room, mapWidth, local);
		}
		return Arrays.copyOf(mines, count);
	}

	private static int mapCell(Room room, int mapWidth, int local) {
		return room.left + local % room.width() + (room.top + local / room.width()) * mapWidth;
	}
}
