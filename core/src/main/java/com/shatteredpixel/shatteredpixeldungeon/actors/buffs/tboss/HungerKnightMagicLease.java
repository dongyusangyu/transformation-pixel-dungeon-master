package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/**
 * Source marker for a real, exact-class MagicImmune. It preserves any time
 * which existed before the encounter and restores only the unexpired part.
 */
public class HungerKnightMagicLease extends Buff {

    private static final float ENCOUNTER_DURATION = 3f;
    private static final float LEGACY_ENCOUNTER_DURATION = 1000000f;
    private static final String OWNER_ID = "owner_id";
    private static final String PREEXISTING = "preexisting";
    private static final String EXTERNAL = "external";
    private static final String LAST_IMMUNE_COOLDOWN = "last_immune_cooldown";

    private int ownerId = -1;
    private float preexistingRemaining;
    private float externalRemaining;
    private float lastImmuneCooldown;

    {
        // This is an ownership marker, not an ordinary debuff. Keeping it
        // neutral prevents cleansing effects from orphaning MagicImmune.
        type = buffType.NEUTRAL;
        announced = false;
        revivePersists = true;
    }

    public int ownerId() { return ownerId; }

    @Override public int icon() { return BuffIndicator.WAND; }

    @Override public void tintIcon(Image icon) { icon.hardlight(1f, 0f, 0f); }

    public static float capMovementSpeed(Char character, float speed) {
        return TowerBoss.towerRulesActive() && character != null
                && !character.buffs(HungerKnightMagicLease.class).isEmpty()
                ? Math.min(speed, 1f) : speed;
    }

    public static HungerKnightMagicLease acquire(Char character, int ownerId) {
        if (character == null || !TowerBoss.towerRulesActive()) return null;
        for (HungerKnightMagicLease lease : character.buffs(HungerKnightMagicLease.class)) {
            if (lease.ownerId == ownerId) {
                lease.maintainEncounterImmune();
                return lease;
            }
            // The exact-class MagicImmune is a singleton, so a second owner must
            // not replace or absorb the first owner's lease.
            return null;
        }
        MagicImmune existing = character.buff(MagicImmune.class);
        float remaining = existing == null ? 0f : Math.max(0f, existing.cooldown());
        HungerKnightMagicLease lease = new HungerKnightMagicLease();
        lease.ownerId = ownerId;
        lease.preexistingRemaining = remaining;
        if (!lease.attachTo(character)) {
            return null;
        }
        lease.ensureEncounterImmune(true);
        return lease;
    }

    public static boolean release(Char character, int ownerId) {
        if (character == null) return false;
        for (HungerKnightMagicLease lease : character.buffs(HungerKnightMagicLease.class)) {
            if (lease.ownerId == ownerId) {
                lease.releaseInternal(character);
                return true;
            }
        }
        return false;
    }

    /** Releases every Hunger Knight lease, including leases with a stale owner id. */
    public static boolean releaseAll(Char character) {
        if (character == null) return false;
        boolean released = false;
        for (HungerKnightMagicLease lease : character.buffs(HungerKnightMagicLease.class)) {
            lease.releaseInternal(character);
            released = true;
        }
        return released;
    }

    /** Removes the million-turn immunity left by versions which lost this marker. */
    public static void cleanupLegacyOrphanedImmunity(Char character) {
        if (character == null) return;
        MagicImmune immune = character.buff(MagicImmune.class);
        if (immune != null && immune.cooldown() >= LEGACY_ENCOUNTER_DURATION / 2f) {
            immune.detach();
        }
    }

    private void releaseInternal(Char character) {
        captureElapsedAndExternal(character);
        MagicImmune immune = character.buff(MagicImmune.class);
        float restore = Math.max(preexistingRemaining, externalRemaining);
        detach();
        if (restore > 0f) {
            if (immune != null) immune.timeToNow();
            applyUnadjusted(character, restore, false);
        } else if (immune != null) {
            immune.detach();
        }
    }

    private void captureElapsedAndExternal(Char character) {
        MagicImmune immune = character.buff(MagicImmune.class);
        if (immune == null) return;
        float currentCooldown = Math.max(0f, immune.cooldown());
        if (currentCooldown > lastImmuneCooldown) {
            // Fallback for any direct duration mutation which bypassed
            // MagicImmune.spend/postpone.
            externalRemaining = Math.max(externalRemaining, currentCooldown);
            lastImmuneCooldown = currentCooldown;
        } else {
            decayToCooldown(currentCooldown);
        }
    }

    private void ensureEncounterImmune(boolean announce) {
        if (target == null) return;
        MagicImmune immune = applyUnadjusted(target, ENCOUNTER_DURATION, announce);
        lastImmuneCooldown = immune == null ? 0f : immune.cooldown();
    }

    private static MagicImmune applyUnadjusted(Char character, float duration, boolean announce) {
        MagicImmune immune = character.buff(MagicImmune.class);
        if (immune == null) {
            immune = new MagicImmune();
            immune.announced = announce;
            if (!immune.attachTo(character)) return null;
            immune.announced = true;
        }
        if (immune != null) immune.postponeUnadjusted(duration);
        return immune;
    }

    /** Called by the exact MagicImmune instance after another source extends it. */
    public static void recordExternalDuration(Char character, float added, float currentCooldown) {
        if (character == null || added <= 0f) return;
        for (HungerKnightMagicLease lease : character.buffs(HungerKnightMagicLease.class)) {
            lease.decayToCooldown(Math.max(0f, currentCooldown - added));
            lease.externalRemaining = Math.max(lease.externalRemaining, currentCooldown);
            lease.lastImmuneCooldown = Math.max(0f, currentCooldown);
            return;
        }
    }

    private void decayToCooldown(float currentCooldown) {
        float elapsed = Math.max(0f, lastImmuneCooldown - currentCooldown);
        preexistingRemaining = Math.max(0f, preexistingRemaining - elapsed);
        externalRemaining = Math.max(0f, externalRemaining - elapsed);
        lastImmuneCooldown = currentCooldown;
    }

    private void maintainEncounterImmune() {
        if (target == null) return;
        Char character = target;
        captureElapsedAndExternal(character);
        ensureEncounterImmune(false);
    }

    @Override
    public boolean act() {
        maintainEncounterImmune();
        spend(TICK);
        return true;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        if (target != null) captureElapsedAndExternal(target);
        super.storeInBundle(bundle);
        bundle.put(OWNER_ID, ownerId);
        bundle.put(PREEXISTING, preexistingRemaining);
        bundle.put(EXTERNAL, externalRemaining);
        bundle.put(LAST_IMMUNE_COOLDOWN, lastImmuneCooldown);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        ownerId = bundle.getInt(OWNER_ID);
        preexistingRemaining = Math.max(0f, bundle.getFloat(PREEXISTING));
        externalRemaining = Math.max(0f, bundle.getFloat(EXTERNAL));
        lastImmuneCooldown = bundle.contains(LAST_IMMUNE_COOLDOWN)
                ? Math.max(0f, bundle.getFloat(LAST_IMMUNE_COOLDOWN))
                : ENCOUNTER_DURATION;
    }
}
