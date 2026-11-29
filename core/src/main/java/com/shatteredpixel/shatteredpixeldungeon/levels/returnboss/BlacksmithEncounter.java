package com.shatteredpixel.shatteredpixeldungeon.levels.returnboss;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.BlacksmithSteam;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.BlacksmithOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.Radiation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ReturnBlacksmith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.returnboss.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.*;

/** Saved encounter state, independent of the completed ordinary boss's state machine. */
public class BlacksmithEncounter implements Bundlable {
    public static final int AVAILABLE = 0, PHASE_ONE = 1, PHASE_TWO = 2, OVERLOAD = 3, COMPLETED = 4;
    public static final int CHIEFTAIN = 0, SPIDER = 1, MECH = 2, BAT = 3, TURRET = 4;
    public long encounterId;
    private BlacksmithArena arena;
    private int phase;
    private int deadRoles;
    private int[] roleIds = new int[5];
    private int[] closedCells = new int[0], previousTiles = new int[0];
    private boolean rewarded;
    private boolean cleaning;
    private final List<FleshEvent> pendingFlesh = new ArrayList<>();
    private final Set<Integer> recordedDeaths = new HashSet<>();
    private int eventSequence;
    private float dustTurnLeft = Actor.TICK;
    private transient Actor npcRetry;

    public BlacksmithEncounter() {}
    public BlacksmithEncounter(BlacksmithArena arena) { this.arena = arena; }
    public void bind(BlacksmithArena arena) { this.arena = arena; }
    public static BlacksmithEncounter current() {
        return Dungeon.level instanceof BlacksmithArena
                ? ((BlacksmithArena) Dungeon.level).blacksmithEncounter() : null;
    }
    public long id() { return encounterId; }
    public int phase() { return phase; }
    public boolean active() { return phase >= PHASE_ONE && phase <= OVERLOAD && !cleaning; }
    public boolean cleaningUp() { return cleaning; }
    public BlacksmithArena arena() { return arena; }

    public List<BlacksmithBossMob> participants() {
        List<BlacksmithBossMob> result = new ArrayList<>();
        if (arena == null || arena.level().mobs == null || encounterId == 0) return result;
        for (Mob mob : arena.level().mobs.toArray(new Mob[0])) {
            if (mob instanceof BlacksmithBossMob && ((BlacksmithBossMob) mob).encounterId == encounterId)
                result.add((BlacksmithBossMob) mob);
        }
        return result;
    }
    public boolean owns(Mob mob) {
        if (mob == null || encounterId == 0) return false;
        if (mob instanceof BlacksmithBossMob) return ((BlacksmithBossMob) mob).encounterId == encounterId;
        BlacksmithOwned marker = mob.buff(BlacksmithOwned.class);
        return marker != null && marker.encounterId == encounterId;
    }
    public boolean isRoleAlive(int role) {
        if (role < 0 || role >= roleIds.length) return false;
        if ((deadRoles & (1 << role)) != 0) return false;
        for (BlacksmithBossMob mob : participants()) if (mob.role == role && mob.isAlive()) return true;
        // Missing links during restoration are not proof of a participant's death.
        return roleIds[role] != 0;
    }

