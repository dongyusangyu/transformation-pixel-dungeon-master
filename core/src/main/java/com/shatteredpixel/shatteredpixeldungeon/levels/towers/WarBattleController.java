package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.PrimordialHero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarKnight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.WarEye;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.watabou.utils.Bundle;
import java.util.UUID;
import static com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarBattleRules.Phase.*;

/** Native scheduled lifecycle; concrete world operations are supplied by the level integration. */
public class WarBattleController extends Actor {
    private static final String CLOCK_ANCHOR = "war_clock_anchor";
    private static final String LAST_STAND_DEADLINE = "war_last_stand_deadline";
    public enum ExitReason { VICTORY, HERO_DEATH, REVIVAL, FLOOR_LEAVE, OWNER_REMOVED, ABORTED_PREPARATION }
    public enum DeploymentFailure { GENERAL, SIGHT, EYE_PAD, ROUTE, TEMPORARY }
    public static final class Preparation {
        public final int heroCell, bossCell;
        public Preparation(int heroCell, int bossCell) {
            if (heroCell < 0 || bossCell < 0 || heroCell == bossCell) throw new IllegalArgumentException("Invalid seats");
            this.heroCell = heroCell; this.bossCell = bossCell;
        }
    }
    public interface Host {
        /** Persistent identity, including when the live owner has already been removed. */
        int ownerId();
        WarKnight owner();
        String encounterToken();
        TowerBossLevel level();
        /** Pure full geometry/occupancy preflight; null rejects without mutation. */
        Preparation preflight(TowerBossLevel level, WarKnight owner);
        /** Legacy hosts accept; the real tower consumer must preflight before wave mutation. */
        default boolean preflightWave(WarBattleController battle, int nextWave) { return true; }
        void enterPreparation(WarBattleController battle);
        void enterCommand(WarBattleController battle);
        int survivorClassMask(WarBattleController battle);
        void returnLoans(WarBattleController battle);
        void removeCommandUnits(WarBattleController battle);
        void releaseHeroRestrictions(WarBattleController battle);
        default void settleCommandRewards(WarBattleController battle) { }
        void enterDuel(WarBattleController battle);
        void clearOwnedState(WarBattleController battle, ExitReason reason);
        void cancelCallbacks(WarBattleController battle);
        void removeOwnedUnits(WarBattleController battle);
    }
    private transient Host host;
    private transient float lastWorldTime;
    private transient boolean changing;
    private transient boolean cleaning;
    private transient DeploymentFailure deploymentFailure = DeploymentFailure.GENERAL;
    private static final int LOANS_RETURNED = 1, HERO_RELEASED = 2, STATE_CLEARED = 4,
            CALLBACKS_CANCELLED = 8, UNITS_REMOVED = 16, CLEANUP_COMPLETE = 31;
    private int cleanupProgress;
    private String token = UUID.randomUUID().toString();
    private int ownerId, wave, wins, survivors;
    private int coreWonWave, resolutionWave;
    private boolean resolutionPending;
    private int finalWaveSurvivors = -1;
    private final int ordinaryPriority = actPriority;
    private int[] seats = new int[0];
    private boolean prepared, started, finished, cleanupOnly;
    private float elapsed;
    private WarBattleRules.Phase phase = PREPARATION;
    private ExitReason exitReason;
    private final WarDuelActions duelActions = new WarDuelActions();
    private final WarReinforcements reinforcements = new WarReinforcements();
    private final WarLastStandActions lastStandActions = new WarLastStandActions();
    private float lastStandDeadline;

    private final com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans loans =
            new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans(this);
    public com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans loans() { return loans; }

