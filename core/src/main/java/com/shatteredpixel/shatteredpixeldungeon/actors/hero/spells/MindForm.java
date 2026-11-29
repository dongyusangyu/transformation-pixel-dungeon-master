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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.Trinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.Gungnir;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class MindForm extends ClericSpell {

	public static MindForm INSTANCE = new MindForm();

	@Override
	public int icon() {
		return HeroIcon.MIND_FORM;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", itemLevel()) + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(hero));
	}

	@Override
	public float chargeUse(Hero hero) {
		return 3;
	}

	@Override
	public boolean canCast(Hero hero) {
		return super.canCast(hero) && hero.hasTalent(Talent.MIND_FORM);
	}

	public static int effectLevel(){
		return 2 + Dungeon.hero.pointsInTalent(Talent.MIND_FORM);
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {

		GameScene.show(new Trinity.WndItemtypeSelect(tome, this));

	}

	public static int itemLevel(){
		return 2 + Dungeon.hero.pointsInTalent(Talent.MIND_FORM);
	}

	//TODO selecting
	public static class targetSelector extends CellSelector.Listener {

		private Bundlable effect;
		private ClassArmor armor;
		private final Hero caster = Dungeon.hero;
		private final Level floor = Dungeon.level;
		private final Object ability = caster.armorAbility;
		private boolean used;

		public void setEffect(Bundlable effect, ClassArmor armor){
			this.effect = effect;
			this.armor = armor;
		}

		private boolean inOriginalRun() {
			return Dungeon.hero == caster && Dungeon.level == floor && caster.isAlive();
		}

		private boolean available(int cell) {
			return !used && inOriginalRun() && floor != null && cell >= 0 && cell < floor.length()
					&& caster.armorAbility == ability && armor != null && caster.belongings.armor() == armor
					&& effect != null && armor.charge >= Trinity.trinityChargeUsePerEffect(effect.getClass())
					&& (!(effect instanceof Wand) || caster.buff(MagicImmune.class) == null);
		}

		@Override public boolean agentMinCliCanSelect(int cell) { return available(cell); }

		private Wand wand(){
			if (effect instanceof Wand){
				((Wand) effect).level(effectLevel());
				((Wand) effect).curCharges = ((Wand) effect).maxCharges;
				((Wand) effect).identify(false);
				return (Wand)effect;
			}
			return null;
		}

		private MissileWeapon thrown(){
			if (effect instanceof MissileWeapon){
				((MissileWeapon) effect).level(effectLevel());
				((MissileWeapon) effect).repair(100);
				((MissileWeapon) effect).identify(false);
				((MissileWeapon) effect).spawnedForEffect = true;
				return (MissileWeapon) effect;
			}
			return null;
		}

		@Override
		public void onSelect(Integer target) {
			if (target == null || !available(target)){
				return;
			}
			if (wand() != null){
				Wand wand = wand();
				if (wand.tryToZap(hero, target)) {

					final Ballistica shot = new Ballistica( hero.pos, target, wand.collisionProperties(target));
					int cell = shot.collisionPos;

					if (target == hero.pos || cell == hero.pos) {
						GLog.i( Messages.get(Wand.class, "self_target") );
						return;
					}

					used = true;
					caster.busy();
					wand.setCurrent(caster);
					Dungeon.hero.sprite.zap(cell);

					//attempts to target the cell aimed at if something is there, otherwise targets the collision pos.
					if (Actor.findChar(target) != null)
						QuickSlotButton.target(Actor.findChar(target));
					else
						QuickSlotButton.target(Actor.findChar(cell));

					wand.beginChaosCast(hero, cell);
					wand.fx(shot, new Callback() {
						public void call() {
							if (!inOriginalRun()) return;
							wand.setCurrent(caster);
							wand.onZap(shot);
							if (Random.Float() < WondrousResin.extraCurseEffectChance()){
								WondrousResin.forcePositive = true;
								CursedWand.cursedZap(wand,
										hero,
										new Ballistica(hero.pos, cell, Ballistica.MAGIC_BOLT), new Callback() {
											@Override
											public void call() {
												WondrousResin.forcePositive = false;
											}
										});
							}
							armor.charge -= Trinity.trinityChargeUsePerEffect(wand.getClass());
							if(hero.pointsInTalent(Talent.SUMMON_FOLLOWER)>=1){
								ArrayList<Integer> respawnPoints = new ArrayList<>();

								for (int i = 0; i < PathFinder.NEIGHBOURS9.length; i++) {
									int p = hero.pos + PathFinder.NEIGHBOURS9[i];
									if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
										respawnPoints.add( p );
									}
								}

								int spawned = 0;
								while (spawned < hero.pointsInTalent(Talent.SUMMON_FOLLOWER) && respawnPoints.size() > 0) {
									int index = Random.index( respawnPoints );
									if (Random.Int(2)==0){
										Monk mob = new Monk();
										AllyBuff.affectAndLoot(mob, hero, ScrollOfSirensSong.Enthralled.class);
										mob.state= mob.HUNTING;
										GameScene.add( mob );
										ScrollOfTeleportation.appear( mob, respawnPoints.get( index ) );

									}else {
										Warlock mob = new Warlock();
										AllyBuff.affectAndLoot(mob, hero, ScrollOfSirensSong.Enthralled.class);
										mob.state= mob.HUNTING;
										GameScene.add( mob );
										ScrollOfTeleportation.appear( mob, respawnPoints.get( index ) );
									}




									respawnPoints.remove( index );

									spawned++;
								}
							}
							wand.wandUsed();
						}
					});
				}
			} else {
				MissileWeapon thrown = thrown();
				if (thrown == null) {
					return;
				}
				if (!canUseThrownEffect(thrown)) {
					return;
				}
				used = true;
				thrown.cast(hero, target);
				armor.charge -= Trinity.trinityChargeUsePerEffect(thrown.getClass());
				if(hero.pointsInTalent(Talent.SUMMON_FOLLOWER)>=1){
					ArrayList<Integer> respawnPoints = new ArrayList<>();

					for (int i = 0; i < PathFinder.NEIGHBOURS9.length; i++) {
						int p = hero.pos + PathFinder.NEIGHBOURS9[i];
						if (Actor.findChar( p ) == null && Dungeon.level.passable[p]) {
							respawnPoints.add( p );
						}
					}

					int spawned = 0;
					while (spawned < hero.pointsInTalent(Talent.SUMMON_FOLLOWER) && respawnPoints.size() > 0) {
						int index = Random.index( respawnPoints );
						if (Random.Int(2)==0){
							Monk mob = new Monk();
							AllyBuff.affectAndLoot(mob, hero, ScrollOfSirensSong.Enthralled.class);
							mob.state= mob.HUNTING;
							GameScene.add( mob );
							ScrollOfTeleportation.appear( mob, respawnPoints.get( index ) );

						}else {
							Warlock mob = new Warlock();
							AllyBuff.affectAndLoot(mob, hero, ScrollOfSirensSong.Enthralled.class);
							mob.state= mob.HUNTING;
							GameScene.add( mob );
							ScrollOfTeleportation.appear( mob, respawnPoints.get( index ) );
						}




						respawnPoints.remove( index );

						spawned++;
					}
				}
			}
		}

		private static boolean canUseThrownEffect(MissileWeapon thrown) {
			if (thrown instanceof Gungnir && !Gungnir.canThrowWithCurrentHP(hero.HP)) {
				GLog.w(Messages.get(thrown, "not_enough_health"));
				return false;
			}
			return true;
		}

		@Override
		public String prompt() {
			if (wand() != null){
				return Messages.get(Wand.class, "prompt");
			} else {
				return Messages.get(Item.class, "prompt");
			}
		}
	}

}
