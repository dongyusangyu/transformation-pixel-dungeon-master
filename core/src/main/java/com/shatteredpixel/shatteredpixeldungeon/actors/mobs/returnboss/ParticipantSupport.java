package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Feint;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** Local mechanics shared only by the six return-blacksmith participants. */
abstract class ParticipantSupport extends BlacksmithBossMob {
    private float previousTime = Float.NaN;
    private float restoredClockAge = Float.NaN;
    private boolean previouslyBlocked;
    private boolean previouslySonar;

    {
        EXP = 0;
        maxLvl = -2;
        lootChance = 0;
        viewDistance = 60;
        state = HUNTING;
        immunities.add(Sleep.class);
        immunities.add(AllyBuff.class);
    }

    protected float worldTime() {
        return Actor.absoluteTime();
    }

    @Override protected void onAdd() {
        // These fixed encounter stats must not receive ordinary ascension scaling.
        firstAdded = false;
        synchronizeClock();
        super.onAdd();
    }

    private void synchronizeClock() {
        if (!Float.isNaN(restoredClockAge)) {
            previousTime = worldTime() - restoredClockAge;
            restoredClockAge = Float.NaN;
        } else if (Float.isNaN(previousTime)) {
            previousTime = worldTime();
            previouslyBlocked = blocked();
        }
    }

    abstract void advanceTimers(float elapsed, boolean blocked);

    private void advanceClock(boolean blocked) {
        synchronizeClock();
        float now = worldTime();
        float elapsed = Math.max(0f, now - previousTime);
        previousTime = now;
        previouslyBlocked = blocked();
        advanceTimers(elapsed, blocked);
    }

    @Override public void onActionBlockStateChanged() {
        // Do not run encounter timers while buffs are being restored or removed after death.
        if (Actor.findById(id()) == this && isAlive()) advanceClock(previouslyBlocked);
    }

    protected boolean performSpecial(Char target) {
        return false;
    }

    static void reportHeroDeath(Class<? extends BlacksmithBossMob> cause) {
        // Doom also runs before an unblessed Ankh's resurrection choice.
        if (Dungeon.hero == null || Dungeon.hero.isAlive() || WndResurrect.instance != null) return;
        if (Dungeon.fail(cause)) {
            GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", Messages.get(cause, "name"))));
        }
    }

    protected boolean blocked() {
        return paralysed > 0 || buff(Frost.class) != null;
    }

    @Override protected boolean act() {
        if (Dungeon.level == null || !isAlive()) return true;
        boolean disabled = blocked();
        advanceClock(disabled || previouslyBlocked);
        if (!isAlive()) return true;
        updateMobPerception();
        if (disabled) {
            spendConstant(TICK);
            return true;
        }
        enemy = chooseEnemy();
        Char seen = enemy != null && enemy.isAlive() && canSeeTarget(enemy)
                && !isCharmedBy(enemy) ? enemy : null;
        boolean frightened = buff(Terror.class) != null || buff(Dread.class) != null;
        boolean confused = buff(Feint.AfterImage.FeintConfusion.class) != null;
        if (frightened || confused) {
            if (sprite != null) return super.act();
            enemySeen = seen != null;
            if (frightened) state = FLEEING;
            if (frightened && !confused) {
                if (seen != null) target = seen.pos;
                if (validCell(target) && getFurther(target)) {
                    spend(1f / speed());
                    return true;
                }
            }
            spend(TICK);
            return true;
        }
        if (performSpecial(seen)) return true;
        if (sprite != null) return super.act();
        // Mob.act's alert/lost icons require a sprite, but the logical fallback does not.
        if (seen != null) {
            target = seen.pos;
            enemySeen = true;
            state = HUNTING;
            if (canAttack(seen)) return doAttack(seen);
            if (getCloser(target)) {
                spend(1f / speed());
                return true;
            }
        } else {
            enemySeen = false;
        }
        spend(TICK);
        return true;
    }

    protected int attackRadiation() { return 0; }

