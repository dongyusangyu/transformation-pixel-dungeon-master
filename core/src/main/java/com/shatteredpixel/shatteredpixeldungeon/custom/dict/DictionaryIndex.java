package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Searchable view of the existing dictionary records.
 *
 * The index deliberately keeps the original body untouched. Only its private
 * search projection is normalized, so the legacy reader and its text remain
 * the fallback source of truth.
 */
public class DictionaryIndex {

    public static final String ALL = "all";

    private static final DictionaryJournal[] LEGACY_CATEGORY_ORDER = {
            DictionaryJournal.ARMORS,
            DictionaryJournal.WEAPONS,
            DictionaryJournal.WANDS,
            DictionaryJournal.RINGS,
            DictionaryJournal.ARTIFACTS,
            DictionaryJournal.ALCHEMY,
            DictionaryJournal.TRINKETS,
            DictionaryJournal.MOBS,
            DictionaryJournal.UNCLASSIFIED,
            DictionaryJournal.DOCUMENTS
    };

    private static Languages cachedLanguage;
    private static DictionaryIndex localized;
    private final ArrayList<Entry> entries = new ArrayList<>();

    /** Call on the game thread after localization is initialized. The returned index is read-only. */
    public static DictionaryIndex localized() {
        Languages language = Messages.lang();
        if (localized == null || cachedLanguage != language) {
            localized = new DictionaryIndex();
            cachedLanguage = language;
        }
        return localized;
    }

    public DictionaryIndex() {
        for (DictionaryJournal category : legacyCategoryOrder()) {
            ArrayList<String> keys = new ArrayList<>(category.keyList());
            ArrayList<Integer> images = new ArrayList<>(category.imageList());
            for (int i = 0; i < keys.size(); i++) {
                String key = keys.get(i);
                String title = M.L(Dict.class, key);
                String body = M.L(Dict.class, key + "_d");
                entries.add(new Entry(key, title, body, category, images.get(i), sectionOf(key, category)));
            }
        }
    }

    /** CLI reference only. Include general mechanics, not unlockable stories or run knowledge. */
    public static DictionaryIndex withBasicTutorials() {
        DictionaryIndex index = new DictionaryIndex();
        Document guide = Document.ADVENTURERS_GUIDE;
        for (String page : Arrays.asList(Document.GUIDE_EXAMINING, Document.GUIDE_SURPRISE_ATKS,
                Document.GUIDE_IDING, Document.GUIDE_FOOD, Document.GUIDE_SEARCHING, Document.GUIDE_ALCHEMY,
                "Strength", "Upgrades", "Levelling", "Positioning", "Magic")) {
            String key = "guide_" + normalize(page);
            String title = guide.pageTitle(page);
            String body = guide.pageBody(page);
            if (!Messages.NO_TEXT_FOUND.equals(title) && !Messages.NO_TEXT_FOUND.equals(body)) {
                DictionaryJournal category = DictionaryJournal.DOCUMENTS;
                index.entries.add(new Entry(key, title, body, category, ItemSpriteSheet.GUIDE_PAGE,
                        sectionOf(key, category)));
            }
        }
        for (Class<?> type : Generator.Category.STONE.classes) {
            String key = "runestone_" + normalize(type.getSimpleName());
            String title = Messages.get(type, "name");
            String body = Messages.get(type, "desc");
            if (!Messages.NO_TEXT_FOUND.equals(title) && !Messages.NO_TEXT_FOUND.equals(body)) {
                DictionaryJournal category = DictionaryJournal.ALCHEMY;
                index.entries.add(new Entry(key, title, body, category, ItemSpriteSheet.STONE_HOLDER,
                        sectionOf(key, category)));
            }
        }
        return index;
    }

    public static DictionaryJournal[] legacyCategoryOrder() {
        return LEGACY_CATEGORY_ORDER.clone();
    }

    public Entry get(String key) {
        for (Entry entry : entries) {
            if (entry.key.equals(key)) {
                return entry;
            }
        }
        return null;
    }

