package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.*;
import java.util.*;
import java.util.zip.GZIPInputStream;

/** Disk-only summaries: never calls the recovery loader, instantiates heroes, or writes files. */
final class AgentMinCliSaveCatalog {
    private final Path root;
    private final int gameVersion;
    private final Entry[] published = new Entry[SaveManager.MAX_SLOTS];
    AgentMinCliSaveCatalog(Path root) { this(root, com.watabou.noosa.Game.versionCode); }
    AgentMinCliSaveCatalog(Path root, int gameVersion) { this.root = root; this.gameVersion = gameVersion; }

    Entry inspect(int slot) {
        return inspect(slot, false);
    }

    private Entry inspect(int slot, boolean allowCachedSummary) {
        if (slot < 1 || slot > SaveManager.MAX_SLOTS) throw new IllegalArgumentException("INVALID_SLOT");
        String prefix = String.format(Locale.ROOT, "save-%03d", slot);
        List<Path> artifacts = new ArrayList<>();
        StringBuilder signature = new StringBuilder();
        String state = "empty";
        JsonValue best = null;
        JsonValue marked = null;
        boolean unreadable = false;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(root)) {
            for (Path path : files) {
                String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
                if (name.equals(prefix) || name.startsWith(prefix + ".") || name.startsWith(prefix + "-")
                        || name.equals("game" + slot)) artifacts.add(path);
            }
            artifacts.sort(Comparator.comparing(path -> path.getFileName().toString()));
            if (!artifacts.isEmpty()) state = "residual";
            List<Path> metadataFiles = new ArrayList<>();
            for (Path path : artifacts) {
                BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                appendSignature(signature, root.relativize(path), attrs);
                if (attrs.isSymbolicLink() || attrs.isOther() || (!attrs.isDirectory() && !attrs.isRegularFile())) {
                    state = "unsafe";
                    continue;
                }
                String name = path.getFileName().toString();
                if (!name.equals(name.toLowerCase(Locale.ROOT))) {
                    state = "unsafe";
                    continue;
                }
                if (name.equals(prefix + "-levels") || name.equals(prefix + "-events")) {
                    if (!attrs.isDirectory() || !appendShards(path, signature)) state = "unsafe";
                } else if (name.equals(prefix + ".json") || name.equals(prefix + ".checkpoint")) {
                    if (attrs.isRegularFile()) metadataFiles.add(path);
                    else state = "unsafe";
                }
            }
            String revisionKey = digest(signature.toString());
            Entry previous = published[slot - 1];
            if (allowCachedSummary && !state.equals("unsafe") && previous != null && previous.revision.equals(revisionKey)) {
                return previous;
            }
            for (Path path : metadataFiles) {
                try {
                    JsonValue data = readMetadata(path);
                    if (!data.isObject()) throw new IOException("INVALID_METADATA");
                    checkNumeric(data, "save_revision");
                    boolean removed = artifacts.contains(path.resolveSibling(path.getFileName() + ".del"));
                    JsonValue previousSummary = removed ? marked : best;
                    long revision = data.getLong("save_revision", 0);
                    long previousRevision = previousSummary == null ? 0 : previousSummary.getLong("save_revision", 0);
                    if (revision == 0) checkNumeric(data, "lastPlayed");
                    long lastPlayed = revision == 0 ? data.getLong("lastPlayed", 0) : 0;
                    long previousPlayed = previousSummary == null ? 0 : previousSummary.getLong("lastPlayed", 0);
                    boolean primary = path.getFileName().toString().equals(prefix + ".json");
                    // Match SaveManager.loadGame: timestamps only decide revision-zero legacy ties.
                    if (previousSummary == null || revision > previousRevision
                            || revision == previousRevision && (revision == 0 && lastPlayed > previousPlayed
                            || primary && (revision != 0 || lastPlayed == previousPlayed))) {
                        JsonValue summary;
                        try {
                            summary = summarize(data);
                        } catch (IOException | RuntimeException invalid) {
                            // Keep the candidate ranked, even if its public summary cannot be read.
                            unreadable = true;
                            summary = object();
                            summary.addChild("compatibility", new JsonValue("unreadable"));
                            summary.addChild("save_revision", new JsonValue(revision));
                            summary.addChild("lastPlayed", new JsonValue(lastPlayed));
                        }
                        if (removed) marked = summary;
                        else best = summary;
                    }
                } catch (IOException | RuntimeException invalid) { unreadable = true; }
            }
            if (!state.equals("unsafe")) {
                if (best != null) {
                    state = best.getString("compatibility");
                } else if (unreadable) state = "unreadable";
            }
        } catch (IOException | SecurityException failure) {
            state = "unsafe";
            signature.append("unavailable");
        }
        Entry entry = new Entry(slot, state, digest(signature.toString()), best == null ? marked : best);
        published[slot - 1] = state.equals("occupied") || state.equals("empty") || state.equals("incompatible") ? entry : null;
        return entry;
    }

    private static void checkNumeric(JsonValue data, String key) throws IOException {
        if (data.has(key) && !data.get(key).isNumber()) throw new IOException("INVALID_METADATA");
    }

    private JsonValue summarize(JsonValue data) throws IOException {
        if (!data.has("hero") || !data.get("hero").isObject() || !data.has("version")) {
            throw new IOException("INVALID_METADATA");
        }
        JsonValue hero = data.get("hero");
        if (!data.has("heroClass") && hero.has("class")) {
            if (!hero.get("class").isString()) throw new IOException("INVALID_HERO_CLASS");
            data.addChild("heroClass", new JsonValue(hero.getString("class")));
        }
        if (!data.has("heroLevel") && hero.has("lvl")) {
            checkNumeric(hero, "lvl");
            data.addChild("heroLevel", new JsonValue(hero.getLong("lvl")));
        }
        for (String key : Arrays.asList("version", "heroLevel", "depth", "gold", "lastPlayed", "seed")) {
            checkNumeric(data, key);
        }
        JsonValue branch = data.get("branch");
        if (branch != null && (!branch.isLong() || branch.asLong() < Integer.MIN_VALUE || branch.asLong() > Integer.MAX_VALUE)) {
            throw new IOException("INVALID_BRANCH");
        }
        for (String key : Arrays.asList("heroClass", "custom_seed")) {
            if (data.has(key) && (!data.get(key).isString() || data.getString(key).length() > 128)) {
                throw new IOException("INVALID_METADATA");
            }
        }
        JsonValue summary = object();
        summary.addChild("compatibility", new JsonValue(compatibility(data)));
        for (String key : Arrays.asList("heroClass", "custom_seed", "version", "heroLevel", "depth", "branch",
                "gold", "lastPlayed", "save_revision", "seed")) {
            if (data.has(key)) summary.addChild(key, data.get(key).isString()
                    ? new JsonValue(data.getString(key)) : new JsonValue(data.getLong(key)));
        }
        copyBinding(data, summary);
        for (String key : Arrays.asList("daily", "daily_replay")) {
            if (data.has(key) && !data.get(key).isBoolean()) throw new IOException("INVALID_DAILY_METADATA");
            if (data.getBoolean(key, false)) summary.addChild(key, new JsonValue(true));
        }
        return summary;
    }

    private String compatibility(JsonValue data) {
        JsonValue generation = data.get("generation_version");
        if (generation != null && !generation.isLong()) return "unreadable";
        long version = data.getLong("version");
        return version < com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.v2_4_2
                || version > gameVersion || !Dungeon.isSupportedGenerationVersion(generation == null ? 0 : generation.asLong())
                ? "incompatible" : "occupied";
    }

    private static void copyBinding(JsonValue from, JsonValue summary) throws IOException {
        if (from.has("new_cycle") && !from.get("new_cycle").isBoolean()) throw new IOException("INVALID_BINDING");
        if (!from.getBoolean("new_cycle", false)) return;
        summary.addChild("new_cycle", new JsonValue(true));
        summary.addChild("new_cycle_source_game_id", new JsonValue(from.getString("new_cycle_source_game_id", "")));
        summary.addChild("skin", new JsonValue(from.getInt("skin", 0)));
    }

    // Only delete layouts written by SaveManager. In particular, never hand an
    // unfamiliar subtree to FileHandle.deleteDirectory(), which deletes recursively.
    boolean knownDeletionLayout(int slot) throws IOException {
        String prefix = String.format(Locale.ROOT, "save-%03d", slot);
        if (!root.equals(root.toRealPath())) return false;
        try (DirectoryStream<Path> files = Files.newDirectoryStream(root)) {
            for (Path file : files) {
                String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
                if (name.equals("game" + slot)) return false;
                if (!name.equals(prefix) && !name.startsWith(prefix + ".") && !name.startsWith(prefix + "-")) continue;
                if (!file.equals(file.toRealPath()) || !name.equals(file.getFileName().toString())) return false;
                if (name.matches(prefix + "[.](json|checkpoint)([.](bak|tmp|del))?")) {
                    if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) return false;
                } else if (name.equals(prefix + "-levels") || name.equals(prefix + "-events")) {
                    String stem = name.endsWith("-levels") ? "depth_-?[0-9]+_-?[0-9]+" : "event_-?[0-9]+";
                    try (DirectoryStream<Path> shards = Files.newDirectoryStream(file)) {
                        for (Path shard : shards) {
                            if (!shard.getFileName().toString().matches(stem + "-r[0-9]+[.]dat([.](bak|tmp|del))?")
                                    || !Files.isRegularFile(shard, LinkOption.NOFOLLOW_LINKS)) return false;
                        }
                    }
                } else return false;
            }
        }
        return true;
    }

    GamesInProgress.Info binding(Entry entry) throws IOException {
        JsonValue data = entry.metadata;
        if (data == null) {
            // Backup-only slots are not loadable from the menu, but can still reserve a victory.
            for (String suffix : Arrays.asList(".json.bak", ".checkpoint.bak")) {
                Path backup = root.resolve(String.format(Locale.ROOT, "save-%03d", entry.slot) + suffix);
                if (!Files.isRegularFile(backup, LinkOption.NOFOLLOW_LINKS)) continue;
                JsonValue parsed;
                try { parsed = readMetadata(backup); }
                catch (IOException invalid) { continue; }
                if (parsed.get("hero") != null && (data == null || parsed.getLong("save_revision", 0) > data.getLong("save_revision", 0))) data = parsed;
            }
        }
        if (data == null || !data.getBoolean("new_cycle", false)) return null;
        GamesInProgress.Info info = new GamesInProgress.Info();
        info.slot = entry.slot;
        info.newCycle = true;
        info.newCycleSourceGameID = data.getString("new_cycle_source_game_id", "");
        JsonValue hero = data.get("hero");
        String name = data.getString("heroClass", hero == null ? "" : hero.getString("class", ""));
        if (!name.isEmpty()) info.heroClass = HeroClass.valueOf(name);
        info.level = data.getInt("heroLevel", hero == null ? 0 : hero.getInt("lvl", 0));
        info.skin = data.getInt("skin", 0);
        return info;
    }

    private static void appendSignature(StringBuilder signature, Path name, BasicFileAttributes attrs) {
        signature.append(name.toString().length()).append(':').append(name).append(':').append(attrs.size()).append(':')
                .append(attrs.lastModifiedTime()).append(':').append(attrs.fileKey()).append(';');
    }

    // Level and event shards are flat. Refuse links or unexpected subtrees without descending into them.
    private boolean appendShards(Path directory, StringBuilder signature) throws IOException {
        List<Path> shards = new ArrayList<>();
        try (DirectoryStream<Path> children = Files.newDirectoryStream(directory)) {
            for (Path child : children) {
                if (shards.size() >= 8192) return false;
                shards.add(child);
            }
        }
        Collections.sort(shards);
        for (Path shard : shards) {
            BasicFileAttributes attrs = Files.readAttributes(shard, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (!attrs.isRegularFile() || attrs.isSymbolicLink() || attrs.isOther()) return false;
            appendSignature(signature, root.relativize(shard), attrs);
        }
        return true;
    }

    String snapshot() {
        JsonValue result = object(), slots = new JsonValue(JsonValue.ValueType.array);
        result.addChild("available", new JsonValue(true));
        for (int slot = 1; slot <= SaveManager.MAX_SLOTS; slot++) slots.addChild(inspect(slot, true).json());
        result.addChild("slots", slots);
        return result.toJson(JsonWriter.OutputType.json);
    }

    String dailyBlock(boolean cached) {
        boolean unknown = false;
        for (int slot = 1; slot <= SaveManager.MAX_SLOTS; slot++) {
            Entry entry = inspect(slot, cached);
            if (entry.state.equals("unsafe") || entry.state.equals("unreadable")) unknown = true;
            if ((entry.state.equals("occupied") || entry.state.equals("incompatible"))
                    && entry.metadata.getBoolean("daily", false)) return "DAILY_ALREADY_ACTIVE";
        }
        return unknown ? "SAVE_METADATA_UNAVAILABLE" : null;
    }

    private static JsonValue readMetadata(Path path) throws IOException {
        try (BufferedInputStream input = new BufferedInputStream(Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS))) {
            return readMetadata(input);
        }
    }

    static JsonValue readMetadata(BufferedInputStream input) throws IOException {
            input.mark(2);
            int first = input.read(), second = input.read();
            input.reset();
            try (InputStream decoded = first == 0x1f && second == 0x8b ? new GZIPInputStream(input) : input) {
                // Bound decompressed data as well as on-disk input; summaries never restore game objects.
                String text = AgentMinCliMain.read(decoded, 32 * 1024 * 1024);
                int depth = 0;
                boolean quoted = false, escaped = false;
                for (char c : text.toCharArray()) {
                    if (quoted) {
                        if (escaped) escaped = false;
                        else if (c == '\\') escaped = true;
                        else if (c == '"') quoted = false;
                    } else if (c == '"') quoted = true;
                    else if (c == '{' || c == '[') { if (++depth > 64) throw new IOException("SAVE_TOO_DEEP"); }
                    else if (c == '}' || c == ']') depth--;
                }
                return AgentMinCliMain.parse(text);
            }
    }

    private static String digest(String text) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    static final class Entry {
        final int slot;
        final String state, revision;
        private final JsonValue metadata;
        Entry(int slot, String state, String revision, JsonValue metadata) {
            this.slot = slot; this.state = state; this.revision = revision; this.metadata = metadata;
        }
        boolean empty() { return state.equals("empty"); }
        boolean conflictsWithSeed(long seed) {
            return metadata != null && metadata.has("seed") && metadata.getLong("seed") == seed
                    && metadata.getString("custom_seed", "").isEmpty();
        }
        JsonValue json() {
            JsonValue value = object();
            value.addChild("slot", new JsonValue(slot));
            value.addChild("state", new JsonValue(state));
            value.addChild("slotRevision", new JsonValue(revision));
            value.addChild("empty", new JsonValue(empty()));
            if (metadata != null && (state.equals("occupied") || state.equals("incompatible"))) {
                for (String key : Arrays.asList("heroClass", "custom_seed")) {
                    value.addChild(key, new JsonValue(metadata.getString(key, "")));
                }
                for (String key : Arrays.asList("version", "heroLevel", "depth", "branch", "gold", "lastPlayed", "save_revision")) {
                    value.addChild(key, new JsonValue(metadata.getLong(key, 0)));
                }
                value.addChild("newCycle", new JsonValue(metadata.getBoolean("new_cycle", false)));
                value.addChild("daily", new JsonValue(metadata.getBoolean("daily", false)));
                value.addChild("dailyReplay", new JsonValue(metadata.getBoolean("daily_replay", false)));
            }
            return value;
        }
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
}
