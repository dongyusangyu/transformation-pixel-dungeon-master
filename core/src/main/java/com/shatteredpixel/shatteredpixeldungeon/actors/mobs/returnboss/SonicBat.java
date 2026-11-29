package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class SonicBat extends ParticipantSupport {
    private float screamCooldown = 10f;
    private boolean deathHandled;

    {
        role = BlacksmithEncounter.BAT;
        spriteClass = ReturnBlacksmithSprite.Bat.class;
        HP = HT = 500;
        damageCap = 100;
        defenseSkill = 20;
        baseSpeed = 2f;
        flying = true;
        properties.add(Property.BOSS);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(15, 25); }
    @Override public int attackSkill(Char target) { return 50; }
    @Override public int drRoll() { return Random.NormalIntRange(5, 25); }

    @Override void advanceTimers(float elapsed, boolean blocked) {
        screamCooldown = Math.max(0f, screamCooldown - elapsed);
    }

    @Override protected boolean performSpecial(Char target) {
        if (screamCooldown > 0f || hostileTargets().isEmpty()) return false;
        screamCooldown = 10f;
        for (Char victim : hostileTargets()) {
            Vertigo earlier = victim.buff(Vertigo.class);
            float previous = earlier == null ? 0f : earlier.cooldown();
            Vertigo vertigo = Buff.affect(victim, Vertigo.class, 3f);
            if (victim == Dungeon.hero && victim.buff(Vertigo.class) == vertigo && vertigo.cooldown() > previous) {
                GLog.w(Messages.get(this, "screech"));
            }
        }
        Sample.INSTANCE.play(Assets.Sounds.SONIC_BAT_SCREAM);
        if (sprite != null && sprite.visible && sprite.parent != null) {
            Emitter emitter = sprite.centerEmitter();
            if (emitter != null) emitter.start(Speck.factory(Speck.SCREAM), .3f, 3);
        }
        spendConstant(TICK);
        animateSkill(12, target == null ? pos : target.pos);
        return true;
    }

    @Override protected void onAttackResolved(Char victim, boolean hit, int damage, DamageTag... tags) {
        super.onAttackResolved(victim, hit, damage, tags);
        if (hit && damage > 4) heal(damage - 4, sprite != null);
    }

    @Override public void die(Object cause) {
        if (deathHandled) return;
        deathHandled = true;
        boolean lostSonar = encounter() != null && encounter().active()
                && (encounter().phase() == BlacksmithEncounter.PHASE_TWO
                && encounter().isRoleAlive(BlacksmithEncounter.MECH)
                || encounter().isRoleAlive(BlacksmithEncounter.TURRET));
        flying = false;
        super.die(cause);
        if (lostSonar) GLog.p(Messages.get(this, "sonar_lost"));
        // Refresh immediately: do not let another participant retain sonar until its next turn.
        if (encounter() != null) for (BlacksmithBossMob mob : encounter().participants()) {
            if (mob instanceof ParticipantSupport && mob != this) {
                ((ParticipantSupport)mob).updateMobPerception();
            }
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("bat_scream_cd", screamCooldown);
        bundle.put("bat_death_handled", deathHandled);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        screamCooldown = bundle.contains("bat_scream_cd") ? bundle.getFloat("bat_scream_cd") : 10f;
        deathHandled = bundle.getBoolean("bat_death_handled");
    }
}
