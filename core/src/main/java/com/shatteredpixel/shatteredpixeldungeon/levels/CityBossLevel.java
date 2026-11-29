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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatShoper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ImpShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShopBoss;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CityPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;

import java.util.ArrayList;
import java.util.HashSet;

public class CityBossLevel extends Level {

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
	}

	private static int WIDTH = 15;
	private static int HEIGHT = 48;

	private static final Rect entry = new Rect(1, 37, 14, 48);
	private static final Rect arena = new Rect(1, 25, 14, 38);
	private static final Rect end = new Rect(0, 0, 15, 22);

	private static final int bottomDoor = 7 + (arena.bottom-1)*15;
	private static final int topDoor = 7 + arena.top*15;

	public static final int throne;
	public static final int[] pedestals = new int[4];

	static {
		Point c = arena.center();
		throne = c.x + (c.y) * WIDTH;
		pedestals[0] = c.x-3 + (c.y-3) * WIDTH;
		pedestals[1] = c.x+3 + (c.y-3) * WIDTH;
		pedestals[2] = c.x+3 + (c.y+3) * WIDTH;
		pedestals[3] = c.x-3 + (c.y+3) * WIDTH;
	}

	private ImpShopRoom impShop;

	@Override
	public void playLevelMusic() {
		if (locked){
			if(Statistics.bossScores[3]>0){
				Music.INSTANCE.play(Assets.Music.BACKS2, true);
			} else if (BossHealthBar.isBleeding()){
				Music.INSTANCE.play(Assets.Music.CITY_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
			}
		//if top door isn't unlocked
		} else if (map[topDoor] == Terrain.LOCKED_DOOR){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	private static final String IMP_SHOP = "imp_shop";
	private static final String ENVIRONMENT_VERSION = "city_environment_version";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( IMP_SHOP, impShop );
		bundle.put(ENVIRONMENT_VERSION, 1);
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		impShop = (ImpShopRoom) bundle.get( IMP_SHOP );
		if (bundle.getInt(ENVIRONMENT_VERSION) < 1) restoreEnvironment();
		if (map[topDoor] != Terrain.LOCKED_DOOR){
			spawnShop();
		}
	}

	private void restoreEnvironment() {
		if (width() != WIDTH || height() != HEIGHT) return;
		Point center = arena.center();
		for (int y = center.y - 1; y <= center.y + 1; y++) {
			for (int x = center.x - 1; x <= center.x + 1; x++) {
				int cell = x + y * width();
				if (map[cell] == Terrain.EMPTY_SP) map[cell] = Terrain.CUSTOM_DECO_EMPTY;
			}
		}
		for (int y = entry.top + 1; y < entry.top + 7; y++) {
			int cell = center.x + y * width();
			if (map[cell] == Terrain.EMPTY_SP) map[cell] = Terrain.CUSTOM_DECO_EMPTY;
		}
		for (int y = center.y + 2; y < center.y + 6; y++) {
			int cell = center.x + y * width();
			boolean erased = false;
			for (CustomTilemap visual : customTiles) {
				if (visual instanceof CustomGroundVisuals && visual.isTileErased(center.x, y)) erased = true;
			}
			if (!erased && (map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_DECO
					|| map[cell] == Terrain.EMPTY_SP || map[cell] == Terrain.WATER)) {
				map[cell] = Terrain.CUSTOM_DECO_EMPTY;
			}
		}
		if (customTerrain.stream().noneMatch(visual -> visual instanceof CustomTerrainVisuals)) {
			CustomTilemap visual = new CustomTerrainVisuals();
			visual.setRect(0, 0, width(), height());
			customTerrain.add(visual);
		}
		buildFlagMaps();
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		build(map, width(), null, (cell, type) -> {
			LevelTransition transition = new LevelTransition(this, cell, type);
			if (type == LevelTransition.Type.REGULAR_EXIT) transition.set(4, 4, 10, 8);
			transitions.add(transition);
		}, () -> {
			impShop = new ImpShopRoom();
			return impShop;
		}, () -> {
			if (Dungeon.generationVersion < ContentPlan.VERSION) impShop.paint(this);
			else if (contentBuild != null) {
				ContentPlan.Source source = contentBuild.floor.impShopSource();
				if (source != null) contentBuild.bind(impShop, source);
			}
		}, () -> new CityPainter().paint(this, null));

		CustomTilemap customVisuals = new CustomGroundVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customTiles.add(customVisuals);

		customVisuals = new CustomTerrainVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customTerrain.add(customVisuals);

		customVisuals = new CustomWallVisuals();
		customVisuals.setRect(0, 0, width(), height());
		customWalls.add(customVisuals);

		return true;
	}

	/** Shared fixed arena; stock and decoration keep their original position in the draw order. */
	public static void build(int[] map, int width, java.util.Random random,
			java.util.function.BiConsumer<Integer, LevelTransition.Type> transition,
			java.util.function.Supplier<? extends com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room> shop,
			Runnable stock, Runnable decoration) {
		Painter.fill(map, width, entry.left, entry.top, entry.width(), entry.height(), Terrain.WALL);
		Painter.fill(map, width, entry.left+1, entry.top+1, entry.width()-2, entry.height()-2, Terrain.BOOKSHELF);
		Painter.fill(map, width, entry.left+2, entry.top+2, entry.width()-4, entry.height()-4, Terrain.EMPTY);
		Painter.fill(map, width, entry.left+3, entry.top+3, 1, 5, Terrain.BOOKSHELF);
		Painter.fill(map, width, entry.right-4, entry.top+3, 1, 5, Terrain.BOOKSHELF);
		map[entry.left+5 + (entry.top+1)*width] = Terrain.REGION_DECO;
		map[entry.left+7 + (entry.top+1)*width] = Terrain.REGION_DECO;
		Point c = entry.center();
		Painter.fill(map, width, c.x-1, c.y-2, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, c.x-1, c.y, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, c.x-1, c.y+2, 3, 1, Terrain.STATUE);
		Painter.fill(map, width, c.x, entry.top+1, 1, 6, Terrain.CUSTOM_DECO_EMPTY);
		map[c.x + entry.top*width] = Terrain.DOOR;
		int entrance = c.x + (c.y+2)*width;
		map[entrance] = Terrain.ENTRANCE;
		transition.accept(entrance, LevelTransition.Type.REGULAR_ENTRANCE);
		Painter.fillDiamond(map, width, arena.left+1, arena.top+1, arena.width()-2, arena.height()-2, Terrain.EMPTY);
		Painter.fill(map, width, arena.left+5, arena.top+5, arena.width()-10, arena.height()-10, Terrain.CUSTOM_DECO_EMPTY);
		Painter.fill(map, width, arena.left+6, arena.top+6, arena.width()-12, arena.height()-12, Terrain.CUSTOM_DECO);
		c = arena.center();
		map[c.x-3 + c.y*width] = map[c.x-4 + c.y*width] = Terrain.STATUE;
		map[c.x+3 + c.y*width] = map[c.x+4 + c.y*width] = Terrain.STATUE;
		for (int cell : pedestals) map[cell] = Terrain.PEDESTAL;
		Painter.fill(map, width, c.x, c.y+2, 1, 4, Terrain.CUSTOM_DECO_EMPTY);
		map[c.x + arena.top*width] = Terrain.LOCKED_DOOR;
		Painter.fill(map, width, end.left, end.top, end.width(), end.height(), Terrain.CHASM);
		Painter.fill(map, width, end.left+4, end.top+5, 7, 18, Terrain.EMPTY);
		Painter.fill(map, width, end.left+4, end.top+5, 7, 4, Terrain.EXIT);
		transition.accept(end.left+7 + (end.top+8)*width, LevelTransition.Type.REGULAR_EXIT);
		com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room room = shop.get();
		room.set(end.left+3, end.top+12, end.left+11, end.top+20);
		Point center = random == null ? room.center() : room.center(random);
		map[center.x + center.y*width] = Terrain.PEDESTAL;
		map[room.left+2 + room.top*width] = map[room.left+6 + room.top*width] = Terrain.STATUE;
		Painter.fill(map, width, end.left+5, end.bottom+1, 5, 1, Terrain.EMPTY);
		Painter.fill(map, width, end.left+6, end.bottom+2, 3, 1, Terrain.EMPTY);
		stock.run();
		decoration.run();
		for (int y = 2; y <= 17; y += 5) {
			Painter.fill(map, width, end.left+1, end.top+y, 2, 2, Terrain.WALL);
			Painter.fill(map, width, end.right-3, end.top+y, 2, 2, Terrain.WALL);
		}
	}

	public int getSummoningPos1(){

		ArrayList<Integer> positions = new ArrayList<>();
		for (int pedestal : pedestals) {
			boolean clear = true;
			if (clear) {
				positions.add(pedestal);
			}
		}
		if (positions.isEmpty()){
			return -1;
		} else {
			return Random.element(positions);
		}
	}

	//returns a random pedestal that doesn't already have a summon inbound on it
	public int getSummoningPos(){
		Mob king = getKing();
		HashSet<DwarfKing.Summoning> summons = king.buffs(DwarfKing.Summoning.class);
		ArrayList<Integer> positions = new ArrayList<>();
		for (int pedestal : pedestals) {
			boolean clear = true;
			for (DwarfKing.Summoning s : summons) {
				if (s.getPos() == pedestal) {
					clear = false;
					break;
				}
			}
			if (clear) {
				positions.add(pedestal);
			}
		}
		if (positions.isEmpty()){
			return -1;
		} else {
			return Random.element(positions);
		}
	}

	private Mob getKing(){
		for (Mob m : mobs){
			if (m instanceof DwarfKing) return m;
		}
		return null;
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
	public boolean invalidHeroPos(int tile) {
		//hero cannot be above top door if it is locked
		if (map[topDoor] == Terrain.LOCKED_DOOR && tile <= topDoor){
			return true;
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell( Char ch ) {
		if (map[bottomDoor] != Terrain.LOCKED_DOOR && map[topDoor] == Terrain.LOCKED_DOOR
				&& ch.pos < bottomDoor && ch == Dungeon.hero) {
			seal();
		}

		super.occupyCell( ch );
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;

		//moves intelligent allies with the hero, preferring closer pos to entrance door
		int doorPos = pointToCell(new Point(arena.left + arena.width()/2, arena.bottom));
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Dungeon.hero.pos, doorPos);

		DwarfKing boss = new DwarfKing();
		boss.state = boss.WANDERING;
		boss.pos = pointToCell(arena.center());
		GameScene.add( boss );
		boss.beckon(Dungeon.hero.pos);

		if (heroFOV[boss.pos]) {
			boss.notice();
			boss.sprite.alpha( 0 );
			boss.sprite.parent.add( new AlphaTweener( boss.sprite, 1, 0.1f ) );
		}

		set( bottomDoor, Terrain.LOCKED_DOOR );
		GameScene.updateMap( bottomDoor );
		Dungeon.observe();

		Heap h = heaps.get(bottomDoor);
		if (h != null){
			for (Item i : h.items){
				drop(i, bottomDoor-width()).sprite.drop(bottomDoor);
			}
			h.destroy();
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
			}
		});
	}

	@Override
	public void reseal() {
		super.reseal();
		int doorPos = pointToCell(new Point(arena.left + arena.width()/2, arena.bottom));
		Mob.holdAllies(this, doorPos);
		Mob.restoreAllies(this, Dungeon.hero.pos, doorPos);


		set( bottomDoor, Terrain.LOCKED_DOOR );
		GameScene.updateMap( bottomDoor );
		set(topDoor, Terrain.LOCKED_DOOR );
		GameScene.updateMap( topDoor );
		Dungeon.observe();
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CITY_BOSS, true);
			}
		});
		for(Char c:Actor.chars()){
			if(c instanceof Hero){
				Buff.affect(c, GreatShoper.GoldCurse.class);
			}else if(c instanceof ImpShopkeeper){

			}else if (!(c instanceof DirectableAlly)){
				c.die(null);
			}
		}
		GreatShoper boss = new GreatShoper();
		boss.pos = throne;
		//boss.pos = throne + width();
		GameScene.add( boss );
		BossHealthBar.assignBoss(boss);
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero)
				((com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero) mob).sayBoss();
		}
	}

	@Override
	public void unseal() {
		super.unseal();

		set( bottomDoor, Terrain.DOOR );
		GameScene.updateMap( bottomDoor );

		set( topDoor, Terrain.DOOR );
		GameScene.updateMap( topDoor );
		spawnShop();
		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
		ShopBoss boss = new ShopBoss();
		boss.pos = throne;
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

		set( bottomDoor, Terrain.DOOR );
		GameScene.updateMap( bottomDoor );

		set( topDoor, Terrain.DOOR );
		GameScene.updateMap( topDoor );

		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	private void spawnShop(){
		if (impShop == null || impShop.shopSpawned() || !Imp.Quest.earnedShop()) return;
		if (Dungeon.depth == 20 && Dungeon.branch == 0 && !Imp.Quest.isOld()
				&& ImpShopRoom.hallsShopPreviouslyOpened()) return;
		if (Dungeon.generationVersion >= ContentPlan.VERSION && !preparePlannedShop()) return;
		while (impShop.spacesNeeded() >= 7*(impShop.height()-2)){
			impShop.bottom++;
		}
		impShop.spawnShop(this);
	}

	private boolean preparePlannedShop() {
		if (Dungeon.depth != 20 || Dungeon.branch != 0 || !Imp.Quest.earnedCityShop()
				|| Dungeon.contentProfile == null) return false;

		// Old saves may have reached this floor before its shop stock was stored here.
		return impShop.preparePlannedStock();
	}

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(CityLevel.class, "water_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_name");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CityLevel.class, "region_deco_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(CityLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			case Terrain.WALL_DECO:
			case Terrain.EMPTY_DECO:
				return Messages.get(CityLevel.class, "deco_desc");
			case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.EMPTY_SP:
				return Messages.get(CityLevel.class, "sp_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(CityLevel.class, "statue_desc");
			case Terrain.BOOKSHELF:
				return Messages.get(CityLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CityLevel.class, "region_deco_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals( ) {
		super.addVisuals();
		CityLevel.addCityVisuals(this, visuals);
		return visuals;
	}

	@Override
	public Group addWallVisuals() {
		super.addWallVisuals();
		CityLevel.addCityWallVisuals( this, wallVisuals );
		return wallVisuals;
	}

	public static class CustomGroundVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_BOSS_SPD40;
			tileW = 15;
			tileH = 48;
		}

		private static final int STAIR_ROWS = 7;

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			refreshDerivedTiles(buildData(Dungeon.level.map));
			return v;
		}

		@Override
		public void onTerrainEdited(Level level, int cell) {
			refreshDerivedTiles(buildData(level.map));
		}

		int[] buildData(int[] map) {
			int[] data = new int[tileW*tileH];

			int stairsTop = -1;

			//upper part of the level, mostly demon halls tiles
			for (int i = tileW; i < tileW*22; i++){

				if (map[i] == Terrain.EXIT && stairsTop == -1){
					stairsTop = i;
				}

				//pillars
				if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.CHASM){
					data[i] = 13*8 + 6;
					data[++i] = 13*8 + 7;
				} else if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.WALL){
					data[i] = 14*8 + 6;
					data[++i] = 14*8 + 7;
				} else if (i > tileW && map[i] == Terrain.CHASM && map[i-tileW] == Terrain.WALL) {
					data[i] = 15*8 + 6;
					data[++i] = 15*8 + 7;

				//imp's pedestal
				} else if (map[i] == Terrain.PEDESTAL) {
					data[i] = 12*8 + 5;

				//skull piles
				} else if (map[i] == Terrain.STATUE) {
					data[i] = 15*8 + 5;

				//ground tiles
				} else if (map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_DECO
						|| map[i] == Terrain.EMBERS || map[i] == Terrain.GRASS
						|| map[i] == Terrain.HIGH_GRASS || map[i] == Terrain.FURROWED_GRASS){

					//final ground stiching with city tiles
					if (i/tileW == 21){
						data[i] = 11*8 + 0;
						data[++i] = 11*8 + 1;
						data[++i] = 11*8 + 2;
						data[++i] = 11*8 + 3;
						data[++i] = 11*8 + 4;
						data[++i] = 11*8 + 5;
						data[++i] = 11*8 + 6;
					} else {

						//regular ground tiles
						if (map[i - 1] == Terrain.CHASM) {
							data[i] = 12 * 8 + 1;
						} else if (map[i + 1] == Terrain.CHASM) {
							data[i] = 12 * 8 + 3;
						} else if (map[i] == Terrain.EMPTY_DECO) {
							data[i] = 12 * 8 + 4;
						} else {
							data[i] = 12 * 8 + 2;
						}
					}

					//otherwise no tile here
				} else {
					data[i] = -1;
				}
			}

			//custom for stairs
			if (stairsTop >= 0) {
				for (int i = 0; i < STAIR_ROWS; i++){
					for (int j = 0; j < 7; j++){
						data[stairsTop+j] = (i+4)*8 + j;
					}
					stairsTop += tileW;
				}
			}

			//lower part: statues, pedestals, and carpets
			for (int i = tileW*22; i < tileW * tileH; i++){

				//pedestal spawners
				if (map[i] == Terrain.PEDESTAL){
					data[i] = 13*8 + 4;

				} else if (map[i] == Terrain.STATUE) {
					data[i] = statueTile(map, tileW, i);

				// Each throne tile is derived from its own terrain, so edits cannot paint over a neighbour.
				} else if (map[i] == Terrain.CUSTOM_DECO_EMPTY || map[i] == Terrain.EMPTY_SP
						|| (i == throne && map[i] == Terrain.CUSTOM_DECO)) {
					int dx = i % tileW - arena.center().x;
					int dy = i / tileW - arena.center().y;
					if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1) {
						data[i] = (14 + dy) * 8 + 2 + dx;
					} else if ((map[i-tileW] != Terrain.CUSTOM_DECO_EMPTY && map[i-tileW] != Terrain.EMPTY_SP)
							|| map[i-2*tileW] == Terrain.CUSTOM_DECO) {
						data[i] = 13*8 + 0;
					} else if (i + tileW >= map.length || (map[i+tileW] != Terrain.CUSTOM_DECO_EMPTY && map[i+tileW] != Terrain.EMPTY_SP)){
						data[i] = 15*8 + 0;
					} else {
						data[i] = 14*8 + 0;
					}

					//otherwise no tile here
				} else {
					data[i] = -1;
				}
			}

			return data;
		}

		@Override
		public boolean allowWater(int tileX, int tileY) {
			if (super.allowWater(tileX, tileY)){
				return true;
			} else {
				//allow curtain tails
				int i = tileX + tileY*tileW;
				int[] map = Dungeon.level.map;
				return i > tileW*32 && (map[i] == Terrain.EMPTY || map[i] == Terrain.EMPTY_DECO)
						&& map[i-tileW] == Terrain.WALL_DECO;
			}
		}

		@Override
		public String name(int tileX, int tileY) {
			int cell = (this.tileX + tileX) + (this.tileY + tileY)*tileW;

			//demon halls tiles
			if (cell < Dungeon.level.width*22){
				if (Dungeon.level.map[cell] == Terrain.STATUE){
					return Messages.get(HallsLevel.class, "statue_name");
				}

				//DK arena tiles
			} else {
				if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
					return Messages.get(CityBossLevel.class, "throne_name");
				} else if (Dungeon.level.map[cell] == Terrain.PEDESTAL){
					return Messages.get(CityBossLevel.class, "summoning_name");
				} else if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_EMPTY
						|| Dungeon.level.map[cell] == Terrain.EMPTY_SP) {
					return Messages.get(Level.class, "floor_name");
				}
			}

			return super.name(tileX, tileY);
		}

		@Override
		public String desc(int tileX, int tileY) {
			int cell = (this.tileX + tileX) + (this.tileY + tileY)*tileW;

			//demon halls tiles
			if (cell < Dungeon.level.width*22){
				if (Dungeon.level.map[cell] == Terrain.EXIT){
					return Messages.get(HallsLevel.class, "exit_desc");
				} else if (Dungeon.level.map[cell] == Terrain.STATUE){
					return Messages.get(HallsLevel.class, "statue_desc");
				} else if (Dungeon.level.map[cell] == Terrain.EMPTY_DECO){
					return "";
				} else if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO_EMPTY
						|| Dungeon.level.map[cell] == Terrain.EMPTY_SP) {
					return Messages.get(CityLevel.class, "sp_desc");
				}

			//DK arena tiles
			} else {
				if (Dungeon.level.map[cell] == Terrain.CUSTOM_DECO){
					return Messages.get(CityBossLevel.class, "throne_desc");
				} else if (Dungeon.level.map[cell] == Terrain.PEDESTAL){
					return Messages.get(CityBossLevel.class, "summoning_desc");
				}
			}

			return super.desc(tileX, tileY);
		}
	}

	private static int statueTile(int[] map, int width, int cell) {
		if (map[cell] != Terrain.STATUE) return -1;
		if (cell < width * 22) return 15 * 8 + 5;
		if (cell < width * 32) {
			boolean second = cell % width > 0 && map[cell - 1] == Terrain.STATUE;
			return (cell % width > 7 ? (second ? 11 : 10) : (second ? 9 : 8)) * 8 + 7;
		}
		return cell % width > 7 ? 15 * 8 + 4 : -1;
	}

	/** Covers the regional statue detail with the boss layer's statues and their carpets. */
	public static class CustomTerrainVisuals extends CustomTilemap {

		{
			texture = Assets.Environment.CITY_BOSS_SPD40;
			tileW = 15;
			tileH = 48;
		}

		static int curtainTile(int[] map, int width, int cell) {
			if (cell < width*22 || cell >= width*32) return -1;
			if (map[cell] == Terrain.WALL_DECO && map[cell+width] != Terrain.WALL) {
				return 6*8 + 7;
			}
			if ((map[cell] == Terrain.EMPTY || map[cell] == Terrain.EMPTY_DECO)
					&& map[cell-width] == Terrain.WALL_DECO) {
				return 7*8 + 7;
			}
			return -1;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			refreshDerivedTiles(buildData(Dungeon.level.map));
			return v;
		}

		@Override
		public void onTerrainEdited(Level level, int cell) {
			refreshDerivedTiles(buildData(level.map));
		}

		int[] buildData(int[] map) {
			int[] data = new int[tileW*tileH];
			for (int i = 0; i < data.length; i++) {
				data[i] = map[i] == Terrain.STATUE ? statueTile(map, tileW, i) : curtainTile(map, tileW, i);
			}
			return data;
		}

		@Override
		public Image image(int tileX, int tileY) {
			// Inspection and water protection belong to the matching ground visual.
			return null;
		}
	}

	public static class CustomWallVisuals extends CustomTilemap {
		{
			texture = Assets.Environment.CITY_BOSS_SPD40;
			tileW = 15;
			tileH = 48;
		}

		@Override
		public Tilemap create() {
			Tilemap v = super.create();
			refreshDerivedTiles(buildData(Dungeon.level.map));
			return v;
		}

		@Override
		public void onTerrainEdited(Level level, int cell) {
			refreshDerivedTiles(buildData(level.map));
		}

		int[] buildData(int[] map) {
			int[] data = new int[tileW*tileH];

			int shadowTop = -1;

			//upper part of the level, mostly demon halls tiles
			for (int i = tileW; i < tileW*21; i++) {

				if (map[i] == Terrain.EXIT && shadowTop == -1){
					shadowTop = i - tileW*4;
				}

				//pillars
				if (map[i] == Terrain.CHASM && map[i+tileW] == Terrain.WALL) {
					data[i] = 12*8 + 6;
					data[++i] = 12*8 + 7;
				} else if (map[i] == Terrain.WALL && map[i-tileW] == Terrain.CHASM) {
					data[i] = 13 * 8 + 6;
					data[++i] = 13 * 8 + 7;

				//skull tops
				} else if (map[i+tileW] == Terrain.STATUE) {
					data[i] = 14*8 + 5;

				//otherwise no tile here
				} else {
					data[i] = -1;
				}
			}

			//custom shadow  for stairs
			if (shadowTop >= 0) {
				for (int i = 0; i < 8; i++){
					if (i < 4){
						data[shadowTop] = i*8 + 0;
						data[shadowTop+1] = data[shadowTop+2] = data[shadowTop+3] = data[shadowTop+4] =
								data[shadowTop+5] = data[shadowTop+6] = i*8 + 1;
						data[shadowTop+7] = i*8 + 2;
					} else {
						int j = i - 4;
						data[shadowTop] = j*8 + 3;
						data[shadowTop+1] = data[shadowTop+2] = data[shadowTop+3] = data[shadowTop+4] =
								data[shadowTop+5] = data[shadowTop+6] = j*8 + 4;
						data[shadowTop+7] = j*8 + 5;
					}
					shadowTop += tileW;
				}
			}

			//lower part. Statues and DK's throne
			for (int i = tileW*21; i < tileW * tileH; i++){

				//Statues that need to face left instead of right
				if (map[i] == Terrain.STATUE && i%tileW > 7){
					data[i-tileW] = 14*8 + 4;
				} else if (map[i] == Terrain.CUSTOM_DECO){
					data[i-tileW] = 13*8 + 5;
				}

				//always no tile here (as the above statements are modifying previous tiles)
				data[i] = -1;
			}

			return data;
		}
	}
}
