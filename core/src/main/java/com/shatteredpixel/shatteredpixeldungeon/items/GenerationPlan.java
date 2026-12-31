package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon.LimitedDrops;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.QuestGenerationState;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.EbonyMimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldenMimic;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.mimic.GoldenMimicForChallenge;
import com.shatteredpixel.shatteredpixeldungeon.custom.ch.mimic.MimicForChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.HikingBackpack;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Tincture;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfInvisibility;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLevitation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfDivineInspiration;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfUpTier;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDeepSleep;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFear;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ExoticCrystals;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.GoldIngot;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MossyClump;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrapMechanism;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.RatSkull;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretChestChasmRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretArtilleryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRunestoneRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretHoardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretSummoningRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretMazeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ArmoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CryptRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LibraryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.RunestoneRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.StorageRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PoolRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SentryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TrapsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ToxicGasRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TreasuryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StudyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlantsRoom;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfWealth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCorruption;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.sewerboss.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.entrance.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.exit.*;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.watabou.utils.Random;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.BiConsumer;

/** Shared generation calculations; runtime construction is confined to Drop.create(). */
public final class GenerationPlan {
    public static final int CURRENT_VERSION = 6;
    public static final int SHARED_RULES_VERSION = 4;
    public static final int SEPARATE_ITEM_RANDOM_VERSION = 5;

    public static java.util.Random itemRandom(long seed) {
        return Random.seeded(seed ^ 0x4954454D53545235L);
    }

    /** Owned generation state; apply() publishes only appearances, decks and room pools. */
    public static final class Run {
        public final Generator.State items;
        public int mobsToChampion = -1;
        public final SpecialRoom.State specialRooms;
        public final SecretRoom.State secretRooms;
        public final QuestGenerationState.State quests;
        public final EnumMap<LimitedDrops, Integer> supplyQuotas = new EnumMap<>(LimitedDrops.class);
        public int suppliedFloors;
        public final Set<Class<? extends Bag>> shopBags = new HashSet<>();
        public int sandBags;
        private final Map<Integer, List<Drop>> shops = new HashMap<>();
        private Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> startingInventory;
        private HeroClass startingClass;
        private final int challenges;
        private final Bundle appearances;

        private Run(Generator.State items, SpecialRoom.State specialRooms,
                SecretRoom.State secretRooms, QuestGenerationState.State quests, Bundle appearances, int challenges) {
            this.items = items;
            this.specialRooms = specialRooms;
            this.secretRooms = secretRooms;
            this.quests = quests;
            this.appearances = appearances;
            this.challenges = challenges;
        }

        public Run copy() {
            Run copy = new Run(items.copy(), specialRooms.copy(), secretRooms.copy(), quests.copy(), appearances, challenges);
            copy.supplyQuotas.putAll(supplyQuotas);
            copy.suppliedFloors = suppliedFloors;
            copy.shopBags.addAll(shopBags);
            copy.sandBags = sandBags;
            copy.shops.putAll(shops);
            copy.startingInventory = startingInventory;
            copy.startingClass = startingClass;
            copy.mobsToChampion = mobsToChampion;
            return copy;
        }

        /** Current startup membership and quantities, not a general inventory sorter or pickup simulator. */
        public Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> startingInventory(
                HeroClass heroClass, int challenges) {
            if (heroClass == null || this.challenges != challenges) {
                throw new IllegalArgumentException("A starting class and matching run challenges are required");
            }
            if (startingInventory != null) {
                if (startingClass != heroClass) {
                    throw new IllegalArgumentException("Startup inputs cannot change after initialization");
                }
                return startingInventory;
            }
            if (!shops.isEmpty() || !supplyQuotas.isEmpty() || suppliedFloors != 0 || !shopBags.isEmpty() || sandBags != 0) {
                throw new IllegalStateException("Initialize startup before floor or shop progression");
            }
            Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> inventory = new LinkedHashMap<>();
            Map<Class<? extends Item>, Integer> main = new LinkedHashMap<>();
            inventory.put(Belongings.Backpack.class, main);
            List<Class<? extends Bag>> bags = new ArrayList<>();
            Set<Class<? extends Item>> granted = new HashSet<>();
            EnumMap<LimitedDrops, Integer> quotas = new EnumMap<>(LimitedDrops.class);
            Set<Class<? extends Bag>> claimed = new HashSet<>();
            Class<?>[] last = new Class<?>[1];
            BiConsumer<Class<? extends Item>, Integer> collect = (type, quantity) -> {
                if (quantity <= 0 || !granted.add(type)) {
                    throw new IllegalStateException("Startup requires positive, distinct item grants");
                }
                if (Bag.class.isAssignableFrom(type)) {
                    Class<? extends Bag> bag = type.asSubclass(Bag.class);
                    if (quantity != 1) throw new IllegalStateException("A starting bag occupies one entry");
                    Map<Class<? extends Item>, Integer> contents = new LinkedHashMap<>();
                    if (!HikingBackpack.class.isAssignableFrom(bag)) {
                        List<Class<? extends Item>> grabbed = new ArrayList<>();
                        for (Class<? extends Item> item : main.keySet()) {
                            if (Bag.canHold(bag, item)) grabbed.add(item);
                        }
                        // Partial autograb would require the full ordinary-item sort, not map iteration order.
                        if (grabbed.size() > Bag.capacity(bag)
                                || grabbed.stream().anyMatch(Bag.class::isAssignableFrom)) {
                            throw new IllegalStateException("Startup requires ordered or nested autograb");
                        }
                        for (Class<? extends Item> item : grabbed) contents.put(item, main.remove(item));
                    }
                    inventory.put(bag, contents);
                    main.put(type, quantity);
                    bags.add(bag);
                    bags.sort((left, right) -> Integer.compare(
                            Generator.Category.order(left, () -> Bag.image(left)),
                            Generator.Category.order(right, () -> Bag.image(right))));
                } else {
                    Map<Class<? extends Item>, Integer> destination = main;
                    for (Class<? extends Bag> bag : bags) {
                        Map<Class<? extends Item>, Integer> contents = inventory.get(bag);
                        if (!HikingBackpack.class.isAssignableFrom(bag) && Bag.canHold(bag, type)
                                && contents.size() < Bag.capacity(bag)) {
                            destination = contents;
                            break;
                        }
                    }
                    // Current declarations never overflow the main bag; do not guess fallback reorderings.
                    if (destination == main && main.size() >= Bag.capacity(Belongings.Backpack.class) + bags.size()) {
                        throw new IllegalStateException("Startup requires ordered fallback storage");
                    }
                    destination.put(type, quantity);
                }
                last[0] = type;
            };
            HeroClass.collectStartingItems(challenges, collect, quota -> {
                if (last[0] == null || !Bag.class.isAssignableFrom(last[0])) {
                    throw new IllegalStateException("A starting bag quota requires its preceding grant");
                }
                quotas.put(quota, quotas.getOrDefault(quota, 0) + 1);
                claimed.add(last[0].asSubclass(Bag.class));
            });
            heroClass.startingItems(collect);
            Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> frozen = new LinkedHashMap<>();
            for (Map.Entry<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> bag : inventory.entrySet()) {
                frozen.put(bag.getKey(), Collections.unmodifiableMap(new LinkedHashMap<>(bag.getValue())));
            }
            if (heroClass.initialArtifact != null) Generator.claimArtifact(heroClass.initialArtifact, items);
            supplyQuotas.putAll(quotas);
            shopBags.addAll(claimed);
            startingClass = heroClass;
            startingInventory = Collections.unmodifiableMap(frozen);
            return startingInventory;
        }

        Map<Class<? extends Bag>, Map<Class<? extends Item>, Integer>> startingInventory() {
            return startingInventory;
        }

        List<Drop> shopStock(int depth) {
            return shops.get(depth);
        }

        /** Prepare once per floor on an attempt copy, with the inventory at that shop's entry. */
        public List<Drop> shop(Context context, int challenges, Class<? extends ShopRoom> type,
                List<Class<?>> inventory, Set<Class<? extends Bag>> owned, int tinctures,
                boolean hourglassEligible, java.util.Random commonRandom, java.util.Random itemRandom) {
            requireMainFloor(context);
            boolean imp = type == ImpShopRoom.class;
            if ((type != ShopRoom.class && !imp)
                    || (imp ? context.depth != 20 && context.depth != 21
                            : context.depth != 6 && context.depth != 11 && context.depth != 16)
                    || inventory == null || owned == null || tinctures < 0 || sandBags < 0
                    || commonRandom == null || itemRandom == null
                    || (context.generationVersion >= SEPARATE_ITEM_RANDOM_VERSION) == (commonRandom == itemRandom)) {
                throw new IllegalArgumentException("A main dungeon shop and complete local scenario are required");
            }
            Class<? extends Bag> bag = ShopRoom.ChooseBag(inventory, shopBags, owned);
            List<Drop> stock = shops.get(context.depth);
            if (stock != null) return stock;
            int sand = ShopRoom.sandBagsToSpawn(hourglassEligible, sandBags, context.depth);
            // Live shops claim the bag before drawing stock, but commit sand only after it succeeds.
            if (bag != null) shopBags.add(bag);
            stock = GenerationPlan.shop(context, context.depth, challenges, bag, tinctures, sand,
                    items, itemRandom, commonRandom);
            sandBags += sand;
            if (imp && ImpShopRoom.shouldOfferHikingBackpack(shopBags.contains(HikingBackpack.class),
                    owned.stream().anyMatch(HikingBackpack.class::isAssignableFrom))) {
                List<Drop> extended = new ArrayList<>(stock);
                extended.add(new Drop(HikingBackpack.class, context, 1, false));
                stock = Collections.unmodifiableList(extended);
                shopBags.add(HikingBackpack.class);
            }
            shops.put(context.depth, stock);
            return stock;
        }

        /** Prepare on an attempt copy; only the successful floor commits its quotas. */
        public List<Drop> createSupplies(Context context, int challenges, boolean includeFood,
                java.util.Random itemRandom) {
            requireMainFloor(context);
            return supplies(context.seed, context.depth, context.branch, challenges)
                    .pendingItems(context, challenges, suppliedFloors, includeFood, items, itemRandom);
        }

        public void commitSupplies(Context context, int challenges) {
            requireMainFloor(context);
            suppliedFloors = supplies(context.seed, context.depth, context.branch, challenges)
                    .commitSupplies(context.depth, suppliedFloors,
                            quota -> supplyQuotas.put(quota, supplyQuotas.getOrDefault(quota, 0) + 1));
        }

        private static void requireMainFloor(Context context) {
            if (context == null || context.branch != 0 || context.depth < 1 || context.depth > 25
                    || context.generationVersion < SHARED_RULES_VERSION) {
                throw new IllegalArgumentException("A shared-rules main dungeon floor is required");
            }
        }

        public void apply() {
            Scroll.restore(appearances);
            Potion.restore(appearances);
            Ring.restore(appearances);
            Wand.initKnownTypes();
            SpecialRoom.restore(specialRooms);
            SecretRoom.restoreSecrets(secretRooms);
            Generator.restore(items);
        }
    }

    public static Run initialRun(long seed, int challenges, int laboratories) {
        java.util.Random rng = Random.seeded(seed + 1);
        return initialRun(challenges, laboratories, rng, rng);
    }

    public static Run initialRun(long seed, int challenges, int laboratories, int generationVersion) {
        java.util.Random common = Random.seeded(seed + 1);
        return initialRun(challenges, laboratories,
                generationVersion >= SEPARATE_ITEM_RANDOM_VERSION ? itemRandom(seed + 1) : common, common);
    }

    /** Independent domains may also share one source to replay legacy runs exactly. */
    public static Run initialRun(int challenges, int laboratories,
            java.util.Random itemRandom, java.util.Random commonRandom) {
        if (itemRandom == null || commonRandom == null) {
            throw new IllegalArgumentException("Both generation sources are required");
        }
        Bundle appearances = new Bundle();
        Scroll.initLabels(itemRandom).save(appearances);
        Potion.initColors(itemRandom).save(appearances);
        Ring.initGems(itemRandom).save(appearances);
        SpecialRoom.State specials = SpecialRoom.initialState(laboratories, commonRandom);
        SecretRoom.State secrets = SecretRoom.initialState(commonRandom);
        return new Run(Generator.initialState(itemRandom, challenges), specials, secrets,
                new QuestGenerationState.State(false), appearances, challenges);
    }

    public enum Supply {
        METAMORPHOSIS(ScrollOfMetamorphosis.class, null, "metamorphosis"),
        STRENGTH(PotionOfStrength.class, LimitedDrops.STRENGTH_POTIONS, "strength"),
        UPGRADE(ScrollOfUpgrade.class, LimitedDrops.UPGRADE_SCROLLS, "upgrade"),
        STYLUS(Stylus.class, LimitedDrops.ARCANE_STYLI, "stylus"),
        ENCHANTMENT(StoneOfEnchantment.class, LimitedDrops.ENCH_STONE, "enchantment"),
        INTUITION(StoneOfIntuition.class, LimitedDrops.INT_STONE, "intuition"),
        CATALYST(TrinketCatalyst.class, LimitedDrops.TRINKET_CATA, "catalyst");

        public final Class<? extends Item> type;
        public final LimitedDrops quota;
        private final String source;

        Supply(Class<? extends Item> type, LimitedDrops quota, String source) {
            this.type = type;
            this.quota = quota;
            this.source = source;
        }
    }

    public final Set<Supply> scheduled;
    private final boolean suppressUpgrade;

    private GenerationPlan(EnumSet<Supply> scheduled, boolean suppressUpgrade) {
        this.scheduled = Collections.unmodifiableSet(scheduled);
        this.suppressUpgrade = suppressUpgrade;
    }

    public boolean emits(Supply supply) {
        return scheduled.contains(supply) && !(supply == Supply.UPGRADE && suppressUpgrade);
    }

    /** Quotas count scheduled supplies, including challenge-suppressed upgrades. */
    public int commitSupplies(int depth, int suppliedFloors, java.util.function.Consumer<LimitedDrops> increment) {
        if (depth < 1 || depth > 25) throw new IllegalArgumentException("A main dungeon depth is required");
        if (scheduled.isEmpty() || (suppliedFloors & (1 << depth)) != 0) return suppliedFloors;
        for (Supply supply : scheduled) if (supply.quota != null) increment.accept(supply.quota);
        return suppliedFloors | (1 << depth);
    }

    /** Ordered, converted supplies; committing quotas is the successful floor's responsibility. */
    public List<Drop> pendingItems(Context context, int challenges, int suppliedFloors,
                                   boolean includeFood, Generator.State state, java.util.Random generator) {
        if (generator == null) throw new IllegalArgumentException("A local random source is required");
        ArrayList<Drop> result = new ArrayList<>();
        if ((suppliedFloors & (1 << context.depth)) == 0) {
            for (Supply supply : scheduled) {
                if (emits(supply)) result.add(new Drop(new Drop(supply.type, context, generator, null),
                        sourceId(context, "supply/" + supply.source, 0)));
            }
        }
        if (includeFood) result.add(food(context, challenges, state, generator));
        return Collections.unmodifiableList(result);
    }

    /** Move the original entry out of an owned list, preserving its source and attributes. */
    public static <T> T findPrizeItem(List<T> pending, Class<? extends Item> match,
                                      Function<T, Class<? extends Item>> type,
                                      java.util.Random generator) {
        if (pending.isEmpty()) return null;
        Class<? extends Item> preferred = match == null ? TrinketCatalyst.class : match;
        for (int i = 0; i < pending.size(); i++) {
            if (preferred.isAssignableFrom(type.apply(pending.get(i)))) return pending.remove(i);
        }
        // Even a singleton consumes a draw; typed misses and catalyst claims do not.
        return match == null ? pending.remove(nextInt(generator, pending.size())) : null;
    }

    /** Both guaranteed and large-floor food use the category deck before the ration conversion. */
    public static Drop food(Context context, int challenges, Generator.State state, java.util.Random generator) {
        return food(context, challenges, state, generator, 0);
    }

