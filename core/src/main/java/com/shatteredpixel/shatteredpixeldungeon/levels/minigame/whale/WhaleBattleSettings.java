package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

import java.nio.charset.StandardCharsets;

/** Non-secret battle form defaults. Nothing in this class is an API credential. */
public final class WhaleBattleSettings {
    private static final String PREFS = "whale_battle_device";
    private static final String MODE = "action_mode", YELL = "ai_yell", CARD = "character_card";
    public static final int CARD_BYTES = 1800;

    private WhaleBattleSettings() { }

    private static Preferences prefs() { return Gdx.app == null ? null : Gdx.app.getPreferences(PREFS); }

    public static WhaleChallengeSession.Mode mode() {
        Preferences prefs = prefs();
        try {
            return prefs == null ? WhaleChallengeSession.Mode.LOCAL
                    : WhaleChallengeSession.Mode.valueOf(prefs.getString(MODE, "LOCAL"));
        } catch (IllegalArgumentException invalid) {
            return WhaleChallengeSession.Mode.LOCAL;
        }
    }

    public static boolean yellEnabled() {
        Preferences prefs = prefs();
        return prefs != null && prefs.getBoolean(YELL, false);
    }

    public static String cardOverride() {
        Preferences prefs = prefs();
        String value = prefs == null ? "" : prefs.getString(CARD, "");
        return validCard(value) ? value : "";
    }

    public static String defaultCard() { return Messages.get(DeepSeekWhale.class, CARD); }

    public static String card() {
        String custom = cardOverride();
        return custom.isEmpty() ? defaultCard() : custom;
    }

    public static boolean validCard(String value) {
        if (value == null || value.getBytes(StandardCharsets.UTF_8).length > CARD_BYTES) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isISOControl(c) && c != '\n' && c != '\r' && c != '\t') return false;
            if (Character.isHighSurrogate(c)) {
                if (++i >= value.length() || !Character.isLowSurrogate(value.charAt(i))) return false;
            } else if (Character.isLowSurrogate(c)) return false;
        }
        return true;
    }

    public static void save(WhaleChallengeSession.Mode mode, boolean yell, String custom) {
        if (mode == null || !validCard(custom)) throw new IllegalArgumentException("Invalid whale battle settings");
        Preferences prefs = prefs();
        if (prefs != null) {
            prefs.putString(MODE, mode.name());
            prefs.putBoolean(YELL, yell);
            prefs.putString(CARD, custom.trim());
            prefs.flush();
        }
    }
}
