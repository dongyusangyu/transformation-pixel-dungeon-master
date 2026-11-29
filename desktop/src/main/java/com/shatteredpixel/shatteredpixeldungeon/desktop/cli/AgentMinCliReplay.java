package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.SaveManager;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Copies a single committed save, without calling the recovery loader or writing to the profile. */
final class AgentMinCliReplay {
    private static final int MAX_BYTES = 24 * 1024 * 1024;
    private static final int MAX_FILES = 2048;
    private final Map<String, SaveManager.SaveCommit> receipts = new LinkedHashMap<>();
    private final Path root;

    AgentMinCliReplay(Path root) { this.root = root; }

    synchronized void remember(String requestId, SaveManager.SaveCommit commit) {
        if (receipts.size() == 32) receipts.remove(receipts.keySet().iterator().next());
        receipts.put(requestId, commit);
    }

    private synchronized SaveManager.SaveCommit receipt(String requestId) {
        return receipts.get(requestId);
    }

    Copy copy(String requestId, String revision) throws Failure {
        SaveManager.SaveCommit commit = receipt(requestId);
        if (commit == null || !Long.toString(commit.revision).equals(revision)) throw new Failure("REPLAY_SAVE_REQUIRED");
        try {
            // Hold the same lock as commits, shard reclamation, queued checkpoints and deletion.
            // Release it before ZIP compression, screenshot capture or any network I/O.
            synchronized (SaveManager.class) {
                if (!SaveManager.isCurrentCommit(commit)) throw new Failure("REPLAY_SAVE_CHANGED");
                String prefix = String.format(Locale.ROOT, "save-%03d", commit.slot);
                Copy copy = new Copy(requestId, commit);
                byte[] main = copyFile(copy, prefix + ".json");
                JsonValue data;
                try (BufferedInputStream input = new BufferedInputStream(new ByteArrayInputStream(main))) {
                    data = AgentMinCliSaveCatalog.readMetadata(input);
                }
                if (!number(data.get("save_revision"), commit.revision)
                        || !number(data.get("slot"), commit.slot)
                        || !number(data.get("lastPlayed"), commit.lastPlayed)) {
                    throw new Failure("REPLAY_SAVE_CHANGED");
                }
                if (!number(data.get("split_save_format"), 1)) throw new Failure("REPLAY_SAVE_INCOMPLETE");
                JsonValue depth = data.get("depth"), branch = data.get("branch"), levels = data.get("level_manifest");
                if (depth == null || branch == null || !depth.isLong() || !branch.isLong() || levels == null
                        || !levels.has("depth_" + depth.asLong() + "_" + branch.asLong())) {
                    throw new Failure("REPLAY_SAVE_INCOMPLETE");
                }
                copyManifest(copy, levels, prefix + "-levels/", "depth_-?[0-9]+_-?[0-9]+", "");
                copyManifest(copy, data.get("event_manifest"), prefix + "-events/", "-?[0-9]+", "event_");
                return copy;
            }
        } catch (Failure failure) {
            throw failure;
        } catch (IOException | RuntimeException invalid) {
            throw new Failure("REPLAY_SAVE_INCOMPLETE");
        }
    }

    private void copyManifest(Copy copy, JsonValue manifest, String directory, String keyPattern, String stem)
            throws IOException {
        if (manifest == null || !manifest.isObject()) throw new Failure("REPLAY_SAVE_INCOMPLETE");
        for (JsonValue shard : manifest) {
            if (shard.name.length() > 32 || !shard.name.matches(keyPattern) || !shard.isLong()
                    || shard.asLong() < 1 || shard.asLong() > copy.commit.revision) {
                throw new Failure("REPLAY_SAVE_INCOMPLETE");
            }
            copyFile(copy, directory + stem + shard.name + "-r" + shard.asLong() + ".dat");
        }
    }

    private byte[] copyFile(Copy copy, String name) throws IOException {
        if (copy.files.size() >= MAX_FILES) throw new Failure("REPLAY_SAVE_TOO_LARGE");
        Path file = root.resolve(name);
        if (!file.startsWith(root) || !file.toRealPath().equals(file)
                || !Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)
                || Files.exists(file.resolveSibling(file.getFileName() + ".del"), LinkOption.NOFOLLOW_LINKS)) {
            throw new Failure("REPLAY_SAVE_INCOMPLETE");
        }
        long length = Files.size(file);
        if (length < 1) throw new Failure("REPLAY_SAVE_INCOMPLETE");
        if (length > MAX_BYTES - copy.bytes) throw new Failure("REPLAY_SAVE_TOO_LARGE");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream((int) length);
        try (InputStream input = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            byte[] buffer = new byte[8192];
            for (int count; (count = input.read(buffer)) != -1;) {
                if (count > length - bytes.size()) throw new Failure("REPLAY_SAVE_INCOMPLETE");
                bytes.write(buffer, 0, count);
            }
        }
        if (bytes.size() != length) throw new Failure("REPLAY_SAVE_INCOMPLETE");
        byte[] data = bytes.toByteArray();
        if (copy.files.put(name, data) != null) throw new Failure("REPLAY_SAVE_INCOMPLETE");
        copy.bytes += data.length;
        return data;
    }

    private static boolean number(JsonValue value, long expected) {
        return value != null && value.isLong() && value.asLong() == expected;
    }

    static final class Copy {
        final String requestId;
        final SaveManager.SaveCommit commit;
        final Map<String, byte[]> files = new LinkedHashMap<>();
        int bytes;

        Copy(String requestId, SaveManager.SaveCommit commit) {
            this.requestId = requestId;
            this.commit = commit;
        }
    }

    static final class Failure extends IOException {
        Failure(String code) { super(code); }
    }
}
