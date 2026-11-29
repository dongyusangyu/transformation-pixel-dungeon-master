package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopLauncher;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopProfileLock;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.*;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;

/** Private CLI sidecar files in an already locked data directory. */
public final class AgentMinCliProfile implements AutoCloseable {
    private final Path directory;
    private final DesktopProfileLock ownedLock;
    private boolean closed;

    public static AgentMinCliProfile open(Path root, String name) throws IOException {
        validateName(name);
        rejectPlayerOverlap(root.toAbsolutePath().normalize().resolve(name));
        Files.createDirectories(root);
        Path canonicalRoot = root.toRealPath();
        Path directory = canonicalRoot.resolve(name);
        if (Files.isSymbolicLink(directory)) throw new IOException("PROFILE_SYMLINK");
        DesktopProfileLock lock = DesktopProfileLock.acquire(directory);
        try {
            if (!lock.directory().equals(directory)) throw new IOException("PROFILE_PATH_CHANGED");
            rejectPlayerOverlap(directory);
            restrict(directory, true);
            restrict(directory.resolve(DesktopProfileLock.FILE_NAME), false);
            return new AgentMinCliProfile(directory, lock);
        } catch (IOException | RuntimeException failure) {
            try { lock.close(); }
            catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    static AgentMinCliProfile openPlayer(DesktopProfileLock lock) throws IOException {
        // DesktopLauncher owns this lock until process exit. Only sidecar files are private.
        return new AgentMinCliProfile(lock.directory(), null);
    }

    private static void rejectPlayerOverlap(Path candidate) throws IOException {
        Path player = DesktopLauncher.playerDataDirectory();
        if (player == null) return;
        player = canonicalIncludingMissing(player.normalize());
        Path actual = canonicalIncludingMissing(candidate);
        if (actual.startsWith(player) || player.startsWith(actual)) {
            throw new IOException("FORMAL_PROFILE_REQUIRES_OPT_IN");
        }
    }

    private static Path canonicalIncludingMissing(Path path) throws IOException {
        try { return path.toRealPath(); }
        catch (NoSuchFileException missing) {
            if (path.getParent() == null) throw missing;
            return canonicalIncludingMissing(path.getParent()).resolve(path.getFileName());
        }
    }

    static void validateName(String name) {
        if (name == null || !name.matches("[\\p{L}\\p{N}_-]{1,64}") || name.equalsIgnoreCase("player")
                || name.toUpperCase(Locale.ROOT).matches("CON|PRN|AUX|NUL|COM[0-9]|LPT[0-9]")) {
            throw new IllegalArgumentException("INVALID_PROFILE");
        }
    }

    private AgentMinCliProfile(Path directory, DesktopProfileLock ownedLock) throws IOException {
        this.directory = directory;
        this.ownedLock = ownedLock;
        // A dead process can leave connection details; never trust them when reopening.
        Files.deleteIfExists(directory.resolve("cli-connection.json"));
        Files.deleteIfExists(directory.resolve("cli-control.json"));
        Files.deleteIfExists(directory.resolve("cli-last-exit.json"));
    }

    public Path directory() { return directory; }

    public synchronized void writeConnection(int port, String session, String token) throws IOException {
        if (closed) throw new IOException("PROFILE_CLOSED");
        JsonValue value = new JsonValue(JsonValue.ValueType.object);
        value.addChild("host", new JsonValue("127.0.0.1"));
        value.addChild("port", new JsonValue(port));
        value.addChild("sessionId", new JsonValue(session));
        value.addChild("token", new JsonValue(token));
        writePrivate("cli-connection.json", value);
    }

    synchronized void confirmQuit(String session, String request) throws IOException {
        confirmQuit(session, request, null);
    }

    synchronized void confirmQuit(String session, String request, String parent) throws IOException {
        if (closed) throw new IOException("PROFILE_CLOSED");
        JsonValue value = new JsonValue(JsonValue.ValueType.object);
        value.addChild("sessionId", new JsonValue(session));
        value.addChild("requestId", new JsonValue(request));
        if (parent != null) value.addChild("parentRequestId", new JsonValue(parent));
        writePrivate("cli-last-exit.json", value);
    }

    // A dropped connection, including one cleaned by the JVM shutdown hook, is not a quit receipt.
    static JsonValue quitReceipt(Path connection, String session, String request) {
        if (connection == null || session == null || request == null || connection.getFileName() == null
                || !connection.getFileName().toString().equals("cli-connection.json")) return null;
        Path file = connection.resolveSibling("cli-last-exit.json");
        try (java.io.InputStream stream = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            JsonValue value = AgentMinCliMain.parse(AgentMinCliMain.read(stream, 1024));
            String selected = value.getString("requestId");
            String parent = value.getString("parentRequestId", null);
            if (value.size != (parent == null ? 2 : 3) || !session.equals(value.getString("sessionId"))
                    || (!request.equals(selected) && !request.equals(parent))) return null;
            JsonValue receipt = new JsonValue(JsonValue.ValueType.object);
            receipt.addChild("sessionId", new JsonValue(session));
            receipt.addChild("requestId", new JsonValue(request));
            receipt.addChild("state", new JsonValue("completed"));
            receipt.addChild("effectsStarted", new JsonValue(true));
            receipt.addChild("error", new JsonValue(""));
            JsonValue data = new JsonValue(JsonValue.ValueType.object);
            if (parent == null) {
                data.addChild("operation", new JsonValue("run.quit"));
            } else {
                data.addChild("outcome", new JsonValue("application_exited"));
                if (request.equals(selected)) data.addChild("parentRequestId", new JsonValue(parent));
            }
            receipt.addChild("data", data);
            return receipt;
        } catch (IOException | RuntimeException unavailable) { return null; }
    }

    private void writePrivate(String name, JsonValue value) throws IOException {
        Path temporary = Files.createTempFile(directory, ".cli-private-", ".tmp");
        try {
            restrict(temporary, false);
            Files.write(temporary, value.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8));
            Path destination = directory.resolve(name);
            try { Files.move(temporary, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { Files.deleteIfExists(temporary); }
    }

    static void restrict(Path path, boolean directory) throws IOException {
        PosixFileAttributeView posix = Files.getFileAttributeView(path, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (posix != null) {
            posix.setPermissions(PosixFilePermissions.fromString(directory ? "rwx------" : "rw-------"));
            return;
        }
        AclFileAttributeView acl = Files.getFileAttributeView(path, AclFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (acl == null) throw new IOException("PRIVATE_PROFILE_PERMISSIONS_UNSUPPORTED");
        AclEntry.Builder entry = AclEntry.newBuilder().setType(AclEntryType.ALLOW)
                .setPrincipal(acl.getOwner()).setPermissions(EnumSet.allOf(AclEntryPermission.class));
        if (directory) entry.setFlags(AclEntryFlag.DIRECTORY_INHERIT, AclEntryFlag.FILE_INHERIT);
        acl.setAcl(Collections.singletonList(entry.build()));
    }

    @Override public synchronized void close() throws IOException {
        if (closed) return;
        closed = true;
        try {
            Files.deleteIfExists(directory.resolve("cli-connection.json"));
            Files.deleteIfExists(directory.resolve("cli-control.json"));
        }
        finally { if (ownedLock != null) ownedLock.close(); }
    }
}
