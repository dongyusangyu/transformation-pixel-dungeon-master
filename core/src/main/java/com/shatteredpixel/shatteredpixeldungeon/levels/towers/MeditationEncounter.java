package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.MeditationHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.MeditationKarma;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedGnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedRipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.EnticedSpinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.MeditationBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.effects.MeditationGatherCue;
import com.shatteredpixel.shatteredpixeldungeon.effects.RetributionVajra;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

/** Runtime state owned by one stationary boss. Actor IDs bind saved guards and stacks to that fight. */
public final class MeditationEncounter {
    private static final int EXECUTION = 108;
    private static final int LIMIT = 50;
    private static final String WARNING = "meditation_spell";
    private static final String[] SPELLS = {"strike", "bind", "retribution", "collect"};
    private static final int WARNING_COLOR = 0xE98232;
    private static final float EPSILON = 0.001f;

    private final MeditationBoss owner;
    private int[] guardIds = new int[0];
    private int stillAlive;
    private boolean entered;
    private boolean cleared;
    private float nextWindow;
    private float nextSpell;
    private float nextHaste;
    private float meditationEnd = -1;
    private int pendingSpell = -1;
    private int pendingCell = -1;
    private float pendingAt;
    private float pausedAt = -1;
    private transient Char executing;
    private transient Char retributionTarget;

    public MeditationEncounter(MeditationBoss owner) { this.owner = owner; }
    public boolean entered() { return entered; }
    private boolean active() { return entered && !cleared; }
    public boolean hasLivingGuards() { return active() && stillAlive != 0; }
    public boolean meditating() { return active() && meditationEnd >= 0; }

    public void begin(Mob[] guards, float now) {
        if (entered) return;
        entered = true;
        nextWindow = now + Actor.TICK;
        nextSpell = nextHaste = now + 5f;
        guardIds = new int[guards.length];
        for (int i = 0; i < guards.length; i++) {
            Mob guard = guards[i];
            guardIds[i] = guard.id();
            GuardLease lease = Buff.affect(guard, GuardLease.class);
            lease.ownerId = owner.id();
            stillAlive |= 1 << i;
        }
    }

    public void beginStandalone() {
        Level level = Dungeon.level;
        if (level == null) return;
        ArrayList<Mob> guards = new ArrayList<>();
        for (Mob guard : new Mob[]{new EnticedGnollTrickster(), new EnticedRipperDemon(), new EnticedSpinner()}) {
            ArrayList<Integer> cells = new ArrayList<>();
            for (int cell = 0; cell < level.length(); cell++) {
                if (level.insideMap(cell) && level.passable[cell] && !level.solid[cell]
                        && !level.pit[cell] && level.traps.get(cell) == null
                        && cell != owner.pos && Actor.findChar(cell) == null
                        && level.distance(owner.pos, cell) <= 6) cells.add(cell);
            }
            if (cells.isEmpty()) break;
            guard.pos = Random.element(cells);
            guard.state = guard.WANDERING;
            GameScene.add(guard, Actor.TICK);
            guards.add(guard);
        }
        begin(guards.toArray(new Mob[0]), Actor.absoluteTime());
    }

    private static MeditationEncounter byId(int id) {
        if (id <= 0) return null;
        Actor actor = Actor.findById(id);
        if (actor instanceof MeditationBoss) {
            MeditationBoss boss = (MeditationBoss) actor;
            MeditationEncounter fight = boss.encounter();
            if (fight.active() && Dungeon.level != null && Dungeon.level.mobs.contains(boss)) return fight;
        }
        return null;
    }

    public static boolean activeOwner(int id) { return byId(id) != null; }

    private static MeditationEncounter of(Char target) {
        if (target instanceof MeditationBoss) {
            MeditationEncounter fight = ((MeditationBoss) target).encounter();
            return fight.active() ? fight : null;
        }
        MeditationKarma karma = target.buff(MeditationKarma.class);
        if (karma != null) {
            MeditationEncounter fight = byId(karma.ownerId());
            if (fight != null) return fight;
        }
        return forGuard(target);
    }

    private static MeditationEncounter forGuard(Char target) {
        if (!(target instanceof EnticedGnollTrickster || target instanceof EnticedRipperDemon
                || target instanceof EnticedSpinner)) return null;
        GuardLease lease = target.buff(GuardLease.class);
        MeditationEncounter fight = lease == null ? null : byId(lease.ownerId);
        return fight != null && fight.isLivingGuard(target) ? fight : null;
    }

