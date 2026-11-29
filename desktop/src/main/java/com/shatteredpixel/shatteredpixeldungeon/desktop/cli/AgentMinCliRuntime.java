package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinBridgeConfig;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinCliPolicy;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopProfileLock;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinControlService;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinGameplayDiagnostics;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinCommand;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinMenuUi;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinInventoryUi;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinRunSetup;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinSnapshotPublisher;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinSelection;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinAbilities;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinTalents;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinPlayerActions;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinRankingFlow;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.RankingRestart;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndRanking;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SurfaceShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.IndexedDictBook;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.WndDictionaryIndex;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EscapeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.SurfaceTownLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeSession;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGameInProgress;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/** Owns the transport and data lock for the entire desktop application lifetime. */
public final class AgentMinCliRuntime implements AutoCloseable {
    private final AgentMinCliProfile profile;
    private final AgentMinCliOptions options;
    private final String processId = ManagementFactory.getRuntimeMXBean().getName().split("@", 2)[0];
    private final AgentMinControlService control;
    private final AtomicReference<Map<String, String>> status = new AtomicReference<>(Collections.emptyMap());
    private final AgentMinCliServer server;
    private final AgentMinCliEvidence evidence;
    private final AgentMinCliReplay replay;
    private final AgentMinMenuUi menu = new AgentMinMenuUi();
    private final AgentMinSnapshotPublisher world = new AgentMinSnapshotPublisher();
    private final AgentMinSelection selections = new AgentMinSelection();
    private final AgentMinAbilities abilities = new AgentMinAbilities();
    private final AgentMinTalents talents = new AgentMinTalents();
    private final AgentMinCliKnowledge knowledge = new AgentMinCliKnowledge();
    private final AtomicReference<String> talentSnapshot = new AtomicReference<>("{\"phase\":\"booting\",\"available\":false,\"talents\":[]}");
    private final AtomicReference<String> selectionSnapshot = new AtomicReference<>("{\"available\":false}");
    private final AtomicReference<String> abilitySnapshot = new AtomicReference<>("{\"phase\":\"booting\",\"available\":false,\"abilities\":[]}");
    private long actionGeneration, actionScene;
    private Object actionSelectionIdentity;
    private Level actionLevel;
    private Hero actionHero;
    private boolean actionVisitedAlchemy, actionStartedResurrection, actionStartedVaultExit, actionStartedFall, actionSurfaceExit;
    private int actionVaultDepth;
    private RaidTransition actionRaid;
    private ReturnDestination actionBeaconReturn;
    private int actionOrigin;
    private float actionTime;
    private HeroAction.Attack attackAction;
    private WndDictionaryIndex actionDictionary;
    private boolean actionAwaitedUi;
    private AmuletVisit amuletVisit;
    private int itemReadyFrames;
    private final AtomicReference<String> ui = new AtomicReference<>("{\"supported\":false,\"controls\":[],\"windows\":[]}");
    private AgentMinCommand inFlight;
    private final AgentMinCliSaveCatalog saves;
    private final AtomicReference<String> runOptions = new AtomicReference<>("{\"available\":false}");
    private final AtomicReference<String> saveSnapshot = new AtomicReference<>("{\"available\":false,\"slots\":[]}");
    private long lastCatalogRefresh, lastCatalogEpoch = -1;
    private AgentMinRunSetup pendingSetup;
    private AgentMinCommand inputChild;
    private boolean newRunStarted, manualDuringSetup;
    private boolean rankingOpened;
    private AgentMinRankingFlow.RecordRef pendingRanking;
    private NewCycleAttempt newCycle;
    private String runId;
    private GameScene savingScene;
    private String quittingRequestId;
    private String quittingParentRequestId;
    private AgentMinCommand nativeOption;
    private final Thread shutdown;
    private boolean closed;

    public static AgentMinCliRuntime open(AgentMinCliOptions options) throws IOException {
        return open(options, null);
    }

