package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.ChargrilledMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.SoulBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlantsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StudyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;
import com.shatteredpixel.shatteredpixeldungeon.plants.BlandfruitBush;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** New-run content recipes, independent of room instances, dimensions and layout RNG. */
public final class ContentRewards {
    private ContentRewards() { }

    private enum Capability {
        RECIPE_AND_DELIVERY(true, true), DELIVERY_ONLY(false, true);

        final boolean recipe, delivery;

        Capability(boolean recipe, boolean delivery) {
            this.recipe = recipe;
            this.delivery = delivery;
        }
    }

    private static final Map<Class<?>, Capability> CAPABILITIES;
    static {
        Map<Class<?>, Capability> capabilities = new LinkedHashMap<>();
        capabilities.put(StudyRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RitualRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RingRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(PlantsRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(GrassyGraveRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SuspiciousChestRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(ArmoryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(CryptRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(LaboratoryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(LibraryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(StorageRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RunestoneRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(TreasuryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(GardenRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(MagicWellRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(TrapsRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(CrystalChoiceRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(CrystalVaultRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(CrystalPathRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(ToxicGasRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(MagicalFireRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(PitRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SentryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(PoolRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(StatueRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SacrificeRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretHoneypotRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretSummoningRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretGardenRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretLaboratoryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretLibraryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretLarderRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretMazeRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretArtilleryRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretRunestoneRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretHoardRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(SecretChestChasmRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RatKingRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(BlacksmithRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(MassGraveRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RitualSiteRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(RotGardenRoom.class, Capability.RECIPE_AND_DELIVERY);
        capabilities.put(ShopRoom.class, Capability.DELIVERY_ONLY);
        capabilities.put(ImpShopRoom.class, Capability.DELIVERY_ONLY);
        CAPABILITIES = Collections.unmodifiableMap(capabilities);
    }

    public static boolean supports(Class<?> source) {
        Capability capability = CAPABILITIES.get(source);
        return capability != null && capability.recipe;
    }

    static boolean supportsDelivery(Class<?> source) {
        Capability capability = CAPABILITIES.get(source);
        return capability != null && capability.delivery;
    }

    public static final class Recipe {
        public final List<GenerationPlan.Drop> rewards;
        public final Class<? extends Mob> guardianType;

        private Recipe(List<GenerationPlan.Drop> rewards, Class<? extends Mob> guardianType) {
            this.rewards = Collections.unmodifiableList(new ArrayList<>(rewards));
            this.guardianType = guardianType;
        }
    }

    /**
     * Returns every potential item, not a claim that every alternative is obtainable.
     * The manifest owns carriers, plant placement, crystal choice groups and source IDs.
     * Reward candidates precede auxiliary materials and keys. Crystal-path candidates
     * retain GenerationPlan's alternating potion/scroll order; crystal-choice's hidden
     * equipment is its last candidate. NPC quest offers and carrier bonus loot are separate.
     * Layout capacity follows the rolled budget: 2-5 graves, 1/2/4 plants, 8-16 hoard
     * or rat-king coin piles. Hoard coin quantities retain the eight-pile value scaling.
     * The supplied deck, RNG and mutable pending pool are owned by the caller; claimed
     * pending descriptors are transferred by identity, retaining any existing source ID.
     */
    public static List<GenerationPlan.Drop> roll(Class<?> source, GenerationPlan.Context context,
            int challenges, Generator.State items, java.util.Random rng, List<GenerationPlan.Drop> pending) {
        return recipe(source, context, challenges, items, rng, pending).rewards;
    }

    public static Recipe recipe(Class<?> source, GenerationPlan.Context context,
            int challenges, Generator.State items, java.util.Random rng, List<GenerationPlan.Drop> pending) {
        if (!supports(source)) throw new IllegalArgumentException("Unsupported content reward source: "
                + (source == null ? "null" : source.getName()));
        if (context == null || items == null || rng == null || pending == null) {
            throw new IllegalArgumentException("Context, item deck, content RNG and pending pool are required");
        }
        List<GenerationPlan.Drop> result = new ArrayList<>();
        Class<? extends Mob> guardianType = null;
        if (source == RitualSiteRoom.class) {
            for (int i = 0; i < 4; i++) result.add(fixed(CeremonialCandle.class, context));
        } else if (source == RotGardenRoom.class) {
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == ArmoryRoom.class || source == LaboratoryRoom.class || source == LibraryRoom.class
                || source == RunestoneRoom.class || source == StorageRoom.class || source == MagicalFireRoom.class) {
            result.addAll(GenerationPlan.roomRewards(source, context,
                    type -> claim(pending, type, rng), drop -> drop, items, rng));
            if (source == LaboratoryRoom.class) result.add(fixed(EnergyCrystal.class, context, 5));
            if (source == LibraryRoom.class) result.add(fixed(RubbingsTome.class, context));
            supply(result, source == StorageRoom.class ? PotionOfLiquidFlame.class
                    : source == MagicalFireRoom.class ? PotionOfFrost.class : IronKey.class, context, challenges, rng);
        } else if (source == PitRoom.class || source == MassGraveRoom.class
                || source == SecretSummoningRoom.class || source == SecretChestChasmRoom.class) {
            result.addAll(GenerationPlan.roomRewards(source, context, challenges, items, rng));
            if (source == PitRoom.class) result.add(fixed(CrystalKey.class, context));
            if (source == MassGraveRoom.class) supply(result, PotionOfLiquidFlame.class, context, challenges, rng);
            if (source == SecretChestChasmRoom.class) {
                for (int i = 0; i < 4; i++) result.add(fixed(GoldenKey.class, context));
                supply(result, PotionOfLevitation.class, context, challenges, rng);
            }
        } else if (source == CryptRoom.class || source == SecretMazeRoom.class) {
            result.add(GenerationPlan.roomEquipment(source, context, items, rng));
            if (source == CryptRoom.class) supply(result, IronKey.class, context, challenges, rng);
        } else if (source == StudyRoom.class || source == RitualRoom.class || source == SuspiciousChestRoom.class
                || source == TrapsRoom.class || source == SentryRoom.class || source == PoolRoom.class) {
            result.add(prize(source, context, items, rng, pending));
            if (source == TrapsRoom.class) supply(result, PotionOfLevitation.class, context, challenges, rng);
            if (source == SentryRoom.class) supply(result, PotionOfHaste.class, context, challenges, rng);
            if (source == PoolRoom.class) supply(result, PotionOfInvisibility.class, context, challenges, rng);
        } else if (source == RingRoom.class) {
            GenerationPlan.Drop claimed = claim(pending, null, rng);
            if (claimed != null) result.add(claimed);
        } else if (source == PlantsRoom.class) {
            int count = new int[]{1, 2, 4}[rng.nextInt(3)];
            for (int i = 0; i < count; i++) result.add(prize(source, context, items, rng, pending));
        } else if (source == GrassyGraveRoom.class) {
            int graves = 2 + rng.nextInt(4);
            result.add(prize(source, context, items, rng, pending));
            for (int i = 1; i < graves; i++) result.add(GenerationPlan.randomItem(Gold.class, context, items, rng));
        } else if (source == TreasuryRoom.class) {
            int count = 2 + rng.nextInt(2);
            for (int i = 0; i < count; i++) result.add(prize(source, context, items, rng, pending));
            // The six extra piles mark the loose variant for the container planner.
            if (rng.nextInt(2) == 0) {
                for (int i = 0; i < 6; i++) result.add(fixed(Gold.class, context, 5 + rng.nextInt(8)));
            }
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == ToxicGasRoom.class) {
            GenerationPlan.Drop main = GenerationPlan.randomItem(Gold.class, context, items, rng);
            result.add(quantity(main, main.quantity * 2));
            result.add(prize(source, context, items, rng, pending));
            result.add(prize(source, context, items, rng, pending));
            supply(result, PotionOfPurity.class, context, challenges, rng);
        } else if (source == GardenRoom.class) {
            int bushes = rng.nextInt(3);
            if (bushes == 0) result.add(fixed(Sungrass.Seed.class, context));
            else if (bushes == 1) result.add(fixed(BlandfruitBush.Seed.class, context));
            else if (rng.nextInt(5) == 0) {
                result.add(fixed(Sungrass.Seed.class, context));
                result.add(fixed(BlandfruitBush.Seed.class, context));
            }
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == MagicWellRoom.class) {
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == StatueRoom.class) {
            guardianType = Statue.random(true, context.randomMode, context.mobExoticMultiplier, rng, type -> type,
                    (type, ignored) -> {
                        result.add(GenerationPlan.roomEquipment(Statue.class, context, items, rng));
                        if (type == ArmoredStatue.class) {
                            result.add(GenerationPlan.roomEquipment(ArmoredStatue.class, context, items, rng));
                        }
                    });
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == SacrificeRoom.class) {
            result.add(SacrificeRoom.prize(rng::nextFloat, () -> fixed(SoulBlade.class, context),
                    () -> GenerationPlan.roomEquipment(source, context, items, rng)));
        } else if (source == CrystalChoiceRoom.class) {
            result.addAll(GenerationPlan.crystalChoice(context, items, rng));
            supply(result, CrystalKey.class, context, challenges, rng);
            if (extraCrystalKey(source, context.wantAllPoints)) supply(result, CrystalKey.class, context, challenges, rng);
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == CrystalVaultRoom.class) {
            result.addAll(CrystalVaultRoom.prizes(context, challenges, items, rng));
            supply(result, CrystalKey.class, context, challenges, rng);
            if (extraCrystalKey(source, context.wantAllPoints)) supply(result, CrystalKey.class, context, challenges, rng);
            supply(result, IronKey.class, context, challenges, rng);
        } else if (source == CrystalPathRoom.class) {
            result.addAll(GenerationPlan.crystalPath(context, items, rng));
            int keys = extraCrystalKey(source, context.wantAllPoints) ? 4 : 3;
            for (int i = 0; i < keys; i++) supply(result, CrystalKey.class, context, challenges, rng);
        } else if (source == SecretHoneypotRoom.class) {
            result.add(fixed(Honeypot.ShatteredPot.class, context));
            result.add(fixed(Honeypot.class, context));
            result.add(GenerationPlan.randomItem(Bomb.class, context, items, rng));
        } else if (source == SecretGardenRoom.class) {
            result.add(fixed(Starflower.Seed.class, context));
            result.add(fixed(WandOfRegrowth.Seedpod.Seed.class, context));
            result.add(fixed(WandOfRegrowth.Dewcatcher.Seed.class, context));
            result.add(fixed(rng.nextInt(2) == 0 ? WandOfRegrowth.Seedpod.Seed.class
                    : WandOfRegrowth.Dewcatcher.Seed.class, context));
        } else if (source == SecretLarderRoom.class) {
            result.add(fixed(BlandfruitBush.Seed.class, context));
            int food = (int) (Hunger.STARVING - Hunger.HUNGRY) * (1 + context.scalingDepth / 5);
            while (food > 0) {
                boolean pasty = food >= Hunger.STARVING;
                result.add(fixed(pasty ? Pasty.class : ChargrilledMeat.class, context));
                food -= pasty ? Hunger.STARVING : Hunger.STARVING - Hunger.HUNGRY;
            }
        } else if (source == SecretLaboratoryRoom.class) {
            for (int i = 0; i < 2; i++) result.add(fixed(EnergyCrystal.class, context, 3 + rng.nextInt(3)));
            weightedConsumables(result, context, rng, SecretLaboratoryRoom.potionWeights(), ExoticPotion.regToExo);
        } else if (source == SecretLibraryRoom.class) {
            weightedConsumables(result, context, rng, SecretLibraryRoom.scrollWeights(), ExoticScroll.regToExo);
            result.add(fixed(RubbingsTome.class, context));
        } else if (source == SecretArtilleryRoom.class || source == SecretRunestoneRoom.class) {
            result.add(prize(source, context, items, rng, pending));
            result.add(prize(source, context, items, rng, pending));
            result.add(fixed(source == SecretArtilleryRoom.class ? Bomb.DoubleBomb.class : StoneOfEnchantment.class, context));
            if (source == SecretRunestoneRoom.class) supply(result, PotionOfLiquidFlame.class, context, challenges, rng);
        } else if (source == SecretHoardRoom.class) {
            int piles = 8 + rng.nextInt(9);
            for (int i = 0; i < piles; i++) {
                GenerationPlan.Drop gold = prize(source, context, items, rng, pending);
                result.add(quantity(gold, Math.max(1, Math.round(gold.quantity * (8f / piles)))));
            }
        } else if (source == RatKingRoom.class) {
            // One pile can split into two upstream-sized piles if the entrance frees a second statue cell.
            result.add(fixed(Gold.class, context, 10 + rng.nextInt(11)));
            for (int i = 1; i < RatKingRoom.PLANNED_GOLD_PILES; i++) {
                result.add(fixed(Gold.class, context, 5 + rng.nextInt(16)));
            }
        } else if (source == BlacksmithRoom.class) {
            result.add(prize(source, context, items, rng, pending));
            result.add(prize(source, context, items, rng, pending));
        } else {
            throw new IllegalStateException("Missing content recipe for supported source: " + source.getName());
        }
        return new Recipe(result, guardianType);
    }

    private static GenerationPlan.Drop claim(List<GenerationPlan.Drop> pending, Class<? extends Item> type,
            java.util.Random rng) {
        return GenerationPlan.findPrizeItem(pending, type, drop -> drop.type, rng);
    }

    private static GenerationPlan.Drop prize(Class<?> source, GenerationPlan.Context context,
            Generator.State items, java.util.Random rng, List<GenerationPlan.Drop> pending) {
        return GenerationPlan.roomPrize(source, context, type -> claim(pending, type, rng), drop -> drop, items, rng);
    }

    public static boolean extraCrystalKey(Class<?> room, int points) {
        return points >= 1 && (room == CrystalVaultRoom.class || room == CrystalPathRoom.class)
                || points >= 2 && room == CrystalChoiceRoom.class;
    }

    private static void supply(List<GenerationPlan.Drop> result, Class<? extends Item> type,
            GenerationPlan.Context context, int challenges, java.util.Random rng) {
        result.add(fixed(GenerationPlan.spawnType(type, challenges, rng), context));
    }

    private static GenerationPlan.Drop fixed(Class<? extends Item> type, GenerationPlan.Context context) {
        return fixed(type, context, 1);
    }

    private static GenerationPlan.Drop fixed(Class<? extends Item> type, GenerationPlan.Context context, int quantity) {
        return new GenerationPlan.Drop(type, context, quantity, false);
    }

    private static GenerationPlan.Drop quantity(GenerationPlan.Drop drop, int quantity) {
        return new GenerationPlan.Drop(drop, quantity);
    }

    private static <T extends Item> void weightedConsumables(List<GenerationPlan.Drop> result,
            GenerationPlan.Context context, java.util.Random rng, LinkedHashMap<Class<? extends T>, Float> weights,
            Map<Class<? extends T>, ? extends Class<? extends T>> exotic) {
        int count = 2 + rng.nextInt(2);
        for (int i = 0; i < count; i++) {
            Class<? extends T> type = Random.chances(weights, rng);
            weights.put(type, 0f);
            Class<? extends T> alternate = exotic.get(type);
            if (alternate != null && rng.nextFloat() < context.exoticChance) type = alternate;
            result.add(fixed(type, context).withExoticConversion());
        }
    }
}
