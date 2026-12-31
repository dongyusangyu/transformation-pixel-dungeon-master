package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.WarKnightSprite;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;

import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LifeLink;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Susceptible;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity.DeferedDamage;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.Decoy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.ally.AuxiliaryDrone;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CorruptionDebuffRules;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sickle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.Collections;
import java.util.Set;

public class WarKnight extends TowerBoss implements Char.DeathListener {
    private static final int EXTERNAL_DAMAGE_CAP = 150;
    private static final Set<Class<? extends Buff>> DEBUFF_IMMUNITIES = knownDebuffImmunities();
    private transient WarBattleController controller;
    private String token = "";
    private int convertedBleedId;
    private int lastStandBarrierId;
    private float bleedWindow = Float.NEGATIVE_INFINITY;
    private int bleedWindowMaximum;

    /** Native Bleeding with distinct identity so ordinary weapon procs cannot modify the conversion. */
    public static final class ConvertedBleeding extends Bleeding {
        @Override public void extend(float amount) {
            // Only the encounter's per-window conversion can increase this strength.
        }
    }

    public WarKnight() {
        spriteClass = WarKnightSprite.class;
        HT = HP = 3000; defenseSkill = 0; viewDistance = 8; baseSpeed = 1;
        properties.add(Property.BOSS);
        immunities.add(Cripple.class); immunities.add(Slow.class);
        immunities.add(Chill.class); immunities.add(Frost.class);
    }

    private static Set<Class<? extends Buff>> knownDebuffImmunities() {
        Set<Class<? extends Buff>> debuffs = CorruptionDebuffRules.knownDebuffs();
        // These harmful effects are not tagged NEGATIVE and are outside the wand's table.
        Collections.addAll(debuffs, Sleep.class, Feint.AfterImage.FeintConfusion.class, AuxiliaryDrone.WeaknessMark.class,
                Decoy.ShadowMark.class, InstructionTool.InstructionMark.class, Sickle.HarvestBleedTracker.class,
                Susceptible.class);
        return debuffs;
    }

    private static boolean isNativeDamageBuff(Class<?> effect) {
        return Bleeding.class.isAssignableFrom(effect) || DeferedDamage.class.isAssignableFrom(effect);
    }

    @Override public boolean isImmune(Class effect) {
        // This hook controls status application. Leave Char's damage-source immunities unchanged:
        // some immediate hits (for example the Spray Gun) also use a buff class as their source.
        if (Buff.class.isAssignableFrom(effect) && !isNativeDamageBuff(effect)) {
            for (Class<?> type = effect; type != Buff.class; type = type.getSuperclass()) {
                if (DEBUFF_IMMUNITIES.contains(type)) return true;
            }
        }
        return super.isImmune(effect);
    }

    @Override public synchronized boolean add(Buff buff) {
        // The class table serves early immunity checks; this also catches negative buffs outside it.
        if (buff.type == Buff.buffType.NEGATIVE && !isNativeDamageBuff(buff.getClass())) return false;
        return super.add(buff);
    }

    private boolean dueling() {
        return standaloneEncounter() || controller != null && controller.phase() == WarBattleRules.Phase.DUEL
                && controller.liveOwner() == this;
    }

    private boolean inLastStand() {
        return controller != null && controller.phase() == WarBattleRules.Phase.LAST_STAND
                && controller.liveOwner() == this;
    }

    private boolean isConvertedBleeding(Object source) {
        return convertedBleedId > 0 && source instanceof ConvertedBleeding
                && ((ConvertedBleeding) source).id() == convertedBleedId && source == buff(ConvertedBleeding.class)
                && inLastStand();
    }

    private int scaleConversionPayment(int damage) {
        int multiplier = WarBattleRules.profile(standaloneEncounter() ? 1 : controller.wins()).conversionDamageMultiplier;
        return (int) Math.min(Integer.MAX_VALUE, (long) damage * multiplier);
    }

