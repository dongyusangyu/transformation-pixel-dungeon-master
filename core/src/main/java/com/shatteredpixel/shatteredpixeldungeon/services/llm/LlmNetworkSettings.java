package com.shatteredpixel.shatteredpixeldungeon.services.llm;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.watabou.noosa.Game;
import com.watabou.utils.PlatformSupport.SecureDeviceStorage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Consumer;

/** Device-local model preferences. Only supported OS-protected storage can persist credentials. */
public final class LlmNetworkSettings {
    private static final String PREFS = "whale_model_device";
    private static final String KEY_VERSION = "credential_version";
    private static final LlmSecretStore SECRETS = new LlmSecretStore();
    private static final LlmTransport TRANSPORT = new LlmTransport(SECRETS, LlmNetworkSettings::networkAllowed);
    // A cosmetic batch must not occupy the one request slot reserved for a battle decision.
    private static final LlmTransport NARRATION = new LlmTransport(SECRETS, LlmNetworkSettings::networkAllowed);
    private static boolean loaded;
    private static boolean remembered;
    private static volatile LlmProfile profile;
    private static volatile long revision;

    public static synchronized LlmProfile profile() {
        if (!loaded && Gdx.app != null) {
            loaded = true;
            remembered = false;
            Preferences prefs = Gdx.app.getPreferences(PREFS);
            if (prefs != null && prefs.contains("base")) {
                try {
                    profile = new LlmProfile(prefs.getBoolean("enabled", false),
                            LlmProfile.Protocol.valueOf(prefs.getString("protocol")), prefs.getString("base"),
                            prefs.getString("model"), LlmProfile.Auth.valueOf(prefs.getString("auth")),
                            prefs.getBoolean("legacy", false));
                } catch (RuntimeException ignored) { profile = null; }
                restoreKey(prefs, profile);
            }
        }
        return profile;
    }

    public static long revision() { return revision; }
    public static synchronized boolean available() { return TRANSPORT.available(profile()); }
    public static synchronized boolean narrationAvailable() { return NARRATION.available(profile()); }

    private static boolean networkAllowed() {
        return Game.platform != null && (!SPDSettings.WiFi() || Game.platform.connectedToUnmeteredNetwork());
    }

    /** Accepts a battle request atomically with respect to disable, credential, and endpoint changes. */
    public static synchronized LlmTransport.Request submitCurrent(long expectedRevision, String instructions,
            String observationJson, long timeoutMillis, Consumer<LlmTransport.Reply> callback) {
        LlmProfile current = profile();
        if (revision != expectedRevision) return null;
        return TRANSPORT.submit(current, instructions, observationJson, timeoutMillis, callback);
    }

    public static synchronized LlmTransport.Request submitDirectCurrent(long expectedRevision, String instructions,
            String observationJson, long deadlineNanos, Consumer<LlmTransport.Reply> callback) {
        LlmProfile current = profile();
        if (revision != expectedRevision) return null;
        return TRANSPORT.submitDirect(current, instructions, observationJson, deadlineNanos, callback);
    }

    public static synchronized LlmTransport.Request submitBattleNarrationCurrent(long expectedRevision, String instructions,
            String cuesJson, Consumer<LlmTransport.Reply> callback) {
        LlmProfile current = profile();
        if (revision != expectedRevision) return null;
        return NARRATION.submitBattleNarration(current, instructions, cuesJson, callback);
    }

    public static synchronized LlmTransport.Request submitNarrationCurrent(long expectedRevision, String instructions,
            String cuesJson, Consumer<LlmTransport.Reply> callback) {
        return submitNarrationCurrent(expectedRevision, instructions, cuesJson, 8000L, callback);
    }

    public static synchronized LlmTransport.Request submitNarrationCurrent(long expectedRevision, String instructions,
            String cuesJson, long timeoutMillis, Consumer<LlmTransport.Reply> callback) {
        LlmProfile current = profile();
        if (revision != expectedRevision) return null;
        return NARRATION.submitNarration(current, instructions, cuesJson, timeoutMillis, callback);
    }

    /** Explicit consent is for this single diagnostic and does not enable battle requests. */
    public static synchronized LlmTransport.Request testConnection(long expectedRevision, LlmProfile confirmed,
            Consumer<LlmTransport.Reply> callback) {
        if (revision != expectedRevision || !matches(confirmed)) return null;
        return TRANSPORT.submit(confirmed.withEnabled(true),
                "This is a connection test. Reply with exactly A and no other characters.",
                "{\"options\":[\"A\",\"B\"],\"correct\":\"A\"}", 8000L, callback);
    }

    public static synchronized boolean matches(LlmProfile candidate) {
        return candidate != null && candidate.sameBinding(profile());
    }

    /** Save never contacts the provider. Changing the target also disables automatic requests. */
    public static synchronized void saveDraft(LlmProfile draft) {
        LlmProfile old = profile();
        if (!draft.sameBinding(old)) {
            forgetKey();
            update(draft.withEnabled(false));
        }
    }

