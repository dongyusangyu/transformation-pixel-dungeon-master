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
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul.GhoulLifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarEye;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarSituation;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PestilenceKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElf;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.ElfWineCup;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElfIllusion;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.MeditationBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedGnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedRipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedSpinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBossSlashMarks;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Drunkenness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Exhilaration;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.GentlemanElfSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndWarCommand;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

public class TowerBossLevel extends TowerLevel {

	public static final int FLOORS_PER_BOSS = 5;
	private static final String PESTILENCE_ARENA = "pestilence_arena";
	private static final String GENTLEMAN_PRELUDE = "gentleman_elf_prelude";
	private static final String WAR_BATTLE = "war_battle", WAR_WAVES = "war_waves";
	private final TowerBossEncounter encounter = new TowerBossEncounter();
	private static final String MEDITATION_OWNER = "meditation_owner";
	private int meditationOwnerId = -1;
	private transient MeditationDeployment meditationDeployment;
	private PestilenceArenaController pestilenceArena;
	private transient boolean purifierClearingMiasma;
	private transient int reservedBossSpawnCell = -1;
	private GentlemanElfArena gentlemanElfArena;
	private GentlemanElfPrelude gentlemanElfPrelude;
	private transient volatile Scene gentlemanIntroScene;
	private WarKnight warBoss;
	private WarBattleController warBattle;
	private final List<WarShadowTemplates.WavePlan> warWaves = new ArrayList<>();
	private transient WarDeploymentPlan warDeployment;
	private boolean warResourcesCleared, warEntryFailed;
	private final WarBattleController.Host warHost = new WarArenaHost();
	private transient boolean warRestorePending;

	/** Phase-scoped base only; Level still applies ordinary sight and sense modifiers. */
	public boolean limitsWarSight(Char observer) {
		WarBattleController duel = observer == Dungeon.hero ? activeWarDuel() : null;
		return duel != null && (duel.wins() == 1 || duel.wins() == 2);
	}

