package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.TreasuryRoom;
import java.util.*;

/** Plans value-only container forms and inventories for content generation.
 * Groups reward slots into carriers, including mimic loot and external support items,
 * without constructing entities, consuming layout randomness or changing source obtainability.
 */
public final class ContentContainers {
    private ContentContainers() { }

    public enum Form {
        HEAP(null), CHEST(null), LOCKED_CHEST(null), CRYSTAL_CHEST(null), TOMB(null), SKELETON(null),
        MIMIC(Mimic.class), GOLDEN_MIMIC(GoldenMimic.class),
        CRYSTAL_MIMIC(CrystalMimic.class), EBONY_MIMIC(EbonyMimic.class), TRANSFORM_MIMIC(TransformMimic.class);
        public final Class<? extends Mimic> mimicType;
        Form(Class<? extends Mimic> type) { mimicType = type; }
    }

    public static final class Inventory {
        /** Final carrier recipes, including pure crystal curse clearing. */
        public final List<GenerationPlan.Drop> base, extra, rewards;
        /** Compatibility metadata: crystal recipes already clear cursed and set cursedKnown.
         * Unlike golden purification this must NOT remove curse glyphs/enchantments.
         * Consumers do not need a post-materialization operation for these final recipes.
         */
        public final boolean clearCurse;
        Inventory(List<GenerationPlan.Drop> base, List<GenerationPlan.Drop> extra,
                  List<GenerationPlan.Drop> rewards) {
            this(base, extra, rewards, false);
        }
        private Inventory(List<GenerationPlan.Drop> base, List<GenerationPlan.Drop> extra,
                          List<GenerationPlan.Drop> rewards, boolean clearCurse) {
            this.base = freeze(base); this.extra = freeze(extra); this.rewards = freeze(rewards);
            this.clearCurse = clearCurse;
        }

        public boolean cursed(int index) {
            GenerationPlan.Drop drop = rewards.get(index);
            return drop.attributes != null && drop.attributes.cursed;
        }

        /** Guaranteed by this carrier; does not claim knowledge of private Drop flags. */
        public boolean guaranteesCurseKnown(int index) {
            rewards.get(index); // Validate the requested slot even for crystal carriers.
            return clearCurse;
        }

        /** Optional idempotent compatibility operation; published recipes already include it. */
        public void applyCarrierEffect(Item item) {
            Objects.requireNonNull(item);
            if (clearCurse) { item.cursed = false; item.cursedKnown = true; }
        }
    }

    /** Uses the same child reward stream as explicit Mimic.spawnAt; never creates entities. */
    public static Inventory inventory(List<GenerationPlan.Drop> base, Form form,
            GenerationPlan.Context context, int challenges, Generator.State state,
            java.util.Random ownedRandom, boolean useDecks, boolean stealthy) {
        Objects.requireNonNull(base); Objects.requireNonNull(form); Objects.requireNonNull(context);
        Objects.requireNonNull(state); Objects.requireNonNull(ownedRandom);
        if (base.isEmpty()) throw new IllegalArgumentException("A nonempty identified base inventory is required");
        for (GenerationPlan.Drop drop : base) Objects.requireNonNull(drop);
        String id = Objects.requireNonNull(base.get(0).sourceId, "Base inventory needs a stable source identity");
        List<GenerationPlan.Drop> extra = new ArrayList<>();
        List<GenerationPlan.Drop> all = new ArrayList<>(base);
        if (form == Form.CRYSTAL_MIMIC) {
            all = GenerationPlan.crystalMimicRewards(all);
        }
        if (form.mimicType != null && form != Form.CRYSTAL_MIMIC && form != Form.TRANSFORM_MIMIC) {
            java.util.Random rng = com.watabou.utils.Random.seeded(ownedRandom.nextLong());
            extra.addAll(GenerationPlan.mimicRewards(form.mimicType, context, useDecks,
                    stealthy, challenges, state, rng));
            for (int i = 0; i < extra.size(); i++)
                extra.set(i, new GenerationPlan.Drop(extra.get(i), id + "/container/extra/" + i));
            all.addAll(extra);
            if (form == Form.GOLDEN_MIMIC || form == Form.EBONY_MIMIC) {
                all = GenerationPlan.finalizeMimicRewards(form.mimicType, all, rng);
            }
        }
        return new Inventory(all.subList(0, base.size()), all.subList(base.size(), all.size()), all,
                form == Form.CRYSTAL_MIMIC);
    }

