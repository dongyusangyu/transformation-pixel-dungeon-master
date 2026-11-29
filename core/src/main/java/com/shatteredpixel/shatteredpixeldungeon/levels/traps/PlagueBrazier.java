package com.shatteredpixel.shatteredpixeldungeon.levels.traps;

/** A visible floor fixture whose entry effect is coordinated by TowerBossLevel. */
public class PlagueBrazier extends Trap {

    public static final boolean GENERATION_CAN_BE_HIDDEN = false;

    public PlagueBrazier() {
        color = WHITE;
        shape = LARGE_DOT;
        visible = true;
        canBeHidden = GENERATION_CAN_BE_HIDDEN;
        canBeSearched = false;
        disarmedByActivation = false;
    }

    @Override
    public void trigger() {
        // Intentionally inert here. TowerBossLevel handles entry, relocation and encounter state.
    }

    @Override
    public void activate() {
    }
}
