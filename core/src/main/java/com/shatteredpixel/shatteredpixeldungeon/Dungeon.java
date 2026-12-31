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

package com.shatteredpixel.shatteredpixeldungeon;

import static com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem.AC_UNEQUIP;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosMagicEnergy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PlantPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.NewCycleHungerProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TowerArmorWear;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SlimeMucus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinBridgeConfig;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.curriculum.AgentMinCurriculum;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.ScrollOfDebug;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.levels.TestArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.treasurehunt.TreasureHuntRecords;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.TowerPotionRules;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CavesLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.DeadEndLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HallsLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.HuntressBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.LastLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.MiningLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonNewBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SewerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.SurfaceTownLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerChampionSpawner;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerDarkness;
import com.shatteredpixel.shatteredpixeldungeon.levels.BossDeathAttribution;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerStyleSchedule;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNegative;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.shatteredpixel.shatteredpixeldungeon.services.cloud.BalanceTelemetry;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.TimeZone;

public class Dungeon {

	//enum of items which have limited spawns, records how many have spawned
	//could all be their own separate numbers, but this allows iterating, much nicer for bundling/initializing.
	public static enum LimitedDrops {
		//limited world drops
		STRENGTH_POTIONS,
		UPGRADE_SCROLLS,
		ARCANE_STYLI,
		ENCH_STONE,
		INT_STONE,
		TRINKET_CATA,
		LAB_ROOM, //actually a room, but logic is the same

		//Health potion sources
		//enemies
		SWARM_HP,
		NECRO_HP,
		BAT_HP,
		WARLOCK_HP,
		//Demon spawners are already limited in their spawnrate, no need to limit their health drops
		//alchemy
		COOKING_HP,
		BLANDFRUIT_SEED,

		//Other limited enemy drops
		SLIME_WEP,
		SKELE_WEP,
		THEIF_MISC,
		GUARD_ARM,
		SHAMAN_WAND,
		DM200_EQUIP,
		DARK_MECHANICAL_FIST_WEAPON,
		GOLEM_EQUIP,
		ROAST_LAMB_WAND,

		//containers
		VELVET_POUCH,
		SCROLL_HOLDER,
		POTION_BANDOLIER,
		MAGICAL_HOLSTER,
		HIKING_BACKPACK,

		//lore documents
		LORE_SEWERS,
		LORE_PRISON,
		LORE_CAVES,
		LORE_CITY,
		LORE_HALLS;


		public int count = 0;

		//for items which can only be dropped once, should directly access count otherwise.
		public boolean dropped(){
			return count != 0;
		}
		public void drop(){
			count = 1;
		}

		public static void reset(){
			for (LimitedDrops lim : values()){
				lim.count = 0;
			}
		}

		public static void store( Bundle bundle ){
			for (LimitedDrops lim : values()){
				bundle.put(lim.name(), lim.count);
			}
		}

		public static void restore( Bundle bundle ){
			for (LimitedDrops lim : values()){
				if (bundle.contains(lim.name())){
					lim.count = bundle.getInt(lim.name());
				} else {
					lim.count = 0;
				}
				
			}

			//pre-v2.2.0 saves
			if (Dungeon.version < 750
					&& Dungeon.isChallenged(Challenges.NO_SCROLLS)
					&& UPGRADE_SCROLLS.count > 0){
				//we now count SOU fully, and just don't drop every 2nd one
				UPGRADE_SCROLLS.count += UPGRADE_SCROLLS.count-1;
			}
		}

	}

	public static int challenges;
	public static int mobsToChampion;
	public static int skin;

	public static Hero hero;
	public static Level level;

	public static QuickSlot quickslot = new QuickSlot();
	
	public static int depth;
	//determines path the hero is on. Current uses:
	// 0 is the default path
	// 1 is for quest sub-floors
	public static int branch;

	//keeps track of what levels the game should try to load instead of creating fresh
	public static ArrayList<Integer> generatedLevels = new ArrayList<>();
	private static final TowerStyleSchedule towerStyleSchedule = new TowerStyleSchedule();
	private static int towerBossOverrideDepth;
	private static String towerBossOverrideId;

	public static int gold;
	public static int energy;
	public static int talent_item;
	public static int eat_item;
	public static HashSet<Integer> chapters;

	public static SparseArray<ArrayList<Item>> droppedItems;
	public static SparseArray<ArrayList<Item>> portedItems;

	//first variable is only assigned when game is started, second is updated every time game is saved
	public static int initialVersion;
	public static int version;
	public static final int LEGACY_RULES_VERSION = 0;
	public static final int CURRENT_RULES_VERSION = 1;
	public static int rulesVersion = LEGACY_RULES_VERSION;
	public static int generationVersion;
	public static ContentPlan.Profile contentProfile;
	public static int generatedSupplyFloors;
	public static List<Talent> negativeTalentOrder = Collections.emptyList();

	public static boolean daily;
	public static boolean dailyReplay;
	public static String customSeedText = "";
	public static long seed;
	public static long lastPlayed;
    public static boolean droneVison;
	public static boolean newCycle;
	public static volatile NewCycleChallenges newCycleChallenges = NewCycleChallenges.unconfigured();
	private static TowerChampionSpawner towerChampions = new TowerChampionSpawner();
	private static Bundle towerChallengeState = new Bundle();
	public static String newCycleSourceGameID;
	private static boolean deathReportSubmitted;

	//we initialize the seed separately so that things like interlevelscene can access it early
	public static void initSeed(){
		if (daily) {
			//Ensures that daily seeds are not in the range of user-enterable seeds
			seed = SPDSettings.lastDaily() + DungeonSeed.TOTAL_SEEDS;
			DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
			format.setTimeZone(TimeZone.getTimeZone("UTC"));
			customSeedText = format.format(new Date(SPDSettings.lastDaily()));
		} else if (!SPDSettings.customSeed().isEmpty()){
			customSeedText = SPDSettings.customSeed();
			seed = DungeonSeed.convertFromText(customSeedText);
		} else {
			customSeedText = "";
			seed = DungeonSeed.randomSeed();
		}
	}
	
	public static void init() {

		initialVersion = version = Game.versionCode;
		rulesVersion = CURRENT_RULES_VERSION;
		generationVersion = GenerationPlan.CURRENT_VERSION;
		contentProfile = null;
		generatedSupplyFloors = 0;
		negativeTalentOrder = Collections.unmodifiableList(
				Talent.getNegativeTalent(seed, Talent.currentNegativeTalentPool()));
		newCycle = false;
		newCycleChallenges = NewCycleChallenges.unconfigured();
		towerChampions = new TowerChampionSpawner();
		towerChallengeState = new Bundle();
		newCycleSourceGameID = null;
		challenges = SPDSettings.challenges();
		mobsToChampion = -1;
		deathReportSubmitted = false;

		Actor.clear();
		Actor.resetNextID();

		GenerationPlan.initialRun(seed, challenges, LimitedDrops.LAB_ROOM.count, generationVersion).apply();
		Random.resetGenerators();
		
		Statistics.reset();
		TreasureHuntRecords.reset();
		WhaleChallengeRun.reset();
		Notes.reset();

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;
		
		depth = 1;
		branch = 0;
		generatedLevels.clear();
		towerStyleSchedule.reset();
		clearTowerBossOverride();

		gold = 0;
		energy = 0;
		talent_item=0;
		resetRunLimitedCounters();

		droppedItems = new SparseArray<>();
		portedItems = new SparseArray<>();

		LimitedDrops.reset();
		
		chapters = new HashSet<>();
		
		Ghost.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();
		Imp.Quest.reset();

		hero = new Hero();
		hero.live();
		
		Badges.reset();
		skin=GamesInProgress.skin;
		HeroRandomizer.setupNewRun( hero, GamesInProgress.selectedClass );
		if (generationVersion >= ContentPlan.VERSION) {
			contentProfile = new ContentPlan.Profile(seed, challenges, GamesInProgress.selectedClass, hero.randomMode);
		}
		GamesInProgress.selectedClass.initHero( hero );
		BalanceTelemetry.start();
	}

	public static void reinit() {
		reinit(false, null);
	}

	static void reinitForNewCycle(String sourceGameID) {
		reinit(true, sourceGameID);
	}

	private static void reinit(boolean newCycleRun, String sourceGameID) {
		initialVersion = version = Game.versionCode;
		rulesVersion = CURRENT_RULES_VERSION;
		generationVersion = GenerationPlan.CURRENT_VERSION;
		contentProfile = null;
		generatedSupplyFloors = 0;
		negativeTalentOrder = Collections.unmodifiableList(
				Talent.getNegativeTalent(seed, Talent.currentNegativeTalentPool()));
		newCycle = newCycleRun;
		newCycleChallenges = NewCycleChallenges.unconfigured();
		towerChampions = new TowerChampionSpawner();
		towerChallengeState = new Bundle();
		newCycleSourceGameID = sourceGameID;
		challenges = newCycleRun ? 0 : SPDSettings.challenges();
		mobsToChampion = -1;
		deathReportSubmitted = false;
		Hero heroCopy=hero;

		Actor.clear();
		Actor.resetNextID();

		GenerationPlan.initialRun(seed, challenges, LimitedDrops.LAB_ROOM.count, generationVersion).apply();
		Random.resetGenerators();

		Statistics.reset();
		TreasureHuntRecords.reset();
		WhaleChallengeRun.reset();

		Notes.reset();

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;

		depth = 0;
		branch = 0;
		generatedLevels.clear();
		towerStyleSchedule.reset();
		clearTowerBossOverride();

		gold = 0;
		energy = 0;
		talent_item=0;
		resetRunLimitedCounters();

		droppedItems = new SparseArray<>();
		portedItems = new SparseArray<>();

		LimitedDrops.reset();

		chapters = new HashSet<>();

		Ghost.Quest.reset();
		Wandmaker.Quest.reset();
		Blacksmith.Quest.reset();
		Imp.Quest.reset();

		hero = heroCopy;
		hero.live();
		if (generationVersion >= ContentPlan.VERSION) {
			contentProfile = new ContentPlan.Profile(seed, challenges, hero.heroClass, hero.randomMode);
		}

		ArrayList<Item> allItems = (ArrayList<Item>) hero.belongings.backpack.items.clone();
		hero.belongings.backpack.items.clear();
		for(Item item:allItems){
			item.collect();
		}
        //HeroClass.doChallengeSpawn(hero);

		Badges.reset();
		BalanceTelemetry.start();


	}