    private boolean isLivingGuard(Char target) {
        int id = target.id();
        for (int i = 0; i < guardIds.length; i++) {
            if (guardIds[i] == id) return (stillAlive & 1 << i) != 0;
        }
        return false;
    }

    private Char guardAt(int index) {
        if ((stillAlive & 1 << index) == 0) return null;
        Actor candidate = Actor.findById(guardIds[index]);
        return candidate instanceof Mob && ((Mob) candidate).isAlive() ? (Mob) candidate : null;
    }

    private boolean bossSide(Char target) {
        return isLivingGuard(target) && target.alignment == owner.alignment;
    }

    private boolean inArena(Char target) {
        Level level = Dungeon.level;
        if (target == null || level == null || !level.insideMap(target.pos)) return false;
        if (owner.standaloneEncounter()) return true;
        if (!(level instanceof TowerBossLevel)) return false;
        TowerBossLayout.ArenaBounds bounds = TowerBossLayout.arenaBounds();
        int x = target.pos % level.width(), y = target.pos / level.width();
        return x >= bounds.left && x <= bounds.right && y >= bounds.top && y <= bounds.bottom;
    }

    private boolean eligible(Char target) {
        return active() && target != null && target.isAlive() && inArena(target)
                && (target == owner || isLivingGuard(target) || owner.isMeditationPlayerSideTarget(target));
    }

    private boolean accepts(Char target) {
        return eligible(target) && (target != owner || (!hasLivingGuards() && !meditating()));
    }

    public static boolean isGuard(Char target) { return forGuard(target) != null; }
    public static int guardOwnerId(Char target) {
        MeditationEncounter fight = forGuard(target);
        return fight == null ? -1 : fight.owner.id();
    }
    public static boolean preventMovement(Char target) { return target instanceof MeditationBoss; }

    public static boolean blocksDeath(Char target, Object cause) {
        MeditationEncounter fight = forGuard(target);
        if (fight == null && target instanceof MeditationBoss) {
            MeditationBoss boss = (MeditationBoss) target;
            fight = boss.encounter();
            if (!fight.hasLivingGuards() && !fight.meditating()) return false;
            boss.retainPhaseHealth();
            return true;
        }
        return fight != null && fight.executing != target;
    }

    public static boolean karmaExecution(Char target) {
        MeditationEncounter fight = forGuard(target);
        return fight != null && fight.executing == target;
    }

    public static boolean consumeFreeMove(Mob mob) {
        MeditationEncounter fight = forGuard(mob);
        if (fight == null || !fight.bossSide(mob)) return false;
        GreaterHaste haste = mob.buff(MeditationHaste.class);
        if (haste == null) haste = mob.buff(GreaterHaste.class); // Old saved fights.
        if (haste == null) return false;
        haste.spendMove();
        return true;
    }

    private int stacks(Char target) {
        MeditationKarma karma = target.buff(MeditationKarma.class);
        return karma == null || karma.ownerId() != owner.id() ? 0 : karma.stacks();
    }

    private float karmaFactor(Char target) {
        return 1f + (eligible(target) ? stacks(target) : 0) / 100f;
    }

    public float bossDamageFactor() {
        int protectors = 0;
        for (int i = 0; i < guardIds.length; i++) {
            Char guard = guardAt(i);
            if (guard != null && bossSide(guard)) protectors++;
        }
        return karmaFactor(owner) * (1f - protectors * 0.2f);
    }

    public static float previewDamage(Char target, float value) {
        if (target instanceof MeditationBoss) return value; // applied with its own cap.
        MeditationEncounter fight = of(target);
        if (fight == null) return value;
        float adjusted = value * fight.karmaFactor(target);
        if (!fight.bossSide(target)) return adjusted;
        GuardLease lease = target.buff(GuardLease.class);
        return Math.min(adjusted, Actor.absoluteTime() + EPSILON >= fight.nextWindow
                ? LIMIT : LIMIT - lease.used);
    }

    public static int modifyDamage(Char target, int value, Object source) {
        if (target instanceof MeditationBoss || value <= 0) return value;
        MeditationEncounter fight = of(target);
        if (fight == null) return value;
        float factor = fight.karmaFactor(target);
        if (fight.retributionTarget == target && source == fight.owner) {
            factor *= retributionFactor(fight.stacks(target));
        }
        int adjusted = Math.round(value * factor);
        if (!fight.bossSide(target)) return adjusted;
        fight.refreshWindows(Actor.absoluteTime());
        GuardLease lease = target.buff(GuardLease.class);
        int accepted = Math.min(adjusted, LIMIT - lease.used);
        lease.used += accepted;
        return accepted;
    }