    public boolean tryStart(Hero hero) {
        if (arena == null || arena.level() != Dungeon.level || phase != AVAILABLE || arena.level().locked) return false;
        Char combatant = arena.standaloneCombatant();
        if (combatant == null) {
            if (Dungeon.branch != 0 || Dungeon.depth != 15 || !arena.ordinaryBossDefeated()
                    || hero == null || !hero.isAlive() || hero.belongings.getItem(Amulet.class) == null) return false;
            combatant = hero;
        } else if (!Dungeon.isChallenged(Challenges.TEST_MODE) || !(combatant instanceof Mob)
                || combatant.alignment != Char.Alignment.ALLY || !combatant.isAlive()
                || Actor.findById(combatant.id()) != combatant || !arena.level().mobs.contains(combatant)) {
            return false;
        }
        List<Char> arrivals = new ArrayList<>();
        if (!arena.containsCombatCell(combatant.pos) || closesCell(combatant.pos)) arrivals.add(combatant);
        for (Mob mob : arena.level().mobs.toArray(new Mob[0]))
            if (mob != combatant && mob.alignment == Char.Alignment.ALLY && mob.isAlive()
                    && (!arena.containsCombatCell(mob.pos) || closesCell(mob.pos))) arrivals.add(mob);
        Set<Integer> reserved = new HashSet<>();
        Map<Char, Integer> moves = new LinkedHashMap<>();
        for (Char ch : arrivals) {
            int cell = arena.findSpawnCell(arena.safeArrivalCell(), Char.hasProp(ch, Char.Property.LARGE), reserved);
            if (cell < 0) return false;
            reserved.add(cell); moves.put(ch, cell);
        }
        GnollChieftain chief = new GnollChieftain();
        BlacksmithBossMob[] first = {chief, new ExperimentalJumpingSpider()};
        int[] cells = planSpawns(first, reserved);
        if (cells == null) return false;
        do { encounterId = Random.Long(); } while (encounterId == 0);
        phase = PHASE_ONE;
        for (Map.Entry<Char, Integer> move : moves.entrySet()) {
            move.getKey().pos = move.getValue();
            if (move.getKey().sprite != null) move.getKey().sprite.place(move.getValue());
        }
        closeEntrances();
        arena.lockReturnArena();
        spawnBatch(first, cells);
        spawnMinion(new GnollChieftain.SummonedBrute(), chief.pos);
        spawnMinion(new GnollChieftain.SummonedBrute(), chief.pos);
        spawnMinion(new GnollChieftain.SummonedShaman(), chief.pos);
        refreshHealthBar();
        refreshMusic();
        if (Game.scene() instanceof GameScene) Dungeon.observe();
        announceBySmith("started");
        return true;
    }

    private int[] planSpawns(BlacksmithBossMob[] batch, Set<Integer> reserved) {
        int[] cells = new int[batch.length];
        Level level = arena.level();
        int center = level.length() / 2;
        for (int i = 0; i < batch.length; i++) {
            int near = center + (i - batch.length / 2) * 4;
            cells[i] = arena.findSpawnCell(near, Char.hasProp(batch[i], Char.Property.LARGE), reserved);
            if (cells[i] < 0) return null;
            reserved.add(cells[i]);
        }
        return cells;
    }
    private void spawnBatch(BlacksmithBossMob[] batch, int[] cells) {
        for (int i = 0; i < batch.length; i++) {
            BlacksmithBossMob mob = batch[i];
            mob.encounterId = encounterId;
            mob.pos = cells[i];
            mob.state = mob.HUNTING;
            roleIds[mob.role] = mob.id();
            addMob(mob);
        }
    }
    private void addMob(Mob mob) {
        GameScene.add(mob);
        if (Actor.findById(mob.id()) != mob) Actor.add(mob);
    }
    public Mob spawnMinion(Mob mob, int near) {
        if (!active()) return null;
        int cell = arena.findSpawnCell(near, Char.hasProp(mob, Char.Property.LARGE));
        if (cell < 0) return null;
        BlacksmithOwned owned = Buff.affect(mob, BlacksmithOwned.class);
        owned.encounterId = encounterId;
        mob.EXP = 0;
        mob.maxLvl = -2;
        mob.pos = cell;
        mob.state = mob.HUNTING;
        addMob(mob);
        return mob;
    }

    public void participantDied(BlacksmithBossMob mob) {
        if (!active() || mob.encounterId != encounterId || mob.role < 0 || mob.role >= roleIds.length
                || roleIds[mob.role] != mob.id()) return;
        deadRoles |= 1 << mob.role;
    }
    /** Called only after destroy(), not Actor.remove() used by restoration or Stasis. */
    public void participantDestroyed(BlacksmithBossMob mob) {
        if (mob == null || arena == null || mob.HP > 0
                || Actor.findById(mob.id()) == mob || arena.level().mobs.contains(mob)) return;
        participantDied(mob);
    }
    public void participantDamaged(BlacksmithBossMob mob, int damage) {
        if (!active() || mob.encounterId != encounterId || damage <= 0 || mob.role < 0 || mob.role >= 5) return;
        LockedFloor floor = Dungeon.hero == null ? null : Dungeon.hero.buff(LockedFloor.class);
        if (floor != null) floor.addTime(damage * .33f);
        if (mob.role == MECH) onMechHealthChanged();
    }
    public void onMechHealthChanged() {
        if (phase != PHASE_TWO) return;
        for (BlacksmithBossMob mob : participants()) if (mob.role == MECH) {
            if (mob.HP < 500 || (!isRoleAlive(BAT) && !isRoleAlive(TURRET) && mob.HP <= 1000)) {
                phase = OVERLOAD;
                mob.beforePhaseRecovery();
                ((BSOmega) mob).enterOverload();
                deadRoles &= ~(1 << MECH);
                GLog.w(Messages.get(ReturnBlacksmith.class, "overload"));
            }
            break;
        }
    }
    public void onCharDied(Char deceased, Object cause) {
        // Unirradiated deaths have no Radiation buff to remember that their roll already ran.
        if (!active() || deceased == null || recordedDeaths.contains(deceased.id())) return;
        for (BlacksmithBossMob mob : participants()) {
            if (!(mob instanceof GnollChieftain)) mob.onEncounterDeath(deceased, cause);
        }
        Radiation.DeathSnapshot death = Radiation.recordDeath(deceased, cause, this);
        if (death != null && recordedDeaths.add(death.deceasedId)) {
            FleshEvent event = new FleshEvent();
            event.death = death;
            event.sequence = ++eventSequence;
            event.buffs = DeformedFlesh.snapshotBuffs(deceased);
            pendingFlesh.add(event);
        }
    }

