package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MyriadEcho;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhysicalRangedAttack;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.SweeperTyrantSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Arrays;

/**
 * A rare single-shot variant of the Sweeper.  Its sensor is still omnidirectional,
 * but its projectile and terminal blast are deliberately resolved by one fixed
 * explosion cell so moving targets cannot turn the attack into a homing hit.
 */
public class SweeperTyrant extends Mob implements PhysicalRangedAttack, AllyBuff.NoConversionRewards {

    public static final int SENSOR_RANGE = 8;
    public static final int ATTACK_RADIUS = 1;
    public static final int DEATH_RADIUS = 2;

    private boolean shotRunning;
    private boolean shotAsync;
    private int shotToken;
    private float shotDelay;
    private int shotCell = -1;
    private boolean deathProcessed;

    public SweeperTyrant() {
        WANDERING = new Wandering() {
            @Override protected float detectionChance(Char enemy) { return 1f; }
        };
        state = SLEEPING;
    }

    {
        HP = HT = 150;
        defenseSkill = 20;
        baseSpeed = 1f;
        viewDistance = SENSOR_RANGE;
        flying = true;
        EXP = 13;
        maxLvl = 30;
        spriteClass = SweeperTyrantSprite.class;
        loot = Bomb.class;
        lootChance = 1f;
        addProperties(Property.INORGANIC);

        // The shell is unaffected by fire, burning, and bomb-origin explosions.
        immunities.add(Bomb.class);
        immunities.add(Burning.class);
        immunities.add(Fire.class);
        immunities.add(WandOfFireblast.class);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(60, 90); }
    @Override public int drRoll() { return Random.NormalIntRange(20, 30); }
    @Override public int attackSkill(Char target) { return 40; }
    @Override public boolean canMeleeAttack(Char target) { return false; }
    @Override public float lootChance() {
        return MyriadEcho.isMarked(this) ? 0f
                : Dungeon.hero == null ? lootChance : super.lootChance();
    }
    @Override public void rollToDropLoot() {
        if (!MyriadEcho.isMarked(this)) super.rollToDropLoot();
    }

    @Override protected void updateMobPerception() {
        if (Dungeon.level == null) return;
        if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
            fieldOfView = new boolean[Dungeon.level.length()];
        }
        Arrays.fill(fieldOfView, false);
        if (pos < 0 || pos >= fieldOfView.length) return;
        for (int cell = 0; cell < fieldOfView.length; cell++) {
            fieldOfView[cell] = Dungeon.level.distance(pos, cell) <= SENSOR_RANGE;
        }
    }

    @Override protected boolean canSeeTarget(Char target) {
        return Dungeon.level != null && target != null && target.isActive()
                && target.pos >= 0 && target.pos < Dungeon.level.length()
                && pos >= 0 && pos < Dungeon.level.length()
                && Dungeon.level.distance(pos, target.pos) <= SENSOR_RANGE;
    }

    @Override public boolean canRangedAttack(Char target) {
        return canSeeTarget(target)
                && new Ballistica(pos, target.pos, Ballistica.PROJECTILE).collisionPos == target.pos;
    }

    private boolean validShot(Char target) {
        return !shotRunning && isActive() && Actor.chars().contains(this)
                && target != null && Actor.chars().contains(target) && target.isActive()
                && (Actor.isHostile(this, target) || buff(Amok.class) != null
                    || target.buff(StoneOfAggression.Aggression.class) != null)
                && (alignment != target.alignment || buff(Amok.class) != null
                    || target.buff(StoneOfAggression.Aggression.class) != null)
                && !isCharmedBy(target) && !soulMarkBlocksRangedAttack(target)
                && canRangedAttack(target);
    }

    @Override public boolean doRangedAttack(Char target) {
        if (!validShot(target)) return false;

        shotRunning = true;
        shotAsync = false;
        shotDelay = attackDelay();
        shotCell = target.pos;
        final int token = ++shotToken;
        final boolean[] completed = {false};
        launchShot(target, () -> {
            if (completed[0] || token != shotToken || !shotRunning) return;
            completed[0] = true;
            if (Dungeon.level != null && Dungeon.level.insideMap(shotCell)) {
                SweeperTyrantBlast.detonate(this, Dungeon.level, shotCell,
                        ATTACK_RADIUS, damageRoll());
                Invisibility.dispel(this);
            }
            finishShot();
        });
        if (!completed[0]) shotAsync = true;
        return !shotAsync;
    }

    @Override protected boolean doAttack(Char target) {
        if (validShot(target)) return doRangedAttack(target);
        spend(TICK);
        return true;
    }

    protected void launchShot(Char target, com.watabou.utils.Callback completion) {
        if (sprite instanceof SweeperTyrantSprite && sprite.parent != null
                && (sprite.visible || target.sprite != null && target.sprite.visible)) {
            ((SweeperTyrantSprite) sprite).shoot(target.pos, completion);
        } else {
            completion.call();
        }
    }

    private void finishShot() {
        if (!shotRunning) return;
        shotRunning = false;
        if (isActive() && Actor.chars().contains(this)) spend(shotDelay);
        if (shotAsync) next();
    }

    /** Called by the sprite if an in-flight projectile is discarded with the actor. */
    public void cancelShot() {
        ++shotToken;
        finishShot();
    }

    /** Tyrant's shell ignores all explicitly fire-tagged damage as well as source immunities. */
    @Override public void damage(int damage, Object source, DamageTag... tags) {
        if (DamageTag.of(tags).contains(DamageTag.FIRE)
                || DamageTag.of(tags).contains(DamageTag.CURSED_FIRE)) {
            return;
        }
        super.damage(damage, source, tags);
    }

    @Override public void die(Object cause) {
        if (deathProcessed) return;
        deathProcessed = true;
        int center = pos;
        cancelShot();
        super.die(cause);

        // Existing resurrection effects are allowed to intercept the death.  In that
        // case there is no terminal blast and the mob may die normally later.
        if (HP > 0) {
            deathProcessed = false;
            return;
        }
        if (cause != Chasm.class && !MyriadEcho.isMarked(this)
                && Dungeon.level != null && Dungeon.level.insideMap(center)) {
            SweeperTyrantBlast.detonate(this, Dungeon.level, center,
                    DEATH_RADIUS, damageRoll());
        }
    }

    @Override public void destroy() {
        cancelShot();
        super.destroy();
    }

    @Override public void destroyWithoutRewards() {
        cancelShot();
        super.destroyWithoutRewards();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("shot_cell", shotCell);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        shotRunning = false;
        shotAsync = false;
        shotCell = bundle.contains("shot_cell") ? bundle.getInt("shot_cell") : -1;
    }
}