    public static Drop food(Context context, int challenges, Generator.State state,
                             java.util.Random generator, int slot) {
        if (slot < 0) throw new IllegalArgumentException("Negative food slot");
        Drop drop = state.nextItem(Generator.Category.FOOD, context, generator);
        Class<? extends Item> type = spawnType(drop.type, challenges, generator);
        return new Drop(type == drop.type ? drop : new Drop(type, context, generator, null),
                sourceId(context, "food", slot));
    }

    private static String sourceId(Context context, String source, int slot) {
        return context.generationVersion + "/" + context.seed + "/" + context.branch + "/" + context.depth
                + "/" + source + "/" + slot;
    }

    private static List<Drop> questSources(Context context, String quest, List<Drop> rewards) {
        List<Drop> result = new ArrayList<>();
        for (int slot = 0; slot < rewards.size(); slot++) {
            result.add(new Drop(rewards.get(slot), sourceId(context, "quest/" + quest, slot)));
        }
        return Collections.unmodifiableList(result);
    }

    public static int naturalItemCount(boolean largeFloor, java.util.Random generator) {
        return 3 + Random.chances(new float[]{6, 3, 1}, generator) + (largeFloor ? 2 : 0);
    }

    /** Pending-item conversion only; exact rations draw even without either challenge. */
    public static Class<? extends Item> spawnType(Class<? extends Item> type, int challenges,
                                                 java.util.Random generator) {
        if (type == Food.class && nextInt(generator, 10) < 3
                && (challenges & Challenges.NO_FOOD) != 0
                && (challenges & Challenges.HARSH_ENVIRONMENT) != 0) return SmallRation.class;
        return type;
    }

    /** Slot contents have their own streams, independent of layout and container draws. */
    public static long[] naturalItemSeeds(long floorSeed, boolean largeFloor) {
        return naturalItemSeeds(Random.seeded(floorSeed ^ 0x4E41545552414C31L), largeFloor);
    }

    private static long[] naturalItemSeeds(java.util.Random generator, boolean largeFloor) {
        long[] seeds = new long[naturalItemCount(largeFloor, generator)];
        for (int i = 0; i < seeds.length; i++) seeds[i] = generator.nextLong();
        return seeds;
    }

    /** Explicit environment inputs and owned trinket sequences, without live entities. */
    public static final class Atmosphere {
        private final int challenges;
        private final float mossChance, trapChance;
        private final Trinket.LevelFeelings moss, trap;

        public Atmosphere(int challenges, float mossChance, float trapChance,
                          Trinket.LevelFeelings moss, Trinket.LevelFeelings trap) {
            this.challenges = challenges;
            this.mossChance = mossChance;
            this.trapChance = trapChance;
            this.moss = moss == null ? null : moss.copy();
            this.trap = trap == null ? null : trap.copy();
        }

        public static Atmosphere capture() {
            MossyClump moss = Dungeon.hero == null ? null : TrinketEffects.activeSource(Dungeon.hero, MossyClump.class);
            TrapMechanism trap = Dungeon.hero == null ? null : TrinketEffects.activeSource(Dungeon.hero, TrapMechanism.class);
            return new Atmosphere(Dungeon.challenges, MossyClump.overrideNormalLevelChance(),
                    TrapMechanism.overrideNormalLevelChance(),
                    moss == null ? null : moss.levelFeelings, trap == null ? null : trap.levelFeelings);
        }

        public Level.Feeling next(long seed, java.util.Random generator) {
            switch (nextInt(generator, 14)) {
                case 0: return Level.Feeling.CHASM;
                case 1: return Level.Feeling.WATER;
                case 2: return Level.Feeling.GRASS;
                case 3: return Level.Feeling.DARK;
                case 4: return Level.Feeling.LARGE;
                case 5: return Level.Feeling.TRAPS;
                case 6: return Level.Feeling.SECRETS;
                default: return nextNormal(seed, generator);
            }
        }

        public Level.Feeling nextNormal(long seed, java.util.Random generator) {
            // Preserve short-circuit draws, including the first roll without challenges.
            if (nextFloat(generator) < 1 / 7f && (challenges & Challenges.DARKNESS) != 0
                    && (challenges & Challenges.HARSH_ENVIRONMENT) != 0) {
                return Level.Feeling.DARK;
            } else if (nextFloat(generator) < mossChance) {
                return moss == null ? Level.Feeling.NONE
                        : moss.next(seed, 2) ? Level.Feeling.GRASS : Level.Feeling.WATER;
            } else if (nextFloat(generator) < trapChance) {
                return trap == null ? Level.Feeling.NONE
                        : trap.next(seed, 3) ? Level.Feeling.TRAPS : Level.Feeling.CHASM;
            }
            return Level.Feeling.NONE;
        }

        /** Commit at the live boundary, or restore a captured entry snapshot on failure. */
        public void apply() {
            if (Dungeon.hero == null) return;
            MossyClump mossItem = TrinketEffects.activeSource(Dungeon.hero, MossyClump.class);
            TrapMechanism trapItem = TrinketEffects.activeSource(Dungeon.hero, TrapMechanism.class);
            if (moss != null && mossItem != null) mossItem.levelFeelings.copyFrom(moss);
            if (trap != null && trapItem != null) trapItem.levelFeelings.copyFrom(trap);
        }
    }

    /** Entry-time values only; no hero, buff, inventory, or level is retained. */
    public static final class Context {
        public final long seed;
        public final int depth, branch, scalingDepth, generationVersion, wantAllPoints, fishingTimePoints;
        public final boolean randomMode, rareBoost, landSwimming, stealthyMimics;
        public final float curseMultiplier, enchantMultiplier, exoticChance, mobExoticMultiplier, mimicChanceMultiplier;
        public final Integer goldIngotLevel;

        public Context(long seed, int depth, int branch, int scalingDepth, boolean randomMode,
                       float curseMultiplier, float enchantMultiplier, float exoticChance,
                       boolean rareBoost, Integer goldIngotLevel) {
            this(seed, depth, branch, scalingDepth, randomMode, curseMultiplier, enchantMultiplier,
                    exoticChance, rareBoost, goldIngotLevel, SHARED_RULES_VERSION);
        }

        public Context(long seed, int depth, int branch, int scalingDepth, boolean randomMode,
                       float curseMultiplier, float enchantMultiplier, float exoticChance,
                       boolean rareBoost, Integer goldIngotLevel, int generationVersion) {
            this(seed, depth, branch, scalingDepth, randomMode, curseMultiplier, enchantMultiplier,
                    exoticChance, rareBoost, goldIngotLevel, generationVersion, 0);
        }

        public Context(long seed, int depth, int branch, int scalingDepth, boolean randomMode,
                       float curseMultiplier, float enchantMultiplier, float exoticChance,
                       boolean rareBoost, Integer goldIngotLevel, int generationVersion, int wantAllPoints) {
            this(seed, depth, branch, scalingDepth, randomMode, curseMultiplier, enchantMultiplier, exoticChance,
                    rareBoost, goldIngotLevel, generationVersion, wantAllPoints, 0, false, 1f);
        }

        public Context(long seed, int depth, int branch, int scalingDepth, boolean randomMode,
                       float curseMultiplier, float enchantMultiplier, float exoticChance,
                       boolean rareBoost, Integer goldIngotLevel, int generationVersion, int wantAllPoints,
                       int fishingTimePoints, boolean landSwimming, float mobExoticMultiplier) {
            this(seed, depth, branch, scalingDepth, randomMode, curseMultiplier, enchantMultiplier, exoticChance,
                    rareBoost, goldIngotLevel, generationVersion, wantAllPoints, fishingTimePoints,
                    landSwimming, mobExoticMultiplier, 1f, false);
        }

        public Context(long seed, int depth, int branch, int scalingDepth, boolean randomMode,
                       float curseMultiplier, float enchantMultiplier, float exoticChance,
                       boolean rareBoost, Integer goldIngotLevel, int generationVersion, int wantAllPoints,
                       int fishingTimePoints, boolean landSwimming, float mobExoticMultiplier,
                       float mimicChanceMultiplier, boolean stealthyMimics) {
            this.seed = seed;
            this.depth = depth;
            this.branch = branch;
            this.scalingDepth = scalingDepth;
            this.randomMode = randomMode;
            this.curseMultiplier = curseMultiplier;
            this.enchantMultiplier = enchantMultiplier;
            this.exoticChance = exoticChance;
            this.rareBoost = rareBoost;
            this.goldIngotLevel = goldIngotLevel;
            this.generationVersion = generationVersion;
            this.wantAllPoints = wantAllPoints;
            this.fishingTimePoints = fishingTimePoints;
            this.landSwimming = landSwimming;
            this.mobExoticMultiplier = mobExoticMultiplier;
            this.mimicChanceMultiplier = mimicChanceMultiplier;
            this.stealthyMimics = stealthyMimics;
        }