    public boolean bind(Host candidate) {
        if (cleaning || changing || cleanupOnly || candidate == null || candidate.owner() == null || candidate.level() == null
                || !token.equals(candidate.encounterToken())
                || candidate.ownerId() != candidate.owner().id()
                || (ownerId != 0 && ownerId != candidate.owner().id())) return false;
        int previousOwner = ownerId;
        ownerId = candidate.owner().id();
        if (!candidate.owner().bindController(this)) { ownerId = previousOwner; return false; }
        if (host != null) clock();
        host = candidate;
        // A started encounter already has its save-time anchor, on either side of Actor's rebase.
        if (!started) lastWorldTime = Actor.absoluteTime();
        if (started && !finished) {
            Actor.add(this);
            if (resolutionPending) scheduleResolution();
        }
        return true;
    }
    /** Restore a missing-owner encounter only for explicit retirement, never stage resumption. */
    public boolean bindForCleanup(Host candidate) {
        if (cleaning || changing || candidate == null || ownerId <= 0 || candidate.ownerId() != ownerId
                || !token.equals(candidate.encounterToken())) return false;
        WarKnight owner = candidate.owner();
        if (owner != null && (owner.id() != ownerId || !token.equals(owner.encounterToken()))) return false;
        if (host != null) clock();
        host = candidate; cleanupOnly = true; lastWorldTime = Actor.absoluteTime();
        return true;
    }
    public boolean prepare(TowerBossLevel level, WarKnight boss) {
        if (cleanupOnly || host == null || started || finished || changing || level != host.level()
                || boss != host.owner() || boss.id() != ownerId) return false;
        if (prepared) return true;
        Host entryHost = host;
        String entryToken = token;
        WarBattleRules.Phase entryPhase = phase;
        Preparation accepted;
        changing = true;
        try { accepted = entryHost.preflight(level, boss); } finally { changing = false; }
        if (accepted == null || !currentEntry(entryHost, entryToken, entryPhase)) return false;
        seats = new int[]{accepted.heroCell, accepted.bossCell};
        prepared = true;
        return true;
    }
    public boolean begin() {
        if (cleanupOnly || host == null || !prepared || started || finished || changing) return false;
        started = true; phase = PREPARATION; lastWorldTime = Actor.absoluteTime();
        Actor.add(this);
        Host entryHost = host;
        String entryToken = token;
        changing = true;
        try { entryHost.enterPreparation(this); } finally { changing = false; }
        return currentEntry(entryHost, entryToken, PREPARATION);
    }
    public boolean startWave() {
        if (!changing) deploymentFailure(DeploymentFailure.GENERAL);
        if (!ready() || resolutionPending || (phase != PREPARATION && phase != WAVE_BREAK)) return false;
        Host entryHost = host;
        String entryToken = token;
        WarBattleRules.Phase entryPhase = phase;
        int entryWave = wave;
        TowerBossLevel entryLevel = entryHost.level();
        Char entryHero = Dungeon.hero;
        WarKnight entryOwner = entryHost.owner();
        changing = true;
        try {
            if (!entryHost.preflightWave(this, entryWave + 1)
                    || !currentEntry(entryHost, entryToken, entryPhase) || wave != entryWave
                    || entryLevel != Dungeon.level || entryHost.level() != entryLevel
                    || Dungeon.hero != entryHero || entryHost.owner() != entryOwner
                    || entryOwner == null || entryOwner.controller() != this
                    || entryOwner.id() != ownerId || !entryToken.equals(entryOwner.encounterToken())) return false;
            clock(); phase = COMMAND; wave++;
            entryHost.enterCommand(this);
        } finally { changing = false; }
        return currentEntry(entryHost, entryToken, COMMAND);
    }
    public DeploymentFailure deploymentFailure() { return deploymentFailure; }
    void deploymentFailure(DeploymentFailure failure) { deploymentFailure = failure; }
    public boolean finishWave() {
        if (!ready() || phase != COMMAND) return false;
        return completeWave();
    }
    /** Both public and scheduled wave exits consume the same native completion gate. */
    private boolean completeWave() {
        Host entryHost=host; String entryToken=token;
        changing=true;
        try {
            // The last core's win is already committed. Record its roster before native
            // loan returns can change it, and retain the snapshot if clear must retry.
            if (resolutionPending && wins == 3 && finalWaveSurvivors < 0) {
                finalWaveSurvivors = entryHost.survivorClassMask(this);
                if (!currentEntry(entryHost, entryToken, COMMAND)) return false;
            }
            boolean commandOver = resolutionPending && (wins == 3 || livingPrimordialClassMask() == 0);
            boolean cleared = commandOver ? WarBattlefield.clearFinalWave(entryHost.level(), this)
                    : WarBattlefield.clearWave(entryHost.level(), this);
            if (!cleared || !currentEntry(entryHost,entryToken,COMMAND)) return false;
            if (commandOver || resolutionPending && livingPrimordialClassMask() == 0)
                return finishCommand(wins, entryHost, entryToken, wins == 3 ? finalWaveSurvivors : 0);
            for (Mob mob : entryHost.level().mobs.toArray(new Mob[0])) {
                if (isLivingPrimordial(mob)) ((PrimordialHero) mob).resetWaveEffects();
                if (!currentEntry(entryHost,entryToken,COMMAND)) return false;
            }
            clock(); phase = WAVE_BREAK;
            clearResolution();
            return true;
        } finally { changing=false; }
    }
    public boolean finishCommand(int victories) {
        if (!ready() || phase != COMMAND || resolutionPending || loans.returnInProgress()) return false;
        WarBattleRules.phaseTwoMaxHp(victories); // Validate before any mutation.
        Host entryHost = host;
        String entryToken = token;
        changing = true;
        try {
            return finishCommand(victories, entryHost, entryToken, entryHost.survivorClassMask(this));
        } finally { changing = false; }
    }
    private boolean finishCommand(int victories, Host entryHost, String entryToken, int snapshot) {
        clock();
        if (!currentEntry(entryHost, entryToken, COMMAND)) return false;
        survivors = snapshot; wins = victories;
        loans.returnAll(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.ReturnReason.COMMAND_END);
        if (!currentEntry(entryHost, entryToken, COMMAND) || loans.returnInProgress()) return false;
        entryHost.returnLoans(this);
        if (!currentEntry(entryHost, entryToken, COMMAND) || loans.returnInProgress()) return false;
        entryHost.removeCommandUnits(this);
        if (!currentEntry(entryHost, entryToken, COMMAND)) return false;
        phase = DUEL_READY;
        entryHost.releaseHeroRestrictions(this);
        if (!currentEntry(entryHost, entryToken, DUEL_READY)) return false;
        entryHost.settleCommandRewards(this);
        if (!currentEntry(entryHost, entryToken, DUEL_READY)) return false;
        clearResolution();
        return true;
    }
    /** The lethal core entry records its earned win before any custody/removal callback. */
    public boolean recordCoreVictory(WarEye core) {
        if (!acceptsDeath(core, WarOwned.Role.EYE) || wave < 1 || wave > 3 || coreWonWave == wave) return false;
        WarOwned source = core.buff(WarOwned.class);
        if (source.waveId() != wave) return false;
        coreWonWave = wave;
        wins++;
        queueResolution();
        return true;
    }
    /** Native Char.DeathListener only reaches final death, not Warrior's first lethal save. */
    public void onPrimordialDied(Char deceased) {
        if (!(deceased instanceof PrimordialHero) || ((PrimordialHero) deceased).removalRequested()
                || Actor.findById(deceased.id()) != deceased || !acceptsDeath(deceased, WarOwned.Role.PRIMORDIAL)) return;
        queueResolution();
    }
    private boolean acceptsDeath(Char unit, WarOwned.Role role) {
        if (!ready() || cleaning || phase != COMMAND || liveOwner() == null
                || unit == null || !host.level().mobs.contains(unit)) return false;
        WarOwned source = unit.buff(WarOwned.class);
        return source != null && source.role() == role && source.belongsTo(ownerId, token);
    }
    private boolean isLivingPrimordial(Mob mob) {
        if (!(mob instanceof PrimordialHero) || !mob.isAlive() || !mob.isActive()
                || ((PrimordialHero) mob).removalRequested()) return false;
        WarOwned source = mob.buff(WarOwned.class);
        // Primordials keep their original birth wave through all three waves.
        return source != null && source.role() == WarOwned.Role.PRIMORDIAL && source.belongsTo(ownerId, token);
    }
    private int livingPrimordialClassMask() {
        int mask = 0;
        if (liveOwner() != null)
            for (Mob mob : host.level().mobs.toArray(new Mob[0]))
                if (isLivingPrimordial(mob)) mask |= 1 << ((PrimordialHero) mob).heroClass().ordinal();
        return mask;
    }
    private void queueResolution() {
        resolutionPending = true; resolutionWave = wave;
        scheduleResolution();
    }
    private void scheduleResolution() {
        actPriority = VFX_PRIO + 1;
        timeToNow(); // Existing Actor selects us only after the current native action releases it.
    }
    private void clearResolution() {
        resolutionPending = false; resolutionWave = 0; finalWaveSurvivors = -1;
        actPriority = ordinaryPriority;
    }
    private void resolvePending() {
        if (!resolutionPending || !ready() || cleaning || phase != COMMAND || liveOwner() == null) return;
        if (resolutionWave != wave) { clearResolution(); return; }
        int living = livingPrimordialClassMask();
        if (coreWonWave != wave && living != 0) { clearResolution(); return; }
        completeWave();
    }
    @Override protected void onAdd() {
        super.onAdd();
        // Actor.add has already applied now; restored pending work must not add elapsed time.
        if (resolutionPending && !finished) scheduleResolution();
    }
    public boolean startDuelFromInteraction() {
        if (!ready() || phase != DUEL_READY) return false;
        clock(); phase = DUEL;
        duelActions.start(elapsed);
        reinforcements.startDuel(elapsed, WarBattleRules.profile(wins));
        Host entryHost = host;
        String entryToken = token;
        changing = true;
        try { entryHost.enterDuel(this); } finally { changing = false; }
        if (!currentEntry(entryHost, entryToken, DUEL)) return false;
        // Keep the existing controller's ticks aligned with a possibly fractional duel start.
        timeToNow();
        spend(TICK);
        return true;
    }