    @Override public void damage(int dmg, Object src, DamageTag... tags) {
        if (WarCommander.protects(this)
                || controller != null && controller.phase() == WarBattleRules.Phase.TRANSITION) return;
        if (isConvertedBleeding(src)) {
            if (dmg > 0) {
                WarBattleController battle = controller;
                int hpBefore = HP;
                super.damage(scaleConversionPayment(Math.max(5, dmg)), src, tags);
                if (HP < hpBefore) battle.onLastStandHpLoss(this, hpBefore - HP);
            }
            return;
        }
        if (!dueling()) {
            super.damage(dmg, src, tags);
            return;
        }
        if (isResolvedDamageReplay(src)) {
            int hpBefore = HP;
            super.damage(scaleConversionPayment(dmg), src, tags);
            if (!standaloneEncounter() && HP < hpBefore && dueling()
                    && HP <= WarBattleRules.lastStandThreshold(controller.wins())) {
                controller.beginLastStand();
            }
        } else {
            super.damage(dmg, src, tags);
        }
    }

    @Override protected int modifyDamageBeforeChar(int damage) {
        return dueling() || inLastStand() ? Math.min(EXTERNAL_DAMAGE_CAP, damage) : damage;
    }

    @Override protected boolean isResolvedDamageReplay(Object source) {
        return source instanceof DeferedDamage && source == buff(DeferedDamage.class) && dueling()
                || isConvertedBleeding(source);
    }

    @Override protected boolean allowsImmediateGrimDamage() {
        return !dueling() && !inLastStand();
    }

    @Override protected int damageCap(Object source, DamageTag... tags) {
        return (dueling() || inLastStand()) && !isResolvedDamageReplay(source)
                ? EXTERNAL_DAMAGE_CAP : super.damageCap(source, tags);
    }

    @Override protected int modifyPreShieldDamage(int damage, Object source, DamageTag... tags) {
        int accepted = super.modifyPreShieldDamage(damage, source, tags);
        if (!inLastStand()) return accepted;
        // Incoming damage becomes a bleed deposit. The native shield is charged only on replay.
        accepted = Math.min(EXTERNAL_DAMAGE_CAP, super.modifyFinalDamage(accepted, source, tags));
        if (accepted > 0) {
            float window = (float) Math.floor(Statistics.duration + Actor.now());
            if (window != bleedWindow) {
                bleedWindow = window;
                bleedWindowMaximum = 0;
            }
            if (accepted > bleedWindowMaximum) {
                ConvertedBleeding bleed = Buff.affect(this, ConvertedBleeding.class);
                if (bleed.target != this) return 0;
                convertedBleedId = bleed.id();
                bleed.set(accepted * .5f);
                bleedWindowMaximum = accepted;
            }
            recordAcceptedConvertedHit();
        }
        return 0;
    }

    @Override public float previewPreShieldDamage(float damage, Object source, DamageTag... tags) {
        // The standard bleed forecast does not model this phase's per-tick floor or multiplier.
        // Keep the native buff strength visible without drawing a misleading HP-loss overlay.
        return inLastStand() ? 0f : super.previewPreShieldDamage(damage, source, tags);
    }

    @Override protected int modifyFinalDamage(int damage, Object source, DamageTag... tags) {
        // The original hit already applied damage modifiers when it entered the pool.
        if (isConvertedBleeding(source)) return damage;
        if (!dueling()) return super.modifyFinalDamage(damage, source, tags);
        if (isResolvedDamageReplay(source)) {
            return standaloneEncounter() ? damage
                    : Math.min(damage, Math.max(0, HP - WarBattleRules.lastStandThreshold(controller.wins())));
        }
        int accepted = Math.min(EXTERNAL_DAMAGE_CAP, super.modifyFinalDamage(damage, source, tags));
        if (accepted > 0) {
            DeferedDamage pool = Buff.affect(this, DeferedDamage.class);
            if (pool.target == this) {
                pool.prolong(Math.min(accepted, Integer.MAX_VALUE - pool.getDamage()));
                recordAcceptedConvertedHit();
                if (sprite != null) {
                    sprite.showStatus(CharSprite.WARNING, Messages.get(Viscosity.class, "deferred", accepted));
                }
            }
        }
        return 0;
    }

