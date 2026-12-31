package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.HolyLance;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Judgement;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Sacred_Blade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Sunray;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.watabou.utils.Bundle;

import java.util.EnumSet;

/** No tower scaling or global boss rules are inherited by this encounter. */
public class BlacksmithBossMob extends Mob implements Char.DamagePreviewModifier {
    public long encounterId;
    public int damageCap = 150;
    public int role = -1;
    private int lowestHealthDuringDamage = Integer.MAX_VALUE;
    private boolean finalDeathReported;

    {
        EXP = 0;
        maxLvl = -2;
        lootChance = 0;
        immunities.add(AllyBuff.class);
        immunities.add(Radiation.class);
    }

    protected BlacksmithEncounter encounter() {
        BlacksmithEncounter current = BlacksmithEncounter.current();
        return current != null && current.id() == encounterId ? current : null;
    }

    protected void radiation(Char target, int amount) {
        BlacksmithEncounter battle = encounter();
        if (battle == null || battle.active()) Radiation.expose(target, amount);
    }

    protected int damageCap() { return damageCap; }
    protected float forceFieldMultiplier(DamageTag... tags) { return 1f; }
    public void onActualDamage(int amount, Object source, DamageTag... tags) {}
    public void onEncounterDeath(Char deceased, Object cause) {}

    /** A phase may recover HP inside die(); retain the real loss before that recovery. */
    public final void beforePhaseRecovery() {
        lowestHealthDuringDamage = Math.min(lowestHealthDuringDamage, HP);
    }

    private int incoming(int damage, DamageTag... tags) {
        return Math.min(Math.max(0, damageCap()), Math.max(0, Math.round(damage * forceFieldMultiplier(tags))));
    }

    private DamageTag[] deliveryTags(Object source, DamageTag... tags) {
        EnumSet<DamageTag> resolved = DamageTag.of(tags);
        if (resolved.contains(DamageTag.MELEE) || resolved.contains(DamageTag.RANGED)) return tags;
        Class<?> sourceType = source instanceof Class ? (Class<?>) source
                : source == null ? null : source.getClass();
        // Only known direct ranged sources: enchantments and lingering buff/blob damage stay unclassified.
        if (sourceType != null && (Wand.class.isAssignableFrom(sourceType)
                || WandOfWarding.Ward.class.isAssignableFrom(sourceType)
                || TwinDemonEyes.class.isAssignableFrom(sourceType)
                || sourceType == GuidingLight.class || sourceType == Sunray.class
                || sourceType == HolyLance.class || sourceType == Sacred_Blade.class
                || sourceType == Judgement.class || sourceType == Shaman.EarthenBolt.class
                || sourceType == Warlock.DarkBolt.class)) {
            resolved.add(DamageTag.RANGED);
            return resolved.toArray(new DamageTag[0]);
        }
        return tags;
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        tags = deliveryTags(source, tags);
        int previous = HP;
        BlacksmithEncounter battle = encounter();
        int previousPhase = battle == null ? -1 : battle.phase();
        int previousMinimum = lowestHealthDuringDamage;
        lowestHealthDuringDamage = previous;
        try {
            super.damage(incoming(damage, tags), source == null ? this : source, tags);
            int loss = Math.max(0, previous - Math.max(0, Math.min(HP, lowestHealthDuringDamage)));
            if (loss > 0) {
                // The packet that triggers overload damaged the old field, not the new one.
                if (battle == null || previousPhase == battle.phase()) onActualDamage(loss, source, tags);
                if (battle != null) battle.participantDamaged(this, loss);
            }
        } finally {
            lowestHealthDuringDamage = previousMinimum;
        }
    }

    @Override public float previewDamageInput(float damage, Object source, DamageTag... tags) {
        return incoming(Math.round(damage), deliveryTags(source, tags));
    }
    @Override public float previewPreShieldDamage(float damage, Object source, DamageTag... tags) {
        return Math.round(damage);
    }
    @Override public float previewFinalDamage(float damage, Object source, DamageTag... tags) { return damage; }

    @Override public void destroy() {
        BlacksmithEncounter battle = encounter();
        super.destroy();
        if (battle != null) battle.participantDestroyed(this);
    }

    @Override public void die(Object cause) {
        if (finalDeathReported) return;
        finalDeathReported = true;
        BlacksmithEncounter battle = encounter();
        boolean registered = Actor.findById(id()) == this;
        dieWithoutRewards(cause);
        if (battle != null) battle.participantDied(this);
        // Reward-free death bypasses Mob.destroy's bestiary updates.
        if (registered && Actor.findById(id()) != this && alignment == Alignment.ENEMY
                && Dungeon.hero != null && Dungeon.hero.isAlive()) {
            Bestiary.setSeen(getClass());
            Bestiary.countEncounter(getClass());
        }
    }

    @Override public boolean add(Buff buff) {
        if (buff instanceof AllyBuff) return false;
        return super.add(buff);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("blacksmith_encounter", encounterId);
        bundle.put("blacksmith_role", role);
        bundle.put("blacksmith_damage_cap", damageCap);
        bundle.put("blacksmith_final_death", finalDeathReported);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        encounterId = bundle.getLong("blacksmith_encounter");
        if (bundle.contains("blacksmith_role")) role = bundle.getInt("blacksmith_role");
        if (bundle.contains("blacksmith_damage_cap")) damageCap = bundle.getInt("blacksmith_damage_cap");
        finalDeathReported = bundle.getBoolean("blacksmith_final_death");
    }
}
