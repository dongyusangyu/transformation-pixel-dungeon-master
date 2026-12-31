package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Live, per-build-attempt consumption of a value-only floor. Never used by the query planner. */
public final class ContentBuild {
    public final ContentPlan.Floor floor;
    private final ContentPlan.Delivery delivery;
    private final Map<Room, ContentPlan.Source> bindings = new IdentityHashMap<>();
    private final Set<String> bound = new HashSet<>();
    private final Map<String, GenerationPlan.Drop> artifactReplacements = new HashMap<>();
    private final List<MimicOverlay> mimicOverlays = new ArrayList<>();
    private final float mimicMultiplier = MimicTooth.mimicChanceMultiplier();
    private boolean failed;
    private boolean roomsCreated;
    private boolean objectivesPrepared;

    public ContentBuild(ContentPlan.Floor floor) {
        this.floor = Objects.requireNonNull(floor, "floor");
        delivery = new ContentPlan.Delivery(floor);
    }

    /** Called in the live transaction before room painters can change the delivery order. */
    public void reserveArtifacts() {
        List<GenerationPlan.Drop> artifacts = new ArrayList<>();
        Map<String, Class<?>> impRings = new HashMap<>();
        for (ContentPlan.Source source : floor.sources) {
            Class<?> impRing = source.kind == ContentPlan.Kind.QUEST && source.carrier == AmbitiousImpRoom.class
                    ? source.rewards.get(1).type : null;
            for (GenerationPlan.Drop drop : source.inventory) {
                if (Artifact.class.isAssignableFrom(drop.type)) {
                    artifacts.add(drop);
                    if (impRing != null && Ring.class.isAssignableFrom(impRing)) impRings.put(drop.sourceId, impRing);
                }
            }
        }
        if (artifacts.isEmpty()) return;
        List<Class<?>> order = Generator.liveArtifactOrder();
        artifacts.sort(Comparator.comparingInt(drop -> order.indexOf(drop.type)));
        for (GenerationPlan.Drop drop : artifacts) {
            if (!Generator.claimArtifact(drop.type.asSubclass(Artifact.class))) {
                Class<?> next = Generator.drawClass(Generator.Category.ARTIFACT, null, floor.context.randomMode, null);
                artifactReplacements.put(drop.sourceId, drop.replaceArtifact(next, floor.context, impRings.get(drop.sourceId)));
            }
        }
    }

    /** Constructs live carriers only. Entrance, exit and connector geometry belong to the builder. */
    public List<Room> createRooms(java.util.Random geometry) {
        checkUsable();
        Objects.requireNonNull(geometry, "geometry");
        if (roomsCreated || !bindings.isEmpty()) throw new IllegalStateException("Content rooms already created or bound");
        roomsCreated = true;
        List<Room> result = new ArrayList<>();
        com.watabou.utils.Random.pushGenerator(geometry);
        try {
            for (ContentPlan.Source source : floor.sources) {
                if (source.kind != ContentPlan.Kind.ROOM && source.kind != ContentPlan.Kind.QUEST_ROOM
                        && source.kind != ContentPlan.Kind.SHOP) continue;
                Room room = source.carrier.asSubclass(Room.class).getDeclaredConstructor().newInstance();
                room.swapLayoutRandom(geometry);
                if (ContentRewards.supportsDelivery(source.carrier)) bind(room, source);
                else {
                    if (!source.inventory.isEmpty()) throw new IllegalStateException("Missing content painter: " + source.id);
                    take(source);
                }
                result.add(room);
            }
        } catch (ReflectiveOperationException failure) {
            failed = true;
            throw new IllegalStateException("Cannot construct a planned content room", failure);
        } catch (RuntimeException | Error failure) {
            failed = true;
            throw failure;
        } finally {
            com.watabou.utils.Random.popGenerator();
        }
        return Collections.unmodifiableList(result);
    }

    public void bind(Room room, ContentPlan.Source source) {
        checkUsable();
        Objects.requireNonNull(room, "room");
        Objects.requireNonNull(source, "source");
        if (!floor.sources.contains(source) || source.carrier != room.getClass() || !ContentRewards.supportsDelivery(source.carrier)
                || (source.kind != ContentPlan.Kind.ROOM && source.kind != ContentPlan.Kind.QUEST_ROOM
                && source.kind != ContentPlan.Kind.SHOP)) {
            throw new IllegalArgumentException("Room does not match its planned carrier");
        }
        if (bindings.containsKey(room) || bound.contains(source.id)) {
            throw new IllegalStateException("Content carrier already bound: " + source.id);
        }
        bindings.put(room, source);
        bound.add(source.id);
        if (room instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoardRoom) {
            ((com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoardRoom) room)
                    .prepareContentCapacity(source.rewards.size());
        }
        if (source.kind == ContentPlan.Kind.SHOP) {
            try {
                ((ShopRoom) room).prepareContentItems(take(room));
            } catch (RuntimeException | Error failure) {
                failed = true;
                throw failure;
            }
        }
    }