	/** The distant active core is a known objective, not an extra source of terrain vision. */
	public int warEyeObjectiveCell() {
		if (this != Dungeon.level || warBattle == null
				|| warBattle.phase() != WarBattleRules.Phase.COMMAND || warBattle.liveOwner() == null) return -1;
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (!(mob instanceof WarEye) || !mob.isAlive() || mob.pos < 0 || mob.pos >= length()) continue;
			WarOwned mark = mob.buff(WarOwned.class);
			if (mark != null && mark.role() == WarOwned.Role.EYE && mark.waveId() == warBattle.waveIndex()
					&& mark.belongsTo(warBattle.ownerId(), warBattle.encounterToken())) return mob.pos;
		}
		return -1;
	}

	WarBattleController activeWarDuel() {
		if (this != Dungeon.level || warBattle == null) return null;
		WarBattleRules.Phase phase = warBattle.phase();
		return (phase == WarBattleRules.Phase.DUEL || phase == WarBattleRules.Phase.LAST_STAND)
				&& warBattle.liveOwner() != null ? warBattle : null;
	}

	public WarBattleController warSituationSource(int ownerId, String token) {
		if (this != Dungeon.level || warBattle == null || warBattle.ownerId() != ownerId
				|| !warBattle.encounterToken().equals(token) || warBattle.liveOwner() == null) return null;
		return warBattle.protectsBoss() || warBattle.phase() == WarBattleRules.Phase.DUEL
				|| warBattle.phase() == WarBattleRules.Phase.TRANSITION
				|| warBattle.phase() == WarBattleRules.Phase.LAST_STAND ? warBattle : null;
	}

	@Override public void onBeforeLevelLeave() {
		super.onBeforeLevelLeave();
		MeditationBoss meditationBoss = activeMeditationBoss();
		if (meditationBoss != null) meditationBoss.encounter().pause(Actor.absoluteTime());
		retireWarEncounter(WarBattleController.ExitReason.FLOOR_LEAVE);
	}

	@Override public void onBeforeHeroResurrection() {
		retireWarEncounter(WarBattleController.ExitReason.REVIVAL);
	}

	private void retireWarEncounter(WarBattleController.ExitReason reason) {
		if (Dungeon.level != this || warBattle == null) return;
		warBattle.cleanup(reason);
		if (!warBattle.cleanupComplete()) throw new IllegalStateException("War retirement is still active");
	}

	/** Bind saved authority only after Dungeon.level/Hero and held allies are restored. */
	@Override public void onBeforeActorInit() {
		super.onBeforeActorInit();
		MeditationBoss meditationBoss = activeMeditationBoss();
		if (meditationBoss != null) meditationBoss.encounter().resume(Actor.absoluteTime());
		if (!warRestorePending || warBattle == null) return;
		if (Dungeon.level != this || Dungeon.hero == null)
			throw new IllegalStateException("War restore requires the active level and Hero");
		WarKnight staged = warBoss;
		warBoss = null;
		for (Mob mob : mobs) if (mob instanceof WarKnight && mob.isAlive()
				&& mob.id() == warBattle.ownerId()
				&& warBattle.encounterToken().equals(((WarKnight) mob).encounterToken())) {
			warBoss = (WarKnight) mob; break;
		}
		if (warBoss == null && !warResourcesCleared && !warEntryFailed && staged != null
				&& staged.id() == warBattle.ownerId()
				&& warBattle.encounterToken().equals(staged.encounterToken())) warBoss = staged;
		if (warBoss == null || warBattle.phase() == WarBattleRules.Phase.FINISHED) {
			if (!warBattle.bindForCleanup(warHost)) throw new IllegalStateException("Cannot bind saved War retirement");
			// Retain a scheduler entrance if a native return callback fails and cleanup must retry.
			if (!warBattle.cleanupComplete()) Actor.add(warBattle);
			warBattle.cleanup(warBattle.exitReason() == null
					? WarBattleController.ExitReason.OWNER_REMOVED : warBattle.exitReason());
			if (warBattle.cleanupComplete()) releaseArena(encounter.bossEncounterDefeated());
		} else {
			if (!warBattle.bind(warHost)) throw new IllegalStateException("Cannot bind saved War owner");
			if (warBattle.protectsHero() && (WarCommander.install(Dungeon.hero, warBattle) == null
					|| !WarCommander.placeAtSavedSeats(Dungeon.hero, warBattle)))
				throw new IllegalStateException("Cannot restore saved War spectator seats");
			warBattle.loans().returnIncompatible();
			WarMissileAdapter.resumeReturns(warBattle, this, warCharacters());
			discoverWarAllies();
			WarSituation.install(Dungeon.hero, warBattle);
		}
		warRestorePending = false;
	}

	@Override
	public String tilesTex() {
		String tiles = Dungeon.towerTilesTexForLocation(
				Math.max(1, Dungeon.depth), TowerLevel.BRANCH);
		return tiles == null ? super.tilesTex() : tiles;
	}

	@Override
	public String waterTex() {
		String water = Dungeon.towerWaterTexForLocation(
				Math.max(1, Dungeon.depth), TowerLevel.BRANCH);
		return water == null ? super.waterTex() : water;
	}

	@Override
	public void playLevelMusic() {
		if (locked) {
			Music.INSTANCE.play(battleMusic(), true);
		} else {
			super.playLevelMusic();
		}
	}

	private String battleMusic() {
		String bossId = encounter.selectedBossId();
		HungerKnight.Phase phase = null;
		if (TowerBossGenerator.HUNGER_KNIGHT_ID.equals(bossId) && mobs != null) {
			synchronized (mobs) {
				for (Mob mob : mobs) {
					if (mob instanceof HungerKnight && ownsHungerKnight((HungerKnight) mob)) {
						phase = ((HungerKnight) mob).phase();
						break;
					}
				}
			}
		}
		return TowerBossMusic.musicFor(bossId, phase, warBattle);
	}

	private boolean ownsHungerKnight(HungerKnight boss) {
		return locked && encounter.bossEncounterStarted() && !encounter.bossEncounterDefeated()
				&& TowerBossGenerator.HUNGER_KNIGHT_ID.equals(encounter.selectedBossId())
				&& !boss.standaloneEncounter() && boss.isAlive();
	}

	public void onHungerKnightSecondPhase(HungerKnight boss) {
		if (Dungeon.level != this || mobs == null || !mobs.contains(boss) || !ownsHungerKnight(boss)) return;
		Game.runOnRenderThread(() -> {
			if (isCurrentMusicScene() && ownsHungerKnight(boss) && mobs.contains(boss)) {
				playLevelMusic();
			}
		});
	}

	private boolean isCurrentMusicScene() {
		return Dungeon.level == this && Game.instance != null
				&& Game.scene() instanceof GameScene && !Game.switchingScene();
	}

	@Override
	public void updateLevelMusic(float elapsed) {
		if (!locked) super.updateLevelMusic(elapsed);
	}

	@Override
	protected boolean build() {
		setSize(TowerBossLayout.WIDTH, TowerBossLayout.HEIGHT);
		rooms = new ArrayList<>();
		int[] generated = TowerBossLayout.generateMap();
		System.arraycopy(generated, 0, map, 0, generated.length);

		transitions.add(new LevelTransition(this, TowerBossLayout.ENTRANCE,
				LevelTransition.Type.REGULAR_ENTRANCE,
				Dungeon.depth - 1, TowerLevel.BRANCH, LevelTransition.Type.REGULAR_EXIT));
		transitions.add(new LevelTransition(this, TowerBossLayout.EXIT,
				LevelTransition.Type.REGULAR_EXIT,
				Dungeon.depth + 1, TowerLevel.BRANCH, LevelTransition.Type.REGULAR_ENTRANCE));
		encounter.ensureSelected(Dungeon.seed, Dungeon.depth, Dungeon.branch);
		return true;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	public int mobLimit() {
		return 0;
	}

	@Override
	public int randomRespawnCell(Char ch) {
		if (locked) {
			return randomArenaTeleportCell(ch, true);
		}
		return randomSafeZoneCell(ch);
	}

	@Override
	public int safeArrivalCell(Char ch) {
		int cell = randomSafeZoneCell(ch);
		if (cell != -1) return cell;

		cell = entrance();
		return passable[cell] && Actor.findChar(cell) == null
				&& (ch == null || !Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])
				? cell : -1;
	}

	@Override
	public boolean shouldResetForSafeArrival() {
		return TowerBossLayout.shouldResetForSafeArrival(locked, bossEncounterDefeated());
	}

	@Override
	public void onBeforeSealedResurrectionReset() {
		gentlemanIntroScene = null;
		if (gentlemanElfPrelude != null) gentlemanElfPrelude.reset();
		TowerBossSlashMarks.clearAllFromAll();
		for (Mob mob : new ArrayList<>(mobs)) {
			if (mob instanceof TowerBoss) {
				((TowerBoss) mob).cleanupArena(this);
			}
			if (mob instanceof MeditationBoss && ownsMeditationBoss((MeditationBoss) mob)) {
				((MeditationBoss) mob).abortEncounter();
				discardMeditationActor(mob);
				meditationOwnerId = -1;
			}
		}
		HungerKnight.cleanupOrphanedEffects(Dungeon.hero);
	}

	private int randomSafeZoneCell(Char ch) {
		for (int attempts = 0; attempts < 20; attempts++) {
			int x = Random.Int(13, 16);
			int y = Random.Int(31, 34);
			int cell = TowerBossLayout.cell(x, y);
			if (passable[cell] && Actor.findChar(cell) == null
					&& (ch == null || !Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])) {
				return cell;
			}
		}
		return -1;
	}

	@Override
	public int randomDestination(Char ch) {
		if (locked) {
			return randomArenaTeleportCell(ch, false);
		}
		return super.randomDestination(ch);
	}

	private int randomArenaTeleportCell(Char ch, boolean requireEmpty) {
		ArrayList<Integer> candidates = new ArrayList<>();
		boolean large = ch != null && Char.hasProp(ch, Char.Property.LARGE);
		for (int cell = 0; cell < length(); cell++) {
			if (isWarSpectatorCell(cell)) continue;
			if (TowerBossLayout.isLegalTeleportDestination(cell, passable[cell], openSpace[cell],
					large, requireEmpty && Actor.findChar(cell) != null)) {
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	public boolean isBossTeleportPositionAllowed(int pos) {
		return TowerBossLayout.isArenaCell(pos);
	}

	public boolean isBossArenaCell(int cell) {
		return TowerBossLayout.isArenaCell(cell);
	}

	public boolean isDestructibleBossCover(int cell) {
		return cell >= 0 && cell < length()
				&& TowerBossLayout.isArenaCell(cell)
				&& !TowerBossLayout.isProtectedCell(cell)
				&& TowerBossLayout.isDestructibleTerrain(map[cell])
				&& (pestilenceArena == null
				|| pestilenceArena.purifierCell() != cell);
	}

	public boolean destroyBossCover(int cell) {
		if (!isDestructibleBossCover(cell)) return false;
		destroy(cell);
		GameScene.updateMap(cell);
		Dungeon.observe();
		return map[cell] == Terrain.EMBERS;
	}

	@Override
	public void occupyCell(Char ch) {
		boolean hero = ch == Dungeon.hero;
		boolean encounterBegun = encounter.bossEncounterStarted()
				|| encounter.bossEncounterDefeated()
				|| pestilenceArena != null && pestilenceArena.preludeStarted()
				|| gentlemanElfPrelude != null && gentlemanElfPrelude.started();
		if (TowerBossLayout.shouldBeginPrelude(encounterBegun, hero, ch.pos)) {
			beginEncounterPrelude();
		}
		super.occupyCell(ch);
		if (hero && pestilenceArena != null && !encounter.bossEncounterDefeated()) {
			handlePurifierEntry((Hero) ch);
		}
	}

	private void beginEncounterPrelude() {
		encounter.ensureSelected(Dungeon.seed, Dungeon.depth, Dungeon.branch);
		if (TowerBossGenerator.GENTLEMAN_ELF_ID.equals(encounter.selectedBossId())) {
			beginGentlemanElfPrelude();
			return;
		}
		if (!TowerBossGenerator.PESTILENCE_KNIGHT_ID.equals(encounter.selectedBossId())) {
			startEncounter();
			return;
		}
		int bossCell = selectBossSpawnCell();
		reservedBossSpawnCell = bossCell;
		if (pestilenceArena == null) pestilenceArena = new PestilenceArenaController();
		if (!pestilenceArena.beginPrelude(this, bossCell)) {
			startEncounter();
			return;
		}
		seal();
		Statistics.qualifiedForBossChallengeBadge = true;
	}

	private void beginGentlemanElfPrelude() {
		if (gentlemanElfPrelude == null) gentlemanElfPrelude = new GentlemanElfPrelude();
		if (!gentlemanElfPrelude.started()) {
			reservedBossSpawnCell = selectBossSpawnCell();
			gentlemanElfPrelude.begin(reservedBossSpawnCell);
			seal();
			Statistics.qualifiedForBossChallengeBadge = true;
		}
		continueGentlemanElfPrelude();
	}

	private void continueGentlemanElfPrelude() {
		if (gentlemanElfPrelude == null) return;
		GentlemanElfPrelude.Action action = gentlemanElfPrelude.nextAction(
				encounter.bossEncounterStarted());
		if (action == GentlemanElfPrelude.Action.SHOW_WINDOW) {
			requestGentlemanIntroWindow();
		} else if (action == GentlemanElfPrelude.Action.START_ENCOUNTER) {
			reservedBossSpawnCell = gentlemanElfPrelude.spawnCell();
			startEncounter();
		}
	}

	private void requestGentlemanIntroWindow() {
		GentlemanElfPrelude prelude = gentlemanElfPrelude;
		Scene owner = Game.scene();
		if (!(owner instanceof GameScene) || gentlemanIntroScene == owner || !gentlemanIntroPending(prelude)) {
			return;
		}
		// A new scene can display a pending prelude even if the old post was discarded.
		gentlemanIntroScene = owner;
		GameScene.showOnRenderThread(() -> {
			if (gentlemanIntroScene != owner || Game.scene() != owner
					|| Dungeon.level != TowerBossLevel.this || !gentlemanIntroPending(prelude)) {
				return null;
			}
			return new WndOptions(new GentlemanElfSprite(),
					Messages.get(GentlemanElf.class, "intro_title"),
					Messages.get(GentlemanElf.class, "intro_text"),
					Messages.get(GentlemanElf.class, "drink"),
					Messages.get(GentlemanElf.class, "refuse")) {
				{
					optionControlId(0, "selection.gentleman.intro.drink");
					optionControlId(1, "selection.gentleman.intro.refuse");
				}

				@Override
				protected boolean optionCurrent(int index) {
					return Dungeon.level == TowerBossLevel.this && gentlemanIntroScene == owner
							&& Game.scene() == owner && gentlemanIntroPending(prelude);
				}

				@Override
				protected void onSelect(int index) {
					resolveGentlemanIntro(index == 0);
					gentlemanIntroScene = null;
				}

				@Override
				public void onBackPressed() {
				}
			};
		});
	}

	private boolean gentlemanIntroPending(GentlemanElfPrelude prelude) {
		return prelude != null && gentlemanElfPrelude == prelude
				&& prelude.nextAction(encounter.bossEncounterStarted()) == GentlemanElfPrelude.Action.SHOW_WINDOW;
	}

	private void resolveGentlemanIntro(boolean drink) {
		if (gentlemanElfPrelude == null || !gentlemanElfPrelude.resolve(drink)) return;
		GentlemanElf restoredBoss = findGentlemanElf();
		if (restoredBoss != null) {
			restoredBoss.resolveIntro(drink);
			restoredBoss.yell(Messages.get(restoredBoss, drink ? "drink_reply" : "refuse_reply"));
			return;
		}
		continueGentlemanElfPrelude();
	}

	private GentlemanElf findGentlemanElf() {
		for (Mob mob : mobs) {
			if (mob instanceof GentlemanElf && mob.isAlive()) return (GentlemanElf) mob;
		}
		return null;
	}

	private void handlePurifierEntry(Hero hero) {
		PestilenceArenaController.ActivationResult result = pestilenceArena.onHeroEntered(
				this, hero, encounter.bossEncounterStarted());
		if (result == PestilenceArenaController.ActivationResult.START_BOSS) {
			startEncounter();
		} else if (result == PestilenceArenaController.ActivationResult.DAMAGE_BOSS) {
			for (Mob mob : mobs) {
				if (mob instanceof PestilenceKnight && mob.isAlive()) {
					((PestilenceKnight) mob).purifierDamage(
							PestilenceArenaController.PURIFIER_BOSS_DAMAGE, pestilenceArena);
					break;
				}
			}
		}
	}

	protected void startEncounter() {
		encounter.ensureSelected(Dungeon.seed, Dungeon.depth, Dungeon.branch);
		if (TowerBossGenerator.PESTILENCE_KNIGHT_ID.equals(encounter.selectedBossId())
				&& pestilenceArena != null) {
			pestilenceArena.clearPreludeVisual(this);
		}
		try {
			encounter.start(encounterHost());
		} catch (TowerBossEncounter.ArenaUnavailable unavailable) {
			if (TowerBossGenerator.MEDITATION_ID.equals(encounter.selectedBossId())) {
				if (unavailable.getCause() != null) Game.reportException(unavailable.getCause());
				GLog.w(Messages.get(MeditationBoss.class, "deploy_blocked"));
				return;
			}
			if (!TowerBossGenerator.WAR_KNIGHT_ID.equals(encounter.selectedBossId())) throw unavailable;
			WndWarCommand.warnDeploymentBlocked(warBattle == null
					? WarBattleController.DeploymentFailure.GENERAL : warBattle.deploymentFailure());
			return;
		}
		Statistics.qualifiedForBossChallengeBadge = true;
	}

	public void onPaleMiasmaClearedExternally(int removedVolume) {
		if (PestilenceArenaController.shouldStartFromExternalPaleClear(
				pestilenceArena != null && pestilenceArena.preludeStarted(),
				encounter.bossEncounterStarted(), encounter.bossEncounterDefeated(),
				purifierClearingMiasma, removedVolume)) {
			startEncounter();
		}
	}

	public void onPestilencePreludeMistClearedExternally(int removedVolume) {
		if (PestilenceArenaController.shouldStartFromExternalPaleClear(
				pestilenceArena != null && pestilenceArena.preludeStarted(),
				encounter.bossEncounterStarted(), encounter.bossEncounterDefeated(),
				purifierClearingMiasma, removedVolume)) {
			startEncounter();
		}
	}

	void beginPurifierMiasmaClear() {
		purifierClearingMiasma = true;
	}

	void endPurifierMiasmaClear() {
		purifierClearingMiasma = false;
	}

	protected TowerBoss createSelectedBoss() {
		return TowerBossGenerator.create(encounter.selectedBossId());
	}

	protected void launchBoss(TowerBoss boss) {
		if (boss == warBoss) {
			launchWarBoss();
			return;
		}
		if (boss instanceof GentlemanElf && gentlemanElfPrelude != null
				&& gentlemanElfPrelude.resolved()) {
			GentlemanElf gentleman = (GentlemanElf) boss;
			gentleman.resolveIntro(gentlemanElfPrelude.drink());
		}
		boss.aggro(Dungeon.hero);
		GameScene.add(boss, 1f);
		// Bind only after GameScene has inserted the boss into Dungeon.level.mobs.
		// BossHealthBar.update() clears assignments that are not present in the level.
		BossHealthBar.assignBoss(boss);
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero)
				((com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose.GhostHero) mob).sayBoss();
		}
		if (boss instanceof GentlemanElf && gentlemanElfArena != null) {
			Actor.add(gentlemanElfArena);
			GentlemanElf gentleman = (GentlemanElf) boss;
			gentleman.beginEncounter(Dungeon.hero);
			if (gentlemanElfPrelude != null) {
				gentleman.yell(Messages.get(gentleman,
						gentlemanElfPrelude.drink() ? "drink_reply" : "refuse_reply"));
			}
		}
	}

	public GentlemanElfArena prepareGentlemanElfArena(final GentlemanElf boss) {
		gentlemanElfArena = new GentlemanElfArena(gentlemanElfHost(boss));
		return gentlemanElfArena;
	}

	private GentlemanElfArena.Host gentlemanElfHost(final GentlemanElf boss) {
		return new GentlemanElfArena.Host() {
			@Override public GentlemanElf boss() { return boss; }
			@Override public Iterable<Char> characters() { return Actor.chars(); }
			@Override public Actor actorById(int id) {
				if (boss.id() == id) return boss;
				if (Dungeon.hero != null && Dungeon.hero.id() == id) return Dungeon.hero;
				// Damage previews run on the render thread while actors may add or remove mobs.
				for (Mob mob : mobs.toArray(new Mob[0])) if (mob.id() == id) return mob;
				return Actor.findById(id);
			}
			@Override public void warnBanquet(int turnsUntilResolution) {
				TargetedCell.clear(gentlemanElfArena);
				if (boss.sprite != null) boss.yell(Messages.get(boss, "banquet"));
				if (boss.sprite != null && boss.sprite.parent != null) {
					for (int cell = 0; cell < length(); cell++) {
						if (passable[cell] && TowerBossLayout.isArenaCell(cell)) {
							boss.sprite.parent.addToBack(new TargetedCell(cell, 0x7560C9,
									Math.max(1, turnsUntilResolution) * Actor.TICK).ownedBy(gentlemanElfArena));
						}
					}
				}
			}
			@Override public void resolveBanquet(Iterable<Char> targets) {
				TargetedCell.clear(gentlemanElfArena);
				for (Char target : targets) boss.markBanquetHit(target);
			}
			@Override public boolean respawnCup() {
				if (gentlemanElfArena == null || gentlemanElfArena.cupId() >= 0) return false;
				for (Char character : Actor.chars()) {
					if (character == boss || character instanceof GentlemanElfIllusion
							|| character instanceof ElfWineCup) continue;
					if (character.buff(Exhilaration.class) != null) Drunkenness.affect(character);
				}
				ElfWineCup cup = new ElfWineCup();
				cup.listener(gentlemanElfArena);
				int cell = selectGentlemanCupCell(boss);
				if (cell < 0) return false;
				cup.pos = cell;
				GameScene.add(cup, 1f);
				gentlemanElfArena.cupId(cup.id());
				GLog.n(Messages.get(boss, "cup_spawn"));
				Splash.at(cell, 0x55CC66, 12);
				return true;
			}
			@Override public void onCupDestroyed(Char lastHit) { boss.onArenaCupDestroyed(lastHit); }
			@Override public void showTrueBodyHint() {
				if (Dungeon.hero != null && Dungeon.hero.buff(Drunkenness.class) != null) {
					Splash.at(boss.pos, 0x4B8C50, 1);
				}
			}
			@Override public void spawnIllusions() {
				ArrayList<Integer> positions = new ArrayList<>();
				positions.add(boss.pos);
				for (int i = 0; i < 2; i++) {
					int cell = selectGentlemanDerivedCell(boss.pos, positions);
					if (cell < 0) break;
					positions.add(cell);
				}
				Random.shuffle(positions);
				int shuffledBossCell = positions.remove(0);
				if (shuffledBossCell != boss.pos && boss.sprite != null) {
					ScrollOfTeleportation.appear(boss, shuffledBossCell);
				}
				ArrayList<Integer> ids = new ArrayList<>();
				for (int cell : positions) {
					GentlemanElfIllusion illusion = new GentlemanElfIllusion(boss);
					illusion.pos = cell;
					GameScene.add(illusion, 1f);
					ids.add(illusion.id());
					Splash.at(cell, 0x55CC66, 8);
				}
				int[] values = new int[ids.size()];
				for (int i = 0; i < ids.size(); i++) values[i] = ids.get(i);
				gentlemanElfArena.illusionIds(values);
				boss.syncActiveIllusions(values.length);
			}
		};
	}

	private int selectGentlemanCupCell(GentlemanElf boss) {
		ArrayList<Integer> preferred = new ArrayList<>();
		ArrayList<Integer> fallback = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (!isValidGentlemanDerivedCell(cell) || Actor.findChar(cell) != null) continue;
			fallback.add(cell);
			if (Dungeon.hero != null && distance(cell, Dungeon.hero.pos) >= 3
					&& distance(cell, boss.pos) >= 3) {
				preferred.add(cell);
			}
		}
		return TowerBossLayout.selectRandomGentlemanCupCell(preferred, fallback);
	}

	private int selectGentlemanDerivedCell(int center, ArrayList<Integer> used) {
		int best = -1;
		int bestDistance = Integer.MAX_VALUE;
		for (int cell = 0; cell < length(); cell++) {
			if (!isValidGentlemanDerivedCell(cell) || Actor.findChar(cell) != null || used.contains(cell)) continue;
			int d = distance(center, cell);
			if (d < bestDistance || d == bestDistance && (best < 0 || cell < best)) {
				best = cell;
				bestDistance = d;
			}
		}
		return best;
	}

	private boolean isValidGentlemanDerivedCell(int cell) {
		return cell >= 0 && cell < length() && passable[cell] && !solid[cell]
				&& TowerBossLayout.isArenaCell(cell) && !TowerBossLayout.isProtectedCell(cell)
				&& cell != entrance() && cell != exit();
	}

	protected int selectBossSpawnCell() {
		if (pestilenceArena != null && pestilenceArena.preludeStarted()
				&& pestilenceArena.bossCell() >= 0) {
			return pestilenceArena.bossCell();
		}
		boolean gentlemanElf = TowerBossGenerator.GENTLEMAN_ELF_ID.equals(encounter.selectedBossId());
		for (int attempts = 0; attempts < 200; attempts++) {
			int cell = TowerBossLayout.cell(Random.Int(6, 23), Random.Int(7, 16));
			if (passable[cell] && Actor.findChar(cell) == null
					&& (!gentlemanElf || isGentlemanElfSpawnCell(cell))) {
				return cell;
			}
		}
		if (gentlemanElf) {
			for (int cell = 0; cell < length(); cell++) {
				if (isGentlemanElfSpawnCell(cell) && Actor.findChar(cell) == null) return cell;
			}
		}
		return TowerBossLayout.cell(14, 10);
	}

	private boolean isGentlemanElfSpawnCell(int cell) {
		return cell >= 0 && cell < length() && passable[cell]
				&& TowerBossLayout.isGentlemanElfSpawnTerrainAllowed(map[cell]);
	}

	public void onTowerBossDefeated(TowerBoss boss) {
		if (boss instanceof MeditationBoss && !ownsMeditationBoss((MeditationBoss) boss)) return;
		if (boss != null) TowerBossSlashMarks.clearOwnerFromAll(boss.id());
		encounter.onBossDefeated(boss, encounterHost());
	}

	public boolean ownsMeditationBoss(MeditationBoss boss) {
		return boss != null && !boss.standaloneEncounter() && meditationOwnerId >= 0
				&& boss.id() == meditationOwnerId && Dungeon.level == this
				&& TowerBossGenerator.MEDITATION_ID.equals(encounter.selectedBossId())
				&& encounter.bossEncounterStarted() && !encounter.bossEncounterDefeated();
	}

	private MeditationBoss activeMeditationBoss() {
		if (meditationOwnerId < 0) return null;
		for (Mob mob : mobs) {
			if (mob instanceof MeditationBoss && ownsMeditationBoss((MeditationBoss) mob)) return (MeditationBoss) mob;
		}
		return null;
	}

	public boolean ownsWarBoss(WarKnight boss) {
		return boss != null && warBoss == boss && warBattle == boss.controller() && mobs.contains(boss)
				&& encounter.bossEncounterStarted() && !encounter.bossEncounterDefeated();
	}

	public boolean preparePestilenceArena(int bossCell) {
		if (pestilenceArena == null) pestilenceArena = new PestilenceArenaController();
		return pestilenceArena.prepare(this, bossCell);
	}

	public PestilenceArenaController pestilenceArenaController() {
		return pestilenceArena;
	}

	@Override
	public void onHeroTurnStarted(Hero hero) {
		super.onHeroTurnStarted(hero);
		if (warBattle != null && hero == Dungeon.hero) warBattle.refreshLastStandWarnings();
		if (hero != null && encounter.bossEncounterDefeated()
				&& TowerBossGenerator.HUNGER_KNIGHT_ID.equals(encounter.selectedBossId())) {
			HungerKnight.cleanupOrphanedEffects(hero);
		}
		if (gentlemanElfPrelude != null && !encounter.bossEncounterDefeated()) {
			continueGentlemanElfPrelude();
		}
		if (pestilenceArena != null && !encounter.bossEncounterDefeated()) {
			pestilenceArena.onHeroTurnStarted(hero);
		}
	}

	@Override
	public void onHeroWaited(Hero hero) {
		if (pestilenceArena != null && !encounter.bossEncounterDefeated()) {
			pestilenceArena.onHeroWaited(hero);
		}
	}

	@Override
	public void onHeroConsumableUsed(Hero hero, Item item) {
		super.onHeroConsumableUsed(hero, item);
		if (pestilenceArena != null && !encounter.bossEncounterDefeated()) {
			pestilenceArena.onHeroConsumableUsed(hero, item);
		}
	}

	public String selectedBossId() {
		return encounter.selectedBossId();
	}

	public void retainBossSelection(TowerBossLevel previous) {
		encounter.retainSelection(previous.encounter);
	}

	boolean bossEncounterStarted() {
		return encounter.bossEncounterStarted();
	}

	public boolean bossEncounterDefeated() {
		return encounter.bossEncounterDefeated();
	}

	public boolean isActiveTowerBoss(String bossId) {
		if (!encounter.bossEncounterStarted() || encounter.bossEncounterDefeated()
				|| !bossId.equals(encounter.selectedBossId())) {
			return false;
		}
		for (Mob mob : mobs) {
			if (mob instanceof TowerBoss && !((TowerBoss) mob).standaloneEncounter() && mob.isAlive()
					&& bossId.equals(((TowerBoss) mob).towerBossId())) {
				return true;
			}
		}
		return false;
	}

	public String activeBossIdForDeath() {
		String selectedBossId = encounter.selectedBossId();
		if (!encounter.bossEncounterStarted() || encounter.bossEncounterDefeated()
				|| selectedBossId == null) {
			return null;
		}
		for (Mob mob : mobs) {
			if (mob instanceof TowerBoss && !((TowerBoss) mob).standaloneEncounter() && mob.isAlive()
					&& selectedBossId.equals(((TowerBoss) mob).towerBossId())) {
				return selectedBossId;
			}
		}
		return null;
	}

	private TowerBossEncounter.Host encounterHost() {
		return new TowerBossEncounter.Host() {
			@Override
			public TowerBoss createBoss(String id) {
				if (warEntryFailed) throw new IllegalStateException("War entry has already failed after publication");
				if (warBoss != null) return warBoss;
				TowerBoss boss = createSelectedBoss();
				if (boss instanceof WarKnight) stageWarBoss((WarKnight) boss);
				return boss;
			}

			@Override
			public int selectBossSpawnCell() {
				if (TowerBossGenerator.MEDITATION_ID.equals(encounter.selectedBossId())) {
					long seed = TowerBossGenerator.mix64(Dungeon.seed ^ ((long) Dungeon.depth << 32)
							^ Dungeon.branch ^ 0x4D45444954415445L);
					meditationDeployment = MeditationDeployment.plan(TowerBossLevel.this, Dungeon.hero, seed);
					return meditationDeployment == null ? -1 : meditationDeployment.bossCell;
				}
				if (warBoss != null) {
					warDeployment = planWarEntry();
					reservedBossSpawnCell = warDeployment == null ? -1 : warDeployment.preparation().bossCell;
					return reservedBossSpawnCell;
				}
				if (gentlemanElfPrelude == null || !gentlemanElfPrelude.started()
						|| gentlemanElfPrelude.spawnCell() < 0) {
					reservedBossSpawnCell = TowerBossLevel.this.selectBossSpawnCell();
				} else {
					reservedBossSpawnCell = gentlemanElfPrelude.spawnCell();
				}
				return reservedBossSpawnCell;
			}

			@Override
			public boolean prepareArena(TowerBoss boss, int spawnCell) {
				if (boss instanceof MeditationBoss) return meditationDeployment != null;
				return boss.prepareArena(TowerBossLevel.this, spawnCell);
			}

			@Override
			public void sealArena() {
				if (meditationDeployment == null) seal();
			}

			@Override
			public void launchBoss(TowerBoss boss) {
				if (boss instanceof MeditationBoss) publishMeditation((MeditationBoss) boss);
				else TowerBossLevel.this.launchBoss(boss);
			}

			@Override
			public void cleanupArena(TowerBoss boss) {
				boss.cleanupArena(TowerBossLevel.this);
			}

			@Override
			public void unsealArena() {
				unseal();
			}
		};
	}

	private void publishMeditation(MeditationBoss boss) {
		MeditationDeployment plan = meditationDeployment;
		Mob[] guards = new Mob[3];
		int[] oldTerrain = new int[plan.clear.size()];
		for (int i = 0; i < oldTerrain.length; i++) oldTerrain[i] = map[plan.clear.get(i)];
		int oldPosition = plan.displaced == null ? -1 : plan.displaced.pos;
		try {
			meditationOwnerId = boss.id();
			for (int cell : plan.clear) {
				set(cell, Terrain.EMPTY, this);
				GameScene.updateMap(cell);
			}
			if (plan.displaced != null) placeMeditationOccupant(plan.displaced, plan.destination);
			seal();
			launchBoss(boss);
			guards[0] = new EnticedGnollTrickster();
			guards[1] = new EnticedRipperDemon();
			guards[2] = new EnticedSpinner();
			for (int i = 0; i < guards.length; i++) {
				guards[i].pos = plan.guardCells[i];
				guards[i].aggro(Dungeon.hero);
				GameScene.add(guards[i], 1f);
			}
			boss.beginEncounter(guards);
		} catch (RuntimeException failure) {
			boss.abortEncounter();
			for (Mob guard : guards) if (guard != null) discardMeditationActor(guard);
			discardMeditationActor(boss);
			if (plan.displaced != null) placeMeditationOccupant(plan.displaced, oldPosition);
			for (int i = 0; i < oldTerrain.length; i++) {
				int cell = plan.clear.get(i);
				set(cell, oldTerrain[i], this);
				GameScene.updateMap(cell);
			}
			meditationOwnerId = -1;
			releaseArena(false);
			throw new TowerBossEncounter.ArenaUnavailable(MeditationBoss.ID, failure);
		} finally {
			meditationDeployment = null;
		}
	}

	private static void placeMeditationOccupant(Char ch, int position) {
		ch.pos = position;
		if (ch.sprite != null) ch.sprite.place(position);
	}

	private void discardMeditationActor(Mob mob) {
		if (mob instanceof MeditationBoss) BossHealthBar.assignBoss(null);
		mobs.remove(mob);
		Actor.remove(mob);
		if (mob.sprite != null) mob.sprite.killAndErase();
	}

	@Override
	public void seal() {
		if (!locked) {
			if (warBoss != null && !WarDeploymentPlanning.stillValid(this, Dungeon.hero, warBoss, warDeployment))
				throw new IllegalStateException("War deployment changed before sealing");
			super.seal();
			if (meditationDeployment == null) relocateSafeZoneCreatures(reservedBossSpawnCell);
			set(TowerBossLayout.SAFE_GATE, Terrain.WALL, this);
			GameScene.updateMap(TowerBossLayout.SAFE_GATE);
			Dungeon.observe();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (isCurrentMusicScene() && locked) playLevelMusic();
				}
			});
		}
	}

	void relocateSafeZoneCreatures(int reservedCell) {
		if (warBoss != null) return; // Opening cleanup also covers the rooms beyond the arena.
		for (Mob mob : new ArrayList<>(mobs)) {
			if (!TowerBossLayout.shouldRelocateCreature(mob.pos)) {
				continue;
			}
			int destination = randomEncounterCreatureCell(mob, reservedCell);
			if (destination != -1) {
				teleportEncounterCreature(mob, destination);
			}
		}
	}

	private int randomEncounterCreatureCell(Mob creature, int reservedCell) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (!TowerBossLayout.isLegalCreatureDestination(cell, passable[cell], openSpace[cell],
					Char.hasProp(creature, Char.Property.LARGE), reservedCell,
					Actor.findChar(cell) != null)) {
				continue;
			}
			candidates.add(cell);
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	protected void teleportEncounterCreature(Mob creature, int destination) {
		ScrollOfTeleportation.appear(creature, destination);
	}

	private void stageWarBoss(WarKnight boss) {
		warBoss = boss;
		warBattle = new WarBattleController();
		float chance = (Dungeon.hero != null && Dungeon.hero.randomMode ? .2f : 1 / 50f)
				* RatSkull.exoticChanceMultiplier();
		WarShadowTemplates templates = new WarShadowTemplates(chance);
		java.util.Random source = new java.util.Random(Dungeon.seed ^ (0x6A09E667F3BCC909L * Dungeon.depth)
				^ (0x3C6EF372FE94F82BL * Dungeon.branch));
		for (int wave = 1; wave <= 3; wave++) warWaves.add(templates.planWave(wave, source));
		if (!warBattle.bind(warHost)) throw new IllegalStateException("Cannot bind staged War encounter");
	}

	private WarDeploymentPlan planWarEntry() {
		warBattle.deploymentFailure(WarBattleController.DeploymentFailure.GENERAL);
		return WarDeploymentPlanning.preflight(this, Dungeon.hero, warBoss,
				warBattle.ownerId(), warBattle.encounterToken(), TowerBossLayout.arenaBounds(), warWaves,
				warBattle::deploymentFailure);
	}

	private void applyWarDeploymentCleanup(WarDeploymentPlan plan) {
		Blob web = blobs.get(Web.class);
		for (int cell : plan.webCells) web.clear(cell);
		Blob smoke = blobs.get(SmokeScreen.class);
		for (int cell : plan.smokeCells) smoke.clear(cell);
		for (Map.Entry<Integer, Integer> edit : plan.terrainChanges.entrySet()) {
			int cell = edit.getKey();
			if (map[cell] != edit.getValue()) set(cell, edit.getValue(), this);
		}
		if (!plan.webCells.isEmpty() || !plan.terrainChanges.isEmpty()) buildFlagMaps();
		for (int cell : plan.terrainChanges.keySet()) GameScene.updateMap(cell);
	}

	private boolean isWarSpectatorCell(int cell) {
		if (warBattle == null || !warBattle.protectsHero()) return false;
		for (int seat : warBattle.spectatorCells()) if (seat == cell) return true;
		return false;
	}

	private boolean warContext(WarBattleController battle, Hero hero) {
		return battle == warBattle && Dungeon.level == this && Dungeon.hero == hero && hero != null && hero.isAlive()
				&& battle.liveOwner() == warBoss && battle.phase() != WarBattleRules.Phase.FINISHED;
	}

	private void requireWarContext(WarBattleController battle, Hero hero) {
		if (!warContext(battle, hero)) throw new IllegalStateException("War callback changed encounter context");
	}

	private void launchWarBoss() {
		Hero hero = Dungeon.hero;
		try {
			GameScene.add(warBoss);
			if (!warBattle.begin()) throw new IllegalStateException("Unable to begin accepted War encounter");
			for (Mob mob : mobs.toArray(new Mob[0])) if (mob instanceof PrimordialHero && warBattle.controls((PrimordialHero) mob)) {
				requireWarContext(warBattle, hero);
				((PrimordialHero) mob).onDeployed(warBattle);
			}
			requireWarContext(warBattle, hero);
			BossHealthBar.assignBoss(warBoss);
			commitWarEntryChargeClear(hero);
		} catch (RuntimeException | Error failure) {
			warEntryFailed = true;
			try {
				if (Dungeon.level == this) {
					warBattle.cleanup(WarBattleController.ExitReason.ABORTED_PREPARATION);
					warBoss.destroyWithoutRewards();
				}
			} catch (RuntimeException | Error cleanup) { if (cleanup != failure) failure.addSuppressed(cleanup); }
			throw failure;
		}
		discoverWarAllies();
	}

	private void discoverWarAllies() {
		for (Mob mob : mobs.toArray(new Mob[0])) {
			if (mob instanceof PrimordialHero && !Bestiary.isSeen(mob.getClass())
					&& warBattle.controls((PrimordialHero) mob)) {
				Bestiary.setSeen(mob.getClass());
			}
		}
	}

	private void commitWarEntryChargeClear(Hero hero) {
		if (warResourcesCleared) return;
		WarVictory.clearEntryCharges(hero);
		warResourcesCleared = true;
	}

	private List<Char> warCharacters() {
		List<Char> roots = new ArrayList<>(mobs);
		if (Dungeon.hero != null) roots.add(Dungeon.hero);
		Char held = Stasis.getStasisAlly();
		if (held != null) roots.add(held);
		GhoulLifeLink.TeardownPlan closure = GhoulLifeLink.planTeardown(this, roots, mob -> false);
		if (closure == null) throw new IllegalStateException("Invalid retained War source graph");
		return closure.snapshotCharacters();
	}

	private void clearOldWarUnits(WarBattleController battle, Hero hero) {
		GhoulLifeLink.TeardownPlan deaths = GhoulLifeLink.planTeardown(this, WarBattlefield.openingRoots(this), mob -> mob != warBoss);
		if (deaths == null) throw new IllegalStateException("Cannot plan original-unit entry deaths");
		List<Char> original = deaths.snapshotCharacters();
		if (!deaths.commitEntryDeaths(() -> warContext(battle, hero)))
			throw new IllegalStateException("Original retained unit refused entry death");
		for (Char character : original) if (character instanceof Mob && character != warBoss) {
			requireWarContext(battle, hero);
			Mob mob = (Mob) character;
			if (Stasis.getStasisAlly() == mob) Stasis.discardHeldAlly(mob);
			if (mob.isAlive() || mobs.contains(mob)) mob.die(GhoulLifeLink.EntryDeathCause.ARENA_ENTRY);
			requireWarContext(battle, hero);
			if (mob.isAlive() || mobs.contains(mob) || Actor.chars().contains(mob)) mob.destroyWithoutRewards();
		}
		// Death can create a replacement or schedule a reboot. Neither belongs in the new battle.
		for (int pass = 0; pass < 8; pass++) {
			requireWarContext(battle, hero);
			for (SweeperReboot reboot : sweeperReboots.toArray(new SweeperReboot[0])) reboot.cancel();
			java.util.Set<Char> roots = WarBattlefield.openingRoots(this);
			if (roots.stream().noneMatch(ch -> ch instanceof Mob && ch != warBoss)) return;
			GhoulLifeLink.TeardownPlan leftovers = GhoulLifeLink.planTeardown(this, roots, mob -> mob != warBoss);
			if (leftovers == null || !leftovers.commit()) break;
			for (Char ch : roots) if (ch instanceof Mob && ch != warBoss) {
				requireWarContext(battle, hero);
				if (Stasis.getStasisAlly() == ch) Stasis.discardHeldAlly((Mob) ch);
				((Mob) ch).destroyWithoutRewards();
			}
		}
		throw new IllegalStateException("Opening cleanup left non-battle units");
	}

	private void requireWarBirthCell(int cell, Mob unit) {
		if (!isWarBirthCellAvailable(cell, unit))
			throw new IllegalStateException("Accepted War birth cell changed");
	}

	boolean isWarBirthCellAvailable(int cell, Mob unit) {
		return cell >= 0 && cell < length() && passable[cell] && !solid[cell] && !pit[cell]
				&& Actor.findChar(cell) == null && findMob(cell) == null
				&& (Dungeon.hero == null || Dungeon.hero.pos != cell)
				&& (unit == null || !Char.hasProp(unit, Char.Property.LARGE) || openSpace[cell]);
	}

	void trySummonDuelShadow(WarBattleController battle, Hero hero, int pool) {
		if (!warContext(battle, hero)
				|| !battle.acceptsCallback(battle.encounterToken(), WarBattleRules.Phase.DUEL)
				|| pool < 0 || pool >= warWaves.size()) return;
		WarShadowTemplates.WavePlan plan = warWaves.get(pool);
		Mob shadow = plan.materialize(Random.Int(plan.slots().size()), battle.ownerId(), battle.encounterToken());
		ArrayList<Integer> cells = new ArrayList<>();
		for (int cell = 0; cell < length(); cell++) {
			if (isBossArenaCell(cell) && isWarBirthCellAvailable(cell, shadow)) cells.add(cell);
		}
		if (cells.isEmpty() || !warContext(battle, hero)
				|| !battle.acceptsCallback(battle.encounterToken(), WarBattleRules.Phase.DUEL)) return;
		shadow.HP = shadow.HT = 100;
		shadow.pos = Random.element(cells);
		GameScene.add(shadow);
		WarReinforcements.showSummon(shadow);
	}

	private final class WarArenaHost implements WarBattleController.Host {
		@Override public int ownerId() { return warBattle.ownerId() == 0 ? warBoss.id() : warBattle.ownerId(); }
		@Override public WarKnight owner() { return warBoss; }
		@Override public String encounterToken() { return warBattle.encounterToken(); }
		@Override public TowerBossLevel level() { return TowerBossLevel.this; }
		@Override public WarBattleController.Preparation preflight(TowerBossLevel level, WarKnight owner) {
			if (level != TowerBossLevel.this || owner != warBoss) return null;
			if (!WarDeploymentPlanning.stillValid(level, Dungeon.hero, owner, warDeployment)) return null;
			return warDeployment.preparation();
		}
		@Override public boolean preflightWave(WarBattleController battle, int wave) {
			if (battle != warBattle || wave < 1 || wave > warWaves.size()) return false;
			WarDeploymentPlan plan = WarDeploymentPlanning.planWaveDeployment(TowerBossLevel.this, Dungeon.hero,
					warBoss, TowerBossLayout.arenaBounds(), battle.spectatorCells(), warWaves.get(wave - 1),
					battle::deploymentFailure);
			if (!WarDeploymentPlanning.stillValid(TowerBossLevel.this, Dungeon.hero, warBoss, plan)) return false;
			warDeployment = plan;
			return true;
		}
		@Override public void enterPreparation(WarBattleController battle) {
			Hero hero = Dungeon.hero; requireWarContext(battle, hero);
			clearOldWarUnits(battle, hero);
			WarBattlefield.clearOpeningBlobs(TowerBossLevel.this);
			if (!WarDeploymentPlanning.stillValidAfterOpeningCleanup(TowerBossLevel.this, hero, warBoss, warDeployment))
				throw new IllegalStateException("War deployment changed during original-unit deaths");
			applyWarDeploymentCleanup(warDeployment);
			if (!WarDeploymentPlanning.stillValidAfterLocalCleanup(TowerBossLevel.this, hero, warBoss, warDeployment))
				throw new IllegalStateException("War opening cleanup did not produce accepted deployment");
			if (WarCommander.install(hero, battle) == null || !WarCommander.placeAtSavedSeats(hero, battle))
				throw new IllegalStateException("Cannot install accepted War spectator seats");
			PrimordialHero[] units = {new PrimordialWarrior(), new PrimordialMage(), new PrimordialRogue(), new PrimordialHuntress()};
			int[] cells = warDeployment.primordialCells();
			for (int i = 0; i < units.length; i++) {
				requireWarContext(battle, hero); requireWarBirthCell(cells[i], units[i]);
				units[i].pos = cells[i];
				if (WarOwned.install(units[i], battle.ownerId(), battle.encounterToken(), 0, WarOwned.Role.PRIMORDIAL) == null)
					throw new IllegalStateException("Cannot mark original War hero");
				GameScene.add(units[i]);
			}
			requireWarContext(battle, hero);
			WarSituation.install(hero, battle);
			Dungeon.observe();
			GLog.w(Messages.get(TowerBossLevel.class, "war_prepare"));
		}
		@Override public void enterCommand(WarBattleController battle) {
			Hero hero = Dungeon.hero;
			if (warDeployment == null || warDeployment.waveIndex() != battle.waveIndex()
					|| !WarDeploymentPlanning.stillValid(TowerBossLevel.this, hero, warBoss, warDeployment))
				throw new IllegalStateException("War wave lost accepted deployment");
			applyWarDeploymentCleanup(warDeployment);
			if (!WarDeploymentPlanning.stillValidAfterLocalCleanup(TowerBossLevel.this, hero, warBoss, warDeployment))
				throw new IllegalStateException("War wave cleanup did not produce accepted deployment");
			for (Map.Entry<Mob, Integer> move : warDeployment.moves.entrySet()) {
				Mob mob = move.getKey();
				int cell = move.getValue();
				requireWarContext(battle, hero);
				requireWarBirthCell(cell, mob);
				mob.pos = cell;
				if (mob.sprite != null) mob.sprite.place(cell);
			}
			WarEye eye = new WarEye(); eye.pos = warDeployment.eyeCell(); requireWarBirthCell(eye.pos, eye);
			if (WarOwned.install(eye, battle.ownerId(), battle.encounterToken(), battle.waveIndex(), WarOwned.Role.EYE) == null)
				throw new IllegalStateException("Cannot mark War core");
			requireWarContext(battle, hero); GameScene.add(eye);
			int[] cells = warDeployment.shadowCells();
			WarShadowTemplates.WavePlan recipe = warWaves.get(battle.waveIndex() - 1);
			for (int i = 0; i < cells.length; i++) {
				requireWarContext(battle, hero);
				Mob shadow = recipe.materialize(i, battle.ownerId(), battle.encounterToken());
				requireWarBirthCell(cells[i], shadow); shadow.pos = cells[i]; GameScene.add(shadow);
			}
			requireWarContext(battle, hero);
			warBoss.playCommand();
			warDeployment = null;
			Dungeon.observe();
			GLog.w(Messages.get(TowerBossLevel.class, "war_wave_started"));
		}
		@Override public int survivorClassMask(WarBattleController battle) {
			int mask = 0;
			for (Mob mob : mobs.toArray(new Mob[0])) if (mob instanceof PrimordialHero && mob.isAlive() && mob.isActive()) {
				WarOwned identity = mob.buff(WarOwned.class);
				if (identity != null && identity.role() == WarOwned.Role.PRIMORDIAL
						&& identity.belongsTo(battle.ownerId(), battle.encounterToken())) mask |= 1 << ((PrimordialHero) mob).heroClass().ordinal();
			}
			return mask;
		}
		@Override public void returnLoans(WarBattleController battle) {
			if (battle.loans().returnInProgress()) throw new IllegalStateException("War item return is still active");
		}
		@Override public void removeCommandUnits(WarBattleController battle) {
			if (!WarBattlefield.clearCommand(TowerBossLevel.this, battle)) throw new IllegalStateException("War command retirement incomplete");
		}
		@Override public void releaseHeroRestrictions(WarBattleController battle) {
			WarCommander.release(Dungeon.hero, battle);
			if (Dungeon.level == TowerBossLevel.this && Dungeon.hero != null) Dungeon.observe();
		}
		@Override public void settleCommandRewards(WarBattleController battle) {
			WarVictory.settleCharges(battle, TowerBossLevel.this, Dungeon.hero, true);
			WarVictory.grantSustainedRewards(battle, Dungeon.hero);
			if (Dungeon.hero != null) Dungeon.observe();
			String announcement = Messages.get(TowerBossLevel.class, "war_duel_" + battle.wins());
			switch (battle.wins()) {
				case 0: GLog.n(announcement); break;
				case 1: GLog.w(announcement); break;
				case 2: GLog.h(announcement); break;
				case 3: GLog.p(announcement); break;
			}
		}
		@Override public void enterDuel(WarBattleController battle) {
			warBoss.HP = warBoss.HT = WarBattleRules.phaseTwoMaxHp(battle.wins());
			warBoss.aggro(Dungeon.hero);
			Dungeon.observe();
			BuffIndicator.refreshHero();
			Game.runOnRenderThread(() -> {
				if (isCurrentMusicScene() && locked && warBattle == battle && battle.liveOwner() != null) {
					playLevelMusic();
				}
			});
		}
		@Override public void clearOwnedState(WarBattleController battle, WarBattleController.ExitReason reason) {
			WarSituation.release(Dungeon.hero, battle);
			if (warBoss != null) warBoss.clearArenaCombatState();
			WarVictory.settleCharges(battle, TowerBossLevel.this, Dungeon.hero, false);
			WarVictory.clearSustainedRewards(battle, Dungeon.hero);
			List<Char> chars = warCharacters();
			WarVictory.clearTargetProtections(battle, chars);
			WarMissileAdapter.retireEncounter(battle.ownerId(), battle.encounterToken(), chars);
			TargetedCell.clear(battle);
			TargetedCell.clearOwner(battle.ownerId());
		}
		@Override public void cancelCallbacks(WarBattleController battle) {
			warDeployment = null;
			WarMissileAdapter.retireEncounter(battle.ownerId(), battle.encounterToken(), warCharacters());
		}
		@Override public void removeOwnedUnits(WarBattleController battle) {
			if (!WarBattlefield.clearEncounter(TowerBossLevel.this, battle)) throw new IllegalStateException("War encounter retirement incomplete");
			WarBattleController.ExitReason reason = battle.exitReason();
			if (reason == WarBattleController.ExitReason.OWNER_REMOVED
					|| reason == WarBattleController.ExitReason.ABORTED_PREPARATION) releaseArena(false);
		}
	}

	@Override
	public void unseal() {
		releaseArena(true);
	}

	private void releaseArena(boolean victory) {
		int exit = victory ? Terrain.UNLOCKED_EXIT : Terrain.LOCKED_EXIT;
		boolean changed = locked
				|| map[TowerBossLayout.SAFE_GATE] != Terrain.DOOR
				|| map[TowerBossLayout.EXIT_GATE] != exit;
		super.unseal();
		set(TowerBossLayout.SAFE_GATE, Terrain.DOOR, this);
		set(TowerBossLayout.EXIT_GATE, exit, this);
		if (changed) {
			GameScene.updateMap(TowerBossLayout.SAFE_GATE);
			GameScene.updateMap(TowerBossLayout.EXIT_GATE);
			Dungeon.observe();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					if (!isCurrentMusicScene() || locked) return;
					Music.INSTANCE.fadeOut(5f, new Callback() {
						@Override
						public void call() {
							if (isCurrentMusicScene() && !locked) Music.INSTANCE.end();
						}
					});
				}
			});
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		encounter.storeInBundle(bundle);
		if (meditationOwnerId >= 0) bundle.put(MEDITATION_OWNER, meditationOwnerId);
		if (pestilenceArena != null) bundle.put(PESTILENCE_ARENA, pestilenceArena);
		if (gentlemanElfPrelude != null) bundle.put(GENTLEMAN_PRELUDE, gentlemanElfPrelude);
		if (gentlemanElfArena != null) bundle.put("gentleman_elf_arena", gentlemanElfArena);
		if (warBattle != null) {
			bundle.put(WAR_BATTLE, warBattle);
			bundle.put("war_resources_cleared", warResourcesCleared);
			bundle.put("war_entry_failed", warEntryFailed);
			Bundle waves = new Bundle();
			for (WarShadowTemplates.WavePlan wave : warWaves) {
				Bundle saved = new Bundle(); wave.storeInBundle(saved);
				waves.put("wave_" + wave.wave(), saved);
			}
			bundle.put(WAR_WAVES, waves);
			// The native level collection is the sole authority for an already deployed owner.
			if (!warResourcesCleared && !warEntryFailed && warBoss != null && !mobs.contains(warBoss))
				bundle.put("war_staged_owner", warBoss);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		meditationOwnerId = bundle.contains(MEDITATION_OWNER) ? bundle.getInt(MEDITATION_OWNER) : -1;
		meditationDeployment = null;
		warBattle = bundle.contains(WAR_BATTLE) ? (WarBattleController) bundle.get(WAR_BATTLE) : null;
		warBoss = bundle.contains("war_staged_owner") ? (WarKnight) bundle.get("war_staged_owner") : null;
		warResourcesCleared = bundle.getBoolean("war_resources_cleared");
		warEntryFailed = bundle.getBoolean("war_entry_failed");
		warDeployment = null; warWaves.clear();
		if (warBattle != null) {
			Bundle waves = bundle.getBundle(WAR_WAVES);
			for (int wave = 1; wave <= 3; wave++)
				warWaves.add(WarShadowTemplates.WavePlan.restoreFromBundle(waves.getBundle("wave_" + wave)));
		}
		warRestorePending = warBattle != null;
		PestilenceKnight.bindLegacyGuards(this);
		gentlemanIntroScene = null;
		gentlemanElfPrelude = null;
		Bundle savedPrelude = bundle.getBundle(GENTLEMAN_PRELUDE);
		if (!savedPrelude.isNull()) {
			gentlemanElfPrelude = new GentlemanElfPrelude();
			gentlemanElfPrelude.restoreFromBundle(savedPrelude);
		}
		pestilenceArena = bundle.contains(PESTILENCE_ARENA)
				? (PestilenceArenaController) bundle.get(PESTILENCE_ARENA) : null;
		if (pestilenceArena != null) pestilenceArena.syncPurifierVisual(this);
		gentlemanElfArena = bundle.contains("gentleman_elf_arena")
				? (GentlemanElfArena) bundle.get("gentleman_elf_arena") : null;
		if (gentlemanElfArena != null) {
			boolean rebound = false;
			for (Mob mob : mobs) {
				if (mob instanceof GentlemanElf) {
					GentlemanElf boss = (GentlemanElf) mob;
					BossHealthBar.assignBoss(boss);
					boss.bindArena(gentlemanElfArena);
					gentlemanElfArena.bind(gentlemanElfHost(boss));
					rebound = true;
					break;
				}
			}
			if (rebound && gentlemanElfArena.active()) Actor.add(gentlemanElfArena);
		}
		boolean exitUnlocked = map[TowerBossLayout.EXIT_GATE] == Terrain.UNLOCKED_EXIT;
		TowerBoss restoredBoss = restoredEncounterBoss(TowerBossEncounter.savedBossId(bundle));
		encounter.restoreFromBundle(bundle, Dungeon.seed, Dungeon.depth, Dungeon.branch,
				locked, restoredBoss != null, exitUnlocked, restoredBoss == null ? null : restoredBoss.towerBossId());
		// The restored native actor, not a placed boss sharing this floor, owns the bar.
		if (restoredBoss != null && restoredBoss.isAlive()
				&& restoredBoss.towerBossId().equals(encounter.selectedBossId())) {
			BossHealthBar.assignBoss(restoredBoss);
		}
		if (pestilenceArena != null
				&& TowerBossGenerator.PESTILENCE_KNIGHT_ID.equals(encounter.selectedBossId())) {
			pestilenceArena.migrateLegacyPreludeMist(this, encounter.bossEncounterStarted());
		}
		GentlemanElf restoredGentleman = findGentlemanElf();
		if (TowerBossGenerator.GENTLEMAN_ELF_ID.equals(encounter.selectedBossId())) {
			if (gentlemanElfPrelude == null && restoredGentleman != null
					&& !restoredGentleman.introResolved()) {
				// Migrate saves created while the old Boss-owned dialog was pending.
				gentlemanElfPrelude = new GentlemanElfPrelude();
				gentlemanElfPrelude.begin(restoredGentleman.pos);
			}
			if (gentlemanElfPrelude != null) reservedBossSpawnCell = gentlemanElfPrelude.spawnCell();
		}
		if (TowerBossGenerator.HUNGER_KNIGHT_ID.equals(encounter.selectedBossId())
				&& encounter.bossEncounterStarted() && restoredBoss == null) {
			HungerKnight.cleanupOrphanedEffects(Dungeon.hero);
		}
	}

	private TowerBoss restoredEncounterBoss(String savedId) {
		for (Mob mob : mobs) {
			if (mob instanceof TowerBoss && mob.isAlive() && !((TowerBoss) mob).standaloneEncounter()) {
				TowerBoss boss = (TowerBoss) mob;
				if (boss instanceof MeditationBoss && boss.id() != meditationOwnerId) continue;
				if (savedId == null || savedId.isEmpty() || savedId.equals(boss.towerBossId())) return boss;
			}
		}
		return null;
	}
}
