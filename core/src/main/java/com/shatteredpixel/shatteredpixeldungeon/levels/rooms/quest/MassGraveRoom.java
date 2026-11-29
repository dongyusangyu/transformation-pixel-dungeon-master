/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentObjectives;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.Supplier;

public class MassGraveRoom extends SpecialRoom {

	public void paint(Level level){
		paint(this, level.map, level.width(), null,
				() -> level.addItemToSpawn(level.contentBuild == null ? new PotionOfLiquidFlame()
						: level.contentBuild.takeOne(this, level.contentBuild.source(this).rewards.size() - 1)),
				pos -> level.findMob(pos) != null,
				pos -> {
					Skeleton skeleton = new Skeleton();
					skeleton.pos = pos;
					level.mobs.add(skeleton);
				}, () -> {
					ArrayList<Item> items = new ArrayList<>();
					if (level.contentBuild != null) {
						items.addAll(level.contentBuild.take(this));
						for (ContentPlan.Source source : level.contentBuild.floor.sources) {
							if (source.kind == ContentPlan.Kind.OBJECTIVE
									&& source.carrier == MassGraveRoom.class
									&& source.objective.trigger == ContentObjectives.Trigger.OPEN_REMAINS) {
								items.addAll(level.contentBuild.take(source));
							}
						}
						return items;
					}
					if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
						for (GenerationPlan.Drop reward : plannedRewards(level)) items.add(reward.create());
					} else {
						//100% corpse dust, 2x100% 1 coin, 2x30% coins, 1x60% random item, 1x30% armor
						items.add(new CorpseDust());
						items.add(new Gold(1));
						items.add(new Gold(1));
						if (Random.Float() <= 0.3f) items.add(new Gold());
						if (Random.Float() <= 0.3f) items.add(new Gold());
						if (Random.Float() <= 0.6f) items.add(Generator.random());
						if (Random.Float() <= 0.3f) items.add(Generator.randomArmor());
					}
					return items;
				}, pos -> level.heaps.get(pos) != null, (item, pos) -> {
					Heap heap = level.drop(item, pos);
					heap.setHauntedIfCursed();
					heap.type = Heap.Type.SKELETON;
				});

		MassGraveDeco b = new MassGraveDeco();
		b.setRect(left+1, top, width()-2, height()-1);
		level.customTiles.add(b);

		StatueRaised statue = new StatueRaised();
		statue.setRect(left+3, top+2, 1, 1);
		level.customTerrain.add(statue);

