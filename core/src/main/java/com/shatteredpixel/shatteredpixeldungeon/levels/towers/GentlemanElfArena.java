package com.shatteredpixel.shatteredpixeldungeon.levels.towers;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Drunkenness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Exhilaration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElf;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.GentlemanElfIllusion;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.ElfWineCup;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashSet;

/** Single owner for the gentleman encounter's global clock and derived entities. */
public class GentlemanElfArena extends Actor implements ElfWineCup.Listener {
	public interface Host {
		GentlemanElf boss();
		Iterable<Char> characters();
		void warnBanquet(int turnsUntilResolution);
		default void resolveBanquet(Iterable<Char> targets) { }
		boolean respawnCup();
		default Actor actorById(int id) { return Actor.findById(id); }
		default void onCupDestroyed(Char lastHit) { }
		default void spawnIllusions() { }
		default boolean heroIsEncounterDrunk() { return GentlemanElf.isEncounterDrunk(Dungeon.hero); }
		default boolean spawnIllusion() { return false; }
		default void showTrueBodyHint() { }
	}
	private static final String BANQUET = "gentleman_banquet_turns";
	private static final String BANQUET_COOLDOWN = "gentleman_banquet_cooldown";
	private static final String ACTIVE = "gentleman_arena_active";
	private static final String CUP = "gentleman_cup_id";
	private static final String CUP_RESPAWN = "gentleman_cup_respawn_turns";
	private static final String BOSS = "gentleman_boss_id";
	private static final String ILLUSIONS = "gentleman_illusion_ids";
	private static final String DRUNK_TICKS = "gentleman_drunk_ticks";
	private static final String FINAL_ILLUSION_ENTRY = "gentleman_final_illusion_entry";
	private static final String CLOCK = "gentleman_arena_clock";
	private static final int MIN_BANQUET_COOLDOWN = 5;
	private static final int MAX_BANQUET_COOLDOWN = 20;
	private static final int BANQUET_DAMAGE = 5;
	private static final int FINAL_ILLUSION_INTERVAL = 30;
	private float banquetTurns;
	private int banquetCooldown = MAX_BANQUET_COOLDOWN;
	private boolean active = true;
	private int cupId = -1;
	private float cupRespawnTurns = -1;
	private int bossId = -1;
	private int[] illusionIds = new int[0];
	private float drunkTicks;
	private float clockTime = Actor.absoluteTime();
	private boolean finalIllusionEntryHandled;
	private transient Host host;
	private transient boolean recoverMissingIllusions;
	private transient boolean missingFinalIllusionEntryState;