    /** Called by the neutral operator on the actor thread, never by rendering callbacks. */
    public void update(float elapsed) {
        if (!active() || Dungeon.level != arena.level()) return;
        resolveDeaths();
        if (phase == PHASE_ONE || isRoleAlive(MECH)) {
            dustTurnLeft -= Math.max(0, elapsed);
            if (dustTurnLeft <= 0) {
                dustTurnLeft = Actor.TICK;
                Set<Char> targets = new HashSet<>(arena.level().mobs);
                if (Dungeon.hero != null) targets.add(Dungeon.hero);
                for (Char target : targets) {
                    if (target.isAlive() && arena.containsCombatCell(target.pos)
                            && (target == Dungeon.hero || target.alignment == Char.Alignment.ALLY)
                            && target.buff(Burning.class) != null && !Radiation.timePaused(target)) {
                        Radiation.exposeToBurningDust(target, encounterId);
                    }
                }
            }
        }
        if (phase == PHASE_ONE && (deadRoles & 3) == 3) {
            BlacksmithBossMob[] second = {new BSOmega(), new SonicBat(), new DarkGoldTurret()};
            int[] cells = planSpawns(second, new HashSet<>());
            if (cells != null) {
                phase = PHASE_TWO;
                spawnBatch(second, cells);
                announceBySmith("phase_two");
            }
        }
        onMechHealthChanged();
        if (phase == OVERLOAD && (deadRoles & (1 << MECH)) != 0) finishVictory();
        refreshHealthBar();
    }

    private void resolveDeaths() {
        for (FleshEvent event : new ArrayList<>(pendingFlesh)) {
            if (Actor.findById(event.death.deceasedId) != null) continue;
            if (!event.death.spawnFlesh) { pendingFlesh.remove(event); continue; }
            boolean large = DeformedFlesh.snapshotNeedsLargeSpace(event.buffs);
            int cell = arena.findSpawnCell(event.death.cell, large);
            if (cell < 0) continue;
            DeformedFlesh flesh = new DeformedFlesh();
            flesh.encounterId = encounterId;
            flesh.pos = cell;
            flesh.inheritBuffs(event.buffs);
            addMob(flesh);
            pendingFlesh.remove(event);
        }
    }

    private void announceBySmith(String key) {
        for (Mob mob : arena.level().mobs.toArray(new Mob[0])) {
            if (mob instanceof ReturnBlacksmith && mob.isAlive()) {
                mob.yell(Messages.get(mob, key));
                return;
            }
        }
    }

