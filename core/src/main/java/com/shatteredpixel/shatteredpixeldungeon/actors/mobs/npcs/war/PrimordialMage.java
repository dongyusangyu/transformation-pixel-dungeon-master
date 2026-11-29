package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfTransfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding.Ward;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleController;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.Phase;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarSpellAdapter.CastSpec;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarSpellAdapter.CastSpec.Intent;
import static com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.Slot.WAND;

public class PrimordialMage extends PrimordialHero {
    private static final int WARD_CAST_LIMIT = 20, ALLY_HEAL_LIMIT = 5, WARD_ENERGY = 6;
    private static final int WARD_SAFE_RANGE = 5, WARD_PLACEMENT_RADIUS = 6;
    private int wardCasts, allyHeals;
    private int growthLevel = -1;
    private long actionSequence;
    private final Map<String, Wand.EffectState> defaultStates = new LinkedHashMap<>();
    private final Map<Long, Wand.EffectState> loanStates = new LinkedHashMap<>();
    private CastSpec pending;
    private transient Wand.CastHandle handle;
    private transient boolean launching, awaiting;

    public static class CastCooldown extends FlavourBuff { }
    public static class InjuryLock extends FlavourBuff { }

    public PrimordialMage() { super(HeroClass.MAGE); }

    @Override public int damageRoll() { return Random.NormalIntRange(10, 30); }

    @Override protected void onFirstDeployment() {
        growthLevel = Dungeon.hero == null ? 0 : Math.max(0, Dungeon.hero.lvl);
    }

    @Override public boolean attack(Char target, float multiplier, float bonus, float accuracy, DamageTag... tags) {
        return canCommitAgainst(target) && super.attack(target, multiplier, bonus, accuracy, tags);
    }

    private boolean spellReady() {
        return (pending == null || !pending.active())
                && buff(CastCooldown.class) == null && buff(InjuryLock.class) == null
                && state != SLEEPING && state != FLEEING && paralysed == 0;
    }

    private Wand heldWand() {
        Item item = heldEquipment(WAND);
        return item instanceof Wand ? (Wand) item : null;
    }

    private static int castingLevel(Wand loan) {
        // Wand.level may normalize its own infusion flag; never do that on custody.
        return loan == null ? 3 : ((Wand) loan.duplicate()).level() + 3;
    }

    @Override protected String describeEquipment(WarEquipmentLoans.Slot slot, Item item) {
        return item == null ? Messages.get(this, "desc_wand_random")
                : Messages.get(this, "desc_wand", item.name(), castingLevel((Wand) item));
    }

    private Wand.EffectState existingState(Class<? extends Wand> type, long loan) {
        return loan == 0 ? defaultStates.get(type.getName()) : loanStates.get(loan);
    }

    private static final class Candidate {
        final Wand wand;
        final CastSpec spec;
        final Wand.EffectState state;
        Candidate(Wand wand, CastSpec spec, Wand.EffectState state) {
            this.wand = wand; this.spec = spec; this.state = state;
        }
    }

    private Candidate preview(Wand wand, long loan, int cell) {
        CastSpec spec = new CastSpec();
        spec.type = wand.getClass(); spec.loanId = loan;
        spec.level = castingLevel(loan == 0 ? null : wand);
        spec.charges = wand.capacityAtLevel(spec.level);
        spec.growth = Math.max(0, growthLevel);
        spec.wardCapacity = wand instanceof WandOfWarding ? WARD_ENERGY : Math.max(0, 2 + spec.level);
        spec.aimCell = cell; spec.casterId = id(); spec.origin = pos;
        Wand.EffectState history = existingState(spec.type, loan);
        if (history == null) history = loan == 0 ? new Wand.EffectState() : wand.snapshotEffectState();
        Wand.CastPreview result = WarSpellAdapter.preview(this, wand, spec, history);
        if (!result.legal) return null;
        spec.chargeCost = result.chargeCost; spec.landingCell = result.targetCell;
        return new Candidate(wand, spec, history);
    }