		statue = new StatueRaised();
		statue.setRect(right-3, top+2, 1, 1);
		level.customTerrain.add(statue);

	}

	public static <T> void paint(Room room, int[] map, int width, java.util.Random generator,
			Runnable addFlamePotion, IntPredicate mobOccupied, IntConsumer spawnSkeleton,
			Supplier<List<T>> rewards, IntPredicate heapOccupied, BiConsumer<T, Integer> drop) {
		java.util.Random previous = generator == null ? null : room.swapLayoutRandom(generator);
		try {
			Door entrance = room instanceof SpecialRoom ? ((SpecialRoom) room).entrance()
					: room.connected.values().iterator().next();
			entrance.set(Door.Type.BARRICADE);
			addFlamePotion.run();
			Painter.fill(map, width, room.left, room.top, room.width(), room.height(), Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.CUSTOM_DECO_EMPTY);
			Painter.fill(map, width, room.left+1, room.top+1, 3, 1, Terrain.WALL);
			Painter.fill(map, width, room.left+1, room.top+2, 2, 1, Terrain.WALL);
			Painter.fill(map, width, room.right-3, room.top+1, 3, 1, Terrain.WALL);
			Painter.fill(map, width, room.right-2, room.top+2, 2, 1, Terrain.WALL);
			Painter.fill(map, width, room.left+5, room.top, 1, 1, Terrain.WALL_DECO);
			Painter.fill(map, width, room.left+3, room.top+2, 1, 1, Terrain.STATUE);
			Painter.fill(map, width, room.right-3, room.top+2, 1, 1, Terrain.STATUE);

			// The condition deliberately draws again on every iteration, including termination.
			for (int i = 0; i <= Random.Int(2, generator); i++) {
				int pos;
				Point p;
				do {
					p = room.random(1);
					if (p.y <= room.top+2) p.x = Random.Int(room.left+4, room.right-3, generator);
					pos = p.x + p.y * width;
				} while (p.y > room.top+3 || mobOccupied.test(pos));
				spawnSkeleton.accept(pos);
			}

			for (T item : rewards.get()) {
				int pos;
				Point p;
				do {
					p = room.random(1);
					if (p.y <= room.top+2) p.x = Random.Int(room.left+4, room.right-3, generator);
					pos = p.x + p.y * width;
				} while (p.y > room.top+5 || heapOccupied.test(pos));
				drop.accept(item, pos);
			}
		} finally {
			if (generator != null) room.swapLayoutRandom(previous);
		}
	}

	// for pre-v4.0 saves, which still use the old room layout
	public static class Bones extends CustomTilemap {

		private static final int WALL_OVERLAP   = 3;
		private static final int FLOOR          = 7;

		{
			texture = Assets.Environment.PRISON_QUEST;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				if (i < tileW)  data[i] = WALL_OVERLAP;
				else            data[i] = FLOOR;
			}
			v.map( data, tileW );
			return v;
		}

		@Override
		public Image image(int tileX, int tileY) {
			if (tileY == 0) return null;
			else            return super.image(tileX, tileY);
		}

		@Override
		public String name(int tileX, int tileY) {
			return Messages.get(this, "name");
		}

		@Override
		public String desc(int tileX, int tileY) {
			return Messages.get(this, "desc");
		}
	}

	public static class MassGraveDeco extends CustomTilemap {

		{
			texture = Assets.Environment.PRISON_QUEST_SPD40;

			tileW = 9;
			tileH = 9;
		}

		private static final byte[] render = new byte[]{
				0, 0, 0, 1, 1, 1, 0, 0, 0,
				0, 0, 1, 1, 1, 1, 1, 0, 0,
				1, 1, 1, 1, 1, 1, 1, 1, 1,
				1, 1, 1, 1, 1, 1, 1, 1, 1,
				1, 1, 1, 1, 1, 1, 1, 1, 1,
				1, 1, 1, 1, 1, 1, 1, 1, 1,
				1, 1, 1, 1, 1, 1, 1, 1, 1,
				1, 1, 1, 0, 0, 0, 1, 1, 1,
				1, 1, 0, 0, 0, 0, 0, 1, 1
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(tileData(), tileW);
			return v;
		}

		public int[] tileData() {
			int[] data = mapSimpleImage( 5, 0, 256);
			for (int i = 0; i < data.length; i++){
				if (render[i] == 0) data[i] = -1;
			}
			return applyTerrainEdits(data);
		}

		@Override
		public String name(int tileX, int tileY) {
			if (!isTileErased(tileX, tileY) && render[tileX + tileY*tileW] == 1) {
				return Messages.get(this, "name");
			} else {
				return super.name(tileX, tileY);
			}
		}

		@Override
		public String desc(int tileX, int tileY) {
			if (!isTileErased(tileX, tileY) && render[tileX + tileY*tileW] == 1) {
				return Messages.get(this, "desc");
			} else {
				return super.desc(tileX, tileY);
			}
		}

	}

	public static class StatueRaised extends CustomTilemap {

		{
			texture = Assets.Environment.PRISON_QUEST_SPD40;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			Arrays.fill(data,4); //constant for statues in tilesheet
			v.map(data, tileW);
			return v;
		}
	}

	private static java.util.List<GenerationPlan.Drop> plannedRewards(Level level) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		java.util.List<GenerationPlan.Drop> result = GenerationPlan.roomRewards(MassGraveRoom.class, GenerationPlan.Context.capture(), Dungeon.challenges, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
