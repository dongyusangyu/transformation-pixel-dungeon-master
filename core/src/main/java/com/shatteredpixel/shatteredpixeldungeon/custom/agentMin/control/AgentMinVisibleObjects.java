package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.TransformMimic;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.mimic.CrystalMimicForChallenge;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.mimic.GoldenMimicForChallenge;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom.EternalFire;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.IntConsumer;

/** Read-only render-boundary observation, returned as detached JSON for transport readers. */
public final class AgentMinVisibleObjects {
    private static final String SENTRY_FLOOR = "sentry_floor";
    private static volatile IntConsumer surpriseHitSink;

    private AgentMinVisibleObjects() { }

    public static void setSurpriseHitSink(IntConsumer sink) {
        surpriseHitSink = sink;
    }

    /** Mirrors the native surprise visual after the hit, never a prediction of enemy awareness. */
    public static void recordSurpriseHit(Char attacker, Mob target) {
        IntConsumer sink = surpriseHitSink;
        if (sink != null && attacker == Dungeon.hero && Dungeon.level != null
                && mobVisible(Dungeon.level, target) && target.sprite != null
                && target.sprite.visible && target.sprite.parent != null) sink.accept(target.pos);
    }

    /** Caller must hold the same render-safe observation boundary used for the player snapshot. */
    public static String capture(Level level, Hero hero) {
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        JsonValue heaps = new JsonValue(JsonValue.ValueType.array);
        JsonValue interactables = new JsonValue(JsonValue.ValueType.array);
        result.addChild("heaps", heaps);
        result.addChild("interactables", interactables);
        if (level != null && hero != null && level.heroFOV != null) {
            addVisiblePlants(level, result);
            JsonValue hazards = new JsonValue(JsonValue.ValueType.array);
            addVisibleBlob(level, hazards, Fire.class, "fire");
            addVisibleBlob(level, hazards, ToxicGas.class, "toxic_gas");
            addVisibleMagicalFire(level, hazards);
            addVisibleTraps(level, hazards);
            if (level == Dungeon.level) addVisibleWarnings(level, hazards);
            TreeMap<Integer, JsonValue> observedHeaps = new TreeMap<>();
            if (level.heaps != null) {
                for (Heap heap : level.heaps.valueList()) {
                    if (!heapVisible(level, heap)) continue;
                    JsonValue entry = heapCell(heap.pos, heap.type);
                    // WndInfoItem shows only the top item. Do not even peek inside closed containers.
                    if (heap.type == Heap.Type.HEAP || heap.type == Heap.Type.FOR_SALE) {
                        Item item = heap.peek();
                        if (item == null) continue;
                        entry.addChild("name", new JsonValue(item.name()));
                        entry.addChild("quantity", new JsonValue(item.quantity()));
                    }
                    observedHeaps.put(heap.pos, entry);
                }
            }

            ArrayList<Mob> observedMobs = new ArrayList<>();
            if (level.mobs != null) {
                for (Mob mob : level.mobs.toArray(new Mob[0])) {
                    if (!mobVisible(level, mob) || mob.alignment == Char.Alignment.ENEMY) continue;
                    // This predicate only reads state; canInteract/interact are deliberately not invoked.
                    if (!mob.heroShouldInteract()) continue;
                    Heap.Type appearance = chestDisguise(mob);
                    if (appearance != null) {
                        // Publish the same fields as a real chest, not a character or a second object.
                        observedHeaps.putIfAbsent(mob.pos, heapCell(mob.pos, appearance));
                    } else observedMobs.add(mob);
                }
            }
            for (JsonValue heap : observedHeaps.values()) heaps.addChild(heap);
            observedMobs.sort(Comparator.comparingInt(mob -> mob.pos));
            TreeSet<Integer> guardedFloor = new TreeSet<>();
            for (Mob mob : observedMobs) {
                JsonValue entry = cell(mob.pos);
                entry.addChild("name", new JsonValue(mob.name()));
                if (mob instanceof SentryRoom.Sentry) {
                    entry.addChild("hazardSource", new JsonValue(SENTRY_FLOOR));
                    entry.addChild("loreId", new JsonValue("mob_red_sentry"));
                    SentryRoom.Sentry sentry = (SentryRoom.Sentry) mob;
                    int count = Math.min(level.length(), level.heroFOV.length);
                    for (int pos = 0; pos < count; pos++) {
                        if (level.heroFOV[pos] && sentry.guardsFloor(level, pos)) guardedFloor.add(pos);
                    }
                }
                interactables.addChild(entry);
            }
            for (int pos : guardedFloor) hazards.addChild(hazard(pos, SENTRY_FLOOR));
            if (hazards.size > 0) result.addChild("hazards", hazards);
        }
        return result.toJson(JsonWriter.OutputType.json);
    }