	public GentlemanElfArena() { actPriority = -25; spend(TICK); }
	public GentlemanElfArena(Host host) {
		this();
		banquetCooldown = rollBanquetCooldown();
		bind(host);
	}
	public void bind(Host value) {
		host = value;
		bossId = value == null || value.boss() == null ? bossId : value.boss().id();
		if (missingFinalIllusionEntryState && value != null && value.boss() != null
				&& isFinalPhase(value.boss().phase())) finalIllusionEntryHandled = true;
		missingFinalIllusionEntryState = false;
		rebindDerivedEntities();
	}
	public static int illusionIntervalForPhase(GentlemanElf.Phase phase) {
		if (phase == GentlemanElf.Phase.FINAL_DUEL || phase == GentlemanElf.Phase.BERSERK)
			return FINAL_ILLUSION_INTERVAL;
		if (phase == GentlemanElf.Phase.TOAST_GAME || phase == GentlemanElf.Phase.CUP_CONTEST) return 10;
		return 0;
	}
	public static boolean shouldSpawnOnDrunkennessGain(GentlemanElf.Phase phase) {
		return phase == GentlemanElf.Phase.TOAST_GAME || phase == GentlemanElf.Phase.CUP_CONTEST
				|| isFinalPhase(phase);
	}
	private static boolean isFinalPhase(GentlemanElf.Phase phase) {
		return phase == GentlemanElf.Phase.FINAL_DUEL || phase == GentlemanElf.Phase.BERSERK;
	}
	public void onHeroDrunkennessGained(Hero hero) {
		if (!active || host == null || host.boss() == null || hero == null || !hero.isAlive()) return;
		advanceClock(false);
		GentlemanElf.Phase phase = host.boss().phase();
		if (isFinalPhase(phase)) {
			if (!finalIllusionEntryHandled) onFinalPhaseEntered();
			else {
				drunkTicks = 0;
				spawnIllusionIfAllowed();
			}
		} else if (shouldSpawnOnDrunkennessGain(phase)) {
			drunkTicks = 0;
			spawnIllusionIfAllowed();
		}
	}
	public void onFinalPhaseEntered() {
		if (!active || finalIllusionEntryHandled) return;
		advanceClock(false);
		finalIllusionEntryHandled = true;
		drunkTicks = 0;
		spawnIllusionIfAllowed();
	}
	private void spawnIllusionIfAllowed() {
		if (livingIllusionCount() < 3) spawnPeriodicIllusion();
	}
	public int drunkTicksForTest() { return (int) drunkTicks; }
	public int banquetTurns() { return (int) banquetTurns; }
	/** True once the global banquet timer is charged; the boss owns release timing. */
	public boolean banquetReady() { return banquetTurns >= banquetCooldown; }
	/** Called only after the boss has completed the banquet skill. */
	public void banquetResolved() {
		advanceClock();
		banquetTurns = 0;
		banquetCooldown = rollBanquetCooldown();
	}
	public void warnBanquetNow() { if (host != null) host.warnBanquet(1); }
	public void resolveBanquetNow() {
		if (host == null || !banquetReady()) return;
		LinkedHashSet<Char> targets = new LinkedHashSet<>();
		for (Char ch : host.characters()) {
			if (ch != null && ch.isAlive() && ch != host.boss()
					&& !(ch instanceof GentlemanElfIllusion)
					&& !(ch instanceof ElfWineCup)
					&& TowerBoss.isPlayerSideTarget(ch)) targets.add(ch);
		}
		for (Char target : targets) {
			target.damage(BANQUET_DAMAGE, this, DamageTag.MAGICAL);
			Buff.affect(target, Vertigo.class, 3f);
			Buff.affect(target, Weakness.class, 3f);
		}
		host.resolveBanquet(targets);
	}
	public int cupId() { return cupId; }
	public ElfWineCup cup() {
		Actor actor = actorById(cupId);
		return actor instanceof ElfWineCup && ((ElfWineCup) actor).isAlive()
				? (ElfWineCup) actor : null;
	}
	public void cupId(int id) { cupId = id; if (id >= 0) cupRespawnTurns = -1; }
	public int cupRespawnTurns() { return (int) Math.ceil(cupRespawnTurns); }
	public int bossId() { return bossId; }
	public int[] illusionIds() { return illusionIds.clone(); }
	public void illusionIds(int[] ids) { illusionIds = ids == null ? new int[0] : ids.clone(); }
	public int livingIllusionCount() {
		int count = 0;
		for (int id : illusionIds) {
			Actor actor = actorById(id);
			if (actor instanceof GentlemanElfIllusion && ((GentlemanElfIllusion) actor).isAlive()) count++;
		}
		return count;
	}
	public boolean hasIllusions() { return livingIllusionCount() > 0; }
	public void pruneIllusions() {
		ArrayList<Integer> valid = new ArrayList<>();
		for (int id : illusionIds) {
			Actor actor = actorById(id);
			if (actor instanceof GentlemanElfIllusion && ((GentlemanElfIllusion) actor).isAlive()) valid.add(id);
		}
		illusionIds = new int[valid.size()];
		for (int i = 0; i < valid.size(); i++) illusionIds[i] = valid.get(i);
	}
	public void spawnCupNow() {
		if (cupId < 0 && host != null) cupRespawnTurns = host.respawnCup() ? -1 : 0;
	}
	public void spawnIllusionsNow() { if (host != null) host.spawnIllusions(); }
	public void stop() {
		com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell.clear(this);
		active = false;
	}
	public boolean active() { return active; }
	@Override protected boolean act() {
		if (!active) { diactivate(); return true; }
		if (host == null || host.boss() == null) { active = false; diactivate(); return true; }
		if (!host.boss().isAlive()) { cleanup(); diactivate(); return true; }
		advanceClock();
		host.boss().updateEncounterClock();
		if (host.boss().phase() == GentlemanElf.Phase.MIRROR_TEST) host.showTrueBodyHint();
		if (cupRespawnTurns == 0 && cupId < 0 && host.respawnCup()) cupRespawnTurns = -1;
		if (recoverMissingIllusions) {
			host.spawnIllusions();
			recoverMissingIllusions = host.boss().phase() == GentlemanElf.Phase.MIRROR_TEST
					&& livingIllusionCount() == 0;
		}
		spend(TICK);
		return true;
	}
	private void advanceClock() {
		advanceClock(true);
	}
	private void advanceClock(boolean countDrunkenness) {
		float now = Actor.absoluteTime();
		float elapsed = Math.max(0, now - clockTime);
		clockTime = now;
		if (elapsed == 0 || !active || host == null || host.boss() == null) return;
		GentlemanElf.Phase phase = host.boss().phase();
		int illusionInterval = illusionIntervalForPhase(phase);
		if (countDrunkenness && illusionInterval > 0 && host.heroIsEncounterDrunk()) {
			drunkTicks += elapsed;
			if (drunkTicks >= illusionInterval) {
				drunkTicks %= illusionInterval;
				spawnIllusionIfAllowed();
			}
		} else drunkTicks = 0;
		banquetTurns = Math.min(banquetCooldown, banquetTurns + elapsed);
		if (cupRespawnTurns > 0) cupRespawnTurns = Math.max(0, cupRespawnTurns - elapsed);
	}
	private void spawnPeriodicIllusion() {
		if (host.spawnIllusion() || Dungeon.level == null) return;
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int cell = 0; cell < Dungeon.level.length(); cell++) {
			if (!Dungeon.level.passable[cell] || Dungeon.level.solid[cell]
					|| Actor.findChar(cell) != null) continue;
			if (Dungeon.level instanceof TowerBossLevel
					&& !((TowerBossLevel) Dungeon.level).isBossArenaCell(cell)) continue;
			candidates.add(cell);
		}
		if (candidates.isEmpty()) return;
		GentlemanElfIllusion illusion = new GentlemanElfIllusion(host.boss());
		illusion.pos = Random.element(candidates);
		GameScene.add(illusion, 1f);
		int[] next = java.util.Arrays.copyOf(illusionIds, illusionIds.length + 1);
		next[next.length - 1] = illusion.id();
		illusionIds = next;
	}
	public boolean actForTest() { return act(); }
	@Override public void onCupDestroyed(ElfWineCup cup, Char lastHit) {
		if (cupRespawnTurns >= 0) return;
		if (cupId >= 0 && (cup == null || cup.id() != cupId)) return;
		advanceClock();
		cupId = -1;
		cupRespawnTurns = 20;
		if (host != null) host.onCupDestroyed(lastHit);
	}
	public void cancelCup() {
		Actor actor = actorById(cupId);
		if (actor instanceof ElfWineCup) ((ElfWineCup) actor).dismiss();
		cupId = -1;
		cupRespawnTurns = -1;
	}
	public void clearIllusions() {
		for (int id : illusionIds) {
			Actor actor = actorById(id);
			if (actor instanceof GentlemanElfIllusion) ((GentlemanElfIllusion) actor).dismiss();
		}
		illusionIds = new int[0];
	}
	public void cleanup() {
		if (host != null && host.boss() != null) host.boss().clearEncounterWine();
		cancelCup(); clearIllusions(); stop();
	}
	private void rebindDerivedEntities() {
		Actor cupActor = actorById(cupId);
		if (cupActor instanceof ElfWineCup) {
			((ElfWineCup) cupActor).listener(this);
		}
		else {
			if (cupId >= 0) cupId = -1;
			if (host != null && host.boss() != null
					&& host.boss().phase() == GentlemanElf.Phase.CUP_CONTEST && cupRespawnTurns < 0) {
				cupRespawnTurns = 0;
			}
		}
		GentlemanElf boss = host == null ? null : host.boss();
		ArrayList<Integer> valid = new ArrayList<>();
		for (int id : illusionIds) {
			Actor actor = actorById(id);
			if (actor instanceof GentlemanElfIllusion && actor != null) {
				((GentlemanElfIllusion) actor).owner(boss);
				valid.add(id);
			}
		}
		illusionIds = new int[valid.size()];
		for (int i = 0; i < valid.size(); i++) illusionIds[i] = valid.get(i);
		recoverMissingIllusions = host != null && host.boss() != null
				&& host.boss().phase() == GentlemanElf.Phase.MIRROR_TEST
				&& illusionIds.length == 0;
	}
	private Actor actorById(int id) {
		Actor actor = host == null ? null : host.actorById(id);
		return actor == null ? Actor.findById(id) : actor;
	}
	@Override public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BANQUET, banquetTurns);
		bundle.put(BANQUET_COOLDOWN, banquetCooldown);
		bundle.put(ACTIVE, active);
		bundle.put(CUP, cupId);
		bundle.put(CUP_RESPAWN, cupRespawnTurns);
		bundle.put(BOSS, bossId);
		bundle.put(ILLUSIONS, illusionIds);
		bundle.put(DRUNK_TICKS, drunkTicks);
		bundle.put(FINAL_ILLUSION_ENTRY, finalIllusionEntryHandled);
		bundle.put(CLOCK, clockTime);
	}
	@Override public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		banquetCooldown = bundle.contains(BANQUET_COOLDOWN)
				? Math.max(MIN_BANQUET_COOLDOWN,
						Math.min(MAX_BANQUET_COOLDOWN, bundle.getInt(BANQUET_COOLDOWN)))
				: MAX_BANQUET_COOLDOWN;
		banquetTurns = Math.max(0, Math.min(banquetCooldown, bundle.getFloat(BANQUET)));
		active = !bundle.contains(ACTIVE) || bundle.getBoolean(ACTIVE);
		cupId = bundle.contains(CUP) ? bundle.getInt(CUP) : -1;
		cupRespawnTurns = bundle.contains(CUP_RESPAWN) ? Math.max(-1, Math.min(20, bundle.getFloat(CUP_RESPAWN))) : -1;
		bossId = bundle.contains(BOSS) ? bundle.getInt(BOSS) : -1;
		illusionIds = bundle.getIntArray(ILLUSIONS);
		if (illusionIds == null) illusionIds = new int[0];
		drunkTicks = Math.max(0, Math.min(FINAL_ILLUSION_INTERVAL - 1, bundle.getFloat(DRUNK_TICKS)));
		clockTime = bundle.contains(CLOCK) ? bundle.getFloat(CLOCK) : Actor.absoluteTime();
		missingFinalIllusionEntryState = !bundle.contains(FINAL_ILLUSION_ENTRY);
		finalIllusionEntryHandled = !missingFinalIllusionEntryState
				&& bundle.getBoolean(FINAL_ILLUSION_ENTRY);
	}

	private static int rollBanquetCooldown() {
		return Random.IntRange(MIN_BANQUET_COOLDOWN, MAX_BANQUET_COOLDOWN);
	}
}
