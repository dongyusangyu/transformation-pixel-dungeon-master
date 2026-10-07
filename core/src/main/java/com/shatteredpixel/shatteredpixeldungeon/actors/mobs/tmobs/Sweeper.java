package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MyriadEcho;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.watabou.utils.Callback;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PhysicalRangedAttack;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.SweeperSprite;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.Arrays;

/** A tower drone whose life sensor is separate from its projectile line of fire. */
public class Sweeper extends Mob implements PhysicalRangedAttack, AllyBuff.NoConversionRewards {
    public static final int SENSOR_RANGE = 8;
    private int successfulReboots;
    private boolean rebooting;
    private boolean finalDeath;
    private int burstToken;
    private boolean burstRunning;
    private boolean burstAsync;
    private float burstDelay;
    private boolean rebootBurst;
    private Alignment burstAlignment;
    private Alignment burstTargetAlignment;
    private int burstTargetCell;
    private boolean pendingCountershot;
    private int countershotEnemyId = -1;

    public Sweeper() {
        HUNTING = new SweeperHunting();
        WANDERING = new Wandering() {
            @Override protected float detectionChance(Char enemy) { return 1f; }
        };
        state = SLEEPING;
    }

    {
        HP = HT = 50;
        defenseSkill = 20;
        baseSpeed = 2f;
        viewDistance = SENSOR_RANGE;
        flying = true;
        EXP = 13;
        maxLvl = 30;
        spriteClass = SweeperSprite.class;
        loot = MetalShard.class;
        lootChance = 1f / 8f;
        addProperties(Property.INORGANIC);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(20, 30); }
    @Override public int drRoll() { return Random.NormalIntRange(0, 10); }
    @Override public int attackSkill(Char target) { return 40; }
    @Override public boolean canMeleeAttack(Char target) { return false; }
    @Override public float lootChance() { return MyriadEcho.isMarked(this) ? 0f : Dungeon.hero == null ? lootChance : super.lootChance(); }
    @Override public void rollToDropLoot() { if (finalDeath && !rebooting) super.rollToDropLoot(); }

    @Override protected boolean act() {
        if (pendingCountershot) {
            pendingCountershot = false;
            // This action occurs at the restoration time, but normal AI starts one tick later.
            spendConstant(TICK);
            return counterattackAfterReboot(countershotEnemyId);
        }
        return super.act();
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
        return canSeeTarget(target) && PhysicalRangedAttack.super.canRangedAttack(target);
    }

    private boolean validShot(Char target) {
        return isActive() && Actor.chars().contains(this) && target != null
                && Actor.chars().contains(target) && target.isActive()
                && (Actor.isHostile(this, target) || buff(Amok.class) != null
                    || target.buff(StoneOfAggression.Aggression.class) != null)
                && (alignment != target.alignment || buff(Amok.class) != null
                    || target.buff(StoneOfAggression.Aggression.class) != null)
                && !isCharmedBy(target) && !soulMarkBlocksRangedAttack(target)
                && canRangedAttack(target);
    }

    @Override public boolean doRangedAttack(Char target) { return startBurst(target, 3, false); }
    @Override protected boolean doAttack(Char target) {
        if (validShot(target)) return doRangedAttack(target);
        spend(TICK);
        return true;
    }

    protected boolean startBurst(Char target, int shotCount, boolean rebootShot) {
        if (burstRunning) return false;
        burstRunning = true;
        burstAsync = false;
        burstDelay = attackDelay();
        rebootBurst = rebootShot;
        burstAlignment = alignment;
        burstTargetAlignment = target == null ? null : target.alignment;
        burstTargetCell = target == null ? -1 : target.pos;
        int token = ++burstToken;
        sendShot(target, shotCount, token);
        return !burstAsync;
    }

    private void sendShot(final Char target, final int remaining, final int token) {
        if (!burstRunning || token != burstToken) return;
        if (remaining <= 0 || !validBurstTarget(target)) { finishBurst(); return; }
        final boolean[] completed = {false};
        launchShot(target, () -> {
            if (completed[0] || token != burstToken || !burstRunning) return;
            completed[0] = true;
            if (validBurstTarget(target)) {
                beginPhysicalRangedAttack();
                boolean hit = attack(target);
                completePhysicalAttack(target, hit);
                Invisibility.dispel(this);
            }
            sendShot(target, remaining - 1, token);
        });
        if (!completed[0]) burstAsync = true;
    }

    private boolean validBurstTarget(Char target) {
        return validShot(target) && alignment == burstAlignment
                && target.alignment == burstTargetAlignment && target.pos == burstTargetCell;
    }

    protected void launchShot(Char target, Callback completion) {
        if(sprite instanceof SweeperSprite && sprite.parent != null
                && (sprite.visible || target.sprite != null && target.sprite.visible)) {
            ((SweeperSprite)sprite).shoot(target.pos,completion);
        } else completion.call();
    }

    protected void finishBurst() {
        if (!burstRunning) return;
        burstRunning = false;
        if (isActive() && Actor.chars().contains(this) && !rebootBurst) spend(burstDelay);
        if (burstAsync) next();
    }

    /** Scene teardown must release the action without turning stale visuals into hits. */
    public void cancelBurst() {
        ++burstToken;
        finishBurst();
    }

