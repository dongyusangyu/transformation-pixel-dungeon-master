package com.shatteredpixel.shatteredpixeldungeon.items.quest.vault;

/** Explicit save codes must stay stable when more heroes are added. */
public enum VaultMirrorProfile {
    WAITING(0), WARRIOR(1), MAGE(2), ROGUE(3), HUNTRESS(4), DUELIST(5), CLERIC(6),
    NINJA(7), DM400(8), SLIMEGIRL(9), PRINCESS(10), FRIAR(11), RATKING(12);

    public final int code;
    VaultMirrorProfile(int code) { this.code = code; }
    public static VaultMirrorProfile fromCode(int code) {
        for (VaultMirrorProfile profile : values()) if (profile.code == code) return profile;
        return WAITING;
    }
}
