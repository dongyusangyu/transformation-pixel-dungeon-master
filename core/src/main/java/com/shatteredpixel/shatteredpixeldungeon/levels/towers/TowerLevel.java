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

package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosMagicEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwarmIntelTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SupplyRation;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.HallwayRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.LibraryHallRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PillarsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RuinsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SegmentedLibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StatuesRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.LibraryHallEntranceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.LibraryHallExitRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Random;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class TowerLevel extends RegularLevel {

	private TowerChaosController chaosController;
	private TowerConstructionController constructionController;
	private TowerSeedbeds seedbeds;
	private static final String TOWER_SEEDBEDS = "tower_seedbeds";

	public TowerChaosController chaosController() { return chaosController; }
	public TowerConstructionController constructionController() { return constructionController; }

	@Override
	public Actor addRespawner() {
		Actor respawner = super.addRespawner();
		if (feeling == Feeling.CHAOS && !(this instanceof TowerBossLevel)) {
			if (chaosController == null) chaosController = new TowerChaosController();
			Actor.add(chaosController);
			chaosController.start();
		}
		if (feeling == Feeling.CONSTRUCTION && !(this instanceof TowerBossLevel)) {
			if (constructionController == null) constructionController = new TowerConstructionController();
			if (!Actor.all().contains(constructionController)) {
				Actor.add(constructionController);
				constructionController.start();
			}
		}
		ChaosMagicEnergy.syncForCurrentFloor();
		return respawner;
	}

	void resetChaosRespawner() {
		((MobSpawner) super.addRespawner()).resetCooldown();
	}

	@Override
	public float respawnCooldown() {
		if (feeling == Feeling.CHAOS && !(this instanceof TowerBossLevel)
				&& chaosController != null && chaosController.acceleratedSpawning()) {
			return Math.max(5, Math.min(25, 5 * mobCount()));
		}
		return super.respawnCooldown();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("tower_chaos", chaosController);
		bundle.put("tower_construction", constructionController);
		if (seedbeds != null) bundle.put(TOWER_SEEDBEDS, seedbeds.store());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		chaosController = bundle.contains("tower_chaos")
				? (TowerChaosController) bundle.get("tower_chaos") : null;
		constructionController = bundle.contains("tower_construction")
				? (TowerConstructionController) bundle.get("tower_construction") : null;
		if (bundle.contains(TOWER_SEEDBEDS)) {
			seedbeds = new TowerSeedbeds(this);
			seedbeds.restore(bundle.getBundle(TOWER_SEEDBEDS));
		}
	}

	public void resetChallengeSwarm() {
		for (Mob mob : mobs) mob.resetTowerSwarmTracking();
	}

	@Override public void onBeforeActorInit() {
		super.onBeforeActorInit();
		if (Dungeon.isTowerChallenged(NewCycleChallenges.Option.NO_HERBALISM)) {
			if (seedbeds == null) seedbeds = new TowerSeedbeds(this);
			seedbeds.resume();
		}
	}

	@Override public void onBeforeLevelLeave() {
		SwarmIntelTracker tracker = Dungeon.hero == null ? null : Dungeon.hero.buff(SwarmIntelTracker.class);
		if (tracker != null) tracker.detach();
		if (seedbeds != null) seedbeds.pause();
		super.onBeforeLevelLeave();
	}

	public Heap sowSeed(Plant.Seed seed, int cell) {
		return drop(seed, cell, true);
	}

	public void seedHeapChanged(int cell, boolean deposited, boolean sown) {
		if (seedbeds != null) seedbeds.heapChanged(cell, deposited, sown);
	}

	@Override public void occupyCell(Char ch) {
		super.occupyCell(ch);
		if (seedbeds != null && ch == Dungeon.hero) seedbeds.heroEntered(ch.pos);
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.WATER: return Messages.get(TowerLevel.class, "water_name");
			case Terrain.GRASS: return Messages.get(TowerLevel.class, "grass_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT: return Messages.get(TowerLevel.class, "decoration_name");
			default: return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(TowerLevel.class, Dungeon.depth == 1 ? "surface_blocked" : "entrance_desc");
			case Terrain.EXIT:
			case Terrain.UNLOCKED_EXIT: return Messages.get(TowerLevel.class, "exit_desc");
			case Terrain.BOOKSHELF: return Messages.get(TowerLevel.class, "bookshelf_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT: return Messages.get(TowerLevel.class, "decoration_desc");
			default: return super.tileDesc(tile);
		}
	}

	@Override
	protected boolean lakeSwordScabbardGenerationEnabled() {
		return true;
	}

	// Stored as a positive branch depth; UI presents these floors as T1, T2, and so on.
	public static final int BRANCH = 3;
	private int generationTowerFloor = -1;

	private TowerMusicPolicy.State musicState;
	private TowerMusicPolicy.State pendingMusicState;
	private float musicCheckElapsed;
	private float pendingMusicElapsed;
	private float musicStateElapsed;

	{
		color1 = 0x7B2D26;
		color2 = 0xD7B867;
	}

	@Override
	public void playLevelMusic() {
		musicState = currentMusicState(null);
		pendingMusicState = null;
		musicCheckElapsed = 0f;
		pendingMusicElapsed = 0f;
		musicStateElapsed = 0f;
		Music.INSTANCE.play(musicState.track, true, musicState.gain);
	}

	@Override
	public void updateLevelMusic(float elapsed) {
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;
		if (musicState == null) {
			playLevelMusic();
			return;
		}

		musicStateElapsed += elapsed;
		musicCheckElapsed += elapsed;
		if (Actor.processing() || musicCheckElapsed < TowerMusicPolicy.CHECK_INTERVAL) return;

		float evaluationElapsed = musicCheckElapsed;
		musicCheckElapsed = 0f;
		TowerMusicPolicy.State desired = currentMusicState(musicState);
		if (desired == musicState) {
			pendingMusicState = null;
			pendingMusicElapsed = 0f;
			return;
		}

		if (desired != pendingMusicState) {
			pendingMusicState = desired;
			pendingMusicElapsed = 0f;
		} else {
			pendingMusicElapsed += evaluationElapsed;
		}

		boolean lowHealthCritical = desired == TowerMusicPolicy.State.CRITICAL
				&& (long) Dungeon.hero.HP * 3 <= Dungeon.hero.HT;
		float delay = TowerMusicPolicy.transitionDelay(
				musicState, desired, lowHealthCritical);
		boolean escalating = desired.ordinal() > musicState.ordinal();
		if (pendingMusicElapsed < delay
				|| (!escalating && musicStateElapsed < TowerMusicPolicy.MINIMUM_HOLD)) {
			return;
		}

		musicState = desired;
		pendingMusicState = null;
		pendingMusicElapsed = 0f;
		musicStateElapsed = 0f;
		Music.INSTANCE.transitionTo(musicState.track, true, musicState.gain,
				TowerMusicPolicy.fadeOutDuration(musicState),
				TowerMusicPolicy.fadeInDuration(musicState));
	}

	private TowerMusicPolicy.State currentMusicState(TowerMusicPolicy.State current) {
		Hero hero = Dungeon.hero;
		if (hero == null) return TowerMusicPolicy.State.CALM;
		return TowerMusicPolicy.stateWithHysteresis(
				current, hero.HP, hero.HT, visibleHostileCount());
	}

	private int visibleHostileCount() {
		if (heroFOV == null) return 0;
		int visible = 0;
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob.alignment == Char.Alignment.ENEMY
					&& mob.isAlive()
					&& mob.invisible <= 0
					&& mob.pos >= 0
					&& mob.pos < heroFOV.length
					&& heroFOV[mob.pos]) {
				visible++;
			}
		}
		return visible;
	}

	@Override
	protected boolean build() {
		int towerDepth = Dungeon.depth;
		boolean built;
		generationTowerFloor = towerDepth;
		Dungeon.depth = contentDepthForFloor(towerDepth);
		try {
			built = super.build();
		} finally {
			Dungeon.depth = towerDepth;
			generationTowerFloor = -1;
		}
		if (!built) {
			return false;
		}
		if (feeling == Feeling.BARREN) {
			TowerGenerationRules.clearBarrenTerrain(this);
		}
		TowerRoomSanitizer.clearEntranceRoomDecor(this, roomEntrance, entrance());
		TowerGenerationRules.retainSkyIslandDoorLandings(this, rooms);

		for (LevelTransition transition : transitions) {
			if (transition.type == LevelTransition.Type.REGULAR_ENTRANCE) {
				transition.destDepth = Dungeon.depth - 1;
				transition.destBranch = Dungeon.depth == 1 ? 0 : BRANCH;
				transition.destType = Dungeon.depth == 1
						? LevelTransition.Type.REGULAR_ENTRANCE
						: LevelTransition.Type.REGULAR_EXIT;
			} else if (transition.type == LevelTransition.Type.REGULAR_EXIT) {
				transition.destDepth = Dungeon.depth + 1;
				transition.destBranch = BRANCH;
				transition.destType = LevelTransition.Type.REGULAR_ENTRANCE;
			}
		}
		placeAbyssTraps();
		TowerGenerationRules.ensureLaboratoryRewards(this, rooms);
		return true;
	}

	protected void placeAbyssTraps() {
		int randomRange = feeling == Feeling.SKY_ISLAND ? 6 : 3;
		TowerGenerationRules.placeAbyssTraps(this, feeling, Random.Int(randomRange));
	}

	@Override
	protected Feeling randomLevelFeeling() {
		return withLevelFeelingEffects(TowerGenerationRules.randomFeeling(Dungeon.challenges, null));
	}

	@Override
	public boolean activateTransition(Hero hero, LevelTransition transition) {
		if (!Dungeon.towerTransitionAllowed(
				Dungeon.depth, Dungeon.branch, transition.destDepth, transition.destBranch)) {
			GLog.w(Messages.get(TowerLevel.class, "surface_blocked"));
			return false;
		}
		return super.activateTransition(hero, transition);
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> result = new ArrayList<>();
		result.add(roomEntrance = new LibraryHallEntranceRoom());
		result.add(roomExit = new LibraryHallExitRoom());

		int standards = standardRooms(feeling == Feeling.LARGE);
		if (feeling == Feeling.LARGE) {
			standards = (int) Math.ceil(standards * 1.5f);
		}
		for (int i = 0; i < standards; i++) {
			StandardRoom room;
			do {
				room = createTowerRoom();
			} while (!room.setSizeCat(standards - i));
			i += room.sizeFactor() - 1;
			result.add(room);
		}
		if (isShopFloor(towerFloor())) {
			result.add(new TowerShopRoom(towerFloor()));
		}
		for (Class<? extends SpecialRoom> type : TowerSpecialRoomRules.roomTypesForFloor(
				towerFloor(), Dungeon.seed, feeling == Feeling.LARGE, feeling)) {
			result.add(Reflection.newInstance(type));
		}
		for (int i = 0; i < TowerGenerationRules.secretRoomCount(feeling); i++) {
			result.add(SecretRoom.createRoom());
		}
		return result;
	}

	private StandardRoom createTowerRoom() {
		switch (Random.Int(6)) {
			case 0:
				return new LibraryHallRoom();
			case 1:
				return new PillarsRoom();
			case 2:
				return new StatuesRoom();
			case 3:
				return new SegmentedLibraryRoom();
			case 4:
				return new RuinsRoom();
			default:
				return new HallwayRoom();
		}
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		return forceMax ? 9 : 7 + Random.chances(new float[]{1, 2, 1});
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		return 0;
	}

	@Override
	protected Painter painter() {
		return new TowerPainter()
				.setWater(TowerGenerationRules.waterFill(feeling), 4)
				.setGrass(TowerGenerationRules.grassFill(feeling), 3)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected int nTraps() {
		return 4 + Math.min(4, (towerFloor() - 1) / 5);
	}

	@Override
	protected Class<?>[] trapClasses() {
		return TowerTrapRoomTraps.groundTrapClasses();
	}

	@Override
	protected float[] trapChances() {
		return new float[]{4, 4, 3, feeling == Feeling.STATUES ? 0 : 2,
				2, 1, 1, 1, 1, 1, 1, 1, 1, 1};
	}

	@Override
	public int mobLimit() {
		int mobs = 5 + Math.min(4, (towerFloor() - 1) / 3);
		if (feeling == Feeling.LARGE) {
			mobs = (int) Math.ceil(mobs * 1.33f);
		}
		return mobs;
	}

	@Override
	protected Mob createMob(boolean rollForChampion) {
		if (feeling == Feeling.GREAT_LAKE) {
			return TowerMobRules.createNaturalSpawn(TowerMobRules.NaturalSpawnTheme.GREAT_LAKE);
		}
		return TowerMobRules.createNaturalSpawn(feeling == Feeling.SKY_ISLAND
				? TowerMobRules.NaturalSpawnTheme.FLYING_ONLY
				: TowerMobRules.NaturalSpawnTheme.DEFAULT);
	}

	@Override
	protected void onNaturalMobPlaced(Mob mob) {
		if (!(this instanceof TowerBossLevel)) {
			Dungeon.onTowerMobPlaced(mob, openSpace[mob.pos]);
		}
	}

	@Override
	protected boolean canSpawnCharacterAt(Char ch, int cell) {
		return feeling != Feeling.GREAT_LAKE || !(ch instanceof Piranha) || water[cell];
	}

	@Override
	protected void createItems() {
		int actualDepth = Dungeon.depth;
		generationTowerFloor = actualDepth;
		Dungeon.depth = contentDepthForFloor(actualDepth);
		try {
			// Terrain flags are ready here; reset() does not repeat these one-time encounters.
			TowerGenerationRules.placeGreatLakePhantomPiranha(this, roomExit);
			TowerStatueRules.populate(this, roomExit, rooms);
			super.createItems();
			if (feeling == Feeling.SKY_ISLAND) {
				for (int cell : TowerGenerationRules.skyIslandPotionCells(this, rooms)) {
					drop(new PotionOfLevitation(), cell);
				}
			}
			if (feeling == Feeling.RESTAURANT) {
				Item[] food = {new Food(), new Blandfruit(), new MeatPie()};
				ArrayList<Integer> cells = TowerGenerationRules.restaurantItemCells(this, rooms);
				for (int i = 0; i < food.length && i < cells.size(); i++) {
					drop(food[i], cells.get(i));
				}
			}
			TowerGenerationRules.placeTreasureExtraMimics(this, rooms);
		} finally {
			Dungeon.depth = actualDepth;
			generationTowerFloor = -1;
		}
	}

	@Override
	protected NaturalItemMimicDecision naturalItemMimicDecision(Item item, int cell) {
		if (feeling != Feeling.TREASURE) {
			return NaturalItemMimicDecision.DEFAULT;
		}
		return TowerGenerationRules.treasureNaturalItemBecomesMimic(Random.Int(3))
				? NaturalItemMimicDecision.MIMIC
				: NaturalItemMimicDecision.NORMAL;
	}

	@Override
	protected int driedRosePetalProgressDepth() {
		return TowerGenerationRules.driedRosePetalProgressDepth(towerFloor());
	}

	@Override
	protected boolean driedRosePetalGenerationEnabled() {
		return true;
	}

	@Override
	protected boolean driedRosePetalGenerationAllowed(DriedRose rose) {
		return TowerGenerationRules.driedRosePetalGenerationAllowed(
				rose.droppedPetals, rose.isMaxLevel());
	}

	@Override
	protected boolean shouldGenerateNaturalFood() {
		return TowerGenerationRules.shouldGenerateNaturalFood(Dungeon.bossLevel());
	}

	@Override
	protected boolean shouldGenerateLevelFeeling() {
		return TowerGenerationRules.shouldGenerateLevelFeeling(towerFloor(), Dungeon.bossLevel());
	}

	@Override
	public void addItemToSpawn(Item item) {
		Item prepared = TowerGenerationRules.prepareFloorSpawn(item, towerFloor());
		if (prepared != null) {
			super.addItemToSpawn(prepared);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CHINESE_HALL;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CHINESE_HALL;
	}

	private int towerFloor() {
		return generationTowerFloor > 0
				? generationTowerFloor
				: Math.max(1, Dungeon.depth);
	}

	private int contentDepthForFloor(int floor) {
		return legacyContentDepthForFloor(floor);
	}

	public static int keyDepthForGeneration(int towerFloor, int fallbackDepth) {
		return TowerKeyDepth.forGeneration(towerFloor, fallbackDepth);
	}

	public int secretRoomKeyDepth() {
		return keyDepthForGeneration(generationTowerFloor, Dungeon.depth);
	}

	public static int legacyContentDepthForFloor(int floor) {
		return TowerKeyDepth.legacyContentDepth(floor);
	}

	static boolean isShopFloor(int floor) {
		return TowerGenerationRules.isShopFloor(floor);
	}

	static int shopPriceDepth(int floor) {
		return TowerGenerationRules.shopPriceDepth(floor);
	}
}