    public void ensureNpc() {
        if (arena == null || Dungeon.level != arena.level() || Dungeon.branch != 0 || Dungeon.depth != 15
                || !arena.ordinaryBossDefeated() || phase == COMPLETED) return;
        refreshHealthBar();
        for (Mob mob : arena.level().mobs.toArray(new Mob[0])) if (mob instanceof ReturnBlacksmith) {
            if (npcRetry != null) { Actor.remove(npcRetry); npcRetry = null; }
            return;
        }
        Level level = arena.level();
        int entrance = level.entrance();
        for (int y = Math.max(0, entrance / level.width() - 1); y <= Math.min(level.height() - 1, entrance / level.width() + 1); y++)
            for (int x = Math.max(0, entrance % level.width() - 1); x <= Math.min(level.width() - 1, entrance % level.width() + 1); x++) {
                int cell = x + y * level.width();
                if (cell == entrance || !level.passable[cell] || level.pit[cell] || Actor.findChar(cell) != null) continue;
                boolean occupied = false;
                for (Mob mob : level.mobs.toArray(new Mob[0])) if (mob.pos == cell) { occupied = true; break; }
                if (occupied || !clearNpcSpawnHeap(level, cell)) continue;
                ReturnBlacksmith smith = new ReturnBlacksmith(); smith.pos = cell; addMob(smith); return;
            }
        if (npcRetry == null || Actor.findById(npcRetry.id()) != npcRetry) {
            npcRetry = new NpcRetry();
            Actor.addDelayed(npcRetry, Actor.TICK);
        }
    }

    private boolean clearNpcSpawnHeap(Level level, int cell) {
        Heap heap = level.heaps.get(cell);
        if (heap == null) return true;
        if (heap.type != Heap.Type.HEAP) return false;

        for (int offset : PathFinder.NEIGHBOURS8) {
            int dest = cell + offset;
            if (!level.insideMap(dest) || !level.passable[dest] || level.pit[dest]
                    || level.heaps.get(dest) != null || Actor.findChar(dest) != null) continue;
            // Relocate the pile intact rather than generating a new drop or activating the tile.
            level.heaps.remove(cell);
            heap.pos = dest;
            level.heaps.put(dest, heap);
            if (heap.sprite != null) {
                heap.sprite.place(dest);
                heap.sprite.drop(cell);
            }
            return true;
        }
        return false;
    }

    private class NpcRetry extends Actor {
        @Override protected boolean act() {
            if (Dungeon.level != arena.level() || phase == COMPLETED) {
                Actor.remove(this);
                return true;
            }
            ensureNpc();
            if (npcRetry == this) spendConstant(TICK);
            return true;
        }
    }

    private void closeEntrances() {
        Level level = arena.level();
        Set<Integer> cells = new LinkedHashSet<>();
        if (level.transitions != null) for (LevelTransition transition : level.transitions) cells.add(transition.cell());
        for (int cell : arena.returnGateCells()) cells.add(cell);
        closedCells = new int[cells.size()]; previousTiles = new int[cells.size()];
        int index = 0;
        for (int cell : cells) {
            closedCells[index] = cell; previousTiles[index++] = level.map[cell];
            Level.set(cell, Terrain.WALL, level);
            GameScene.updateMap(cell);
        }
    }
    private boolean closesCell(int cell) {
        if (arena.level().transitions != null)
            for (LevelTransition transition : arena.level().transitions) if (transition.cell() == cell) return true;
        for (int gate : arena.returnGateCells()) if (gate == cell) return true;
        return false;
    }
    public void finishVictory() {
        if (phase != OVERLOAD || rewarded || (deadRoles & (1 << MECH)) == 0) return;
        phase = COMPLETED;
        cleaning = true;
        try {
            pendingFlesh.clear();
            Radiation.clearEncounter(encounterId);
            BlacksmithSteam.clearEncounter(encounterId);
            Char held = Stasis.getStasisAlly();
            if (held instanceof Mob && owns((Mob) held)) {
                Stasis.discardHeldAlly((Mob) held);
                TargetedCell.clear(held);
                ((Mob) held).destroyWithoutRewards();
            }
            for (Mob mob : arena.level().mobs.toArray(new Mob[0])) if (owns(mob)) {
                TargetedCell.clear(mob);
                mob.destroyWithoutRewards();
            }
            for (int i = 0; i < closedCells.length; i++) {
                Level.set(closedCells[i], previousTiles[i], arena.level());
                GameScene.updateMap(closedCells[i]);
            }
            arena.unlockReturnArena();
            BossHealthBar.assignBoss(null);
            rewarded = true;
            if (Statistics.bossScores == null || Statistics.bossScores.length < 8)
                Statistics.bossScores = Arrays.copyOf(Statistics.bossScores == null ? new double[0] : Statistics.bossScores, 10);
            Statistics.bossScores[7] += 10000;
            Badges.validateBack();
            refreshMusic();
            GLog.p(Messages.get(ReturnBlacksmith.class, "victory"));
        } finally { cleaning = false; }
    }

