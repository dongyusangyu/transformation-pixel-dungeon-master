package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.HorizontalScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndActionList;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChooseAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnchantmentChoice;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTalent;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoMob;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNegative;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentChoiceWindow;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndClericSpells1;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndSupportPrompt;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTradeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnergizeItem;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize.WndAlchemizeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoSubclass;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfDivination;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Scene;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/** Render-thread only. Publish the returned immutable JSON, never this live adapter. */
public final class AgentMinSelection {
    private static final AtomicLong SERIAL = new AtomicLong();
    private static final List<String> GUARDS = Arrays.asList(
            "runId", "runEpoch", "worldRevision", "sceneId", "uiRevision", "selectionId");
    private Thread ownerThread;
    private Scene scene;
    private String sceneId, uiRevision, parentRequestId, selectionId;
    private JsonValue state, inventory, publication;
    private Function<String, Item> itemResolver;
    private Choice current;
    private String signature;
    private Hero hero;
    private Level level;
    private long inputGeneration;
    private float time;
    private int position;
    private boolean consumed;
    private Window uiInputWindow;

    public String capture(Scene scene, String sceneId, String uiRevision, String parentRequestId,
                          String stateJson, String inventoryJson, Function<String, Item> itemResolver) {
        return capture(scene, sceneId, uiRevision, parentRequestId, stateJson, inventoryJson, itemResolver, null);
    }

    public String capture(Scene scene, String sceneId, String uiRevision, String parentRequestId,
                          String stateJson, String inventoryJson, Function<String, Item> itemResolver, Window uiInputWindow) {
        if (ownerThread == null) ownerThread = Thread.currentThread();
        if (ownerThread != Thread.currentThread()) throw new IllegalStateException("WRONG_THREAD");
        Scene previousScene = this.scene;
        this.scene = scene;
        this.sceneId = sceneId;
        this.uiRevision = uiRevision;
        this.parentRequestId = parentRequestId;
        this.uiInputWindow = uiInputWindow;
        this.state = new JsonReader().parse(stateJson);
        this.inventory = new JsonReader().parse(inventoryJson).get("inventory");
        this.itemResolver = itemResolver;
        Choice next = atBoundary() ? inspect() : null;
        JsonValue json = describe(next);
        String nextSignature = json.toJson(JsonWriter.OutputType.json);
        if (next == null) {
            selectionId = null;
        } else if (consumed || previousScene != scene || current == null || !next.sameIdentity(current)
                || !Objects.equals(signature, nextSignature)) {
            selectionId = "select-" + SERIAL.incrementAndGet();
        }
        current = next;
        signature = nextSignature;
        consumed = false;
        hero = next == null ? null : Dungeon.hero;
        level = next == null ? null : Dungeon.level;
        inputGeneration = hero == null ? -1 : hero.inputGeneration();
        position = hero == null ? -1 : hero.pos;
        time = next == null ? 0 : Actor.absoluteTime();
        add(json, "selectionId", selectionId);
        publication = json;
        return json.toJson(JsonWriter.OutputType.json);
    }

    /** Render-thread identity of a native selection that can be restored. */
    public static Object sceneContinuityIdentity(Scene scene) {
        if (!(scene instanceof GameScene) || Game.scene() != scene) return null;
        Window window = topWindow(scene);
        if (window instanceof WndBag && ((WndBag) window).getSelector() != null) {
            return ((WndBag) window).getSelector();
        }
        if (window != null) return window.sceneRestoreIdentity();
        InventoryPane pane = GameScene.agentMinCliInventoryPane();
        if (pane != null && pane.exists && pane.isVisible() && pane.isActive()
                && pane.getSelector() != null) return pane.getSelector();
        CellSelector.Listener listener = GameScene.agentMinCliCellListener();
        return listener != null && listener.canRestoreAfterSceneReset() ? listener : null;
    }

