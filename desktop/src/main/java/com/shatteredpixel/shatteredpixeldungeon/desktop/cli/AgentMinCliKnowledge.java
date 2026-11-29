package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryIndex;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryJournal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Languages;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The render thread publishes the immutable reference index for HTTP readers. */
final class AgentMinCliKnowledge {
    static final int MAX_LIMIT = 50;
    static final int DEFAULT_LIMIT = 20;
    private volatile Snapshot published;

    void capture() {
        Languages language = Messages.lang();
        Snapshot previous = published;
        if (previous == null || previous.language != language) {
            published = new Snapshot(previous == null ? 1 : previous.revision + 1, language,
                    DictionaryIndex.withBasicTutorials());
        }
    }

    JsonValue read(boolean search, Map<String, String> args) {
        validate(search, args);
        Snapshot snapshot = published;
        if (snapshot == null) throw new IllegalStateException("SNAPSHOT_UNAVAILABLE");
        if (args.containsKey("revision") && snapshot.revision != Long.parseLong(args.get("revision"))) {
            throw new IllegalStateException("STALE_KNOWLEDGE");
        }
        JsonValue result = object();
        result.addChild("revision", new JsonValue(snapshot.revision));
        result.addChild("language", new JsonValue(snapshot.language.code()));
        if (search) {
            String categoryName = args.getOrDefault("category", DictionaryIndex.ALL);
            DictionaryJournal category = categoryName.equalsIgnoreCase(DictionaryIndex.ALL)
                    ? null : DictionaryJournal.valueOf(categoryName.toUpperCase(Locale.ROOT));
            List<DictionaryIndex.Result> matches = snapshot.index.search(args.getOrDefault("q", ""), category,
                    args.getOrDefault("section", DictionaryIndex.ALL));
            int offset = Integer.parseInt(args.getOrDefault("offset", "0"));
            int limit = Integer.parseInt(args.getOrDefault("limit", Integer.toString(DEFAULT_LIMIT)));
            int end = (int) Math.min(matches.size(), (long) offset + limit);
            JsonValue rows = new JsonValue(JsonValue.ValueType.array);
            for (int i = offset; i < end; i++) {
                DictionaryIndex.Result match = matches.get(i);
                JsonValue row = entry(match.entry);
                row.addChild("excerpt", new JsonValue(match.excerpt));
                rows.addChild(row);
            }
            result.addChild("results", rows);
            result.addChild("total", new JsonValue(matches.size()));
            result.addChild("offset", new JsonValue(offset));
            result.addChild("nextOffset", end < matches.size() ? new JsonValue(end) : new JsonValue(JsonValue.ValueType.nullValue));
        } else {
            DictionaryIndex.Entry match = snapshot.index.get(args.get("id"));
            if (match == null) return null;
            JsonValue row = entry(match);
            row.addChild("body", new JsonValue(match.body));
            result.addChild("entry", row);
        }
        return result;
    }

    static void validate(boolean search, Map<String, String> args) {
        if (args.containsKey("revision") && number(args.get("revision"), Long.MAX_VALUE) == 0) throw new IllegalArgumentException();
        if (search) {
            String query = args.getOrDefault("q", "");
            if (query.codePointCount(0, query.length()) > 128 || query.codePoints().anyMatch(c ->
                    Character.isISOControl(c) || c == 0xfffd || c >= Character.MIN_SURROGATE && c <= Character.MAX_SURROGATE)) {
                throw new IllegalArgumentException();
            }
            id(args.getOrDefault("category", DictionaryIndex.ALL));
            id(args.getOrDefault("section", DictionaryIndex.ALL));
            if (number(args.getOrDefault("limit", Integer.toString(DEFAULT_LIMIT)), MAX_LIMIT) == 0) throw new IllegalArgumentException();
            if (number(args.getOrDefault("offset", "0"), Integer.MAX_VALUE) > 0 && !args.containsKey("revision")) {
                throw new IllegalArgumentException();
            }
        } else id(args.get("id"));
    }

    private static void id(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_]{1,128}")) throw new IllegalArgumentException();
    }

    private static long number(String value, long max) {
        if (!value.matches("[0-9]{1,19}")) throw new IllegalArgumentException();
        long parsed = Long.parseLong(value);
        if (parsed > max) throw new IllegalArgumentException();
        return parsed;
    }

    private static JsonValue entry(DictionaryIndex.Entry entry) {
        JsonValue row = object();
        row.addChild("id", new JsonValue(entry.key));
        row.addChild("title", new JsonValue(entry.title));
        row.addChild("category", new JsonValue(entry.category.name().toLowerCase(Locale.ROOT)));
        JsonValue sections = new JsonValue(JsonValue.ValueType.array);
        for (String section : entry.sections) sections.addChild(new JsonValue(section));
        row.addChild("sections", sections);
        return row;
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }

    private static final class Snapshot {
        final long revision;
        final Languages language;
        final DictionaryIndex index;

        Snapshot(long revision, Languages language, DictionaryIndex index) {
            this.revision = revision;
            this.language = language;
            this.index = index;
        }
    }
}