    public boolean tryDuelAction(WarKnight owner) {
        if (!ready() || phase != DUEL || owner == null || liveOwner() != owner) return false;
        clock();
        return duelActions.tryCast(this, host.level(), owner, elapsed);
    }

    public boolean tryLastStandAction(WarKnight owner, boolean canStart) {
        if (!ready() || phase != LAST_STAND || owner == null || liveOwner() != owner) return false;
        clock();
        boolean used = lastStandActions.act(host.level(), owner, elapsed, canStart);
        // A warning may start on a fraction different from the controller's cadence.
        float wait = lastStandActions.timeUntilEffect(elapsed);
        if (wait > 0 && wait < cooldown()) {
            timeToNow();
            spendConstant(wait);
        }
        return used;
    }

    void refreshLastStandWarnings() {
        if (!ready() || phase != LAST_STAND) return;
        WarKnight owner = liveOwner();
        if (owner != null) {
            clock();
            lastStandActions.refreshWarnings(host.level(), owner, elapsed);
        }
    }

    public void onLastStandHpLoss(WarKnight owner, int actualLoss) {
        if (!ready() || phase != LAST_STAND || actualLoss <= 0 || owner == null || liveOwner() != owner) return;
        reinforcements.onLastStandHpLoss(this, host.level(), owner, actualLoss);
    }

