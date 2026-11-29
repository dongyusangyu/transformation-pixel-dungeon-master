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

import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.BurningTrap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class BurnedRoom extends PatchRoom {
	

	@Override
	protected float fill() {
		//past 8x8 each point of width/height decreases fill by 3%
		// e.g. a 14x14 burned room has a fill of 54%
		return patchFill(this);
	}

	private static float patchFill(Room room) {
		return Math.min(1f, 1.48f - (room.width()+room.height())*0.03f);
	}

	/** Water, grass, and trap placement all exclude the same retained patch. */
	static boolean canPlace(Room room, Point point, boolean[] patch) {
		if (!room.inside(point)) return true;
		int index = room instanceof BurnedRoom
				? ((BurnedRoom)room).xyToPatchCoords(point.x, point.y)
				: point.x-room.left-1 + (point.y-room.top-1)*(room.width()-2);
		return !patch[index];
	}

	@Override
	protected int clustering() {
		return 2;
	}

	@Override
	protected boolean ensurePath() {
		return false;
	}

	@Override
	protected boolean cleanEdges() {
		return false;
	}

	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, null, () -> setupPatch(level),
				(x, y) -> patch[xyToPatchCoords(x, y)], TrapMechanism::revealHiddenTrapChance,
				(trap, cell) -> level.setTrap(trap, cell));
	}

	public static void paint(Room room, int[] map, int width, java.util.Random source,
			java.util.function.Supplier<Float> revealChance,
			java.util.function.ObjIntConsumer<BurningTrap> setTrap) {
		StandardRoom standard = (StandardRoom)room;
		BurnedRoom live = room instanceof BurnedRoom ? (BurnedRoom)room : null;
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paint(room, () -> map, () -> width, source,
					() -> PatchRoom.setupPatch(room, width, source,
							() -> live == null ? patchFill(room) : live.fill(),
							() -> live == null ? 2 : live.clustering(),
							() -> live != null && live.ensurePath(), value -> {
								standard.burnedPatch = value;
								if (live != null) live.patch = value;
							}, () -> live != null && live.cleanEdges(),
							() -> { if (live != null) live.cleanDiagonalEdges(); }),
					(x, y) -> (live == null ? standard.burnedPatch : live.patch)[live == null
							? x-room.left-1 + (y-room.top-1)*(room.width()-2)
							: live.xyToPatchCoords(x, y)], revealChance, setTrap);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	public static void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.Random source, Runnable setupPatch,
			java.util.function.BiPredicate<Integer, Integer> patch,
			java.util.function.Supplier<Float> revealChance,
			java.util.function.ObjIntConsumer<BurningTrap> setTrap) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
		
		setupPatch.run();

		float revealedChance = revealChance.get();
		float revealInc = 0;
		for (int i=room.top + 1; i < room.bottom; i++) {
			for (int j=room.left + 1; j < room.right; j++) {
				if (!patch.test(j, i))
					continue;
				int cell = i * width.getAsInt() + j;
				int t;
				switch (Random.Int(5, source)) {
					case 0: default:
						t = Terrain.EMPTY;
						break;
					case 1:
						t = Terrain.EMBERS;
						break;
					case 2:
						t = Terrain.TRAP;
						setTrap.accept((BurningTrap)new BurningTrap().reveal(), cell);
						break;
					case 3:
						revealInc += revealedChance;
						if (revealInc >= 1){
							t = Terrain.TRAP;
							setTrap.accept((BurningTrap)new BurningTrap().reveal(), cell);
							revealInc--;
						} else {
							t = Terrain.SECRET_TRAP;
							setTrap.accept((BurningTrap)new BurningTrap().hide(), cell);
						}
						break;
					case 4:
						t = Terrain.INACTIVE_TRAP;
						BurningTrap trap = new BurningTrap();
						trap.reveal().active = false;
						setTrap.accept(trap, cell);
						break;
				}
				map.get()[cell] = t;
			}
		}
	}
	
	@Override
	public boolean canPlaceWater(Point p) {
		return !inside(p) || !patch[xyToPatchCoords(p.x, p.y)];
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return !inside(p) || !patch[xyToPatchCoords(p.x, p.y)];
	}

	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		return !inside(p) || !patch[xyToPatchCoords(p.x, p.y)];
	}
	
}