    public ArrayList<Result> search(String query, DictionaryJournal category, String section) {
        String normalizedQuery = normalize(query);
        ArrayList<String> words = queryWords(query);
        String normalizedSection = normalize(section);
        ArrayList<Result> result = new ArrayList<>();

        for (Entry entry : entries) {
            if (category != null && entry.category != category) {
                continue;
            }
            if (!matchesSection(entry, normalizedSection)) {
                continue;
            }

            String haystack = entry.searchText;
            boolean matches = true;
            for (String word : words) {
                if (!haystack.contains(word)) {
                    matches = false;
                    break;
                }
            }
            if (!matches || (words.isEmpty() && normalizedQuery.length() > 0 && !haystack.contains(normalizedQuery))) {
                continue;
            }

            result.add(new Result(entry, score(entry, words, normalizedQuery), excerpt(entry, words)));
        }

        Collections.sort(result, new Comparator<Result>() {
            @Override
            public int compare(Result left, Result right) {
                return Integer.compare(right.score, left.score);
            }
        });
        return result;
    }

    public static String plain(String value) {
        if (value == null || value.length() == 0) {
            return "";
        }
        StringBuilder result = new StringBuilder(value.length());
        boolean pendingSpace = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '_') {
                continue;
            }
            if (Character.isWhitespace(c)) {
                pendingSpace = true;
                continue;
            }
            if (pendingSpace && result.length() > 0) {
                result.append(' ');
            }
            pendingSpace = false;
            result.append(c);
        }
        return result.toString().trim();
    }

    private static ArrayList<String> queryWords(String query) {
        ArrayList<String> words = new ArrayList<>();
        if (query == null) {
            return words;
        }
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            if (Character.isWhitespace(c)) {
                if (current.length() > 0) {
                    words.add(normalize(current.toString()));
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0) {
            words.add(normalize(current.toString()));
        }
        return words;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private static int score(Entry entry, ArrayList<String> words, String query) {
        int score = 0;
        for (String word : words) {
            String title = entry.normalizedTitle;
            if (title.equals(word)) {
                score += 10000;
            } else if (title.startsWith(word)) {
                score += 6000;
            } else if (title.contains(word)) {
                score += 4000;
            }
            if (entry.normalizedKey.equals(word)) {
                score += 5000;
            } else if (entry.normalizedKey.contains(word)) {
                score += 1800;
            }
            if (entry.normalizedSection.contains(word)) {
                score += 700;
            }
            if (entry.normalizedBody.contains(word)) {
                score += 300;
            }
        }
        if (words.isEmpty() && query.length() == 0) {
            return 0;
        }
        return score;
    }

    private static String excerpt(Entry entry, ArrayList<String> words) {
        String body = entry.plainBody;
        int start = 0;
        for (String word : words) {
            int position = entry.normalizedBody.indexOf(word);
            if (position >= 0) {
                start = Math.max(0, position - 18);
                break;
            }
        }
        int end = Math.min(body.length(), start + 92);
        String result = body.substring(start, end).trim();
        if (end < body.length()) {
            result += "...";
        }
        return result;
    }

    private static boolean matchesSection(Entry entry, String section) {
        return section.length() == 0 || ALL.equals(section) || entry.sections.contains(section);
    }

    private static Set<String> sectionOf(String key, DictionaryJournal category) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        String normalizedKey = normalize(key);
        int separator = normalizedKey.indexOf('_');
        if (separator > 0) {
            result.add(normalizedKey.substring(0, separator));
        }
        result.add(category.name().toLowerCase(Locale.ROOT));

        if (normalizedKey.startsWith("tower_")) {
            result.add("tower");
        }
        if (category == DictionaryJournal.MOBS) {
            if (normalizedKey.contains("boss") || normalizedKey.equals("mob_goo")
                    || normalizedKey.equals("mob_tengu") || normalizedKey.equals("mob_dm300")
                    || normalizedKey.equals("mob_yog")) {
                result.add("boss");
            }
            if (normalizedKey.startsWith("tower_")
                    && (normalizedKey.contains("pestilence") || normalizedKey.contains("death_knight")
                    || normalizedKey.contains("gentleman") || normalizedKey.contains("hunger")
                    || normalizedKey.startsWith("tower_enticed_")
                    || normalizedKey.equals("tower_war_knight") || normalizedKey.equals("tower_war_eye"))) {
                result.add("boss");
            }
        }
        if (category == DictionaryJournal.WEAPONS) {
            if (normalizedKey.startsWith("melee_")) {
                result.add("melee");
            } else if (normalizedKey.startsWith("missile_")) {
                result.add("missile");
            } else if (normalizedKey.startsWith("weapon_ench")) {
                result.add("enchant");
            }
        }
        if (category == DictionaryJournal.DOCUMENTS) {
            if (normalizedKey.startsWith("info_")) {
                result.add("info");
            }
            if (normalizedKey.startsWith("quest_")) {
                result.add("quest");
            }
        }
        return result;
    }

    public static class Entry {
        public final String key;
        public final String title;
        public final String body;
        public final String plainBody;
        public final String searchText;
        public final DictionaryJournal category;
        public final int imageSheet;
        public final Set<String> sections;
        private final String normalizedTitle;
        private final String normalizedKey;
        private final String normalizedBody;
        private final String normalizedSection;

        private Entry(String key, String title, String body, DictionaryJournal category,
                      int imageSheet, Set<String> sections) {
            this.key = key;
            this.title = title;
            this.body = body;
            this.plainBody = plain(body);
            this.category = category;
            this.imageSheet = imageSheet;
            this.sections = Collections.unmodifiableSet(new LinkedHashSet<>(sections));
            this.normalizedTitle = normalize(title);
            this.normalizedKey = normalize(key);
            this.normalizedBody = normalize(plainBody);
            this.normalizedSection = normalize(this.sections.toString());
            this.searchText = normalizedTitle + " " + normalizedKey + " "
                    + normalizedBody + " " + normalizedSection;
        }
    }

    public static class Result {
        public final Entry entry;
        public final int score;
        public final String excerpt;

        private Result(Entry entry, int score, String excerpt) {
            this.entry = entry;
            this.score = score;
            this.excerpt = excerpt;
        }
    }

    public static class History {
        private static final String FAVORITES = "dictionary_favorites";
        private static final String RECENT = "dictionary_recent";
        private static final int RECENT_LIMIT = 20;

        public final ArrayList<String> favorites = new ArrayList<>();
        public final ArrayList<String> recent = new ArrayList<>();
        private boolean settingsLoaded;

        public synchronized void load() {
            if (settingsLoaded || Gdx.app == null) {
                return;
            }

            favorites.clear();
            recent.clear();
            addDelimited(favorites, SPDSettings.getString(FAVORITES, ""));
            addDelimited(recent, SPDSettings.getString(RECENT, ""));
            trimRecent();
            settingsLoaded = true;
        }

        public synchronized void toggleFavorite(String key) {
            load();
            if (favorites.contains(key)) {
                favorites.remove(key);
            } else {
                favorites.add(key);
            }
            saveSettings();
        }

        public synchronized void read(String key) {
            load();
            recent.remove(key);
            recent.add(0, key);
            trimRecent();
            saveSettings();
        }

        public synchronized void store(Bundle bundle) {
            load();
            bundle.put(FAVORITES, favorites.toArray(new String[0]));
            bundle.put(RECENT, recent.toArray(new String[0]));
        }

        public synchronized void restore(Bundle bundle) {
            load();
            boolean hasFavorites = bundle != null && bundle.contains(FAVORITES);
            boolean hasRecent = bundle != null && bundle.contains(RECENT);
            if (!hasFavorites && !hasRecent) {
                return;
            }
            favorites.clear();
            recent.clear();
            if (hasFavorites) {
                String[] savedFavorites = bundle.getStringArray(FAVORITES);
                if (savedFavorites != null) {
                    addUnique(favorites, Arrays.asList(savedFavorites));
                }
            }
            if (hasRecent) {
                String[] savedRecent = bundle.getStringArray(RECENT);
                if (savedRecent != null) {
                    addUnique(recent, Arrays.asList(savedRecent));
                }
                trimRecent();
            }
            settingsLoaded = true;
            saveSettings();
        }

        private static void addUnique(ArrayList<String> target, Collection<String> values) {
            if (values == null) {
                return;
            }
            HashSet<String> seen = new HashSet<>();
            for (String value : values) {
                if (value != null && seen.add(value)) {
                    target.add(value);
                }
            }
        }

        private static void addDelimited(ArrayList<String> target, String value) {
            if (value == null || value.isEmpty()) {
                return;
            }
            addUnique(target, Arrays.asList(value.split(",")));
        }

        private void trimRecent() {
            while (recent.size() > RECENT_LIMIT) {
                recent.remove(recent.size() - 1);
            }
        }

        private void saveSettings() {
            if (Gdx.app != null) {
                SPDSettings.put(FAVORITES, String.join(",", favorites));
                SPDSettings.put(RECENT, String.join(",", recent));
            }
        }
    }
}