    private static <T> List<T> freeze(List<T> values) {
        return Collections.unmodifiableList(new ArrayList<>(values));
    }

    public static final class Carrier {
        public final String id;
        public final List<Integer> slots;
        public final Form form;
        public final Inventory inventory;
        final float mimicToothBaseChance;
        /** Supporting items must be placed outside the carrier, never locked inside it. */
        public final List<GenerationPlan.Drop> external;
        private Carrier(String id, List<Integer> slots, Form form, Inventory inventory) {
            this(id, slots, form, inventory, Collections.emptyList(), 0);
        }
        private Carrier(String id, List<Integer> slots, Form form, Inventory inventory,
                List<GenerationPlan.Drop> external, float mimicToothBaseChance) {
            this.id = id; this.slots = freeze(slots); this.form = form; this.inventory = inventory;
            this.external = freeze(external);
            this.mimicToothBaseChance = mimicToothBaseChance;
        }

        float extraMimicChance(float multiplier) {
            if (mimicToothBaseChance == 0) return 0;
            return (Math.min(1f, mimicToothBaseChance * multiplier) - mimicToothBaseChance)
                    / (1f - mimicToothBaseChance);
        }
    }

    /** One physical carrier with a composite inventory; bonus is rolled once, not per slot. */
    public static Carrier group(ContentPlan.Source source, List<Integer> slots, Form form,
            GenerationPlan.Context context, int challenges, Generator.State state,
            java.util.Random ownedRandom, boolean useDecks, boolean stealthy) {
        Objects.requireNonNull(source); Objects.requireNonNull(slots);
        if (slots.isEmpty()) throw new IllegalArgumentException("A source carrier needs at least one slot");
        List<GenerationPlan.Drop> base = new ArrayList<>();
        List<ContentCarriers.Role> roles = ContentCarriers.roles(source);
        Set<Integer> unique = new HashSet<>();
        for (int slot : slots) {
            if (!unique.add(slot)) throw new IllegalArgumentException("Duplicate carrier slot");
            if (slot < 0 || slot >= roles.size()
                    || (source.kind != ContentPlan.Kind.NATURAL && roles.get(slot) != ContentCarriers.Role.CONTAINER))
                throw new IllegalArgumentException("Group must reference container slots or natural inventory");
            base.add(source.rewards.get(slot));
        }
        return new Carrier(source.id + "/container/" + slots.get(0), slots, form,
                inventory(base, form, context, challenges, state, ownedRandom, useDecks, stealthy));
    }