    private Candidate previewEnemy(Wand wand, Char target, long loan) {
        if (wand instanceof WandOfWarding && wardCasts >= WARD_CAST_LIMIT) return null;
        if (wand instanceof WandOfTransfusion && !transfusionEnemy(target)) return null;
        Candidate candidate = preview(wand, loan, target.pos);
        if (candidate == null) return null;
        CastSpec spec = candidate.spec;
        spec.targetId = target.id();
        if (wand instanceof WandOfTransfusion && spec.landingCell != target.pos) return null;
        if (wand instanceof WandOfWarding) {
            Ward ward = ownedWard();
            if (!wardLanding(spec.landingCell, ward)) return null;
            spec.intent = Intent.WARD;
            spec.targetId = ward == null ? -1 : ward.id();
        }
        return candidate;
    }

    /** Pure: preview may allocate disposable contexts, but never buckets, samples or effects. */
    private List<Candidate> candidates(Char target, boolean collectWardChoices) {
        List<Candidate> result = new ArrayList<>();
        if (!canCommitAgainst(target) || !spellReady() || isCharmedBy(target)) return result;
        Wand loan = heldWand();
        if (loan instanceof WandOfWarding) {
            if (wardCasts < WARD_CAST_LIMIT) wardCandidates(loan, target, result, collectWardChoices);
        } else if (loan != null) {
            Candidate candidate = previewEnemy(loan, target, loanId(WAND));
            if (candidate != null) result.add(candidate);
        } else {
            for (Class<?> type : Generator.Category.WAND.classes) {
                @SuppressWarnings("unchecked") Class<? extends Wand> wandType = (Class<? extends Wand>) type;
                Wand wand = WarSpellAdapter.create(wandType);
                if (wand != null) {
                    Candidate candidate = previewEnemy(wand, target, 0);
                    if (candidate != null) result.add(candidate);
                }
            }
        }
        return result;
    }

    private boolean visibleCell(int cell) {
        return fieldOfView != null && cell >= 0 && cell < fieldOfView.length && fieldOfView[cell];
    }

    private boolean ownsLiveWard(Char ch) {
        return ch instanceof Ward && ch.isAlive() && ((Ward) ch).canInteract(this);
    }

    private Ward ownedWard() {
        Char stasis = Stasis.getStasisAlly();
        if (ownsLiveWard(stasis)) return (Ward) stasis;
        Ward first = null;
        for (Mob mob : Dungeon.level.mobs)
            if (ownsLiveWard(mob) && (first == null || mob.id() < first.id())) first = (Ward) mob;
        return first;
    }

    private boolean wardLanding(int cell, Ward ward) {
        Char occupant = Actor.findChar(cell);
        return ward == null ? occupant == null
                : occupant == ward && ward.alignment == alignment && (ward.tier < WARD_ENERGY || ward.HP < ward.HT);
    }

    private boolean safeWardGround(int cell) {
        Level level = Dungeon.level;
        return level.insideMap(cell) && visibleCell(cell) && level.passable[cell] && !level.pit[cell]
                && level.traps.get(cell) == null && Actor.findChar(cell) == null;
    }

    private void wardCandidates(Wand wand, Char threat, List<Candidate> result, boolean collectAll) {
        Level level = Dungeon.level;
        long loan = loanId(WAND);
        Ward ward = ownedWard();
        if (ward != null) {
            if (visibleCell(ward.pos) && level.distance(ward.pos, threat.pos) <= ward.viewDistance + 2
                    && wardLanding(ward.pos, ward)) addWardCandidate(wand, loan, ward.pos, ward, result);
            return;
        }
        // A tier-one Ward expires on its first shot. Give it space to survive until the next
        // cast when possible, and use frontline placements if there is no safe staging position.
        collectWardGround(wand, loan, threat.pos, WARD_SAFE_RANGE, WARD_PLACEMENT_RADIUS, result, collectAll);
        if (result.isEmpty()) collectWardGround(wand, loan, threat.pos, 1, WARD_SAFE_RANGE - 1, result, collectAll);
    }