    boolean isDuelTroop(WarOwned source) {
        return phase == DUEL && source != null
                && (source.role() == WarOwned.Role.SHADOW || source.role() == WarOwned.Role.REINFORCEMENT)
                && source.belongsTo(ownerId, token);
    }

    /** The ally and duel troop recovery domains deliberately use different death filters. */
    public void onCombatDeath(WarKnight owner, Char.DeathContext death) {
        if (!death.combat || !death.wasLevelMob || !ready() || cleaning || phase != DUEL
                || owner == null || liveOwner() != owner || death.level != host.level()) return;

        if (death.alignment == Char.Alignment.ALLY) {
            int recovery = (owner.HT - owner.HP) / 10;
            if (recovery > 0) owner.heal(recovery);
        } else if (death.alignment == Char.Alignment.ENEMY) {
            Hero hero = Dungeon.hero;
            if (hero == null || !hero.isAlive() || death.responsible != hero) return;
            if (isDuelTroop(death.buff(WarOwned.class))) {
                hero.healWithBarrierOverflow(hero.HT / 5);
            }
        }
    }

    public void beginLastStand() {
        WarKnight owner = liveOwner();
        if (!ready() || phase != DUEL || owner == null
                || owner.HP != WarBattleRules.lastStandThreshold(wins)) return;
        clock(); phase = TRANSITION;
        duelActions.clear();
        reinforcements.clear();
        finishLastStandTransition(false);
    }

