package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.MeditationBossSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class MeditationBoss extends TowerBoss {
    public static final String ID = "meditation";
    private final MeditationEncounter fight = new MeditationEncounter(this);
    private boolean broken;
    private boolean defeated;

    {
        HT = HP = 1500;
        viewDistance = 20;
        defenseSkill = 0;
        baseSpeed = 0;
        EXP = 0;
        maxLvl = -2;
        actPriority = MOB_PRIO - 1;
        properties.add(Property.BOSS);
        properties.add(Property.IMMOVABLE);
        spriteClass = MeditationBossSprite.class;
        state = PASSIVE;
    }

    @Override public String towerBossId() { return ID; }
    @Override public int attackSkill(Char target) { return 0; }
    @Override public int defenseSkill(Char attacker) { return 0; }
    @Override public int drRoll() { return Random.NormalIntRange(0, 10); }
    @Override public int damageRoll() { return 0; }
    @Override protected boolean canAttack(Char enemy) { return false; }
    @Override protected boolean getCloser(int target) { return false; }
    @Override protected boolean getFurther(int target) { return false; }
    @Override protected int damageCap(Object source, DamageTag... tags) { return 100; }
    @Override protected boolean dropsSharedVictoryReward() { return true; }
    @Override protected boolean earnsTowerVictory() {
        return fight.entered() && super.earnsTowerVictory() && Dungeon.level instanceof TowerBossLevel
                && ((TowerBossLevel) Dungeon.level).ownsMeditationBoss(this);
    }

    public MeditationEncounter encounter() { return fight; }
    public boolean isMeditationPlayerSideTarget(Char target) { return isPlayerSideTarget(target); }
    public boolean brokenAppearance() { return broken; }
    public boolean meditating() { return fight.meditating(); }
    public void beginEncounter(Mob[] guards) { fight.begin(guards, Actor.absoluteTime()); }
    public void abortEncounter() { fight.clear(); }
    public void restoreEncounterWarnings() { fight.updateWarning(); }

    @Override public void prepareForStandalonePlacement(Char initialTarget) {
        super.prepareForStandalonePlacement(initialTarget);
        state = PASSIVE;
    }

    @Override protected boolean act() {
        if (!fight.entered() && standaloneEncounter()) fight.beginStandalone();
        float now = Actor.absoluteTime();
        fight.resume(now);
        fight.advance(now);
        spendConstant(fight.delay(now));
        return true;
    }

    @Override public boolean isInvulnerable(Class effect) {
        return meditating() || super.isInvulnerable(effect);
    }

    @Override protected int modifyPreShieldDamage(int damage, Object source, DamageTag... tags) {
        return Math.min(100, Math.round(damage * fight.bossDamageFactor()));
    }

    @Override public float previewPreShieldDamage(float damage, Object source, DamageTag... tags) {
        return Math.min(100f, Math.max(0f, damage * fight.bossDamageFactor()));
    }

    @Override protected int limitHealthLoss(int amount, Object cause) {
        if (meditating()) return 0;
        if (fight.hasLivingGuards()) return Math.min(amount, Math.max(0, HP - 1000));
        return super.limitHealthLoss(amount, cause);
    }

    @Override public void damage(int amount, Object cause, DamageTag... tags) {
        int before = HP;
        super.damage(amount, cause, tags);
        if (isAlive() && before > 1000 && HP <= 1000) reachedThreshold();
    }

    @Override public int loseHealth(int amount, Object cause) {
        int before = HP;
        int lost = super.loseHealth(amount, cause);
        if (isAlive() && before > 1000 && HP <= 1000) reachedThreshold();
        return lost;
    }

    public void retainPhaseHealth() {
        if (HP <= 0) {
            HP = 1000;
            reachedThreshold();
        }
    }

    private void reachedThreshold() {
        broken = true;
        if (fight.hasLivingGuards() && !meditating()) fight.enterMeditation(Actor.absoluteTime());
    }

    @Override public void die(Object cause) {
        if (defeated) return;
        if (meditating() || fight.hasLivingGuards()) {
            retainPhaseHealth();
            return;
        }
        defeated = true;
        HP = 0;
        try {
            if (earnsTowerVictory()) yell(Messages.get(this, "defeated"));
            super.die(cause);
        } finally {
            fight.clear();
        }
    }

    @Override public void cleanupArena(TowerBossLevel level) {
        super.cleanupArena(level);
        fight.clear();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("broken_statue", broken);
        bundle.put("meditation_finished", defeated);
        fight.store(bundle);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        broken = bundle.getBoolean("broken_statue");
        defeated = bundle.getBoolean("meditation_finished");
        fight.restore(bundle);
    }
}
