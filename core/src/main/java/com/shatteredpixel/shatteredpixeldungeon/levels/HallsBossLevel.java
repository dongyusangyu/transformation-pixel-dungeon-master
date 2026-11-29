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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ChaosDisciples;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GreatImp;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class HallsBossLevel extends Level {

	{
		color1 = 0x801500;
		color2 = 0xa68521;

		viewDistance = Math.min(4, viewDistance);
	}

	private static final int WIDTH = 32;
	private static final int HEIGHT = 32;

	private static final int ROOM_LEFT		= WIDTH / 2 - 4;
	private static final int ROOM_RIGHT		= WIDTH / 2 + 4;
	private static final int ROOM_TOP		= 8;
	private static final int ROOM_BOTTOM	= ROOM_TOP + 8;

	@Override
	public void playLevelMusic() {
		if (locked && hasEncounterMob(GreatDemon.class)) {
			Music.INSTANCE.play(Assets.Music.BACKS1_2, true);
		} else if (locked && (hasEncounterMob(GreatImp.class)
				|| hasEncounterMob(ChaosDisciples.class))) {
			Music.INSTANCE.play(Assets.Music.BACKS1_1, true);
		} else if (locked && BossHealthBar.isAssigned()){
			if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.HALLS_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.HALLS_BOSS, true);
			}
		//if exit isn't unlocked
		} else if (map[exit()] != Terrain.EXIT || Statistics.amuletObtained){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(HallsLevel.HALLS_TRACK_LIST, HallsLevel.HALLS_TRACK_CHANCES, false);
		}
	}

	private boolean hasEncounterMob(Class<? extends Mob> type) {
		if (mobs == null) return false;
		for (Mob mob : mobs) {
			if (type.isInstance(mob) && mob.isAlive()) return true;
		}
		return false;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HALLS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HALLS;
	}

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);
		return build(map, width, height, null, (cell, type) -> {
			LevelTransition transition = new LevelTransition(this, cell, type);
			if (type == LevelTransition.Type.REGULAR_EXIT) {
				transition.top--;
				transition.left--;
				transition.right++;
			}
			transitions.add(transition);
		}, () -> {
			CustomTilemap vis = new CenterPieceVisuals();
			vis.pos(ROOM_LEFT, ROOM_TOP+1);
			customTiles.add(vis);
			vis = new CenterPieceWalls();
			vis.pos(ROOM_LEFT, ROOM_TOP);
			customWalls.add(vis);
		}, this);
	}

	/**
	 * Builds one fixed 32x32 attempt with caller-owned RNG and pathfinding state.
	 * Callbacks also run on failed attempts; discard their results before retrying.
	 * Visuals run after the exit transition, before the final decoration draws.
	 */
	public static boolean build(int[] map, int width, int height, java.util.Random random,
			java.util.function.BiConsumer<Integer, LevelTransition.Type> transition, Runnable visuals) {
		if (map == null || width != WIDTH || height != HEIGHT || map.length != width * height
				|| random == null || transition == null || visuals == null) {
			throw new IllegalArgumentException("Expected a 32x32 map, explicit RNG and callbacks");
		}
		java.util.Arrays.fill(map, Terrain.WALL);
		return build(map, width, height, random, transition, visuals, null);
	}

	private static boolean build(int[] map, int width, int height, java.util.Random random,
			java.util.function.BiConsumer<Integer, LevelTransition.Type> transition, Runnable visuals,
			HallsBossLevel live) {
		int entranceCell = 0;

		for (int i = 0; i < 5; i++) {

			int top;
			int bottom;

			if (i == 0 || i == 4){
				top = ROOM_TOP-1 + Random.Int(5, random);
				bottom = ROOM_BOTTOM+2 + Random.Int(5, random);
			} else if (i == 1 || i == 3){
				top = ROOM_TOP-5 + Random.Int(5, random);
				bottom = ROOM_BOTTOM+6 + Random.Int(5, random);
			} else {
				top = ROOM_TOP-6 + Random.Int(4, random);
				bottom = ROOM_BOTTOM+8 + Random.Int(5, random);
			}

			Painter.fill(map, width, 4 + i * 5, top, 5, bottom - top + 1, Terrain.EMPTY);

			if (i == 2) {
				entranceCell = (6 + i * 5) + (bottom - 1) * width;
				transition.accept(entranceCell, LevelTransition.Type.REGULAR_ENTRANCE);
			}

		}
		int exitCell = width/2 + ((ROOM_TOP+1) * width);
		int bossPos = exitCell + width*3;
		boolean[] patch = Patch.generate(width, height, 0.20f, 0, true, random);
		for (int i = 0; i < map.length; i++) {
			if (map[i] == Terrain.EMPTY && patch[i]) {
				int distance = live == null
						? Math.max(Math.abs(i % width - bossPos % width), Math.abs(i / width - bossPos / width))
						: live.distance(i, bossPos);
				map[i] = distance+Random.Int(5, random) >= 10 ? Terrain.REGION_DECO : Terrain.STATUE;
			}
		}

		map[live == null ? entranceCell : live.entrance()] = Terrain.ENTRANCE;

		Painter.fill(map, width, ROOM_LEFT-1, ROOM_TOP-1, 11, 11, Terrain.EMPTY );

		patch = Patch.generate(width, height, 0.30f, 3, true, random);
		for (int i = 0; i < map.length; i++) {
			if ((map[i] == Terrain.EMPTY || map[i] == Terrain.STATUE || map[i] == Terrain.REGION_DECO) && patch[i]) {
				map[i] = Terrain.WATER;
			}
		}

		for (int i = 0; i < map.length; i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(4, random) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		Painter.fill(map, width, ROOM_LEFT, ROOM_TOP, 9, 9, Terrain.EMPTY_SP );

		Painter.fill(map, width, ROOM_LEFT, ROOM_TOP, 9, 2, Terrain.WALL_DECO );
		Painter.fill(map, width, ROOM_LEFT, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );
		Painter.fill(map, width, ROOM_RIGHT-1, ROOM_BOTTOM-1, 2, 2, Terrain.WALL_DECO );

		Painter.fill(map, width, ROOM_LEFT+3, ROOM_TOP+2, 3, 4, Terrain.EMPTY );

		transition.accept(exitCell, LevelTransition.Type.REGULAR_EXIT);
		visuals.run();

		for (int i = 0; i < map.length; i++) {
			if (map[i] == Terrain.REGION_DECO && Random.Int(2, random) == 0) {
				map[i] = Terrain.REGION_DECO_ALT;
			}
		}

		//basic version of building flag maps for the pathfinder test
		boolean[] passable = live == null ? new boolean[map.length] : live.passable;
		for (int i = 0; i < map.length; i++){
			passable[i]	= ( Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}

		//ensures a path to the exit exists
		if (live != null) return PathFinder.getStep(live.entrance(), live.exit(), passable) != -1;
		int[] distance = new int[map.length];
		PathFinder.buildDistanceMap(exitCell, passable, width, distance, new int[map.length]);
		return distance[entranceCell] != Integer.MAX_VALUE;
	}

	@Override
	protected void createMobs() {
	}

	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}

		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public void occupyCell( Char ch ) {
		if (map[entrance()] == Terrain.ENTRANCE && map[exit()] != Terrain.EXIT
				&& ch == hero && Dungeon.level.distance(ch.pos, entrance()) >= 2) {
			seal();
		}

		super.occupyCell( ch );
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		int entrance = entrance();
		set( entrance, Terrain.EMPTY_SP );
		GameScene.updateMap( entrance );
		CellEmitter.get( entrance ).start( FlameParticle.FACTORY, 0.1f, 10 );

		Dungeon.observe();

		YogDzewa boss = new YogDzewa();
		boss.pos = exit() + width*3;

		//push any char that is already here away
		if (Actor.findChar(boss.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss.pos + i) == null){
					candidates.add(boss.pos + i);
				}
			}
			Char ch = Actor.findChar(boss.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss.pos+2*width;
			}
			Actor.add(new Pushing(ch, boss.pos, ch.pos));
		}

		GameScene.add( boss );
	}

	public void reseal() {
		super.reseal();
		Statistics.qualifiedForBossChallengeBadge = true;
		int entrance = entrance();
		set( entrance, Terrain.EMPTY_SP );
		GameScene.updateMap( entrance );
		CellEmitter.get( entrance ).start( FlameParticle.FACTORY, 0.1f, 10 );

		Dungeon.observe();

		ChaosDisciples.SuccBoss boss1 = new ChaosDisciples.SuccBoss();
		Buff.affect(boss1, ChaosDisciples.SummonCooldown.class,10);
		boss1.pos = exit() + width*4-1;

		//push any char that is already here away
		if (Actor.findChar(boss1.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss1.pos + i) == null){
					candidates.add(boss1.pos + i);
				}
			}
			Char ch = Actor.findChar(boss1.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss1.pos+2*width;
			}
			// This window callback does not advance a turn to start the push.
			new Pushing(ch, boss1.pos, ch.pos).startImmediately();
		}

		GameScene.add( boss1 );
		ChaosDisciples.EyeBoss boss2 = new ChaosDisciples.EyeBoss();
		boss2.pos = exit() + width*4+1;

		//push any char that is already here away
		if (Actor.findChar(boss2.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss2.pos + i) == null){
					candidates.add(boss2.pos + i);
				}
			}
			Char ch = Actor.findChar(boss2.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss2.pos+2*width;
			}
			new Pushing(ch, boss2.pos, ch.pos).startImmediately();
		}

		GameScene.add( boss2 );

		ChaosDisciples.ScorpioBoss boss3 = new ChaosDisciples.ScorpioBoss();
		boss3.pos = exit() + width*2+1;

		//push any char that is already here away
		if (Actor.findChar(boss3.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss3.pos + i) == null){
					candidates.add(boss3.pos + i);
				}
			}
			Char ch = Actor.findChar(boss3.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss3.pos+2*width;
			}
			new Pushing(ch, boss3.pos, ch.pos).startImmediately();
		}

		GameScene.add( boss3 );

		ChaosDisciples.RipperBoss boss4 = new ChaosDisciples.RipperBoss();
		boss4.pos = exit() + width*2-1;

		//push any char that is already here away
		if (Actor.findChar(boss4.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss4.pos + i) == null){
					candidates.add(boss4.pos + i);
				}
			}
			Char ch = Actor.findChar(boss4.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss4.pos+2*width;
			}
			new Pushing(ch, boss4.pos, ch.pos).startImmediately();
		}

		GameScene.add( boss4 );


	}

	@Override
	public void unseal() {
		super.unseal();
		set( entrance(), Terrain.ENTRANCE );
		GameScene.updateMap( entrance() );

		set( exit(), Terrain.EXIT );
		GameScene.updateMap( exit() );

		CellEmitter.get(exit()-1).burst(ShadowParticle.UP, 25);
		CellEmitter.get(exit()).burst(ShadowParticle.UP, 100);
		CellEmitter.get(exit()+1).burst(ShadowParticle.UP, 25);
		for( CustomTilemap t : customTiles){
			if (t instanceof CenterPieceVisuals){
				((CenterPieceVisuals) t).updateState();
			}
		}
		for( CustomTilemap t : customWalls){
			if (t instanceof CenterPieceWalls){
				((CenterPieceWalls) t).updateState();
			}
		}

		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.play(Assets.Music.THEME_FINALE, true);
					}
				});
			}
		});
		GreatImp boss = new GreatImp();
		boss.pos = exit() + width*3;

		//push any char that is already here away
		if (Actor.findChar(boss.pos) != null){
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int i : PathFinder.NEIGHBOURS8){
				if (Actor.findChar(boss.pos + i) == null){
					candidates.add(boss.pos + i);
				}
			}
			Char ch = Actor.findChar(boss.pos);
			if (!candidates.isEmpty()){
				ch.pos = Random.element(candidates);
			} else {
				ch.pos = boss.pos+2*width;
			}
			Actor.add(new Pushing(ch, boss.pos, ch.pos));
		}

		GameScene.add( boss );
	}

	public void reunseal() {
		super.reunseal();
		set( entrance(), Terrain.ENTRANCE );
		GameScene.updateMap( entrance() );

		set( exit(), Terrain.EXIT );
		GameScene.updateMap( exit() );

		CellEmitter.get(exit()-1).burst(ShadowParticle.UP, 25);
		CellEmitter.get(exit()).burst(ShadowParticle.UP, 100);
		CellEmitter.get(exit()+1).burst(ShadowParticle.UP, 25);
		for( CustomTilemap t : customTiles){
			if (t instanceof CenterPieceVisuals){
				((CenterPieceVisuals) t).updateState();
			}
		}
		for( CustomTilemap t : customWalls){
			if (t instanceof CenterPieceWalls){
				((CenterPieceWalls) t).updateState();
			}
		}

		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.play(Assets.Music.THEME_FINALE, true);
					}
				});
			}
		});
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		for (Mob m : mobs){
			if (m instanceof YogDzewa){
				((YogDzewa) m).updateVisibility(this);
			}
		}
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		Amulet amulet = transition.type == LevelTransition.Type.REGULAR_ENTRANCE
				? hero.belongings.getItem(Amulet.class) : null;
		if (amulet != null && hero.buff(AscensionChallenge.class) == null) {
			GameScene.showOnRenderThread(() -> {
				if (!ascentPromptCurrent(hero, transition, amulet)) return null;
				return new WndOptions(new ItemSprite(ItemSpriteSheet.AMULET),
						Messages.get(Amulet.class, "ascent_title"),
						Messages.get(Amulet.class, "ascent_desc"),
						Messages.get(Amulet.class, "ascent_yes"),
						Messages.get(Amulet.class, "ascent_no")) {
					{
						optionControlId(0, "selection.ascent.begin");
						optionControlId(1, "selection.ascent.stay");
					}

					@Override
					protected boolean optionCurrent(int index) {
						return index != 0 || ascentPromptCurrent(hero, transition, amulet);
					}

					@Override
					protected void onSelect(int index) {
						if (index != 0) return;
						Buff.affect(hero, AscensionChallenge.class);
						Statistics.highestAscent = 25;
						HallsBossLevel.super.activateTransition(hero, transition);
					}
				};
			});
			return false;
		}
		return super.activateTransition(hero, transition);
	}

	private boolean ascentPromptCurrent(Hero hero, LevelTransition transition, Amulet amulet) {
		return transitionPromptCurrent(hero, transition) && transition.type == LevelTransition.Type.REGULAR_ENTRANCE
				&& hero.belongings.getItem(Amulet.class) == amulet && hero.buff(AscensionChallenge.class) == null;
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(HallsLevel.class, "water_name");
			case Terrain.GRASS:
				return Messages.get(HallsLevel.class, "grass_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(HallsLevel.class, "high_grass_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(HallsLevel.class, "statue_name");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(HallsLevel.class, "region_deco_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(HallsLevel.class, "water_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(HallsLevel.class, "statue_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(HallsLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(HallsLevel.class, "region_deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals () {
		super.addVisuals();
		HallsLevel.addHallsVisuals( this, visuals );
		return visuals;
	}

	public static class CenterPieceVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 9;
			tileH = 8;
		}

		private static final int[] map = new int[]{
				 8,  9, 10, 11, 11, 11, 12, 13, 14,
				16, 17, 18, 27, 19, 27, 20, 21, 22,
				24, 25, 26, 19, 19, 19, 28, 29, 30,
				24, 25, 26, 19, 19, 19, 28, 29, 30,
				24, 25, 26, 19, 19, 19, 28, 29, 30,
				24, 25, 34, 35, 35, 35, 34, 29, 30,
				40, 41, 36, 36, 36, 36, 36, 40, 41,
				48, 49, 36, 36, 36, 36, 36, 48, 49
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			updateState();
			return v;
		}

		private void updateState(){
			if (vis != null){
				int[] data = map.clone();
				if (Dungeon.level.map[Dungeon.level.exit()] == Terrain.EXIT) {
					data[4] = 19;
					data[12] = data[14] = 31;
				}
				vis.map(data, tileW);
			}
		}
	}

	public static class CenterPieceWalls extends CustomTilemap {

		{
			texture = Assets.Environment.HALLS_SP;

			tileW = 9;
			tileH = 9;
		}

		private static final int[] map = new int[]{
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				-1, -1, -1, -1, -1, -1, -1, -1, -1,
				32, 33, -1, -1, -1, -1, -1, 32, 33,
				40, 41, -1, -1, -1, -1, -1, 40, 41,
		};

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			updateState();
			return v;
		}

		private void updateState(){
			if (vis != null){
				int[] data = map.clone();
				if (Dungeon.level.map[Dungeon.level.exit()] == Terrain.EXIT) {
					data[3] = 1;
					data[4] = 0;
					data[5] = 2;
					data[13] = 23;
				}
				vis.map(data, tileW);
			}
		}

	}
}
