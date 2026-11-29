package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.I18NBundle;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.PestilenceKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.DeathKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElf;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.MeditationBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/** Stable-id registry and deterministic selector for tower bosses. */
public final class TowerBossGenerator {

    public static final String PESTILENCE_KNIGHT_ID = "pestilence_knight";
    public static final String DEATH_KNIGHT_ID = "death_knight";
    public static final String GENTLEMAN_ELF_ID = "gentleman_elf";
    public static final String HUNGER_KNIGHT_ID = "hunger_knight";
    public static final String WAR_KNIGHT_ID = "war_knight";
    public static final String MEDITATION_ID = MeditationBoss.ID;
    private static final long SELECTION_SALT = 0x50455354494C454EL;

    private static final List<Entry> ENTRIES;
    private static final Map<String, Entry> BY_ID;

    static {
        ArrayList<Entry> entries = new ArrayList<>();
        entries.add(new Entry(PESTILENCE_KNIGHT_ID, 1, 1, Integer.MAX_VALUE,
                PestilenceKnight.class, PestilenceKnight::new));
        entries.add(new Entry(DEATH_KNIGHT_ID, 1, 1, Integer.MAX_VALUE,
                DeathKnight.class, DeathKnight::new));
        entries.add(new Entry(GENTLEMAN_ELF_ID, 1, 1, Integer.MAX_VALUE,
                GentlemanElf.class, GentlemanElf::new));
        entries.add(new Entry(HUNGER_KNIGHT_ID, 1, 1, Integer.MAX_VALUE,
                HungerKnight.class, HungerKnight::new));
        entries.add(new Entry(WAR_KNIGHT_ID, 1, 1, Integer.MAX_VALUE,
                WarKnight.class, WarKnight::new));
        entries.add(new Entry(MEDITATION_ID, 0, 1, Integer.MAX_VALUE,
                MeditationBoss.class, MeditationBoss::new));
        ENTRIES = Collections.unmodifiableList(entries);

        LinkedHashMap<String, Entry> byId = new LinkedHashMap<>();
        for (Entry entry : ENTRIES) {
            if (byId.put(entry.id, entry) != null) {
                throw new IllegalStateException("Duplicate tower boss id: " + entry.id);
            }
        }
        BY_ID = Collections.unmodifiableMap(byId);
    }