    private void finishLastStandTransition(boolean fromControllerTick) {
        WarKnight owner = liveOwner();
        if (!ready() || phase != TRANSITION || owner == null) return;
        Host entryHost = host;
        String entryToken = token;
        changing = true;
        try {
            owner.clearDuelCombatState();
            TargetedCell.clear(this);
            TargetedCell.clearOwner(ownerId);
            if (!currentEntry(entryHost, entryToken, TRANSITION)) return;
            entryHost.removeOwnedUnits(this);
            if (!currentEntry(entryHost, entryToken, TRANSITION) || liveOwner() != owner) return;
            clock();
            lastStandDeadline = elapsed + WarBattleRules.LAST_STAND_PASSIVE_INTERVAL;
            reinforcements.startLastStand(WarBattleRules.profile(wins));
            lastStandActions.start(elapsed);
            phase = LAST_STAND;
            // A fractional lockline crossing is the new cadence origin. The
            // scheduled transition retry already spends its tick in act().
            timeToNow();
            if (!fromControllerTick) spend(TICK);
        } finally { changing = false; }
        owner.announceLastStand();
    }

    private void tickLastStand() {
        if (!WarBattleRules.deadlineReached(elapsed, lastStandDeadline)) return;
        WarKnight owner = liveOwner();
        Hero hero = Dungeon.hero;
        if (owner == null || hero == null || !hero.isAlive()) return;
        lastStandDeadline = elapsed + WarBattleRules.LAST_STAND_PASSIVE_INTERVAL;
        owner.gainLastStandBarrier(WarBattleRules.LAST_STAND_SHIELD);
        reinforcements.summonLastStand(this, host.level(), owner, 1);
    }