    private void collectWardGround(Wand wand, long loan, int threat, int minDistance, int radius,
                                   List<Candidate> result, boolean collectAll) {
        Level level = Dungeon.level;
        int width = level.width();
        int tx = threat % width, ty = threat / width;
        for (int y = Math.max(1, ty - radius); y <= Math.min(level.height() - 2, ty + radius); y++) {
            for (int x = Math.max(1, tx - radius); x <= Math.min(width - 2, tx + radius); x++) {
                int cell = x + y * width;
                if (level.distance(cell, threat) >= minDistance && safeWardGround(cell)) {
                    addWardCandidate(wand, loan, cell, null, result);
                    if (!collectAll && !result.isEmpty()) return;
                }
            }
        }
    }

    private void addWardCandidate(Wand wand, long loan, int cell, Ward ward, List<Candidate> result) {
        Candidate candidate = preview(wand, loan, cell);
        if (candidate == null || candidate.spec.landingCell != cell) return;
        candidate.spec.intent = Intent.WARD;
        candidate.spec.targetId = ward == null ? -1 : ward.id();
        result.add(candidate);
    }

    private boolean transfusionEnemy(Char target) {
        return target != null && target.alignment != alignment && target.buff(Charm.class) == null;
    }

    private boolean woundedAlly(Char ally, WarBattleController battle) {
        return ally instanceof PrimordialHero && ally != this && ally.alignment == alignment
                && battle.controls((PrimordialHero) ally)
                && ally.HP * 5L < ally.HT * 3L && !ally.isHealingBlocked();
    }

    @Override protected Boolean trySupportAction() {
        Wand loan = heldWand();
        if (!(loan instanceof WandOfTransfusion) || allyHeals >= ALLY_HEAL_LIMIT || !spellReady()
                || buff(Amok.class) != null || buff(Charm.class) != null || HP <= Math.round(HT * 0.05f)) return null;
        WarBattleController battle = combatSource();
        if (battle == null || !battle.controls(this)) return null;
        Candidate best = null;
        Char lowest = null;
        long loanId = loanId(WAND);
        for (Mob ally : Dungeon.level.mobs) {
            if (!woundedAlly(ally, battle) || !canSeeTarget(ally)) continue;
            if (lowest != null) {
                long ratio = (long) ally.HP * lowest.HT - (long) lowest.HP * ally.HT;
                if (ratio > 0 || (ratio == 0 && ally.id() >= lowest.id())) continue;
            }
            Candidate candidate = preview(loan, loanId, ally.pos);
            if (candidate == null || candidate.spec.landingCell != ally.pos) continue;
            candidate.spec.intent = Intent.ALLY;
            candidate.spec.targetId = ally.id();
            best = candidate;
            lowest = ally;
        }
        return best == null ? null : commit(best, battle);
    }

    @Override protected boolean canAttack(Char target) {
        if (!canCommitAgainst(target)) return false;
        return !candidates(target, false).isEmpty() || super.canAttack(target);
    }

    @Override protected boolean doAttack(Char target) {
        if (!canCommitAgainst(target)) return true;
        if (pending != null && pending.active()) return false;
        List<Candidate> legal = candidates(target, true);
        if (legal.isEmpty()) return super.doAttack(target);
        // A fixed-type loan only samples when it has multiple safe Ward placements.
        Candidate chosen = legal.get(heldWand() == null || legal.size() > 1 ? Random.Int(legal.size()) : 0);
        if (!spellReady() || !canCommitAgainst(target) || isCharmedBy(target)) return true;
        WarBattleController source = combatSource();
        if (source == null) return true;
        return commit(chosen, source);
    }