    public ContentPlan.Source source(Room room) {
        checkUsable();
        ContentPlan.Source source = bindings.get(room);
        if (source == null) throw new IllegalStateException("Unbound content room: " + room.getClass().getName());
        return source;
    }

    public List<Item> take(Room room, int from, int to) {
        ContentPlan.Source source = source(room);
        if (from < 0 || to < from || to > source.rewards.size()) {
            throw new IllegalArgumentException("Invalid planned reward range");
        }
        List<String> ids = new ArrayList<>();
        for (GenerationPlan.Drop drop : source.rewards.subList(from, to)) ids.add(drop.sourceId);
        return materialize(delivery.take(source.id, ids));
    }

    public List<Item> take(Room room) {
        return take(source(room));
    }

    public List<Item> take(ContentPlan.Source source) {
        checkUsable();
        if (!floor.sources.contains(source)) throw new IllegalArgumentException("Foreign content source");
        return materialize(delivery.take(source.id));
    }

    public Item takeOne(Room room, int index) {
        return take(room, index, index + 1).get(0);
    }

    public Item takeLevelObjective(Class<?> carrier, Class<? extends Item> type) {
        checkUsable();
        ContentPlan.Source match = null;
        for (ContentPlan.Source source : floor.sources) {
            if (source.kind != ContentPlan.Kind.OBJECTIVE || source.carrier != carrier
                    || source.objective.trigger != ContentObjectives.Trigger.LEVEL_GENERATION
                    || source.rewards.size() != 1 || source.rewards.get(0).type != type) continue;
            if (match != null) throw new IllegalStateException("Ambiguous generated objective: " + type.getName());
            match = source;
        }
        if (match == null) throw new IllegalStateException("Missing generated objective: " + type.getName());
        return take(match).get(0);
    }

    /** Geometry supplies only the landing cell; carrier identity and inventory were already rolled. */
    public void placeContainer(com.shatteredpixel.shatteredpixeldungeon.levels.Level level,
            Room room, int carrierIndex, int cell) {
        placeContainer(level, source(room), carrierIndex, cell);
    }

    public void placeContainer(com.shatteredpixel.shatteredpixeldungeon.levels.Level level,
            ContentPlan.Source source, int carrierIndex, int cell) {
        checkUsable();
        if (!floor.sources.contains(source)) throw new IllegalArgumentException("Foreign content source");
        ContentContainers.Carrier carrier = source.containers.get(carrierIndex);
        List<String> ids = new ArrayList<>();
        for (GenerationPlan.Drop drop : carrier.inventory.rewards) ids.add(drop.sourceId);
        for (GenerationPlan.Drop drop : carrier.external) ids.add(drop.sourceId);
        List<Item> items = materialize(delivery.take(source.id, ids));
        List<Item> contained = items.subList(0, carrier.inventory.rewards.size());
        try {
            if (carrier.form.mimicType != null) {
                Mimic mimic = Mimic.fromContent(cell, carrier.form.mimicType, floor.context.scalingDepth, contained);
                level.mobs.add(mimic);
                if (mimicMultiplier > 1 && (mimic.getClass() == Mimic.class || mimic.getClass() == GoldenMimic.class)) {
                    mimicOverlays.add(new MimicOverlay(carrier, mimic, null, null));
                }
            } else {
                Heap.Type heap = Heap.Type.valueOf(carrier.form.name());
                for (Item item : contained) {
                    Heap dropped = level.drop(item, cell);
                    dropped.type = heap;
                    if (heap == Heap.Type.SKELETON) dropped.setHauntedIfCursed();
                    if (mimicMultiplier > 1 && carrier.mimicToothBaseChance > 0 && contained.size() == 1) {
                        mimicOverlays.add(new MimicOverlay(carrier, null, dropped, item));
                    }
                }
            }
            for (Item item : items.subList(contained.size(), items.size())) level.addItemToSpawn(item);
        } catch (RuntimeException | Error failure) {
            failed = true;
            throw failure;
        }
    }

    /** Runs after all normal placements, so a disguised chest cannot change subsequent landing cells. */
    public void applyMimicTooth(Level level) {
        for (MimicOverlay overlay : mimicOverlays) {
            String id = overlay.carrier.id + "/mimic_tooth";
            long seed = 0xcbf29ce484222325L;
            for (int i = 0; i < id.length(); i++) seed = (seed ^ id.charAt(i)) * 0x100000001b3L;
            java.util.Random random = Random.seeded(seed);
            if (overlay.mimic != null) {
                if (level.mobs.contains(overlay.mimic)) {
                    overlay.mimic.items.addAll(GenerationPlan.mimicToothRewards(overlay.carrier.form.mimicType,
                            floor.context, false, floor.profile.challenges, random, id));
                }
                continue;
            }
            Heap heap = overlay.heap;
            int cell = heap.pos;
            if (random.nextFloat() >= overlay.carrier.extraMimicChance(mimicMultiplier)
                    || level.heaps.get(cell) != heap || heap.type != Heap.Type.valueOf(overlay.carrier.form.name())
                    || heap.size() != 1 || heap.peek() != overlay.item || overlay.item.quantity() != overlay.quantity
                    || !level.insideMap(cell) || !level.passable[cell] || level.solid[cell] || level.pit[cell]
                    || level.traps.get(cell) != null || level.findMob(cell) != null) continue;
            Class<? extends Mimic> type = heap.type == Heap.Type.LOCKED_CHEST ? GoldenMimic.class : Mimic.class;
            List<Item> rewards = new ArrayList<>();
            rewards.add(overlay.item);
            rewards.addAll(GenerationPlan.mimicToothRewards(type, floor.context, true,
                    floor.profile.challenges, random, id));
            Mimic mimic = Mimic.fromContent(cell, type, floor.context.scalingDepth, rewards);
            heap.destroy(level);
            level.mobs.add(mimic);
        }
        mimicOverlays.clear();
    }

