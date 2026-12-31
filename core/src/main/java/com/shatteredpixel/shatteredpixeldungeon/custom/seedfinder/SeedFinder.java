package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;


import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.CrystalKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.GoldenKey;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CeremonialCandle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Embers;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.ArrayDeque;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class SeedFinder {

    private static String text(String key, Object... args) {
        return Messages.get(SeedFinder.class, key, args);
    }

    static String previewTitle(SeedItemCondition.Entry entry) {
        String name = entry.name;
        if (entry.level != 0) name = Messages.format("%s %+d", name, entry.level);
        if (entry.quantity > 1) name = Messages.format("%s x%d", name, entry.quantity);
        return name;
    }

    enum Condition {ANY, ALL}
    enum FINDING {STOP,CONTINUE}
    public enum Algorithm {SEQUENTIAL, RANDOM, GENETIC, PARTICLE_SWARM, SIMULATED_ANNEALING, HILL_CLIMB}

    public static volatile FINDING findingStatus = FINDING.STOP;
    private static final AtomicInteger activeSearches = new AtomicInteger();

    public static boolean isSearching() {
        return activeSearches.get() > 0 || findingStatus == FINDING.CONTINUE;
    }
    private boolean fastEvaluation;
    private SeedQueryPlan queryPlan;
    private boolean generatedFloors;
    private volatile boolean cancelled;
    private boolean reportingBestResult;
    private SearchState finalSearchState;
    SeedResult details;
    private int workers = 1;
    private SeedFinder searchOwner;
    public void cancel() {
        cancelled = true;
    }

    private boolean cancellationRequested() {
        return cancelled || searchOwner != null && searchOwner.cancelled || Thread.currentThread().isInterrupted();
    }
    public static final Object DUNGEON_LOCK = new Object();

    public static class Options {
        public static int floors;
        public static Condition condition;
        public static long seed;
        public static boolean randomMode;
    }

    public interface ProgressListener {
        void onProgress(SearchState state);
    }

    public static class SearchState {
        public long fastSearched;
        public long preciseSearched;
        public long searched;
        public long qualified;
        public long elapsedMillis;
        public int bestScore;
        public String currentSeed;
        public String bestSeed;
        public String bestCode;
        public String algorithm;
        public int workers = 1;

        public String summary() {
            StringBuilder builder = new StringBuilder();
            builder.append(Messages.get(SeedFinder.class, "searching")).append("\n");
            builder.append(Messages.get(SeedFinder.class, "current_seed")).append(currentSeed == null ? "-" : currentSeed).append("\n");
            builder.append(Messages.get(SeedFinder.class, "algorithm")).append(algorithm == null ? "-" : Messages.get(SeedFinder.class, "algorithm_" + algorithm.toLowerCase())).append("\n");
            builder.append(Messages.get(SeedFinder.class, "elapsed")).append(elapsedMillis / 1000f).append(Messages.get(SeedFinder.class, "seconds")).append("\n");
            builder.append(Messages.get(SeedFinder.class, "best_score")).append(bestScore).append("%\n");
            if (bestSeed != null) {
                builder.append(Messages.get(SeedFinder.class, "candidate")).append(bestCode).append(" (").append(bestSeed).append(")");
            } else {
                builder.append(Messages.get(SeedFinder.class, "candidate")).append("-");
            }
            return builder.toString();
        }
    }

    private static class Report {
        final int floors;
        final String body;

        Report(int floors, String body) {
            this.floors = floors;
            this.body = body;
        }
    }

    private static class MatchResult {
        final String seed;
        final int matched;
        final int total;
        final int score;
        final int upperBoundScore;
        final HeroClass heroClass;
        final boolean fastOnly;
        final int deferred;
        final EnumMap<HeroClass, Report> reports = new EnumMap<>(HeroClass.class);

        MatchResult(String seed, int matched, int total) {
            this(seed, matched, total, HeroClass.WARRIOR);
        }

        MatchResult(String seed, int matched, int total, HeroClass heroClass) {
            this(seed, matched, total, heroClass, false);
        }

        MatchResult(String seed, int matched, int total, HeroClass heroClass, boolean fastOnly) {
            this(seed, matched, total, heroClass, fastOnly, 0);
        }

        MatchResult(String seed, int matched, int total, HeroClass heroClass, boolean fastOnly, int deferred) {
            this.seed = seed;
            this.matched = matched;
            this.total = total;
            this.score = percent(matched, total);
            this.upperBoundScore = percent(matched + deferred, total);
            this.heroClass = heroClass == null ? HeroClass.WARRIOR : heroClass;
            this.fastOnly = fastOnly;
            this.deferred = deferred;
        }

        private static int percent(int matches, int total) {
            return matches >= total ? 100 : Math.min(99, Math.round(100f * matches / total));
        }
    }

    private static class SearchMemory {
        final Algorithm algorithm;
        final PriorityQueue<MatchResult> elites = new PriorityQueue<>(Comparator.comparingInt(a -> a.score));
        long sequential = Random.Long(DungeonSeed.TOTAL_SEEDS);
        final long[] currentSeed;
        final int[] currentScore;
        final long[] localBestSeed;
        final int[] localBestScore;
        final long[] velocity;
        final int[] failedSteps;
        final int[] hillRadius;
        final float[] temperature;

        SearchMemory(Algorithm algorithm, int threads) {
            this.algorithm = algorithm;
            currentSeed = new long[threads];
            currentScore = new int[threads];
            localBestSeed = new long[threads];
            localBestScore = new int[threads];
            velocity = new long[threads];
            failedSteps = new int[threads];
            hillRadius = new int[threads];
            temperature = new float[threads];
            for (int i = 0; i < threads; i++) {
                currentSeed[i] = Random.Long(DungeonSeed.TOTAL_SEEDS);
                localBestSeed[i] = currentSeed[i];
                localBestScore[i] = -1;
                velocity[i] = Random.IntRange(-65536, 65536);
                hillRadius[i] = 1 << 18;
                temperature[i] = 40f;
            }
        }
    }

    static class HeapItem {
        public Item item;
        public Heap heap;
        final SeedItemCondition.Entry entry;
        final boolean cursed;
        final Type type;
        final int price;

        public HeapItem(Item item, Heap heap) {
            this.item = item;
            this.heap = heap;
            entry = new SeedItemCondition.Entry(item);
            cursed = item.cursed && (item instanceof Ring || item instanceof Wand
                    || item instanceof Weapon && ((Weapon) item).hasGoodEnchant()
                    || item instanceof Armor && ((Armor) item).hasGoodGlyph());
            type = heap.type;
            price = type == Type.FOR_SALE ? heap.salePrice() : 0;
        }

        HeapItem(GenerationPlan.Drop drop, Type type, int price) {
            entry = new SeedItemCondition.Entry(drop);
            GenerationPlan.Equipment equipment = drop.attributes;
            cursed = equipment != null && equipment.cursed && (Ring.class.isAssignableFrom(drop.type)
                    || Wand.class.isAssignableFrom(drop.type)
                    || equipment.enchantment != null && !Arrays.asList(Weapon.Enchantment.curses).contains(equipment.enchantment)
                    || equipment.glyph != null && !Arrays.asList(Armor.Glyph.curses).contains(equipment.glyph));
            this.type = type;
            this.price = price;
        }

        HeapItem(SeedItemCondition.Entry entry) {
            this.entry = entry;
            cursed = false;
            type = Type.HEAP;
            price = 0;
        }
    }

    List<Class<? extends Item>> blacklist;
    ArrayList<String> itemList;
    ArrayList<String> itemLists;
    ArrayList<String> talentLists;
    private SeedQuery structuredQuery;
    private Set<String> highlightedSources = Collections.emptySet();
    private final List<Talent> negativePool;
    public SeedFinder() {
        negativePool = Collections.unmodifiableList(new ArrayList<>(Talent.currentNegativeTalentPool()));
    }

    private SeedFinder(SeedFinder owner) {
        negativePool = owner.negativePool;
        searchOwner = owner;
        structuredQuery = owner.structuredQuery.copy();
        itemList = new ArrayList<>(structuredQuery.itemConditions());
        talentLists = new ArrayList<>(structuredQuery.negativeTalentConditions());
        queryPlan = owner.itemQueryPlan();
    }

    private boolean isHighlighted(SeedItemCondition.Entry entry) {
        for (Item.GenerationSource source : entry.sources) {
            if (highlightedSources.contains(source.id)) return true;
        }
        return false;
    }

    private String reportTitle(SeedItemCondition.Entry entry) {
        String title = previewTitle(entry);
        return isHighlighted(entry) ? "_" + title + "_" : title;
    }

    private void addTextItems(String caption, ArrayList<HeapItem> items, StringBuilder builder) {
        if (!items.isEmpty()) {
            builder.append(caption).append(":\n");

            for (HeapItem item : items) {
                int line = builder.length();
                builder.append("- ");
                if (item.cursed) builder.append(Messages.get(this, "cursed"));
                builder.append(reportTitle(item.entry));
                if (item.type == Type.FOR_SALE)
                    builder.append("(").append(item.price).append(Messages.get(this, "gold")).append(")");
                else if (item.type != Type.HEAP)
                    builder.append(" (").append(Messages.get(Heap.class,
                            item.type.name().toLowerCase(Locale.ROOT)).toLowerCase(Locale.ROOT)).append(")");

                if (details != null) details.reportIcons.put(builder.substring(line), item.entry.type);
                builder.append("\n");
            }

            builder.append("\n");
        }
    }

    private static String optionTitle(List<String> wanted, String title, String... aliases) {
        if (wanted.isEmpty()) return title;
        List<String> names = new ArrayList<>(Arrays.asList(aliases));
        names.add(title);
        return SeedQueryMatcher.matchesSelected(names, wanted, false) ? "_" + title + "_" : title;
    }

    static List<String> negativeSlot(List<String> wanted, int index) {
        if (wanted.size() == 4) return Collections.singletonList(wanted.get(index / 2));
        return wanted.size() == 1 && index >= 2 ? Collections.emptyList() : wanted;
    }

    public void findSeed(boolean stop){
        if(!stop){
            findingStatus = FINDING.STOP;
        }
    }

    public String findSeed(String[] wanted, int floor) {
        return findSeed(wanted, floor, null);
    }

    public String findSeed(String[] wanted, int floor, ProgressListener listener) {
        floor = Math.max(0, Math.min(25, floor));
        itemLists = new ArrayList<>(Arrays.asList(wanted));
        itemList = new ArrayList<>();
        talentLists = new ArrayList<>();
        Options.randomMode = SPDSettings.randomMode() || itemLists.removeIf(i ->
                i.equalsIgnoreCase("random mode")
                        || i.equalsIgnoreCase("randommode")
                        || i.contains("随机模式"));
        int cnt=0;
        for(String i:itemLists){
            if(cnt==0){
                if(i.contains("Negative Talent")){
                    cnt=1;
                    //continue;
                }else{itemList.add(i);}
            }else{
                talentLists.add(i);
            }
        }
        findingStatus = FINDING.CONTINUE;
        Options.condition = Condition.ALL;
        queryPlan = new SeedQueryPlan(itemList);
        try {
            MatchResult result = searchSeeds(floor, listener);
            return result == null ? "NONE" : logMatchItems(result, floor, result.heroClass);
        } finally {
            findingStatus = FINDING.STOP;
        }
    }

    public String findSeed(SeedQuery query) {
        return findSeed(query, null);
    }

    public synchronized String findSeed(SeedQuery query, ProgressListener listener) {
        if (cancelled) return text("cancelled");
        if (query == null) {
            return "NONE";
        }
        query = query.copy();
        String error = validateQuery(query, negativePool);
        if (error != null) return error;
        structuredQuery = query;
        itemList = new ArrayList<>(query.itemConditions());
        queryPlan = SeedQueryPlan.from(structuredQuery);
        talentLists = new ArrayList<>(query.negativeTalentConditions());
        activeSearches.incrementAndGet();
        try {
            MatchResult result = searchStructuredSeeds(query.floorLimit(), listener);
            if (result == null || result.seed == null) {
                return cancelled ? text("no_candidate") : text("no_match");
            }
            reportingBestResult = true;
            String prefix = cancelled ? text("cancelled_best") + "\n\n" : "";
            if (details != null) {
                details.score = result.score;
                if (query.baseClassMode() == SeedQuery.BaseClassMode.ANY)
                    details.profiles.keySet().retainAll(Collections.singleton(result.heroClass));
            }
            if (query.baseClassMode() == SeedQuery.BaseClassMode.ALL) {
                return prefix + logSeedProfiles(result.seed, query.floorLimit(), result.score, query, result);
            }
            return prefix + text("base_class") + result.heroClass.title() + "\n"
                    + logMatchItems(result, query.floorLimit(), result.heroClass);
        } finally {
            activeSearches.decrementAndGet();
            reportingBestResult = false;
            structuredQuery = null;
        }
    }

    public static String validateQuery(SeedQuery query) {
        return validateQuery(query, Talent.currentNegativeTalentPool());
    }

    private static String validateQuery(SeedQuery query, List<Talent> negativePool) {
        if (query == null) return text("query_missing");
        if (query.itemConditions().isEmpty() && query.negativeTalentConditions().isEmpty()
                && query.randomSubclassConditions().isEmpty() && query.randomArmorAbilityConditions().isEmpty()) {
            return text("conditions_missing");
        }
        if (query.floorLimit() == 0 && !query.itemConditions().isEmpty()) {
            return text("floor_missing");
        }
        if (!query.randomMode() && (!query.randomSubclassConditions().isEmpty() || !query.randomArmorAbilityConditions().isEmpty())) {
            return text("random_conditions_require_mode");
        }
        String itemError = SeedItemValidator.validate(query.itemConditions());
        if (itemError != null) return itemError;
        List<String> pool = new ArrayList<>();
        for (Talent talent : negativePool) pool.add(talent.title());
        for (String wanted : query.negativeTalentConditions()) {
            if (!"**".equals(wanted.trim()) && !SeedQueryMatcher.matchesSelected(pool, Collections.singletonList(wanted), false)) {
                return text("negative_talent_not_in_pool", wanted);
            }
        }
        return null;
    }

    private MatchResult searchStructuredSeeds(int floors, ProgressListener listener) {
        int width = SPDSettings.seedFinderThreads() ? Runtime.getRuntime().availableProcessors() : 1;
        return searchStructuredSeeds(floors, listener, new java.util.Random(), width, -1);
    }

    // The finite form is for replaying a fixed stream. Live searches never have a candidate quota.
    private MatchResult searchStructuredSeeds(int floors, ProgressListener listener,
                                              java.util.Random seeds, int width, int remaining) {
        long start = System.nanoTime();
        long deadline = start + TimeUnit.SECONDS.toNanos(Math.max(1, SPDSettings.seedFinderTimeLimit()));
        int threshold = SPDSettings.seedFinderThreshold();
        workers = Math.max(1, width);
        SeedLens lens = SeedLens.compile(structuredQuery, itemQueryPlan(), classesForQuery(structuredQuery),
                negativePool, threshold);
        int batchSize = lens == null ? 1 : lens.batchSize();
        int window = lens == null || workers == 1 ? workers : workers * 2;
        // A random walk with a stride coprime to 26^9 visits every seed once, without a visited set.
        final long space = DungeonSeed.TOTAL_SEEDS;
        long cursor = 0, step = 0;
        if (remaining < 0) {
            cursor = (seeds.nextLong() & Long.MAX_VALUE) % space;
            do {
                step = ((seeds.nextLong() & Long.MAX_VALUE) % space) | 1;
            } while (step % 13 == 0);
        }
        long checked = 0, qualified = 0, precise = 0, lastUpdate = start;
        MatchResult best = null;
        ExecutorService executor = workers == 1 ? null : Executors.newFixedThreadPool(workers, task -> {
            Thread thread = new Thread(task, "seed-finder-candidate");
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        });
        ArrayDeque<FutureTask<Batch>> pending = new ArrayDeque<>();
        Batch recycle = null;
        try {
            while (!cancellationRequested() && System.nanoTime() < deadline) {
                // Only a bounded window of batches may be in flight. Consume in submission order
                // so ties and the first full match are independent of scheduling.
                while (pending.size() < window && remaining != 0 && !cancellationRequested()
                        && System.nanoTime() < deadline) {
                    Batch batch = recycle == null ? new Batch(batchSize) : recycle;
                    recycle = null;
                    int count = remaining < 0 ? batchSize : Math.min(batchSize, remaining);
                    if (remaining > 0) remaining -= count;
                    for (int i = 0; i < count; i++) {
                        if (remaining < 0) {
                            batch.seeds[i] = cursor;
                            cursor += step;
                            if (cursor >= space) cursor -= space;
                        } else {
                            batch.seeds[i] = Math.floorMod(seeds.nextLong(), space);
                        }
                    }
                    FutureTask<Batch> task = new FutureTask<>(() -> batch.evaluate(lens, count, floors, threshold));
                    pending.addLast(task);
                    if (executor == null) task.run();
                    else executor.execute(task);
                }
                if (pending.isEmpty()) break;
                Batch batch;
                try {
                    long wait = deadline - System.nanoTime();
                    if (wait <= 0) break;
                    batch = pending.peekFirst().get(Math.min(wait, TimeUnit.MILLISECONDS.toNanos(50)),
                            TimeUnit.NANOSECONDS);
                } catch (TimeoutException waiting) {
                    continue;
                }
                pending.removeFirst();
                if (batch == null) break;
                recycle = batch;
                checked += batch.checked;
                qualified += batch.qualified;
                precise += batch.precise;
                if (batch.best != null && better(batch.best, best)) best = batch.best;
                if (best != null && !best.fastOnly && best.matched == best.total) break;
                long now = System.nanoTime();
                if (listener != null && batch.checked > 0 && now - lastUpdate >= TimeUnit.MILLISECONDS.toNanos(500)) {
                    lastUpdate = now;
                    listener.onProgress(buildState(0, 0, TimeUnit.NANOSECONDS.toMillis(now - start),
                            batch.seeds[batch.checked - 1], best, Algorithm.RANDOM));
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw new IllegalStateException("Candidate evaluation failed", cause);
        } finally {
            for (FutureTask<Batch> task : pending) task.cancel(true);
            if (executor != null) {
                executor.shutdownNow();
                boolean interrupted = Thread.interrupted();
                try {
                    while (true) {
                        try {
                            if (executor.awaitTermination(1, TimeUnit.SECONDS)) break;
                        } catch (InterruptedException retry) {
                            interrupted = true;
                        }
                    }
                } finally {
                    if (interrupted) Thread.currentThread().interrupt();
                }
            }
        }

        // Render only the winner, and take the reported score from the current Java rules.
        if (best != null) {
            reportingBestResult = true;
            try {
                MatchResult verified = evaluateSeed(best.seed, floors);
                if (best.fastOnly && generatedFloors) precise++;
                if (!best.fastOnly && best.score >= threshold) qualified--;
                if (verified.score >= threshold) qualified++;
                best = verified;
            } finally {
                reportingBestResult = false;
            }
        }
        finalSearchState = buildState(checked, qualified, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start),
                -1, best, Algorithm.RANDOM);
        finalSearchState.preciseSearched = precise;
        if (listener != null) listener.onProgress(finalSearchState);
        return best;
    }

    private static boolean better(MatchResult candidate, MatchResult best) {
        return best == null || (candidate.fastOnly != best.fastOnly ? !candidate.fastOnly : candidate.matched > best.matched);
    }

    private final class Batch {
        final long[] seeds;
        final long[] out = new long[SeedLens.RESULT_SIZE];
        int checked, qualified, precise;
        MatchResult best;
        SeedFinder worker;

        Batch(int size) {
            seeds = new long[size];
        }

        Batch evaluate(SeedLens lens, int count, int floors, int threshold) {
            if (cancellationRequested()) return null;
            if (lens != null && lens.batch(seeds, count, out)) {
                checked = (int) out[SeedLens.CHECKED];
                qualified = (int) out[SeedLens.QUALIFIED];
                precise = (int) out[SeedLens.PRECISE];
                best = new MatchResult(Long.toString(seeds[(int) out[SeedLens.BEST]]),
                        (int) out[SeedLens.MATCHED], (int) out[SeedLens.WEIGHT],
                        HeroClass.values()[(int) out[SeedLens.HERO]], out[SeedLens.DEFERRED] != 0);
                return this;
            }

            // Unsupported queries or a rejected native batch replay the very same seeds in Java.
            if (worker == null) worker = new SeedFinder(SeedFinder.this);
            checked = qualified = precise = 0;
            best = null;
            for (int i = 0; i < count && !cancellationRequested(); i++) {
                String seed = Long.toString(seeds[i]);
                MatchResult candidate = worker.evaluateSeedFast(seed, floors);
                if (!itemList.isEmpty() && candidate.upperBoundScore >= threshold) {
                    candidate = worker.evaluateSeed(seed, floors);
                }
                if (cancellationRequested()) break;
                checked++;
                if (worker.generatedFloors) precise++;
                if (!candidate.fastOnly && candidate.score >= threshold) qualified++;
                if (better(candidate, best)) best = candidate;
                if (!candidate.fastOnly && candidate.matched == candidate.total) break;
            }
            return this;
        }
    }

    public synchronized String viewSeed(SeedQuery query) {
        if (cancelled) return text("cancelled");
        if (query == null || query.seedText().isEmpty()) {
            return "NONE";
        }
        Long parsedSeed = parseSeedText(query.seedText());
        if (parsedSeed == null) {
            return text("invalid_seed");
        }
        query = query.copy();
        structuredQuery = query;
        long seed = parsedSeed;
        try {
            return logSeedProfiles(Long.toString(seed), query.floorLimit(), -1, query);
        } finally {
            structuredQuery = null;
        }
    }

    /** Parses only the seed formats exposed by the seed finder view action. */
    public static Long parseSeedText(String seedText) {
        if (seedText == null || seedText.trim().isEmpty()) {
            return null;
        }
        String compact = seedText.trim().replaceAll("\\s+", "");
        if (compact.matches("[A-Za-z]{3}-[A-Za-z]{3}-[A-Za-z]{3}")
                || compact.matches("[A-Za-z]{9}")) {
            try {
                String formatted = DungeonSeed.formatText(compact.toUpperCase(Locale.ROOT));
                return DungeonSeed.convertFromText(formatted);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        if (compact.matches("\\d+")) {
            try {
                long seed = Long.parseLong(compact);
                return seed >= 0 && seed < DungeonSeed.TOTAL_SEEDS ? seed : null;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private String logSeedProfiles(String seed, int floors, int matchScore, SeedQuery query) {
        return logSeedProfiles(seed, floors, matchScore, query, null);
    }

    private String logSeedProfiles(String seed, int floors, int matchScore, SeedQuery query, MatchResult match) {
        StringBuilder result = new StringBuilder();
        for (HeroClass heroClass : classesForQuery(query)) {
            if (cancelled && !reportingBestResult) { result.append("\n").append(text("cancelled")); break; }
            if (result.length() > 0) {
                result.append("\n\n");
            }
            result.append(text("base_class")).append(heroClass.title()).append("\n");
            result.append(match == null ? logSeedItems(seed, floors, matchScore, heroClass)
                    : logMatchItems(match, floors, heroClass));
        }
        return result.toString();
    }

    private List<HeroClass> classesForQuery(SeedQuery query) {
        ArrayList<HeroClass> classes = new ArrayList<>();
        switch (query.baseClassMode()) {
            case SPECIFIC:
                classes.add(query.specificClass());
                break;
            case ANY:
            case ALL:
                classes.addAll(HeroRandomizer.randomModeClasses());
                break;
        }
        return classes;
    }

    private MatchResult searchSeeds(int floor, ProgressListener listener) {
        long start = System.nanoTime();
        long deadline = start + TimeUnit.SECONDS.toNanos(Math.max(1, SPDSettings.seedFinderTimeLimit()));
        int threshold = SPDSettings.seedFinderThreshold();
        Algorithm algorithm = Algorithm.values()[SPDSettings.seedFinderAlgorithm()];
        // The legacy algorithms update one shared search history in sequence.
        workers = 1;
        SearchMemory memory = new SearchMemory(algorithm, workers);
        Set<Long> visited = new HashSet<>();
        long qualified = 0, lastUpdate = start;
        MatchResult best = null;
        while (findingStatus == FINDING.CONTINUE && !cancellationRequested() && System.nanoTime() < deadline) {
            long seed = nextSeed(memory, 0, visited, best);
            MatchResult candidate = evaluateSeed(Long.toString(seed), floor);
            if (cancellationRequested() || findingStatus != FINDING.CONTINUE) {
                visited.remove(seed);
                break;
            }
            if (candidate.score >= threshold) qualified++;
            if (best == null || candidate.score > best.score) best = candidate;
            if (candidate.matched == candidate.total) break;
            updateSearchMemory(memory, 0, seed, candidate, best);
            long now = System.nanoTime();
            if (listener != null && (visited.size() == 1 || now - lastUpdate >= TimeUnit.MILLISECONDS.toNanos(500))) {
                lastUpdate = now;
                listener.onProgress(buildState(0, 0, TimeUnit.NANOSECONDS.toMillis(now - start), seed, best, algorithm));
            }
        }
        if (listener != null) {
            listener.onProgress(buildState(visited.size(), qualified, TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start),
                    -1, best, algorithm));
        }
        return best;
    }

    private long nextSeed(SearchMemory memory, int worker, Set<Long> visited, MatchResult best) {
        long seed;
        int attempts = 0;
        while (true) {
            switch (memory.algorithm) {
                case SEQUENTIAL:
                    seed = Math.floorMod(memory.sequential++, DungeonSeed.TOTAL_SEEDS);
                    break;
                case GENETIC:
                    seed = geneticSeed(memory);
                    break;
                case PARTICLE_SWARM:
                    seed = particleSeed(memory, worker, best);
                    break;
                case SIMULATED_ANNEALING:
                    seed = annealSeed(memory, worker);
                    break;
                case HILL_CLIMB:
                    seed = climbSeed(memory, worker);
                    break;
                case RANDOM:
                default:
                    seed = Random.Long(DungeonSeed.TOTAL_SEEDS);
                    break;
            }
            if (visited.add(seed)) {
                return seed;
            }
            if (++attempts > 32) {
                do {
                    seed = Random.Long(DungeonSeed.TOTAL_SEEDS);
                } while (!visited.add(seed));
                return seed;
            }
        }
    }

    private long geneticSeed(SearchMemory memory) {
        ArrayList<MatchResult> parents = elites(memory);
        if (parents.size() < 2) {
            return Random.Long(DungeonSeed.TOTAL_SEEDS);
        }
        MatchResult parentA = tournament(parents);
        MatchResult parentB = tournament(parents);
        long a = Long.parseLong(parentA.seed);
        long b = Long.parseLong(parentB.seed);
        int split = Random.IntRange(8, 41);
        long lowMask = (1L << split) - 1L;
        long child = (a & lowMask) | (b & ~lowMask);

        int mutations = 1 + Random.Int(3);
        for (int i = 0; i < mutations; i++) {
            child ^= 1L << Random.Int(43);
        }
        if (Random.Int(3) == 0) {
            child += Random.IntRange(-65536, 65536);
        }
        return Math.floorMod(child, DungeonSeed.TOTAL_SEEDS);
    }

    private ArrayList<MatchResult> elites(SearchMemory memory) {
        return new ArrayList<>(memory.elites);
    }

    private MatchResult tournament(ArrayList<MatchResult> parents) {
        MatchResult best = Random.element(parents);
        for (int i = 0; i < 2; i++) {
            MatchResult candidate = Random.element(parents);
            if (candidate.score > best.score) {
                best = candidate;
            }
        }
        return best;
    }

    private long particleSeed(SearchMemory memory, int worker, MatchResult globalBest) {
        long position = memory.currentSeed[worker];
        long personalBest = memory.localBestSeed[worker];
        long socialBest = globalBest != null && globalBest.seed != null ? Long.parseLong(globalBest.seed) : personalBest;

        long cognitive = clampStep(personalBest - position) / 2L;
        long social = clampStep(socialBest - position) / 2L;
        long inertia = memory.velocity[worker] * 3L / 5L;
        memory.velocity[worker] = clampStep(inertia + cognitive + social + Random.IntRange(-32768, 32768));

        long seed = position + memory.velocity[worker];
        if (Random.Int(5) == 0) {
            seed ^= 1L << Random.Int(43);
        }
        return Math.floorMod(seed, DungeonSeed.TOTAL_SEEDS);
    }

    private long annealSeed(SearchMemory memory, int worker) {
        long seed = memory.currentSeed[worker];
        int radius = Math.max(128, Math.round(memory.temperature[worker] * 4096f));
        seed += Random.IntRange(-radius, radius);
        if (Random.Int(3) == 0) {
            seed ^= 1L << Random.Int(43);
        }
        return Math.floorMod(seed, DungeonSeed.TOTAL_SEEDS);
    }

    private long climbSeed(SearchMemory memory, int worker) {
        if (memory.failedSteps[worker] > 8) {
            memory.failedSteps[worker] = 0;
            memory.hillRadius[worker] = 1 << 18;
            return Random.Long(DungeonSeed.TOTAL_SEEDS);
        }
        long seed = memory.localBestSeed[worker];
        int radius = Math.max(64, memory.hillRadius[worker]);
        seed += Random.IntRange(-radius, radius);
        seed ^= 1L << Random.Int(Math.min(43, Math.max(6, 32 - memory.failedSteps[worker])));
        return Math.floorMod(seed, DungeonSeed.TOTAL_SEEDS);
    }

    private long clampStep(long value) {
        long max = 1L << 24;
        if (value > max) {
            return max;
        } else if (value < -max) {
            return -max;
        }
        return value;
    }

    private void updateSearchMemory(SearchMemory memory, int worker, long seed, MatchResult result, MatchResult globalBest) {
        if (result.score > memory.localBestScore[worker]) {
            memory.localBestScore[worker] = result.score;
            memory.localBestSeed[worker] = seed;
            memory.failedSteps[worker] = 0;
            memory.hillRadius[worker] = Math.max(64, memory.hillRadius[worker] / 2);
        } else {
            memory.failedSteps[worker]++;
            if (memory.algorithm == Algorithm.HILL_CLIMB && memory.failedSteps[worker] % 3 == 0) {
                memory.hillRadius[worker] = Math.max(64, memory.hillRadius[worker] / 2);
            }
        }

        if (memory.algorithm == Algorithm.SIMULATED_ANNEALING) {
            int delta = result.score - memory.currentScore[worker];
            boolean accept = delta >= 0 || Random.Float() < Math.exp(delta / Math.max(1f, memory.temperature[worker]));
            if (accept) {
                memory.currentSeed[worker] = seed;
                memory.currentScore[worker] = result.score;
            }
            memory.temperature[worker] = Math.max(1f, memory.temperature[worker] * 0.985f);
            if (memory.failedSteps[worker] > 12) {
                memory.currentSeed[worker] = globalBest != null && globalBest.seed != null ? Long.parseLong(globalBest.seed) : Random.Long(DungeonSeed.TOTAL_SEEDS);
                memory.currentScore[worker] = globalBest != null ? globalBest.score : 0;
                memory.temperature[worker] = 25f;
                memory.failedSteps[worker] = 0;
            }
        } else {
            memory.currentSeed[worker] = seed;
            memory.currentScore[worker] = result.score;
        }

        rememberElite(memory, result);
    }

    private void rememberElite(SearchMemory memory, MatchResult result) {
        if (memory.elites.size() < 32) {
            memory.elites.add(result);
        } else if (memory.elites.peek().score < result.score) {
            memory.elites.poll();
            memory.elites.add(result);
        }
    }

    private SearchState buildState(long searched, long qualified, long elapsed, long currentSeed, MatchResult best, Algorithm algorithm) {
        SearchState state = new SearchState();
        state.fastSearched = searched;
        state.searched = searched;
        state.qualified = qualified;
        state.elapsedMillis = elapsed;
        state.algorithm = algorithm.name();
        state.workers = workers;
        state.currentSeed = currentSeed >= 0 ? Long.toString(currentSeed) : null;
        if (best != null && best.seed != null) {
            state.bestScore = best.score;
            state.bestSeed = best.seed;
            state.bestCode = DungeonSeed.convertToCode(Long.parseLong(best.seed));
        }
        return state;
    }

    private synchronized MatchResult evaluateSeed(String seed, int floors) {
        if (structuredQuery != null) return evaluateSeedLocked(seed, floors);
        synchronized (DUNGEON_LOCK) {
            return evaluateSeedLocked(seed, floors);
        }
    }

    /** Evaluates only the safe pre-floor portion used to shortlist structured queries. */
    private MatchResult evaluateSeedFast(String seed, int floors) {
        boolean previous = fastEvaluation;
        fastEvaluation = true;
        try {
            return evaluateSeed(seed, floors);
        } finally {
            fastEvaluation = previous;
        }
    }

    private MatchResult evaluateSeedLocked(String seed, int floors) {
        floors = Math.max(0, Math.min(25, floors));
        generatedFloors = false;
        if (structuredQuery == null) {
            return evaluateSeedForClassLocked(seed, floors, HeroClass.WARRIOR);
        }

        List<HeroClass> classes = classesForQuery(structuredQuery);

        MatchResult combined = null;
        for (HeroClass heroClass : classes) {
            MatchResult candidate = evaluateSeedForClassLocked(seed, floors, heroClass);
            if (combined == null) {
                combined = candidate;
            } else if (structuredQuery.baseClassMode() == SeedQuery.BaseClassMode.ALL) {
                MatchResult previous = combined;
                combined = new MatchResult(seed, previous.matched + candidate.matched,
                        combined.total + candidate.total, candidate.heroClass, combined.fastOnly || candidate.fastOnly,
                        combined.deferred + candidate.deferred);
                combined.reports.putAll(previous.reports);
                combined.reports.putAll(candidate.reports);
            } else if (candidate.matched > combined.matched) {
                combined = candidate;
            }
            if (structuredQuery.baseClassMode() == SeedQuery.BaseClassMode.ANY
                    && combined.matched == combined.total && !combined.fastOnly) break;
        }
        return combined == null ? new MatchResult(seed, 0, 1) : combined;
    }

    private MatchResult evaluateSeedForClassLocked(String seed, int floors, HeroClass evaluationClass) {
        SeedQueryPlan plan = itemQueryPlan();
        int matched = 0;
        int total = itemList.size() + (structuredQuery == null ? talentLists.size()
                : SeedQueryMatcher.negativeConditionWeight(talentLists));
        Long runSeed = parseSeedText(seed);
        if (runSeed == null) throw new IllegalArgumentException("Invalid candidate seed: " + seed);
        boolean mode = structuredQuery != null ? structuredQuery.randomMode() : Options.randomMode;
        HeroRandomizer.Options profile = null;
        if (structuredQuery != null) {
            total += randomConditionWeight(structuredQuery.randomSubclassConditions(),
                    structuredQuery.requireAllRandomOptions());
            total += randomConditionWeight(structuredQuery.randomArmorAbilityConditions(),
                    structuredQuery.requireAllRandomOptions());
            if (!talentLists.isEmpty()) {
                matched += SeedQueryMatcher.matchedNegativeConditionScore(negativeTalentNames(runSeed), talentLists);
            }
            if (structuredQuery.randomMode() && (!structuredQuery.randomSubclassConditions().isEmpty()
                    || !structuredQuery.randomArmorAbilityConditions().isEmpty())) {
                profile = HeroRandomizer.optionsForRun(runSeed, evaluationClass, mode, false);
                matched += matchRandomProfileConditions(structuredQuery, profile);
            }
            if (itemList.isEmpty()) return new MatchResult(seed, matched, total, evaluationClass);
            if (fastEvaluation) return new MatchResult(seed, matched, total, evaluationClass, true, itemList.size());
        }
        if (profile == null) profile = HeroRandomizer.optionsForRun(runSeed, evaluationClass, mode, false);
        mode = profile.randomMode;
        if (structuredQuery == null && !talentLists.isEmpty()) {
            if (mode) {
                ArrayList<String> names = randomModeTalentNames(runSeed, profile);
                for (String wanted : talentLists) if (matchesTalent(wanted, names)) matched++;
            } else {
                List<String> names = negativeTalentNames(runSeed);
                for (int i = 0; i < talentLists.size(); i++) {
                    String wanted = talentLists.get(i).toLowerCase(Locale.ROOT);
                    if (talentLists.size() == 1 || talentLists.size() == 4) {
                        int start = talentLists.size() == 1 ? 0 : 2 * i;
                        if (wanted.contains("**") || wanted.contains(names.get(start))
                                || wanted.contains(names.get(start + 1))) matched++;
                    } else if (names.contains(wanted)) matched++;
                }
            }
        }
        if (fastEvaluation) {
            boolean impossible = Math.round(100f * (matched + itemList.size()) / Math.max(1, total))
                    < SPDSettings.seedFinderThreshold();
            return new MatchResult(seed, matched, total, evaluationClass, true, impossible ? 0 : itemList.size());
        }
        if (itemList.isEmpty()) return new MatchResult(seed, matched, total, evaluationClass);

        return evaluateContentSeed(runSeed, floors, evaluationClass, profile, matched, total, plan);
    }

    private MatchResult evaluateContentSeed(long seed, int floors, HeroClass heroClass,
            HeroRandomizer.Options profile, int matched, int total, SeedQueryPlan plan) {
        ContentPlan.Run run = new ContentPlan.Run(seed, challenges(), heroClass, profile.randomMode);
        boolean scoringOnly = searchOwner != null && !reportingBestResult;
        FloorGenerationTrace trace = new FloorGenerationTrace(plan, !scoringOnly);
        if (scoringOnly) {
            int hits = 0;
            for (int depth = 1; depth <= floors && hits < itemList.size() && !cancellationRequested(); depth++) {
                trace.recordFloor(run.nextFloor());
                generatedFloors = true;
                hits = trace.matchedItems();
            }
            return new MatchResult(Long.toString(seed), matched + hits, total, heroClass);
        }
        List<ContentPlan.Floor> planned = new ArrayList<>(floors);
        boolean finishReport = reportingBestResult || matched + itemList.size() == total
                && structuredQuery != null && structuredQuery.baseClassMode() != SeedQuery.BaseClassMode.ALL;
        for (int depth = 1; depth <= floors; depth++) {
            if (!reportingBestResult && (cancellationRequested()
                    || structuredQuery == null && findingStatus == FINDING.STOP)) break;
            ContentPlan.Floor floor = run.nextFloor();
            generatedFloors = true;
            planned.add(floor);
            trace.recordFloor(floor);
            if (!finishReport && trace.matchedItems() == itemList.size()) break;
        }
        StringBuilder report = new StringBuilder();
        if (planned.size() == floors) {
            SeedResult.Overview overview = appendContentRunReport(report, seed, heroClass, profile);
            appendPlannedFloors(report, heroClass, planned, trace, seed, overview);
        }
        MatchResult result = new MatchResult(Long.toString(seed), matched + trace.matchedItems(), total, heroClass);
        if (planned.size() == floors) result.reports.put(heroClass, new Report(floors, report.toString()));
        return result;
    }

    private SeedResult.Overview appendContentRunReport(StringBuilder report, long seed, HeroClass heroClass,
            HeroRandomizer.Options profile) {
        GenerationPlan.Run initial = GenerationPlan.initialRun(seed, challenges(), 0, ContentPlan.VERSION);
        initial.startingInventory(heroClass, 0);
        SeedResult.Overview overview = new SeedResult.Overview(initial.items, profile,
                Talent.getNegativeTalent(seed, negativePool));
        appendRunReport(report, heroClass, overview);
        return overview;
    }

    private SeedQueryPlan itemQueryPlan() {
        if (queryPlan == null || !queryPlan.itemQueries.equals(itemList)) queryPlan = new SeedQueryPlan(itemList);
        return queryPlan;
    }

    private ArrayList<String> randomModeTalentNames(long seed, HeroRandomizer.Options profile) {
        ArrayList<String> names = new ArrayList<>();
        names.addAll(negativeTalentNames(seed));
        if (profile.randomMode) {
            for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
                for (Talent talent : profile.classTalents(tier)) {
                    names.add(talent.title().toLowerCase());
                    names.add(talent.name().toLowerCase());
                }
            }
            if (profile.subClasses != null) {
                for (HeroSubClass subClass : profile.subClasses) {
                    names.add(subClass.title().toLowerCase());
                    names.add(subClass.name().toLowerCase());
                }
            }
            if (profile.armorAbilities != null) {
                for (String ability : profile.armorAbilities) {
                    names.add(randomArmorAbilityName(ability).toLowerCase());
                    names.add(simpleClassName(ability).toLowerCase());
                }
            }
        }
        return names;
    }

    private ArrayList<String> negativeTalentNames(long seed) {
        ArrayList<String> names = new ArrayList<>();
        ArrayList<Talent> negatives = Talent.getNegativeTalent(seed, negativePool);
        for (int i = 0; i < Math.min(8, negatives.size()); i++) {
            names.add(negatives.get(i).title().toLowerCase());
        }
        return names;
    }

    private int matchRandomProfileConditions(SeedQuery query, HeroRandomizer.Options profile) {
        if (!profile.randomMode) {
            return 0;
        }

        ArrayList<String> subClassNames = new ArrayList<>();
        for (HeroSubClass subClass : profile.subClasses) {
            subClassNames.add(subClass.title());
            subClassNames.add(subClass.name());
        }

        ArrayList<String> armorAbilityNames = new ArrayList<>();
        for (String ability : profile.armorAbilities) {
            armorAbilityNames.add(randomArmorAbilityName(ability));
            armorAbilityNames.add(simpleClassName(ability));
        }

        return matchedSelectedConditions(subClassNames, query.randomSubclassConditions(), query.requireAllRandomOptions())
                + matchedSelectedConditions(armorAbilityNames, query.randomArmorAbilityConditions(), query.requireAllRandomOptions());
    }

    private int randomConditionWeight(List<String> conditions, boolean requireAll) {
        return SeedQueryMatcher.selectedConditionWeight(conditions, requireAll);
    }

    private int matchedSelectedConditions(List<String> actual, List<String> wanted, boolean requireAll) {
        if (wanted.isEmpty()) {
            return 0;
        }
        return SeedQueryMatcher.matchedSelectedConditionScore(actual, wanted, requireAll);
    }

    private boolean matchesTalent(String wantingTalent, ArrayList<String> candidates) {
        wantingTalent = wantingTalent.toLowerCase().replaceAll(" ", "");
        if (wantingTalent.contains("**")) {
            return true;
        }
        for (String candidate : candidates) {
            String normalized = candidate.replaceAll(" ", "");
            if (normalized.contains(wantingTalent) || wantingTalent.contains(normalized)) {
                return true;
            }
        }
        return false;
    }

    private void addRandomModeInfo(StringBuilder result, HeroClass heroClass, HeroRandomizer.Options options) {
        if (!options.randomMode) {
            return;
        }
        result.append("\n_----- ").append(Messages.get(this, "random_mode")).append(" -----_\n\n");
        result.append(Messages.get(this, "random_talent_class"))
                .append(heroClass.title()).append("\n\n");
        for (int tier = 1; tier <= Talent.MAX_TALENT_TIERS; tier++) {
            ArrayList<Talent> talents = options.classTalents(tier);
            if (!talents.isEmpty()) {
                result.append(Messages.get(this, "random_talent_tier")).append(tier).append(":\n");
                for (Talent talent : talents) result.append(talent.title()).append("\n");
                result.append("\n");
            }
        }
        if (!options.subClasses.isEmpty()) {
            result.append(Messages.get(this, "random_subclasses")).append(":\n");
            List<String> wanted = structuredQuery == null ? Collections.emptyList() : structuredQuery.randomSubclassConditions();
            for (HeroSubClass subClass : options.subClasses) {
                result.append(optionTitle(wanted, subClass.title(), subClass.name())).append("\n");
            }
            result.append("\n");
        }
        if (!options.armorAbilities.isEmpty()) {
            result.append(Messages.get(this, "random_armor_abilities")).append(":\n");
            List<String> wanted = structuredQuery == null ? Collections.emptyList() : structuredQuery.randomArmorAbilityConditions();
            for (String ability : options.armorAbilities) {
                result.append(optionTitle(wanted, randomArmorAbilityName(ability), simpleClassName(ability))).append("\n");
            }
            result.append("\n");
        }
    }

    private void addGenerationOrderInfo(StringBuilder result, SeedResult.Overview overview) {
        result.append("\n_----- ").append(text("generation_order")).append(" -----_\n\n");
        result.append(text("artifact_generation_order")).append("\n");
        appendGenerationOrder(result, overview.artifacts);
        result.append("\n").append(text("trinket_generation_order")).append("\n");
        appendGenerationOrder(result, overview.trinkets);
        result.append("\n");
    }

    static String randomArmorAbilityName(String abilityName) {
        try {
            Class<?> abilityClass = Class.forName(abilityName);
            if (ArmorAbility.class.isAssignableFrom(abilityClass)) {
                ArmorAbility ability = (ArmorAbility) abilityClass.getDeclaredConstructor().newInstance();
                return ability.name();
            }
        } catch (Exception ignored) {
        }
        return simpleClassName(abilityName);
    }

    static String simpleClassName(String name) {
        int lastDot = name.lastIndexOf('.');
        return lastDot == -1 ? name : name.substring(lastDot + 1);
    }

    public String logSeedItems(String seed, int floors) {
        return logSeedItems(seed, floors, -1);
    }

    public synchronized String logSeedItems(String seed, int floors, int matchScore) {
        HeroClass heroClass = structuredQuery != null
                && structuredQuery.baseClassMode() == SeedQuery.BaseClassMode.SPECIFIC
                ? structuredQuery.specificClass() : HeroClass.WARRIOR;
        return logSeedItemsLocked(seed, floors, matchScore, heroClass);
    }

    private synchronized String logSeedItems(String seed, int floors, int matchScore, HeroClass heroClass) {
        return logSeedItemsLocked(seed, floors, matchScore, heroClass);
    }

    private String logMatchItems(MatchResult match, int floors, HeroClass heroClass) {
        floors = Math.max(0, Math.min(25, floors));
        Report report = match.reports.get(heroClass);
        if (report != null && report.floors == floors) {
            return reportHeader(Long.parseLong(match.seed), match.score).append(report.body).toString();
        }
        return logSeedItems(match.seed, floors, match.score, heroClass);
    }

    private StringBuilder reportHeader(long seed, int matchScore) {
        StringBuilder result = new StringBuilder(Messages.get(this, "seed") + DungeonSeed.convertToCode(seed)
                + " \n(" + seed + ") " + Messages.get(this, "items") + ":\n");
        if (matchScore >= 0) {
            result.append(Messages.get(this, "match_score")).append(matchScore).append("%\n");
        }
        return result.append("\n");
    }

    private String logSeedItemsLocked(String seed, int floors, int matchScore, HeroClass heroClass) {
        floors = Math.max(0, Math.min(25, floors));
        Long runSeed = parseSeedText(seed);
        if (runSeed == null) throw new IllegalArgumentException("Invalid candidate seed: " + seed);
        HeroClass selectedClass = heroClass == null ? HeroClass.WARRIOR : heroClass;
        boolean mode = structuredQuery != null ? structuredQuery.randomMode()
                : Options.randomMode;
        HeroRandomizer.Options options = HeroRandomizer.optionsForRun(runSeed, selectedClass, mode, false);
        mode = options.randomMode;
        return logContentSeedItems(runSeed, floors, matchScore, selectedClass, options);
    }

    private int challenges() {
        return structuredQuery == null ? 0 : structuredQuery.challenges();
    }

    private String logContentSeedItems(long seed, int floors, int matchScore, HeroClass heroClass,
            HeroRandomizer.Options options) {
        ContentPlan.Run run = new ContentPlan.Run(seed, challenges(), heroClass, options.randomMode);
        StringBuilder result = reportHeader(seed, matchScore);
        SeedResult.Overview overview = appendContentRunReport(result, seed, heroClass, options);
        SeedQueryPlan plan = structuredQuery == null && matchScore >= 0 ? queryPlan : SeedQueryPlan.from(structuredQuery);
        FloorGenerationTrace trace = plan == null || plan.itemConditions.isEmpty()
                ? null : new FloorGenerationTrace(plan, true);
        List<ContentPlan.Floor> planned = new ArrayList<>(floors);
        for (int depth = 1; depth <= floors; depth++) {
            if (cancellationRequested() && !reportingBestResult) break;
            ContentPlan.Floor floor = run.nextFloor();
            planned.add(floor);
            if (trace != null) trace.recordFloor(floor);
        }
        appendPlannedFloors(result, heroClass, planned, trace, seed, overview);
        if (planned.size() < floors) result.append("\n").append(text("cancelled"));
        return result.toString();
    }

    private void appendPlannedFloors(StringBuilder result, HeroClass heroClass,
            List<ContentPlan.Floor> floors, FloorGenerationTrace trace, long seed,
            SeedResult.Overview overview) {
        if (details != null && structuredQuery != null && floors.size() == structuredQuery.floorLimit()) {
            details.seed = seed;
            int negatives = SeedQueryMatcher.matchedNegativeConditionScore(negativeTalentNames(seed),
                    structuredQuery.negativeTalentConditions());
            details.profiles.put(heroClass, new SeedResult.Profile(overview, floors, trace,
                    negatives, matchRandomProfileConditions(structuredQuery, overview.options)));
        }
        Set<Class<? extends Mob>> questShown = new HashSet<>();
        Set<Class<? extends Item>> knownTypes = new HashSet<>();
        heroClass.startingKnownItems(knownTypes::add);
        highlightedSources = trace == null ? Collections.emptySet() : trace.matchedSources();
        try {
            for (ContentPlan.Floor floor : floors) appendFloorReport(floor, result, questShown, knownTypes);
        } finally {
            highlightedSources = Collections.emptySet();
        }
    }

    private void appendRunReport(StringBuilder result, HeroClass heroClass, SeedResult.Overview overview) {
        blacklist = Arrays.asList(Gold.class, Dewdrop.class, IronKey.class, GoldenKey.class, CrystalKey.class, EnergyCrystal.class,
                CorpseDust.class, Embers.class, CeremonialCandle.class, Pickaxe.class);

        addGenerationOrderInfo(result, overview);
        result.append("\n_----- ").append(Messages.get(this, "talent") + " -----_\n\n");

        List<Talent> negatives = overview.negatives;
        List<String> wanted = structuredQuery == null ? Collections.emptyList() : structuredQuery.negativeTalentConditions();
        result.append("\n");
        for (int i = 0; i < negatives.size(); i++) {
            List<String> slot = negativeSlot(wanted, i);
            result.append(optionTitle(slot, negatives.get(i).title())).append("\n");
        }
        result.append("\n");
        addRandomModeInfo(result, heroClass, overview.options);
    }

    private void addPlannedItem(Class<? extends Item> type, HeapItem item, List<ArrayList<HeapItem>> groups) {
        if (item.type != Type.FOR_SALE && blacklist.contains(type) && !isHighlighted(item.entry)) return;
        int group = item.type == Type.FOR_SALE ? 6 : Scroll.class.isAssignableFrom(type) ? 0
                : Potion.class.isAssignableFrom(type) ? 1
                : MeleeWeapon.class.isAssignableFrom(type) || Armor.class.isAssignableFrom(type) ? 2
                : Ring.class.isAssignableFrom(type) ? 3 : Artifact.class.isAssignableFrom(type) ? 4
                : Wand.class.isAssignableFrom(type) ? 5 : 7;
        groups.get(group).add(item);
    }

    private void addPlannedQuest(String caption, List<GenerationPlan.Drop> rewards, StringBuilder builder) {
        if (rewards.isEmpty()) return;
        builder.append(caption).append(":\n");
        for (GenerationPlan.Drop drop : rewards) {
            int line = builder.length();
            builder.append("- ");
            if (drop.attributes != null && drop.attributes.cursed) builder.append(text("cursed"));
            builder.append(reportTitle(new SeedItemCondition.Entry(drop)));
            if (details != null) details.reportIcons.put(builder.substring(line), drop.type);
            builder.append("\n");
        }
        builder.append("\n");
    }

    private void appendGenerationOrder(StringBuilder result, List<Class<?>> order) {
        if (order.isEmpty()) {
            result.append(text("none")).append("\n");
            return;
        }
        for (int i = 0; i < order.size(); i++) {
            result.append(i + 1).append(". ").append(Messages.get(order.get(i), "name")).append("\n");
        }
    }

    private void appendFloorReport(ContentPlan.Floor floor, StringBuilder result,
            Set<Class<? extends Mob>> questShown, Set<Class<? extends Item>> knownTypes) {
        result.append("\n_----- ").append(floor.context.depth).append(" ")
                .append(text("floor")).append(" -----_\n\n");
        StringBuilder builder = new StringBuilder();
        String[] captions = {"scrolls", "potions", "equipment", "rings", "artifacts", "wands", "for_sales", "others"};
        List<ArrayList<HeapItem>> groups = new ArrayList<>();
        for (String ignored : captions) groups.add(new ArrayList<>());
        for (ContentPlan.Source source : floor.sources) {
            if (source.kind == ContentPlan.Kind.QUEST) {
                appendContentQuestReport(source, builder, questShown);
                continue;
            }
            if (source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SacrificeRoom.class) {
                addPlannedQuest("[ " + Messages.get(SacrificialFire.class, "name") + " ]", source.inventory, builder);
                continue;
            }
            if (source.kind == ContentPlan.Kind.SHOP) {
                builder.append(text("shop_bag_conditional")).append("\n\n");
            }
            Set<String> alternatives = appendContentChoiceReport(source, builder);
            for (GenerationPlan.Drop drop : source.inventory) {
                if (alternatives.contains(drop.sourceId)) continue;
                Type type = source.kind == ContentPlan.Kind.SHOP ? Type.FOR_SALE : contentReportHeapType(source, drop);
                int price = type == Type.FOR_SALE
                        ? Shopkeeper.sellPrice(drop.value(knownTypes), floor.context.scalingDepth) : 0;
                // Fixed objectives stay visible even when ordinary-loot filters hide their type.
                if (source.kind == ContentPlan.Kind.OBJECTIVE && blacklist.contains(drop.type)) {
                    addPlannedQuest("[ " + text("others") + " ]", Collections.singletonList(drop), builder);
                } else {
                    addPlannedItem(drop.type, new HeapItem(drop, type, price), groups);
                }
            }
        }
        for (int i = 0; i < captions.length; i++) addTextItems("[ " + text(captions[i]) + " ]", groups.get(i), builder);
        result.append(builder);
    }

    private void appendContentQuestReport(ContentPlan.Source source, StringBuilder builder,
            Set<Class<? extends Mob>> questShown) {
        if (source.inventory.isEmpty()) return;
        Class<? extends Mob> npc = source.carrier == Ghost.class ? Ghost.class
                : source.carrier == Wandmaker.class ? Wandmaker.class
                : source.carrier == com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom.class
                ? Blacksmith.class : Imp.class;
        if (!questShown.add(npc)) return;
        List<GenerationPlan.Drop> rewards = source.inventory;
        String caption;
        if (npc == Ghost.class) {
            rewards = new ArrayList<>(rewards);
            rewards.sort(Comparator.comparing(drop -> !Armor.class.isAssignableFrom(drop.type)));
            caption = text("sad_ghost_reward");
        } else if (npc == Wandmaker.class) {
            builder.append("[ ").append(text("wandmaker_need")).append(" ]:\n ")
                    .append(text(source.taskType == 2 ? "embers" : source.taskType == 3 ? "rotberry" : "corpsedust"))
                    .append("\n\n");
            caption = text("wandmaker_reward");
        } else if (npc == Blacksmith.class) {
            int first = Math.min(4, rewards.size());
            addPlannedQuest("[ " + text("blacksmith_reward", 1) + " ]", rewards.subList(0, first), builder);
            // A report lists conditional offers too; the trace alone determines baseline obtainability.
            if (first < rewards.size()) addPlannedQuest("[ " + text("blacksmith_reward", 2) + " ]",
                    rewards.subList(first, rewards.size()), builder);
            return;
        } else {
            caption = text(rewards.size() == 1 ? "imp_reward" : "imp_choice_reward");
        }
        addPlannedQuest("[ " + caption + " ]", rewards, builder);
    }

    private Set<String> appendContentChoiceReport(ContentPlan.Source source, StringBuilder builder) {
        Set<String> rendered = new HashSet<>();
        if (source.options.isEmpty()) return rendered;
        Map<String, List<GenerationPlan.Drop>> memberships = new java.util.LinkedHashMap<>();
        for (GenerationPlan.Drop drop : source.inventory) {
            StringBuilder membership = new StringBuilder();
            for (int i = 0; i < source.options.size(); i++) {
                if (source.options.get(i).stream().noneMatch(candidate -> drop.sourceId.equals(candidate.sourceId))) continue;
                if (membership.length() > 0) membership.append(", ");
                membership.append(i + 1).append("/").append(source.options.size());
            }
            if (membership.length() == 0 || !rendered.add(drop.sourceId)) continue;
            memberships.computeIfAbsent(membership.toString(), ignored -> new ArrayList<>()).add(drop);
        }
        // Shared items appear once, under all option numbers that can deliver them.
        for (Map.Entry<String, List<GenerationPlan.Drop>> membership : memberships.entrySet()) {
            addPlannedQuest("[ " + Messages.get(Heap.class, "crystal_chest") + " (" + membership.getKey() + ") ]",
                    membership.getValue(), builder);
        }
        return rendered;
    }

    private Type contentReportHeapType(ContentPlan.Source source, GenerationPlan.Drop drop) {
        for (com.shatteredpixel.shatteredpixeldungeon.items.ContentContainers.Carrier carrier : source.containers) {
            for (GenerationPlan.Drop contained : carrier.inventory.rewards) {
                if (!drop.sourceId.equals(contained.sourceId)) continue;
                switch (carrier.form) {
                    case CHEST: return Type.CHEST;
                    case LOCKED_CHEST: return Type.LOCKED_CHEST;
                    case CRYSTAL_CHEST: return Type.CRYSTAL_CHEST;
                    case TOMB: return Type.TOMB;
                    case SKELETON: return Type.SKELETON;
                    default: return Type.HEAP;
                }
            }
        }
        return Type.HEAP;
    }

}
