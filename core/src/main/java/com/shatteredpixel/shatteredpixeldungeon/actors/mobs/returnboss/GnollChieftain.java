package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MagicalRangedAttack;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.HashSet;

public class GnollChieftain extends ParticipantSupport implements Char.DeathListener {
    private float spellCooldown;
    private boolean rageStarted;
    private boolean finallyDead;
    private float rageLeft;
    private final HashSet<Integer> rewardedVictims = new HashSet<>();

    {
        role = BlacksmithEncounter.CHIEFTAIN;
        spriteClass = ReturnBlacksmithSprite.Chieftain.class;
        HP = HT = 500;
        damageCap = 75;
        defenseSkill = 20;
        properties.add(Property.LARGE);
        properties.add(Property.BOSS);
    }

    @Override public int damageRoll() {
        return isEnraged() ? Random.NormalIntRange(40, 75) : Random.NormalIntRange(20, 50);
    }

    @Override public int attackSkill(Char target) { return 50; }
    @Override public int drRoll() { return Random.NormalIntRange(10, 30); }
    @Override protected int attackRadiation() { return Random.IntRange(1, 3); }

    @Override public float speed() {
        return isEnraged() ? Dungeon.hero == null ? 2f : Math.max(2f, Dungeon.hero.speed() + 1f)
                : super.speed();
    }

    public static Class<? extends FlavourBuff> spellEffect(int roll) {
        if (roll < 0 || roll >= 100) throw new IllegalArgumentException("roll must be in [0,100)");
        return roll < 40 ? Weakness.class : roll < 80 ? Vulnerable.class : Hex.class;
    }

    public static int killHealing(int maximumHealth, boolean champion) {
        return Math.max(15, (int)Math.ceil(Math.max(0, maximumHealth) / 5.0)) * (champion ? 2 : 1);
    }

    @Override void advanceTimers(float elapsed, boolean blocked) {
        spellCooldown = Math.max(0f, spellCooldown - elapsed);
        RageCountdown rage = buff(RageCountdown.class);
        if (rage != null) rage.settle();
    }

    @Override protected boolean performSpecial(Char target) {
        if (target == null || !combatCell(target.pos)) return false;
        if (spellCooldown <= 0f && shotLine(pos, target.pos)) {
            spellCooldown = 8f;
            if (Char.hit(this, target, DamageTag.MAGICAL, DamageTag.RANGED)) {
                SpellSource source = new SpellSource(this);
                radiation(target, Random.IntRange(1, 3));
                target.damage(Random.NormalIntRange(12, 30), source,
                        DamageTag.MAGICAL, DamageTag.RANGED);
                if (target.isAlive()) {
                    Buff.affect(target, spellEffect(Random.Int(100)), 5f);
                }
            }
            spendConstant(TICK);
            animateSkill(12, target.pos);
            return true;
        }
        return false;
    }

    /** Called from the final-death listener, before the victim's buffs are detached. */
    public void recordKill(Char victim, Object cause, boolean champion) {
        boolean ours = cause == this || cause instanceof SpellSource
                && ((SpellSource)cause).casterId == id()
                && ((SpellSource)cause).encounterId == encounterId;
        if (!ours || victim == null || victim == this || victim.HP > 0 || victim.isAlive()) return;
        // A delayed death event cannot extend rage that has already elapsed in world time.
        RageCountdown rage = buff(RageCountdown.class);
        if (rage != null) rage.settle();
        if (!isAlive() || !rewardedVictims.add(victim.id())) return;
        if (isEnraged()) rageLeft += champion ? 2f : 1f;
        else heal(killHealing(victim.HT, champion), sprite != null);
    }

    public void recordKill(Char victim, Object cause) {
        recordKill(victim, cause, victim != null && !victim.buffs(ChampionEnemy.class).isEmpty());
    }

    @Override public void onCharDied(Char victim) {
        onCharDied(victim, null);
    }

    @Override public void onCharDied(Char victim, Object cause) {
        recordKill(victim, cause);
    }

    @Override public void onEncounterDeath(Char victim, Object cause) {
        onCharDied(victim, cause);
    }