    public void cleanup(ExitReason reason) {
        if (reason == null) throw new IllegalArgumentException("Missing exit reason");
        if (cleaning || cleanupComplete()) return;
        if (!finished) {
            clock(); finished = true; phase = FINISHED; exitReason = reason;
            clearResolution();
            duelActions.clear();
            reinforcements.clear();
            lastStandActions.clear();
        }
        // Native drop can synchronously reenter cleanup before custody commits.
        // Keep this actor and its carriers for the existing cleanup retry.
        if (loans.returnInProgress()) return;
        if (host == null) return; // Persist pending retirement until a matching cleanup Host is available.
        cleaning = true;
        Host cleanupHost = host;
        Throwable failure = null;
        try {
            failure = cleanupStep(LOANS_RETURNED, () -> {
                loans.returnAll(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.war.WarEquipmentLoans.ReturnReason.CLEANUP);
                cleanupHost.returnLoans(this);
            }, failure);
            failure = cleanupStep(HERO_RELEASED, () -> cleanupHost.releaseHeroRestrictions(this), failure);
            failure = cleanupStep(STATE_CLEARED, () -> cleanupHost.clearOwnedState(this, exitReason), failure);
            failure = cleanupStep(CALLBACKS_CANCELLED, () -> cleanupHost.cancelCallbacks(this), failure);
            // Loan carriers must survive until returnLoans has completed successfully.
            if ((cleanupProgress & LOANS_RETURNED) != 0)
                failure = cleanupStep(UNITS_REMOVED, () -> cleanupHost.removeOwnedUnits(this), failure);
        } finally {
            cleaning = false;
            if (cleanupComplete()) Actor.remove(this);
        }
        if (failure instanceof RuntimeException) throw (RuntimeException) failure;
        if (failure instanceof Error) throw (Error) failure;
    }
    private Throwable cleanupStep(int bit, Runnable operation, Throwable failure) {
        if ((cleanupProgress & bit) != 0) return failure;
        try { operation.run(); cleanupProgress |= bit; }
        catch (RuntimeException | Error problem) {
            if (failure == null) return problem;
            if (problem != failure) failure.addSuppressed(problem);
        }
        return failure;
    }
    public boolean cleanupComplete() { return finished && cleanupProgress == CLEANUP_COMPLETE; }
    private boolean currentEntry(Host expectedHost, String expectedToken, WarBattleRules.Phase expectedPhase) {
        return !finished && !cleanupOnly && host == expectedHost && token.equals(expectedToken) && phase == expectedPhase;
    }
    private boolean ready() { return !cleanupOnly && host != null && started && !finished && !changing; }
    private void clock() {
        float now = Actor.absoluteTime();
        if (now <= lastWorldTime) return;
        if (started && !finished && (phase == COMMAND || phase == DUEL || phase == TRANSITION || phase == LAST_STAND))
            elapsed += now - lastWorldTime;
        lastWorldTime = now;
    }
    public WarBattleRules.Phase phase() { return phase; }
    /** Live authorization also works before Actor.init registers restored level mobs. */
    public boolean controls(PrimordialHero unit) {
        return !changing && ownsLivingPrimordial(unit);
    }
    /** Sight is read-only and may be observed inside a native phase callback. */
    public boolean canSharePrimordialVision(PrimordialHero unit) {
        return unit != null && unit.alignment == Char.Alignment.ALLY
                && liveOwner() != null && ownsLivingPrimordial(unit);
    }
    private boolean ownsLivingPrimordial(PrimordialHero unit) {
        if (cleanupOnly || host == null || !started || finished || cleaning
                || (phase != PREPARATION && phase != COMMAND && phase != WAVE_BREAK)
                || host.level() == null || host.level() != Dungeon.level || host.level().mobs == null
                || host.ownerId() != ownerId || !token.equals(host.encounterToken())
                || host.owner() == null || !host.owner().isAlive() || host.owner().id() != ownerId
                || !token.equals(host.owner().encounterToken()) || !host.level().mobs.contains(host.owner())
                || unit == null || unit.removalRequested() || !unit.isAlive() || !host.level().mobs.contains(unit)) return false;
        WarOwned source = unit.buff(WarOwned.class);
        return source != null && source.role() == WarOwned.Role.PRIMORDIAL && source.belongsTo(ownerId, token);
    }
    public boolean issueOrder(int unitId, WarBattleRules.OrderKind kind, int targetCell, int targetId) {
        if (!ready() || host.level() == null || host.level().mobs == null) return false;
        for (Mob mob : host.level().mobs.toArray(new Mob[0]))
            if (mob.id() == unitId && mob instanceof PrimordialHero && controls((PrimordialHero) mob))
                return ((PrimordialHero) mob).acceptOrder(this, kind, targetCell, targetId);
        return false;
    }
    /** Source resolution is also valid during a Host transition (e.g. enterPreparation). */
    public WarKnight liveOwner() {
        if (cleanupOnly || finished || host == null || host.level() == null || host.level() != Dungeon.level
                || host.level().mobs == null || host.ownerId() != ownerId || !token.equals(host.encounterToken())) return null;
        WarKnight owner = host.owner();
        return owner != null && owner.controller() == this && owner.id() == ownerId && owner.isAlive()
                && token.equals(owner.encounterToken()) && host.level().mobs.contains(owner) ? owner : null;
    }
    /** Current hostile army membership, not a planned roster size or cumulative death counter. */
    public int livingShadowCount() {
        if (!ready() || cleaning || phase != COMMAND || liveOwner() == null) return 0;
        int count = 0;
        for (Mob mob : host.level().mobs.toArray(new Mob[0])) {
            if (!mob.isAlive() || !mob.isActive() || mob.alignment != com.shatteredpixel.shatteredpixeldungeon.actors.Char.Alignment.ENEMY)
                continue;
            WarOwned owned = mob.buff(WarOwned.class);
            if (owned != null && owned.role() == WarOwned.Role.SHADOW && owned.waveId() == wave
                    && owned.belongsTo(ownerId, token)) count++;
        }
        return count;
    }
    public int ownerId() { return ownerId; }
    public String encounterToken() { return token; }
    public int waveIndex() { return wave; }
    public int wins() { return wins; }
    public int survivorClassMask() { return survivors; }
    public int[] spectatorCells() { return seats.clone(); }
    public float elapsedWorldTime() { return elapsed; }
    public ExitReason exitReason() { return exitReason; }
    public boolean protectsHero() { return started && !finished && (phase == PREPARATION || phase == COMMAND || phase == WAVE_BREAK); }
    public boolean protectsBoss() { return protectsHero() || (started && !finished && phase == DUEL_READY); }
    public boolean acceptsCallback(String token, WarBattleRules.Phase expected) {
        return ready() && this.token.equals(token) && phase == expected;
    }
    @Override protected boolean act() {
        if (finished) {
            if (cleanupComplete()) Actor.remove(this);
            else { spend(TICK); cleanup(exitReason); }
            return true;
        }
        if (host != null && (host.owner() == null || host.owner().id() != ownerId
                || !token.equals(host.owner().encounterToken()))) {
            cleanup(ExitReason.OWNER_REMOVED); return true;
        }
        try {
            if (host != null) clock();
            resolvePending();
            if (phase == TRANSITION) finishLastStandTransition(true);
            if (ready() && phase == DUEL) {
                WarKnight owner = liveOwner();
                if (owner != null) reinforcements.tickDuel(this, host.level(), owner, elapsed);
            } else if (ready() && phase == LAST_STAND) {
                // Ordinary controller priority is after native combat/buff actors;
                // a same-time lethal payment or exit invalidates the pulse first.
                WarKnight owner = liveOwner();
                if (owner != null) lastStandActions.resolveDue(this, host.level(), owner, elapsed);
                if (ready() && phase == LAST_STAND) tickLastStand();
            }
            return true;
        } catch (RuntimeException | Error failure) {
            next(); // Actor.process has no exception cleanup; release its native scheduler entrance.
            throw failure;
        } finally {
            // Failed clear/return attempts retain pending, but retry at an ordinary world tick.
            actPriority = ordinaryPriority;
            if (phase == LAST_STAND) {
                float wait = Math.min(lastStandActions.timeUntilEffect(elapsed), lastStandDeadline - elapsed);
                spendConstant(wait > 0f ? Math.min(TICK, wait) : TICK);
            } else spend(TICK);
        }
    }
    @Override public void storeInBundle(Bundle b) {
        if (host != null) clock();
        super.storeInBundle(b);
        b.put("war_token", token); b.put("war_owner", ownerId); b.put("war_phase", phase.name());
        b.put("war_wave", wave); b.put("war_wins", wins); b.put("war_survivors", survivors);
        b.put("war_core_won_wave", coreWonWave);
        b.put("war_resolution_pending", resolutionPending); b.put("war_resolution_wave", resolutionWave);
        if (finalWaveSurvivors >= 0) b.put("war_final_wave_survivors", finalWaveSurvivors);
        b.put("war_seats", seats); b.put("war_prepared", prepared); b.put("war_started", started);
        b.put("war_finished", finished); b.put("war_elapsed", elapsed);
        b.put(CLOCK_ANCHOR, lastWorldTime);
        if (phase == DUEL) {
            duelActions.store(b);
            reinforcements.storeDuel(b);
        } else if (phase == LAST_STAND) {
            b.put(LAST_STAND_DEADLINE, lastStandDeadline);
            reinforcements.storeLastStand(b);
            lastStandActions.store(b);
        }
        b.put("war_cleanup_only", cleanupOnly);
        b.put("war_cleanup_progress", cleanupProgress);
        Bundle equipment=new Bundle(); loans.storeInBundle(equipment); b.put("war_loans",equipment);
        if (exitReason != null) b.put("war_exit", exitReason.name());
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        deploymentFailure(DeploymentFailure.GENERAL);
        token = b.getString("war_token"); ownerId = b.getInt("war_owner");
        phase = WarBattleRules.Phase.valueOf(b.getString("war_phase"));
        wave = b.getInt("war_wave"); wins = b.getInt("war_wins"); survivors = b.getInt("war_survivors");
        coreWonWave = b.getInt("war_core_won_wave");
        resolutionPending = b.getBoolean("war_resolution_pending"); resolutionWave = b.getInt("war_resolution_wave");
        if (resolutionWave != wave) resolutionPending = false;
        finalWaveSurvivors = resolutionPending && phase == COMMAND && wins == 3 && b.contains("war_final_wave_survivors")
                ? b.getInt("war_final_wave_survivors") : -1;
        seats = b.getIntArray("war_seats"); prepared = b.getBoolean("war_prepared");
        started = b.getBoolean("war_started"); finished = b.getBoolean("war_finished");
        elapsed = b.getFloat("war_elapsed");
        lastStandDeadline = elapsed + WarBattleRules.LAST_STAND_PASSIVE_INTERVAL;
        if (phase == LAST_STAND && b.contains(LAST_STAND_DEADLINE)) {
            float deadline = b.getFloat(LAST_STAND_DEADLINE);
            if (Float.isFinite(deadline) && deadline > 0) lastStandDeadline = deadline;
        }
        if (phase == DUEL) {
            duelActions.restore(b, elapsed);
            reinforcements.restoreDuel(b, elapsed, WarBattleRules.profile(wins));
        } else {
            duelActions.clear();
            if (phase == LAST_STAND) reinforcements.restoreLastStand(b, WarBattleRules.profile(wins));
            else reinforcements.clear();
        }
        if (phase == LAST_STAND) lastStandActions.restore(b, elapsed);
        else lastStandActions.clear();
        cleanupOnly = b.getBoolean("war_cleanup_only");
        cleanupProgress = b.getInt("war_cleanup_progress");
        if(b.contains("war_loans")) loans.restoreFromBundle(b.getBundle("war_loans"));
        exitReason = b.contains("war_exit") ? ExitReason.valueOf(b.getString("war_exit")) : null;
        host = null; changing = false; cleaning = false;
        float anchor = b.contains(CLOCK_ANCHOR) ? b.getFloat(CLOCK_ANCHOR) : Actor.absoluteTime();
        lastWorldTime = Float.isFinite(anchor) ? anchor : Actor.absoluteTime();
        if (finished || cleanupOnly || phase != COMMAND) resolutionPending = false;
        actPriority = resolutionPending ? VFX_PRIO + 1 : ordinaryPriority;
    }
}

