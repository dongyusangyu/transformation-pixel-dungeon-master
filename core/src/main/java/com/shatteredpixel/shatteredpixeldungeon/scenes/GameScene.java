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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.NewCycleChallenges;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.SpiderJar;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.effects.BannerSprites;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CheckedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.EmoIcon;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Ripple;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Honeypot;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.Guidebook;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.DimensionalSundial;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerConstructionController;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DiscardedItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatKingHeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonWallsTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.FogOfWar;
import com.shatteredpixel.shatteredpixeldungeon.tiles.GridTileMap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.RaisedTerrainTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TerrainFeaturesTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.WallOcclusionTilemap;
import com.shatteredpixel.shatteredpixeldungeon.tiles.WallBlockingTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionTargeting;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Banner;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.CharHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.GameLog;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.LootIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.MenuPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ResumeIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toast;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells1;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoCell;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoPlant;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTrap;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNegative;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.input.ControllerHandler;
import com.watabou.input.KeyBindings;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.Tilemap;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.tweeners.Tweener;
import com.watabou.utils.Callback;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.GameMath;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.Point;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class GameScene extends PixelScene {

	static String towerBossPrediction(int depth, String bossId) {
		String floor = Dungeon.displayDepthLabel(depth, TowerLevel.BRANCH);
		String key = "tower_boss_prediction_" + bossId;
		if (Messages.canget(GameScene.class, key)) {
			return Messages.get(GameScene.class, key, floor);
		}
		String bossName = bossId;
		for (TowerBossGenerator.Entry entry : TowerBossGenerator.entries()) {
			if (entry.id().equals(bossId)) {
				bossName = TowerBossGenerator.create(bossId).name();
				break;
			}
		}
		return Messages.get(GameScene.class, "tower_boss_prediction", floor, bossName);
	}

	static GameScene scene;
	private final AtomicInteger pendingInputDialogs = new AtomicInteger();
	private static volatile boolean checkpointRequested;
	private static volatile long checkpointRetryAfter;

	private SkinnedBlock water;
	private DungeonTerrainTilemap tiles;
	private GridTileMap visualGrid;
	private TerrainFeaturesTilemap terrainFeatures;
	private RaisedTerrainTilemap raisedTerrain;
	private WallOcclusionTilemap occlusion;
	private DungeonWallsTilemap walls;
	private WallBlockingTilemap wallBlocking;
	private FogOfWar fog;
	private HeroSprite hero;

	private MenuPane menu;
	private boolean defeatMenuReady;
	private StatusPane status;

	private BossHealthBar boss;

	private GameLog log;

	private static CellSelector cellSelector;
	private static CellSelector cellSelector2;

	private Group terrain;
	private Group customTiles;
	private ArrayList<CustomTilemap> customTilemaps = new ArrayList<>();
	private Group customTerrain;
	private Group levelVisuals;
	private Group levelWallVisuals;
	private Group customWalls;
	private Group ripples;
	private Group plants;
	private Group traps;
	private Group heaps;
	private Group mobs;
	private Group floorEmitters;
	private Group emitters;
	private Group effects;
	private Group checkedCells;
	private Group targetedCells;
	private Group gases;
	private Group spells;
	private Group statuses;
	private Group emoicons;
	private Group overFogEffects;
	private Group healthIndicators;

	private InventoryPane inventory;
	private static boolean invVisible = true;

	private Toolbar toolbar;
	private SkinnedBlock safeBottomBar;
	private PointerArea safeBottomBlocker;
	private RectF positionedSafeInsets;
	private float menuBarLayoutOffset;
	private float heroPaneCutoutExtra;
	private Toast prompt;

	private AttackIndicator attack;
	private LootIndicator loot;
	private ActionIndicator action;
	private ActionIndicator1 action1;
	private ResumeIndicator resume;


	{
		inGameScene = true;
	}



	@Override
	public void create() {

		if (Dungeon.hero == null || level == null){
			ShatteredPixelDungeon.switchNoFade(TitleScene.class);
			return;
		}

		level.playLevelMusic();

		SPDSettings.lastClass(Dungeon.hero.heroClass.ordinal());

		super.create();
		Camera.main.zoom( GameMath.gate(minZoom, defaultZoom + SPDSettings.zoom(), maxZoom));
		Camera.main.edgeScroll.set(1);

		switch (SPDSettings.cameraFollow()) {
			case 4: default:    Camera.main.setFollowDeadzone(0);      break;
			case 3:             Camera.main.setFollowDeadzone(0.2f);   break;
			case 2:             Camera.main.setFollowDeadzone(0.5f);   break;
			case 1:             Camera.main.setFollowDeadzone(0.9f);   break;
		}

		RectF insets = getCommonInsets();
		positionedSafeInsets = new RectF(insets);
		//we want to check if large is the same as blocking here
		float largeInsetTop = Game.platform.getSafeInsets(PlatformSupport.INSET_LRG).scale(1f/defaultZoom).top;

		scene = this;
		checkpointRequested = false;
		checkpointRetryAfter = 0L;

		terrain = new Group();
		add( terrain );

		water = new SkinnedBlock(
			level.width() * DungeonTilemap.SIZE,
			level.height() * DungeonTilemap.SIZE,
			level.waterTex() ){

			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}

			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		terrain.add( water );

		ripples = new Group();
		terrain.add( ripples );

		DungeonTileSheet.setupVariance(level.map.length, Dungeon.seedCurDepth());

		tiles = new DungeonTerrainTilemap();
		terrain.add( tiles );

		customTiles = new Group();
		terrain.add(customTiles);

		for( CustomTilemap visual : level.customTiles){
			addCustomTile(visual);
		}

		visualGrid = new GridTileMap();
		terrain.add( visualGrid );

		occlusion = new WallOcclusionTilemap();
		terrain.add( occlusion );

		terrainFeatures = new TerrainFeaturesTilemap(level.plants, level.traps);
		terrain.add(terrainFeatures);

		customTerrain = new Group();
		terrain.add(customTerrain);

		levelVisuals = level.addVisuals();
		add(levelVisuals);

		floorEmitters = new Group();
		add(floorEmitters);
		if (level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel) {
			com.shatteredpixel.shatteredpixeldungeon.effects.WhaleTelegraph.showArmedFoam(level);
		}

		heaps = new Group();
		add( heaps );

		for ( Heap heap : level.heaps.valueList() ) {
			addHeapSprite( heap );
		}

		emitters = new Group();
		effects = new Group();
		healthIndicators = new Group();
		emoicons = new Group();
		overFogEffects = new Group();

		mobs = new Group();
		add( mobs );

		hero = Dungeon.hero.heroClass == HeroClass.RATKING ? new RatKingHeroSprite() : new HeroSprite();

		hero.place( Dungeon.hero.pos );
		hero.updateArmor();
		mobs.add( hero );

		for (Mob mob : level.mobs) {
			addMobSprite( mob );
		}
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record : level.sweeperReboots) {
			showSweeperReboot(record);
		}

		raisedTerrain = new RaisedTerrainTilemap();
		add( raisedTerrain );

		walls = new DungeonWallsTilemap();
		add(walls);

		customWalls = new Group();
		add(customWalls);

		for( CustomTilemap visual : level.customTerrain){
			addCustomTerrain(visual);
		}

		for( CustomTilemap visual : level.customWalls){
			addCustomWall(visual);
		}

		levelWallVisuals = level.addWallVisuals();
		add( levelWallVisuals );

		wallBlocking = new WallBlockingTilemap();
		add (wallBlocking);

		add( emitters );
		add( effects );

		gases = new Group();
		add( gases );

		for (Blob blob : level.blobs.values()) {
			blob.emitter = null;
			addBlobSprite( blob );
		}


		fog = new FogOfWar( level.width(), level.height() );
		add( fog );

		spells = new Group();
		add( spells );

		add(overFogEffects);

		checkedCells = new Group();
		add(checkedCells);

		targetedCells = new Group();
		add(targetedCells);
		for (TargetedCell cell : TargetedCell.all()) {
			cell.restoreVisuals();
			targetedCells.add(cell);
		}
		TowerConstructionController construction = TowerConstructionController.active();
		if (construction != null) construction.restoreWarnings();

		statuses = new Group();
		add( statuses );

		add( healthIndicators );
		//always appears ontop of other health indicators
		add( new TargetHealthIndicator() );
		TargetHealthIndicator.instance.target(null);

		add( emoicons );

		add( cellSelector = new CellSelector( tiles ) );

		int uiSize = SPDSettings.interfaceSize();

		//display cutouts can obstruct various UI elements, so we need to adjust for that sometimes
		float heroPaneExtraWidth = insets.left;
		float menuBarMaxLeft = uiCamera.width-insets.right-MenuPane.WIDTH;
		int hpBarMaxWidth = 50; //default max width
		float[] buffBarRowLimits = new float[9];
		float[] buffBarRowAdjusts = new float[9];

		if (largeInsetTop == 0 && insets.top > 0){
				//smaller non-notch cutouts are of varying size and may obstruct various UI elements
				// some are small hole punches, some are huge dynamic islands
				RectF cutout = Game.platform.getDisplayCutout().scale(1f / defaultZoom);
				//if the cutout is positioned to obstruct the hero portrait in the status pane
				if (cutout.top < 30
						&& cutout.left < 20
						&& cutout.right > 12) {
					heroPaneExtraWidth = Math.max(heroPaneExtraWidth, cutout.right-12);
					//make sure we have space to actually move it though
					heroPaneExtraWidth = Math.min(heroPaneExtraWidth, uiCamera.width - PixelScene.MIN_WIDTH_P);
				}
				//if the cutout is positioned to obstruct the menu bar
				else if (cutout.top < 20
						&& cutout.left < menuBarMaxLeft + MenuPane.WIDTH
						&& cutout.right > menuBarMaxLeft) {
					menuBarMaxLeft = Math.min(menuBarMaxLeft, cutout.left - MenuPane.WIDTH);
					//make sure we have space to actually move it though
					menuBarMaxLeft = Math.max(menuBarMaxLeft, PixelScene.MIN_WIDTH_P-MenuPane.WIDTH);
				}
				//if the cutout is positioned to obstruct the HP bar
				else if (cutout.left < 78
						&& cutout.top < 4
						&& cutout.right > 32) {
					//subtract starting position, but add a bit back due to end of bar
					hpBarMaxWidth = Math.round(cutout.left - 32 + 4);
					hpBarMaxWidth = Math.max(hpBarMaxWidth, 21); //cannot go below 21 (30 effective)
				}
				//if the cutout is positioned to obstruct the buff bar
				if (cutout.left < 84
						&& cutout.top < 10
						&& cutout.right > 32
						&& cutout.bottom > 11) {
					int i = 1;
					int rowTop = 11;
					//in most cases this just obstructs one row, but dynamic island can block more =S
					while (cutout.bottom > rowTop){
						if (i == 1 || cutout.bottom > rowTop+2 ) { //always shorten first row
							//subtract starting position, add a bit back to allow slight overlap
							buffBarRowLimits[i] = cutout.left - 32 + 3;
						} else {
							//if row is only slightly cut off, lower it instead of limiting width
							buffBarRowAdjusts[i] = cutout.bottom - rowTop + 1;
							rowTop += buffBarRowAdjusts[i];
						}
						i++;
						rowTop += 8;
					}
				}
		}

		float screentop = largeInsetTop;
		if (screentop == 0 && uiSize == 0){
			screentop--; //on mobile UI, if we render in fullscreen, clip the top 1px;
		}

		menu = new MenuPane();
		menu.camera = uiCamera;
		menuBarLayoutOffset = menuBarMaxLeft
				- (uiCamera.width - insets.right - MenuPane.WIDTH);
		menu.setPos( menuBarMaxLeft, screentop);
		add(menu);

		float extraRight = uiCamera.width - (menuBarMaxLeft + MenuPane.WIDTH);
		if (extraRight > 0){
			SkinnedBlock bar = new SkinnedBlock(extraRight, 20, TextureCache.createSolid(0x88000000));
			bar.x = uiCamera.width - extraRight;
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(uiCamera.width - extraRight, 0, extraRight, 20);
			blocker.camera = uiCamera;
			add(blocker);
		}

		status = new StatusPane( SPDSettings.interfaceSize() > 0 );
		status.camera = uiCamera;
		heroPaneCutoutExtra = Math.max(0, heroPaneExtraWidth - insets.left);
		StatusPane.heroPaneExtraWidth = heroPaneExtraWidth;
		StatusPane.hpBarMaxWidth = hpBarMaxWidth;
		StatusPane.buffBarRowMaxWidths = buffBarRowLimits;
		StatusPane.buffBarRowAdjusts = buffBarRowAdjusts;
		status.setRect(insets.left, uiSize > 0 ? uiCamera.height-39-insets.bottom : screentop, uiCamera.width - insets.left - insets.right, 0 );
		add(status);

		if (uiSize < 2 && largeInsetTop != 0) {
			SkinnedBlock bar = new SkinnedBlock(uiCamera.width, largeInsetTop, TextureCache.createSolid(0x88000000));
			bar.camera = uiCamera;
			add(bar);

			PointerArea blocker = new PointerArea(0, 0, uiCamera.width, largeInsetTop);
			blocker.camera = uiCamera;
			add(blocker);
		}

		boss = new BossHealthBar();
		boss.camera = uiCamera;
		boss.setPos( (uiCamera.width - boss.width())/2, screentop + (landscape() ? 7 : 26));
		if (buffBarRowLimits[2] != 0){
			//if we potentially have a 3rd buff bar row, lower by 7px
			boss.setPos(boss.left(), boss.top() + 7);
		} else if (buffBarRowAdjusts[2] != 0){
			//
			boss.setPos(boss.left(), boss.top() + buffBarRowAdjusts[2]);
		}
		add(boss);

		resume = new ResumeIndicator();
		resume.camera = uiCamera;
		add( resume );

		action = new ActionIndicator();
		action.camera = uiCamera;
		add( action );
		action1 = new ActionIndicator1();
		action1.camera = uiCamera;
		add( action1 );

		loot = new LootIndicator();
		loot.camera = uiCamera;
		add( loot );

		attack = new AttackIndicator();
		attack.camera = uiCamera;
		add( attack );

		log = new GameLog();
		log.camera = uiCamera;
		log.newLine();
		add( log );

		if (uiSize > 0){
			bringToFront(status);
		}

		toolbar = new Toolbar();
		toolbar.camera = uiCamera;
		add( toolbar );

		if (uiSize == 2) {
			inventory = new InventoryPane();
			inventory.camera = uiCamera;
			inventory.setPos(uiCamera.width - inventory.width() - insets.right, uiCamera.height - inventory.height() - insets.bottom);
			add(inventory);

			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - inventory.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		} else {
			toolbar.setRect( insets.left, uiCamera.height - toolbar.height() - insets.bottom, uiCamera.width - insets.right, toolbar.height() );
		}

		safeBottomBar = new SkinnedBlock(uiCamera.width, insets.bottom,
				TextureCache.createSolid(0x88000000));
		safeBottomBar.camera = uiCamera;
		safeBottomBar.y = uiCamera.height - insets.bottom;
		safeBottomBar.visible = insets.bottom > 0;
		add(safeBottomBar);

		safeBottomBlocker = new PointerArea(0, uiCamera.height - insets.bottom,
				uiCamera.width, insets.bottom);
		safeBottomBlocker.camera = uiCamera;
		safeBottomBlocker.active = insets.bottom > 0;
		add(safeBottomBlocker);

		layoutTags();

		switch (InterlevelScene.mode) {
			case RESURRECT:
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				ScrollOfTeleportation.appearVFX( Dungeon.hero );
				SpellSprite.show(Dungeon.hero, SpellSprite.ANKH);
				new Flare( 5, 16 ).color( 0xFFFF00, true ).show( hero, 4f ) ;
				break;
			case RETURN:
				if (level.pit[Dungeon.hero.pos] && !Dungeon.hero.flying){
					//delay this so falling into the chasm processes properly
					ShatteredPixelDungeon.runOnRenderThread(new Callback() {
						@Override
						public void call() {
							ScrollOfTeleportation.appearVFX(Dungeon.hero);
						}
					});
				} else {
					ScrollOfTeleportation.appearVFX(Dungeon.hero);
				}
				break;
			case DESCEND:
			case FALL:
				if (Dungeon.hero.isAlive()) {
					Badges.validateNoKilling(Dungeon.branch);
				}
				break;
		}

		int droppedItemsKey = Dungeon.droppedItemsKeyForLocation(Dungeon.depth, Dungeon.branch);
		ArrayList<Item> dropped = Dungeon.droppedItems.get(droppedItemsKey);
		if (dropped != null) {
			for (Item item : dropped) {
				int pos = level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.HuntressBossLevel
						? level.safeArrivalCell(null) : level.randomRespawnCell(null);
				if (pos == -1) pos = level.entrance();
				if (item instanceof Potion) {
					if(item instanceof PotionOfStrength){
						level.drop(item, pos);
					}else{
						((Potion) item).shatter(pos);
					}

				} else if (item instanceof Plant.Seed && !Dungeon.isChallenged(Challenges.NO_HERBALISM)
						&& !Dungeon.isTowerChallenged(NewCycleChallenges.Option.NO_HERBALISM)) {
					level.plant((Plant.Seed) item, pos);
				} else if (item instanceof Honeypot) {
					level.drop(((Honeypot) item).shatter(null, pos), pos);
				}else if(item instanceof SpiderJar.Spider){
					level.drop(item, pos);
					SpiderJar.Spider spider = (SpiderJar.Spider) item;
					if (spider.fuse == null || !Actor.all().contains(spider.fuse)) {
						spider.armAt(pos);
					}
				} else {
					level.drop(item, pos);
				}
			}
			Dungeon.droppedItems.remove(droppedItemsKey);
		}

		ArrayList<Item> ported = Dungeon.takePortedItems(Dungeon.depth, Dungeon.branch);
		if (ported != null) {
			for (Item item : ported) {
				if (item == null) continue;
				int pos = level.randomRespawnCell(null);
				if (pos == -1) pos = level.entrance();
				level.drop(item, pos);
			}
		}
        if(Dungeon.hero!=null && Dungeon.hero.heroClass==HeroClass.ROGUE && !level.mapped[level.exit()] && level instanceof RegularLevel){
            level.mapped[level.exit()]=true;
        }

		Dungeon.hero.next();

		switch (InterlevelScene.mode){
			case FALL: case DESCEND: case CONTINUE:
				Camera.main.snapTo(hero.center().x, hero.center().y - DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			case ASCEND:
				Camera.main.snapTo(hero.center().x, hero.center().y + DungeonTilemap.SIZE * (defaultZoom/Camera.main.zoom));
				break;
			default:
				Camera.main.snapTo(hero.center().x, hero.center().y);
		}
		Camera.main.panTo(hero.center(), 2.5f);

		if (InterlevelScene.mode != InterlevelScene.Mode.NONE) {
			if (Dungeon.branch == TowerLevel.BRANCH) {
				GLog.h(Messages.get(this, "tower_arrive"),
						Dungeon.displayDepthLabel(Dungeon.depth, Dungeon.branch));
				if (InterlevelScene.mode == InterlevelScene.Mode.DESCEND
						|| InterlevelScene.mode == InterlevelScene.Mode.ASCEND) {
					boolean currentBossPending = level instanceof TowerBossLevel
							&& !((TowerBossLevel) level).bossEncounterDefeated();
					int bossDepth = TowerBossGenerator.predictionDepth(
							Dungeon.depth, currentBossPending, Statistics.highestTowerBossDefeated);
				String bossId = currentBossPending && bossDepth == Dungeon.depth
						? ((TowerBossLevel) level).selectedBossId() : null;
				if (bossId == null || bossId.isEmpty()) {
					bossId = TowerBossGenerator.selectEncounterId(Dungeon.seed, bossDepth, TowerLevel.BRANCH);
				}
					GLog.w(towerBossPrediction(bossDepth, bossId));
				}
				if (InterlevelScene.mode == InterlevelScene.Mode.DESCEND
						|| InterlevelScene.mode == InterlevelScene.Mode.FALL) {
					Sample.INSTANCE.play(Assets.Sounds.DESCEND);
				}
			} else if (Dungeon.depth == Statistics.deepestFloor
					&& (InterlevelScene.mode == InterlevelScene.Mode.DESCEND || InterlevelScene.mode == InterlevelScene.Mode.FALL)) {
				GLog.h(Messages.get(this, "descend"), Dungeon.depth);
				Sample.INSTANCE.play(Assets.Sounds.DESCEND);

				if (InterlevelScene.mode == InterlevelScene.Mode.DESCEND && Dungeon.branch == 0
						&& Dungeon.depth == 1 && Dungeon.hero.heroClass == HeroClass.WARRIOR
						&& !Badges.isUnlocked(Badges.Badge.UNLOCK_WARRIOR)) {
					Badges.Badge badge = Badges.Badge.UNLOCK_WARRIOR;
					Badges.unlock(badge);
					if (Badges.isUnlocked(badge)) {
						GLog.h(Messages.get(Badges.class, "new", badge.title() + " (" + badge.desc() + ")"));
						GLog.newLine();
						showBadge(badge);
					}
				}

				int spawnersAbove = Statistics.spawnersAlive;
				if (spawnersAbove > 0 && Dungeon.depth <= 25) {
					for (Mob m : level.mobs) {
						if (m instanceof DemonSpawner && ((DemonSpawner) m).spawnRecorded) {
							spawnersAbove--;
						}
					}

					if (spawnersAbove > 0) {
						if (Dungeon.bossLevel()) {
							GLog.n(Messages.get(this, "spawner_warn_final"));
						} else {
							GLog.n(Messages.get(this, "spawner_warn"));
						}
					}
				}

			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESET) {
				GLog.h(Messages.get(this, "warp"));
			} else if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) {
				GLog.h(Messages.get(this, "resurrect"), Dungeon.depth);
			} else {
				GLog.h(Messages.get(this, "return"), Dungeon.depth);
			}

			sayGhostOnArrival();

			if (Dungeon.hero.hasTalent(Talent.ROGUES_FORESIGHT)
					&& level instanceof RegularLevel && Dungeon.branch == 0){
				int reqSecrets = level.feeling == Level.Feeling.SECRETS ? 2 : 1;
				for (Room r : ((RegularLevel) level).rooms()){
					if (r instanceof SecretRoom) reqSecrets--;
				}

				//75%/100% chance, use level's seed so that we get the same result for the same level
				//offset seed slightly to avoid output patterns
				Random.pushGenerator(Dungeon.seedCurDepth()+1);
					if (reqSecrets <= 0 && Random.Int(4) < 2+Dungeon.hero.pointsInTalent(Talent.ROGUES_FORESIGHT)){
						GLog.p(Messages.get(this, "secret_hint"));
					}
				Random.popGenerator();
			}

			boolean unspentTalents = false;
			for (int i = 1; i <= Dungeon.hero.talents.size(); i++){
				if (Dungeon.hero.talentPointsAvailable(i) > 0){
					unspentTalents = true;
					break;
				}
			}
			if (unspentTalents){
				GLog.newLine();
				GLog.w( Messages.get(Dungeon.hero, "unspent") );
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
			}

			if (level.feeling != Level.Feeling.NONE) {
				GLog.w(level.feeling.desc());
				Notes.Landmark feelingRecord = Notes.landmarkForFeeling(level.feeling);
				if (feelingRecord != null) {
					Notes.add(feelingRecord, Dungeon.depth, Dungeon.branch);
				}
			}
            int cnt = 0;
			for (Mob mob : level.mobs) {
				if (!mob.buffs(ChampionEnemy.class).isEmpty()) cnt++;
			}
            if(Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT) && Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
            }else if(cnt>0){
                GLog.w(Messages.get(ChampionEnemy.class, "warn", cnt));
            }

			if (Dungeon.hero.buff(AscensionChallenge.class) != null){
				Dungeon.hero.buff(AscensionChallenge.class).saySwitch();
			}

			DimensionalSundial.sundialWarned = true;
			if (DimensionalSundial.spawnMultiplierAtCurrentTime() > 1){
				GLog.w(Messages.get(DimensionalSundial.class, "warning"));
			} else {
				DimensionalSundial.sundialWarned = false;
			}

			InterlevelScene.mode = InterlevelScene.Mode.NONE;


		}

		//Tutorial
		if (SPDSettings.intro()){

			if (Document.ADVENTURERS_GUIDE.isPageFound(Document.GUIDE_INTRO)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_INTRO);
			} else if (ControllerHandler.isControllerConnected()) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_controller"));
			} else if (SPDSettings.interfaceSize() == 0) {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_mobile"));
			} else {
				GameLog.wipe();
				GLog.p(Messages.get(GameScene.class, "tutorial_move_desktop"));
			}
			toolbar.visible = toolbar.active = false;
			status.visible = status.active = false;
			if (inventory != null) inventory.visible = inventory.active = false;
		}

		if (!SPDSettings.intro() &&
				Rankings.INSTANCE.totalNumber > 0 &&
				!Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_DIEING)){
			GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_DIEING);
		}

		TrinketCatalyst cata = TrinketCatalyst.pendingChoice(Dungeon.hero);
		if (cata != null){
			addToFront(new TrinketCatalyst.WndTrinket(cata));
		}

		if (!invVisible) toggleInvPane();
		fadeIn();
		com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleLiveEncounter.sceneAttached();
		com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.onGameSceneReady();
		WndNegative.showIfNeeded();
		/*
		if(Game.instance.bombExplodePos!=-1){
			new Bomb.ConjuredBomb().explode(Game.instance.bombExplodePos);
			Game.instance.bombExplodePos=-1;
		}*/



		//re-show WndResurrect if needed
		if (!Dungeon.hero.isAlive()){
			//check if hero has an unblessed ankh
			Ankh ankh = null;
			for (Ankh i : Dungeon.hero.belongings.getAllItems(Ankh.class)){
				if (!i.isBlessed()){
					ankh = i;
				}
			}
			if (ankh != null && GamesInProgress.gameExists(GamesInProgress.curSlot)) {
				add(new WndResurrect(ankh));
			} else {
				gameOver();
			}
		}

	}

	public void destroy() {
		com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime.detachScene();

		//tell the actor thread to finish, then wait for it to complete any actions it may be doing.
		if (!waitForActorThread( 4500, true )){
			Throwable t = new Throwable();
			t.setStackTrace(actorThread.getStackTrace());
			throw new RuntimeException("timeout waiting for actor thread! ", t);
		}

		Emitter.freezeEmitters = false;

		scene = null;
		Badges.saveGlobal();
		Journal.saveGlobal();

		super.destroy();
	}

	private static void sayGhostOnArrival() {
		boolean regionalFloor = Dungeon.branch == TowerLevel.BRANCH
				|| ExtractionRaidLevel.isRaidLocation(Dungeon.depth, Dungeon.branch);
		boolean descending = InterlevelScene.mode == InterlevelScene.Mode.DESCEND
				|| InterlevelScene.mode == InterlevelScene.Mode.FALL;
		if (!descending && !(regionalFloor && InterlevelScene.mode == InterlevelScene.Mode.ASCEND)) return;
		if (!regionalFloor && (Dungeon.branch != 0 || Dungeon.depth < 1
				|| Dungeon.depth != Statistics.deepestFloor)) return;

		for (Char ch : Actor.chars()) {
			if (ch instanceof DriedRose.GhostHero) {
				((DriedRose.GhostHero) ch).sayAppeared();
			}
		}
	}

	public static void endActorThread(){
		if (actorThread != null && actorThread.isAlive()){
			Actor.keepActorThreadAlive = false;
			actorThread.interrupt();
		}
	}

	public boolean waitForActorThread(int msToWait, boolean interrupt){
		if (actorThread == null || !actorThread.isAlive()) {
			return true;
		}
		synchronized (actorThread) {
			if (Actor.threadIdle()) return true;
			if (interrupt) actorThread.interrupt();
			try {
				actorThread.wait(msToWait);
			} catch (InterruptedException e) {
				ShatteredPixelDungeon.reportException(e);
			}
			return Actor.threadIdle();
		}
	}

	private static boolean actorSchedulerIdle() {
		return actorThread == null || !actorThread.isAlive() || Actor.threadIdle();
	}

	private static boolean actorThreadIdle() {
		return actorSchedulerIdle() && !Pushing.hasPendingPushes();
	}

	/** Also usable by native sub-scenes after GameScene has been destroyed. */
	public static boolean agentMinActorIdle() {
		return actorThreadIdle();
	}

	/** Render-thread observation boundary; does not wake or advance the Actor scheduler. */
	public static boolean agentMinPlayerReady() {
		return scene != null && Game.scene() == scene && !Game.switchingScene()
				&& !com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime.worldInputBlocked()
				&& actorThreadIdle() && Dungeon.hero != null && Dungeon.hero.ready
				&& Dungeon.hero.isAlive() && Dungeon.hero.curAction == null
				&& scene.pendingInputDialogs.get() == 0
				&& !ExtractionRaidRun.isExtractionPromptPending(Dungeon.level);
	}

	public static boolean agentMinDefeatedAtBoundary() {
		// The scheduler parks after death; queued but unstarted pushes cannot run until a scene change.
		return scene != null && Game.scene() == scene && !Game.switchingScene()
				&& actorSchedulerIdle() && !Pushing.hasStartedPushes()
				&& Dungeon.hero != null && !Dungeon.hero.isAlive();
	}

	public static boolean agentMinFinalDefeatReady() {
		return agentMinDefeatedAtBoundary() && WndResurrect.instance == null && scene.defeatMenuReady;
	}

	@Override
	public synchronized void onPause() {
		com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime.detachScene();
		try {
			if (!actorThreadIdle()) waitForActorThread(2000, false);
			if (actorThreadIdle() && Dungeon.hero != null && Dungeon.hero.ready) {
				checkpointRequested = false;
				Dungeon.queueCheckpoint();
				try {
					if (!SaveManager.flushCheckpointSaves(2000)) {
						Dungeon.saveAll();
					}
				} catch (IOException checkpointFailure) {
					ShatteredPixelDungeon.reportException(checkpointFailure);
					Dungeon.saveAll();
				}
			} else {
				checkpointRequested = true;
			}
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}

	private static volatile Thread actorThread;

	public static Thread agentMinActorThread() {
		return actorThread;
	}
	public enum PlayerSaveState { IDLE, PENDING, SAVED, FAILED }
	private PlayerSaveState playerSaveState = PlayerSaveState.IDLE;
	private SaveManager.SaveCommit playerSaveCommit;
	private boolean leaveAfterSave;

	public PlayerSaveState playerSaveState() { return playerSaveState; }
	public SaveManager.SaveCommit playerSaveCommit() { return playerSaveCommit; }

	public void requestPlayerSave(boolean returnToTitle) {
		playerSaveCommit = null;
		if (playerSaveState != PlayerSaveState.PENDING) leaveAfterSave = false;
		leaveAfterSave |= returnToTitle;
		playerSaveState = PlayerSaveState.PENDING;
	}

	//sometimes UI changes can be prompted by the actor thread.
	// We queue any removed element destruction, rather than destroying them in the actor thread.
	private ArrayList<Gizmo> toDestroy = new ArrayList<>();

	//the actor thread processes at a maximum of 60 times a second
	//this caps the speed of resting for higher refresh rate displays
	private float notifyDelay = 1/60f;

	public static boolean updateItemDisplays = false;

	public static boolean tagDisappeared = false;
	public static boolean updateTags = false;

	private static float waterOfs = 0;

	@Override
	public synchronized void update() {
		Hero hero = Dungeon.hero;
		if (members == null || scene != this || hero == null) return;
		if (actorThreadIdle()) {
			com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.resolveActorBoundary();
		}

		for (Gizmo member : members) {
			if (!(member instanceof Window)) continue;
			Window window = (Window) member;
			ArrayList<Gizmo> children = window.members;
			if (children != null && agentMinCliOwnsExamineWindow(window)
					&& !agentMinCliExamineWindowCurrent(window) && agentMinExamineSuppressed.add(window)) {
				for (Gizmo child : children) if (child != null) child.visible = false;
			}
		}
		lastOffset = null;

		if (updateItemDisplays){
			updateItemDisplays = false;
			QuickSlotButton.refresh();
			InventoryPane.refresh();
			if (ActionIndicator.action instanceof MeleeWeapon.Charger) {
				//Champion weapon swap uses items, needs refreshing whenever item displays are updated
				ActionIndicator.refresh();
			}
		}

		if (commitPlayerSaveIfSafe(hero)) {
			return;
		}

		commitCheckpointIfSafe(hero);

		super.update();
		level.updateLevelMusic(Game.elapsed);

		if (notifyDelay > 0) notifyDelay -= Game.elapsed;

		if (!Emitter.freezeEmitters) {
			waterOfs -= 5 * Game.elapsed;
			water.offsetTo( 0, waterOfs );
			waterOfs = water.offsetY(); //re-assign to account for auto adjust
		}

		if (!Actor.processing() && hero.isAlive()
				&& !com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.holdsArena()) {
			if (actorThread == null || !actorThread.isAlive()) {

				actorThread = new Thread() {
					@Override
					public void run() {
						Actor.process();
					}
				};

				//if cpu cores are limited, game should prefer drawing the current frame
				if (Runtime.getRuntime().availableProcessors() == 1) {
					actorThread.setPriority(Thread.NORM_PRIORITY - 1);
				}
				actorThread.setName("SHPD Actor Thread");
				Thread.currentThread().setName("SHPD Render Thread");
				Actor.keepActorThreadAlive = true;
				actorThread.start();
			} else if (notifyDelay <= 0f && !com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime
					.keepActorParked()) {
				notifyDelay += 1/60f;
				synchronized (actorThread) {
					actorThread.notify();
				}
			}
		}

		if (hero.ready && hero.paralysed == 0) {
			log.newLine();
		}

		if (updateTags){
			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;
			tagAction1 = action1.visible;

			layoutTags();

		} else if (tagAttack != attack.active ||
				tagLoot != loot.visible ||
				tagAction != action.visible ||
				tagAction1 != action1.visible ||
				tagResume != resume.visible) {

			boolean tagAppearing = (attack.active && !tagAttack) ||
									(loot.visible && !tagLoot) ||
									(action.visible && !tagAction) ||
									(action1.visible && !tagAction1) ||
									(resume.visible && !tagResume);

			tagAttack = attack.active;
			tagLoot = loot.visible;
			tagAction = action.visible;
			tagResume = resume.visible;
			tagAction1 = action1.visible;

			//if a new tag appears, re-layout tags immediately
			//otherwise, wait until the hero acts, so as to not suddenly change their position
			if (tagAppearing)   layoutTags();
			else                tagDisappeared = true;

		}

		cellSelector.enable(Dungeon.hero != null && Dungeon.hero.ready);

		if (!toDestroy.isEmpty()) {
			for (Gizmo g : toDestroy) {
				g.destroy();
			}
			toDestroy.clear();
		}
	}

	private static Point lastOffset = null;

	@Override
	public synchronized Gizmo erase (Gizmo g) {
		Gizmo result = super.erase(g);
		if (result instanceof Window && ((Window) result).inheritsPreviousOffset()){
			lastOffset = ((Window) result).getOffset();
		} else if (result instanceof Window) {
			lastOffset = null;
		}
		return result;
	}

	private boolean tagAttack    = false;
	private boolean tagLoot      = false;
	private boolean tagAction    = false;
	private boolean tagAction1    = false;
	private boolean tagResume    = false;

	public static void layoutTags() {
		RectF insets = Game.platform.getSafeInsets( PlatformSupport.INSET_ALL );
		layoutTags(insets.scale(1f / uiCamera.zoom));
	}

	private static void layoutTags(RectF insets) {

		updateTags = false;

		if (scene == null) return;

		//move the camera center up a bit if we're on full UI and it is taking up lots of space
		if (scene.inventory != null && scene.inventory.visible
				&& (uiCamera.width < 460 && uiCamera.height < 300)){
			Camera.main.setCenterOffset(0, Math.min(300-uiCamera.height, 460-uiCamera.width) / Camera.main.zoom);
		} else {
			Camera.main.setCenterOffset(0, 0);
		}
		//Camera.main.panTo(Dungeon.hero.sprite.center(), 5f);

		//adjust spacing for elements based on display cutouts
		// We use ALL here as some elements can be a fair but up the side of the screen
		boolean tagsOnLeft = SPDSettings.flipTags();
		float tagWidth = Tag.SIZE + (tagsOnLeft ? insets.left : insets.right);
		float tagLeft = tagsOnLeft ? 0 : uiCamera.width - tagWidth;

		float y = SPDSettings.interfaceSize() == 0 ? scene.toolbar.top()-2 : scene.status.top()-2;
		if (SPDSettings.interfaceSize() == 0){
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, uiCamera.width - tagWidth - insets.right, 0);
			} else {
				scene.log.setRect(insets.left, y, uiCamera.width - tagWidth - insets.left, 0);
			}
		} else {
			if (tagsOnLeft) {
				scene.log.setRect(tagWidth, y, 160 - tagWidth, 0);
			} else {
				scene.log.setRect(insets.left, y, 160 - insets.left, 0);
			}
		}

		float pos = scene.toolbar.top();
		if (tagsOnLeft && SPDSettings.interfaceSize() > 0){
			pos = scene.status.top();
		}

		if (scene.tagAttack){
			scene.attack.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.attack.flip(tagsOnLeft);
			pos = scene.attack.top();
		}

		if (scene.tagLoot) {
			scene.loot.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.loot.flip(tagsOnLeft);
			pos = scene.loot.top();
		}

		if (scene.tagAction) {
			scene.action.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.action.flip(tagsOnLeft);
			pos = scene.action.top();
		}
		if (scene.tagAction1) {
			scene.action1.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.action1.flip(tagsOnLeft);
			pos = scene.action1.top();
		}

		if (scene.tagResume) {
			scene.resume.setRect( tagLeft, pos - Tag.SIZE, tagWidth, Tag.SIZE );
			scene.resume.flip(tagsOnLeft);
		}
	}

	@Override
	protected void onBackPressed() {
		if (!cancel()) {
			add( new WndGame() );
		}
	}

	public void addCustomTile( CustomTilemap visual){
		Tilemap tilemap = visual.create();
		customTiles.add( tilemap );
		customTilemaps.add( visual );
	}

	public void addCustomTerrain( CustomTilemap visual){
		Tilemap tilemap = visual.create();
		customTerrain.add( tilemap );
		customTilemaps.add( visual );
	}

	public void addCustomWall( CustomTilemap visual){
		Tilemap tilemap = visual.create();
		customWalls.add( tilemap );
		customTilemaps.add( visual );
	}

	private void addHeapSprite( Heap heap ) {
		ItemSprite sprite = heap.sprite = (ItemSprite)heaps.recycle( ItemSprite.class );
		sprite.revive();
		sprite.link( heap );
		heaps.add( sprite );
	}

	private void addDiscardedSprite( Heap heap ) {
		heap.sprite = (DiscardedItemSprite)heaps.recycle( DiscardedItemSprite.class );
		heap.sprite.revive();
		heap.sprite.link( heap );
		heaps.add( heap.sprite );
	}

	private void addPlantSprite( Plant plant ) {

	}

	private void addTrapSprite( Trap trap ) {

	}

	private void addBlobSprite( final Blob gas ) {
		if (gas.emitter == null) {
			gases.add( new BlobEmitter( gas ) );
		}
	}

	private synchronized void addMobSprite( Mob mob ) {
		CharSprite sprite = mob.sprite();
		sprite.visible = level.heroFOV[mob.pos] || (sprite.visibleOutOfFFOV && level.visited[mob.pos]);
		mobs.add( sprite );
		sprite.link( mob );
		sortMobSprites();
	}

	//ensures that mob sprites are drawn from top to bottom, in case of overlap
	public static void sortMobSprites(){
		if (scene != null){
			synchronized (scene) {
				scene.mobs.sort(new Comparator() {
					@Override
					public int compare(Object a, Object b) {
						//elements that aren't visual go to the end of the list
						if (a instanceof Visual && b instanceof Visual) {
							return (int) Math.signum((((Visual) a).y + ((Visual) a).height())
									- (((Visual) b).y + ((Visual) b).height()));
						} else if (a instanceof Visual){
							return -1;
						} else if (b instanceof Visual){
							return 1;
						} else {
							return 0;
						}
					}
				});
			}
		}
	}

	private synchronized void prompt( String text ) {

		if (prompt != null) {
			prompt.killAndErase();
			toDestroy.add(prompt);
			prompt = null;
		}

		if (text != null) {
			prompt = new Toast( text ) {
				@Override
				protected void onClose() {
					cancel();
				}
			};
			prompt.camera = uiCamera;
			prompt.setPos( (uiCamera.width - prompt.width()) / 2, uiCamera.height - 60 );

			if (inventory != null && inventory.visible && prompt.right() > inventory.left() - 10){
				prompt.setPos(inventory.left() - prompt.width() - 10, prompt.top());
			}

			add( prompt );
		}
	}

	private void showBanner( Banner banner ) {
		banner.camera = uiCamera;

		float offset = Camera.main.centerOffset.y;
		banner.x = align( uiCamera, (uiCamera.width - banner.width) / 2 );
		banner.y = align( uiCamera, (uiCamera.height - banner.height) / 2 - 32 - offset );

		addToFront( banner );
	}

	// -------------------------------------------------------

	public static void add( Plant plant ) {
		if (scene != null) {
			scene.addPlantSprite( plant );
		}
	}

	public static void add( Trap trap ) {
		if (scene != null) {
			scene.addTrapSprite( trap );
		}
	}

	public static void add( Blob gas ) {
		Actor.add( gas );
		if (scene != null) {
			scene.addBlobSprite( gas );
		}
	}

	public static void add( Heap heap ) {
		if (scene != null) {
			//heaps that aren't added as part of levelgen don't count for exploration bonus
			heap.autoExplored = true;
			scene.addHeapSprite( heap );
		}
	}

	public static void discard( Heap heap ) {
		if (scene != null) {
			scene.addDiscardedSprite( heap );
		}
	}

	public static void add( Mob mob ) {
		if (level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel
				&& !((com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel) level).acceptRuntimeMob(mob)) return;
		level.mobs.add( mob );
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.add(mob);
		}
	}

	public static void addSprite( Mob mob ) {
		scene.addMobSprite( mob );
	}

	/** A reboot visual is not added to the level's combat mob collection. */
	public static void showSweeperReboot(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record) {
		if (scene == null || !record.isPending()) return;
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.Sweeper sweeper = record.sweeper();
		if (sweeper.sprite == null || sweeper.sprite.parent != scene.mobs) scene.addMobSprite(sweeper);
		if (sweeper.sprite instanceof com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.SweeperSprite) {
			((com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.SweeperSprite)sweeper.sprite).showRebootProgress(record.remainingTurns());
		}
	}

	public static void restoreSweeperSprite(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.Sweeper sweeper) {
		if (sweeper.sprite != null) sweeper.sprite.killAndErase();
		sweeper.sprite = null;
		if (scene != null) scene.addMobSprite(sweeper);
	}

	public static void add( Mob mob, float delay ) {
		if (level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel
				&& !((com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel) level).acceptRuntimeMob(mob)) return;
		level.mobs.add( mob );
		//mobs added on partial turns wait until next full turn to act
		delay = (float)Math.ceil(Actor.now() + delay) - Actor.now();
		if (scene != null) {
			scene.addMobSprite(mob);
			Actor.addDelayed(mob, delay);
			mob.spendToWhole();
		}
	}

	public static void add( EmoIcon icon ) {
		scene.emoicons.add( icon );
	}

	public static void add( CharHealthIndicator indicator ){
		if (scene != null) scene.healthIndicators.add(indicator);
	}

	public static void add( CustomTilemap t, boolean wall ){
		if (scene == null) return;
		if (wall){
			scene.addCustomWall(t);
		} else {
			scene.addCustomTile(t);
		}
	}

	public static void effect( Gizmo effect ) {
		if (scene != null) scene.effects.add( effect );
	}

	/** Tile cues below actors and world fog; unlike emitters these can also hold a static image. */
	public static void effectOnFloor( Visual effect ) {
		if (scene != null && scene.floorEmitters != null) scene.floorEmitters.add(effect);
	}

	public static void effectOverFog( Visual effect ) {
		if (scene != null) scene.overFogEffects.add( effect );
	}

	public static CheckedCell checkedCell( int pos, int source ) {
		if (scene != null) {
			CheckedCell check = (CheckedCell) scene.checkedCells.recycle(CheckedCell.class);
			check.reset(pos, source);
			return check;
		}
		return null;
	}

	public static TargetedCell targetedCell( int pos, int color, float delay ) {
		GameScene current = scene;
		if (current == null || current.targetedCells == null) return null;
		Group warnings = current.targetedCells;
		// Group.update holds the group lock when expiring a cell. Use the same order here.
		synchronized (warnings) {
			if (current != scene) return null;
			TargetedCell cell;
			synchronized (TargetedCell.cells) {
				cell = TargetedCell.cells.get(pos);
			}
			if (cell == null) cell = (TargetedCell) warnings.recycle(TargetedCell.class);
			cell.reset(pos, Actor.now() + delay);
			return cell.warningColor(color);
		}
	}

	public static TargetedCell targetedCell(Actor owner, int pos, int color, float delay) {
		return targetedCell(owner, "", pos, color, delay);
	}

	public static TargetedCell targetedCell(Actor owner, String group, int pos, int color, float delay) {
		GameScene current = scene;
		if (current == null || current.targetedCells == null) return null;
		synchronized (current.targetedCells) {
			if (current != scene) return null;
			TargetedCell cell = new TargetedCell(pos, color, delay).ownedBy(owner, group);
			current.targetedCells.add(cell);
			return cell;
		}
	}

	public static TargetedCell targetedCell( int pos, float delay ) {
		return targetedCell(pos, TargetedCell.DEFAULT_COLOR, delay);
	}

	public static Ripple ripple( int pos ) {
		if (scene != null) {
			Ripple ripple = (Ripple) scene.ripples.recycle(Ripple.class);
			ripple.reset(pos);
			return ripple;
		} else {
			return null;
		}
	}

	public static synchronized SpellSprite spellSprite() {
		return (SpellSprite)scene.spells.recycle( SpellSprite.class );
	}

	public static synchronized Emitter emitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.emitters.recycle( Emitter.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}

	public static synchronized Emitter floorEmitter() {
		if (scene != null) {
			Emitter emitter = (Emitter)scene.floorEmitters.recycle( Emitter.class );
			emitter.revive();
			return emitter;
		} else {
			return null;
		}
	}

	public static FloatingText status() {
		return scene != null ? (FloatingText)scene.statuses.recycle( FloatingText.class ) : null;
	}

	public static void pickUp( Item item, int pos ) {
		if (scene != null) scene.toolbar.pickup( item, pos );
	}

	public static void pickUpJournal( Item item, int pos ) {
		if (scene != null) scene.menu.pickup( item, pos );
	}

	public static void flashForDocument( Document doc, String page ){
		if (scene != null) {
			if (doc == Document.ADVENTURERS_GUIDE){
				if (!page.equals(Document.GUIDE_INTRO)) {
					if (SPDSettings.interfaceSize() == 0) {
						GLog.p(Messages.get(Guidebook.class, "hint_mobile"));
					} else {
						GLog.p(Messages.get(Guidebook.class, "hint_desktop", KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.JOURNAL, ControllerHandler.isControllerConnected()))));
					}
				}
				Dungeon.hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Guidebook.class, "hint_status"));
			}
			scene.menu.flashForPage( doc, page );
		}
	}

	public static void endIntro(){
		if (scene != null){
			SPDSettings.intro(false);
			scene.add(new Tweener(scene, 2f){
				@Override
				protected void updateValues(float progress) {
					if (progress <= 0.5f) {
						scene.status.alpha(2*progress);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.visible = scene.toolbar.active = false;
						if (scene.inventory != null) scene.inventory.visible = scene.inventory.active = false;
					} else {
						scene.status.alpha(1f);
						scene.status.visible = scene.status.active = true;
						scene.toolbar.alpha((progress - 0.5f)*2);
						scene.toolbar.visible = scene.toolbar.active = true;
						if (scene.inventory != null){
							scene.inventory.visible = scene.inventory.active = true;
							scene.inventory.alpha((progress - 0.5f)*2);
						}
					}
				}
			});
			GameLog.wipe();
			if (SPDSettings.interfaceSize() == 0){
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_mobile"));
			} else {
				GLog.p(Messages.get(GameScene.class, "tutorial_ui_desktop",
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.HERO_INFO, ControllerHandler.isControllerConnected())),
						KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(SPDAction.INVENTORY, ControllerHandler.isControllerConnected()))));
			}

			//clear hidden doors, it's floor 1 so there are only the entrance ones
			for (int i = 0; i < level.length(); i++){
				if (level.map[i] == Terrain.SECRET_DOOR){
					level.discover(i);
					discoverTile(i, Terrain.SECRET_DOOR);
				}
			}
		}
	}

	public static void updateKeyDisplay(){
		if (scene != null && scene.menu != null) scene.menu.updateKeys();
	}

	public static void updateChallengeDisplay() {
		if (scene != null && scene.menu != null) scene.menu.refreshChallengeDisplay();
	}

	public static void showlevelUpStars(){
		if (scene != null && scene.status != null) scene.status.showStarParticles();
	}

	public static void updateAvatar(){
		if (scene != null && scene.status != null) scene.status.updateAvatar();
	}

	public static void resetMap() {
		if (scene != null) {
			scene.tiles.map(level.map, level.width() );
			scene.visualGrid.map(level.map, level.width() );
			scene.occlusion.map(level.map, level.width() );
			scene.terrainFeatures.map(level.map, level.width() );
			scene.raisedTerrain.map(level.map, level.width() );
			scene.walls.map(level.map, level.width() );
		}
		updateFog();
	}

	//updates the whole map
	public static void updateMap() {
		if (scene != null) {
			scene.tiles.updateMap();
			scene.visualGrid.updateMap();
			scene.occlusion.updateMap();
			scene.terrainFeatures.updateMap();
			scene.raisedTerrain.updateMap();
			scene.walls.updateMap();
			for (CustomTilemap visual : scene.customTilemaps){
				visual.updateMap();
			}
			updateFog();
		}
	}

	public static void updateMap( int cell ) {
		if (scene != null) {
			scene.tiles.updateMapCell( cell );
			scene.visualGrid.updateMapCell( cell );
			scene.occlusion.updateMapCell( cell );
			scene.terrainFeatures.updateMapCell( cell );
			scene.raisedTerrain.updateMapCell( cell );
			scene.walls.updateMapCell( cell );
			for (CustomTilemap visual : scene.customTilemaps){
				visual.updateMapCell( cell );
			}
			//update adjacent cells too
			updateFog( cell, 1 );
		}
	}

	public static void plantSeed( int cell ) {
		if (scene != null) {
			scene.terrainFeatures.growPlant( cell );
		}
	}

	public static void discoverTile( int pos, int oldValue ) {
		if (scene != null) {
			scene.tiles.discover( pos, oldValue );
		}
	}

	/** Queue a window from the Actor thread without publishing a premature input boundary. */
	public static void showOnRenderThread(Supplier<? extends Window> window) {
		runInputOnRenderThread(() -> {
			Window dialog = window.get();
			if (dialog != null) show(dialog);
		});
	}

	/** Queue native targeting under the same input boundary as a render-delayed window. */
	public static void selectCellOnRenderThread(Supplier<? extends CellSelector.Listener> selector) {
		runInputOnRenderThread(() -> {
			CellSelector.Listener listener = selector.get();
			if (listener != null) selectCell(listener);
		});
	}

	/** Queue native work that may open a player selection, scoped to the current scene. */
	public static void runInputOnRenderThread(Runnable open) {
		GameScene owner = scene;
		if (owner == null) return;
		owner.pendingInputDialogs.incrementAndGet();
		try {
			Game.runOnRenderThread(() -> {
				try {
					if (scene == owner && Game.scene() == owner && !Game.switchingScene()) {
						open.run();
					}
				} finally {
					owner.pendingInputDialogs.decrementAndGet();
				}
			});
		} catch (RuntimeException | Error failure) {
			owner.pendingInputDialogs.decrementAndGet();
			throw failure;
		}
	}

	public static void show( Window wnd ) {
		if (scene != null) {
			cancel();

			//If a window is already present (or was just present)
			// then inherit the offset it had
			if (wnd.inheritsPreviousOffset() && scene.inventory != null && scene.inventory.visible){
				Point offsetToInherit = null;
				for (Gizmo g : scene.members){
					if (g instanceof Window) offsetToInherit = ((Window) g).getOffset();
				}
				if (lastOffset != null) {
					offsetToInherit = lastOffset;
				}
				if (offsetToInherit != null) {
					wnd.offset(offsetToInherit);
					wnd.boundOffsetWithMargin(3);
				}
			} else {
				lastOffset = null;
			}

			scene.addToFront(wnd);
		}
	}

	public static boolean showingWindow(){
		if (scene == null) return false;

		for (Gizmo g : scene.members){
			if (g instanceof Window) return true;
		}

		return false;
	}

	/** Render-only modal for the pending scheduler turn; don't cancel any queued hero action. */
	public static void showWhaleWaiting(Window wnd) {
		if (scene != null) scene.addToFront(wnd);
	}

	public static boolean interfaceBlockingHero(){
		if (scene == null) return false;
		if (com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime.worldInputBlocked()) return true;

		if (showingWindow()) return true;

		if (scene.inventory != null && scene.inventory.isSelecting()){
			return true;
		}

		return false;
	}

	public static void toggleInvPane(){
		if (scene != null && scene.inventory != null){
			if (scene.inventory.visible){
				scene.inventory.visible = scene.inventory.active = invVisible = false;
				scene.toolbar.setPos(scene.toolbar.left(), uiCamera.height-scene.toolbar.height()
						- scene.getCommonInsets().bottom);
			} else {
				scene.inventory.visible = scene.inventory.active = invVisible = true;
				scene.toolbar.setPos(scene.toolbar.left(), scene.inventory.top()-scene.toolbar.height());
			}
			layoutTags();
		}
	}

	public static void centerNextWndOnInvPane(){
		if (scene != null && scene.inventory != null && scene.inventory.visible){
			lastOffset = new Point((int)scene.inventory.centerX() - uiCamera.width/2,
					(int)scene.inventory.centerY() - uiCamera.height/2);
		}
	}

	public static void updateFog(){
		if (fogReady()) {
			scene.fog.updateFog();
			scene.wallBlocking.updateMap();
		}
	}

	static boolean canCommitCheckpoint(boolean requested, boolean actorIdle, boolean heroReady) {
		return requested && actorIdle && heroReady;
	}

	private static void commitCheckpointIfSafe(Hero hero) {
		IOException checkpointFailure = SaveManager.pollCheckpointFailure();
		if (checkpointFailure != null) {
			checkpointRequested = true;
			checkpointRetryAfter = System.currentTimeMillis() + 1000L;
			ShatteredPixelDungeon.reportException(checkpointFailure);
		}
		if (!canCommitCheckpoint(checkpointRequested, actorThreadIdle(), hero.ready)
				|| System.currentTimeMillis() < checkpointRetryAfter) {
			return;
		}
		checkpointRequested = false;
		if (!queueCheckpointWhileActorIdle()) {
			checkpointRequested = true;
		}
	}

	private static boolean queueCheckpointWhileActorIdle() {
		if (Pushing.hasPendingPushes()) return false;
		Thread thread = actorThread;
		if (thread == null || !thread.isAlive()) {
			Dungeon.queueCheckpoint();
			return true;
		}
		synchronized (thread) {
			if (!Actor.threadIdle() || Pushing.hasPendingPushes()) return false;
			Dungeon.queueCheckpoint();
			return true;
		}
	}

	public static void updateFog(int x, int y, int w, int h){
		if (fogReady()) {
			scene.fog.updateFogArea(x, y, w, h);
			scene.wallBlocking.updateArea(x, y, w, h);
		}
	}

	public static void updateFog( int cell, int radius ){
		if (fogReady()) {
			scene.fog.updateFog( cell, radius );
			scene.wallBlocking.updateArea( cell, radius );
		}
	}

	public static boolean fogReady(){
		return scene != null && scene.fog != null && scene.wallBlocking != null;
	}

	public static void afterObserve() {
		if (scene != null) {
			for (Mob mob : level.mobs.toArray(new Mob[0])) {
				if (mob.sprite != null) {
					if (mob instanceof Mimic && mob.state == mob.PASSIVE && ((Mimic) mob).stealthy() && level.visited[mob.pos]){
						//mimics stay visible in fog of war after being first seen
						mob.sprite.visible = true;
					} else {
						mob.sprite.visible = level.heroFOV[mob.pos] || (mob.sprite.visibleOutOfFFOV && level.visited[mob.pos]);
					}
				}
				if (mob instanceof Ghoul){
					for (Ghoul.GhoulLifeLink link : mob.buffs(Ghoul.GhoulLifeLink.class)){
						link.updateVisibility();
					}
				}
			}
			TowerConstructionController construction = TowerConstructionController.active();
			if (construction != null) construction.restoreWarnings();
		}
	}

	public static void flash( int color ) {
		flash( color, true);
	}

	public static void flash( int color, boolean lightmode ) {
		GameScene sourceScene = scene;
		if (sourceScene != null) {
			//don't want to do this on the actor thread
			ShatteredPixelDungeon.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					//greater than 0 to account for negative values (which have the first bit set to 1)
					if (scene == sourceScene) {
						if (color > 0 && color < 0x01000000) {
							sourceScene.fadeIn(0xFF000000 | color, lightmode);
						} else {
							sourceScene.fadeIn(color, lightmode);
						}
					}
				}
			});
		}
	}

	public static void gameOver() {
		if (scene == null) return;

		Banner gameOver = new Banner( BannerSprites.get( BannerSprites.Type.GAME_OVER ) );
		gameOver.show( 0x000000, 2f );
		scene.showBanner( gameOver );

		StyledButton restart = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(StartScene.class, "new"), 9){
			@Override
			protected void onClick() {
				GamesInProgress.selectedClass = Dungeon.hero.heroClass;
				GamesInProgress.curSlot = GamesInProgress.firstEmpty();
				ShatteredPixelDungeon.switchScene(HeroSelectScene.class);
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		restart.agentMinControlId("death.restart");
		restart.icon(Icons.get(Icons.ENTER));
		restart.alpha(0);
		restart.camera = uiCamera;
		float offset = Camera.main.centerOffset.y;
		restart.setSize(Math.max(80, restart.reqWidth()), 20);
		restart.setPos(
				align(uiCamera, (restart.camera.width - restart.width()) / 2),
				align(uiCamera, (restart.camera.height - restart.height()) / 2 + 8 - offset)
		);
		scene.add(restart);

		StyledButton menu = new StyledButton(Chrome.Type.GREY_BUTTON_TR, Messages.get(WndKeyBindings.class, "menu"), 9){
			@Override
			protected void onClick() {
				GameScene.show(new WndGame());
			}

			@Override
			public void update() {
				alpha((float)Math.pow(gameOver.am, 2));
				super.update();
			}
		};
		menu.agentMinControlId("death.menu");
		menu.icon(Icons.get(Icons.PREFS));
		menu.alpha(0);
		menu.camera = uiCamera;
		menu.setSize(Math.max(80, menu.reqWidth()), 20);
		menu.setPos(
				align(uiCamera, (menu.camera.width - menu.width()) / 2),
				restart.bottom() + 2
		);
		scene.add(menu);
		scene.defeatMenuReady = true;
	}

	public static void bossSlain() {
		if (Dungeon.hero.isAlive()) {
			Banner bossSlain = new Banner( BannerSprites.get( BannerSprites.Type.BOSS_SLAIN ) );
			bossSlain.show( 0xFFFFFF, 0.3f, 5f );
			scene.showBanner( bossSlain );

			Sample.INSTANCE.play( Assets.Sounds.BOSS );
		}
	}

	public static void handleCell( int cell ) {
		cellSelector.select( cell, PointerEvent.LEFT );
	}

	/** Only take over the camera for a command that targets an offscreen ally. */
	public static void selectAllyCommand(Char ally, CellSelector.Listener command) {
		if (ally == null || ally.sprite == null || Camera.main == null || ally.sprite.isVisible()) {
			selectCell(command);
			return;
		}
		CharSprite sprite = ally.sprite;
		Hero hero = Dungeon.hero;
		Level level = Dungeon.level;
		Camera camera = Camera.main;
		selectCell(new CellSelector.Listener() {
			@Override public String prompt() { return command.prompt(); }

			@Override public void onSelect(Integer cell) {
				if (hero != Dungeon.hero || level != Dungeon.level || camera != Camera.main) return;
				if (camera.followTarget() == sprite && hero.sprite != null) {
					camera.panFollow(hero.sprite, 5f);
				}
				if (cell != null && ally.isActive() && ally.sprite == sprite && Actor.findById(ally.id()) == ally) {
					command.onSelect(cell);
				}
			}
		});
		camera.panFollow(sprite, 5f);
	}

	public static void selectCell( CellSelector.Listener listener ) {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener){
			cellSelector.listener.onSelect(null);
		}
		cellSelector.listener = listener;
		cellSelector.enabled = Dungeon.hero.ready;
		if (scene != null) {
			scene.prompt(listener.prompt());
		}
	}



	public static boolean cancelCellSelector() {
		if (cellSelector.listener != null && cellSelector.listener != defaultCellListener) {
			cellSelector.resetKeyHold();
			cellSelector.cancel();
			return true;
		} else {
			return false;
		}
	}

	public static WndBag selectItem( WndBag.ItemSelector listener ) {
		cancel();

		if (scene != null) {
			//TODO can the inventory pane work in these cases? bad to fallback to mobile window
			if (scene.inventory != null && scene.inventory.visible && !showingWindow()){
				scene.inventory.setSelector(listener);
				return null;
			} else {
				WndBag wnd = WndBag.getBag( listener );
				show(wnd);
				return wnd;
			}
		}

		return null;
	}

	public static boolean agentMinCellSelectorActive() {
		return cellSelector != null
				&& cellSelector.listener != null
				&& cellSelector.listener != defaultCellListener;
	}

	public static InventoryPane agentMinCliInventoryPane() {
		return scene == null ? null : scene.inventory;
	}

	public static Toolbar agentMinCliToolbar() {
		return scene == null ? null : scene.toolbar;
	}

	public static CellSelector.Listener agentMinCliCellListener() {
		return agentMinCellSelectorActive() ? cellSelector.listener : null;
	}

	public static boolean agentMinCliCellReady() {
		return agentMinCellSelectorActive() && cellSelector.enabled && agentMinPlayerReady()
				&& !interfaceBlockingHero();
	}

	/** Reuse player dispatch, but suppress ready()'s second cancellation notification. */
	public static void agentMinCliSelectCell(CellSelector.Listener expected, Integer cell) {
		if (!agentMinCliCellReady() || cellSelector.listener != expected) {
			throw new IllegalStateException("INVALID_SELECTION");
		}
		if (cell != null && !expected.agentMinCliCanSelect(cell)) {
			throw new IllegalStateException("INVALID_TARGET");
		}
		CellSelector.Listener once = new CellSelector.Listener() {
			private boolean delivered;
			@Override public void onSelect(Integer value) {
				if (!delivered) {
					delivered = true;
					expected.onSelect(value);
				}
			}
			@Override public String prompt() { return expected.prompt(); }
		};
		cellSelector.listener = once;
		try {
			if (cell == null) cancelCellSelector();
			else cellSelector.select(cell, PointerEvent.LEFT);
		} finally {
			if (cellSelector.listener == once) {
				cellSelector.listener = defaultCellListener;
				ready();
			}
		}
	}

	public static boolean agentMinSelectCell(int cell) {
		if (!agentMinCellSelectorActive()) {
			return false;
		}
		cellSelector.select(cell, PointerEvent.LEFT);
		return true;
	}

	public static WndBag.ItemSelector agentMinActiveItemSelector() {
		if (scene == null) {
			return null;
		}
		if (scene.inventory != null && scene.inventory.getSelector() != null) {
			return scene.inventory.getSelector();
		}
		for (Gizmo g : scene.members.toArray(new Gizmo[0])) {
			if (g instanceof WndBag) {
				WndBag.ItemSelector selector = ((WndBag) g).getSelector();
				if (selector != null) {
					return selector;
				}
			} else if (g instanceof InventoryScroll.WndConfirmCancel) {
				WndBag.ItemSelector selector = ((InventoryScroll.WndConfirmCancel) g).getItemSelector();
				if (selector != null) {
					return selector;
				}
			} else if (g instanceof WndUpgrade) {
				WndBag.ItemSelector selector = ((WndUpgrade) g).getItemSelector();
				if (selector != null) {
					return selector;
				}
			}
		}
		return null;
	}

	public static boolean agentMinItemSelectorActive() {
		return agentMinActiveItemSelector() != null;
	}

	public static boolean agentMinSelectItem(Item item) {
		WndBag.ItemSelector selector = agentMinActiveItemSelector();
		if (selector == null || item == null || !selector.itemSelectable(item)) {
			return false;
		}
		if (selector.hideAfterSelecting() && scene != null) {
			if (scene.inventory != null && scene.inventory.getSelector() == selector) {
				scene.inventory.setSelector(null);
			}
			for (Gizmo g : scene.members.toArray(new Gizmo[0])) {
				if (g instanceof WndBag && ((WndBag) g).getSelector() == selector) {
					((WndBag) g).hide();
				} else if (g instanceof Window) {
					if (g instanceof InventoryScroll.WndConfirmCancel
							&& ((InventoryScroll.WndConfirmCancel) g).getItemSelector() == selector) {
						((Window) g).hide();
					} else if (g instanceof WndUpgrade
							&& ((WndUpgrade) g).getItemSelector() == selector) {
						((Window) g).hide();
					}
				}
			}
		}
		selector.onSelect(item);
		return true;
	}

	public static boolean agentMinCancelItemSelection() {
		WndBag.ItemSelector selector = agentMinActiveItemSelector();
		if (selector == null) {
			return false;
		}
		if (scene != null) {
			if (scene.inventory != null && scene.inventory.getSelector() == selector) {
				scene.inventory.setSelector(null);
			}
			for (Gizmo g : scene.members.toArray(new Gizmo[0])) {
				if (g instanceof WndBag && ((WndBag) g).getSelector() == selector) {
					((WndBag) g).hide();
				} else if (g instanceof Window) {
					if (g instanceof InventoryScroll.WndConfirmCancel
							&& ((InventoryScroll.WndConfirmCancel) g).getItemSelector() == selector) {
						((Window) g).hide();
					} else if (g instanceof WndUpgrade
							&& ((WndUpgrade) g).getItemSelector() == selector) {
						((Window) g).hide();
					}
				}
			}
		}
		selector.onSelect(null);
		return true;
	}

	/**
	 * AgentMin only: terminate every transient monitor opened by an item action.
	 * Item flows can chain a bag selector, options window and CellSelector; a
	 * failed/cancelled choice must not leave one of those layers blocking turns.
	 */
	public static boolean agentMinAbortMonitors() {
		boolean aborted = false;
		aborted |= cancelCellSelector();
		aborted |= agentMinCancelItemSelection();
		aborted |= agentMinCancelOptions();
		return aborted;
	}

	public static WndOptions agentMinActiveOptions() {
		if (scene == null) {
			return null;
		}
		Gizmo[] members = scene.members.toArray(new Gizmo[0]);
		for (int i = members.length - 1; i >= 0; i--) {
			Gizmo g = members[i];
			if (g instanceof WndOptions) {
				if (g instanceof InventoryScroll.WndConfirmCancel
						&& ((InventoryScroll.WndConfirmCancel) g).getItemSelector() != null) {
					continue;
				}
				if (g instanceof WndUpgrade
						&& ((WndUpgrade) g).getItemSelector() != null) {
					continue;
				}
				return (WndOptions) g;
			}
		}
		return null;
	}

	public static StoneOfIntuition.WndGuess agentMinActiveIntuitionGuess() {
		if (scene == null) {
			return null;
		}
		Gizmo[] members = scene.members.toArray(new Gizmo[0]);
		for (int i = members.length - 1; i >= 0; i--) {
			Gizmo g = members[i];
			if (g instanceof StoneOfIntuition.WndGuess) {
				return (StoneOfIntuition.WndGuess) g;
			}
		}
		return null;
	}

	public static WndClericSpells agentMinActiveClericSpells() {
		if (scene == null) {
			return null;
		}
		Gizmo[] members = scene.members.toArray(new Gizmo[0]);
		for (int i = members.length - 1; i >= 0; i--) {
			Gizmo g = members[i];
			if (g instanceof WndClericSpells) {
				return (WndClericSpells) g;
			}
		}
		return null;
	}

	public static WndClericSpells1 agentMinActiveClericSpells1() {
		if (scene == null) {
			return null;
		}
		Gizmo[] members = scene.members.toArray(new Gizmo[0]);
		for (int i = members.length - 1; i >= 0; i--) {
			Gizmo g = members[i];
			if (g instanceof WndClericSpells1) {
				return (WndClericSpells1) g;
			}
		}
		return null;
	}

	public static int agentMinOptionCount() {
		StoneOfIntuition.WndGuess intuitionGuess = agentMinActiveIntuitionGuess();
		if (intuitionGuess != null) {
			return intuitionGuess.agentMinOptionCount();
		}
		WndClericSpells clericSpells = agentMinActiveClericSpells();
		if (clericSpells != null) {
			return clericSpells.agentMinOptionCount();
		}
		WndClericSpells1 rubbingsSpells = agentMinActiveClericSpells1();
		if (rubbingsSpells != null) {
			return rubbingsSpells.agentMinOptionCount();
		}
		WndOptions options = agentMinActiveOptions();
		return options == null ? 0 : options.agentMinOptionCount();
	}

	public static boolean agentMinOptionsActive() {
		return agentMinOptionCount() > 0;
	}

	public static boolean agentMinSelectOption(int index) {
		StoneOfIntuition.WndGuess intuitionGuess = agentMinActiveIntuitionGuess();
		if (intuitionGuess != null) {
			return intuitionGuess.agentMinSelectOption(index);
		}
		WndClericSpells clericSpells = agentMinActiveClericSpells();
		if (clericSpells != null) {
			return clericSpells.agentMinSelectOption(index);
		}
		WndClericSpells1 rubbingsSpells = agentMinActiveClericSpells1();
		if (rubbingsSpells != null) {
			return rubbingsSpells.agentMinSelectOption(index);
		}
		WndOptions options = agentMinActiveOptions();
		return options != null && options.agentMinSelectOption(index);
	}

	public static boolean agentMinCancelOptions() {
		StoneOfIntuition.WndGuess intuitionGuess = agentMinActiveIntuitionGuess();
		if (intuitionGuess != null) {
			intuitionGuess.hide();
			return true;
		}
		WndClericSpells clericSpells = agentMinActiveClericSpells();
		if (clericSpells != null) {
			clericSpells.hide();
			return true;
		}
		WndClericSpells1 rubbingsSpells = agentMinActiveClericSpells1();
		if (rubbingsSpells != null) {
			rubbingsSpells.hide();
			return true;
		}
		WndOptions options = agentMinActiveOptions();
		if (options != null) {
			options.hide();
			return true;
		}
		return false;
	}

	//logic for preserving inventory selection windows on scene reset (e.g. via auto-rotate)
	private static WndBag.ItemSelector savedSelector;
	private static Runnable restoreCellSelection;

	@Override
	public synchronized void saveWindows() {
		super.saveWindows();
		restoreCellSelection = null;
		savedSelector = null;
		if (scene != null && scene.inventory != null && scene.inventory.getSelector() != null){
			savedSelector = scene.inventory.getSelector();
		} else {
			for (Gizmo g : members.toArray(new Gizmo[0])){
				if (g instanceof WndBag){
					savedSelector = ((WndBag) g).getSelector();
				//also keeps selector active over inventory scroll cancel and upgrade window
				} else if (g instanceof InventoryScroll.WndConfirmCancel){
					savedSelector = ((InventoryScroll.WndConfirmCancel) g).getItemSelector();
				} else if (g instanceof WndUpgrade){
					savedSelector = ((WndUpgrade) g).getItemSelector();
				}
			}
		}
		CellSelector.Listener listener = agentMinCliCellListener();
		Hero owner = Dungeon.hero;
		Level level = Dungeon.level;
		if (savedSelector == null && owner != null && level != null
				&& listener != null && listener.canRestoreAfterSceneReset()) {
			restoreCellSelection = () -> {
				if (Dungeon.hero == owner && Dungeon.level == level && owner.isAlive()
						&& listener.canRestoreAfterSceneReset() && !agentMinCellSelectorActive()) {
					selectCell(listener);
				}
			};
		}
	}

	@Override
	public synchronized void restoreWindows() {
		super.restoreWindows();
		if (savedSelector != null){
			if (scene != null && scene.inventory != null){
				scene.inventory.setSelector(savedSelector);
			} else {
				addToFront(new WndBag(Dungeon.hero.belongings.backpack, savedSelector));
			}
			savedSelector = null;
		}
		Runnable restore = restoreCellSelection;
		restoreCellSelection = null;
		if (restore != null) restore.run();
	}

	@Override
	public void onSafeInsetsChanged() {
		RectF allInsets = Game.platform.getSafeInsets(PlatformSupport.INSET_ALL);
		RectF windowInsets = Game.platform.getSafeInsets(PlatformSupport.INSET_BLK);
		RectF insets = getCommonInsets(allInsets, windowInsets);
		if (toolbar == null) {
			relayoutOpenWindows(windowInsets);
			return;
		}

		if (menu != null) {
			menu.setPos(uiCamera.width - insets.right - MenuPane.WIDTH + menuBarLayoutOffset,
					menu.top());
		}
		if (status != null) {
			StatusPane.heroPaneExtraWidth = insets.left + heroPaneCutoutExtra;
			float statusY = SPDSettings.interfaceSize() > 0
					? uiCamera.height - 39 - insets.bottom : status.top();
			status.setRect(insets.left, statusY,
					uiCamera.width - insets.left - insets.right, status.height());
		}
		if (inventory != null) {
			inventory.setPos(uiCamera.width - inventory.width() - insets.right,
					uiCamera.height - inventory.height() - insets.bottom);
		}
		float inventoryHeight = inventory != null && inventory.visible ? inventory.height() : 0;
		toolbar.setRect(insets.left,
				uiCamera.height - toolbar.height() - inventoryHeight - insets.bottom,
				uiCamera.width - insets.left - insets.right, toolbar.height());
		if (safeBottomBar != null) {
			safeBottomBar.size(uiCamera.width, insets.bottom);
			safeBottomBar.y = uiCamera.height - insets.bottom;
			safeBottomBar.visible = insets.bottom > 0;
		}
		if (safeBottomBlocker != null) {
			safeBottomBlocker.x = 0;
			safeBottomBlocker.y = uiCamera.height - insets.bottom;
			safeBottomBlocker.width = uiCamera.width;
			safeBottomBlocker.height = insets.bottom;
			safeBottomBlocker.active = insets.bottom > 0;
		}
		positionedSafeInsets = new RectF(insets);
		layoutTags(allInsets.scale(1f / uiCamera.zoom));
		relayoutOpenWindows(windowInsets);
	}

	public static boolean cancel() {
		cellSelector.resetKeyHold();
		if (Dungeon.hero != null && (Dungeon.hero.curAction != null || Dungeon.hero.resting)) {

			Dungeon.hero.curAction = null;
			Dungeon.hero.resting = false;
			return true;

		} else {

			return cancelCellSelector();

		}
	}

	public static void ready() {
		selectCell( defaultCellListener );
		QuickSlotButton.cancel();
		ActionTargeting.clearAll();
		InventoryPane.cancelTargeting();
		if (scene != null && scene.toolbar != null) scene.toolbar.examining = false;
		if (tagDisappeared) {
			tagDisappeared = false;
			updateTags = true;
		}
	}

	public static void requestCheckpoint() {
		checkpointRequested = true;
	}

	public static void requestSaveAndReturnToTitle() {
		if (scene != null) scene.requestPlayerSave(true);
	}

	private boolean commitPlayerSaveIfSafe(Hero hero) {
		boolean heroAtSaveBoundary = hero.ready || !hero.isAlive();
		if (!canCommitCheckpoint(playerSaveState == PlayerSaveState.PENDING, actorThreadIdle(), heroAtSaveBoundary)) {
			return false;
		}

		Thread thread = actorThread;
		if (thread == null || !thread.isAlive()) {
			return commitPlayerSave();
		}

		synchronized (thread) {
			if (!canCommitCheckpoint(playerSaveState == PlayerSaveState.PENDING, Actor.threadIdle(),
					hero.ready || !hero.isAlive()) || Pushing.hasPendingPushes()) {
				return false;
			}
			return commitPlayerSave();
		}
	}

	private boolean commitPlayerSave() {
		try {
			playerSaveCommit = Dungeon.saveAll();
			playerSaveState = PlayerSaveState.SAVED;
			if (leaveAfterSave) Game.switchScene(TitleScene.class);
			return leaveAfterSave;
		} catch (IOException e) {
			playerSaveState = PlayerSaveState.FAILED;
			ShatteredPixelDungeon.reportException(e);
			return false;
		}
	}


	public static void checkKeyHold(){
		cellSelector.processKeyHold();
	}

	public static void resetKeyHold(){
		CellSelector selector = cellSelector;
		if (selector != null) selector.resetKeyHold();
	}

	private static final java.util.Map<Window, java.util.function.BooleanSupplier> agentMinExamineWindows = new java.util.WeakHashMap<>();
	private static final java.util.Set<Window> agentMinExamineSuppressed = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<Window, Boolean>());

	private static java.util.function.BooleanSupplier agentMinExamineLatch(java.util.function.BooleanSupplier guard) {
		return new java.util.function.BooleanSupplier() {
			private boolean expired;
			@Override public boolean getAsBoolean() {
				if (!expired && !guard.getAsBoolean()) expired = true;
				return !expired;
			}
		};
	}

	private static ArrayList<Object> agentMinExamineTargets(int cell) {
		ArrayList<Object> targets = getObjectsAtCell(cell);
		targets.removeIf(o -> (o instanceof Mob && (((Mob)o).invisible > 0 || !((Mob)o).isAlive() || !((Mob)o).isActive()))
				|| (o instanceof Heap && (((Heap)o).hidden || ((Heap)o).isEmpty())));
		return targets;
	}

	public static boolean agentMinCliOwnsExamineWindow(Window window) {
		return window instanceof AgentMinExamineOptions || agentMinExamineWindows.containsKey(window);
	}

	public static boolean agentMinCliExamineWindowCurrent(Window window) {
		if (window instanceof AgentMinExamineOptions) return ((AgentMinExamineOptions) window).agentMinCliCurrent();
		java.util.function.BooleanSupplier guard = agentMinExamineWindows.get(window);
		return guard != null && guard.getAsBoolean();
	}

	private static void agentMinExamineDetail(CellSelector.Listener guard, int cell, Object target) {
		final int terrain = Dungeon.level.map[cell];
		final Heap.Type heapType = target instanceof Heap ? ((Heap) target).type : null;
		final Heap.Type disguise = target instanceof Mob ? com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects.chestDisguise((Mob) target) : null;
		java.util.function.BooleanSupplier current = agentMinExamineLatch(() -> {
			if (!guard.agentMinCliCanSelect(cell)) return false;
			if (target instanceof Heap && ((Heap) target).type != heapType) return false;
			if (target instanceof Mob && disguise != com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects.chestDisguise((Mob) target)) return false;
			if (target == null) return Dungeon.level.map[cell] == terrain && agentMinExamineTargets(cell).isEmpty();
			return agentMinExamineTargets(cell).contains(target)
					&& (!(target instanceof Mob) || (((Mob) target).invisible == 0 && ((Mob) target).isAlive()))
					&& (!(target instanceof Heap) || !((Heap) target).isEmpty());
		});
		if (!current.getAsBoolean()) return;
		java.util.function.Consumer<Window> showWindow = window -> {
			agentMinExamineWindows.put(window, current);
			GameScene.show(window);
		};
		if (target == null) showWindow.accept(new WndInfoCell(cell));
		else if (disguise != null) showWindow.accept(new WndInfoItem(agentMinExamineShell(disguise)));
		else if (heapType == Heap.Type.CRYSTAL_CHEST) showWindow.accept(new WndInfoItem(agentMinExamineShell(heapType)));
		else examineObject(target, showWindow);
	}

	private static Heap agentMinExamineShell(Heap.Type appearance) {
		Heap shell = new Heap() {
			// ItemSprite checks size before rendering the container; no contents are supplied.
			@Override public int size() { return 1; }
			@Override public String info() {
				return type == Type.CRYSTAL_CHEST ? Messages.get(Heap.class, "chest_desc") : super.info();
			}
		};
		shell.type = appearance;
		return shell;
	}

	private static String[] agentMinExamineNames(ArrayList<Object> targets) {
		ArrayList<Object> appearances = new ArrayList<>();
		for (Object target : targets) {
			Heap.Type disguise = target instanceof Mob ? com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects.chestDisguise((Mob) target) : null;
			appearances.add(disguise == null ? target : agentMinExamineShell(disguise));
		}
		return getObjectNames(appearances).toArray(new String[0]);
	}

	public static void agentMinCliBeginExamine() {
		final GameScene boundScene = scene;
		final Level boundLevel = Dungeon.level;
		final Hero boundHero = Dungeon.hero;
		selectCell(new CellSelector.Listener() {
			@Override public boolean agentMinCliCanSelect(int cell) {
				return scene == boundScene && level == boundLevel && Dungeon.level == boundLevel
						&& Dungeon.hero == boundHero && boundHero != null && boundHero.isAlive()
						&& cell >= 0 && cell < boundLevel.length() && boundLevel.heroFOV[cell];
			}
			@Override public String prompt() { return Messages.get(Toolbar.class, "examine_prompt"); }
			@Override public void onSelect(Integer cell) {
				if (cell == null || !agentMinCliCanSelect(cell)) return;
				ArrayList<Object> targets = agentMinExamineTargets(cell);
				if (targets.isEmpty()) agentMinExamineDetail(this, cell, null);
				else if (targets.size() == 1) agentMinExamineDetail(this, cell, targets.get(0));
				else {
					AgentMinExamineOptions options = new AgentMinExamineOptions(this, cell, targets);
					GameScene.show(options);
				}
			}
		});
	}

	public static class AgentMinExamineOptions extends WndOptions implements
			com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions {
		private final CellSelector.Listener guard;
		private final int cell;
		private final ArrayList<Object> targets;
		private final Heap.Type[] disguises;
		private boolean expired;
		AgentMinExamineOptions(CellSelector.Listener guard, int cell, ArrayList<Object> targets) {
			super(Icons.get(Icons.INFO), Messages.get(GameScene.class, "choose_examine"),
					Messages.get(GameScene.class, "multiple_examine"), agentMinExamineNames(targets));
			this.guard = guard;
			this.cell = cell;
			this.targets = targets;
			this.disguises = new Heap.Type[targets.size()];
			for (int i = 0; i < targets.size(); i++) {
				Object target = targets.get(i);
				if (target instanceof Mob) disguises[i] = com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects.chestDisguise((Mob) target);
			}
		}
		public boolean agentMinCliCurrent() {
			if (expired) return false;
			if (guard == null || !guard.agentMinCliCanSelect(cell)) { expired = true; return false; }
			ArrayList<Object> current = agentMinExamineTargets(cell);
			if (!current.equals(targets)) { expired = true; return false; }
			for (int i = 0; i < targets.size(); i++) {
				Object target = targets.get(i);
				if (target instanceof Mob && disguises[i] != com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinVisibleObjects.chestDisguise((Mob) target)) {
					expired = true;
					return false;
				}
			}
			return true;
		}
		@Override protected boolean optionCurrent(int index) { return agentMinCliCurrent(); }
		@Override protected void onSelect(int index) {
			if (agentMinCliCurrent() && index >= 0 && index < targets.size()) agentMinExamineDetail(guard, cell, targets.get(index));
		}
		@Override public com.shatteredpixel.shatteredpixeldungeon.ui.Button[] agentMinCliOptionButtons() {
			return super.agentMinCliOptionButtons();
		}
		@Override public boolean agentMinCliQuestOptionCurrent(com.shatteredpixel.shatteredpixeldungeon.ui.Button button) {
			for (com.shatteredpixel.shatteredpixeldungeon.ui.Button candidate : agentMinCliOptionButtons())
				if (candidate == button) return agentMinCliCurrent();
			return false;
		}
	}

	public static void examineCell( Integer cell ) {
		if (cell == null
				|| cell < 0
				|| cell > level.length()
				|| (!level.visited[cell] && !level.mapped[cell])) {
			return;
		}

		ArrayList<Object> objects = getObjectsAtCell(cell);

		if (objects.isEmpty()) {
			GameScene.show(new WndInfoCell(cell));
		} else if (objects.size() == 1){
			examineObject(objects.get(0));
		} else {
			String[] names = getObjectNames(objects).toArray(new String[0]);

			GameScene.show(new WndOptions(Icons.get(Icons.INFO),
					Messages.get(GameScene.class, "choose_examine"),
					Messages.get(GameScene.class, "multiple_examine"),
					names){
				@Override
				protected void onSelect(int index) {
					examineObject(objects.get(index));
				}
			});

		}
	}

	private static ArrayList<Object> getObjectsAtCell( int cell ){
		ArrayList<Object> objects = new ArrayList<>();

		if (cell == Dungeon.hero.pos) {
			objects.add(Dungeon.hero);

		} else if (level.heroFOV[cell]) {
			Char character = Actor.findChar(cell);
			if (character instanceof Mob && !(character instanceof Feint.AfterImage)) objects.add(character);
		}

		Heap heap = level.heaps.get(cell);
		if (heap != null && heap.seen) objects.add(heap);

		Plant plant = level.plants.get( cell );
		if (plant != null) objects.add(plant);

		Trap trap = level.traps.get( cell );
		if (trap != null && trap.visible) objects.add(trap);

		return objects;
	}

	private static ArrayList<String> getObjectNames( ArrayList<Object> objects ){
		ArrayList<String> names = new ArrayList<>();
		for (Object obj : objects){
			if (obj instanceof Hero)        names.add(((Hero) obj).className().toUpperCase(Locale.ENGLISH));
			else if (obj instanceof Mob)    names.add(Messages.titleCase( ((Mob)obj).name() ));
			else if (obj instanceof Heap)   names.add(Messages.titleCase( ((Heap)obj).title() ));
			else if (obj instanceof Plant)  names.add(Messages.titleCase( ((Plant) obj).name() ));
			else if (obj instanceof Trap)   names.add(Messages.titleCase( ((Trap) obj).name() ));
		}
		return names;
	}

	public static void examineObject(Object o){
		examineObject(o, GameScene::show);
	}

	private static void examineObject(Object o, java.util.function.Consumer<Window> showWindow){
		if (o == Dungeon.hero){
			showWindow.accept( new WndHero() );
		} else if ( o instanceof Mob && ((Mob) o).isActive() ){
			showWindow.accept(new WndInfoMob((Mob) o));
			if (o instanceof Snake && !Document.ADVENTURERS_GUIDE.isPageRead(Document.GUIDE_SURPRISE_ATKS)){
				GameScene.flashForDocument(Document.ADVENTURERS_GUIDE, Document.GUIDE_SURPRISE_ATKS);
			}
		} else if ( o instanceof Heap && !((Heap) o).isEmpty() ){
			showWindow.accept(new WndInfoItem((Heap)o));
		} else if ( o instanceof Plant ){
			showWindow.accept( new WndInfoPlant((Plant) o) );
			//plants can be harmful to trample, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else if ( o instanceof Trap ){
			showWindow.accept( new WndInfoTrap((Trap) o));
			//traps are often harmful to trigger, so let the player ID just by examine
			Bestiary.setSeen(o.getClass());
		} else {
			showWindow.accept( new WndMessage( Messages.get(GameScene.class, "dont_know") ) ) ;
		}
	}


	private static final CellSelector.Listener defaultCellListener = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer cell ) {
			if (Dungeon.hero.handle( cell )) {
				Dungeon.hero.next();
			}
		}

		@Override
		public void onRightClick(Integer cell) {
			if (cell == null
					|| cell < 0
					|| cell > level.length()
					|| (!level.visited[cell] && !level.mapped[cell])) {
				return;
			}

			ArrayList<Object> objects = getObjectsAtCell(cell);
			ArrayList<String> textLines = getObjectNames(objects);

			//determine title and image
			String title = null;
			Image image = null;
			if (objects.isEmpty()) {
				title = WndInfoCell.cellName(cell);
				image = WndInfoCell.cellImage(cell);
			} else if (objects.size() > 1){
				title = Messages.get(GameScene.class, "multiple");
				image = Icons.get(Icons.INFO);
			} else if (objects.get(0) instanceof Hero) {
				title = textLines.remove(0);
				image = HeroSprite.avatar((Hero) objects.get(0));
			} else if (objects.get(0) instanceof Mob) {
				title = textLines.remove(0);
				image = ((Mob) objects.get(0)).sprite();
			} else if (objects.get(0) instanceof Heap) {
				title = textLines.remove(0);
				image = new ItemSprite((Heap) objects.get(0));
			} else if (objects.get(0) instanceof Plant) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, level.map[cell]);
			} else if (objects.get(0) instanceof Trap) {
				title = textLines.remove(0);
				image = TerrainFeaturesTilemap.tile(cell, level.map[cell]);
			}

			//determine first text line
			if (objects.isEmpty()) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Hero) {
				textLines.add(0, Messages.get(GameScene.class, "go_here"));
			} else if (objects.get(0) instanceof Mob) {
				if (((Mob) objects.get(0)).alignment != Char.Alignment.ENEMY) {
					textLines.add(0, Messages.get(GameScene.class, "interact"));
				} else {
					textLines.add(0, Messages.get(GameScene.class, "attack"));
				}
			} else if (objects.get(0) instanceof Heap) {
				switch (((Heap) objects.get(0)).type) {
					case HEAP:
						textLines.add(0, Messages.get(GameScene.class, "pick_up"));
						break;
					case FOR_SALE:
						textLines.add(0, Messages.get(GameScene.class, "purchase"));
						break;
					default:
						textLines.add(0, Messages.get(GameScene.class, "interact"));
						break;
				}
			} else if (objects.get(0) instanceof Plant) {
				textLines.add(0, Messages.get(GameScene.class, "trample"));
			} else if (objects.get(0) instanceof Trap) {
				textLines.add(0, Messages.get(GameScene.class, "interact"));
			}

			//final text formatting
			if (objects.size() > 1){
				textLines.add(0, "_" + textLines.remove(0) + ":_ " + textLines.get(0));
				for (int i = 1; i < textLines.size(); i++){
					textLines.add(i, "_" + Messages.get(GameScene.class, "examine") + ":_ " + textLines.remove(i));
				}
			} else {
				textLines.add(0, "_" + textLines.remove(0) + "_");
				textLines.add(1, "_" + Messages.get(GameScene.class, "examine") + "_");
			}

			RightClickMenu menu = new RightClickMenu(image,
					title,
					textLines.toArray(new String[0])){
				@Override
				public void onSelect(int index) {
					if (index == 0){
						handleCell(cell);
					} else {
						if (objects.size() == 0){
							GameScene.show(new WndInfoCell(cell));
						} else {
							examineObject(objects.get(index-1));
						}
					}
				}
			};
			scene.addToFront(menu);
			menu.camera = PixelScene.uiCamera;
			PointF mousePos = PointerEvent.currentHoverPos();
			mousePos = menu.camera.screenToCamera((int)mousePos.x, (int)mousePos.y);
			menu.setPos(mousePos.x-3, mousePos.y-3);

		}

		@Override
		public String prompt() {
			return null;
		}
	};
}
