package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.SharedLibraryLoader;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Immutable query shared by workers. Neither JNI nor the catalog retains any run state. */
final class SeedLens {
    private static final Catalog CATALOG = load();
    private static native long revision();
    private static native boolean search(int[] query, long[] seeds, int count, long[] result);

    private static final class Catalog {
        final Class<?>[] items, effects;

        Catalog(DataInputStream data) throws IOException, ClassNotFoundException {
            items = classes(data);
            effects = classes(data);
            HeroClass[] heroes = HeroClass.values();
            if (data.readInt() != heroes.length) throw new IOException("Hero count mismatch");
            for (HeroClass hero : heroes) {
                if (!hero.name().equals(data.readUTF())) throw new IOException("Hero order mismatch");
            }
        }

        private static Class<?>[] classes(DataInputStream data) throws IOException, ClassNotFoundException {
            Class<?>[] rows = new Class<?>[data.readInt()];
            for (int i = 0; i < rows.length; i++) {
                String name = data.readUTF();
                if (!name.isEmpty()) rows[i] = Class.forName(name, false, SeedLens.class.getClassLoader());
            }
            return rows;
        }
    }

    private static Catalog load() {
        InputStream resource = SeedLens.class.getResourceAsStream("/seedlens.bin");
        if (resource == null) return null;
        try (DataInputStream data = new DataInputStream(new BufferedInputStream(resource))) {
            if (data.readInt() != ContentPlan.VERSION || DungeonSeed.TOTAL_SEEDS != 5429503678976L) return null;
            new SharedLibraryLoader().load("tpd_seedlens");
            return data.readLong() == revision() ? new Catalog(data) : null;
        } catch (IOException | ClassNotFoundException | LinkageError | RuntimeException unavailable) {
            // Java-only builds, unsupported ABIs and stale libraries use ContentPlan.
            return null;
        }
    }

    private final int[] words;
    private final int batchSize;

    private SeedLens(IntArray words, int batchSize) {
        this.words = words.toArray();
        this.batchSize = batchSize;
    }

    int batchSize() {
        return batchSize;
    }

    static SeedLens compile(SeedQuery q, SeedQueryPlan plan, List<HeroClass> heroes,
                            List<Talent> pool, int threshold) {
        List<String> negatives = q.negativeTalentConditions();
        List<String> subs = q.randomSubclassConditions(), abilities = q.randomArmorAbilityConditions();
        if (CATALOG == null || plan.itemConditions.size() > 32 || negatives.size() > 32
                || subs.size() > 32 || abilities.size() > 32 || pool.size() > 64
                || (!negatives.isEmpty() && pool.size() < 8)) return null;

        // Wire order is shared with Plan::decode. Slot wildcards consume a position but no weight.
        boolean slots = negatives.size() == 1 || negatives.size() == 4;
        IntArray words = new IntArray();
        words.add(q.floorLimit(), (q.challenges() << 8) | (q.randomMode() ? 1 : 0)
                | (q.baseClassMode() == SeedQuery.BaseClassMode.ALL ? 2 : 0) | (slots ? 4 : 0));
        words.add(threshold, heroes.size());
        for (HeroClass hero : heroes) words.add(hero.ordinal());
        words.add(SeedQueryMatcher.negativeConditionWeight(negatives), negatives.isEmpty() ? 0 : pool.size());
        if (!negatives.isEmpty()) {
            for (Talent t : pool) words.add(mask(negatives, true, true, t.title()));
        }
        boolean profiles = !subs.isEmpty() || !abilities.isEmpty();
        boolean all = q.requireAllRandomOptions();
        List<HeroSubClass> subPool = profiles ? HeroRandomizer.randomModeSubClasses() : Collections.emptyList();
        List<ArmorAbility> abilityPool = abilities.isEmpty() ? Collections.emptyList() : HeroRandomizer.randomModeArmorAbilities();
        if (subPool.size() > 64 || abilityPool.size() > 64) return null;
        words.add(SeedQueryMatcher.selectedConditionWeight(subs, all), subPool.size());
        for (HeroSubClass sub : subPool) words.add(mask(subs, all, false, sub.title(), sub.name()));
        words.add(SeedQueryMatcher.selectedConditionWeight(abilities, all), abilityPool.size());
        for (ArmorAbility ability : abilityPool) {
            String name = ability.getClass().getName();
            words.add(mask(abilities, all, false, ability.name(), name.substring(name.lastIndexOf('.') + 1)));
        }

        List<SeedItemCondition> rules = plan.itemConditions;
        words.add(rules.size());
        if (rules.isEmpty()) return new SeedLens(words, profiles ? (heroes.size() == 1 ? 2048 : 256) : 8192);
        int[] levels = new int[rules.size()], quantities = new int[rules.size()];
        for (int i = 0; i < rules.size(); i++) {
            SeedItemCondition rule = rules.get(i);
            levels[i] = rule.quoted && rule.minimumLevel == Integer.MIN_VALUE ? 0 : rule.minimumLevel;
            quantities[i] = rule.titleQuantity();
            words.add(levels[i], quantities[i], rule.quoted ? 1 : 0);
        }
        // Resolve localized names once. The inner search only checks IDs, levels and quantities.
        SeedItemValidator names = SeedItemValidator.current();
        for (int id = 1; id < CATALOG.items.length; id++) {
            Class<? extends Item> type = CATALOG.items[id].asSubclass(Item.class);
            Class<?> modifier = Weapon.class.isAssignableFrom(type) ? Weapon.Enchantment.class
                    : Armor.class.isAssignableFrom(type) ? Armor.Glyph.class : null;
            for (int fx = 0; fx < (modifier == null ? 1 : CATALOG.effects.length); fx++) {
                Class<?> effect = CATALOG.effects[fx];
                if (fx != 0 && !modifier.isAssignableFrom(effect)) continue;
                String name = names.normalizedName(type, effect);
                int bits = 0;
                for (int i = 0; i < rules.size(); i++) {
                    SeedItemCondition rule = rules.get(i);
                    if (rule.quoted ? rule.matchesIdentity(new SeedItemCondition.Entry(type, name, levels[i], quantities[i]))
                            : rule.matchesName(name, type)) {
                        bits |= 1 << i;
                    }
                }
                if (bits != 0) words.add(id * CATALOG.effects.length + fx, bits);
            }
        }
        // More expensive queries use shorter JNI calls so Stop stays responsive.
        int size = q.floorLimit() <= 5 ? 512 : 128;
        return new SeedLens(words, heroes.size() == 1 ? size : size / 4);
    }

    private static int mask(List<String> wanted, boolean all, boolean negative, String... names) {
        int bits = 0;
        for (int i = 0; i < wanted.size(); i++) {
            String term = wanted.get(i);
            boolean wildcard = negative && "**".equals(term);
            if (wildcard && wanted.size() == 4) continue;
            if (wildcard || SeedQueryMatcher.matchesSelected(Arrays.asList(names), Collections.singletonList(term), false)) {
                bits |= all ? 1 << i : 1;
            }
        }
        return bits;
    }

    // Committed prefix, qualified, precise, best index, matched, weight, class, deferred.
    static final int CHECKED = 0, QUALIFIED = 1, PRECISE = 2, BEST = 3, MATCHED = 4,
            WEIGHT = 5, HERO = 6, DEFERRED = 7, RESULT_SIZE = 8;

    boolean batch(long[] seeds, int count, long[] out) {
        try {
            return search(words, seeds, count, out);
        } catch (UnsatisfiedLinkError incompatible) {
            return false;
        }
    }
}