    public static int limitHealthLoss(Char target, int loss) {
        return isGuard(target) ? Math.min(loss, Math.max(0, target.HP - 1)) : loss;
    }

    static int transferable(int stacks) { return Math.min(5, Math.max(0, stacks)); }
    static int spellAtRoll(int roll) { return roll < 30 ? 0 : roll < 60 ? 1 : roll < 80 ? 2 : 3; }
    static float retributionFactor(int stacks) { return 1f + stacks * 0.02f; }

    public static void onAttackHit(Char attacker, Char defender, DamageTag delivery) {
        if (attacker == defender) return;
        MeditationKarma source = attacker.buff(MeditationKarma.class);
        MeditationEncounter fight = source == null ? null : byId(source.ownerId());
        if (fight == null || !fight.eligible(attacker) || !fight.accepts(defender)) return;
        if (!fight.bossSide(attacker) && !(fight.owner.isMeditationPlayerSideTarget(attacker)
                && delivery == DamageTag.MELEE)) return;
        int amount = transferable(source.stacks());
        if (amount > 0 && fight.receive(defender, amount, attacker)) {
            source.setStacks(fight.owner.id(), source.stacks() - amount);
        }
    }

    boolean receive(Char target, int amount, Char source) {
        if (amount <= 0 || !accepts(target)) return false;
        MeditationKarma karma = Buff.affect(target, MeditationKarma.class);
        if (karma.target != target || (karma.stacks() != 0 && karma.ownerId() != owner.id())) return false;
        int total = stacks(target) + amount;
        karma.setStacks(owner.id(), total);
        if (total >= EXECUTION) execute(target, source);
        return true;
    }

    private void execute(Char target, Char source) {
        Char previous = executing;
        executing = target;
        boolean guard = isLivingGuard(target);
        target.HP = 0;
        try {
            target.dieFromCombat(MeditationKarma.class, source);
        } finally {
            executing = previous;
        }
        if (guard && (Actor.findById(target.id()) != target || !target.isAlive())) {
            for (int i = 0; i < guardIds.length; i++) {
                if (guardIds[i] == target.id()) stillAlive &= ~(1 << i);
            }
            if (!hasLivingGuards() && meditating()) endMeditation(false);
        }
        MeditationKarma karma = target.buff(MeditationKarma.class);
        if (karma != null && karma.ownerId() == owner.id()) karma.clearEncounter();
    }

    public void enterMeditation(float now) {
        if (!hasLivingGuards() || meditating()) return;
        meditationEnd = now + 30f;
        say("meditate");
        Char guard = select(livingGuards(false), true);
        if (guard != null) receive(guard, 30, owner);
    }

    private void endMeditation(boolean heal) {
        meditationEnd = -1;
        if (heal) owner.HP = Math.min(owner.HT, owner.HP + 250);
        say(heal ? "recover" : "interrupted");
    }

    private void refreshWindows(float now) {
        if (now + EPSILON < nextWindow) return;
        nextWindow += Math.max(1, 1 + (int) (now + EPSILON - nextWindow));
        for (int i = 0; i < guardIds.length; i++) {
            Char guard = guardAt(i);
            if (guard == null) continue;
            GuardLease lease = guard.buff(GuardLease.class);
            if (lease != null) lease.used = 0;
            if (bossSide(guard)) guard.HP = guard.HT;
        }
    }

    public void advance(float now) {
        if (!active() || pausedAt >= 0) return;
        refreshWindows(now);
        if (pendingSpell >= 0 && now + EPSILON >= pendingAt) land();
        if (!active()) return;
        if (meditating() && now + EPSILON >= meditationEnd) endMeditation(hasLivingGuards());
        if (now + EPSILON >= nextSpell) {
            nextSpell = nextPeriod(nextSpell, now);
            if (pendingSpell < 0) warn(now);
        }
        if (now + EPSILON >= nextHaste) {
            nextHaste = nextPeriod(nextHaste, now);
            ArrayList<Char> candidates = livingGuards(true);
            if (!candidates.isEmpty()) {
                Char recipient = Random.element(candidates);
                MeditationHaste haste = Buff.affect(recipient, MeditationHaste.class);
                if (haste.target == recipient) {
                    haste.set(3);
                    GreaterHaste legacy = recipient.buff(GreaterHaste.class);
                    if (legacy != null) legacy.detach();
                    if (visible(owner.pos) || visible(recipient.pos)) Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
                }
                if (visible(recipient.pos) && recipient.sprite != null) {
                    recipient.sprite.showStatus(0x8BE0FF, Messages.get(owner, "haste"));
                }
            }
        }
        updateWarning();
    }

