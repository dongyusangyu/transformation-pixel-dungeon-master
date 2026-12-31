package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;

import java.util.*;

/** Capture the final baseline only. Opening tabs never rerolls rewards. */
final class SeedResult {
    long seed;
    int score = -1;
    final Map<HeroClass, Profile> profiles = new LinkedHashMap<>();
    // Decoration only: matching and map links always use the stable source IDs.
    final Map<String, Class<?>> reportIcons = new HashMap<>();

    static final class Reward {
        final int depth;
        final ContentPlan.Source source;
        final Class<?> type;
        final String title, id;
        final boolean hit, conditional, option, cursed;

        Reward(int depth, ContentPlan.Source source, GenerationPlan.Drop drop, Set<String> hits) {
            this.depth = depth;
            this.source = source;
            type = drop.type;
            cursed = drop.attributes != null && drop.attributes.cursed;
            title = SeedFinder.previewTitle(new SeedItemCondition.Entry(drop));
            id = drop.sourceId;
            hit = hits.contains(id);
            conditional = source.conditional.contains(drop);
            option = !conditional && !source.options.isEmpty() && !source.guaranteed.contains(drop);
        }
    }

    static final class Overview {
        final HeroRandomizer.Options options;
        final List<Talent> negatives;
        final List<Class<?>> artifacts, trinkets;

        Overview(Generator.State items, HeroRandomizer.Options options, List<Talent> negatives) {
            this.options = options;
            this.negatives = negatives.subList(0, Math.min(8, negatives.size()));
            artifacts = Generator.seededGenerationTypes(Generator.Category.ARTIFACT,
                    Generator.Category.ARTIFACT.classes.length, items, options.randomMode);
            trinkets = Generator.seededGenerationTypes(Generator.Category.TRINKET,
                    Generator.Category.TRINKET.classes.length, items, options.randomMode);
        }
    }

    static final class Profile {
        final Overview overview;
        final List<ContentPlan.Floor> floors;
        final List<List<Reward>> rows = new ArrayList<>();
        final Map<String, Reward> lookup = new LinkedHashMap<>();
        final List<Set<String>> matches;
        final int[] hits;
        final int negatives, random;

        Profile(Overview overview, List<ContentPlan.Floor> floors, FloorGenerationTrace trace,
                int negatives, int random) {
            this.overview = overview;
            this.floors = floors;
            this.negatives = negatives;
            this.random = random;
            hits = new int[floors.size()];
            matches = trace == null ? Collections.emptyList() : trace.matchedRows();
            Set<String> highlighted = trace == null ? Collections.emptySet() : trace.matchedSources();
            for (ContentPlan.Floor floor : floors) {
                List<Reward> rewards = new ArrayList<>();
                for (ContentPlan.Source source : floor.sources) {
                    for (GenerationPlan.Drop drop : source.inventory) {
                        Reward reward = new Reward(floor.context.depth, source, drop, highlighted);
                        rewards.add(reward);
                        lookup.put(reward.id, reward);
                        if (reward.hit) hits[rows.size()]++;
                    }
                }
                rewards.sort(Comparator.comparing(r -> !r.hit));
                rows.add(rewards);
            }
        }
    }
}