    /** Returns an error code without executing any callback. Capture at each safe boundary first. */
    public String validate(String operation, Map<String, String> args) {
        if (ownerThread != Thread.currentThread()) return "WRONG_THREAD";
        if (args == null || !Arrays.asList("selection.cell", "selection.item", "selection.option", "selection.tab", "selection.scroll", "selection.cancel")
                .contains(operation)) return "INVALID_ARGUMENTS";
        String valueKey = operation.equals("selection.cell") ? "cell" : operation.equals("selection.item") ? "item"
                : operation.equals("selection.option") ? "index" : operation.equals("selection.tab") ? "tab" : null;
        Set<String> allowed = new HashSet<>(GUARDS);
        allowed.add("parentRequestId");
        if (valueKey != null) allowed.add(valueKey);
        boolean scrolling = operation.equals("selection.scroll");
        if (scrolling) allowed.addAll(Arrays.asList("pane", "direction"));
        if (!allowed.containsAll(args.keySet()) || !args.keySet().containsAll(GUARDS)
                || valueKey != null && args.get(valueKey) == null) return "INVALID_ARGUMENTS";
        if (scrolling && (args.get("pane") == null || !args.get("pane").matches("scroll-[0-9]{1,9}")
                || !Arrays.asList("left", "right", "up", "down").contains(args.get("direction")))) return "INVALID_ARGUMENTS";
        if ("tab".equals(valueKey) && !args.get("tab").matches("bag-[0-9]{1,9}")) return "INVALID_ARGUMENTS";
        if (publication == null || consumed || current == null) return "INVALID_SELECTION";
        for (String key : GUARDS) {
            if (!Objects.equals(publication.getString(key, null), args.get(key))) {
                return key.equals("sceneId") ? "STALE_SCENE" : key.equals("uiRevision") ? "STALE_UI"
                        : key.equals("runId") || key.equals("runEpoch") ? "STALE_RUN"
                        : key.equals("worldRevision") ? "STALE_WORLD" : "INVALID_SELECTION";
            }
        }
        if (!Objects.equals(parentRequestId, args.get("parentRequestId"))) return "WRONG_SELECTION";
        if (!atBoundary()) return "NOT_READY";
        if (Dungeon.hero != hero || Dungeon.level != level || hero.inputGeneration() != inputGeneration
                || hero.pos != position || Float.compare(time, Actor.absoluteTime()) != 0) return "STALE_WORLD";
        Choice now = inspect();
        if (now == null || !now.sameIdentity(current)
                || !signature.equals(describe(now).toJson(JsonWriter.OutputType.json))) {
            consumed = true;
            return "INVALID_SELECTION";
        }
        if (!current.supported) return "UNSUPPORTED_UI";
        if (operation.equals("selection.cancel")) return current.cancellable ? null : "NOT_CANCELLABLE";
        if (operation.equals("selection.tab")) {
            Bag bag = current.bagTabs.get(args.get("tab"));
            if (bag == null || !Dungeon.hero.belongings.getBags().contains(bag)) return "INVALID_SELECTION";
            return Boolean.TRUE.equals(current.bagEnabled.get(bag)) ? null : "DISABLED";
        }
        if (scrolling) {
            int index = scrollIndex(args.get("pane"));
            String direction = args.get("direction");
            boolean vertical = direction.equals("up") || direction.equals("down");
            if (current.verticalPane != null && index == current.panes.length) {
                if (!vertical) return "INVALID_ARGUMENTS";
                return canScroll(current.verticalPane, direction) ? null : "DISABLED";
            }
            if (!current.type.equals("option") || index < 0 || index >= current.panes.length) return "INVALID_SELECTION";
            if (vertical) return "INVALID_ARGUMENTS";
            return canScroll(current.panes[index], current.window, direction) ? null : "DISABLED";
        }
        if (!operation.equals("selection." + current.type)) return "INVALID_SELECTION";
        if (valueKey.equals("index")) {
            Integer index = integer(args.get(valueKey));
            if (index == null || index < 0 || index >= current.buttons.length) return "INVALID_SELECTION";
            return optionReason(current.buttons[index], current);
        }
        if (valueKey.equals("item")) {
            Item item = current.items.get(args.get(valueKey));
            return item != null && itemResolver.apply(args.get(valueKey)) == item && owned(item)
                    && current.itemListener.itemSelectable(item) ? null : "INVALID_SELECTION";
        }
        Integer cell = integer(args.get(valueKey));
        return cell != null && knownCell(cell) && GameScene.agentMinCliCellReady()
                && current.cellListener.agentMinCliCanSelect(cell) ? null : "INVALID_TARGET";
    }

    /** Consumes the identity before entering game code, including callbacks that throw or reopen UI. */
    public void execute(String operation, Map<String, String> args) {
        String error = validate(operation, args);
        if (error != null) throw new IllegalStateException(error);
        Choice selected = current;
        consumed = true;
        if (operation.equals("selection.cancel")) {
            if (selected.window != null) selected.window.onBackPressed();
            else if (selected.alchemy != null) selected.alchemy.agentMinCliBack();
            else if (selected.pane != null) selected.pane.agentMinCliSelectItem(null);
            else GameScene.agentMinCliSelectCell(selected.cellListener, null);
        } else if (operation.equals("selection.tab")) {
            Bag bag = selected.bagTabs.get(args.get("tab"));
            if (selected.pane != null) selected.pane.agentMinCliSwitchBag(bag);
            else ((WndBag) selected.window).agentMinCliSwitchBag(bag);
        } else if (operation.equals("selection.scroll")) {
            int index = scrollIndex(args.get("pane"));
            String direction = args.get("direction");
            if (selected.verticalPane != null && index == selected.panes.length) {
                ScrollPane pane = selected.verticalPane;
                float step = scrollPage(pane) * (direction.equals("up") ? -1 : 1);
                pane.scrollTo(pane.content().camera.scroll.x, pane.content().camera.scroll.y + step);
            } else {
                HorizontalScrollPane pane = selected.panes[index];
                float step = scrollPage(pane) * (direction.equals("left") ? -1 : 1);
                pane.scrollTo(pane.content().camera.scroll.x + step, pane.content().camera.scroll.y);
            }
        } else if (selected.type.equals("option")) {
            selected.buttons[Integer.parseInt(args.get("index"))].agentMinActivate();
        } else if (selected.type.equals("item")) {
            Item item = selected.items.get(args.get("item"));
            if (selected.pane != null) selected.pane.agentMinCliSelectItem(item);
            else ((WndBag) selected.window).agentMinCliSelectItem(item);
        } else {
            GameScene.agentMinCliSelectCell(selected.cellListener, Integer.valueOf(args.get("cell")));
        }
    }

