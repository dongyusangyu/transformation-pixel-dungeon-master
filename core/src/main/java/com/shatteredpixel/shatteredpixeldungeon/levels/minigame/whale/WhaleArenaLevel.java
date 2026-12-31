package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

/** The persisted training floor. Preparing it does not redirect normal dungeon generation. */
public final class WhaleArenaLevel extends Level implements WhaleEncounter {
    public static final int DEPTH = 32, BRANCH = 1;

    private long arenaSeed, sessionId;
    private int generatorVersion, bossCell;
    private int[] reefs = {}, shallows = {}, foam = {};
    private String layoutHash;
    private transient volatile WhaleChallengeSession session;
    private transient volatile DeepSeekWhale liveBoss;
    private int[] schoolIds = {};
    private transient LittleWhale[] school = {};
    private boolean openingReady, aiYell;

    public WhaleArenaLevel() {} // Bundle

    public WhaleArenaLevel(long arenaSeed, int generatorVersion, long sessionId) {
        this(arenaSeed, generatorVersion, sessionId, false);
    }

    public WhaleArenaLevel(long arenaSeed, int generatorVersion, long sessionId, boolean aiYell) {
        this.arenaSeed = arenaSeed;
        this.generatorVersion = generatorVersion;
        this.sessionId = sessionId;
        this.aiYell = aiYell;
    }

    public static boolean isAddress(int depth, int branch) { return depth == DEPTH && branch == BRANCH; }

    public long arenaSeed() { return arenaSeed; }
    public long sessionId() { return sessionId; }
    public int generatorVersion() { return generatorVersion; }
    public int heroCell() { return entrance; }
    public int bossCell() { return bossCell; }
    public String layoutHash() { return layoutHash; }
    public int[] foamSites() { return foam.clone(); }

    public WhaleChallengeSession.Mode mode() {
        return session == null ? WhaleChallengeSession.Mode.LOCAL : session.mode();
    }

    public boolean aiYell() { return aiYell; }

    public DeepSeekWhale boss() { return liveBoss; }

