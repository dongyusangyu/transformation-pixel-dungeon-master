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

import java.util.function.IntConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.function.IntSupplier;

public class StudyRoom extends StandardRoom {
	
	
	
	
	@Override
	public void paint(Level level) {
		paintStudy(this, () -> level.map, level::width, center -> {
			if (level.contentBuild != null) {
				for (Item item : level.contentBuild.take(this)) {
					level.drop(item, level.pointToCell(center));
				}
				return;
			}
			Item prize;
			if (com.shatteredpixel.shatteredpixeldungeon.Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
				prize = plannedPrize(level, GenerationPlan.Context.capture(),
						type -> type == null ? level.findPrizeItem() : level.findPrizeItem(type));
			} else {
				prize = (Random.Int(2) == 0) ? level.findPrizeItem() : null;
			}

			if (prize != null) {
				level.drop(prize, center.x + center.y * level.width());
			} else {
				level.drop(Generator.random(Random.oneOf(
						Generator.Category.POTION,
						Generator.Category.SCROLL)), center.x + center.y * level.width());
			}
		});
	}

	public void paint(int[] map, int width, java.util.Random source, IntConsumer prize) {
		paint(this, map, width, source, prize);
	}

	public static void paint(StandardRoom room, int[] map, int width, java.util.Random source, IntConsumer prize) {
		java.util.Random previous = source == null ? null : room.swapLayoutRandom(source);
		try {
			paintStudy(room, () -> map, () -> width, center -> prize.accept(center.x + center.y * width));
		} finally {
			if (source != null) room.swapLayoutRandom(previous);
		}
	}

	private static void paintStudy(StandardRoom room, Supplier<int[]> map, IntSupplier width, Consumer<Point> prize) {
		StandardBridgeRoom.fill(map, width, room, 0, Terrain.WALL);
		StandardBridgeRoom.fill(map, width, room, 1, Terrain.BOOKSHELF);
		StandardBridgeRoom.fill(map, width, room, 2, Terrain.EMPTY_SP);
		
		for (Door door : room.connected.values()) {
			StandardBridgeRoom.drawInside(room, door,
					(point, terrain) -> StandardBridgeRoom.set(map, width, point, terrain), Terrain.EMPTY_SP);
			door.set( Door.Type.REGULAR );
		}
		
		//TODO add support for giant size as well?
		if (room.sizeCat == SizeCategory.LARGE){
			int pillarW = (room.width()-7)/2;
			int pillarH = (room.height()-7)/2;
			
			StandardBridgeRoom.fill(map, width, room.left+3, room.top+3, pillarW, 1, Terrain.BOOKSHELF);
			StandardBridgeRoom.fill(map, width, room.left+3, room.top+3, 1, pillarH, Terrain.BOOKSHELF);
			
			StandardBridgeRoom.fill(map, width, room.left+3, room.bottom-2-1, pillarW, 1, Terrain.BOOKSHELF);
			StandardBridgeRoom.fill(map, width, room.left+3, room.bottom-2-pillarH, 1, pillarH, Terrain.BOOKSHELF);
			
			StandardBridgeRoom.fill(map, width, room.right-2-pillarW, room.top+3, pillarW, 1, Terrain.BOOKSHELF);
			StandardBridgeRoom.fill(map, width, room.right-2-1, room.top+3, 1, pillarH, Terrain.BOOKSHELF);
			
			StandardBridgeRoom.fill(map, width, room.right-2-pillarW, room.bottom-2-1, pillarW, 1, Terrain.BOOKSHELF);
			StandardBridgeRoom.fill(map, width, room.right-2-1, room.bottom-2-pillarH, 1, pillarH, Terrain.BOOKSHELF);
		}
		
		Point center = room.center();
		StandardBridgeRoom.set(map, width, center, Terrain.PEDESTAL);
		prize.accept(center);
	}

	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(StudyRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