    public static AgentMinCliRuntime open(AgentMinCliOptions options, DesktopProfileLock playerLock) throws IOException {
        if (!options.enabled) throw new IllegalArgumentException("CLI_NOT_ENABLED");
        if (options.player && playerLock == null) throw new IOException("PLAYER_PROFILE_LOCK_REQUIRED");
        AgentMinCliProfile profile = options.player ? AgentMinCliProfile.openPlayer(playerLock)
                : AgentMinCliProfile.open(options.root, options.profile);
        try { return new AgentMinCliRuntime(options, profile); }
        catch (IOException | RuntimeException failure) {
            try { profile.close(); } catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    private AgentMinCliRuntime(AgentMinCliOptions options, AgentMinCliProfile profile) throws IOException {
        this.options = options;
        this.profile = profile;
        control = new AgentMinControlService(options.debugDiagnostics ? new AgentMinGameplayDiagnostics() : null);
        saves = new AgentMinCliSaveCatalog(profile.directory());
        publish("booting", "", 0);
        byte[] secret = new byte[32];
        new SecureRandom().nextBytes(secret);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
        evidence = options.debugDiagnostics ? new AgentMinCliEvidence(token) : null;
        replay = options.debugDiagnostics ? new AgentMinCliReplay(profile.directory()) : null;
        server = new AgentMinCliServer(control, options.port, token, status::get,
                new java.util.HashSet<>(java.util.Arrays.asList("ui.activate", "ui.open", "ui.tab", "ui.scroll", "ui.input", "ui.set", "ui.back", "ranking.open", "run.new", "run.new-cycle", "run.continue", "run.save", "run.menu", "run.quit", "save.delete",
                        "act.move", "act.wait", "act.rest", "act.attack", "act.pickup", "act.interact", "act.descend", "act.ascend", "act.search", "act.stop", "item.use", "ability.use", "ability.choose", "talent.upgrade",
                        "selection.cell", "selection.item", "selection.option", "selection.tab", "selection.scroll", "selection.cancel")), ui::get,
                runOptions::get, saveSnapshot::get, () -> world.get().state, () -> world.get().map, () -> world.get().inventory,
                selectionSnapshot::get, abilitySnapshot::get, talentSnapshot::get, knowledge, evidence, replay);
        shutdown = new Thread(this::close, "AgentMin CLI cleanup");
        try {
            Runtime.getRuntime().addShutdownHook(shutdown);
            System.setProperty("agentmin.auto_start", "false");
            System.setProperty("agentmin.enabled", "false");
            AgentMinBridgeConfig.ENABLED = false;
            AgentMinCliPolicy.disableCloudSync();
            if (control.gameplayDiagnostics() != null) control.gameplayDiagnostics().install();
            profile.writeConnection(server.port(), control.sessionId(), token);
        } catch (IOException | RuntimeException failure) {
            if (control.gameplayDiagnostics() != null) control.gameplayDiagnostics().close();
            if (evidence != null) evidence.close();
            server.close();
            try { Runtime.getRuntime().removeShutdownHook(shutdown); }
            catch (IllegalStateException ignored) { /* JVM is shutting down. */ }
            throw failure;
        }
    }

    public Path directory() { return profile.directory(); }
    public int port() { return server.port(); }

    AgentMinCliEvidence evidence() { return evidence; }

    JsonValue describeFrame(Scene scene, long epoch) {
        JsonValue info = new JsonValue(JsonValue.ValueType.object);
        AgentMinCliEvidence.put(info, "scene", scene == null ? "" : scene.getClass().getSimpleName());
        AgentMinCliEvidence.put(info, "sceneEpoch", epoch);
        AgentMinCliEvidence.put(info, "requestId", control.diagnosticState().get("activeRequestId"));
        JsonValue snapshot = new JsonReader().parse(world.get().state);
        info.addChild("worldRevision", new JsonValue(snapshot.getLong("worldRevision")));
        JsonValue tree = new JsonReader().parse(ui.get());
        boolean sameScene = ("scene-" + epoch).equals(tree.getString("sceneId", ""));
        info.addChild("snapshotStale", new JsonValue(!sameScene || snapshot.getBoolean("stale")));
        if (sameScene) AgentMinCliEvidence.put(info, "uiRevision", tree.getString("uiRevision"));
        return info;
    }

    public void manualInput() {
        control.manualTakeover();
        manualDuringSetup = true;
    }

    /** Called after the real frame, never by an HTTP worker or the Actor thread. */
    public void frame(Scene scene, long epoch, boolean transition) {
        if (quittingRequestId != null) return;
        if (scene != null && !transition && com.badlogic.gdx.Gdx.files != null) knowledge.capture();
        if (!transition && scene instanceof AmuletScene && amuletVisit == null && runId != null
                && Dungeon.hero != null && Dungeon.hero.belongings.getItem(Amulet.class) != null
                && (inFlight == null || isPlayerAction(inFlight) && Dungeon.hero == actionHero && Dungeon.level == actionLevel)) {
            amuletVisit = new AmuletVisit((AmuletScene) scene);
        }
        if (amuletVisit != null && scene instanceof InterlevelScene && InterlevelScene.mode == InterlevelScene.Mode.CONTINUE
                && amuletVisit.scene.agentMinCliDecision() == AmuletScene.Decision.STAY && GamesInProgress.curSlot == amuletVisit.slot) {
            amuletVisit.loading = true;
        }
        boolean levelLoadFailed = scene instanceof InterlevelScene && ((InterlevelScene) scene).agentMinLoadFailed();
        if (levelLoadFailed || !transition && (canStartFrom(scene) && inFlight == null
                || scene instanceof SurfaceScene && Statistics.gameWon
                || scene instanceof RankingsScene && Dungeon.hero != null && !Dungeon.hero.isAlive()
                || amuletVisit != null && amuletVisit.reachedRankings(scene))) runId = null;
        // The title snapshot published on the save-completion frame must already expose the full menu.
        boolean savedTitle = !transition && scene instanceof TitleScene && savingScene != null && inFlight != null
                && !inFlight.operation.equals("run.save") && savingScene.playerSaveState() == GameScene.PlayerSaveState.SAVED;
        boolean activeRun = !savedTitle && (runId != null || scene instanceof GameScene || scene instanceof AlchemyScene);
        if (!activeRun && !transition && AgentMinRankingFlow.menuScene(scene)
                && Game.instance != null && Game.scene() == scene) Rankings.INSTANCE.load();
        // Publish the menu's save/options data before readers can observe its new UI revision.
        publishCatalog(scene, epoch, transition);
        boolean alchemy = scene instanceof AlchemyScene && inFlight != null && isPlayerAction(inFlight)
                && Dungeon.hero == actionHero && Dungeon.level == actionLevel;
        boolean inputBoundary = scene instanceof GameScene && GameScene.agentMinPlayerReady()
                || alchemy && ((AlchemyScene) scene).agentMinCliReady();
        ui.set(menu.capture(scene, epoch, transition, activeRun, !transition && alchemy && inputBoundary, inFlight == null));
        if (inFlight != null && inFlight.operation.equals("act.rest")
                && (transition || !(scene instanceof GameScene) || menu.modalOpen() || !control.holdsControl(inFlight))) {
            actionHero.resting = false;
        }
        if (runId == null && (inputBoundary && !alchemy || !transition && scene instanceof GameScene
                && WndResurrect.instance instanceof WndResurrect && GameScene.agentMinDefeatedAtBoundary())) {
            runId = java.util.UUID.randomUUID().toString();
        }
        String observedRun = !transition && canStartFrom(scene) ? null : runId;
        world.frame(observedRun, scene instanceof GameScene, transition, inputBoundary, menu.modalOpen(), alchemy);
        JsonValue tree = new JsonReader().parse(ui.get());
        if (inFlight == null) {
            actionDictionary = null;
            actionSelectionIdentity = null;
        } else if (!transition && isPlayerAction(inFlight) && scene instanceof GameScene
                && Dungeon.hero == actionHero && Dungeon.level == actionLevel) {
            Object identity = AgentMinSelection.sceneContinuityIdentity(scene);
            // A display rebuild can carry the parent, but it never carries old control versions.
            if (epoch == actionScene || identity != null && identity == actionSelectionIdentity) {
                actionScene = epoch;
                actionSelectionIdentity = identity;
            }
        }
        Window actionUi = menu.dictionaryInputWindow(actionDictionary);
        if (actionUi == null && (inFlight == null || inFlight.operation.equals("act.interact"))) {
            actionUi = menu.surfaceShopInputWindow();
        }
        selectionSnapshot.set(selections.capture(transition ? null : scene, "scene-" + epoch, tree.getString("uiRevision"),
                inFlight == null ? null : inFlight.requestId, world.get().state, world.get().inventory, world::selectionItem,
                actionUi));
        abilitySnapshot.set(abilities.capture(transition ? null : scene, world.get().state));
        talentSnapshot.set(talents.capture(transition ? null : scene, world.get().state));
        if (levelLoadFailed) {
            // The failure receipt must not race the application's throttled status heartbeat.
            Map<String, String> previous = status.get();
            String failurePhase = transition ? "transition" : "menu";
            if (!failurePhase.equals(previous.get("phase")) || !"".equals(previous.get("runId"))
                    || !Long.toString(epoch).equals(previous.get("sceneEpoch"))) {
                publish(failurePhase, scene.getClass().getSimpleName(), epoch);
            }
        }
        if (inputChild != null) {
            boolean selectionChild = inputChild.operation.startsWith("selection.");
            boolean stopChild = inputChild.operation.equals("act.stop");
            boolean settledDefeat = world.phase().equals("dead") || world.phase().equals("resurrection");
            if (!selectionChild && (transition || scene instanceof GameScene && !GameScene.agentMinPlayerReady()
                    && !(stopChild && settledDefeat && GameScene.agentMinDefeatedAtBoundary()))) return;
            Map<String, String> childResult = new LinkedHashMap<>();
            childResult.put("sceneId", "scene-" + epoch);
            childResult.put("scene", scene == null ? "" : scene.getClass().getSimpleName());
            childResult.put("parentRequestId", inFlight.requestId);
            if (stopChild) childResult.put("outcome", settledDefeat ? "hero_dead" : "rest_stopped");
            control.complete(inputChild.requestId, childResult);
            inputChild = null;
            control.resume(inFlight.requestId);
        }
        if (amuletVisit != null && (inFlight != null || scene != amuletVisit.scene)) {
            finishAmulet(scene, epoch, transition);
            return;
        }
        if (inFlight != null) {
            if (inFlight.operation.equals("ranking.open")) {
                finishRankingOpen(scene, epoch, transition);
            } else if (inFlight.operation.equals("run.new-cycle")) {
                finishNewCycle(scene, epoch, transition);
            } else if (inFlight.operation.equals("run.new") || inFlight.operation.equals("run.continue")) {
                finishEntry(scene, epoch, transition);
            } else if (isPlayerAction(inFlight)) {
                finishAction(scene, epoch, transition);
            } else if (savingScene != null) {
                finishSave(scene, epoch, transition, tree.getString("uiRevision"));
            } else if (!transition) {
                Map<String, String> result = new LinkedHashMap<>();
                result.put("sceneId", "scene-" + epoch);
                result.put("scene", scene == null ? "" : scene.getClass().getSimpleName());
                control.complete(inFlight.requestId, result);
                inFlight = null;
            }
            return;
        }
        AgentMinCommand command = control.takeNext(candidate -> {
            if (candidate.operation.equals("talent.upgrade")) {
                String guard = validateWorld(candidate.arguments, scene);
                return guard == null ? talents.validate(candidate.arguments) : guard;
            }
            if (candidate.operation.equals("item.use")) return validateItem(candidate, scene);
            if (isAbility(candidate)) {
                String guard = validateWorld(candidate.arguments, scene);
                return guard == null ? abilities.validate(candidate.arguments, candidate.operation.equals("ability.choose")) : guard;
            }
            if (candidate.operation.startsWith("act.")) return validateAction(candidate, scene);
            if (candidate.operation.equals("ranking.open")) {
                if (activeRun || !AgentMinRankingFlow.menuScene(scene)) return "RANKING_NOT_AVAILABLE";
                String guard = menu.validateScene(candidate.arguments.get("sceneId"), candidate.arguments.get("uiRevision"));
                return guard == null ? menu.rankings.validate(candidate.arguments, scene, activeRun) : guard;
            }
            if (isResurrectionResume(candidate)) return menu.validateResurrectionResume(candidate.arguments);
            if (candidate.operation.startsWith("ui.")) {
                if (scene instanceof AmuletScene && !validAmuletChoice(candidate, scene)) return "WRONG_SELECTION";
                return menu.validateOperation(candidate.operation, candidate.arguments);
            }
            if (candidate.operation.equals("run.new")) return validateNewRun(candidate, scene);
            if (candidate.operation.equals("run.new-cycle")) return validateNewCycle(candidate, scene, activeRun);
            if (candidate.operation.equals("run.continue")) return validateContinue(candidate, scene);
            if (candidate.operation.equals("save.delete")) return validateDelete(candidate, scene);
            if (candidate.operation.equals("run.quit")) {
                if (scene instanceof GameScene) return validateSave(candidate, scene);
                if (candidate.arguments.containsKey("runId")) return "STALE_RUN";
                if (candidate.arguments.size() != 2) return "INVALID_ARGUMENTS";
                String guard = menu.validateScene(candidate.arguments.get("sceneId"), candidate.arguments.get("uiRevision"));
                if (guard != null) return guard;
                return canStartFrom(scene) || scene instanceof WelcomeScene ? null : "QUIT_NOT_AVAILABLE";
            }
            if (isSave(candidate)) return validateSave(candidate, scene);
            return "UNSUPPORTED_OPERATION";
        });
        if (command != null) {
            if (command.operation.equals("save.delete")) {
                deleteSlot(command, scene);
                return;
            }
            control.markEffectsStarted(command.requestId);
            try {
                if (command.operation.equals("ranking.open")) {
                    rankingOpened = false;
                    pendingRanking = menu.rankings.pin(command.arguments.get("kind"), command.arguments.get("recordId"));
                    inFlight = command;
                    Class<? extends PixelScene> target = AgentMinRankingFlow.sceneType(command.arguments.get("kind"));
                    if (scene.getClass() != target) Game.switchScene(target);
                } else if (isResurrectionResume(command) || isQuickslotAssignment(command) || isInventoryUse(command) || isExamine(command)) {
                    captureActionStart(command, epoch);
                    if (isQuickslotAssignment(command) || isExamine(command)) menu.executeOperation(command.operation, command.arguments);
                    if (isInventoryUse(command)) {
                        AgentMinInventoryUi.ItemAction use = menu.inventoryItemAction(command.arguments.get("instanceId"));
                        if (use == null) throw new IllegalStateException("CONTROL_UNAVAILABLE");
                        prepareItemAction(use.item, use.action);
                        menu.executeOperation(command.operation, command.arguments);
                        observeItemAction(scene, use.item, use.action);
                        world.frame(runId, true, false, false, false);
                    }
                    inFlight = command;
                } else if (command.operation.startsWith("ui.")) {
                    menu.executeOperation(command.operation, command.arguments);
                    if (scene instanceof GameScene && WndGame.CLI_RETURN_TITLE.equals(command.arguments.get("controlId"))) {
                        savingScene = (GameScene) scene;
                    }
                    inFlight = command;
                } else if (isPlayerAction(command)) {
                    captureActionStart(command, epoch);
                    if (command.operation.equals("item.use")) {
                        Item item = world.item(command.arguments.get("item"));
                        String action = command.arguments.get("action");
                        prepareItemAction(item, action);
                        item.execute(Dungeon.hero, action);
                        observeItemAction(scene, item, action);
                        Item.updateQuickslot();
                    } else if (command.operation.equals("talent.upgrade")) talents.execute(command.arguments);
                    else if (isAbility(command)) abilities.execute(command.arguments, command.operation.equals("ability.choose"));
                    else if (AgentMinPlayerActions.supports(command.operation)) AgentMinPlayerActions.execute(command.operation, command.arguments);
                    else if (command.operation.equals("act.wait")) Dungeon.hero.waitTurn();
                    else if (command.operation.equals("act.rest")) Dungeon.hero.rest(true);
                    else if (command.operation.equals("act.attack")) attackAction = Dungeon.hero.selectAttackInPlace(world.enemy(command.arguments.get("target")));
                    else Dungeon.hero.selectAdjacentStep(stepCell(command.arguments));
                    inFlight = command;
                    world.frame(runId, true, false, false, false);
                } else if (command.operation.equals("run.new")) {
                    pendingSetup = AgentMinRunSetup.parse(command.arguments);
                    newRunStarted = false;
                    manualDuringSetup = false;
                    inFlight = command;
                    if (!(scene instanceof HeroSelectScene)) {
                        GamesInProgress.curSlot = pendingSetup.slot;
                        Game.switchScene(HeroSelectScene.class);
                    }
                } else if (command.operation.equals("run.new-cycle")) {
                    newCycle = new NewCycleAttempt(command, scene);
                    scene.addToFront(newCycle.confirmation);
                    inFlight = command;
                } else if (command.operation.equals("run.continue")) {
                    WndGameInProgress.continueGame(Integer.parseInt(command.arguments.get("slot")));
                    newRunStarted = true;
                    runId = java.util.UUID.randomUUID().toString();
                    inFlight = command;
                } else if (command.operation.equals("run.quit") && !(scene instanceof GameScene)) {
                    quit(command.requestId);
                } else if (isSave(command) || command.operation.equals("run.quit")) {
                    savingScene = (GameScene) scene;
                    savingScene.requestPlayerSave(!command.operation.equals("run.save"));
                    inFlight = command;
                }
            } catch (RuntimeException failure) {
                if (command.operation.equals("ranking.open")) pendingRanking = null;
                if (command.operation.equals("run.new-cycle")) newCycle = null;
                control.fail(command.requestId, "UI_CALLBACK_FAILED", true);
                if (inFlight == command) inFlight = null;
            }
        }
    }

    private void finishRankingOpen(Scene scene, long epoch, boolean transition) {
        if (transition) return;
        AgentMinCommand command = inFlight;
        if (scene == null || scene.getClass() != AgentMinRankingFlow.sceneType(command.arguments.get("kind"))) {
            pendingRanking = null;
            control.fail(command.requestId, "RANKING_SCENE_CHANGED", true);
            inFlight = null;
            return;
        }
        if (!rankingOpened) {
            Rankings.Record record = menu.rankings.resolve(pendingRanking);
            pendingRanking = null;
            if (menu.modalOpen()) {
                control.fail(command.requestId, "MODAL_BLOCKED", true);
                inFlight = null;
                return;
            }
            String id = command.arguments.get("recordId");
            if (id != null) {
                if (record == null) {
                    control.fail(command.requestId, "STALE_RANKING", true);
                    inFlight = null;
                    return;
                }
                try { scene.addToFront(new WndRanking(record, command.arguments.get("kind").equals("hall"))); }
                catch (RuntimeException failure) {
                    control.fail(command.requestId, "RANKING_LOAD_FAILED", true);
                    inFlight = null;
                    return;
                }
            }
            rankingOpened = true;
            return;
        }
        Map<String, String> result = new LinkedHashMap<>();
        result.put("sceneId", "scene-" + epoch);
        result.put("scene", scene.getClass().getSimpleName());
        result.put("kind", command.arguments.get("kind"));
        if (command.arguments.containsKey("recordId")) result.put("recordId", command.arguments.get("recordId"));
        control.complete(command.requestId, result);
        inFlight = null;
    }

    private int stepCell(Map<String, String> args) {
        return AgentMinPlayerActions.stepCell(Integer.parseInt(args.get("dx")), Integer.parseInt(args.get("dy")));
    }

    private static boolean isPlayerAction(AgentMinCommand command) {
        return command.operation.startsWith("act.") || command.operation.equals("item.use") || isAbility(command)
                || command.operation.equals("talent.upgrade") || isResurrectionResume(command)
                || isQuickslotAssignment(command) || isInventoryUse(command) || isExamine(command);
    }

    private static boolean isResurrectionResume(AgentMinCommand command) {
        return command.operation.equals("ui.activate")
                && AgentMinMenuUi.RESUME_RESURRECTION.equals(command.arguments.get("controlId"));
    }

    private static boolean isQuickslotAssignment(AgentMinCommand command) {
        return command.operation.equals("ui.activate")
                && AgentMinMenuUi.quickslotAssignment(command.arguments.get("controlId"));
    }

    private static boolean isExamine(AgentMinCommand command) {
        return command.operation.equals("ui.activate") && AgentMinMenuUi.EXAMINE.equals(command.arguments.get("controlId"));
    }

    private static boolean isInventoryUse(AgentMinCommand command) {
        return command.operation.equals("ui.activate")
                && command.arguments.getOrDefault("controlId", "").startsWith("inventory.action.");
    }

    private void prepareItemAction(Item item, String action) {
        if (actionLevel instanceof VaultLevel && item instanceof EscapeCrystal && EscapeCrystal.AC_USE.equals(action)) {
            actionVaultDepth = Dungeon.depth;
        }
    }

    private void observeItemAction(Scene scene, Item item, String action) {
        if (item.getClass() == IndexedDictBook.class && IndexedDictBook.AC_READ.equals(action)) {
            actionDictionary = menu.openedDictionary(scene);
        }
        if (item instanceof LloydsBeacon && LloydsBeacon.AC_RETURN.equals(action) && Game.switchingScene()) {
            LloydsBeacon beacon = (LloydsBeacon) item;
            ReturnDestination destination = new ReturnDestination(beacon.returnDepth, beacon.returnBranch, beacon.returnPos);
            if (!destination.atDestination() && destination.matchesReturn()) actionBeaconReturn = destination;
        }
    }

    private void captureActionStart(AgentMinCommand command, long epoch) {
        actionGeneration = Dungeon.hero.inputGeneration();
        actionScene = epoch;
        actionSelectionIdentity = null;
        actionLevel = Dungeon.level;
        actionHero = Dungeon.hero;
        actionVisitedAlchemy = false;
        actionStartedResurrection = false;
        actionStartedVaultExit = false;
        actionStartedFall = false;
        actionVaultDepth = -1;
        actionRaid = raidTransition(command);
        actionBeaconReturn = null;
        actionOrigin = actionHero.pos;
        LevelTransition stairs = command.operation.equals("act.ascend") ? actionLevel.getTransition(actionOrigin) : null;
        actionSurfaceExit = stairs != null && stairs.type == LevelTransition.Type.SURFACE;
        actionTime = Actor.absoluteTime();
        attackAction = null;
        itemReadyFrames = 0;
        actionAwaitedUi = false;
    }

    private static boolean isAbility(AgentMinCommand command) {
        return command.operation.equals("ability.use") || command.operation.equals("ability.choose");
    }

    private String validateAction(AgentMinCommand command, Scene scene) {
        Map<String, String> args = command.arguments;
        if (AgentMinPlayerActions.supports(command.operation)) {
            String guard = validateWorldBoundary(args, scene);
            return guard == null ? AgentMinPlayerActions.validate(command.operation, args) : guard;
        }
        boolean moving = command.operation.equals("act.move");
        boolean attacking = command.operation.equals("act.attack");
        boolean waiting = command.operation.equals("act.wait") || command.operation.equals("act.rest");
        if ((!moving && !attacking && !waiting) || args.size() != (moving ? 5 : attacking ? 4 : 3)
                || !args.keySet().containsAll(java.util.Arrays.asList("runId", "runEpoch", "worldRevision"))) return "INVALID_ARGUMENTS";
        if (moving && (!args.getOrDefault("dx", "").matches("-1|0|1") || !args.getOrDefault("dy", "").matches("-1|0|1")
                || ("0".equals(args.get("dx")) && "0".equals(args.get("dy"))))) return "INVALID_STEP";
        String guard = command.operation.equals("act.wait") ? validateWorldBoundary(args, scene) : validateWorld(args, scene);
        if (guard != null) return guard;
        if (attacking) return AgentMinPlayerActions.attackRejection(world.enemy(args.get("target")));
        if (moving) {
            int cell = stepCell(args);
            if (cell < 0) return "INVALID_STEP";
            if (Dungeon.level.heroFOV[cell] && !AgentMinPlayerActions.canStepOnTerrain(Dungeon.level.map[cell])) return "MOVE_BLOCKED";
        }
        return null;
    }

    private String validateWorld(Map<String, String> args, Scene scene) {
        String guard = validateWorldBoundary(args, scene);
        if (guard != null) return guard;
        return com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander.protects(Dungeon.hero)
                ? "HERO_CONTROLLED" : null;
    }

    private String validateWorldBoundary(Map<String, String> args, Scene scene) {
        if (runId == null || !runId.equals(args.get("runId")) || !Long.toString(world.epoch()).equals(args.get("runEpoch"))) return "STALE_RUN";
        if (!Long.toString(world.revision()).equals(args.get("worldRevision"))) return "STALE_WORLD";
        if (menu.modalOpen()) return "MODAL_BLOCKED";
        if (!(scene instanceof GameScene) || !world.ready() || !GameScene.agentMinPlayerReady()) return "NOT_READY";
        return null;
    }

    private String validateItem(AgentMinCommand command, Scene scene) {
        Map<String, String> args = command.arguments;
        if (args.size() != 5 || !args.keySet().containsAll(java.util.Arrays.asList("runId", "runEpoch", "worldRevision", "item", "action")))
            return "INVALID_ARGUMENTS";
        String guard = validateWorld(args, scene);
        if (guard != null) return guard;
        Item item = world.item(args.get("item"));
        if (item == null || !Dungeon.hero.belongings.contains(item)) return "ITEM_UNAVAILABLE";
        return item.actions(Dungeon.hero).contains(args.get("action")) ? null : "ITEM_ACTION_UNAVAILABLE";
    }

    private RaidTransition raidTransition(AgentMinCommand command) {
        if (actionLevel instanceof ExtractionRaidLevel) {
            ExtractionRaidRun.RaidSession session = actionHero.buff(ExtractionRaidRun.RaidSession.class);
            if (session != null) return new RaidTransition(session.returnDepth(), session.returnBranch(), session.returnPos(), false);
        } else if (actionLevel instanceof SurfaceTownLevel && command.operation.equals("act.interact")
                && Actor.findChar(Integer.parseInt(command.arguments.get("cell"))) instanceof SurfaceShopkeeper) {
            return new RaidTransition(ExtractionRaidLevel.DEPTH, ExtractionRaidLevel.BRANCH, -1, true);
        }
        return null;
    }

    private static class ReturnDestination {
        final int depth, branch, position;
        boolean loading;

        ReturnDestination(int depth, int branch, int position) {
            this.depth = depth;
            this.branch = branch;
            this.position = position;
        }

        boolean matchesReturn() {
            return InterlevelScene.mode == InterlevelScene.Mode.RETURN
                    && InterlevelScene.returnDepth == depth && InterlevelScene.returnBranch == branch
                    && InterlevelScene.returnPos == position;
        }

        boolean atDestination() {
            return Dungeon.sameLocation(depth, branch, Dungeon.depth, Dungeon.branch);
        }
    }

    private static final class RaidTransition extends ReturnDestination {
        final boolean entering;

        RaidTransition(int depth, int branch, int position, boolean entering) {
            super(depth, branch, position);
            this.entering = entering;
        }

        boolean arrived() {
            return atDestination()
                    && (Dungeon.level instanceof ExtractionRaidLevel) == entering
                    && ExtractionRaidRun.hasActiveSession(Dungeon.hero) == entering;
        }
    }

    private void finishAction(Scene scene, long epoch, boolean transition) {
        String id = inFlight.requestId;
        boolean replacedDeathWindow = epoch != actionScene && world.phase().equals("resurrection");
        if (!(scene instanceof InterlevelScene) && !replacedDeathWindow && dispatchActionChild(scene)) return;
        boolean changesFloor = AgentMinPlayerActions.permitsTransition(inFlight.operation);
        if (scene instanceof InterlevelScene && Dungeon.hero == actionHero) {
            if (InterlevelScene.mode == InterlevelScene.Mode.RESURRECT) actionStartedResurrection = true;
            if (actionVaultDepth >= 0 && InterlevelScene.mode == InterlevelScene.Mode.ASCEND) actionStartedVaultExit = true;
            if (InterlevelScene.mode == InterlevelScene.Mode.FALL) actionStartedFall = true;
            if (actionRaid != null && actionRaid.matchesReturn()) actionRaid.loading = true;
            if (actionBeaconReturn != null && actionBeaconReturn.matchesReturn()) actionBeaconReturn.loading = true;
        }
        if (transition) return;
        if (scene instanceof GameScene && Dungeon.hero == actionHero && Dungeon.level == actionLevel
                && GameScene.agentMinActorIdle()) {
            WhaleChallengeSession.Outcome outcome = WhaleChallengeRun.pendingOutcome();
            if (outcome != null) {
                // The arena stops scheduling actors at settlement; there will be no next input tick.
                control.complete(id, Collections.singletonMap("outcome",
                        "whale_" + outcome.name().toLowerCase(java.util.Locale.ROOT)));
                inFlight = null;
                return;
            }
        }
        boolean raidLoading = actionRaid != null && actionRaid.loading;
        boolean beaconLoading = actionBeaconReturn != null && actionBeaconReturn.loading;
        if (actionSurfaceExit && scene instanceof SurfaceScene && Dungeon.hero == actionHero
                && Dungeon.level == actionLevel && Statistics.ascended && Statistics.gameWon) {
            Map<String, String> result = new LinkedHashMap<>();
            result.put("outcome", "reached_surface");
            result.put("sceneId", "scene-" + epoch);
            result.put("scene", "SurfaceScene");
            control.complete(id, result);
            inFlight = null;
            return;
        }
        if ((changesFloor || actionStartedResurrection || actionStartedVaultExit || actionStartedFall || raidLoading || beaconLoading)
                && scene instanceof InterlevelScene) {
            if (((InterlevelScene) scene).agentMinLoadFailed()) {
                control.fail(id, "RUN_LOAD_FAILED", true);
                inFlight = null;
            } else if (!actionStartedResurrection) continueStory(scene, epoch);
            return;
        }
        if (scene instanceof AlchemyScene && Dungeon.hero == actionHero && Dungeon.level == actionLevel) {
            actionVisitedAlchemy = true;
            itemReadyFrames = 0;
            if (((AlchemyScene) scene).agentMinCliReady()) awaitManualDialog(id, epoch);
            return;
        }
        boolean returnedFromAlchemy = actionVisitedAlchemy && Dungeon.hero == actionHero && Dungeon.level == actionLevel;
        boolean resurrected = actionStartedResurrection && Dungeon.hero == actionHero;
        boolean landed = actionStartedFall && Dungeon.hero == actionHero && actionLevel != Dungeon.level;
        boolean returnedFromVault = actionStartedVaultExit && Dungeon.hero == actionHero && actionLevel != Dungeon.level
                && Dungeon.depth == actionVaultDepth && Dungeon.branch == 0;
        boolean raidArrived = raidLoading && Dungeon.hero == actionHero && actionLevel != Dungeon.level && actionRaid.arrived();
        boolean beaconArrived = beaconLoading && Dungeon.hero == actionHero && actionLevel != Dungeon.level && actionBeaconReturn.atDestination();
        if (!(scene instanceof GameScene) || (raidLoading && !raidArrived) || (beaconLoading && !beaconArrived)
                || (epoch != actionScene && !changesFloor && !returnedFromAlchemy && !resurrected
                && !returnedFromVault && !landed && !raidArrived && !beaconArrived)) {
            control.fail(id, "ACTION_SCENE_CHANGED", true);
        } else if (world.phase().equals("dead")) {
            control.complete(id, Collections.singletonMap("outcome", "hero_dead"));
        } else if (menu.modalOpen() || world.phase().equals("resurrection")) {
            itemReadyFrames = 0;
            // The window can appear on the frame that deliberately withholds the new hero snapshot.
            if (!world.phase().equals("resurrection")
                    && (!world.phase().equals("blocked") || !GameScene.agentMinPlayerReady())) return;
            awaitManualDialog(id, epoch);
            return;
        } else if (actionAwaitedUi && control.request(id).state.equals("awaiting_input")) {
            // A manual close can race a queued UI child. Stop admitting children before completing.
            control.resume(id);
            return;
        } else if (world.ready() && (resurrected || Dungeon.hero.inputGeneration() != actionGeneration || actionLevel != Dungeon.level
                || (inFlight.operation.equals("item.use") || isAbility(inFlight) || isQuickslotAssignment(inFlight)
                || isInventoryUse(inFlight) || isExamine(inFlight)
                || inFlight.operation.equals("talent.upgrade")
                || AgentMinPlayerActions.supports(inFlight.operation)) && ++itemReadyFrames >= 2)) {
            Map<String, String> result = new LinkedHashMap<>();
            result.put("pos", Integer.toString(Dungeon.hero.pos));
            result.put("elapsed", Float.toString(Actor.absoluteTime() - actionTime));
            result.put("worldRevision", Long.toString(world.revision()));
            result.put("outcome", resurrected ? "hero_resurrected" : actionLevel != Dungeon.level ? "changed_level"
                    : inFlight.operation.equals("talent.upgrade") ? "talent_upgrade_returned"
                    : inFlight.operation.equals("item.use") || isInventoryUse(inFlight) ? "item_action_returned"
                    : inFlight.operation.equals("ability.choose") ? "ability_choice_returned"
                    : inFlight.operation.equals("ability.use") ? "ability_action_returned"
                    : isQuickslotAssignment(inFlight) ? "quickslot_assignment_returned"
                    : isExamine(inFlight) ? "examine_returned"
                    : AgentMinPlayerActions.supports(inFlight.operation) ? "action_returned"
                    : attackAction != null ? attackAction.started ? "attacked" : "not_attacked"
                    : inFlight.operation.equals("act.rest") ? "rested"
                    : inFlight.operation.equals("act.wait") ? "waited" : Dungeon.hero.pos == actionOrigin ? "not_moved" : "moved");
            control.complete(id, result);
        } else return;
        inFlight = null;
    }

    private void awaitManualDialog(String id, long epoch) {
        // The Actor thread sets a placeholder before the real resurrection window is posted.
        if (world.phase().equals("resurrection") && !(WndResurrect.instance instanceof WndResurrect)) return;
        Map<String, String> input = new LinkedHashMap<>();
        input.put("sceneId", "scene-" + epoch);
        JsonValue selection = new JsonReader().parse(selectionSnapshot.get());
        boolean supported = selection.getBoolean("available", false) && selection.getBoolean("supported", false);
        actionAwaitedUi = supported && "ui".equals(selection.getString("actionRoute", ""));
        input.put("selectionId", selection.getString("selectionId", "input-" + id));
        input.put("reason", supported ? "SELECTION_REQUIRED" : "MANUAL_INPUT_REQUIRED");
        if (selection.has("type")) input.put("type", selection.getString("type"));
        if (selection.has("actionRoute")) input.put("actionRoute", selection.getString("actionRoute"));
        if (selection.has("prompt")) input.put("prompt", selection.getString("prompt"));
        control.awaitInput(id, input);
    }

    private boolean validAmuletChoice(AgentMinCommand command, Scene scene) {
        String button = command.arguments.get("controlId");
        return amuletVisit != null && scene == amuletVisit.scene
                && Dungeon.hero == amuletVisit.hero && Dungeon.level == amuletVisit.level
                && GamesInProgress.curSlot == amuletVisit.slot
                && amuletVisit.scene.agentMinCliDecision() == AmuletScene.Decision.PENDING
                && command.operation.equals("ui.activate")
                && (AmuletScene.CLI_STAY.equals(button) || AmuletScene.CLI_EXIT.equals(button));
    }

    private void finishAmulet(Scene scene, long epoch, boolean transition) {
        AmuletVisit visit = amuletVisit;
        if (inFlight != null && dispatchActionChild(scene)) return;
        if (visit.loading && scene instanceof InterlevelScene) {
            if (transition || !((InterlevelScene) scene).agentMinLoadFailed()) return;
        } else if (transition) return;
        String id = inFlight == null ? null : inFlight.requestId;
        if (scene == visit.scene) {
            if (id != null && visit.scene.agentMinCliDecision() == AmuletScene.Decision.PENDING
                    && control.request(id).state.equals("running")) {
                Map<String, String> input = new LinkedHashMap<>();
                input.put("sceneId", "scene-" + epoch);
                input.put("reason", "SELECTION_REQUIRED");
                input.put("type", "amulet");
                input.put("actionRoute", "ui");
                control.awaitInput(id, input);
            }
            return;
        }

        // A human can close the scene while an old child request is being sent.
        if (id != null && control.request(id).state.equals("awaiting_input")) {
            control.resume(id);
            return;
        }
        if (visit.loading && scene instanceof GameScene && !world.ready()) return;
        String outcome = null;
        String error = "ACTION_SCENE_CHANGED";
        if (visit.reachedRankings(scene)) {
            if (saves.inspect(visit.slot).empty()) outcome = "amulet_victory";
            else error = "SAVE_DELETE_INCOMPLETE";
        } else if (visit.loading) {
            if (scene instanceof GameScene && visit.restored()) outcome = "amulet_stayed";
            else error = "RUN_LOAD_FAILED";
        }
        if (id != null) {
            if (outcome == null) control.fail(id, error, true);
            else {
                Map<String, String> result = new LinkedHashMap<>();
                result.put("outcome", outcome);
                result.put("sceneId", "scene-" + epoch);
                result.put("scene", scene.getClass().getSimpleName());
                if (visit.loading) result.put("worldRevision", Long.toString(world.revision()));
                control.complete(id, result);
            }
        }
        inFlight = null;
        amuletVisit = null;
    }

    private static final class AmuletVisit {
        final AmuletScene scene;
        final Hero hero = Dungeon.hero;
        final Level level = Dungeon.level;
        final int slot = GamesInProgress.curSlot, depth = Dungeon.depth, branch = Dungeon.branch;
        final long seed = Dungeon.seed;
        boolean loading;

        AmuletVisit(AmuletScene scene) { this.scene = scene; }

        boolean reachedRankings(Scene next) {
            return next instanceof RankingsScene && scene.agentMinCliDecision() == AmuletScene.Decision.EXIT
                    && Dungeon.hero == hero && GamesInProgress.curSlot == slot && Statistics.gameWon;
        }

        boolean restored() {
            // Native Continue reloads the objects, but it must restore this same slot and floor.
            return Dungeon.level != level && Dungeon.hero != null && Dungeon.hero != hero
                    && GamesInProgress.curSlot == slot && Dungeon.depth == depth && Dungeon.branch == branch
                    && Dungeon.seed == seed && Statistics.amuletObtained && Dungeon.hero.belongings.getItem(Amulet.class) != null;
        }
    }

    private boolean dispatchActionChild(Scene scene) {
        AgentMinCommand child = control.takeNext(candidate -> {
            if (candidate.operation.equals("act.stop") && inFlight.operation.equals("act.rest")) {
                Map<String, String> args = candidate.arguments;
                if (args.size() != 4 || !inFlight.requestId.equals(args.get("parentRequestId"))) return "INVALID_ARGUMENTS";
                if (!inFlight.arguments.get("runId").equals(args.get("runId"))
                        || !inFlight.arguments.get("runEpoch").equals(args.get("runEpoch"))) return "STALE_RUN";
                if (!inFlight.arguments.get("worldRevision").equals(args.get("worldRevision"))) return "STALE_WORLD";
                return scene instanceof GameScene && Dungeon.hero == actionHero && Dungeon.level == actionLevel
                        && !Game.switchingScene() && !menu.modalOpen() ? null : "NOT_READY";
            }
            if (!inFlight.requestId.equals(candidate.arguments.get("parentRequestId")))
                return "WRONG_SELECTION";
            if (amuletVisit != null) {
                if (!validAmuletChoice(candidate, scene)) return "WRONG_SELECTION";
                if (Game.switchingScene()) return "NOT_READY";
                return menu.validate(withoutParent(candidate));
            }
            if (AgentMinControlService.isUiInputOperation(candidate.operation)) {
                boolean shopInput = inFlight.operation.equals("act.interact") && menu.surfaceShopInputWindow() != null;
                if (actionDictionary == null && !shopInput) return "WRONG_SELECTION";
                if (!(scene instanceof GameScene) || scene != Game.scene() || Game.switchingScene() || !GameScene.agentMinPlayerReady()
                        || Dungeon.hero != actionHero || Dungeon.level != actionLevel) return "NOT_READY";
                if (shopInput) {
                    String button = candidate.arguments.get("controlId");
                    if (!candidate.operation.equals("ui.input") && !(candidate.operation.equals("ui.activate")
                            && ((SurfaceShopkeeper.CLI_QUERY_INPUT + ".submit").equals(button)
                            || (SurfaceShopkeeper.CLI_QUERY_INPUT + ".cancel").equals(button)))) return "WRONG_SELECTION";
                } else if (menu.dictionaryInputWindow(actionDictionary) == null) return "MODAL_BLOCKED";
                return menu.validateOperation(candidate.operation, withoutParent(candidate));
            }
            if (!candidate.operation.startsWith("selection.")) return "WRONG_SELECTION";
            if (!(scene instanceof GameScene && GameScene.agentMinPlayerReady())
                    && !(scene instanceof GameScene && world.phase().equals("resurrection") && GameScene.agentMinDefeatedAtBoundary())
                    && !(scene instanceof AlchemyScene && Dungeon.hero == actionHero && Dungeon.level == actionLevel
                    && ((AlchemyScene) scene).agentMinCliReady())) return "NOT_READY";
            return selections.validate(candidate.operation, candidate.arguments);
        });
        if (child == null) return false;
        control.markEffectsStarted(child.requestId);
        try {
            if (child.operation.equals("act.stop")) {
                // The render thread requests only an end to the rest loop; the Actor settles the current turn.
                actionHero.resting = false;
            } else if (AgentMinControlService.isUiInputOperation(child.operation)) {
                menu.executeOperation(child.operation, withoutParent(child));
            } else {
                nativeOption = child.operation.equals("selection.option") ? child : null;
                try {
                    selections.execute(child.operation, child.arguments);
                } finally {
                    nativeOption = null;
                }
            }
            if (scene instanceof GameScene && Dungeon.hero == actionHero && Dungeon.level == actionLevel) {
                actionSelectionIdentity = AgentMinSelection.sceneContinuityIdentity(scene);
            }
            inputChild = child;
        } catch (RuntimeException failure) {
            control.fail(child.requestId, AgentMinControlService.isUiInputOperation(child.operation)
                    ? "UI_CALLBACK_FAILED" : "SELECTION_CALLBACK_FAILED", true);
        }
        return true;
    }

    private static Map<String, String> withoutParent(AgentMinCommand command) {
        Map<String, String> args = new LinkedHashMap<>(command.arguments);
        args.remove("parentRequestId");
        return args;
    }

    private String validateDelete(AgentMinCommand command, Scene scene) {
        Map<String, String> args = command.arguments;
        if (!"true".equals(args.get("confirm"))) return "CONFIRM_REQUIRED";
        if (args.size() != 5 || !args.keySet().containsAll(java.util.Arrays.asList("slot", "expectedRevision", "sceneId", "uiRevision", "confirm"))) {
            return "INVALID_ARGUMENTS";
        }
        int slot;
        try { slot = Integer.parseInt(args.get("slot")); }
        catch (NumberFormatException invalid) { return "INVALID_SLOT"; }
        if (slot < 1 || slot > SaveManager.MAX_SLOTS) return "INVALID_SLOT";
        if ((runId != null || scene instanceof GameScene) && GamesInProgress.curSlot == slot) return "ACTIVE_SLOT";
        String guard = menu.validateScene(args.get("sceneId"), args.get("uiRevision"));
        if (guard != null) return guard;
        return scene instanceof TitleScene || scene instanceof StartScene ? null : "DELETE_NOT_AVAILABLE";
    }

    private void deleteSlot(AgentMinCommand command, Scene scene) {
        int slot = Integer.parseInt(command.arguments.get("slot"));
        String id = command.requestId;
        boolean started = false;
        // The checkpoint writer also locks SaveManager. Compare, invalidate and verify
        // under that same lock; do not let a queued checkpoint change the confirmed slot.
        synchronized (SaveManager.class) {
            try {
                Path actual = com.watabou.utils.FileUtils.getFileHandle(String.format("save-%03d.json", slot)).file().toPath().toAbsolutePath().normalize();
                if (!actual.equals(profile.directory().resolve(String.format(java.util.Locale.ROOT, "save-%03d.json", slot)))) {
                    control.rejectBeforeEffects(id, "PROFILE_MISMATCH"); return;
                }
                AgentMinCliSaveCatalog.Entry entry = saves.inspect(slot);
                if (entry.state.equals("unsafe") || !saves.knownDeletionLayout(slot)) { control.rejectBeforeEffects(id, "UNSAFE_SLOT"); return; }
                if (!entry.revision.equals(command.arguments.get("expectedRevision"))) { control.rejectBeforeEffects(id, "STALE_SLOT"); return; }
                if (entry.state.equals("incompatible")) { control.rejectBeforeEffects(id, "INCOMPATIBLE_SAVE"); return; }
                if (entry.empty()) { control.rejectBeforeEffects(id, "SLOT_EMPTY"); return; }
                GamesInProgress.Info info = saves.binding(entry);
                java.util.Set<String> otherSources = new java.util.HashSet<>();
                if (info != null) {
                    for (int other = 1; other <= SaveManager.MAX_SLOTS; other++) {
                        if (other == slot) continue;
                        AgentMinCliSaveCatalog.Entry candidate = saves.inspect(other);
                        if (candidate.state.equals("unsafe") || candidate.state.equals("unreadable") || candidate.state.equals("incompatible")) {
                            control.rejectBeforeEffects(id, "SOURCE_BINDING_UNKNOWN"); return;
                        }
                        GamesInProgress.Info bound = saves.binding(candidate);
                        if (bound != null) {
                            if (bound.newCycleSourceGameID.isEmpty()) { control.rejectBeforeEffects(id, "SOURCE_BINDING_UNKNOWN"); return; }
                            otherSources.add(bound.newCycleSourceGameID);
                        }
                    }
                }
                control.markEffectsStarted(id);
                started = true;
                boolean removed = Dungeon.deleteGameChecked(slot, info, () -> saves.inspect(slot).empty(), otherSources::contains);
                saveSnapshot.set(saves.snapshot());
                if (!removed) { control.fail(id, "SAVE_DELETE_INCOMPLETE", true); return; }
                if (scene instanceof StartScene) {
                    // The ordinary slot list caches its buttons when it is constructed.
                    Game.switchScene(StartScene.class);
                    inFlight = command;
                } else {
                    control.complete(id, Collections.singletonMap("slot", Integer.toString(slot)));
                }
            } catch (IOException | RuntimeException failure) {
                lastCatalogEpoch = -1;
                if (started) control.fail(id, "SAVE_DELETE_INCOMPLETE", true);
                else control.rejectBeforeEffects(id, "UNSAFE_SLOT");
            }
        }
    }

    private static boolean isSave(AgentMinCommand command) {
        return command.operation.equals("run.save") || command.operation.equals("run.menu");
    }

    private String validateSave(AgentMinCommand command, Scene scene) {
        Map<String, String> args = command.arguments;
        if (args.size() != 3 || !args.keySet().containsAll(java.util.Arrays.asList("runId", "sceneId", "uiRevision"))) {
            return "INVALID_ARGUMENTS";
        }
        if (runId == null || !runId.equals(args.get("runId"))) return "STALE_RUN";
        String guard = menu.validateView(args.get("sceneId"), args.get("uiRevision"));
        if (guard != null) return guard;
        boolean leaveAfterDeath = !command.operation.equals("run.save") && world.phase().equals("dead")
                && GameScene.agentMinDefeatedAtBoundary();
        if (!(scene instanceof GameScene) || !GameScene.agentMinPlayerReady() && !leaveAfterDeath
                || ((GameScene) scene).playerSaveState() == GameScene.PlayerSaveState.PENDING) return "NOT_READY";
        return null;
    }

    private void finishSave(Scene scene, long epoch, boolean transition, String uiRevision) {
        GameScene.PlayerSaveState saved = savingScene.playerSaveState();
        boolean leave = !inFlight.operation.equals("run.save");
        if (saved == GameScene.PlayerSaveState.FAILED) {
            control.fail(inFlight.requestId, "SAVE_FAILED", true);
        } else if (transition) {
            return;
        } else if (saved == GameScene.PlayerSaveState.PENDING && scene == savingScene) {
            return;
        } else if (saved == GameScene.PlayerSaveState.SAVED && (leave ? scene instanceof TitleScene : scene == savingScene)) {
            Map<String, String> result = new LinkedHashMap<>();
            result.put("scene", scene.getClass().getSimpleName());
            result.put("sceneId", "scene-" + epoch);
            result.put("uiRevision", uiRevision);
            result.put("runId", runId);
            if (!leave && replay != null) {
                SaveManager.SaveCommit commit = savingScene.playerSaveCommit();
                if (commit == null) {
                    control.fail(inFlight.requestId, "SAVE_FAILED", true);
                    savingScene = null;
                    inFlight = null;
                    return;
                }
                replay.remember(inFlight.requestId, commit);
                result.put("saveRevision", Long.toString(commit.revision));
                result.put("operation", "run.save");
            }
            if (leave) runId = null;
            if (inFlight.operation.equals("run.quit")) quit(inFlight.requestId);
            else control.complete(inFlight.requestId, result);
        } else {
            control.fail(inFlight.requestId, "SAVE_SCENE_CHANGED", true);
        }
        savingScene = null;
        inFlight = null;
    }

    private void quit(String id) {
        try {
            Game.instance.finish();
            quittingRequestId = id;
        } catch (RuntimeException failure) {
            control.fail(id, "QUIT_FAILED", true);
        }
    }

    void nativeFinish() {
        if (nativeOption == null || inFlight == null) return;
        quittingRequestId = nativeOption.requestId;
        quittingParentRequestId = inFlight.requestId;
    }

    void disposedNormally() {
        if (quittingRequestId == null) return;
        try { profile.confirmQuit(control.sessionId(), quittingRequestId, quittingParentRequestId); }
        catch (IOException failure) { System.err.println("正常退出回执写入失败，客户端无法确认退出结果。"); }
    }

    private void publishCatalog(Scene scene, long epoch, boolean transition) {
        boolean menuScene = canStartFrom(scene) || AgentMinRankingFlow.menuScene(scene) && runId == null;
        if (transition || !menuScene || com.badlogic.gdx.Gdx.files == null) {
            runOptions.set("{\"available\":false}");
            saveSnapshot.set("{\"available\":false,\"slots\":[]}");
            lastCatalogEpoch = -1;
            return;
        }
        long now = System.nanoTime();
        if (lastCatalogEpoch != epoch || now - lastCatalogRefresh >= 1_000_000_000L) {
            saveSnapshot.set(saves.snapshot());
            runOptions.set(canStartFrom(scene) ? AgentMinRunSetup.options(saves.dailyBlock(true)) : "{\"available\":false}");
            lastCatalogEpoch = epoch;
            lastCatalogRefresh = now;
        }
    }

    private static boolean canStartFrom(Scene scene) {
        return scene instanceof HeroSelectScene || scene instanceof TitleScene || scene instanceof StartScene;
    }

    private String validateNewRun(AgentMinCommand command, Scene scene) {
        String guard = menu.validateScene(command.arguments.get("sceneId"), command.arguments.get("uiRevision"));
        if (guard != null) return guard;
        if (!canStartFrom(scene)) return "NEW_RUN_NOT_AVAILABLE";
        if (runId != null) return "RUN_ACTIVE";
        try { return validateSetup(AgentMinRunSetup.parse(command.arguments)); }
        catch (IllegalArgumentException invalid) { return "INVALID_RUN_OPTIONS"; }
    }

    private String validateNewCycle(AgentMinCommand command, Scene scene, boolean activeRun) {
        Map<String, String> args = new LinkedHashMap<>(command.arguments);
        String slotValue = args.remove("slot"), slotRevision = args.remove("expectedRevision");
        if (args.size() != 5 || args.getOrDefault("recordId", "").isEmpty() || slotValue == null || slotRevision == null)
            return "INVALID_ARGUMENTS";
        if (activeRun || !AgentMinRankingFlow.menuScene(scene)) return "NEW_CYCLE_NOT_AVAILABLE";
        if (!"normal".equals(args.get("kind")) && !"hall".equals(args.get("kind"))) return "INVALID_RANKING_KIND";
        String guard = menu.validateScene(args.get("sceneId"), args.get("uiRevision"));
        if (guard == null) guard = menu.rankings.validate(args, scene, false);
        if (guard != null) return guard;
        if (!RankingRestart.canBegin(menu.rankings.resolve(args.get("kind"), args.get("recordId")))) return "NEW_CYCLE_INELIGIBLE";
        try {
            int slot = Integer.parseInt(slotValue);
            if (slot < 1 || slot > SaveManager.MAX_SLOTS) return "INVALID_SLOT";
            return validateNewCycleSlot(slot, slotRevision);
        } catch (NumberFormatException invalid) { return "INVALID_SLOT"; }
    }

    private String validateNewCycleSlot(int slot, String revision) {
        AgentMinCliSaveCatalog.Entry target = saves.inspect(slot);
        if (!target.revision.equals(revision)) return "STALE_SLOT";
        return target.empty() && !GamesInProgress.gameExists(slot) ? null : "SLOT_NOT_EMPTY";
    }

    private final class NewCycleAttempt {
        final Scene origin;
        final int slot;
        final String slotRevision;
        final AgentMinRankingFlow.RecordRef selected;
        final Rankings.Record source;
        final com.watabou.utils.Bundle sourceData;
        final WndRanking.RestartConfirmation confirmation;
        boolean loading;

        NewCycleAttempt(AgentMinCommand command, Scene scene) {
            origin = scene;
            slot = Integer.parseInt(command.arguments.get("slot"));
            slotRevision = command.arguments.get("expectedRevision");
            selected = menu.rankings.pin(command.arguments.get("kind"), command.arguments.get("recordId"));
            Rankings.Record record = menu.rankings.resolve(selected);
            source = RankingRestart.eligibleSource(record);
            if (source == null) throw new IllegalStateException("NEW_CYCLE_INELIGIBLE");
            sourceData = source.gameData;
            confirmation = new WndRanking.RestartConfirmation(record, () -> slot, this::validateConfirmation);
        }

        String validateConfirmation() {
            Rankings.Record record = menu.rankings.resolve(selected);
            if (record == null || source.gameData != sourceData) return "STALE_RANKING";
            Rankings.Record current = RankingRestart.eligibleSource(record);
            if (current == null) return "NEW_CYCLE_INELIGIBLE";
            if (current != source) return "STALE_RANKING";
            return validateNewCycleSlot(slot, slotRevision);
        }
    }

    private void finishNewCycle(Scene scene, long epoch, boolean transition) {
        String id = inFlight.requestId;
        if (newCycle.loading) {
            finishEntry(scene, epoch, transition);
            if (inFlight == null) newCycle = null;
            return;
        }
        if (resolveNewCycleConfirmation(id, scene, transition)) return;
        if (control.request(id).state.equals("running")) {
            Map<String, String> input = new LinkedHashMap<>();
            input.put("sceneId", "scene-" + epoch);
            input.put("selectionId", "new-cycle-" + epoch);
            input.put("confirmControlId", "ranking.restart.confirm");
            input.put("cancelControlId", "ranking.restart.cancel");
            control.awaitInput(id, input);
        }
        AgentMinCommand child = control.takeNext(candidate -> {
            Map<String, String> args = new LinkedHashMap<>(candidate.arguments);
            if (!candidate.operation.equals("ui.activate") || !id.equals(args.remove("parentRequestId"))
                    || !menu.isTopWindow(newCycle.confirmation)) return "WRONG_SELECTION";
            String controlId = args.get("controlId");
            if (!"ranking.restart.confirm".equals(controlId) && !"ranking.restart.cancel".equals(controlId)) return "WRONG_SELECTION";
            return menu.validate(args);
        });
        if (child == null) return;
        control.markEffectsStarted(child.requestId);
        Map<String, String> args = new LinkedHashMap<>(child.arguments);
        args.remove("parentRequestId");
        try {
            menu.activate(args);
            Map<String, String> data = new LinkedHashMap<>();
            data.put("parentRequestId", id);
            data.put("outcome", newCycle.confirmation.started() ? "confirmed" : "cancelled");
            synchronized (control) {
                if (newCycle.confirmation.error() == null) control.complete(child.requestId, data);
                else control.fail(child.requestId, newCycle.confirmation.error(), true);
                resolveNewCycleConfirmation(id, scene, transition);
            }
        } catch (RuntimeException failure) {
            control.fail(child.requestId, "NEW_CYCLE_START_FAILED", true);
            control.fail(id, "NEW_CYCLE_START_FAILED", true);
            newCycle = null;
            inFlight = null;
        }
    }

    private boolean resolveNewCycleConfirmation(String id, Scene scene, boolean transition) {
        boolean started = newCycle.confirmation.started();
        if (!started && newCycle.confirmation.parent == newCycle.origin && scene == newCycle.origin && !transition) {
            return false;
        }
        synchronized (control) {
            // A physical click may close the dialog while an HTTP child is queued.
            control.takeNext(candidate -> "WRONG_SELECTION");
            if (started) {
                control.resume(id);
                newCycle.loading = newRunStarted = true;
                runId = java.util.UUID.randomUUID().toString();
            } else {
                if (newCycle.confirmation.error() != null) control.fail(id, newCycle.confirmation.error(), true);
                else control.complete(id, Collections.singletonMap("outcome", "cancelled"));
                inFlight = null;
                newCycle = null;
            }
        }
        return true;
    }

    private String validateSetup(AgentMinRunSetup setup) {
        String unavailable = setup.unavailableReason();
        if (unavailable != null) return unavailable;
        AgentMinCliSaveCatalog.Entry target = saves.inspect(setup.slot);
        if (!target.empty()) return "SLOT_NOT_EMPTY";
        if (setup.daily != null) {
            String dailyBlock = saves.dailyBlock(false);
            if (dailyBlock != null) return dailyBlock;
            return setup.dailyModeError();
        }
        if (!setup.seed.isEmpty()) {
            long seed = DungeonSeed.convertFromText(setup.seed);
            for (int slot = 1; slot <= SaveManager.MAX_SLOTS; slot++) {
                AgentMinCliSaveCatalog.Entry entry = saves.inspect(slot);
                if (entry.state.equals("unsafe") || entry.state.equals("unreadable")) return "SAVE_METADATA_UNAVAILABLE";
                if (entry.conflictsWithSeed(seed)) return "DUPLICATE_UNSEEDED_RUN";
            }
        }
        return null;
    }

    private String validateContinue(AgentMinCommand command, Scene scene) {
        Map<String, String> args = command.arguments;
        if (args.size() != 4 || !args.keySet().containsAll(java.util.Arrays.asList("slot", "expectedRevision", "sceneId", "uiRevision"))) {
            return "INVALID_ARGUMENTS";
        }
        String guard = menu.validateScene(args.get("sceneId"), args.get("uiRevision"));
        if (guard != null) return guard;
        if (!(scene instanceof TitleScene || scene instanceof StartScene) || runId != null) return "CONTINUE_NOT_AVAILABLE";
        AgentMinCliSaveCatalog.Entry slot;
        try { slot = saves.inspect(Integer.parseInt(args.get("slot"))); }
        catch (IllegalArgumentException invalid) { return "INVALID_SLOT"; }
        if (!slot.revision.equals(args.get("expectedRevision"))) return "STALE_SLOT";
        if (slot.state.equals("incompatible")) return "INCOMPATIBLE_SAVE";
        if (!slot.state.equals("occupied")) return "SLOT_NOT_LOADABLE";
        return null;
    }

    private void finishEntry(Scene scene, long epoch, boolean transition) {
        if (scene instanceof InterlevelScene && ((InterlevelScene) scene).agentMinLoadFailed()) {
            control.fail(inFlight.requestId, "RUN_LOAD_FAILED", true);
            pendingSetup = null;
            inFlight = null;
            return;
        }
        if (transition) return;
        if (!newRunStarted) {
            String error = manualDuringSetup ? "MANUAL_TAKEOVER" : menu.modalOpen() ? "MODAL_BLOCKED"
                    : !(scene instanceof HeroSelectScene) ? "START_SCENE_CHANGED" : validateSetup(pendingSetup);
            if (error != null) {
                control.fail(inFlight.requestId, error, true);
                inFlight = null;
                pendingSetup = null;
                return;
            }
            try {
                pendingSetup.start((HeroSelectScene) scene);
                newRunStarted = true;
                runId = java.util.UUID.randomUUID().toString();
            } catch (RuntimeException failure) {
                control.fail(inFlight.requestId, "RUN_START_FAILED", true);
                inFlight = null;
                pendingSetup = null;
            }
            return;
        }
        if (continueStory(scene, epoch)) return;
        if (scene instanceof GameScene) {
            if (dispatchActionChild(scene)) return;
            if (menu.modalOpen() || world.phase().equals("resurrection")) { awaitManualDialog(inFlight.requestId, epoch); return; }
            if (world.phase().equals("dead")) {
                control.fail(inFlight.requestId, "HERO_DEAD", true);
                inFlight = null; pendingSetup = null;
                return;
            }
            if (!world.ready()) return;
            Map<String, String> result = new LinkedHashMap<>();
            result.put("sceneId", "scene-" + epoch);
            result.put("scene", "GameScene");
            result.put("runId", runId);
            result.put("slot", Integer.toString(GamesInProgress.curSlot));
            result.put("class", Dungeon.hero.heroClass.name());
            result.put("depth", Integer.toString(Dungeon.depth));
            result.put("branch", Integer.toString(Dungeon.branch));
            result.put("newCycle", Boolean.toString(Dungeon.newCycle));
            result.put("daily", Boolean.toString(Dungeon.daily));
            result.put("dailyReplay", Boolean.toString(Dungeon.dailyReplay));
            if (newCycle != null) {
                result.put("recordId", newCycle.source.gameID);
            }
            control.complete(inFlight.requestId, result);
            inFlight = null;
            pendingSetup = null;
        } else if (!(scene instanceof InterlevelScene)) {
            control.fail(inFlight.requestId, "RUN_START_FAILED", true);
            inFlight = null;
            pendingSetup = null;
        }
    }

    private boolean continueStory(Scene scene, long epoch) {
        if (scene instanceof InterlevelScene && ((InterlevelScene) scene).agentMinAwaitingContinue()) {
            Map<String, String> input = new LinkedHashMap<>();
            input.put("sceneId", "scene-" + epoch);
            input.put("selectionId", "story-" + epoch);
            input.put("controlId", "interlevel.continue");
            input.put("runId", runId);
            // A queued child temporarily owns the coordinator; do not overwrite it with the parent.
            if (control.request(inFlight.requestId).state.equals("running")) control.awaitInput(inFlight.requestId, input);
            AgentMinCommand child = control.takeNext(candidate -> {
                if (!candidate.operation.equals("ui.activate") || !inFlight.requestId.equals(candidate.arguments.get("parentRequestId"))
                        || !"interlevel.continue".equals(candidate.arguments.get("controlId"))) return "WRONG_SELECTION";
                return menu.validate(withoutParent(candidate));
            });
            if (child != null) {
                control.markEffectsStarted(child.requestId);
                try {
                    menu.activate(withoutParent(child));
                    inputChild = child;
                } catch (RuntimeException failure) {
                    control.fail(child.requestId, "UI_CALLBACK_FAILED", true);
                }
            }
            return true;
        }
        return false;
    }

    /** Called with copied scene metadata on the render thread; HTTP never reads Game/Dungeon. */
    public void publish(String phase, String scene, long sceneEpoch) {
        Map<String, String> copy = new LinkedHashMap<>();
        copy.put("phase", phase);
        copy.put("scene", scene);
        copy.put("sceneEpoch", Long.toString(sceneEpoch));
        copy.put("runId", runId == null ? "" : runId);
        copy.put("gameVersion", com.watabou.noosa.Game.version == null ? "" : com.watabou.noosa.Game.version);
        copy.put("gameVersionCode", Integer.toString(com.watabou.noosa.Game.versionCode));
        copy.put("profile", profile.directory().toString());
        copy.put("profileMode", options.player ? "player" : "test");
        copy.put("cloudDisabled", "true");
        copy.put("launchId", options.launchId);
        copy.put("processId", processId.matches("[0-9]+") ? processId : "");
        copy.put("publishedAtMillis", Long.toString(System.currentTimeMillis()));
        copy.put("frameNanos", Long.toString(System.nanoTime()));
        if (options.debugDiagnostics) copy.put("actorAtInput", Boolean.toString(
                phase.equals("game") && GameScene.agentMinPlayerReady()));
        status.set(Collections.unmodifiableMap(copy));
    }

    @Override public synchronized void close() {
        if (closed) return;
        closed = true;
        if (control.gameplayDiagnostics() != null) control.gameplayDiagnostics().close();
        if (evidence != null) evidence.close();
        server.close();
        try { profile.close(); }
        catch (IOException error) { System.err.println("CLI 连接文件清理失败，请在进程退出后检查资料目录。"); }
        if (Thread.currentThread() != shutdown) {
            try { Runtime.getRuntime().removeShutdownHook(shutdown); }
            catch (IllegalStateException ignored) { /* The registered hook will see closed. */ }
        }
    }
}
