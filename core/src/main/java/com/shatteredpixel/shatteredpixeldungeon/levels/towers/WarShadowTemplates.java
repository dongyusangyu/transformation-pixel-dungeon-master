package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable native recipes; only explicit materialize constructs mobs, without adding or acting them. */
public final class WarShadowTemplates {
    private static final int VERSION = 1;
    private final float capturedAltChance;

    public WarShadowTemplates(float capturedAltChance) {
        validateChance(capturedAltChance);
        this.capturedAltChance = capturedAltChance;
    }

    public WavePlan planWave(int wave, java.util.Random source) {
        validateWave(wave);
        if (source == null) throw new IllegalArgumentException("Wave source is required");
        int depth = wave == 1 ? (Random.Int(2, source) == 0 ? 4 : 8)
                : wave == 2 ? (Random.Int(2, source) == 0 ? 13 : 18) : 23;
        int count = wave + 5;
        List<Class<? extends Mob>> nativeTypes = new ArrayList<>(count);
        while (nativeTypes.size() < count) {
            // Always calculate the full native rotation, including its surplus draw consumption.
            List<Class<? extends Mob>> rotation = MobSpawner.getMobRotation(depth, capturedAltChance, source);
            int needed = Math.min(rotation.size(), count - nativeTypes.size());
            nativeTypes.addAll(rotation.subList(0, needed));
        }
        boolean[] replacements = new boolean[count];
        if (wave == 3) {
            for (int i = 0; i < count; i++) replacements[i] = source.nextFloat() < .33f;
        }
        List<Slot> slots = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            slots.add(new Slot(nativeTypes.get(i), replacements[i], source.nextLong()));
        }
        return new WavePlan(wave, depth, capturedAltChance, slots);
    }

    public static final class WavePlan {
        private final int wave;
        private final int regionDepth;
        private final float altChance;
        private final List<Slot> slots;

        private WavePlan(int wave, int regionDepth, float altChance, List<Slot> slots) {
            validateWave(wave);
            validateChance(altChance);
            if (!(wave == 1 && (regionDepth == 4 || regionDepth == 8)
                    || wave == 2 && (regionDepth == 13 || regionDepth == 18)
                    || wave == 3 && regionDepth == 23))
                throw new IllegalArgumentException("Region does not match wave");
            if (slots.size() != wave + 5) throw new IllegalArgumentException("Incorrect slot count");
            for (Slot slot : slots) {
                if (slot == null || slot.ripperReplacement && wave != 3)
                    throw new IllegalArgumentException("Invalid wave slot");
            }
            this.wave = wave;
            this.regionDepth = regionDepth;
            this.altChance = altChance;
            this.slots = Collections.unmodifiableList(new ArrayList<>(slots));
        }

        public int wave() { return wave; }
        public int regionDepth() { return regionDepth; }
        public float altChance() { return altChance; }
        public List<Slot> slots() { return slots; }

        public Mob materialize(int slotIndex, int ownerId, String encounterToken) {
            if (slotIndex < 0 || slotIndex >= slots.size())
                throw new IllegalArgumentException("Invalid slot index");
            if (ownerId <= 0 || encounterToken == null || encounterToken.isEmpty())
                throw new IllegalArgumentException("Invalid ownership");
            Slot slot = slots.get(slotIndex);
            Mob mob = MobSpawner.createMob(slot.spawnType(), Random.seeded(slot.constructionSeed));
            if (WarOwned.install(mob, ownerId, encounterToken, wave, WarOwned.Role.SHADOW) == null)
                throw new IllegalStateException("Cannot install SHADOW ownership");
            mob.initializeWarShadowSlot();
            return mob;
        }

        public void storeInBundle(Bundle bundle) {
            if (bundle == null || bundle.isNull()) throw new IllegalArgumentException("Descriptor Bundle is required");
            bundle.put("version", VERSION);
            bundle.put("wave", wave);
            bundle.put("region_depth", regionDepth);
            bundle.put("alt_chance", altChance);
            bundle.put("slot_count", slots.size());
            for (int i = 0; i < slots.size(); i++) {
                Slot slot = slots.get(i);
                Bundle stored = new Bundle();
                stored.put("native_type", slot.nativeType);
                stored.put("ripper_replacement", slot.ripperReplacement);
                stored.put("construction_seed", slot.constructionSeed);
                bundle.put("slot_" + i, stored);
            }
        }

        /** Restore the saved decisions, never reroll or materialize active mobs. */
        public static WavePlan restoreFromBundle(Bundle bundle) {
            if (readInt(bundle, "version") != VERSION)
                throw new IllegalArgumentException("Unsupported wave descriptor version");
            int wave = readInt(bundle, "wave");
            validateWave(wave);
            int depth = readInt(bundle, "region_depth");
            float chance = Float.parseFloat(required(bundle, "alt_chance"));
            validateChance(chance);
            int count = readInt(bundle, "slot_count");
            if (count != wave + 5) throw new IllegalArgumentException("Incorrect slot count");
            List<Slot> slots = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                required(bundle, "slot_" + i);
                Bundle stored = bundle.getBundle("slot_" + i);
                required(stored, "native_type");
                Class<?> type = stored.getClass("native_type");
                String replacement = required(stored, "ripper_replacement");
                if (!replacement.equals("true") && !replacement.equals("false"))
                    throw new IllegalArgumentException("Invalid replacement flag");
                long seed = Long.parseLong(required(stored, "construction_seed"));
                slots.add(new Slot(type, Boolean.parseBoolean(replacement), seed));
            }
            return new WavePlan(wave, depth, chance, slots);
        }
    }

    public static final class Slot {
        private final Class<? extends Mob> nativeType;
        private final boolean ripperReplacement;
        private final long constructionSeed;

        private Slot(Class<?> nativeType, boolean ripperReplacement, long constructionSeed) {
            if (nativeType == null || !Mob.class.isAssignableFrom(nativeType)
                    || Modifier.isAbstract(nativeType.getModifiers()))
                throw new IllegalArgumentException("Native type must be a concrete Mob class");
            this.nativeType = nativeType.asSubclass(Mob.class);
            this.ripperReplacement = ripperReplacement;
            this.constructionSeed = constructionSeed;
        }

        public Class<? extends Mob> nativeType() { return nativeType; }
        public boolean ripperReplacement() { return ripperReplacement; }
        public Class<? extends Mob> spawnType() { return ripperReplacement ? RipperDemon.class : nativeType; }
        public long constructionSeed() { return constructionSeed; }

        /** Native template LARGE classes, after the saved Ripper replacement decision. */
        public boolean requiresOpenSpace() {
            return DM200.class.isAssignableFrom(spawnType()) || Golem.class.isAssignableFrom(spawnType());
        }
    }

    private static void validateWave(int wave) {
        if (wave < 1 || wave > 3) throw new IllegalArgumentException("Wave must be between 1 and 3");
    }

    private static void validateChance(float chance) {
        if (Float.isNaN(chance) || Float.isInfinite(chance) || chance < 0f)
            throw new IllegalArgumentException("Alternate chance must be finite and nonnegative");
    }

    private static String required(Bundle bundle, String key) {
        if (bundle == null || !bundle.contains(key))
            throw new IllegalArgumentException("Missing wave descriptor field: " + key);
        return bundle.getString(key);
    }

    private static int readInt(Bundle bundle, String key) {
        return Integer.parseInt(required(bundle, key));
    }
}
