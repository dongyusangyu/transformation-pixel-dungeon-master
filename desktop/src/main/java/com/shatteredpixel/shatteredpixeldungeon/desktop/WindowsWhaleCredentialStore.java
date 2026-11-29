package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.sun.jna.platform.win32.Crypt32;
import com.sun.jna.platform.win32.Kernel32Util;
import com.sun.jna.platform.win32.WinCrypt;
import com.watabou.utils.PlatformSupport.SecureDeviceStorage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

/** This file contains only a user-scoped Windows DPAPI record, outside the game/save directory. */
final class WindowsWhaleCredentialStore implements SecureDeviceStorage {
    private final Path file;

    static SecureDeviceStorage open() {
        try {
            if (!System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) return null;
            String local = System.getenv("LOCALAPPDATA");
            if (local == null || local.isEmpty()) return null;
            Path directory = Paths.get(local);
            return directory.isAbsolute()
                    ? new WindowsWhaleCredentialStore(directory.resolve("TransformationPixelDungeon").resolve("whale-credential.dpapi"))
                    : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    WindowsWhaleCredentialStore(Path file) {
        this.file = file;
    }

    @Override public byte[] load() throws IOException {
        if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) return null;
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.size(file) > 8192) {
            throw new IOException("Invalid protected credential record");
        }
        return protect(Files.readAllBytes(file), false);
    }

    @Override public void save(byte[] value) throws IOException {
        byte[] ciphertext = protect(value, true);
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "whale-", ".dpapi");
        try {
            Files.write(temp, ciphertext);
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    @Override public void clear() throws IOException {
        Files.deleteIfExists(file);
    }

    private static byte[] protect(byte[] bytes, boolean encrypt) throws IOException {
        if (bytes.length == 0 || bytes.length > 8192) throw new IOException("Invalid credential size");
        try {
            WinCrypt.DATA_BLOB input = new WinCrypt.DATA_BLOB(bytes);
            WinCrypt.DATA_BLOB output = new WinCrypt.DATA_BLOB();
            try {
                int flags = WinCrypt.CRYPTPROTECT_UI_FORBIDDEN; // Current user, never LOCAL_MACHINE.
                boolean ok = encrypt
                        ? Crypt32.INSTANCE.CryptProtectData(input, null, null, null, null, flags, output)
                        : Crypt32.INSTANCE.CryptUnprotectData(input, null, null, null, null, flags, output);
                if (!ok || output.pbData == null || output.cbData <= 0 || output.cbData > 8192) {
                    throw new IOException("Invalid protected credential record");
                }
                return output.getData();
            } finally {
                if (encrypt) input.pbData.clear(input.cbData);
                if (output.pbData != null) {
                    try {
                        if (!encrypt && output.cbData > 0) output.pbData.clear(output.cbData);
                    } finally {
                        Kernel32Util.freeLocalMemory(output.pbData);
                    }
                }
            }
        } catch (RuntimeException | LinkageError ignored) {
            throw new IOException("Device credential storage unavailable");
        }
    }
}
