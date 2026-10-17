package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Floor-seed sampling deliberately permits missed seeds; its matches must always be verified. */
final class FloorSeedApproximation {
    private static final Generator.Category[] CATEGORIES = {
            Generator.Category.SCROLL, Generator.Category.POTION, Generator.Category.WAND,
            Generator.Category.RING, Generator.Category.WEAPON, Generator.Category.ARMOR,
            Generator.Category.MISSILE
    };
    private final List<SeedItemCondition> conditions = new ArrayList<>();
    private final boolean[] deferred;
    final int deferredCount;

    FloorSeedApproximation(List<String> queries) {
        if (queries.isEmpty()) {
            deferred = new boolean[0];
            deferredCount = 0;
            return;
        }
        List<String> names = new ArrayList<>();
        for (Generator.Category category : CATEGORIES) {
            if (category == Generator.Category.WEAPON || category == Generator.Category.MISSILE) {
                for (Generator.Category tier : category == Generator.Category.WEAPON
                        ? Generator.wepTiers : Generator.misTiers) addNames(tier, names);
            } else {
                addNames(category, names);
            }
        }
        deferred = new boolean[queries.size()];
        int index = 0;
        for (String query : queries) {
            SeedItemCondition condition = new SeedItemCondition(query);
            conditions.add(condition);
            boolean supported = condition.name.isEmpty();
            for (String name : names) {
                if (name.contains(condition.name) || condition.name.endsWith(name)) supported = true;
            }
            // Quest-only items, artifacts and trinkets are not modeled by these normal-drop categories.
            if (condition.requiresPreciseGeneration() || !supported) {
                deferred[index] = true;
            }
            index++;
        }
        int skipped = 0;
        for (boolean value : deferred) if (value) skipped++;
        deferredCount = skipped;
    }

    private static void addNames(Generator.Category category, List<String> names) {
        if (category.classes == null) return;
        for (Class<?> type : category.classes) {
            Item item = (Item) Reflection.newInstance(type);
            if (item != null) names.add(SeedQueryMatcher.normalize(item.trueName()));
        }
    }

    int matchedItems(int floors, BooleanSupplier stop) {
        if (conditions.size() == deferredCount) return 0;
        boolean[] found = new boolean[conditions.size()];
        int matched = 0;
        int oldDepth = Dungeon.depth;
        int oldBranch = Dungeon.branch;
        try {
            for (int floor = 1; floor <= floors && !stop.getAsBoolean(); floor++) {
                Dungeon.depth = floor;
                Dungeon.branch = 0;
                Random.pushGenerator(Dungeon.seedForDepth(floor, 0));
                try {
                    int draws = 3 + Random.Int(3);
                    for (int draw = 0; draw < draws; draw++) {
                        Item item = Generator.randomUsingDefaults(CATEGORIES[Random.Int(CATEGORIES.length)]);
                        if (item == null) continue;
                        SeedItemCondition.Entry entry = new SeedItemCondition.Entry(item);
                        for (int i = 0; i < found.length; i++) {
                            if (!deferred[i] && !found[i] && conditions.get(i).matches(entry)) {
                                found[i] = true;
                                matched++;
                            }
                        }
                    }
                } finally {
                    Random.popGenerator();
                }
                if (matched + deferredCount == conditions.size()) break;
            }
            return matched;
        } finally {
            Dungeon.depth = oldDepth;
            Dungeon.branch = oldBranch;
        }
    }
}