    public boolean isEnraged() { return rageStarted && !finallyDead && rageLeft > 0f; }
    public float rageRemaining() { return rageLeft; }

    @Override public boolean isAlive() { return !finallyDead && (HP > 0 || isEnraged()); }

    @Override public void die(Object cause) {
        if (finallyDead) return;
        if (!rageStarted) {
            rageStarted = true;
            rageLeft = 7f;
            HP = 0;
            new RageCountdown().attachTo(this);
            GLog.n(Messages.get(this, "rage"));
            if (sprite instanceof ReturnBlacksmithSprite.Chieftain) {
                ((ReturnBlacksmithSprite.Chieftain)sprite).setRaging(true);
            }
        }
    }

    private void finishRage() {
        if (finallyDead) return;
        finallyDead = true;
        super.die(this);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("chief_spell_cd", spellCooldown);
        bundle.put("chief_rage_started", rageStarted);
        bundle.put("chief_final_dead", finallyDead);
        bundle.put("chief_rage_left", rageLeft);
        int[] ids = new int[rewardedVictims.size()];
        int i = 0;
        for (int id : rewardedVictims) ids[i++] = id;
        bundle.put("chief_rewarded_victims", ids);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        spellCooldown = bundle.getFloat("chief_spell_cd");
        rageStarted = bundle.getBoolean("chief_rage_started");
        finallyDead = bundle.getBoolean("chief_final_dead");
        rageLeft = bundle.getFloat("chief_rage_left");
        rewardedVictims.clear();
        if (bundle.contains("chief_rewarded_victims")) {
            for (int id : bundle.getIntArray("chief_rewarded_victims")) rewardedVictims.add(id);
        }
    }

    public static class SpellSource extends MagicalRangedAttack.SpellDamage implements Hero.Doom {
        public final int casterId;
        public final long encounterId;
        public SpellSource(GnollChieftain caster) {
            super(caster);
            casterId = caster.id();
            encounterId = caster.encounterId;
        }

        @Override public void onDeath() {
            reportHeroDeath(GnollChieftain.class);
        }
    }

    /** A separate world-time actor prevents slow movement from extending the seven-turn rage. */
    public static class RageCountdown extends Buff {
        private float lastTime = Actor.absoluteTime();
        private float restoredAge = Float.NaN;

        public RageCountdown() {
            revivePersists = true;
            spendConstant(TICK);
        }

        @Override protected void onAdd() { synchronizeClock(); }

        private void synchronizeClock() {
            if (Float.isNaN(restoredAge)) return;
            lastTime = Actor.absoluteTime() - restoredAge;
            restoredAge = Float.NaN;
        }

        void settle() {
            synchronizeClock();
            float now = Actor.absoluteTime();
            float elapsed = Math.max(0f, now - lastTime);
            lastTime = now;
            elapse(elapsed);
        }

        void elapse(float elapsed) {
            if (!(target instanceof GnollChieftain)) return;
            GnollChieftain chief = (GnollChieftain)target;
            chief.rageLeft = Math.max(0f, chief.rageLeft - elapsed);
            if (chief.rageLeft <= 0f) chief.finishRage();
        }

        @Override public boolean act() {
            if (!(target instanceof GnollChieftain)) { detach(); return true; }
            settle();
            GnollChieftain chief = (GnollChieftain)target;
            if (!chief.finallyDead) spendConstant(Math.min(TICK, chief.rageLeft));
            return true;
        }

        @Override public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("rage_clock_age", Float.isNaN(restoredAge)
                    ? Math.max(0f, Actor.absoluteTime() - lastTime) : restoredAge);
        }

        @Override public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            restoredAge = Math.max(0f, bundle.getFloat("rage_clock_age"));
        }
    }

    public static class SummonedBrute extends Brute {
        { EXP = 0; maxLvl = -2; lootChance = 0; state = HUNTING; }
        @Override public float spawningWeight() { return 0f; }
    }

    public static class SummonedShaman extends Shaman.RedShaman {
        { EXP = 0; maxLvl = -2; lootChance = 0; state = HUNTING; }
        @Override public float spawningWeight() { return 0f; }
    }
}
