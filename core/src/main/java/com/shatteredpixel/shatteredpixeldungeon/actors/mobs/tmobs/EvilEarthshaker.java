package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicalSleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.PhantomMeat;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RipperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tmobs.EvilEarthshakerSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class EvilEarthshaker extends RipperDemon {
    private static final String LEAP_READY_AT = "earthshaker_leap_ready_at";
    private static final String WARNED_TARGET_ID = "earthshaker_warned_target_id";
    private static final String WARNED_DEPTH = "earthshaker_warned_depth";
    private static final String WARNED_BRANCH = "earthshaker_warned_branch";

    private float leapReadyAt;
    private int warnedTargetId = -1;
    private int warnedDepth, warnedBranch;
    private transient Level warningLevel;

    {
        spriteClass = EvilEarthshakerSprite.class;
        HP = HT = 150;
        defenseSkill = 20;
        EXP = 13;
        maxLvl = 30;
        baseSpeed = 2f;
        properties.remove(Property.UNDEAD);
    }

    @Override public float spawningWeight() { return 1; }
    @Override public int damageRoll() { return templateDamageRoll(20, 30); }
    @Override public int attackSkill(Char target) { return templateAccuracy(40); }
    @Override protected int baseArmorRoll() { return templateArmorRoll(0, 10); }

    @Override public float lootChance() { return 1f; }

    @Override public Item createLoot() {
        return Random.Float() < 0.05f ? new PhantomMeat() : new MysteryMeat();
    }

    @Override protected boolean attackIgnoresArmor(Char enemy) {
        return super.attackIgnoresArmor(enemy) || Random.Float() < 0.30f;
    }

    @Override protected boolean leapReady(Char target) {
        return Actor.absoluteTime() >= leapReadyAt && Dungeon.level.distance(pos, target.pos) >= 3
                && validLeapTarget(target) && !blocksLeap();
    }

    @Override protected int predictLeapTarget(Char target) {
        int previous = previousLeapTargetPosition(target);
        if (previous == target.pos || !Dungeon.level.insideMap(previous)) return target.pos;
        Ballistica motion = new Ballistica(previous, target.pos, Ballistica.WONT_STOP);
        int at = motion.path.indexOf(target.pos);
        return at >= 0 && at + 1 < motion.path.size() ? motion.path.get(at + 1) : target.pos;
    }

    @Override protected boolean canLeapTo(int cell) {
        return super.canLeapTo(cell) && canStandAfterLeap(cell, true);
    }

    @Override protected int resolveLeapLanding(int warnedCell) {
        return canLeapTo(warnedCell) ? warnedCell : -1;
    }

    @Override protected boolean canStandAfterLeap(int cell, boolean passableOnly) {
        return passableOnly && Dungeon.level.passable[cell] && !Dungeon.level.solid[cell]
                && (!Char.hasProp(this, Property.LARGE) || Dungeon.level.openSpace[cell]);
    }

    @Override protected float spendLeapWarning(Char target) {
        warnedTargetId = target.id();
        warningLevel = Dungeon.level;
        warnedDepth = Dungeon.depth;
        warnedBranch = Dungeon.branch;
        spendConstant(2 * TICK);
        return 2 * TICK;
    }

    @Override protected void onLeapExecution() {
        spendConstant(TICK);
    }

    @Override protected boolean canExecuteLeap() {
        return Dungeon.level == warningLevel && Dungeon.depth == warnedDepth && Dungeon.branch == warnedBranch
                && state == HUNTING && isAlive() && !blocksLeap() && validLeapTarget(Actor.findCharById(warnedTargetId));
    }

    private boolean validLeapTarget(Char target) {
        return target != null && target.isAlive() && alignment != target.alignment
                && Actor.isHostile(this, target) && !isCharmedBy(target);
    }

    private boolean blocksLeap() {
        return paralysed > 0 || rooted || buff(Feint.AfterImage.FeintConfusion.class) != null;
    }

    @Override public boolean add(Buff buff) {
        if (!super.add(buff)) return false;
        if (state != HUNTING || buff instanceof Roots || buff instanceof MagicalSleep
                || buff instanceof Feint.AfterImage.FeintConfusion
                || (pendingLeapCell() >= 0 && !validLeapTarget(Actor.findCharById(warnedTargetId)))) {
            cancelLeap();
        }
        return true;
    }

    @Override public void onActionBlockStateChanged() {
        if (paralysed > 0) cancelLeap();
    }

    @Override protected void onAdd() {
        super.onAdd();
        // Level restore happens before Dungeon.level points to the loaded map.
        if (pendingLeapCell() >= 0 && warningLevel == null
                && Dungeon.depth == warnedDepth && Dungeon.branch == warnedBranch) {
            warningLevel = Dungeon.level;
        }
        if (pendingLeapCell() >= 0 && (warningLevel != Dungeon.level || state != HUNTING || blocksLeap())) {
            cancelLeap();
        }
    }

    @Override protected void onRemove() {
        cancelLeapOnDeparture();
        super.onRemove();
    }

    public void cancelLeapOnDeparture() {
        cancelLeap();
        warnedTargetId = -1;
        warningLevel = null;
    }

    @Override protected boolean canFinishAnimatedLeap(int landing, int endPos) {
        return canExecuteLeap() && canLeapTo(landing)
                && canStandAfterLeap(endPos, true) && Actor.findChar(endPos) == null;
    }

    @Override protected void applyLeapHit(Char victim, boolean animate) {
        // The impact sets up a pit, not a claw hit or Ripper bleeding.
    }

    @Override protected void beforeOccupyingLeapCell() {
        leapReadyAt = Actor.absoluteTime() + Random.NormalIntRange(2, 4) * TICK;
        Buff.affectUnadjusted(this, Levitation.class, 15 * TICK);
    }

    @Override protected void afterOccupyingLeapCell(int landing) {
        Level level = Dungeon.level;
        if (Dungeon.hero != null && level == warningLevel
                && Dungeon.depth == warnedDepth && Dungeon.branch == warnedBranch) {
            PitfallTrap pit = new PitfallTrap();
            pit.set(landing);
            pit.activate(Messages.get(this, "collapse"));
        }
        warnedTargetId = -1;
        warningLevel = null;
    }

    public void restoreLeapPreparation() {
        // The level restores the single owned TargetedCell, and Actor restores its due time.
        int cell = pendingLeapCell();
        if (cell >= 0 && state == HUNTING && Dungeon.level.insideMap(cell) && sprite instanceof RipperSprite) {
            ((RipperSprite) sprite).leapPrep(cell);
        }
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(LEAP_READY_AT, leapReadyAt);
        bundle.put(WARNED_TARGET_ID, warnedTargetId);
        bundle.put(WARNED_DEPTH, warnedDepth);
        bundle.put(WARNED_BRANCH, warnedBranch);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        leapReadyAt = bundle.getFloat(LEAP_READY_AT);
        warnedTargetId = bundle.contains(WARNED_TARGET_ID) ? bundle.getInt(WARNED_TARGET_ID) : -1;
        warnedDepth = bundle.getInt(WARNED_DEPTH);
        warnedBranch = bundle.getInt(WARNED_BRANCH);
        warningLevel = null;
    }
}
