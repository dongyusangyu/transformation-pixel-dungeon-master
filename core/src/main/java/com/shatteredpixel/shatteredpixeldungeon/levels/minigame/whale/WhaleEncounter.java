package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;


/** Opt-in, per-session arena authority. No ordinary dungeon level binds a whale. */
public interface WhaleEncounter {
    long sessionId();
    boolean isActive(DeepSeekWhale boss);
    boolean openingReady(DeepSeekWhale boss);
    boolean canHeroRespond(DeepSeekWhale boss, int[] dangerCells);
    default boolean canHeroRespondToPunch(DeepSeekWhale boss, int[] dangerCells) {
        return canHeroRespond(boss, dangerCells);
    }
    boolean isReef(int cell);
    boolean isShallowWater(int cell);
    boolean isSafeLanding(int cell);
    void windupChanged(DeepSeekWhale boss, WhaleCombat.Windup previous, WhaleCombat.Windup current);
    void phaseTwoStarted(DeepSeekWhale boss);
}