    private static float nextPeriod(float deadline, float now) {
        return deadline + 5f * (1 + (int) (Math.max(0f, now + EPSILON - deadline) / 5f));
    }

    public float delay(float now) {
        if (!active()) return Actor.TICK;
        float deadline = Math.min(nextWindow, Math.min(nextSpell, nextHaste));
        if (pendingSpell >= 0) deadline = Math.min(deadline, pendingAt);
        if (meditating()) deadline = Math.min(deadline, meditationEnd);
        return Math.max(0.01f, deadline - now);
    }

    private ArrayList<Char> livingGuards(boolean friendly) {
        ArrayList<Char> result = new ArrayList<>();
        for (int i = 0; i < guardIds.length; i++) {
            Char guard = guardAt(i);
            if (eligible(guard) && (!friendly || bossSide(guard))) result.add(guard);
        }
        return result;
    }

    private ArrayList<Char> targets() {
        ArrayList<Char> result = new ArrayList<>();
        for (Char target : Actor.chars()) if (target != owner && eligible(target)) result.add(target);
        result.sort(Comparator.comparingInt(Char::id));
        return result;
    }

    private Char select(ArrayList<Char> candidates, boolean most) {
        if (candidates.isEmpty()) return null;
        ArrayList<Char> tied = new ArrayList<>();
        int wanted = stacks(candidates.get(0));
        for (Char target : candidates) {
            int layers = stacks(target);
            if (most ? layers > wanted : layers < wanted) {
                wanted = layers;
                tied.clear();
            }
            if (layers == wanted) tied.add(target);
        }
        return Random.element(tied);
    }

    private void warn(float now) {
        int spell = spellAtRoll(Random.Int(100));
        Char target = select(targets(), spell >= 2);
        if (target == null) return;
        pendingSpell = spell;
        pendingCell = target.pos;
        pendingAt = now + TowerBoss.protectedWarningDelay(Actor.TICK);
        if (visible(pendingCell)) say(SPELLS[spell]);
    }

    private void land() {
        int spell = pendingSpell;
        int cell = pendingCell;
        Char target = Actor.findChar(cell);
        pendingSpell = pendingCell = -1;
        TargetedCell.clear(owner, WARNING);
        boolean hit = target != owner && eligible(target);
        if (visible(owner.pos) || visible(cell)) {
            if (spell == 2) RetributionVajra.show(owner.pos, cell, hit ? target : null);
            else if (spell == 0 || spell == 1) RetributionVajra.showDirect(owner.pos, cell, hit);
        }
        if (!hit) return;
        if (spell == 3) {
            gather(target);
        } else {
            if (target.buff(MagicImmune.class) == null) {
                if (spell == 2) retributionTarget = target;
                try {
                    target.damage(spell == 2 ? 30 : 10, owner, DamageTag.MAGICAL);
                } finally {
                    retributionTarget = null;
                }
            }
            if (target.isAlive() && (Actor.findById(target.id()) == target)) {
                receive(target, spell == 2 ? 50 : 20, owner);
                if (spell == 1 && target.isAlive()) Buff.prolong(target, Roots.class, 3f);
            }
        }
    }

    private void gather(Char target) {
        if (!accepts(target)) return;
        MeditationKarma existing = target.buff(MeditationKarma.class);
        if (target.isImmune(MeditationKarma.class)
                || (existing != null && existing.ownerId() != owner.id())) return;
        if (visible(owner.pos) || visible(target.pos)) Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
        int sum = 0;
        for (Char donor : targets()) {
            if (donor == target) continue;
            int taken = Math.min(10, stacks(donor));
            if (taken > 0) {
                sum += taken;
                donor.buff(MeditationKarma.class).setStacks(owner.id(), stacks(donor) - taken);
                MeditationGatherCue.show(owner, donor, false);
            }
        }
        receive(target, sum, owner);
        if (target.isAlive()) {
            Buff.prolong(target, Slow.class, 3f);
            MeditationGatherCue.show(owner, target, true);
        }
    }

    private boolean visible(int cell) {
        Level level = Dungeon.level;
        return Dungeon.hero != null && (Dungeon.hero.pos == cell || (level != null
                && level.heroFOV != null && cell >= 0 && cell < level.heroFOV.length && level.heroFOV[cell]));
    }

