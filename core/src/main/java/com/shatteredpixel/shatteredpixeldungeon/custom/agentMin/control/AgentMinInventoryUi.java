package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventorySlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuickBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.function.Function;

/** Player inventory surface, separate from a pending item's selection workflow. */
public final class AgentMinInventoryUi {
    private final Map<Bag, String> identities = new IdentityHashMap<>();
    private final Map<String, Bag> tabs = new LinkedHashMap<>();
    private Map<Bag, Boolean> enabled;
    private long nextTab;
    private WndBag window;
    private Window surface;
    private InventoryPane pane;
    private String instanceId;

    public JsonValue capture(Window top, boolean ready, boolean ownedSelector, Function<Gizmo, String> identity) {
        window = null;
        surface = null;
        pane = null;
        instanceId = null;
        tabs.clear();
        enabled = Collections.emptyMap();
        if (!ready) return new JsonValue(JsonValue.ValueType.nullValue);
        if (top == null) {
            InventoryPane current = GameScene.agentMinCliInventoryPane();
            if (current != null && current.exists && current.isVisible() && current.getSelector() == null
                    && !GameScene.agentMinCellSelectorActive()) pane = current;
        } else if (isNativeWindow(top) || top.getClass() == WndBag.class && ownedSelector) {
            surface = top;
            if (top instanceof WndBag) window = (WndBag) top;
        }
        if (pane == null && surface == null) return new JsonValue(JsonValue.ValueType.nullValue);

        instanceId = identity.apply(pane != null ? pane : surface);
        enabled = pane != null ? pane.agentMinCliBagTabs()
                : window != null ? window.agentMinCliBagTabs() : Collections.emptyMap();
        // Keep detached tabs out, without modifying a window's own collection or a shared empty map.
        enabled = new LinkedHashMap<>(enabled);
        enabled.keySet().retainAll(Dungeon.hero.belongings.getBags());
        identities.keySet().retainAll(Dungeon.hero.belongings.getBags());
        Bag active = pane != null ? pane.agentMinCliActiveBag() : window != null ? window.agentMinCliActiveBag() : null;
        JsonValue view = new JsonValue(JsonValue.ValueType.object);
        view.addChild("instanceId", new JsonValue(instanceId));
        view.addChild("layout", new JsonValue(pane != null ? "pane" : window != null ? "window"
                : surface instanceof WndQuickBag ? "quickbag" : "detail"));
        view.addChild("available", new JsonValue(surfaceAvailable()));
        JsonValue rows = new JsonValue(JsonValue.ValueType.array);
        for (Map.Entry<Bag, Boolean> entry : enabled.entrySet()) {
            Bag bag = entry.getKey();
            String id = identities.computeIfAbsent(bag, ignored -> "bag-" + ++nextTab);
            tabs.put(id, bag);
            JsonValue row = new JsonValue(JsonValue.ValueType.object);
            row.addChild("id", new JsonValue(id));
            row.addChild("name", new JsonValue(bag.name()));
            row.addChild("root", new JsonValue(bag == Dungeon.hero.belongings.backpack));
            row.addChild("selected", new JsonValue(bag == active));
            row.addChild("enabled", new JsonValue(entry.getValue()));
            rows.addChild(row);
        }
        view.addChild("tabs", rows);
        return view;
    }

    public String openReason() { return openReason("inventory"); }

    public String openReason(String target) {
        if (!"inventory".equals(target) && !"quickbag".equals(target)) return "UNSUPPORTED_UI";
        if (!GameScene.agentMinPlayerReady()) return "NOT_READY";
        Window top = topWindow();
        InventoryPane current = GameScene.agentMinCliInventoryPane();
        if ("inventory".equals(target) && (isNativeWindow(top)
                || top == null && current != null && current.exists && current.isVisible() && current.getSelector() == null))
            return "INVENTORY_ALREADY_OPEN";
        if ("quickbag".equals(target) && top instanceof WndQuickBag) return "INVENTORY_ALREADY_OPEN";
        if (GameScene.interfaceBlockingHero() || GameScene.agentMinCellSelectorActive()) return "MODAL_BLOCKED";
        Toolbar toolbar = GameScene.agentMinCliToolbar();
        return toolbar != null && toolbar.agentMinCliInventoryAvailable() ? null : "CONTROL_UNAVAILABLE";
    }