    private class SweeperHunting extends Hunting {
        @Override public boolean act(boolean enemyInFOV, boolean justAlerted) {
            if (enemyInFOV && enemy != null && !isCharmedBy(enemy)
                    && Dungeon.level.distance(pos, enemy.pos) < 3) {
                int previous = pos;
                if (getFurther(enemy.pos)) {
                    spend(1f / speed());
                    return moveSprite(previous, pos);
                }
                if (Dungeon.level.adjacent(pos, enemy.pos)) { spend(TICK); return true; }
            }
            return super.act(enemyInFOV, justAlerted);
        }
    }

    static float rebootChance(int successfulReboots) {
        return (float) Math.scalb(1.0, -Math.max(0, successfulReboots));
    }

    protected float rebootRoll() { return Random.Float(); }
    static boolean announceReboot(Sweeper sweeper, String key, Object... args) {
        if (Dungeon.level == null || Dungeon.level.heroFOV == null
                || sweeper.pos < 0 || sweeper.pos >= Dungeon.level.heroFOV.length
                || !Dungeon.level.heroFOV[sweeper.pos]) return false;
        sweeper.yell(Messages.get(Sweeper.class, key, args));
        return true;
    }
    public boolean isRebooting() { return rebooting; }
    @Override public boolean isAlive() { return rebooting || (!finalDeath && super.isAlive()); }
    @Override public boolean isActive() { return !rebooting && !finalDeath && super.isActive(); }
    @Override public void damage(int damage, Object source, DamageTag... tags) {
        if (!rebooting && !finalDeath) super.damage(damage, source, tags);
    }

    @Override public void die(Object cause) {
        if (rebooting || finalDeath) return;
        boolean canReboot = Dungeon.level != null && cause != Chasm.class
                && !MyriadEcho.isMarked(this);
        if (canReboot && rebootRoll() < rebootChance(successfulReboots)) {
            HP = 0;
            rebooting = true;
            burstRunning = false;
            ++burstToken;
            for (Buff b : buffs()) {
                if ((b.type == Buff.buffType.NEGATIVE && !b.revivePersists && !(b instanceof AllyBuff))
                        || b instanceof TimekeepersHourglass.timeFreeze || b instanceof Swiftthistle.TimeBubble) b.detach();
            }
            int enemyId = enemy == null ? -1 : enemy.id();
            Actor.remove(this);
            Dungeon.level.mobs.remove(this);
            // Detached buffs carry their remaining durations, rather than absolute actor times.
            super.spendConstant(-cooldown() - Actor.now());
            SweeperReboot record = new SweeperReboot(this, pos, enemyId);
            if (Dungeon.level.registerSweeperReboot(record)) {
                Actor.addDelayed(record, TICK);
                GameScene.showSweeperReboot(record);
                announceReboot(this, "rebooting", record.remainingTurns());
            }
            return;
        }
        if (canReboot) announceReboot(this, "reboot_failed");
        finalDeath = true;
        HP = 0;
        burstRunning = false;
        ++burstToken;
        finishPermanentDeath(cause);
    }

    protected void finishPermanentDeath(Object cause) {
        super.die(cause);
        // Other existing revival effects may intercept the final death path.
        if (HP > 0) finalDeath = false;
    }

    @Override protected synchronized void onRemove() {
        if (rebooting) {
            for (Buff b : buffs()) { Actor.remove(b); b.clearTime(); }
        } else super.onRemove();
    }

    @Override public void destroy() {
        rebooting = false;
        finalDeath = true;
        burstRunning = false;
        ++burstToken;
        if (Dungeon.level != null) Dungeon.level.cancelSweeperReboot(this);
        super.destroy();
    }

    @Override public void destroyWithoutRewards() {
        rebooting = false;
        finalDeath = true;
        burstRunning = false;
        ++burstToken;
        if (Dungeon.level != null) Dungeon.level.cancelSweeperReboot(this);
        super.destroyWithoutRewards();
    }

    void restoreAfterReboot(int cell) {
        rebooting = false;
        HP = HT;
        pos = cell;
        if (successfulReboots < Integer.MAX_VALUE) successfulReboots++;
        state = WANDERING;
        super.spendConstant(-cooldown() - Actor.now());
    }

    void queueRebootCountershot(int enemyId) {
        pendingCountershot = true;
        countershotEnemyId = enemyId;
    }

    boolean counterattackAfterReboot(int enemyId) {
        enemy = Actor.findCharById(enemyId);
        updateMobPerception();
        return !validShot(enemy) || startBurst(enemy, 1, true);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("successful_reboots", successfulReboots);
        bundle.put("rebooting", rebooting);
        bundle.put("final_death", finalDeath);
        bundle.put("pending_countershot", pendingCountershot);
        bundle.put("countershot_enemy_id", countershotEnemyId);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        successfulReboots = Math.max(0, bundle.getInt("successful_reboots"));
        rebooting = bundle.getBoolean("rebooting");
        finalDeath = bundle.getBoolean("final_death");
        pendingCountershot = bundle.getBoolean("pending_countershot");
        countershotEnemyId = bundle.contains("countershot_enemy_id") ? bundle.getInt("countershot_enemy_id") : -1;
    }
}
