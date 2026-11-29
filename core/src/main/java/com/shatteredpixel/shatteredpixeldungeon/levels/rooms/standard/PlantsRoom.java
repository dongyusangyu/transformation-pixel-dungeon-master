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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.function.IntPredicate;
import java.util.function.IntConsumer;
import java.util.ArrayList;
import java.util.List;

public class PlantsRoom extends StandardRoom {
	
	
	
	
	@Override
	public void paint(Level level) {
		if (level.contentBuild != null) {
			List<Item> seeds = level.contentBuild.take(this);
			List<Integer> cells = new ArrayList<>();
			paint(this, level.map, level.width(), null, cells::add);
			// Geometry suggests the usual pattern, but cannot trim or expand the planned inventory.
			for (int y = top + 1; cells.size() < seeds.size() && y < bottom; y++) {
				for (int x = left + 1; cells.size() < seeds.size() && x < right; x++) {
					// Cave decoration can fill the four interior corners after planting.
					if ((x == left + 1 || x == right - 1) && (y == top + 1 || y == bottom - 1)) continue;
					int cell = x + y * level.width();
					int flags = Terrain.flags[level.map[cell]];
					if ((flags & Terrain.PASSABLE) != 0 && (flags & (Terrain.SOLID | Terrain.PIT)) == 0
							&& !cells.contains(cell) && level.plants.get(cell) == null) {
						cells.add(cell);
					}
				}
			}
			if (cells.size() < seeds.size()) throw new IllegalStateException("Insufficient planned plant capacity");
			for (int i = 0; i < seeds.size(); i++) {
				level.plant((Plant.Seed) seeds.get(i), cells.get(i));
			}
			return;
		}
		paint(this, level.map, level.width(), null, cell -> level.plant(randomSeed(level), cell));
	}

	public static void paint(Room room, int[] map, int width, java.util.Random generator, IntConsumer plant) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			paintContent(room, map, width, generator, plant);
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintContent(Room room, int[] map, int width, java.util.Random generator, IntConsumer plant) {
		Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.GRASS);
		Painter.fill(map, width, room.left+2, room.top+2, room.width()-4, room.height()-4, Terrain.HIGH_GRASS);
		
		if (Math.min(room.width(), room.height()) >= 7){
			Painter.fill(map, width, room.left+3, room.top+3, room.width()-6, room.height()-6, Terrain.GRASS);
		}
		
		Point center = room.center();
		
		//place at least 2 plants for rooms with at least 9 in one dimensions
		if (Math.max(room.width(), room.height()) >= 9){
			
			//place 4 plants for very large rooms
			if (Math.min(room.width(), room.height()) >= 11) {
				Painter.drawLine(map, width, new Point(room.left+2, center.y), new Point(room.right-2, center.y), Terrain.HIGH_GRASS);
				Painter.drawLine(map, width, new Point(center.x, room.top+2), new Point(center.x, room.bottom-2), Terrain.HIGH_GRASS);
				plant.accept(center.x-1 + (center.y-1)*width);
				plant.accept(center.x+1 + (center.y-1)*width);
				plant.accept(center.x-1 + (center.y+1)*width);
				plant.accept(center.x+1 + (center.y+1)*width);
			
			//place 2 plants otherwise
			//left/right
			} else if (room.width() > room.height() || (room.width() == room.height() && Random.Int(2, generator) == 0)){
				Painter.drawLine(map, width, new Point(center.x, room.top+2), new Point(center.x, room.bottom-2), Terrain.HIGH_GRASS);
				plant.accept(center.x-1 + center.y*width);
				plant.accept(center.x+1 + center.y*width);
			
			//top/bottom
			} else {
				Painter.drawLine(map, width, new Point(room.left+2, center.y), new Point(room.right-2, center.y), Terrain.HIGH_GRASS);
				plant.accept(center.x + (center.y-1)*width);
				plant.accept(center.x + (center.y+1)*width);
			
			}
			
		//place just one plant for smaller sized rooms
		} else {
			plant.accept(center.x + center.y*width);
		}
		
		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
		}
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return super.canPlaceItem(p, l) && canPlaceItem(this, p, l.width(), cell -> l.plants.get(cell) != null);
	}

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return super.canPlaceCharacter(p, l) && canPlaceCharacter(this, p, l.width(), cell -> l.plants.get(cell) != null);
	}

	public static boolean canPlaceItem(Room room, Point p, int width, IntPredicate plantPresent) {
		return room.inside(p) && !plantPresent.test(p.x + p.y * width);
	}

	public static boolean canPlaceCharacter(Room room, Point p, int width, IntPredicate plantPresent) {
		return canPlaceItem(room, p, width, plantPresent);
	}

	private static Plant.Seed randomSeed(Level level){
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			return (Plant.Seed) plannedPrize(level, GenerationPlan.Context.capture(), ignored -> null);
		}
		Plant.Seed result;
		do {
			result = (Plant.Seed) Generator.randomUsingDefaults(Generator.Category.SEED);
		} while (result instanceof Firebloom.Seed);
		return result;
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(PlantsRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
