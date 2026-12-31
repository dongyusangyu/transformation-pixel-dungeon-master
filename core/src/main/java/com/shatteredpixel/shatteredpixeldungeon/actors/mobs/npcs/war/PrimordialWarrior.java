package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class PrimordialWarrior extends PrimordialHero {
    private int confirmedHits;
    private boolean lethalSaveUsed;

    public PrimordialWarrior() { super(HeroClass.WARRIOR); }

    private Weapon weaponView() {
        return nativeWeaponView();
    }

    private Armor armorView() {
        Item item = heldEquipment(WarEquipmentLoans.Slot.ARMOR);
        return item instanceof Armor ? ((Armor) item).nativeExecutionView(this) : null;
    }

    @Override public int damageRoll() {
        Weapon weapon = weaponView();
        return weapon == null ? Random.NormalIntRange(5, 50) : weapon.damageRoll(this);
    }

    @Override public int attackSkill(Char target) {
        Weapon weapon = weaponView();
        return weapon == null ? super.attackSkill(target)
                : Math.round(super.attackSkill(target) * weapon.accuracyFactor(this, target));
    }

    @Override public float attackDelay() {
        Weapon weapon = weaponView();
        return super.attackDelay() * (weapon == null ? 1f : weaponAttackDelay(weapon));
    }

    @Override protected boolean canAttack(Char target) {
        Weapon weapon = weaponView();
        return weapon != null && weapon.canReach(this, target.pos) || super.canAttack(target);
    }

    @Override public int attackProc(Char target, int damage, DamageTag... tags) {
        damage = super.attackProc(target, damage, tags);
        Weapon weapon = weaponView();
        return weapon == null ? damage : weapon.proc(this, target, damage);
    }

    @Override public int drRoll() {
        int dr = super.drRoll();
        Armor armor = armorView();
        if (armor != null) dr += Random.NormalIntRange(armor.replicaDRMin(), armor.replicaDRMax());
        Weapon weapon = weaponView();
        if (weapon != null) dr += Random.NormalIntRange(0, Math.max(0, weapon.defenseFactor(this)));
        return dr;
    }

    @Override public int defenseProc(Char enemy, int damage, DamageTag... tags) {
        Armor armor = armorView();
        if (armor != null) damage = armor.proc(enemy, this, damage);
        return super.defenseProc(enemy, damage, tags);
    }

    @Override public int defenseSkill(Char enemy) {
        Armor armor = armorView();
        return armor == null ? super.defenseSkill(enemy)
                : Math.round(armor.replicaEvasionFactor(this, super.defenseSkill(enemy)));
    }

    @Override public int glyphLevel(Class<? extends Armor.Glyph> glyph) {
        Armor armor = armorView();
        return armor != null && armor.hasGlyph(glyph, this)
                ? Math.max(super.glyphLevel(glyph), armor.buffedLvl()) : super.glyphLevel(glyph);
    }

    @Override protected void onFirstDeployment() { addBarrier(100); }

    private void addBarrier(int amount) { Buff.affect(this, Barrier.class).incShield(amount); }

    @Override public boolean attack(Char enemy, float damageMultiplier, float damageBonus,
                                    float accuracyMultiplier, DamageTag... tags) {
        if (!canCommitAgainst(enemy)) return false;
        boolean hit = super.attack(enemy, damageMultiplier, damageBonus, accuracyMultiplier, tags);
        if (hit && ++confirmedHits == 5) {
            confirmedHits = 0;
            // A synchronous proc may have retired this source before the native hit returns.
            if (isAlive() && combatSource() != null) addBarrier(100);
        }
        return hit;
    }

    @Override public void die(Object cause) {
        if (!lethalSaveUsed && combatSource() != null) {
            // Commit before native buff/FX callbacks can reenter the death entrance.
            lethalSaveUsed = true;
            HP = 1;
            addBarrier(300);
            return;
        }
        super.die(cause);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("warrior_confirmed_hits", confirmedHits);
        bundle.put("warrior_lethal_save_used", lethalSaveUsed);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        confirmedHits = Math.max(0, Math.min(4, bundle.getInt("warrior_confirmed_hits")));
        lethalSaveUsed = bundle.getBoolean("warrior_lethal_save_used");
    }
}
