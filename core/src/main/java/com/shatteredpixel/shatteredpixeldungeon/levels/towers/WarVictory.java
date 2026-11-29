package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.Set;

public final class WarVictory {
    private WarVictory() { }

    public static boolean rewards(WarBattleController battle, HeroClass role) {
        return battle.wins() == 3 && (battle.survivorClassMask() & (1 << role.ordinal())) != 0;
    }

    private static WarBattleController duel() {
        return Dungeon.level instanceof TowerBossLevel ? ((TowerBossLevel) Dungeon.level).activeWarDuel() : null;
    }

    public static boolean heavenPunishment(Char hero) {
        if (hero != Dungeon.hero || hero == null) return false;
        WarBattleController battle = duel();
        return battle != null && battle.wins() == 0;
    }

    public static float heroSpeed(Hero hero, float speed) {
        if (hero != Dungeon.hero) return speed;
        WarBattleController battle = duel();
        if (battle == null) return speed;
        if (battle.wins() == 0) return Math.min(3f, speed);
        return rewards(battle, HeroClass.ROGUE) ? speed * 2f : speed;
    }

    public static float attackDelay(Char hero, float delay) {
        return heavenPunishment(hero) ? Math.max(.5f, delay) : delay;
    }

    public static float incomingDamageFactor(Char target, boolean unavoidable) {
        if (target != Dungeon.hero) return 1f;
        WarBattleController battle = duel();
        if (battle == null) return 1f;
        if (battle.wins() == 0) return 1.5f;
        return !unavoidable && rewards(battle, HeroClass.WARRIOR) ? .5f : 1f;
    }

    /** Scale only the original, attributable packet before the Boss cap and LifeLink split. */
    public static int outgoingDamage(Char target, int damage, Object source, DamageTag... damageTags) {
        if (damage <= 0 || Dungeon.hero == null || target == Dungeon.hero) return damage;
        WarBattleController battle = duel();
        if (battle == null || battle.wins() == 1 || battle.wins() == 2) return damage;
        EnumSet<DamageTag> tags = DamageTag.of(damageTags);
        if (!tags.contains(DamageTag.HERO_CAST) && source != Dungeon.hero && (!(source instanceof Char.DeathAttribution)
                || ((Char.DeathAttribution) source).responsibleChar(target) != Dungeon.hero)) return damage;
        if (battle.wins() == 0) return Math.round(damage * .5f);
        float factor = 1f;
        if (tags.contains(DamageTag.MAGICAL)) {
            if (rewards(battle, HeroClass.MAGE)) factor *= 2f;
        } else if ((source == Dungeon.hero || tags.contains(DamageTag.PHYSICAL)) && rewards(battle, HeroClass.WARRIOR)) {
            factor *= 1.5f;
        }
        if (source == Dungeon.hero && tags.contains(DamageTag.MISSILE_WEAPON) && rewards(battle, HeroClass.HUNTRESS))
            factor *= 1.5f;
        return factor == 1f ? damage : Math.round(damage * factor);
    }

    public static void armAttackTarget(Char hero, Char target) {
        if (target == hero || !target.isAlive() || target.alignment == hero.alignment
                || target.alignment == Char.Alignment.NEUTRAL || !heavenPunishment(hero)) return;
        TargetProtection existing = target.buff(TargetProtection.class);
        if (existing != null) {
            if (existing.belongsToDuel() && existing.pending) return;
            existing.detach();
        }
        TargetProtection protection = new TargetProtection();
        protection.token = duel().encounterToken();
        if (protection.attachTo(target)) protection.awaitTargetTurn();
    }

    public static boolean protectsAttackTarget(Char target) {
        if (!(Dungeon.level instanceof TowerBossLevel)) return false;
        TargetProtection protection = target.buff(TargetProtection.class);
        return protection != null && protection.belongsToDuel() && protection.ownedInvulnerability() != null;
    }

    public static void onTargetTurnStarted(Char target) {
        if (!(Dungeon.level instanceof TowerBossLevel)) return;
        TargetProtection protection = target.buff(TargetProtection.class);
        if (protection == null) return;
        if (!protection.belongsToDuel()) protection.release();
        else if (protection.pending) protection.activate();
    }

    static void clearTargetProtections(WarBattleController battle, Iterable<Char> chars) {
        for (Char target : chars) {
            TargetProtection protection = target.buff(TargetProtection.class);
            if (protection != null && battle.encounterToken().equals(protection.token)) protection.release();
        }
    }

    public static class TargetProtection extends FlavourBuff {
        private String token;
        private boolean pending = true;
        private int protectionId = -1;

        {
            // End the one-tick protection before a hero attack at the same timestamp.
            actPriority = HERO_PRIO + 1;
        }

        private boolean belongsToDuel() {
            WarBattleController battle = duel();
            return battle != null && battle.wins() == 0 && battle.encounterToken().equals(token);
        }

        private void awaitTargetTurn() {
            // Actor.actScheduled, not a fixed world-time delay, opens the window.
            diactivate();
        }

        private void activate() {
            if (!target.isAlive() || target.isInvulnerable(Invulnerability.class)) {
                detach();
                return;
            }
            Invulnerability effect = Buff.affectUnadjusted(target, Invulnerability.class, TICK);
            if (effect.target != target) {
                detach();
                return;
            }
            pending = false;
            protectionId = effect.id();
            timeToNow();
            spendConstant(effect.cooldown());
        }

