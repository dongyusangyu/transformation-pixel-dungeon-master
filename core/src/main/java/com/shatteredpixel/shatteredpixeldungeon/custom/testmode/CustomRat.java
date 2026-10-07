package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class CustomRat extends TestRat {

    private int damageMin = 1;
    private int damageMax = 4;
    private int armorMin;
    private int armorMax = 1;
    private int range = 1;
    private float configuredAttackDelay = 1f;

    {
        HT = HP = 8;
        baseSpeed = 1f;
        defenseSkill = 2;
        viewDistance = 8;
    }

    void configure(CustomRatSpawner.Settings settings) {
        HT = HP = settings.health;
        damageMin = settings.damageMin;
        damageMax = settings.damageMax;
        armorMin = settings.armorMin;
        armorMax = settings.armorMax;
        defenseSkill = settings.evasion;
        accuracy = settings.accuracy;
        range = settings.range;
        configuredAttackDelay = settings.attackDelay;
        baseSpeed = Math.max(0.0001f, settings.moveSpeed);
        viewDistance = settings.vision;
        maxLvl = settings.expLevel;
        EXP = settings.experience;
        lootChance = settings.dropChance;
        loot = settings.dropItemClass();
    }

    private int accuracy = 8;

    @Override
    public int damageRoll() {
        return Random.NormalIntRange(damageMin, damageMax);
    }

    @Override
    public int attackSkill(Char target) {
        return accuracy;
    }

    @Override
    public int drRoll() {
        return Random.NormalIntRange(armorMin, armorMax);
    }

    @Override
    public float attackDelay() {
        return Math.max(0.01f, configuredAttackDelay) * super.attackDelay();
    }

    int configuredRange() {
        return range;
    }

    int dropLevelFor(int heroLevel) {
        return Math.max(maxLvl, heroLevel);
    }

    @Override
    public void rollToDropLoot() {
        int experienceLevel = maxLvl;
        maxLvl = dropLevelFor(Dungeon.hero.lvl);
        try {
            super.rollToDropLoot();
        } finally {
            maxLvl = experienceLevel;
        }
    }

    @Override
    protected boolean canAttack(Char enemy) {
        if (super.canAttack(enemy)) return true;
        if (range <= 1 || Dungeon.level.distance(pos, enemy.pos) > range) return false;
        boolean[] passable = BArray.not(Dungeon.level.solid, null);
        for (Char ch : Actor.chars()) passable[ch.pos] = ch == this;
        PathFinder.buildDistanceMap(enemy.pos, passable, range);
        return PathFinder.distance[pos] <= range;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("custom_damage_min", damageMin);
        bundle.put("custom_damage_max", damageMax);
        bundle.put("custom_armor_min", armorMin);
        bundle.put("custom_armor_max", armorMax);
        bundle.put("custom_accuracy", accuracy);
        bundle.put("custom_evasion", defenseSkill);
        bundle.put("custom_vision", viewDistance);
        bundle.put("custom_range", range);
        bundle.put("custom_attack_delay", configuredAttackDelay);
        bundle.put("custom_move_speed", baseSpeed);
        bundle.put("custom_exp_level", maxLvl);
        bundle.put("custom_experience", EXP);
        bundle.put("custom_drop_chance", lootChance);
        if (loot instanceof Class<?>) bundle.put("custom_drop_item", ((Class<?>) loot).getName());
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        damageMin = bundle.getInt("custom_damage_min");
        damageMax = bundle.getInt("custom_damage_max");
        armorMin = bundle.getInt("custom_armor_min");
        armorMax = bundle.getInt("custom_armor_max");
        accuracy = bundle.getInt("custom_accuracy");
        defenseSkill = bundle.getInt("custom_evasion");
        viewDistance = bundle.getInt("custom_vision");
        range = bundle.getInt("custom_range");
        configuredAttackDelay = bundle.getFloat("custom_attack_delay");
        baseSpeed = bundle.getFloat("custom_move_speed");
        if (bundle.contains("custom_exp_level")) maxLvl = bundle.getInt("custom_exp_level");
        if (bundle.contains("custom_experience")) EXP = bundle.getInt("custom_experience");
        if (bundle.contains("custom_drop_chance")) lootChance = bundle.getFloat("custom_drop_chance");
        if (bundle.contains("custom_drop_item")) {
            try {
                loot = Class.forName(bundle.getString("custom_drop_item")).asSubclass(Item.class);
            } catch (ClassNotFoundException | ClassCastException exception) {
                loot = null;
            }
        }
    }
}
