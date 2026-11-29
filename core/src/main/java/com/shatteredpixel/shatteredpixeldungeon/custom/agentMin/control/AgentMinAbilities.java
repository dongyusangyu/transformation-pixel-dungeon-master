package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WeaponSpecialAction;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.DivineWoodStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Scene;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/** Render-thread adapter for the two existing bindings. Only its immutable JSON crosses threads. */
public final class AgentMinAbilities {
    private static final AtomicLong SERIAL = new AtomicLong();
    private static final String[] GUARDS = {"runId", "runEpoch", "worldRevision"};
    private Thread ownerThread;
    private Scene scene;
    private JsonValue state;
    private Hero hero;
    private Level level;
    private long inputGeneration;
    private float actorTime;
    private int position;
    private final Map<String, Binding> bindings = new LinkedHashMap<>();

    /** Call at every published boundary, including busy/menu boundaries, to retire stale identities. */
    public String capture(Scene scene, String stateJson) {
        if (ownerThread == null) ownerThread = Thread.currentThread();
        if (ownerThread != Thread.currentThread()) throw new IllegalStateException("WRONG_THREAD");
        JsonValue nextState = new JsonReader().parse(stateJson);
        boolean sameScope = this.scene == scene && state != null
                && Objects.equals(state.getString("runId", null), nextState.getString("runId", null))
                && Objects.equals(state.getString("runEpoch", null), nextState.getString("runEpoch", null));
        this.scene = scene;
        state = nextState;
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        for (String key : Arrays.asList("phase", "runId", "runEpoch", "worldRevision")) {
            JsonValue value = state.get(key);
            // JsonReader treats a standalone empty string as no root; copy these scalars directly.
            result.addChild(key, value == null || value.isNull() ? new JsonValue(JsonValue.ValueType.nullValue)
                    : value.isString() ? new JsonValue(value.asString()) : new JsonValue(value.asLong()));
        }
        JsonValue rows = new JsonValue(JsonValue.ValueType.array);
        result.addChild("abilities", rows);
        // Phase and scheduler checks must precede all reads of live hero/bindings.
        if (!atBoundary()) {
            bindings.clear(); hero = null; level = null;
            result.addChild("available", new JsonValue(false));
            return result.toJson(JsonWriter.OutputType.json);
        }
        sameScope &= hero == Dungeon.hero && level == Dungeon.level;
        hero = Dungeon.hero;
        level = Dungeon.level;
        inputGeneration = hero.inputGeneration();
        position = hero.pos;
        actorTime = Actor.absoluteTime();
        Map<String, Binding> previous = new LinkedHashMap<>(bindings);
        bindings.clear();
        boolean available = false;
        for (boolean primary : new boolean[]{true, false}) {
            Button button = primary ? ActionIndicator.instance : ActionIndicator1.instance;
            Object action = primary ? ActionIndicator.action : ActionIndicator1.action;
            if (button == null || action == null || !attached(button)) continue;
            Binding old = previous.get(primary ? "primary" : "secondary");
            long revision = bindingRevision(primary);
            boolean owned = owned(action);
            String name = owned ? actionName(primary, action) : "";
            Binding binding = new Binding(primary, button, action, revision, name,
                    sameScope && old != null && !old.consumed && old.button == button && old.action == action
                            && old.revision == revision && Objects.equals(old.name, name)
                            ? old.handle : "ability-" + SERIAL.incrementAndGet());
            binding.reason = reason(binding);
            binding.chooserReason = reason(binding, true);
            boolean inProgress = owned && binding.inProgress();
            JsonValue row = new JsonValue(JsonValue.ValueType.object);
            add(row, "handle", binding.handle);
            add(row, "slot", binding.slot());
            add(row, "name", name == null ? "" : name);
            add(row, "reason", binding.reason);
            row.addChild("enabled", new JsonValue(binding.reason.isEmpty()));
            row.addChild("inProgress", new JsonValue(inProgress));
            row.addChild("chooserEnabled", new JsonValue(binding.chooserReason.isEmpty()));
            add(row, "chooserReason", binding.chooserReason);
            rows.addChild(row);
            bindings.put(binding.slot(), binding);
            available |= binding.reason.isEmpty();
        }
        result.addChild("available", new JsonValue(available));
        return result.toJson(JsonWriter.OutputType.json);
    }

    /** Pure validation; null means the captured execution eligibility is still valid. */
    public String validate(Map<String, String> args) {
        return validate(args, false);
    }

    public String validate(Map<String, String> args, boolean choose) {
        if (ownerThread != Thread.currentThread()) return "WRONG_THREAD";
        if (args == null || args.size() != 4 || !args.keySet().containsAll(
                Arrays.asList("runId", "runEpoch", "worldRevision", "ability"))) return "INVALID_ARGUMENTS";
        for (String value : args.values()) if (value == null || value.isEmpty()) return "INVALID_ARGUMENTS";
        if (state == null) return "NOT_READY";
        for (String key : GUARDS) {
            if (!Objects.equals(state.getString(key, null), args.get(key)))
                return key.equals("worldRevision") ? "STALE_WORLD" : "STALE_RUN";
        }
        if (Game.instance == null || Game.scene() != scene) return "STALE_SCENE";
        if (!atBoundary()) return "NOT_READY";
        if (Dungeon.hero != hero || Dungeon.level != level || hero.inputGeneration() != inputGeneration
                || hero.pos != position || Float.compare(actorTime, Actor.absoluteTime()) != 0) return "STALE_WORLD";
        Binding binding = resolve(args.get("ability"));
        if (binding == null || binding.consumed) return "INVALID_ABILITY";
        if (binding.button != (binding.primary ? ActionIndicator.instance : ActionIndicator1.instance)
                || binding.action != (binding.primary ? ActionIndicator.action : ActionIndicator1.action)
                || binding.revision != bindingRevision(binding.primary))
            return "INVALID_ABILITY";
        String current = reason(binding, choose);
        if (!current.isEmpty()) return current;
        if (!Objects.equals(binding.name, actionName(binding.primary, binding.action))) return "INVALID_ABILITY";
        String captured = choose ? binding.chooserReason : binding.reason;
        return captured.isEmpty() ? null : captured;
    }

