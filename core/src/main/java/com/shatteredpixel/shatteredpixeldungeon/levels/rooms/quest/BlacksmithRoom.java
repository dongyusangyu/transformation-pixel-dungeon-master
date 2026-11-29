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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class BlacksmithRoom extends StandardRoom {

	// Loaded legacy rooms keep their original placement rules as well as their saved map.
	private boolean modernLayout = true;

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("spd40_layout", modernLayout);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		modernLayout = bundle.getBoolean("spd40_layout");
	}
	


	public void paint(Level level ) {
		modernLayout = true;
		Blacksmith[] npc = new Blacksmith[1];
		paint(this, () -> level.map, level::width, () -> Random.Int(2), cell -> {
			npc[0] = new Blacksmith();
			npc[0].pos = cell;
			level.mobs.add(npc[0]);
		}, new Supplier<Item>() {
			private int plannedIndex;
			private boolean initialized;
			private GenerationPlan.Context context;
			@Override public Item get() {
				if (level.contentBuild != null) return level.contentBuild.takeOne(BlacksmithRoom.this, plannedIndex++);
				if (!initialized) {
					context = Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION
							? GenerationPlan.Context.capture() : null;
					initialized = true;
				}
				return context == null
						? Generator.random(Random.oneOf(Generator.Category.ARMOR,
						Generator.Category.WEAPON, Generator.Category.MISSILE))
						: plannedPrize(level, context, ignored -> null);
			}
		}, level::drop, cell -> level.transitions.add(new LevelTransition(level,
				cell, LevelTransition.Type.BRANCH_EXIT, Dungeon.depth,
				Dungeon.branch + 1, LevelTransition.Type.BRANCH_ENTRANCE)), cell -> {
			CustomTilemap vis = new ModernQuestEntrance();
			vis.pos(cell, level);
			level.customTiles.add(vis);
		});

		CustomTilemap vis = new SmithyVisuals();
		vis.setRect(left+2, top+2, width()-4, height()-4);
		level.customTiles.add(vis);

		FurnaceOverhang furnace = new FurnaceOverhang();
		Point p = level.cellToPoint(npc[0].pos);
		furnace.setRect(p.x-1, p.y-2, 1, 1);
		level.customWalls.add(furnace);
	}

	public static <T> void paint(Room room, int[] map, int width, java.util.Random random,
			IntConsumer spawnNpc, Supplier<T> reward, BiConsumer<T, Integer> drop,
			IntConsumer branchTransition) {
		Objects.requireNonNull(random);
		paint(room, () -> map, () -> width, () -> random.nextInt(2),
				spawnNpc, reward, drop, branchTransition, cell -> { });
	}

	private static <T> void paint(Room room, Supplier<int[]> map, IntSupplier width,
			IntSupplier entranceChoice, IntConsumer spawnNpc, Supplier<T> reward,
			BiConsumer<T, Integer> drop, IntConsumer branchTransition, IntConsumer entranceVisual) {
		Painter.fill(map, width.getAsInt(), room.left, room.top, room.width(), room.height(), Terrain.WALL);
		Painter.fill(map, width.getAsInt(), room.left+1, room.top+1, room.width()-2, room.height()-2, Terrain.EMPTY);
		Painter.fill(map, width.getAsInt(), room.left+2, room.top+2, room.width()-4, room.height()-4, Terrain.EMPTY_SP);
		Painter.fill(map, width.getAsInt(), room.left+2, room.top+1, room.width()-4, 1, Terrain.REGION_DECO_ALT);

		for (Door door : room.connected.values()) {
			door.set( Door.Type.REGULAR );
			Painter.drawInside(map, width, room, door, 1, Terrain.EMPTY);
		}

		Painter.fill(map, width.getAsInt(), room.left+2, room.top+2, room.width()-4, room.height()-4, Terrain.EMPTY_SP);
		int npcPos = room.left + 3 + width.getAsInt()*(room.top+3);
		spawnNpc.accept(npcPos);

		map.get()[npcPos+1] = Terrain.CUSTOM_DECO_WTR;
		map.get()[npcPos+1-width.getAsInt()] = Terrain.CUSTOM_DECO;
		map.get()[npcPos-width.getAsInt()] = Terrain.CUSTOM_DECO;
		map.get()[npcPos-1-width.getAsInt()] = Terrain.CUSTOM_DECO;

		int equipPos = room.right-3 + (room.bottom-3)*width.getAsInt();
		if (room.height() == 8){
			equipPos += width.getAsInt();
		}
		for (int i=0; i < 2; i++) {
			T equipment = reward.get();
			drop.accept(equipment, equipPos);
			map.get()[equipPos] = Terrain.PEDESTAL;
			equipPos--;
		}

		boolean entranceOnLeft = entranceChoice.getAsInt() == 0;
		for (Door d : room.connected.values()){
			if (d.y <= room.top+2){
				if (d.x <= room.left+1){
					entranceOnLeft = false;
				} else if (d.x >= room.right-1){
					entranceOnLeft = true;
				}
			}
		}

		int entrancePos = (room.top+1)*width.getAsInt() + (entranceOnLeft ? room.left+1 : room.right-1);
		branchTransition.accept(entrancePos);
		map.get()[entrancePos] = Terrain.EXIT;
		entranceVisual.accept(entrancePos);
	}



	//single top connection can only be at corners, no left/right connection at corner

	@Override
	public boolean canPlaceCharacter(Point p, Level l) {
		return canPlaceCharacter(this, p, modernLayout, point -> l.map[l.pointToCell(point)]);
	}

	public static boolean canPlaceCharacter(Room room, Point p, boolean modernLayout,
			ToIntFunction<Point> terrain) {
		return !modernLayout && terrain.applyAsInt(p) != Terrain.EXIT && room.inside(p);
	}

	@Override
	public boolean canPlaceItem(Point p, Level l) {
		return canPlaceItem(this, p, modernLayout, point -> l.map[l.pointToCell(point)]);
	}

	public static boolean canPlaceItem(Room room, Point p, boolean modernLayout,
			ToIntFunction<Point> terrain) {
		return room.inside(p) && (!modernLayout || terrain.applyAsInt(p) == Terrain.EMPTY);
	}

	@Override
	public boolean canPlaceGrass(Point p) {
		return !modernLayout && super.canPlaceGrass(p);
	}

	@Override
	public boolean canPlaceTrap(Point p, int depth) {
		return !modernLayout && super.canPlaceTrap(p, depth);
	}

	@Override
	public boolean canPlaceWater(Point p) {
		return !modernLayout && super.canPlaceWater(p);
	}

	@Override
	public boolean canMerge(int[] map, int width, int depth, Room other, Point p, int mergeTerrain) {
		return !modernLayout && super.canMerge(map, width, depth, other, p, mergeTerrain);
	}

	public static class QuestEntrance extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_QUEST;

			tileW = tileH = 1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map( new int[]{0}, 1 );
			return v;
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

	/** Distinct class keeps legacy QuestEntrance saves on the original image. */
	public static class ModernQuestEntrance extends QuestEntrance {
		{ texture = Assets.Environment.CAVES_QUEST_SPD40; }

		@Override public String name(int x, int y) {
			return Messages.get(QuestEntrance.class, "name");
		}
		@Override public String desc(int x, int y) {
			return Messages.get(QuestEntrance.class, "desc");
		}
	}

	public static class SmithyVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CAVES_QUEST_SPD40;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			v.map(tileData(Dungeon.level), tileW);
			return v;
		}

		public int[] tileData(Level level) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++){
				//smithy
				if (i == 0)                                 data[i] = 7;
				else if (i == 1)                            data[i] = 16;
				else if (i == 2)                            data[i] = 17;
				else if (i / tileW == 1 && i % tileW == 2)  data[i] = 18;
				//floor and pedestal tiles
				else {
					int cell = tileX + i % tileW;
					cell += (tileY + i / tileW)*level.width();
					if (level.map[cell] == Terrain.EMPTY_SP) {
						if (i >= data.length - tileW) {
							if (i % tileW == 0) data[i] = 12;
							else if (i % tileW == tileW - 1) data[i] = 14;
							else data[i] = 13;
						} else {
							if (i % tileW == 0) data[i] = 8;
							else if (i % tileW == tileW - 1) data[i] = 10;
							else data[i] = -1;
						}
					} else if (level.map[cell] == Terrain.PEDESTAL) {
						if (i >= data.length - tileW)   data[i] = 20;
						else                            data[i] = 21;
					} else {
						data[i] = -1;
					}
				}
			}
			return applyTerrainEdits(data);
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = (this.tileX+tileX) + (this.tileY+tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO || Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_WTR){
				return Messages.get(this, "name");
			}
			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = (this.tileX+tileX) + (this.tileY+tileY)*Dungeon.level.width();
			if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO || Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_WTR){
				return Messages.get(this, "desc");
			}
			return super.desc(tileX, tileY);
		}
	}

	public static class FurnaceOverhang extends CustomTilemap{

		{
			texture = Assets.Environment.CAVES_QUEST_SPD40;
		}

		@Override
		public void onTerrainEdited(Level level, int cell) {
			super.onTerrainEdited(level, cell);
			eraseCell(level, cell - level.width());
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			int[] data = new int[tileW*tileH];
			Arrays.fill(data, 3);
			v.map( data, tileW );
			return v;
		}

	}


	private static com.shatteredpixel.shatteredpixeldungeon.items.Item plannedPrize(Level level, GenerationPlan.Context context, java.util.function.Function<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>, com.shatteredpixel.shatteredpixeldungeon.items.Item> claim) {
		java.util.Random source = level.itemGenerationRandom();
		Generator.State state = source == null ? null : Generator.snapshot();
		com.shatteredpixel.shatteredpixeldungeon.items.Item result = GenerationPlan.roomPrize(BlacksmithRoom.class, context, claim, GenerationPlan.Drop::create, state, source);
		if (state != null) Generator.restore(state);
		return result;
	}
}
