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

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

public class RitualRoom extends PatchRoom {




	@Override
	protected float fill() {
		//fill scales from ~30% at 4x4, to ~60% at 18x18
		// normal   ~30% to ~40%
		// large    ~40% to ~50%
		// giant    ~50% to ~60%
		// however,  the inner 7x7 is overridden, so overall fill is much lower
		int scale = Math.min(width()*height(), 18*18);
		return 0.30f + scale/1024f;
	}

	@Override
	protected int clustering() {
		return 0;
	}

	@Override
	protected boolean ensurePath() {
		return connected.size() > 0;
	}

	@Override
	protected boolean cleanEdges() {
		return true;
	}

	@Override
	public void paint(Level level) {
		paintGeometry(this, () -> level.map, level::width, () -> {
			setupPatch(level);
			fillPatch(level, Terrain.REGION_DECO);
		}, p -> placeloot(level, p));
	}

	public void paint(int[] map, int width, java.util.Random source, java.util.function.Consumer<Point> loot) {
		java.util.Random previous = source == null ? null : swapLayoutRandom(source);
		try {
			paintGeometry(this, () -> map, () -> width, () -> {
				setupPatch(width, map.length / width, source);
				fillPatch(map, width, Terrain.REGION_DECO);
			}, loot);
		} finally {
			if (source != null) swapLayoutRandom(previous);
		}
	}

	public static void paint(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			int[] map, int width, java.util.Random source, java.util.function.Consumer<Point> loot) {
		if (room instanceof RitualRoom) {
			((RitualRoom) room).paint(map, width, source, loot);
			return;
		}
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintGeometry(room, () -> map, () -> width, () -> {
				boolean[][] mask = new boolean[1][];
				setupPatch(room, width, source,
						() -> .30f + Math.min(room.width()*room.height(), 18*18)/1024f,
						() -> 0, () -> !room.connected.isEmpty(), value -> mask[0] = value,
						() -> true, () -> cleanDiagonalEdges(mask[0], room.width()-2));
				for (int y = room.top+1; y < room.bottom; y++)
					for (int x = room.left+1; x < room.right; x++)
						if (mask[0][x-room.left-1+(y-room.top-1)*(room.width()-2)])
							map[x+y*width] = Terrain.REGION_DECO;
			}, loot);
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintGeometry(com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room,
			java.util.function.Supplier<int[]> map, java.util.function.IntSupplier width,
			Runnable patch, java.util.function.Consumer<Point> loot) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.EMPTY);

		Point c = room.center();

		patch.run();

		StandardBridgeRoom.fill(map, width, c.x - 3, c.y - 3, 7, 7, Terrain.EMPTY);

		map.get()[(c.x-2)+(c.y-1)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x-1)+(c.y-2)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x+2)+(c.y-1)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x+1)+(c.y-2)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x-2)+(c.y+1)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x-1)+(c.y+2)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x+2)+(c.y+1)*width.getAsInt()] = Terrain.STATUE;
		map.get()[(c.x+1)+(c.y+2)*width.getAsInt()] = Terrain.STATUE;
		StandardBridgeRoom.fill(map, width, c.x-1, c.y-1, 3, 3, Terrain.EMBERS);
		map.get()[c.x+c.y*width.getAsInt()] = Terrain.PEDESTAL;

		loot.accept(c);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	protected void placeloot(Level level, Point p){
		if (level.contentBuild != null) {
			for (Item item : level.contentBuild.take(this)) {
				level.drop(item, level.pointToCell(p));
			}
			return;
		}
		Item prize;
		if (com.shatteredpixel.shatteredpixeldungeon.Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			prize = plannedPrize(level, GenerationPlan.Context.capture(), level::findPrizeItem);
		} else {
			prize = Random.Int(2) == 0 ? level.findPrizeItem() : null;
		}

		if (prize == null){
			prize = Generator.random( Random.oneOf(Generator.Category.POTION, Generator.Category.SCROLL));
		}

		level.drop(prize, level.pointToCell(p));
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(RitualRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