	public static void reinit(boolean ignored) {
		reinit();
	}

	static void resetRunLimitedCounters() {
		eat_item = 0;
	}

	public static boolean isChallenged( int mask ) {
		return !newCycle && (challenges & mask) != 0;
	}

	private static boolean supportsTowerChallenges(boolean newCycleRun, int dungeonChallenges) {
		return newCycleRun || (dungeonChallenges & Challenges.TEST_MODE) != 0;
	}

	public static boolean canOpenTowerChallengesAtSurface() {
		return supportsTowerChallenges(newCycle, challenges) && depth == 0 && branch == 0
				&& level instanceof SurfaceTownLevel && hero != null && hero.isAlive()
				&& (newCycle || newCycleChallenges.confirmed()
				|| (Statistics.deepestTowerFloor == 0 && !levelHasBeenGenerated(1, TowerLevel.BRANCH)));
	}

	public static void onTowerMobPlaced(Mob mob, boolean openSpace) {
		if (isTowerChallenged(NewCycleChallenges.Option.CHAMPION_ENEMIES)) {
			towerChampions.onSpawn(mob, openSpace);
		}
	}

	public static boolean isTowerChallenged(NewCycleChallenges.Option option) {
		return isTowerChallenged(option, depth, branch);
	}

	public static boolean isTowerChallenged(NewCycleChallenges.Option option, int floor, int floorBranch) {
		return floorBranch == TowerLevel.BRANCH && floor >= 1
				&& supportsTowerChallenges(newCycle, challenges) && newCycleChallenges.active(option);
	}

	public static synchronized boolean confirmNewCycleChallenges(Collection<String> ids) {
		if (!canOpenTowerChallengesAtSurface() || newCycleChallenges.confirmed()) {
			return false;
		}
		NewCycleChallenges selection = newCycleChallenges.confirm(ids);
		try {
			Actor.fixTime();
			updateLevelExplored();
			Bundle snapshot = gameBundle();
			selection.store(snapshot);
			SaveManager.saveGame(GamesInProgress.curSlot, snapshot);
		} catch (IOException error) {
			ShatteredPixelDungeon.reportException(error);
			return false;
		}
		newCycleChallenges = selection;
		GamesInProgress.set(GamesInProgress.curSlot);
		return true;
	}

	public static boolean levelHasBeenGenerated(int depth, int branch){
		return generatedLevels.contains(generatedLevelKey(depth, branch));
	}

	public static int scheduleTowerBossOverride(String id) {
		if (branch != TowerLevel.BRANCH || depth < 1 || !isChallenged(Challenges.TEST_MODE)) return 0;
		int target = TowerBossGenerator.nextBossDepthAfter(depth);
		while (target > 0 && levelHasBeenGenerated(target, branch)) {
			target = TowerBossGenerator.nextBossDepthAfter(target);
		}
		if (!TowerBossGenerator.canOverrideAt(id, target)) return 0;
		towerBossOverrideDepth = target;
		towerBossOverrideId = id;
		return target;
	}

	public static String towerBossOverrideAt(int depth, int branch) {
		return towerBossOverrideId != null && branch == TowerLevel.BRANCH
				&& depth == towerBossOverrideDepth && isChallenged(Challenges.TEST_MODE)
				? towerBossOverrideId : null;
	}

	private static void clearTowerBossOverride() {
		towerBossOverrideDepth = 0;
		towerBossOverrideId = null;
	}

	static void storeTowerBossOverride(Bundle bundle) {
		if (towerBossOverrideId != null) {
			bundle.put(TOWER_BOSS_OVERRIDE_DEPTH, towerBossOverrideDepth);
			bundle.put(TOWER_BOSS_OVERRIDE_ID, towerBossOverrideId);
		}
	}

	static void restoreTowerBossOverride(Bundle bundle) {
		clearTowerBossOverride();
		if (!bundle.contains(TOWER_BOSS_OVERRIDE_ID)) return;
		String id = bundle.getString(TOWER_BOSS_OVERRIDE_ID);
		int target = bundle.getInt(TOWER_BOSS_OVERRIDE_DEPTH);
		if (TowerBossGenerator.canOverrideAt(id, target)) {
			towerBossOverrideDepth = target;
			towerBossOverrideId = id;
		}
	}

	static int generatedLevelKey(int depth, int branch) {
		if (branch == TowerLevel.BRANCH) {
			return Integer.MIN_VALUE + depth;
		}
		return depth + 1000 * branch;
	}
	
