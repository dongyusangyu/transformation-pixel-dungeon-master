package com.shatteredpixel.shatteredpixeldungeon.desktop;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

/** Process-wide exclusion for a desktop data directory, regardless of its control mode. */
public final class DesktopProfileLock implements AutoCloseable {
    public static final String FILE_NAME = ".cli.lock";
    private static final Set<Path> HELD = new HashSet<>();
    private final Path directory;
    private final FileChannel channel;
    private final FileLock lock;
    private boolean closed;

    public static synchronized DesktopProfileLock acquire(Path directory) throws IOException {
        Files.createDirectories(directory);
        Path canonical = directory.toRealPath();
        // On POSIX, closing a second descriptor for this file can drop this process's lock.
        if (HELD.contains(canonical)) throw new IOException("PROFILE_LOCKED");
        FileChannel channel = FileChannel.open(canonical.resolve(FILE_NAME), StandardOpenOption.CREATE,
                StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
        try {
            FileLock lock;
            try { lock = channel.tryLock(); }
            catch (OverlappingFileLockException busy) { throw new IOException("PROFILE_LOCKED", busy); }
            if (lock == null) throw new IOException("PROFILE_LOCKED");
            if (channel.size() == 0) {
                // Keep WelcomeScene's zero-byte cleanup from unlinking the locked file.
                ByteBuffer marker = ByteBuffer.wrap("Desktop profile lock\n".getBytes(StandardCharsets.UTF_8));
                while (marker.hasRemaining()) channel.write(marker);
                channel.force(true);
            }
            HELD.add(canonical);
            return new DesktopProfileLock(canonical, channel, lock);
        } catch (IOException | RuntimeException failure) {
            try { channel.close(); }
            catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }

    private DesktopProfileLock(Path directory, FileChannel channel, FileLock lock) {
        this.directory = directory;
        this.channel = channel;
        this.lock = lock;
    }

    public Path directory() { return directory; }

    @Override public void close() throws IOException {
        synchronized (DesktopProfileLock.class) {
            if (closed) return;
            closed = true;
            try { lock.release(); }
            finally {
                try { channel.close(); }
                finally { HELD.remove(directory); }
            }
        }
    }
}
