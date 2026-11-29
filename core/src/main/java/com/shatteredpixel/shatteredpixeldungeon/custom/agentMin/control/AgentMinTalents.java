package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTalent;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Scene;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

/** Only render-thread reads of native allocations; HTTP readers receive immutable JSON. */
public final class AgentMinTalents {
    private static final AtomicLong SERIAL = new AtomicLong();
    private Thread owner;
    private Scene scene;
    private JsonValue state;
    private Hero hero;
    private Level level;
    private long generation;
    private int pos;
    private float time;
    private final Map<String, Entry> entries = new LinkedHashMap<>();

    public String capture(Scene scene, String stateJson) {
        if (owner == null) owner = Thread.currentThread();
        if (owner != Thread.currentThread()) throw new IllegalStateException("WRONG_THREAD");
        JsonValue next = new JsonReader().parse(stateJson);
        boolean same = this.scene == scene && state != null;
        for (String key : Arrays.asList("runId", "runEpoch", "worldRevision"))
            same &= state != null && Objects.equals(state.getString(key, null), next.getString(key, null));
        this.scene = scene;
        state = next;
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        for (String key : Arrays.asList("phase", "runId", "runEpoch", "worldRevision")) {
            JsonValue value = state.get(key);
            result.addChild(key, value == null || value.isNull() ? new JsonValue(JsonValue.ValueType.nullValue)
                    : value.isString() ? new JsonValue(value.asString()) : new JsonValue(value.asLong()));
        }
        JsonValue rows = new JsonValue(JsonValue.ValueType.array);
        result.addChild("talents", rows);
        boolean available = false;
        if (!atBoundary()) {
            entries.clear(); hero = null; level = null;
        } else {
            same &= hero == Dungeon.hero && level == Dungeon.level && generation == Dungeon.hero.inputGeneration()
                    && pos == Dungeon.hero.pos && Float.compare(time, Actor.absoluteTime()) == 0;
            hero = Dungeon.hero; level = Dungeon.level;
            generation = hero.inputGeneration(); pos = hero.pos; time = Actor.absoluteTime();
            Map<String, Entry> previous = new LinkedHashMap<>(entries);
            entries.clear();
            String blocked = blocked();
            for (int tier = 1; tier <= Math.min(Talent.MAX_TALENT_TIERS, hero.talents.size()); tier++) {
                for (Talent talent : hero.talents.get(tier-1).keySet()) {
                    TalentButton.Upgrade upgrade = new TalentButton.Upgrade(hero, tier, talent);
                    Entry old = previous.get(tier + ":" + talent.name());
                    Entry entry = new Entry(upgrade, same && old != null && !old.consumed && upgrade.same(old.upgrade)
                            ? old.handle : "talent-" + SERIAL.incrementAndGet());
                    entries.put(tier + ":" + talent.name(), entry);
                    String reason = blocked.isEmpty() ? upgrade.reason() : blocked;
                    JsonValue row = new JsonValue(JsonValue.ValueType.object);
                    row.addChild("handle", new JsonValue(entry.handle));
                    row.addChild("name", new JsonValue(talent.title()));
                    row.addChild("tier", new JsonValue(tier));
                    row.addChild("points", new JsonValue(upgrade.points));
                    row.addChild("maxPoints", new JsonValue(talent.maxPoints()));
                    row.addChild("availablePoints", new JsonValue(upgrade.available));
                    row.addChild("enabled", new JsonValue(reason.isEmpty()));
                    row.addChild("reason", new JsonValue(reason));
                    if (reason.isEmpty() || (blocked.isEmpty() && upgrade.points > 0)) {
                        row.addChild("description", new JsonValue(WndInfoTalent.description(hero, talent, false)));
                    }
                    rows.addChild(row);
                    available |= reason.isEmpty();
                }
            }
        }
        result.addChild("available", new JsonValue(available));
        return result.toJson(JsonWriter.OutputType.json);
    }

    public String validate(Map<String, String> args) {
        if (owner != Thread.currentThread()) return "WRONG_THREAD";
        if (args == null || args.size() != 4 || !args.keySet().containsAll(
                Arrays.asList("runId", "runEpoch", "worldRevision", "talent"))) return "INVALID_ARGUMENTS";
        for (String value : args.values()) if (value == null || value.isEmpty()) return "INVALID_ARGUMENTS";
        if (state == null) return "NOT_READY";
        for (String key : Arrays.asList("runId", "runEpoch", "worldRevision"))
            if (!Objects.equals(state.getString(key, null), args.get(key)))
                return key.equals("worldRevision") ? "STALE_WORLD" : "STALE_RUN";
        if (Game.instance == null || Game.scene() != scene) return "STALE_SCENE";
        if (!atBoundary()) return "NOT_READY";
        if (hero != Dungeon.hero || level != Dungeon.level || generation != hero.inputGeneration()
                || pos != hero.pos || Float.compare(time, Actor.absoluteTime()) != 0) return "STALE_WORLD";
        String blocked = blocked();
        if (!blocked.isEmpty()) return blocked;
        Entry entry = find(args.get("talent"));
        if (entry == null || entry.consumed) return "INVALID_TALENT";
        String reason = entry.upgrade.reason();
        return reason.isEmpty() ? null : reason;
    }

    public void execute(Map<String, String> args) {
        String error = validate(args);
        if (error != null) throw new IllegalStateException(error);
        Entry entry = find(args.get("talent"));
        entry.consumed = true;
        GameScene.show(entry.upgrade.window(null));
    }

    private Entry find(String handle) {
        for (Entry entry : entries.values()) if (entry.handle.equals(handle)) return entry;
        return null;
    }

    private boolean atBoundary() {
        return state != null && ("ready".equals(state.getString("phase", "")) || "blocked".equals(state.getString("phase", "")))
                && scene instanceof GameScene && Game.instance != null && Game.scene() == scene
                && GameScene.agentMinPlayerReady() && Dungeon.level != null;
    }

    private String blocked() {
        if (hasWindow(scene) || GameScene.interfaceBlockingHero()) return "MODAL_BLOCKED";
        return GameScene.agentMinCellSelectorActive() ? "SELECTION_ACTIVE" : "";
    }

    private static boolean hasWindow(Gizmo node) {
        if (node == null || !node.exists || !node.isVisible()) return false;
        if (node instanceof Window) return true;
        if (node instanceof Group && ((Group) node).members != null)
            for (Gizmo child : ((Group) node).members) if (hasWindow(child)) return true;
        return false;
    }

    private static final class Entry {
        final TalentButton.Upgrade upgrade;
        final String handle;
        boolean consumed;
        Entry(TalentButton.Upgrade upgrade, String handle) { this.upgrade = upgrade; this.handle = handle; }
    }
}
