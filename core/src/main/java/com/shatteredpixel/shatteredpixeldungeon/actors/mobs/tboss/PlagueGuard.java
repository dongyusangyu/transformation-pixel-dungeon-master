package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Doom;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Drowsy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Infection;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.PlagueGuardRevival;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBossSlashMarks;
import com.watabou.utils.Bundle;

/** A plague-bound statue that recovers after being felled. */
public class PlagueGuard extends Statue {

    private static final String RECOVERING = "recovering";
    private static final String DEATH_COUNT = "plague_guard_death_count";
    private static final String OWNER_ID = "plague_guard_owner_id";

    private boolean recovering;
    private boolean dismissed;
    private int deathCount;
    private int ownerId = -1;

    {
        HP = HT = 120;
        defenseSkill = 18;
        EXP = 0;
        maxLvl = -2;
        state = HUNTING;
        properties.add(Property.BOSS);
        immunities.add(Sleep.class);
        immunities.add(Drowsy.class);
        immunities.add(MagicalSleep.class);
    }

    public PlagueGuard() {
        createWeapon(false);
        if (Dungeon.hero != null && !WarCommander.protects(Dungeon.hero)) {
            enemy = Dungeon.hero;
            target = Dungeon.hero.pos;
        }
    }

    @Override
    protected boolean act() {
        if (dismissed) return true;
        if (recovering) {
            spend(TICK);
            return true;
        }
        return super.act();
    }

    static int revivalTurnsForDeaths(int deaths) {
        return Math.min(25, 5 * Math.max(1, deaths));
    }

    public void ownerId(int ownerId) {
        this.ownerId = Math.max(-1, ownerId);
    }

    public int ownerId() {
        return ownerId;
    }

    @Override
    public void damage(int damage, Object source, DamageTag... damageTags) {
        boolean canRetaliate = TowerBoss.towerRulesActive() && !dismissed && !recovering
                && source instanceof Char && Dungeon.level != null
                && Dungeon.level.adjacent(pos, ((Char) source).pos)
                && !TowerBoss.isPeriodicDamageSource(source);
        int healthBefore = HP + shielding();
        int deathsBefore = deathCount;
        super.damage(damage, source, damageTags);
        if (canRetaliate && (HP + shielding() < healthBefore || deathCount > deathsBefore)) {
            Infection.addStacks((Char) source, 1);
        }
    }

    @Override
    public boolean attack(Char enemy, float damageMultiplier, float damageBonus,
                          float accuracyMultiplier, DamageTag... tags) {
        int extraHits = markedExtraHits(enemy, tags);
        boolean hit = super.attack(enemy, damageMultiplier, damageBonus,
                accuracyMultiplier, tags);
        for (int i = 0; i < extraHits && enemy != null && enemy.isAlive(); i++) {
            super.attack(enemy, damageMultiplier, damageBonus, accuracyMultiplier, tags);
        }
        return hit;
    }

    private int markedExtraHits(Char enemy, DamageTag... tags) {
        if (!TowerBoss.towerRulesActive() || enemy == null || !canAttack(enemy)
                || !(Actor.findCharById(ownerId) instanceof PestilenceKnight)
                || !Actor.findCharById(ownerId).isAlive()
                || !TowerBoss.consumesMarks(false, tags)) return 0;
        boolean melee = false;
        if (tags != null) {
            for (DamageTag tag : tags) melee |= tag == DamageTag.MELEE;
        }
        if (!melee && physicalAttackDeliveryTag() != DamageTag.MELEE) return 0;
        return TowerBossSlashMarks.consume(enemy, ownerId);
    }

    @Override
    protected void onAttackResolved(Char enemy, boolean hit, int damageDealt,
                                    DamageTag... damageTags) {
        super.onAttackResolved(enemy, hit, damageDealt, damageTags);
        if (!hit || enemy == null || !enemy.isAlive() || Dungeon.level == null
                || !TowerBoss.towerRulesActive() && (damageDealt <= 0
                || Dungeon.level.distance(pos, enemy.pos) > 1)
                || !TowerBoss.consumesMarks(false, damageTags)) return;
        boolean melee = false;
        if (damageTags != null) {
            for (DamageTag tag : damageTags) melee |= tag == DamageTag.MELEE;
        }
        if (melee || physicalAttackDeliveryTag() == DamageTag.MELEE) {
            Infection.addStacks(enemy, 1);
        }
    }

    @Override
    public boolean isAlive() {
        if (dismissed) return false;
        if (HP <= 0) {
            HP = 1;
            if (!recovering) {
                recovering = true;
                deathCount++;
                for (Buff buff : buffs()) {
                    if (!(buff instanceof Doom || buff instanceof Cripple)) buff.detach();
                }
                PlagueGuardRevival.begin(this, revivalTurnsForDeaths(deathCount));
            }
        }
        return super.isAlive();
    }

    @Override
    public boolean isInvulnerable(Class effect) {
        return dismissed || recovering || super.isInvulnerable(effect);
    }

    public boolean isActiveGuard() {
        return !dismissed && !recovering && isAlive();
    }

    public boolean recovering() {
        return recovering;
    }

    public int deathCount() {
        return deathCount;
    }

    public void finishTimedRevival() {
        if (!recovering || dismissed) return;
        revive();
    }

    public void reviveAfterPurifier() {
        if (dismissed || !recovering) return;
        Buff.detach(this, PlagueGuardRevival.class);
        revive();
    }

    private void revive() {
        HP = HT;
        recovering = false;
        state = HUNTING;
        if (WarCommander.protects(Dungeon.hero)) {
            enemy = null; target = -1;
        } else if (Dungeon.hero != null) {
            enemy = Dungeon.hero;
            target = Dungeon.hero.pos;
        }
    }

    /** Removes this encounter-only guard without triggering statue drops or kill rewards. */
    public void dismissAfterEncounter() {
        if (dismissed) return;
        dismissed = true;
        recovering = false;
        HP = 0;
        enemy = null;
        target = -1;
        alignment = Alignment.NEUTRAL;
        Buff.detach(this, PlagueGuardRevival.class);
        destroyWithoutRewards();
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(RECOVERING, recovering);
        bundle.put(DEATH_COUNT, deathCount);
        bundle.put(OWNER_ID, ownerId);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        recovering = bundle.getBoolean(RECOVERING);
        boolean legacyRecovery = TowerBoss.towerRulesActive()
                && recovering && !bundle.contains(DEATH_COUNT);
        deathCount = legacyRecovery ? 1 : Math.max(0, bundle.getInt(DEATH_COUNT));
        ownerId = bundle.contains(OWNER_ID) ? bundle.getInt(OWNER_ID) : -1;
        Infection.clear(this);
        if (recovering && buff(PlagueGuardRevival.class) == null) {
            if (legacyRecovery && TowerBoss.towerRulesActive()) {
                // Old guards regained 25 HP per action; preserve the unfinished recovery.
                int remaining = Math.max(1, Math.min(5, (int) Math.ceil((HT - HP) / 25f)));
                PlagueGuardRevival.begin(this, remaining, cooldown());
            } else {
                PlagueGuardRevival.begin(this, revivalTurnsForDeaths(Math.max(1, deathCount)));
            }
        }
    }
}
