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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

public class SeedFinder {

    private static String text(String key, Object... args) {
        return Messages.get(SeedFinder.class, key, args);
    }

    private static String previewTitle(SeedItemCondition.Entry entry) {
        String name = entry.name;
        if (entry.level != 0) name = Messages.format("%s %+d", name, entry.level);
        if (entry.quantity > 1) name = Messages.format("%s x%d", name, entry.quantity);
        return name;
    }

    enum Condition {ANY, ALL}
    enum FINDING {STOP,CONTINUE}
    public enum Algorithm {SEQUENTIAL, RANDOM, GENETIC, PARTICLE_SWARM, SIMULATED_ANNEALING, HILL_CLIMB}

    public static volatile FINDING findingStatus = FINDING.STOP;
    private boolean fastEvaluation;
    private SeedQueryPlan queryPlan;
    private boolean generatedFloors;
    private volatile boolean cancelled;
    private boolean reportingBestResult;
    private SearchState finalSearchState;
    private volatile SeedSearchBudget searchBudget;
    private volatile int workerBudget = 1;
    private volatile int maxWorkerBudget = 1;
    private final AtomicLong fastSearched = new AtomicLong();
    private final AtomicLong preciseSearched = new AtomicLong();
    private SeedFinder searchOwner;
    public void cancel() {
        cancelled = true;
    }

    void recordFrame(float seconds) {
        SeedSearchBudget budget = searchBudget;
        if (budget != null) budget.recordFrame(seconds, System.nanoTime());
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
        public int maxWorkers = 1;

        public String summary() {
            StringBuilder builder = new StringBuilder();
            builder.append(Messages.get(SeedFinder.class, "searching")).append("\n");
            builder.append(Messages.get(SeedFinder.class, "current_seed")).append(currentSeed == null ? "-" : currentSeed).append("\n");
            builder.append(Messages.get(SeedFinder.class, "algorithm")).append(algorithm == null ? "-" : Messages.get(SeedFinder.class, "algorithm_" + algorithm.toLowerCase())).append("\n");
            builder.append(text("worker_budget", workers, maxWorkers)).append("\n");
            builder.append(Messages.get(SeedFinder.class, "searched")).append(searched).append("\n");
            builder.append(text("fast_searched")).append(fastSearched).append("\n");
            builder.append(text("precise_searched")).append(preciseSearched).append("\n");
            builder.append(Messages.get(SeedFinder.class, "elapsed")).append(elapsedMillis / 1000f).append(Messages.get(SeedFinder.class, "seconds")).append("\n");
            builder.append(Messages.get(SeedFinder.class, "qualified")).append(qualified).append("\n");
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
            this.score = total <= 0 ? 100 : Math.min(100, Math.round(100f * matched / total));
            this.upperBoundScore = total <= 0 ? 100 : Math.min(100,
                    Math.round(100f * (matched + deferred) / total));
            this.heroClass = heroClass == null ? HeroClass.WARRIOR : heroClass;
            this.fastOnly = fastOnly;
            this.deferred = deferred;
        }
    }

    private static class SearchMemory {
        final Algorithm algorithm;
        final PriorityQueue<MatchResult> elites = new PriorityQueue<>(Comparator.comparingInt(a -> a.score));
        final Object elitesLock = new Object();
        final AtomicLong sequential = new AtomicLong(Random.Long(DungeonSeed.TOTAL_SEEDS));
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