        /** The live boundary; pure callers supply the same values directly. */
        public static Context capture() {
            GoldIngot ingot = Dungeon.hero == null ? null : TrinketEffects.activeSource(Dungeon.hero, GoldIngot.class);
            return new Context(Dungeon.seed, Dungeon.depth, Dungeon.branch, Dungeon.scalingDepth(),
                    Dungeon.hero != null && Dungeon.hero.randomMode,
                    ParchmentScrap.curseChanceMultiplier(), ParchmentScrap.enchantChanceMultiplier(),
                    ExoticCrystals.consumableExoticChance(),
                    Dungeon.hero != null && Dungeon.hero.pointsInTalent(Talent.KEBI) > 1,
                    ingot == null ? null : ingot.level(), Math.max(SHARED_RULES_VERSION, Dungeon.generationVersion),
                    Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.WANT_ALL),
                    Dungeon.hero == null ? 0 : Dungeon.hero.pointsInTalent(Talent.FISHING_TIME),
                    Dungeon.hero != null && Dungeon.hero.pointsNegative(Talent.LAND_SWIMMING) > 0,
                    RatSkull.exoticChanceMultiplier(), MimicTooth.mimicChanceMultiplier(),
                    MimicTooth.stealthyMimics());
        }
    }

    /** A final item roll. Only create() constructs an entity, without drawing again. */
    public static final class Drop {
        public final Class<? extends Item> type;
        public final Equipment attributes;
        public final int quantity;
        public final List<Class> spellbookPages;
        public final TwinDemonEyes.Mode eyeMode;
        public final String sourceId;
        public final String sublimationType;
        final boolean exoticEligible;
        private final Long gameplayEquipmentSeed;
        private final boolean randomMode;
        private final long seed;
        private final int depth, branch;
        private final boolean cursedKnown, upgradedMissile, identified, deferredEffects, vaultClaimed;
        private final Equipment creationAttributes;
        private final List<Equipment> rewardUpgrades;
        private final boolean carrierRecipe;
        private final List<Equipment> carrierUpgrades;
        private final Equipment carrierAttributes, carrierCreationAttributes;
        private final List<Equipment> carrierRewardUpgrades;
        private final int carrierQuantity;
        private final boolean carrierCursedKnown, carrierUpgradedMissile;
        private final boolean carrierIdentified, carrierDeferredEffects;

        @SuppressWarnings("unchecked")
        Drop(Class<?> type, Context context, java.util.Random generator, float[] scrollWeights) {
            this.type = (Class<? extends Item>) type;
            exoticEligible = false;
            sourceId = null;
            sublimationType = null;
            randomMode = context.randomMode;
            seed = context.seed;
            depth = context.depth;
            branch = context.branch;
            cursedKnown = upgradedMissile = false;
            identified = deferredEffects = false;
            vaultClaimed = false;
            creationAttributes = null;
            rewardUpgrades = null;
            carrierRecipe = false;
            carrierUpgrades = Collections.emptyList();
            carrierAttributes = carrierCreationAttributes = null;
            carrierRewardUpgrades = null;
            carrierQuantity = 0;
            carrierCursedKnown = carrierUpgradedMissile = false;
            carrierIdentified = carrierDeferredEffects = false;
            spellbookPages = type == UnstableSpellbook.class
                    ? Collections.unmodifiableList(UnstableSpellbook.setupScrolls(scrollWeights, generator))
                    : Collections.emptyList();
            eyeMode = type == TwinDemonEyes.class ? TwinDemonEyes.randomMode(generator) : null;
            Generator.Category category = Armor.class.isAssignableFrom(type) ? Generator.Category.ARMOR
                    : MissileWeapon.class.isAssignableFrom(type) ? Generator.Category.MISSILE
                    : Weapon.class.isAssignableFrom(type) ? Generator.Category.WEAPON
                    : Wand.class.isAssignableFrom(type) ? Generator.Category.WAND
                    : Ring.class.isAssignableFrom(type) ? Generator.Category.RING
                    : Artifact.class.isAssignableFrom(type) ? Generator.Category.ARTIFACT : null;
            gameplayEquipmentSeed = context.generationVersion >= ContentPlan.VERSION && generator != null
                    && (category == Generator.Category.ARMOR || category == Generator.Category.WEAPON
                    || category == Generator.Category.MISSILE) ? generator.nextLong() : null;
            attributes = category == null ? null : equipment(category, context.randomMode, context.seed,
                    gameplayEquipmentSeed == null ? generator : Random.seeded(gameplayEquipmentSeed),
                    context.curseMultiplier, context.enchantMultiplier, context.rareBoost, null);
            quantity = type == Gold.class ? goldQuantity(context.scalingDepth, context.goldIngotLevel, generator)
                    : attributes != null && attributes.quantity != null ? attributes.quantity
                    : MissileWeapon.class.isAssignableFrom(type) ? MissileWeapon.defaultQuantity(type) : 1;
        }

        private Drop(Drop original, Equipment attributes, boolean upgraded) {
            this(original, attributes, upgraded, true);
        }

        private Drop(Drop original, Equipment attributes, boolean upgraded, boolean cursedKnown) {
            this(original, attributes, upgraded, cursedKnown, false);
        }

        private Drop(Drop original, Equipment attributes, boolean upgraded, boolean cursedKnown, boolean deferredEffects) {
            this(original, false, copy -> {
                copy.attributes = attributes;
                copy.cursedKnown = cursedKnown;
                copy.deferredEffects = deferredEffects;
                copy.upgradedMissile = upgraded && MissileWeapon.class.isAssignableFrom(original.type);
                if (copy.upgradedMissile) copy.quantity = MissileWeapon.defaultQuantity(original.type);
            });
        }

        private Drop(Drop original, Equipment attributes, Equipment creationAttributes, boolean identified) {
            this(original, false, copy -> {
                copy.attributes = attributes;
                copy.creationAttributes = creationAttributes;
                copy.identified = identified;
            });
        }

        Drop(Class<? extends Item> type, Context context, int quantity, boolean identified) {
            this(type, context, quantity, identified, null);
        }

        private Drop(Class<? extends Item> type, Context context, int quantity, boolean identified,
                     String sublimationType) {
            exoticEligible = false;
            gameplayEquipmentSeed = null;
            vaultClaimed = false;
            this.type = type;
            sourceId = null;
            this.sublimationType = sublimationType;
            randomMode = context.randomMode;
            seed = context.seed;
            depth = context.depth;
            branch = context.branch;
            attributes = null;
            spellbookPages = Collections.emptyList();
            eyeMode = null;
            cursedKnown = upgradedMissile = false;
            this.identified = identified;
            deferredEffects = false;
            creationAttributes = null;
            this.quantity = quantity;
            rewardUpgrades = null;
            carrierRecipe = false;
            carrierUpgrades = Collections.emptyList();
            carrierAttributes = carrierCreationAttributes = null;
            carrierRewardUpgrades = null;
            carrierQuantity = 0;
            carrierCursedKnown = carrierUpgradedMissile = false;
            carrierIdentified = carrierDeferredEffects = false;
        }

        Drop(Drop original, boolean equipment, boolean resetLevel) {
            this(original, false, copy -> {
                Equipment base = original.attributes;
                copy.attributes = base == null ? null : new Equipment(resetLevel ? 0 : base.level, false, null,
                        base.strengthOffset, equipment ? null : base.enchantment, equipment ? null : base.glyph);
                copy.cursedKnown = true;
                copy.identified = equipment;
            });
        }

        private Drop(Drop original, List<Equipment> rewardUpgrades) {
            this(original, false, copy -> {
                copy.attributes = rewardUpgrades.get(rewardUpgrades.size() - 1);
                copy.creationAttributes = original.attributes;
                copy.rewardUpgrades = Collections.unmodifiableList(new ArrayList<>(rewardUpgrades));
            });
        }

        private Drop(Drop original, Equipment attributes, boolean upgrade, int quantity) {
            this(original, false, copy -> {
                copy.attributes = attributes;
                copy.quantity = quantity;
                copy.carrierRecipe = true;
                if (upgrade) {
                    ArrayList<Equipment> steps = new ArrayList<>(original.carrierUpgrades);
                    steps.add(attributes);
                    copy.carrierUpgrades = Collections.unmodifiableList(steps);
                } else copy.carrierUpgrades = original.carrierUpgrades;
                copy.carrierAttributes = original.carrierRecipe ? original.carrierAttributes : original.attributes;
                copy.carrierCreationAttributes = original.carrierRecipe ? original.carrierCreationAttributes : original.creationAttributes;
                copy.carrierRewardUpgrades = original.carrierRecipe ? original.carrierRewardUpgrades : original.rewardUpgrades;
                copy.carrierQuantity = original.carrierRecipe ? original.carrierQuantity : original.quantity;
                copy.carrierCursedKnown = original.carrierRecipe ? original.carrierCursedKnown : original.cursedKnown;
                copy.carrierUpgradedMissile = original.carrierRecipe ? original.carrierUpgradedMissile : original.upgradedMissile;
                copy.carrierIdentified = original.carrierRecipe ? original.carrierIdentified : original.identified;
                copy.carrierDeferredEffects = original.carrierRecipe ? original.carrierDeferredEffects : original.deferredEffects;
                copy.cursedKnown = true;
                copy.identified = original.identified;
            });
        }

        Drop(Drop original, String sourceId) {
            this(original, sourceId, original.quantity);
        }

        Drop(Drop original, int quantity) {
            this(original, original.sourceId, quantity);
        }

        private Drop(Drop original, String sourceId, int quantity) {
            this(original, sourceId, quantity, original.vaultClaimed);
        }

        private Drop(Drop original, String sourceId, int quantity, boolean vaultClaimed) {
            this(original, sourceId, quantity, vaultClaimed, original.cursedKnown);
        }

        private Drop(Drop original, String sourceId, int quantity, boolean vaultClaimed, boolean cursedKnown) {
            this(original, sourceId, quantity, vaultClaimed, cursedKnown, original.exoticEligible);
        }

        private Drop(Drop original, String sourceId, int quantity, boolean vaultClaimed, boolean cursedKnown,
                     boolean exoticEligible) {
            this(original, true, copy -> {
                copy.sourceId = sourceId;
                copy.quantity = quantity;
                copy.vaultClaimed = vaultClaimed;
                copy.cursedKnown = cursedKnown;
                copy.exoticEligible = exoticEligible;
                Equipment base = original.attributes;
                copy.attributes = !vaultClaimed || base == null ? base : new Equipment(base.level, false,
                        base.quantity, base.strengthOffset, base.enchantment, base.glyph);
            });
        }

        /** Metadata edits retain the recipe; equipment replacements start with empty upgrade history. */
        private Drop(Drop original, boolean preserveRecipe, java.util.function.Consumer<Copy> changes) {
            this(original, original, preserveRecipe, changes);
        }

        private Drop(Drop original, Drop appearance, boolean preserveRecipe, java.util.function.Consumer<Copy> changes) {
            Copy copy = new Copy(original, preserveRecipe);
            changes.accept(copy);
            type = appearance.type;
            sublimationType = original.sublimationType;
            spellbookPages = appearance.spellbookPages;
            eyeMode = original.eyeMode;
            randomMode = original.randomMode;
            seed = original.seed;
            depth = original.depth;
            branch = original.branch;
            sourceId = copy.sourceId;
            quantity = copy.quantity;
            attributes = copy.attributes;
            exoticEligible = copy.exoticEligible;
            vaultClaimed = copy.vaultClaimed;
            gameplayEquipmentSeed = copy.gameplayEquipmentSeed;
            cursedKnown = copy.cursedKnown;
            upgradedMissile = copy.upgradedMissile;
            identified = copy.identified;
            deferredEffects = copy.deferredEffects;
            creationAttributes = copy.creationAttributes;
            rewardUpgrades = copy.rewardUpgrades;
            carrierRecipe = copy.carrierRecipe;
            carrierUpgrades = copy.carrierUpgrades;
            carrierAttributes = copy.carrierAttributes;
            carrierCreationAttributes = copy.carrierCreationAttributes;
            carrierRewardUpgrades = copy.carrierRewardUpgrades;
            carrierQuantity = copy.carrierQuantity;
            carrierCursedKnown = copy.carrierCursedKnown;
            carrierUpgradedMissile = copy.carrierUpgradedMissile;
            carrierIdentified = copy.carrierIdentified;
            carrierDeferredEffects = copy.carrierDeferredEffects;
        }

        private static final class Copy {
            String sourceId;
            int quantity;
            Equipment attributes;
            boolean exoticEligible, vaultClaimed;
            Long gameplayEquipmentSeed;
            boolean cursedKnown, upgradedMissile, identified, deferredEffects;
            Equipment creationAttributes;
            List<Equipment> rewardUpgrades;
            boolean carrierRecipe;
            List<Equipment> carrierUpgrades = Collections.emptyList();
            Equipment carrierAttributes, carrierCreationAttributes;
            List<Equipment> carrierRewardUpgrades;
            int carrierQuantity;
            boolean carrierCursedKnown, carrierUpgradedMissile, carrierIdentified, carrierDeferredEffects;

            Copy(Drop original, boolean preserveRecipe) {
                sourceId = original.sourceId;
                quantity = original.quantity;
                attributes = original.attributes;
                exoticEligible = original.exoticEligible;
                vaultClaimed = original.vaultClaimed;
                if (preserveRecipe) {
                    gameplayEquipmentSeed = original.gameplayEquipmentSeed;
                    cursedKnown = original.cursedKnown;
                    upgradedMissile = original.upgradedMissile;
                    identified = original.identified;
                    deferredEffects = original.deferredEffects;
                    creationAttributes = original.creationAttributes;
                    rewardUpgrades = original.rewardUpgrades;
                    carrierRecipe = original.carrierRecipe;
                    carrierUpgrades = original.carrierUpgrades;
                    carrierAttributes = original.carrierAttributes;
                    carrierCreationAttributes = original.carrierCreationAttributes;
                    carrierRewardUpgrades = original.carrierRewardUpgrades;
                    carrierQuantity = original.carrierQuantity;
                    carrierCursedKnown = original.carrierCursedKnown;
                    carrierUpgradedMissile = original.carrierUpgradedMissile;
                    carrierIdentified = original.carrierIdentified;
                    carrierDeferredEffects = original.carrierDeferredEffects;
                }
            }
        }

        Drop withKnownCurse() {
            return new Drop(this, sourceId, quantity, vaultClaimed, true);
        }

        /** Eligibility belongs to the recipe, so fixed supplies moved into rooms stay fixed. */
        Drop withExoticConversion() {
            return exoticEligible ? this : new Drop(this, sourceId, quantity, vaultClaimed, cursedKnown, true);
        }

        Drop replaceArtifact(Class<?> replacement, Context context, Class<?> impRing) {
            // An artifact substitution must not advance the floor, the ring deck, or later rewards.
            long seed = 0x4152544946414354L;
            for (int i = 0; i < sourceId.length(); i++) seed = (seed ^ sourceId.charAt(i)) * 0x100000001B3L;
            java.util.Random rng = Random.seeded(seed);
            Generator.State local = Generator.snapshot();
            if (replacement != null) {
                Drop appearance = randomItem(replacement.asSubclass(Item.class), context, local, rng);
                return new Drop(this, appearance, true, recipe -> {});
            }
            Drop ring;
            do { ring = Generator.drawItem(Generator.Category.RING, local, context, true, rng); }
            while (ring.type == impRing);
            return new Drop(ring, true, copy -> {
                copy.sourceId = sourceId;
                copy.vaultClaimed = vaultClaimed;
                copy.cursedKnown = cursedKnown;
                Equipment roll = copy.attributes;
                int level = impRing != null ? 2 + rng.nextInt(3) : roll.level + carrierUpgrades.size();
                copy.attributes = new Equipment(level, impRing == null && !vaultClaimed && !cursedKnown && roll.cursed,
                        null, null, null, null);
            });
        }

        /** Explicitly purified or forced-effect rewards have no ordinary random effect to adjust. */
        Equipment gameplayEquipment(float curseMultiplier, float enchantMultiplier, boolean rareBoost) {
            if (gameplayEquipmentSeed == null || curseMultiplier == 1f && enchantMultiplier == 1f && !rareBoost) return null;
            Generator.Category category = Armor.class.isAssignableFrom(type) ? Generator.Category.ARMOR
                    : MissileWeapon.class.isAssignableFrom(type) ? Generator.Category.MISSILE : Generator.Category.WEAPON;
            return equipment(category, randomMode, seed, Random.seeded(gameplayEquipmentSeed),
                    curseMultiplier, enchantMultiplier, rareBoost, null);
        }

        /** Internal upgrade count, including the artifact reward transfer scale. */
        public int level() {
            if (attributes == null) return 0;
            if (Artifact.class.isAssignableFrom(type) && !carrierRecipe) {
                return creationAttributes == null ? 0 : Math.round(attributes.level * Artifact.levelCap(type) / 10f);
            }
            return attributes.level;
        }

        public List<Item.GenerationSource> generationSources() {
            return sourceId == null || quantity <= 0 ? Collections.emptyList()
                    : Collections.singletonList(new Item.GenerationSource(sourceId, 0, quantity));
        }

        /** Shop valuation against an explicit fresh-report type-knowledge snapshot. */
        public int value(Set<Class<? extends Item>> knownTypes) {
            java.util.Objects.requireNonNull(knownTypes, "knownTypes");
            if (carrierRecipe || vaultClaimed) {
                throw new IllegalArgumentException("Non-shop reward recipe: " + type.getName());
            }
            if (Potion.class.isAssignableFrom(type)) {
                Class<?> regular = ExoticPotion.exoToReg.get(type);
                return Potion.value(type, quantity, knownTypes.contains(regular == null ? type : regular));
            }
            if (Scroll.class.isAssignableFrom(type)) {
                Class<?> regular = ExoticScroll.exoToReg.get(type);
                return Scroll.value(type, quantity, knownTypes.contains(regular == null ? type : regular));
            }
            boolean curse = attributes != null && attributes.cursed;
            boolean curseKnown = cursedKnown || identified;
            boolean levelKnown = identified;
            Class<? extends Weapon.Enchantment> enchant = attributes == null || deferredEffects ? null : attributes.enchantment;
            Class<? extends Armor.Glyph> glyph = attributes == null || deferredEffects ? null : attributes.glyph;
            boolean curseEnchant = enchant != null && Arrays.asList(Weapon.Enchantment.curses).contains(enchant);
            boolean curseGlyph = glyph != null && Arrays.asList(Armor.Glyph.curses).contains(glyph);
            int bonus = enchant == com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal.class
                    ? 9 : enchant != null && !curseEnchant ? 3 : 2;
            if (com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart.class.isAssignableFrom(type)) {
                return com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart.value(quantity, bonus);
            }
            if (MissileWeapon.class.isAssignableFrom(type)) {
                boolean dart = com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart.class.isAssignableFrom(type);
                long base = MissileWeapon.valueWithoutEnchantmentBonus(dart ? 1 : shopTier(type, Generator.misTiers),
                        quantity, level(), levelKnown || dart, curse, curseKnown, curseEnchant);
                if (dart || type == com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone.class
                        || type == com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.RuneString.class) {
                    return MissileWeapon.halfValue(base, bonus);
                }
                return Weapon.enchantmentValueBonus(base, bonus);
            }
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff.class) {
                return com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff.value(quantity);
            }
            if (com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon.class.isAssignableFrom(type)) {
                return com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon.value(
                        shopTier(type, Generator.wepTiers), level(), levelKnown, curse, curseKnown, curseEnchant, bonus);
            }
            if (Armor.class.isAssignableFrom(type)) {
                int tier = -1;
                for (int i = 0; i < Generator.Category.ARMOR.classes.length; i++) {
                    if (Generator.Category.ARMOR.classes[i] == type) tier = i + 1;
                }
                if (tier < 0) throw new IllegalArgumentException("Unsupported shop armor: " + type.getName());
                return Armor.value(tier, level(), levelKnown, curse, curseKnown, glyph != null && !curseGlyph, curseGlyph, false);
            }
            if (Ring.class.isAssignableFrom(type)) return Ring.value(level(), levelKnown, curse, curseKnown);
            if (Wand.class.isAssignableFrom(type)) return Wand.value(level(), levelKnown, curse, curseKnown);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box.class) {
                return com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box.value(quantity);
            }
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool.class) {
                return com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool.value(quantity);
            }
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows.class) {
                return com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows.value(quantity);
            }
            if (Artifact.class.isAssignableFrom(type)) {
                int level = level();
                return Artifact.value(level, levelKnown ? Math.round(level * 10 / (float) Artifact.levelCap(type)) : 0,
                        curse, curseKnown);
            }
            if (type == Ankh.class) return Ankh.value(quantity);
            if (type == Torch.class) return Torch.value(quantity);
            if (type == Stylus.class) return Stylus.value(quantity);
            if (type == Honeypot.class) return Honeypot.value(quantity);
            if (type == Bomb.class || type == Bomb.DoubleBomb.class) return Bomb.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch.class) return com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder.class) return com.shatteredpixel.shatteredpixeldungeon.items.bags.ScrollHolder.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.class) return com.shatteredpixel.shatteredpixeldungeon.items.bags.PotionBandolier.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster.class) return com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster.value(quantity);
            if (type == HikingBackpack.class) return HikingBackpack.value(quantity);
            if (type == SmallRation.class) return SmallRation.value(quantity);
            if (type == Tincture.class) return Tincture.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize.class) return com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize.value(quantity);
            if (type == com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation.class) return com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation.value(quantity);
            if (type == TimekeepersHourglass.sandBag.class) return TimekeepersHourglass.sandBag.value(quantity);
            throw new IllegalArgumentException("Unsupported shop item: " + type.getName());
        }

        private static int shopTier(Class<?> type, Generator.Category[] tiers) {
            for (int tier = 0; tier < tiers.length; tier++) {
                for (Class<?> candidate : tiers[tier].classes) if (candidate == type) return tier + 1;
            }
            throw new IllegalArgumentException("Unsupported shop weapon: " + type.getName());
        }

        public Item create() {
            Item item;
            if (carrierRecipe) {
                item = createStoredRecipe(carrierAttributes, carrierCreationAttributes, carrierRewardUpgrades,
                        carrierQuantity, carrierCursedKnown, carrierUpgradedMissile, carrierIdentified,
                        carrierDeferredEffects);
                purifyMimicReward(item);
                for (Equipment step : carrierUpgrades) {
                    // Reapply rolled armor states without repeating glyph-loss draws.
                    if (item instanceof Armor) {
                        Armor armor = (Armor) item;
                        if ((armor.glyph == null ? null : armor.glyph.getClass()) != step.glyph) {
                            armor.inscribe(step.glyph == null ? null : Reflection.newInstance(step.glyph));
                        }
                        item.level(step.level);
                    } else if (item instanceof Ring || item instanceof Wand) {
                        item.level(step.level);
                        if (item instanceof Wand) {
                            Wand wand = (Wand) item;
                            wand.curCharges = Math.min(wand.curCharges + 1, wand.maxCharges);
                        }
                    } else {
                        // Weapon and artifact upgrades here are deterministic; retain their side effects.
                        item.upgrade();
                    }
                }
            } else {
                item = createStoredRecipe(attributes, creationAttributes, rewardUpgrades, quantity, cursedKnown,
                        upgradedMissile, identified, deferredEffects);
            }
            // Carrier upgrades can refill a missile stack, so tag the final quantity.
            if (sourceId != null) item.setGenerationSource(sourceId);
            return vaultClaimed ? claimVaultEquipment(item, randomMode) : item;
        }

        private Item createStoredRecipe(Equipment storedAttributes, Equipment storedCreationAttributes,
                                        List<Equipment> storedRewardUpgrades, int storedQuantity,
                                        boolean storedCursedKnown, boolean storedUpgradedMissile,
                                        boolean storedIdentified, boolean storedDeferredEffects) {
            Item item = type == UnstableSpellbook.class ? new UnstableSpellbook(spellbookPages)
                    : type == TwinDemonEyes.class ? new TwinDemonEyes(eyeMode)
                    : Reflection.newInstance(type);
            if (item instanceof Key) {
                ((Key) item).depth = depth;
                ((Key) item).branch = branch;
            }
            if (item instanceof ScrollOfSublimation && sublimationType != null) {
                ((ScrollOfSublimation) item).type(sublimationType);
            }
            if (storedCreationAttributes != null) storedCreationAttributes.applyTo(item);
            else if (storedAttributes != null) storedAttributes.applyTo(item, !storedDeferredEffects);
            item.quantity(storedQuantity);
            if (storedCursedKnown) item.cursedKnown = true;
            if (storedIdentified) item.identify(false);
            if (storedRewardUpgrades != null) {
                // The first state is the original level or an explicit reset; later states are upgrades.
                Equipment previous = storedCreationAttributes;
                for (int i = 0; i < storedRewardUpgrades.size(); i++) {
                    Equipment step = storedRewardUpgrades.get(i);
                    if (item instanceof Weapon && previous.enchantment != step.enchantment) {
                        ((Weapon) item).enchant(step.enchantment == null ? null : Reflection.newInstance(step.enchantment));
                    } else if (item instanceof Armor && previous.glyph != step.glyph) {
                        ((Armor) item).inscribe(step.glyph == null ? null : Reflection.newInstance(step.glyph));
                    }
                    item.cursed = step.cursed;
                    item.level(step.level);
                    if (i > 0 && item instanceof Wand) {
                        Wand wand = (Wand) item;
                        wand.curCharges = Math.min(wand.curCharges + 1, wand.maxCharges);
                    }
                    previous = step;
                }
            } else if (storedCreationAttributes != null) {
                // Preserve effects that were attached before a reward changed the item level.
                // Artifact reward levels use the existing visible-upgrade transfer scale.
                if (item instanceof Artifact) ((Artifact) item).transferUpgrade(storedAttributes.level);
                else item.level(storedAttributes.level);
                if (item instanceof Weapon && storedCreationAttributes.enchantment != storedAttributes.enchantment) {
                    ((Weapon) item).enchant(storedAttributes.enchantment == null ? null : Reflection.newInstance(storedAttributes.enchantment));
                } else if (item instanceof Armor && storedCreationAttributes.glyph != storedAttributes.glyph) {
                    ((Armor) item).inscribe(storedAttributes.glyph == null ? null : Reflection.newInstance(storedAttributes.glyph));
                }
                if (item instanceof Wand) ((Wand) item).curCharges = ((Wand) item).maxCharges;
                item.cursed = storedAttributes.cursed;
            }
            if (item instanceof Wand) ((Wand) item).applyGenerationVisuals(randomMode, seed);
            if (storedUpgradedMissile) {
                MissileWeapon weapon = (MissileWeapon) item;
                MissileWeapon.UpgradedSetTracker.setCanonicalLevel(Dungeon.hero, weapon, storedAttributes.level);
                if (weapon.hasCrystalEnchantment()) weapon.setCrystalDurability(weapon.crystalDurabilityCapacity());
            }
            return item;
        }
    }

    /** Crystal mimics reveal the curse flag, without removing an existing curse enchantment. */
    public static List<Drop> crystalMimicRewards(List<Drop> rewards) {
        java.util.Objects.requireNonNull(rewards, "rewards");
        return Collections.unmodifiableList(CrystalMimic.generatePrize(rewards, prize -> {
            Equipment attributes = java.util.Objects.requireNonNull(prize, "reward").attributes;
            Equipment cleared = attributes == null ? null : new Equipment(attributes.level, false,
                    attributes.quantity, attributes.strengthOffset, attributes.enchantment, attributes.glyph);
            return new Drop(prize, cleared, false, true, prize.deferredEffects);
        }));
    }

    /** A requested type does not draw a category, convert consumables, or claim an artifact. */
    public static Drop randomItem(Class<? extends Item> type, Context context, Generator.State state,
                                    java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (type == null || context == null) throw new IllegalArgumentException("A type and context are required");
        if (Bomb.class.isAssignableFrom(type) && Bomb.randomType(generator) == Bomb.DoubleBomb.class) {
            type = Bomb.DoubleBomb.class;
        }
        return new Drop(type, context, generator,
                type == UnstableSpellbook.class ? Generator.defaultWeights(Generator.Category.SCROLL, state) : null);
    }

    /** Candidate contents only; quest activation, deferred effects and claiming stay at the NPC. */
    public static List<Drop> questRewards(Class<?> source, Context context, Generator.State state,
                                           java.util.Random generator) {
        if (context == null || source != Ghost.class && source != Wandmaker.class
                && source != Imp.class && source != AmbitiousImpRoom.class) {
            throw new IllegalArgumentException("Unsupported quest reward source or missing context");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (source == Imp.class) {
            Drop ring;
            do { ring = Generator.drawItem(Generator.Category.RING, state, context, false, generator); }
            while (ring.attributes.cursed);
            nextInt(generator, 3);
            nextInt(generator, 3); // Both original Ring.upgrade() calls consume a curse-removal roll.
            return questSources(context, "imp", Collections.singletonList(new Drop(ring,
                    new Equipment(ring.attributes.level + 2, true, null, null, null, null), false, false)));
        }
        if (source == AmbitiousImpRoom.class) {
            List<Drop> result = new ArrayList<>();
            Class<?> artifact = Generator.drawClass(Generator.Category.ARTIFACT, state, context.randomMode, generator);
            Drop first = artifact == null ? Generator.drawItem(Generator.Category.RING, state, context, false, generator)
                    : randomItem(artifact.asSubclass(Item.class), context, state, generator);
            int level = artifact == null ? 2 + nextInt(generator, 3) : 5;
            result.add(new Drop(first, new Equipment(level, false, null, null, null, null),
                    artifact == null ? null : first.attributes, artifact != null));
            Drop ring;
            do { ring = Generator.drawItem(Generator.Category.RING, state, context, false, generator); }
            while (ring.type == first.type);
            result.add(new Drop(ring, new Equipment(2 + nextInt(generator, 3), false, null, null, null, null),
                    null, false));
            boolean meleeFirst = nextInt(generator, 2) == 0;
            for (int i = 0; i < 2; i++) {
                Generator.Category category = i == 0
                        ? meleeFirst ? Generator.Category.WEP_T5 : Generator.Category.MIS_T5
                        : meleeFirst ? Generator.Category.MIS_T4 : Generator.Category.WEP_T4;
                Drop weapon = Generator.drawItem(category, state, context, false, generator);
                Class<? extends Weapon.Enchantment> enchant = Weapon.Enchantment.randomClass(
                        context.randomMode, context.seed, generator, weapon.attributes.enchantment);
                if (context.rareBoost && nextInt(generator, 5) == 1) {
                    enchant = Weapon.Enchantment.randomClass(context.randomMode, context.seed, generator, 2, enchant);
                }
                Equipment base = weapon.attributes;
                result.add(new Drop(weapon, new Equipment(2 + i + nextInt(generator, 3), false,
                        base.quantity, base.strengthOffset, enchant, null),
                        new Equipment(base.level, base.cursed, base.quantity, base.strengthOffset, enchant, null), true));
            }
            Drop armor = fixed(PlateArmor.class, context);
            Class<? extends Armor.Glyph> glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator);
            if (context.rareBoost && nextInt(generator, 5) == 1) {
                glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator, 2, glyph);
            }
            result.add(new Drop(armor, new Equipment(2 + nextInt(generator, 3), false, null, null, null, glyph),
                    new Equipment(0, false, null, null, null, glyph), true));
            Drop wand = Generator.drawItem(Generator.Category.WAND, state, context, false, generator);
            result.add(new Drop(wand, new Equipment(2 + nextInt(generator, 3), false, null, null, null, null),
                    wand.attributes, true));
            return questSources(context, "imp-vault", result);
        }
        if (source == Ghost.class) {
            int armorTier = Random.chances(new float[]{0, 0, 10, 6, 3, 1}, generator);
            Drop armor = fixed(armorTier == 3 ? MailArmor.class : armorTier == 4 ? ScaleArmor.class
                    : armorTier == 5 ? PlateArmor.class : LeatherArmor.class, context);
            int weaponTier = Random.chances(new float[]{0, 0, 10, 6, 3, 1}, generator);
            Drop weapon = Generator.drawItem(Generator.wepTiers[weaponTier - 1], state, context, false, generator);
            float roll = nextFloat(generator);
            int level = roll < 0.5f ? 0 : roll < 0.8f ? 1 : roll < 0.95f ? 2 : 3;
            Class<? extends Weapon.Enchantment> enchant = Weapon.Enchantment.randomClass(
                    context.randomMode, context.seed, generator);
            Class<? extends Armor.Glyph> glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator);
            if (nextFloat(generator) > 0.2f * context.enchantMultiplier) { enchant = null; glyph = null; }
            return questSources(context, "ghost", Arrays.asList(
                    new Drop(weapon, new Equipment(level, false, null, weapon.attributes.strengthOffset,
                            enchant, null), false, false, true),
                    new Drop(armor, new Equipment(level, false, null, null, null, glyph), false, false, true)));
        }
        Drop first = Generator.drawItem(Generator.Category.WAND, state, context, false, generator);
        nextInt(generator, 3); // Wand.upgrade() draws even after its curse has been cleared.
        Drop second = Generator.drawItem(Generator.Category.WAND, state, context, false, generator);
        List<Class<?>> duplicates = new ArrayList<>();
        while (second.type == first.type) {
            duplicates.add(second.type);
            second = Generator.drawItem(Generator.Category.WAND, state, context, false, generator);
        }
        for (Class<?> type : duplicates) Generator.undoDrop(type, state);
        nextInt(generator, 3);
        return questSources(context, "wandmaker", Arrays.asList(
                new Drop(first, new Equipment(first.attributes.level + 1, false, null, null, null, null), false, false),
                new Drop(second, new Equipment(second.attributes.level + 1, false, null, null, null, null), false, false)));
    }

    /** Pending smith effects stay in the existing quest fields until the player claims a candidate. */
    public static List<Drop> smithRewards(Context context, boolean useDefaults, boolean keepDropDecks,
                                           Generator.State state, java.util.Random generator) {
        if (context == null) throw new IllegalArgumentException("A context is required");
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        List<Drop> result = new ArrayList<>();
        result.add(Generator.drawItem(Generator.Category.WEAPON, state, 3, context, useDefaults, generator));
        Drop second = Generator.drawItem(Generator.Category.WEAPON, state, 3, context, useDefaults, generator);
        List<Class<?>> duplicates = new ArrayList<>();
        while (second.type == result.get(0).type) {
            // Preserve the original default-weight/undo combination despite its historical naming.
            if (useDefaults && !keepDropDecks) duplicates.add(second.type);
            second = Generator.drawItem(Generator.Category.WEAPON, state, 3, context, useDefaults, generator);
        }
        for (Class<?> type : duplicates) Generator.undoDrop(type, state);
        result.add(second);
        result.add(Generator.drawItem(Generator.Category.MISSILE, state, 3, context, useDefaults, generator));
        result.add(Generator.drawItem(Generator.Category.ARMOR, state, 3, context, false, generator));
        float roll = nextFloat(generator);
        int level = roll < 0.3f ? 0 : roll < 0.75f ? 1 : roll < 0.95f ? 2 : 3;
        Class<? extends Weapon.Enchantment> enchant = Weapon.Enchantment.randomClass(
                context.randomMode, context.seed, generator);
        Class<? extends Armor.Glyph> glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator);
        if (nextFloat(generator) > 0.3f * context.enchantMultiplier) { enchant = null; glyph = null; }
        for (int i = 0; i < result.size(); i++) {
            Drop drop = result.get(i);
            result.set(i, new Drop(drop, new Equipment(level, false, drop.attributes.quantity,
                    drop.attributes.strengthOffset, i < 3 ? enchant : null, i == 3 ? glyph : null),
                    false, false, true));
        }
        return useDefaults ? questSources(context, keepDropDecks ? "smith/second" : "smith/first", result)
                : Collections.unmodifiableList(result);
    }

    /** Bag selection and sandbag accounting are captured and committed by the shop boundary. */
    public static List<Drop> shop(Context context, int generationDepth, int challenges,
                                  Class<? extends Bag> bag, int tinctures, int sandBags,
                                  Generator.State state, java.util.Random generator) {
        return shop(context, generationDepth, challenges, bag, tinctures, sandBags, state, generator, generator);
    }

    /** Stock consumes the item source; only its display order consumes the common source. */
    public static List<Drop> shop(Context context, int generationDepth, int challenges,
                                  Class<? extends Bag> bag, int tinctures, int sandBags,
                                  Generator.State state, java.util.Random generator, java.util.Random common) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (tinctures < 0 || sandBags < 0) throw new IllegalArgumentException("Negative shop stock count");
        int tier = generationDepth == 11 ? 2 : generationDepth == 16 ? 3
                : generationDepth == 20 || generationDepth == 21 ? 4 : 1;
        Drop weapon = new Drop(Generator.drawItem(Generator.wepTiers[tier], state, context, false, generator), true, true);
        Drop missile = new Drop(Generator.drawItem(Generator.misTiers[tier], state, context, false, generator), true, true);
        ArrayList<Drop> result = new ArrayList<>();
        result.add(new Drop(tier == 1 ? LeatherArmor.class : tier == 2 ? MailArmor.class
                : tier == 3 ? ScaleArmor.class : PlateArmor.class, context, 1, true));
        if (tier == 4) for (int i = 0; i < 3; i++) result.add(new Drop(Torch.class, context, 1, false));
        result.add(weapon);
        result.add(missile);
        Class<?> seed;
        do {
            seed = Generator.drawItem(Generator.Category.SEED, state, context, true, generator).type;
        } while (!TippedDart.types.containsKey(seed));
        result.add(new Drop(TippedDart.types.get(seed), context, 2, false));
        result.add(new Drop(Alchemize.class, context, 2 + nextInt(generator, 2), false));
        if (bag != null) result.add(new Drop(bag, context, 1, false));
        result.add(new Drop(PotionOfHealing.class, context, 1, false));
        result.add(Generator.drawItem(Generator.Category.POTION, state, context, true, generator));
        result.add(Generator.drawItem(Generator.Category.POTION, state, context, true, generator));
        int noScrolls = Challenges.NO_SCROLLS | Challenges.EXTREME_ENVIRONMENT;
        if ((challenges & noScrolls) != noScrolls) {
            result.add(new Drop(ScrollOfIdentify.class, context, 1, false));
            result.add(new Drop(ScrollOfRemoveCurse.class, context, 1, false));
            result.add(new Drop(ScrollOfMagicMapping.class, context, 1, false));
        }
        for (int i = 0; i < 2; i++) {
            result.add(Generator.drawItem(nextInt(generator, 2) == 0 ? Generator.Category.POTION
                    : Generator.Category.SCROLL, state, context, true, generator));
        }
        for (int i = 0; i < 2; i++) result.add(new Drop(SmallRation.class, context, 1, false));
        for (int i = 0; i < tinctures; i++) result.add(new Drop(Tincture.class, context, 1, false));
        int bomb = nextInt(generator, 4);
        result.add(new Drop(bomb == 0 ? Bomb.class : bomb == 3 ? Honeypot.class : Bomb.DoubleBomb.class,
                context, 1, false));
        result.add(new Drop(Ankh.class, context, 1, false));
        result.add(new Drop(StoneOfAugmentation.class, context, 1, false));
        for (int i = 0; i < sandBags; i++) result.add(new Drop(TimekeepersHourglass.sandBag.class, context, 1, false));
        int rare = nextInt(generator, 10);
        if (rare < 3) {
            Generator.Category category = rare == 0 ? Generator.Category.WAND
                    : rare == 1 ? Generator.Category.RING : Generator.Category.ARTIFACT;
            result.add(new Drop(Generator.drawItem(category, state, context, false, generator), false, rare < 2));
        } else result.add(new Drop(new Drop(Stylus.class, context, 1, false), false, false));
        long shuffleSeed = common == null ? Random.Long() : common.nextLong();
        Collections.shuffle(result, Random.seeded(shuffleSeed));
        return Collections.unmodifiableList(result);
    }

    /** Surface town stock. Its equipment tier and direct shuffle intentionally differ from dungeon shops. */
    public static List<Drop> surfaceShop(Context context, boolean hikingBackpack,
                                         Generator.State state, java.util.Random generator) {
        if (context == null) throw new IllegalArgumentException("A context is required");
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        ArrayList<Drop> result = new ArrayList<>();
        if (hikingBackpack) result.add(new Drop(HikingBackpack.class, context, 1, false));

        result.add(new Drop(Generator.drawItem(Generator.Category.WEAPON, state, 4,
                context, false, generator), true, true));
        result.add(new Drop(Generator.drawItem(Generator.Category.ARMOR, state, 4,
                context, false, generator), true, true));
        result.add(new Drop(Generator.drawItem(Generator.Category.MISSILE, state, 4,
                context, false, generator), true, true));

        Class<?> seed;
        do {
            seed = Generator.drawItem(Generator.Category.SEED, state, context, true, generator).type;
        } while (!TippedDart.types.containsKey(seed));
        result.add(new Drop(TippedDart.types.get(seed), context, 2, false));
        result.add(new Drop(PotionOfHealing.class, context, 1, false));
        result.add(Generator.drawItem(Generator.Category.POTION, state, context, true, generator));
        result.add(Generator.drawItem(Generator.Category.POTION, state, context, true, generator));
        result.add(new Drop(ScrollOfIdentify.class, context, 1, false));
        result.add(new Drop(ScrollOfRemoveCurse.class, context, 1, false));
        result.add(new Drop(ScrollOfMagicMapping.class, context, 1, false));
        for (int i = 0; i < 2; i++) {
            result.add(Generator.drawItem(nextInt(generator, 2) == 0 ? Generator.Category.POTION
                    : Generator.Category.SCROLL, state, context, true, generator));
        }
        result.add(new Drop(SmallRation.class, context, 1, false));
        result.add(new Drop(SmallRation.class, context, 1, false));
        int bomb = nextInt(generator, 4);
        result.add(new Drop(bomb == 0 ? Bomb.class : bomb == 3 ? Honeypot.class : Bomb.DoubleBomb.class,
                context, 1, false));
        result.add(new Drop(Ankh.class, context, 1, false));
        result.add(new Drop(StoneOfAugmentation.class, context, 1, false));
        result.add(new Drop(Torch.class, context, 1, false));
        result.add(new Drop(Stylus.class, context, 1, false));
        result.add(new Drop(ScrollOfSublimation.class, context, 1, false, "GOO"));
        result.add(new Drop(ScrollOfSublimation.class, context, 1, false, "TENGU"));
        result.add(new Drop(ScrollOfSublimation.class, context, 1, false, "DM300"));
        result.add(new Drop(ScrollOfSublimation.class, context, 1, false, "DWARFKING"));
        result.add(new Drop(ScrollOfSublimation.class, context, 1, false, "YOG"));

        if (generator == null) Random.shuffle(result);
        else Collections.shuffle(result, generator);
        return Collections.unmodifiableList(result);
    }

    /** Shared carrier policy; a local calculation needs only the type, level and its own random source. */
    public static boolean mimicRewardUpgrade(Class<?> source, Class<?> type, int level,
                                               java.util.Random generator) {
        requireMimicFinalizer(source);
        if (type == null || !Item.class.isAssignableFrom(type)) {
            throw new IllegalArgumentException("Missing or invalid mimic carrier item type");
        }
        if (!EquipableItem.class.isAssignableFrom(type) && !Wand.class.isAssignableFrom(type)) return false;
        if (source == GoldenMimicForChallenge.class) {
            return level < 6 && !Weapon.class.isAssignableFrom(type) && !Wand.class.isAssignableFrom(type);
        }
        return !Artifact.class.isAssignableFrom(type) && level == 0
                && (source == EbonyMimic.class || nextInt(generator, 2) == 0);
    }

    /** Mutate original carriers in order, retaining each item's polymorphic upgrade side effects. */
    public static void finalizeMimicRewards(Class<?> source, List<Item> items) {
        // Validate the whole batch before changing an original item or drawing a random value.
        requireMimicFinalizer(source);
        if (items == null || items.contains(null)) throw new IllegalArgumentException("Missing mimic carrier item");
        for (Item item : items) {
            if (!(item instanceof EquipableItem || item instanceof Wand)) continue;
            purifyMimicReward(item);
            if (mimicRewardUpgrade(source, item.getClass(), item.level(), null)) item.upgrade();
        }
    }

    /**
     * Live-game adapter retaining carrier identity and polymorphic upgrade side effects.
     * Temporarily binds the shared RNG stack; pure queries must use the List<Drop> overload.
     */
    public static void finalizeMimicRewards(Class<?> source, java.util.Random generator, List<Item> items) {
        requireMimicFinalizer(source);
        if (generator == null || items == null || items.contains(null)) {
            throw new IllegalArgumentException("Missing mimic carrier item or explicit random source");
        }
        Random.pushGenerator(generator);
        try {
            finalizeMimicRewards(source, items);
        } finally {
            Random.popGenerator();
        }
    }

    /** Finalize original and fresh normal-mimic recipes without constructing items or using live state. */
    public static List<Drop> finalizeMimicRewards(Class<?> source, List<Drop> items, java.util.Random generator) {
        if (source != GoldenMimic.class && source != EbonyMimic.class) {
            throw new IllegalArgumentException("Unsupported normal mimic finalization source");
        }
        return finalizeMimicRewards(source, items, 4, generator);
    }

    /** Shared complete carrier recipes, including the challenge-golden glyph-loss threshold. */
    public static List<Drop> finalizeMimicRewards(Class<?> source, List<Drop> items, int glyphLossStart,
                                                  java.util.Random generator) {
        requireMimicFinalizer(source);
        if (items == null || items.contains(null) || generator == null || glyphLossStart < 4) {
            throw new IllegalArgumentException("Missing mimic finalization input or invalid glyph-loss threshold");
        }
        for (Drop drop : items) {
            if ((EquipableItem.class.isAssignableFrom(drop.type) || Wand.class.isAssignableFrom(drop.type))
                    && drop.attributes == null) {
                throw new IllegalArgumentException("A carrier equipment recipe must contain its initial attributes");
            }
        }
        List<Drop> result = new ArrayList<>();
        for (Drop drop : items) {
            if (!EquipableItem.class.isAssignableFrom(drop.type) && !Wand.class.isAssignableFrom(drop.type)) {
                result.add(drop);
                continue;
            }
            Equipment base = mimicCarrierAttributes(drop);
            boolean upgrade = mimicRewardUpgrade(source, drop.type, base.level, generator);
            Equipment finalState = upgrade ? mimicUpgrade(drop.type, base, glyphLossStart, generator) : base;
            int quantity = upgrade && MissileWeapon.class.isAssignableFrom(drop.type)
                    ? MissileWeapon.defaultQuantity(drop.type) : drop.quantity;
            if (finalState.quantity != null && finalState.quantity != quantity) {
                finalState = new Equipment(finalState.level, finalState.cursed, quantity, finalState.strengthOffset,
                        finalState.enchantment, finalState.glyph);
            }
            result.add(new Drop(drop, finalState, upgrade, quantity));
        }
        return Collections.unmodifiableList(result);
    }

    private static Equipment mimicCarrierAttributes(Drop drop) {
        Equipment base = drop.attributes;
        int level = drop.level();
        Class<? extends Weapon.Enchantment> enchant = drop.deferredEffects ? null : base.enchantment;
        Class<? extends Armor.Glyph> glyph = drop.deferredEffects ? null : base.glyph;
        if (Arrays.asList(Weapon.Enchantment.curses).contains(enchant)) enchant = null;
        if (Arrays.asList(Armor.Glyph.curses).contains(glyph)) glyph = null;
        return new Equipment(level, false, base.quantity, base.strengthOffset, enchant, glyph);
    }

    private static void purifyMimicReward(Item item) {
        item.cursed = false;
        item.cursedKnown = true;
        if (item instanceof Weapon && ((Weapon) item).hasCurseEnchant()) ((Weapon) item).enchant(null);
        if (item instanceof Armor && ((Armor) item).hasCurseGlyph()) ((Armor) item).inscribe(null);
    }

    private static void requireMimicFinalizer(Class<?> source) {
        if (source != GoldenMimic.class && source != EbonyMimic.class && source != GoldenMimicForChallenge.class) {
            throw new IllegalArgumentException("Unsupported mimic finalization source");
        }
    }

    /** Fresh prizes only; finalizeMimicRewards also affects incoming carrier items. */
    public static List<Drop> mimicRewards(Class<?> source, Context context, boolean useDecks, boolean stealthy,
                                           int challenges, Generator.State state, java.util.Random generator) {
        if (context == null || source != Mimic.class && source != GoldenMimic.class && source != EbonyMimic.class) {
            throw new IllegalArgumentException("Unsupported mimic reward source or missing context");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        Drop reward;
        do {
            int roll = nextInt(generator, 5);
            if (roll == 0) reward = randomItem(Gold.class, context, state, generator);
            else {
                Generator.Category category = roll == 1 ? Generator.Category.MISSILE
                        : roll == 2 ? Generator.Category.ARMOR
                        : roll == 3 ? Generator.Category.WEAPON : Generator.Category.RING;
                reward = Generator.drawItem(category, state, context,
                        category != Generator.Category.ARMOR && !useDecks, generator);
            }
        } while (reward == null || Challenges.isItemBlocked(reward.type, challenges));
        List<Drop> result = new ArrayList<>(); result.add(reward);
        // Only the first prize is filtered by challenges, matching the original carrier rules.
        int extras = (stealthy ? 1 : 0) + (source == EbonyMimic.class ? 1 : 0);
        for (int i = 0; i < extras; i++) result.add(Generator.drawItem(null, state, context, true, generator));
        return Collections.unmodifiableList(result);
    }

    static List<Item> mimicToothRewards(Class<? extends Mimic> source, Context context, boolean newMimic,
                                        int challenges, java.util.Random random, String sourceId) {
        Generator.State local = Generator.snapshot();
        local.excludeArtifacts();
        List<Drop> rewards = newMimic ? mimicRewards(source, context, false, true, challenges, local, random)
                : Collections.singletonList(Generator.drawItem(null, local, context, true, random));
        if (source == GoldenMimic.class || source == EbonyMimic.class) {
            rewards = finalizeMimicRewards(source, rewards, random);
        }
        List<Item> items = new ArrayList<>(rewards.size());
        Random.pushGenerator(random);
        try {
            for (int i = 0; i < rewards.size(); i++) {
                items.add(new Drop(rewards.get(i), sourceId + "/" + i).create());
            }
        } finally {
            Random.popGenerator();
        }
        return items;
    }

    /** Challenge modifiers have already fixed power; only fresh reward contents are calculated here. */
    public static List<Drop> mimicRewards(Context context, float power, int challenges, int glyphLossStart,
                                           Generator.State state, java.util.Random generator) {
        if (context == null || !Float.isFinite(power) || power < 0 || glyphLossStart < 4) {
            throw new IllegalArgumentException("Invalid challenge mimic reward inputs");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        power = Math.min(power, 32f);
        List<Drop> result = new ArrayList<>();
        if (power < 8f) {
            float common = power < 2f ? 0.3f + (power - 1f) * 0.1f
                    : power < 4f ? 0.4f + (power - 2f) * 0.1f : 0.6f + (power - 4f) * 0.05f;
            float rare = power < 2f ? (power - 1f) * 0.05f
                    : power < 4f ? 0.05f + (power - 2f) * 0.05f : 0.15f + (power - 4f) * 0.05f;
            mimicConsumable(result, 0, common, rare, context, challenges, state, generator);
        }
        float common = power < 2f ? 0f : power < 4f ? 0.15f + (power - 2f) * 0.1f
                : power < 8f ? 0.35f + (power - 4f) * 0.075f
                : power < 16f ? 0.65f + (power - 8f) * 0.025f : 0.95f;
        float rare = power < 2f ? 0f : power < 4f ? (power - 2f) * 0.05f
                : power < 8f ? 0.1f + (power - 4f) * 0.05f : power < 16f ? 0.3f : 0.4f;
        mimicConsumable(result, 1, common, rare, context, challenges, state, generator);
        if (power < 4f) {
            mimicConsumable(result, 2, power < 2f ? 0.3f : 0.4f,
                    power < 2f ? (power - 1f) * 0.4f : 0.4f, context, challenges, state, generator);
        }
        if (power >= 2f && power < 8f) {
            mimicConsumable(result, 3, power < 4f ? (power - 2f) * 0.1f : (power - 4f) * 0.025f + 0.2f,
                    0, context, challenges, state, generator);
        }
        if (power >= 4f) {
            common = power < 8f ? 0.1f + (power - 4f) * 0.075f
                    : power < 16f ? 0.4f + (power - 8f) * 0.02f : 0.55f;
            rare = power < 8f ? (power - 4f) * 0.05f
                    : power < 16f ? 0.2f + (power - 8f) * 0.02f : 0.35f;
            mimicConsumable(result, 4, common, rare, context, challenges, state, generator);
        }
        if (power >= 8f) {
            common = power < 16f ? 0.05f + (power - 8f) * 0.0125f : 0.15f + (power - 16f) * 0.0125f;
            for (Class<? extends Item> type : Arrays.asList(StoneOfEnchantment.class,
                    ScrollOfTransmutation.class, PotionOfExperience.class)) {
                // These fixed prizes have no challenge filter in the original source.
                if (nextFloat(generator) < common) result.add(new Drop(type, context, 1, false));
            }
        }
        if (power >= 4f && nextFloat(generator) < (power < 8f ? 0.1f + (power - 4f) * 0.05f
                : power < 16f ? 0.15f + (power - 8f) * 0.025f : 0.4f)) {
            Drop reward;
            do {
                int roll = nextInt(generator, 4);
                Generator.Category category = roll == 0 ? Generator.Category.ARMOR : roll == 1
                        ? Generator.Category.WEAPON : roll == 2 ? Generator.Category.RING : Generator.Category.WAND;
                reward = Generator.drawItem(category, state, context, roll >= 2, generator);
            } while (reward == null || Challenges.isItemBlocked(reward.type, challenges));
            Equipment base = reward.attributes;
            List<Equipment> steps = new ArrayList<>();
            steps.add(power < 8f ? base : new Equipment(power < 16f ? 1 : 3, false,
                    base.quantity, base.strengthOffset, base.enchantment, base.glyph));
            int attempts = power < 8f ? 3 : power < 16f ? 5 : 6;
            float chance = power < 8f ? 0.1f + (power - 4f) * 0.05f
                    : power < 16f ? 0.2f + (power - 8f) * 0.0125f : 0.36f + (power - 16f) * 0.0125f;
            // Effect removal must not change later upgrade chances or the next item roll.
            java.util.Random upgradeEffects = context.generationVersion >= SEPARATE_ITEM_RANDOM_VERSION
                    ? Random.seeded(generator == null ? Random.Long() : generator.nextLong()) : generator;
            for (int i = 0; i < attempts; i++) {
                if (nextFloat(generator) < chance) {
                    steps.add(mimicUpgrade(reward.type, steps.get(steps.size() - 1), glyphLossStart, upgradeEffects));
                }
            }
            result.add(new Drop(reward, steps));
        }
        return Collections.unmodifiableList(result);
    }

    /** Uses the immutable challenge modifier result without constructing a mimic. */
    public static List<Drop> mimicRewards(Context context, MimicForChallenge.Modifiers modifiers,
                                           int challenges, int glyphLossStart, Generator.State state,
                                           java.util.Random generator) {
        if (modifiers == null) throw new IllegalArgumentException("Missing challenge mimic modifiers");
        return mimicRewards(context, modifiers.power(), challenges, glyphLossStart, state, generator);
    }

    private static void mimicConsumable(List<Drop> result, int tier, float common, float rare,
                                          Context context, int challenges, Generator.State state,
                                          java.util.Random generator) {
        if (nextFloat(generator) >= common) return;
        Drop reward;
        do {
            if (tier == 3) reward = new Drop(TrinketCatalyst.class, context, 1, false);
            else if (tier == 2) reward = Generator.drawItem(Generator.Category.MISSILE, state, context, false, generator);
            else if (tier < 2) {
                Generator.Category category = tier == 0
                        ? nextInt(generator, 2) == 0 ? Generator.Category.STONE : Generator.Category.SEED
                        : nextInt(generator, 2) == 0 ? Generator.Category.SCROLL : Generator.Category.POTION;
                reward = Generator.drawItem(category, state, context, true, generator);
            } else {
                int roll = nextInt(generator, 3);
                if (roll == 2) reward = new Drop(Bomb.class, context, 1, false);
                else {
                    reward = Generator.drawItem(roll == 0 ? Generator.Category.POTION : Generator.Category.SCROLL,
                            state, context, true, generator);
                    Class<? extends Item> type = roll == 0 ? ExoticPotion.regToExo.get(reward.type)
                            : ExoticScroll.regToExo.get(reward.type);
                    reward = type == null ? null : new Drop(type, context, 1, false);
                }
            }
        } while (reward == null || tier != 3 && Challenges.isItemBlocked(reward.type, challenges));
        if (tier != 3) {
            int quantity = nextFloat(generator) < rare ? tier == 2 ? 2 + nextInt(generator, 2) : 2 : 1;
            reward = new Drop(reward, quantity);
        }
        result.add(reward);
    }

    private static Equipment mimicUpgrade(Class<?> type, Equipment base, int glyphLossStart,
                                             java.util.Random generator) {
        Class<? extends Weapon.Enchantment> enchant = base.enchantment;
        Class<? extends Armor.Glyph> glyph = base.glyph;
        boolean cursed = base.cursed;
        if (Weapon.class.isAssignableFrom(type)) {
            if (enchant != null && (Arrays.asList(Weapon.Enchantment.curses).contains(enchant)
                    ? nextInt(generator, 3) == 0 : base.level >= 4
                    && nextFloat(generator) * 10 < Math.pow(2, base.level - 4))) enchant = null;
            cursed = false;
        } else if (Armor.class.isAssignableFrom(type)) {
            if (glyph != null && (Arrays.asList(Armor.Glyph.curses).contains(glyph)
                    ? nextInt(generator, 3) == 0 : base.level >= glyphLossStart
                    && nextFloat(generator) * 10 < Math.pow(2, base.level - 4))) glyph = null;
            cursed = false;
        } else if (Artifact.class.isAssignableFrom(type)) {
            int level = LloydsBeacon.class.isAssignableFrom(type) && base.level == Artifact.levelCap(type)
                    ? base.level : base.level + 1;
            return new Equipment(level, cursed, base.quantity, base.strengthOffset, enchant, glyph);
        } else if (nextInt(generator, 3) == 0) cursed = false;
        return new Equipment(base.level + 1, cursed, base.quantity, base.strengthOffset, enchant, glyph);
    }

    /** Shared room recipe; only a fresh prize is passed to the construction adapter. */
    public static <T> T roomPrize(Class<?> room, Context context, Function<Class<? extends Item>, T> claim,
                                   Function<Drop, T> fresh, Generator.State state, java.util.Random generator) {
        boolean typed = room == LaboratoryRoom.class || room == LibraryRoom.class || room == RunestoneRoom.class;
        boolean equipment = room == PoolRoom.class || room == SentryRoom.class || room == TrapsRoom.class;
        boolean consumable = room == StudyRoom.class || room == RitualRoom.class;
        boolean catalystGold = room == TreasuryRoom.class || room == ToxicGasRoom.class;
        boolean suspiciousChest = room == SuspiciousChestRoom.class;
        boolean artillery = room == SecretArtilleryRoom.class;
        boolean blacksmith = room == BlacksmithRoom.class;
        boolean secretRunestone = room == SecretRunestoneRoom.class;
        boolean secretHoard = room == SecretHoardRoom.class;
        boolean grassyGrave = room == GrassyGraveRoom.class;
        boolean plants = room == PlantsRoom.class;
        boolean storage = room == StorageRoom.class || room == MagicalFireRoom.class;
        if (context == null || claim == null || fresh == null
                || !typed && !equipment && !consumable && !catalystGold && !suspiciousChest
                && !artillery && !blacksmith
                && !secretRunestone && !secretHoard && !grassyGrave && !plants && !storage) {
            throw new IllegalArgumentException("Unsupported room prize source or missing input");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (consumable) {
            if (nextInt(generator, 2) == 0) {
                T prize = claim.apply(null);
                if (prize != null) return prize;
            }
            Generator.Category category = nextInt(generator, 2) == 0
                    ? Generator.Category.POTION : Generator.Category.SCROLL;
            return fresh.apply(Generator.drawItem(category, state, context, false, generator));
        }
        Generator.Category category;
        if (catalystGold) {
            T prize = claim.apply(TrinketCatalyst.class);
            return prize != null ? prize : fresh.apply(randomItem(Gold.class, context, state, generator));
        }
        if (suspiciousChest) {
            T prize = claim.apply(null);
            return prize != null ? prize : fresh.apply(randomItem(Gold.class, context, state, generator));
        }
        if (artillery) return fresh.apply(Generator.drawItem(Generator.Category.MISSILE,
                state, context, true, generator));
        if (blacksmith) {
            Generator.Category[] categories = {Generator.Category.ARMOR, Generator.Category.WEAPON,
                    Generator.Category.MISSILE};
            return fresh.apply(Generator.drawItem(categories[nextInt(generator, categories.length)],
                    state, context, false, generator));
        }
        if (secretRunestone) return fresh.apply(Generator.drawItem(Generator.Category.STONE,
                state, context, true, generator));
        if (secretHoard) return fresh.apply(randomItem(Gold.class, context, state, generator));
        if (grassyGrave) return fresh.apply(Generator.drawItem(null, state, context, false, generator));
        if (plants) {
            Drop seed;
            do {
                seed = Generator.drawItem(Generator.Category.SEED, state, context, true, generator);
            } while (seed.type == Firebloom.Seed.class);
            return fresh.apply(seed);
        }
        if (typed) {
            T prize = claim.apply(TrinketCatalyst.class);
            if (prize == null) prize = claim.apply(room == LaboratoryRoom.class ? PotionOfStrength.class
                    : room == LibraryRoom.class ? Scroll.class
                    : Runestone.class);
            if (prize != null) return prize;
            category = room == LaboratoryRoom.class
                    ? nextInt(generator, 2) == 0 ? Generator.Category.POTION : Generator.Category.STONE
                    : room == LibraryRoom.class ? Generator.Category.SCROLL : Generator.Category.STONE;
        } else {
            int roll = nextInt(generator, room == SentryRoom.class ? 2 : 3);
            boolean usePending = room == PoolRoom.class || room == SentryRoom.class ? roll == 0 : roll != 0;
            if (usePending) {
                T prize = claim.apply(null);
                if (prize != null) return prize;
            }
            if (equipment) return fresh.apply(roomEquipment(room, context, state, generator));
            category = new Generator.Category[]{Generator.Category.POTION, Generator.Category.SCROLL,
                    Generator.Category.FOOD, Generator.Category.GOLD}[nextInt(generator, 4)];
        }
        return fresh.apply(Generator.drawItem(category, state, context, false, generator));
    }

    /** Fresh rewards only; selecting the soul blade stays at the source. */
    public static Drop roomEquipment(Class<?> room, Context context, Generator.State state,
                                     java.util.Random generator) {
        return roomEquipment(room, context, true, state, generator);
    }

    public static Drop roomEquipment(Class<?> room, Context context, boolean useDecks, Generator.State state,
                                     java.util.Random generator) {
        if (context == null) throw new IllegalArgumentException("Missing equipment generation context");
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (room == Statue.class || room == ArmoredStatue.class) {
            boolean armor = room == ArmoredStatue.class;
            // Statues use the current floor's tier; armor always draws from its normal deck.
            Drop original = Generator.drawItem(armor ? Generator.Category.ARMOR : Generator.Category.WEAPON,
                    state, context, !armor && !useDecks, generator);
            Equipment base = original.attributes;
            return new Drop(original, new Equipment(base.level, false, base.quantity, base.strengthOffset,
                    armor ? null : Weapon.Enchantment.randomClass(context.randomMode, context.seed, generator),
                    armor ? Armor.Glyph.randomClass(context.randomMode, context.seed, generator) : null),
                    false, context.randomMode);
        }
        boolean splitEquipment = room == SecretMazeRoom.class || room == TrapsRoom.class;
        boolean purified = room == PoolRoom.class || room == SentryRoom.class || splitEquipment;
        Generator.Category category;
        if (splitEquipment) {
            category = nextInt(generator, 2) == 0 ? Generator.Category.WEAPON : Generator.Category.ARMOR;
        } else if (purified) {
            int roll = nextInt(generator, 5);
            category = roll < 2 ? Generator.Category.WEAPON
                    : roll == 2 ? Generator.Category.MISSILE : Generator.Category.ARMOR;
        } else if (room == CryptRoom.class) {
            category = Generator.Category.ARMOR;
        } else if (room == SacrificeRoom.class) {
            category = Generator.Category.WEAPON;
        } else {
            throw new IllegalArgumentException("Unsupported equipment reward source");
        }
        Class<?> type = Generator.drawEquipmentClass(category, state, context.depth / 5 + 1,
                context.depth, context.branch, context.randomMode, room == SecretMazeRoom.class, generator);
        Drop original = new Drop(type, context, generator, null);
        Equipment base = original.attributes;
        Class<? extends Weapon.Enchantment> enchantment = base.enchantment;
        Class<? extends Armor.Glyph> glyph = base.glyph;
        boolean curseEnchant = Arrays.asList(Weapon.Enchantment.curses).contains(enchantment);
        boolean curseGlyph = Arrays.asList(Armor.Glyph.curses).contains(glyph);
        boolean upgraded;
        if (purified) {
            if (curseEnchant) enchantment = null;
            if (curseGlyph) glyph = null;
            upgraded = nextInt(generator, 3) == 0;
        } else {
            // Reward levels follow the unmodified roll, not parchment's effect threshold.
            upgraded = !(context.generationVersion >= SEPARATE_ITEM_RANDOM_VERSION ? base.baselineCursed : base.cursed);
            // Draw even when unused, matching parchment scrap's layout-independent curse roll.
            if (category == Generator.Category.ARMOR) {
                Class<? extends Armor.Glyph> curse = Armor.Glyph.randomClass(
                        context.randomMode, context.seed, generator, 3);
                if (upgraded) {
                    if (curseGlyph && context.generationVersion < SEPARATE_ITEM_RANDOM_VERSION) nextInt(generator, 3);
                    if (glyph == null || curseGlyph) glyph = curse;
                }
            } else {
                Class<? extends Weapon.Enchantment> curse = Weapon.Enchantment.randomClass(
                        context.randomMode, context.seed, generator, 3);
                if (upgraded) {
                    if (curseEnchant && context.generationVersion < SEPARATE_ITEM_RANDOM_VERSION) nextInt(generator, 3);
                    if (enchantment == null || curseEnchant) enchantment = curse;
                }
            }
        }
        // Fresh equipment is at most +2, so this free upgrade cannot erase a good effect.
        return new Drop(original, new Equipment(base.level + (upgraded ? 1 : 0), !purified,
                null, base.strengthOffset, enchantment, glyph), upgraded);
    }

    /** A description-only stock: creating or claiming candidates never instantiates an item. */
    public static VaultStock<Drop> vaultStock(Context context, Set<Class<? extends Item>> generated,
                                             Generator.State state, java.util.Random generator) {
        if (state == null || generator == null) throw new IllegalArgumentException("Local vault stock needs a deck and random source");
        return new VaultStock<>(context, generated, state, generator, new Drop[4][],
                drop -> drop, drop -> new Drop(drop, drop.sourceId, drop.quantity, true));
    }

    /** The same stock rules, with entity creation and identification at the live boundary. */
    public static VaultStock<Item> vaultStock(Context context, Set<Class<? extends Item>> generated) {
        return new VaultStock<>(context, generated, null, null, new Item[4][],
                Drop::create, item -> claimVaultEquipment(item, context.randomMode));
    }

    private static Item claimVaultEquipment(Item item, boolean randomMode) {
        item.cursed = false;
        if (item instanceof Ring) {
            item.levelKnown = item.cursedKnown = true;
        } else if (item instanceof Wand && randomMode) {
            item.levelKnown = item.cursedKnown = true;
            ((Wand) item).curChargeKnown = true;
        } else item.identify(false);
        return item;
    }

    /** Owns the vault's shared rotations and depleted pools, not its rooms or map. */
    public static final class VaultStock<T> {
        private final Context context;
        private final Generator.State state;
        private final java.util.Random generator;
        private final java.util.function.Function<Drop, T> materialize;
        private final java.util.function.UnaryOperator<T> claim;
        private final Set<Class<? extends Item>> generatedClasses;
        private T[][] equipmentLoot;
        private final ArrayList<ArrayList<T>> consumableLoot = new ArrayList<>();
        private int higherTierIdx, lowerTierIdx;

        private VaultStock(Context context, Set<Class<? extends Item>> generated, Generator.State state,
                           java.util.Random generator, T[][] equipment,
                           java.util.function.Function<Drop, T> materialize, java.util.function.UnaryOperator<T> claim) {
            if (context == null || generated == null) throw new IllegalArgumentException("Missing vault context or exclusions");
            this.context = context; this.generatedClasses = generated; this.state = state; this.generator = generator;
            equipmentLoot = equipment; this.materialize = materialize; this.claim = claim;
        }

        public void setupEquipment() {
            for (int tier = 0; tier < 4; tier++) {
                if (equipmentLoot[tier] == null || Arrays.stream(equipmentLoot[tier]).allMatch(value -> value == null)) {
                    setupEquipmentAtTier(tier);
                }
            }
        }

        public void setupEquipmentAtTier(int tier) {
            checkTier(tier);
            List<Drop> drops = vaultEquipment(context, tier, generatedClasses, state, generator);
            // Preserve the concrete array component type without creating candidate entities in a pure stock.
            @SuppressWarnings("unchecked") T[] pool = (T[]) java.lang.reflect.Array.newInstance(
                    equipmentLoot.getClass().getComponentType().getComponentType(), drops.size());
            for (int i = 0; i < pool.length; i++) pool[i] = materialize.apply(drops.get(i));
            equipmentLoot[tier] = pool;
        }

        public T takeEquipment(int tier) {
            checkTier(tier);
            setupEquipment();
            T[] pool = equipmentLoot[tier];
            int index = tier >= 2 ? higherTierIdx : lowerTierIdx;
            int next = index >= pool.length ? 0 : index + 1;
            if (index >= pool.length) index = 0;
            if (tier >= 2) higherTierIdx = next; else lowerTierIdx = next;
            while (pool[index] == null) index = (index + 1) % pool.length;
            T result = pool[index]; pool[index] = null;
            return claim.apply(result);
        }

        public void setupConsumables() {
            if (consumableLoot.isEmpty()) for (int tier = 0; tier < 4; tier++) consumableLoot.add(new ArrayList<>());
            for (int tier = 0; tier < 4; tier++) if (consumableLoot.get(tier).isEmpty()) {
                for (Drop drop : vaultConsumables(context, tier, generator)) consumableLoot.get(tier).add(materialize.apply(drop));
            }
        }

        public T takeConsumable(int tier) {
            checkTier(tier);
            if (consumableLoot.isEmpty() || consumableLoot.get(tier).isEmpty()) setupConsumables();
            return consumableLoot.get(tier).remove(0);
        }

        public List<T> startingItems(int challenges) {
            List<T> result = new ArrayList<>();
            for (int i = 0; i < 4; i++) result.add(takeEquipment(0));
            result.add(materialize.apply(new Drop(Dart.class, context, MissileWeapon.defaultQuantity(Dart.class), false)));
            for (int i = 0; i < 5; i++) result.add(takeConsumable(0));
            for (int i = 0; i < 3; i++) {
                Drop food = Generator.drawItem(Generator.Category.FOOD, state, context, true, generator);
                Class<? extends Item> type = spawnType(food.type, challenges, generator);
                result.add(materialize.apply(type == food.type ? food : fixed(type, context)));
            }
            return Collections.unmodifiableList(result);
        }

        public List<T> remainingItems() {
            List<T> result = new ArrayList<>();
            for (T[] pool : equipmentLoot) if (pool != null) for (T value : pool) if (value != null) result.add(value);
            for (List<T> pool : consumableLoot) result.addAll(pool);
            return Collections.unmodifiableList(result);
        }

        /** Restore pool structure only; the owner preserves entity mutations and any shared deck separately. */
        public Runnable preserve() {
            T[][] equipment = equipmentLoot.clone();
            for (int i = 0; i < equipment.length; i++) if (equipment[i] != null) equipment[i] = equipment[i].clone();
            List<List<T>> consumables = new ArrayList<>();
            for (List<T> pool : consumableLoot) consumables.add(new ArrayList<>(pool));
            Set<Class<? extends Item>> generated = new HashSet<>(generatedClasses);
            int higher = higherTierIdx, lower = lowerTierIdx;
            return () -> {
                equipmentLoot = equipment.clone();
                for (int i = 0; i < equipment.length; i++) if (equipment[i] != null) equipmentLoot[i] = equipment[i].clone();
                consumableLoot.clear();
                for (List<T> pool : consumables) consumableLoot.add(new ArrayList<>(pool));
                generatedClasses.clear(); generatedClasses.addAll(generated);
                higherTierIdx = higher; lowerTierIdx = lower;
            };
        }

        private static void checkTier(int tier) {
            if (tier < 0 || tier > 3) throw new IllegalArgumentException("Invalid vault tier: " + tier);
        }
    }

    /** One vault-owned equipment batch; the caller owns cross-tier type exclusions. */
    public static List<Drop> vaultEquipment(Context context, int tier, Set<Class<? extends Item>> generated,
                                             Generator.State state, java.util.Random generator) {
        if (context == null || generated == null || tier < 0 || tier > 3) {
            throw new IllegalArgumentException("Invalid vault equipment inputs");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        List<Drop> result = new ArrayList<>();
        for (int slot = 0; slot < 6; slot++) {
            Drop drop;
            if (slot == 3) {
                drop = fixed(tier == 0 ? LeatherArmor.class : tier == 1 ? MailArmor.class
                        : tier == 2 ? ScaleArmor.class : PlateArmor.class, context);
            } else {
                Generator.Category category = slot == 0 ? Generator.wepTiers[Math.max(1, tier)]
                        : slot == 1 ? Generator.wepTiers[tier + 1]
                        : slot == 2 ? Generator.misTiers[tier + 1]
                        : slot == 4 ? Generator.Category.WAND : Generator.Category.RING;
                boolean unique = slot == 0 ? tier > 1 : slot == 1 ? tier > 0 : true;
                drop = allowedVaultEquipment(category, unique, generated, context, state, generator);
            }
            generated.add(drop.type);
            Equipment base = drop.attributes == null ? new Equipment(0, false, null, null, null, null) : drop.attributes;
            Class<? extends Weapon.Enchantment> enchant = base.enchantment;
            Class<? extends Armor.Glyph> glyph = base.glyph;
            if (slot < 3) {
                if (nextInt(generator, 3) >= tier) enchant = null;
                else {
                    enchant = Weapon.Enchantment.randomClass(context.randomMode, context.seed, generator, enchant);
                    if (context.rareBoost && nextInt(generator, 5) == 1) {
                        enchant = Weapon.Enchantment.randomClass(context.randomMode, context.seed, generator, 2, enchant);
                    }
                }
            } else if (slot == 3) {
                if (nextInt(generator, 3) >= tier) glyph = null;
                else {
                    glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator, glyph);
                    if (context.rareBoost && nextInt(generator, 5) == 1) {
                        glyph = Armor.Glyph.randomClass(context.randomMode, context.seed, generator, 2, glyph);
                    }
                }
            }
            int level = slot == 0 && tier > 0 ? tier + 1 : tier;
            result.add(new Drop(drop, new Equipment(level, base.cursed, base.quantity, base.strengthOffset, enchant, glyph),
                    base, false));
        }
        return Collections.unmodifiableList(result);
    }

    private static Drop allowedVaultEquipment(Generator.Category category, boolean unique,
            Set<Class<? extends Item>> generated, Context context, Generator.State state, java.util.Random generator) {
        java.util.function.Predicate<Class<?>> banned = category == Generator.Category.WAND
                ? type -> WandOfRegrowth.class.isAssignableFrom(type) || WandOfTransfusion.class.isAssignableFrom(type)
                        || WandOfCorruption.class.isAssignableFrom(type)
                : category == Generator.Category.RING
                ? type -> RingOfWealth.class.isAssignableFrom(type) || RingOfMight.class.isAssignableFrom(type)
                        || RingOfForce.class.isAssignableFrom(type)
                : type -> false;
        for (int attempt = 0; attempt < 64; attempt++) {
            Drop drop = Generator.drawItem(category, state, context, true, generator);
            if (!banned.test(drop.type) && (!unique || !generated.contains(drop.type))) return drop;
        }
        List<Class<? extends Item>> allowed = new ArrayList<>(), unused = new ArrayList<>();
        for (Class<?> type : category.classes) {
            if (!banned.test(type)) {
                allowed.add(type.asSubclass(Item.class));
                if (!generated.contains(type)) unused.add(type.asSubclass(Item.class));
            }
        }
        List<Class<? extends Item>> candidates = unique && !unused.isEmpty() ? unused : allowed;
        if (candidates.isEmpty()) throw new IllegalStateException("No allowed vault equipment: " + category);
        return randomItem(candidates.get(nextInt(generator, candidates.size())), context, state, generator);
    }

    /** Fixed consumable choices do not draw from or convert any category deck. */
    public static List<Drop> vaultConsumables(Context context, int tier, java.util.Random generator) {
        if (context == null || tier < 0 || tier > 3) throw new IllegalArgumentException("Invalid vault consumable inputs");
        Class<?>[][] choices;
        switch (tier) {
            case 0:
                choices = new Class<?>[][]{{PotionOfFrost.class, PotionOfLevitation.class},
                        {Mageroyal.Seed.class, Icecap.Seed.class, Stormvine.Seed.class},
                        {ScrollOfMirrorImage.class, ScrollOfTeleportation.class},
                        {StoneOfFlock.class, StoneOfShock.class, StoneOfFear.class}};
                break;
            case 1:
                choices = new Class<?>[][]{{PotionOfToxicGas.class, PotionOfParalyticGas.class},
                        {Firebloom.Seed.class, Sorrowmoss.Seed.class, Blindweed.Seed.class},
                        {ScrollOfRecharging.class, ScrollOfTerror.class},
                        {StoneOfDeepSleep.class, StoneOfClairvoyance.class, StoneOfAggression.class}};
                break;
            case 2:
                choices = new Class<?>[][]{{PotionOfMindVision.class, PotionOfLiquidFlame.class},
                        {Swiftthistle.Seed.class, Sungrass.Seed.class},
                        {ScrollOfLullaby.class, ScrollOfMagicMapping.class}, {StoneOfBlast.class, StoneOfBlink.class}};
                break;
            default:
                choices = new Class<?>[][]{{PotionOfExperience.class, PotionOfInvisibility.class},
                        {Earthroot.Seed.class, Starflower.Seed.class}, {ScrollOfRetribution.class, ScrollOfTransmutation.class},
                        {StoneOfEnchantment.class, StoneOfAugmentation.class}};
                break;
        }
        List<Drop> result = new ArrayList<>();
        for (Class<?>[] types : choices) result.add(fixed(types[nextInt(generator, types.length)].asSubclass(Item.class), context));
        if (tier == 3) result.add(fixed(PotionOfHealing.class, context));
        if (generator == null) Random.shuffle(result);
        else Collections.shuffle(result, generator);
        if (tier < 3) result.add(0, fixed(PotionOfHealing.class, context));
        return Collections.unmodifiableList(result);
    }

    /** Whole prize batches only; fixed room extras and placement stay at the source. */
    public static <T> List<T> roomRewards(Class<?> room, Context context,
                                          Function<Class<? extends Item>, T> claim, Function<Drop, T> fresh,
                                          Generator.State state, java.util.Random generator) {
        if (context == null || claim == null || fresh == null
                || room != ArmoryRoom.class && room != RunestoneRoom.class
                && room != LibraryRoom.class && room != LaboratoryRoom.class
                && room != StorageRoom.class && room != MagicalFireRoom.class) {
            throw new IllegalArgumentException("Unsupported room prize batch or missing input");
        }
        if (state == null || generator == null) {
            throw new IllegalArgumentException("Both a local deck and random source are required");
        }
        List<T> result = new ArrayList<>();
        if (room == StorageRoom.class || room == MagicalFireRoom.class) {
            boolean honeyPot = nextInt(generator, 2) == 0;
            int count = 3 + nextInt(generator, 2);
            for (int i = 0; i < count; i++) {
                result.add(honeyPot && i == 0
                        ? fresh.apply(fixed(Honeypot.class, context))
                        : roomPrize(room, context, claim, fresh, state, generator));
            }
            return Collections.unmodifiableList(result);
        }
        if (room == ArmoryRoom.class) {
            int count = 2 + nextInt(generator, 2);
            float[] categories = {1, 1, 1, 1};
            for (int i = 0; i < count; i++) {
                result.add(fresh.apply(armoryReward(context, categories, state, generator)));
            }
            T catalyst = claim.apply(TrinketCatalyst.class);
            if (catalyst != null) result.add(catalyst);
        } else {
            int count = room == RunestoneRoom.class ? Random.NormalIntRange(2, 3, generator)
                    : room == LibraryRoom.class ? Random.NormalIntRange(1, 3, generator)
                    : Random.NormalIntRange(1, 2, generator);
            for (int i = 0; i < count; i++) {
                if (room == LibraryRoom.class && i == 0) {
                    result.add(fresh.apply(fixed(nextInt(generator, 2) == 0
                            ? ScrollOfIdentify.class : ScrollOfRemoveCurse.class, context)));
                } else result.add(roomPrize(room, context, claim, fresh, state, generator));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Contiguous fresh reward draws only; positions, keys and pending prizes stay at the room. */
    public static List<Drop> roomRewards(Class<?> room, Context context, int challenges,
                                         Generator.State state, java.util.Random generator) {
        if (context == null || room != PitRoom.class && room != MassGraveRoom.class
                && room != SecretSummoningRoom.class && room != SecretChestChasmRoom.class
                && room != LaboratoryRoom.class) {
            throw new IllegalArgumentException("Unsupported room reward source or missing context");
        }
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        List<Drop> result = new ArrayList<>();
        if (room == PitRoom.class) {
            Drop main;
            do {
                int roll = nextInt(generator, 3);
                Generator.Category category;
                if (roll == 0) category = Generator.Category.RING;
                else if (roll == 1) category = Generator.Category.ARTIFACT;
                else {
                    int equipment = nextInt(generator, 5);
                    category = equipment < 2 ? Generator.Category.WEAPON
                            : equipment == 2 ? Generator.Category.MISSILE : Generator.Category.ARMOR;
                }
                main = Generator.drawItem(category, state, context, false, generator);
            } while (main == null || Challenges.isItemBlocked(main.type, challenges));
            result.add(main);
            int count = 1 + nextInt(generator, 2);
            for (int i = 0; i < count; i++) {
                int category = nextInt(generator, 4);
                result.add(Generator.drawItem(category == 0 ? Generator.Category.POTION
                        : category == 1 ? Generator.Category.SCROLL
                        : category == 2 ? Generator.Category.FOOD : Generator.Category.GOLD,
                        state, context, false, generator));
            }
        } else if (room == LaboratoryRoom.class) {
            // The tower calls this supplement only when no non-strength potion remains in the room.
            Drop potion;
            do {
                potion = Generator.drawItem(Generator.Category.POTION, state, context, true, generator);
            } while (PotionOfStrength.class.isAssignableFrom(potion.type));
            result.add(potion);
        } else if (room == MassGraveRoom.class) {
            result.add(fixed(CorpseDust.class, context));
            result.add(fixed(Gold.class, context));
            result.add(fixed(Gold.class, context));
            // Optional coins are constructed, not randomized, in the original room.
            if (nextFloat(generator) <= 0.3f) result.add(fixed(Gold.class, context));
            if (nextFloat(generator) <= 0.3f) result.add(fixed(Gold.class, context));
            if (nextFloat(generator) <= 0.6f) result.add(Generator.drawItem(null, state, context, false, generator));
            if (nextFloat(generator) <= 0.3f) {
                result.add(Generator.drawItem(Generator.Category.ARMOR, state, context, false, generator));
            }
        } else {
            boolean defaults = room == SecretChestChasmRoom.class;
            for (int i = 0; i < (defaults ? 4 : 1); i++) {
                result.add(Generator.drawItem(null, state, context, defaults, generator));
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** One room-owned exclusion pool; placement may draw between successive rewards. */
    public static Drop armoryReward(Context context, float[] categories, Generator.State state,
                                     java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (categories == null || categories.length != 4) throw new IllegalArgumentException("Invalid armory categories");
        int index = Random.chances(categories, generator);
        if (index < 0) throw new IllegalArgumentException("Armory categories exhausted");
        categories[index] = 0;
        if (index == 0) return new Drop(Bomb.randomType(generator), context, 1, false);
        Generator.Category category = index == 1 ? Generator.Category.WEAPON
                : index == 2 ? Generator.Category.ARMOR : Generator.Category.MISSILE;
        return Generator.drawItem(category, state, context, false, generator);
    }

    /** The category order belongs to the room, including when the same room is painted again. */
    public static List<Drop> crystalVault(Context context, int challenges, List<Generator.Category> categories,
                                          Generator.State state, java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (categories == null || categories.size() != 3 || !categories.contains(Generator.Category.WAND)
                || !categories.contains(Generator.Category.RING) || !categories.contains(Generator.Category.ARTIFACT)) {
            throw new IllegalArgumentException("Invalid crystal vault categories");
        }
        if (generator == null) Random.shuffle(categories);
        else Collections.shuffle(categories, generator);
        List<Drop> result = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            Generator.Category category = categories.remove(0);
            categories.add(category);
            Drop drop;
            do {
                drop = Generator.drawItem(category, state, context, false, generator);
            } while (drop == null || Challenges.isItemBlocked(drop.type, challenges));
            result.add(drop);
        }
        return Collections.unmodifiableList(result);
    }

    /** The room rolls its reward count before interleaving reward and placement draws. */
    public static int crystalChoiceCount(java.util.Random generator) {
        return 3 + (int) (nextFloat(generator) + nextFloat(generator));
    }

    /** Draws one reward at the same point where the room places that reward. */
    public static Drop crystalChoiceReward(Context context, boolean hidden, Generator.State state,
                                           java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        if (context == null) throw new IllegalArgumentException("A context is required");
        Generator.Category category = hidden
                ? new Generator.Category[]{Generator.Category.WAND, Generator.Category.RING,
                Generator.Category.ARTIFACT}[nextInt(generator, 3)]
                : nextInt(generator, 2) == 0 ? Generator.Category.POTION : Generator.Category.SCROLL;
        return Generator.drawItem(category, state, context, false, generator);
    }

    /** Plans the consumable rewards and hidden equipment of the crystal choice room. */
    public static List<Drop> crystalChoice(Context context, Generator.State state,
                                           java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        ArrayList<Drop> result = new ArrayList<>();
        int consumables = crystalChoiceCount(generator);
        for (int i = 0; i < consumables; i++) {
            result.add(crystalChoiceReward(context, false, state, generator));
        }
        result.add(crystalChoiceReward(context, true, state, generator));
        return Collections.unmodifiableList(result);
    }

    public static List<Drop> naturalItems(long floorSeed, boolean largeFloor,
                                          Generator.State state, Context context) {
        return naturalItems(Random.seeded(floorSeed ^ 0x4E41545552414C31L), largeFloor, state, context);
    }

    public static List<Drop> naturalItems(java.util.Random itemRandom, boolean largeFloor,
                                          Generator.State state, Context context) {
        if (itemRandom == null || state == null || context == null) {
            throw new IllegalArgumentException("An item source, deck and context are required");
        }
        ArrayList<Drop> result = new ArrayList<>();
        long[] slots = naturalItemSeeds(itemRandom, largeFloor);
        for (int slot = 0; slot < slots.length; slot++) {
            result.add(new Drop(state.nextItem(null, context, Random.seeded(slots[slot])),
                    sourceId(context, "natural", slot)));
        }
        return Collections.unmodifiableList(result);
    }

    /**
     * Plans the six rewards of a crystal path before the room chooses their positions.
     * Duplicate checking follows regular/exotic identity; rejected draws are handed
     * back to the existing undo rule only after all rewards have been selected.
     */
    public static List<Drop> crystalPath(Context context, Generator.State state,
                                         java.util.Random generator) {
        if ((state == null) != (generator == null)) {
            throw new IllegalArgumentException("Supply both a local deck and random source, or neither");
        }
        ArrayList<Drop> potions = new ArrayList<>();
        ArrayList<Drop> scrolls = new ArrayList<>();
        ArrayList<Class<?>> duplicates = new ArrayList<>();
        if (nextInt(generator, 2) == 0) {
            potions.add(unique(Generator.Category.POTION, potions, duplicates, context, state, generator));
            scrolls.add(fixed(nextFloat(generator) < context.exoticChance
                    ? ScrollOfUpTier.class : ScrollOfTransmutation.class, context).withExoticConversion());
        } else {
            potions.add(fixed(nextFloat(generator) < context.exoticChance
                    ? PotionOfDivineInspiration.class : PotionOfExperience.class, context).withExoticConversion());
            scrolls.add(unique(Generator.Category.SCROLL, scrolls, duplicates, context, state, generator));
        }
        potions.add(unique(Generator.Category.POTION, potions, duplicates, context, state, generator));
        scrolls.add(unique(Generator.Category.SCROLL, scrolls, duplicates, context, state, generator));
        potions.add(unique(Generator.Category.POTION, potions, duplicates, context, state, generator));
        scrolls.add(unique(Generator.Category.SCROLL, scrolls, duplicates, context, state, generator));
        for (Class<?> type : duplicates) Generator.undoDrop(type, state);
        sortByRarity(potions, Generator.Category.POTION, state);
        sortByRarity(scrolls, Generator.Category.SCROLL, state);
        ArrayList<Drop> result = new ArrayList<>(6);
        for (int i = 0; i < 3; i++) {
            result.add(potions.get(i));
            result.add(scrolls.get(i));
        }
        return Collections.unmodifiableList(result);
    }

    static Drop fixed(Class<? extends Item> type, Context context) {
        return new Drop(type, context, 1, false);
    }

    private static Drop unique(Generator.Category category, List<Drop> items, List<Class<?>> duplicates, Context context,
                               Generator.State state, java.util.Random generator) {
        while (true) {
            Drop candidate = Generator.drawItem(category, state, context, false, generator);
            Class<?> candidateType = regularType(candidate.type);
            boolean duplicate = false;
            for (Drop existing : items) {
                if (regularType(existing.type) == candidateType) {
                    duplicate = true;
                    break;
                }
            }
            if (!duplicate) return candidate;
            duplicates.add(candidateType);
        }
    }

    private static Class<?> regularType(Class<?> type) {
        Class<?> regular = ExoticPotion.exoToReg.get(type);
        if (regular == null) regular = ExoticScroll.exoToReg.get(type);
        return regular == null ? type : regular;
    }

    private static void sortByRarity(List<Drop> items, Generator.Category category, Generator.State state) {
        float[] weights = Generator.defaultWeights(category, state);
        Collections.sort(items, (left, right) -> Integer.compare(rarity(category, weights, regularType(right.type)),
                rarity(category, weights, regularType(left.type))));
    }

    private static int rarity(Generator.Category category, float[] weights, Class<?> type) {
        for (int i = 0; i < category.classes.length; i++) {
            if (category.classes[i] == type) return (int) weights[i];
        }
        return 0;
    }

    /** The depth is already scaled by the caller; null means no gold ingot is held. */
    public static int goldQuantity(int scalingDepth, Integer ingotLevel, java.util.Random generator) {
        int min = 30 + scalingDepth * 10;
        int max = 60 + scalingDepth * 20;
        int bound = max - min + 1;
        int quantity = min + (bound > 0 ? nextInt(generator, bound) : 0);
        if (ingotLevel != null) {
            quantity -= (int) ((0.075 + ingotLevel) * 0.075f * quantity);
        }
        return quantity;
    }

    /**
     * Returns the natural level used by an equipment generator. A null
     * generator deliberately uses the game's current RNG stack; a supplied
     * generator makes the same rule usable by seed queries without touching
     * game state. The first denominator is 3 for rings and wands, and 4 for
     * weapons, armor, and missiles.
     */
    public static int randomEquipmentLevel(boolean randomMode, int firstDenominator,
                                           java.util.Random generator) {
        if (randomMode) {
            int result = Random.chances(new float[]{75, 20, 4, 1}, generator);
            return Math.max(0, result);
        }
        int result = 0;
        int first = generator == null ? Random.Int(firstDenominator) : generator.nextInt(firstDenominator);
        if (first == 0) {
            result++;
            int second = generator == null ? Random.Int(5) : generator.nextInt(5);
            if (second == 0) result++;
        }
        return result;
    }

    /** Result of the equipment attributes that are independent of item identity. */
    public static final class Equipment {
        public final int level;
        public final boolean cursed;
        private final boolean baselineCursed;
        public final Integer quantity;
        public final Integer strengthOffset;
        public final Class<? extends Weapon.Enchantment> enchantment;
        public final Class<? extends Armor.Glyph> glyph;

        private Equipment(int level, boolean cursed, Integer quantity, Integer strengthOffset,
                          Class<? extends Weapon.Enchantment> enchantment,
                          Class<? extends Armor.Glyph> glyph) {
            this(level, cursed, quantity, strengthOffset, enchantment, glyph, cursed);
        }

        private Equipment(int level, boolean cursed, Integer quantity, Integer strengthOffset,
                          Class<? extends Weapon.Enchantment> enchantment,
                          Class<? extends Armor.Glyph> glyph, boolean baselineCursed) {
            this.level = level;
            this.cursed = cursed;
            this.baselineCursed = baselineCursed;
            this.quantity = quantity;
            this.strengthOffset = strengthOffset;
            this.enchantment = enchantment;
            this.glyph = glyph;
        }

        /** Shared finalization for fresh planned drops and the existing random() entry points. */
        public Item applyTo(Item item) {
            return applyTo(item, true);
        }

        private Item applyTo(Item item, boolean applyEffects) {
            if (!(item instanceof Artifact)) item.level(level);
            if (quantity != null) item.quantity(quantity);
            if (item instanceof Weapon) {
                Weapon weapon = (Weapon) item;
                if (strengthOffset != null) weapon.randomModeSTRReqOffset = strengthOffset;
                if (applyEffects && enchantment != null) weapon.enchant(Reflection.newInstance(enchantment));
            } else if (item instanceof Armor) {
                Armor armor = (Armor) item;
                if (strengthOffset != null) armor.randomModeSTRReqOffset = strengthOffset;
                if (applyEffects && glyph != null) armor.inscribe(Reflection.newInstance(glyph));
            } else if (item instanceof Wand) {
                Wand wand = (Wand) item;
                wand.curCharges += level;
            }
            if (cursed) item.cursed = true;
            return item;
        }
    }

    /**
     * Computes the shared equipment roll. A null generator uses the ordinary
     * random stack, while a supplied generator is completely local to the
     * result and does not read hero, level, or dungeon state.
     */
    @SuppressWarnings("unchecked")
    public static Equipment equipment(Generator.Category category, boolean randomMode, long seed,
                                      java.util.Random generator, float curseMultiplier,
                                      float enchantMultiplier, boolean rareBoost,
                                      Class<?> previousEffect) {
        if (category == Generator.Category.ARTIFACT) {
            return new Equipment(0, nextFloat(generator) < 0.3f, null, null, null, null);
        }
        int firstDenominator = category == Generator.Category.RING
                || category == Generator.Category.WAND ? 3 : 4;
        boolean randomLevel = randomMode && (category == Generator.Category.RING
                || category == Generator.Category.WAND);
        int level = randomEquipmentLevel(randomLevel, firstDenominator, generator);
        Integer strengthOffset = null;
        if (randomMode && (category == Generator.Category.WEAPON
                || category == Generator.Category.ARMOR)) {
            strengthOffset = nextInt(generator, 4) - 2;
        }
        Integer quantity = null;
        if (randomMode && category == Generator.Category.MISSILE) {
            quantity = Random.chances(new float[]{5, 20, 75}, generator) + 1;
        }

        boolean cursed = false;
        boolean baselineCursed = false;
        Class<? extends Weapon.Enchantment> enchantment = null;
        Class<? extends Armor.Glyph> glyph = null;
        if (category == Generator.Category.RING || category == Generator.Category.WAND) {
            cursed = nextFloat(generator) < 0.3f;
            baselineCursed = cursed;
        } else if (category == Generator.Category.WEAPON || category == Generator.Category.ARMOR
                || category == Generator.Category.MISSILE) {
            boolean pushed = generator == null;
            if (pushed) Random.pushGenerator(Random.Long());
            java.util.Random effectGenerator = pushed ? null : Random.seeded(generator.nextLong());
            try {
                float effectRoll = nextFloat(effectGenerator);
                baselineCursed = effectRoll < 0.3f;
                if (effectRoll < 0.3f * curseMultiplier) {
                    cursed = true;
                    if (category == Generator.Category.ARMOR) {
                        glyph = Armor.Glyph.randomClass(randomMode, seed, effectGenerator, 3);
                    } else {
                        enchantment = Weapon.Enchantment.randomClass(randomMode, seed,
                                effectGenerator, 3);
                    }
                } else if (effectRoll >= 1f - (category == Generator.Category.ARMOR
                        ? 0.15f * enchantMultiplier : 0.1f * enchantMultiplier)) {
                    if (category == Generator.Category.ARMOR) {
                        Class<? extends Armor.Glyph> selected;
                        if (previousEffect == null) {
                            selected = Armor.Glyph.randomClass(randomMode, seed, effectGenerator);
                        } else {
                            selected = Armor.Glyph.randomClass(randomMode, seed, effectGenerator,
                                    (Class<? extends Armor.Glyph>) previousEffect);
                        }
                        if (rareBoost && nextInt(effectGenerator, 5) == 1) {
                            selected = Armor.Glyph.randomClass(randomMode, seed, effectGenerator, 2, selected);
                        }
                        glyph = selected;
                    } else {
                        Class<? extends Weapon.Enchantment> selected;
                        if (previousEffect == null) {
                            selected = Weapon.Enchantment.randomClass(randomMode, seed, effectGenerator);
                        } else {
                            selected = Weapon.Enchantment.randomClass(randomMode, seed, effectGenerator,
                                    (Class<? extends Weapon.Enchantment>) previousEffect);
                        }
                        if (rareBoost && nextInt(effectGenerator, 5) == 1) {
                            selected = Weapon.Enchantment.randomClass(randomMode, seed, effectGenerator, 2, selected);
                        }
                        enchantment = selected;
                    }
                }
            } finally {
                if (pushed) Random.popGenerator();
            }
        }
        return new Equipment(level, cursed, quantity, strengthOffset, enchantment, glyph, baselineCursed);
    }

    private static int nextInt(java.util.Random generator, int bound) {
        return generator == null ? Random.Int(bound) : generator.nextInt(bound);
    }

    private static float nextFloat(java.util.Random generator) {
        return generator == null ? Random.Float() : generator.nextFloat();
    }

    public static GenerationPlan supplies(long seed, int depth, int branch, int challenges) {
        EnumSet<Supply> result = EnumSet.noneOf(Supply.class);
        if (branch != 0 || depth < 1 || depth > 25 || depth % 5 == 0)
            return new GenerationPlan(result, false);
        int region = depth / 5;
        int floor = depth % 5;
        result.add(Supply.METAMORPHOSIS);
        java.util.Random strength = random(seed, 0x535452454E475448L, region);
        int firstStrength = 1 + strength.nextInt(2);
        int secondStrength = 3 + strength.nextInt(2);
        if (floor == firstStrength || floor == secondStrength) result.add(Supply.STRENGTH);
        int omittedUpgrade = 1 + random(seed, 0x55504752414445L, region).nextInt(4);
        if (floor != omittedUpgrade) result.add(Supply.UPGRADE);
        if (floor == 1 + random(seed, 0x5354594C5553L, region).nextInt(4)) result.add(Supply.STYLUS);
        int stoneFloor = 6 + random(seed, 0x454E434853544FL, 0).nextInt(8);
        if (stoneFloor >= 10) stoneFloor++;
        if (depth == stoneFloor) result.add(Supply.ENCHANTMENT);
        if (depth == 1 + random(seed, 0x494E54554954494FL, 0).nextInt(3)) result.add(Supply.INTUITION);
        if (depth == 1 + random(seed, 0x434154414C595354L, 0).nextInt(3)) result.add(Supply.CATALYST);
        int upgradeOrdinal = 3 * region + floor - (floor > omittedUpgrade ? 1 : 0);
        boolean suppressed = (challenges & Challenges.NO_SCROLLS) != 0 && upgradeOrdinal % 2 == 0;
        return new GenerationPlan(result, suppressed);
    }

    private static java.util.Random random(long seed, long domain, int region) {
        long mixed = seed ^ domain ^ (0x9E3779B97F4A7C15L * (region + 1L));
        mixed = (mixed ^ (mixed >>> 30)) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ (mixed >>> 27)) * 0x94D049BB133111EBL;
        return new java.util.Random(mixed ^ (mixed >>> 31));
    }
}
