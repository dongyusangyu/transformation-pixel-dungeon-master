package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.WarEyeSprite;

/** Stationary wave core; records earned victory before silent final removal. */
public class WarEye extends Mob {
    public WarEye() {
        spriteClass = WarEyeSprite.class;
        HP = HT = 200;
        EXP = 0;
        loot = null;
        lootChance = 0;
        firstAdded = false;
        state = PASSIVE;
        properties.add(Property.IMMOVABLE);
        properties.add(Property.BOSS);
    }

    /** Resolve from live level membership, including after restore but before Actor.init. */
    private WarBattleController source() {
        return isAlive() && isActive() ? identitySource() : null;
    }

    /** Lethal damage has already set HP to zero when die enters. */
    private WarBattleController identitySource() {
        if (Dungeon.level == null || Dungeon.level.mobs == null
                || !Dungeon.level.mobs.contains(this)) return null;
        WarOwned owned = buff(WarOwned.class);
        if (owned == null || owned.role() != WarOwned.Role.EYE) return null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (!(mob instanceof WarKnight)) continue;
            WarKnight owner = (WarKnight) mob;
            WarBattleController battle = owner.controller();
            if (battle != null && owned.belongsTo(battle.ownerId(), battle.encounterToken())
                    && owned.waveId() == battle.waveIndex() && battle.liveOwner() == owner) return battle;
        }
        return null;
    }

    public int reflectedShadowCount() {
        WarBattleController battle = source();
        return battle == null ? 0 : battle.livingShadowCount();
    }

    public int reductionPercent() {
        return WarBattleRules.eyeReductionPercent(reflectedShadowCount());
    }

    @Override public String description() {
        String description = super.description();
        WarBattleController battle = source();
        if (battle == null) return description;
        int count = battle.livingShadowCount();
        return description + "\n\n" + Messages.get(this, "status", count, WarBattleRules.eyeReductionPercent(count));
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        int count = reflectedShadowCount();
        float remaining = (100 - WarBattleRules.eyeReductionPercent(count)) / 100f;
        super.damage(Math.round(Math.max(0, damage) * remaining), source, tags);
    }

    @Override protected boolean act() {
        spend(TICK);
        return true;
    }

    @Override protected boolean canAttack(Char enemy) { return false; }
    @Override protected boolean doAttack(Char enemy) { return true; }
    @Override public void move(int step, boolean travelling) { }

    @Override public synchronized boolean add(Buff buff) {
        return !(buff instanceof AllyBuff) && super.add(buff);
    }

    @Override public void die(Object cause) {
        WarBattleController battle = identitySource();
        if (battle != null && battle.recordCoreVictory(this)) {
            Bestiary.setSeen(getClass());
            Bestiary.countEncounter(getClass());
        }
        destroyWithoutRewards();
    }

    @Override public void destroyWithoutRewards() {
        WarBattleController battle = identitySource();
        boolean wasObjective = battle != null && battle.phase() == WarBattleRules.Phase.COMMAND;
        super.destroyWithoutRewards();
        if (wasObjective) {
            Dungeon.observe();
            GameScene.updateFog(pos, 1);
        }
    }
}
