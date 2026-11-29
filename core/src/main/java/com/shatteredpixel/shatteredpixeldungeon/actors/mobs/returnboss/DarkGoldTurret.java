package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class DarkGoldTurret extends ParticipantSupport {
    private int fieldDamage;

    {
        role = BlacksmithEncounter.TURRET;
        spriteClass = ReturnBlacksmithSprite.Turret.class;
        HP = HT = 500;
        damageCap = 100;
        defenseSkill = 20;
        properties.add(Property.INORGANIC);
        properties.add(Property.LARGE);
        properties.add(Property.IMMOVABLE);
        properties.add(Property.BOSS);
        immunities.add(Terror.class);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(12, 22); }
    @Override public int attackSkill(Char target) { return 50; }
    @Override public int drRoll() { return Random.NormalIntRange(10, 30); }
    @Override protected int attackRadiation() { return Random.IntRange(1, 3); }
    @Override protected boolean getCloser(int target) { return false; }
    @Override protected boolean getFurther(int target) { return false; }
    @Override void advanceTimers(float elapsed, boolean blocked) { }
    public int fieldDamage() { return fieldDamage; }

    public boolean hasActiveForceField() { return fieldDamage < 100; }

    @Override protected float forceFieldMultiplier(DamageTag... tags) {
        return fieldMultiplier(hasActiveForceField(), false, tags);
    }

    @Override public String description() {
        String description = super.description();
        if (Dungeon.level == null || Dungeon.level.mobs == null || !Dungeon.level.mobs.contains(this)) return description;
        return description + "\n\n" + Messages.get(this, hasActiveForceField() ? "desc_field" : "desc_field_broken");
    }

    @Override public void onActualDamage(int amount, Object source, DamageTag... tags) {
        if (hasActiveForceField()) {
            fieldDamage += Math.max(0, amount);
            if (!hasActiveForceField()) {
                if (sprite instanceof ReturnBlacksmithSprite.Turret)
                    ((ReturnBlacksmithSprite.Turret) sprite).showForceField(false);
                GLog.p(Messages.get(this, "field_broken"));
            }
        }
        super.onActualDamage(amount, source, tags);
    }

    @Override protected boolean canAttack(Char target) {
        return target != null && canSeeTarget(target) && combatCell(target.pos)
                && shotLine(pos, target.pos);
    }

    @Override protected Char chooseEnemy() {
        // An immovable shooter cannot chase a hidden target or clear its blocked shot.
        if (enemy != null && !canAttack(enemy)) clearEnemy();
        return super.chooseEnemy();
    }

    @Override protected boolean performSpecial(Char target) {
        if (target != null && canAttack(target)) doAttack(target);
        else spendConstant(TICK);
        return true;
    }

    @Override protected boolean doAttack(Char target) {
        int cell = target.pos;
        attack(target, 1f, 0f, 1f, DamageTag.PHYSICAL, DamageTag.RANGED);
        spend(attackDelay());
        if (sprite instanceof ReturnBlacksmithSprite.Turret) ((ReturnBlacksmithSprite.Turret) sprite).shoot(cell);
        else if (sprite != null) sprite.flash();
        return true;
    }

    @Override protected void onAttackResolved(Char victim, boolean hit, int damage, DamageTag... tags) {
        super.onAttackResolved(victim, hit, damage, tags);
        if (hit && victim != null && victim.isAlive()) {
            if (Random.Int(5) == 0) Buff.affect(victim, Burning.class).reignite(victim);
        }
    }

    @Override public void die(Object cause) {
        BlacksmithEncounter battle = encounter();
        super.die(cause);
        if (battle != null && battle.active()) for (BlacksmithBossMob mob : battle.participants()) {
            if (mob instanceof BSOmega) ((BSOmega)mob).updateFieldState();
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("turret_field_damage", fieldDamage);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        fieldDamage = bundle.getInt("turret_field_damage");
        // Old Terror saves retain FLEEING even though the buff is now rejected on restore.
        if (state == FLEEING && buff(Terror.class) == null && buff(Dread.class) == null) state = HUNTING;
    }
}
