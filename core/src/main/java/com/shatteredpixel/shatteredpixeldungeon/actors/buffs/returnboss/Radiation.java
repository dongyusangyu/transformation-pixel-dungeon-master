package com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.TimeStasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BSOmega;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BlacksmithBossMob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.BlacksmithRules;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.DarkGoldTurret;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.ExperimentalJumpingSpider;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.GnollChieftain;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.SonicBat;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndResurrect;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.HashSet;

/** The sole scheduler for radiation cycles, including an independently due collapse pulse. */
public class Radiation extends Buff {
    private static final float EPSILON = .0001f;
    private static final int[] THRESHOLDS = {11, 29, 55};
    private long encounterId;
    private int radiation;
    private int[] thresholdTurns = new int[3];
    private int[] symptoms = new int[3];
    private boolean collapseLatched;
    private boolean awaitingResurrection;
    private boolean deathRecorded;
    private float turnLeft = TICK;
    private float lastBurningDustTime = Float.NEGATIVE_INFINITY;
    private transient float lastTime;
    private transient boolean restored;

    {
        // Encounter state is neither cleansable nor a removable positive combat effect.
        type = buffType.NEUTRAL;
        revivePersists = true;
        actPriority = BUFF_PRIO - 1;
    }

    public long encounterId() { return encounterId; }
    public int level() { return radiation; }
    public boolean collapsed() { return collapseLatched; }
    public int symptomCount(int tier) { return symptoms[tier]; }
    public static int level(Char target) {
        Radiation r = target == null ? null : target.buff(Radiation.class);
        return r == null ? 0 : r.level();
    }

    public static int cleansingReduction(int value) {
        value = Math.max(0, Math.min(100, value));
        return 8 + (100 - value) / 4;
    }

    public void reduceFromCleansing() {
        synchronizeTimers();
        int current = radiation;
        radiation = Math.max(0, current - cleansingReduction(current));
        for (int tier = 0; tier < THRESHOLDS.length; tier++) {
            if (radiation < THRESHOLDS[tier]) thresholdTurns[tier] = 0;
        }
        // Keep both deadlines and the zero-valued scheduler for any latched collapse.
        scheduleNext();
    }

    /** Attacks and controller-owned dust enter here; this buff never adds dust itself. */
    public static Radiation expose(Char target, int amount) {
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        return encounter == null || !encounter.active() || encounter.cleaningUp()
                ? null : exposed(target, amount, encounter.encounterId);
    }

    public static void exposeToBurningDust(Char target, long encounterId) {
        Radiation r = exposed(target, 1, encounterId);
        if (r != null) {
            r.lastBurningDustTime = Actor.absoluteTime();
        }
    }

    /** Explicit encounter source; zero permits isolated, controller-free actor tests. */
    public static Radiation exposed(Char target, int amount, long encounterId) {
        if (target == null || amount <= 0 || !target.isAlive() || target.isImmune(Radiation.class)) return null;
        if (encounterId != 0 && !activeEncounter(encounterId)) return null;
        Radiation r = target.buff(Radiation.class);
        if (r != null && r.encounterId != encounterId) return null;
        if (r == null) {
            r = new Radiation();
            r.encounterId = encounterId;
            if (!r.attachTo(target)) return null;
        }
        r.synchronizeTimers();
        r.radiation = (int)Math.min(100L, (long)r.radiation + amount);
        if (r.radiation == 100 && !r.collapseLatched) {
            r.collapseLatched = true;
            GeneCollapse.apply(target, encounterId);
        }
        r.scheduleNext();
        return r;
    }

    private static boolean activeEncounter(long id) {
        BlacksmithEncounter encounter = BlacksmithEncounter.current();
        return encounter != null && encounter.encounterId == id
                && encounter.active() && !encounter.cleaningUp();
    }

    @Override public boolean attachTo(Char target) {
        if (!super.attachTo(target)) return false;
        lastTime = Actor.absoluteTime();
        if (!restored) scheduleNext();
        restored = false;
        return true;
    }

    @Override protected void onAdd() {
        lastTime = Actor.absoluteTime();
    }

    public static boolean timePaused(Char target) {
        return target != null && (target.buff(TimeStasis.class) != null
                || target.buff(TimekeepersHourglass.timeStasis.class) != null
                || target.buff(TimekeepersHourglass.timeFreeze.class) != null
                || target.buff(Swiftthistle.TimeBubble.class) != null);
    }

    /** Called before and after a time-stop buff changes, preserving fractional progress. */
    public static void onTimeStateChanged(Char target, Buff changed) {
        if (!(changed instanceof TimeStasis
                || changed instanceof TimekeepersHourglass.timeStasis
                || changed instanceof TimekeepersHourglass.timeFreeze
                || changed instanceof Swiftthistle.TimeBubble)) return;
        Radiation r = target.buff(Radiation.class);
        if (r != null) {
            r.synchronizeTimers();
            r.scheduleNext();
        }
    }

    private boolean paused() {
        return timePaused(target) || awaitingResurrection
                || target instanceof Hero && WndResurrect.instance != null;
    }

