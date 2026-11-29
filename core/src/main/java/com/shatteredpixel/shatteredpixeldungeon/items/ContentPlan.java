package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.QuestGenerationState;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Tincture;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalChoiceRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalPathRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalVaultRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Content-first protocol shared by new runs and seed queries; older runs keep their saved protocol. */
public final class ContentPlan {
    public static final int VERSION = 6;
    private static final long SOURCE_DOMAIN = 0x534F555243455336L;
    private static final long OBJECTIVE_DOMAIN = 0x4F424A4543545636L;
    private static final long CONTAINER_DOMAIN = 0x434F4E5441494E36L;

    private ContentPlan() { }

    /** Initial run inputs, not a snapshot of the player's later belongings or transformed profession. */
    public static final class Profile {
        public final long seed;
        public final int challenges;
        public final HeroClass heroClass;
        public final boolean randomMode;
        private final List<Floor> floors = new ArrayList<>();
        private Run replay;

        public Profile(long seed, int challenges, HeroClass heroClass, boolean randomMode) {
            this.seed = seed;
            this.challenges = challenges;
            this.heroClass = java.util.Objects.requireNonNull(heroClass, "heroClass");
            this.randomMode = randomMode;
        }

        public void store(Bundle bundle) {
            bundle.put("version", VERSION);
            bundle.put("seed", seed);
            bundle.put("challenges", challenges);
            bundle.put("hero_class", heroClass.name());
            bundle.put("random_mode", randomMode);
        }

        public static Profile restore(Bundle bundle) {
            if (bundle == null || bundle.isNull()) throw new IllegalArgumentException("Missing content profile");
            if (readInteger(bundle, "version") != VERSION) throw new IllegalArgumentException("Unsupported content profile version");
            long seed = readInteger(bundle, "seed");
            long challenges = readInteger(bundle, "challenges");
            String heroClass = bundle.getTyped("hero_class", String.class);
            Boolean randomMode = bundle.getTyped("random_mode", Boolean.class);
            if (challenges < Integer.MIN_VALUE || challenges > Integer.MAX_VALUE
                    || heroClass == null || randomMode == null) {
                throw new IllegalArgumentException("Invalid content profile fields");
            }
            return new Profile(seed, (int) challenges, HeroClass.valueOf(heroClass), randomMode);
        }

        private static long readInteger(Bundle bundle, String key) {
            Number value = bundle.getTyped(key, Number.class);
            if (value instanceof Integer || value instanceof Long) return value.longValue();
            throw new IllegalArgumentException("Invalid content profile integer: " + key);
        }

        /** Cache only this run's value descriptors; saves retain inputs and rebuild lazily after reload. */
        public synchronized Floor floor(int depth) {
            if (depth < 1 || depth > 25) throw new IllegalArgumentException("A main dungeon depth from 1 to 25 is required");
            if (floors.size() < depth) {
                if (replay == null) replay = new Run(this);
                while (floors.size() < depth) floors.add(replay.nextFloor());
                if (floors.size() == 25) replay = null;
            }
            return floors.get(depth - 1);
        }
    }

    public enum Kind { NATURAL, SUPPLY, ROOM, QUEST_ROOM, QUEST, SHOP, OBJECTIVE }

    /** A carrier identity and its inventory, independent of position, dimensions and layout retries. */
    public static final class Source {
        public final String id;
        public final Class<?> carrier;
        public final Kind kind;
        public final int taskType;
        public final Class<? extends Mob> guardianType;
        public final ContentObjectives.Objective objective;
        public final List<GenerationPlan.Drop> rewards;
        public final List<GenerationPlan.Drop> guaranteed;
        public final List<List<GenerationPlan.Drop>> options;
        public final List<GenerationPlan.Drop> conditional;
        public final List<ContentContainers.Carrier> containers;
        /** Obtainable inventory includes carrier bonuses, but excludes challenge-suppressed plants. */
        public final List<GenerationPlan.Drop> inventory;

        public boolean isDarknessTorchSupply() {
            return kind == Kind.SUPPLY && carrier == Torch.class;
        }

        private Source(GenerationPlan.Context context, Kind kind, Class<?> carrier, int ordinal,
                int taskType, List<GenerationPlan.Drop> rewards) {
            this(context, kind, carrier, ordinal, taskType, rewards, null);
        }