    public void clearDuelCombatState() {
        for (LifeLink link : buffs(LifeLink.class)) {
            Actor actor = Actor.findById(link.object);
            if (actor instanceof Char) {
                for (LifeLink reciprocal : ((Char) actor).buffs(LifeLink.class)) {
                    if (reciprocal.object == id()) reciprocal.detach();
                }
            }
        }
        for (Buff buff : buffs()) if (!isInternalState(buff)) buff.detach();
    }

    public void gainLastStandBarrier(int amount) {
        if (!inLastStand()) return;
        Barrier barrier = lastStandBarrier();
        if (barrier == null) {
            // Keep the arena's shield separate from contributions by other sources.
            barrier = Buff.append(this, Barrier.class);
            if (barrier.target != this) return;
            lastStandBarrierId = barrier.id();
        }
        barrier.incShield(amount);
    }

    private Barrier lastStandBarrier() {
        if (lastStandBarrierId > 0) {
            for (Barrier barrier : buffs(Barrier.class)) {
                if (barrier.id() == lastStandBarrierId) return barrier;
            }
        }
        return null;
    }

    public void clearArenaCombatState() {
        Buff.detach(this, DeferedDamage.class);
        ConvertedBleeding bleed = buff(ConvertedBleeding.class);
        if (convertedBleedId > 0 && bleed != null && bleed.id() == convertedBleedId) bleed.detach();
        Barrier barrier = lastStandBarrier();
        if (barrier != null) barrier.detach();
        convertedBleedId = lastStandBarrierId = bleedWindowMaximum = 0;
        bleedWindow = Float.NEGATIVE_INFINITY;
    }

    public void announceLastStand() {
        playCommand();
        yell(Messages.get(this, "last_stand"));
    }

    public void announceBombardment() {
        playCommand();
        yell(Messages.get(this, "bombardment"));
    }

    public void announceCharge() {
        yell(Messages.get(this, "charge"));
    }
    public void playCommand() {
        if (sprite instanceof WarKnightSprite && sprite.parent != null && sprite.visible
                && SPDSettings.charAnimations()) {
            ((WarKnightSprite) sprite).command();
        }
    }

