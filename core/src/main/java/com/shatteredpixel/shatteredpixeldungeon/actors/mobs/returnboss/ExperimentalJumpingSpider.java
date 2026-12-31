package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BlacksmithWebAnchor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Neurotoxin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.returnboss.ReturnBlacksmithSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class ExperimentalJumpingSpider extends ParticipantSupport {
    private static final float ESCAPE_HASTE_DURATION = 5f;
    final Leap leap = new Leap();
    float leapCooldown = 1f;
    private float retreatDelay = -1f;
    private final ArrayList<Integer> anchors = new ArrayList<>();
    private boolean warningsVisible;
    private boolean resolvingLeap;

    {
        role = BlacksmithEncounter.SPIDER;
        spriteClass = ReturnBlacksmithSprite.Spider.class;
        HP = HT = 500;
        damageCap = 75;
        defenseSkill = 20;
        properties.add(Property.BOSS_MINION);
        properties.add(Property.BOSS);
        resistances.add(Poison.class);
        immunities.add(Web.class);
    }

    @Override public int attackSkill(Char target) { return 50; }
    @Override public int damageRoll() { return Random.NormalIntRange(15, 30); }
    @Override public int drRoll() { return Random.NormalIntRange(5, 25); }
    @Override protected int attackRadiation() { return Random.IntRange(1, 3); }

    @Override protected boolean attackAlwaysHits(Char target, DamageTag... tags) {
        return resolvingLeap || super.attackAlwaysHits(target, tags);
    }

    @Override void advanceTimers(float elapsed, boolean blocked) {
        leapCooldown = Math.max(0f, leapCooldown - elapsed);
        leap.advance(elapsed, blocked);
        if (retreatDelay >= 0f) retreatDelay = Math.max(0f, retreatDelay - elapsed);
    }

    @Override protected boolean performSpecial(Char target) {
        pruneAnchors();
        restoreWarnings();
        if (leap.pending()) {
            if (leap.ready()) resolveLeap();
            spendConstant(leap.pending() ? Math.max(.01f, leap.remaining) : TICK);
            return true;
        }
        if (retreatDelay == 0f) {
            retreatDelay = -1f;
            ArrayList<Integer> legal = new ArrayList<>();
            for (int cell : anchors) if (cell != pos && canLand(cell) && clearLine(pos, cell)) legal.add(cell);
            GnollChieftain chief = chieftainAnchor();
            int besideChief = chief == null ? -1 : landingBeside(chief.pos);
            // Choose among anchors, not all their adjacent cells: the chief counts only once.
            if (besideChief >= 0) legal.add(besideChief);
            if (!rooted && !legal.isEmpty()) relocate(Random.element(legal));
            else if (target != null) getFurther(target.pos);
            animateSkill(16, target == null ? pos : target.pos);
            spendConstant(TICK);
            return true;
        }
        if (target == null) return false;
        if (!rooted && leapCooldown <= 0f && retreatDelay < 0f
                && Dungeon.level.distance(pos, target.pos) <= 8 && clearLine(pos, target.pos)) {
            rememberAnchor(pos);
            leap.begin(target.pos);
            leapCooldown = 9f;
            warning(leap.cell, "leap", 0xFF5533);
            animateSkill(12, leap.cell);
            spendConstant(TICK);
            return true;
        }
        if (retreatDelay < 0f) {
            int distance = Dungeon.level.distance(pos, target.pos);
            if (distance < 5 && !rooted && getFurther(target.pos)) {
                spend(1f / speed());
                if (sprite != null) sprite.place(pos);
                return true;
            }
            if (distance >= 3 && distance <= 5) {
                spendConstant(TICK);
                return true;
            }
        }
        return false;
    }

    void resolveLeap() {
        int center = leap.cell;
        leap.clear();
        TargetedCell.clear(this, "leap");
        if (rooted || !clearLine(pos, center)) return;
        int landing = landing(center, 8);
        if (landing < 0) return;
        relocate(landing);
        Char victim = enemy;
        if (hostileTo(victim) && !isCharmedBy(victim) && Dungeon.level.adjacent(pos, victim.pos)
                && clearLine(pos, victim.pos)) {
            boolean previous = resolvingLeap;
            resolvingLeap = true;
            try {
                attack(victim);
            } finally {
                resolvingLeap = previous;
            }
            if (sprite instanceof ReturnBlacksmithSprite) ((ReturnBlacksmithSprite)sprite).strike(victim.pos);
        }
        retreatDelay = 1f;
    }

    @Override protected void onAttackResolved(Char victim, boolean hit, int damage, DamageTag... tags) {
        super.onAttackResolved(victim, hit, damage, tags);
        if (hit && victim != null && victim.isAlive()) {
            Neurotoxin.apply(victim, 5f);
        }
    }

    @Override public void onActualDamage(int amount, Object source, DamageTag... tags) {
        if (directHit(amount, tags)) {
            if (leap.pending()) {
                leap.clear();
                TargetedCell.clear(this, "leap");
            }
            if (isAlive()) {
                onActionBlockStateChanged();
                pruneAnchors();
                // Finish the current attack before moving; multiple packets share one request.
                if (anchors.size() + (chieftainAnchor() == null ? 0 : 1) >= 2) retreatDelay = 0f;
                else Buff.prolong(this, Haste.class, ESCAPE_HASTE_DURATION);
            }
        }
        super.onActualDamage(amount, source, tags);
    }

    private GnollChieftain chieftainAnchor() {
        if (Dungeon.level == null) return null;
        BlacksmithEncounter battle = encounter();
        if (battle != null && !battle.active()) return null;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof GnollChieftain && mob.isAlive() && mob.alignment == alignment
                    && ((GnollChieftain)mob).encounterId == encounterId && combatCell(mob.pos)) {
                return (GnollChieftain)mob;
            }
        }
        return null;
    }

    private int landingBeside(int center) {
        ArrayList<Integer> legal = new ArrayList<>();
        int width = Dungeon.level.width();
        for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
            if (dx == 0 && dy == 0) continue;
            int cell = center + dx + dy * width;
            if (cell != pos && canLand(cell) && Dungeon.level.adjacent(center, cell)
                    && clearLine(pos, cell) && clearLine(center, cell)) legal.add(cell);
        }
        return legal.isEmpty() ? -1 : Random.element(legal);
    }

    @Override void relocate(int cell) {
        int origin = pos;
        move(cell, false);
        CharSprite visual = sprite;
        if (visual == null) return;
        visual.interruptMotion();
        if (visual.parent != null && isAlive()) {
            visual.place(origin);
            // Position and terrain effects are already settled; never wait for the visual callback.
            visual.jump(origin, pos, 4f, .2f, () -> {
                if (sprite == visual) visual.place(pos);
            });
        } else visual.place(pos);
    }

    public boolean rememberAnchor(int cell) {
        pruneAnchors();
        if (anchors.size() >= 3 || anchors.contains(cell)) return false;
        if (Dungeon.level != null && !BlacksmithWebAnchor.place(this, cell)) return false;
        anchors.add(cell);
        return true;
    }

    private void pruneAnchors() {
        if (Dungeon.level != null) anchors.removeIf(cell -> !BlacksmithWebAnchor.contains(this, cell));
    }

    /** Environment hooks remove only this spider's corresponding web anchor. */
    public void removeAnchor(int cell) {
        anchors.remove((Integer)cell);
        TargetedCell.clear(this, "anchors");
        warningsVisible = false;
    }

    public int[] anchorCells() {
        int[] cells = new int[anchors.size()];
        for (int i = 0; i < cells.length; i++) cells[i] = anchors.get(i);
        return cells;
    }

    boolean waitingToRetreat() { return retreatDelay >= 0f; }

    private void restoreWarnings() {
        if (warningsVisible || sprite == null || sprite.parent == null) return;
        if (leap.pending()) warning(leap.cell, "leap", 0xFF5533);
        warningsVisible = true;
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        leap.store(bundle);
        bundle.put("spider_leap_cd", leapCooldown);
        bundle.put("spider_retreat", retreatDelay);
        bundle.put("spider_anchors", anchorCells());
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        leap.restore(bundle);
        leapCooldown = bundle.contains("spider_leap_cd") ? bundle.getFloat("spider_leap_cd") : 1f;
        retreatDelay = bundle.contains("spider_retreat") ? bundle.getFloat("spider_retreat") : -1f;
        // Migrate the old local speed timer once; native Haste owns all new saves and timing.
        float legacyHaste = Math.min(ESCAPE_HASTE_DURATION, bundle.getFloat("spider_escape_haste"))
                - Math.max(0f, bundle.getFloat("participant_clock_age"));
        if (legacyHaste > 0f && buff(Haste.class) == null) Buff.prolong(this, Haste.class, legacyHaste);
        anchors.clear();
        if (bundle.contains("spider_anchors")) for (int cell : bundle.getIntArray("spider_anchors")) {
            if (anchors.size() < 3 && !anchors.contains(cell)) anchors.add(cell);
        }
        warningsVisible = false;
    }

    @Override public void die(Object cause) {
        retreatDelay = -1f;
        BlacksmithWebAnchor.clearOwner(this);
        anchors.clear();
        super.die(cause);
    }

    @Override public void destroy() {
        retreatDelay = -1f;
        BlacksmithWebAnchor.clearOwner(this);
        anchors.clear();
        super.destroy();
    }

    @Override protected void onRemove() {
        retreatDelay = -1f;
        BlacksmithWebAnchor.clearOwner(this);
        anchors.clear();
        super.onRemove();
    }
}
