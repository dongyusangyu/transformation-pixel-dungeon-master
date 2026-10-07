package com.shatteredpixel.shatteredpixeldungeon.items;

/** Stable identifiers for the choices offered by the gentleman's package. */
public enum SpecialPackageChoice {
    NONE(0),
    BROKEN_SEAL(1),
    MAGES_STAFF(2),
    CLOAK_OF_SHADOWS(3),
    SPIRIT_BOW(4),
    MARTIAL_MASTERY(5),
    HOLY_TOME(6);

    private final int code;

    SpecialPackageChoice(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static SpecialPackageChoice fromOptionIndex(int index) {
        switch (index) {
            case 0: return BROKEN_SEAL;
            case 1: return MAGES_STAFF;
            case 2: return CLOAK_OF_SHADOWS;
            case 3: return SPIRIT_BOW;
            case 4: return MARTIAL_MASTERY;
            case 5: return HOLY_TOME;
            default: return NONE;
        }
    }

    public static SpecialPackageChoice fromCode(int code) {
        for (SpecialPackageChoice choice : values()) {
            if (choice.code == code) return choice;
        }
        return NONE;
    }
}