    void synchronizeTimers() {
        float now = Actor.absoluteTime();
        float elapsed = Math.max(0f, now - lastTime);
        lastTime = now;
        if (target == null || paused()) return;
        turnLeft = Math.max(0f, turnLeft - elapsed);
        GeneCollapse collapse = target.buff(GeneCollapse.class);
        if (collapse != null && collapse.encounterId() == encounterId) collapse.advance(elapsed);
    }

    private void scheduleNext() {
        if (target == null) return;
        float delay = turnLeft;
        GeneCollapse collapse = target.buff(GeneCollapse.class);
        if (collapse != null && collapse.encounterId() == encounterId) delay = Math.min(delay, collapse.remaining());
        if (paused()) delay = TICK;
        timeToNow();
        spendConstant(Math.max(0f, delay));
        // Actor.add supplies 'now' later for buffs attached before their owner is registered.
        if (Actor.findById(id()) != this) clearTime();
    }

    @Override public boolean act() {
        if (cooldown() > EPSILON) return true;
        if (target == null) return true;
        if (encounterId != 0 && !activeEncounter(encounterId)) {
            clearEncounter(target, encounterId);
            return true;
        }
        synchronizeTimers();
        if (paused()) { scheduleNext(); return true; }
        if (!target.isAlive()) { detach(); return true; }

        boolean fullTurn = turnLeft <= EPSILON;
        if (fullTurn) {
            // The controller already added dust, including to previously unexposed allies.
            int snapshot = radiation;
            for (int tier = 0; tier < THRESHOLDS.length; tier++) {
                if (snapshot < THRESHOLDS[tier]) {
                    thresholdTurns[tier] = 0;
                } else if (++thresholdTurns[tier] >= 5) {
                    thresholdTurns[tier] = 0;
                    symptoms[tier]++;
                    RadiationSymptoms.apply(target, tier, Random.Int(3), encounterId);
                }
            }
            if (!(target instanceof Hero) && snapshot > 0
                    && Random.Int(100) < deathChance(target, snapshot)) {
                // Normal death permits Holy and other legitimate revival interceptors.
                target.die(this);
                if (!target.isAlive() || target.buff(Radiation.class) != this) return true;
            }
        }

        GeneCollapse collapse = target.buff(GeneCollapse.class);
        if (collapse != null && collapse.encounterId() == encounterId) collapse.resolveDue();
        // Blessed revival or final death may have removed us during the life-loss call.
        if (target.buff(Radiation.class) != this) return true;
        if (paused()) { scheduleNext(); return true; }
        if (fullTurn) {
            // Burning may expire after dust acts but before this decay check.
            if ((target instanceof Hero || target.alignment != Char.Alignment.ALLY)
                    && target.buff(Burning.class) == null && lastBurningDustTime != Actor.absoluteTime()) {
                radiation = Math.max(0, radiation - 1);
            }
            // Threshold resets use the next cycle's snapshot, after that cycle's dust.
            turnLeft = TICK;
        }
        scheduleNext();
        return true;
    }

    public static int deathChance(Char target, int radiation) {
        if (radiation <= 0 || target instanceof Hero || target.isImmune(Radiation.class)) return 0;
        return Math.max(0, Math.min(100, 1 + Math.min(100, radiation) - resistance(target)));
    }

    private static int resistance(Char target) {
        return target.alignment == Char.Alignment.ALLY ? BlacksmithRules.allyResistance(target.HT) : 0;
    }

    public static int fleshChance(int radiation) {
        return radiation <= 0 ? 0 : (int)Math.min(100L, 20L + radiation);
    }

    /** Call only from the final-death notification, before buffs and occupancy are removed. */
    public static DeathSnapshot recordDeath(Char deceased, Object cause, BlacksmithEncounter encounter) {
        if (deceased == null || deceased instanceof Hero || encounter == null
                || !encounter.active() || encounter.cleaningUp() || deceased.isImmune(Radiation.class)) return null;
        Radiation r = deceased.buff(Radiation.class);
        if (r != null && (r.encounterId != encounter.encounterId || r.deathRecorded)) return null;
        int value = r == null ? 0 : r.radiation;
        int chance = value > 0 ? fleshChance(value) : killedByBoss(cause, encounter.encounterId)
                ? 20 - resistance(deceased) : 0;
        if (chance <= 0) return null;
        if (r != null) r.deathRecorded = true;
        DeathSnapshot result = new DeathSnapshot();
        result.encounterId = encounter.encounterId;
        result.deceasedId = deceased.id();
        result.cell = deceased.pos;
        result.radiation = value;
        result.spawnFlesh = Random.Int(100) < chance;
        return result;
    }

    private static boolean killedByBoss(Object cause, long encounterId) {
        if (cause instanceof GnollChieftain.SpellSource) {
            GnollChieftain.SpellSource spell = (GnollChieftain.SpellSource)cause;
            Actor caster = Actor.findById(spell.casterId);
            return spell.encounterId == encounterId && caster instanceof GnollChieftain
                    && ((GnollChieftain)caster).encounterId == encounterId;
        }
        // Ordinary summons and flesh share encounter ownership, but not this kill ability.
        return cause instanceof BlacksmithBossMob && ((BlacksmithBossMob)cause).encounterId == encounterId
                && (cause instanceof BSOmega || cause instanceof ExperimentalJumpingSpider
                || cause instanceof DarkGoldTurret || cause instanceof GnollChieftain || cause instanceof SonicBat);
    }

