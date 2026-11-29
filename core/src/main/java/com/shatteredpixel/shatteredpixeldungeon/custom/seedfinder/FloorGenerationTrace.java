package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/** Incremental matching of content-plan rewards, kept only for the current candidate. */
final class FloorGenerationTrace {
    private final List<SeedItemCondition> conditions;
    private final int[] quantities;
    private final Set<Object> observed = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
    private final Map<String, TreeMap<Integer, Integer>> observedSources = new HashMap<>();
    private final Set<String> observedContentSources = new HashSet<>();
    private final List<List<int[]>> choices = new ArrayList<>();
    private int cachedMatches = -1;

    FloorGenerationTrace(List<String> queries) {
        this(new SeedQueryPlan(queries));
    }

    FloorGenerationTrace(SeedQueryPlan plan) {
        conditions = plan.itemConditions;
        quantities = new int[conditions.size()];
    }

    /** Fixed reward identities are queryable even when their delivery requires a quest or boss kill. */
    void recordFloor(ContentPlan.Floor floor) {
        for (ContentPlan.Source source : floor.sources) {
            // Replay creates new descriptor objects, but not a new obtainable selection.
            if (!observedContentSources.add(source.id)) continue;
            for (GenerationPlan.Drop drop : source.guaranteed) recordDrop(drop);
            if (!source.options.isEmpty()) recordChoiceBundles(source.options, SeedItemCondition.Entry::new);
            // Conditional rewards (notably the second smith batch) are outside the starting baseline.
        }
    }

    private void recordDrop(GenerationPlan.Drop drop) {
        if (drop == null || !observed.add(drop)) return;
        recordEntry(new SeedItemCondition.Entry(drop));
    }

    void recordEntry(SeedItemCondition.Entry entry) {
        if (!observed.add(entry)) return;
        int quantity = unseenQuantity(entry, observedSources);
        for (int i = 0; i < quantities.length; i++) {
            SeedItemCondition condition = conditions.get(i);
            if (quantities[i] < condition.minimumQuantity && condition.matchesIdentity(entry)) {
                quantities[i] = (int) Math.min(condition.minimumQuantity, (long) quantities[i] + quantity);
                cachedMatches = -1;
            }
        }
    }

    /** Union intervals, not per-source maxima: separate parts of one stack all count. */
    private int unseenQuantity(SeedItemCondition.Entry entry, Map<String, TreeMap<Integer, Integer>> seen) {
        int quantity = entry.quantity;
        for (Item.GenerationSource source : entry.sources) {
            TreeMap<Integer, Integer> previous = seen.get(source.id);
            TreeMap<Integer, Integer> ranges = previous == null ? new TreeMap<>() : new TreeMap<>(previous);
            int first = source.first, end = first + source.quantity;
            for (Map.Entry<Integer, Integer> range : ranges.entrySet()) {
                if (range.getKey() >= end) break;
                quantity -= Math.max(0, Math.min(end, range.getValue()) - Math.max(first, range.getKey()));
            }
            Map.Entry<Integer, Integer> floor = ranges.floorEntry(first);
            if (floor != null && floor.getValue() >= first) {
                first = floor.getKey();
                end = Math.max(end, floor.getValue());
                ranges.remove(floor.getKey());
            }
            Map.Entry<Integer, Integer> next;
            while ((next = ranges.ceilingEntry(first)) != null && next.getKey() <= end) {
                end = Math.max(end, next.getValue());
                ranges.remove(next.getKey());
            }
            ranges.put(first, end);
            seen.put(source.id, ranges);
        }
        return quantity;
    }

    /** Observations may be live items or immutable entries; both retain the same source intervals. */
    <T> void recordChoiceBundles(List<List<T>> items, Function<T, SeedItemCondition.Entry> describe) {
        List<int[]> options = new ArrayList<>();
        Map<T, SeedItemCondition.Entry> newlyObserved = new IdentityHashMap<>();
        for (List<T> option : items) {
            int[] contribution = new int[quantities.length];
            Set<T> inOption = Collections.newSetFromMap(new IdentityHashMap<T, Boolean>());
            Map<String, TreeMap<Integer, Integer>> optionSources = new HashMap<>(observedSources);
            for (T item : option) if (item != null && !observed.contains(item) && inOption.add(item)) {
                SeedItemCondition.Entry entry = newlyObserved.computeIfAbsent(item, describe);
                int quantity = unseenQuantity(entry, optionSources);
                for (int i = 0; i < contribution.length; i++) {
                    if (conditions.get(i).matchesIdentity(entry)) {
                        contribution[i] = (int) Math.min(conditions.get(i).minimumQuantity,
                                (long) contribution[i] + quantity);
                    }
                }
            }
            options.add(contribution);
        }
        if (!newlyObserved.isEmpty()) {
            observed.addAll(newlyObserved.keySet());
            for (SeedItemCondition.Entry entry : newlyObserved.values()) unseenQuantity(entry, observedSources);
            choices.add(options);
            cachedMatches = -1;
        }
    }

    int matchedItems() {
        if (cachedMatches < 0) cachedMatches = bestChoice(quantities, 0);
        return cachedMatches;
    }

    private int bestChoice(int[] matched, int group) {
        int best = 0;
        for (int i = 0; i < matched.length; i++) if (matched[i] >= conditions.get(i).minimumQuantity) best++;
        if (group == choices.size() || best == matched.length) return best;
        for (int[] contribution : choices.get(group)) {
            int[] chosen = matched.clone();
            for (int i = 0; i < chosen.length; i++) {
                chosen[i] = (int) Math.min(conditions.get(i).minimumQuantity, (long) chosen[i] + contribution[i]);
            }
            best = Math.max(best, bestChoice(chosen, group + 1));
            if (best == matched.length) break;
        }
        return best;
    }
}
