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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

public class Ghoul extends Mob {
	
	{
		spriteClass = GhoulSprite.class;
		
		HP = HT = 45;
		defenseSkill = 20;
		
		EXP = 5;
		maxLvl = 20;
		
		SLEEPING = new Sleeping();
		WANDERING = new Wandering();
		state = SLEEPING;

		loot = Gold.class;
		lootChance = 0.2f;
		
		properties.add(Property.UNDEAD);
	}

	@Override
	public int damageRoll() {
		return templateDamageRoll(16, 22);
	}

	@Override
	public int attackSkill( Char target ) {
		return templateAccuracy(24);
	}

	@Override
	public int drRoll() {
		return super.drRoll() + templateArmorRoll(0, 4);
	}

	@Override
	public float spawningWeight() {
		return 0.5f;
	}

	private int timesDowned = 0;
	protected int partnerID = -1;

	private static final String PARTNER_ID = "partner_id";
	private static final String TIMES_DOWNED = "times_downed";
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( PARTNER_ID, partnerID );
		bundle.put( TIMES_DOWNED, timesDowned );
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		partnerID = bundle.getInt( PARTNER_ID );
		timesDowned = bundle.getInt( TIMES_DOWNED );
	}
	
	@Override
	protected boolean act() {
		//create a child
		if (partnerID == -1){
			
			ArrayList<Integer> candidates = new ArrayList<>();
			
			int[] neighbours = {pos + 1, pos - 1, pos + Dungeon.level.width(), pos - Dungeon.level.width()};
			for (int n : neighbours) {
				if (Dungeon.level.passable[n]
						&& Actor.findChar( n ) == null
						&& (!Char.hasProp(this, Property.LARGE) || Dungeon.level.openSpace[n])) {
					candidates.add( n );
				}
			}
			
			if (!candidates.isEmpty()){
				Ghoul child = new Ghoul();
				child.alignment = alignment;
                child.updateSpriteState();
				child.partnerID = this.id();
				this.partnerID = child.id();
				if (state != SLEEPING) {
					child.state = child.WANDERING;
				}
				
				child.pos = Random.element( candidates );

				WarOwned.inherit(child, this);
				GameScene.add( child );
				Dungeon.level.occupyCell(child);
				
				if (sprite.visible) {
					Actor.add( new Pushing( child, pos, child.pos ) );
				}

				//champion buff, mainly
				for (Buff b : buffs()){
					if (b.revivePersists) {
						Buff.affect(child, b.getClass());
					}
				}

			}
			
		}
		return super.act();
	}

	private boolean beingLifeLinked = false;

	@Override
	public void die(Object cause) {
		if (cause != Chasm.class && cause != GhoulLifeLink.EntryDeathCause.ARENA_ENTRY
				&& !(cause instanceof GhoulLifeLink) && !Dungeon.level.pit[pos]){
			Ghoul nearby = GhoulLifeLink.searchForHost(this);
			if (nearby != null){
				beingLifeLinked = true;
				timesDowned++;
				Actor.remove(this);
				Dungeon.level.mobs.remove( this );
				Buff.append(nearby, GhoulLifeLink.class).set(timesDowned*5, this);
				((GhoulSprite)sprite).crumple();
				return;
			}
		}

		super.die(cause);
	}

	private void restoreFromLifeLink() {
		HP = Math.round(HT / 10f);
		beingLifeLinked = false;
		Actor.add(this);
		timeToNow();
		Dungeon.level.mobs.add(this);
		Dungeon.level.occupyCell(this);
		if (sprite != null) {
			sprite.idle();
			sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(HP), FloatingText.HEALING);
		}
		if (enemy != null && enemy.alignment == alignment) {
			enemy = null;
		}
	}

	@Override
	public boolean isAlive() {
		return super.isAlive() || beingLifeLinked;
	}

	@Override
	public boolean isActive() {
		return !beingLifeLinked && isAlive();
	}

	@Override
	protected boolean canDropRandomMiniBossLoot() {
		return partnerID == -1 || id() < partnerID;
	}

	@Override
	protected synchronized void onRemove() {
		if (beingLifeLinked) {
			for (Buff buff : buffs()) {
				if (buff instanceof SacrificialFire.Marked){
					//don't remove and postpone so marked stays on
					Buff.prolong(this, SacrificialFire.Marked.class, timesDowned*5);
				} else if (buff.revivePersists) {
					//don't remove
				} else {
					buff.detach();
				}
			}
		} else {
			super.onRemove();
		}
	}

	private class Sleeping extends Mob.Sleeping {
		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {
			Ghoul partner = (Ghoul) Actor.findById( partnerID );
			if (partner != null && partner.state != partner.SLEEPING){
				state = WANDERING;
				target = partner.pos;
				return true;
			} else {
				return super.act( enemyInFOV, justAlerted );
			}
		}
	}
	
	private class Wandering extends Mob.Wandering {
		
		@Override
		protected boolean continueWandering() {
			enemySeen = false;
			
			Ghoul partner = (Ghoul) Actor.findById( partnerID );
			if (partner != null && (partner.state != partner.WANDERING || Dungeon.level.distance( pos,  partner.target) > 1)){
				target = partner.pos;
				int oldPos = pos;
				if (getCloser( target )){
					spend( 1 / speed() );
					return moveSprite( oldPos, pos );
				} else {
					spend( TICK );
					return true;
				}
			} else {
				return super.continueWandering();
			}
		}
	}

	public static class GhoulLifeLink extends Buff{

		public enum EntryDeathCause { ARENA_ENTRY }

		public static TeardownPlan planTeardown(Level level, Collection<? extends Char> roots,
				Predicate<? super Mob> selected) {
			if (level == null || level != Dungeon.level || level.mobs == null
					|| roots == null || selected == null) return null;
			TeardownPlan plan = new TeardownPlan(level, selected);
			for (Char root : roots) if (root != null) plan.visit(root);
			if (!plan.valid) return null;
			for (LinkSnapshot entry : plan.links) {
				if (!plan.retiring.contains(entry.held) && plan.retiring.contains(entry.host)) {
					entry.nextHost = searchForHost(entry.held, level.mobs, plan.retiring);
					if (entry.nextHost == null) {
						entry.cells = entry.link.revivalCandidates(level, true);
						if (entry.cells.isEmpty()) return null;
						plan.recoveries.add(entry);
					}
				}
			}
			return plan.assignCells(0, new java.util.HashSet<Integer>()) ? plan : null;
		}

		/** Only native references for one synchronous preflight/return/commit boundary. */
		public static final class TeardownPlan {
			/** Defensive collection of the real roots and recursively held native bodies. */
			public java.util.List<Char> snapshotCharacters() { return new ArrayList<>(nodes.keySet()); }

			/** Entry death must remain distinct from the existing silent commit. */
			public boolean commitEntryDeaths(java.util.function.BooleanSupplier stillCurrent) {
				return stillCurrent != null && commit(stillCurrent);
			}
			private final Level level;
			private final Predicate<? super Mob> selected;
			private final float now = Actor.now();
			private final IdentityHashMap<Char, NodeSnapshot> nodes = new IdentityHashMap<>();
			private final Set<Char> retiring = Collections.newSetFromMap(new IdentityHashMap<Char, Boolean>());
			private final Set<Ghoul> held = Collections.newSetFromMap(new IdentityHashMap<Ghoul, Boolean>());
			private final ArrayList<LinkSnapshot> links = new ArrayList<>();
			private final ArrayList<LinkSnapshot> recoveries = new ArrayList<>();
			private boolean valid = true, consumed;

			private TeardownPlan(Level level, Predicate<? super Mob> selected) {
				this.level = level;
				this.selected = selected;
			}

			private void visit(Char ch) {
				if (nodes.containsKey(ch)) return;
				boolean remove = ch instanceof Mob && selected.test((Mob) ch);
				nodes.put(ch, new NodeSnapshot(ch, level, remove));
				if (remove) retiring.add(ch);
				for (GhoulLifeLink link : ch.buffs(GhoulLifeLink.class)) {
					if (link.target != ch || link.ghoul == null || !link.ghoul.beingLifeLinked || !held.add(link.ghoul)) {
						valid = false;
						continue;
					}
					links.add(new LinkSnapshot(link));
					visit(link.ghoul);
				}
			}

			private boolean assignCells(int index, Set<Integer> occupied) {
				if (index == recoveries.size()) return true;
				LinkSnapshot entry = recoveries.get(index);
				for (int cell : entry.cells) if (occupied.add(cell)) {
					entry.cell = cell;
					if (assignCells(index + 1, occupied)) return true;
					occupied.remove(cell);
				}
				return false;
			}

			private boolean unchanged() {
				if (Dungeon.level != level || level.mobs == null || Actor.now() != now) return false;
				for (Char ch : nodes.keySet()) {
					NodeSnapshot before = nodes.get(ch);
					if (!before.unchanged(ch, level)
							|| before.remove != (ch instanceof Mob && selected.test((Mob) ch))) return false;
				}
				for (LinkSnapshot entry : links) {
					if (!entry.unchanged()) return false;
					if (entry.nextHost != null && (!level.mobs.contains(entry.nextHost)
							|| !canHost(entry.nextHost, entry.held, level) || !entry.nextHost.isActive()
							|| selected.test(entry.nextHost))) return false;
				}
				for (LinkSnapshot entry : recoveries)
					if (!entry.link.revivalCandidates(level, true).contains(entry.cell)) return false;
				return true;
			}

			public boolean commit() {
				return commit(null);
			}

			private boolean commit(java.util.function.BooleanSupplier entryGuard) {
				if (consumed || !unchanged() || entryGuard != null && !entryGuard.getAsBoolean()) return false;
				consumed = true;
				boolean attached = false;
				try {
					// Keep every old membership until the entire batch really accepts attachTo.
					for (LinkSnapshot entry : links) if (entry.nextHost != null) {
						if (!entry.link.attachTo(entry.nextHost)) return false;
						entry.link.restoreSchedule(entry.registered, entry.cooldown);
					}
					attached = true;
				} finally {
					if (!attached) for (LinkSnapshot entry : links) if (entry.nextHost != null) {
						if (entry.nextHost.buffs().contains(entry.link)) entry.link.unlinkFrom(entry.nextHost);
						entry.link.target = entry.host;
						entry.link.restoreSchedule(entry.registered, entry.cooldown);
					}
				}
				for (LinkSnapshot entry : links) if (entry.nextHost != null) {
					entry.link.unlinkFrom(entry.host);
					entry.link.target = entry.nextHost;
					entry.link.restoreSchedule(Actor.chars().contains(entry.nextHost), entry.cooldown);
				}
				for (LinkSnapshot entry : recoveries) {
					entry.link.restoreAt(entry.cell);
					entry.link.retire();
				}
				// Sever all matching edges before any matching held-host's onRemove can run.
				ArrayList<Ghoul> discard = new ArrayList<>();
				for (LinkSnapshot entry : links) if (retiring.contains(entry.held)) {
					entry.link.retire();
					entry.held.beingLifeLinked = false;
					discard.add(entry.held);
				}
				for (Ghoul ghoul : discard) {
					if (entryGuard == null) ghoul.destroyWithoutRewards();
					else {
						if (!entryGuard.getAsBoolean()) return false;
						ghoul.die(EntryDeathCause.ARENA_ENTRY);
						if (!entryGuard.getAsBoolean()) return false;
						if (ghoul.isAlive()) ghoul.destroyWithoutRewards();
						if (!entryGuard.getAsBoolean() || ghoul.isAlive()) return false;
					}
				}
				return true;
			}
		}

		private static final class NodeSnapshot {
			final int pos, hp, ht, linkCount;
			final Char.Alignment alignment;
			final boolean remove, onMap;
			NodeSnapshot(Char ch, Level level, boolean remove) {
				pos = ch.pos; hp = ch.HP; ht = ch.HT; alignment = ch.alignment;
				linkCount = ch.buffs(GhoulLifeLink.class).size();
				this.remove = remove; onMap = level.mobs.contains(ch);
			}
			boolean unchanged(Char ch, Level level) {
				return ch.pos == pos && ch.HP == hp && ch.HT == ht && ch.alignment == alignment
						&& ch.buffs(GhoulLifeLink.class).size() == linkCount
						&& level.mobs.contains(ch) == onMap;
			}
		}

		private static final class LinkSnapshot {
			final GhoulLifeLink link;
			final Char host;
			final Ghoul held;
			final int left;
			final float cooldown;
			final boolean registered;
			Ghoul nextHost;
			ArrayList<Integer> cells;
			int cell;
			LinkSnapshot(GhoulLifeLink link) {
				this.link = link; host = link.target; held = link.ghoul;
				left = link.turnsToRevive; cooldown = link.cooldown();
				registered = Actor.all().contains(link);
			}
			boolean unchanged() {
				return link.target == host && host.buffs().contains(link) && link.ghoul == held
						&& held.beingLifeLinked && link.turnsToRevive == left
						&& link.cooldown() == cooldown && Actor.all().contains(link) == registered;
			}
		}

		private void restoreSchedule(boolean registered, float cooldown) {
			if (registered && !Actor.all().contains(this)) {
				clearTime(); // Actor.add adds now, even for an existing, previously detached Buff.
				Actor.add(this);
			} else if (!registered && Actor.all().contains(this)) Actor.remove(this);
			if (cooldown() != cooldown) spendConstant(cooldown - cooldown());
		}

		private void unlinkFrom(Char host) {
			target = host;
			super.detach();
			target = null;
		}

		private void retire() {
			ghoul = null;
			if (target != null) unlinkFrom(target);
		}

		private Ghoul ghoul;
		private int turnsToRevive;

		@Override
		public boolean act() {
			if (ghoul == null || target == null) return true;
			if (target.alignment != ghoul.alignment){
				detach();
				return true;
			}

			if (target.fieldOfView == null){
				target.fieldOfView = new boolean[Dungeon.level.length()];
				Dungeon.level.updateFieldOfView( target, target.fieldOfView );
			}

			if (!target.fieldOfView[ghoul.pos] && Dungeon.level.distance(ghoul.pos, target.pos) >= 4){
				detach();
				return true;
			}

			if (Dungeon.level.pit[ghoul.pos]){
				super.detach();
				ghoul.beingLifeLinked = false;
				ghoul.die(this);
				return true;
			}

			//have to delay this manually here are a downed ghouls can't be directly frozen otherwise
			if (target.buff(Challenge.DuelParticipant.class) == null) {
				turnsToRevive--;
			}
			if (turnsToRevive <= 0){
				if (Actor.findChar( ghoul.pos ) != null) {
					ArrayList<Integer> candidates = revivalCandidates(Dungeon.level, false);
					if (candidates.size() > 0) {
						restoreAt(Random.element(candidates));
					} else {
						spend(TICK);
						return true;
					}
				} else restoreAt(ghoul.pos);
				super.detach();
				return true;
			}

			spend(TICK);
			return true;
		}

		private ArrayList<Integer> revivalCandidates(Level level, boolean manual) {
			ArrayList<Integer> candidates = new ArrayList<>();
			if (manual && canReviveAt(level, ghoul.pos, true)) candidates.add(ghoul.pos);
			for (int offset : PathFinder.NEIGHBOURS8) {
				int cell = ghoul.pos + offset;
				if (canReviveAt(level, cell, manual)) candidates.add(cell);
			}
			return candidates;
		}

		private boolean canReviveAt(Level level, int cell, boolean manual) {
			if (manual && (!level.insideMap(cell) || level.pit[cell]
					|| Math.abs(cell % level.width() - ghoul.pos % level.width()) > 1
					|| Math.abs(cell / level.width() - ghoul.pos / level.width()) > 1
					|| level.findMob(cell) != null || Dungeon.hero != null && Dungeon.hero.pos == cell)) return false;
			return level.passable[cell] && Actor.findChar(cell) == null
					&& (!Char.hasProp(ghoul, Property.LARGE) || level.openSpace[cell]);
		}

		private void restoreAt(int cell) {
			if (cell != ghoul.pos) {
				if (SPDSettings.charAnimations() && ghoul.sprite != null && ghoul.sprite.parent != null) {
					Actor.add(new Pushing(ghoul, ghoul.pos, cell));
				} else if (ghoul.sprite != null) {
					ghoul.sprite.interruptMotion();
					ghoul.sprite.place(cell);
					ghoul.sprite.idle();
				}
				ghoul.pos = cell;
				GameScene.sortMobSprites();
			}
			ghoul.restoreFromLifeLink();
		}

		public void updateVisibility(){
			if (ghoul != null && ghoul.sprite != null){
				ghoul.sprite.visible = Dungeon.level.heroFOV[ghoul.pos];
			}
		}

		public void set(int turns, Ghoul ghoul){
			this.ghoul = ghoul;
			turnsToRevive = turns;
		}

		@Override
		public void fx(boolean on) {
			if (on && ghoul != null && ghoul.sprite == null){
				GameScene.addSprite(ghoul);
				((GhoulSprite)ghoul.sprite).crumple();
			}
		}

		@Override
		public void detach() {
			if (ghoul == null) {
				if (target != null) unlinkFrom(target);
				return;
			}
			super.detach();
			Ghoul newHost = searchForHost(ghoul);
			if (newHost != null){
				attachTo(newHost);
				timeToNow();
			} else {
				ghoul.beingLifeLinked = false;
				ghoul.die(this);
				if (ghoul.isAlive()) {
					ghoul.restoreFromLifeLink();
				}
			}
		}

		private static final String GHOUL = "ghoul";
		private static final String LEFT  = "left";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(GHOUL, ghoul);
			bundle.put(LEFT, turnsToRevive);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			ghoul = (Ghoul) bundle.get(GHOUL);
			if (ghoul != null) ghoul.beingLifeLinked = true;
			turnsToRevive = bundle.getInt(LEFT);
		}

		public static Ghoul searchForHost(Ghoul dieing){
			for (Char ch : Actor.chars()){
				if (canHost(ch, dieing, Dungeon.level)) return (Ghoul) ch;
			}
			return null;
		}

		private static Ghoul searchForHost(Ghoul dying, Iterable<? extends Char> candidates, Set<Char> excluded) {
			for (Char ch : candidates) if (!excluded.contains(ch) && ch.isActive()
					&& canHost(ch, dying, Dungeon.level)) return (Ghoul) ch;
			return null;
		}

		private static boolean canHost(Char ch, Ghoul dying, Level level) {
			if (ch == dying || !(ch instanceof Ghoul) || ch.alignment != dying.alignment
					|| ch.buff(Challenge.SpectatorFreeze.class) != null) return false;
			if (ch.fieldOfView == null) {
				ch.fieldOfView = new boolean[level.length()];
				level.updateFieldOfView(ch, ch.fieldOfView);
			}
			return ch.fieldOfView[dying.pos] || level.distance(ch.pos, dying.pos) < 4;
		}
	}
}