        private Source(GenerationPlan.Context context, Kind kind, Class<?> carrier, int ordinal,
                int taskType, List<GenerationPlan.Drop> rewards, Class<? extends Mob> guardianType) {
            this(context, kind, carrier, ordinal, taskType, rewards, guardianType, null);
        }

        private Source(GenerationPlan.Context context, Kind kind, Class<?> carrier, int ordinal,
                int taskType, List<GenerationPlan.Drop> rewards, Class<? extends Mob> guardianType,
                ContentObjectives.Objective objective) {
            this(context, kind, carrier, ordinal, taskType, rewards, guardianType, objective, Collections.emptyList());
        }

        private Source(GenerationPlan.Context context, Kind kind, Class<?> carrier, int ordinal,
                int taskType, List<GenerationPlan.Drop> rewards, Class<? extends Mob> guardianType,
                ContentObjectives.Objective objective, List<ContentContainers.Carrier> containers) {
            this(VERSION + "/" + context.seed + "/0/" + context.depth + "/content/"
                    + kind.name().toLowerCase(java.util.Locale.ROOT) + "/"
                    + (carrier == null ? "floor" : carrier.getSimpleName()) + "/" + ordinal,
                    kind, carrier, taskType, rewards, guardianType, objective, containers);
        }

        private Source(Source original, List<ContentContainers.Carrier> containers) {
            this(original.id, original.kind, original.carrier, original.taskType,
                    replaceContainerRewards(original.rewards, containers), original.guardianType,
                    original.objective, containers);
        }

        private Source(String id, Kind kind, Class<?> carrier, int taskType, List<GenerationPlan.Drop> rewards,
                Class<? extends Mob> guardianType, ContentObjectives.Objective objective,
                List<ContentContainers.Carrier> containers) {
            this(id, kind, carrier, taskType, rewards, guardianType, objective, containers, false);
        }

        private Source(Source original, boolean suppressPlants) {
            this(original.id, original.kind, original.carrier, original.taskType, original.rewards,
                    original.guardianType, original.objective, original.containers, suppressPlants);
        }

        private Source(String id, Kind kind, Class<?> carrier, int taskType, List<GenerationPlan.Drop> rewards,
                Class<? extends Mob> guardianType, ContentObjectives.Objective objective,
                List<ContentContainers.Carrier> containers, boolean suppressPlants) {
            this.id = id;
            this.kind = kind;
            this.carrier = carrier;
            this.taskType = taskType;
            this.guardianType = guardianType;
            this.objective = objective;
            this.rewards = bindRewards(id, kind, rewards);
            this.containers = Collections.unmodifiableList(new ArrayList<>(containers));
            List<GenerationPlan.Drop> inventory = mergeInventory(this.rewards, this.containers);
            List<GenerationPlan.Drop> guaranteed = new ArrayList<>(this.rewards);
            List<GenerationPlan.Drop> conditional = new ArrayList<>();
            List<List<GenerationPlan.Drop>> options = new ArrayList<>();
            classifyRewards(guaranteed, conditional, options);
            if (suppressPlants) {
                List<ContentCarriers.Role> roles = ContentCarriers.roles(this);
                for (int slot = 0; slot < roles.size(); slot++) {
                    if (roles.get(slot) == ContentCarriers.Role.PLANT) {
                        inventory.remove(this.rewards.get(slot));
                        guaranteed.remove(this.rewards.get(slot));
                    }
                }
            }
            this.inventory = Collections.unmodifiableList(inventory);
            List<List<GenerationPlan.Drop>> frozen = new ArrayList<>();
            for (List<GenerationPlan.Drop> option : options) frozen.add(Collections.unmodifiableList(new ArrayList<>(option)));
            this.options = Collections.unmodifiableList(frozen);
            this.guaranteed = Collections.unmodifiableList(guaranteed);
            this.conditional = Collections.unmodifiableList(conditional);
        }

        private static List<GenerationPlan.Drop> replaceContainerRewards(List<GenerationPlan.Drop> rewards,
                List<ContentContainers.Carrier> containers) {
            List<GenerationPlan.Drop> replaced = new ArrayList<>(rewards);
            for (ContentContainers.Carrier container : containers) {
                for (int slot = 0; slot < container.slots.size(); slot++) {
                    replaced.set(container.slots.get(slot), container.inventory.base.get(slot));
                }
            }
            return replaced;
        }

