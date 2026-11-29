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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class HeavyBoomerang extends MissileWeapon {
	
	{
		image = ItemSpriteSheet.BOOMERANG;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1f;
		
		tier = 4;
		sticky = false;
	}
	
	@Override
	public int max(int lvl) {
		return  4 * tier +                  //16 base, down from 20
				(tier) * lvl;               //scaling unchanged
	}

	boolean circlingBack = false;

	@Override
	protected boolean requiresSourceScope() { return true; }

	@Override
	protected float adjacentAccFactor(Char owner, Char target) {
		if (circlingBack){
			return 1.5f;
		}
		return super.adjacentAccFactor(owner, target);
	}

	@Override
	public float pickupDelay() {
		//pickup is instant when circling back
		return circlingBack ? 0f : super.pickupDelay();
	}

	@Override
	protected void rangedHit(Char enemy, int cell) {
		decrementDurability();
		if (durabilityLeft() > 0){
			scheduleReturn(cell);
		}
	}
	
	@Override
	protected void rangedMiss(int cell) {
		parent = null;
		scheduleReturn(cell);
	}

	private void scheduleReturn(int cell) {
		Char caster = isContextualExecution() ? executionCaster() : Dungeon.hero;
		Buff.append(caster, CircleBack.class).setup(this, cell, caster.pos, Dungeon.depth, Dungeon.branch);
	}
	
	public static class CircleBack extends Buff {

		{
			revivePersists = true;
		}
		
		private HeavyBoomerang boomerang;
		private int thrownPos;
		private int returnPos;
		private int returnDepth;
		private int returnBranch;
		
		private int left;
		private NativeContinuation continuation;
		private enum Phase { WAITING, RETURN_LAUNCHED, TERMINAL }
		private Phase phase = Phase.WAITING;
		private boolean initialized, contextual, validData, resumeEntering, dispatchRestoredLaunch;
		private SourceScope source;
		private int effectiveLevel, capturedTargetID;
		private Level boundLevel;
		private float parkedDelay;
		private boolean hasParkedDelay;

		public boolean isContextualReturn() { return contextual; }

		public SourceScope sourceScope() { return source == null ? null : source.snapshot(); }

		public boolean awaitsResume() { return contextual && validData && phase != Phase.TERMINAL && continuation == null; }

		public boolean resume(Char restoredCaster, Level restoredLevel, SourceScope expected, SourceValidity validity) {
			if (resumeEntering || !canResume(restoredCaster, restoredLevel, expected) || validity == null) return false;
			if (continuation != null) return boundLevel == restoredLevel;
			resumeEntering = true;
			try {
				if (!validity.isValid(source.snapshot(), restoredCaster, restoredLevel)
						|| !canResume(restoredCaster, restoredLevel, expected)) return false;
				continuation = boomerang.restoreNativeContinuation(restoredCaster, effectiveLevel, thrownPos,
						restoredLevel, returnDepth, returnBranch, source, validity);
				boundLevel = restoredLevel;
				// Actor.add supplies now once. Before-init binding leaves this same pre-add raw time.
				spendConstant(parkedDelay - (cooldown() + Actor.now()));
				if (Actor.chars().contains(restoredCaster)) Actor.add(this);
				return true;
			} finally {
				resumeEntering = false;
			}
		}

		private boolean canResume(Char caster, Level level, SourceScope expected) {
			return contextual && validData && phase != Phase.TERMINAL && boomerang != null
					&& source != null && source.isWellFormed() && source.equals(expected)
					&& caster != null && target == caster && caster.id() == source.casterId() && caster.isAlive()
					&& caster.buffs().contains(this) && level != null && level == Dungeon.level
					&& Dungeon.depth == returnDepth && Dungeon.branch == returnBranch
					&& level.insideMap(thrownPos) && level.insideMap(returnPos);
		}

		@Override protected void onAdd() {
			super.onAdd();
			// Buff.append registers before setup; only an initialized restored record may park.
			if (!initialized || !contextual) return;
			if (phase == Phase.TERMINAL) detach();
			else if (continuation == null) parkUnbound();
			else hasParkedDelay = false;
		}

		private void parkUnbound() {
			if (!hasParkedDelay) {
				parkedDelay = cooldown();
				hasParkedDelay = true;
			}
			Actor.remove(this); // retain Char attachment for explicit owner/Host authorization
		}

		public void retireContextualReturn() {
			if (isContextualReturn()) detach();
		}

		@Override
		public void detach() {
			if (isContextualReturn()) {
				if (continuation != null) continuation.retire();
				if (phase == Phase.TERMINAL && (target == null || !target.buffs().contains(this))) return;
				phase = Phase.TERMINAL;
				dispatchRestoredLaunch = false;
			}
			if (target != null) super.detach();
		}
		
		public void setup( HeavyBoomerang boomerang, int thrownPos, int returnPos, int returnDepth, int returnBranch){
			this.boomerang = boomerang;
			this.thrownPos = thrownPos;
			this.returnPos = returnPos;
			this.returnDepth = returnDepth;
			this.returnBranch = returnBranch;
			left = 3;
			continuation = boomerang.retainNativeContinuation();
			phase = Phase.WAITING;
			contextual = continuation != null;
			initialized = validData = true;
			if (contextual) {
				source = continuation.sourceScope();
				effectiveLevel = continuation.effectiveLevel();
				boundLevel = Dungeon.level;
			}
		}
		
		public int returnPos(){
			return returnPos;
		}
		
		public MissileWeapon cancel(){
			if (isContextualReturn()) {
				retireContextualReturn();
				return null;
			}
			detach();
			return boomerang;
		}

		public int activeDepth(){
			return returnDepth;
		}
		
		@Override
		public boolean act() {
			if (isContextualReturn()) return actContextual();
			if (boomerang == null || (!boomerang.spawnedForEffect && boomerang.quantity() <= 0)) {
				detach();
				return true;
			}
			if (returnDepth == Dungeon.depth && returnBranch == Dungeon.branch){
				left--;
				if (left <= 0){
					final Char returnTarget = Actor.findChar(returnPos);
					final Char target = this.target;
					MissileSprite visual = ((MissileSprite) Dungeon.hero.sprite.parent.recycle(MissileSprite.class));
					visual.reset( thrownPos,
									returnPos,
									boomerang,
									new Callback() {
										@Override
										public void call() {
											detach();
											boomerang.circlingBack = true;
											if (returnTarget == target){
												if (!boomerang.spawnedForEffect) {
													if (!(target instanceof Hero) || !boomerang.doPickUp((Hero) target)) {
														Dungeon.level.drop(boomerang, returnPos).sprite.drop();
													}
												}
												
											} else if (returnTarget != null){
												if (((Hero)target).shoot( returnTarget, boomerang )) {
													boomerang.decrementDurability();
												}
												if (!boomerang.spawnedForEffect && boomerang.durabilityLeft() > 0) {
													Dungeon.level.drop(boomerang, returnPos).sprite.drop();
												}
												
											} else if (!boomerang.spawnedForEffect) {
												Dungeon.level.drop(boomerang, returnPos).sprite.drop();
											}
											boomerang.circlingBack = false;
											CircleBack.this.next();
										}
									});
					visual.alpha(0f);
					float duration = Dungeon.level.trueDistance(thrownPos, returnPos) / 20f;
					target.sprite.parent.add(new AlphaTweener(visual, 1f, duration));
					return false;
				}
			}
			spend( TICK );
			return true;
		}

		private boolean actContextual() {
			if (phase == Phase.TERMINAL) { detach(); return true; }
			if (continuation == null) { parkUnbound(); return true; }
			if (dispatchRestoredLaunch) {
				// Full Actor.init must precede this first eligible act, not resume/onAdd.
				dispatchRestoredLaunch = false;
				Actor captured = capturedTargetID == 0 ? null : Actor.findById(capturedTargetID);
				return launchContextualReturn(captured instanceof Char ? (Char) captured : null);
			}
			if (phase == Phase.RETURN_LAUNCHED) return false;
			if (!continuation.hasSource()) {
				retireContextualReturn();
				return true;
			}
			left--;
			if (left > 0) {
				spend(TICK);
				return true;
			}

			phase = Phase.RETURN_LAUNCHED; // latch before caller validation or FX can re-enter
			final Char returnTarget = Actor.findChar(returnPos);
			capturedTargetID = returnTarget == null ? 0 : returnTarget.id();
			return launchContextualReturn(returnTarget);
		}

		private boolean launchContextualReturn(final Char returnTarget) {
			try {
				if (!continuation.isValid() || phase != Phase.RETURN_LAUNCHED) {
					retireContextualReturn();
					return true;
				}
				if (Game.instance == null || Game.scene() == null || target.sprite == null || target.sprite.parent == null) {
					resolveContextualReturn(returnTarget);
					return true;
				}
				MissileSprite visual = (MissileSprite) target.sprite.parent.recycle(MissileSprite.class);
				visual.reset(thrownPos, returnPos, boomerang, new Callback() {
					@Override public void call() { resolveContextualReturn(returnTarget); }
				});
				visual.alpha(0f);
				float duration = Dungeon.level.trueDistance(thrownPos, returnPos) / 20f;
				target.sprite.parent.add(new AlphaTweener(visual, 1f, duration));
				return false;
			} catch (RuntimeException | Error failure) {
				retireContextualReturn();
				throw failure;
			}
		}

		private void resolveContextualReturn(Char returnTarget) {
			if (phase != Phase.RETURN_LAUNCHED) return;
			phase = Phase.TERMINAL; // terminal even if validation/proc/callback throws or re-enters
			super.detach();
			boolean previous = boomerang.circlingBack;
			boomerang.circlingBack = true;
			try {
				if (returnTarget != null && returnTarget != target && continuation.shoot(returnTarget)) {
					boomerang.decrementDurability();
				}
			} finally {
				boomerang.circlingBack = previous;
				continuation.retire();
				CircleBack.this.next();
			}
		}
		
		private static final String BOOMERANG = "boomerang";
		private static final String THROWN_POS = "thrown_pos";
		private static final String RETURN_POS = "return_pos";
		private static final String RETURN_DEPTH = "return_depth";
		private static final String RETURN_BRANCH = "return_branch";
		private static final String LEFT = "left";
		private static final String CONTEXTUAL = "contextual_return";
		private static final String SCHEMA = "context_schema";
		private static final String SOURCE = "source_scope";
		private static final String EFFECTIVE_LEVEL = "effective_level";
		private static final String PHASE = "phase";
		private static final String CAPTURED_TARGET = "captured_target_id";
		private static final String RELATIVE_DELAY = "relative_delay";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(BOOMERANG, boomerang);
			bundle.put(THROWN_POS, thrownPos);
			bundle.put(RETURN_POS, returnPos);
			bundle.put(RETURN_DEPTH, returnDepth);
			bundle.put(RETURN_BRANCH, returnBranch);
			bundle.put(LEFT, left);
			if (contextual) {
				bundle.put(CONTEXTUAL, true);
				bundle.put(SCHEMA, 1);
				bundle.put(SOURCE, source);
				bundle.put(EFFECTIVE_LEVEL, effectiveLevel);
				bundle.put(PHASE, phase.name());
				bundle.put(CAPTURED_TARGET, capturedTargetID);
				bundle.put(RELATIVE_DELAY, hasParkedDelay ? parkedDelay : cooldown());
			}
		}
		
		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			com.watabou.utils.Bundlable decoded = bundle.get(BOOMERANG);
			boomerang = decoded instanceof HeavyBoomerang ? (HeavyBoomerang) decoded : null;
			thrownPos = bundle.getInt(THROWN_POS);
			returnPos = bundle.getInt(RETURN_POS);
			returnDepth = bundle.getInt(RETURN_DEPTH);
			returnBranch = bundle.contains(RETURN_BRANCH) ? bundle.getInt(RETURN_BRANCH) : 0;
			left = bundle.contains(LEFT) ? bundle.getInt(LEFT) : 0; // native legacy missing-counter default
			initialized = true;
			continuation = null;
			source = null;
			boundLevel = null;
			resumeEntering = dispatchRestoredLaunch = hasParkedDelay = false;
			phase = Phase.WAITING;
			contextual = bundle.contains(CONTEXTUAL) || bundle.contains(SCHEMA) || bundle.contains(SOURCE);
			if (!contextual) return;
			validData = true;
			for (String key : new String[]{CONTEXTUAL, SCHEMA, SOURCE, EFFECTIVE_LEVEL, PHASE, CAPTURED_TARGET,
					RELATIVE_DELAY, LEFT, BOOMERANG, THROWN_POS, RETURN_POS, RETURN_DEPTH, RETURN_BRANCH}) {
				if (!bundle.contains(key)) validData = false;
			}
			com.watabou.utils.Bundlable identity = bundle.get(SOURCE);
			source = identity instanceof SourceScope ? ((SourceScope) identity).snapshot() : null;
			effectiveLevel = bundle.getInt(EFFECTIVE_LEVEL);
			capturedTargetID = bundle.getInt(CAPTURED_TARGET);
			parkedDelay = bundle.getFloat(RELATIVE_DELAY);
			hasParkedDelay = true; // never recapture inherited raw Actor.time after Actor.add
			try { phase = Phase.valueOf(bundle.getString(PHASE)); }
			catch (IllegalArgumentException malformed) { validData = false; phase = Phase.TERMINAL; }
			validData &= bundle.getBoolean(CONTEXTUAL) && bundle.getInt(SCHEMA) == 1 && boomerang != null
					&& source != null && source.isWellFormed() && capturedTargetID >= 0
					&& left >= 0 && left <= 3 && (phase != Phase.WAITING || left > 0)
					&& (phase != Phase.RETURN_LAUNCHED || left == 0)
					&& !Float.isNaN(parkedDelay) && !Float.isInfinite(parkedDelay);
			if (boomerang != null) {
				boomerang.parent = null;
				boomerang.spawnedForEffect = true;
				boomerang.setID = UNASSIGNED_SET_ID;
				boomerang.quantity(0);
			}
			if (!validData) phase = Phase.TERMINAL;
			dispatchRestoredLaunch = phase == Phase.RETURN_LAUNCHED;
		}
	}
	
}
