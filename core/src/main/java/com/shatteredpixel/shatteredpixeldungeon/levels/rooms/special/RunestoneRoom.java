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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class RunestoneRoom extends SpecialRoom {
	
	@Override
	public int minWidth() { return 6; }
	
	@Override
	public int minHeight() {
		return 6;
	}
	
	@Override
	public void paint( Level level) {
		RunestoneRoom.<Item>paint(this, level.map, level.width(), null, () -> {
			if (level.contentBuild != null) return level.contentBuild.take(this, 0,
					level.contentBuild.source(this).rewards.size() - 1);
			java.util.Random source = level.itemGenerationRandom();
			if (source == null) return null;
			Generator.State state = Generator.snapshot();
			List<Item> rewards = GenerationPlan.roomRewards(RunestoneRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			Generator.restore(state);
			return rewards;
		}, () -> Random.NormalIntRange(2, 3, level.itemGenerationRandom()), i -> prize(level),
				pos -> level.heaps.get(pos) != null, (item, pos) -> level.drop(item, pos),
				() -> level.addItemToSpawn(level.contentBuild == null ? new IronKey(Dungeon.depth)
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)));
	}

	/** Batch preparation follows geometry; fallback rewards follow each accepted landing. */
	public static <T> void paint(Room room, int[] map, int width, java.util.Random common,
			Supplier<List<T>> preparedRewards, IntSupplier legacyCount, IntFunction<T> legacyReward,
			IntPredicate occupied, BiConsumer<T, Integer> drop, Runnable supply) {
		java.util.Random previous = common == null ? null : room.swapLayoutRandom(common);
		try {
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left + 1, room.top + 1, room.width() - 2, room.height() - 2, Terrain.CHASM);
			Painter.drawInside(map, width, room, entrance(room), 2, Terrain.EMPTY_SP);
			Painter.fill(map, width, room.left + 2, room.top + 2, room.width() - 4, room.height() - 4, Terrain.EMPTY);
			List<T> rewards = preparedRewards == null ? null : preparedRewards.get();
			int n = rewards == null ? legacyCount.getAsInt() : rewards.size();
			for (int i = 0; i < n; i++) {
				int pos;
				do {
					Point point = room.random();
					pos = point.x + point.y * width;
				} while (map[pos] != Terrain.EMPTY || occupied.test(pos));
				drop.accept(rewards == null ? legacyReward.apply(i) : rewards.get(i), pos);
			}
			entrance(room).set(Door.Type.LOCKED);
			supply.run();
		} finally {
			if (common != null) room.swapLayoutRandom(previous);
		}
	}

	private static Door entrance(Room room) {
		return room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
				: room.connected.values().iterator().next();
	}
	
	private static Item prize( Level level ) {
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			java.util.Random source = level.itemGenerationRandom();
			Generator.State state = source == null ? null : Generator.snapshot();
			Item reward = GenerationPlan.roomPrize(RunestoneRoom.class, GenerationPlan.Context.capture(),
					level::findPrizeItem, GenerationPlan.Drop::create, state, source);
			if (state != null) Generator.restore(state);
			return reward;
		}

		Item prize = level.findPrizeItem( TrinketCatalyst.class );
		if (prize == null){
			prize = level.findPrizeItem( Runestone.class );
			if (prize == null) {
				prize = Generator.random( Generator.Category.STONE );
			}
		}
		
		return prize;
	}
}
