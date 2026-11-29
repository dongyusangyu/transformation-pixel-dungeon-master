package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.SurfaceShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryPane;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.WndDictionaryDetail;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.WndDictionaryIndex;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.AgentMinMenuRow;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesList;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.MenuPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.WndChanges;
import com.shatteredpixel.shatteredpixeldungeon.ui.changelist.WndChangesTabbed;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Scene;
import com.watabou.noosa.ui.Component;
import java.util.*;

/** Render-thread menu adapter. Only the serialized copy crosses to HTTP workers. */
public final class AgentMinMenuUi {
    public static final String EXAMINE = "game.examine";
    public static final String RESUME_RESURRECTION = "game.resurrection.resume";
    private final IdentityHashMap<Gizmo, String> identities = new IdentityHashMap<>();
    private final Map<String, Button> buttons = new LinkedHashMap<>();
    private final Map<String, Window> inventoryOwners = new LinkedHashMap<>();
    private final Map<String, OptionSlider> sliders = new LinkedHashMap<>();
    private final Map<String, WndKeyBindings.WndChangeBinding> bindingKeys = new LinkedHashMap<>();
    private final Map<String, AgentMinMenuRow> menuRows = new LinkedHashMap<>();
    private final Map<String, String> reasons = new HashMap<>();
    private final Map<String, WindowScroll> scrolls = new LinkedHashMap<>();
    private final Map<String, WndTextInput> inputs = new LinkedHashMap<>();
    private final List<Window> gameMenuWindows = new ArrayList<>();
    private final List<Window> settingsWindows = new ArrayList<>();
    private WndRanking.WndStoredVaultItems rankingStored;
    private long nextIdentity, revision;
    private String sceneId = "scene-0", signature = "";
    private boolean transitioning, supported;
    private boolean modalOpen, defeated, canResumeResurrection;
    private Scene capturedScene;
    private Window topWindow;
    private boolean activeRun;
    private final AgentMinInventoryUi inventory = new AgentMinInventoryUi();
    public final AgentMinRankingFlow rankings = new AgentMinRankingFlow();

    public String capture(Scene scene, long epoch, boolean transition) {
        return capture(scene, epoch, transition, scene instanceof GameScene || scene instanceof AlchemyScene);
    }

    public String capture(Scene scene, long epoch, boolean transition, boolean activeRun) {
        return capture(scene, epoch, transition, activeRun, false);
    }

    public String capture(Scene scene, long epoch, boolean transition, boolean activeRun, boolean alchemyReady) {
        return capture(scene, epoch, transition, activeRun, alchemyReady, false);
    }

