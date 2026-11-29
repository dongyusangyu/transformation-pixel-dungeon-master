package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CursedBurning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossRewardGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.watabou.utils.Bundle;
import com.watabou.utils.GameMath;

import java.util.Set;

/** Common marker and lifecycle surface for bosses selected by a tower boss level. */
public abstract class TowerBoss extends Mob implements Char.DamagePreviewModifier {

    static final int BASE_ACCURACY = 80;
    static final Class<ScrollOfMetamorphosis> GUARANTEED_TOWER_REWARD = ScrollOfMetamorphosis.class;
    private boolean towerDeathNotified;
    private boolean standaloneEncounter;
    private Item plannedTowerReward;
    private final TowerBossHitLimit hitLimit = new TowerBossHitLimit();
    private transient boolean resolvingMechanismDamage;
    private transient boolean resolvingMarkedAttackSequence;
    private transient boolean acceptedConvertedHit;

    /** Marker for private boss state buffs which must not be treated as external debuffs. */
    public interface InternalState {
    }

    public abstract String towerBossId();

    /** Like Goo, let the hero finish a committed action, up to triple the base warning. */
    public static float protectedWarningDelay(float baseDelay) {
        return Dungeon.hero == null ? baseDelay
                : GameMath.gate(baseDelay, (float) Math.ceil(Dungeon.hero.cooldown()), 3f * baseDelay);
    }

    protected final void spendWarningStep(int intervalsUntilImpact) {
        spend(TICK);
        // Only extend the interval that could resolve the hit; do not stretch each countdown step.
        if (intervalsUntilImpact <= 1) postpone(protectedWarningDelay(TICK));
    }

    @Override
    public int attackSkill(Char target) {
        return BASE_ACCURACY;
    }