    private static void addVisiblePlants(Level level, JsonValue result) {
        if (level.plants == null || level.plants.size == 0) return;
        JsonValue plants = new JsonValue(JsonValue.ValueType.array);
        for (Plant plant : level.plants.valueList()) {
            if (plant == null || !cellVisible(level, plant.pos)) continue;
            JsonValue entry = cell(plant.pos);
            entry.addChild("name", new JsonValue(plant.name()));
            plants.addChild(entry);
        }
        if (plants.size > 0) result.addChild("plants", plants);
    }

    private static void addVisibleBlob(Level level, JsonValue hazards, Class<? extends Blob> effect, String type) {
        forEachVisibleBlobCell(level, effect, pos -> hazards.addChild(hazard(pos, type)));
    }

    private static void forEachVisibleBlobCell(Level level, Class<? extends Blob> effect, IntConsumer visit) {
        if (level.blobs == null) return;
        Blob blob = level.blobs.get(effect);
        if (blob == null || blob.volume <= 0 || blob.cur == null) return;
        int count = Math.min(level.length(), Math.min(level.heroFOV.length, blob.cur.length));
        for (int pos = 0; pos < count; pos++) {
            if (level.heroFOV[pos] && blob.cur[pos] > 0) {
                visit.accept(pos);
            }
        }
    }

    private static void addVisibleMagicalFire(Level level, JsonValue hazards) {
        TreeSet<Integer> flames = new TreeSet<>();
        forEachVisibleBlobCell(level, EternalFire.class, flames::add);
        int width = level.width();
        if (flames.isEmpty() || width <= 0) return;

        // Only visible flames can explain the risk on adjacent visible cells.
        TreeSet<Integer> edges = new TreeSet<>();
        for (int pos : flames) {
            hazards.addChild(hazard(pos, "magical_fire"));
            if (pos % width > 0) edges.add(pos - 1);
            if (pos % width < width - 1) edges.add(pos + 1);
            edges.add(pos - width);
            edges.add(pos + width);
        }
        edges.removeAll(flames);
        int count = Math.min(level.length(), level.heroFOV.length);
        for (int pos : edges) {
            if (pos >= 0 && pos < count && level.heroFOV[pos]) {
                hazards.addChild(hazard(pos, "magical_fire_edge"));
            }
        }
    }

    private static void addVisibleWarnings(Level level, JsonValue hazards) {
        TreeSet<Integer> marked = new TreeSet<>();
        for (TargetedCell marker : TargetedCell.all()) {
            if (marker.exists && marker.parent != null && marker.isVisible() && cellVisible(level, marker.pos)) {
                marked.add(marker.pos);
            }
        }
        for (int pos : marked) hazards.addChild(hazard(pos, "warning"));
    }

    private static void addVisibleTraps(Level level, JsonValue hazards) {
        if (level.traps == null) return;
        for (Trap trap : level.traps.valueList()) {
            if (trap == null || !trap.visible || !trap.active || !cellVisible(level, trap.pos)) continue;
            JsonValue entry = hazard(trap.pos, "trap");
            entry.addChild("name", new JsonValue(trap.name()));
            hazards.addChild(entry);
        }
    }

    static boolean heapVisible(Level level, Heap heap) {
        return heap != null && heap.type != null && heap.seen && !heap.hidden && cellVisible(level, heap.pos);
    }

    static boolean mobVisible(Level level, Mob mob) {
        return mob != null && cellVisible(level, mob.pos) && mob.invisible == 0 && mob.isAlive()
                && mob.isVisibleEnemyForHero();
    }

    public static Heap.Type chestDisguise(Mob mob) {
        if (!(mob instanceof Mimic) || mob.alignment != Char.Alignment.NEUTRAL
                || mob instanceof EbonyMimic || mob instanceof TransformMimic) return null;
        if (mob instanceof CrystalMimic || mob instanceof CrystalMimicForChallenge) return Heap.Type.CRYSTAL_CHEST;
        if (mob instanceof GoldenMimic || mob instanceof GoldenMimicForChallenge) return Heap.Type.LOCKED_CHEST;
        return Heap.Type.CHEST;
    }

    static boolean cellVisible(Level level, int cell) {
        return level.heroFOV != null && cell >= 0 && cell < level.length()
                && cell < level.heroFOV.length && level.heroFOV[cell];
    }

    private static JsonValue cell(int cell) {
        JsonValue entry = new JsonValue(JsonValue.ValueType.object);
        entry.addChild("cell", new JsonValue(cell));
        return entry;
    }

    private static JsonValue heapCell(int cell, Heap.Type type) {
        JsonValue entry = cell(cell);
        entry.addChild("type", new JsonValue(type.name()));
        return entry;
    }

    private static JsonValue hazard(int cell, String type) {
        JsonValue entry = cell(cell);
        entry.addChild("type", new JsonValue(type));
        return entry;
    }
}