    private void addTextItems(String caption, ArrayList<HeapItem> items, StringBuilder builder) {
        if (!items.isEmpty()) {
            builder.append(caption).append(":\n");

            for (HeapItem item : items) {
                builder.append("- ");
                if (item.cursed) builder.append(Messages.get(this, "cursed"));
                builder.append(previewTitle(item.entry));
                if (item.type == Type.FOR_SALE)
                    builder.append("(").append(item.price).append(Messages.get(this, "gold")).append(")");
                else if (item.type != Type.HEAP)
                    builder.append(" (").append(Messages.get(Heap.class,
                            item.type.name().toLowerCase(Locale.ROOT)).toLowerCase(Locale.ROOT)).append(")");

                builder.append("\n");
            }

            builder.append("\n");
        }
    }
    private void addTextTalent( ArrayList<Talent> talents, StringBuilder builder) {
        if (!talents.isEmpty()) {

            for (Talent talent : talents) {

                builder.append(talent.title());

                builder.append("\n");
            }

            builder.append("\n");
        }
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
        MatchResult result = searchSeeds(floor, listener);
        if (result == null) {
            return "NONE";
        }
        return logMatchItems(result, floor, result.heroClass);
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
        try {
            MatchResult result = searchStructuredSeeds(query.floorLimit(), listener);
            if (result == null || result.seed == null) {
                return cancelled ? text("no_candidate") : text("no_match");
            }
            reportingBestResult = true;
            if (result.fastOnly && !itemList.isEmpty()) {
                long start = System.currentTimeMillis();
                result = evaluateSeed(result.seed, query.floorLimit());
                if (generatedFloors) preciseSearched.incrementAndGet();
                if (listener != null) listener.onProgress(buildState(fastSearched.get(),
                        finalSearchState.qualified + (result.score >= SPDSettings.seedFinderThreshold() ? 1 : 0),
                        finalSearchState.elapsedMillis + System.currentTimeMillis() - start, -1, result, Algorithm.RANDOM));
            }
            String prefix = cancelled ? text("cancelled_best") + "\n\n" : "";
            if (query.baseClassMode() == SeedQuery.BaseClassMode.ALL) {
                return prefix + logSeedProfiles(result.seed, query.floorLimit(), result.score, query, result);
            }
            return prefix + text("base_class") + result.heroClass.title() + "\n"
                    + logMatchItems(result, query.floorLimit(), result.heroClass);
        } finally {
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
        SeedSearchBudget budget = new SeedSearchBudget(SPDSettings.seedFinderThreads());
        return searchStructuredSeeds(floors, listener, new java.util.Random(), budget.maximum(), Integer.MAX_VALUE, budget);
    }

    private MatchResult searchStructuredSeeds(int floors, ProgressListener listener,
                                              java.util.Random seeds, int workers, int candidateLimit) {
        return searchStructuredSeeds(floors, listener, seeds, workers, candidateLimit, null);
    }

    private MatchResult searchStructuredSeeds(int floors, ProgressListener listener,
                                              java.util.Random seeds, int workers, int candidateLimit,
                                              SeedSearchBudget budget) {
        long start = System.currentTimeMillis();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(Math.max(1, SPDSettings.seedFinderTimeLimit()));
        int threshold = SPDSettings.seedFinderThreshold();
        fastSearched.set(0);
        preciseSearched.set(0);
        AtomicReference<MatchResult> best = new AtomicReference<>();
        long qualified = 0, lastUpdate = 0;
        long committed = 0;
        int submitted = 0;
        int width = Math.max(1, Math.min(4, workers));
        maxWorkerBudget = width;
        workerBudget = budget == null ? width : 1;
        searchBudget = budget;
        ExecutorService executor = width == 1 ? null : Executors.newFixedThreadPool(width, task -> {
            Thread thread = new Thread(task, "seed-finder-candidate");
            thread.setPriority(Thread.NORM_PRIORITY - 1);
            return thread;
        });
        ArrayDeque<FutureTask<MatchResult>> pending = new ArrayDeque<>();
        try {
            while (!cancellationRequested() && System.nanoTime() < deadline) {
                workerBudget = budget == null ? width : Math.min(width, budget.refresh());
                if (budget != null && pending.isEmpty() && budget.pauseMillis() > 0) {
                    Thread.sleep(budget.pauseMillis());
                }
                // Only one window of candidates can retain plans/reports, including out-of-order completions.
                while (pending.size() < workerBudget && submitted < candidateLimit && !cancellationRequested()
                        && System.nanoTime() < deadline) {
                    String seed = Long.toString(Math.floorMod(seeds.nextLong(), DungeonSeed.TOTAL_SEEDS));
                    SeedFinder worker = new SeedFinder(this);
                    FutureTask<MatchResult> task = new FutureTask<>(() -> {
                        try {
                            if (worker.cancellationRequested()) return null;
                            MatchResult result = worker.evaluateSeedFast(seed, floors);
                            fastSearched.incrementAndGet();
                            if (!worker.cancellationRequested() && result.fastOnly && !worker.itemList.isEmpty()
                                    && result.upperBoundScore >= threshold) {
                                result = worker.evaluateSeed(seed, floors);
                            }
                            return result;
                        } finally {
                            preciseSearched.addAndGet(worker.preciseSearched.get());
                        }
                    });
                    pending.addLast(task);
                    submitted++;
                    if (executor == null) task.run();
                    else executor.execute(task);
                }
                if (pending.isEmpty()) break;
                MatchResult candidate;
                try {
                    long remaining = deadline - System.nanoTime();
                    if (remaining <= 0) break;
                    candidate = pending.peekFirst().get(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(100)),
                            TimeUnit.NANOSECONDS);
                } catch (TimeoutException waiting) {
                    continue;
                }
                pending.removeFirst();
                if (candidate == null || cancellationRequested() || System.nanoTime() >= deadline) break;
                // Commit in submission order: ties and the first exact match do not depend on completion timing.
                committed++;
                updateBest(best, candidate);
                boolean verified = !candidate.fastOnly || itemList.isEmpty();
                if (verified && candidate.score >= threshold) qualified++;
                long now = System.currentTimeMillis();
                if (listener != null && now - lastUpdate > 250) {
                    lastUpdate = now;
                    listener.onProgress(buildState(committed, qualified, now - start,
                            Long.parseLong(candidate.seed), best.get(), Algorithm.RANDOM));
                }
                if (verified && candidate.score >= 100) break;
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException failure) {
            Throwable cause = failure.getCause();
            if (cause instanceof RuntimeException) throw (RuntimeException) cause;
            if (cause instanceof Error) throw (Error) cause;
            throw new IllegalStateException("Candidate evaluation failed", cause);
        } finally {
            searchBudget = null;
            for (FutureTask<MatchResult> task : pending) task.cancel(true);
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
        finalSearchState = buildState(committed, qualified,
                System.currentTimeMillis() - start, -1, best.get(), Algorithm.RANDOM);
        if (listener != null) listener.onProgress(finalSearchState);
        return best.get();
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
        final long start = System.currentTimeMillis();
        final long timeLimit = Math.max(1, SPDSettings.seedFinderTimeLimit()) * 1000L;
        final int threshold = SPDSettings.seedFinderThreshold();
        // Legacy algorithms share one finder and a global lock; extra threads cannot evaluate concurrently.
        final int threads = 1;
        final SeedSearchBudget budget = new SeedSearchBudget(false);
        searchBudget = budget;
        workerBudget = maxWorkerBudget = 1;
        final Algorithm algorithm = Algorithm.values()[SPDSettings.seedFinderAlgorithm()];
        final AtomicBoolean done = new AtomicBoolean(false);
        final AtomicLong searched = new AtomicLong();
        final AtomicLong qualified = new AtomicLong();
        final AtomicLong lastUpdate = new AtomicLong();
        final AtomicReference<MatchResult> best = new AtomicReference<>(new MatchResult(null, 0, Math.max(1, itemList.size() + talentLists.size())));
        final AtomicReference<MatchResult> exact = new AtomicReference<>();
        final Set<Long> visited = Collections.synchronizedSet(new HashSet<Long>());
        final SearchMemory memory = new SearchMemory(algorithm, threads);

        ArrayList<Thread> workers = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            final int worker = t;
            Thread thread = new Thread(() -> {
                while (!cancelled && !done.get() && findingStatus == FINDING.CONTINUE && System.currentTimeMillis() - start < timeLimit) {
                    if (Thread.currentThread().isInterrupted()) {
                        done.set(true);
                        break;
                    }
                    budget.refresh();
                    if (budget.pauseMillis() > 0) {
                        try { Thread.sleep(budget.pauseMillis()); }
                        catch (InterruptedException interrupted) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                    if (cancelled || done.get() || findingStatus != FINDING.CONTINUE) break;
                    long seed = nextSeed(memory, worker, visited, best);
                    MatchResult result = evaluateSeed(Long.toString(seed), floor);
                    long searchedNow = searched.incrementAndGet();
                    if (result.score >= threshold) {
                        qualified.incrementAndGet();
                    }
                    updateBest(best, result);
                    updateSearchMemory(memory, worker, seed, result, best.get());
                    if (result.score >= 100) {
                        exact.set(result);
                        done.set(true);
                    }
                    long now = System.currentTimeMillis();
                    if (listener != null && now - lastUpdate.get() > 250 && lastUpdate.compareAndSet(lastUpdate.get(), now)) {
                        listener.onProgress(buildState(searchedNow, qualified.get(), now - start, seed, best.get(), algorithm));
                    }
                }
            }, "seed-finder-" + worker);
            workers.add(thread);
            thread.start();
        }

        boolean interrupted = false;
        try {
            for (Thread thread : workers) {
                while (thread.isAlive()) {
                    try { thread.join(); }
                    catch (InterruptedException e) {
                        interrupted = true;
                        done.set(true);
                        thread.interrupt();
                    }
                }
            }
        } finally {
            searchBudget = null;
            if (interrupted) Thread.currentThread().interrupt();
        }

        MatchResult result = exact.get();
        if (result == null) {
            result = best.get();
        }
        if (listener != null) {
            listener.onProgress(buildState(searched.get(), qualified.get(), System.currentTimeMillis() - start,
                    result == null || result.seed == null ? -1 : Long.parseLong(result.seed), result, algorithm));
        }
        return result == null || result.seed == null ? null : result;
    }

    private long nextSeed(SearchMemory memory, int worker, Set<Long> visited, AtomicReference<MatchResult> best) {
        long seed;
        int attempts = 0;
        while (true) {
            switch (memory.algorithm) {
                case SEQUENTIAL:
                    seed = Math.floorMod(memory.sequential.getAndIncrement(), DungeonSeed.TOTAL_SEEDS);
                    break;
                case GENETIC:
                    seed = geneticSeed(memory);
                    break;
                case PARTICLE_SWARM:
                    seed = particleSeed(memory, worker, best.get());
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
        synchronized (memory.elitesLock) {
            return new ArrayList<>(memory.elites);
        }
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
        synchronized (memory.elitesLock) {
            if (memory.elites.size() < 32) {
                memory.elites.add(result);
            } else if (memory.elites.peek().score < result.score) {
                memory.elites.poll();
                memory.elites.add(result);
            }
        }
    }

    private void updateBest(AtomicReference<MatchResult> best, MatchResult result) {
        while (true) {
            MatchResult current = best.get();
            if (current != null && ((!current.fastOnly && result.fastOnly)
                    || current.fastOnly == result.fastOnly && current.score >= result.score)) {
                return;
            }
            if (best.compareAndSet(current, result)) {
                return;
            }
        }
    }

    private SearchState buildState(long searched, long qualified, long elapsed, long currentSeed, MatchResult best, Algorithm algorithm) {
        SearchState state = new SearchState();
        state.fastSearched = fastSearched.get();
        state.preciseSearched = preciseSearched.get();
        state.searched = searched;
        state.qualified = qualified;
        state.elapsedMillis = elapsed;
        state.algorithm = algorithm.name();
        state.workers = workerBudget;
        state.maxWorkers = maxWorkerBudget;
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
            } else if (candidate.score > combined.score) {
                combined = candidate;
            }
            if (structuredQuery.baseClassMode() == SeedQuery.BaseClassMode.ANY
                    && combined.score == 100 && (!combined.fastOnly || itemList.isEmpty())) break;
        }
        if (generatedFloors && !reportingBestResult) preciseSearched.incrementAndGet();
        return combined == null ? new MatchResult(seed, 0, 1) : combined;
    }

    private MatchResult evaluateSeedForClassLocked(String seed, int floors, HeroClass evaluationClass) {
        SeedQueryPlan plan = itemQueryPlan();
        int matched = 0;
        int total = itemList.size() + (structuredQuery == null ? talentLists.size()
                : SeedQueryMatcher.negativeConditionWeight(talentLists));
        if (structuredQuery != null) {
            total += randomConditionWeight(structuredQuery.randomSubclassConditions(),
                    structuredQuery.requireAllRandomOptions());
            total += randomConditionWeight(structuredQuery.randomArmorAbilityConditions(),
                    structuredQuery.requireAllRandomOptions());
            Long runSeed = parseSeedText(seed);
            if (runSeed == null) throw new IllegalArgumentException("Invalid candidate seed: " + seed);
            HeroRandomizer.Options profile = HeroRandomizer.optionsForRun(
                    runSeed, evaluationClass, structuredQuery.randomMode(), false);
            if (!talentLists.isEmpty()) {
                matched += SeedQueryMatcher.matchedNegativeConditionScore(negativeTalentNames(runSeed), talentLists);
            }
            if (structuredQuery.randomMode() && (!structuredQuery.randomSubclassConditions().isEmpty()
                    || !structuredQuery.randomArmorAbilityConditions().isEmpty())) {
                matched += matchRandomProfileConditions(structuredQuery, profile);
            }
            boolean impossible = !reportingBestResult
                    && Math.round(100f * (matched + itemList.size())
                    / Math.max(1, total))
                    < SPDSettings.seedFinderThreshold();
            if (impossible || fastEvaluation) {
                return new MatchResult(seed, matched, total, evaluationClass, true,
                        impossible ? 0 : itemList.size());
            }
            if (itemList.isEmpty()) return new MatchResult(seed, matched, total, evaluationClass);
        }
        Long runSeed = parseSeedText(seed);
        if (runSeed == null) throw new IllegalArgumentException("Invalid candidate seed: " + seed);
        boolean mode = structuredQuery != null ? structuredQuery.randomMode() : Options.randomMode;
        HeroRandomizer.Options profile = HeroRandomizer.optionsForRun(runSeed, evaluationClass, mode, false);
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
        ContentPlan.Run run = new ContentPlan.Run(seed, 0, heroClass, profile.randomMode);
        FloorGenerationTrace trace = new FloorGenerationTrace(plan);
        StringBuilder report = new StringBuilder();
        appendContentRunReport(report, seed, heroClass, profile);
        Set<Class<? extends Mob>> questShown = new HashSet<>();
        Set<Class<? extends Item>> knownTypes = new HashSet<>();
        heroClass.startingKnownItems(knownTypes::add);
        int matchedItems = 0, completedFloors = 0;
        for (int depth = 1; depth <= floors; depth++) {
            if (!reportingBestResult && (cancellationRequested()
                    || structuredQuery == null && findingStatus == FINDING.STOP)) break;
            ContentPlan.Floor floor = run.nextFloor();
            generatedFloors = true;
            if (matchedItems < itemList.size()) {
                trace.recordFloor(floor);
                matchedItems = trace.matchedItems();
            }
            appendFloorReport(floor, report, questShown, knownTypes);
            completedFloors++;
            boolean finishReport = reportingBestResult || matched + matchedItems == total
                    && structuredQuery != null && structuredQuery.baseClassMode() != SeedQuery.BaseClassMode.ALL;
            if (matchedItems == itemList.size() && !finishReport) break;
        }
        MatchResult result = new MatchResult(Long.toString(seed), matched + matchedItems, total, heroClass);
        if (completedFloors == floors) result.reports.put(heroClass, new Report(floors, report.toString()));
        return result;
    }

    private void appendContentRunReport(StringBuilder report, long seed, HeroClass heroClass,
            HeroRandomizer.Options profile) {
        GenerationPlan.Run initial = GenerationPlan.initialRun(seed, 0, 0, ContentPlan.VERSION);
        initial.startingInventory(heroClass, 0);
        appendRunReport(report, seed, heroClass, initial.items, profile);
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
                addTextTalent(talents, result);
            }
        }
        if (!options.subClasses.isEmpty()) {
            result.append(Messages.get(this, "random_subclasses")).append(":\n");
            for (HeroSubClass subClass : options.subClasses) {
                result.append(subClass.title()).append("\n");
            }
            result.append("\n");
        }
        if (!options.armorAbilities.isEmpty()) {
            result.append(Messages.get(this, "random_armor_abilities")).append(":\n");
            for (String ability : options.armorAbilities) {
                result.append(randomArmorAbilityName(ability)).append("\n");
            }
            result.append("\n");
        }
    }