    public String closeReason(String expected) {
        if (!GameScene.agentMinPlayerReady()) return "NOT_READY";
        if (instanceId == null) return "UNSUPPORTED_UI";
        if (!instanceId.equals(expected)) return "CONTROL_NOT_FOUND";
        if (surface != null) {
            if (topWindow() != surface) return "MODAL_BLOCKED";
            return surface.exists && surface.parent != null && surface.isVisible() && surface.isActive()
                    ? null : "CONTROL_UNAVAILABLE";
        }
        if (topWindow() != null) return "MODAL_BLOCKED";
        Toolbar toolbar = GameScene.agentMinCliToolbar();
        return pane == GameScene.agentMinCliInventoryPane() && pane.exists && pane.isVisible() && pane.isActive()
                && pane.getSelector() == null && toolbar != null && toolbar.agentMinCliInventoryAvailable()
                ? null : "CONTROL_UNAVAILABLE";
    }

    public String tabReason(String expected, String tabId) {
        String guard = closeReason(expected);
        if (guard != null) return guard;
        if (pane == null && window == null) return "UNSUPPORTED_UI";
        Bag active = pane != null ? pane.agentMinCliActiveBag() : window.agentMinCliActiveBag();
        if (!Dungeon.hero.belongings.getBags().contains(active)) return "CONTROL_UNAVAILABLE";
        Bag bag = tabs.get(tabId);
        if (bag == null || !Dungeon.hero.belongings.getBags().contains(bag)) return "CONTROL_NOT_FOUND";
        Map<Bag, Boolean> current = pane != null ? pane.agentMinCliBagTabs() : window.agentMinCliBagTabs();
        return Boolean.TRUE.equals(enabled.get(bag)) && Boolean.TRUE.equals(current.get(bag)) ? null : "DISABLED";
    }

    public String instanceId() { return instanceId; }

    public void open() { open("inventory"); }

    public void open(String target) {
        String reason = openReason(target);
        if (reason != null) throw new IllegalStateException(reason);
        if ("quickbag".equals(target)) GameScene.agentMinCliToolbar().agentMinCliOpenQuickBag();
        else GameScene.agentMinCliToolbar().agentMinCliToggleInventory();
    }

    public void close() {
        String reason = closeReason(instanceId);
        if (reason != null) throw new IllegalStateException(reason);
        // Closing a stale detail must remain possible even when its item or bag is gone.
        if (surface != null) surface.onBackPressed();
        else GameScene.agentMinCliToolbar().agentMinCliToggleInventory();
    }

    public void selectTab(String tabId) {
        String reason = tabReason(instanceId, tabId);
        if (reason != null) throw new IllegalStateException(reason);
        if (window != null) window.agentMinCliSwitchBag(tabs.get(tabId));
        else pane.agentMinCliSwitchBag(tabs.get(tabId));
    }

    /** Window classification is independent of current item ownership so stale windows can go back. */
    public static boolean isNativeWindow(Window candidate) {
        if (candidate == null) return false;
        if (candidate.getClass() == WndBag.class) return ((WndBag) candidate).getSelector() == null;
        if (candidate.getClass() == WndQuickBag.class) return true;
        if (candidate.getClass() != WndUseItem.class) return false;
        Window owner = ((WndUseItem) candidate).owner;
        return owner == null || owner.getClass() == WndQuickBag.class
                || owner.getClass() == WndBag.class && ((WndBag) owner).getSelector() == null;
    }

    /** Only real item slots and native item-action buttons, never empty cells or journal controls. */
    public static List<Button> controls(Window owner) {
        List<Button> result = new ArrayList<>();
        if (owner == null) {
            InventoryPane current = GameScene.agentMinCliInventoryPane();
            if (current != null && current.exists && current.isVisible() && current.getSelector() == null)
                result.addAll(current.agentMinCliItemSlots());
        } else if (isNativeWindow(owner) && owner.members != null) {
            for (Gizmo child : owner.members) {
                if (!(child instanceof Button)) continue;
                Button button = (Button) child;
                String id = button.agentMinControlId();
                if (id == null) continue;
                if (owner instanceof WndUseItem && id.startsWith("inventory.action.")) result.add(button);
                else if (button instanceof InventorySlot && ((InventorySlot) button).item() != null
                        && !(((InventorySlot) button).item() instanceof WndBag.Placeholder)
                        && (owner instanceof WndBag && id.startsWith("inventory.item.")
                            || owner instanceof WndQuickBag && id.startsWith("quickbag.item."))) result.add(button);
            }
        }
        return result;
    }