    private TowerBossGenerator() {
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    public static Entry findByName(String name) {
        String normalized = normalizeName(name);
        if (normalized.isEmpty()) return null;
        for (Entry entry : ENTRIES) {
            String key = entry.type.getName()
                    .substring("com.shatteredpixel.shatteredpixeldungeon.".length())
                    .toLowerCase(Locale.ROOT) + ".name";
            if (matchesName(BossNames.CHINESE, key, normalized)
                    || matchesName(BossNames.ENGLISH, key, normalized)) {
                return entry;
            }
        }
        return null;
    }

    private static boolean matchesName(I18NBundle bundle, String key, String requested) {
        return requested.equals(normalizeName(bundle.get(key)));
    }

    private static String normalizeName(String name) {
        StringBuilder normalized = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!Character.isWhitespace(c) && !Character.isSpaceChar(c)) normalized.append(c);
        }
        return normalized.toString().toLowerCase(Locale.ROOT);
    }

    private static final class BossNames {
        static {
            Messages.lang(); // Initialize message bundle settings, even on first command.
        }

        private static final I18NBundle ENGLISH = I18NBundle.createBundle(
                Gdx.files.internal(Assets.Messages.ACTORS), Locale.ROOT, "UTF-8");
        private static final I18NBundle CHINESE = I18NBundle.createBundle(
                Gdx.files.internal(Assets.Messages.ACTORS + "_zh"), Locale.ROOT, "UTF-8");
    }

    public static boolean canAppearAt(String id, int depth) {
        Entry entry = BY_ID.get(id);
        return canUseOnFloor(entry, depth) && entry.weight > 0;
    }

    /** Debug overrides may use a registered boss with no natural selection weight. */
    public static boolean canOverrideAt(String id, int depth) {
        return canUseOnFloor(BY_ID.get(id), depth);
    }

    static boolean isDebugOnly(String id) {
        Entry entry = BY_ID.get(id);
        return entry != null && entry.weight == 0;
    }

    private static boolean canUseOnFloor(Entry entry, int depth) {
        return entry != null && depth > 0 && depth % TowerBossLevel.FLOORS_PER_BOSS == 0
                && entry.eligibleAt(depth / TowerBossLevel.FLOORS_PER_BOSS);
    }

    public static String selectId(long dungeonSeed, int depth, int branch) {
        return selectId(dungeonSeed, depth, branch, false);
    }

    public static String selectEncounterId(long dungeonSeed, int depth, int branch) {
        String forcedId = Dungeon.towerBossOverrideAt(depth, branch);
        return forcedId != null ? forcedId : selectId(dungeonSeed, depth, branch);
    }

    static String selectLegacyId(long dungeonSeed, int depth, int branch) {
        return selectId(dungeonSeed, depth, branch, true);
    }

    private static String selectId(long dungeonSeed, int depth, int branch, boolean legacy) {
        int bossIndex = Math.max(1, depth / TowerBossLevel.FLOORS_PER_BOSS);
        ArrayList<Entry> eligible = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            if (legacy && (WAR_KNIGHT_ID.equals(entry.id) || MEDITATION_ID.equals(entry.id))) continue;
            if (entry.weight > 0 && entry.eligibleAt(bossIndex)) eligible.add(entry);
        }
        long seed = mix64(dungeonSeed ^ ((long) depth << 32) ^ branch ^ SELECTION_SALT);
        return selectId(eligible, seed);
    }

    public static int nextBossDepthAfter(int depth) {
        return (Math.max(0, depth) / TowerBossLevel.FLOORS_PER_BOSS + 1)
                * TowerBossLevel.FLOORS_PER_BOSS;
    }

    public static int predictionDepth(int currentDepth, boolean currentBossPending) {
        if (currentBossPending && currentDepth > 0
                && currentDepth % TowerBossLevel.FLOORS_PER_BOSS == 0) {
            return currentDepth;
        }
        return nextBossDepthAfter(currentDepth);
    }

    public static int predictionDepth(int currentDepth, boolean currentBossPending,
            int highestDefeatedBossDepth) {
        int positionBasedDepth = predictionDepth(currentDepth, currentBossPending);
        int progressBasedDepth = nextBossDepthAfter(highestDefeatedBossDepth);
        return Math.max(positionBasedDepth, progressBasedDepth);
    }

    public static String predictId(long dungeonSeed, int currentDepth, int branch,
            boolean currentBossPending) {
        return selectId(dungeonSeed, predictionDepth(currentDepth, currentBossPending), branch);
    }

    static String selectId(List<Entry> eligible, long seed) {
        if (eligible == null || eligible.isEmpty()) {
            throw new IllegalStateException("No eligible tower bosses are registered");
        }
        long totalWeight = 0;
        for (Entry entry : eligible) totalWeight += entry.weight;
        if (totalWeight <= 0 || totalWeight > Integer.MAX_VALUE) {
            throw new IllegalStateException("Eligible tower boss weights are invalid");
        }

        int roll = new Random(seed).nextInt((int) totalWeight);
        for (Entry entry : eligible) {
            roll -= entry.weight;
            if (roll < 0) return entry.id;
        }
        throw new IllegalStateException("Tower boss selection did not resolve");
    }

    public static TowerBoss create(String id) {
        Entry entry = BY_ID.get(id);
        if (entry == null) {
            throw new IllegalArgumentException("Unknown tower boss id: " + id);
        }
        return entry.factory.get();
    }

    static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }

    public static final class Entry {
        private final String id;
        private final int weight;
        private final int minBossIndex;
        private final int maxBossIndex;
        private final Class<? extends TowerBoss> type;
        private final Supplier<? extends TowerBoss> factory;

        Entry(String id, int weight, int minBossIndex, int maxBossIndex,
                Class<? extends TowerBoss> type, Supplier<? extends TowerBoss> factory) {
            if (id == null || id.isEmpty()) throw new IllegalArgumentException("Boss id is required");
            if (weight < 0) throw new IllegalArgumentException("Boss weight must not be negative");
            if (minBossIndex < 1 || maxBossIndex < minBossIndex) {
                throw new IllegalArgumentException("Boss index range is invalid");
            }
            if (factory == null) throw new IllegalArgumentException("Boss factory is required");
            this.id = id;
            this.weight = weight;
            this.minBossIndex = minBossIndex;
            this.maxBossIndex = maxBossIndex;
            this.type = type;
            this.factory = factory;
        }

        boolean eligibleAt(int bossIndex) {
            return bossIndex >= minBossIndex && bossIndex <= maxBossIndex;
        }

        public String id() {
            return id;
        }

        public String displayName() {
            return Messages.get(type, "name");
        }

        public int weight() {
            return weight;
        }

        public int minBossIndex() {
            return minBossIndex;
        }

        public int maxBossIndex() {
            return maxBossIndex;
        }
    }
}
