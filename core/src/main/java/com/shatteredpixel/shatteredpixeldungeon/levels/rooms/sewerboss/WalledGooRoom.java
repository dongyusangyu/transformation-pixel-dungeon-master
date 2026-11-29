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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WarriorBoss;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class WalledGooRoom extends GooBossRoom {
	
	@Override
	public void paint(Level level) {
		paintCore(this, () -> level.map, level::width, null,
				() -> Dungeon.seed, () -> Dungeon.generationVersion,
				() -> Painter.fillDiamond(level, this, 1, Terrain.EMPTY),
				() -> com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.PerimeterRoom.fillPerimiterPaths(level, this, Terrain.EMPTY_SP),
				level::pointToCell,
				() -> setupGooNest(level), (type, pos) -> {
			Mob mob = com.watabou.utils.Reflection.newInstance(type);
			mob.pos = pos;
			level.mobs.add(mob);
		});
	}

	public static void paint(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			int[] map, int width, java.util.Random generator, long seed, int generation,
			Runnable nest, java.util.function.BiConsumer<Class<? extends Mob>, Integer> boss) {
		paintCore(room, () -> map, () -> width, generator, () -> seed, () -> generation,
				() -> Painter.fillDiamond(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY),
				() -> com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.PerimeterRoom.fillPerimiterPaths(map, width, room, Terrain.EMPTY_SP),
				p -> p.x + p.y * width, nest, boss);
	}

	private static void paintCore(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			java.util.function.Supplier<int[]> map, java.util.function.IntSupplier width,
			java.util.Random generator, java.util.function.LongSupplier seed,
			java.util.function.IntSupplier generation, Runnable diamond, Runnable perimeter,
			java.util.function.ToIntFunction<com.watabou.utils.Point> cell, Runnable nest,
			java.util.function.BiConsumer<Class<? extends Mob>, Integer> boss) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
		java.util.function.Consumer<int[]> fill = a -> Painter.fill(map, width.getAsInt(), a[0], a[1], a[2], a[3], a[4]);
		java.util.function.BiConsumer<com.watabou.utils.Point, Integer> set = (p, tile) -> map.get()[cell.applyAsInt(p)] = tile;

		fill.accept(new int[]{room.left, room.top, room.width(), room.height(), Terrain.WALL});
		fill.accept(new int[]{room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY_SP});
		fill.accept(new int[]{room.left+2, room.top+2, room.width()-4, room.height()-4, Terrain.EMPTY});

		int pillarW = (room.width()-6)/2;
		int pillarH = (room.height()-6)/2;
		
		fill.accept(new int[]{room.left+2, room.top+2, pillarW, 1, Terrain.WALL});
		fill.accept(new int[]{room.left+2, room.top+2, 1, pillarH, Terrain.WALL});
		
		fill.accept(new int[]{room.left+2, room.bottom-2, pillarW, 1, Terrain.WALL});
		fill.accept(new int[]{room.left+2, room.bottom-1-pillarH, 1, pillarH, Terrain.WALL});
		
		fill.accept(new int[]{room.right-1-pillarW, room.top+2, pillarW, 1, Terrain.WALL});
		fill.accept(new int[]{room.right-2, room.top+2, 1, pillarH, Terrain.WALL});
		
		fill.accept(new int[]{room.right-1-pillarW, room.bottom-2, pillarW, 1, Terrain.WALL});
		fill.accept(new int[]{room.right-2, room.bottom-1-pillarH, 1, pillarH, Terrain.WALL});
		
		for (Door door : room.connected.values()) {
			door.set(Door.Type.REGULAR);
		}
		
		fill.accept(new int[]{room.left + room.width()/2 - 1, room.top + room.height()/2 - 2, 2 + room.width()%2, 4 + room.height()%2, Terrain.WATER});
		fill.accept(new int[]{room.left + room.width()/2 - 2, room.top + room.height()/2 - 1, 4 + room.width()%2, 2 + room.height()%2, Terrain.WATER});
		

		nest.run();
		int choice;
		if (generation.getAsInt() >= 5) choice = Random.seeded(seed.getAsLong()).nextInt(2);
		else {
			Random.pushGenerator(seed.getAsLong());
			choice = Random.Int(2);
		}
		boss.accept(choice == 0 ? Goo.class : WarriorBoss.class, cell.applyAsInt(room.center()));
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}
	
	@Override
	public boolean canPlaceWater(Point p) {
		return false;
	}
}