        private static List<GenerationPlan.Drop> bindRewards(String id, Kind kind, List<GenerationPlan.Drop> rewards) {
            List<GenerationPlan.Drop> identified = new ArrayList<>();
            for (int slot = 0; slot < rewards.size(); slot++) {
                GenerationPlan.Drop drop = java.util.Objects.requireNonNull(rewards.get(slot), "reward");
                // The old bag entry still participates in the shuffle and ID numbering, but is not seeded stock.
                if (kind == Kind.SHOP && ShopRoom.isOrdinaryShopBag(drop.type)) continue;
                identified.add(drop.sourceId == null ? new GenerationPlan.Drop(drop, id + "/" + slot) : drop);
            }
            return Collections.unmodifiableList(identified);
        }

        private static List<GenerationPlan.Drop> mergeInventory(List<GenerationPlan.Drop> rewards,
                List<ContentContainers.Carrier> containers) {
            List<GenerationPlan.Drop> inventory = new ArrayList<>(rewards);
            for (ContentContainers.Carrier container : containers) {
                inventory.addAll(container.inventory.extra);
                inventory.addAll(container.external);
            }
            return inventory;
        }

        private void classifyRewards(List<GenerationPlan.Drop> guaranteed, List<GenerationPlan.Drop> conditional,
                List<List<GenerationPlan.Drop>> options) {
            if (kind == Kind.QUEST) {
                guaranteed.clear();
                int count = carrier == BlacksmithRoom.class ? Math.min(4, rewards.size()) : rewards.size();
                for (int i = 0; i < count; i++) options.add(Collections.singletonList(rewards.get(i)));
                conditional.addAll(rewards.subList(count, rewards.size()));
            } else if (carrier == CrystalChoiceRoom.class || carrier == CrystalVaultRoom.class || carrier == CrystalPathRoom.class) {
                guaranteed.removeIf(drop -> !Key.class.isAssignableFrom(drop.type));
                List<GenerationPlan.Drop> candidates = new ArrayList<>(rewards);
                candidates.removeAll(guaranteed);
                int keys = guaranteed.stream().filter(drop -> drop.type == CrystalKey.class).mapToInt(drop -> drop.quantity).sum();
                if (carrier == CrystalPathRoom.class) {
                    if (candidates.size() != 6 || keys < 0 || keys > 6) throw new IllegalStateException("Invalid crystal-path inventory");
                    // Two ordered branches: near, middle, rear. Only opened prefixes are obtainable.
                    int[] left = {2, 0, 4}, right = {3, 1, 5};
                    int budget = Math.min(6, keys);
                    for (int first = Math.max(0, budget - 3); first <= Math.min(3, budget); first++) {
                        List<GenerationPlan.Drop> bundle = new ArrayList<>();
                        for (int i = 0; i < first; i++) bundle.add(candidates.get(left[i]));
                        for (int i = 0; i < budget - first; i++) bundle.add(candidates.get(right[i]));
                        options.add(bundle);
                    }
                } else if (keys >= 2 || (carrier == CrystalVaultRoom.class && keys >= 1
                        && containers.stream().anyMatch(container -> container.form == ContentContainers.Form.CRYSTAL_MIMIC))) {
                    guaranteed.addAll(candidates);
                } else if (carrier == CrystalVaultRoom.class) {
                    if (candidates.size() != 2) throw new IllegalStateException("Invalid crystal-vault inventory");
                    for (GenerationPlan.Drop candidate : candidates) options.add(Collections.singletonList(candidate));
                } else {
                    if (candidates.size() < 4 || candidates.size() > 5) throw new IllegalStateException("Invalid crystal-choice inventory");
                    options.add(candidates.subList(0, candidates.size() - 1));
                    options.add(Collections.singletonList(candidates.get(candidates.size() - 1)));
                }
            }
            for (ContentContainers.Carrier container : containers) {
                guaranteed.addAll(container.external);
                if (guaranteed.containsAll(container.inventory.base)) guaranteed.addAll(container.inventory.extra);
                else if (conditional.containsAll(container.inventory.base)) conditional.addAll(container.inventory.extra);
                else {
                    for (int i = 0; i < options.size(); i++) {
                        if (options.get(i).containsAll(container.inventory.base)) {
                            List<GenerationPlan.Drop> expanded = new ArrayList<>(options.get(i));
                            expanded.addAll(container.inventory.extra);
                            options.set(i, expanded);
                        }
                    }
                }
            }
        }
    }

    /** Only value descriptors are published; neither a Room nor a Level is constructed. */
    public static final class Floor {
        public final Profile profile;
        public final GenerationPlan.Context context;
        public final Level.Feeling feeling;
        public final List<Source> sources;

