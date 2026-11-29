package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.items.keys.WornKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.plants.Rotberry;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.GreatImp;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.BowFragment;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.CloakScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.SealShard;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Shuriken;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.*;

/**
 * Fixed identities, not NPC offers or a promise of immediate acquisition.
 * No entity construction, live quest state or inventory reads occur here.
 * Player-dependent bonus loot is deliberately excluded. Killing a predetermined
 * quest carrier is allowed: it delays delivery, not the identity of its target.
 * Boss sublimation scrolls depend on hero progression and are excluded.
 * Yog's amulet is on floor 26, outside this main-dungeon 1-25 catalog.
 */
public final class ContentObjectives {
    private ContentObjectives() { }

    public enum Trigger { LEVEL_GENERATION, OPEN_REMAINS, COMPLETE_RITUAL_AND_KILL, KILL_CARRIER, BOSS_DEATH }
    public enum Eligibility { FIXED, NO_SUBCLASS }

    /** Caller-selected encounter configuration, including nonstandard campaign encounters. */
    public enum BossVariant {
        GOO(5, SewerBossLevel.class, Goo.class),
        WARRIOR(5, SewerBossLevel.class, WarriorBoss.class),
        TENGU(10, PrisonBossLevel.class, Tengu.class),
        ROGUE(10, PrisonNewBossLevel.class, RogueBoss.class),
        DM300(15, CavesBossLevel.class, DM300.class),
        HUNTRESS(15, HuntressBossLevel.class, HuntressBoss.class),
        KING(20, CityBossLevel.class, DwarfKing.class),
        YOG(25, HallsBossLevel.class, YogDzewa.class),
        GREAT_IMP(25, HallsBossLevel.class, GreatImp.class),
        CHAOS(25, HallsBossLevel.class, ChaosDisciples.class);

        public final int depth;
        public final Class<?> source, carrier;
        BossVariant(int depth, Class<?> source, Class<?> carrier) {
            this.depth = depth;
            this.source = source;
            this.carrier = carrier;
        }
    }

    public static final class Objective {
        public final GenerationPlan.Drop drop;
        /** Semantic carrier identity; never an actor or room instance. */
        public final Class<?> source, carrier;
        public final Trigger trigger;
        public final boolean fixedTaskTarget;
        public final Eligibility eligibility;

        private Objective(GenerationPlan.Context context, Class<? extends Item> type,
                Class<?> source, Class<?> carrier, Trigger trigger, boolean task, int quantity, int slot) {
            this.source = source;
            this.carrier = carrier;
            this.trigger = trigger;
            this.fixedTaskTarget = task;
            this.eligibility = carrier == Tengu.class && type == TengusMask.class
                    ? Eligibility.NO_SUBCLASS : Eligibility.FIXED;
            this.drop = new GenerationPlan.Drop(new GenerationPlan.Drop(type, context, quantity,
                    (type == Shuriken.class || type == Pickaxe.class) && trigger == Trigger.LEVEL_GENERATION),
                    "6/" + context.seed + "/" + context.branch + "/" + context.depth
                            + "/objective/" + source.getName() + "/" + carrier.getName() + "/" + slot);
        }
    }

    /**
     * Call once for the selected, spawning Wandmaker task, not every prison floor.
     * MassGraveRoom's existing CorpseDust reward must be moved to this objective
     * by the manifest integrator, not emitted a second time.
     */
    public static List<Objective> wandmaker(GenerationPlan.Context context, int questType) {
        validate(context);
        if (context.depth < 6 || context.depth > 9 || questType < 1 || questType > 3)
            throw new IllegalArgumentException("A selected prison Wandmaker task is required");
        if (questType == 1) return one(context, CorpseDust.class,
                MassGraveRoom.class, MassGraveRoom.class, Trigger.OPEN_REMAINS, true);
        if (questType == 2) return one(context, Embers.class,
                RitualSiteRoom.class, Elemental.NewbornFireElemental.class, Trigger.COMPLETE_RITUAL_AND_KILL, true);
        return one(context, Rotberry.Seed.class,
                RotGardenRoom.class, RotHeart.class, Trigger.KILL_CARRIER, true);
    }

    public static List<Objective> catalyst(GenerationPlan.Context context) {
        validate(context);
        return one(context, GoldenKey.class, TrinketCatalyst.class, TrinketCatalyst.class,
                Trigger.LEVEL_GENERATION, false);
    }

    /** Call once for the selected smith; the NPC holds the pickaxe until quest acceptance. */
    public static List<Objective> smith(GenerationPlan.Context context) {
        validate(context);
        if (context.depth < 12 || context.depth > 14)
            throw new IllegalArgumentException("A selected caves Blacksmith task is required");
        return one(context, Pickaxe.class,
                BlacksmithRoom.class, Blacksmith.class, Trigger.LEVEL_GENERATION, true);
    }