    public String capture(Scene scene, long epoch, boolean transition, boolean activeRun, boolean alchemyReady,
                          boolean allowResurrectionResume) {
        capturedScene = scene;
        this.activeRun = activeRun;
        topWindow = null;
        sceneId = "scene-" + epoch;
        transitioning = transition;
        // Expanding this list requires a corresponding UI/lifecycle adapter and regression test.
        supported = scene instanceof WelcomeScene || scene instanceof TitleScene
                || scene instanceof HeroSelectScene || scene instanceof StartScene || scene instanceof InterlevelScene
                || scene instanceof RankingsScene || scene instanceof HeroHallScene || scene instanceof SurfaceScene
                || activeRun && scene instanceof AmuletScene || titleInfoScene()
                || globalJournal() != null
                || scene instanceof GameScene || scene instanceof AlchemyScene;
        buttons.clear();
        inventoryOwners.clear();
        sliders.clear();
        bindingKeys.clear();
        menuRows.clear();
        reasons.clear();
        scrolls.clear();
        inputs.clear();
        gameMenuWindows.clear();
        settingsWindows.clear();
        rankingStored = null;
        modalOpen = false;
        canResumeResurrection = false;
        JsonValue tree = object();
        add(tree, "sceneId", sceneId);
        add(tree, "scene", scene == null ? "" : scene.getClass().getSimpleName());
        tree.addChild("supported", new JsonValue(supported));
        add(tree, "coverage", supported ? "partial" : "unsupported");
        tree.addChild("transitioning", new JsonValue(transition));
        JsonValue windows = new JsonValue(JsonValue.ValueType.array);
        JsonValue controls = new JsonValue(JsonValue.ValueType.array);
        JsonValue panes = new JsonValue(JsonValue.ValueType.array);
        JsonValue fields = new JsonValue(JsonValue.ValueType.array);
        tree.addChild("windows", windows);
        tree.addChild("controls", controls);
        tree.addChild("scrolls", panes);
        tree.addChild("inputs", fields);
        boolean game = scene instanceof GameScene;
        boolean alchemy = scene instanceof AlchemyScene;
        boolean whaleResult = game && !transition && WhaleChallengeRun.holdsArena() && GameScene.agentMinActorIdle();
        boolean ready = game && !transition && !whaleResult && GameScene.agentMinPlayerReady();
        defeated = game && !transition && GameScene.agentMinFinalDefeatReady();
        boolean resurrecting = game && !transition && GameScene.agentMinDefeatedAtBoundary() && WndResurrect.instance != null;
        if (game && !transition) {
            // Native modals remain blockers even while the Actor thread is between input boundaries.
            modalOpen = Game.instance != null && Game.scene() == scene
                    && (GameScene.interfaceBlockingHero() || GameScene.agentMinCellSelectorActive());
            tree.addChild("playerReady", new JsonValue(ready));
            if (ready) tree.addChild("inputBlocked", new JsonValue(modalOpen));
        }
        if (scene instanceof InterlevelScene) add(tree, "story", ((InterlevelScene) scene).agentMinStoryText());
        Set<Gizmo> live = Collections.newSetFromMap(new IdentityHashMap<Gizmo, Boolean>());
        if (supported && (!game && !alchemy || ready || defeated || resurrecting || alchemyReady || whaleResult)) {
            JournalScene journal = globalJournal();
            List<Window> modal = new ArrayList<>();
            findWindows(scene, modal);
            Window top = modal.isEmpty() ? null : modal.get(modal.size() - 1);
            topWindow = top;
            modalOpen |= top != null;
            canResumeResurrection = allowResurrectionResume && resurrecting && top instanceof WndResurrect
                    && WndResurrect.agentMinCliOwns(top);
            if (canResumeResurrection) {
                String id = identity(top, live);
                controls.addChild(control(RESUME_RESURRECTION, id, id, "button",
                        Messages.get(WndResurrect.class, "title"), ""));
            }
            if (journal != null) {
                Gizmo page = journal.agentMinCliPage();
                add(tree, "selectedTabId", journal.agentMinCliSelectedTabId());
                describeJournalPage(page, tree);
                registerScroll(journalScroll(page), null, panes, live);
            }
            if (titleInfoScene()) {
                if (scene instanceof ChangesScene) {
                    ChangesScene changes = (ChangesScene) scene;
                    add(tree, "selectedTabId", changes.agentMinCliSelectedTabId());
                    add(tree, "title", changes.agentMinCliTitle());
                    add(tree, "body", changes.agentMinCliText());
                    registerScroll(changes.agentMinCliScrollPane(), null, panes, live);
                    registerScroll(changes.agentMinCliDetailScrollPane(), null, panes, live);
                    for (ChangesScene.ChangeEntry entry : changes.agentMinCliVisibleEntries()) {
                        publishRow(entry, null, top, controls, live);
                    }
                } else {
                    AboutScene about = (AboutScene) scene;
                    add(tree, "body", about.agentMinCliText());
                    registerScroll(about.agentMinCliScrollPane(), null, panes, live);
                }
            }
            for (Window window : modal) {
                boolean examine = game && GameScene.agentMinCliOwnsExamineWindow(window);
                boolean settingsWindow = (ready || !activeRun && scene instanceof TitleScene)
                        && isNativeSettingsWindow(window);
                if (settingsWindow) settingsWindows.add(window);
                boolean gameMenu = ready && !examine && (settingsWindow || isNativeGameMenuWindow(window))
                        || whaleResult && window == top && window instanceof WhaleChallengeRun.ResultWindow
                        && ((WhaleChallengeRun.ResultWindow) window).currentResult();
                if (gameMenu) gameMenuWindows.add(window);
                boolean journalWindow = journal != null && journal.agentMinCliOwns(window);
                boolean changeDetail = titleInfoScene() && changesOwns(window);
                boolean inventoryWindow = ready && AgentMinInventoryUi.isNativeWindow(window);
                boolean skins = ownsSkins(window);
                if (!activeRun && rankingScene() && window instanceof WndRanking.WndStoredVaultItems) {
                    WndRanking.WndStoredVaultItems stored = (WndRanking.WndStoredVaultItems) window;
                    if (modal.contains(stored.agentMinCliOwner()) && stored.agentMinCliOwner().agentMinCliOwnsStoredWindow(stored)) {
                        rankingStored = stored;
                    }
                }
                boolean storedWindow = ownsRankingStored(window);
                boolean staleStored = storedWindow && !rankingStored.agentMinCliCurrent();
                boolean nativeMenu = gameMenu || journalWindow || settingsWindow || changeDetail || skins || storedWindow;
                JsonValue node = object();
                String windowId = identity(window, live);
                add(node, "instanceId", windowId);
                add(node, "sceneId", sceneId);
                if ((nativeMenu || !activeRun && scene instanceof HeroSelectScene) && window instanceof WndTextInput) {
                    WndTextInput input = (WndTextInput) window;
                    if (input.agentMinCliInputId() != null) {
                        inputs.put(windowId, input);
                        JsonValue field = object();
                        add(field, "id", input.agentMinCliInputId());
                        add(field, "instanceId", windowId);
                        add(field, "windowId", windowId);
                        add(field, "role", "textbox");
                        add(field, "text", input.agentMinCliText());
                        field.addChild("maxLength", new JsonValue(input.agentMinCliMaxLength()));
                        field.addChild("multiline", new JsonValue(input.agentMinCliMultiline()));
                        String reason = inputReason(input);
                        field.addChild("enabled", new JsonValue(reason == null));
                        add(field, "reason", reason == null ? "" : reason);
                        fields.addChild(field);
                    }
                }
                ScrollPane nativePane = null;
                if (nativeMenu || !activeRun && (scene instanceof RankingsScene || scene instanceof HeroHallScene)) {
                    if (changeDetail && window instanceof WndChanges) nativePane = ((WndChanges) window).agentMinCliScrollPane();
                    else if (changeDetail && window instanceof WndChangesTabbed) nativePane = ((WndChangesTabbed) window).agentMinCliScrollPane();
                    else if (window instanceof WndChallenges) nativePane = ((WndChallenges) window).agentMinCliScrollPane();
                    else if (window instanceof WndDailies) nativePane = ((WndDailies) window).agentMinCliScrollPane();
                    else if (window instanceof WndDictionaryDetail) nativePane = ((WndDictionaryDetail) window).agentMinCliScrollPane();
                    else if (window instanceof WndJournal) nativePane = ((WndJournal) window).agentMinCliScrollPane();
                    else if (window instanceof WndHero) nativePane = ((WndHero) window).agentMinCliScrollPane();
                    else if (window instanceof WndHeroInfo) nativePane = ((WndHeroInfo) window).agentMinCliTalentPane();
                    else if (window instanceof WndInfoSubclass) nativePane = ((WndInfoSubclass) window).agentMinCliHeroScrollPane();
                    else if (window instanceof WndInfoArmorAbility) nativePane = ((WndInfoArmorAbility) window).agentMinCliHeroScrollPane();
                    else if (window instanceof WndInfoItem) nativePane = ((WndInfoItem) window).agentMinCliScrollPane();
                    else if (settingsWindow && window instanceof WndKeyBindings) nativePane = ((WndKeyBindings) window).agentMinCliScrollPane();
                    else {
                        DictionaryPane dictionary = dictionaryPane(window);
                        if (dictionary != null) nativePane = dictionary.agentMinCliScrollPane();
                    }
                }
                if (skins) nativePane = ((WndSkins) window).agentMinCliScrollPane();
                if (window == rankingStored && !staleStored) nativePane = rankingStored.agentMinCliScrollPane();
                if (staleStored) nativePane = null;
                if (inventoryWindow) nativePane = AgentMinInventoryUi.scrollPane(window);
                registerScroll(nativePane, window, panes, live);
                Class<?> type = window.getClass();
                while (type.getSimpleName().isEmpty()) type = type.getSuperclass();
                add(node, "type", type.getSimpleName());
                node.addChild("topmost", new JsonValue(top == window));
                node.addChild("occluded", new JsonValue(top != window));
                describeBounds(window, node);
                if (window instanceof WndRanking) {
                    add(node, "recordId", ((WndRanking) window).agentMinCliRecordId());
                    node.addChild("selectedTab", new JsonValue(((WndRanking) window).agentMinCliSelectedTab()));
                } else if ((gameMenu || settingsWindow || changeDetail) && window instanceof WndTabbed) {
                    add(node, "selectedTabId", ((WndTabbed) window).agentMinCliSelectedTabId());
                }
                if (skins) add(node, "selectedControlId", ((WndSkins) window).agentMinCliSelectedControlId());
                if (window == rankingStored && !staleStored && !transition) {
                    for (WndRanking.WndStoredVaultItems.StoredRow row : rankingStored.agentMinCliVisibleRows()) {
                        publishRow(row, window, top, controls, live);
                    }
                }
                if (settingsWindow && window instanceof WndSettings) {
                    add(node, "language", Messages.lang().code());
                    add(node, "uiStyle", SPDSettings.uiStyle().name());
                    add(node, "toolbarMode", SPDSettings.toolbarMode());
                    node.addChild("hungerStyle", new JsonValue(SPDSettings.hunger()));
                } else if (settingsWindow && window instanceof WndKeyBindings) {
                    add(node, "device", ((WndKeyBindings) window).agentMinCliDevice());
                } else if (settingsWindow && window instanceof WndKeyBindings.WndChangeBinding) {
                    WndKeyBindings.WndChangeBinding editor = (WndKeyBindings.WndChangeBinding) window;
                    String reason = top != window ? "MODAL_BLOCKED" : transitioning ? "TRANSITION" : "";
                    bindingKeys.put(windowId, editor);
                    reasons.put(windowId, reason);
                    JsonValue key = control(WndKeyBindings.WndChangeBinding.CLI_KEY_CONTROL, windowId, windowId,
                            "key", KeyBindings.getKeyName(editor.agentMinCliCurrentKey()), reason);
                    add(key, "device", editor.agentMinCliDevice());
                    key.addChild("value", new JsonValue(editor.agentMinCliPreviewKey()));
                    key.addChild("currentValue", new JsonValue(editor.agentMinCliCurrentKey()));
                    controls.addChild(key);
                }
                if (gameMenu && window instanceof WndJournal) {
                    WndJournal local = (WndJournal) window;
                    if (local.agentMinCliCatalogTab().isVisible()) describeJournalPage(local.agentMinCliCatalogTab(), node);
                    else if (local.agentMinCliBadgesTab().isVisible()) describeJournalPage(local.agentMinCliBadgesTab(), node);
                } else if (nativeMenu && window instanceof WndBadge) {
                    node.addChild("unlocked", new JsonValue(((WndBadge) window).agentMinCliUnlocked()));
                }
                if (staleStored || examine && !GameScene.agentMinCliExamineWindowCurrent(window)) {
                    node.addChild("stale", new JsonValue(true));
                } else describeText(window, node);
                if (nativeMenu) {
                    node.addChild("supported", new JsonValue(true));
                    add(node, "reason", top == window ? "" : "MODAL_BLOCKED");
                    add(node, "actionRoute", "ui");
                } else if (journal != null || !settingsWindows.isEmpty()) {
                    node.addChild("supported", new JsonValue(false));
                    add(node, "reason", "MANUAL_INPUT_REQUIRED");
                } else if (alchemy || game && !(defeated && window instanceof WndGame)) {
                    if (inventoryWindow) {
                        node.addChild("supported", new JsonValue(true));
                        add(node, "reason", top == window ? "" : "MODAL_BLOCKED");
                        add(node, "actionRoute", "inventoryUi");
                        publishInventoryControls(window, controls, live);
                    } else {
                        boolean selectionReady = ready || alchemyReady || resurrecting && WndResurrect.agentMinCliOwns(window);
                        AgentMinSelection.describeWindowUi(window, top == window, selectionReady, windowId, node,
                                entry -> identity(entry, live));
                    }
                }
                windows.addChild(node);
            }
            if (whaleResult && gameMenuWindows.contains(top)) collectButtons(top, top, top, controls, live);
            else if (!game && !alchemy || defeated) collectButtons(scene, null, top, controls, live);
            else if (ready) {
                for (Gizmo child : scene.members) {
                    if (child instanceof MenuPane || child instanceof StatusPane || child instanceof Toolbar) {
                        collectButtons(child, null, top, controls, live);
                    }
                }
                for (Window window : gameMenuWindows) collectButtons(window, window, top, controls, live);
                if (top == null) publishInventoryControls(null, controls, live);
            }
            if (top == null && (ready || alchemyReady)) {
                JsonValue surface = AgentMinSelection.describeSurfaceUi(scene, sceneId, entry -> identity(entry, live));
                if (surface != null) tree.addChild("selectionSurface", surface);
            }
        }
        JsonValue bagView = inventory.capture(topWindow, ready, gameMenuWindows.contains(topWindow),
                entry -> identity(entry, live));
        if (game) {
            tree.addChild("inventoryUi", bagView);
            String blocked = inventoryOpenReason("inventory");
            tree.addChild("canOpenInventory", new JsonValue(blocked == null));
            add(tree, "inventoryOpenReason", blocked == null ? "" : blocked);
            String quickBlocked = inventoryOpenReason("quickbag");
            tree.addChild("canOpenQuickBag", new JsonValue(quickBlocked == null));
            add(tree, "quickBagOpenReason", quickBlocked == null ? "" : quickBlocked);
        }
        tree.addChild("canBack", new JsonValue(backReason() == null));
        identities.keySet().retainAll(live);
        String current = tree.toJson(JsonWriter.OutputType.json);
        if (!current.equals(signature)) { signature = current; revision++; }
        add(tree, "uiRevision", Long.toString(revision));
        tree.addChild("rankings", rankings.capture(scene, activeRun, transition, modalOpen));
        return tree.toJson(JsonWriter.OutputType.json);
    }