    @Override public String description() {
        return Messages.get(this, standaloneEncounter() ? "standalone_desc" : "desc");
    }
    @Override public String towerBossId() { return TowerBossGenerator.WAR_KNIGHT_ID; }
    public boolean bindController(WarBattleController candidate) {
        if (candidate == null || candidate.ownerId() != id()
                || (!token.isEmpty() && !token.equals(candidate.encounterToken()))) return false;
        token = candidate.encounterToken(); controller = candidate; return true;
    }
    public WarBattleController controller() { return controller; }
    @Override public void onCharDied(Char deceased) {
        if (controller == null) return;
        if (deceased == Dungeon.hero) finishBattle(WarBattleController.ExitReason.HERO_DEATH);
        else controller.onPrimordialDied(deceased);
    }
    @Override public void onCharDeath(Char deceased, Char.DeathContext death) {
        onCharDied(deceased, death.cause);
        if (controller != null) controller.onCombatDeath(this, death);
    }
    private void finishBattle(WarBattleController.ExitReason reason) {
        if (controller == null) return;
        controller.cleanup(reason);
        if (!controller.cleanupComplete()) throw new IllegalStateException("War retirement is still active");
    }
    @Override protected boolean earnsTowerVictory() {
        return super.earnsTowerVictory() && controller != null
                && controller.exitReason() == WarBattleController.ExitReason.VICTORY
                && ((TowerBossLevel) Dungeon.level).ownsWarBoss(this);
    }
    @Override protected boolean dropsSharedVictoryReward() { return true; }
    @Override public void die(Object cause) {
        if (Actor.findById(id()) != this) return;
        finishBattle(WarBattleController.ExitReason.VICTORY);
        if (earnsTowerVictory()) yell(Messages.get(this, "defeated"));
        super.die(cause);
    }
    public String encounterToken() { return token; }
    @Override public int damageRoll() { return Random.NormalIntRange(20, 30); }
    @Override public int drRoll() { return 0; }
    @Override public float speed() {
        if (controller != null && controller.phase() == WarBattleRules.Phase.LAST_STAND
                && controller.liveOwner() == this && Dungeon.hero != null) {
            return Math.max(2f, Dungeon.hero.speed() + 1f);
        }
        return super.speed();
    }
    @Override public float attackDelay() { return stagnationDelay(1f); }
    @Override public boolean prepareArena(TowerBossLevel level, int spawnCell) {
        return controller != null && controller.prepare(level, this);
    }
    @Override public boolean canInteract(Char other) {
        return heroShouldInteract() && (other == null || super.canInteract(other));
    }
    @Override public boolean heroShouldInteract() {
        return controller != null && controller.phase() == WarBattleRules.Phase.DUEL_READY;
    }
    @Override public boolean interact(Char other) {
        if (controller == null || !controller.startDuelFromInteraction()) return false;
        state = HUNTING;
        return true;
    }
    @Override protected boolean act() {
        if (standaloneEncounter()) return super.act();
        if (controller == null || (controller.phase() != WarBattleRules.Phase.DUEL
                && controller.phase() != WarBattleRules.Phase.LAST_STAND)) {
            spend(TICK); return true;
        }
        boolean canStart = paralysed <= 0 && state != SLEEPING && state != FLEEING
                && buff(Feint.AfterImage.FeintConfusion.class) == null;
        if (controller.tryLastStandAction(this, canStart) || canStart && controller.tryDuelAction(this)) {
            spendConstant(TICK);
            return true;
        }
        return super.act();
    }
    @Override public void cleanupArena(TowerBossLevel level) {
        if (controller != null) controller.cleanup(WarBattleController.ExitReason.OWNER_REMOVED);
        super.cleanupArena(level);
    }
    @Override protected synchronized void onRemove() {
        if (controller != null) controller.cleanup(WarBattleController.ExitReason.OWNER_REMOVED);
        super.onRemove();
    }
    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b);
        b.put("war_token", token);
        b.put("war_converted_bleed", convertedBleedId);
        b.put("war_last_stand_barrier", lastStandBarrierId);
        if (bleedWindowMaximum > 0) {
            b.put("war_bleed_window", bleedWindow);
            b.put("war_bleed_maximum", bleedWindowMaximum);
        }
    }

    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b); token = b.getString("war_token"); controller = null;
        convertedBleedId = b.getInt("war_converted_bleed");
        lastStandBarrierId = b.getInt("war_last_stand_barrier");
        bleedWindowMaximum = b.getInt("war_bleed_maximum");
        bleedWindow = bleedWindowMaximum > 0 ? b.getFloat("war_bleed_window") : Float.NEGATIVE_INFINITY;
        // Preserve the native actor ID, time and strength across the old single-Bleeding save format.
        Bleeding legacy = buff(Bleeding.class);
        if (convertedBleedId > 0 && buff(ConvertedBleeding.class) == null
                && legacy != null && legacy.id() == convertedBleedId) {
            Bundle state = new Bundle();
            legacy.storeInBundle(state);
            legacy.detach();
            ConvertedBleeding converted = new ConvertedBleeding();
            converted.restoreFromBundle(state);
            if (converted.attachTo(this)) convertedBleedId = converted.id();
        }
    }
}