    @Override public int attackProc(Char victim, int damage, DamageTag... tags) {
        // attackProc runs after evasion, but before damage can capture a death snapshot.
        if (victim != null && victim.isAlive()) radiation(victim, attackRadiation());
        return super.attackProc(victim, damage, tags);
    }

    @Override protected boolean doAttack(Char target) {
        // Animation callbacks may never arrive (offscreen, disabled or headless).
        attack(target);
        spend(attackDelay());
        if (sprite instanceof ReturnBlacksmithSprite) ((ReturnBlacksmithSprite)sprite).strike(target.pos);
        else if (sprite != null) sprite.flash();
        return true;
    }

    void animateSkill(int frame, int target) {
        if (sprite instanceof ReturnBlacksmithSprite) ((ReturnBlacksmithSprite)sprite).effect(frame, target);
        else if (sprite != null) sprite.flash();
    }

    @Override protected void updateMobPerception() {
        if (Dungeon.level == null) return;
        if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
            fieldOfView = new boolean[Dungeon.level.length()];
        }
        Dungeon.level.updateFieldOfView(this, fieldOfView);
        boolean sonar = hasSonar();
        if (previouslySonar && !sonar && enemy != null && !super.canSeeTarget(enemy)) {
            enemy = null;
            enemyID = -1;
            enemySeen = false;
            target = -1;
            state = WANDERING;
        }
        previouslySonar = sonar;
    }

    protected boolean hasSonar() {
        BlacksmithEncounter e = encounter();
        return alignment == Alignment.ENEMY && e != null && e.active()
                && (role == BlacksmithEncounter.MECH || role == BlacksmithEncounter.BAT
                || role == BlacksmithEncounter.TURRET)
                && (e.isRoleAlive(BlacksmithEncounter.BAT)
                || role == BlacksmithEncounter.MECH && e.phase() == BlacksmithEncounter.OVERLOAD);
    }

    @Override protected boolean canSeeTarget(Char target) {
        return !WarCommander.protects(target) && (super.canSeeTarget(target)
                || hasSonar() && hostileTo(target) && combatCell(target.pos));
    }

    protected boolean combatCell(int cell) {
        return validCell(cell) && (encounter() == null || encounter().arena() != null
                && encounter().arena().containsCombatCell(cell));
    }

    static boolean validCell(int cell) {
        return Dungeon.level != null && cell >= 0 && cell < Dungeon.level.length()
                && Dungeon.level.insideMap(cell);
    }

    static boolean clearLine(int from, int to) {
        if (!validCell(from) || !validCell(to)) return false;
        Ballistica line = new Ballistica(from, to, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
        if (line.collisionPos != to) return false;
        for (int cell : line.path) {
            if (cell == from) continue;
            if (Dungeon.level.solid[cell]) return false;
            if (cell == to) return true;
        }
        return from == to;
    }

    static boolean shotLine(int from, int to) {
        return clearLine(from, to) && new Ballistica(from, to, Ballistica.PROJECTILE).collisionPos == to;
    }

    boolean canLand(int cell) {
        if (!combatCell(cell) || Dungeon.level.solid[cell]) return false;
        if (!Dungeon.level.passable[cell] && !(flying && Dungeon.level.avoid[cell])) return false;
        if (hasProp(this, Property.LARGE) && !Dungeon.level.openSpace[cell]) return false;
        Char occupant = Actor.findChar(cell);
        return occupant == null || occupant == this;
    }

    int landing(int center, int range) {
        if (canLand(center) && clearLine(pos, center)
                && Dungeon.level.distance(pos, center) <= range) return center;
        int width = Dungeon.level.width();
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0) continue;
            int cell = center + dx + dy * width;
            if (canLand(cell) && Dungeon.level.adjacent(cell, center)
                    && Dungeon.level.distance(pos, cell) <= range
                    && clearLine(pos, cell) && clearLine(center, cell)) return cell;
        }
        return -1;
    }

    void relocate(int cell) {
        move(cell, false);
        if (sprite != null) sprite.place(pos);
    }

    @Override public void move(int cell, boolean travelling) {
        if (sprite != null) {
            super.move(cell, travelling);
        } else {
            pos = cell;
            Dungeon.level.occupyCell(this);
        }
    }

    ArrayList<Char> hostileTargets() {
        ArrayList<Char> result = new ArrayList<>();
        for (Char ch : Actor.chars()) {
            if (hostileTo(ch) && combatCell(ch.pos)) result.add(ch);
        }
        return result;
    }

    boolean hostileTo(Char target) {
        if (target == null || !target.isAlive() || !Actor.isHostile(this, target)
                || target.alignment == alignment || WarCommander.protects(target)) return false;
        return true;
    }

    void warning(int cell, String group, int color) {
        if (sprite != null && sprite.parent != null && combatCell(cell)) {
            sprite.parent.addToBack(new TargetedCell(cell, color, TICK).ownedBy(this, group));
        }
    }

    static boolean directHit(int loss, DamageTag... tags) {
        return loss > 0 && (DamageTag.of(tags).contains(DamageTag.MELEE)
                || DamageTag.of(tags).contains(DamageTag.RANGED));
    }

    static float fieldMultiplier(boolean active, boolean doubleLayer, DamageTag... tags) {
        if (!active) return 1f;
        if (DamageTag.of(tags).contains(DamageTag.RANGED)) return doubleLayer ? 0f : .3f;
        if (DamageTag.of(tags).contains(DamageTag.MELEE)) return doubleLayer ? .3f : .7f;
        return 1f;
    }

    static void knockBack(Char victim, int center, int source) {
        if (hasProp(victim, Property.IMMOVABLE)) return;
        int width = Dungeon.level.width();
        int origin = victim.pos == center ? source : center;
        int dx = Integer.signum(victim.pos % width - origin % width);
        int dy = Integer.signum(victim.pos / width - origin / width);
        if (dx == 0 && dy == 0) return;
        for (int i = 0; i < 2 && victim.isAlive(); i++) {
            int next = victim.pos + dx + dy * width;
            if (!validCell(next) || Dungeon.level.solid[next]) {
                Buff.affect(victim, Paralysis.class, 2f);
                break;
            }
            if (Actor.findChar(next) != null || hasProp(victim, Property.LARGE)
                    && !Dungeon.level.openSpace[next]) break;
            if (victim.sprite == null) {
                victim.pos = next;
                Dungeon.level.occupyCell(victim);
            } else {
                victim.move(next, false);
            }
            if (victim.sprite != null) victim.sprite.place(victim.pos);
        }
    }

    @Override public void destroy() {
        TargetedCell.clear(this);
        super.destroy();
    }

    @Override protected void onRemove() {
        TargetedCell.clear(this);
        super.onRemove();
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        // Store the age, not the absolute timestamp: Actor's clock is rebased on load.
        bundle.put("participant_clock_age", !Float.isNaN(restoredClockAge) ? restoredClockAge
                : Float.isNaN(previousTime) ? 0f : Math.max(0f, worldTime() - previousTime));
        bundle.put("participant_blocked", previouslyBlocked);
        bundle.put("participant_sonar", previouslySonar);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        restoredClockAge = Math.max(0f, bundle.getFloat("participant_clock_age"));
        previousTime = Float.NaN;
        previouslyBlocked = bundle.getBoolean("participant_blocked");
        previouslySonar = bundle.getBoolean("participant_sonar");
    }

    static final class Leap {
        int cell = -1;
        float remaining;

        boolean pending() { return cell >= 0; }
        boolean ready() { return pending() && remaining <= .0001f; }
        void begin(int target) { cell = target; remaining = 1f; }
        void advance(float elapsed, boolean blocked) {
            if (pending() && !blocked) remaining = Math.max(0f, remaining - elapsed);
        }
        void clear() { cell = -1; remaining = 0f; }
        void store(Bundle bundle) {
            bundle.put("leap_cell", cell);
            bundle.put("leap_remaining", remaining);
        }
        void restore(Bundle bundle) {
            cell = bundle.contains("leap_cell") ? bundle.getInt("leap_cell") : -1;
            remaining = bundle.getFloat("leap_remaining");
        }
    }
}
