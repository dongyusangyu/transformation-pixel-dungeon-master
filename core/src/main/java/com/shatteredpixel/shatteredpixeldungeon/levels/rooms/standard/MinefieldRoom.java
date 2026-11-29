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
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ExplosiveTrap;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class MinefieldRoom extends StandardRoom {


	@Override
	public void paint(Level level) {
		paint(this, () -> level.map, level::width, level::pointToCell,
				() -> PathFinder.NEIGHBOURS8, null, () -> sizeCat,
				TrapMechanism::revealHiddenTrapChance, pos -> level.traps.get(pos) != null,
				(trap, pos) -> level.setTrap(trap, pos));
	}

	public static void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.Random source,
			java.util.function.Supplier<SizeCategory> size,
			java.util.function.Supplier<Float> revealChance, java.util.function.IntPredicate occupied,
			java.util.function.ObjIntConsumer<ExplosiveTrap> setTrap) {
		paint(room, map, width, point -> point.x + point.y * width.getAsInt(), () -> {
			int w = width.getAsInt();
			return new int[]{-w-1, -w, -w+1, -1, 1, w-1, w, w+1};
		}, source, size, revealChance, occupied, setTrap);
	}

	private static void paint(Room room, java.util.function.Supplier<int[]> map,
			java.util.function.IntSupplier width, java.util.function.ToIntFunction<Point> cell,
			java.util.function.Supplier<int[]> neighbours, java.util.Random source,
			java.util.function.Supplier<SizeCategory> size, java.util.function.Supplier<Float> revealChance,
			java.util.function.IntPredicate occupied, java.util.function.ObjIntConsumer<ExplosiveTrap> setTrap) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}

		int mines = (int)Math.round(Math.sqrt(room.square()));

		switch (size.get()){
			case NORMAL:
				mines -= 3;
				break;
			case LARGE:
				mines += 3;
				break;
			case GIANT:
				mines += 9;
				break;
		}

		float revealedChance = revealChance.get();
		float revealInc = 0;
		for (int i = 0; i < mines; i++ ){
			int pos;
			do {
				Point point = room.random(1);
				pos = cell.applyAsInt(point);
			} while (occupied.test(pos));

			//randomly places some embers around the mines
			for (int j = 0; j < 8; j ++){
				int c = neighbours.get()[Random.Int(8, source)];
				if (!occupied.test(pos+c) && map.get()[pos+c] == Terrain.EMPTY){
					map.get()[pos+c] = Terrain.EMBERS;
				}
			}

			revealInc += revealedChance;
			if (revealInc >= 1) {
				map.get()[pos] = Terrain.TRAP;
				setTrap.accept((ExplosiveTrap)new ExplosiveTrap().reveal(), pos);
				revealInc--;
			} else {
				map.get()[pos] = Terrain.SECRET_TRAP;
				setTrap.accept((ExplosiveTrap)new ExplosiveTrap().hide(), pos);
			}

		}
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}
}