    /** Deterministic convenience stream; main should supply its owned objective stream. */
    public static List<Objective> boss(GenerationPlan.Context context) {
        validate(context);
        return boss(context, com.watabou.utils.Random.seeded(context.seed ^ 0x4F424A4543545636L ^ context.depth));
    }

    /** Default campaign selection; explicit overload is authoritative for configured variants. */
    public static List<Objective> boss(GenerationPlan.Context context, java.util.Random ownedRandom) {
        validate(context);
        BossVariant variant;
        switch (context.depth) {
            // Same v5+ rule as all four rooms.sewerboss Goo room painters.
            case 5: variant = com.watabou.utils.Random.seeded(context.seed).nextInt(2) == 0
                    ? BossVariant.GOO : BossVariant.WARRIOR; break;
            case 10: variant = com.watabou.utils.Random.seeded(context.seed + 1000000L).nextInt(2) == 0
                    ? BossVariant.TENGU : BossVariant.ROGUE; break;
            case 15: variant = com.watabou.utils.Random.seeded(context.seed + 1500000L).nextInt(2) == 1
                    ? BossVariant.HUNTRESS : BossVariant.DM300; break;
            case 20: variant = BossVariant.KING; break;
            case 25: variant = BossVariant.YOG; break;
            default: return Collections.emptyList();
        }
        return boss(context, variant, ownedRandom);
    }

    public static List<Objective> boss(GenerationPlan.Context context, BossVariant variant,
            java.util.Random ownedRandom) {
        validate(context);
        if (variant == null || variant.depth != context.depth || ownedRandom == null)
            throw new IllegalArgumentException("Matching encounter variant and owned RNG required");
        List<Objective> result = new ArrayList<>();
        switch (variant) {
            case GOO:
                add(result, context, variant, WornKey.class, 1);
                add(result, context, variant, GooBlob.class, materialCount(ownedRandom, false));
                break;
            case WARRIOR:
                add(result, context, variant, WornKey.class, 1);
                add(result, context, variant, SealShard.class, 1);
                add(result, context, variant, Food.class, materialCount(ownedRandom, true));
                break;
            case TENGU: case ROGUE:
                add(result, context, variant, TengusMask.class, 1);
                result.add(new Objective(context, IronKey.class, variant.source, variant.source,
                        Trigger.LEVEL_GENERATION, false, 1, result.size()));
                if (variant == BossVariant.ROGUE) {
                    add(result, context, variant, CloakScrap.class, 1);
                    result.add(new Objective(context, Shuriken.class, variant.source, variant.source,
                            Trigger.LEVEL_GENERATION, false, 3, result.size()));
                }
                break;
            case DM300: add(result, context, variant, MetalShard.class, materialCount(ownedRandom, false)); break;
            case HUNTRESS:
                add(result, context, variant, BowFragment.class, 1);
                int seeds = materialCount(ownedRandom, false);
                for (int i = 0; i < seeds; i++) {
                    int index = com.watabou.utils.Random.chances(
                            Generator.defaultWeights(Generator.Category.SEED, null), ownedRandom);
                    add(result, context, variant,
                            Generator.Category.SEED.classes[index].asSubclass(Item.class), 1);
                }
                result.add(new Objective(context,
                        com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.BlindingDart.class,
                        variant.source, variant.source, Trigger.LEVEL_GENERATION, false, 2, result.size()));
                break;
            case KING: add(result, context, variant, KingsCrown.class, 1); break;
            // These encounters have no unconditional fixed-identity item rewards.
            case YOG: case GREAT_IMP: case CHAOS: break;
        }
        return Collections.unmodifiableList(result);
    }

    private static int materialCount(java.util.Random rng, boolean warrior) {
        float roll = rng.nextFloat();
        return (warrior ? 1 : 2) + (roll < .6f ? 0 : roll < .9f ? 1 : 2);
    }

    private static void add(List<Objective> result, GenerationPlan.Context context, BossVariant variant,
            Class<? extends Item> type, int quantity) {
        result.add(new Objective(context, type, variant.source, variant.carrier,
                Trigger.BOSS_DEATH, false, quantity, result.size()));
    }

    private static List<Objective> one(GenerationPlan.Context context, Class<? extends Item> type,
            Class<?> source, Class<?> carrier, Trigger trigger, boolean task) {
        return Collections.singletonList(new Objective(context, type, source, carrier, trigger, task, 1, 0));
    }

    private static void validate(GenerationPlan.Context context) {
        if (context == null || context.generationVersion != 6 || context.branch != 0
                || context.depth < 1 || context.depth > 25)
            throw new IllegalArgumentException("Version 6 main dungeon context required");
    }
}
