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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.BlacksmithOwned;
import com.shatteredpixel.shatteredpixeldungeon.levels.returnboss.BlacksmithEncounter;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalGuardian;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.CrystalWisp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalSentry;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollExile;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollGuard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Pylon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RotLasher;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.noosa.Image;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public abstract class ChampionEnemy extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	protected int color;
	protected int rays;
	private long detachedBlacksmithEncounter;

	public final void rememberBlacksmithOwnership(BlacksmithOwned ownership) {
		if (ownership.target == target) detachedBlacksmithEncounter = ownership.encounterId;
	}

	protected final long blacksmithEncounterId() {
		long liveId = BlacksmithOwned.encounterId(target);
		return liveId != 0 ? liveId : detachedBlacksmithEncounter;
	}

	protected final boolean suppressDeathEffects() {
		BlacksmithEncounter encounter = BlacksmithEncounter.current();
		return encounter != null && encounter.cleaningUp() && target instanceof Mob
				&& (encounter.owns((Mob) target)
				|| (encounter.id() != 0 && encounter.id() == blacksmithEncounterId()));
	}

	@Override
	public int icon() {
		return BuffIndicator.CORRUPT;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(color);
	}

	@Override
	public void fx(boolean on) {
		if (on) target.sprite.aura( color, rays );
		else target.sprite.clearAura();
	}
	@Override
	public boolean act() {
		if (!(this instanceof RandomMiniBoss) && target.buff(RandomMiniBoss.class) != null) {
			detach();
			return true;
		}
		if (Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)
				&& hero != null && hero.isAlive() && target instanceof Mob && target.isAlive()
				&& target.alignment == Char.Alignment.ENEMY
				&& !(target instanceof GnollExile)) {
			((Mob)target).beckon(hero.pos);
		}
		if(!target.isAlive()){
			detach();

		}
		spend(TICK);
		return super.act();
	}

	public void onAttackProc(Char enemy ){

	}

	public boolean canAttackWithExtraReach( Char enemy, int extraReach ){
		return false;
	}

	public float meleeDamageFactor(){
		return 1f;
	}

	public float damageTakenFactor(){
		return 1f;
	}

	public float evasionAndAccuracyFactor(){
		return 1f;
	}

	{
		immunities.add(AllyBuff.class);
	}

	public float speedFactor(){
		return 1f;
	}

	public float attackSpeedFactor(){
		return 1f;
	}

	@Override
	public boolean attachTo(Char target) {
		if (target != null) {
			if (this instanceof RandomMiniBoss) {
				for (ChampionEnemy buff : target.buffs(ChampionEnemy.class)) {
					if (!(buff instanceof RandomMiniBoss)) {
						return false;
					}
				}
			} else if (target.buff(RandomMiniBoss.class) != null) {
				return false;
			}
		}
		return super.attachTo(target);
	}

	public static void rollGiveChampion(Char m){
		if (m.buff(RandomMiniBoss.class) != null) return;

		Class<?extends ChampionEnemy> buffCls;
		int random = 10;
		switch (Random.Int(random)){
			case 0: default:    buffCls = ChampionEnemy.Blazing.class;      break;
			case 1:             buffCls = ChampionEnemy.Projecting.class;   break;
			case 2:             buffCls = ChampionEnemy.AntiMagic.class;    break;
			case 3:             buffCls = ChampionEnemy.Giant.class;        break;
			case 4:             buffCls = ChampionEnemy.Blessed.class;      break;
			case 5:             buffCls = ChampionEnemy.Growing.class;      break;
			case 6:				buffCls = ChampionEnemy.Corrosion.class;      break;
			case 7:				buffCls = ChampionEnemy.Haste.class;      break;
			case 8:				buffCls = ChampionEnemy.Holy.class;      break;
			case 9:				buffCls = ChampionEnemy.Transform.class;      break;
		}
		if(m instanceof Brute && buffCls==ChampionEnemy.Transform.class){
			buffCls=ChampionEnemy.Holy.class;
		}
		Buff.affect(m, buffCls);
	}


	public static void rollForChampion(Mob m){
		boolean applied = rollForChampion(m.getClass(), () -> m.buff(RandomMiniBoss.class) != null,
				Dungeon.mobsToChampion, Dungeon.challenges, Dungeon::scalingDepth, null,
				count -> Dungeon.mobsToChampion = count, type -> Buff.affect(m, type));
		if (applied && m.state != m.PASSIVE) m.state = m.WANDERING;
	}

	public static boolean addTowerAffixes(Mob mob, int count, java.util.Random generator, boolean openSpace) {
		if (mob == null || mob.alignment != Char.Alignment.ENEMY || mob.state == mob.PASSIVE
				|| Char.hasProp(mob, Char.Property.BOSS) || Char.hasProp(mob, Char.Property.MINIBOSS)
				|| mob.buff(RandomMiniBoss.class) != null) return false;
		List<Class<? extends ChampionEnemy>> pool = new ArrayList<>(Arrays.asList(
				Blazing.class, Projecting.class, AntiMagic.class, Giant.class, Blessed.class, Growing.class));
		// The position is already fixed when natural spawns become champions.
		if (!openSpace) pool.remove(Giant.class);
		while (count > 0 && !pool.isEmpty()) {
			Class<? extends ChampionEnemy> type = pool.remove(generator.nextInt(pool.size()));
			if (mob.buff(type) == null && Buff.affect(mob, type).target == mob) count--;
		}
		return count == 0;
	}

	/** Shares the exact draw and counter transition without constructing a character or buff. */
	public static boolean rollForChampion(Class<? extends Mob> type, BooleanSupplier miniBoss,
			int mobsToChampion, int challenges, IntSupplier scalingDepth, java.util.Random generator,
			IntConsumer updateCounter, Consumer<Class<? extends ChampionEnemy>> apply) {
		if (mobsToChampion <= 0) {
			mobsToChampion = 8;
			updateCounter.accept(mobsToChampion);
		}

		if (miniBoss.getAsBoolean()) return false;

		mobsToChampion--;
		updateCounter.accept(mobsToChampion);

		//we roll for a champion enemy even if we aren't spawning one to ensure that
		//mobsToChampion does not affect levelgen RNG (number of calls to Random.Int() is constant)
		Class<?extends ChampionEnemy> buffCls;
		int random = 6;
		if((challenges & Challenges.EXTREME_ENVIRONMENT) != 0 && (challenges & Challenges.CHAMPION_ENEMIES) != 0){
			random = 10;
		} else if((challenges & Challenges.HARSH_ENVIRONMENT) != 0 && (challenges & Challenges.CHAMPION_ENEMIES) != 0){
			random = 8;
		}
		switch (Random.Int(random, generator)){
			case 0: default:    buffCls = Blazing.class;      break;
			case 1:             buffCls = Projecting.class;   break;
			case 2:             buffCls = AntiMagic.class;    break;
			case 3:             buffCls = Giant.class;        break;
			case 4:             buffCls = Blessed.class;      break;
			case 5:             buffCls = Growing.class;      break;
			case 6:				buffCls = Corrosion.class;      break;
			case 7:				buffCls = Haste.class;      break;
			case 8:				buffCls = Holy.class;      break;
			case 9:				buffCls = Transform.class;      break;
		}
		if(Ghoul.class.isAssignableFrom(type) && (buffCls == Holy.class || buffCls == Transform.class)){
			switch (Random.Int(random, generator)){
				case 0: default:    buffCls = Blazing.class;      break;
				case 1:             buffCls = Projecting.class;   break;
				case 2:             buffCls = AntiMagic.class;    break;
				case 3:             buffCls = Giant.class;        break;
				case 4:             buffCls = Blessed.class;      break;
				case 5:             buffCls = Growing.class;      break;
				case 6:				buffCls = Corrosion.class;      break;
				case 7:				buffCls = Haste.class;      break;
			}
		}

		if (mobsToChampion <= 0 && (challenges & Challenges.CHAMPION_ENEMIES) != 0) {
			if(Brute.class.isAssignableFrom(type) && buffCls==ChampionEnemy.Transform.class){
				buffCls=ChampionEnemy.Holy.class;
			}
			if (Crab.class.isAssignableFrom(type)  && scalingDepth.getAsInt() <= 3) return false;
			if (Thief.class.isAssignableFrom(type) && scalingDepth.getAsInt() <= 4) return false;
			if (Guard.class.isAssignableFrom(type) && scalingDepth.getAsInt() <= 7) return false;
			if (Bat.class.isAssignableFrom(type)   && scalingDepth.getAsInt() <= 9) return false;

			apply.accept(buffCls);
			mobsToChampion += 8 - Math.min(20, scalingDepth.getAsInt()-1)/10f;
			updateCounter.accept(mobsToChampion);
			return true;
		}
		return false;
	}

	public static class Blazing extends ChampionEnemy {

		{
			color = 0xFF8800;
			rays = 4;
		}

		@Override
		public void onAttackProc(Char enemy) {
			if (!Dungeon.level.water[enemy.pos]) {
				Buff.affect(enemy, Burning.class).reignite(enemy);
			}
		}

		@Override
		public void detach() {
			if (suppressDeathEffects()) {
				super.detach();
				return;
			}
			//don't trigger when killed by being knocked into a pit
			if (target.flying || !Dungeon.level.pit[target.pos]) {
				for (int i : PathFinder.NEIGHBOURS9) {
					if (!Dungeon.level.solid[target.pos + i] && !Dungeon.level.water[target.pos + i]) {
						GameScene.add(Blob.seed(target.pos + i, 2, Fire.class));
					}
				}
			}
			super.detach();
		}

		@Override
		public float meleeDamageFactor() {
			return 1.25f;
		}

		{
			immunities.add(Burning.class);
		}
	}

	public static class RandomMiniBoss extends ChampionEnemy {

		private static final String HEALTH_BOOST = "health_boost";

		private int healthBoost;
		private boolean restoredFromBundle;
		private boolean healthBoostApplied;

		{
			color = 0xFFFFFF;
			rays = 6;
		}
        @Override
        public void fx(boolean on) {
            if (on) target.sprite.add(CharSprite.State.MARKED);
            else target.sprite.remove(CharSprite.State.MARKED);
        }

		@Override
		public int icon() {
			return BuffIndicator.MINIBOSS;
		}

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)) {
				if (healthBoost <= 0) {
					healthBoost = Math.max(0, Dungeon.scalingDepth() * 3);
				}
				if (!restoredFromBundle) {
					target.HT += healthBoost;
					target.HP += healthBoost;
				}
				restoredFromBundle = false;
				healthBoostApplied = true;
				return true;
			}
			return false;
		}

		@Override
		public void detach() {
			if (healthBoostApplied && target != null) {
				target.HT = Math.max(1, target.HT - healthBoost);
				target.HP = Math.min(target.HP, target.HT);
				healthBoostApplied = false;
			}
			super.detach();
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(HEALTH_BOOST, healthBoost);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			healthBoost = bundle.contains(HEALTH_BOOST)
					? Math.max(0, bundle.getInt(HEALTH_BOOST))
					: Math.max(0, Dungeon.scalingDepth() * 3);
			restoredFromBundle = true;
		}

		@Override
		public float meleeDamageFactor() {
			return 1.12f + Dungeon.scalingDepth()*0.02f;
		}

		@Override
		public float damageTakenFactor() {
			return 1.0f;
		}

		@Override
		public float evasionAndAccuracyFactor() {
			return 1.16f + Dungeon.scalingDepth()*0.01f;
		}

		public static boolean validTarget(Mob mob) {
			return mob != null
					&& mob.alignment == Char.Alignment.ENEMY
					&& !mob.properties().contains(Char.Property.BOSS)
					&& !mob.properties().contains(Char.Property.MINIBOSS)
					&& mob.buffs(ChampionEnemy.class).isEmpty()
					&& !(mob instanceof RotLasher)
					&& !(mob instanceof Statue)
					&& !(mob instanceof ArmoredStatue)
					&& !(mob instanceof CrystalGuardian)
					&& !(mob instanceof Pylon)
					&& !(mob instanceof FungalSentry)
					&& !(mob instanceof DemonSpawner)
					&& !(mob instanceof Mimic)
					&& !(mob instanceof Piranha)
					&& !(mob instanceof Bee);
		}

		public static boolean validTarget(Mob mob, boolean miningLevel) {
			return validTarget(mob)
					&& (!miningLevel || (!(mob instanceof GnollGuard) && !(mob instanceof CrystalWisp)));
		}
	}

	public static class Projecting extends ChampionEnemy {

		{
			color = 0x8800FF;
			rays = 4;
		}

		@Override
		public float meleeDamageFactor() {
			return 1.25f;
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy, int extraReach) {
			int reach = 4 + extraReach;
			if (Dungeon.level.distance( target.pos, enemy.pos ) > reach){
				return false;
			} else {
				boolean[] passable = BArray.not(Dungeon.level.solid, null);
				for (Char ch : Actor.chars()) {
					//our own tile is always passable
					passable[ch.pos] = ch == target;
				}

				PathFinder.buildDistanceMap(enemy.pos, passable, reach);

				return PathFinder.distance[target.pos] <= reach;
			}
		}
	}

	public static class AntiMagic extends ChampionEnemy {

		{
			color = 0x00FF00;
			rays = 5;
		}

		@Override
		public float damageTakenFactor() {
			return 0.5f;
		}

		{
			immunities.addAll(com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic.RESISTS);
		}

	}

	//Also makes target large, see Char.properties()
	public static class Giant extends ChampionEnemy {

		{
			color = 0x0088FF;
			rays = 5;
		}

		@Override
		public float damageTakenFactor() {
			return 0.25f;
		}

		@Override
		public boolean canAttackWithExtraReach(Char enemy, int extraReach) {
			int reach = 2 + extraReach;
			if (Dungeon.level.distance( target.pos, enemy.pos ) > reach){
				return false;
			} else {
				boolean[] passable = BArray.not(Dungeon.level.solid, null);
				for (Char ch : Actor.chars()) {
					//our own tile is always passable
					passable[ch.pos] = ch == target;
				}

				PathFinder.buildDistanceMap(enemy.pos, passable, reach);

				return PathFinder.distance[target.pos] <= reach;
			}
		}
	}

	public static class Blessed extends ChampionEnemy {

		{
			color = 0xFFFF00;
			rays = 6;
		}

		@Override
		public float evasionAndAccuracyFactor() {
			return 4f;
		}
	}

	public static class Growing extends ChampionEnemy {

		{
			color = 0xFF2222; //a little white helps it stick out from background
			rays = 6;
		}

		private float multiplier = 1.19f;

		@Override
		public boolean act() {
			multiplier += 0.01f;
			spend(Math.round(3f * multiplier));
			return true;
		}

		@Override
		public float meleeDamageFactor() {
			return multiplier;
		}

		@Override
		public float damageTakenFactor() {
			return 1f/multiplier;
		}

		@Override
		public float evasionAndAccuracyFactor() {
			return multiplier;
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", (int)(100*(multiplier-1)), (int)(100*(1 - 1f/multiplier)));
		}

		private static final String MULTIPLIER = "multiplier";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(MULTIPLIER, multiplier);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			multiplier = bundle.getFloat(MULTIPLIER);
		}
	}

	public static class Corrosion extends ChampionEnemy {

		{
			color = 0x2F4F4F;
			rays = 6;
		}

		@Override
		public void onAttackProc(Char enemy) {
			Buff.affect(enemy, Ooze.class).set(3);
		}

		@Override
		public void detach() {
			if (suppressDeathEffects()) {
				super.detach();
				return;
			}
			//don't trigger when killed by being knocked into a pit
			int pos = target.pos;
			for (int i : PathFinder.NEIGHBOURS9){
				Splash.at(pos+i, 0x000000, 5);
				if (Actor.findChar(pos+i) != null)
					Buff.affect(Actor.findChar(pos+i), Ooze.class).set( Ooze.DURATION/2 );
			}
			super.detach();
		}

		@Override
		public float attackSpeedFactor(){
			return 2f;
		}
	}

	public static class Haste extends ChampionEnemy {

		{
			color = 0xFFD700;
			rays = 6;
		}

		@Override
		public float attackSpeedFactor(){
			return 2f;
		}
		@Override
		public float speedFactor(){
			return 1.5f;
		}
	}

	public static class Holy extends ChampionEnemy {

		{
			color = 0xFFFFFF;
			rays = 6;
		}

		@Override
		public float damageTakenFactor() {
			return 0.75f;
		}

	}

	public static class Transform extends ChampionEnemy {

		private boolean detached;

		{
			color = 0x808080;
			rays = 6;
		}

		@Override
		public float damageTakenFactor() {
			return 0.75f;
		}
		@Override
		public void detach() {
			if (detached || target == null) return;
			detached = true;
			boolean cleaningUp = suppressDeathEffects();
			long encounterId = blacksmithEncounterId();
			int pos = target.pos;
			Char.Alignment alignment = target.alignment;
			super.detach();
			if (cleaningUp) return;
			if (Dungeon.level == null || pos < 0 || pos >= Dungeon.level.length()) return;
			Mob mob = Dungeon.level.createMob();
			if (mob == null) return;
			if (mob.state != mob.PASSIVE) {
				mob.state = mob.WANDERING;
			}
			mob.alignment = alignment;
			BlacksmithOwned.inherit(mob, encounterId);

			Class<?extends ChampionEnemy> buffCls;
			int random = 6;
			if(Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT) && Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES)){
				random = 10;
			} else if(Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT) && Dungeon.isChallenged(Challenges.CHAMPION_ENEMIES)){
				random = 8;
			}
			switch (Random.Int(random)){
				case 0: default:    buffCls = Blazing.class;      break;
				case 1:             buffCls = Projecting.class;   break;
				case 2:             buffCls = AntiMagic.class;    break;
				case 3:             buffCls = Giant.class;        break;
				case 4:             buffCls = Blessed.class;      break;
				case 5:             buffCls = Growing.class;      break;
				case 6:				buffCls = Corrosion.class;      break;
				case 7:				buffCls = Haste.class;      break;
				case 8:				buffCls = Holy.class;      break;
				case 9:				buffCls = Transform.class;      break;
			}
			if(mob.buffs(ChampionEnemy.class).isEmpty()){
				Buff.affect(mob, buffCls);
			}
			mob.pos = pos;
			mob.HP=Math.round(mob.HT/3);
			GameScene.add( mob );
			if (encounterId != 0 && Actor.findById(mob.id()) == null) Actor.add(mob);
			mob.updateSpriteState();
			if (mob.sprite != null) ScrollOfTeleportation.appear(mob, mob.pos);
		}
	}



}
