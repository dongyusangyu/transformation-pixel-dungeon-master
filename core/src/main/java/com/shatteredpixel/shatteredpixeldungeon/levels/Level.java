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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BlacksmithWebAnchor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.RuneWeb;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WellWater;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.IncubatingMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.OutbreakMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.PaleMiasma;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.tboss.Sewage;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PlantPower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSight;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Shadows;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Infection;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Susceptible;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bandit;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM201;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGeomancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HuntressBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.ExperimentalJumpingSpider;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PestilenceKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.EvilEarthshaker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RogueBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.QuestGenerationState;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SlimeMucus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SacrificialParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.WindParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfChallenge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.EyeOfNewt;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HeavyBoomerang;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Door;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.HighGrass;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PlagueBrazier;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntPredicate;

public abstract class Level implements Bundlable {
	
	public static enum Feeling {
		NONE,
		CHASM,
		SKY_ISLAND,
		WATER,
		GRASS,
		DARK,
		LARGE,
		TRAPS,
		SECRETS,
		BARREN,
		CHAOS,
		RESTAURANT,
		GREAT_LAKE,
		TREASURE,
		THORNS,
		STATUES,
		ALCHEMY,
		CONSTRUCTION,
		SWAMP;

		public String title(){
			return Messages.get(this, name()+"_title");
		}

		public String desc() {
			return Messages.get(this, name()+"_desc");
		}
	}

	protected int width;
	protected int height;
	protected int length;
	
	protected static final float TIME_TO_RESPAWN	= 50;

	public int version;
	
	public int[] map;
	public boolean[] visited;
	public boolean[] mapped;
	public boolean[] discoverable;

	public int viewDistance = Dungeon.isChallenged( Challenges.DARKNESS ) ? 2 : 8;
	
	public boolean[] heroFOV;
	
	public boolean[] passable;
	public boolean[] losBlocking;
	public boolean[] flamable;
	public boolean[] secret;
	public boolean[] solid;
	public boolean[] avoid;
	public boolean[] water;
	public boolean[] pit;

	public boolean[] openSpace;
	
	public Feeling feeling = Feeling.NONE;
	
	public int entrance;
	public int exit;

	public ArrayList<LevelTransition> transitions;

	//when a boss level has become locked.
	public boolean locked = false;
	
	// Shared by the actor and render threads; iterate a toArray snapshot outside the monitor.
	public Set<Mob> mobs;
	public HashSet<com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot> sweeperReboots = new HashSet<>();