    private JournalScene globalJournal() {
        return !activeRun && capturedScene instanceof JournalScene ? (JournalScene) capturedScene : null;
    }

    private boolean titleInfoScene() {
        return !activeRun && (capturedScene instanceof ChangesScene || capturedScene instanceof AboutScene);
    }

    private boolean changesOwns(Window window) {
        return capturedScene instanceof ChangesScene && ((ChangesScene) capturedScene).agentMinCliOwns(window);
    }

    private boolean ownsSkins(Window window) {
        return !activeRun && capturedScene instanceof HeroSelectScene
                && ((HeroSelectScene) capturedScene).agentMinCliOwnsSkins(window);
    }

    private boolean rankingScene() {
        return capturedScene instanceof RankingsScene || capturedScene instanceof HeroHallScene;
    }

    private boolean ownsRankingStored(Window window) {
        return rankingStored != null && (window == rankingStored || rankingStored.agentMinCliOwnsInfo(window));
    }

    public static boolean quickslotAssignment(String semanticId) {
        return semanticId != null && semanticId.startsWith("game.quickslot.assign.");
    }

    private void publishInventoryControls(Window owner, JsonValue result, Set<Gizmo> live) {
        for (Button button : AgentMinInventoryUi.controls(owner)) {
            String id = identity(button, live);
            String reason = AgentMinInventoryUi.controlReason(owner, button, topWindow);
            String text = button instanceof InventorySlot ? ((InventorySlot) button).item().name()
                    : button.agentMinControlText();
            buttons.put(id, button);
            inventoryOwners.put(id, owner);
            reasons.put(id, reason == null ? "" : reason);
            result.addChild(control(button.agentMinControlId(), id, owner == null ? sceneId : identity(owner, live),
                    "button", text, reason == null ? "" : reason));
        }
    }

    private static ScrollPane journalScroll(Gizmo page) {
        if (page instanceof DictionaryPane) return ((DictionaryPane) page).agentMinCliScrollPane();
        if (page instanceof WndJournal.GuideTab) return ((WndJournal.GuideTab) page).agentMinCliScrollPane();
        if (page instanceof WndJournal.CatalogTab) return ((WndJournal.CatalogTab) page).agentMinCliScrollPane();
        if (page instanceof WndJournal.AlchemyTab) return ((WndJournal.AlchemyTab) page).agentMinCliScrollPane();
        return null;
    }

    private static void describeJournalPage(Gizmo page, JsonValue node) {
        if (page instanceof WndJournal.CatalogTab) {
            add(node, "catalogCategory", ((WndJournal.CatalogTab) page).agentMinCliCategory());
        } else if (page instanceof WndJournal.BadgesTab) {
            add(node, "badgeScope", ((WndJournal.BadgesTab) page).agentMinCliScope());
        } else if (page instanceof WndJournal.AlchemyTab) {
            WndJournal.AlchemyTab alchemy = (WndJournal.AlchemyTab) page;
            add(node, "title", alchemy.agentMinCliPageTitle());
            add(node, "body", alchemy.agentMinCliPageText());
        }
    }

