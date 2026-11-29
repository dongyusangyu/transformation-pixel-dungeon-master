package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

/** Persisted receipt for one arena visit; the run controller owns all world mutations. */
public final class WhaleChallengeSession implements Bundlable {
    public static final int SCHEMA_VERSION = 1;
    public enum Mode { LOCAL, TACTICAL, DIRECT }
    public enum Stage { PREPARED, ACTIVE, RETURN_PENDING, COMPLETED }
    public enum Outcome {
        VICTORY, DEFEAT,
        ABANDON // Legacy receipts only: an active fight cannot settle with this outcome.
    }

    private static final String VERSION = "version", ID = "id", SERIAL = "serial";
    private static final String SEED = "seed", GENERATOR = "generator", HASH = "hash";
    private static final String HERO = "hero", BOSS = "boss", SOURCE_CELL = "source_cell";
    private static final String SOURCE_DEPTH = "source_depth", SOURCE_BRANCH = "source_branch";
    private static final String SOURCE_NPC = "source_npc", ENTRY_HP = "entry_hp";
    private static final String MODE = "mode", STAGE = "stage", OUTCOME = "outcome", LEDGER = "ledger";

    private long id, arenaSeed;
    private int serial, generatorVersion, heroId, bossId, sourceDepth, sourceBranch;
    private int sourceCell, sourceNpcId, entryHP;
    private String layoutHash;
    private Mode mode = Mode.LOCAL;
    private Stage stage = Stage.PREPARED;
    private Outcome outcome;
    private WhaleOwnedAssetLedger ledger;

    /** Required by Bundle restoration. Do not treat a default instance as a prepared run. */
    public WhaleChallengeSession() { }

    public WhaleChallengeSession(long id, int serial, WhaleArenaLevel arena, int heroActorId,
                                 int sourceCell, int sourceNpcId, int entryHP, Mode mode,
                                 WhaleOwnedAssetLedger ledger) {
        if (id == 0 || serial <= 0 || arena == null || arena.sessionId() != id ||
                arena.layoutHash() == null || heroActorId <= 0 || sourceCell < 0 ||
                sourceNpcId <= 0 || entryHP <= 0 || mode == null || ledger == null)
            throw new IllegalArgumentException("invalid prepared whale challenge");
        this.id = id;
        this.serial = serial;
        this.arenaSeed = arena.arenaSeed();
        this.generatorVersion = arena.generatorVersion();
        this.layoutHash = arena.layoutHash();
        this.heroId = heroActorId;
        this.sourceDepth = 0;
        this.sourceBranch = 0;
        this.sourceCell = sourceCell;
        this.sourceNpcId = sourceNpcId;
        this.entryHP = entryHP;
        this.mode = mode;
        this.ledger = ledger;
    }

    public long id() { return id; }
    public int serial() { return serial; }
    public long arenaSeed() { return arenaSeed; }
    public int generatorVersion() { return generatorVersion; }
    public String layoutHash() { return layoutHash; }
    public int heroId() { return heroId; }
    public int bossId() { return bossId; }
    public int sourceDepth() { return sourceDepth; }
    public int sourceBranch() { return sourceBranch; }
    public int sourceCell() { return sourceCell; }
    public int sourceNpcId() { return sourceNpcId; }
    public int entryHP() { return entryHP; }
    public Mode mode() { return mode; }
    public Stage stage() { return stage; }
    public Outcome outcome() { return outcome; }
    public WhaleOwnedAssetLedger ledger() { return ledger; }
    public boolean active() { return stage == Stage.ACTIVE; }
    public boolean ownsParticipant(int actorId) { return actorId > 0 && (actorId == heroId || actorId == bossId); }
    public boolean matches(WhaleArenaLevel arena) {
        return arena != null && id != 0 && id == arena.sessionId()
                && arenaSeed == arena.arenaSeed() && generatorVersion == arena.generatorVersion()
                && layoutHash != null && layoutHash.equals(arena.layoutHash());
    }

