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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightEquipmentSeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Blowpipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.nio.channels.Pipe;
import java.util.ArrayList;
import java.util.concurrent.Callable;

public class Dart extends MissileWeapon {

	{
		levelKnown = true;

		image = ItemSpriteSheet.DART;
		hitSound = Assets.Sounds.HIT_ARROW;
		hitSoundPitch = 1.3f;
		
		tier = 1;
		
		//infinite, even with penalties
		baseUses = 1000;

		//all darts share a set ID
		setID = 0L;
	}
	
	protected static final String AC_TIP = "TIP";
	
	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_TIP );
		return actions;
	}
	
	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TIP)){
			GameScene.selectItem(new TipSelector(hero));
		}
	}
	
	@Override
	public int min(int lvl) {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (bow != null){
			int bowLevel = TowerEquipmentRules.readLinkedLevel(this, bow);
			if (!(this instanceof TippedDart) && Dungeon.hero.buff(Crossbow.ChargedShot.class) != null){
				return bow.dartMin(bowLevel)    //crossbow dart damage
						+ 4 + bowLevel          //ability increases base dmg by 50%, scaling by 50%
						+ lvl;                  //another +1 per level (ring of sharpshooting)
			} else {
				return bow.dartMin(bowLevel)    //crossbow dart damage
						+ lvl;                  //another +1 per level (ring of sharpshooting)
			}
		}else if (pipe != null){
            if (!(this instanceof TippedDart) && Dungeon.hero.buff(Blowpipe.WeakChargedShot.class) != null) {
                //ability increases base dmg by 50%, scaling by 50%
                return  6 +                       //16 base
                        2 * TowerEquipmentRules.readLinkedLevel(this, pipe) + lvl;
            }else {
                return  4 +                     //4 base
                        TowerEquipmentRules.readLinkedLevel(this, pipe) + lvl;
            }
        } else {
			return  1 +     //1 base, down from 2
					lvl;    //scaling unchanged
		}
	}

	@Override
	public int max(int lvl) {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (bow != null){
			int bowLevel = TowerEquipmentRules.readLinkedLevel(this, bow);
			if (!(this instanceof TippedDart) && Dungeon.hero.buff(Crossbow.ChargedShot.class) != null){
				return bow.dartMax(bowLevel)    //crossbow dart damage
						+ 4 + bowLevel          //ability increases base dmg by 50%, scaling by 50%
						+ 2*lvl;                //another +2 per level (ring of sharpshooting)
			} else {
				return bow.dartMax(bowLevel)    //crossbow dart damage
						+ 2*lvl;                //another +2 per level (ring of sharpshooting)
			}
		}else if( pipe != null){
            if (!(this instanceof TippedDart) && Dungeon.hero.buff(Blowpipe.WeakChargedShot.class) != null) {
                //ability increases base dmg by 50%, scaling by 50%
                return 12 +                       //16 base
                        3 * TowerEquipmentRules.readLinkedLevel(this, pipe) + 2 * lvl;
            }
            else{
                return 10 +                       //12 base
                        2 * TowerEquipmentRules.readLinkedLevel(this, pipe) + 2 * lvl;
            }
        } else {
			return  2 +     //2 base, down from 5
					2*lvl;  //scaling unchanged
		}
	}
	
	protected static Crossbow bow;
	protected static Blowpipe pipe;

	private Crossbow sourceBow() {
		return isContextualExecution() ? null : bow;
	}

	private Blowpipe sourcePipe() {
		return isContextualExecution() ? null : pipe;
	}

	private void updateCrossbow(){
		if (isContextualExecution()) return;
		if (Dungeon.hero == null) {
			bow = null;
		} else if (Dungeon.hero.belongings.weapon() instanceof Crossbow){
			bow = (Crossbow) Dungeon.hero.belongings.weapon();
		} else if (Dungeon.hero.belongings.secondWep() instanceof Crossbow) {
			//player can instant swap anyway, so this is just QoL
			bow = (Crossbow) Dungeon.hero.belongings.secondWep();
		} else {
			bow = null;
		}
	}
	private void updateBlowpipe(){
		if (isContextualExecution()) return;
		if (Dungeon.hero == null) {
			pipe = null;
		} else if (Dungeon.hero.belongings.weapon() instanceof Blowpipe){
			pipe = (Blowpipe) Dungeon.hero.belongings.weapon();
		} else if (Dungeon.hero.belongings.secondWep() instanceof Blowpipe) {
			//player can instant swap anyway, so this is just QoL
			pipe = (Blowpipe) Dungeon.hero.belongings.secondWep();
		} else {
			pipe = null;
		}
	}

	public boolean crossbowHasEnchant( Char owner ){
		Crossbow bow = sourceBow();
		return bow != null && bow.enchantment != null
				&& owner.buff(MagicImmune.class) == null
				&& !HungerKnightEquipmentSeal.isActive(owner);
	}
	
	@Override
	public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (bow != null && bow.hasEnchant(type, owner)){
			return true;
		} else if (pipe != null && pipe.hasEnchant(type, owner)){
			return true;
		} else {
			return super.hasEnchant(type, owner);
		}
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		//don't update xbow here, as dart is the active weapon atm
		if (bow != null && owner.buff(Crossbow.ChargedShot.class) != null){
			return Char.INFINITE_ACCURACY;
		} else if (pipe != null && owner.buff(Blowpipe.WeakChargedShot.class) != null){
			return Char.INFINITE_ACCURACY;
		} else {
			float accuracy = super.accuracyFactor(owner, target);
			if (owner instanceof Hero && target != null && target.alignment != owner.alignment){
				accuracy *= Talent.bullseyeAccuracyFactor((Hero) owner);
			}
			return accuracy;
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (bow != null && !processingChargedShot){
			damage = bow.proc(attacker, defender, damage);
		}
		if (pipe != null && !processingChargedShot) {
			damage = pipe.proc(attacker, defender, damage);
		}

		int dmg = super.proc(attacker, defender, damage);
		if (!isContextualExecution() && !processingChargedShot) {
			processChargedShot(defender, damage);
		}
		return dmg;
	}

	@Override
	public int throwPos(Hero user, int dst) {
		updateCrossbow();
		updateBlowpipe();
		return super.throwPos(user, dst);
	}

	@Override
	public Weapon crystalSourceWeapon() {
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (!hasCrystalEnchantment()) {
			if (bow != null) return bow;
			if (pipe != null) return pipe;
		}
		return super.crystalSourceWeapon();
	}

	@Override
	protected void onThrow(int cell) {
		updateCrossbow();
		updateBlowpipe();
		if (!isContextualExecution()) notifyCrossbowOfDartLaunch(curUser);
		//we have to set this here, as on-hit effects can move the target we aim at
		chargedShotPos = cell;
		super.onThrow(cell);
	}

	void notifyCrossbowOfDartLaunch(Hero shooter) {
		if (isContextualExecution()) return;
		updateCrossbow();
		if (bow != null && !phantomProjectile && !spawnedForEffect) {
			bow.onDartFired(shooter);
		}
	}

	protected boolean processingChargedShot = false;
	private int chargedShotPos;
	protected void processChargedShot( Char target, int dmg ){
		if (isContextualExecution()) return;
		//don't update xbow here, as dart may be the active weapon atm
		processingChargedShot = true;
		if (chargedShotPos != -1 &&(( bow != null && Dungeon.hero.buff(Crossbow.ChargedShot.class) != null )||( pipe != null && Dungeon.hero.buff(Blowpipe.WeakChargedShot.class) != null))) {
			PathFinder.buildDistanceMap(chargedShotPos, Dungeon.level.passable, 3);
			//necessary to clone as some on-hit effects use Pathfinder
			int[] distance = PathFinder.distance.clone();
			for (Char ch : Actor.chars()){
				if (ch == target){
					Actor.add(new Actor() {
						{ actPriority = VFX_PRIO; }
						@Override
						protected boolean act() {
							if (!ch.isAlive()){
								bow.onAbilityKill(Dungeon.hero, ch);
							}
							Actor.remove(this);
							return true;
						}
					});
				} else if (distance[ch.pos] != Integer.MAX_VALUE){
					proc(Dungeon.hero, ch, dmg);
				}
			}
		}
		chargedShotPos = -1;
		processingChargedShot = false;
	}

	@Override
	protected void decrementDurability() {
		if (isContextualExecution()) return;
		super.decrementDurability();
		if (Dungeon.hero.buff(Crossbow.ChargedShot.class) != null) {
			Dungeon.hero.buff(Crossbow.ChargedShot.class).detach();
		}
		if (Dungeon.hero.buff(Blowpipe.WeakChargedShot.class) != null) {
			Dungeon.hero.buff(Blowpipe.WeakChargedShot.class).detach();
		}
	}

	@Override
	public void throwSound() {
		String sound = throwSoundAsset();
		if (sound != null) {
			Sample.INSTANCE.play(sound, 1, Random.Float(0.87f, 1.15f));
		} else {
			super.throwSound();
		}
	}

	String throwSoundAsset() {
		updateCrossbow();
		updateBlowpipe();
		Crossbow bow = sourceBow();
		Blowpipe pipe = sourcePipe();
		if (bow != null) {
			return Assets.Sounds.ATK_CROSSBOW;
		}else if (pipe != null) {
			return Assets.Sounds.BLOWPIPE;
		} else {
			return null;
		}
	}
	
	@Override
	public String info() {
		if (isContextualExecution()) return super.info();
		updateCrossbow();
		updateBlowpipe();
		if (bow != null && !bow.isIdentified()){
			Crossbow realBow = bow;
			//create a temporary bow for IDing purposes
			bow = realBow.typicalDartWeapon();
			try {
				return super.info();
			} finally {
				bow = realBow;
			}
		}else if (pipe != null && !pipe.isIdentified()){
			Blowpipe realPipe = pipe;
			//create a temporary bow for IDing purposes
			pipe = new Blowpipe();
			String info = super.info();
			pipe = realPipe;
			return info;
		} else {
			return super.info();
		}
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
    public int value() {
        return halfValue(valueWithoutEnchantmentBonus(), hasCrystalEnchantment() ? 9 : hasGoodEnchant() ? 3 : 2);
    }
	
	private final class TipSelector extends WndBag.ItemSelector {
		private final Hero user;
		private final Level floor = Dungeon.level;

		private TipSelector(Hero user) {
			this.user = user;
		}

		@Override
		public String textPrompt() {
			return Messages.get(Dart.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return VelvetPouch.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Plant.Seed;
		}

		@Override
		public void onSelect(Item item) {
			if (item instanceof Plant.Seed && ownsMaterials((Plant.Seed) item)) {
				GameScene.show(new TipChoice((Plant.Seed) item).window());
			}
		}

		private boolean ownsMaterials(Plant.Seed seed) {
			return Dungeon.hero == user && user.isAlive() && Dungeon.level == floor
					&& quantity() > 0 && seed.quantity() > 0 && user.belongings.contains(Dart.this)
					&& user.belongings.contains(seed) && user.belongings.backpack.contains(Dart.this)
					&& user.belongings.backpack.contains(seed);
		}

		private final class TipChoice {
			private final Plant.Seed seed;
			private final int dartCount = quantity(), seedCount, maxDarts, singleSeedDarts;
			private final String title, body;
			private final String[] options;

			private TipChoice(Plant.Seed seed) {
				this.seed = seed;
				seedCount = seed.quantity();
				maxDarts = (int) Math.min(dartCount, 2L * seedCount);
				singleSeedDarts = Math.min(dartCount, 2);
				String single = Messages.get(Dart.class, dartCount == 1 ? "tip_one" : "tip_two");
				String cancel = Messages.get(Dart.class, "tip_cancel");
				options = maxDarts > 2
						? new String[]{Messages.get(Dart.class, "tip_all", maxDarts, seedsFor(maxDarts)), single, cancel}
						: new String[]{single, cancel};
				TippedDart result = TippedDart.getTipped(seed, 1);
				title = Messages.titleCase(seed.name());
				body = Messages.get(Dart.class, "tip_desc", result.name()) + "\n\n" + result.desc();
			}

			private int seedsFor(int darts) {
				return darts / 2 + darts % 2;
			}

			private boolean isCurrent() {
				return ownsMaterials(seed) && quantity() == dartCount && seed.quantity() == seedCount;
			}

			private WndOptions window() {
				return new WndOptions(new ItemSprite(seed), title, body, options) {
					@Override protected boolean optionCurrent(int index) {
						return index == options.length - 1 || isCurrent();
					}
					@Override protected void onSelect(int index) {
						if (index < options.length - 1) apply(index == 0 && maxDarts > 2 ? maxDarts : singleSeedDarts);
					}
					@Override protected Callable<? extends WndOptions> sceneRestoreFactory() { return TipChoice.this::window; }
				};
			}

			private void apply(int count) {
				if (!isCurrent()) return;
				Bag backpack = user.belongings.backpack;
				TippedDart result = TippedDart.getTipped(seed, count);
				int seedCost = seedsFor(count);
				if (seedCost == 1) seed.detach(backpack);
				else if (seedCost == seedCount) seed.detachAll(backpack);
				else seed.quantity(seedCount - seedCost);
				if (count == dartCount) detachAll(backpack);
				else quantity(dartCount - count);

				if (!result.collect()) floor.drop(result, user.pos).sprite.drop();
				user.spend(1f);
				user.busy();
				user.sprite.operate(user.pos);
			}
		}
	}
}
