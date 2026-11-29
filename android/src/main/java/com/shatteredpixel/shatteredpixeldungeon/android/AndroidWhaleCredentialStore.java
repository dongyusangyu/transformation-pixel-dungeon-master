package com.shatteredpixel.shatteredpixeldungeon.android;

import android.annotation.TargetApi;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.AtomicFile;

import com.watabou.utils.PlatformSupport.SecureDeviceStorage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** A dedicated non-exportable key; only authenticated ciphertext is kept in the no-backup directory. */
@TargetApi(23)
final class AndroidWhaleCredentialStore implements SecureDeviceStorage {
    private static final String PROVIDER = "AndroidKeyStore";
    private static final String ALIAS = "whale-credential-v1";
    private static final String CIPHER = "AES/GCM/NoPadding";
    private static final int IV_BYTES = 12, TAG_BYTES = 16, MAX_BYTES = 8192;
    private final AtomicFile file;

    AndroidWhaleCredentialStore(Context context) {
        File directory = context.getNoBackupFilesDir();
        if (directory == null || !directory.isDirectory()) {
            throw new IllegalStateException("Device credential storage unavailable");
        }
        file = new AtomicFile(new File(directory, "whale-credential.bin"));
    }

    private static KeyStore keyStore() throws GeneralSecurityException, IOException {
        KeyStore store = KeyStore.getInstance(PROVIDER);
        store.load(null);
        return store;
    }

    private static SecretKey key(boolean create) throws GeneralSecurityException, IOException {
        SecretKey key = (SecretKey) keyStore().getKey(ALIAS, null);
        if (key != null || !create) return key;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER);
        generator.init(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return generator.generateKey();
    }

    @Override public byte[] load() throws IOException {
        try (DataInputStream input = new DataInputStream(file.openRead())) {
            if (input.readUnsignedByte() != 1) throw new IOException("Invalid protected credential record");
            byte[] iv = new byte[IV_BYTES];
            input.readFully(iv);
            int length = input.readUnsignedShort();
            if (length <= TAG_BYTES || length > MAX_BYTES + TAG_BYTES) {
                throw new IOException("Invalid protected credential record");
            }
            byte[] ciphertext = new byte[length];
            input.readFully(ciphertext);
            if (input.read() != -1) throw new IOException("Invalid protected credential record");
            SecretKey key = key(false);
            if (key == null) return null;
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BYTES * 8, iv));
            return cipher.doFinal(ciphertext);
        } catch (FileNotFoundException missing) {
            return null;
        } catch (GeneralSecurityException | RuntimeException ignored) {
            throw new IOException("Device credential storage unavailable");
        }
    }

    @Override public void save(byte[] value) throws IOException {
        if (value.length == 0 || value.length > MAX_BYTES) throw new IOException("Invalid credential size");
        byte[] iv, ciphertext;
        try {
            Cipher cipher = Cipher.getInstance(CIPHER);
            cipher.init(Cipher.ENCRYPT_MODE, key(true));
            iv = cipher.getIV();
            if (iv.length != IV_BYTES) throw new IOException("Invalid protected credential record");
            ciphertext = cipher.doFinal(value);
        } catch (GeneralSecurityException | RuntimeException ignored) {
            throw new IOException("Device credential storage unavailable");
        }
        FileOutputStream stream = file.startWrite();
        try {
            DataOutputStream output = new DataOutputStream(stream);
            output.writeByte(1);
            output.write(iv);
            output.writeShort(ciphertext.length);
            output.write(ciphertext);
            output.flush();
            stream.getFD().sync();
            file.finishWrite(stream);
        } catch (IOException | RuntimeException failure) {
            file.failWrite(stream);
            throw failure;
        }
    }

    @Override public void clear() throws IOException {
        try {
            keyStore().deleteEntry(ALIAS);
        } catch (GeneralSecurityException | RuntimeException ignored) {
            throw new IOException("Device credential storage unavailable");
        } finally {
            file.delete();
        }
        if (file.getBaseFile().exists()) throw new IOException("Cannot remove protected credential record");
    }
}