    /** Returns true only for the first transition to ACTIVE or the same idempotent activation. */
    public boolean activate(int bossActorId) {
        if (bossActorId <= 0 || bossActorId == heroId) return false;
        if (stage == Stage.ACTIVE) return bossId == bossActorId;
        if (stage != Stage.PREPARED) return false;
        bossId = bossActorId;
        stage = Stage.ACTIVE;
        return true;
    }

    /** The first committed result wins; later results cannot overwrite the receipt. */
    public Outcome beginReturn(Outcome result) {
        if (result == null) throw new IllegalArgumentException("result");
        if (stage == Stage.ACTIVE && result != Outcome.ABANDON) {
            outcome = result;
            stage = Stage.RETURN_PENDING;
        }
        return outcome;
    }

    public boolean complete() {
        if (stage == Stage.COMPLETED) return true;
        if (stage != Stage.RETURN_PENDING || outcome == null) return false;
        stage = Stage.COMPLETED;
        return true;
    }

    @Override public void storeInBundle(Bundle data) {
        data.put(VERSION, SCHEMA_VERSION);
        data.put(ID, id);
        data.put(SERIAL, serial);
        data.put(SEED, arenaSeed);
        data.put(GENERATOR, generatorVersion);
        data.put(HASH, layoutHash);
        data.put(HERO, heroId);
        data.put(BOSS, bossId);
        data.put(SOURCE_DEPTH, sourceDepth);
        data.put(SOURCE_BRANCH, sourceBranch);
        data.put(SOURCE_CELL, sourceCell);
        data.put(SOURCE_NPC, sourceNpcId);
        data.put(ENTRY_HP, entryHP);
        data.put(MODE, mode);
        data.put(STAGE, stage);
        if (outcome != null) data.put(OUTCOME, outcome);
        if (ledger != null) data.put(LEDGER, ledger);
    }

    @Override public void restoreFromBundle(Bundle data) {
        if (data.getInt(VERSION) != SCHEMA_VERSION) throw new IllegalStateException("unsupported whale session schema");
        id = data.getLong(ID);
        serial = data.getInt(SERIAL);
        arenaSeed = data.getLong(SEED);
        generatorVersion = data.getInt(GENERATOR);
        layoutHash = data.getString(HASH);
        heroId = data.getInt(HERO);
        bossId = data.getInt(BOSS);
        sourceDepth = data.getInt(SOURCE_DEPTH);
        sourceBranch = data.getInt(SOURCE_BRANCH);
        sourceCell = data.getInt(SOURCE_CELL);
        sourceNpcId = data.getInt(SOURCE_NPC);
        entryHP = data.getInt(ENTRY_HP);
        try {
            mode = Mode.valueOf(data.getString(MODE));
            stage = Stage.valueOf(data.getString(STAGE));
            outcome = data.contains(OUTCOME) ? Outcome.valueOf(data.getString(OUTCOME)) : null;
        } catch (IllegalArgumentException invalidEnum) {
            throw new IllegalStateException("invalid whale session state", invalidEnum);
        }
        ledger = (WhaleOwnedAssetLedger) data.get(LEDGER);
        if (id == 0 || serial <= 0 || heroId <= 0 || sourceDepth != 0 || sourceBranch != 0
                || sourceCell < 0 || sourceNpcId <= 0
                || entryHP <= 0 || layoutHash == null || layoutHash.isEmpty() || ledger == null
                || stage == Stage.PREPARED && (bossId != 0 || outcome != null)
                || stage == Stage.ACTIVE && (bossId <= 0 || outcome != null)
                || (stage == Stage.RETURN_PENDING || stage == Stage.COMPLETED) && bossId <= 0
                || (stage == Stage.RETURN_PENDING || stage == Stage.COMPLETED) && outcome == null)
            throw new IllegalStateException("invalid whale session snapshot");
    }
}
