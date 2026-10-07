package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.HungerKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.watabou.utils.Bundle;

/** Owner-scoped, absolute-time window for the Hunger Knight's resource adaptation. */
public class HungerKnightPotionPressure extends Buff implements TowerBoss.InternalState {

    private static final float WINDOW_TURNS = 20f;
    private static final String OWNER_ID = "owner_id";
    private static final String EXPIRES_AT = "expires_at";

    private int ownerId = -1;
    private float expiresAt;

    {
        type = buffType.NEUTRAL;
        announced = false;
        revivePersists = true;
    }

    public int ownerId() { return ownerId; }

    @Override public int icon() {
        return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.POISON;
    }

    @Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.7f, 0.5f, 0.1f); }
    @Override public String name() { return "恐药异症"; }
    @Override public String desc() {
        return "饥饿骑士吞噬了资源类天赋。在此效果结束前再次饮用药剂会使你中毒。剩余："
                + dispTurns(Math.max(0f, expiresAt - Actor.absoluteTime())) + "回合。";
    }
    @Override public String iconTextDisplay() {
        return Integer.toString((int)Math.ceil(Math.max(0f, expiresAt - Actor.absoluteTime())));
    }
    @Override public float iconFadePercent() {
        return Math.max(0f, Math.min(1f, (expiresAt - Actor.absoluteTime()) / WINDOW_TURNS));
    }

    public static void onPotionDrank(Hero hero, int ownerId, boolean challengeAlreadyPoisoned) {
        if (hero == null || !TowerBoss.towerRulesActive()) return;
        HungerKnightPotionPressure window = null;
        for (HungerKnightPotionPressure existing : hero.buffs(HungerKnightPotionPressure.class)) {
            if (existing.ownerId == ownerId) window = existing;
            else existing.detach();
        }
        float now = Actor.absoluteTime();
        if (window == null || now >= window.expiresAt) {
            if (window != null) window.detach();
            window = new HungerKnightPotionPressure();
            window.ownerId = ownerId;
            window.expiresAt = now + WINDOW_TURNS;
            window.attachTo(hero);
            return;
        }
        if (!challengeAlreadyPoisoned) {
            Buff.affect(hero, Poison.class).set(poisonDuration(hero.lvl));
        }
    }

    public static boolean release(Hero hero, int ownerId) {
        if (hero == null) return false;
        boolean released = false;
        for (HungerKnightPotionPressure window : hero.buffs(HungerKnightPotionPressure.class)) {
            if (window.ownerId == ownerId) {
                window.detach();
                released = true;
            }
        }
        return released;
    }

    public static boolean releaseAll(Hero hero) {
        if (hero == null) return false;
        boolean released = false;
        for (HungerKnightPotionPressure window : hero.buffs(HungerKnightPotionPressure.class)) {
            window.detach();
            released = true;
        }
        return released;
    }

    static boolean withinWindow(float now, float expiresAt) {
        return now < expiresAt;
    }

    static int poisonDuration(int heroLevel) {
        return 4 + Math.max(0, heroLevel) / 2;
    }

    @Override
    public boolean act() {
        if (!(target instanceof Hero) || !TowerBoss.towerRulesActive()
                || Dungeon.level == null || !HungerKnight.hasResourceAdaptationOwner(ownerId)) {
            detach();
        } else if (!withinWindow(Actor.absoluteTime(), expiresAt)) {
            detach();
        } else {
            spend(TICK);
        }
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(OWNER_ID, ownerId);
        bundle.put(EXPIRES_AT, expiresAt);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt(OWNER_ID);
        expiresAt = bundle.getFloat(EXPIRES_AT);
    }
}