        private Floor(Profile profile, GenerationPlan.Context context, Level.Feeling feeling, List<Source> sources) {
            this.profile = profile;
            this.context = context;
            this.feeling = feeling;
            List<Source> effective = new ArrayList<>(sources);
            if ((profile.challenges & Challenges.NO_HERBALISM) != 0) {
                for (int i = 0; i < effective.size(); i++) {
                    Source source = effective.get(i);
                    if (ContentCarriers.roles(source).contains(ContentCarriers.Role.PLANT)) {
                        effective.set(i, new Source(source, true));
                    }
                }
            }
            this.sources = Collections.unmodifiableList(effective);
            Set<String> identities = new HashSet<>();
            for (Source source : sources) for (GenerationPlan.Drop drop : source.inventory) {
                if (!identities.add(drop.sourceId)) throw new IllegalStateException("Repeated reward: " + drop.sourceId);
            }
        }

        public Source impShopSource() {
            for (Source source : sources) {
                if (source.kind == Kind.SHOP && source.carrier == ImpShopRoom.class) return source;
            }
            return null;
        }
    }

    /** One build attempt's delivery ledger. A geometry retry starts a fresh ledger over the same floor. */
    public static final class Delivery {
        private final Map<String, Map<String, GenerationPlan.Drop>> remaining = new LinkedHashMap<>();
        private final Set<String> completed = new HashSet<>();

        public Delivery(Floor floor) {
            for (Source source : java.util.Objects.requireNonNull(floor, "floor").sources) {
                Map<String, GenerationPlan.Drop> batch = new LinkedHashMap<>();
                // Painters still consume suppressed slots so their geometry RNG and indices stay unchanged.
                for (GenerationPlan.Drop drop : Source.mergeInventory(source.rewards, source.containers)) {
                    batch.put(drop.sourceId, drop);
                }
                if (remaining.put(source.id, batch) != null) throw new IllegalArgumentException("Repeated carrier: " + source.id);
            }
        }

        public List<GenerationPlan.Drop> take(String sourceId) {
            return take(sourceId, new ArrayList<>(pending(sourceId).keySet()));
        }

        /** Validate the entire request before consuming anything, retaining the recipe's original order. */
        public List<GenerationPlan.Drop> take(String sourceId, Collection<String> rewardIds) {
            Map<String, GenerationPlan.Drop> batch = pending(sourceId);
            if (rewardIds == null) throw new IllegalArgumentException("Missing reward selection: " + sourceId);
            Set<String> requested = new HashSet<>();
            for (String id : rewardIds) {
                if (id == null || !requested.add(id)) throw new IllegalArgumentException("Invalid duplicate reward: " + id);
                if (!batch.containsKey(id)) throw new IllegalArgumentException("Reward unavailable from " + sourceId + ": " + id);
            }
            List<GenerationPlan.Drop> result = new ArrayList<>();
            for (Map.Entry<String, GenerationPlan.Drop> entry : batch.entrySet()) {
                if (requested.contains(entry.getKey())) result.add(entry.getValue());
            }
            for (String id : requested) batch.remove(id);
            if (batch.isEmpty()) completed.add(sourceId);
            return Collections.unmodifiableList(result);
        }

        public void verifyComplete() {
            List<String> missing = new ArrayList<>();
            for (String id : remaining.keySet()) if (!completed.contains(id)) missing.add(id);
            if (!missing.isEmpty()) throw new IllegalStateException("Undelivered content carriers: " + missing);
        }

        private Map<String, GenerationPlan.Drop> pending(String sourceId) {
            Map<String, GenerationPlan.Drop> result = remaining.get(sourceId);
            if (result == null) throw new IllegalArgumentException("Unknown content carrier: " + sourceId);
            if (completed.contains(sourceId)) throw new IllegalStateException("Content carrier already delivered: " + sourceId);
            return result;
        }
    }

    /** A sequential, request-owned state machine. Failed planning never commits a partial floor. */
    public static final class Run {
        private final Profile profile;
        private final long seed;
        private final int challenges;
        private final boolean randomMode;
        private final Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> startup;
        private final List<Class<?>> shopInventory;
        private final Set<Class<? extends Bag>> shopBags;
        private final int shopTinctures;
        private GenerationPlan.Run state;
        private int nextDepth = 1;
        private Floor pendingHalls;

