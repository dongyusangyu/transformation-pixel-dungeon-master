package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

/** Keeps Degrade active for the owner while preserving unrelated remaining time. */
public class HungerKnightDegradeLease extends Buff implements TowerBoss.InternalState {

    private static final float ENCOUNTER_DURATION = 3f;
    private static final String OWNER_ID = "owner_id";
    private static final String PREEXISTING = "preexisting";
    private static final String EXTERNAL = "external";
    private static final String LAST_COOLDOWN = "last_cooldown";

    private int ownerId = -1;
    private float preexistingRemaining;
    private float externalRemaining;
    private float lastCooldown;

    {
        type = buffType.NEUTRAL;
        announced = false;
        revivePersists = true;
    }

    public int ownerId() { return ownerId; }

    public static HungerKnightDegradeLease acquire(Hero hero, int ownerId) {
        if (hero == null || !TowerBoss.towerRulesActive()) return null;
        for (HungerKnightDegradeLease lease : hero.buffs(HungerKnightDegradeLease.class)) {
            if (lease.ownerId == ownerId) {
                lease.maintain();
                return lease;
            }
            return null;
        }

        Degrade existing = hero.buff(Degrade.class);
        float remaining = existing == null ? 0f : Math.max(0f, existing.cooldown());
        if (existing != null) existing.detach();

        HungerKnightDegradeLease lease = new HungerKnightDegradeLease();
        lease.ownerId = ownerId;
        lease.preexistingRemaining = remaining;
        if (!lease.attachTo(hero)) {
            if (remaining > 0) applyUnadjusted(hero, remaining);
            return null;
        }
        lease.replaceWithEncounterDegrade();
        return lease;
    }

    public static boolean release(Hero hero, int ownerId) {
        if (hero == null) return false;
        for (HungerKnightDegradeLease lease : hero.buffs(HungerKnightDegradeLease.class)) {
            if (lease.ownerId == ownerId) {
                lease.releaseInternal(hero);
                return true;
            }
        }
        return false;
    }

    public static boolean releaseAll(Hero hero) {
        if (hero == null) return false;
        boolean released = false;
        for (HungerKnightDegradeLease lease : hero.buffs(HungerKnightDegradeLease.class)) {
            lease.releaseInternal(hero);
            released = true;
        }
        return released;
    }

    private void releaseInternal(Hero hero) {
        captureExternal(hero);
        Degrade degrade = hero.buff(Degrade.class);
        if (degrade != null) degrade.detach();
        float restore = Math.max(preexistingRemaining, externalRemaining);
        detach();
        if (restore > 0) applyUnadjusted(hero, restore);
    }

    private void captureExternal(Hero hero) {
        Degrade degrade = hero.buff(Degrade.class);
        if (degrade == null) return;
        float current = Math.max(0f, degrade.cooldown());
        if (current > lastCooldown) {
            externalRemaining = Math.max(externalRemaining, current);
            lastCooldown = current;
        } else {
            float elapsed = lastCooldown - current;
            preexistingRemaining = Math.max(0f, preexistingRemaining - elapsed);
            externalRemaining = Math.max(0f, externalRemaining - elapsed);
            lastCooldown = current;
        }
    }

    private void replaceWithEncounterDegrade() {
        if (!(target instanceof Hero)) return;
        Hero hero = (Hero) target;
        Degrade degrade = hero.buff(Degrade.class);
        if (degrade != null) degrade.detach();
        degrade = applyUnadjusted(hero, ENCOUNTER_DURATION);
        lastCooldown = degrade == null ? 0f : degrade.cooldown();
    }

    private static Degrade applyUnadjusted(Hero hero, float duration) {
        Degrade degrade = Buff.affect(hero, Degrade.class);
        if (degrade != null) degrade.postponeUnadjusted(duration);
        return degrade;
    }

    public static void recordExternalDuration(Hero hero, float added, float currentCooldown) {
        if (hero == null || added <= 0) return;
        for (HungerKnightDegradeLease lease : hero.buffs(HungerKnightDegradeLease.class)) {
            lease.captureToCooldown(Math.max(0f, currentCooldown - added));
            lease.externalRemaining = Math.max(lease.externalRemaining, currentCooldown);
            lease.lastCooldown = Math.max(0f, currentCooldown);
            return;
        }
    }

    private void captureToCooldown(float currentCooldown) {
        float elapsed = Math.max(0f, lastCooldown - currentCooldown);
        preexistingRemaining = Math.max(0f, preexistingRemaining - elapsed);
        externalRemaining = Math.max(0f, externalRemaining - elapsed);
        lastCooldown = currentCooldown;
    }

    private void maintain() {
        if (!(target instanceof Hero)) return;
        Hero hero = (Hero) target;
        captureExternal(hero);
        replaceWithEncounterDegrade();
    }

    @Override
    public boolean act() {
        maintain();
        spend(TICK);
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        if (target instanceof Hero) captureExternal((Hero) target);
        super.storeInBundle(bundle);
        bundle.put(OWNER_ID, ownerId);
        bundle.put(PREEXISTING, preexistingRemaining);
        bundle.put(EXTERNAL, externalRemaining);
        bundle.put(LAST_COOLDOWN, lastCooldown);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt(OWNER_ID);
        preexistingRemaining = Math.max(0f, bundle.getFloat(PREEXISTING));
        externalRemaining = Math.max(0f, bundle.getFloat(EXTERNAL));
        lastCooldown = Math.max(0f, bundle.getFloat(LAST_COOLDOWN));
    }
}