    public void restoreRuntimeLinks() {
        if (arena == null) return;
        for (BlacksmithBossMob mob : participants()) if (mob.role >= 0 && mob.role < roleIds.length && roleIds[mob.role] == 0)
            roleIds[mob.role] = mob.id();
        refreshHealthBar();
    }

    private void refreshHealthBar() {
        if (!active() || arena == null || Dungeon.level != arena.level()) return;
        BlacksmithBossMob selected = null;
        for (BlacksmithBossMob mob : participants()) {
            if (!mob.isAlive()) continue;
            if (phase == PHASE_ONE && (mob.role == CHIEFTAIN
                    || mob.role == SPIDER && selected == null)) selected = mob;
            else if (phase >= PHASE_TWO && mob.role == MECH) selected = mob;
        }
        if (selected != null) {
            BossHealthBar.assignBoss(selected);
            BossHealthBar.bleed(phase == OVERLOAD || selected instanceof GnollChieftain
                    && ((GnollChieftain) selected).isEnraged());
        }
    }
    public boolean playMusicIfActive() {
        if (!active()) return false;
        Music.INSTANCE.play(Assets.Music.RETURN_BLACKSMITH_BOSS, true);
        return true;
    }

    private void refreshMusic() {
        Scene scene = Game.scene();
        if (!(scene instanceof GameScene)) return;
        Level level = arena.level();
        Game.runOnRenderThread(() -> {
            if (Game.scene() == scene && Dungeon.level == level) level.playLevelMusic();
        });
    }
    @Override public void storeInBundle(Bundle bundle) {
        bundle.put("version", 1);
        bundle.put("encounter", encounterId);
        bundle.put("phase", phase);
        bundle.put("dead", deadRoles);
        bundle.put("roles", roleIds);
        bundle.put("rewarded", rewarded);
        bundle.put("closed_cells", closedCells);
        bundle.put("previous_tiles", previousTiles);
        bundle.put("pending_flesh", pendingFlesh);
        bundle.put("recorded_deaths", recordedDeaths.stream().mapToInt(Integer::intValue).toArray());
        bundle.put("event_sequence", eventSequence);
        bundle.put("dust_turn_left", dustTurnLeft);
    }
    @Override public void restoreFromBundle(Bundle bundle) {
        encounterId = bundle.getLong("encounter");
        phase = bundle.getInt("phase");
        deadRoles = bundle.getInt("dead");
        int[] saved = bundle.contains("roles") ? bundle.getIntArray("roles") : null;
        roleIds = saved == null ? new int[5] : Arrays.copyOf(saved, 5);
        rewarded = bundle.getBoolean("rewarded");
        closedCells = bundle.contains("closed_cells") ? bundle.getIntArray("closed_cells") : new int[0];
        previousTiles = bundle.contains("previous_tiles") ? bundle.getIntArray("previous_tiles") : new int[0];
        if (closedCells == null) closedCells = new int[0];
        if (previousTiles == null) previousTiles = new int[0];
        if (previousTiles.length != closedCells.length) { closedCells = new int[0]; previousTiles = new int[0]; }
        pendingFlesh.clear();
        if (bundle.contains("pending_flesh"))
            for (Bundlable event : bundle.getCollection("pending_flesh")) if (event instanceof FleshEvent) pendingFlesh.add((FleshEvent)event);
        recordedDeaths.clear();
        int[] deaths = bundle.contains("recorded_deaths") ? bundle.getIntArray("recorded_deaths") : null;
        if (deaths != null) for (int id : deaths) recordedDeaths.add(id);
        eventSequence = bundle.getInt("event_sequence");
        dustTurnLeft = bundle.contains("dust_turn_left") ? bundle.getFloat("dust_turn_left") : Actor.TICK;
    }

    public static class FleshEvent implements Bundlable {
        Radiation.DeathSnapshot death;
        Bundle buffs;
        int sequence;
        @Override public void storeInBundle(Bundle bundle) {
            bundle.put("death", death); bundle.put("buffs", buffs); bundle.put("sequence", sequence);
        }
        @Override public void restoreFromBundle(Bundle bundle) {
            death = (Radiation.DeathSnapshot) bundle.get("death");
            buffs = bundle.getBundle("buffs"); sequence = bundle.getInt("sequence");
        }
    }
}