	public static Level newLevel() {
		if (Dungeon.level != null) Dungeon.level.onBeforeLevelLeave();
		Dungeon.level = null;
		Actor.clear();
		
		Level level;
		Level curriculumLevel;
		Class<? extends Level> towerLevelClass = towerLevelClassForLocation(depth, branch);
		if (towerLevelClass != null) {
			level = Reflection.newInstance(towerLevelClass);
		} else if (TestArenaLevel.isLocation(depth, branch)
				&& Dungeon.isChallenged(Challenges.TEST_MODE)) {
			level = new TestArenaLevel();
		} else if ((curriculumLevel = AgentMinCurriculum.createLevel(depth, branch)) != null) {
			level = curriculumLevel;
		} else if (branch == 0) {
			switch (depth) {
				/*
				case 1:
					level = new SewerBossLevel();
					break;
				case 2:
					level = new PrisonBossLevel();
					break;
				case 3:
					level = new CavesBossLevel();
					break;
				case 4:
					level = new CityBossLevel();
					break;
				case 5:
					level = new HallsLevel();
					break;
				case 6:
					level = new HallsBossLevel();
					break;

				 */
				case 0:
					level = new SurfaceTownLevel();
					break;
				case 1:
					//level = new SewerBossLevel();
					//break;
				case 2:
					//level = new HallsBossLevel();
					//break;
				case 3:
				case 4:
					level = new SewerLevel();
					break;
				case 5:
					level = new SewerBossLevel();
					break;
				case 6:
				case 7:
				case 8:
				case 9:
					level = new PrisonLevel();
					break;
				case 10:
					Random.pushGenerator(seed+1000000L);
					try {
						level = Random.Int(2) == 0 ? new PrisonBossLevel() : new PrisonNewBossLevel();
					} finally {
						Random.popGenerator();
					}
					break;
				case 11:
				case 12:
				case 13:
				case 14:
					level = new CavesLevel();
					break;
				case 15:
					level = huntressBossForSeed(seed)
							? new HuntressBossLevel()
							: new CavesBossLevel();
					break;
				case 16:
				case 17:
				case 18:
				case 19:
					level = new CityLevel();
					break;
				case 20:
					level = new CityBossLevel();
					break;
				case 21:
				case 22:
				case 23:
				case 24:
					level = new HallsLevel();
					break;
				case 25:
					level = new HallsBossLevel();
					break;
				case 26:
					level = new LastLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else if (branch == VaultLevel.BRANCH) {
			if (depth < 17 || depth > 19) throw new IllegalStateException("Invalid vault depth: " + depth);
			level = new VaultLevel();
		} else if (branch == 1) {
			switch (depth) {
				case ExtractionRaidLevel.DEPTH:
					level = new ExtractionRaidLevel();
					break;
				case 11:
				case 12:
				case 13:
				case 14:
					level = new MiningLevel();
					break;
				default:
					level = new DeadEndLevel();
			}
		} else {
			level = new DeadEndLevel();
		}



		//dead end levels get cleared, don't count as generated
		if (!(level instanceof DeadEndLevel)) {
			//this assumes that we will never have a depth value outside the range 0 to 999
			// or -500 to 499, etc.
			int generatedLevelKey = generatedLevelKey(depth, branch);
			if (!generatedLevels.contains(generatedLevelKey)) {
				generatedLevels.add(generatedLevelKey);
			}

			if (depth > Statistics.deepestFloor && branch == 0) {
				Statistics.deepestFloor = depth;
				if(hero.pointsNegative(Talent.USURY)>0){
					int pp=100+50*hero.pointsNegative(Talent.USURY);
					gold -=pp;
					GLog.w(Messages.get(Talent.USURY,Talent.USURY.name()+".interest",pp));
				}
				if (hero.pointsInTalent(Talent.TREASURE_SENSE) > Random.Int(6)) {
					Buff.affect(hero, Awareness.class, Awareness.DURATION);
				}

				Statistics.completeNoKillingFloor(branch);
			}
			if (depth > Statistics.deepestTowerFloor && branch == TowerLevel.BRANCH) {
				Statistics.deepestTowerFloor = depth;
				Statistics.completeNoKillingFloor(branch);
			}
		}

		Statistics.qualifiedForBossRemainsBadge = false;
		
		level.create();
		if (level instanceof TowerBossLevel && depth == towerBossOverrideDepth) {
			clearTowerBossOverride();
		}

		
		if (branch == 0 || branch == TowerLevel.BRANCH) {
			Statistics.beginNoKillingFloor(branch, !bossLevel());
		}
		Statistics.qualifiedForBossChallengeBadge = false;
		
		return level;
	}

	static Class<? extends Level> towerLevelClassForLocation(int depth, int branch) {
		Class<? extends TowerLevel> styleClass = towerStyleLevelClassForLocation(depth, branch);
		if (styleClass == null) {
			return null;
		}
		return depth % TowerBossLevel.FLOORS_PER_BOSS == 0
				? TowerBossLevel.class
				: styleClass;
	}

	public static Class<? extends TowerLevel> towerStyleLevelClassForLocation(int depth, int branch) {
		if (branch != TowerLevel.BRANCH || depth < 1) {
			return null;
		}
		return towerStyleSchedule.levelClassForFloor(depth, seed).asSubclass(TowerLevel.class);
	}

	public static String towerTilesTexForLocation(int depth, int branch) {
		if (branch != TowerLevel.BRANCH || depth < 1) {
			return null;
		}
		return towerStyleSchedule.tilesTexForFloor(depth, seed);
	}

	public static String towerWaterTexForLocation(int depth, int branch) {
		if (branch != TowerLevel.BRANCH || depth < 1) {
			return null;
		}
		return towerStyleSchedule.waterTexForFloor(depth, seed);
	}

	public static int displayDepthForLocation(int depth, int branch) {
		return branch == TowerLevel.BRANCH ? -depth : depth;
	}

	public static String displayDepthLabel(int depth, int branch) {
		return branch == TowerLevel.BRANCH
				? "T" + depth
				: Integer.toString(depth);
	}

	public static boolean towerTransitionAllowed(int sourceDepth, int sourceBranch,
			int targetDepth, int targetBranch) {
		return sourceDepth != 1 || sourceBranch != TowerLevel.BRANCH
				|| targetDepth != 0 || targetBranch != 0;
	}

	public static boolean returnTeleportLocationAllowed(int depth, int branch) {
		if (branch == TowerLevel.BRANCH) {
			return depth >= 1;
		}
		return branch == 0 && depth >= 1 && depth <= 30;
	}

	public static boolean returnTeleportMarkerLocationAllowed(int depth, int branch) {
		return returnTeleportLocationAllowed(depth, branch);
	}

	public static boolean warpBeaconMarkerLocationAllowed(int depth, int branch) {
		if (branch == TowerLevel.BRANCH) return depth >= 1;
		if (branch == 0) return depth >= 0 && depth <= 30;
		return ExtractionRaidLevel.isRaidLocation(depth, branch);
	}

	public static boolean warpBeaconMarkerPlacementAllowed() {
		return level != null && warpBeaconMarkerLocationAllowed(depth, branch);
	}

	public static boolean warpBeaconReturnAllowed(int targetDepth, int targetBranch,
			int targetPos, boolean targetPositionAllowed) {
		if (hero == null || level == null
				|| !warpBeaconMarkerLocationAllowed(depth, branch)
				|| !warpBeaconMarkerLocationAllowed(targetDepth, targetBranch)
				|| !returnTeleportPositionAllowed(hero.pos)) {
			return false;
		}

		boolean sameFloor = sameLocation(depth, branch, targetDepth, targetBranch);
		if (sameFloor) {
			return returnTeleportPositionAllowed(targetPos)
					&& returnTeleportPositionsConnected(hero.pos, targetPos);
		}

		return returnTeleportInterfloorSupported() && !level.locked
				&& returnTeleportInterfloorLocationAllowed(depth, branch)
				&& returnTeleportInterfloorLocationAllowed(targetDepth, targetBranch)
				&& branch == targetBranch && targetPositionAllowed;
	}

	private static boolean returnTeleportInterfloorLocationAllowed(int depth, int branch) {
		return returnTeleportLocationAllowed(depth, branch)
				&& (branch == 0 || branch == TowerLevel.BRANCH);
	}

	public static boolean returnTeleportMarkerAllowed(int depth, int branch,
			boolean markerWasSetOnAllowedFloor) {
		return markerWasSetOnAllowedFloor && returnTeleportMarkerLocationAllowed(depth, branch);
	}

	public static boolean sameLocation(int firstDepth, int firstBranch,
			int secondDepth, int secondBranch) {
		return firstDepth == secondDepth && firstBranch == secondBranch;
	}

	public static int passageReturnDepth(int depth) {
		return Math.max(1, depth - 1 - (depth - 2) % 5);
	}

	public static int passageReturnBranch(int branch) {
		return branch == TowerLevel.BRANCH ? TowerLevel.BRANCH : 0;
	}

	static boolean returnTeleportRouteAllowed(int sourceDepth, int sourceBranch,
			boolean sourceFloorLocked, boolean sourcePositionAllowed,
			int targetDepth, int targetBranch, boolean targetPositionAllowed) {
		boolean sameFloor = sameLocation(sourceDepth, sourceBranch, targetDepth, targetBranch);
		boolean locationsAllowed = sameFloor
				? returnTeleportMarkerLocationAllowed(sourceDepth, sourceBranch)
						&& returnTeleportMarkerLocationAllowed(targetDepth, targetBranch)
				: returnTeleportInterfloorLocationAllowed(sourceDepth, sourceBranch)
						&& returnTeleportInterfloorLocationAllowed(targetDepth, targetBranch);
		return locationsAllowed && (sameFloor || sourceBranch == targetBranch)
				&& sourcePositionAllowed && targetPositionAllowed
				&& (sameFloor || !sourceFloorLocked);
	}

	public static boolean returnTeleportPositionAllowed(int pos) {
		if (level == null || level.passable == null || level.avoid == null
				|| level.transitions == null || pos < 0 || pos >= level.length()) {
			return false;
		}

		boolean[] traversable = BArray.or(level.passable, level.avoid, null);
		if (!traversable[pos]) {
			return false;
		}
		if (level.locked && bossLevel()) {
			return level.isBossTeleportPositionAllowed(pos);
		}

		PathFinder.buildDistanceMap(pos, traversable);
		for (int cell = 0; cell < level.length(); cell++) {
			if (traversable[cell] && !level.secret[cell]
					&& PathFinder.distance[cell] < Integer.MAX_VALUE) {
				return true;
			}
		}
		return false;
	}

	private static boolean returnTeleportPositionsConnected(int source, int target) {
		if (level == null || level.passable == null || level.avoid == null
				|| source < 0 || source >= level.length()
				|| target < 0 || target >= level.length()) {
			return false;
		}
		boolean[] traversable = BArray.or(level.passable, level.avoid, null);
		if (!traversable[source] || !traversable[target]) {
			return false;
		}
		PathFinder.buildDistanceMap(target, traversable);
		return PathFinder.distance[source] < Integer.MAX_VALUE;
	}

	public static boolean huntressBossForSeed(long runSeed) {
		return Random.seeded(runSeed + 1500000L).nextInt(2) == 1;
	}
	
	public static void resetLevel() {
		
		Actor.clear();
		
		level.reset();
		switchLevel( level, level.entrance() );
	}

	public static long seedCurDepth(){
		return seedForDepth(depth, branch);
	}

	public static long seedForDepth(int depth, int branch){
		return seedForDepth(seed, depth, branch);
	}

	public static long seedForDepth(long runSeed, int depth, int branch){
		int lookAhead = depth;
		lookAhead += 30*branch; //Assumes depth is always 1-30, and branch is always 0 or higher
		java.util.Random rng = Random.seeded(runSeed);
		for (int i = 0; i < lookAhead; i++) rng.nextLong();
		return rng.nextLong();
	}
	
	public static boolean shopOnLevel() {
		return depth == 6 || depth == 11 || depth == 16;
	}
	
	public static boolean bossLevel() {
		return bossLevel(depth, branch);
	}
	
	public static boolean bossLevel( int depth ) {
		return depth == 5 || depth == 10 || depth == 15 || depth == 20 || depth == 25;
	}

	public static boolean bossLevel( int depth, int branch ) {
		return branch == 0
				? bossLevel(depth)
				: branch == TowerLevel.BRANCH
						&& depth > 0 && depth % TowerBossLevel.FLOORS_PER_BOSS == 0;
	}

	//Value used for scaling damage, effects, and depth-dependent combat stats.
	//Uses 30 in the high tower and 26 while ascending the main dungeon.
	public static int scalingDepth(){
		if (branch == TowerLevel.BRANCH) {
			return 30;
		} else if (Dungeon.hero != null && Dungeon.hero.buff(AscensionChallenge.class) != null){
			return 26;
		} else {
			return depth;
		}
	}

	private static boolean returnTeleportSameFloorSupported() {
		return Dungeon.level != null
				&& (Dungeon.hero == null || Dungeon.hero.belongings.getItem(Amulet.class) == null);
	}

	private static boolean returnTeleportInterfloorSupported() {
		return returnTeleportSameFloorSupported()
				&& (branch == 0 || branch == TowerLevel.BRANCH)
				&& !(Dungeon.level instanceof MiningLevel)
				&& !(Dungeon.level instanceof ExtractionRaidLevel)
				&& !(Dungeon.level instanceof TestArenaLevel);
	}

	public static boolean interfloorTeleportAllowed(){
		return returnTeleportInterfloorSupported() && !Dungeon.level.locked;
	}

	public static boolean returnTeleportAllowed() {
		return returnTeleportInterfloorLocationAllowed(depth, branch)
				&& interfloorTeleportAllowed()
				&& (hero == null || returnTeleportPositionAllowed(hero.pos));
	}

	public static boolean returnTeleportMarkerPlacementAllowed() {
		return returnTeleportMarkerLocationAllowed(depth, branch)
				&& returnTeleportSameFloorSupported();
	}

	public static boolean returnTeleportAllowed(int targetDepth, int targetBranch,
			int targetPos, boolean targetPositionAllowed) {
		if (hero == null) {
			return false;
		}
		boolean sameFloor = sameLocation(depth, branch, targetDepth, targetBranch);
		if (sameFloor) {
			targetPositionAllowed = returnTeleportPositionAllowed(targetPos)
					&& returnTeleportPositionsConnected(hero.pos, targetPos);
		}
		return (sameFloor ? returnTeleportSameFloorSupported() : returnTeleportInterfloorSupported())
				&& returnTeleportRouteAllowed(
						depth, branch, level.locked, returnTeleportPositionAllowed(hero.pos),
						targetDepth, targetBranch, targetPositionAllowed);
	}
	
	public static void switchLevel( final Level level, int pos ) {
		switchLevel(level, pos, true, true);
	}

	public static final class LevelDeparture {
		private final int sourceDepth;
		private final int sourceBranch;
		private final Bundle sourceSnapshot;

		private LevelDeparture(int sourceDepth, int sourceBranch, Bundle sourceSnapshot) {
			this.sourceDepth = sourceDepth;
			this.sourceBranch = sourceBranch;
			this.sourceSnapshot = sourceSnapshot;
		}
	}

	/** Capture changed source state after its baseline save and before loading the destination. */
	public static synchronized LevelDeparture prepareLevelDeparture(int destinationDepth, int destinationBranch) {
		if (sameLocation(depth, branch, destinationDepth, destinationBranch) || !(level instanceof TowerLevel)) {
			return null;
		}
		boolean darkness = isTowerChallenged(NewCycleChallenges.Option.DARKNESS);
		boolean swarm = isTowerChallenged(NewCycleChallenges.Option.SWARM_INTELLIGENCE);
		if (!darkness && !swarm) return null;

		TowerLevel source = (TowerLevel) level;
		if (swarm) source.resetChallengeSwarm();
		Bundle sourceSnapshot;
		if (darkness) {
			sourceSnapshot = TowerDarkness.sourceSnapshot(source, hero);
		} else {
			sourceSnapshot = new Bundle();
			sourceSnapshot.put(LEVEL, source);
		}
		return new LevelDeparture(depth, branch, sourceSnapshot);
	}

	public static synchronized void switchLevel(Level destination, int pos, LevelDeparture departure) throws IOException {
		if (departure == null) {
			switchLevel(destination, pos);
			return;
		}

		// Publish the destination only when its save also references the updated source shard.
		switchLevel(destination, pos, true, false);
		Actor.fixTime();
		updateLevelExplored();
		Bundle game = gameBundle();
		SaveManager.putLevel(game, departure.sourceDepth, departure.sourceBranch, departure.sourceSnapshot);
		SaveManager.saveGame(GamesInProgress.curSlot, game);
		GamesInProgress.set(GamesInProgress.curSlot);
	}

	/** Installs a committed whale floor without ordinary ally transfer or an implicit save. */
	public static void installWhaleLevel(final Level destination, int pos, int targetDepth, int targetBranch) {
		if (destination == null || !((targetDepth == 0 && targetBranch == 0)
				|| WhaleArenaLevel.isAddress(targetDepth, targetBranch)) || pos < 0 || pos >= destination.length()
				|| destination.invalidHeroPos(pos)) {
			throw new IllegalArgumentException("Invalid whale transition destination");
		}
		// Unlike ordinary transitions, the whale transaction loads both shards without
		// clearing the registry. Retire the source actors before installing the target.
		// Otherwise they keep taking turns and their IDs collide when the source is decoded.
		Actor.clear();
		depth = targetDepth;
		branch = targetBranch;
		switchLevel(destination, pos, false, false);
	}

	private static void switchLevel(final Level level, int pos, boolean restoreHeldAllies, boolean saveAfterInstall) {
		if (Dungeon.level != null && Dungeon.level != level) Dungeon.level.onBeforeLevelLeave();

		//Position of -2 specifically means trying to place the hero the exit
		if (pos == -2){
			LevelTransition t = level.getTransition(LevelTransition.Type.REGULAR_EXIT);
			if (t != null) pos = t.cell();
		}

		//Place hero at the entrance if they are out of the map (often used for pos = -1)
		// or if they are in invalid terrain terrain (except in the mining level, where that happens normally)
		if (pos < 0 || pos >= level.length() || level.invalidHeroPos(pos)){
			pos = level.getTransition(null).cell();
		}
		PathFinder.setMapSize(level.width(), level.height());
		
		Dungeon.level = level;
		hero.pos = pos;
		if (restoreHeldAllies) {
			Wandmaker.Quest.checkBookQuestCompletion(depth, branch, hero.belongings);
			Badges.validateTowerProgress(depth, branch);
		}
		NewCycleHungerProtection.updateForCurrentFloor(hero);
		TowerArmorWear.updateForCurrentFloor(hero);

		if (restoreHeldAllies && hero.buff(AscensionChallenge.class) != null){
			hero.buff(AscensionChallenge.class).onLevelSwitch();
		}

		if (restoreHeldAllies) Mob.restoreAllies( level, pos );

		level.onBeforeActorInit();
		Actor.init();
		if (!(level instanceof VaultLevel)) {
			for (Item item : hero.belongings) {
				if (item instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose) {
					((com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose) item).reconnectGhostAfterVault();
				}
			}
		}
		if (restoreHeldAllies) TowerPotionRules.moveExcessToGround(hero);
		ActionIndicator.reconcileActionState();
		ActionIndicator1.reconcileActionState();

		level.addRespawner();
		ChaosMagicEnergy.syncForCurrentFloor();
		
		for(Mob m : level.mobs){
			if (m.pos == hero.pos && !Char.hasProp(m, Char.Property.IMMOVABLE)){
				//displace mob
				for(int i : PathFinder.NEIGHBOURS8){
					if (Actor.findChar(m.pos+i) == null && level.passable[m.pos + i]){
						m.pos += i;
						break;
					}
				}
			}
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement.sync(m, level);
		}
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement.sync(hero, level);
		
		Light light = hero.buff( Light.class );
		hero.viewDistance = light == null ? level.viewDistance : Math.max( Light.DISTANCE, level.viewDistance );
		if(!hero.buffs( Light.class ).isEmpty() && hero.viewDistance == Light.DISTANCE && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT) && Dungeon.isChallenged(Challenges.DARKNESS)){
			hero.viewDistance = 4;

		}
		hero.curAction = hero.lastAction = null;

		observe();

		if (saveAfterInstall) {
			try {
				saveAll();
			} catch (IOException e) {
				ShatteredPixelDungeon.reportException(e);
				/*This only catches IO errors. Yes, this means things can go wrong, and they can go wrong catastrophically.
				But when they do the user will get a nice 'report this issue' dialogue, and I can fix the bug.*/
			}
		}
	}

	public static void dropToChasm( Item item ) {
		int depth = chasmDropDepthForLocation(Dungeon.depth, Dungeon.branch);
		int locationKey = chasmDropKeyForLocation(Dungeon.depth, Dungeon.branch);
		ArrayList<Item> dropped = Dungeon.droppedItems.get( locationKey );
		if (dropped == null) {
			Dungeon.droppedItems.put( locationKey, dropped = new ArrayList<>() );
		}
		dropped.add( item );
	}

	public static void queuePortedItem(Item item, int depth, int branch) {
		if (item == null) return;
		if (portedItems == null) portedItems = new SparseArray<>();
		int locationKey = droppedItemsKeyForLocation(depth, branch);
		ArrayList<Item> ported = portedItems.get(locationKey);
		if (ported == null) {
			portedItems.put(locationKey, ported = new ArrayList<>());
		}
		ported.add(item);
	}

	public static ArrayList<Item> takePortedItems(int depth, int branch) {
		if (portedItems == null) return null;
		int locationKey = droppedItemsKeyForLocation(depth, branch);
		ArrayList<Item> ported = portedItems.get(locationKey);
		if (ported != null) portedItems.remove(locationKey);
		return ported;
	}

	public static int droppedItemsKeyForLocation(int depth, int branch) {
		return branch == VaultLevel.BRANCH ? -2000-depth : branch == TowerLevel.BRANCH ? Integer.MIN_VALUE + depth : depth;
	}

	public static int fallDepthForLocation(int depth, int branch) {
		return branch == VaultLevel.BRANCH ? depth : branch == TowerLevel.BRANCH ? Math.max(1, depth - 1) : depth + 1;
	}

	public static int chasmDropDepthForLocation(int depth, int branch) {
		return branch == VaultLevel.BRANCH ? depth : branch == TowerLevel.BRANCH ? Math.max(1, depth - 1) : depth + 1;
	}

	public static int chasmDropKeyForLocation(int depth, int branch) {
		int destinationDepth = chasmDropDepthForLocation(depth, branch);
		return (branch == VaultLevel.BRANCH || branch == TowerLevel.BRANCH) && destinationDepth > 0
				? droppedItemsKeyForLocation(destinationDepth, branch)
				: destinationDepth;
	}

	public static int deepestTowerFloorInGeneratedLevels(int[] generated) {
		int deepest = 0;
		if (generated == null) {
			return deepest;
		}
		for (int key : generated) {
			if (key >= Integer.MIN_VALUE && key < Integer.MIN_VALUE + 1_000_000_000) {
				deepest = Math.max(deepest, key - Integer.MIN_VALUE);
			}
		}
		return deepest;
	}

	public static boolean levelTransitionAllowed(int depth, int branch, LevelTransition.Type type) {
		if (WhaleArenaLevel.isAddress(depth, branch)) return false;
		if (type == LevelTransition.Type.REGULAR_EXIT) {
			return branch == TowerLevel.BRANCH || (branch == 0 && depth < 26);
		}
		if (type == LevelTransition.Type.REGULAR_ENTRANCE) {
			return true;
		}
		return true;
	}

	public static void rebuildBackpack(Hero target, boolean addChallengeSpawn) {
		if (target == null || target.belongings == null || target.belongings.backpack == null) {
			return;
		}
		ArrayList<Item> items = new ArrayList<>(target.belongings.backpack.items);
		target.belongings.backpack.items.clear();
		for (Item item : items) {
			if (!item.collect(target.belongings.backpack)) {
				target.belongings.backpack.items.add(item);
			}
		}
		if (addChallengeSpawn) {
			HeroClass.doChallengeSpawn(target);
		}
	}

	public static boolean posNeeded() {
		//2 POS each floor set
		int posLeftThisSet = 2 - (LimitedDrops.STRENGTH_POTIONS.count - (depth / 5) * 2);
		if (posLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);

		//pos drops every two floors, (numbers 1-2, and 3-4) with a 50% chance for the earlier one each time.
		int targetPOSLeft = 2 - floorThisSet/2;
		if (floorThisSet % 2 == 1 && Random.Int(2) == 0) targetPOSLeft --;

		if (targetPOSLeft < posLeftThisSet) return true;
		else return false;

	}
	
	public static boolean souNeeded() {
		int souLeftThisSet;
		//3 SOU each floor set
		souLeftThisSet = 3 - (LimitedDrops.UPGRADE_SCROLLS.count - (depth / 5) * 3);
		if (souLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < souLeftThisSet;
	}
	
	public static boolean asNeeded() {
		//1 AS each floor set
		int asLeftThisSet = 1 - (LimitedDrops.ARCANE_STYLI.count - (depth / 5));
		if (asLeftThisSet <= 0) return false;

		int floorThisSet = (depth % 5);
		//chance is floors left / scrolls left
		return Random.Int(5 - floorThisSet) < asLeftThisSet;
	}

	public static boolean enchStoneNeeded(){
		//1 enchantment stone, spawns on chapter 2 or 3
		if (!LimitedDrops.ENCH_STONE.dropped()){
			int region = 1+depth/5;
			if (region > 1){
				int floorsVisited = depth - 5;
				if (floorsVisited > 4) floorsVisited--; //skip floor 10
				return Random.Int(9-floorsVisited) == 0; //1/8 chance each floor
			}
		}
		return false;
	}

	public static boolean intStoneNeeded(){
		//one stone on floors 1-3
		return depth < 5 && !LimitedDrops.INT_STONE.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean trinketCataNeeded(){
		//one trinket catalyst on floors 1-3
		return depth < 5 && !LimitedDrops.TRINKET_CATA.dropped() && Random.Int(4-depth) == 0;
	}

	public static boolean labRoomNeeded(){
		return labRoomNeededAt(depth, LimitedDrops.LAB_ROOM.count, null);
	}

	public static boolean labRoomNeededAt(int depth, int laboratories, java.util.Random generator){
		int region = 1+depth/5;
		if (region > laboratories){
			int floorThisRegion = depth%5;
			if (floorThisRegion >= 4 || (floorThisRegion == 3
					&& (generator == null ? Random.Int(2) : generator.nextInt(2)) == 0)) return true;
		}
		return false;
	}

	private static final String INIT_VER	= "init_ver";
	public  static final String VERSION		= "version";
	private static final String RULES_VERSION = "rules_version";
	private static final String SEED		= "seed";
	private static final String CUSTOM_SEED	= "custom_seed";
	private static final String DAILY	    = "daily";
	private static final String DAILY_REPLAY= "daily_replay";
	private static final String CHALLENGES	= "challenges";
	private static final String MOBS_TO_CHAMPION	= "mobs_to_champion";
	private static final String HERO		= "hero";
	private static final String DEPTH		= "depth";
	private static final String BRANCH		= "branch";
	private static final String GENERATED_LEVELS    = "generated_levels";
	private static final String TOWER_STYLE_SCHEDULE = "tower_style_schedule";
	private static final String TOWER_BOSS_OVERRIDE_DEPTH = "tower_boss_override_depth";
	private static final String TOWER_BOSS_OVERRIDE_ID = "tower_boss_override_id";
	private static final String GOLD		= "gold";
	private static final String ENERGY		= "energy";
	private static final String TALENT_ITEM = "talent_item";
	private static final String EAT_ITEM = "eat_item";
	private static final String DROPPED     = "dropped%d";
	private static final String DROPPED_ITEMS = "dropped_items";
	private static final String PORTED_ITEMS = "ported_items";
	private static final String PORTED      = "ported%d";
	private static final String LEVEL		= "level";
	private static final String LIMDROPS    = "limited_drops";
	private static final String CHAPTERS	= "chapters";
	private static final String QUESTS		= "quests";
	private static final String BADGES		= "badges";
	private static final String LAST_PLAYED = "last_played";
	private static final String SKIN = "skin";
    private static final String DRONEVISON = "dronevison";
	private static final String NEW_CYCLE = "new_cycle";
	private static final String TOWER_CHALLENGE_STATE = "new_cycle_challenge_state";
	private static final String NEW_CYCLE_SOURCE_GAME_ID = "new_cycle_source_game_id";
	
	public static void saveGame( int save ) {
		try {
			saveGameOrThrow(save);
		} catch (IOException e) {
			GamesInProgress.setUnknown( save );
			ShatteredPixelDungeon.reportException(e);
		}
	}

	private static synchronized SaveManager.SaveCommit saveGameOrThrow( int save ) throws IOException {
		return SaveManager.saveGame(save, gameBundle());
	}

	/** Commits the source and destination floor shards with the current global receipt. */
	public static synchronized SaveManager.SaveCommit saveWhaleState(Level town, Level arena) throws IOException {
		if (town == null || !(arena instanceof WhaleArenaLevel) || hero == null) {
			throw new IllegalArgumentException("Incomplete whale save state");
		}
		Actor.fixTime();
		updateLevelExplored();
		int arenaKey = generatedLevelKey(WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH);
		boolean addedArena = !generatedLevels.contains(arenaKey);
		if (addedArena) generatedLevels.add(arenaKey);
		boolean committed = false;
		try {
			Bundle game = gameBundle();
			Bundle townShard = new Bundle();
			townShard.put(LEVEL, town);
			SaveManager.putLevel(game, 0, 0, townShard);
			Bundle arenaShard = new Bundle();
			arenaShard.put(LEVEL, arena);
			SaveManager.putLevel(game, WhaleArenaLevel.DEPTH, WhaleArenaLevel.BRANCH, arenaShard);
			SaveManager.SaveCommit receipt = SaveManager.saveGame(GamesInProgress.curSlot, game);
			committed = true;
			GamesInProgress.set(GamesInProgress.curSlot);
			return receipt;
		} finally {
			if (!committed && addedArena) generatedLevels.remove((Integer) arenaKey);
		}
	}

	/** Reads a named committed shard without changing the current floor or actor registry. */
	public static Level loadWhaleLevel(int targetDepth, int targetBranch) throws IOException {
		if (!((targetDepth == 0 && targetBranch == 0)
				|| WhaleArenaLevel.isAddress(targetDepth, targetBranch))) {
			throw new IllegalArgumentException("Invalid whale level address");
		}
		Bundle shard = SaveManager.loadLevel(GamesInProgress.curSlot, targetDepth, targetBranch);
		Level restored = (Level) shard.get(LEVEL);
		if (restored == null || WhaleArenaLevel.isAddress(targetDepth, targetBranch)
				&& !(restored instanceof WhaleArenaLevel)) {
			throw new IOException("Invalid whale level shard");
		}
		return restored;
	}

	static void storeRulesVersion(Bundle bundle) {
		if (generationVersion >= ContentPlan.VERSION) {
			if (contentProfile == null) throw new IllegalStateException("Missing initial content profile");
			Bundle profile = new Bundle();
			contentProfile.store(profile);
			bundle.put("content_profile", profile);
		}
		bundle.put(RULES_VERSION, rulesVersion);
		bundle.put("generation_version", generationVersion);
		bundle.put("generated_supply_floors", generatedSupplyFloors);
		if (generationVersion > 0 && !negativeTalentOrder.isEmpty()) {
			String[] order = new String[negativeTalentOrder.size()];
			for (int i = 0; i < order.length; i++) order[i] = negativeTalentOrder.get(i).name();
			bundle.put("negative_talent_order", order);
		}
	}

	/** Version zero includes legacy saves without a generation_version key. */
	public static boolean isSupportedGenerationVersion(long version) {
		return version >= 0 && version <= Math.max(GenerationPlan.CURRENT_VERSION, ContentPlan.VERSION);
	}

	static void restoreRulesVersion(Bundle bundle) {
		restoreRulesVersion(bundle, false);
	}

	private static void restoreRulesVersion(Bundle bundle, boolean verifySavedSeed) {
		Number generation = bundle.getTyped("generation_version", Number.class);
		if (bundle.contains("generation_version") && !(generation instanceof Integer || generation instanceof Long)) {
			throw new IllegalStateException("Invalid generation version");
		}
		long savedGeneration = generation == null ? 0 : generation.longValue();
		if (!isSupportedGenerationVersion(savedGeneration)) {
			throw new IllegalStateException("Unsupported generation version: " + savedGeneration);
		}
		ContentPlan.Profile savedProfile = null;
		if (savedGeneration >= ContentPlan.VERSION) {
			savedProfile = ContentPlan.Profile.restore(bundle.getBundle("content_profile"));
			if (verifySavedSeed) {
				Number savedSeed = bundle.getTyped(SEED, Number.class);
				if (!(savedSeed instanceof Integer || savedSeed instanceof Long)
						|| savedProfile.seed != savedSeed.longValue()) {
					throw new IllegalArgumentException("Initial content profile seed does not match saved seed");
				}
			}
		}
		ArrayList<Talent> order = new ArrayList<>();
		if (savedGeneration > 0 && bundle.contains("negative_talent_order")) {
			String[] names = bundle.getStringArray("negative_talent_order");
			if (names == null) throw new IllegalArgumentException("Invalid negative talent order");
			for (String name : names) {
				if (name == null) throw new IllegalArgumentException("Invalid negative talent name");
				order.add(Talent.valueOf(name));
			}
		}
		rulesVersion = bundle.contains(RULES_VERSION)
				? bundle.getInt(RULES_VERSION) : LEGACY_RULES_VERSION;
		generationVersion = (int) savedGeneration;
		generatedSupplyFloors = bundle.getInt("generated_supply_floors");
		contentProfile = savedProfile;
		negativeTalentOrder = Collections.unmodifiableList(order);
	}

	private static Bundle gameBundle() {
			Bundle bundle = new Bundle();

			bundle.put( INIT_VER, initialVersion );
			bundle.put( VERSION, version = Game.versionCode );
			BalanceTelemetry.save(bundle);
			storeRulesVersion(bundle);
			bundle.put( SEED, seed );
			bundle.put( CUSTOM_SEED, customSeedText );
			bundle.put( DAILY, daily );
			bundle.put( DAILY_REPLAY, dailyReplay );
			bundle.put( CHALLENGES, newCycle ? 0 : challenges );
			bundle.put( MOBS_TO_CHAMPION, mobsToChampion );
			bundle.put( HERO, hero );
			bundle.put( DEPTH, depth );
			bundle.put( BRANCH, branch );
			bundle.put( SKIN, skin );
			bundle.put( GOLD, gold );
			bundle.put( "heroClass", hero.heroClass.name() );
			bundle.put( "heroLevel", hero.lvl );
			bundle.put( "gold", gold );
			bundle.put( "depth", depth );
			bundle.put( ENERGY, energy );
			bundle.put(TALENT_ITEM,talent_item);
			bundle.put(EAT_ITEM,eat_item);
			bundle.put( LAST_PLAYED, lastPlayed = Game.realTime);
            bundle.put( DRONEVISON, droneVison);
			bundle.put( NEW_CYCLE, newCycle );
			if (supportsTowerChallenges(newCycle, challenges)) {
				newCycleChallenges.store(bundle);
				Bundle challengeState = new Bundle();
				String champions = NewCycleChallenges.Option.CHAMPION_ENEMIES.id();
				for (String id : towerChallengeState.getKeys()) {
					challengeState.put(id, towerChallengeState.getBundle(id));
				}
				if (newCycleChallenges.active(NewCycleChallenges.Option.CHAMPION_ENEMIES)) {
					challengeState.put(champions, towerChampions.snapshot());
				}
				if (!challengeState.getKeys().isEmpty()) bundle.put(TOWER_CHALLENGE_STATE, challengeState);
			}
			if (newCycleSourceGameID != null && !newCycleSourceGameID.isEmpty()) {
				bundle.put( NEW_CYCLE_SOURCE_GAME_ID, newCycleSourceGameID );
			}

			storeDroppedItems(bundle);
			Mob.storeHeldAllies(bundle);

			quickslot.storePlaceholders( bundle );

			Bundle limDrops = new Bundle();
			LimitedDrops.store( limDrops );
			bundle.put ( LIMDROPS, limDrops );
			
			int count = 0;
			int ids[] = new int[chapters.size()];
			for (Integer id : chapters) {
				ids[count++] = id;
			}
			bundle.put( CHAPTERS, ids );
			
			Bundle quests = new Bundle();
			Ghost		.Quest.storeInBundle( quests );
			Wandmaker	.Quest.storeInBundle( quests );
			Blacksmith	.Quest.storeInBundle( quests );
			Imp			.Quest.storeInBundle( quests );
			bundle.put( QUESTS, quests );
			
			SpecialRoom.storeRoomsInBundle( bundle );
			SecretRoom.storeRoomsInBundle( bundle );
			
			Statistics.storeInBundle( bundle );
			TreasureHuntRecords.storeInBundle( bundle );
			WhaleChallengeRun.storeInBundle(bundle);
			Notes.storeInBundle( bundle );
			Generator.storeInBundle( bundle );

			int[] bundleArr = new int[generatedLevels.size()];
			for (int i = 0; i < generatedLevels.size(); i++){
				bundleArr[i] = generatedLevels.get(i);
			}
			bundle.put( GENERATED_LEVELS, bundleArr);
			Bundle towerStyles = new Bundle();
			towerStyleSchedule.storeInBundle(towerStyles);
			bundle.put(TOWER_STYLE_SCHEDULE, towerStyles);
			storeTowerBossOverride(bundle);
			
			Scroll.save( bundle );
			Potion.save( bundle );
			Ring.save( bundle );
			Wand.save( bundle );
			ScrollOfDebug.storeMacrosInBundle( bundle );

			Actor.storeNextID( bundle );
			
			Bundle badges = new Bundle();
			Badges.saveLocal( badges );
			bundle.put( BADGES, badges );

			if (level != null) {
				Bundle levelBundle = new Bundle();
				levelBundle.put( LEVEL, level );
				SaveManager.putLevel(bundle, depth, branch, levelBundle);
			}

			return bundle;
	}
	
	static void verifyNewCycleSave(int slot, String sourceGameID) throws IOException {
		Bundle saved = SaveManager.loadGame(slot);
		if (!saved.getBoolean(NEW_CYCLE) || !sourceGameID.equals(saved.getString(NEW_CYCLE_SOURCE_GAME_ID))
				|| saved.getBundle(HERO).isNull()) {
			throw new IOException("Saved new cycle does not match its source victory");
		}
		if (SaveManager.loadLevel(slot, saved.getInt(DEPTH), saved.getInt(BRANCH)).getBundle(LEVEL).isNull()) {
			throw new IOException("Saved new cycle has no starting level");
		}
	}

	public static void saveLevel( int save ) throws IOException {
		Bundle bundle = new Bundle();
		bundle.put( LEVEL, level );
		SaveManager.saveLevel(save, depth, branch, bundle);
	}
	
	public static SaveManager.SaveCommit saveAll() throws IOException {
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null)) {
			
			Actor.fixTime();
			updateLevelExplored();
			SaveManager.SaveCommit commit = saveGameOrThrow( GamesInProgress.curSlot );

			GamesInProgress.set( GamesInProgress.curSlot );
			return commit;
		}
		return null;
	}

	public static synchronized void saveCheckpoint() throws IOException {
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null)) {
			Actor.fixTime();
			updateLevelExplored();
			SaveManager.saveCheckpoint(GamesInProgress.curSlot, gameBundle());
			GamesInProgress.set(GamesInProgress.curSlot);
		}
	}

	public static synchronized void queueCheckpoint() {
		if (hero != null && (hero.isAlive() || WndResurrect.instance != null)) {
			Actor.fixTime();
			updateLevelExplored();
			int slot = GamesInProgress.curSlot;
			long checkpointEpoch = SaveManager.checkpointEpoch(slot);
			SaveManager.queueCheckpoint(slot, checkpointEpoch, gameBundle());
			GamesInProgress.set(GamesInProgress.curSlot);
		}
	}
	
	public static void loadGame( int save ) throws IOException {
		loadGame( save, true );
	}
	
	public static void loadGame( int save, boolean fullLoad ) throws IOException {

		Bundle bundle = SaveManager.loadGame(save);
		boolean savedNewCycle = bundle.getBoolean(NEW_CYCLE);
		int savedDungeonChallenges = savedNewCycle ? 0 : bundle.getInt(CHALLENGES);
		boolean savedSupportsTowerChallenges = supportsTowerChallenges(savedNewCycle, savedDungeonChallenges);
		NewCycleChallenges savedNewCycleChallenges;
		Bundle savedTowerChallengeState;
		TowerChampionSpawner savedTowerChampions;
		try {
			savedNewCycleChallenges = savedSupportsTowerChallenges
					? NewCycleChallenges.restore(bundle) : NewCycleChallenges.unconfigured();
			savedTowerChallengeState = savedSupportsTowerChallenges && bundle.contains(TOWER_CHALLENGE_STATE)
					? bundle.getBundle(TOWER_CHALLENGE_STATE) : new Bundle();
			if (savedTowerChallengeState.isNull()) throw new IllegalArgumentException("Invalid tower challenge state");
			NewCycleChallenges.Option champions = NewCycleChallenges.Option.CHAMPION_ENEMIES;
			savedTowerChampions = savedNewCycleChallenges.active(champions)
					? TowerChampionSpawner.restore(savedTowerChallengeState.getBundle(champions.id()))
					: new TowerChampionSpawner();
		} catch (IllegalArgumentException | IllegalStateException invalid) {
			throw new IOException("Invalid saved tower challenge metadata", invalid);
		}
		try {
			restoreRulesVersion(bundle, true);
		} catch (IllegalArgumentException | IllegalStateException invalid) {
			throw new IOException("Invalid saved generation metadata", invalid);
		}
		applyChallengeSelection(savedNewCycle, savedDungeonChallenges, savedNewCycleChallenges);
		towerChallengeState = savedTowerChallengeState;
		towerChampions = savedTowerChampions;
		deathReportSubmitted = false;

		//pre-1.3.0 saves
		if (bundle.contains(INIT_VER)){
			initialVersion = bundle.getInt( INIT_VER );
		} else {
			initialVersion = bundle.getInt( VERSION );
		}

		version = bundle.getInt( VERSION );

		seed = bundle.contains( SEED ) ? bundle.getLong( SEED ) : DungeonSeed.randomSeed();
		boolean restoredTowerStyles = towerStyleSchedule.restoreFromBundle(
				bundle.getBundle(TOWER_STYLE_SCHEDULE), seed);
		customSeedText = bundle.getString( CUSTOM_SEED );
		daily = bundle.getBoolean( DAILY );
		dailyReplay = bundle.getBoolean( DAILY_REPLAY );

		Actor.clear();
		Actor.restoreNextID( bundle );
		Mob.restoreHeldAllies(bundle);

		quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;

		Dungeon.mobsToChampion = bundle.getInt( MOBS_TO_CHAMPION );
		newCycleSourceGameID = newCycle && bundle.contains(NEW_CYCLE_SOURCE_GAME_ID)
				? bundle.getString(NEW_CYCLE_SOURCE_GAME_ID) : null;
		
		Dungeon.level = null;
		Dungeon.depth = -1;
		
		Scroll.restore( bundle );
		Potion.restore( bundle );
		Ring.restore( bundle );
		Wand.restore( bundle );
		ScrollOfDebug.restoreMacrosFromBundle( bundle );
		restoreTowerBossOverride(bundle);

		quickslot.restorePlaceholders( bundle );
		
		if (fullLoad) {
			
			LimitedDrops.restore( bundle.getBundle(LIMDROPS) );

			chapters = new HashSet<>();
			int ids[] = bundle.getIntArray( CHAPTERS );
			if (ids != null) {
				for (int id : ids) {
					chapters.add( id );
				}
			}
			
			Bundle quests = bundle.getBundle( QUESTS );
			if (!quests.isNull()) {
				Ghost.Quest.restoreFromBundle( quests );
				Wandmaker.Quest.restoreFromBundle( quests );
				Blacksmith.Quest.restoreFromBundle( quests );
				Imp.Quest.restoreFromBundle( quests );
			} else {
				Ghost.Quest.reset();
				Wandmaker.Quest.reset();
				Blacksmith.Quest.reset();
				Imp.Quest.reset();
			}
			
			SpecialRoom.restoreRoomsFromBundle(bundle);
			SecretRoom.restoreRoomsFromBundle(bundle);
		}
		
		Bundle badges = bundle.getBundle(BADGES);
		if (!badges.isNull()) {
			Badges.loadLocal( badges );
		} else {
			Badges.reset();
		}
		
		Notes.restoreFromBundle( bundle );
		
		hero = null;
		hero = (Hero)bundle.get( HERO );
		BalanceTelemetry.load(bundle);
		
		depth = bundle.getInt( DEPTH );
		branch = bundle.getInt( BRANCH );
		if (ExtractionRaidLevel.isRaidLocation(depth, branch)) {
			Notes.migrateLegacyKeys(depth, branch);
			Notes.migrateRaidCrystalKeys();
		}

		gold = bundle.getInt( GOLD );
		energy = bundle.getInt( ENERGY );
		talent_item = bundle.getInt(TALENT_ITEM);
		if(bundle.contains(EAT_ITEM)){
			eat_item = bundle.getInt(EAT_ITEM);
		}else{
			eat_item = 0;
		}
		Statistics.restoreFromBundle( bundle );
		TreasureHuntRecords.restoreFromBundle( bundle );
		WhaleChallengeRun.restoreFromBundle(bundle);
		generatedLevels.clear();
		if (bundle.contains(GENERATED_LEVELS)){
			for (int i : bundle.getIntArray(GENERATED_LEVELS)){
				generatedLevels.add(i);
			}
		//pre-v2.1.1 saves
		} else  {
			for (int i = 1; i <= Statistics.deepestFloor; i++){
				generatedLevels.add(i);
			}
		}
		Generator.restoreFromBundle( bundle );
		if (!restoredTowerStyles) {
			for (int generatedLevel : generatedLevels) {
				if (generatedLevel < -1000000000) {
					int towerFloor = generatedLevel - Integer.MIN_VALUE;
					if (towerFloor >= 1) {
						towerStyleSchedule.preserveLegacyGeneratedFloor(towerFloor, seed);
					}
				}
			}
		}
		if (bundle.contains(SKIN)){
			skin = bundle.getInt( SKIN );
		}else{
			skin = 0;
		}
        if (bundle.contains(DRONEVISON)){
            droneVison = bundle.getBoolean( DRONEVISON );
        }else{
            droneVison = true;
        }
		restoreDroppedItems(bundle);
	}

	static void storeDroppedItems(Bundle bundle) {
		Bundle events = new Bundle();
		storeItemEvents(events, DROPPED_ITEMS, droppedItems);
		storeItemEvents(events, PORTED_ITEMS, portedItems);
		// An empty bundle is significant: it removes event shards whose effects
		// were consumed after entering their destination level.
		bundle.put(SaveManager.PENDING_LEVEL_EVENTS_KEY, events);
	}

	private static void storeItemEvents(Bundle events, String eventKey,
			SparseArray<ArrayList<Item>> itemsByLocation) {
		if (itemsByLocation == null) return;
		for (int locationKey : itemsByLocation.keyArray()) {
			ArrayList<Item> items = itemsByLocation.get(locationKey);
			if (items == null || items.isEmpty()) continue;
			String key = Integer.toString(locationKey);
			Bundle event = events.getBundle(key);
			if (event == null || event.isNull()) {
				event = new Bundle();
				events.put(key, event);
			}
			event.put(eventKey, items);
		}
	}

	static void restoreDroppedItems(Bundle bundle) {
		droppedItems = new SparseArray<>();
		portedItems = new SparseArray<>();
		if (bundle.contains(SaveManager.PENDING_LEVEL_EVENTS_KEY)) {
			Bundle events = bundle.getBundle(SaveManager.PENDING_LEVEL_EVENTS_KEY);
			if (events != null && !events.isNull()) {
				for (String key : events.getKeys()) {
					try {
						Bundle event = events.getBundle(key);
						if (event == null || event.isNull()) continue;
						int locationKey = Integer.parseInt(key);
						if (event.contains(DROPPED_ITEMS)) {
							restoreDroppedItemsAt(locationKey, event.getCollection(DROPPED_ITEMS));
						}
						if (event.contains(PORTED_ITEMS)) {
							restorePortedItemsAt(locationKey, event.getCollection(PORTED_ITEMS));
						}
					} catch (NumberFormatException ignored) {
						// Ignore an event owned by a newer client rather than losing the save.
					}
				}
			}
			return;
		}

		// Legacy saves flattened the destination into keys such as dropped22.
		// Enumerating keys also restores tower destinations, whose encoded values
		// are negative and were previously missed by the fixed 1..26 loop.
		for (String key : bundle.getKeys()) {
			if (!key.startsWith("dropped")) continue;
			try {
				int locationKey = Integer.parseInt(key.substring("dropped".length()));
				restoreDroppedItemsAt(locationKey, bundle.getCollection(key));
			} catch (NumberFormatException ignored) {
				// Not a legacy dropped-item entry.
			}
		}
	}

	private static void restoreDroppedItemsAt(int locationKey,
			java.util.Collection<Bundlable> storedItems) {
		if (storedItems == null) return;
		ArrayList<Item> items = new ArrayList<>();
		for (Bundlable stored : storedItems) {
			if (stored instanceof Item) items.add((Item) stored);
		}
		if (!items.isEmpty()) droppedItems.put(locationKey, items);
	}

	private static void restorePortedItemsAt(int locationKey,
			java.util.Collection<Bundlable> storedItems) {
		if (storedItems == null) return;
		ArrayList<Item> items = new ArrayList<>();
		for (Bundlable stored : storedItems) {
			if (stored instanceof Item) items.add((Item) stored);
		}
		if (!items.isEmpty()) portedItems.put(locationKey, items);
	}
	
	public static Level loadLevel( int save ) throws IOException {
		
		Dungeon.level = null;
		Actor.clear();

		Bundle bundle = SaveManager.loadLevel(save, depth, branch);

		Level level = (Level)bundle.get( LEVEL );

		if (level == null){
			throw new IOException();
		} else {
			return level;
		}
	}
	
	public static void deleteGame( int save, boolean deleteLevels ) {
		deleteGameChecked(save, GamesInProgress.check(save), null, GamesInProgress::hasSaveBoundTo);
	}

	/** The caller may verify the physical deletion before releasing a source victory. */
	public static boolean deleteGameChecked(int save, GamesInProgress.Info info,
			java.util.function.BooleanSupplier verifyRemoved, java.util.function.Predicate<String> stillBound) {
		boolean deleted = SaveManager.deleteGame(save);
		if (verifyRemoved != null && !verifyRemoved.getAsBoolean()) {
			GamesInProgress.setUnknown(save);
			return false;
		}
		GamesInProgress.delete( save );
		return (!deleted && verifyRemoved == null) || RankingRestart.releaseRestartForDeletedSave(info, stillBound);
	}

	public static void copyGame(int save) {
		int newSlot = GamesInProgress.firstEmpty();
		if (newSlot == -1) return;

		try {
			if (SaveManager.copySave(save, newSlot)) {
				// 更新新存档的信息
				GamesInProgress.set(newSlot);
			}
		} catch (Exception e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}
	
	static void restoreChallenges(Bundle bundle, boolean newCycleRun) {
		int dungeonChallenges = newCycleRun ? 0 : bundle.getInt(CHALLENGES);
		applyChallengeSelection(newCycleRun, dungeonChallenges, supportsTowerChallenges(newCycleRun, dungeonChallenges)
				? NewCycleChallenges.restore(bundle) : NewCycleChallenges.unconfigured());
	}

	private static void applyChallengeSelection(boolean newCycleRun, int dungeonChallenges, NewCycleChallenges selection) {
		newCycle = newCycleRun;
		challenges = dungeonChallenges;
		newCycleChallenges = selection;
	}

	public static void preview( GamesInProgress.Info info, Bundle bundle ) {
		info.depth = bundle.getInt( DEPTH );
		info.branch = bundle.getInt( BRANCH );
		info.version = bundle.getInt( VERSION );
		info.seed = bundle.getLong( SEED );
		info.customSeed = bundle.getString( CUSTOM_SEED );
		info.daily = bundle.getBoolean( DAILY );
		info.dailyReplay = bundle.getBoolean( DAILY_REPLAY );
		info.newCycle = bundle.contains(NEW_CYCLE) && bundle.getBoolean(NEW_CYCLE);
		info.challenges = info.newCycle ? 0 : bundle.getInt(CHALLENGES);
		info.newCycleChallenges = supportsTowerChallenges(info.newCycle, info.challenges)
				? NewCycleChallenges.restore(bundle) : NewCycleChallenges.unconfigured();
		info.newCycleSourceGameID = info.newCycle && bundle.contains(NEW_CYCLE_SOURCE_GAME_ID)
				? bundle.getString(NEW_CYCLE_SOURCE_GAME_ID) : null;

		Hero.preview( info, bundle.getBundle( HERO ) );
		Statistics.preview( info, bundle );
		info.lastPlayed = bundle.getLong( LAST_PLAYED );
	}
	
	public static boolean fail( Object cause ) {
		if (WndResurrect.instance != null || hero == null || deathReportSubmitted) {
			return false;
		}
		if (WhaleChallengeRun.protectsHero(hero)) return false;

		deathReportSubmitted = true;
		Class<?> rankingCause = BossDeathAttribution.deathMessageCause(cause);
		boolean bossDeath = rankingCause != null;
		if (bossDeath) {
			cause = rankingCause;
			String deathKey = Messages.canget(rankingCause, "hero_death") ? "hero_death" : "kill";
			if (rankingCause == com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RogueBoss.class
					&& hero.heroClass == HeroClass.NINJA) deathKey = "executeninja";
			GLog.n(Messages.get(rankingCause, deathKey, Messages.get(rankingCause, "name")));
		}

		updateLevelExplored();
		Statistics.gameWon = false;
		if(Dungeon.isChallenged(Challenges.TEST_MODE)){
                //Rankings.INSTANCE.submit( false, cause );
		}else{
			Rankings.INSTANCE.submit( false, cause );
		}
		AgentMinRewardTracker.writeEpisodeEndLog(false, Statistics.totalScore);
		return !bossDeath;
	}
	
	public static void win( Object cause ) {

		updateLevelExplored();
		Statistics.gameWon = true;

		hero.belongings.identify();
		if(Dungeon.isChallenged(Challenges.TEST_MODE)){
			//Rankings.INSTANCE.submit( true, cause );
		}else{
			Rankings.INSTANCE.submit( true, cause );
		}
		AgentMinRewardTracker.writeEpisodeEndLog(true, Statistics.totalScore);

	}

	public static void updateLevelExplored(){
		if (((branch == 0 && level instanceof RegularLevel)
				|| (newCycle && branch == TowerLevel.BRANCH && level instanceof TowerLevel))
				&& !Dungeon.bossLevel()){
			Statistics.floorsExplored.put( depth, level.levelExplorePercent(depth));
		}
	}

	//default to recomputing based on max hero vision, in case vision just shrank/grew
	public static void observe(){
		if (Dungeon.hero == null){
			return;
		}
		int dist = Math.max(Dungeon.hero.viewDistance + PlantPower.extraSight(hero), 8);
		dist *= 1f + 0.25f*Dungeon.hero.pointsInTalent(Talent.FARSIGHT);
		//dist *= 1f - 0.2f*Dungeon.hero.pointsNegative(Talent.SHORTSIGHTED);
		if (Dungeon.hero.buff(MagicalSight.class) != null){
			dist = Math.max( dist, MagicalSight.DISTANCE );
		}

		observe( dist+1 );
	}

	private static void markVisitedNeighbourhood(int center) {
		markVisitedNeighbourhood(center, 1);
	}

	private static void markVisitedNeighbourhood(int center, int radius) {
		if (level == null || level.visited == null || level.heroFOV == null
				|| level.visited.length != level.length() || level.heroFOV.length != level.length()
				|| center < 0 || center >= level.length()) {
			return;
		}
		int centerX = center % level.width();
		int centerY = center / level.width();
		for (int y = Math.max(0, centerY - radius); y <= Math.min(level.height() - 1, centerY + radius); y++) {
			for (int x = Math.max(0, centerX - radius); x <= Math.min(level.width() - 1, centerX + radius); x++) {
				int cell = x + y * level.width();
				level.visited[cell] |= level.heroFOV[cell];
			}
		}
	}

	public static void observe( int dist ) {

		if (level == null) {
			return;
		}
		if (hero.pos < 0 || hero.pos >= level.length()) {
			return;
		}
		boolean[] agentMinVisitedBefore = AgentMinRewardTracker.snapshotVisited(level);
		
		level.updateFieldOfView(hero, level.heroFOV);

		int x = hero.pos % level.width();
		int y = hero.pos / level.width();
	
		//left, right, top, bottom
		int l = Math.max( 0, x - dist );
		int r = Math.min( x + dist, level.width() - 1 );
		int t = Math.max( 0, y - dist );
		int b = Math.min( y + dist, level.height() - 1 );
	
		int width = r - l + 1;
		int height = b - t + 1;
		
		int pos = l + t * level.width();
	
		for (int i = t; i <= b; i++) {
			BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
			pos+=level.width();
		}

		//always visit adjacent tiles, even if they aren't seen
		markVisitedNeighbourhood(hero.pos);
	
		GameScene.updateFog(l, t, width, height);

		if (hero.hasBuffOfType(MindVision.class)){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Mimic && m.alignment == Char.Alignment.NEUTRAL && ((Mimic) m).stealthy()){
					continue;
				}

				markVisitedNeighbourhood(m.pos);
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

		if (hero.buff(Awareness.class) != null){
			for (Heap h : level.heaps.valueList()){
				markVisitedNeighbourhood(h.pos);
				GameScene.updateFog(h.pos, 2);
			}
		}
		if (hero.hasBuffOfType(MindVision.class) || hero.buff(DivineSense.DivineSenseTracker.class) != null){
			for (Mob m : level.mobs.toArray(new Mob[0])){
				if (m instanceof Mimic && m.alignment == Char.Alignment.NEUTRAL && ((Mimic) m).stealthy()){
					continue;
				}

				markVisitedNeighbourhood(m.pos);
				//updates adjacent cells too
				GameScene.updateFog(m.pos, 2);
			}
		}

		for (TalismanOfForesight.CharAwareness c : hero.buffs(TalismanOfForesight.CharAwareness.class)){
			Char ch = (Char) Actor.findById(c.charID);
			if (ch == null || !ch.isAlive()) continue;
			if (c instanceof TwinDemonEyes.TwinEyeAwareness) {
				if (ch.pos >= 0 && ch.pos < level.length() && level.visited != null
						&& level.visited.length == level.length() && level.heroFOV != null
						&& level.heroFOV.length == level.length()) {
					level.visited[ch.pos] |= level.heroFOV[ch.pos];
				}
				GameScene.updateFog(ch.pos, 0);
			} else {
				markVisitedNeighbourhood(ch.pos);
				GameScene.updateFog(ch.pos, 2);
			}
		}

		for (TalismanOfForesight.HeapAwareness h : hero.buffs(TalismanOfForesight.HeapAwareness.class)){
			if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
			markVisitedNeighbourhood(h.pos);
			GameScene.updateFog(h.pos, 2);
		}

		for (RevealedArea a : hero.buffs(RevealedArea.class)){
			if (Dungeon.depth != a.depth || Dungeon.branch != a.branch) continue;
			markVisitedNeighbourhood(a.pos);
			GameScene.updateFog(a.pos, 2);
		}

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfWarding.Ward
					|| ch instanceof WandOfRegrowth.Lotus
					|| ch instanceof SpiritHawk.HawkAlly
					|| ch.buff(PowerOfMany.PowerBuff.class) != null
					|| ch instanceof AuxiliaryDrone.ScoutDrone){
				if (ch.pos < 0 || ch.pos >= level.length()) {
					continue;
				}
				x = ch.pos % level.width();
				y = ch.pos / level.width();

				//left, right, top, bottom
				dist = ch.viewDistance+1;
				l = Math.max( 0, x - dist );
				r = Math.min( x + dist, level.width() - 1 );
				t = Math.max( 0, y - dist );
				b = Math.min( y + dist, level.height() - 1 );

				width = r - l + 1;
				height = b - t + 1;

				pos = l + t * level.width();

				for (int i = t; i <= b; i++) {
					BArray.or( level.visited, level.heroFOV, pos, width, level.visited );
					pos+=level.width();
				}
				GameScene.updateFog(ch.pos, dist);
			}
		}
		for (Mob mob : level.mobs.toArray(new Mob[0])) {
			if (mob instanceof PrimordialHero && mob.pos >= 0 && mob.pos < level.length()
					&& ((PrimordialHero) mob).sharesPlayerVision()) {
				int radius = Math.max(1, ShadowCaster.limitDistance(mob.viewDistance));
				markVisitedNeighbourhood(mob.pos, radius);
				GameScene.updateFog(mob.pos, radius + 1);
			}
		}
		if (level instanceof TowerBossLevel) {
			int objective = ((TowerBossLevel) level).warEyeObjectiveCell();
			if (objective >= 0) GameScene.updateFog(objective, 1);
		}

		if (hero.subClass.is(HeroSubClass.AU400)
				&& hero.hasTalent(Talent.HELLO_WORLD)) {
			int points = hero.pointsInTalent(Talent.HELLO_WORLD);
			if (Dungeon.droneVison) {
				for (Mob drone : level.mobs.toArray(new Mob[0])) {
					if (!(drone instanceof AuxiliaryDrone)
							|| drone instanceof AuxiliaryDrone.ScoutDrone
							|| !drone.isAlive()
							|| drone.pos < 0 || drone.pos >= level.length()) continue;
					markVisitedNeighbourhood(drone.pos, Talent.helloWorldVisionRange(points));
				}
			}
			// Old shared areas also need redrawing after sources move or location is disabled.
			GameScene.updateFog();
		}

		GameScene.afterObserve();
		AgentMinRewardTracker.onObserve(level, agentMinVisitedBefore);
	}

	//we store this to avoid having to re-allocate the array with each pathfind
	private static boolean[] passable;

	private static void setupPassable(){
		if (passable == null || passable.length != Dungeon.level.length())
			passable = new boolean[Dungeon.level.length()];
		else
			BArray.setFalse(passable);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars){
		return findPassable(ch, pass, vis, chars, chars);
	}

	public static boolean[] findPassable(Char ch, boolean[] pass, boolean[] vis, boolean chars, boolean considerLarge){
		setupPassable();
		if (ch.flying || ch.buff( Amok.class ) != null) {
			BArray.or( pass, Dungeon.level.avoid, passable );
		} else {
			System.arraycopy( pass, 0, passable, 0, Dungeon.level.length() );
		}

		if (considerLarge && Char.hasProp(ch, Char.Property.LARGE)){
			BArray.and( passable, Dungeon.level.openSpace, passable );
		}

		ch.modifyPassable(passable);
		Dungeon.level.applyTrapAvoidance(ch, passable);

		if (chars) {
			for (Char c : Actor.chars()) {
				if (vis[c.pos]) {
					passable[c.pos] = false;
				}
			}
		}

		return passable;
	}

	public static PathFinder.Path findPath(Char ch, int to, boolean[] pass, boolean[] vis, boolean chars) {

		return PathFinder.find( ch.pos, to, findPassable(ch, pass, vis, chars) );

	}
	
	public static int findStep(Char ch, int to, boolean[] pass, boolean[] visible, boolean chars ) {

		if (Dungeon.level.adjacent( ch.pos, to )) {
			return Actor.findChar(to) == null && pass[to]
					&& !Dungeon.level.trapAvoidedBy(ch, to) ? to : -1;
		}

		return PathFinder.getStep( ch.pos, to, findPassable(ch, pass, visible, chars) );

	}
	
	public static int flee( Char ch, int from, boolean[] pass, boolean[] visible, boolean chars ) {
		boolean[] passable = findPassable(ch, pass, visible, false, true);
		passable[ch.pos] = true;

		//only consider other chars impassable if our retreat step may collide with them
		if (chars) {
			for (Char c : Actor.chars()) {
				if (c.pos == from || Dungeon.level.adjacent(c.pos, ch.pos)) {
					passable[c.pos] = false;
				}
			}
		}

		//chars affected by terror have a shorter lookahead and can't approach the fear source
		boolean canApproachFromPos = ch.buff(Terror.class) == null && ch.buff(Dread.class) == null;
		return PathFinder.getStepBack( ch.pos, from, canApproachFromPos ? 8 : 4, passable, canApproachFromPos );
	}
}
		