    /** Actors are only created at the first activation. Recovered snapshots bind the same saved actor. */
    public DeepSeekWhale bindSession(WhaleChallengeSession owner, boolean spawnIfAbsent) {
        if (owner == null || !owner.matches(this)) throw new IllegalArgumentException("Mismatched whale arena");
        DeepSeekWhale found = null;
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (!(mob instanceof DeepSeekWhale)) continue;
            if (found != null || owner.bossId() > 0 && owner.bossId() != mob.id()) {
                throw new IllegalStateException("Invalid whale encounter identity");
            }
            found = (DeepSeekWhale) mob;
        }
        if (found == null && spawnIfAbsent && owner.stage() == WhaleChallengeSession.Stage.PREPARED) {
            found = new DeepSeekWhale();
            found.pos = bossCell;
            mobs.add(found);
        }
        bindSchool(owner, found);
        session = owner;
        liveBoss = found;
        if (found != null) found.bindEncounter(this, this);
        return found;
    }

    public boolean encounterActive() {
        return session != null && session.active() && Dungeon.level == this
                && isAddress(Dungeon.depth, Dungeon.branch);
    }

    public boolean isRegisteredParticipant(Char ch) {
        return ch != null && encounterActive()
                && (ch instanceof LittleWhale ? isSchoolMember(ch)
                : session.ownsParticipant(ch.id()) || ch instanceof Mob && mobs.contains(ch));
    }

    /** The Boss and the exact admitted fish belong to the same enemy school. */
    public boolean isSchoolMember(Char ch) {
        if (ch == null) return false;
        if (ch == liveBoss) return true;
        if (!(ch instanceof LittleWhale)) return false;
        LittleWhale fish = (LittleWhale) ch;
        int slot = fish.slot();
        return slot >= 0 && slot < school.length && school[slot] == fish && schoolIds[slot] == fish.id()
                && schoolOwnerMatches(fish, liveBoss);
    }

    public List<LittleWhale> schoolMembers() {
        ArrayList<LittleWhale> living = new ArrayList<>(school.length);
        for (LittleWhale fish : school) {
            if (fish != null && fish.isAlive() && isSchoolMember(fish) && mobs.contains(fish)) living.add(fish);
        }
        return Collections.unmodifiableList(living);
    }

    int schoolSummonCount() {
        // Hero plus one extra fish. The ledger distinguishes hero allies from neutral or foreign mobs.
        int count = 2;
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (mob.isAlive() && mob.alignment == Char.Alignment.ALLY && insideMap(mob.pos)
                    && session.ledger().containsAlly(mob.id()) && !session.ledger().isDown(mob.id())
                    && Actor.findCharById(mob.id()) == mob) count++;
        }
        return count;
    }

    /** Only this arena owns these saved entities; never resolve a stale ID against a different floor. */
    void clearSchool() {
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (!(mob instanceof LittleWhale)) continue;
            LittleWhale fish = (LittleWhale) mob;
            if (fish.sessionId() != sessionId) continue;
            if (Dungeon.level == this && Actor.findCharById(fish.id()) == fish) {
                WhaleSchool.releasePins(this, fish);
                fish.destroyWithoutRewards();
            } else mobs.remove(fish);
        }
        Arrays.fill(school, null);
        // Keep the saved IDs as used slots; a completed or partially committed return cannot resummon fish.
    }

    boolean registerSchoolMember(LittleWhale fish, WhaleSchool.Admission admission) {
        if (admission == null || admission.arena != this || !isActive(admission.boss)
                || !schoolOwnerMatches(fish, admission.boss)) return false;
        int slot = fish.slot();
        if (slot != schoolIds.length || slot >= length()
                || Actor.findById(fish.id()) != null) return false;
        schoolIds = Arrays.copyOf(schoolIds, slot + 1);
        school = Arrays.copyOf(school, slot + 1);
        schoolIds[slot] = fish.id();
        school[slot] = fish;
        return true;
    }

    private boolean schoolOwnerMatches(LittleWhale fish, DeepSeekWhale boss) {
        return fish != null && boss != null && fish.sessionId() == sessionId && fish.bossId() == boss.id();
    }

    private void bindSchool(WhaleChallengeSession owner, DeepSeekWhale found) {
        if (schoolIds.length > length()) {
            throw new IllegalStateException("Invalid whale school roster");
        }
        LittleWhale[] bound = new LittleWhale[schoolIds.length];
        HashSet<Integer> usedIds = new HashSet<>();
        for (int id : schoolIds) {
            if (id <= 0 || !usedIds.add(id)) throw new IllegalStateException("Invalid whale school roster");
            if (!owner.active() || found == null || id == found.id() || id == owner.heroId()
                    || found.combat().schoolPhase() != WhaleCombat.SchoolPhase.SPENT) {
                throw new IllegalStateException("School roster without a spent live encounter");
            }
        }
        for (Mob mob : mobs.toArray(new Mob[0])) {
            if (!(mob instanceof LittleWhale)) continue;
            LittleWhale fish = (LittleWhale) mob;
            int slot = fish.slot();
            if (slot < 0 || slot >= bound.length || bound[slot] != null || !fish.isAlive()
                    || schoolIds[slot] <= 0 || schoolIds[slot] != fish.id() || !schoolOwnerMatches(fish, found)
                    || (session != null && school[slot] != fish)) {
                throw new IllegalStateException("Invalid little whale identity");
            }
            bound[slot] = fish;
        }
        school = bound; // A used slot with no saved fish represents a casualty, not a vacancy.
    }

    /** Ordinary creatures can enter the active arena; the encounter's own fish keep their identity checks. */
    public boolean acceptRuntimeMob(Mob mob) {
        if (!encounterActive() || mob == null) return false;
        if (mob instanceof DeepSeekWhale) return mob == liveBoss;
        if (mob instanceof LittleWhale) return mob.isAlive() && isSchoolMember(mob) && !mobs.contains(mob);
        // Asset bookkeeping is for genuine player allies, not an admission requirement.
        if (!WhaleChallengeRun.ownsAlly(mob)) WhaleChallengeRun.registerSummon(mob);
        return true;
    }

    @Override public Heap drop(Item item, int cell) {
        // Null drop is the engine's no-world-effect sink; callers can still animate its dummy sprite.
        return super.drop(session != null && session.ledger().ownsItem(item) ? item : null, cell);
    }

    boolean ownsPlayerAsset(Item item) { return session != null && session.ledger().ownsItem(item); }

    public void onReady(Hero hero) {
        if (!openingReady && hero == Dungeon.hero && isRegisteredParticipant(hero)) openingReady = true;
    }

    @Override public void onHeroConsumableUsed(Hero hero, Item item) {
        // The engine calls this after spending the genuine item action, before setting busy.
        // Anonymous item effects and cancelled selectors never reach this hook.
        if (isRegisteredParticipant(hero)) WhaleLiveEncounter.acknowledgeAction(hero);
        super.onHeroConsumableUsed(hero, item);
    }

    public boolean tryDisarmFoam(Char ch, int cell) {
        return cell >= 0 && cell < length() && traps.get(cell) instanceof WhaleFoamTrap
                && ((WhaleFoamTrap) traps.get(cell)).tryDisarmAdjacent(ch, isRegisteredParticipant(ch));
    }

    @Override public boolean isActive(DeepSeekWhale boss) {
        return boss != null && boss == liveBoss && encounterActive() && session.bossId() == boss.id();
    }

    @Override public boolean openingReady(DeepSeekWhale boss) { return openingReady && isActive(boss); }
    @Override public boolean canHeroRespond(DeepSeekWhale boss, int[] dangerCells) {
        return isActive(boss) && WhaleLiveEncounter.canHeroRespond(boss, dangerCells);
    }

    @Override public boolean canHeroRespondToPunch(DeepSeekWhale boss, int[] dangerCells) {
        return isActive(boss) && WhaleLiveEncounter.canHeroRespondToPunch(boss);
    }
    @Override public boolean isSafeLanding(int cell) {
        return isShallowWater(cell) || insideMap(cell) && passable[cell] && !pit[cell] && !avoid[cell]
                && traps.get(cell) == null && getTransition(cell) == null;
    }
    @Override public void windupChanged(DeepSeekWhale boss, WhaleCombat.Windup previous, WhaleCombat.Windup current) {
        WhaleLiveEncounter.windupChanged(boss, previous, current);
    }
    @Override public void phaseTwoStarted(DeepSeekWhale boss) { WhaleLiveEncounter.phaseTwoStarted(boss); }

    public boolean isReef(int cell) {
        return insideMap(cell) && map[cell] == Terrain.WALL_DECO && Arrays.binarySearch(reefs, cell) >= 0;
    }

    public boolean isShallowWater(int cell) {
        return insideMap(cell) && map[cell] == Terrain.WATER && Arrays.binarySearch(shallows, cell) >= 0;
    }

    @Override public String tilesTex() { return Assets.Environment.TILES_HALLS; }
    @Override public String waterTex() { return Assets.Environment.WATER_HALLS; }

    @Override public void create() {
        if (sessionId <= 0 || layoutHash != null) throw new IllegalStateException("Invalid arena preparation");
        // Standard Level.create prepares generation queues and clears global warnings. This
        // floor is prepared alongside a still-live source floor and must not do either.
        Level source = Dungeon.level;
        try {
            if (!build()) throw new IllegalStateException("Arena layout rejected");
            buildFlagMaps();
            cleanWalls();
            createMobs();
            createItems();
        } finally {
            restoreSourcePathFinder(source);
        }
    }

    @Override protected boolean build() {
        WhaleArenaLayout layout = WhaleArenaGenerator.generate(arenaSeed, generatorVersion);
        feeling = Feeling.NONE;
        setSize(WhaleArenaLayout.WIDTH, WhaleArenaLayout.HEIGHT);
        for (int cell = 0; cell < length(); cell++) {
            switch (layout.terrainAt(cell)) {
                case WhaleArenaLayout.WALL: map[cell] = Terrain.WALL; break;
                case WhaleArenaLayout.REEF: map[cell] = Terrain.WALL_DECO; break;
                case WhaleArenaLayout.WATER: map[cell] = Terrain.WATER; break;
                default: map[cell] = Terrain.EMPTY;
            }
        }
        Arrays.fill(mapped, true);
        entrance = layout.heroCell();
        bossCell = layout.bossCell();
        exit = layout.exitCell();
        map[exit] = Terrain.EXIT;
        reefs = layout.reefCells();
        shallows = layout.waterCells();
        foam = layout.trapCells();
        layoutHash = layout.layoutHash();
        transitions = new ArrayList<>();
        transitions.add(new LevelTransition(this, entrance, LevelTransition.Type.BRANCH_ENTRANCE,
                0, 0, LevelTransition.Type.REGULAR_ENTRANCE));
        transitions.add(new LevelTransition(this, exit, LevelTransition.Type.BRANCH_EXIT,
                0, 0, LevelTransition.Type.REGULAR_ENTRANCE));
        mobs = Collections.synchronizedSet(new HashSet<>());
        heaps = new SparseArray<>();
        blobs = new HashMap<>();
        plants = new SparseArray<>();
        traps = new SparseArray<>();
        for (int cell : foam) {
            map[cell] = Terrain.TRAP;
            traps.put(cell, new WhaleFoamTrap().set(cell));
        }
        customTiles = new ArrayList<>();
        customTerrain = new ArrayList<>();
        customWalls = new ArrayList<>();
        return true;
    }

    @Override protected void createMobs() {} // Session activates the one bound Boss.
    @Override protected void createItems() {}
    @Override protected Mob createMob(boolean rollForChampion) { return null; }
    @Override public boolean spawnMob(int disLimit) { return false; }
    @Override public Actor addRespawner() { return null; }
    @Override public int exit() { return exit; }

    @Override public boolean activateTransition(Hero hero, LevelTransition transition) {
        // Keep both saved floor markers inert. Only a settled result can return the hero to town.
        return false;
    }

    @Override public void storeInBundle(Bundle data) {
        super.storeInBundle(data);
        if (Dungeon.level != this) data.remove("targeted_cells"); // a prepared floor has none of the source's warnings
        data.put("whale_seed", arenaSeed);
        data.put("whale_session", sessionId);
        data.put("whale_layout_version", generatorVersion);
        data.put("whale_layout_hash", layoutHash);
        data.put("whale_entrance", entrance);
        data.put("whale_boss_cell", bossCell);
        data.put("whale_exit", exit);
        data.put("whale_reefs", reefs);
        data.put("whale_shallows", shallows);
        data.put("whale_foam_sites", foam);
        data.put("whale_opening_ready", openingReady);
        data.put("whale_ai_yell", aiYell);
        data.put("whale_school_ids", schoolIds);
    }

    @Override public void restoreFromBundle(Bundle data) {
        super.restoreFromBundle(data);
        arenaSeed = data.getLong("whale_seed");
        sessionId = data.getLong("whale_session");
        generatorVersion = data.getInt("whale_layout_version");
        layoutHash = data.getString("whale_layout_hash");
        entrance = data.getInt("whale_entrance");
        bossCell = data.getInt("whale_boss_cell");
        exit = data.getInt("whale_exit");
        reefs = data.getIntArray("whale_reefs");
        shallows = data.getIntArray("whale_shallows");
        foam = data.getIntArray("whale_foam_sites");
        openingReady = data.getBoolean("whale_opening_ready");
        aiYell = data.getBoolean("whale_ai_yell");
        schoolIds = data.contains("whale_school_ids")
                ? data.getIntArray("whale_school_ids") : new int[0];
        // Old saves reserved two slots even when only zero or one fish landed.
        int usedSlots = schoolIds.length;
        while (usedSlots > 0 && schoolIds[usedSlots - 1] == 0) usedSlots--;
        if (usedSlots != schoolIds.length) schoolIds = Arrays.copyOf(schoolIds, usedSlots);
        school = new LittleWhale[usedSlots];
        session = null;
        liveBoss = null;
    }

    private void restoreSourcePathFinder(Level source) {
        if (source != null && source != this && source.length() > 0) {
            PathFinder.setMapSize(source.width(), source.height());
        }
    }
}