	public boolean registerSweeperReboot(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record) {
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot other : sweeperReboots) {
			if (other.isPending() && other.sweeper().id() == record.sweeper().id()) return false;
		}
		return sweeperReboots.add(record);
	}

	public void cancelSweeperReboot(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.Sweeper sweeper) {
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record : sweeperReboots.toArray(new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot[0])) {
			if (record.sweeper() == sweeper) record.cancel();
		}
	}
	public SparseArray<Heap> heaps;
	public HashMap<Class<? extends Blob>,Blob> blobs;
	public SparseArray<Plant> plants;
	public SparseArray<Trap> traps;
	public ArrayList<CustomTilemap> customTiles;
	public ArrayList<CustomTilemap> customTerrain;
	public ArrayList<CustomTilemap> customWalls;
	
	protected ArrayList<Item> itemsToSpawn = new ArrayList<>();

	protected Group visuals;
	protected Group wallVisuals;
	
	public int color1 = 0x004400;
	public int color2 = 0x88CC44;

	private static final String VERSION     = "version";
	private static final String WIDTH       = "width";
	private static final String HEIGHT      = "height";
	private static final String MAP			= "map";
	private static final String VISITED		= "visited";
	private static final String MAPPED		= "mapped";
	private static final String TRANSITIONS	= "transitions";
	private static final String LOCKED      = "locked";
	private static final String HEAPS		= "heaps";
	private static final String PLANTS		= "plants";
	private static final String TRAPS       = "traps";
	private static final String CUSTOM_TILES= "customTiles";
	private static final String CUSTOM_TERRAIN= "customTerrain";
	private static final String CUSTOM_WALLS= "customWalls";
	private static final String MOBS		= "mobs";
	private static final String BLOBS		= "blobs";
	private static final String FEELING		= "feeling";
	private static final String PESTILENCE_WATER_CELL = "pestilence_water_cell";
	private static final String PESTILENCE_WATER_TURNS = "pestilence_water_turns";

	private int pestilenceWaterCell = -1;
	private int pestilenceWaterTurns;
	protected java.util.Random generationRandom;
	private java.util.Random itemRandom;
	/** Experimental content-first builds explicitly install one ledger per geometry attempt. */
	public com.shatteredpixel.shatteredpixeldungeon.items.ContentBuild contentBuild;
	private final Map<String, ArrayList<Item>> contentRewards = new HashMap<>();
	private boolean contentRewardsPrepared;
	private static final String CONTENT_REWARDS = "content_rewards";

	public void prepareContentRewards(Map<Class<?>, List<Item>> rewards) {
		if (contentRewardsPrepared) throw new IllegalStateException("Content rewards already prepared");
		contentRewardsPrepared = true;
		for (Map.Entry<Class<?>, List<Item>> entry : rewards.entrySet()) {
			contentRewards.put(entry.getKey().getName(), new ArrayList<>(entry.getValue()));
		}
	}

	/** Null preserves legacy creation; an empty batch suppresses a previously delivered reward. */
	public List<Item> takeContentRewards(Class<?> carrier) {
		ArrayList<Item> rewards = contentRewards.get(carrier.getName());
		if (rewards == null) return null;
		List<Item> result = new ArrayList<>(rewards);
		rewards.clear();
		return Collections.unmodifiableList(result);
	}

	public boolean dropContentRewards(Class<?> carrier, int cell) {
		List<Item> rewards = takeContentRewards(carrier);
		if (rewards == null) return false;
		for (Item item : rewards) {
			Heap heap = drop(item, cell);
			if (heap.sprite != null) heap.sprite.drop();
		}
		return true;
	}

	public java.util.Random itemGenerationRandom() {
		return Dungeon.generationVersion >= GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION ? itemRandom : null;
	}

	protected Item generateItem(Generator.Category category, boolean defaults) {
		java.util.Random source = itemGenerationRandom();
		if (source == null) {
			return defaults ? Generator.randomUsingDefaults(category)
					: category == null ? Generator.random() : Generator.random(category);
		}
		Generator.State state = Generator.snapshot();
		Item item = state.nextItem(category, GenerationPlan.Context.capture(), defaults, source).create();
		Generator.restore(state);
		return item;
	}

	public static byte[] checkpoint(java.util.Random source) {
		try {
			java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
			try (java.io.ObjectOutputStream out = new java.io.ObjectOutputStream(bytes)) { out.writeObject(source); }
			return bytes.toByteArray();
		} catch (java.io.IOException e) { throw new IllegalStateException("Cannot checkpoint item random", e); }
	}

	public static java.util.Random restoreCheckpoint(byte[] bytes) {
		try (java.io.ObjectInputStream in = new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes))) {
			return (java.util.Random) in.readObject();
		} catch (java.io.IOException | ClassNotFoundException e) {
			throw new IllegalStateException("Cannot restore item random", e);
		}
	}

	public void create() {
		TargetedCell.clearAll();
		com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Floor contentFloor = null;
		if (Dungeon.generationVersion >= com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.VERSION
				&& Dungeon.branch == 0 && Dungeon.depth >= 1 && Dungeon.depth <= 25) {
			if (Dungeon.contentProfile == null || Dungeon.contentProfile.seed != Dungeon.seed) {
				throw new IllegalStateException("A matching initial content profile is required");
			}
			contentFloor = Dungeon.contentProfile.floor(Dungeon.depth);
		}
		boolean transactional = Dungeon.generationVersion > 0;
		Runnable vaultAtEntry = Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION && this instanceof VaultLevel
				? ((VaultLevel) this).preserveGenerationState() : null;
		TimekeepersHourglass hourglass = Dungeon.generationVersion >= 4 && Dungeon.hero != null
				? Dungeon.hero.belongings.getItem(TimekeepersHourglass.class) : null;
		Runnable rollbackEntry = transactional ? captureGenerationRollback(true, hourglass, vaultAtEntry) : null;
		boolean committed = false;

		generationRandom = Random.seeded(levelSeed());
		Random.pushGenerator(generationRandom);
		try {
			itemRandom = Dungeon.generationVersion >= GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION
					? GenerationPlan.itemRandom(levelSeed()) : null;
			boolean planned = Dungeon.generationVersion > 0 && Dungeon.branch == 0
					&& Dungeon.depth >= 1 && Dungeon.depth <= 25;
			GenerationPlan supplies = contentFloor == null ? createSupplies(planned)
					: GenerationPlan.supplies(Dungeon.seed, Dungeon.depth, 0, Dungeon.contentProfile.challenges);
			if (contentFloor != null) {
				feeling = contentFloor.feeling;
				if (feeling == Feeling.DARK) viewDistance = Math.round(5 * viewDistance / 8f);
			} else if (shouldGenerateLevelFeeling()) {
				generateLevelFeeling();
			}
			if (contentFloor == null && this instanceof RegularLevel) ((RegularLevel) this).prepareNaturalItems();
			byte[] itemCheckpoint = itemRandom == null ? null : checkpoint(itemRandom);

			Runnable rollbackAttempt = transactional ? captureGenerationRollback(false, hourglass, vaultAtEntry) : null;
			int attempts = 0;
			do {
				if (++attempts > 1000) {
					throw new IllegalStateException("Layout generation exhausted: seed=" + Dungeon.seed
							+ " depth=" + Dungeon.depth + " branch=" + Dungeon.branch
							+ " version=" + Dungeon.generationVersion + " level=" + getClass().getName()
							+ " attempts=" + (attempts - 1));
				}
				if (itemCheckpoint != null) itemRandom = restoreCheckpoint(itemCheckpoint);
				if (rollbackAttempt != null) rollbackAttempt.run();
				width = height = length = 0;
				transitions = new ArrayList<>();
				mobs = Collections.synchronizedSet(new HashSet<Mob>());
				heaps = new SparseArray<>();
				blobs = new HashMap<>();
				plants = new SparseArray<>();
				traps = new SparseArray<>();
				customTiles = new ArrayList<>();
				customTerrain = new ArrayList<>();
				customWalls = new ArrayList<>();
				if (contentFloor != null) {
					contentRewards.clear();
					contentRewardsPrepared = false;
					contentBuild = new com.shatteredpixel.shatteredpixeldungeon.items.ContentBuild(contentFloor);
					contentBuild.reserveArtifacts();
					contentBuild.prepareDeferredRewards(this);
					for (com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Source source : contentFloor.sources) {
						if (source.kind == com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan.Kind.SUPPLY
								&& !source.isDarknessTorchSupply()) {
							for (Item item : contentBuild.take(source)) addItemToSpawn(item);
						}
					}
				}
			} while (!build());

			buildFlagMaps();
			cleanWalls();
			createMobs();
			createItems();
			if (this instanceof RegularLevel && Dungeon.branch == 0 && Dungeon.depth >= 1 && Dungeon.depth < 25) {
				((RegularLevel) this).createExoticCrystalsLoot();
			}
			// Protect the painted carrier cells after all seeded placement decisions.
			if (this instanceof RegularLevel) ((RegularLevel) this).clearLockedRoomCarrierTraps();
			// Keep seeded placement on the original clearance rules and enable the new rules for play.
			rebuildLargeMobClearance(width, length, solid, passable, openSpace);
			if (contentFloor != null) {
				contentBuild.verifyComplete();
				contentBuild.applyMimicTooth(this);
				if (this instanceof RegularLevel) {
					((RegularLevel) this).placeContentEbonyMimic();
					((RegularLevel) this).placeWantAllKeys();
				}
			}
			if (supplies != null) {
				Dungeon.generatedSupplyFloors = supplies.commitSupplies(Dungeon.depth,
						Dungeon.generatedSupplyFloors, quota -> quota.count++);
			}
			committed = true;
		} finally {
			if (transactional && !committed) {
				if (contentFloor != null) {
					contentBuild = null;
					contentRewards.clear();
					contentRewardsPrepared = false;
				}
				rollbackEntry.run();
			}
			if (this instanceof RegularLevel) ((RegularLevel) this).plannedNaturalItems = null;
			Random.popGenerator();
			generationRandom = null;
			itemRandom = null;
		}
	}

	/** Layout retries keep the chosen atmosphere and advancing geometry RNG; full failure restores entry state. */
	private Runnable captureGenerationRollback(boolean full, TimekeepersHourglass hourglass, Runnable restoreVault) {
		Generator.State generator = Generator.snapshot();
		GenerationPlan.Atmosphere atmosphere = full ? GenerationPlan.Atmosphere.capture() : null;
		SpecialRoom.State specials = SpecialRoom.snapshot();
		SecretRoom.State secrets = SecretRoom.snapshotSecrets();
		Runnable quests = QuestGenerationState.capture();
		ArrayList<Item> pending = new ArrayList<>(itemsToSpawn);
		Dungeon.LimitedDrops[] limits = Dungeon.LimitedDrops.values();
		int[] quotas = new int[limits.length];
		for (int i = 0; i < limits.length; i++) quotas[i] = limits[i].count;
		int supplyFloors = Dungeon.generatedSupplyFloors;
		int sandBags = hourglass == null ? 0 : hourglass.sandBags;
		int originalViewDistance = viewDistance;
		Feeling originalFeeling = feeling;
		return () -> {
			Generator.restore(generator);
			if (full) atmosphere.apply();
			SpecialRoom.restore(specials);
			SecretRoom.restoreSecrets(secrets);
			quests.run();
			if (restoreVault != null) restoreVault.run();
			if (hourglass != null) hourglass.sandBags = sandBags;
			for (int i = 0; i < limits.length; i++) limits[i].count = quotas[i];
			if (full) Dungeon.generatedSupplyFloors = supplyFloors;
			itemsToSpawn.clear();
			itemsToSpawn.addAll(pending);
			if (full) {
				viewDistance = originalViewDistance;
				feeling = originalFeeling;
			}
		};
	}

	private GenerationPlan createSupplies(boolean planned) {
		if (planned) {
			GenerationPlan supplies = GenerationPlan.supplies(
					Dungeon.seed, Dungeon.depth, Dungeon.branch, Dungeon.challenges);
			if (Dungeon.generationVersion >= 4) {
				Generator.State state = Generator.snapshot();
				for (GenerationPlan.Drop drop : supplies.pendingItems(GenerationPlan.Context.capture(),
						Dungeon.challenges, Dungeon.generatedSupplyFloors, shouldGenerateNaturalFood(), state,
						itemGenerationRandom() == null ? generationRandom : itemGenerationRandom())) {
					itemsToSpawn.add(drop.create());
				}
				Generator.restore(state);
				return !supplies.scheduled.isEmpty() && (Dungeon.generatedSupplyFloors & (1 << Dungeon.depth)) == 0
						? supplies : null;
			}
			if (!supplies.scheduled.isEmpty() && (Dungeon.generatedSupplyFloors & (1 << Dungeon.depth)) == 0) {
				for (GenerationPlan.Supply supply : supplies.scheduled) {
					if (supplies.emits(supply)) addItemToSpawn(Reflection.newInstance(supply.type));
				}
			} else {
				supplies = null;
			}
			if (shouldGenerateNaturalFood()) addItemToSpawn(generateItem(Generator.Category.FOOD, false));
			return supplies;
		}

		// Legacy saves retain the original draw order and quota timing.
		if (!Dungeon.bossLevel() && Dungeon.branch == 0) {
			addItemToSpawn(new ScrollOfMetamorphosis());//每层生成一张蜕变

			addItemToSpawn(generateItem(Generator.Category.FOOD, false));

			if (Dungeon.posNeeded()) {
				Dungeon.LimitedDrops.STRENGTH_POTIONS.count++;
				addItemToSpawn( new PotionOfStrength() );
			}
			if (Dungeon.souNeeded()) {
				Dungeon.LimitedDrops.UPGRADE_SCROLLS.count++;
				//every 2nd scroll of upgrade is removed with forbidden runes challenge on
				//TODO while this does significantly reduce this challenge's levelgen impact, it doesn't quite remove it
				//for 0 levelgen impact, we need to do something like give the player all SOU, but nerf them
				//or give a random scroll (from a separate RNG) instead of every 2nd SOU
				if (!Dungeon.isChallenged(Challenges.NO_SCROLLS) || Dungeon.LimitedDrops.UPGRADE_SCROLLS.count%2 != 0){
					addItemToSpawn(new ScrollOfUpgrade());
				}
			}
			if (Dungeon.asNeeded()) {
				Dungeon.LimitedDrops.ARCANE_STYLI.count++;
				addItemToSpawn( new Stylus() );
			}
			if ( Dungeon.enchStoneNeeded() ){
				Dungeon.LimitedDrops.ENCH_STONE.drop();
				addItemToSpawn( new StoneOfEnchantment() );
			}
			if ( Dungeon.intStoneNeeded() ){
				Dungeon.LimitedDrops.INT_STONE.drop();
				addItemToSpawn( new StoneOfIntuition() );
			}
			if ( Dungeon.trinketCataNeeded() ){
				Dungeon.LimitedDrops.TRINKET_CATA.drop();
				addItemToSpawn( new TrinketCatalyst());
			}
		} else if (shouldGenerateNaturalFood()) {
			addItemToSpawn(generateItem(Generator.Category.FOOD, false));
		}
		return null;
	}

	/**
	 * Controls the guaranteed food drop that is separate from random item drops.
	 * Branches can opt in without inheriting the main dungeon's progression drops.
	 */
	protected boolean shouldGenerateNaturalFood() {
		return !Dungeon.bossLevel() && Dungeon.branch == 0;
	}

	/** Branches opt in to the standard non-boss floor atmosphere roll. */
	protected boolean shouldGenerateLevelFeeling() {
		return !Dungeon.bossLevel() && Dungeon.branch == 0 && Dungeon.depth > 1;
	}

	private void generateLevelFeeling() {
		feeling = randomLevelFeeling();
	}

	protected Feeling withLevelFeelingEffects(Feeling selected) {
		if (selected == Feeling.DARK) {
			viewDistance = Math.round(5 * viewDistance / 8f);
		} else if (selected == Feeling.LARGE) {
			if (generationRandom != null && Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION && Dungeon.branch == 0
					&& Dungeon.depth >= 1 && Dungeon.depth <= 25) {
				Generator.State state = Generator.snapshot();
				itemsToSpawn.add(GenerationPlan.food(GenerationPlan.Context.capture(),
						Dungeon.challenges, state, itemGenerationRandom() == null ? generationRandom : itemGenerationRandom(), 1).create());
				Generator.restore(state);
			} else {
				addItemToSpawn(generateItem(Generator.Category.FOOD, false));
			}
		}
		return selected;
	}

	protected Feeling randomLevelFeeling() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			switch (Random.Int(14)) {
				case 0: return withLevelFeelingEffects(Feeling.CHASM);
				case 1: return withLevelFeelingEffects(Feeling.WATER);
				case 2: return withLevelFeelingEffects(Feeling.GRASS);
				case 3: return withLevelFeelingEffects(Feeling.DARK);
				case 4: return withLevelFeelingEffects(Feeling.LARGE);
				case 5: return withLevelFeelingEffects(Feeling.TRAPS);
				case 6: return withLevelFeelingEffects(Feeling.SECRETS);
				default: return randomNormalLevelFeeling();
			}
		}
		GenerationPlan.Atmosphere atmosphere = GenerationPlan.Atmosphere.capture();
		Feeling selected = atmosphere.next(Dungeon.seed, null);
		atmosphere.apply();
		return withLevelFeelingEffects(selected);
	}

	protected Feeling randomNormalLevelFeeling() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			if (Random.Float() < 1 / 7f
					&& Dungeon.isChallenged(Challenges.DARKNESS)
					&& Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)) {
				return withLevelFeelingEffects(Feeling.DARK);
			} else if (Random.Float() < MossyClump.overrideNormalLevelChance()) {
				return MossyClump.getNextFeeling();
			} else if (Random.Float() < TrapMechanism.overrideNormalLevelChance()) {
				return TrapMechanism.getNextFeeling();
			} else {
				return Feeling.NONE;
			}
		}
		GenerationPlan.Atmosphere atmosphere = GenerationPlan.Atmosphere.capture();
		Feeling selected = atmosphere.nextNormal(Dungeon.seed, null);
		atmosphere.apply();
		return withLevelFeelingEffects(selected);
	}

	protected long levelSeed() {
		return Dungeon.seedCurDepth();
	}
	
	public void setSize(int w, int h){
		
		width = w;
		height = h;
		length = w * h;
		
		map = new int[length];
		Arrays.fill( map, usesChasmBase() ? Terrain.CHASM : Terrain.WALL );
		
		visited     = new boolean[length];
		mapped      = new boolean[length];
		
		heroFOV     = new boolean[length];
		
		passable	= new boolean[length];
		losBlocking	= new boolean[length];
		flamable	= new boolean[length];
		secret		= new boolean[length];
		solid		= new boolean[length];
		avoid		= new boolean[length];
		water		= new boolean[length];
		pit			= new boolean[length];

		openSpace   = new boolean[length];
		
		PathFinder.setMapSize(w, h);
	}
	
	public void reset() {
		
		for (Mob mob : mobs.toArray( new Mob[0] )) {
			if (!mob.reset()) {
				mobs.remove( mob );
			}
		}
		createMobs();
	}

	public void playLevelMusic(){
		//do nothing by default
	}

	protected boolean usesChasmBase() {
		return feeling == Feeling.CHASM || feeling == Feeling.SKY_ISLAND;
	}

	public void updateLevelMusic(float elapsed){
		//do nothing by default
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		contentBuild = null;
		contentRewards.clear();
		contentRewardsPrepared = bundle.contains(CONTENT_REWARDS);
		if (contentRewardsPrepared) {
			Bundle rewards = bundle.getBundle(CONTENT_REWARDS);
			for (String carrier : rewards.getKeys()) {
				ArrayList<Item> items = new ArrayList<>();
				for (Bundlable item : rewards.getCollection(carrier)) items.add((Item) item);
				contentRewards.put(carrier, items);
			}
		}

		version = bundle.getInt( VERSION );
		
		//saves from before v2.3.2 are not supported
		if (version < ShatteredPixelDungeon.v2_4_2){
			throw new RuntimeException("old save");
		}

		setSize( bundle.getInt(WIDTH), bundle.getInt(HEIGHT));
		
		mobs = Collections.synchronizedSet(new HashSet<Mob>());
		heaps = new SparseArray<>();
		blobs = new HashMap<>();
		plants = new SparseArray<>();
		traps = new SparseArray<>();
		customTiles = new ArrayList<>();
		customTerrain = new ArrayList<>();
		customWalls = new ArrayList<>();
		
		map		= bundle.getIntArray( MAP );

		visited	= bundle.getBooleanArray( VISITED );
		mapped	= bundle.getBooleanArray( MAPPED );

		transitions = new ArrayList<>();
		for (Bundlable b : bundle.getCollection( TRANSITIONS )){
			transitions.add((LevelTransition) b);
		}

		locked      = bundle.getBoolean( LOCKED );
		
		Collection<Bundlable> collection = bundle.getCollection( HEAPS );
		for (Bundlable h : collection) {
			Heap heap = (Heap)h;
			if (!heap.isEmpty())
				heaps.put( heap.pos, heap );
		}
		
		collection = bundle.getCollection( PLANTS );
		for (Bundlable p : collection) {
			Plant plant = (Plant)p;
			plants.put( plant.pos, plant );
		}

		collection = bundle.getCollection( TRAPS );
		for (Bundlable p : collection) {
			Trap trap = (Trap)p;
			traps.put( trap.pos, trap );
		}

		collection = bundle.getCollection( CUSTOM_TILES );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customTiles.add(vis);
		}

		if (bundle.contains(CUSTOM_TERRAIN)) {
			collection = bundle.getCollection( CUSTOM_TERRAIN );
			for (Bundlable p : collection) {
				CustomTilemap vis = (CustomTilemap)p;
				customTerrain.add(vis);
			}
		}

		collection = bundle.getCollection( CUSTOM_WALLS );
		for (Bundlable p : collection) {
			CustomTilemap vis = (CustomTilemap)p;
			customWalls.add(vis);
		}
		
		collection = bundle.getCollection( MOBS );
		for (Bundlable m : collection) {
			Mob mob = (Mob)m;
			if (mob != null) {
				mobs.add( mob );
			}
		}
		
		collection = bundle.getCollection( BLOBS );
		sweeperReboots.clear();
		for (Bundlable b : bundle.getCollection("sweeper_reboots")) {
			if (b instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot) {
				com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record = (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot)b;
				if (record.isPending()) registerSweeperReboot(record);
			}
		}
		for (Bundlable b : collection) {
			Blob blob = (Blob)b;
			blobs.put( blob.getClass(), blob );
		}

		feeling = bundle.getEnum( FEELING, Feeling.class );
		pestilenceWaterCell = bundle.contains(PESTILENCE_WATER_CELL)
				? bundle.getInt(PESTILENCE_WATER_CELL) : -1;
		pestilenceWaterTurns = bundle.contains(PESTILENCE_WATER_TURNS)
				? Math.max(0, bundle.getInt(PESTILENCE_WATER_TURNS)) : 0;
		if (feeling == Feeling.DARK) {
			viewDistance = Math.round(5 * viewDistance / 8f);
		}

		if (bundle.contains( "mobs_to_spawn" )) {
			for (Class<? extends Mob> mob : bundle.getClassArray("mobs_to_spawn")) {
				if (mob != null) mobsToSpawn.add(mob);
			}
		}

		if (bundle.contains( "respawner" )){
			respawner = (MobSpawner) bundle.get("respawner");
		}

		TargetedCell.clearAll();
		if (bundle.contains( "targeted_cells" )){
			// Decoding registers each warning; only unowned warnings are indexed by tile.
			bundle.getCollection( "targeted_cells" );
		}

		buildFlagMaps();
		cleanWalls();

	}
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		if (contentRewardsPrepared) {
			Bundle rewards = new Bundle();
			for (Map.Entry<String, ArrayList<Item>> entry : contentRewards.entrySet()) {
				rewards.put(entry.getKey(), entry.getValue());
			}
			bundle.put(CONTENT_REWARDS, rewards);
		}
		bundle.put( VERSION, Game.versionCode );
		bundle.put( WIDTH, width );
		bundle.put( HEIGHT, height );
		bundle.put( MAP, map );
		bundle.put( VISITED, visited );
		bundle.put( MAPPED, mapped );
		bundle.put( TRANSITIONS, transitions );
		bundle.put( LOCKED, locked );
		bundle.put( HEAPS, heaps.valueList() );
		bundle.put( PLANTS, plants.valueList() );
		bundle.put( TRAPS, traps.valueList() );
		bundle.put( CUSTOM_TILES, customTiles );
		bundle.put( CUSTOM_TERRAIN, customTerrain );
		bundle.put( CUSTOM_WALLS, customWalls );
		bundle.put( MOBS, mobs );
		bundle.put("sweeper_reboots", sweeperReboots);
		bundle.put( BLOBS, blobs.values() );
		bundle.put( FEELING, feeling );
		bundle.put( PESTILENCE_WATER_CELL, pestilenceWaterCell );
		bundle.put( PESTILENCE_WATER_TURNS, pestilenceWaterTurns );
		bundle.put( "mobs_to_spawn", mobsToSpawn.toArray(new Class[0]));
		bundle.put( "respawner", respawner );
		bundle.put( "targeted_cells", TargetedCell.all() );
	}
	
	public int tunnelTile() {
		if (feeling == Feeling.SKY_ISLAND) {
			return Terrain.CHASM;
		}
		return feeling == Feeling.CHASM ? Terrain.EMPTY_SP : Terrain.EMPTY;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int length() {
		return length;
	}
	
	public String tilesTex() {
		return null;
	}
	
	public String waterTex() {
		return null;
	}
	
	abstract protected boolean build();
	
	private ArrayList<Class<?extends Mob>> mobsToSpawn = new ArrayList<>();
	
	public Mob createMob() {
		return createMob(true);
	}

	public Mob createSummonedMob() {
		return createMob(false);
	}

	protected Mob createMob(boolean rollForChampion) {
		if (mobsToSpawn == null || mobsToSpawn.isEmpty()) {
			mobsToSpawn = MobSpawner.getMobRotation(Dungeon.depth);
		}
        //GLog.i(1+"");

		Class<? extends Mob> type = mobsToSpawn.remove(0);
		// Ordinary elementals seed their cooldown from the floor stream, not the item stream.
		java.util.Random source = Elemental.class.isAssignableFrom(type) ? null : itemGenerationRandom();
		Mob m = MobSpawner.createMob(type, source);
		if (rollForChampion) ChampionEnemy.rollForChampion(m);
		return m;
	}

	abstract protected void createMobs();

	/** Called in placement order for initial population and successful respawns only. */
	protected void onNaturalMobPlaced(Mob mob) {}

	abstract protected void createItems();

	public int entrance(){
		LevelTransition l = getTransition(null);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public int exit(){
		LevelTransition l = getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (l != null){
			return l.cell();
		}
		return 0;
	}

	public LevelTransition getTransition(LevelTransition.Type type){
		if (transitions.isEmpty()){
			return null;
		}
		for (LevelTransition transition : transitions){
			//if we don't specify a type, prefer to return any entrance
			if (type == null &&
					(transition.type == LevelTransition.Type.REGULAR_ENTRANCE
							|| transition.type == LevelTransition.Type.BRANCH_ENTRANCE
							|| transition.type == LevelTransition.Type.SURFACE)){
				return transition;
			} else if (transition.type == type){
				return transition;
			}
		}
		return type != null ? getTransition(null) : transitions.get(0);
	}

	public LevelTransition getTransition(int cell){
		for (LevelTransition transition : transitions){
			if (transition.inside(this, cell)){
				return transition;
			}
		}
		return null;
	}

	//returns true if we immediately transition, false otherwise
	public void onHeroTurnStarted(Hero hero) {
		if (hero == null || !hasActivePestilenceBoss()) return;
		if (Blob.volumeAt(hero.pos, Sewage.class) > 0) Susceptible.apply(hero);

		Class<? extends Blob> miasma = activePestilenceMiasmaAt(hero.pos);
		if (miasma == null || hero.isImmune(miasma)) {
			pestilenceWaterCell = -1;
			pestilenceWaterTurns = 0;
			return;
		}

		if (water != null && hero.pos >= 0 && hero.pos < water.length && water[hero.pos]) {
			if (pestilenceWaterCell != hero.pos) {
				pestilenceWaterCell = hero.pos;
				pestilenceWaterTurns = 1;
			} else {
				pestilenceWaterTurns++;
			}
			if ((pestilenceWaterTurns & 1) == 1) return;
		} else {
			pestilenceWaterCell = -1;
			pestilenceWaterTurns = 0;
		}

		Infection.addStacks(hero, 1);
		if (miasma == OutbreakMiasma.class) {
			Buff.affect(hero, Poison.class).set(3f);
		} else if (miasma == PaleMiasma.class) {
			Buff.prolong(hero, Slow.class, 2f);
		}
	}

	public void onHeroWaited(Hero hero) {
	}

	public void onHeroConsumableUsed(Hero hero, Item item) {
		if (hero != null && item != null && hasActivePestilenceBoss()
				&& (item instanceof Potion || item instanceof Food || item instanceof Scroll)
				&& Blob.volumeAt(hero.pos, OutbreakMiasma.class) > 0) {
			Infection.addStacks(hero, 1);
		}
	}

	private boolean hasActivePestilenceBoss() {
		if (mobs == null) return false;
		for (Mob mob : mobs) {
			if (mob instanceof PestilenceKnight && mob.isAlive()) return true;
		}
		return false;
	}

	private static Class<? extends Blob> activePestilenceMiasmaAt(int cell) {
		if (Blob.volumeAt(cell, PaleMiasma.class) > 0) return PaleMiasma.class;
		if (Blob.volumeAt(cell, OutbreakMiasma.class) > 0) return OutbreakMiasma.class;
		if (Blob.volumeAt(cell, IncubatingMiasma.class) > 0) return IncubatingMiasma.class;
		return null;
	}

	protected final boolean transitionPromptCurrent(Hero hero, LevelTransition transition) {
		return Dungeon.level == this && Dungeon.hero == hero && hero.isAlive() && !locked
				&& !hero.rooted && getTransition(hero.pos) == transition;
	}

	public boolean activateTransition(Hero hero, LevelTransition transition){
		if (locked){
			return false;
		}

		beforeTransition();
		InterlevelScene.curTransition = transition;
		if (transition.type == LevelTransition.Type.REGULAR_EXIT
				|| transition.type == LevelTransition.Type.BRANCH_EXIT) {
			InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
			AgentMinRewardTracker.onTransition(true);
		} else {
			InterlevelScene.mode = InterlevelScene.Mode.ASCEND;
			AgentMinRewardTracker.onTransition(false);
		}
		Game.switchScene(InterlevelScene.class);
		return true;
	}

	//some buff effects have special logic or are cancelled from the hero before transitioning levels
	public static void beforeTransition(){

		//time freeze effects need to resolve their pressed cells before transitioning
		TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
		if (timeFreeze != null) timeFreeze.disarmPresses();
		Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
		if (timeBubble != null) timeBubble.disarmPresses();

		//These buffs do not persist between floors.
		Talent.WarriorFoodImmunity foodImmune = Dungeon.hero.buff(Talent.WarriorFoodImmunity.class);
		if (foodImmune != null) foodImmune.detach();
		ScrollOfChallenge.ChallengeArena arena = Dungeon.hero.buff(ScrollOfChallenge.ChallengeArena.class);
		if (arena != null) arena.detach();
		Challenge.DuelParticipant duel = Dungeon.hero.buff(Challenge.DuelParticipant.class);
		if (duel != null) duel.detach();
		//awareness also doesn't, honestly it's weird that it's a buff
		Awareness awareness = Dungeon.hero.buff(Awareness.class);
		if (awareness != null) awareness.detach();

		Char ally = Stasis.getStasisAlly();
		if (Char.hasProp(ally, Char.Property.IMMOVABLE)){
			Dungeon.hero.buff(Stasis.StasisBuff.class).act();
			GLog.w(Messages.get(Stasis.StasisBuff.class, "left_behind"));
		}

		//spend the hero's partial turns,  so the hero cannot take partial turns between floors
		Dungeon.hero.spendToWhole();
		for (Actor a : Actor.all()){
			//also adjust any other actors that are now ahead of the hero due to this
			if (a.cooldown() < Dungeon.hero.cooldown()){
				a.spendToWhole();
			}
		}
	}

	public void seal(){
		if (!locked) {
			locked = true;
			Buff.affect(Dungeon.hero, LockedFloor.class);
		}
	}
	public void reseal(){
		if (!locked) {
			locked = true;
			Buff.affect(Dungeon.hero, LockedFloor.class);
		}
	}

	public void unseal(){
		if (locked) {
			locked = false;
			if (Dungeon.hero.buff(LockedFloor.class) != null){
				Dungeon.hero.buff(LockedFloor.class).detach();
			}
		}
	}
	public void reunseal(){
		if (locked) {
			locked = false;
			if (Dungeon.hero.buff(LockedFloor.class) != null){
				Dungeon.hero.buff(LockedFloor.class).detach();
			}
		}
	}

	public ArrayList<Item> getItemsToPreserveFromSealedResurrect(){
		ArrayList<Item> items = new ArrayList<>();
		for (Heap h : heaps.valueList()){
			if (h.type == Heap.Type.HEAP) {
				for (Item i : h.items){
					if (i instanceof Bomb){
						((Bomb) i).fuse = null;
					}
					items.add(i);
				}
			}
		}
		for (Mob m : mobs){
			for (PinCushion b : m.buffs(PinCushion.class)){
				items.addAll(b.getStuckItems());
			}
		}
		for (HeavyBoomerang.CircleBack b : Dungeon.hero.buffs(HeavyBoomerang.CircleBack.class)){
			if (b.activeDepth() == Dungeon.depth) items.add(b.cancel());
		}
		return items;
	}

	public Group addVisuals() {
		if (visuals == null || visuals.parent == null){
			visuals = new Group();
		} else {
			visuals.clear();
			visuals.camera = null;
		}
		for (int i=0; i < length(); i++) {
			if (pit[i]) {
				visuals.add( new WindParticle.Wind( i ) );
				if (i >= width() && water[i-width()]) {
					visuals.add( new FlowParticle.Flow( i - width() ) );
				}
			}
		}
		return visuals;
	}

	//for visual effects that should render above wall overhang tiles
	public Group addWallVisuals(){
		if (wallVisuals == null || wallVisuals.parent == null){
			wallVisuals = new Group();
		} else {
			wallVisuals.clear();
			wallVisuals.camera = null;
		}
		return wallVisuals;
	}

    public Group removeWallVisuals(Class<? extends CityLevel.GreenFlame> emitterClass,int pos){
        CityLevel.GreenFlame emitter = null;
        for (Gizmo e : wallVisuals.members){
            if (e.getClass() == emitterClass && ((CityLevel.GreenFlame)e).pos == pos){
                emitter = (CityLevel.GreenFlame)e;
                break;
            }
        }
        if (emitter != null) wallVisuals.remove(emitter);
        return wallVisuals;
    }

	
	public int mobLimit() {
		return 0;
	}

	public int mobCount(){
		float count = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])){
			if (mob.alignment == Char.Alignment.ENEMY && !mob.properties().contains(Char.Property.MINIBOSS)) {
				count += mob.spawningWeight();
			}
		}
		return Math.round(count);
	}

	public Mob findMob( int pos ){
		for (Mob mob : mobs){
			if (mob.pos == pos){
				return mob;
			}
		}
		return null;
	}

	private MobSpawner respawner;

	public Actor addRespawner() {
		if (respawner == null){
			respawner = new MobSpawner();
			Actor.addDelayed(respawner, respawnCooldown());
		} else {
			Actor.add(respawner);
			if (respawner.cooldown() > respawnCooldown()){
				respawner.resetCooldown();
			}
		}
		return respawner;
	}

	public float respawnCooldown(){
		float cooldown;
		if (Statistics.amuletObtained){
			if (Dungeon.depth == 1){
				//very fast spawns on floor 1! 0/2/4/6/8/10/12, etc.
				cooldown = (Dungeon.level.mobCount()) * (TIME_TO_RESPAWN / 25f);
			} else {
				//respawn time is 5/5/10/15/20/25/25, etc.
				cooldown = Math.round(GameMath.gate( TIME_TO_RESPAWN/10f, Dungeon.level.mobCount() * (TIME_TO_RESPAWN / 10f), TIME_TO_RESPAWN / 2f));
			}
		} else if (Dungeon.level.feeling == Feeling.DARK){
			cooldown = 2*TIME_TO_RESPAWN/3f;
		} else {
			cooldown = TIME_TO_RESPAWN;
			if(Dungeon.isChallenged(Challenges.DARKNESS) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
				cooldown = 3*TIME_TO_RESPAWN/4f;
			}
		}
		return cooldown / DimensionalSundial.spawnMultiplierAtCurrentTime();
	}

	public boolean spawnMob(int disLimit){
		PathFinder.buildDistanceMap(Dungeon.hero.pos, BArray.or(passable, avoid, null));
		Mob mob = createMob();
		if (mob.state != mob.PASSIVE) {
			mob.state = mob.WANDERING;
		}
		int tries = 30;
		do {
			mob.pos = randomRespawnCell(mob);
			tries--;
		} while ((mob.pos == -1 || PathFinder.distance[mob.pos] < disLimit) && tries > 0);

		if (Dungeon.hero.isAlive() && mob.pos != -1 && PathFinder.distance[mob.pos] >= disLimit) {
			onNaturalMobPlaced(mob);
			GameScene.add( mob );
			return true;
		} else {
			return false;
		}
	}
	
	public int randomRespawnCell( Char ch ) {
		int cell;
		int count = 0;
		do {

			if (++count > 30) {
				return -1;
			}

			cell = Random.Int( length() );

		} while ((Dungeon.level == this && heroFOV[cell])
				|| !passable[cell]
				|| (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell])
				|| Actor.findChar( cell ) != null);
		return cell;
	}
	
	public int randomDestination( Char ch ) {
		int cell;
		do {
			cell = Random.Int( length() );
		} while (!passable[cell]
				|| (Char.hasProp(ch, Char.Property.LARGE) && !openSpace[cell]));
		return cell;
	}

	/**
	 * Selects a safe landing cell for arrivals from another level. Combat respawns
	 * and teleports should continue to use {@link #randomRespawnCell(Char)}.
	 */
	public int safeArrivalCell( Char ch ) {
		return randomRespawnCell(ch);
	}

	/**
	 * Returns a forced safe cell for an unblessed ankh resurrection, or -1 to
	 * use the normal distant random respawn behavior.
	 */
	public int unblessedAnkhSafeRespawnCell(Char ch) {
		return -1;
	}

	/**
	 * Allows a sealed boss level to remove newly generated one-time supplies
	 * after its map is rebuilt for an unblessed ankh resurrection.
	 */
	public void onSealedResurrectionReset() {
	}

	/** Cleans encounter-owned state on the old level before the hero is revived. */
	public void onBeforeSealedResurrectionReset() {
	}

	/** Rebind saved level-owned actors after ally restoration, before Actor.init schedules them. */
	public void onBeforeActorInit() {
	}

	/** Complete level-owned custody before ally transfer, saving or replacing this level. */
	public void onBeforeLevelLeave() {
		if (mobs == null) return;
		for (Mob mob : mobs) {
			if (mob instanceof EvilEarthshaker) ((EvilEarthshaker) mob).cancelLeapOnDeparture();
		}
	}

	/** Complete encounter retirement before unblessed resurrection preserves inventory. */
	public void onBeforeHeroResurrection() {
	}

	/**
	 * Whether an unfinished special encounter must be rebuilt before a safe arrival.
	 */
	public boolean shouldResetForSafeArrival() {
		return false;
	}

	public boolean isBossTeleportPositionAllowed(int pos) {
		return pos >= 0 && pos < length();
	}
	
	public void addItemToSpawn( Item item ) {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			if (item.getClass() == Food.class && Random.Int(10) < 3
					&& Dungeon.isChallenged(Challenges.NO_FOOD)
					&& Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)) {
				item = new SmallRation();
			}
			if (item != null) itemsToSpawn.add(item);
			return;
		}
		if (item == null) return;
		Class<? extends Item> type = GenerationPlan.spawnType(item.getClass(), Dungeon.challenges, itemGenerationRandom());
		if (type != item.getClass()) item = Reflection.newInstance(type);
		itemsToSpawn.add(item);
	}

	public Item findPrizeItem(){ return findPrizeItem(null); }

	public Item findPrizeItem(Class<?extends Item> match){
		if (Dungeon.generationVersion >= 4) {
			return GenerationPlan.findPrizeItem(itemsToSpawn, match, Item::getClass, itemGenerationRandom());
		}
		if (itemsToSpawn.size() == 0)
			return null;

		if (match == null){
			//if we have a trinket catalyst, always return that first
			for (Item item : itemsToSpawn){
				if (item instanceof TrinketCatalyst){
					itemsToSpawn.remove(item);
					return item;
				}
			}

			Item item = Random.element(itemsToSpawn);
			itemsToSpawn.remove(item);
			return item;
		}

		for (Item item : itemsToSpawn){
			if (match.isInstance(item)){
				itemsToSpawn.remove( item );
				return item;
			}
		}

		return null;
	}

	public void buildFlagMaps() {
		buildFlagMaps(map, length(), passable, losBlocking, flamable, secret, solid, avoid, water, pit);

		for (Blob b : blobs.values()){
			b.onBuildFlagMaps(this);
		}

		buildFlagMaps(width(), length(), passable, avoid, losBlocking, solid, openSpace, generationRandom == null);
	}

	public static void buildFlagMaps(int[] map, int length, boolean[] passable, boolean[] losBlocking,
			boolean[] flamable, boolean[] secret, boolean[] solid, boolean[] avoid,
			boolean[] water, boolean[] pit) {
		for (int i=0; i < length; i++) {
			int flags = Terrain.flags[map[i]];
			passable[i]		= (flags & Terrain.PASSABLE) != 0;
			losBlocking[i]	= (flags & Terrain.LOS_BLOCKING) != 0;
			flamable[i]		= (flags & Terrain.FLAMABLE) != 0;
			secret[i]		= (flags & Terrain.SECRET) != 0;
			solid[i]		= (flags & Terrain.SOLID) != 0;
			avoid[i]		= (flags & Terrain.AVOID) != 0;
			water[i]		= (flags & Terrain.LIQUID) != 0;
			pit[i]			= (flags & Terrain.PIT) != 0;
		}

	}

	/** Apply blob overlays before sealing edges and testing large-mob clearance. */
	public static void buildFlagMaps(int width, int length, boolean[] passable, boolean[] avoid,
			boolean[] losBlocking, boolean[] solid, boolean[] openSpace) {
		buildFlagMaps(width, length, passable, avoid, losBlocking, solid, openSpace, true);
	}

	private static void buildFlagMaps(int width, int length, boolean[] passable, boolean[] avoid,
			boolean[] losBlocking, boolean[] solid, boolean[] openSpace, boolean usePassable) {
		int lastRow = length - width;
		for (int i=0; i < width; i++) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[lastRow + i] = avoid[lastRow + i] = false;
			losBlocking[lastRow + i] = solid[lastRow + i] = true;
		}
		for (int i=width; i < lastRow; i += width) {
			passable[i] = avoid[i] = false;
			losBlocking[i] = solid[i] = true;
			passable[i + width-1] = avoid[i + width-1] = false;
			losBlocking[i + width-1] = solid[i + width-1] = true;
		}

		rebuildLargeMobClearance(width, length, solid, usePassable ? passable : null, openSpace);
	}

	private static void rebuildLargeMobClearance(int width, int length, boolean[] solid,
			boolean[] passable, boolean[] openSpace) {
		if (length == 0) return;
		boolean[] clearance = openSpace == passable || openSpace == solid ? new boolean[length] : openSpace;
		for (int i=0; i < length; i++) {
			clearance[i] = hasLargeMobClearance(i, width, length, solid, passable);
		}
		if (clearance != openSpace) System.arraycopy(clearance, 0, openSpace, 0, length);

	}

	// Large mobs need a clear 2-by-2 corner. Passable doors and webs count as clear.
	private static boolean hasLargeMobClearance(int cell, int width, int length, boolean[] solid, boolean[] passable) {
		int column = cell % width;
		if (cell < width || cell >= length - width || column == 0 || column == width - 1
				|| !allowsLargeMob(cell, solid, passable)) return false;
		boolean west = column > 1 && allowsLargeMob(cell - 1, solid, passable);
		boolean east = column < width - 2 && allowsLargeMob(cell + 1, solid, passable);
		boolean north = cell >= 2 * width && allowsLargeMob(cell - width, solid, passable);
		boolean south = cell < length - 2 * width && allowsLargeMob(cell + width, solid, passable);
		return (north && west && allowsLargeMob(cell - width - 1, solid, passable))
				|| (north && east && allowsLargeMob(cell - width + 1, solid, passable))
				|| (south && west && allowsLargeMob(cell + width - 1, solid, passable))
				|| (south && east && allowsLargeMob(cell + width + 1, solid, passable));
	}

	private static boolean allowsLargeMob(int cell, boolean[] solid, boolean[] passable) {
		return !solid[cell] || (passable != null && passable[cell]);
	}

	//updates open space both on the cell itself and adjacent cells
	public void updateOpenSpace(int cell){
		for (int i : PathFinder.NEIGHBOURS9) {
			if (!insideMap(cell + i)) continue;
			openSpace[cell+i] = hasLargeMobClearance(cell+i, width, length, solid, generationRandom == null ? passable : null);
		}
	}

	public void destroy( int pos ) {
		BlacksmithWebAnchor.clearAt(pos);
		//if raw tile type is flammable or empty
		int terr = map[pos];
		if (terr == Terrain.EMPTY || terr == Terrain.EMPTY_DECO
				|| (Terrain.flags[map[pos]] & Terrain.FLAMABLE) != 0) {
			set(pos, Terrain.EMBERS);
		}
		if(terr == Terrain.BOOKSHELF && Random.Float()<0.1){
			if(Random.Int(2)==1){

                Item item = Generator.random( Generator.Category.SCROLL );
				Dungeon.level.drop(item,pos);
			}else if(Random.Int(5)<3){
				Dungeon.level.drop(new Stylus(),pos);
			}else{
				Dungeon.level.drop(new RubbingsTome(),pos);
			}
		}
		Blob web = blobs.get(Web.class);
		if (web != null){
			web.clear(pos);
		}
	}

	/**
	 * Removes a region decoration that can be destroyed by area effects.
	 * The outer map border is structural and must remain intact.
	 */
	public boolean destroyRegionDeco(int cell) {
		if (!insideMap(cell) || this instanceof SewerLevel) return false;
		if (map[cell] != Terrain.REGION_DECO && map[cell] != Terrain.REGION_DECO_ALT) {
			return false;
		}
		set(cell, Terrain.EMPTY_DECO, this);
		return true;
	}

	public void cleanWalls() {
		if (discoverable == null || discoverable.length != length) {
			discoverable = new boolean[length()];
		}
		cleanWalls(map, width(), length(), discoverable);
	}

	public static void cleanWalls(int[] map, int width, int length, boolean[] discoverable) {
		int[] neighbors9 = {-width-1, -width, -width+1, -1, 0, 1, width-1, width, width+1};
		for (int i=0; i < length; i++) {
			
			boolean d = false;
			
			for (int offset : neighbors9) {
				int n = i + offset;
				if (n >= 0 && n < length && map[n] != Terrain.WALL && map[n] != Terrain.WALL_DECO) {
					d = true;
					break;
				}
			}
			
			discoverable[i] = d;
		}
	}
	
	public static void set( int cell, int terrain ){
		set( cell, terrain, Dungeon.level );
	}
	
	public static void set( int cell, int terrain, Level level ) {
		if (level == null || cell < 0 || cell >= level.length()) return;
		if (terrain == Terrain.WATER && level.traps != null
				&& preserveTrapOnTerrainChange(level, level.traps.get(cell), terrain)) return;
		Painter.set( level, cell, terrain );

		if (terrain != Terrain.TRAP && terrain != Terrain.SECRET_TRAP && terrain != Terrain.INACTIVE_TRAP
				&& !preserveTrapOnTerrainChange(level, level.traps.get(cell), terrain)){
			level.traps.remove( cell );
		}

		int flags = Terrain.flags[terrain];
		level.passable[cell]		= (flags & Terrain.PASSABLE) != 0;
		level.losBlocking[cell]	    = (flags & Terrain.LOS_BLOCKING) != 0;
		level.flamable[cell]		= (flags & Terrain.FLAMABLE) != 0;
		level.secret[cell]		    = (flags & Terrain.SECRET) != 0;
		level.solid[cell]			= (flags & Terrain.SOLID) != 0;
		level.avoid[cell]			= (flags & Terrain.AVOID) != 0;
		level.pit[cell]			    = (flags & Terrain.PIT) != 0;
		level.water[cell]			= terrain == Terrain.WATER;

		if (level instanceof SewerLevel){
			if (level.map[cell] == Terrain.REGION_DECO || level.map[cell] == Terrain.REGION_DECO_ALT){
				level.flamable[cell] = true;
			}
		}


		level.updateOpenSpace(cell);
	}

	static boolean preserveTrapOnTerrainChange(Level level, Trap trap, int terrain) {
		return level instanceof TowerBossLevel && trap instanceof PlagueBrazier
				&& terrain == Terrain.WATER;
	}
	
	public Heap drop( Item item, int cell ) {
		return drop(item, cell, false);
	}

	protected Heap drop(Item item, int cell, boolean sown) {

		if (item == null || Challenges.isItemBlocked(item)){

			//create a dummy heap, give it a dummy sprite, don't add it to the game, and return it.
			//effectively nullifies whatever the logic calling this wants to do, including dropping items.
			Heap heap = new Heap();
			ItemSprite sprite = heap.sprite = new ItemSprite();
			sprite.link(heap);
			return heap;

		}
		
		Heap heap = heaps.get( cell );
		if (blocksItemDrop(heap)) {
			cell = redirectedDropCell(cell);
			heap = heaps.get(cell);
		}
		TowerLevel seedFloor = item instanceof Plant.Seed && Dungeon.level == this && this instanceof TowerLevel
				? (TowerLevel) this : null;
		if (seedFloor != null) seedFloor.seedHeapChanged(cell, false, false);
		if (heap == null) {
			
			heap = new Heap();
			heap.seen = Dungeon.level == this && heroFOV[cell];
			heap.pos = cell;
			heap.drop(item);
			if (map[cell] == Terrain.CHASM || (Dungeon.level != null && pit[cell])) {
				Dungeon.dropToChasm( item );
				GameScene.discard( heap );
			} else {
				heaps.put( cell, heap );
				GameScene.add( heap );
			}
			
		} else {
			heap.drop(item);
		}
		
		if (Dungeon.level != null && ShatteredPixelDungeon.scene() instanceof GameScene) {
			pressCell( cell );
		}
		if (seedFloor != null && heaps.get(cell) == heap) seedFloor.seedHeapChanged(cell, true, sown);
		
		return heap;
	}

	private static boolean blocksItemDrop(Heap heap) {
		return heap != null && (heap.type == Heap.Type.LOCKED_CHEST
				|| heap.type == Heap.Type.CRYSTAL_CHEST);
	}

	private int redirectedDropCell(int origin) {
		boolean[] visited = new boolean[length()];
		ArrayList<Integer> pending = new ArrayList<>();
		pending.add(origin);
		visited[origin] = true;
		for (int index = 0; index < pending.size(); index++) {
			int cell = pending.get(index);
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int dy = -1; dy <= 1; dy++) {
				for (int dx = -1; dx <= 1; dx++) {
					int x = cell % width() + dx;
					int y = cell / width() + dy;
					if (x < 0 || x >= width() || y < 0 || y >= height()) continue;
					int next = x + y * width();
					if (visited[next] || (!passable[next] && !avoid[next])) continue;
					visited[next] = true;
					if (blocksItemDrop(heaps.get(next))) pending.add(next);
					else candidates.add(next);
				}
			}
			if (!candidates.isEmpty()) return Random.element(candidates);
		}
		// No space outside this chest cluster: keep the item in the original chest,
		// retaining its lock and contents rather than losing the item or recursing.
		return origin;
	}
	
	public Plant plant( Plant.Seed seed, int pos ) {

		Plant plant = plants.get( pos );
		if (plant != null) {
			plant.wither();
		}

		if (map[pos] == Terrain.HIGH_GRASS ||
				map[pos] == Terrain.FURROWED_GRASS ||
				map[pos] == Terrain.EMPTY ||
				map[pos] == Terrain.EMBERS ||
				map[pos] == Terrain.EMPTY_DECO) {
			set(pos, Terrain.GRASS, this);
			GameScene.updateMap(pos);
		}

		//we have to get this far as grass placement has RNG implications in levelgen
		if (Dungeon.isChallenged(Challenges.NO_HERBALISM)){
			return null;
		}
		
		plant = seed.couch( pos, this );
		plants.put( pos, plant );
		
		GameScene.plantSeed( pos );

		for (Char ch : Actor.chars()){
			if (ch instanceof WandOfRegrowth.Lotus
					&& ((WandOfRegrowth.Lotus) ch).inRange(pos)
					&& Actor.findChar(pos) != null){
				plant.trigger();
				return null;
			}
		}
		
		return plant;
	}
	
	public void uproot( int pos ) {
		plants.remove(pos);
		GameScene.updateMap( pos );
	}

	public Trap setTrap( Trap trap, int pos ){
		Trap existingTrap = traps.get(pos);
		if (existingTrap != null){
			traps.remove( pos );
		}
		trap.set( pos );
		traps.put( pos, trap );
		GameScene.updateMap( pos );
		return trap;
	}

	public boolean hiddenTrapAt(int cell) {
		Trap trap = traps.get(cell);
		return trap != null && trap.active && !trap.visible;
	}

	public boolean trapAvoidedBy(Char ch, int cell) {
		if (traps == null || cell < 0 || cell >= length()) {
			return false;
		}
		Trap trap = traps.get(cell);
		return trap != null && trap.avoids(ch);
	}

	public void applyTrapAvoidance(Char ch, boolean[] pathable) {
		if (traps == null || ch == null || pathable == null) {
			return;
		}
		for (Trap trap : traps.valueList()) {
			if (trap != null && trap.pos >= 0 && trap.pos < pathable.length && trap.avoids(ch)) {
				pathable[trap.pos] = false;
			}
		}
	}

	public void disarmTrap( int pos ) {
		Trap trap = traps.get(pos);
		if (trap != null && trap.preservesTerrain()) {
			traps.remove(pos);
			GameScene.updateMap(pos);
			return;
		}
		set(pos, Terrain.INACTIVE_TRAP);
		GameScene.updateMap(pos);
	}

	public void discover( int cell ) {
		Trap trap = traps.get( cell );
		if (trap != null && trap.preservesTerrain()) {
			trap.reveal();
		} else {
			set( cell, Terrain.discover( map[cell] ) );
			if (trap != null) trap.reveal();
		}
		GameScene.updateMap( cell );
	}

	public boolean setCellToWater( boolean includeTraps, int cell ){
		if (!insideMap(cell)) return false;
		if (traps != null && preserveTrapOnTerrainChange(this, traps.get(cell), Terrain.WATER)) {
			return false;
		}
		Point p = cellToPoint(cell);

		//if a custom tilemap is over that cell, don't put water there
		for (CustomTilemap cust : customTiles){
			Point custPoint = new Point(p);
			custPoint.x -= cust.tileX;
			custPoint.y -= cust.tileY;
			if (custPoint.x >= 0 && custPoint.y >= 0
					&& custPoint.x < cust.tileW && custPoint.y < cust.tileH){
				if (cust.image(custPoint.x, custPoint.y) != null){
					return false;
				}
			}
		}
		for (CustomTilemap cust : customTerrain){
			Point custPoint = new Point(p);
			custPoint.x -= cust.tileX;
			custPoint.y -= cust.tileY;
			if (custPoint.x >= 0 && custPoint.y >= 0
					&& custPoint.x < cust.tileW && custPoint.y < cust.tileH
					&& !cust.allowWater(custPoint.x, custPoint.y)){
				return false;
			}
		}

		int terr = map[cell];
		if (terr == Terrain.EMPTY || terr == Terrain.GRASS ||
				terr == Terrain.EMBERS || terr == Terrain.EMPTY_SP ||
				terr == Terrain.HIGH_GRASS || terr == Terrain.FURROWED_GRASS
				|| terr == Terrain.EMPTY_DECO){
			set(cell, Terrain.WATER);
			GameScene.updateMap(cell);
			return true;
		} else if (includeTraps && (terr == Terrain.SECRET_TRAP ||
				terr == Terrain.TRAP || terr == Terrain.INACTIVE_TRAP)){
			set(cell, Terrain.WATER);
			Dungeon.level.traps.remove(cell);
			GameScene.updateMap(cell);
			return true;
		}

		return false;
	}
	
	public int fallCell( boolean fallIntoPit ) {
		int result;
		do {
			result = safeArrivalCell( null );
			if (result == -1) return -1;
		} while (traps.get(result) != null
				|| findMob(result) != null);
		return result;
	}
	
	public void occupyCell( Char ch ){
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement.sync(ch, this);
		claimHuntressBossPlant(ch);
		BlacksmithWebAnchor.trample(ch);

		if (!ch.isImmune(Web.class) && Blob.volumeAt(ch.pos, Web.class) > 0){
			blobs.get(Web.class).clear(ch.pos);
			Web.affectChar( ch );
		}

		if (ch == Dungeon.hero && Blob.volumeAt(ch.pos, RuneWeb.class) > 0){
			blobs.get(RuneWeb.class).clear(ch.pos);
			RuneWeb.affectChar(ch);
		}

		// Match the fire's tick radius before an entry trap can kill the arrival.
		if (blobs.get(SacrificialFire.class) != null && ch.buff(SacrificialFire.Marked.class) == null) {
			for (int offset : PathFinder.NEIGHBOURS9) {
				int cell = ch.pos + offset;
				if (cell >= 0 && cell < length() && Blob.volumeAt(cell, SacrificialFire.class) > 0
						&& distance(ch.pos, cell) <= 1) {
					if (heroFOV[ch.pos]) CellEmitter.get(ch.pos).burst(SacrificialParticle.FACTORY, 5);
					Buff.prolong(ch, SacrificialFire.Marked.class, SacrificialFire.Marked.DURATION);
					break;
				}
			}
		}

		Trap entryTrap = traps.get(ch.pos);
		if (entryTrap != null && entryTrap.triggersOnEntry()) {
			pressCell(ch.pos, ch instanceof Hero);
			if (!ch.isAlive()) return;
		}

		if (!ch.flying){

			//we call act here instead of detach in case the debuffs haven't managed to deal dmg once yet
			if (map[ch.pos] == Terrain.WATER){
				if (ch.buff(Burning.class) != null){
					ch.buff(Burning.class).act();
				}
				if (ch.buff(Ooze.class) != null
						&& !com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SwampEntanglement.isSwamp(this)){
					ch.buff(Ooze.class).act();
				}
			}

			if ( (map[ch.pos] == Terrain.GRASS || map[ch.pos] == Terrain.EMBERS)
					&& ch == Dungeon.hero && Dungeon.hero.hasTalent(Talent.REJUVENATING_STEPS)
					&& ch.buff(Talent.RejuvenatingStepsCooldown.class) == null){

				if (!Regeneration.regenOn()){
					set(ch.pos, Terrain.FURROWED_GRASS);
				} else if (ch.buff(Talent.RejuvenatingStepsFurrow.class) != null && ch.buff(Talent.RejuvenatingStepsFurrow.class).count() >= 200) {
					set(ch.pos, Terrain.FURROWED_GRASS);
				} else {
					set(ch.pos, Terrain.HIGH_GRASS);
					Buff.count(ch, Talent.RejuvenatingStepsFurrow.class, 3 - Dungeon.hero.pointsInTalent(Talent.REJUVENATING_STEPS));
				}
				GameScene.updateMap(ch.pos);
				Buff.affect(ch, Talent.RejuvenatingStepsCooldown.class, 15f - 5f*Dungeon.hero.pointsInTalent(Talent.REJUVENATING_STEPS));
			}
			
			if (pit[ch.pos]){
				if (ch == Dungeon.hero) {
					Chasm.heroFall(ch.pos);
				} else if (ch instanceof Mob) {
					Chasm.mobFall( (Mob)ch );
				}
				return;
			}
			
			//characters which are not the hero or a sheep 'soft' press cells
			pressCell( ch.pos, ch instanceof Hero || ch instanceof Sheep);
		} else {
			if (map[ch.pos] == Terrain.DOOR){
				Door.enter( ch.pos );
			}
		}

		if (ch.isAlive() && ch instanceof Piranha && !water[ch.pos]){
			((Piranha) ch).dieOnLand();
		}
		// Includes native displacement (e.g. knockback), which can bypass Char.move.
		if (this == Dungeon.level && ch instanceof PrimordialHero
				&& ((PrimordialHero) ch).sharesPlayerVision()) {
			Dungeon.observe();
			GameScene.updateFog();
		}
	}
	
	//public method for forcing the hard press of a cell. e.g. when an item lands on it
	public void pressCell( int cell ){
		pressCell( cell, true );
	}
	
	//a 'soft' press ignores hidden traps
	//a 'hard' press triggers all things
	private void pressCell( int cell, boolean hard ) {

		Trap trap = traps.get(cell);
		if (trap == null || (!trap.triggersOnEntry() && !trap.preservesTerrain())) {
			trap = null;
		} else if (!trap.visible) {
			if (hard) {
				GLog.i(Messages.get(Level.class, "hidden_trap", trap.name()));
			} else if (!trap.preservesTerrain()) {
				trap = null;
			}
		}
		
		switch (map[cell]) {
		
		case Terrain.SECRET_TRAP:
			if (hard) {
				trap = traps.get( cell );
				GLog.i(Messages.get(Level.class, "hidden_trap", trap.name()));
			}
			break;
			
		case Terrain.TRAP:
			trap = traps.get( cell );
			break;
			
		case Terrain.HIGH_GRASS:
		case Terrain.FURROWED_GRASS:
			HighGrass.trample( this, cell);
			break;
			
		case Terrain.WELL:
			WellWater.affectCell( cell );
			break;
			
		case Terrain.DOOR:
			Door.enter( cell );
			break;
		}

		TimekeepersHourglass.timeFreeze timeFreeze =
				Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);

		Swiftthistle.TimeBubble bubble =
				Dungeon.hero.buff(Swiftthistle.TimeBubble.class);

		if (trap != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				bubble.setDelayedPress(cell);
				
			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAP);
				discover(cell);
				timeFreeze.setDelayedPress(cell);
				
			} else {
				if (Dungeon.hero.pos == cell) {
					Dungeon.hero.interrupt();
				}
				trap.trigger();

			}
		}
		
		Plant plant = plants.get( cell );
		if (plant != null) {
			if (bubble != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				bubble.setDelayedPress(cell);

			} else if (timeFreeze != null){
				Sample.INSTANCE.play(Assets.Sounds.TRAMPLE, 1, Random.Float( 0.96f, 1.05f ) );
				timeFreeze.setDelayedPress(cell);

			} else {
				plant.trigger();

			}
		}

		if (hard && Blob.volumeAt(cell, Web.class) > 0){
			blobs.get(Web.class).clear(cell);
		}
	}

	private void claimHuntressBossPlant(Char ch) {
		if (!(ch instanceof HuntressBoss)) {
			return;
		}
		HuntressBoss boss = (HuntressBoss) ch;
		Plant plant = plants.get(ch.pos);
		HuntressBoss.WardenBoon boon = HuntressBoss.boonForPlant(plant);
		if (plant == null || boss.phase() != HuntressBoss.Phase.WARDEN || boon == null) {
			return;
		}
		uproot(ch.pos);
		set(ch.pos, Terrain.FURROWED_GRASS, this);
		boss.onPlantClaimed(ch.pos, boon);
	}

	private static boolean[] heroMindFov;

	private static boolean[] modifiableBlocking;

	private void markNeighbourhood(boolean[] array, int center) {
		markNeighbourhood(array, center, 1);
	}

	private void markNeighbourhood(boolean[] array, int center, int radius) {
		if (array == null || array.length != length() || center < 0 || center >= length()) {
			return;
		}
		int centerX = center % width();
		int centerY = center / width();
		for (int y = Math.max(0, centerY - radius); y <= Math.min(height() - 1, centerY + radius); y++) {
			for (int x = Math.max(0, centerX - radius); x <= Math.min(width() - 1, centerX + radius); x++) {
				array[x + y * width()] = true;
			}
		}
	}

	/** Native direct projection only: no movement, shared caches, senses or exploration writes. */
	public boolean canSeeFromWarSeat(Char observer, int fromCell, int targetCell, int seatDistance) {
		return targetCell >= 0 && targetCell < length()
				&& warSeatFieldOfView(observer, fromCell, seatDistance)[targetCell];
	}

	/** A read-only projection for placing visible command units without revealing extra terrain. */
	public boolean[] warSeatFieldOfView(Char observer, int fromCell, int seatDistance) {
		return warSeatFieldOfView(observer, fromCell, seatDistance, null, null);
	}

	/** Project terrain and the removal of specific smoke cells without changing native field of view. */
	public boolean[] warSeatFieldOfView(Char observer, int fromCell, int seatDistance,
			boolean[] projectedBlocking, IntPredicate clearedSmoke) {
		boolean[] output = new boolean[length()];
		if (this != Dungeon.level || observer == null || !observer.isAlive()
				|| fromCell < 0 || fromCell >= length() || (seatDistance != 6 && seatDistance != 7)) return output;
		castNativeDirectSight(observer, fromCell, seatDistance, output, projectedBlocking, clearedSmoke);
		return output;
	}

	public void updateFieldOfView( Char c, boolean[] fieldOfView ) {
		if (c == null || fieldOfView == null || fieldOfView.length != length()
				|| c.pos < 0 || c.pos >= length()) {
			if (fieldOfView != null && fieldOfView.length == length()) {
				BArray.setFalse(fieldOfView);
			}
			return;
		}

		if (!updatePrimordialFieldOfView(c, fieldOfView)) {
			updateNativeFieldOfView(c, fieldOfView);
		}
	}

	/** Rebuild native bases before publishing, never reading a previously shared character cache. */
	private boolean updatePrimordialFieldOfView(Char c, boolean[] fieldOfView) {
		if (!(c instanceof PrimordialHero) || this != Dungeon.level || mobs == null) return false;
		PrimordialHero caller = (PrimordialHero) c;
		Mob[] currentMobs = mobs.toArray(new Mob[0]);
		WarBattleController battle = null;
		for (Mob mob : currentMobs) {
			if (mob instanceof WarKnight) {
				WarBattleController candidate = ((WarKnight) mob).controller();
				if (candidate != null && candidate.liveOwner() == mob && candidate.controls(caller)) {
					battle = candidate;
					break;
				}
			}
		}
		if (battle == null) return false;

		ArrayList<PrimordialHero> members = new ArrayList<>();
		for (Mob mob : currentMobs) {
			if (mob instanceof PrimordialHero && mob.pos >= 0 && mob.pos < length()
					&& battle.controls((PrimordialHero) mob)) {
				members.add((PrimordialHero) mob);
			}
		}
		boolean[] shared = new boolean[length()];
		boolean[] base = new boolean[length()];
		for (PrimordialHero member : members) {
			updateNativeFieldOfView(member, base);
			BArray.or(shared, base, shared);
		}
		// Separate storage also repairs null, differently sized or previously aliased caches.
		for (PrimordialHero member : members) {
			member.fieldOfView = shared.clone();
		}
		System.arraycopy(shared, 0, fieldOfView, 0, length());
		return true;
	}

	/** Shared direct sight; scratch blocking belongs only to this invocation. */
	private int castNativeDirectSight(Char c, int fromCell, int spectatorMinimumRadius, boolean[] fieldOfView) {
		return castNativeDirectSight(c, fromCell, spectatorMinimumRadius, fieldOfView, null, null);
	}

	private int castNativeDirectSight(Char c, int fromCell, int spectatorMinimumRadius, boolean[] fieldOfView,
			boolean[] projectedBlocking, IntPredicate clearedSmoke) {
		boolean sighted = c.buff( Blindness.class ) == null && c.buff( Shadows.class ) == null
						&& c.isAlive();
		int currentViewDistance = 1;
		if (sighted || spectatorMinimumRadius > 0) {
			boolean[] blocking = null;
			boolean[] baseBlocking = projectedBlocking == null ? losBlocking : projectedBlocking;

			//grass is see-through by some specific entities, but not during the fungi quest
			if (!(this instanceof MiningLevel) || Blacksmith.Quest.Type() != Blacksmith.Quest.FUNGI){
				if ((c instanceof Hero && ((Hero) c).subClass.is(HeroSubClass.WARDEN))
						|| c instanceof YogFist.SoiledFist || c instanceof GnollGeomancer
						|| c instanceof HuntressBoss || c instanceof ExperimentalJumpingSpider) {
					if (blocking == null) {
						blocking = baseBlocking.clone();
					}
					for (int i = 0; i < blocking.length; i++) {
						if (insideMap(i) && blocking[i]
							&& (map[i] == Terrain.HIGH_GRASS || map[i] == Terrain.FURROWED_GRASS)) {
							blocking[i] = false;
						}
					}
				}
			}

			//allies and specific enemies can see through shrouding fog
			if ((c.alignment != Char.Alignment.ALLY && !(c instanceof GnollGeomancer))
					&& blobs.containsKey(SmokeScreen.class)
					&& blobs.get(SmokeScreen.class).volume > 0) {
				if (blocking == null) {
					blocking = baseBlocking.clone();
				}
				Blob s = blobs.get(SmokeScreen.class);
				for (int i = 0; i < blocking.length; i++){
					if (!blocking[i] && s.cur[i] > 0 && (clearedSmoke == null || !clearedSmoke.test(i))){
						blocking[i] = true;
					}
				}
			}

			if (blocking == null){
				blocking = baseBlocking;
			}

			float viewDist = c.viewDistance;
			if (c instanceof Hero){
				viewDist += PlantPower.extraSight(c);
				if (this instanceof TowerBossLevel && ((TowerBossLevel) this).limitsWarSight(c)) {
					viewDist = c.buff(Light.class) == null ? 2 : Light.litDistance(2);
				}
				viewDist *= 1f + 0.25f*((Hero) c).pointsInTalent(Talent.FARSIGHT);
				viewDist *= 1f-0.2f*((Hero) c).pointsNegative(Talent.SHORTSIGHTED);
				viewDist *= EyeOfNewt.visionRangeMultiplier();
				if(c.buff(RogueBoss.BLiness.class)!=null){
					viewDist = 2;
					if(Dungeon.isChallenged(Challenges.DARKNESS) && c.buff(Light.class)==null){
						viewDist = 1;
					}
				}
			}

			if (spectatorMinimumRadius > 0) {
				viewDist = Math.max(sighted ? viewDist : 1f, spectatorMinimumRadius);
			}
			currentViewDistance = ShadowCaster.limitDistance(Math.round(viewDist));
			ShadowCaster.castShadow(fromCell % width(), fromCell / width(), width(), fieldOfView, blocking, currentViewDistance);
		} else {
			BArray.setFalse(fieldOfView);
		}
		return currentViewDistance;
	}

	/** Native single-character projection and the original Hero-only senses/exploration tail. */
	private void updateNativeFieldOfView(Char c, boolean[] fieldOfView) {
		int cx = c.pos % width();
		int cy = c.pos / width();
		boolean limitTowerSight = c == Dungeon.hero && this == Dungeon.level
				&& Dungeon.isTowerChallenged(NewCycleChallenges.Option.DARKNESS)
				&& Dungeon.depth < Statistics.deepestTowerFloor;
		boolean sighted = c.buff(Blindness.class) == null && c.buff(Shadows.class) == null && c.isAlive();
		WarBattleController seats = WarCommander.source(c);
		int minimum = 0;
		if (seats != null) {
			int[] cells = seats.spectatorCells();
			minimum = distance(cells[0], cells[1]);
		}
		int currentViewDistance = castNativeDirectSight(c, c.pos, minimum, fieldOfView);

		int sense = 1;
		//Currently only the hero can get mind vision
		if (c.isAlive() && c == Dungeon.hero) {
			for (Buff b : c.buffs( MindVision.class )) {
				sense = Math.max( ((MindVision)b).distance, sense );
			}
			if (c.buff(MagicalSight.class) != null){
				sense = Math.max( MagicalSight.DISTANCE, sense );
			}
			if (c instanceof Hero) {
				sense = Math.max(sense, Talent.falconEyePiercingDistance(
						((Hero) c).pointsInTalent(Talent.FALCON_EYE), currentViewDistance, sighted));
			}
		}
		sense = ShadowCaster.limitDistance(sense);

		//uses rounding
		if (!sighted || sense > 1) {

			int[][] rounding = ShadowCaster.rounding;

			int left, right;
			int pos;
			for (int y = Math.max(0, cy - sense); y <= Math.min(height()-1, cy + sense); y++) {
				if (rounding[sense][Math.abs(cy - y)] < Math.abs(cy - y)) {
					left = cx - rounding[sense][Math.abs(cy - y)];
				} else {
					left = sense;
					while (rounding[sense][left] < rounding[sense][Math.abs(cy - y)]){
						left--;
					}
					left = cx - left;
				}
				right = Math.min(width()-1, cx + cx - left);
				left = Math.max(0, left);
				pos = left + y * width();
				System.arraycopy(discoverable, pos, fieldOfView, pos, right - left + 1);
			}
		}

		if (c instanceof SpiritHawk.HawkAlly && Dungeon.hero.pointsInTalent(Talent.EAGLE_EYE) >= 3){
			int range = 1+(Dungeon.hero.pointsInTalent(Talent.EAGLE_EYE)-2);
			for (Mob mob : mobs) {
				int p = mob.pos;
				if (p < 0 || p >= length()) {
					continue;
				}
				if (!fieldOfView[p] && distance(c.pos, p) <= range) {
					markNeighbourhood(fieldOfView, p);
				}
			}
		}

		//Currently only the hero can get mind vision or awareness
		if (c.isAlive() && c == Dungeon.hero) {

			if (heroMindFov == null || heroMindFov.length != length()){
				heroMindFov = new boolean[length];
			} else {
				BArray.setFalse(heroMindFov);
			}

			Dungeon.hero.mindVisionEnemies.clear();
			if (c.hasBuffOfType(MindVision.class)) {
				for (Mob mob : mobs) {
					if (mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL&& ((Mimic) mob).stealthy()){
						continue;
					}
					markNeighbourhood(heroMindFov, mob.pos);
				}
			} else {

				int mindVisRange = 0;
				if (((Hero) c).hasTalent(Talent.HEIGHTENED_SENSES)){
					mindVisRange = 1+((Hero) c).pointsInTalent(Talent.HEIGHTENED_SENSES);
				}
				if (c.buff(DivineSense.DivineSenseTracker.class) != null){
					mindVisRange = 4+4*((Hero) c).pointsInTalent(Talent.DIVINE_SENSE);
				}
				mindVisRange = Math.max(mindVisRange, EyeOfNewt.mindVisionRange());
				int heroRange = PlantPower.Kind.FADELEAF.active(c) != null ? Math.max(5, mindVisRange) : mindVisRange;

				//power of many's life link spell allows allies to get divine sense
				Char ally = PowerOfMany.getPoweredAlly();
				if (ally != null && ally.buff(DivineSense.DivineSenseTracker.class) == null){
					ally = null;
				}

				if (heroRange >= 1) {
					for (Mob mob : mobs) {
						if (mob instanceof Mimic && mob.alignment == Char.Alignment.NEUTRAL && ((Mimic) mob).stealthy()){
							continue;
						}
						int p = mob.pos;
						if (p < 0 || p >= length()) {
							continue;
						}
						if (!fieldOfView[p] && (distance(c.pos, p) <= heroRange || (ally != null && distance(ally.pos, p) <= mindVisRange))) {
							markNeighbourhood(heroMindFov, p);
						}
					}
				}
			}

			if (c.buff( Awareness.class ) != null) {
				for (Heap heap : heaps.valueList()) {
					markNeighbourhood(heroMindFov, heap.pos);
				}
			}

			for (TalismanOfForesight.CharAwareness a : c.buffs(TalismanOfForesight.CharAwareness.class)){
				Char ch = (Char) Actor.findById(a.charID);
				if (ch == null || !ch.isAlive()) {
					continue;
				}
				int p = ch.pos;
				if (p < 0 || p >= length()) continue;
				if (a instanceof TwinDemonEyes.TwinEyeAwareness) {
					heroMindFov[p] = true;
				} else {
					markNeighbourhood(heroMindFov, p);
				}
			}

			for (TalismanOfForesight.HeapAwareness h : c.buffs(TalismanOfForesight.HeapAwareness.class)){
				if (Dungeon.depth != h.depth || Dungeon.branch != h.branch) continue;
				markNeighbourhood(heroMindFov, h.pos);
			}

			boolean[] primordialSight = null;
			for (Mob m : mobs){
				if (!m.isAlive() || m.pos < 0 || m.pos >= length()) {
					continue;
				}
				if (m instanceof PrimordialHero) {
					if (((PrimordialHero) m).sharesPlayerVision()) {
						// Use the donor's real LOS, not its reciprocal troop AI cache.
						if (primordialSight == null) primordialSight = new boolean[length()];
						updateNativeFieldOfView(m, primordialSight);
						BArray.or(heroMindFov, primordialSight, heroMindFov);
					}
				} else if (m instanceof WandOfWarding.Ward
						|| m instanceof WandOfRegrowth.Lotus
						|| m instanceof SpiritHawk.HawkAlly
						|| m instanceof AuxiliaryDrone.ScoutDrone
						|| m.buff(PowerOfMany.PowerBuff.class) != null){
					boolean needsFieldOfView = m.fieldOfView == null || m.fieldOfView.length != length();
					if (needsFieldOfView){
						m.fieldOfView = new boolean[length()];
					}
					if (m instanceof AuxiliaryDrone.ScoutDrone) {
						((AuxiliaryDrone.ScoutDrone) m).updateVisionDistance();
						updateFieldOfView(m, m.fieldOfView);
					} else if (needsFieldOfView) {
						updateFieldOfView(m, m.fieldOfView);
					}
					BArray.or(heroMindFov, m.fieldOfView, heroMindFov);
				}else if((m instanceof InstructionTool.Drone && Dungeon.droneVison) || m instanceof SlimeMucus){
					if(m.pos >= 0 && m.pos < length())heroMindFov[m.pos]=true;

				}
			}

			if (Dungeon.droneVison && c instanceof Hero
					&& ((Hero) c).subClass.is(HeroSubClass.AU400)
					&& ((Hero) c).hasTalent(Talent.HELLO_WORLD)) {
				int points = ((Hero) c).pointsInTalent(Talent.HELLO_WORLD);
				for (Mob m : mobs.toArray(new Mob[0])) {
					if (!(m instanceof AuxiliaryDrone)
							|| m instanceof AuxiliaryDrone.ScoutDrone
							|| !m.isAlive()
							|| m.pos < 0 || m.pos >= length()) continue;
					if (m.fieldOfView == null || m.fieldOfView.length != length()) {
						m.fieldOfView = new boolean[length()];
					}
					int oldViewDistance = m.viewDistance;
					m.viewDistance = Talent.helloWorldVisionRange(points);
					try {
						updateFieldOfView(m, m.fieldOfView);
					} finally {
						m.viewDistance = oldViewDistance;
					}
					BArray.or(heroMindFov, m.fieldOfView, heroMindFov);
				}
			}

			for (RevealedArea a : c.buffs(RevealedArea.class)){
				if (Dungeon.depth != a.depth || Dungeon.branch != a.branch) continue;
				markNeighbourhood(heroMindFov, a.pos);
			}

			//set mind vision chars
			for (Mob mob : mobs) {
				if (mob.pos < 0 || mob.pos >= length()
						|| (limitTowerSight && distance(c.pos, mob.pos) > 1)) {
					continue;
				}
				if (heroMindFov[mob.pos] && !fieldOfView[mob.pos]){
					Dungeon.hero.mindVisionEnemies.add(mob);
				}
			}

			BArray.or(heroMindFov, fieldOfView, fieldOfView);

		}

		if (c == Dungeon.hero) {
			if (this instanceof TowerBossLevel) {
				int objective = ((TowerBossLevel) this).warEyeObjectiveCell();
				if (objective >= 0) fieldOfView[objective] = true;
			}
			if (limitTowerSight) {
				int left = Math.max(0, cx - 1);
				int right = Math.min(width(), cx + 2);
				for (int y = 0; y < height(); y++) {
					int row = y * width();
					if (Math.abs(y - cy) > 1) {
						Arrays.fill(fieldOfView, row, row + width(), false);
					} else {
						Arrays.fill(fieldOfView, row, row + left, false);
						Arrays.fill(fieldOfView, row + right, row + width(), false);
					}
				}
			}
			for (Heap heap : heaps.valueList())
				if (!heap.seen && fieldOfView[heap.pos])
					heap.seen = true;
		}

	}

	public float levelExplorePercent( int depth ){
		return 0;
	}

	public int distance( int a, int b ) {
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return Math.max( Math.abs( ax - bx ), Math.abs( ay - by ) );
	}
	
	public boolean adjacent( int a, int b ) {
		return distance( a, b ) == 1;
	}
	
	//uses pythagorean theorum for true distance, as if there was no movement grid
	public float trueDistance(int a, int b){
		int ax = a % width();
		int ay = a / width();
		int bx = b % width();
		int by = b / width();
		return (float)Math.sqrt(Math.pow(Math.abs( ax - bx ), 2) + Math.pow(Math.abs( ay - by ), 2));
	}

	//Validate the saved position against base terrain. Blob overlays can temporarily block valid cells.
	public boolean invalidHeroPos( int tile ){
		return !insideMap(tile) || (Terrain.flags[map[tile]] & (Terrain.PASSABLE | Terrain.AVOID)) == 0;
	}

	//returns true if the input is a valid tile within the level
	public boolean insideMap( int tile ){
				//top and bottom row and beyond
		return !((tile < width || tile >= length - width) ||
				//left and right column
				(tile % width == 0 || tile % width == width-1));
	}

	public Point cellToPoint( int cell ){
		return new Point(cell % width(), cell / width());
	}

	public int pointToCell( Point p ){
		return p.x + p.y*width();
	}
	
	public String tileName( int tile ) {
		
		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_name");
			case Terrain.EMPTY:
			case Terrain.EMPTY_SP:
			case Terrain.EMPTY_DECO:
			case Terrain.CUSTOM_DECO_EMPTY:
			case Terrain.SECRET_TRAP:
				return Messages.get(Level.class, "floor_name");
			case Terrain.GRASS:
				return Messages.get(Level.class, "grass_name");
			case Terrain.WATER:
				return Messages.get(Level.class, "water_name");
			case Terrain.WALL:
			case Terrain.WALL_DECO:
			case Terrain.SECRET_DOOR:
				return Messages.get(Level.class, "wall_name");
			case Terrain.DOOR:
				return Messages.get(Level.class, "closed_door_name");
			case Terrain.OPEN_DOOR:
				return Messages.get(Level.class, "open_door_name");
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(Level.class, "entrace_name");
			case Terrain.EXIT:
				return Messages.get(Level.class, "exit_name");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_name");
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "furrowed_grass_name");
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return Messages.get(Level.class, "locked_door_name");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_name");
			case Terrain.PEDESTAL:
				return Messages.get(Level.class, "pedestal_name");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(Level.class, "high_grass_name");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_name");
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "unlocked_exit_name");
			case Terrain.WELL:
				return Messages.get(Level.class, "well_name");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_name");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_name");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_name");
			case Terrain.BOOKSHELF:
				return Messages.get(Level.class, "bookshelf_name");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_name");
			default:
				return Messages.get(Level.class, "default_name");
		}
	}
	
	public String tileDesc( int tile ) {
		
		switch (tile) {
			case Terrain.CHASM:
				return Messages.get(Level.class, "chasm_desc");
			case Terrain.WATER:
				return Messages.get(Level.class, "water_desc");
			case Terrain.ENTRANCE:
			case Terrain.ENTRANCE_SP:
				return Messages.get(Level.class, "entrance_desc");
			case Terrain.EXIT:
			case Terrain.UNLOCKED_EXIT:
				return Messages.get(Level.class, "exit_desc");
			case Terrain.EMBERS:
				return Messages.get(Level.class, "embers_desc");
			case Terrain.HIGH_GRASS:
			case Terrain.FURROWED_GRASS:
				return Messages.get(Level.class, "high_grass_desc");
			case Terrain.LOCKED_DOOR:
			case Terrain.HERO_LKD_DR:
				return Messages.get(Level.class, "locked_door_desc");
			case Terrain.CRYSTAL_DOOR:
				return Messages.get(Level.class, "crystal_door_desc");
			case Terrain.LOCKED_EXIT:
				return Messages.get(Level.class, "locked_exit_desc");
			case Terrain.BARRICADE:
				return Messages.get(Level.class, "barricade_desc");
			case Terrain.INACTIVE_TRAP:
				return Messages.get(Level.class, "inactive_trap_desc");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return Messages.get(Level.class, "statue_desc");
			case Terrain.ALCHEMY:
				return Messages.get(Level.class, "alchemy_desc");
			case Terrain.EMPTY_WELL:
				return Messages.get(Level.class, "empty_well_desc");
			default:
				return "";
		}
	}
}