    private boolean commit(Candidate chosen, WarBattleController source) {
        CastSpec spec = chosen.spec;
        spec.actionId = ++actionSequence; spec.ownerId = source.ownerId();
        spec.token = source.encounterToken(); spec.wave = source.waveIndex(); spec.phase = source.phase();
        pending = spec;
        if (spec.loanId == 0) defaultStates.put(spec.type.getName(), chosen.state);
        else loanStates.put(spec.loanId, chosen.state);
        Buff.affectUnadjusted(this, CastCooldown.class, 4);
        // Commit before spend can expose a save checkpoint or any native effect reenters us.
        if (spec.intent == Intent.WARD) wardCasts++;
        if (spec.intent == Intent.ALLY) allyHeals++;
        spec.spent = true;
        spend(1);
        if (!valid(spec)) { finish(spec, Wand.CastOutcome.CANCELLED); return true; }
        return execute(spec, chosen.wand, chosen.state);
    }

    private Char target(CastSpec spec) {
        Actor actor = Actor.findById(spec.targetId);
        return actor instanceof Char ? (Char) actor : null;
    }

    /** Callback admission deliberately excludes ready-locks: native Transfusion may injure us. */
    private boolean valid(CastSpec spec) {
        if (pending != spec || !spec.active() || spec.actionId != actionSequence
                || spec.casterId != id() || Actor.findById(id()) != this || !isAlive()) return false;
        WarBattleController source = combatSource();
        if (source == null || !source.controls(this) || source.ownerId() != spec.ownerId || !source.encounterToken().equals(spec.token)
                || source.waveIndex() != spec.wave || source.phase() != spec.phase || spec.phase != Phase.COMMAND) return false;
        Wand loan = heldWand();
        if (spec.loanId == 0 ? loan != null
                : loan == null || loanId(WAND) != spec.loanId || loan.getClass() != spec.type) return false;
        Char target = target(spec);
        switch (spec.intent) {
            case ALLY:
                if (!(loan instanceof WandOfTransfusion) || !woundedAlly(target, source)
                        || target.pos != spec.landingCell || Actor.findChar(spec.landingCell) != target) return false;
                break;
            case WARD:
                Ward ward = ownedWard();
                if (ward != target || (spec.targetId >= 0 && ward == null)
                        || !wardLanding(spec.landingCell, ward)) return false;
                if (spec.loanId != 0 && ward == null && !safeWardGround(spec.landingCell)) return false;
                break;
            default:
                if (!canCommitAgainst(target) || WandOfWarding.class.isAssignableFrom(spec.type)) return false;
                if (!WandOfTransfusion.class.isAssignableFrom(spec.type)) return true;
                if (!transfusionEnemy(target) || target.pos != spec.landingCell
                        || Actor.findChar(spec.landingCell) != target) return false;
                break;
        }
        // Check the saved impact, not a newly selected target, when the animation completes.
        if (spec.origin >= 0 && pos != spec.origin) return false;
        Wand wand = loan != null ? loan : WarSpellAdapter.create(spec.type);
        Wand.EffectState history = existingState(spec.type, spec.loanId);
        if (wand == null || history == null) return false;
        Wand.CastPreview checked = WarSpellAdapter.preview(this, wand, spec, history);
        return checked.legal && checked.targetCell == spec.landingCell;
    }

    private boolean execute(CastSpec spec, Wand wand, Wand.EffectState history) {
        launching = true;
        try {
            Wand.CastHandle result = WarSpellAdapter.cast(this, wand, spec, history,
                    () -> valid(spec), outcome -> finish(spec, outcome));
            // A synchronous native callback can already have settled/cancelled the record.
            if (pending == spec && spec.active()) { handle = result; awaiting = true; return false; }
            return true;
        } catch (RuntimeException | Error failure) {
            // FX itself can fail before Wand returns a handle or reaches its onZap guard.
            finish(spec, Wand.CastOutcome.CANCELLED);
            throw failure;
        } finally { launching = false; }
    }

    private void finish(CastSpec spec, Wand.CastOutcome outcome) {
        if (pending != spec || !spec.active()) return;
        spec.stage = outcome == Wand.CastOutcome.COMPLETED ? CastSpec.Stage.COMPLETED : CastSpec.Stage.CANCELLED;
        handle = null;
        boolean release = awaiting && !launching;
        awaiting = false;
        pruneLoanStates();
        if (release) next();
    }