    /** The controller persists this together with its event sequence and combat-buff snapshots. */
    public static class DeathSnapshot implements Bundlable {
        public long encounterId;
        public int deceasedId, cell, radiation;
        public boolean spawnFlesh;
        @Override public void storeInBundle(Bundle b) {
            b.put("encounter_id", encounterId); b.put("deceased_id", deceasedId);
            b.put("cell", cell); b.put("radiation", radiation); b.put("spawn_flesh", spawnFlesh);
        }
        @Override public void restoreFromBundle(Bundle b) {
            encounterId = b.getLong("encounter_id"); deceasedId = b.getInt("deceased_id");
            cell = b.getInt("cell"); radiation = b.getInt("radiation"); spawnFlesh = b.getBoolean("spawn_flesh");
        }
    }

    public static void awaitingResurrection(Char target) {
        Radiation r = target.buff(Radiation.class);
        if (r != null) {
            r.synchronizeTimers();
            r.awaitingResurrection = true;
            r.scheduleNext();
        }
    }

    public static void onUnblessedResurrection(Char target) {
        clearResurrectionStates(target);
    }

    public static void onBlessedResurrection(Char target) {
        clearResurrectionStates(target);
    }

    private static void clearResurrectionStates(Char target) {
        if (target == null) return;
        // Success also clears orphaned encounter buffs from zero-radiation or legacy saves.
        for (Buff buff : target.buffs()) {
            if (buff instanceof Radiation || buff instanceof GeneCollapse
                    || buff instanceof MagicDisruption) buff.detach();
        }
    }

    public static void clearEncounter(Char target, long id) {
        if (target == null) return;
        for (Buff b : target.buffs()) {
            if (b instanceof Radiation && ((Radiation)b).encounterId == id
                    || b instanceof GeneCollapse && ((GeneCollapse)b).encounterId() == id
                    || b instanceof MagicDisruption && ((MagicDisruption)b).encounterId() == id) b.detach();
        }
    }

    public static void clearEncounter(long id) {
        HashSet<Char> targets = Actor.chars();
        if (Dungeon.hero != null) targets.add(Dungeon.hero);
        if (Dungeon.level != null) targets.addAll(Dungeon.level.mobs);
        for (Char target : targets) clearEncounter(target, id);
    }

    @Override public int icon() { return BuffIndicator.RADIATION; }
    @Override public String iconTextDisplay() { return Integer.toString(radiation); }
    @Override public void tintIcon(Image icon) {
        icon.hardlight(collapseLatched ? 0xCC2222 : radiation >= 55 ? 0xFF8800
                : radiation >= 29 ? 0xCCCC00 : radiation >= 11 ? 0x88BB00 : 0x55AA77);
    }
    @Override public String desc() {
        float next = Float.POSITIVE_INFINITY;
        for (int tier = 0; tier < THRESHOLDS.length; tier++) {
            if (radiation >= THRESHOLDS[tier]) next = Math.min(next, 5 - thresholdTurns[tier] - 1 + turnLeft);
        }
        return Messages.get(this, "desc", radiation, Float.isInfinite(next) ? "-" : dispTurns(Math.max(0, next)));
    }

    @Override public void storeInBundle(Bundle b) {
        synchronizeTimers();
        super.storeInBundle(b);
        b.put("time", Math.max(0f, cooldown()));
        b.put("encounter_id", encounterId); b.put("radiation", radiation);
        b.put("threshold_turns", thresholdTurns); b.put("symptoms", symptoms);
        b.put("collapse_latched", collapseLatched); b.put("turn_left", turnLeft);
        b.put("awaiting_resurrection", awaitingResurrection); b.put("death_recorded", deathRecorded);
        b.put("burning_dust_this_tick", lastBurningDustTime == Actor.absoluteTime());
    }

    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        encounterId = b.getLong("encounter_id"); radiation = Math.max(0, Math.min(100, b.getInt("radiation")));
        thresholdTurns = b.getIntArray("threshold_turns"); if (thresholdTurns.length != 3) thresholdTurns = new int[3];
        symptoms = b.getIntArray("symptoms"); if (symptoms.length != 3) symptoms = new int[3];
        collapseLatched = b.getBoolean("collapse_latched");
        turnLeft = b.contains("turn_left") ? Math.max(0, b.getFloat("turn_left")) : TICK;
        awaitingResurrection = b.getBoolean("awaiting_resurrection"); deathRecorded = b.getBoolean("death_recorded");
        lastBurningDustTime = b.getBoolean("burning_dust_this_tick") ? Actor.absoluteTime() : Float.NEGATIVE_INFINITY;
        lastTime = Actor.absoluteTime(); restored = true;
    }
}