        private Invulnerability ownedInvulnerability() {
            if (protectionId < 0) return null;
            Invulnerability effect = target.buff(Invulnerability.class);
            return effect != null && effect.id() == protectionId ? effect : null;
        }

        private void release() {
            Invulnerability effect = ownedInvulnerability();
            // An independent source may have refreshed the native effect.
            if (effect != null && effect.cooldown() <= cooldown()) effect.detach();
            detach();
        }

        @Override public boolean act() {
            if (pending && belongsToDuel()) awaitTargetTurn();
            else release();
            return true;
        }

        @Override public void storeInBundle(Bundle b) {
            super.storeInBundle(b);
            b.put(REWARD_TOKEN, token);
            b.put("active", !pending);
            b.put("protection_id", protectionId);
        }
        @Override public void restoreFromBundle(Bundle b) {
            super.restoreFromBundle(b);
            token = b.getString(REWARD_TOKEN);
            pending = !b.getBoolean("active");
            protectionId = b.contains("protection_id") ? b.getInt("protection_id") : -1;
        }
    }

    static void clearEntryCharges(WarBattleController battle, Hero hero) {
        Set<Item> seen = Collections.newSetFromMap(new IdentityHashMap<Item, Boolean>());
        for (Item item : new Item[]{hero.belongings.artifact, hero.belongings.misc}) {
            if (item instanceof Artifact && seen.add(item)) {
                if (item instanceof AlchemistsToolkit)
                    ((AlchemistsToolkit) item).captureWarChargeFloor(battle.encounterToken());
                ((Artifact) item).clearBattleCharge();
            }
        }
        for (Item item : hero.belongings) {
            Wand wand = asWand(item);
            if (wand != null && seen.add(wand)) wand.clearBattleCharge();
        }
    }

    static void settleCharges(WarBattleController battle, Level level, Hero hero, boolean award) {
        String token = battle.encounterToken();
        boolean mage = award && rewards(battle, HeroClass.MAGE);
        boolean rogue = award && rewards(battle, HeroClass.ROGUE);
        Set<Item> seen = Collections.newSetFromMap(new IdentityHashMap<Item, Boolean>());
        if (hero != null) {
            for (Item item : new Item[]{hero.belongings.artifact, hero.belongings.misc}) {
                if (item instanceof Artifact && seen.add(item)) {
                    if (item instanceof AlchemistsToolkit)
                        ((AlchemistsToolkit) item).settleWarChargeFloor(token, rogue);
                    else if (rogue) ((Artifact) item).fillBattleCharge();
                }
            }
            // Native iteration includes physical slots and recursive bags.
            for (Item item : hero.belongings) {
                if (item instanceof AlchemistsToolkit)
                    ((AlchemistsToolkit) item).settleWarChargeFloor(token, false);
                Wand wand = asWand(item);
                if (wand != null && seen.add(wand)) {
                    wand.takeWarChargeReturn(token);
                    if (mage) wand.fillBattleCharge();
                }
            }
        }
        if (level.heaps != null) for (Heap heap : level.heaps.valueList()) {
            for (Item item : heap.items) {
                if (item instanceof AlchemistsToolkit)
                    ((AlchemistsToolkit) item).settleWarChargeFloor(token, false);
                Wand wand = asWand(item);
                if (wand != null && seen.add(wand) && wand.takeWarChargeReturn(token) && mage)
                    wand.fillBattleCharge();
            }
        }
    }

    private static Wand asWand(Item item) {
        return item instanceof Wand ? (Wand) item : item instanceof MagesStaff ? ((MagesStaff) item).wand() : null;
    }

    static void grantSustainedRewards(WarBattleController battle, Hero hero) {
        if (hero == null) return;
        String token = battle.encounterToken();
        if (rewards(battle, HeroClass.MAGE))
            Buff.affectUnadjusted(hero, WandRecharge.class, 100f).token = token;
        if (rewards(battle, HeroClass.ROGUE)) {
            WornRecharge recharge = Buff.affect(hero, WornRecharge.class);
            recharge.token = token;
            recharge.setUnadjusted(100f);
        }
        if (rewards(battle, HeroClass.HUNTRESS))
            Buff.affectUnadjusted(hero, BattleSight.class, 200f).token = token;
    }

    static void clearSustainedRewards(WarBattleController battle, Hero hero) {
        if (hero == null) return;
        for (Buff buff : hero.buffs()) {
            if (buff instanceof Reward
                    && battle.encounterToken().equals(((Reward) buff).rewardToken())) buff.detach();
        }
    }

    private static final String REWARD_TOKEN = "war_reward_token";
    private interface Reward { String rewardToken(); }

    public static class WandRecharge extends Recharging implements Reward {
        private String token;
        @Override public String rewardToken() { return token; }
        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put(REWARD_TOKEN, token); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); token = b.getString(REWARD_TOKEN); }
    }

    public static class WornRecharge extends ArtifactRecharge implements Reward {
        private String token;
        @Override public String rewardToken() { return token; }
        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put(REWARD_TOKEN, token); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); token = b.getString(REWARD_TOKEN); }
    }

    public static class BattleSight extends MindVision implements Reward {
        private String token;
        @Override public String rewardToken() { return token; }
        @Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put(REWARD_TOKEN, token); }
        @Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); token = b.getString(REWARD_TOKEN); }
    }
}
