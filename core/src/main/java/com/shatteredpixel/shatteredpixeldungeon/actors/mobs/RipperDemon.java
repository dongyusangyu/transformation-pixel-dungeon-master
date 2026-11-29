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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.MeditationEncounter;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RipperSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.GameMath;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class RipperDemon extends Mob {

	{
		spriteClass = RipperSprite.class;

		HP = HT = 60;
		defenseSkill = 22;
		viewDistance = Light.DISTANCE;

		EXP = 9; //for corrupting
		maxLvl = -2;

		HUNTING = new Hunting();

		baseSpeed = 1f;

		properties.add(Property.DEMONIC);
		properties.add(Property.UNDEAD);
	}

	@Override
	public float spawningWeight() {
		return 0;
	}

	@Override
	public int damageRoll() {
		return templateDamageRoll(15, 25);
	}

	@Override
	public int attackSkill( Char target ) {
		return templateAccuracy(30);
	}

	@Override
	public float attackDelay() {
		return super.attackDelay()*0.5f;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + baseArmorRoll();
	}

	protected int baseArmorRoll() {
		return templateArmorRoll(0, 4);
	}

	private static final String LAST_ENEMY_POS = "last_enemy_pos";
	private static final String LAST_SEEN_ENEMY_ID = "last_seen_enemy_id";
	private static final String LEAP_POS = "leap_pos";
	private static final String LEAP_CD = "leap_cd";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LAST_ENEMY_POS, lastEnemyPos);
		bundle.put(LAST_SEEN_ENEMY_ID, lastSeenEnemyId);
		bundle.put(LEAP_POS, leapPos);
		bundle.put(LEAP_CD, leapCooldown);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		lastEnemyPos = bundle.contains(LAST_ENEMY_POS) ? bundle.getInt(LAST_ENEMY_POS) : -1;
		lastSeenEnemyId = bundle.contains(LAST_SEEN_ENEMY_ID) ? bundle.getInt(LAST_SEEN_ENEMY_ID) : -1;
		leapPos = bundle.contains(LEAP_POS) ? bundle.getInt(LEAP_POS) : -1;
		leapCooldown = bundle.getFloat(LEAP_CD);
	}

	private int lastEnemyPos = -1;
	private int lastSeenEnemyId = -1;

	@Override
	protected boolean act() {
		cancelLeapUnlessHunting();
		boolean wasPreparing = leapPos != -1;
		AiState lastState = state;
		boolean result = super.act();
		cancelLeapUnlessHunting();
		if (wasPreparing && leapPos != -1 && cancelLeapWhenTurnSkipped()) {
			clearLeapWarning();
			if (sprite != null) sprite.idle();
		}
		if (paralysed <= 0) leapCooldown --;

		//if state changed from wandering to hunting, we haven't acted yet, don't update.
		if (!(lastState == WANDERING && state == HUNTING)) {
			if (enemy != null) {
				lastEnemyPos = enemy.pos;
			} else if (Dungeon.hero != null) {
				lastEnemyPos = Dungeon.hero.pos;
			}
			lastSeenEnemyId = enemy != null && enemySeen ? enemy.id() : -1;
		}

		return result;
	}

	private int leapPos = -1;
	private float leapCooldown = 0;

	private void cancelLeapUnlessHunting() {
		if (state != HUNTING && leapPos != -1) clearLeapWarning();
	}

	private void clearLeapWarning() {
		TargetedCell.clear(this);
		leapPos = -1;
	}

	protected final int pendingLeapCell() {
		return leapPos;
	}

	protected final void cancelLeap() {
		if (leapPos == -1) return;
		clearLeapWarning();
		if (sprite != null) sprite.idle();
	}

	protected boolean cancelLeapWhenTurnSkipped() {
		return false;
	}

	protected final int previousLeapTargetPosition(Char target) {
		return target.id() == lastSeenEnemyId ? lastEnemyPos : -1;
	}

	protected boolean leapReady(Char target) {
		return leapCooldown <= 0 && Dungeon.level.distance(pos, target.pos) >= 3;
	}

	protected int predictLeapTarget(Char target) {
		if (lastEnemyPos == target.pos) return target.pos;
		int closestIdx = 0;
		for (int i = 1; i < PathFinder.CIRCLE8.length; i++) {
			if (Dungeon.level.trueDistance(lastEnemyPos, target.pos + PathFinder.CIRCLE8[i])
					< Dungeon.level.trueDistance(lastEnemyPos, target.pos + PathFinder.CIRCLE8[closestIdx])) {
				closestIdx = i;
			}
		}
		return target.pos + PathFinder.CIRCLE8[(closestIdx + 4) % 8];
	}

	protected boolean canLeapTo(int cell) {
		return cell != pos && Dungeon.level.insideMap(cell)
				&& traceLeap(cell) == cell;
	}

	private int traceLeap(int cell) {
		return new Ballistica(pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos;
	}

	protected int resolveLeapLanding(int warnedCell) {
		return Dungeon.level.insideMap(warnedCell) ? traceLeap(warnedCell) : -1;
	}

	protected float spendLeapWarning(Char target) {
		// Don't overly punish players with slow attack or move speed.
		float warningDelay = GameMath.gate(attackDelay(), (int)Math.ceil(target.cooldown()), 3 * attackDelay());
		spend(warningDelay);
		return warningDelay;
	}

	protected void onLeapExecution() {
		leapCooldown = Random.NormalIntRange(2, 4);
	}

	protected boolean canExecuteLeap() {
		return true;
	}

	protected boolean canStandAfterLeap(int cell, boolean passableOnly) {
		return passableOnly ? Dungeon.level.passable[cell] : !Dungeon.level.solid[cell];
	}

	protected void beforeOccupyingLeapCell() {
	}

	protected void afterOccupyingLeapCell(int landing) {
	}

	private int findLeapBounce(int landing, boolean passableOnly) {
		int closest = -1;
		for (int offset : PathFinder.NEIGHBOURS8) {
			int cell = landing + offset;
			if (Dungeon.level.insideMap(cell)
					&& canStandAfterLeap(cell, passableOnly)
					&& Actor.findChar(cell) == null
					&& (closest == -1 || Dungeon.level.trueDistance(pos, cell) < Dungeon.level.trueDistance(pos, closest))) {
				closest = cell;
			}
		}
		return closest;
	}

	protected void applyLeapHit(Char victim, boolean animate) {
		if (victim != null && alignment != victim.alignment) {
			if (hit(this, victim, Char.INFINITE_ACCURACY, DamageTag.PHYSICAL)) {
				Buff.affect(victim, Bleeding.class).set(0.75f * damageRoll());
				if (!victim.isInvulnerable(getClass())) {
					MeditationEncounter.onAttackHit(this, victim, DamageTag.RANGED);
				}
				if (victim.sprite != null) victim.sprite.flash();
				if (animate) Sample.INSTANCE.play(Assets.Sounds.HIT);
			} else {
				if (victim.sprite != null) victim.sprite.showStatus(CharSprite.NEUTRAL, victim.defenseVerb());
				if (animate) Sample.INSTANCE.play(Assets.Sounds.MISS);
			}
		}
	}

	private void finishLeap(Char victim, int landing, int endPos, boolean animate) {
		applyLeapHit(victim, animate);
		if (animate && endPos != landing) {
			Actor.add(new Pushing(this, landing, endPos));
		}
		pos = endPos;
		beforeOccupyingLeapCell();
		if (sprite != null) {
			if (!animate && sprite.parent != null) sprite.place(pos);
			sprite.idle();
		}
		Dungeon.level.occupyCell(this);
		afterOccupyingLeapCell(landing);
	}

	protected boolean canFinishAnimatedLeap(int landing, int endPos) {
		return true;
	}

	private boolean executeLeap() {
		int warnedCell = leapPos;
		clearLeapWarning();
		onLeapExecution();

		int landing = rooted || !canExecuteLeap() ? -1 : resolveLeapLanding(warnedCell);
		if (landing < 0 || landing == pos) {
			if (sprite != null) sprite.idle();
			return true;
		}

		Char victim = Actor.findChar(landing);
		int bouncePos = victim == null ? landing : findLeapBounce(landing, true);
		if (bouncePos == -1) bouncePos = findLeapBounce(landing, false);
		if (bouncePos == -1) {
			if (sprite != null) sprite.idle();
			return true;
		}

		final int endPos = bouncePos;
		final CharSprite leapingSprite = sprite;
		final Level level = Dungeon.level;
		if (leapingSprite == null || leapingSprite.parent == null) {
			finishLeap(victim, landing, endPos, false);
			return true;
		}

		leapingSprite.visible = level.heroFOV[pos] || level.heroFOV[landing] || level.heroFOV[endPos];
		leapingSprite.jump(pos, landing, new Callback() {
			@Override
			public void call() {
				try {
					if (Dungeon.level == level && sprite == leapingSprite && isAlive()) {
						if (canFinishAnimatedLeap(landing, endPos)) {
							finishLeap(victim, landing, endPos, true);
						} else {
							leapingSprite.place(pos);
							leapingSprite.idle();
						}
					}
				} finally {
					next();
				}
			}
		});
		return false;
	}

	public class Hunting extends Mob.Hunting {

		@Override
		public boolean act( boolean enemyInFOV, boolean justAlerted ) {

			if (leapPos != -1) return executeLeap();

			enemySeen = enemyInFOV;
			if (enemyInFOV && !isCharmedBy( enemy ) && canAttack( enemy )) {

				recentlyAttackedBy.clear();
				target = enemy.pos;
				return doAttack( enemy );

			} else {

				if (handleRecentAttackers()){
					return act(true, justAlerted);
				}

				if (enemyInFOV) {
					target = enemy.pos;
				} else if (enemy == null) {
					state = WANDERING;
					target = Dungeon.level.randomDestination( RipperDemon.this );
					return true;
				}

				if (enemyInFOV && !rooted && leapReady(enemy)) {
					int targetPos = predictLeapTarget(enemy);
					if (!canLeapTo(targetPos)) {
						targetPos = targetPos != enemy.pos && canLeapTo(enemy.pos) ? enemy.pos : -1;
					}
					if (targetPos != -1) {
						leapPos = targetPos;
						float warningDelay = spendLeapWarning(enemy);
						if (sprite != null && sprite.parent != null
								&& (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[leapPos])) {
							GLog.w(Messages.get(RipperDemon.this, "leap"));
							sprite.parent.addToBack(new TargetedCell(leapPos, 0xFF0000, warningDelay).ownedBy(RipperDemon.this));
							((RipperSprite) sprite).leapPrep(leapPos);
							if (Dungeon.hero != null) Dungeon.hero.interrupt();
						}
						return true;
					}
				}

				int oldPos = pos;
				if (target != -1 && getCloser( target )) {

					spend( 1 / speed() );
					return moveSprite( oldPos,  pos );

				} else {
					spend( TICK );
					if (!enemyInFOV) {
						sprite.showLost();
						state = WANDERING;
						target = Dungeon.level.randomDestination( RipperDemon.this );
					}
					return true;
				}
			}
		}

	}

}