        public Run(long seed, int challenges, HeroClass heroClass, boolean randomMode) {
            this(new Profile(seed, challenges, heroClass, randomMode));
        }

        public Run(Profile profile) {
            this.profile = java.util.Objects.requireNonNull(profile, "profile");
            seed = profile.seed;
            challenges = profile.challenges;
            randomMode = profile.randomMode;
            state = GenerationPlan.initialRun(seed, challenges, 0, VERSION);
            startup = state.startingInventory(profile.heroClass, challenges);
            List<Class<?>> inventory = new ArrayList<>();
            int tinctures = 0;
            for (Map<Class<? extends Item>, Integer> bag : startup.values()) {
                inventory.addAll(bag.keySet());
                tinctures += bag.getOrDefault(Tincture.class, 0);
            }
            shopInventory = Collections.unmodifiableList(inventory);
            shopBags = startup.keySet();
            shopTinctures = tinctures;
        }

        public Floor nextFloor() {
            if (pendingHalls != null) {
                Floor result = pendingHalls;
                pendingHalls = null;
                return result;
            }
            if (nextDepth != 20) return planFloor();

            // Roll at the original deck/RNG position, then publish the same stock one floor earlier.
            GenerationPlan.Run previous = state;
            try {
                Floor city = planFloor();
                Floor halls = planFloor();
                Source shop = halls.impShopSource();
                if (shop != null) {
                    List<Source> citySources = new ArrayList<>(city.sources);
                    citySources.add(shop);
                    city = new Floor(profile, city.context, city.feeling, citySources);
                    List<Source> hallsSources = new ArrayList<>(halls.sources);
                    hallsSources.remove(shop);
                    halls = new Floor(profile, halls.context, halls.feeling, hallsSources);
                }
                pendingHalls = halls;
                return city;
            } catch (RuntimeException | Error failure) {
                state = previous;
                nextDepth = 20;
                throw failure;
            }
        }