    /** Baseline: no tooth, no occupied cells, no layout draws. Rewards use the owned stream.
     * Only GROUND auxiliary rewards are represented as HEAP; other roles are rejected.
     * Source option/conditional obtainability is unchanged and remains authoritative.
     */
    public static List<Carrier> auto(ContentPlan.Source source, GenerationPlan.Context context,
            int challenges, Generator.State state, java.util.Random ownedRandom) {
        Objects.requireNonNull(source); Objects.requireNonNull(context);
        Objects.requireNonNull(state); Objects.requireNonNull(ownedRandom);
        List<ContentCarriers.Role> roles = ContentCarriers.roles(source);
        for (ContentCarriers.Role role : roles) {
            if (role != ContentCarriers.Role.GROUND && role != ContentCarriers.Role.CONTAINER)
                throw new IllegalArgumentException("Automatic container policy does not support role " + role);
        }
        List<Carrier> result = new ArrayList<>();
        boolean treasury = source.carrier == TreasuryRoom.class;
        // The recipe decides the variant: only a loose treasury has gold slots before the key.
        boolean treasuryChest = treasury && !roles.subList(0, roles.size() - 1).contains(ContentCarriers.Role.GROUND);
        for (int i = 0; i < source.rewards.size(); i++) {
            GenerationPlan.Drop drop = source.rewards.get(i);
            Form form = Form.HEAP;
            float toothBaseChance = 0;
            if (source.kind == ContentPlan.Kind.NATURAL) {
                final Form[] mimic = {null};
                final boolean[] ordinaryChest = {false};
                Heap.Type heap = com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.naturalItemHeap(
                        com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel.NaturalItemMimicDecision.DEFAULT,
                        () -> false, () -> context.depth,
                        com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact.class.isAssignableFrom(drop.type),
                        () -> EquipableItem.class.isAssignableFrom(drop.type)
                                || com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand.class.isAssignableFrom(drop.type),
                        drop::level, () -> 1f,
                         type -> mimic[0] = type == GoldenMimic.class ? Form.GOLDEN_MIMIC : Form.MIMIC,
                         () -> ordinaryChest[0] = true, ownedRandom);
                form = mimic[0] != null ? mimic[0] : naturalForm(heap);
                // Four ordinary-chest slots are eligible to add the one-in-twenty natural mimic rate.
                if (form == Form.CHEST && ordinaryChest[0]) toothBaseChance = 1/5f;
                if (form == Form.LOCKED_CHEST && context.depth > 1) toothBaseChance = 1/10f;
            } else if (source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom.class) {
                form = ownedRandom.nextFloat() < 1/3f ? Form.MIMIC : Form.CHEST;
                if (form == Form.CHEST) toothBaseChance = 1/3f;
            } else if (treasury && roles.get(i) == ContentCarriers.Role.CONTAINER) {
                form = !treasuryChest ? Form.HEAP : context.depth > 1 && ownedRandom.nextFloat() < 1/5f
                        ? Form.MIMIC : Form.CHEST;
                if (form == Form.CHEST && context.depth > 1) toothBaseChance = 1/5f;
            } else if (source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalVaultRoom.class && i < 2) {
                form = i == 1 && ownedRandom.nextFloat()
                        < com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CrystalVaultRoom.mimicChance(
                                context.randomMode, context.mobExoticMultiplier, 1f)
                        ? Form.CRYSTAL_MIMIC : Form.CRYSTAL_CHEST;
            } else if (source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretChestChasmRoom.class && i < 4) {
                form = Form.LOCKED_CHEST;
            } else if (roles.get(i) == ContentCarriers.Role.CONTAINER) {
                throw new IllegalArgumentException("Automatic container policy not defined for " + source.carrier);
            }
            String id = source.id + "/container/" + i;
            List<GenerationPlan.Drop> external = form == Form.LOCKED_CHEST && source.kind == ContentPlan.Kind.NATURAL
                    ? Collections.singletonList(new GenerationPlan.Drop(new GenerationPlan.Drop(
                            com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey.class,
                            context, 1, false), id + "/key/0")) : Collections.emptyList();
            result.add(new Carrier(id, Collections.singletonList(i), form,
                    inventory(Collections.singletonList(drop), form, context, challenges, state, ownedRandom, true, false),
                    external, toothBaseChance));
        }
        return freeze(result);
    }

    static Form naturalForm(Heap.Type heap) {
        Objects.requireNonNull(heap);
        switch (heap) {
            case HEAP: return Form.HEAP;
            case CHEST: return Form.CHEST;
            case LOCKED_CHEST: return Form.LOCKED_CHEST;
            case SKELETON: return Form.SKELETON;
            default: throw new IllegalArgumentException("Unexpected natural heap type: " + heap);
        }
    }
}