    private void registerScroll(ScrollPane nativePane, Window window, JsonValue panes, Set<Gizmo> live) {
        if (nativePane == null || !nativePane.exists || !nativePane.isVisible() || nativePane.height() <= 0) return;
        String id = identity(nativePane, live);
        WindowScroll scroll = new WindowScroll(window, nativePane);
        scrolls.put(id, scroll);
        JsonValue pane = object();
        add(pane, "id", id);
        add(pane, "windowId", window == null ? sceneId : identity(window, live));
        add(pane, "axis", "vertical");
        pane.addChild("offset", new JsonValue(scroll.offset()));
        pane.addChild("maxOffset", new JsonValue(scroll.maxOffset()));
        pane.addChild("pageSize", new JsonValue(scroll.pageSize()));
        pane.addChild("up", new JsonValue(scrollReason(scroll, "up") == null));
        pane.addChild("down", new JsonValue(scrollReason(scroll, "down") == null));
        panes.addChild(pane);
    }

    public String validate(Map<String, String> arguments) {
        if (arguments.size() != 4 || !arguments.keySet().containsAll(
                Arrays.asList("sceneId", "uiRevision", "controlId", "instanceId"))) return "INVALID_ARGUMENTS";
        if (!sceneId.equals(arguments.get("sceneId"))) return "STALE_SCENE";
        if (!Long.toString(revision).equals(arguments.get("uiRevision"))) return "STALE_UI";
        if (transitioning) return "TRANSITION";
        if (!supported) return "UNSUPPORTED_UI";
        AgentMinMenuRow row = menuRows.get(arguments.get("instanceId"));
        if (row != null) {
            if (!row.agentMinCliId().equals(arguments.get("controlId"))) return "CONTROL_NOT_FOUND";
            String reason = reasons.get(arguments.get("instanceId"));
            if (reason.isEmpty() && row instanceof WndRanking.WndStoredVaultItems.StoredRow) {
                return ((WndRanking.WndStoredVaultItems.StoredRow) row).agentMinCliInputCurrent() ? null : "STALE_RANKING";
            }
            return !reason.isEmpty() ? reason : row.agentMinCliAvailable() ? null : "CONTROL_UNAVAILABLE";
        }
        Button button = buttons.get(arguments.get("instanceId"));
        if (button == null || !button.agentMinControlId().equals(arguments.get("controlId"))) return "CONTROL_NOT_FOUND";
        String reason = reasons.get(arguments.get("instanceId"));
        if (!reason.isEmpty()) return reason;
        if (inventoryOwners.containsKey(arguments.get("instanceId"))) {
            return AgentMinInventoryUi.controlReason(inventoryOwners.get(arguments.get("instanceId")), button);
        }
        if (!itemAvailable(topWindow, button)) return "CONTROL_UNAVAILABLE";
        return dailyDetailCurrent(topWindow, button) ? null : "STALE_RANKING";
    }

    private static boolean itemAvailable(Window owner, Button button) {
        if (EXAMINE.equals(button.agentMinControlId())) {
            Toolbar toolbar = GameScene.agentMinCliToolbar();
            return toolbar != null && toolbar.agentMinCliExamineAvailable();
        }
        if (owner instanceof WndInfoTalent) return ((WndInfoTalent) owner).agentMinCliOptionEnabled(button);
        if (owner instanceof WndSkins) return ((WndSkins) owner).agentMinCliOptionCurrent(button);
        if (owner instanceof WndRanking && "ranking.stored.open".equals(button.agentMinControlId())) {
            return ((WndRanking) owner).agentMinCliStoredOpenCurrent(button);
        }
        return !(owner instanceof WndBag && button instanceof InventorySlot)
                || ((WndBag) owner).agentMinCliItemAvailable((InventorySlot) button);
    }

    public void activate(Map<String, String> arguments) {
        String error = validate(arguments);
        if (error != null) throw new IllegalStateException(error);
        String id = arguments.get("instanceId");
        AgentMinMenuRow row = menuRows.get(id);
        if (inventoryOwners.containsKey(id)) AgentMinInventoryUi.activateControl(inventoryOwners.get(id), buttons.get(id));
        else if (EXAMINE.equals(arguments.get("controlId"))) GameScene.agentMinCliToolbar().agentMinCliExamine();
        else if (row == null) buttons.get(id).agentMinActivate();
        else row.agentMinCliOpen();
    }

    public AgentMinInventoryUi.ItemAction inventoryItemAction(String instanceId) {
        return AgentMinInventoryUi.itemAction(inventoryOwners.get(instanceId), buttons.get(instanceId));
    }

    public String validateScene(String expectedScene, String expectedRevision) {
        String guard = validateView(expectedScene, expectedRevision);
        if (guard != null) return guard;
        return supported ? null : "UNSUPPORTED_UI";
    }

    public String validateView(String expectedScene, String expectedRevision) {
        if (!sceneId.equals(expectedScene)) return "STALE_SCENE";
        if (!Long.toString(revision).equals(expectedRevision)) return "STALE_UI";
        if (transitioning) return "TRANSITION";
        return modalOpen ? "MODAL_BLOCKED" : null;
    }

    public boolean modalOpen() { return modalOpen; }
    public boolean isTopWindow(Window window) { return window != null && topWindow == window; }