    private void addGenerationOrderInfo(StringBuilder result, Generator.State items, boolean randomMode) {
        result.append("\n_----- ").append(text("generation_order")).append(" -----_\n\n");
        result.append(text("artifact_generation_order")).append("\n");
        appendGenerationOrder(result, Generator.Category.ARTIFACT, items, randomMode);
        result.append("\n").append(text("trinket_generation_order")).append("\n");
        appendGenerationOrder(result, Generator.Category.TRINKET, items, randomMode);
        result.append("\n");
    }

    private String randomArmorAbilityName(String abilityName) {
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

    private String simpleClassName(String name) {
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

    private String logContentSeedItems(long seed, int floors, int matchScore, HeroClass heroClass,
            HeroRandomizer.Options options) {
        ContentPlan.Run run = new ContentPlan.Run(seed, 0, heroClass, options.randomMode);
        StringBuilder result = reportHeader(seed, matchScore);
        appendContentRunReport(result, seed, heroClass, options);
        Set<Class<? extends Mob>> questShown = new HashSet<>();
        Set<Class<? extends Item>> knownTypes = new HashSet<>();
        heroClass.startingKnownItems(knownTypes::add);
        for (int depth = 1; depth <= floors; depth++) {
            if (cancellationRequested() && !reportingBestResult) {
                result.append("\n").append(text("cancelled"));
                break;
            }
            appendFloorReport(run.nextFloor(), result, questShown, knownTypes);
        }
        return result.toString();
    }

    private void appendRunReport(StringBuilder result, long seed, HeroClass heroClass,
            Generator.State items, HeroRandomizer.Options options) {
        blacklist = Arrays.asList(Gold.class, Dewdrop.class, IronKey.class, GoldenKey.class, CrystalKey.class, EnergyCrystal.class,
                CorpseDust.class, Embers.class, CeremonialCandle.class, Pickaxe.class);

        addGenerationOrderInfo(result, items, options.randomMode);
        result.append("\n_----- ").append(Messages.get(this, "talent") + " -----_\n\n");

        ArrayList<Talent> getNegativeTalent = Talent.getNegativeTalent(seed, negativePool);
        ArrayList<Talent> getNegativeTalents = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            getNegativeTalents.add(getNegativeTalent.get(i));
        }
        StringBuilder talentBuilder = new StringBuilder();
        addTextTalent(getNegativeTalents, talentBuilder);
        result.append("\n").append(talentBuilder);
        addRandomModeInfo(result, heroClass, options);
    }

    private void addPlannedItem(Class<? extends Item> type, HeapItem item, List<ArrayList<HeapItem>> groups) {
        if (item.type != Type.FOR_SALE && blacklist.contains(type)) return;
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
            builder.append("- ");
            if (drop.attributes != null && drop.attributes.cursed) builder.append(text("cursed"));
            builder.append(previewTitle(new SeedItemCondition.Entry(drop))).append("\n");
        }
        builder.append("\n");
    }

    private void appendGenerationOrder(StringBuilder result, Generator.Category category,
            Generator.State items, boolean randomMode) {
        List<String> order = Generator.seededGenerationOrder(category,
                category == Generator.Category.ARTIFACT ? 19 : 22, items, randomMode);
        if (order.isEmpty()) {
            result.append(text("none")).append("\n");
            return;
        }
        for (int i = 0; i < order.size(); i++) {
            result.append(i + 1).append(". ").append(order.get(i)).append("\n");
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
