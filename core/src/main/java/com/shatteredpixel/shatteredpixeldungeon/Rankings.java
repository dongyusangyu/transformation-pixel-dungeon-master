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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EscapeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.services.cloud.BalanceTelemetry;
import com.shatteredpixel.shatteredpixeldungeon.services.cloud.CloudSyncService;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum Rankings {
	
	INSTANCE;
	
	public static final int TABLE_SIZE	= 11;
	
	public static final String RANKINGS_FILE = "rankings.dat";
	
	public ArrayList<Record> records;
	private ArrayList<Record> heroHallRecords = new ArrayList<>();
	private final LinkedHashSet<String> restartSourceGameIDs = new LinkedHashSet<>();
	private final LinkedHashSet<String> deletedGameIDs = new LinkedHashSet<>();
	private final LinkedHashSet<String> deletedHeroHallIDs = new LinkedHashSet<>();
	private final LinkedHashSet<String> restoredHeroHallIDs = new LinkedHashSet<>();
	private long syncGeneration;
	private long syncRevision;
	public int lastRecord;
	public int totalNumber;
	public int wonNumber;
	public int newCycleTotalNumber;
	public int newCycleWonNumber;

	//The number of runs which are only present locally, not in the cloud
	public int localTotal;
	public int localWon;

	public Record latestDaily;
	public Record latestDailyReplay = null; //not stored, only meant to be temp
	public LinkedHashMap<Long, Double> dailyScoreHistory = new LinkedHashMap<>();
	private static final CloudSyncService.Callback SILENT_CLOUD_CALLBACK = new CloudSyncService.Callback() {
		@Override
		public void onSuccess() {
		}

		@Override
		public void onFailure() {
		}
	};

	public void submit( boolean win, Object cause ) {

		load();
		
		Record rec = new Record();

		//we trim version to just the numbers, ignoring alpha/beta, etc.
		Pattern p = Pattern.compile("\\d+\\.\\d+\\.\\d+");
		Matcher m = p.matcher(ShatteredPixelDungeon.version);
		if (m.find()) {
			rec.version = "v" + m.group();
		} else {
			rec.version = "";
		}

		DateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
		rec.date = format.format(new Date(Game.realTime));

		rec.cause = cause instanceof Class ? (Class)cause : cause.getClass();
		rec.win		= win;
		rec.heroClass	= hero.heroClass;
		rec.armorTier	= hero.tier();
		rec.skin        = Dungeon.skin;
		rec.herolevel	= hero.lvl;
		rec.newCycle = Dungeon.newCycle;
		if (rec.newCycle) {
			rec.depth = Statistics.deepestTowerFloor;
			rec.ascending = false;
		} else if (Statistics.highestAscent == 0){
			rec.depth = Statistics.deepestFloor;
			rec.ascending = false;
		} else {
			rec.depth = Statistics.highestAscent;
			rec.ascending = true;
		}
		rec.score       = calculateScore();
		rec.customSeed  = Dungeon.customSeedText;
		rec.daily       = Dungeon.daily;
		rec.randomMode  = hero.randomMode;
		rec.randomTalents = hero.randomClassTalents == null ? new String[0] : hero.randomClassTalents.clone();
		rec.selectedTalents = talentSummary(hero);
		rec.subClass = hero.subClass == null ? "" : hero.subClass.name();
		rec.armorAbility = hero.armorAbility == null ? "" : hero.armorAbility.getClass().getName();

		Badges.validateHighScore( rec.score );
		
		INSTANCE.saveGameData(rec);

		rec.gameID = UUID.randomUUID().toString();
		BalanceTelemetry.finish(win, rec.subClass, rec.cause, rec.gameID);

		if (rec.daily){
			if (Dungeon.dailyReplay){
				latestDailyReplay = rec;
				return;
			}

			latestDaily = rec;
			if (Dungeon.seed <= DungeonSeed.TOTAL_SEEDS) {
				dailyScoreHistory.put(Dungeon.seed, rec.score);
			} else {
				dailyScoreHistory.put(Dungeon.seed - DungeonSeed.TOTAL_SEEDS, rec.score);
			}
			save();
			if (win) {
				uploadCloudData();
			}
			return;
		}

		records.add( rec );
		lastRecord = normalizeRecords(records, rec);

		if (rec.customSeed.isEmpty()) {
			if (rec.newCycle) {
				newCycleTotalNumber++;
				if (win) {
					newCycleWonNumber++;
				}
			} else {
				totalNumber++;
				if (win) {
					wonNumber++;
				}
			}
		}

		Badges.validateGamesPlayed();
		
		save();
		if (win) {
			uploadCloudData();
		}
	}

	private void uploadCloudData() {
		CloudSyncService.uploadLocalData(SILENT_CLOUD_CALLBACK);
	}

	private static Iterable<Item> scoringItems(Hero hero) {
		EscapeCrystal crystal = hero.belongings.getItem(EscapeCrystal.class);
		if (crystal != null && crystal.storedItems != null
				&& crystal.storedItems.contains(EscapeCrystal.BELONGINGS)) {
			return Belongings.itemsFromBundle(crystal.storedItems.getBundle(EscapeCrystal.BELONGINGS));
		}
		return hero.belongings;
	}

	private double score( boolean win ) {
		return (Statistics.goldCollected
				+ (double) hero.lvl * (win ? 26 : Dungeon.depth) * 100d)
				* (win ? 2d : 1d);
	}

	//assumes a ranking is loaded, or game is ending
	public double calculateScore(){

		if (Dungeon.newCycle) {
			Statistics.reconcileTowerBossCount();
			int towerDepth = progressDepth(true,
					Statistics.deepestFloor, Statistics.deepestTowerFloor);
			Statistics.progressScore = towerProgressScore(towerDepth);

			if (Statistics.heldItemValue == 0) {
				for (Item i : scoringItems(hero)) {
					Statistics.heldItemValue += i.value();
				}
			}
			Statistics.treasureScore = towerTreasureScore(
					(double) Statistics.goldCollected + Statistics.heldItemValue);

			Statistics.exploreScore = 0;
			double scorePerFloor = (double) Statistics.floorsExplored.size * 50d;
			for (float percentExplored : Statistics.floorsExplored.valueList()){
				Statistics.exploreScore += Math.round(percentExplored * scorePerFloor);
			}

			Statistics.totalBossScore = towerBossScore(Statistics.towerBossesDefeated);
			for (double score : Statistics.bossScores){
				if (score > 0) Statistics.totalBossScore += score;
			}

			Statistics.totalQuestScore = 0;
			for (double score : Statistics.questScores){
				if (score > 0) Statistics.totalQuestScore += score;
			}

			Statistics.winMultiplier = 1f;
			if (Statistics.gameWon)         Statistics.winMultiplier += 1f;
			if (Statistics.ascended)        Statistics.winMultiplier += 0.5f;

		} else if (Dungeon.initialVersion > ShatteredPixelDungeon.v1_2_3){
			int progressDepth = progressDepth(Dungeon.newCycle,
					Statistics.deepestFloor, Statistics.deepestTowerFloor);
			Statistics.progressScore = (double) hero.lvl * progressDepth * 65d;
			Statistics.progressScore = applyScoreLimit(
					Statistics.progressScore, 50_000d, Dungeon.newCycle);

			if (Statistics.heldItemValue == 0) {
				for (Item i : scoringItems(hero)) {
					Statistics.heldItemValue += i.value();
					if (i instanceof CorpseDust && Statistics.deepestFloor >= 10){
						// in case player kept the corpse dust, for a necromancer run
						Statistics.questScores[1] = 2000;
					}
				}
			}
			Statistics.treasureScore = (double) Statistics.goldCollected + Statistics.heldItemValue;
			Statistics.treasureScore = applyScoreLimit(
					Statistics.treasureScore, 20_000d, Dungeon.newCycle);

			/*
			Statistics.exploreScore = 0;
			double scorePerFloor = (double) Statistics.floorsExplored.size * 50d;
			for (Boolean b : Statistics.floorsExplored.valueList()){
				if (b) Statistics.exploreScore += scorePerFloor;
			}

			 */
			Statistics.exploreScore = 0;
			double scorePerFloor = (double) Statistics.floorsExplored.size * 50d;
			for (float percentExplored : Statistics.floorsExplored.valueList()){
				Statistics.exploreScore += Math.round(percentExplored*scorePerFloor);
			}

			Statistics.totalBossScore = 0;
			for (double i : Statistics.bossScores){
				if (i > 0) Statistics.totalBossScore += i;
			}

			Statistics.totalQuestScore = 0;
			for (double i : Statistics.questScores){
				if (i > 0) Statistics.totalQuestScore += i;
			}

			Statistics.winMultiplier = 1f;
			if (Statistics.gameWon)         Statistics.winMultiplier += 1f;
			if (Statistics.ascended)        Statistics.winMultiplier += 0.5f;

		//pre v1.3.0 runs have different score calculations
		//only progress and treasure score, and they are each up to 50% bigger
		//win multiplier is a simple 2x if run was a win, challenge multi is the same as 1.3.0
		} else {
			int progressDepth = progressDepth(Dungeon.newCycle,
					Statistics.deepestFloor, Statistics.deepestTowerFloor);
			Statistics.progressScore = (double) hero.lvl * progressDepth * 100d;
			Statistics.treasureScore = applyScoreLimit(
					Statistics.goldCollected, 30_000d, Dungeon.newCycle);

			Statistics.exploreScore = Statistics.totalBossScore = Statistics.totalQuestScore = 0;

			Statistics.winMultiplier = Statistics.gameWon ? 2 : 1;

		}

		Statistics.chalMultiplier = Math.pow(1.25, Challenges.activeChallenges());
		if(hero.hasTalent(Talent.HEAVY_BURDEN)){
			if(hero.hasTalent(Talent.REVELATION) && Dungeon.isChallenged(Challenges.WEAKENED_TALENT)){
				Statistics.chalMultiplier*=1+1+hero.pointsInTalent(Talent.HEAVY_BURDEN);
			}else{
				Statistics.chalMultiplier*=1+hero.pointsInTalent(Talent.HEAVY_BURDEN);
			}

		}
		Statistics.chalMultiplier = Math.round(Statistics.chalMultiplier * 20d) / 20d;

		if(Dungeon.isChallenged(Challenges.RED_ENVELOPE)){
			Statistics.chalMultiplier =0;
		}
		if(Dungeon.isChallenged(Challenges.TEST_MODE)){
			Statistics.chalMultiplier =0;
		}

		Statistics.totalScore = combineScore(
				Statistics.progressScore,
				Statistics.treasureScore,
				Statistics.exploreScore,
				Statistics.totalBossScore,
				Statistics.totalQuestScore,
				Statistics.winMultiplier,
				Statistics.chalMultiplier);

		return Statistics.totalScore;
	}

	static int progressDepth(boolean newCycle, int deepestFloor, int deepestTowerFloor) {
		return Math.max(0, newCycle ? deepestTowerFloor : deepestFloor);
	}

	private static final double TOWER_FLOOR_SCORE_LIMIT = 20_000d;
	private static final int TOWER_FLOOR_SCORE_LIMIT_DEPTH = 25;
	private static final double TOWER_FLOOR_SCORE_PER_DEPTH =
			TOWER_FLOOR_SCORE_LIMIT / TOWER_FLOOR_SCORE_LIMIT_DEPTH;
	private static final double TOWER_SQUARE_SCORE_COEFFICIENT = 1d;
	private static final double TOWER_TREASURE_THRESHOLD = 20_000d;
	private static final double TOWER_TREASURE_LOG_SCALE = 10_000d;
	private static final double TOWER_BOSS_SCORE = 10_000d;

	static double towerProgressScore(int depth) {
		if (depth <= 0) return 0d;
		double d = depth;
		if (depth <= TOWER_FLOOR_SCORE_LIMIT_DEPTH) {
			return Math.min(TOWER_FLOOR_SCORE_LIMIT,
					d * TOWER_FLOOR_SCORE_PER_DEPTH);
		}
		// Preserve the T25 boundary while retaining unit-coefficient D^2 growth.
		double score = TOWER_FLOOR_SCORE_LIMIT
				+ TOWER_SQUARE_SCORE_COEFFICIENT * d * d
				- TOWER_SQUARE_SCORE_COEFFICIENT
				* TOWER_FLOOR_SCORE_LIMIT_DEPTH * TOWER_FLOOR_SCORE_LIMIT_DEPTH;
		return Double.isFinite(score) ? score : Double.MAX_VALUE;
	}

	static double towerTreasureScore(double rawWealth) {
		if (Double.isNaN(rawWealth) || rawWealth <= 0d) return 0d;
		if (!Double.isFinite(rawWealth)) return Double.MAX_VALUE;
		if (rawWealth <= TOWER_TREASURE_THRESHOLD) return rawWealth;
		double excess = rawWealth - TOWER_TREASURE_THRESHOLD;
		return TOWER_TREASURE_THRESHOLD + TOWER_TREASURE_LOG_SCALE
				* Math.log1p(excess / TOWER_TREASURE_LOG_SCALE);
	}

	static double towerBossScore(int defeatedBosses) {
		return defeatedBosses <= 0 ? 0d : defeatedBosses * TOWER_BOSS_SCORE;
	}

	static double applyScoreLimit(double score, double limit, boolean unlimited) {
		return unlimited ? score : Math.min(score, limit);
	}

	static double combineScore(double progress, double treasure, double explore,
			double bosses, double quests, double winMultiplier, double challengeMultiplier) {
		return (progress + treasure + explore + bosses + quests)
				* winMultiplier * challengeMultiplier;
	}

	public static final String HERO         = "hero";
	public static final String STATS        = "stats";
	public static final String BADGES       = "badges";
	public static final String HANDLERS     = "handlers";
	public static final String CHALLENGES   = "challenges";
	public static final String GAME_VERSION = "game_version";
	public static final String SEED         = "seed";
	public static final String CUSTOM_SEED	= "custom_seed";
	public static final String DAILY	    = "daily";
	public static final String DAILY_REPLAY	= "daily_replay";
	public static final String GOLD         = "gold";

	public static ArrayList<Item> rankingBackpackItems(Bag backpack) {
		return new ArrayList<>(backpack.items);
	}

	public void saveGameData(Record rec){
		if (hero == null){
			rec.gameData = null;
			return;
		}

		rec.gameData = new Bundle();

		Belongings belongings = hero.belongings;

		//save the hero and belongings
		ArrayList<Item> allItems = belongings.backpack.items;
		belongings.backpack.items = rankingBackpackItems(belongings.backpack);

		//remove all buffs (ones tied to equipment will be re-applied)
		for(Buff b : Dungeon.hero.buffs()){
			// Keep permanent weapon-ability state while the ranking hero is serialized.
			if (!(b instanceof MeleeWeapon.Charger)
					&& !(b instanceof MeleeWeapon.MartialMastery)) {
				Dungeon.hero.remove(b);
			}
		}

		rec.gameData.put( HERO, hero );
		Dungeon.quickslot.storeRankingSnapshot(rec.gameData);

		//save stats
		Bundle stats = new Bundle();
		Statistics.storeInBundle(stats);
		rec.gameData.put( STATS, stats);

		//save badges
		Bundle badges = new Bundle();
		Badges.saveLocal(badges);
		rec.gameData.put( BADGES, badges);

		//save handler information
		Bundle handler = new Bundle();
		Scroll.saveSelectively(handler, belongings.backpack.items);
		Potion.saveSelectively(handler, belongings.backpack.items);
		//include potentially worn rings
		if (belongings.misc != null)        belongings.backpack.items.add(belongings.misc);
		if (belongings.ring != null)        belongings.backpack.items.add(belongings.ring);
		Ring.saveSelectively(handler, belongings.backpack.items);
		Wand.saveSelectively(handler, belongings.backpack.items);
		rec.gameData.put( HANDLERS, handler);

		//restore items now that we're done saving
		belongings.backpack.items = allItems;
		
		//save challenges
		rec.gameData.put( CHALLENGES, Dungeon.newCycle ? 0 : Dungeon.challenges );
		if (Dungeon.newCycle) Dungeon.newCycleChallenges.store(rec.gameData);

		rec.gameData.put( GAME_VERSION, Dungeon.initialVersion );

		rec.gameData.put( SEED, Dungeon.seed );
		rec.gameData.put( CUSTOM_SEED, Dungeon.customSeedText );
		rec.gameData.put( DAILY, Dungeon.daily );
		rec.gameData.put( DAILY_REPLAY, Dungeon.dailyReplay );
		rec.gameData.put( GOLD, Dungeon.gold );
	}

	public void loadGameData(Record rec){
		loadGameData(rec, true);
	}

	static boolean hasHeroSnapshot(Record rec) {
		return rec.gameData != null && rec.gameData.contains(HERO) && !rec.gameData.getBundle(HERO).isNull();
	}

	public double loadGameData(Record rec, boolean updateRecordScore){
		Bundle data = rec.gameData;

		Actor.clear();
		hero = null;
		Dungeon.level = null;
		Generator.fullReset();
		Notes.reset();
		Dungeon.quickslot.reset();
		QuickSlotButton.reset();
		Toolbar.swappedQuickslots = false;

		if (!hasHeroSnapshot(rec)) return rec.score;

		Dungeon.skin = rec.skin;
		Dungeon.restoreChallenges(data, rec.newCycle);

		Bundle handler = data.getBundle(HANDLERS);
		Scroll.restore(handler);
		Potion.restore(handler);
		Ring.restore(handler);
		Wand.restore(handler);

		Badges.loadLocal(data.getBundle(BADGES));

		hero = (Hero)data.get(HERO);
		if (hero == null) return rec.score;
		Dungeon.quickslot.restoreRankingSnapshot(data, hero.belongings);
		hero.belongings.identify();
		Statistics.restoreFromBundle(data.getBundle(STATS));


		
		Dungeon.initialVersion = data.getInt(GAME_VERSION);

		if (Dungeon.initialVersion <= ShatteredPixelDungeon.v1_2_3){
			Statistics.gameWon = rec.win;
		}
		double score = calculateScore();
		if (updateRecordScore) rec.score = score;

		if (rec.gameData.contains(SEED)){
			Dungeon.seed = rec.gameData.getLong(SEED);
			Dungeon.customSeedText = rec.gameData.getString(CUSTOM_SEED);
			Dungeon.daily = rec.gameData.getBoolean(DAILY);
			Dungeon.dailyReplay = rec.gameData.getBoolean(DAILY_REPLAY);
		} else {
			Dungeon.seed = -1;
			Dungeon.customSeedText = "";
			Dungeon.daily = Dungeon.dailyReplay = false;
		}
		Dungeon.gold = rec.gameData.contains(GOLD) ? rec.gameData.getInt(GOLD) : 0;
		return score;
	}
	
	private static final String RECORDS	= "records";
	private static final String LATEST	= "latest";
	private static final String TOTAL	= "total";
	private static final String WON     = "won";
	private static final String NEW_CYCLE_TOTAL = "new_cycle_total";
	private static final String NEW_CYCLE_WON   = "new_cycle_won";
	static final String HERO_HALL_RECORDS = "hero_hall_records";
	static final String RESTART_SOURCE_GAME_IDS = "restart_source_game_ids";
	private static final String LATEST_GAME_ID = "latest_game_id";
	private static final String SYNC_GENERATION = "sync_generation";
	private static final String SYNC_REVISION = "sync_device_revision";
	private static final String DELETED_GAME_IDS = "deleted_game_ids";
	private static final String DELETED_HERO_HALL_IDS = "deleted_hero_hall_ids";
	private static final String RESTORED_HERO_HALL_IDS = "restored_hero_hall_ids";

	public static final String LATEST_DAILY	        = "latest_daily";
	public static final String DAILY_HISTORY_DATES  = "daily_history_dates";
	public static final String DAILY_HISTORY_SCORES = "daily_history_scores";

	public void save() {
		saveWithResult();
	}

	public boolean saveWithResult() {
		syncRestartedFlags();
		Bundle bundle = new Bundle();
		bundle.put( RECORDS, records );
		bundle.put( LATEST, lastRecord );
		bundle.put(LATEST_GAME_ID, lastRecord >= 0 && lastRecord < records.size()
				? records.get(lastRecord).gameID : "");
		bundle.put(SYNC_GENERATION, syncGeneration);
		long nextRevision = Math.max(syncRevision + 1, System.currentTimeMillis());
		bundle.put(SYNC_REVISION, nextRevision);
		bundle.put(DELETED_GAME_IDS, deletedGameIDs.toArray(new String[0]));
		bundle.put(DELETED_HERO_HALL_IDS, deletedHeroHallIDs.toArray(new String[0]));
		bundle.put(RESTORED_HERO_HALL_IDS, restoredHeroHallIDs.toArray(new String[0]));
		bundle.put( TOTAL, totalNumber );
		bundle.put( WON, wonNumber );
		bundle.put( NEW_CYCLE_TOTAL, newCycleTotalNumber );
		bundle.put( NEW_CYCLE_WON, newCycleWonNumber );
		bundle.put( HERO_HALL_RECORDS, heroHallRecords );
		bundle.put( RESTART_SOURCE_GAME_IDS,
				restartSourceGameIDs.toArray(new String[0]) );

		bundle.put(LATEST_DAILY, latestDaily);

		long[] dates = new long[dailyScoreHistory.size()];
		double[] scores = new double[dailyScoreHistory.size()];
		int i = 0;
		for (Long l : dailyScoreHistory.keySet()){
			dates[i] = l;
			scores[i] = dailyScoreHistory.get(l);
			i++;
		}
		bundle.put(DAILY_HISTORY_DATES, dates);
		bundle.put(DAILY_HISTORY_SCORES, scores);

		try {
			FileUtils.bundleToFile( RANKINGS_FILE, bundle);
			syncRevision = nextRevision;
			return true;
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
			return false;
		}

	}
	
	public void load() {
		
		if (records != null) {
			return;
		}
		
		records = new ArrayList<>();
		heroHallRecords = new ArrayList<>();
		restartSourceGameIDs.clear();
		deletedGameIDs.clear();
		deletedHeroHallIDs.clear();
		restoredHeroHallIDs.clear();
		syncGeneration = syncRevision = 0;
		lastRecord = -1;
		totalNumber = wonNumber = newCycleTotalNumber = newCycleWonNumber = 0;
		latestDaily = latestDailyReplay = null;
		dailyScoreHistory.clear();
		
		try {
			Bundle bundle = FileUtils.bundleFromFile( RANKINGS_FILE );
			syncGeneration = bundle.contains(SYNC_GENERATION) ? Math.max(0, bundle.getLong(SYNC_GENERATION)) : 0;
			syncRevision = bundle.contains(SYNC_REVISION) ? Math.max(0, bundle.getLong(SYNC_REVISION)) : 0;
			loadSyncIDs(bundle, DELETED_GAME_IDS, deletedGameIDs);
			loadSyncIDs(bundle, DELETED_HERO_HALL_IDS, deletedHeroHallIDs);
			loadSyncIDs(bundle, RESTORED_HERO_HALL_IDS, restoredHeroHallIDs);
			
			for (Bundlable record : bundle.getCollection( RECORDS )) {
				if (!deletedGameIDs.contains(((Record) record).gameID)) records.add((Record) record);
			}
			if (bundle.contains(HERO_HALL_RECORDS)) {
				for (Bundlable record : bundle.getCollection(HERO_HALL_RECORDS)) {
					if (!deletedHeroHallIDs.contains(((Record) record).gameID)) heroHallRecords.add((Record) record);
				}
				Collections.sort(heroHallRecords, scoreComparator);
			}
			boolean needsSave = restoreRestartReservations(bundle);
			lastRecord = bundle.getInt( LATEST );
			if (bundle.contains(LATEST_GAME_ID)) {
				lastRecord = -1;
				String latestID = bundle.getString(LATEST_GAME_ID);
				for (int index = 0; index < records.size(); index++) {
					if (latestID.equals(records.get(index).gameID)) {
						lastRecord = index;
						break;
					}
				}
			}
			ArrayList<Record> originalOrder = new ArrayList<>(records);
			int originalLastRecord = lastRecord;
			normalizeRecords();
			needsSave |= originalLastRecord != lastRecord
					|| !originalOrder.equals(records);
			
			totalNumber = bundle.getInt( TOTAL );
			if (totalNumber == 0) {
				for (Record rec : records) {
					if (!rec.newCycle && rec.customSeed.isEmpty()) {
						totalNumber++;
					}
				}
			}

			wonNumber = bundle.getInt( WON );
			if (wonNumber == 0) {
				for (Record rec : records) {
					if (!rec.newCycle && rec.customSeed.isEmpty() && rec.win) {
						wonNumber++;
					}
				}
			}

			newCycleTotalNumber = bundle.getInt(NEW_CYCLE_TOTAL);
			newCycleWonNumber = bundle.getInt(NEW_CYCLE_WON);
			if (!bundle.contains(NEW_CYCLE_TOTAL)) {
				needsSave = true;
				for (Record rec : records) {
					if (rec.newCycle && rec.customSeed.isEmpty()) {
						newCycleTotalNumber++;
					}
				}
			}
			if (!bundle.contains(NEW_CYCLE_WON)) {
				needsSave = true;
				for (Record rec : records) {
					if (rec.newCycle && rec.customSeed.isEmpty() && rec.win) {
						newCycleWonNumber++;
					}
				}
			}

			if (bundle.contains(LATEST_DAILY)){
				latestDaily = (Record) bundle.get(LATEST_DAILY);

				dailyScoreHistory.clear();
				double[] scores = bundle.getDoubleArray(DAILY_HISTORY_SCORES);
				int i = 0;
				long latestDate = 0;
				for (long date : bundle.getLongArray(DAILY_HISTORY_DATES)){
					dailyScoreHistory.put(date, scores[i]);
					if (date > latestDate) latestDate = date;
					i++;
				}
				if (latestDate > SPDSettings.lastDaily()){
					SPDSettings.lastDaily(latestDate);
				}
			}

			if (needsSave) {
				save();
			}

		} catch (IOException e) {
		}
	}

	private String[] talentSummary(Hero hero) {
		ArrayList<String> summary = new ArrayList<>();
		for (LinkedHashMap<Talent, Integer> tier : hero.talents) {
			for (Talent talent : tier.keySet()) {
				int points = tier.get(talent);
				if (points > 0) {
					summary.add(talent.name() + ":" + points);
				}
			}
		}
		return summary.toArray(new String[0]);
	}

	private static void loadSyncIDs(Bundle bundle, String key, Set<String> ids) {
		if (!bundle.contains(key)) return;
		String[] stored = bundle.getStringArray(key);
		if (stored != null) {
			for (String id : stored) {
				if (id != null && !id.isEmpty()) ids.add(id);
			}
		}
	}
	
	public static class Record implements Bundlable {

		private static final String CAUSE   = "cause";
		private static final String WIN		= "win";
		private static final String SCORE	= "score";
		private static final String CLASS	= "class";
		private static final String TIER	= "tier";
		private static final String SKIN	= "skin";
		private static final String LEVEL	= "level";
		private static final String DEPTH	= "depth";
		private static final String ASCEND	= "ascending";
		private static final String DATA	= "gameData";
		private static final String ID      = "gameID";
		private static final String SEED    = "custom_seed";
		private static final String DAILY   = "daily";
		private static final String RANDOM_MODE = "random_mode";
		private static final String RANDOM_TALENTS = "random_talents";
		private static final String SELECTED_TALENTS = "selected_talents";
		private static final String SUBCLASS = "subclass";
		private static final String ARMOR_ABILITY = "armor_ability";
		private static final String RESTARTED = "restarted";
		private static final String NEW_CYCLE = "new_cycle";

		private static final String DATE    = "date";
		private static final String VERSION = "version";

		public Class cause;
		public boolean win;

		public HeroClass heroClass;
		public int armorTier;
		public int skin;
		public int herolevel;
		public int depth;
		public boolean ascending;

		public Bundle gameData;
		public String gameID;

		//Note this is for summary purposes, visible score should be re-calculated from game data
		public double score;

		public String customSeed;
		public boolean daily;
		public boolean randomMode;
		public String[] randomTalents = new String[0];
		public String[] selectedTalents = new String[0];
		public String subClass = "";
		public String armorAbility = "";
		public boolean restarted;
		public boolean newCycle;

		public String date;
		public String version;

		public String desc(){
			if (win){
				if (ascending){
					return Messages.get(this, "ascended");
				} else {
					return Messages.get(this, "won");
				}
			} else if (cause == null) {
				return Messages.get(this, "something");
			} else if(cause == Talent.ENDLESS_MALICE.getClass()){
				String key = Talent.ENDLESS_MALICE.name()+".rankings_desc";
				if (!hasMessage(cause, key)) {
					return Messages.get(this, "something");
				} else {
					return Messages.get(Talent.ENDLESS_MALICE, key);
				}
			}else {
				if (cause == Hunger.class && heroClass == HeroClass.DM400 && hasMessage(cause, "rankings_dmdesc")) {
					return Messages.get(cause, "rankings_dmdesc");
				}
				if (!hasMessage(cause, "rankings_desc")) {
					return Messages.get(this, "something");
				} else {
					return Messages.get(cause, "rankings_desc", (Messages.get(cause, "name")));
				}
			}
		}

		private boolean hasMessage(Class<?> owner, String key) {
			for (Class<?> current = owner; current != null; current = current.getSuperclass()) {
				if (Messages.canget(current, key)) return true;
			}
			return false;
		}
		
		@Override
		public void restoreFromBundle( Bundle bundle ) {
			
			if (bundle.contains( CAUSE )) {
				cause = bundle.getClass( CAUSE );
			} else {
				cause = null;
			}
			
			win		    = bundle.getBoolean( WIN );
			score	    = bundle.getDouble( SCORE );
			customSeed  = bundle.getString( SEED );
			daily       = bundle.getBoolean( DAILY );
			randomMode  = bundle.contains( RANDOM_MODE ) && bundle.getBoolean( RANDOM_MODE );
			randomTalents = bundle.contains( RANDOM_TALENTS ) ? bundle.getStringArray( RANDOM_TALENTS ) : new String[0];
			selectedTalents = bundle.contains( SELECTED_TALENTS ) ? bundle.getStringArray( SELECTED_TALENTS ) : new String[0];
			subClass = bundle.contains( SUBCLASS ) ? bundle.getString( SUBCLASS ) : "";
			armorAbility = bundle.contains( ARMOR_ABILITY ) ? bundle.getString( ARMOR_ABILITY ) : "";
			restarted = bundle.contains(RESTARTED) && bundle.getBoolean(RESTARTED);
			newCycle = bundle.contains(NEW_CYCLE) && bundle.getBoolean(NEW_CYCLE);
			if (randomTalents == null) randomTalents = new String[0];
			if (selectedTalents == null) selectedTalents = new String[0];
			if (subClass == null) subClass = "";
			if (armorAbility == null) armorAbility = "";

			heroClass	= bundle.getEnum( CLASS, HeroClass.class );
			armorTier	= bundle.getInt( TIER );
			skin        = bundle.getInt( SKIN );
			herolevel   = bundle.getInt( LEVEL );
			depth       = bundle.getInt( DEPTH );
			ascending   = bundle.getBoolean( ASCEND );

			if (bundle.contains( DATE )){
				date = bundle.getString( DATE );
				version = bundle.getString( VERSION );
			} else {
				date = version = null;
			}

			if (bundle.contains(DATA))  gameData = bundle.getBundle(DATA);
			if (bundle.contains(ID))   gameID = bundle.getString(ID);
			
			if (gameID == null || gameID.isEmpty()) gameID = UUID.randomUUID().toString();

		}
		
		@Override
		public void storeInBundle( Bundle bundle ) {
			
			if (cause != null) bundle.put( CAUSE, cause );

			bundle.put( WIN, win );
			bundle.put( SCORE, score );
			bundle.put( SEED, customSeed );
			bundle.put( DAILY, daily );
			bundle.put( RANDOM_MODE, randomMode );
			bundle.put( RANDOM_TALENTS, randomTalents );
			bundle.put( SELECTED_TALENTS, selectedTalents );
			bundle.put( SUBCLASS, subClass );
			bundle.put( ARMOR_ABILITY, armorAbility );
			bundle.put( RESTARTED, restarted );
			bundle.put( NEW_CYCLE, newCycle );

			bundle.put( CLASS, heroClass );
			bundle.put( TIER, armorTier );
			bundle.put( SKIN, skin );
			bundle.put( LEVEL, herolevel );
			bundle.put( DEPTH, depth );
			bundle.put( ASCEND, ascending );

			bundle.put( DATE, date );
			bundle.put( VERSION, version );

			if (gameData != null) bundle.put( DATA, gameData );
			bundle.put( ID, gameID );
		}
	}

	public static final Comparator<Record> scoreComparator = new Comparator<Rankings.Record>() {
		@Override
		public int compare( Record lhs, Record rhs ) {
			//this covers custom seeded runs and dailies
			if (rhs.customSeed.isEmpty() && !lhs.customSeed.isEmpty()){
				return +1;
			} else if (lhs.customSeed.isEmpty() && !rhs.customSeed.isEmpty()){
				return -1;
			}

			int result = Double.compare(rhs.score, lhs.score);
			if (result == 0) {
				return Integer.compare(rhs.gameID.hashCode(), lhs.gameID.hashCode());
			} else {
				return result;
			}
		}
	};

	public ArrayList<Record> recordsForCycle(boolean newCycle) {
		load();
		return filterByCycle(records, newCycle);
	}

	public ArrayList<Record> heroHallRecords() {
		load();
		return new ArrayList<>(heroHallRecords);
	}

	Record resolveRestartSource(Record selected) {
		if (selected == null || selected.gameID == null) {
			return selected;
		}
		load();
		for (Record record : records) {
			if (selected.gameID.equals(record.gameID) && hasHeroSnapshot(record)) {
				return record;
			}
		}
		for (Record record : heroHallRecords) {
			if (selected.gameID.equals(record.gameID) && hasHeroSnapshot(record)) {
				return record;
			}
		}
		return selected;
	}

	boolean isRestartReserved(String gameID) {
		if (gameID == null || gameID.isEmpty()) {
			return false;
		}
		load();
		return restartSourceGameIDs.contains(gameID);
	}

	void setRestartReserved(String gameID, boolean restarted) {
		if (gameID == null || gameID.isEmpty()) {
			return;
		}
		if (restarted) {
			restartSourceGameIDs.add(gameID);
		} else {
			restartSourceGameIDs.remove(gameID);
		}
		syncRestartedFlags();
	}

	void setRestarted(Record source, boolean restarted) {
		if (source != null) {
			setRestartReserved(source.gameID, restarted);
		}
		setRestarted(records, heroHallRecords, source, restarted);
	}

	static void setRestarted(List<Record> records, List<Record> heroHallRecords,
			Record source, boolean restarted) {
		if (source == null) {
			return;
		}
		source.restarted = restarted;
		if (source.gameID == null) {
			return;
		}
		if (records != null) {
			for (Record record : records) {
				if (source.gameID.equals(record.gameID)) {
					record.restarted = restarted;
				}
			}
		}
		if (heroHallRecords != null) {
			for (Record record : heroHallRecords) {
				if (source.gameID.equals(record.gameID)) {
					record.restarted = restarted;
				}
			}
		}
	}

	private boolean restoreRestartReservations(Bundle bundle) {
		LinkedHashSet<String> persisted = storedRestartReservationsFromBundle(bundle);
		restartSourceGameIDs.addAll(restartReservationsFromBundle(bundle));
		boolean flagsChanged = reconcileRestartReservations();
		return !bundle.contains(RESTART_SOURCE_GAME_IDS) || !persisted.equals(restartSourceGameIDs) || flagsChanged;
	}

	boolean refreshRestartReservations() {
		load();
		Set<String> before = new LinkedHashSet<>(restartSourceGameIDs);
		boolean flagsChanged = reconcileRestartReservations();
		return (!flagsChanged && before.equals(restartSourceGameIDs)) || saveWithResult();
	}

	private boolean reconcileRestartReservations() {
		Set<String> active = new LinkedHashSet<>();
		if (GamesInProgress.scanNewCycleBindings(active)) {
			restartSourceGameIDs.retainAll(active);
		}
		restartSourceGameIDs.addAll(active);
		return syncRestartedFlags();
	}

	private boolean syncRestartedFlags() {
		boolean recordsChanged = syncRestartedFlags(records, restartSourceGameIDs);
		return syncRestartedFlags(heroHallRecords, restartSourceGameIDs) || recordsChanged;
	}

	private static boolean syncRestartedFlags(List<Record> records, Set<String> reservations) {
		if (records == null) {
			return false;
		}
		boolean changed = false;
		for (Record record : records) {
			boolean restarted = record.gameID != null && reservations.contains(record.gameID);
			changed |= record.restarted != restarted;
			record.restarted = restarted;
		}
		return changed;
	}

	static LinkedHashSet<String> restartReservationsFromBundle(Bundle bundle) {
		LinkedHashSet<String> result = storedRestartReservationsFromBundle(bundle);
		if (bundle == null || bundle.contains(RESTART_SOURCE_GAME_IDS)) {
			return result;
		}
		collectLegacyRestartReservations(bundle, RECORDS, result);
		collectLegacyRestartReservations(bundle, HERO_HALL_RECORDS, result);
		return result;
	}

	private static LinkedHashSet<String> storedRestartReservationsFromBundle(Bundle bundle) {
		LinkedHashSet<String> result = new LinkedHashSet<>();
		if (bundle == null) {
			return result;
		}
		if (bundle.contains(RESTART_SOURCE_GAME_IDS)) {
			String[] stored = bundle.getStringArray(RESTART_SOURCE_GAME_IDS);
			if (stored != null) {
				for (String gameID : stored) {
					if (gameID != null && !gameID.isEmpty()) {
						result.add(gameID);
					}
				}
			}
		}
		return result;
	}

	private static void collectLegacyRestartReservations(
			Bundle bundle, String key, Set<String> result) {
		if (!bundle.contains(key)) {
			return;
		}
		for (Bundlable bundled : bundle.getCollection(key)) {
			if (bundled instanceof Record) {
				Record record = (Record) bundled;
				if (record.restarted && record.gameID != null && !record.gameID.isEmpty()) {
					result.add(record.gameID);
				}
			}
		}
	}

	public boolean isInHeroHall(Record record) {
		load();
		return record != null && containsHeroHallRecord(heroHallRecords, record.gameID);
	}

	public boolean addToHeroHall(Record record) {
		load();
		if (!copyToHeroHall(heroHallRecords, record)) {
			return false;
		}
		boolean wasDeleted = deletedHeroHallIDs.remove(record.gameID);
		restoredHeroHallIDs.add(record.gameID);
		if (saveWithResult()) {
			uploadCloudData();
			return true;
		}
		removeFromHeroHall(heroHallRecords, record.gameID);
		if (wasDeleted) deletedHeroHallIDs.add(record.gameID);
		restoredHeroHallIDs.remove(record.gameID);
		return false;
	}

	public boolean removeFromHeroHall(Record record) {
		load();
		if (record == null || !containsHeroHallRecord(heroHallRecords, record.gameID)) {
			return false;
		}
		Record removed = null;
		for (Record hallRecord : heroHallRecords) {
			if (record.gameID.equals(hallRecord.gameID)) {
				removed = hallRecord;
				break;
			}
		}
		removeFromHeroHall(heroHallRecords, record.gameID);
		deletedHeroHallIDs.add(record.gameID);
		boolean wasRestored = restoredHeroHallIDs.remove(record.gameID);
		if (saveWithResult()) {
			uploadCloudData();
			return true;
		}
		heroHallRecords.add(removed);
		deletedHeroHallIDs.remove(record.gameID);
		if (wasRestored) restoredHeroHallIDs.add(record.gameID);
		Collections.sort(heroHallRecords, scoreComparator);
		return false;
	}

	public boolean removeRecord(Record record) {
		load();
		if (record == null || record.gameID == null || !records.contains(record)) return false;
		ArrayList<Record> previous = new ArrayList<>(records);
		int previousLatest = lastRecord;
		Record latest = lastRecord >= 0 && lastRecord < records.size() ? records.get(lastRecord) : null;
		records.remove(record);
		deletedGameIDs.add(record.gameID);
		lastRecord = normalizeRecords(records, latest == record ? null : latest);
		if (saveWithResult()) {
			uploadCloudData();
			return true;
		}
		records = previous;
		lastRecord = previousLatest;
		deletedGameIDs.remove(record.gameID);
		return false;
	}

	public boolean clearRecords() {
		load();
		ArrayList<Record> previousRecords = records;
		LinkedHashMap<Long, Double> previousHistory = dailyScoreHistory;
		LinkedHashSet<String> previousDeleted = new LinkedHashSet<>(deletedGameIDs);
		long previousGeneration = syncGeneration;
		Record previousDaily = latestDaily;
		Record previousReplay = latestDailyReplay;
		int[] counts = {lastRecord, totalNumber, wonNumber, newCycleTotalNumber, newCycleWonNumber, localTotal, localWon};
		records = new ArrayList<>();
		dailyScoreHistory = new LinkedHashMap<>();
		deletedGameIDs.clear();
		syncGeneration = Math.max(syncGeneration + 1, System.currentTimeMillis());
		lastRecord = -1;
		totalNumber = wonNumber = newCycleTotalNumber = newCycleWonNumber = localTotal = localWon = 0;
		latestDaily = latestDailyReplay = null;
		if (saveWithResult()) {
			uploadCloudData();
			return true;
		}
		records = previousRecords;
		dailyScoreHistory = previousHistory;
		deletedGameIDs.addAll(previousDeleted);
		syncGeneration = previousGeneration;
		latestDaily = previousDaily;
		latestDailyReplay = previousReplay;
		lastRecord = counts[0]; totalNumber = counts[1]; wonNumber = counts[2];
		newCycleTotalNumber = counts[3]; newCycleWonNumber = counts[4];
		localTotal = counts[5]; localWon = counts[6];
		return false;
	}

	static boolean copyToHeroHall(ArrayList<Record> hall, Record record) {
		if (record == null || record.newCycle || record.gameID == null
				|| containsHeroHallRecord(hall, record.gameID)) {
			return false;
		}
		Bundle recordBundle = new Bundle();
		record.storeInBundle(recordBundle);
		Record copy = new Record();
		copy.restoreFromBundle(recordBundle);
		hall.add(copy);
		Collections.sort(hall, scoreComparator);
		return true;
	}

	static boolean containsHeroHallRecord(List<Record> hall, String gameID) {
		if (gameID == null) {
			return false;
		}
		for (Record record : hall) {
			if (gameID.equals(record.gameID)) {
				return true;
			}
		}
		return false;
	}

	static boolean removeFromHeroHall(ArrayList<Record> hall, String gameID) {
		if (gameID == null) {
			return false;
		}
		for (int i = 0; i < hall.size(); i++) {
			if (gameID.equals(hall.get(i).gameID)) {
				hall.remove(i);
				return true;
			}
		}
		return false;
	}

	static void preserveLocalHeroHall(Bundle localRankings, Bundle cloudRankings) {
		if (localRankings != null && cloudRankings != null
				&& localRankings.contains(HERO_HALL_RECORDS)
				&& !cloudRankings.contains(HERO_HALL_RECORDS)) {
			cloudRankings.put(
					HERO_HALL_RECORDS,
					localRankings.getCollection(HERO_HALL_RECORDS));
		}
		if (cloudRankings != null) {
			cloudRankings.put(RESTART_SOURCE_GAME_IDS,
					restartReservationsFromBundle(localRankings).toArray(new String[0]));
		}
	}

	public int totalNumber(boolean newCycle) {
		return newCycle ? newCycleTotalNumber : totalNumber;
	}

	public int wonNumber(boolean newCycle) {
		return newCycle ? newCycleWonNumber : wonNumber;
	}

	public void normalizeRecords() {
		Record latestRecord = lastRecord >= 0 && lastRecord < records.size()
				? records.get(lastRecord)
				: null;
		lastRecord = normalizeRecords(records, latestRecord);
	}

	static ArrayList<Record> filterByCycle(List<Record> records, boolean newCycle) {
		ArrayList<Record> result = new ArrayList<>();
		for (Record record : records) {
			if (record.newCycle == newCycle) {
				result.add(record);
			}
		}
		return result;
	}

	static int normalizeRecords(ArrayList<Record> records, Record latestRecord) {
		Collections.sort(records, scoreComparator);
		trimCycleRecords(records, false, latestRecord);
		trimCycleRecords(records, true, latestRecord);
		return latestRecord == null ? -1 : records.indexOf(latestRecord);
	}

	static void trimCycleRecords(
			ArrayList<Record> records, boolean newCycle, Record latestRecord) {
		while (filterByCycle(records, newCycle).size() > TABLE_SIZE) {
			Record worst = null;
			Record secondWorst = null;
			for (int i = records.size() - 1; i >= 0; i--) {
				Record record = records.get(i);
				if (record.newCycle != newCycle) {
					continue;
				}
				if (worst == null) {
					worst = record;
				} else {
					secondWorst = record;
					break;
				}
			}
			Record removed = worst == latestRecord ? secondWorst : worst;
			if (removed == null) {
				break;
			}
			records.remove(removed);
		}
	}
}