    public String validateResurrectionResume(Map<String, String> args) {
        if (args.size() != 4 || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "controlId", "instanceId")))
            return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        if (!canResumeResurrection || Game.scene() != capturedScene || !GameScene.agentMinDefeatedAtBoundary()
                || !WndResurrect.agentMinCliOwns(topWindow)) return "CONTROL_UNAVAILABLE";
        return args.get("instanceId").equals(identities.get(topWindow)) ? null : "STALE_UI";
    }

    public WndDictionaryIndex openedDictionary(Scene scene) {
        if (scene != capturedScene || !(scene instanceof GameScene)) return null;
        // GameScene.show attaches the item window synchronously, after the last published snapshot.
        List<Gizmo> members = scene.members;
        for (int i = members.size() - 1; i >= 0; i--) {
            Gizmo child = members.get(i);
            if (child instanceof Window && child.exists && child.isVisible()) {
                return child.getClass() == WndDictionaryIndex.class ? (WndDictionaryIndex) child : null;
            }
        }
        return null;
    }

    public Window dictionaryInputWindow(WndDictionaryIndex root) {
        if (root == null || !gameMenuWindows.contains(root) || !gameMenuWindows.contains(topWindow)) return null;
        return topWindow == root || root.pane().agentMinCliOwns(topWindow) ? topWindow : null;
    }

    public Window surfaceShopInputWindow() {
        return gameMenuWindows.contains(topWindow) && isSurfaceShopInput(topWindow) ? topWindow : null;
    }

    private static boolean isSurfaceShopInput(Window window) {
        return window instanceof WndTextInput
                && SurfaceShopkeeper.CLI_QUERY_INPUT.equals(((WndTextInput) window).agentMinCliInputId());
    }

    public String validateOperation(String operation, Map<String, String> args) {
        switch (operation) {
            case "ui.activate": return validate(args);
            case "ui.back": return validateBack(args);
            case "ui.open": return validateOpen(args);
            case "ui.tab": return validateTab(args);
            case "ui.scroll": return validateScroll(args);
            case "ui.input": return validateInput(args);
            case "ui.set": return validateSet(args);
            default: return "UNSUPPORTED_OPERATION";
        }
    }

    public void executeOperation(String operation, Map<String, String> args) {
        switch (operation) {
            case "ui.activate": activate(args); break;
            case "ui.back": back(args); break;
            case "ui.open": open(args); break;
            case "ui.tab": tab(args); break;
            case "ui.scroll": scroll(args); break;
            case "ui.input": input(args); break;
            case "ui.set": set(args); break;
            default: throw new IllegalArgumentException("UNSUPPORTED_OPERATION");
        }
    }


    public String validateOpen(Map<String, String> args) {
        if (args.size() != 3 || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "target"))) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        String target = args.get("target");
        return "inventory".equals(target) || "quickbag".equals(target) ? inventoryOpenReason(target) : "UNSUPPORTED_UI";
    }

    private String inventoryOpenReason(String target) {
        if (transitioning) return "TRANSITION";
        if (!(capturedScene instanceof GameScene)) return "UNSUPPORTED_UI";
        return modalOpen && inventory.instanceId() == null ? "MODAL_BLOCKED" : inventory.openReason(target);
    }

    public void open(Map<String, String> args) {
        String error = validateOpen(args);
        if (error != null) throw new IllegalStateException(error);
        inventory.open(args.get("target"));
    }

    public String validateTab(Map<String, String> args) {
        if (args.size() != 4 || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "instanceId", "tab"))) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        if (!(capturedScene instanceof GameScene)) return "UNSUPPORTED_UI";
        if (modalOpen && inventory.instanceId() == null) return "MODAL_BLOCKED";
        return inventory.tabReason(args.get("instanceId"), args.get("tab"));
    }

    public void tab(Map<String, String> args) {
        String error = validateTab(args);
        if (error != null) throw new IllegalStateException(error);
        inventory.selectTab(args.get("tab"));
    }

    public String validateScroll(Map<String, String> args) {
        if (args.size() != 4 || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "pane", "direction"))) return "INVALID_ARGUMENTS";
        String direction = args.get("direction");
        if (!"up".equals(direction) && !"down".equals(direction)) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        boolean gameMenu = capturedScene instanceof GameScene && !gameMenuWindows.isEmpty();
        if (!gameMenu && !AgentMinInventoryUi.isNativeWindow(topWindow)
                && settingsWindows.isEmpty() && globalJournal() == null && !titleInfoScene() && !ownsSkins(topWindow)
                && (activeRun || !rankingScene())) return "UNSUPPORTED_UI";
        WindowScroll scroll = scrolls.get(args.get("pane"));
        return scroll == null ? "CONTROL_NOT_FOUND" : scrollReason(scroll, direction);
    }

    private String scrollReason(WindowScroll scroll, String direction) {
        if (transitioning) return "TRANSITION";
        if (scroll.window != topWindow) return "MODAL_BLOCKED";
        if (!scroll.pane.isActive()) return "DISABLED";
        boolean available = "up".equals(direction) ? scroll.offset() > 0 : scroll.offset() < scroll.maxOffset();
        return available ? null : "SCROLL_BOUNDARY";
    }

    public void scroll(Map<String, String> args) {
        String error = validateScroll(args);
        if (error != null) throw new IllegalStateException(error);
        WindowScroll scroll = scrolls.get(args.get("pane"));
        float step = ("up".equals(args.get("direction")) ? -1 : 1) * scroll.pageSize();
        scroll.pane.scrollTo(scroll.pane.content().camera.scroll.x, scroll.offset() + step);
    }

    private String validateSet(Map<String, String> args) {
        if (args.size() != 5 || !args.keySet().containsAll(
                Arrays.asList("sceneId", "uiRevision", "controlId", "instanceId", "value"))) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        String id = args.get("instanceId");
        OptionSlider slider = sliders.get(id);
        WndKeyBindings.WndChangeBinding key = bindingKeys.get(id);
        String controlId = slider != null ? slider.agentMinControlId()
                : key != null ? WndKeyBindings.WndChangeBinding.CLI_KEY_CONTROL : null;
        if (controlId == null || !controlId.equals(args.get("controlId"))) return "CONTROL_NOT_FOUND";
        String reason = reasons.get(id);
        if (!reason.isEmpty()) return reason;
        try {
            int value = Integer.parseInt(args.get("value"));
            boolean valid = key != null ? key.agentMinCliAcceptsKey(value)
                    : value >= slider.minValue() && value <= slider.maxValue();
            return valid ? null : "INVALID_ARGUMENTS";
        } catch (NumberFormatException invalid) {
            return "INVALID_ARGUMENTS";
        }
    }

    private void set(Map<String, String> args) {
        String error = validateSet(args);
        if (error != null) throw new IllegalStateException(error);
        String id = args.get("instanceId");
        int value = Integer.parseInt(args.get("value"));
        WndKeyBindings.WndChangeBinding key = bindingKeys.get(id);
        if (key != null) key.agentMinCliSetKey(value);
        else sliders.get(id).agentMinSetValue(value);
    }

    public String validateInput(Map<String, String> args) {
        boolean fill = args.containsKey("text");
        boolean submit = args.containsKey("submit");
        if (!args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision", "instanceId"))
                || args.size() != 3 + (fill ? 1 : 0) + (submit ? 1 : 0)
                || !fill && !submit || submit && !"true".equals(args.get("submit"))) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        if (capturedScene instanceof GameScene ? gameMenuWindows.isEmpty()
                : globalJournal() == null && (activeRun || !(capturedScene instanceof HeroSelectScene))) return "UNSUPPORTED_UI";
        WndTextInput input = inputs.get(args.get("instanceId"));
        if (input == null) return "CONTROL_NOT_FOUND";
        String reason = inputReason(input);
        if (reason != null) return reason;
        return fill ? input.agentMinCliTextError(args.get("text")) : null;
    }

    private String inputReason(WndTextInput input) {
        if (transitioning) return "TRANSITION";
        if (input != topWindow) return "MODAL_BLOCKED";
        return input.isActive() ? null : "DISABLED";
    }

    public void input(Map<String, String> args) {
        String error = validateInput(args);
        if (error != null) throw new IllegalStateException(error);
        WndTextInput input = inputs.get(args.get("instanceId"));
        if (args.containsKey("text")) input.agentMinCliFill(args.get("text"));
        if (args.containsKey("submit")) input.agentMinCliSubmit();
    }

    public String validateBack(Map<String, String> args) {
        boolean pinned = args.containsKey("instanceId");
        if (args.size() != (pinned ? 3 : 2) || !args.keySet().containsAll(Arrays.asList("sceneId", "uiRevision"))) return "INVALID_ARGUMENTS";
        String guard = revisionGuard(args);
        if (guard != null) return guard;
        if (titleInfoScene()) {
            String reason = backReason();
            if (reason != null) return reason;
            if (pinned != (topWindow != null)) return "INVALID_ARGUMENTS";
            return !pinned || args.get("instanceId").equals(identities.get(topWindow)) ? null : "MODAL_BLOCKED";
        }
        if (globalJournal() != null) {
            String reason = backReason();
            if (reason == null || "NOT_CANCELLABLE".equals(reason)) {
                if (pinned != (topWindow != null)) return "INVALID_ARGUMENTS";
                if (pinned && !args.get("instanceId").equals(identities.get(topWindow))) return "MODAL_BLOCKED";
            }
            return reason;
        }
        if (settingsWindows.contains(topWindow)) {
            if (!pinned) return "INVALID_ARGUMENTS";
            return args.get("instanceId").equals(identities.get(topWindow)) ? backReason() : "MODAL_BLOCKED";
        }
        if (ownsSkins(topWindow) || ownsRankingStored(topWindow)) {
            if (!pinned) return "INVALID_ARGUMENTS";
            return args.get("instanceId").equals(identities.get(topWindow)) ? null : "MODAL_BLOCKED";
        }
        if (capturedScene instanceof GameScene && !deathMenuOnTop()) {
            if (gameMenuWindows.contains(topWindow)) {
                if (!pinned) return "INVALID_ARGUMENTS";
                return args.get("instanceId").equals(identities.get(topWindow)) ? backReason() : "MODAL_BLOCKED";
            }
            String reason = backReason();
            if (reason != null) return reason;
            return pinned ? inventory.closeReason(args.get("instanceId")) : "INVALID_ARGUMENTS";
        }
        if (!settingsWindows.isEmpty()) return "MANUAL_INPUT_REQUIRED";
        if (pinned) return "INVALID_ARGUMENTS";
        return backReason();
    }

    private String revisionGuard(Map<String, String> args) {
        if (!sceneId.equals(args.get("sceneId"))) return "STALE_SCENE";
        if (!Long.toString(revision).equals(args.get("uiRevision"))) return "STALE_UI";
        return transitioning ? "TRANSITION" : null;
    }

    public void back(Map<String, String> args) {
        String error = validateBack(args);
        if (error != null) throw new IllegalStateException(error);
        if (capturedScene instanceof GameScene && !deathMenuOnTop() && !gameMenuWindows.contains(topWindow)) inventory.close();
        else if (topWindow != null) topWindow.onBackPressed();
        else if (globalJournal() != null) globalJournal().agentMinCliBack();
        else if (titleInfoScene() && capturedScene instanceof ChangesScene) ((ChangesScene) capturedScene).agentMinCliBack();
        else if (titleInfoScene() && capturedScene instanceof AboutScene) ((AboutScene) capturedScene).agentMinCliBack();
        else if (capturedScene instanceof RankingsScene) ((RankingsScene) capturedScene).agentMinCliBack();
        else ((HeroHallScene) capturedScene).agentMinCliBack();
    }

    private String backReason() {
        if (transitioning) return "TRANSITION";
        if (deathMenuOnTop()) return null;
        if (titleInfoScene()) return topWindow == null || changesOwns(topWindow) ? null : "MANUAL_INPUT_REQUIRED";
        if (ownsSkins(topWindow)) return null;
        if (topWindow instanceof WndKeyBindings && settingsWindows.contains(topWindow)) return "NOT_CANCELLABLE";
        if (capturedScene instanceof GameScene) {
            if (gameMenuWindows.contains(topWindow)) {
                return topWindow instanceof WndTextInput || topWindow instanceof WndDictionaryDetail ? "NOT_CANCELLABLE" : null;
            }
            if (!settingsWindows.isEmpty()) return "MANUAL_INPUT_REQUIRED";
            return modalOpen && inventory.instanceId() == null ? "MODAL_BLOCKED" : inventory.closeReason(inventory.instanceId());
        }
        if (!activeRun && capturedScene instanceof InterlevelScene
                && ((InterlevelScene) capturedScene).agentMinLoadFailed() && topWindow instanceof WndError) return null;
        if (!settingsWindows.isEmpty()) return settingsWindows.contains(topWindow) ? null : "MANUAL_INPUT_REQUIRED";
        JournalScene journal = globalJournal();
        if (journal != null) {
            if (topWindow == null) return null;
            if (!journal.agentMinCliOwns(topWindow)) return "MANUAL_INPUT_REQUIRED";
            return topWindow instanceof WndTextInput || topWindow instanceof WndDictionaryDetail ? "NOT_CANCELLABLE" : null;
        }
        if (activeRun || !rankingScene()) return "UNSUPPORTED_UI";
        return topWindow == null || rankingWindow(topWindow) ? null : "MANUAL_INPUT_REQUIRED";
    }

    private boolean deathMenuOnTop() {
        return defeated && topWindow instanceof WndGame;
    }

    private boolean isNativeSettingsWindow(Window window) {
        if (window instanceof WndSettings) return true;
        for (Window parent : settingsWindows) {
            if (parent instanceof WndSettings && ((WndSettings) parent).agentMinCliOwns(window)) return true;
            if (parent instanceof WndKeyBindings && ((WndKeyBindings) parent).agentMinCliOwns(window)) return true;
            if (parent instanceof WndKeyBindings.WndChangeBinding
                    && ((WndKeyBindings.WndChangeBinding) parent).agentMinCliOwns(window)) return true;
        }
        return false;
    }

    private boolean isNativeGameMenuWindow(Window window) {
        if (window instanceof WndGame || window instanceof WndHero || dictionaryPane(window) != null
                || isSurfaceShopInput(window)) return true;
        if (window instanceof WndChallenges) return ((WndChallenges) window).agentMinCliScrollPane() != null;
        for (Window parent : gameMenuWindows) {
            if (parent instanceof WndChallenges && ((WndChallenges) parent).agentMinCliOwnsInfo(window)) return true;
            if (parent instanceof WndJournal && ((WndJournal) parent).agentMinCliOwns(window)) return true;
            if (parent instanceof WndHero && ((WndHero) parent).agentMinCliOwns(window)) return true;
            if (parent instanceof WndHeroInfo && ((WndHeroInfo) parent).agentMinCliOwns(window)) return true;
            if (window instanceof WndInfoTalent && ((WndInfoTalent) window).agentMinCliBelongsTo(parent)) return true;
            DictionaryPane pane = dictionaryPane(parent);
            if (pane != null && pane.agentMinCliOwns(window)) return true;
        }
        return false;
    }

    private static DictionaryPane dictionaryPane(Window owner) {
        if (owner instanceof WndJournal) return ((WndJournal) owner).agentMinCliDictionaryPane();
        return owner != null && owner.getClass() == WndDictionaryIndex.class
                ? ((WndDictionaryIndex) owner).pane() : null;
    }

    private boolean rankingWindow(Window window) {
        return window instanceof WndRanking || window instanceof WndChallenges || window instanceof WndMessage
                || window instanceof WndTitledMessage || window instanceof WndOptions || window instanceof WndDailies
                || ownsRankingStored(window);
    }

    private static boolean dailyDetailCurrent(Window owner, Button button) {
        return !(owner instanceof WndDailies)
                || ((WndDailies) owner).agentMinCliDetailCurrent(button.agentMinControlId());
    }

    private String identity(Gizmo value, Set<Gizmo> live) {
        live.add(value);
        String id = identities.get(value);
        if (id == null) { id = "ui-" + (++nextIdentity); identities.put(value, id); }
        return id;
    }

    private void collectButtons(Gizmo node, Window owner, Window top, JsonValue result, Set<Gizmo> live) {
        if (node == null || !node.exists) return;
        JournalScene journal = globalJournal();
        if (node instanceof Window) {
            owner = (Window) node;
            if (titleInfoScene() && !changesOwns(owner)) return;
            if (journal != null && !journal.agentMinCliOwns(owner)) return;
            if (capturedScene instanceof TitleScene && !settingsWindows.isEmpty() && !settingsWindows.contains(owner)) return;
            if (owner instanceof WndSkins && !ownsSkins(owner)) return;
        }
        boolean scenePage = owner == null && journal != null && node == journal.agentMinCliPage();
        if (node instanceof WndHero.BuffSlot) {
            WndHero.BuffSlot row = (WndHero.BuffSlot) node;
            if (gameMenuWindows.contains(owner) && row.isVisible() && !offscreen(row, owner)) {
                publishRow(row, owner, top, result, live);
            }
            return;
        }
        if (node instanceof WndKeyBindings && settingsWindows.contains(owner)) {
            for (WndKeyBindings.BindingSlot slot : ((WndKeyBindings) node).agentMinCliVisibleSlots()) {
                publishRow(slot, owner, top, result, live).addChild("keyCode", new JsonValue(slot.keyCode()));
            }
        }
        if (node instanceof OptionSlider && owner instanceof WndSettings && settingsWindows.contains(owner)) {
            OptionSlider slider = (OptionSlider) node;
            if (slider.agentMinControlId() != null) {
                String id = identity(slider, live);
                String reason = !slider.isVisible() ? "HIDDEN" : !slider.isActive() ? "DISABLED"
                        : top != owner ? "MODAL_BLOCKED" : transitioning ? "TRANSITION"
                        : offscreen(slider, owner) ? "OFFSCREEN" : "";
                sliders.put(id, slider);
                reasons.put(id, reason);
                JsonValue control = control(slider.agentMinControlId(), id, identity(owner, live),
                        "slider", slider.agentMinControlText(), reason);
                control.addChild("value", new JsonValue(slider.getSelectedValue()));
                control.addChild("min", new JsonValue(slider.minValue()));
                control.addChild("max", new JsonValue(slider.maxValue()));
                result.addChild(control);
                return;
            }
        }
        if (node instanceof Button && ((Button) node).agentMinControlId() != null) {
            Button button = (Button) node;
            String semanticId = button.agentMinControlId();
            boolean game = capturedScene instanceof GameScene;
            boolean gameRootControl = owner == null && ("game.menu".equals(semanticId) || WndHero.CLI_OPEN.equals(semanticId)
                    || EXAMINE.equals(semanticId) || quickslotAssignment(semanticId));
            if (game && (defeated ? !semanticId.startsWith("death.")
                    : !(gameRootControl || gameMenuWindows.contains(owner)))) return;
            if (game && semanticId.startsWith("hero.") && (!gameMenuWindows.contains(owner) || !button.isVisible())) return;
            if (activeRun && ("menu.journal".equals(semanticId) || "menu.settings".equals(semanticId))) return;
            if (journal != null && !semanticId.startsWith("journal.")) return;
            if (semanticId.startsWith("settings.") && !settingsWindows.contains(owner)) return;
            if (!game && journal == null && (owner instanceof WndJournal || semanticId.startsWith("journal.dictionary."))) return;
            String id = identity(button, live);
            String reason = rankingScene() && (activeRun || top != null && !rankingWindow(top)) ? "MANUAL_INPUT_REQUIRED"
                    : !button.isVisible() ? "HIDDEN" : !button.isActive() ? "DISABLED"
                    : top != null && owner != top || game && !defeated && owner == null && modalOpen ? "MODAL_BLOCKED"
                    : transitioning ? "TRANSITION"
                    : game && WndGame.CLI_RETURN_TITLE.equals(semanticId)
                        && ((GameScene) capturedScene).playerSaveState() == GameScene.PlayerSaveState.PENDING ? "NOT_READY"
                    : offscreen(button, owner) ? "OFFSCREEN" : !itemAvailable(owner, button) ? "DISABLED"
                    : !dailyDetailCurrent(owner, button) ? "STALE_RANKING" : "";
            buttons.put(id, button);
            reasons.put(id, reason);
            String role = semanticId.contains(".tab.") ? "tab" : button instanceof CheckBox ? "checkbox" : "button";
            JsonValue control = control(semanticId, id, owner == null ? sceneId : identity(owner, live),
                    role, button.agentMinControlText(), reason);
            if (button instanceof CheckBox) control.addChild("checked", new JsonValue(((CheckBox) button).checked()));
            if (owner instanceof WndSkins) control.addChild("selected", new JsonValue(
                    semanticId.equals(((WndSkins) owner).agentMinCliSelectedControlId())));
            result.addChild(control);
        }
        if (node instanceof Group && ((Group) node).members != null) {
            ScrollPane dedicatedPane = null;
            if (node instanceof DictionaryPane) {
                if (!node.isVisible() || !scenePage && (!gameMenuWindows.contains(owner) || node != dictionaryPane(owner))) return;
                DictionaryPane dictionary = (DictionaryPane) node;
                dedicatedPane = dictionary.agentMinCliScrollPane();
                for (DictionaryPane.DictionaryResultItem row : dictionary.agentMinCliVisibleRows()) {
                    publishRow(row, owner, top, result, live);
                }
            } else if (node instanceof WndJournal.GuideTab) {
                if (!node.isVisible() || !scenePage && (!(owner instanceof WndJournal) || !gameMenuWindows.contains(owner)
                        || node != ((WndJournal) owner).agentMinCliGuideTab())) return;
                WndJournal.GuideTab guide = (WndJournal.GuideTab) node;
                dedicatedPane = guide.agentMinCliScrollPane();
                for (WndJournal.GuideTab.GuidePage row : guide.agentMinCliVisiblePages()) {
                    publishRow(row, owner, top, result, live);
                }
            } else if (node instanceof WndJournal.NotesTab) {
                if (!(owner instanceof WndJournal) || !gameMenuWindows.contains(owner)
                        || node != ((WndJournal) owner).agentMinCliNotesTab() || !node.isVisible()) return;
                WndJournal.NotesTab notes = (WndJournal.NotesTab) node;
                dedicatedPane = notes.agentMinCliScrollPane();
                collectButtons(notes.agentMinCliAddButton(), owner, top, result, live);
                for (WndJournal.NotesTab.NoteRow row : notes.agentMinCliVisibleRows()) {
                    publishRow(row, owner, top, result, live);
                }
            } else if (node instanceof WndJournal.AlchemyTab) {
                if (!node.isVisible() || !scenePage && (!(owner instanceof WndJournal) || !gameMenuWindows.contains(owner)
                        || node != ((WndJournal) owner).agentMinCliAlchemyTab())) return;
                WndJournal.AlchemyTab alchemy = (WndJournal.AlchemyTab) node;
                for (QuickRecipe recipe : alchemy.agentMinCliVisibleRecipes()) {
                    collectButtons(recipe, owner, top, result, live);
                }
                for (Gizmo child : alchemy.members) {
                    if (!(child instanceof ScrollPane)) collectButtons(child, owner, top, result, live);
                }
                return;
            } else if (node instanceof WndJournal.CatalogTab) {
                if (!node.isVisible() || !scenePage && (!(owner instanceof WndJournal) || !gameMenuWindows.contains(owner)
                        || node != ((WndJournal) owner).agentMinCliCatalogTab())) return;
                WndJournal.CatalogTab catalog = (WndJournal.CatalogTab) node;
                dedicatedPane = catalog.agentMinCliScrollPane();
                for (WndJournal.CatalogEntry row : catalog.agentMinCliVisibleRows()) {
                    publishRow(row, owner, top, result, live);
                }
            } else if (node instanceof WndJournal.BadgesTab) {
                if (!node.isVisible() || !scenePage && (!(owner instanceof WndJournal) || !gameMenuWindows.contains(owner)
                        || node != ((WndJournal) owner).agentMinCliBadgesTab())) return;
                WndJournal.BadgesTab badges = (WndJournal.BadgesTab) node;
                Gizmo badgeView = badges.agentMinCliActiveBadges();
                if (badgeView instanceof BadgesGrid) {
                    for (BadgesGrid.BadgeButton row : ((BadgesGrid) badgeView).agentMinCliVisibleRows()) {
                        publishRow(row, owner, top, result, live);
                    }
                } else if (badgeView instanceof BadgesList) {
                    for (BadgesList.ListItem row : ((BadgesList) badgeView).agentMinCliVisibleRows()) {
                        publishRow(row, owner, top, result, live);
                    }
                }
                for (Gizmo child : badges.members) {
                    if (!(child instanceof BadgesGrid || child instanceof BadgesList)) {
                        collectButtons(child, owner, top, result, live);
                    }
                }
                return;
            }
            for (Gizmo child : ((Group) node).members) {
                if (child != dedicatedPane) collectButtons(child, owner, top, result, live);
            }
        }
    }

    private <R extends Gizmo & AgentMinMenuRow> JsonValue publishRow(R row, Window owner, Window top,
                                                                    JsonValue result, Set<Gizmo> live) {
        String id = identity(row, live);
        String reason = top != owner ? "MODAL_BLOCKED" : !row.agentMinCliAvailable() ? "DISABLED" : "";
        menuRows.put(id, row);
        reasons.put(id, reason);
        JsonValue control = control(row.agentMinCliId(), id, owner == null ? sceneId : identity(owner, live),
                "button", row.agentMinCliText(), reason);
        result.addChild(control);
        return control;
    }

    private static JsonValue control(String semanticId, String id, String owner, String role, String text, String reason) {
        JsonValue control = object();
        add(control, "id", semanticId);
        add(control, "instanceId", id);
        add(control, "windowId", owner);
        add(control, "role", role);
        add(control, "text", text == null ? "" : text);
        add(control, "reason", reason);
        control.addChild("enabled", new JsonValue(reason.isEmpty()));
        return control;
    }

    private boolean offscreen(Component control, Window owner) {
        for (WindowScroll scroll : scrolls.values()) {
            if (scroll.window == owner && scrollContains(scroll.pane, control, owner)) {
                return control.top() < scroll.offset()
                        || control.bottom() > scroll.offset() + scroll.pane.content().camera.height;
            }
        }
        return false;
    }

    private static boolean scrollContains(ScrollPane pane, Component control, Window owner) {
        if (control.parent == pane.content()) return true;
        if (!(owner instanceof WndHero || owner instanceof WndHeroInfo
                || owner instanceof WndInfoSubclass || owner instanceof WndInfoArmorAbility)) return false;
        for (Gizmo ancestor = control.parent; ancestor != null && ancestor != owner; ancestor = ancestor.parent) {
            if (ancestor == pane.content()) return true;
        }
        return false;
    }

    private static final class WindowScroll {
        final Window window;
        final ScrollPane pane;

        WindowScroll(Window window, ScrollPane pane) {
            this.window = window;
            this.pane = pane;
        }

        float offset() { return pane.content().camera.scroll.y; }
        float maxOffset() { return Math.max(0, pane.content().height() - pane.height()); }
        float pageSize() { return Math.max(1, pane.content().camera.height * 0.8f); }
    }

    private static void findWindows(Gizmo node, List<Window> result) {
        if (node == null || !node.exists || !node.isVisible()) return;
        if (node instanceof Window) result.add((Window) node);
        if (node instanceof Group && ((Group) node).members != null) {
            for (Gizmo child : ((Group) node).members) findWindows(child, result);
        }
    }

    private static void describeBounds(Window window, JsonValue node) {
        node.addChild("width", new JsonValue(window.contentWidth()));
        node.addChild("height", new JsonValue(window.contentHeight()));
        Camera camera = window.camera;
        if (camera == null) return;
        JsonValue bounds = object();
        bounds.addChild("x", new JsonValue(camera.x));
        bounds.addChild("y", new JsonValue(camera.y));
        bounds.addChild("width", new JsonValue(Math.round(camera.width * camera.zoom)));
        bounds.addChild("height", new JsonValue(Math.round(camera.height * camera.zoom)));
        node.addChild("bounds", bounds);
    }

    private static void describeText(Window window, JsonValue node) {
        Gizmo titlebar = window instanceof WndTitledMessage ? ((WndTitledMessage) window).agentMinCliTitlebar()
                : window instanceof WndTitledMessage.WndTitledMessage1
                    ? ((WndTitledMessage.WndTitledMessage1) window).agentMinCliTitlebar()
                    : window instanceof WndDictionaryDetail ? ((WndDictionaryDetail) window).agentMinCliTitlebar()
                    : window instanceof WndChangesTabbed ? ((WndChangesTabbed) window).agentMinCliTitlebar()
                    : window instanceof WndInfoItem ? ((WndInfoItem) window).agentMinCliTitlebar()
                    : window instanceof WndStory ? ((WndStory) window).agentMinCliTitlebar() : null;
        WndJournal.AlchemyTab alchemy = window instanceof WndJournal ? ((WndJournal) window).agentMinCliAlchemyTab() : null;
        if (alchemy != null) titlebar = alchemy.agentMinCliTitlebar();
        JsonValue text = new JsonValue(JsonValue.ValueType.array);
        List<String> title = new ArrayList<>(), body = new ArrayList<>();
        collectText(window, text, title, body, titlebar, false, false);
        if (titlebar != null && alchemy != null) {
            collectText(titlebar, text, title, body, titlebar, true, false);
            collectText(alchemy.agentMinCliBody(), text, title, body, titlebar, false, false);
        }
        if (titlebar == null && !body.isEmpty() && !(window instanceof WndMessage)
                && (!(window instanceof WndOptions) || body.size() > 1)) title.add(body.remove(0));
        node.addChild("text", text);
        add(node, "title", String.join("\n", title));
        add(node, "body", String.join("\n", body));
    }

    private static void collectText(Gizmo node, JsonValue text, List<String> title, List<String> body,
                                    Gizmo titlebar, boolean inTitle, boolean button) {
        if (node == null || !node.exists || !node.isVisible()) return;
        if (node instanceof WndHero.BuffSlot) return;
        inTitle |= node == titlebar;
        if (node instanceof RenderedTextBlock) {
            String value = ((RenderedTextBlock) node).text();
            text.addChild(new JsonValue(value));
            if (!button && value != null && !value.trim().isEmpty()) (inTitle ? title : body).add(value);
            return;
        }
        if (node instanceof Group && ((Group) node).members != null) {
            if (node instanceof WndJournal.AlchemyTab || node instanceof WndJournal.CatalogTab
                    || node instanceof WndJournal.BadgesTab) return;
            Gizmo dedicatedPane = node instanceof DictionaryPane ? ((DictionaryPane) node).agentMinCliScrollPane()
                    : node instanceof WndJournal.GuideTab ? ((WndJournal.GuideTab) node).agentMinCliScrollPane()
                    : node instanceof WndJournal.NotesTab ? ((WndJournal.NotesTab) node).agentMinCliScrollPane() : null;
            for (Gizmo child : ((Group) node).members) {
                if (child != dedicatedPane) collectText(child, text, title, body, titlebar, inTitle, button || node instanceof Button);
            }
        }
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void add(JsonValue value, String key, String text) { value.addChild(key, new JsonValue(text)); }
}
