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
    private final List<Lot> available = new ArrayList<>();
    private final Set<Object> observed = Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
    private final Map<String, TreeMap<Integer, Integer>> observedSources = new HashMap<>();
    private final Set<String> observedContentSources = new HashSet<>();
    private final List<List<List<Lot>>> choices = new ArrayList<>();
    private final Selection report;
    private int cachedMatches = -1;

    FloorGenerationTrace(List<String> queries) {
        this(new SeedQueryPlan(queries));
    }

    FloorGenerationTrace(SeedQueryPlan plan) {
        this(plan, false);
    }

    FloorGenerationTrace(SeedQueryPlan plan, boolean forReport) {
        conditions = plan.itemConditions;
        report = forReport ? new Selection() : null;
    }

    /** Fixed reward identities are queryable even when their delivery requires a quest or boss kill. */
    void recordFloor(ContentPlan.Floor floor) {
        for (ContentPlan.Source source : floor.sources) {
            // Replay creates new descriptor objects, but not a new obtainable selection.
            if (!observedContentSources.add(source.id)) continue;
            for (GenerationPlan.Drop drop : source.guaranteed) recordDrop(drop);
            if (!source.options.isEmpty()) {
                recordChoiceBundles(source.options, SeedItemCondition.Entry::new);
            }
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
        if (addLot(available, entry, quantity)) cachedMatches = -1;
    }

    private static final class Lot {
        final SeedItemCondition.Entry entry;
        final int quantity;
        final java.util.BitSet eligible = new java.util.BitSet();

        Lot(SeedItemCondition.Entry entry, int quantity) {
            this.entry = entry;
            this.quantity = quantity;
        }
    }

    private boolean addLot(List<Lot> lots, SeedItemCondition.Entry entry, int quantity) {
        if (quantity <= 0) return false;
        Lot lot = new Lot(entry, quantity);
        for (int i = 0; i < conditions.size(); i++) {
            if (conditions.get(i).matchesIdentity(entry)) lot.eligible.set(i);
        }
        return !lot.eligible.isEmpty() && lots.add(lot);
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
        List<List<Lot>> options = new ArrayList<>();
        Map<T, SeedItemCondition.Entry> newlyObserved = new IdentityHashMap<>();
        for (List<T> option : items) {
            List<Lot> contribution = new ArrayList<>();
            Set<T> inOption = Collections.newSetFromMap(new IdentityHashMap<T, Boolean>());
            Map<String, TreeMap<Integer, Integer>> optionSources = new HashMap<>(observedSources);
            for (T item : option) if (item != null && !observed.contains(item) && inOption.add(item)) {
                SeedItemCondition.Entry entry = newlyObserved.computeIfAbsent(item, describe);
                int quantity = unseenQuantity(entry, optionSources);
                addLot(contribution, entry, quantity);
            }
            if (!contribution.isEmpty()) options.add(contribution);
        }
        if (!newlyObserved.isEmpty()) {
            observed.addAll(newlyObserved.keySet());
            for (SeedItemCondition.Entry entry : newlyObserved.values()) unseenQuantity(entry, observedSources);
            if (!options.isEmpty()) choices.add(options);
            cachedMatches = -1;
        }
    }

    int matchedItems() {
        if (cachedMatches < 0) {
            Selection best = report == null ? new Selection() : report;
            best.score = -1;
            choose(0, best);
            cachedMatches = best.score;
        }
        return cachedMatches;
    }

    private static final class Selection {
        int score;
        List<Set<String>> sources;
        final Set<String> highlights = new HashSet<>();
    }

    private void choose(int group, Selection best) {
        if (group == choices.size()) {
            new Allocation().solve(0, 0, best);
            return;
        }
        int size = available.size();
        for (List<Lot> option : choices.get(group)) {
            available.addAll(option);
            choose(group + 1, best);
            available.subList(size, available.size()).clear();
            if (best.score == conditions.size()) return;
        }
    }

    // A drop may match both a category and a particular item. Reassign earlier
    // matches along an augmenting path instead of counting the same unit twice.
    private final class Allocation {
        final List<Integer> order = new ArrayList<>();
        int[][] used = new int[available.size()][conditions.size()];
        int[] left = new int[available.size()];

        Allocation() {
            for (int j = 0; j < left.length; j++) left[j] = available.get(j).quantity;
            for (int i = 0; i < conditions.size(); i++) order.add(i);
            order.sort(java.util.Comparator.comparingInt(i -> conditions.get(i).titleQuantity()));
        }

        int assign(int row, int need, boolean[] seen) {
            if (seen[row]) return 0;
            seen[row] = true;
            for (int j = 0; j < left.length; j++) {
                if (!available.get(j).eligible.get(row)) continue;
                if (left[j] > 0) {
                    int moved = Math.min(need, left[j]);
                    left[j] -= moved;
                    used[j][row] += moved;
                    return moved;
                }
                for (int old = 0; old < conditions.size(); old++) {
                    if (used[j][old] == 0) continue;
                    int moved = assign(old, Math.min(need, used[j][old]), seen);
                    if (moved > 0) {
                        used[j][old] -= moved;
                        used[j][row] += moved;
                        return moved;
                    }
                }
            }
            return 0;
        }

        void solve(int index, int score, Selection best) {
            if (score + order.size() - index <= best.score) return;
            if (index == order.size()) {
                best.score = score;
                if (report != null) {
                    best.sources = new ArrayList<>();
                    best.highlights.clear();
                    for (int i = 0; i < conditions.size(); i++) {
                        Set<String> ids = new java.util.LinkedHashSet<>();
                        for (int j = 0; j < left.length; j++) if (used[j][i] > 0) {
                            for (Item.GenerationSource source : available.get(j).entry.sources) ids.add(source.id);
                        }
                        best.sources.add(ids);
                        if (!ids.isEmpty()) for (Lot lot : available) if (lot.eligible.get(i)) {
                            for (Item.GenerationSource source : lot.entry.sources) best.highlights.add(source.id);
                        }
                    }
                }
                return;
            }
            int row = order.get(index);
            int need = conditions.get(row).titleQuantity();
            int[] before = null;
            int[][] previous = null;
            if (need > 1) {
                long possible = 0;
                for (Lot lot : available) if (lot.eligible.get(row)) possible += lot.quantity;
                if (possible < need) {
                    solve(index + 1, score, best);
                    return;
                }
                before = left.clone();
                previous = new int[left.length][];
                for (int j = 0; j < left.length; j++) previous[j] = used[j].clone();
            }
            while (need > 0) {
                int moved = assign(row, need, new boolean[order.size()]);
                if (moved == 0) break;
                need -= moved;
            }
            if (need == 0) solve(index + 1, score + 1, best);
            if (before != null) {
                left = before;
                used = previous;
            }
            if (need > 0 || before != null) {
                int skip = index + 1;
                while (skip < order.size() && conditions.get(order.get(skip)).titleQuantity()
                        == conditions.get(row).titleQuantity() && sameLots(row, order.get(skip))) skip++;
                solve(skip, score, best);
            }
        }

        private boolean sameLots(int a, int b) {
            for (Lot lot : available) if (lot.eligible.get(a) != lot.eligible.get(b)) return false;
            return true;
        }
    }

    List<Set<String>> matchedRows() {
        if (report == null) return Collections.emptyList();
        matchedItems();
        return report.sources;
    }

    Set<String> matchedSources() {
        if (report == null) return Collections.emptySet();
        matchedItems();
        return report.highlights;
    }
}