    public void updateWarning() {
        int cell = pendingCell;
        if (!active() || pausedAt >= 0 || pendingSpell < 0 || cell < 0) return;
        boolean shown = visible(cell);
        for (TargetedCell mark : TargetedCell.all()) {
            if (mark.belongsTo(owner, WARNING)) {
                mark.warningStyle(Icons.TARGET, WARNING_COLOR);
                mark.visible = shown;
                return;
            }
        }
        if (!shown) return;
        GameScene.targetedCell(owner, WARNING, cell,
                WARNING_COLOR, Math.max(Actor.TICK, pendingAt - Actor.absoluteTime()));
    }

    private void say(String key) {
        if (owner.sprite != null) owner.yell(Messages.get(owner, key));
    }

    public void pause(float now) {
        if (!active() || pausedAt >= 0) return;
        pausedAt = now;
        TargetedCell.clear(owner, WARNING);
    }

    public void resume(float now) {
        if (!active() || pausedAt < 0) return;
        float duration = Math.max(0, now - pausedAt);
        nextWindow += duration;
        nextSpell += duration;
        nextHaste += duration;
        if (pendingSpell >= 0) pendingAt += duration;
        if (meditationEnd >= 0) meditationEnd += duration;
        pausedAt = -1;
    }

    public void clear() {
        if (!active()) return;
        cleared = true;
        TargetedCell.clear(owner, WARNING);
        pendingSpell = pendingCell = -1;
        meditationEnd = -1;
        HashSet<Char> participants = new HashSet<>(Actor.chars());
        if (Dungeon.level != null) {
            participants.addAll(Dungeon.level.mobs);
            Web web = (Web) Dungeon.level.blobs.get(Web.class);
            if (web != null) web.clearMeditationWebs(owner.id());
        }
        if (Dungeon.hero != null) participants.add(Dungeon.hero);
        for (Char target : participants) {
            MeditationKarma karma = target.buff(MeditationKarma.class);
            if (karma != null && karma.ownerId() == owner.id()) karma.clearEncounter();
            GuardLease lease = target.buff(GuardLease.class);
            if (lease != null && lease.ownerId == owner.id()) {
                Buff.detach(target, GreaterHaste.class);
                lease.detach();
                if (target.isAlive() && target instanceof Mob) ((Mob) target).destroyWithoutRewards();
            }
        }
        stillAlive = 0;
    }

    public void store(Bundle bundle) {
        bundle.put("meditation_entered", entered);
        bundle.put("meditation_cleared", cleared);
        bundle.put("meditation_guards", guardIds);
        bundle.put("meditation_alive", stillAlive);
        bundle.put("meditation_window", nextWindow);
        bundle.put("meditation_spell", nextSpell);
        bundle.put("meditation_haste", nextHaste);
        bundle.put("meditation_end", meditationEnd);
        bundle.put("meditation_pending_spell", pendingSpell);
        bundle.put("meditation_pending_cell", pendingCell);
        bundle.put("meditation_pending_at", pendingAt);
        bundle.put("meditation_paused_at", pausedAt >= 0 ? pausedAt : Actor.absoluteTime());
    }

    public void restore(Bundle bundle) {
        entered = bundle.getBoolean("meditation_entered");
        if (!entered) return;
        cleared = bundle.getBoolean("meditation_cleared");
        guardIds = bundle.getIntArray("meditation_guards");
        stillAlive = bundle.getInt("meditation_alive");
        nextWindow = bundle.getFloat("meditation_window");
        nextSpell = bundle.getFloat("meditation_spell");
        nextHaste = bundle.getFloat("meditation_haste");
        meditationEnd = bundle.getFloat("meditation_end");
        pendingSpell = bundle.getInt("meditation_pending_spell");
        pendingCell = bundle.getInt("meditation_pending_cell");
        pendingAt = bundle.getFloat("meditation_pending_at");
        pausedAt = bundle.contains("meditation_paused_at") ? bundle.getFloat("meditation_paused_at") : -1;
    }

    public static class GuardLease extends Buff implements TowerBoss.InternalState {
        private int ownerId;
        private int used;
        {
            revivePersists = true;
            immunities.add(Charm.class);
            immunities.add(Corruption.class);
        }

        @Override public void storeInBundle(Bundle bundle) {
            super.storeInBundle(bundle);
            bundle.put("owner", ownerId);
            bundle.put("used", used);
        }

        @Override public void restoreFromBundle(Bundle bundle) {
            super.restoreFromBundle(bundle);
            ownerId = bundle.getInt("owner");
            used = bundle.getInt("used");
        }
    }
}
