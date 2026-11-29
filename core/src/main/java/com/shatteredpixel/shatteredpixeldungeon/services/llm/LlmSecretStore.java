package com.shatteredpixel.shatteredpixeldungeon.services.llm;

import java.util.Arrays;

/** One process-only credential bound to the exact destination, protocol and model. */
public final class LlmSecretStore {
    private LlmProfile owner;
    private char[] key;

    public synchronized void set(LlmProfile profile, char[] secret) {
        if (profile == null || profile.auth() == LlmProfile.Auth.ANONYMOUS || secret == null
                || secret.length == 0 || secret.length > 512) throw new IllegalArgumentException("Invalid credential");
        for (char c : secret) if (c < 0x21 || c > 0x7E) throw new IllegalArgumentException("Invalid credential");
        clear();
        owner = profile;
        key = secret.clone();
    }

    public synchronized boolean hasKey(LlmProfile profile) {
        return key != null && owner.sameBinding(profile);
    }

    synchronized char[] copyFor(LlmProfile profile) { return hasKey(profile) ? key.clone() : null; }

    public synchronized void clear() {
        if (key != null) Arrays.fill(key, '\0');
        key = null;
        owner = null;
    }
}
