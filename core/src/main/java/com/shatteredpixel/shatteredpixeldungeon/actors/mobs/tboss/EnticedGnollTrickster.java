package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Random;

public class EnticedGnollTrickster extends GnollTrickster {
    private boolean attackStarted;
    private boolean dartLanded;

    public EnticedGnollTrickster() {
        HP = HT = 200;
        defenseSkill = 30;
        baseSpeed = 2f;
        viewDistance = 8;
        EXP = 0;
        maxLvl = -2;
        loot = null;
        lootChance = 0f;
        properties.add(Property.BOSS_MINION);
        properties.add(Property.UNSLEEP);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(10, 20); }
    @Override public int drRoll() { return 0; }
    @Override public int attackSkill(Char target) { return 50; }

    @Override
    protected boolean act() {
        attackStarted = false;
        boolean complete = super.act();
        if (!attackStarted) resetDartCombo();
        return complete;
    }

    @Override
    protected boolean doAttack(Char enemy) {
        // Visible attacks return before the dart animation completes.
        attackStarted = true;
        return super.doAttack(enemy);
    }

    @Override
    public boolean attack(Char enemy, float damageMultiplier, float damageBonus,
                          float accuracyMultiplier, DamageTag... damageTags) {
        dartLanded = false;
        boolean hit = super.attack(enemy, damageMultiplier, damageBonus, accuracyMultiplier, damageTags);
        // Some defenses intercept a hit before attackProc, so the return value alone isn't enough.
        if (!dartLanded) resetDartCombo();
        return hit;
    }

    @Override
    protected void applyDartEffect(Char enemy, int level) {
        dartLanded = true;
        if (level > 6 && enemy.buff(Burning.class) == null) {
            Buff.affect(enemy, Burning.class).reignite(enemy, 8f);
        } else if (level > 2) {
            Buff.affect(enemy, Poison.class).set(level - 2);
        }
    }

    @Override protected boolean countsForGhostQuest() { return false; }
    @Override public Item createLoot() { return null; }
    @Override public void rollToDropLoot() { }
}