    public static synchronized void setEnabled(boolean enabled) {
        LlmProfile current = profile();
        if (current != null && current.enabled() != enabled) update(current.withEnabled(enabled));
    }

    public static synchronized boolean hasKey(LlmProfile binding) { return matches(binding) && SECRETS.hasKey(binding); }
    public static synchronized boolean keyRemembered(LlmProfile binding) { return hasKey(binding) && remembered; }

    public static synchronized void replaceKey(LlmProfile binding, char[] key) {
        if (!matches(binding)) throw new IllegalArgumentException("Credential binding changed");
        SECRETS.set(binding, key);
        invalidate();
        remembered = false;
        SecureDeviceStorage storage = secureStorage();
        if (Gdx.app == null) return;
        Preferences prefs = Gdx.app.getPreferences(PREFS);
        if (prefs == null) return;
        // Publish a new non-secret version first; a failed secure write may never revive the old key.
        String version = UUID.randomUUID().toString();
        try {
            prefs.putString(KEY_VERSION, version);
            prefs.flush();
        } catch (RuntimeException unavailable) {
            clearStorage(storage);
            return;
        }
        if (storage == null) return;
        byte[] prefix = credentialPrefix(binding, version);
        byte[] record = Arrays.copyOf(prefix, prefix.length + key.length);
        try {
            for (int i = 0; i < key.length; i++) record[prefix.length + i] = (byte) key[i];
            storage.save(record);
            remembered = true;
        } catch (IOException | RuntimeException unavailable) {
            // The validated in-memory key is still available for this process.
        } finally {
            Arrays.fill(record, (byte) 0);
        }
    }

    public static synchronized void clearKey() {
        forgetKey();
    }

    public static synchronized boolean forgetKey() {
        profile();
        SECRETS.clear();
        remembered = false;
        invalidate();
        try {
            if (Gdx.app != null) {
                Preferences prefs = Gdx.app.getPreferences(PREFS);
                if (prefs != null) {
                    prefs.putString(KEY_VERSION, "");
                    prefs.flush();
                }
            }
        } catch (RuntimeException unavailable) {
            // Still try to delete the protected record if preferences could not flush.
        }
        return clearStorage(secureStorage());
    }

    private static boolean clearStorage(SecureDeviceStorage storage) {
        if (storage == null) return true;
        try {
            storage.clear();
            return true;
        } catch (IOException | RuntimeException unavailable) {
            return false;
        }
    }

    private static SecureDeviceStorage secureStorage() {
        try { return Game.platform == null ? null : Game.platform.whaleCredentialStorage(); }
        catch (RuntimeException | LinkageError unavailable) { return null; }
    }

    private static byte[] credentialPrefix(LlmProfile binding, String version) {
        return ("whale-key-v1\n" + version + '\n' + binding.protocol().name() + '\n' + binding.baseUrl() + '\n'
                + binding.model() + '\n' + binding.auth().name() + '\n' + binding.legacyChatTokens() + '\n')
                .getBytes(StandardCharsets.UTF_8);
    }

    private static void restoreKey(Preferences prefs, LlmProfile binding) {
        if (binding == null || binding.auth() == LlmProfile.Auth.ANONYMOUS) return;
        String version = prefs.getString(KEY_VERSION, "");
        if (version.length() != 36) return;
        SecureDeviceStorage storage = secureStorage();
        if (storage == null) return;
        byte[] record = null;
        char[] key = null;
        try {
            byte[] prefix = credentialPrefix(binding, version);
            record = storage.load();
            if (record == null || record.length <= prefix.length || record.length > prefix.length + 512) return;
            for (int i = 0; i < prefix.length; i++) if (record[i] != prefix[i]) return;
            key = new char[record.length - prefix.length];
            for (int i = 0; i < key.length; i++) key[i] = (char) (record[prefix.length + i] & 0xff);
            SECRETS.set(binding, key);
            remembered = true;
        } catch (IOException | RuntimeException unavailable) {
            // No stored key is offered when platform protection or the bound record cannot be read.
        } finally {
            if (record != null) Arrays.fill(record, (byte) 0);
            if (key != null) Arrays.fill(key, '\0');
        }
    }

    private static void update(LlmProfile next) {
        profile = next;
        invalidate();
        if (Gdx.app == null) return;
        Preferences prefs = Gdx.app.getPreferences(PREFS);
        if (prefs == null) return;
        prefs.putBoolean("enabled", next.enabled());
        prefs.putString("protocol", next.protocol().name());
        prefs.putString("auth", next.auth().name());
        prefs.putString("base", next.baseUrl());
        prefs.putString("model", next.model());
        prefs.putBoolean("legacy", next.legacyChatTokens());
        prefs.flush();
    }

    private static void invalidate() {
        revision++;
        TRANSPORT.cancel();
        NARRATION.cancel();
    }

    private LlmNetworkSettings() { }
}