    private boolean atBoundary() {
        if (Game.instance == null || Game.scene() != scene) return false;
        if (scene instanceof AlchemyScene) return ((AlchemyScene) scene).agentMinCliReady()
                && "alchemy".equals(state.getString("phase", ""));
        if (!(scene instanceof GameScene)) return false;
        if ("resurrection".equals(state.getString("phase", ""))) return GameScene.agentMinDefeatedAtBoundary()
                && WndResurrect.agentMinCliOwns(topWindow(scene));
        return GameScene.agentMinPlayerReady()
                && ("ready".equals(state.getString("phase", "")) || "blocked".equals(state.getString("phase", "")));
    }

    private static Choice inspectWindow(Window window) {
        Choice result = new Choice();
        result.window = window;
        if (window != null) {
            if (Game.scene() instanceof AlchemyScene) {
                AlchemyScene alchemy = (AlchemyScene) Game.scene();
                WndJournal.AlchemyTab guide = alchemy.agentMinCliGuide(window);
                if (guide != null || window instanceof WndInfoItem && alchemy.agentMinCliOwnsGuideInfo(window)) {
                    result.type = "option";
                    result.supported = window.isActive();
                    result.cancellable = true;
                    if (guide != null) addGuide(result, guide);
                    else result.verticalPane = ((WndInfoItem) window).agentMinCliScrollPane();
                    return result;
                }
            }
            if (GameScene.agentMinCliOwnsExamineWindow(window) && !(window instanceof AgentMinQuestOptions)) {
                result.type = "option";
                result.cancellable = true;
                result.supported = window.isActive();
                if (GameScene.agentMinCliExamineWindowCurrent(window)) {
                    if (window instanceof WndInfoMob) result.verticalPane = ((WndInfoMob) window).agentMinCliScrollPane();
                    else if (window instanceof WndInfoItem) result.verticalPane = ((WndInfoItem) window).agentMinCliScrollPane();
                }
                return result;
            }
            // These checks deliberately precede item handling: confirmation windows are not bags.
            if (window instanceof WndResurrect) {
                result.type = "option";
                result.buttons = ((WndResurrect) window).agentMinCliOptionButtons();
            } else if (window instanceof WndSupportPrompt) {
                result.type = "option";
                result.buttons = new Button[]{((WndSupportPrompt) window).agentMinCliCloseButton()};
            } else if (window instanceof AgentMinQuestOptions) {
                result.type = "option";
                result.cancellable = backDeclaredBy(window, Window.class);
                if (GameScene.agentMinCliOwnsExamineWindow(window) && !GameScene.agentMinCliExamineWindowCurrent(window)) {
                    result.supported = window.isActive();
                    return result;
                }
                AgentMinQuestOptions options = (AgentMinQuestOptions) window;
                result.buttons = options.agentMinCliOptionButtons();
                result.verticalPane = options.agentMinCliQuestScrollPane();
                if (window instanceof WndInfoItem) result.verticalPane = ((WndInfoItem) window).agentMinCliScrollPane();
                if (window instanceof WndInfoSubclass.MaskPreview) {
                    result.verticalPane = ((WndInfoSubclass.MaskPreview) window).agentMinCliScrollPane();
                }
            } else if (window instanceof WndQuest && backDeclaredBy(window, Window.class)) {
                result.type = "option";
                result.cancellable = true;
            } else if (window instanceof WndOptions) {
                result.type = "option";
                WndOptions options = (WndOptions) window;
                result.buttons = options.agentMinCliOptionButtons();
                result.cancellable = options.agentMinCliCanCancel();
            } else if (window instanceof WndUpgrade) {
                result.type = "option";
                result.buttons = ((WndUpgrade) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, WndUpgrade.class);
            } else if (window instanceof WndTradeItem) {
                result.type = "option";
                result.buttons = ((WndTradeItem) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndEnergizeItem) {
                result.type = "option";
                result.buttons = ((WndEnergizeItem) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndAlchemizeItem) {
                WndAlchemizeItem quote = (WndAlchemizeItem) window;
                result.type = "option";
                result.buttons = quote.agentMinCliOptionButtons();
                result.cancellable = true;
                result.verticalPane = quote.agentMinCliScrollPane();
            } else if (window instanceof TalentChoiceWindow && ((TalentChoiceWindow) window).agentMinCliCurrent()) {
                TalentChoiceWindow talentChoice = (TalentChoiceWindow) window;
                result.type = "option";
                result.buttons = talentChoice.agentMinCliOptionButtons();
                result.cancellable = true;
                result.verticalPane = talentChoice.agentMinCliScrollPane();
            } else if (window instanceof WndNegative && ((WndNegative) window).agentMinCliCurrent()) {
                result.type = "option";
                result.buttons = ((WndNegative) window).agentMinCliOptionButtons();
            } else if (window instanceof WndInfoTalent && ((WndInfoTalent) window).agentMinCliSupported()) {
                result.type = "option";
                result.buttons = ((WndInfoTalent) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndActionList) {
                result.type = "option";
                result.buttons = ((WndActionList) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndChooseAbility) {
                result.type = "option";
                result.buttons = ((WndChooseAbility) window).agentMinCliOptionButtons();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndClericSpells) {
                result.type = "option";
                result.buttons = ((WndClericSpells) window).agentMinCliOptionButtons();
                result.panes = ((WndClericSpells) window).agentMinCliScrollPanes();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window instanceof WndClericSpells1) {
                result.type = "option";
                result.buttons = ((WndClericSpells1) window).agentMinCliOptionButtons();
                result.panes = ((WndClericSpells1) window).agentMinCliScrollPanes();
                result.cancellable = backDeclaredBy(window, Window.class);
            } else if (window.getClass() == WndInfoMob.class) {
                result.type = "option";
                result.cancellable = true;
                result.verticalPane = ((WndInfoMob) window).agentMinCliScrollPane();
            } else if (window instanceof WndEnchantmentChoice.Detail) {
                result.type = "option";
                result.cancellable = true;
                result.verticalPane = ((WndEnchantmentChoice.Detail) window).agentMinCliScrollPane();
            } else if (window.getClass() == WndMessage.class || window.getClass() == WndTitledMessage.class
                    || window.getClass() == WndInfoArmorAbility.class || window.getClass() == ScrollOfDivination.WndDivination.class
                    || window.getClass() == Talent.WndDivination.class) {
                // Exact types only: subclasses can add mandatory choices or custom lifecycle effects.
                result.type = "option";
                result.cancellable = true;
            } else if (window instanceof WndBag && ((WndBag) window).getSelector() != null) {
                result.type = "item";
                result.itemListener = ((WndBag) window).getSelector();
                result.cancellable = backDeclaredBy(window, WndBag.class);
            }
            result.supported = !result.type.equals("manual") && window.isActive();
        }
        return result;
    }

    private static Choice inspectSurface(Scene scene) {
        Choice result = new Choice();
        if (scene instanceof AlchemyScene) {
            result.alchemy = (AlchemyScene) scene;
            result.buttons = result.alchemy.agentMinCliOptionButtons();
            addGuide(result, result.alchemy.agentMinCliGuide(null));
            result.type = "option";
            result.prompt = com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(AlchemyScene.class, "select");
        } else if (scene instanceof GameScene) {
            InventoryPane pane = GameScene.agentMinCliInventoryPane();
            if (pane != null && pane.exists && pane.isVisible() && pane.isActive() && pane.getSelector() != null) {
                result.pane = pane;
                result.itemListener = pane.getSelector();
                result.type = "item";
            } else if (GameScene.agentMinCliCellReady()) {
                result.cellListener = GameScene.agentMinCliCellListener();
                result.type = "cell";
                result.prompt = result.cellListener.prompt();
            } else return null;
        } else return null;
        result.supported = result.cancellable = true;
        return result;
    }

    private static void addGuide(Choice choice, WndJournal.AlchemyTab guide) {
        if (guide == null) return;
        choice.alchemyGuide = guide;
        choice.verticalPane = guide.agentMinCliScrollPane();
        ArrayList<Button> buttons = new ArrayList<>(Arrays.asList(choice.buttons));
        guide.agentMinCliAddButtons(buttons);
        choice.buttons = buttons.toArray(new Button[0]);
    }

    private Choice inspect() {
        Window window = topWindow(scene);
        Choice result = window == null ? inspectSurface(scene) : inspectWindow(window);
        if (result == null) return null;
        if (window != null && window == uiInputWindow) {
            result.type = "ui";
            result.cancellable = false;
            result.supported = window.isActive();
        }
        if (window != null && (!GameScene.agentMinCliOwnsExamineWindow(window)
                || GameScene.agentMinCliExamineWindowCurrent(window))) result.prompt = text(window);
        if (result.itemListener != null) {
            result.prompt = result.itemListener.textPrompt();
            readTabs(result);
            JsonValue items = inventory == null ? null : inventory.get("items");
            if (items != null && itemResolver != null) for (JsonValue row : items) {
                String handle = row.getString("handle", null);
                if (handle == null) continue;
                Item item = itemResolver.apply(handle);
                if (item != null && owned(item)) {
                    result.items.put(handle, item);
                    JsonValue entry = object();
                    add(entry, "handle", handle);
                    entry.addChild("enabled", new JsonValue(result.itemListener.itemSelectable(item)));
                    result.itemChoices.addChild(entry);
                }
            }
        }
        return result;
    }

    private static void readTabs(Choice choice) {
        if (choice.pane != null) {
            choice.activeBag = choice.pane.agentMinCliActiveBag();
            choice.bagEnabled = choice.pane.agentMinCliBagTabs();
        } else {
            WndBag window = (WndBag) choice.window;
            choice.activeBag = window.agentMinCliActiveBag();
            choice.bagEnabled = window.agentMinCliBagTabs();
        }
        choice.bagEnabled.keySet().retainAll(Dungeon.hero.belongings.getBags());
        for (Bag bag : choice.bagEnabled.keySet()) choice.bagTabs.put("bag-" + choice.bagTabs.size(), bag);
    }

    /** Describe the same registered choices without granting a second way to invoke them. */
    static void describeWindowUi(Window window, boolean top, boolean ready, String windowId, JsonValue node,
                                 Function<Gizmo, String> identity) {
        describeChoiceUi(inspectWindow(window), top, ready, windowId, node, identity);
    }

    static JsonValue describeSurfaceUi(Scene scene, String sceneId, Function<Gizmo, String> identity) {
        Choice choice = inspectSurface(scene);
        if (choice == null) return null;
        JsonValue node = object();
        add(node, "sceneId", sceneId);
        add(node, "instanceId", choice.pane == null ? sceneId : identity.apply(choice.pane));
        add(node, "prompt", choice.itemListener == null ? choice.prompt : choice.itemListener.textPrompt());
        describeChoiceUi(choice, true, true, null, node, identity);
        return node;
    }

    private static void describeChoiceUi(Choice choice, boolean top, boolean ready, String windowId, JsonValue node,
                                         Function<Gizmo, String> identity) {
        boolean operable = choice.supported && top && ready;
        node.addChild("supported", new JsonValue(choice.supported));
        add(node, "reason", !top ? "MODAL_BLOCKED" : !choice.supported ? "UNSUPPORTED_UI" : !ready ? "NOT_READY" : "");
        JsonValue controls = new JsonValue(JsonValue.ValueType.array);
        node.addChild("controls", controls);
        if (!choice.supported) return;
        add(node, "actionRoute", "selection");
        add(node, "selectionType", choice.type);
        node.addChild("cancellable", new JsonValue(operable && choice.cancellable));
        for (int i = 0; i < choice.buttons.length; i++) {
            Button button = choice.buttons[i];
            if (button == null || !button.exists || !button.isVisible() || button.agentMinControlId() == null) continue;
            String reason = !top ? "MODAL_BLOCKED" : !ready ? "NOT_READY" : optionUsable(button, choice) ? "" : "DISABLED";
            JsonValue control = object();
            add(control, "id", button.agentMinControlId());
            add(control, "instanceId", identity.apply(button));
            if (windowId != null) add(control, "windowId", windowId);
            add(control, "role", "button");
            add(control, "operation", "selection.option");
            add(control, "text", button.agentMinControlText());
            control.addChild("index", new JsonValue(i));
            control.addChild("enabled", new JsonValue(reason.isEmpty()));
            add(control, "reason", reason);
            controls.addChild(control);
        }
        node.addChild("scrolls", describeScrolls(choice, operable));
        if (choice.itemListener != null) {
            readTabs(choice);
            node.addChild("tabs", describeTabs(choice, operable));
        }
    }

    private JsonValue describe(Choice choice) {
        JsonValue json = object();
        json.addChild("available", new JsonValue(choice != null));
        json.addChild("supported", new JsonValue(choice != null && choice.supported));
        add(json, "type", choice == null ? null : choice.type);
        if (choice != null && choice.type.equals("ui")) add(json, "actionRoute", "ui");
        add(json, "prompt", choice == null || choice.prompt == null ? "" : choice.prompt);
        json.addChild("cancellable", new JsonValue(choice != null && choice.cancellable && choice.supported));
        add(json, "parentRequestId", parentRequestId);
        add(json, "runId", state.getString("runId", ""));
        json.addChild("runEpoch", new JsonValue(state.getLong("runEpoch", 0)));
        json.addChild("worldRevision", new JsonValue(state.getLong("worldRevision", 0)));
        add(json, "sceneId", sceneId);
        add(json, "uiRevision", uiRevision);
        JsonValue options = new JsonValue(JsonValue.ValueType.array);
        if (choice != null) for (int i = 0; i < choice.buttons.length; i++) {
            Button button = choice.buttons[i];
            JsonValue option = object();
            option.addChild("index", new JsonValue(i));
            add(option, "id", button == null ? "" : button.agentMinControlId());
            add(option, "text", button == null ? "" : button.agentMinControlText());
            option.addChild("enabled", new JsonValue(choice.supported && optionUsable(button, choice)));
            options.addChild(option);
        }
        json.addChild("options", options);
        if (choice != null && choice.supported && choice.cellListener != null) {
            JsonValue cells = new JsonValue(JsonValue.ValueType.array);
            Level level = Dungeon.level;
            if (level != null && level.heroFOV != null && GameScene.agentMinCliCellReady()) {
                int count = Math.min(level.length(), level.heroFOV.length);
                for (int cell = 0; cell < count; cell++) {
                    if (level.heroFOV[cell] && choice.cellListener.agentMinCliCanSelect(cell)) {
                        cells.addChild(new JsonValue(cell));
                    }
                }
            }
            json.addChild("visibleCells", cells);
        }
        if (choice != null && choice.window instanceof WndResurrect) {
            JsonValue slots = new JsonValue(JsonValue.ValueType.array);
            for (Item item : ((WndResurrect) choice.window).agentMinCliRetainedItems()) {
                slots.addChild(item == null ? new JsonValue(JsonValue.ValueType.nullValue) : new JsonValue(item.name()));
            }
            json.addChild("retainedItems", slots);
        }
        if (choice != null && scene instanceof AlchemyScene) {
            json.addChild("alchemy", ((AlchemyScene) scene).agentMinCliSnapshot());
            if (choice.alchemyGuide != null) {
                JsonValue guide = object();
                add(guide, "title", choice.alchemyGuide.agentMinCliPageTitle());
                add(guide, "body", choice.alchemyGuide.agentMinCliPageText());
                json.addChild("alchemyGuide", guide);
            }
        }
        json.addChild("scrolls", describeScrolls(choice, choice != null && choice.supported));
        json.addChild("tabs", describeTabs(choice, choice != null && choice.supported));
        // Copy the array: JsonValue parents/links must not mutate the retained choice.
        json.addChild("items", choice == null ? new JsonValue(JsonValue.ValueType.array)
                : new JsonReader().parse(choice.itemChoices.toJson(JsonWriter.OutputType.json)));
        return json;
    }

    private static JsonValue describeScrolls(Choice choice, boolean operable) {
        JsonValue scrolls = new JsonValue(JsonValue.ValueType.array);
        if (choice != null) for (int i = 0; i < choice.panes.length; i++) {
            HorizontalScrollPane pane = choice.panes[i];
            JsonValue scroll = object();
            add(scroll, "id", "scroll-" + i);
            add(scroll, "axis", "horizontal");
            boolean valid = scrollGeometry(pane);
            scroll.addChild("offset", valid ? new JsonValue(pane.content().camera.scroll.x) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("maxOffset", valid ? new JsonValue(scrollMax(pane)) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("pageSize", valid ? new JsonValue(scrollPage(pane)) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("left", new JsonValue(operable && canScroll(pane, choice.window, "left")));
            scroll.addChild("right", new JsonValue(operable && canScroll(pane, choice.window, "right")));
            scrolls.addChild(scroll);
        }
        if (choice != null && choice.verticalPane != null) {
            ScrollPane pane = choice.verticalPane;
            JsonValue scroll = object();
            add(scroll, "id", "scroll-" + choice.panes.length);
            add(scroll, "axis", "vertical");
            boolean valid = scrollGeometry(pane);
            scroll.addChild("offset", valid ? new JsonValue(pane.content().camera.scroll.y) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("maxOffset", valid ? new JsonValue(scrollMax(pane)) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("pageSize", valid ? new JsonValue(scrollPage(pane)) : new JsonValue(JsonValue.ValueType.nullValue));
            scroll.addChild("up", new JsonValue(operable && canScroll(pane, "up")));
            scroll.addChild("down", new JsonValue(operable && canScroll(pane, "down")));
            scrolls.addChild(scroll);
        }
        return scrolls;
    }

    private static JsonValue describeTabs(Choice choice, boolean operable) {
        JsonValue tabs = new JsonValue(JsonValue.ValueType.array);
        if (choice != null) for (Map.Entry<String, Bag> entry : choice.bagTabs.entrySet()) {
            Bag bag = entry.getValue();
            JsonValue tab = object();
            add(tab, "id", entry.getKey());
            add(tab, "name", bag.name());
            tab.addChild("root", new JsonValue(bag == Dungeon.hero.belongings.backpack));
            tab.addChild("selected", new JsonValue(bag == choice.activeBag));
            tab.addChild("enabled", new JsonValue(operable && Boolean.TRUE.equals(choice.bagEnabled.get(bag))));
            tabs.addChild(tab);
        }
        return tabs;
    }

    private static int scrollIndex(String id) {
        Integer index = integer(id.substring("scroll-".length()));
        return index == null ? -1 : index;
    }

    private static boolean canScroll(HorizontalScrollPane pane, Window window, String direction) {
        if (!("left".equals(direction) || "right".equals(direction)) || !scrollGeometry(pane)) return false;
        boolean enabled = window instanceof WndClericSpells
                ? ((WndClericSpells) window).agentMinCliScrollEnabled(pane)
                : window instanceof WndClericSpells1 && ((WndClericSpells1) window).agentMinCliScrollEnabled(pane);
        if (!enabled) return false;
        float offset = pane.content().camera.scroll.x;
        return direction.equals("left") ? offset > 0 : offset < scrollMax(pane);
    }

    private static boolean scrollGeometry(HorizontalScrollPane pane) {
        if (pane == null || pane.content() == null || pane.content().camera == null) return false;
        com.watabou.noosa.Camera camera = pane.content().camera;
        for (float value : new float[]{pane.width(), pane.height(), pane.content().width(), pane.content().height(),
                camera.scroll.x, camera.scroll.y}) if (Float.isNaN(value) || Float.isInfinite(value)) return false;
        return camera.visible && pane.width() >= 1 && pane.height() >= 1 && pane.content().width() >= 1
                && camera.width == (int) pane.width() && camera.height == (int) pane.height()
                && camera.scroll.x >= 0 && camera.scroll.x <= scrollMax(pane);
    }

    private static float scrollMax(HorizontalScrollPane pane) { return Math.max(0, pane.content().width() - pane.width()); }
    // Keep an overlap so a clipped icon can be brought fully into view, using the normal scroll path.
    private static float scrollPage(HorizontalScrollPane pane) { return Math.max(1, pane.width() * 0.8f); }

    private static boolean canScroll(ScrollPane pane, String direction) {
        if (!scrollGeometry(pane)) return false;
        float offset = pane.content().camera.scroll.y;
        return "up".equals(direction) ? offset > 0 : "down".equals(direction) && offset < scrollMax(pane);
    }

    private static boolean scrollGeometry(ScrollPane pane) {
        if (pane.content() == null || pane.content().camera == null) return false;
        com.watabou.noosa.Camera camera = pane.content().camera;
        return camera.visible && pane.width() >= 1 && pane.height() >= 1 && pane.content().height() >= 1
                && camera.width == (int) pane.width() && camera.height == (int) pane.height()
                && camera.scroll.y >= 0 && camera.scroll.y <= scrollMax(pane);
    }

    private static float scrollMax(ScrollPane pane) { return Math.max(0, pane.content().height() - pane.height()); }
    private static float scrollPage(ScrollPane pane) { return Math.max(1, pane.height() * 0.8f); }

    private static boolean usable(Button button, Window window) {
        if (window instanceof WndInfoTalent
                && !((WndInfoTalent) window).agentMinCliOptionEnabled(button)) return false;
        if (button == null || !button.exists || !button.isActive() || !button.isVisible()
                || button.agentMinControlId() == null) return false;
        if (window instanceof TalentChoiceWindow && !((TalentChoiceWindow) window).agentMinCliOptionEnabled(button)) return false;
        if (window instanceof WndNegative && !((WndNegative) window).agentMinCliOptionEnabled(button)) return false;
        if (window instanceof WndOptions && !((WndOptions) window).agentMinCliOptionCurrent(button)) return false;
        if (window instanceof WndAlchemizeItem && !((WndAlchemizeItem) window).agentMinCliOptionCurrent(button)) return false;
        if (window instanceof AgentMinQuestOptions && !((AgentMinQuestOptions) window).agentMinCliQuestOptionCurrent(button)) return false;
        if (window instanceof WndActionList
                && !((WndActionList) window).agentMinCliOptionEnabled(button)) return false;
        if (window instanceof WndChooseAbility
                && !((WndChooseAbility) window).agentMinCliOptionCurrent(button)) return false;
        if (window instanceof WndClericSpells
                && !((WndClericSpells) window).agentMinCliOptionEnabled(button)) return false;
        if (window instanceof WndClericSpells1
                && !((WndClericSpells1) window).agentMinCliOptionEnabled(button)) return false;
        for (Gizmo node = button.parent; node != null; node = node.parent) {
            if (!node.exists) return false;
            if (node == window) return true;
            if (node instanceof Window) return false;
        }
        return false;
    }

    private static boolean optionUsable(Button button, Choice choice) {
        if (choice.alchemy == null) return usable(button, choice.window);
        if (button == null || !button.exists || !button.isActive() || !button.isVisible()
                || button.agentMinControlId() == null || !choice.alchemy.agentMinCliOptionEnabled(button)) return false;
        for (Gizmo node = button.parent; node != null; node = node.parent) {
            if (!node.exists || node instanceof Window) return false;
            if (node == choice.alchemy) return true;
        }
        return false;
    }

    private static String optionReason(Button button, Choice choice) {
        if (choice.window instanceof WndTradeItem && !((WndTradeItem) choice.window).agentMinCliTradeValid()) return "TRADE_CHANGED";
        if (choice.window instanceof WndEnergizeItem && !((WndEnergizeItem) choice.window).agentMinCliQuoteValid()) return "ENERGY_CHANGED";
        if (choice.window instanceof WndAlchemizeItem && !((WndAlchemizeItem) choice.window).agentMinCliOptionCurrent(button)) return "QUOTE_CHANGED";
        if (button instanceof QuickRecipe.arrow && !((QuickRecipe.arrow) button).agentMinCliIngredientsAvailable()) return "DISABLED";
        return optionUsable(button, choice) ? null : "DISABLED";
    }

    private static Window topWindow(Gizmo node) {
        if (node == null || !node.exists || !node.isVisible()) return null;
        if (node instanceof Group && ((Group) node).members != null) {
            List<Gizmo> members = ((Group) node).members;
            for (int i = members.size()-1; i >= 0; i--) {
                Window found = topWindow(members.get(i));
                if (found != null) return found;
            }
        }
        return node instanceof Window ? (Window) node : null;
    }

    private static boolean backDeclaredBy(Window window, Class<?> type) {
        // Unknown overrides may be mandatory/no-op. Never probe them by executing Back.
        try { return window.getClass().getMethod("onBackPressed").getDeclaringClass() == type; }
        catch (ReflectiveOperationException failure) { return false; }
    }

    private static String text(Gizmo node) {
        if (node == null || !node.exists || !node.isVisible()) return "";
        if (node instanceof RenderedTextBlock) return ((RenderedTextBlock) node).text();
        StringBuilder result = new StringBuilder();
        if (node instanceof Group && ((Group) node).members != null) for (Gizmo child : ((Group) node).members) {
            String value = text(child);
            if (value != null && !value.isEmpty()) {
                if (result.length() > 0) result.append('\n');
                result.append(value);
            }
        }
        return result.toString();
    }

    private static boolean knownCell(int cell) {
        Level level = Dungeon.level;
        return level != null && cell >= 0 && cell < level.length()
                && (flag(level.heroFOV, cell) || flag(level.visited, cell) || flag(level.mapped, cell));
    }
    private static boolean flag(boolean[] flags, int cell) { return flags != null && cell < flags.length && flags[cell]; }

    private static boolean owned(Item target) {
        Hero hero = Dungeon.hero;
        if (hero == null || target == hero.belongings.backpack
                || hero.belongings.lostInventory() && !target.keptThroughLostInventory()) return false;
        Set<Item> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Item root : new Item[]{hero.belongings.backpack, hero.belongings.weapon, hero.belongings.armor,
                hero.belongings.artifact, hero.belongings.misc, hero.belongings.ring, hero.belongings.secondWep}) {
            if (contains(root, target, seen)) return true;
        }
        return false;
    }
    private static boolean contains(Item node, Item target, Set<Item> seen) {
        if (node == null || !seen.add(node)) return false;
        if (node == target) return true;
        if (node instanceof Bag) for (Item child : ((Bag) node).items) if (contains(child, target, seen)) return true;
        return false;
    }
    private static Integer integer(String value) {
        try { return Integer.valueOf(value); } catch (RuntimeException failure) { return null; }
    }
    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void add(JsonValue json, String key, String value) { json.addChild(key, new JsonValue(value)); }

    private static final class Choice {
        String type = "manual", prompt = "";
        boolean supported, cancellable;
        Window window;
        AlchemyScene alchemy;
        WndJournal.AlchemyTab alchemyGuide;
        InventoryPane pane;
        WndBag.ItemSelector itemListener;
        CellSelector.Listener cellListener;
        Button[] buttons = new Button[0];
        HorizontalScrollPane[] panes = new HorizontalScrollPane[0];
        ScrollPane verticalPane;
        Bag activeBag;
        Map<Bag, Boolean> bagEnabled = Collections.emptyMap();
        final Map<String, Bag> bagTabs = new LinkedHashMap<>();
        final Map<String, Item> items = new LinkedHashMap<>();
        final JsonValue itemChoices = new JsonValue(JsonValue.ValueType.array);

        boolean sameIdentity(Choice other) {
            if (window != other.window || alchemy != other.alchemy || pane != other.pane || itemListener != other.itemListener
                    || alchemyGuide != other.alchemyGuide
                    || cellListener != other.cellListener || buttons.length != other.buttons.length || panes.length != other.panes.length
                    || verticalPane != other.verticalPane || activeBag != other.activeBag || !bagTabs.keySet().equals(other.bagTabs.keySet())
                    || !items.keySet().equals(other.items.keySet())) return false;
            for (int i = 0; i < buttons.length; i++) if (buttons[i] != other.buttons[i]) return false;
            for (int i = 0; i < panes.length; i++) if (panes[i] != other.panes[i]) return false;
            for (String key : bagTabs.keySet()) if (bagTabs.get(key) != other.bagTabs.get(key)) return false;
            for (String key : items.keySet()) if (items.get(key) != other.items.get(key)) return false;
            return true;
        }
    }
}
