package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BlacksmithSteam;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithArena;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class BSOmega extends ParticipantSupport implements Hero.Doom {
    final Leap leap = new Leap();
    float leapCooldown = 12f;
    private float ventCooldown = 10f;
    private boolean overload;
    private int fieldDamage;
    private boolean fieldBroken;
    private boolean warningsVisible;
    private boolean resolvingSlam;
    private boolean receivingDamage;
    private boolean resetFieldDuringDamage;

    {
        role = BlacksmithEncounter.MECH;
        spriteClass = ReturnBlacksmithSprite.Mech.class;
        HP = HT = 1500;
        damageCap = 150;
        defenseSkill = 25;
        flying = true;
        properties.add(Property.INORGANIC);
        properties.add(Property.LARGE);
        properties.add(Property.FIERY);
        properties.add(Property.BOSS);
        properties.add(Property.IMMOVABLE);
    }

    @Override public int damageRoll() { return Random.NormalIntRange(25, 50); }
    @Override public int attackSkill(Char target) { return 50; }
    @Override public int drRoll() { return Random.NormalIntRange(15, 30); }

    @Override protected boolean attackAlwaysHits(Char target, DamageTag... tags) {
        return resolvingSlam || super.attackAlwaysHits(target, tags);
    }

    @Override public boolean isImmune(Class effect) {
        return overload && Frost.class.isAssignableFrom(effect) || super.isImmune(effect);
    }

    @Override protected void onAdd() {
        super.onAdd();
        // Frost.detach() needs the bound floor, which is absent during bundle restoration.
        if (overload) Buff.detach(this, Frost.class);
    }

    @Override protected int attackRadiation() {
        if (resolvingSlam) return overload ? Random.IntRange(4, 8) : Random.IntRange(2, 4);
        return overload ? Random.IntRange(6, 12) : Random.IntRange(3, 6);
    }

    public boolean overloaded() { return overload; }
    public int fieldDamage() { return fieldDamage; }

    @Override public void onDeath() {
        reportHeroDeath(BSOmega.class);
    }

    /** Idempotent transition on the same actor, including the lethal P2 damage path. */
    public void enterOverload() {
        if (overload) return;
        overload = true;
        Buff.detach(this, Frost.class);
        HP = Math.max(HP, 1000);
        HT = 1500;
        baseSpeed = 2f;
        fieldDamage = 0;
        fieldBroken = false;
        if (receivingDamage) resetFieldDuringDamage = true;
        leapCooldown = 12f;
        ventCooldown = 10f;
        leap.clear();
        TargetedCell.clear(this, "slam");
        warningsVisible = false;
        if (sprite instanceof ReturnBlacksmithSprite.Mech) {
            ReturnBlacksmithSprite.Mech mech = (ReturnBlacksmithSprite.Mech) sprite;
            mech.setOverloaded(true);
            mech.showForceField(true);
        }
    }

    private boolean doubleLayer() {
        return !overload && encounter() != null
                && encounter().isRoleAlive(BlacksmithEncounter.TURRET);
    }

    private boolean fieldActive(boolean doubleLayer) {
        return !fieldBroken && fieldDamage < (doubleLayer ? 600 : 300);
    }

    public boolean hasActiveForceField() { return fieldActive(doubleLayer()); }

    @Override protected float forceFieldMultiplier(DamageTag... tags) {
        boolean powered = doubleLayer();
        return fieldMultiplier(fieldActive(powered), powered, tags);
    }

    @Override public String description() {
        String description = super.description();
        if (Dungeon.level == null || Dungeon.level.mobs == null || !Dungeon.level.mobs.contains(this)) return description;
        description += "\n\n" + Messages.get(this, fieldActive(doubleLayer()) ? "desc_field" : "desc_field_broken");
        return overload ? description + "\n\n" + Messages.get(this, "desc_supercharged") : description;
    }

    @Override public void onActualDamage(int amount, Object source, DamageTag... tags) {
        if (!fieldBroken && !resetFieldDuringDamage) {
            fieldDamage += Math.max(0, amount);
            updateFieldState();
        }
        if (!overload && leap.pending() && directHit(amount, tags)) {
            leap.clear();
            TargetedCell.clear(this, "slam");
            warningsVisible = false;
        }
        super.onActualDamage(amount, source, tags);
    }

    void updateFieldState() {
        if (!fieldBroken && !fieldActive(doubleLayer())) {
            fieldBroken = true;
            if (sprite instanceof ReturnBlacksmithSprite.Mech)
                ((ReturnBlacksmithSprite.Mech) sprite).showForceField(false);
            GLog.p(Messages.get(this, "field_broken"));
        }
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        boolean previous = receivingDamage;
        receivingDamage = true;
        try {
            super.damage(damage, source, tags);
        } finally {
            receivingDamage = previous;
            if (!receivingDamage) resetFieldDuringDamage = false;
        }
    }

    @Override public void die(Object cause) {
        if (!overload && encounter() != null && encounter().active()) {
            encounter().onMechHealthChanged();
            if (HP > 0) return;
        }
        leap.clear();
        TargetedCell.clear(this);
        BlacksmithSteam.clearOwner(this);
        super.die(cause);
    }

    @Override public void destroy() {
        BlacksmithSteam.clearOwner(this);
        super.destroy();
    }

    @Override protected void onRemove() {
        BlacksmithSteam.clearOwner(this);
        super.onRemove();
    }

    @Override protected boolean canAttack(Char target) {
        return target != null && Dungeon.level.distance(pos, target.pos) <= 2
                && clearLine(pos, target.pos);
    }

    @Override protected boolean getCloser(int target) {
        if (!combatCell(pos) || !combatCell(target) || blocked()) return false;
        if (super.getCloser(target)) return true;
        if (state != HUNTING || rooted || target == pos || Dungeon.level.adjacent(pos, target)) return false;

        int next = closerStep(target, true);
        if (next == pos) return false;
        boolean changed = false;
        for (int offset : PathFinder.NEIGHBOURS9) {
            int cell = pos + offset;
            if (!canBreakWall(cell)) continue;
            Level.set(cell, Terrain.EMPTY_DECO);
            GameScene.updateMap(cell);
            changed = true;
        }
        if (!changed) return false;
        path = null;
        Dungeon.level.cleanWalls();
        Dungeon.observe();
        // Like DM-300, clearing a blocked route costs time in addition to moving.
        spend(3f);
        next = closerStep(target, false);
        if (next != pos) move(next);
        if (sprite != null && sprite.parent != null) {
            Sample.INSTANCE.play(Assets.Sounds.ROCKS);
            if (Camera.main != null) PixelScene.shake(5f, 1f);
        }
        return true;
    }

    private int closerStep(int target, boolean beforeBreaking) {
        int best = pos;
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = pos + offset;
            if (!combatCell(cell) || Actor.findChar(cell) != null
                    || Dungeon.level.trueDistance(cell, target) >= Dungeon.level.trueDistance(best, target)) continue;
            if (canLand(cell) || beforeBreaking && (canBreakWall(cell)
                    || !Dungeon.level.solid[cell] && Dungeon.level.passable[cell])) best = cell;
        }
        return best;
    }

    private boolean canBreakWall(int cell) {
        if (!validCell(cell)) return false;
        int terrain = Dungeon.level.map[cell];
        if (terrain != Terrain.WALL && terrain != Terrain.WALL_DECO) return false;
        BlacksmithArena arena = Dungeon.level instanceof BlacksmithArena ? (BlacksmithArena)Dungeon.level : null;
        // Keep the arena perimeter and gate flanks intact on both floor-15 layouts.
        for (int offset : PathFinder.NEIGHBOURS9) {
            int neighbor = cell + offset;
            if (!validCell(neighbor) || arena != null && !arena.containsCombatCell(neighbor)) return false;
        }
        if (arena != null) for (int gate : arena.returnGateCells()) {
            if (Dungeon.level.distance(cell, gate) <= 2) return false;
        }
        if (Dungeon.level.transitions != null) for (LevelTransition transition : Dungeon.level.transitions) {
            if (transition.inside(Dungeon.level, cell)) return false;
        }
        return true;
    }

    @Override void advanceTimers(float elapsed, boolean blocked) {
        updateFieldState();
        leapCooldown = Math.max(0f, leapCooldown - elapsed);
        ventCooldown = Math.max(0f, ventCooldown - elapsed);
        leap.advance(elapsed, blocked);
    }

    @Override protected boolean performSpecial(Char target) {
        if (sprite instanceof ReturnBlacksmithSprite.Mech) ((ReturnBlacksmithSprite.Mech)sprite).setOverloaded(overload);
        if (leap.pending()) {
            showSlamWarning();
            if (leap.ready()) resolveSlam();
            spendConstant(leap.pending() ? Math.max(.01f, leap.remaining) : TICK);
            return true;
        }
        if (target == null) return false;
        if (!rooted && leapCooldown <= 0f && combatCell(target.pos)
                && Dungeon.level.distance(pos, target.pos) <= 8 && clearLine(pos, target.pos)) {
            leap.begin(target.pos);
            leapCooldown = 12f;
            showSlamWarning();
            animateSkill(12, target.pos);
            spendConstant(TICK);
            return true;
        }
        if (overload && ventCooldown <= 0f && clearLine(pos, target.pos)) {
            ventCooldown = 10f;
            vent(target.pos);
            animateSkill(16, target.pos);
            spendConstant(TICK);
            return true;
        }
        return false;
    }

    private void showSlamWarning() {
        if (warningsVisible || sprite == null || sprite.parent == null) return;
        int width = Dungeon.level.width();
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            int cell = leap.cell + dx + dy * width;
            if (validCell(cell) && Dungeon.level.distance(cell, leap.cell) <= 1) {
                warning(cell, "slam", 0xFF5533);
            }
        }
        warningsVisible = true;
    }

    void resolveSlam() {
        int center = leap.cell;
        leap.clear();
        TargetedCell.clear(this, "slam");
        warningsVisible = false;
        if (rooted || !clearLine(pos, center)) return;
        int landing = landing(center, 8);
        if (landing < 0) return;
        int source = pos;
        ArrayList<Char> victims = hostileTargets();
        relocate(landing);
        boolean previous = resolvingSlam;
        resolvingSlam = true;
        try {
            for (Char victim : victims) {
                if (!victim.isAlive() || Dungeon.level.distance(victim.pos, center) > 1
                        || !clearLine(center, victim.pos)) continue;
                int before = victim.pos;
                boolean hit = attack(victim);
                if (hit && victim.isAlive() && before == victim.pos) knockBack(victim, center, source);
            }
        } finally {
            resolvingSlam = previous;
        }
    }

    @Override protected void onAttackResolved(Char victim, boolean hit, int damage, DamageTag... tags) {
        super.onAttackResolved(victim, hit, damage, tags);
        if (!hit || victim == null || !victim.isAlive()) return;
        if (!resolvingSlam && overload) {
            victim.damage(Random.NormalIntRange(5, 15), this,
                    DamageTag.MAGICAL, DamageTag.FIRE, DamageTag.MELEE);
            if (victim.isAlive()) Buff.affect(victim, Burning.class).reignite(victim);
        }
    }

    private void vent(int facingCell) {
        int width = Dungeon.level.width();
        int facingX = facingCell % width - pos % width;
        int facingY = facingCell / width - pos / width;
        ArrayList<Integer> cone = new ArrayList<>();
        for (int cell = 0; cell < Dungeon.level.length(); cell++) {
            if (inVentCone(pos, cell, width, facingX, facingY) && clearLine(pos, cell)) cone.add(cell);
        }
        int[] cells = new int[cone.size()];
        for (int i = 0; i < cells.length; i++) cells[i] = cone.get(i);
        // Snapshot before cleansing: a negative effect can change targeting or movement.
        for (Buff buff : buffs()) if (buff.type == Buff.buffType.NEGATIVE) buff.detach();
        BlacksmithSteam.place(this, cells, 2f);
        Sample.INSTANCE.play(Assets.Sounds.GAS);
        GLog.w(Messages.get(this, "vent"));
        for (Char victim : hostileTargets()) {
            if (!cone.contains(victim.pos)) continue;
            radiation(victim, Random.IntRange(3, 6));
            victim.damage(Random.NormalIntRange(5, 15), this,
                    DamageTag.MAGICAL, DamageTag.FIRE, DamageTag.RANGED);
            if (victim.isAlive()) {
                Buff.affect(victim, Burning.class).reignite(victim);
            }
        }
    }

    static boolean inVentCone(int source, int cell, int width, int facingX, int facingY) {
        int dx = cell % width - source % width;
        int dy = cell / width - source / width;
        if (dx * dx + dy * dy > 16 || dx == 0 && dy == 0) return false;
        int dot = dx * facingX + dy * facingY;
        return dot > 0 && 2L * dot * dot >= (long)(dx * dx + dy * dy)
                * (facingX * facingX + facingY * facingY);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        leap.store(bundle);
        bundle.put("omega_overload", overload);
        bundle.put("omega_leap_cd", leapCooldown);
        bundle.put("omega_vent_cd", ventCooldown);
        bundle.put("omega_field_damage", fieldDamage);
        bundle.put("omega_field_broken", fieldBroken);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        leap.restore(bundle);
        overload = bundle.getBoolean("omega_overload");
        leapCooldown = bundle.contains("omega_leap_cd") ? bundle.getFloat("omega_leap_cd") : 12f;
        ventCooldown = bundle.contains("omega_vent_cd") ? bundle.getFloat("omega_vent_cd") : 10f;
        fieldDamage = bundle.getInt("omega_field_damage");
        fieldBroken = bundle.getBoolean("omega_field_broken");
        resolvingSlam = false;
        baseSpeed = overload ? 2f : 1f;
        warningsVisible = false;
    }
}