    private void cancelPending() {
        CastSpec spec = pending;
        if (spec == null || !spec.active()) return;
        Wand.CastHandle current = handle;
        if (current != null) current.cancel();
        finish(spec, Wand.CastOutcome.CANCELLED);
    }

    private void pruneLoanStates() {
        long current = loanId(WAND);
        loanStates.keySet().removeIf(loan -> loan != current
                && (pending == null || !pending.active() || pending.loanId != loan));
    }

    @Override protected boolean act() {
        if (pending != null && pending.active()) {
            CastSpec spec = pending;
            // A restored Mob has not run its normal perception update yet. Warding's native
            // trajectory depends on the caster's own field of view.
            if (handle == null && spec.intent == Intent.WARD && Dungeon.level != null
                    && (fieldOfView == null || fieldOfView.length != Dungeon.level.length())) {
                fieldOfView = new boolean[Dungeon.level.length()];
                Dungeon.level.updateFieldOfView(this, fieldOfView);
            }
            if (!valid(spec)) { cancelPending(); return super.act(); }
            if (handle != null) return false;
            Wand.EffectState history = existingState(spec.type, spec.loanId);
            Wand wand = spec.loanId == 0 ? WarSpellAdapter.create(spec.type) : heldWand();
            if (history == null || wand == null || !spec.spent) { cancelPending(); return true; }
            return execute(spec, wand, history);
        }
        pruneLoanStates();
        return super.act();
    }

    @Override public void damage(int damage, Object source, DamageTag... tags) {
        int before = HP;
        super.damage(damage, source, tags);
        if (isAlive() && HP < before && combatSource() != null && buff(InjuryLock.class) == null) {
            Buff.affectUnadjusted(this, InjuryLock.class, 30);
            Buff.affect(this, Barrier.class).incShield(60);
        }
    }

    @Override protected void onWaveEffectsReset() {
        cancelPending();
        Buff.detach(this, CastCooldown.class); Buff.detach(this, InjuryLock.class);
        pruneLoanStates();
    }

    @Override protected synchronized void onRemove() {
        cancelPending();
        super.onRemove();
    }

    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b);
        b.put("mage_growth", growthLevel); b.put("mage_sequence", actionSequence);
        b.put("mage_ward_casts", wardCasts); b.put("mage_ally_heals", allyHeals);
        Bundle defaults = new Bundle();
        for (Map.Entry<String, Wand.EffectState> entry : defaultStates.entrySet()) defaults.put(entry.getKey(), entry.getValue());
        b.put("mage_default_history", defaults);
        Bundle loans = new Bundle();
        for (Map.Entry<Long, Wand.EffectState> entry : loanStates.entrySet()) loans.put(Long.toString(entry.getKey()), entry.getValue());
        b.put("mage_loan_history", loans);
        if (pending != null) { Bundle cast = new Bundle(); pending.storeInBundle(cast); b.put("mage_cast", cast); }
    }

    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        growthLevel = b.contains("mage_growth") ? b.getInt("mage_growth") : -1;
        wardCasts = b.getInt("mage_ward_casts"); allyHeals = b.getInt("mage_ally_heals");
        actionSequence = b.getLong("mage_sequence"); defaultStates.clear(); loanStates.clear();
        Bundle defaults = b.getBundle("mage_default_history");
        if (!defaults.isNull()) for (String key : defaults.getKeys()) {
            Wand.EffectState history = new Wand.EffectState(); history.restoreFromBundle(defaults.getBundle(key)); defaultStates.put(key, history);
        }
        Bundle loans = b.getBundle("mage_loan_history");
        if (!loans.isNull()) for (String key : loans.getKeys()) {
            Wand.EffectState history = new Wand.EffectState(); history.restoreFromBundle(loans.getBundle(key)); loanStates.put(Long.parseLong(key), history);
        }
        pending = null;
        if (b.contains("mage_cast")) { pending = new CastSpec(); pending.restoreFromBundle(b.getBundle("mage_cast")); }
        handle = null; launching = awaiting = false;
    }
}
