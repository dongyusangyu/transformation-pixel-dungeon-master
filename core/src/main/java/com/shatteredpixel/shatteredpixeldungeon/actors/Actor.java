/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Panic;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinGameplayDiagnostics;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.HashSet;

public abstract class Actor implements Bundlable {
	
	public static final float TICK	= 1f;

	private float time;

	private int id = 0;

	//default priority values for general actor categories
	//note that some specific actors pick more specific values
	//e.g. a buff acting before all normal buffs might have priority BUFF_PRIO + 1
	protected static final int VFX_PRIO    = 100;   //visual effects take priority
	protected static final int HERO_PRIO   = 0;     //positive is before hero, negative after
	protected static final int BLOB_PRIO   = -10;   //blobs act after hero, before mobs
	protected static final int MOB_PRIO    = -20;   //mobs act between buffs and blobs
	protected static final int BUFF_PRIO   = -30;   //buffs act last in a turn
	private static final int   DEFAULT     = -100;  //if no priority is given, act after all else

	//used to determine what order actors act in if their time is equal. Higher values act earlier.
	protected int actPriority = DEFAULT;

	public int actPriority() {
		return actPriority;
	}

	protected abstract boolean act();

	/** Start of an actual scheduled turn, before any subclass-specific action or early return. */
	protected final boolean actScheduled() {
		if (this instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob &&
				com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun
					.allySuspended((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob) this)) {
			spendConstant(TICK);
			return true;
		}
		if (this instanceof Char) {
			Char ch = (Char) this;
			Paralysis.ParalysisResist resist = ch.buff(Paralysis.ParalysisResist.class);
			if (resist != null) resist.onTargetTurnStarted();
			ch.onScheduledTurnStarted();
		}
		return act();
	}

	//Always spends exactly the specified amount of time, regardless of time-influencing factors
	protected void spendConstant( float time ){
		this.time += time;
		//if time is very close to a whole number, round to a whole number to fix errors
		float ex = Math.abs(this.time % 1f);
		if (ex < .001f){
			this.time = Math.round(this.time);
		}
	}

	//sends time, but the amount can be influenced
	protected void spend( float time ) {
		spendConstant( time );
	}

	public void spendToWhole(){
		time = (float)Math.ceil(time);
	}
	
	protected void postpone( float time ) {
		if (this.time < now + time) {
			this.time = now + time;
			//if time is very close to a whole number, round to a whole number to fix errors
			float ex = Math.abs(this.time % 1f);
			if (ex < .001f){
				this.time = Math.round(this.time);
			}
		}
	}

	
	public float cooldown() {
		return time - now;
	}

	public void clearTime() {
		spendConstant(-Actor.now());
		if (this instanceof Char){
			for (Buff b : ((Char) this).buffs()){
				b.spendConstant(-Actor.now());
			}
		}
	}

	public void timeToNow() {
		time = now;
	}
	
	protected void diactivate() {
		time = Float.MAX_VALUE;
	}
	
	protected void onAdd() {}
	
	protected void onRemove() {}