    /** Consume before onClick, including callbacks that throw or open a selection window. */
    public void execute(Map<String, String> args) {
        execute(args, false);
    }

    public void execute(Map<String, String> args, boolean choose) {
        String error = validate(args, choose);
        if (error != null) throw new IllegalStateException(error);
        Binding binding = resolve(args.get("ability"));
        binding.consumed = true;
        if (choose) ((ActionIndicator) binding.button).agentMinCliChooseActions();
        else binding.button.agentMinActivate();
    }

    private boolean atBoundary() {
        return state != null && ("ready".equals(state.getString("phase", ""))
                || "blocked".equals(state.getString("phase", "")))
                && scene instanceof GameScene && Game.instance != null && Game.scene() == scene
                && GameScene.agentMinPlayerReady() && Dungeon.level != null;
    }

    private Binding resolve(String handle) {
        for (Binding binding : bindings.values()) if (binding.handle.equals(handle)) return binding;
        return null;
    }

    private String reason(Binding binding) {
        return reason(binding, false);
    }

    private String reason(Binding binding, boolean choose) {
        if (!attached(binding.button)) return "CONTROL_UNAVAILABLE";
        if (!binding.button.isVisible()) return "HIDDEN";
        if (!binding.button.isActive()) return "DISABLED";
        if (!Objects.equals(binding.button.agentMinControlId(), "ability." + binding.slot())) return "CONTROL_UNAVAILABLE";
        if (hasWindow(scene) || GameScene.interfaceBlockingHero()) return "MODAL_BLOCKED";
        if (GameScene.agentMinCellSelectorActive()) return "SELECTION_ACTIVE";
        if (!owned(binding.action)) return "NOT_OWNED";
        if (choose) return !binding.primary ? "NO_CHOOSER"
                : ActionIndicator.usableActionCount() > 1 ? "" : "NO_ALTERNATIVES";
        // Audit: all current buff usable/name queries are read-only (Combo requirements,
        // Preparation range, SnipersMark bow lookup, Tome quickSpell name/targeting included).
        // WeaponSpecialAction delegates to specialActionAvailable: LakeSword/MountainGuard
        // only read state; DivineWoodStaff writes displayedRange and calls refresh. For it,
        // use only the result from normal UI update, guarded by the same input boundary.
        // Do not call target/autoAim, visuals, actions(), or reconcile to answer this query.
        boolean usable;
        if (binding.action instanceof DivineWoodStaff) {
            usable = !binding.primary && ((ActionIndicator1) binding.button)
                    .agentMinCachedUsable((ActionIndicator1.Action) binding.action);
        } else {
            usable = binding.primary ? ActionIndicator.canShowAction((ActionIndicator.Action) binding.action)
                    : ActionIndicator1.canShowAction((ActionIndicator1.Action) binding.action);
        }
        if (!usable) return "UNUSABLE";
        if (binding.primary && binding.inProgress()
                && !((ActionIndicator.Action) binding.action).canHandleClickWhileInProgress()) return "IN_PROGRESS";
        return "";
    }

    private boolean owned(Object action) {
        if (action instanceof Buff) {
            Buff buff = (Buff) action;
            return buff.target == hero && hero.buffs().contains(buff);
        }
        if (hero.belongings == null) return false;
        if (action instanceof WeaponSpecialAction) return hero.belongings.weapon() == action;
        return action instanceof Item && hero.belongings.contains((Item) action);
    }

    private boolean attached(Button button) {
        for (Gizmo node = button; node != null; node = node.parent) {
            if (!node.exists) return false;
            if (node == scene) return true;
            if (node instanceof Window || node.parent == null || node.parent.members == null
                    || !node.parent.members.contains(node)) return false;
        }
        return false;
    }

    private static boolean hasWindow(Gizmo node) {
        if (node == null || !node.exists || !node.isVisible()) return false;
        if (node instanceof Window) return true;
        if (node instanceof Group && ((Group) node).members != null)
            for (Gizmo child : ((Group) node).members) if (hasWindow(child)) return true;
        return false;
    }

    private static void add(JsonValue row, String key, String value) { row.addChild(key, new JsonValue(value)); }

    private static long bindingRevision(boolean primary) {
        return primary ? ActionIndicator.agentMinBindingRevision() : ActionIndicator1.agentMinBindingRevision();
    }

    private static String actionName(boolean primary, Object action) {
        return primary ? ((ActionIndicator.Action) action).actionName() : ((ActionIndicator1.Action) action).actionName();
    }

    private static final class Binding {
        final boolean primary;
        final Button button;
        final Object action;
        final String handle;
        final long revision;
        final String name;
        String reason;
        String chooserReason;
        boolean consumed;

        Binding(boolean primary, Button button, Object action, long revision, String name, String handle) {
            this.primary = primary; this.button = button; this.action = action; this.handle = handle;
            this.revision = revision; this.name = name;
        }
        String slot() { return primary ? "primary" : "secondary"; }
        boolean inProgress() { return primary ? ((ActionIndicator.Action) action).isActionInProgress()
                : ((ActionIndicator1.Action) action).isActionInProgress(); }
    }
}