    public void placeToothEbonyMimic(Level level, int cell, java.util.Random random) {
        String id = floor.context.seed + "/" + floor.context.depth + "/ebony/mimic_tooth";
        List<Item> rewards = GenerationPlan.mimicToothRewards(EbonyMimic.class, floor.context, true,
                floor.profile.challenges, random, id);
        level.mobs.add(Mimic.fromContent(cell, EbonyMimic.class, floor.context.scalingDepth, rewards));
    }

    private static final class MimicOverlay {
        final ContentContainers.Carrier carrier;
        final Mimic mimic;
        final Heap heap;
        final Item item;
        final int quantity;

        MimicOverlay(ContentContainers.Carrier carrier, Mimic mimic, Heap heap, Item item) {
            this.carrier = carrier;
            this.mimic = mimic;
            this.heap = heap;
            this.item = item;
            this.quantity = item == null ? 0 : item.quantity();
        }
    }

    /** Delayed objectives keep their original trigger, but their inventory is owned by the saved level. */
    public void prepareDeferredRewards(com.shatteredpixel.shatteredpixeldungeon.levels.Level level) {
        checkUsable();
        Objects.requireNonNull(level, "level");
        if (objectivesPrepared) throw new IllegalStateException("Content objectives already prepared");
        objectivesPrepared = true;
        Map<Class<?>, List<Item>> rewards = new java.util.LinkedHashMap<>();
        try {
            for (ContentPlan.Source source : floor.sources) {
                if (source.kind != ContentPlan.Kind.OBJECTIVE
                        || source.objective.trigger == ContentObjectives.Trigger.LEVEL_GENERATION
                        || source.objective.trigger == ContentObjectives.Trigger.OPEN_REMAINS) continue;
                rewards.computeIfAbsent(source.carrier, key -> new ArrayList<>()).addAll(take(source));
            }
            level.prepareContentRewards(rewards);
        } catch (RuntimeException | Error failure) {
            failed = true;
            throw failure;
        }
    }

    public void verifyComplete() {
        checkUsable();
        delivery.verifyComplete();
    }

    private List<Item> materialize(List<GenerationPlan.Drop> drops) {
        List<Item> items = new ArrayList<>();
        try {
            for (GenerationPlan.Drop drop : drops) {
                drop = artifactReplacements.getOrDefault(drop.sourceId, drop);
                Item item = Objects.requireNonNull(drop.create(), "planned item");
                GenerationPlan.Equipment effects = drop.gameplayEquipment(
                        ParchmentScrap.curseChanceMultiplier(), ParchmentScrap.enchantChanceMultiplier(),
                        Dungeon.hero != null && Dungeon.hero.pointsInTalent(Talent.KEBI) > 1);
                if (effects != null) {
                    if (item instanceof Weapon) {
                        ((Weapon) item).enchant(effects.enchantment == null ? null : Reflection.newInstance(effects.enchantment));
                    } else if (item instanceof Armor) {
                        ((Armor) item).inscribe(effects.glyph == null ? null : Reflection.newInstance(effects.glyph));
                    }
                    item.cursed = effects.cursed;
                }
                if (drop.exoticEligible) {
                    Class<? extends Item> exotic = ExoticPotion.regToExo.get(drop.type);
                    if (exotic == null) exotic = ExoticScroll.regToExo.get(drop.type);
                    // An independent per-source roll cannot advance the baseline or the layout stream.
                    long seed = 0x45584F5449435636L;
                    for (int i = 0; i < drop.sourceId.length(); i++) seed = (seed ^ drop.sourceId.charAt(i)) * 0x100000001B3L;
                    if (exotic != null && Random.seeded(seed).nextFloat() < ExoticCrystals.consumableExoticChance()) {
                        item = Reflection.newInstance(exotic).quantity(drop.quantity);
                        item.setGenerationSource(drop.sourceId);
                    }
                }
                items.add(item);
            }
        } catch (RuntimeException | Error failure) {
            // The whole geometry attempt must be discarded; consumed entries cannot be rerolled in-place.
            failed = true;
            throw failure;
        }
        return Collections.unmodifiableList(items);
    }

    private void checkUsable() {
        if (failed) throw new IllegalStateException("Discard the failed content build before retrying");
    }
}