	private static final String TIME    = "time";
	private static final String ID      = "id";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( TIME, time );
		bundle.put( ID, id );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		time = bundle.getFloat( TIME );
		int incomingID = bundle.getInt( ID );
		if (Actor.findById(incomingID) == null){
			id = incomingID;
		} else {
			id = nextID++;
		}
	}

	public int id() {
		if (id > 0) {
			return id;
		} else {
			return (id = nextID++);
		}
	}

	// **********************
	// *** Static members ***
	// **********************
	
	/** Diagnostic observation must not allocate a gameplay ID. */
	public final int diagnosticId() { return id; }

	private static HashSet<Actor> all = new HashSet<>();
	private static HashSet<Char> chars = new HashSet<>();
	private static volatile Actor current;

	private static SparseArray<Actor> ids = new SparseArray<>();
	private static int nextID = 1;

	private static float now = 0;
	// Unlike Statistics.duration, this also advances through VaultLevel time rebases.
	private static float rebasedTime = 0;
	
	public static float now(){
		return now;
	}

	/** A save-persistent game clock independent of the displayed run duration. */
	public static float absoluteTime() {
		return rebasedTime + now;
	}
	
	public static synchronized void clear() {
		// Floor changes reset the local actor clock. Carry its remaining time forward
		// so absoluteTime never jumps backwards between floors.
		rebasedTime += now;
		now = 0;

		all.clear();
		chars.clear();

		ids.clear();
		traceScheduler("scheduler_idle", null);
	}

	public static synchronized void fixTime() {
		
		if (all.isEmpty()) return;
		
		float min = Float.MAX_VALUE;
		for (Actor a : all) {
			if (a.time < min) {
				min = a.time;
			}
		}

		//Only pull everything back by whole numbers
		//So that turns always align with a whole number
		min = (int)min;
		for (Actor a : all) {
			a.time -= min;
		}
		TargetedCell.fixTime(min);
		rebasedTime += min;

		if (Dungeon.hero != null && all.contains( Dungeon.hero ) && !(Dungeon.level instanceof VaultLevel)) {
			Statistics.duration += min;

		}
		now -= min;
	}
	
	public static void init() {
		
		add( Dungeon.hero );
		
		for (Mob mob : Dungeon.level.mobs) {
			add( mob );
		}

		//mobs need to remember their targets after every actor is added
		for (Mob mob : Dungeon.level.mobs) {
			mob.restoreEnemy();
		}
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tmobs.SweeperReboot record : Dungeon.level.sweeperReboots) {
			if (record.isPending()) add(record);
		}
		
		for (Blob blob : Dungeon.level.blobs.values()) {
			add( blob );
		}
		
		current = null;
	}

	private static final String NEXTID = "nextid";
	private static final String REBASED_TIME = "rebased_time";

	public static void storeNextID( Bundle bundle){
		bundle.put( NEXTID, nextID );
		bundle.put( REBASED_TIME, rebasedTime );
	}

	public static void restoreNextID( Bundle bundle){
		nextID = bundle.getInt( NEXTID );
		rebasedTime = bundle.contains(REBASED_TIME) ? bundle.getFloat(REBASED_TIME) : 0f;
	}

	public static void resetNextID(){
		nextID = 1;
		rebasedTime = 0;
	}

	/*protected*/public void next() {
		if (current == this) {
			current = null;
		}
	}

	/** Keeps an unfinished action active if one of its effects called next(). */
	public void cancelNext() {
		if (current == null) {
			current = this;
		}
	}

	/** Refunds time already added to the scheduler without reapplying action speed or time freeze. */
	public void refundScheduledTime(float spent) {
		time = Math.max(now, time - spent);
	}

	public static boolean processing(){
		return current != null;
	}

	private static volatile boolean threadIdle;

	public static boolean threadIdle() {
		return threadIdle;
	}

	public static int curActorPriority() {
		return current != null ? current.actPriority() : HERO_PRIO;
	}
	
	public static boolean keepActorThreadAlive = true;
	
	private static void traceScheduler(String phase, Actor actor) {
		AgentMinGameplayDiagnostics trace = AgentMinGameplayDiagnostics.current();
		if (trace != null) trace.actor(phase, actor == null ? 0 : actor.id,
				actor == null ? null : actor.getClass(), absoluteTime());
	}

	public static void process() {
		threadIdle = false;
		
		boolean doNext;
		boolean interrupted = false;

		do {
			
			current = null;
			if (!interrupted && !Game.switchingScene()
					&& !com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.resolveActorBoundary()) {
				float earliest = Float.MAX_VALUE;

				synchronized (Actor.class) {
					for (Actor actor : all) {

						//some actors will always go before others if time is equal.
						if (actor.time < earliest ||
								actor.time == earliest && (current == null || actor.actPriority() > current.actPriority())) {
							earliest = actor.time;
							current = actor;
						}

					}
				}
			}

			Actor acting = current;
			if (acting != null && com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime
					.beforeScheduledTurn(acting)) {
				current = null;
				acting = null;
			}
			if (acting != null) {
				now = acting.time;

				if (acting instanceof Char && ((Char) acting).sprite != null) {
					// If it's character's turn to act, but its sprite
					// is moving, wait till the movement is over
					try {
						synchronized (((Char)acting).sprite) {
							if (((Char)acting).sprite.isMoving) {
								traceScheduler("sprite_movement", acting);
								((Char) acting).sprite.wait();
							}
						}
					} catch (InterruptedException e) {
						interrupted = true;
					}
				}
				
				interrupted = interrupted || Thread.interrupted();
				
				if (interrupted){
					doNext = false;
					current = null;
				} else {
					traceScheduler("acting", acting);
					doNext = acting.actScheduled();
					if (com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun.resolveActorBoundary()) {
						doNext = false;
						current = null;
					}
					if (doNext && (Dungeon.hero == null || !Dungeon.hero.isAlive())) {
						doNext = false;
						current = null;
					}
				}
			} else {
				doNext = false;
			}

			if (!doNext){
				synchronized (Thread.currentThread()) {
					
					interrupted = interrupted || Thread.interrupted();
					
					if (interrupted){
						current = null;
						interrupted = false;
					}

					//signals to the gamescene that actor processing is finished for now
					Actor awaiting = current;
					traceScheduler(awaiting == null ? "scheduler_idle" : "waiting_callback", awaiting);
					threadIdle = true;
					Thread.currentThread().notify();
					
					try {
						Thread.currentThread().wait();
					} catch (InterruptedException e) {
						interrupted = true;
					} finally {
						threadIdle = false;
					}
				}
			}

		} while (keepActorThreadAlive);
		threadIdle = false;
		traceScheduler("stopped", null);
	}
	
	public static void add( Actor actor ) {
		add( actor, now );
	}
	
	public static void addDelayed( Actor actor, float delay ) {
		add( actor, now + Math.max(delay, 0) );
	}
	
	private static synchronized void add( Actor actor, float time ) {
		
		if (all.contains( actor )) {
			return;
		}

		int actorID = actor.id();
		nextID = Math.max(nextID, actorID + 1);
		Actor existing = ids.get(actorID);
		if (existing != null && existing != actor) {
			// Character IDs are persisted by many effects, so a conflicting non-character moves.
			if (actor instanceof Char && !(existing instanceof Char)) {
				ids.remove(actorID);
				assignNewID(existing);
				ids.put(existing.id, existing);
			} else {
				assignNewID(actor);
				actorID = actor.id;
			}
		}
		ids.put(actorID, actor);

		all.add( actor );
		actor.time += time;
		actor.onAdd();
		
		if (actor instanceof Char) {
			Char ch = (Char)actor;
			chars.add( ch );
			for (Buff buff : ch.buffs()) {
				add(buff);
			}
		}
	}

	private static void assignNewID(Actor actor) {
		do {
			actor.id = nextID++;
		} while (ids.get(actor.id) != null);
	}
	
	public static synchronized void remove( Actor actor ) {
		remove(actor, true);
	}

	/** Removes an actor without waking its scheduler action before its callback resolves. */
	public static synchronized void removeButKeepCurrent( Actor actor ) {
		remove(actor, false);
	}

	private static void remove( Actor actor, boolean releaseCurrent ) {
		
		if (actor != null) {
			TargetedCell.clear(actor);
			// An actor can be removed asynchronously while its action is waiting on
			// an animation callback. Do not leave the scheduler pointing at it.
			if (releaseCurrent && current == actor) current = null;
			all.remove( actor );
			chars.remove( actor );
			AgentMinGameplayDiagnostics trace = AgentMinGameplayDiagnostics.current();
			if (trace != null) trace.actorRemoved(actor.id);
			actor.onRemove();

			if (actor.id > 0) {
				ids.remove( actor.id );
			}
		}
	}

	//'freezes' a character in time for a specified amount of time
	//USE CAREFULLY! Manipulating time like this is useful for some gameplay effects but is tricky
	public static void delayChar( Char ch, float time ){
		ch.spendConstant(time);
		for (Buff b : ch.buffs()){
			b.spendConstant(time);
		}
	}

	public static boolean isSpecialEnemyAlignment( Char.Alignment alignment ){
		return alignment == Char.Alignment.ENEMY1
				|| alignment == Char.Alignment.ENEMY2
				|| alignment == Char.Alignment.ENEMY3
				|| alignment == Char.Alignment.ENEMY4;
	}

	public static boolean isHostile( Char source, Char target ){
		if (source == null || target == null || source == target
				|| source.alignment == null || target.alignment == null
				|| source.alignment == Char.Alignment.NEUTRAL
				|| target.alignment == Char.Alignment.NEUTRAL) {
			return false;
		}

		boolean sourceIsSpecialEnemy = isSpecialEnemyAlignment(source.alignment);
		boolean targetIsSpecialEnemy = isSpecialEnemyAlignment(target.alignment);
		if (sourceIsSpecialEnemy || targetIsSpecialEnemy) {
			return sourceIsSpecialEnemy && targetIsSpecialEnemy && source.alignment != target.alignment;
		}
        if(source.alignment== Char.Alignment.ENEMY && target.alignment== Char.Alignment.ENEMY &&
                source!=target) return true;
		return source.alignment != target.alignment;
	}
	
	public static synchronized Char findChar( int pos ) {
		for (Char ch : chars){
			if (ch.pos == pos)
				return ch;
		}
		return null;
	}

	public static synchronized Actor findById( int id ) {
		return ids.get( id );
	}

	public static synchronized Char findCharById( int id ) {
		Actor actor = ids.get(id);
		return actor instanceof Char ? (Char) actor : null;
	}

	public static synchronized HashSet<Actor> all() {
		return new HashSet<>(all);
	}

	public static synchronized HashSet<Char> chars() { return new HashSet<>(chars); }
}
