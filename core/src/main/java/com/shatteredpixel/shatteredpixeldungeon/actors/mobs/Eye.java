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

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DisintegrationTrap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EyeSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class Eye extends Mob implements MagicalRangedAttack {
	
	{
		spriteClass = EyeSprite.class;
		
		HP = HT = 100;
		defenseSkill = 20;
		viewDistance = Light.DISTANCE;
		
		EXP = 13;
		maxLvl = 26;
		
		flying = true;

		HUNTING = new Hunting();

		properties.add(Property.DEMONIC);
	}

	public Eye() {
		this(true);
	}

	protected Eye(boolean initializeLoot) {
		if (initializeLoot) {
			loot = new Dewdrop();
			lootChance = 1f;
		}
	}

	@Override
	public int damageRoll() {
		return templateDamageRoll(20, 30);
	}

	@Override
	public int attackSkill( Char target ) {
		return templateAccuracy(30);
	}
	
	@Override
	public int drRoll() {
		return super.drRoll() + templateArmorRoll(0, 10);
	}
	
	protected Ballistica beam;
	protected int beamTarget = -1;
	private int beamCooldown;
	public boolean beamCharged;
	private transient boolean beamFiring;

	@Override
	protected boolean canAttack( Char enemy ) {
		if (!canUseDeathGazeAgainst(enemy)) {
			return super.canAttack(enemy);
		}

		if (beamCooldown == 0) {
			Ballistica aim = new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID);

			if (enemy.invisible == 0 && !isCharmedBy(enemy) && fieldOfView[enemy.pos]
					&& (super.canAttack(enemy) || aim.subPath(1, aim.dist).contains(enemy.pos))){
				beam = aim;
				beamTarget = enemy.pos;
				return true;
			} else {
				//if the beam is charged, it has to attack, will aim at previous location of target.
				return beamCharged;
			}
		} else {
			return super.canAttack(enemy);
		}
	}

	@Override
	public boolean canRangedAttack(Char target) {
		return target != null
				&& canUseDeathGazeAgainst(target)
				&& beamCharged
				&& beamCooldown == 0
				&& beam != null;
	}

	@Override
	protected boolean act() {
		if (beamCharged && state != HUNTING){
			cancelDeathGazeCharge();
		}
		if (beam == null && beamTarget != -1) {
			beam = new Ballistica(pos, beamTarget, Ballistica.STOP_SOLID);
			sprite.turnTo(pos, beamTarget);
		}
		if (beamCooldown > 0)
			beamCooldown--;
		return super.act();
	}

	@Override
	protected boolean doAttack( Char enemy ) {
		if (!canUseDeathGazeAgainst(enemy)) {
			cancelDeathGazeCharge();
			return super.doAttack(enemy);
		}

		beam = new Ballistica(pos, beamTarget, Ballistica.STOP_SOLID);
		if (beamCooldown > 0 || (!beamCharged && !beam.subPath(1, beam.dist).contains(enemy.pos))) {
			return super.doAttack(enemy);
		} else if (!beamCharged){
			((EyeSprite)sprite).charge( enemy.pos );
			spend( attackDelay()*2f );
			beamCharged = true;
			return true;
		} else {
			return doRangedAttack(enemy);
		}

	}

	@Override
	public boolean doRangedAttack(Char enemy) {
		if (!canUseDeathGazeAgainst(enemy)) {
			cancelDeathGazeCharge();
			spend(attackDelay());
			return true;
		}
		spend( attackDelay() );
		if (!beginDeathGaze()) {
			return true;
		}

		if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[beam.collisionPos] ) {
			sprite.zap( beam.collisionPos );
			return false;
		} else {
			sprite.idle();
			deathGaze();
			return true;
		}
	}

	protected boolean canUseDeathGazeAgainst(Char target) {
		return deathGazeAllowedWhenRangedBlocked(soulMarkBlocksRangedAttack(target));
	}

	protected boolean validateDeathGazeCharge(Char target) {
		if (RangedAttack.shouldInterruptCharge(beamCharged, canUseDeathGazeAgainst(target))) {
			cancelDeathGazeCharge();
			return false;
		}
		return beamCharged;
	}

	protected void cancelDeathGazeCharge() {
		beamCharged = false;
		beam = null;
		beamTarget = -1;
		if (sprite != null) sprite.idle();
	}

	static boolean deathGazeAllowedWhenRangedBlocked(boolean rangedAttackBlocked) {
		return !rangedAttackBlocked;
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		if (beamCharged || beamFiring) dmg /= 4;
		super.damage(dmg, src, damageTags);
	}

	@Override
	public void die(Object cause) {
		flying = false;
		super.die(cause);
	}
	
	//used so resistances can differentiate between melee and magical attacks
	public static class DeathGaze extends MagicalRangedAttack.SpellDamage {
		public DeathGaze() { this(null); }
		public DeathGaze(Char caster) { super(caster); }
	}

	private boolean beginDeathGaze() {
		if (!beamCharged || beamCooldown > 0 || beam == null) {
			return false;
		}

		beamCharged = false;
		beamCooldown = Random.IntRange(4, 6);
		beamFiring = true;
		return true;
	}

	public void deathGaze(){
		if (!beamFiring && !beginDeathGaze())
			return;

		beamFiring = false;

		boolean terrainAffected = false;

		Invisibility.dispel(this);
		for (int pos : deathGazeCells()) {

			if (Dungeon.level.flamable[pos]) {

				Dungeon.level.destroy( pos );
				GameScene.updateMap( pos );
				terrainAffected = true;

			}

			Char ch = Actor.findChar( pos );
			if (ch == null) {
				continue;
			}

			if (rangedHit(ch)) {
				int dmg = templateDamageRoll(30, 50);
				dmg = Math.round(dmg * AscensionChallenge.statModifier(this));

				//logic for fists or Yog-Dzewa taking 1/2 or 1/4 damage from aggression stoned minions
				if ( ch.buff(StoneOfAggression.Aggression.class) != null
						&& ch.alignment == alignment
						&& (Char.hasProp(ch, Property.BOSS) || Char.hasProp(ch, Property.MINIBOSS))){
					dmg *= 0.5f;
					if (ch instanceof YogDzewa){
						dmg *= 0.5f;
					}
				}

				ch.damage( dmg, new DeathGaze(this) , DamageTag.MAGICAL);
				if (Dungeon.level.heroFOV[pos]) {
					ch.sprite.flash();
					CellEmitter.center( pos ).burst( PurpleParticle.BURST, Random.IntRange( 1, 2 ) );
				}

				if (!ch.isAlive() && ch == Dungeon.hero) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail( this );
					GLog.n( Messages.get(this, "deathgaze_kill") );
				}
			} else {
				showRangedMiss(ch);
			}
		}

		if (terrainAffected) {
			Dungeon.observe();
		}

		beam = null;
		beamTarget = -1;
	}

	/**
	 * Cells struck when this eye releases its charged gaze. Specialized eyes may
	 * replace the line with another shape while retaining the shared damage rules.
	 */
	protected Iterable<Integer> deathGazeCells() {
		return beam.subPath(1, beam.dist);
	}

	//generates an average of 1 dew, 0.25 seeds, and 0.25 stones
	@Override
	public Item createLoot() {
		Item loot;
		switch(Random.Int(4)){
			case 0: case 1: default:
				loot = new Dewdrop();
				int ofs;
				do {
					ofs = PathFinder.NEIGHBOURS8[Random.Int(8)];
				} while (Dungeon.level.solid[pos + ofs] && !Dungeon.level.passable[pos + ofs]);
				if (Dungeon.level.heaps.get(pos+ofs) == null) {
					Dungeon.level.drop(new Dewdrop(), pos + ofs).sprite.drop(pos);
				} else {
					Dungeon.level.drop(new Dewdrop(), pos + ofs).sprite.drop(pos + ofs);
				}
				break;
			case 2:
				loot = Generator.randomUsingDefaults(Generator.Category.SEED);
				break;
			case 3:
				loot = Generator.randomUsingDefaults(Generator.Category.STONE);
				break;
		}
		return loot;
	}

	private static final String BEAM_TARGET     = "beamTarget";
	private static final String BEAM_COOLDOWN   = "beamCooldown";
	private static final String BEAM_CHARGED    = "beamCharged";
	private static final String BEAM_FIRING     = "beamFiring";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( BEAM_TARGET, beamTarget);
		bundle.put( BEAM_COOLDOWN, beamCooldown );
		bundle.put( BEAM_CHARGED, beamCharged );
		bundle.put( BEAM_FIRING, beamFiring );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(BEAM_TARGET))
			beamTarget = bundle.getInt(BEAM_TARGET);
		boolean restoredBeamFiring = bundle.getBoolean(BEAM_FIRING);
		beamCooldown = RangedAttack.restoredChargeCooldown(
				bundle.getInt(BEAM_COOLDOWN), restoredBeamFiring);
		beamCharged = RangedAttack.restoredCharge(
				bundle.getBoolean(BEAM_CHARGED), restoredBeamFiring);
		beamFiring = false;
	}

	{
		resistances.add( WandOfDisintegration.class );
		resistances.add( DeathGaze.class );
		resistances.add( DisintegrationTrap.class );
	}

	private class Hunting extends Mob.Hunting{
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			//even if enemy isn't seen, attack them if the beam is charged
			if (enemy != null && validateDeathGazeCharge(enemy) && canAttack(enemy)) {
				enemySeen = enemyInFOV;
				return doAttack(enemy);
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}
}