    public static boolean towerRulesActive() {
        if (Dungeon.branch == TowerLevel.BRANCH && Dungeon.depth >= 1) return true;
        Level level = Dungeon.level;
        Set<Mob> mobs = level == null ? null : level.mobs;
        if (mobs == null) return false;
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (mob instanceof TowerBoss && ((TowerBoss) mob).standaloneEncounter) return true;
        }
        return false;
    }

    /** Allies are ALLY characters, excluding the hero, who is handled separately. */
    public static boolean isPlayerAlly(Char character) {
        return character != null && !(character instanceof Hero)
                && character.alignment == Char.Alignment.ALLY;
    }

    public static boolean isPlayerSideTarget(Char character) {
        return character != null && (character == Dungeon.hero || isPlayerAlly(character));
    }

    /** Initializes a boss placed by the standalone test tool. */
    public void prepareForStandalonePlacement(Char initialTarget) {
        standaloneEncounter = true;
        if (initialTarget != null) {
            enemy = initialTarget;
            target = initialTarget.pos;
        }
        state = HUNTING;
    }

    public final boolean standaloneEncounter() {
        return standaloneEncounter;
    }

    public boolean prepareArena(TowerBossLevel level, int spawnCell) {
        return true;
    }

    /** Reserve a reward only after the encounter's arena has been accepted. */
    public final Item prepareReward() {
        if (Dungeon.generationVersion >= 2 && plannedTowerReward == null
                && (this instanceof DeathKnight || this instanceof PestilenceKnight
                || this instanceof HungerKnight || this instanceof WarKnight || this instanceof MeditationBoss)) {
            plannedTowerReward = TowerBossRewardGenerator.createReward(
                    Dungeon.seed, Dungeon.depth, towerBossId(), false);
            return plannedTowerReward;
        }
        return null;
    }

    /** Roll back only the reservation made by the failed launch attempt. */
    public final void cancelPreparedReward(Item reservation) {
        if (reservation != null && plannedTowerReward == reservation) plannedTowerReward = null;
    }

    protected final Item towerReward() {
        // Old encounters and standalone test bosses retain death-time generation.
        return plannedTowerReward != null ? plannedTowerReward.identify(false)
                : TowerBossRewardGenerator.createReward(Dungeon.seed, Dungeon.depth, towerBossId());
    }

    public void cleanupArena(TowerBossLevel level) {
        TowerBossSlashMarks.clearOwnerFromAll(id());
    }

    protected void markSkillHit(Char target) {
        if (towerRulesActive() && target != null && target.isAlive()) {
            TowerBossSlashMarks.add(target, id());
        }
    }

    protected boolean isSkillAttack() {
        return false;
    }

	@Override
	protected boolean attackAlwaysHits(Char enemy, DamageTag... damageTags) {
		return isSkillAttack();
	}

    protected final boolean isResolvingMarkedAttackSequence() {
        return resolvingMarkedAttackSequence;
    }

    protected void onMarkedAttackSequenceComplete(Char target) {
    }

    protected final void mechanismDamage(int amount, Object source, DamageTag... tags) {
        boolean previous = resolvingMechanismDamage;
        resolvingMechanismDamage = true;
        try {
            damage(amount, source, tags);
        } finally {
            resolvingMechanismDamage = previous;
        }
    }

    protected final boolean isMechanismDamage() {
        return resolvingMechanismDamage;
    }

    protected int damageCap(Object source, DamageTag... tags) {
        return Integer.MAX_VALUE;
    }

    @Override
    public float previewPreShieldDamage(float damage, Object source, DamageTag... tags) {
        if (!towerRulesActive()) return damage;
        // damageCap implementations are read-only; do not invoke damage() or phase hooks here.
        return Math.min(Math.max(0f, damage), Math.max(0, damageCap(source, tags)));
    }

    @Override
    public float previewFinalDamage(float damage, Object source, DamageTag... tags) {
        return damage;
    }

    @Override
    protected int modifyPreShieldDamage(int damage, Object source, DamageTag... tags) {
        return resolvingMechanismDamage || !towerRulesActive()
                ? damage : Math.min(damage, Math.max(0, damageCap(source, tags)));
    }

    static boolean consumesMarks(boolean skill, DamageTag... tags) {
        if (skill) return false;
        if (tags != null) {
            for (DamageTag tag : tags) {
                if (tag == DamageTag.RANGED || tag == DamageTag.MAGICAL) return false;
            }
        }
        return true;
    }

    boolean isBasicMeleeAttack(DamageTag... tags) {
        if (!consumesMarks(isSkillAttack(), tags)) return false;
        for (DamageTag tag : tags) {
            if (tag == DamageTag.MELEE) return true;
        }
        return physicalAttackDeliveryTag() == DamageTag.MELEE;
    }

    @Override
    public boolean attack(Char enemy, float damageMultiplier, float damageBonus,
                          float accuracyMultiplier, DamageTag... tags) {
        int extraHits = towerRulesActive() && enemy != null && isBasicMeleeAttack(tags)
                && canAttack(enemy) ? TowerBossSlashMarks.consume(enemy, id()) : 0;
        resolvingMarkedAttackSequence = extraHits > 0;
        try {
            boolean firstHit = super.attack(enemy, damageMultiplier, damageBonus, accuracyMultiplier, tags);
            for (int i = 0; i < extraHits && enemy != null && enemy.isAlive(); i++) {
                super.attack(enemy, damageMultiplier, damageBonus, accuracyMultiplier, tags);
            }
            return firstHit;
        } finally {
            if (resolvingMarkedAttackSequence) {
                resolvingMarkedAttackSequence = false;
                onMarkedAttackSequenceComplete(enemy);
            }
        }
    }

    protected boolean isInternalState(Buff buff) {
        return buff instanceof InternalState;
    }

    static boolean isPeriodicDamageSource(Object source) {
        return isDamageSource(source, Buff.class)
                || isDamageSource(source, Blob.class)
                || isDamageSource(source, Burning.class)
                || isDamageSource(source, CursedBurning.class)
                || isDamageSource(source, Corrosion.class)
                || isDamageSource(source, Ooze.class)
                || isDamageSource(source, Poison.class)
                || isDamageSource(source, Bleeding.class)
                || isDamageSource(source, Corruption.class)
                || isDamageSource(source, Hunger.class)
                || isDamageSource(source, AscensionChallenge.class);
    }

    private static boolean isDamageSource(Object source, Class<?> sourceType) {
        if (source instanceof Class<?>) {
            return sourceType.isAssignableFrom((Class<?>) source);
        }
        return sourceType.isInstance(source);
    }

    /** Counts a converted hit even if it leaves both HP and shield unchanged. */
    protected final void recordAcceptedConvertedHit() {
        acceptedConvertedHit = true;
    }

    @Override
    public void damage(int damage, Object source, DamageTag... damageTags) {
        boolean periodic = isPeriodicDamageSource(source);
        float time = Statistics.duration + Actor.now();
        if (towerRulesActive() && damage > 0 && !resolvingMechanismDamage
                && !hitLimit.allows(time, periodic)) return;
        int hpBefore = HP;
        int shieldingBefore = shielding();
        boolean previousAccepted = acceptedConvertedHit;
        boolean converted;
        acceptedConvertedHit = false;
        try {
            super.damage(damage, source, damageTags);
            converted = acceptedConvertedHit;
        } finally {
            acceptedConvertedHit = previousAccepted;
        }

        int damageTaken = Math.max(0, hpBefore - HP);
        if (towerRulesActive() && !periodic && !resolvingMechanismDamage
                && (converted || damageTaken > 0 || shielding() < shieldingBefore)) {
            hitLimit.record(time);
        }
        LockedFloor lock = Dungeon.hero == null ? null : Dungeon.hero.buff(LockedFloor.class);
        if (lock != null && damageTaken > 0) {
            lock.addTime(recoveryTimeForDamage(
                    damageTaken, Dungeon.isChallenged(Challenges.STRONGER_BOSSES)));
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("standalone_encounter", standaloneEncounter);
        bundle.put("planned_tower_reward", plannedTowerReward);
        hitLimit.store(bundle, Statistics.duration + Actor.now());
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        standaloneEncounter = bundle.getBoolean("standalone_encounter");
        plannedTowerReward = (Item) bundle.get("planned_tower_reward");
        hitLimit.restore(bundle);
    }

    static float recoveryTimeForDamage(int damageTaken, boolean strongerBosses) {
        if (damageTaken <= 0) return 0f;
        return damageTaken / (strongerBosses ? 3f : 2f);
    }

    static ScrollOfMetamorphosis guaranteedTowerReward() {
        return new ScrollOfMetamorphosis();
    }

    protected boolean earnsTowerVictory() {
        return !standaloneEncounter && Dungeon.level instanceof TowerBossLevel;
    }

    protected boolean dropsSharedVictoryReward() { return false; }

    @Override
    public void die(Object cause) {
        TowerBossLevel victoryLevel = earnsTowerVictory() ? (TowerBossLevel) Dungeon.level : null;
        TowerBossSlashMarks.clearOwnerFromAll(id());
        super.die(cause);
        if (!towerDeathNotified && victoryLevel != null && Dungeon.level == victoryLevel) {
            towerDeathNotified = true;
            Badges.validateTowerBossSlain(towerBossId(),
                    Dungeon.hero == null ? null : Dungeon.hero.heroClass);
            if (dropsSharedVictoryReward()) victoryLevel.drop(towerReward(), pos).sprite.drop(pos);
            victoryLevel.drop(guaranteedTowerReward(), pos).sprite.drop(pos);
            victoryLevel.onTowerBossDefeated(this);
        }
    }
}
