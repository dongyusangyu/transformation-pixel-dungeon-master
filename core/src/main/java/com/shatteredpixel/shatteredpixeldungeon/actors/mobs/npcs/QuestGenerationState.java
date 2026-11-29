package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom;
import com.watabou.utils.Random;

import java.util.function.Consumer;

/**
 * Shared task activation decisions and the live level transaction snapshot.
 * Reward objects remain the original instances instead of being serialized
 * and recreated during a rejected layout attempt.
 */
public final class QuestGenerationState {

	public final boolean spawn;
	public final int type;
	public final Class<? extends Room> roomType;

	private QuestGenerationState(Class<?> source, boolean spawn, int type) {
		this.spawn = spawn;
		this.type = type;
		if (!spawn) roomType = null;
		else if (source == Wandmaker.class) roomType = type == 2 ? RitualSiteRoom.class
				: type == 3 ? RotGardenRoom.class : MassGraveRoom.class;
		else if (source == BlacksmithRoom.class) roomType = BlacksmithRoom.class;
		else if (source == AmbitiousImpRoom.class) roomType = AmbitiousImpRoom.class;
		else roomType = null;
	}

	/** Local inputs never read or publish live quest state, create rooms, or claim rewards. */
	public static QuestGenerationState select(Class<?> source, int depth, int branch,
			boolean spawned, int type, java.util.Random generator) {
		if (source != Ghost.class && source != Wandmaker.class && source != BlacksmithRoom.class
				&& source != AmbitiousImpRoom.class && source != Imp.class) {
			throw new IllegalArgumentException("Unsupported quest source: " + source);
		}
		boolean spawn = false;
		if (!spawned) {
			if (source == Ghost.class) {
				spawn = depth > 1 && nextInt(generator, 5 - depth) == 0;
				if (spawn) type = depth - 1;
			} else if (source == Wandmaker.class) {
				spawn = type != 0 || (depth > 6 && nextInt(generator, 10 - depth) == 0);
				if (spawn && type == 0) type = nextInt(generator, 3) + 1;
			} else if (source == BlacksmithRoom.class) {
				// The smith's type draw follows StandardRoom construction, not this decision.
				spawn = depth > 11 && nextInt(generator, 15 - depth) == 0;
			} else {
				spawn = (source == Imp.class || branch == 0) && depth > 16 && depth < 20
						&& nextInt(generator, 20 - depth) == 0;
			}
		}
		return new QuestGenerationState(source, spawn, type);
	}

	private static int nextInt(java.util.Random generator, int bound) {
		return generator == null ? Random.Int(bound) : bound <= 0 ? 0 : generator.nextInt(bound);
	}

	/** Value-only progress owned by a planned run, not the live NPC quest singletons. */
	public static final class State {
		public boolean ghostSpawned;
		public int ghostType, ghostDepth;
		public boolean wandmakerSpawned, wandmakerRoomPending;
		public int wandmakerType;
		public boolean smithSpawned;
		public int smithType;
		public boolean impSpawned;
		public final boolean oldImpQuest;

		public State(boolean oldImpQuest) {
			this.oldImpQuest = oldImpQuest;
		}

		public State copy() {
			State copy = new State(oldImpQuest);
			copy.ghostSpawned = ghostSpawned;
			copy.ghostType = ghostType;
			copy.ghostDepth = ghostDepth;
			copy.wandmakerSpawned = wandmakerSpawned;
			copy.wandmakerRoomPending = wandmakerRoomPending;
			copy.wandmakerType = wandmakerType;
			copy.smithSpawned = smithSpawned;
			copy.smithType = smithType;
			copy.impSpawned = impSpawned;
			return copy;
		}

		public QuestGenerationState selectRoom(Class<?> source, int depth, int branch,
				java.util.Random generator, Consumer<QuestGenerationState> prepareRoom) {
			if (generator == null || prepareRoom == null || (source != Wandmaker.class
					&& source != BlacksmithRoom.class && source != AmbitiousImpRoom.class)) {
				throw new IllegalArgumentException("A supported room, local source and preparation are required");
			}
			boolean spawned = source == Wandmaker.class ? wandmakerSpawned || wandmakerRoomPending
					: source == BlacksmithRoom.class ? smithSpawned : impSpawned || oldImpQuest;
			int type = source == Wandmaker.class ? wandmakerType : source == BlacksmithRoom.class ? smithType : 0;
			QuestGenerationState selected = select(source, depth, branch, spawned, type, generator, prepareRoom);
			// A failed preparation must not publish partial progress to this checkpoint.
			if (selected.spawn) {
				if (source == Wandmaker.class) {
					wandmakerType = selected.type;
					wandmakerRoomPending = true;
				} else if (source == BlacksmithRoom.class) {
					smithType = selected.type;
					smithSpawned = true;
				} else {
					impSpawned = true;
				}
			}
			return selected;
		}

		public QuestGenerationState selectNpc(Class<?> source, int depth, int branch,
				java.util.Random generator, Consumer<QuestGenerationState> prepareNpc) {
			if (generator == null || prepareNpc == null || (source != Ghost.class
					&& source != Wandmaker.class && source != Imp.class)) {
				throw new IllegalArgumentException("A supported NPC, local source and preparation are required");
			}
			QuestGenerationState selected;
			if (source == Wandmaker.class) {
				selected = new QuestGenerationState(source, wandmakerRoomPending && !wandmakerSpawned, wandmakerType);
			} else {
				selected = select(source, depth, branch, source == Ghost.class ? ghostSpawned : impSpawned || !oldImpQuest,
						source == Ghost.class ? ghostType : 0, generator);
			}
			if (selected.spawn) {
				prepareNpc.accept(selected);
				if (source == Ghost.class) {
					ghostSpawned = true;
					ghostType = selected.type;
					ghostDepth = depth;
				} else if (source == Wandmaker.class) {
					wandmakerSpawned = true;
					wandmakerRoomPending = false;
				} else {
					impSpawned = true;
				}
			}
			return selected;
		}
	}

	/** Constructs an activated room before the smith's type draw; rewards remain a later stage. */
	public static QuestGenerationState select(Class<?> source, int depth, int branch,
			boolean spawned, int type, java.util.Random generator, Consumer<QuestGenerationState> prepareRoom) {
		if (prepareRoom == null) throw new IllegalArgumentException("Task room preparation is required");
		QuestGenerationState selected = select(source, depth, branch, spawned, type, generator);
		if (selected.roomType != null) {
			prepareRoom.accept(selected);
			if (source == BlacksmithRoom.class) {
				selected = new QuestGenerationState(source, true, nextInt(generator, 2) + 1);
			}
		}
		return selected;
	}

	public static Runnable capture() {
		Runnable ghost = Ghost.Quest.preserveGenerationState();
		Runnable wandmaker = Wandmaker.Quest.preserveGenerationState();
		Runnable blacksmith = Blacksmith.Quest.preserveGenerationState();
		Runnable imp = Imp.Quest.preserveGenerationState();
		return () -> {
			ghost.run();
			wandmaker.run();
			blacksmith.run();
			imp.run();
		};
	}
}