    /** MenuUi keeps scene/revision checks; this also rechecks the live modal and item state at activation. */
    public static String controlReason(Window owner, Button button) {
        if (!controls(owner).contains(button)) return "CONTROL_NOT_FOUND";
        if (!GameScene.agentMinPlayerReady()) return "NOT_READY";
        return controlReason(owner, button, topWindow());
    }

    /** Publication only: caller has enumerated the control at a ready boundary and captured the top window. */
    static String controlReason(Window owner, Button button, Window capturedTopWindow) {
        if (capturedTopWindow != owner) return "MODAL_BLOCKED";
        if (!button.exists || !button.isVisible() || !button.isActive()) return "CONTROL_UNAVAILABLE";
        Camera camera = button.camera();
        if (camera == null || button.left() < camera.scroll.x || button.top() < camera.scroll.y
                || button.right() > camera.scroll.x + camera.width || button.bottom() > camera.scroll.y + camera.height)
            return "OFFSCREEN";
        boolean available;
        if (owner instanceof WndUseItem) available = ((WndUseItem) owner).agentMinCliActionAvailable(button);
        else if (owner instanceof WndQuickBag) available = ((WndQuickBag) owner).agentMinCliItemAvailable((InventorySlot) button);
        else if (owner instanceof WndBag) available = ((WndBag) owner).agentMinCliItemAvailable((InventorySlot) button);
        else {
            InventoryPane current = GameScene.agentMinCliInventoryPane();
            available = current != null && !GameScene.agentMinCellSelectorActive()
                    && current.agentMinCliItemAvailable((InventorySlot) button);
        }
        return available ? null : "CONTROL_UNAVAILABLE";
    }

    public static void activateControl(Window owner, Button button) {
        String reason = controlReason(owner, button);
        if (reason != null) throw new IllegalStateException(reason);
        // CLI entries inspect via the native long press; player left-click still quick-uses the item.
        if (owner instanceof WndQuickBag) ((WndQuickBag) owner).agentMinCliInspectItem((InventorySlot) button);
        else button.agentMinActivate();
    }

    /** Pin before activation destroys the native detail; never serialize the Item into the UI tree. */
    public static ItemAction itemAction(Window owner, Button button) {
        if (!(owner instanceof WndUseItem) || !isNativeWindow(owner)) return null;
        WndUseItem detail = (WndUseItem) owner;
        String action = detail.agentMinCliAction(button);
        return action == null ? null : new ItemAction(detail.item, action);
    }

    public static final class ItemAction {
        public final Item item;
        public final String action;

        private ItemAction(Item item, String action) {
            this.item = item;
            this.action = action;
        }
    }

    public static ScrollPane scrollPane(Window owner) {
        return isNativeWindow(owner) && owner instanceof WndUseItem ? ((WndUseItem) owner).agentMinCliScrollPane() : null;
    }

    /** Pass to Selection.capture's existing uiInputWindow parameter for a pending native item action. */
    public static Window inputWindow() {
        Window top = topWindow();
        return GameScene.agentMinPlayerReady() && isNativeWindow(top) ? top : null;
    }

    private boolean surfaceAvailable() {
        if (surface instanceof WndUseItem) return ((WndUseItem) surface).agentMinCliAvailable();
        if (surface instanceof WndQuickBag) return ((WndQuickBag) surface).agentMinCliAvailable();
        if (window != null) return window.agentMinCliAvailable();
        return pane != null && pane.exists && pane.isVisible() && pane.isActive()
                && Dungeon.hero.belongings.getBags().contains(pane.agentMinCliActiveBag());
    }

    private static Window topWindow() {
        return topWindow(Game.scene());
    }

    private static Window topWindow(Gizmo root) {
        if (root == null || !root.exists || !root.isVisible()) return null;
        Window top = root instanceof Window ? (Window) root : null;
        if (root instanceof Group && ((Group) root).members != null) {
            for (Gizmo child : ((Group) root).members) {
                Window nested = topWindow(child);
                if (nested != null) top = nested;
            }
        }
        return top;
    }
}