        private Floor planFloor() {
            if (nextDepth > 25) throw new IllegalStateException("Only the main dungeon's first 25 floors are planned");
            int depth = nextDepth;
            GenerationPlan.Context context = new GenerationPlan.Context(seed, depth, 0, depth, randomMode,
                    1f, 1f, 0f, false, null, VERSION);
            GenerationPlan.Run attempt = state.copy();
            long floorSeed = Dungeon.seedForDepth(seed, depth, 0);
            java.util.Random sourceRandom = Random.seeded(floorSeed ^ SOURCE_DOMAIN);
            java.util.Random itemRandom = GenerationPlan.itemRandom(floorSeed);
            ContentSources.Selection selected = ContentSources.select(context, challenges, attempt, sourceRandom);
            boolean boss = Dungeon.bossLevel(depth);
            List<GenerationPlan.Drop> pending = new ArrayList<>(attempt.createSupplies(context, challenges, !boss, itemRandom));
            if (depth > 20 && !boss) {
                pending.add(new GenerationPlan.Drop(Torch.class, context, itemRandom, null));
                pending.add(new GenerationPlan.Drop(Torch.class, context, itemRandom, null));
            }
            if (selected.feeling == Level.Feeling.LARGE) pending.add(GenerationPlan.food(context, challenges, attempt.items, itemRandom, 1));
            List<Source> sources = new ArrayList<>();
            if (!boss) sources.add(new Source(context, Kind.NATURAL, null, 0, 0,
                    GenerationPlan.naturalItems(itemRandom, selected.feeling == Level.Feeling.LARGE, attempt.items, context)));
            addRooms(sources, selected.standards, context, attempt, itemRandom, pending);
            // Keep v6 item draws and source ordinals stable. nextFloor publishes this stock only on floor 20.
            if (depth == 21 && attempt.quests.impSpawned) {
                addRooms(sources, Collections.singletonList(ImpShopRoom.class), context, attempt, itemRandom, pending);
            }
            addRooms(sources, selected.specials, context, attempt, itemRandom, pending);
            addRooms(sources, selected.secrets, context, attempt, itemRandom, pending);
            for (Map.Entry<Class<?>, QuestGenerationState> task : selected.quests.entrySet()) {
                QuestGenerationState event = task.getValue();
                if (event.roomType != null) {
                    List<GenerationPlan.Drop> contents = ContentRewards.supports(event.roomType)
                            ? new ArrayList<>(ContentRewards.roll(event.roomType, context, challenges, attempt.items, itemRandom, pending))
                            : Collections.emptyList();
                    // The task token has its own explicit carrier and trigger, not a second room prize.
                    if (task.getKey() == Wandmaker.class && event.type == 1) {
                        contents.removeIf(drop -> drop.type == CorpseDust.class);
                    }
                    sources.add(new Source(context, Kind.QUEST_ROOM, event.roomType, sources.size(), event.type, contents));
                }
                List<GenerationPlan.Drop> rewards;
                if (task.getKey() == BlacksmithRoom.class) {
                    rewards = new ArrayList<>(GenerationPlan.smithRewards(context, true, false, attempt.items, itemRandom));
                    rewards.addAll(GenerationPlan.smithRewards(context, true, true, attempt.items, itemRandom));
                } else {
                    rewards = GenerationPlan.questRewards(task.getKey(), context, attempt.items, itemRandom);
                }
                sources.add(new Source(context, Kind.QUEST, task.getKey(), sources.size(), event.type, rewards));
                if (task.getKey() == Wandmaker.class) {
                    addObjectives(sources, context, ContentObjectives.wandmaker(context, event.type));
                } else if (task.getKey() == BlacksmithRoom.class) {
                    addObjectives(sources, context, ContentObjectives.smith(context));
                }
            }
            if (boss) addObjectives(sources, context, ContentObjectives.boss(context,
                    Random.seeded(floorSeed ^ OBJECTIVE_DOMAIN)));
            if (pending.stream().anyMatch(drop -> drop.type == TrinketCatalyst.class))
                addObjectives(sources, context, ContentObjectives.catalyst(context));
            sources.add(new Source(context, Kind.SUPPLY, null, 0, 0, pending));
            if (!boss && (challenges & Challenges.DARKNESS) != 0) {
                // Challenge torches are placed after floor loot, not offered to room prize claims.
                int count = selected.feeling == Level.Feeling.LARGE ? 2 : 1;
                List<GenerationPlan.Drop> torches = new ArrayList<>(count);
                for (int i = 0; i < count; i++) torches.add(new GenerationPlan.Drop(Torch.class, context, 1, false));
                sources.add(new Source(context, Kind.SUPPLY, Torch.class, 0, 0, torches));
            }
            attempt.commitSupplies(context, challenges);
            java.util.Random containers = Random.seeded(floorSeed ^ CONTAINER_DOMAIN);
            for (int i = 0; i < sources.size(); i++) {
                Source source = sources.get(i);
                if (source.kind == Kind.NATURAL || source.carrier == CrystalVaultRoom.class
                        || source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretChestChasmRoom.class
                        || source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TreasuryRoom.class
                        || source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom.class) {
                    List<ContentContainers.Carrier> carriers = ContentContainers.auto(source, context,
                            challenges, attempt.items, containers);
                    sources.set(i, new Source(source, carriers));
                }
            }
            Floor result = new Floor(profile, context, selected.feeling, sources);
            state = attempt;
            nextDepth++;
            return result;
        }

        private void addObjectives(List<Source> sources, GenerationPlan.Context context,
                List<ContentObjectives.Objective> objectives) {
            for (ContentObjectives.Objective objective : objectives) {
                sources.add(new Source(context, Kind.OBJECTIVE, objective.carrier, sources.size(), 0,
                        Collections.singletonList(objective.drop), null, objective));
            }
        }

        private void addRooms(List<Source> result, List<Class<?>> types, GenerationPlan.Context context,
                GenerationPlan.Run attempt, java.util.Random itemRandom, List<GenerationPlan.Drop> pending) {
            for (Class<?> type : types) {
                List<GenerationPlan.Drop> rewards;
                Class<? extends Mob> guardianType = null;
                Kind kind = Kind.ROOM;
                if (type == ShopRoom.class || type == ImpShopRoom.class) {
                    kind = Kind.SHOP;
                    rewards = attempt.shop(context, challenges, type.asSubclass(ShopRoom.class), shopInventory,
                            shopBags, shopTinctures, false,
                            Random.seeded(context.seed ^ context.depth ^ SOURCE_DOMAIN), itemRandom);
                } else {
                    if (ContentRewards.supports(type)) {
                        ContentRewards.Recipe recipe = ContentRewards.recipe(type, context, challenges, attempt.items, itemRandom, pending);
                        rewards = recipe.rewards;
                        guardianType = recipe.guardianType;
                    } else rewards = Collections.emptyList();
                }
                result.add(new Source(context, kind, type, result.size(), 0, rewards, guardianType));
            }
        }
    }
}
