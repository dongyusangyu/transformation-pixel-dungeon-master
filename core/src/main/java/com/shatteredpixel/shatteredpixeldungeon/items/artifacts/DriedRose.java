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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.extraction.ExtractionRaidLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HuntressBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatShoper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerBoss;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RogueBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WarriorBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.AntiMagic;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfPsionicBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class DriedRose extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_ROSE1;

		levelCap = 10;

		charge = 100;
		chargeCap = 100;

		defaultAction = AC_SUMMON;
	}

	private boolean talkedTo = false;
	private boolean firstSummon = false;
	
	private GhostHero ghost = null;
	private int ghostID = 0;
	
	private MeleeWeapon weapon = null;
	private Armor armor = null;

	public int droppedPetals = 0;

	public static final String AC_SUMMON = "SUMMON";
	public static final String AC_DIRECT = "DIRECT";
	public static final String AC_OUTFIT = "OUTFIT";

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (!Ghost.Quest.completed()){
			return actions;
		}
		if (isEquipped( hero )
				&& charge == chargeCap
				&& !cursed
				&& hero.buff(MagicImmune.class) == null
				&& ghostID == 0) {
			actions.add(AC_SUMMON);
		}
		if (ghostID != 0){
			actions.add(AC_DIRECT);
		}
		if (canOutfit()){
			actions.add(AC_OUTFIT);
		}
		
		return actions;
	}

	private boolean canOutfit() {
		return Ghost.Quest.completed() && isIdentified() && !cursed && !VaultLevel.isActive();
	}

	@Override
	public String defaultAction() {
		if (ghost != null){
			return AC_DIRECT;
		} else {
			return AC_SUMMON;
		}
	}

	@Override
	public void execute( Hero hero, String action ) {

		super.execute(hero, action);

		if (action.equals(AC_SUMMON)) {

			if (hero.buff(MagicImmune.class) != null) return;

			if (!Ghost.Quest.completed())   GameScene.show(new WndUseItem(null, this));
			else if (ghost != null)         GLog.i( Messages.get(this, "spawned") );
			else if (!isEquipped( hero ))   GLog.i( Messages.get(Artifact.class, "need_to_equip") );
			else if (charge != chargeCap)   GLog.i( Messages.get(this, "no_charge") );
			else if (cursed)                GLog.i( Messages.get(this, "cursed") );
			else {
				ArrayList<Integer> spawnPoints = new ArrayList<>();
				for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
					int p = hero.pos + PathFinder.NEIGHBOURS8[i];
					if (Actor.findChar(p) == null && (Dungeon.level.passable[p] || Dungeon.level.avoid[p])) {
						spawnPoints.add(p);
					}
				}

				if (spawnPoints.size() > 0) {
					ghost = new GhostHero( this );
					ghostID = ghost.id();
					ghost.pos = Random.element(spawnPoints);

					GameScene.add(ghost, 1f);
					Dungeon.level.occupyCell(ghost);
					
					CellEmitter.get(ghost.pos).start( ShaftParticle.FACTORY, 0.3f, 4 );
					CellEmitter.get(ghost.pos).start( Speck.factory(Speck.LIGHT), 0.2f, 3 );

					hero.spend(1f);
					hero.busy();
					hero.sprite.operate(hero.pos);

					if (!firstSummon) {
						ghost.yell( Messages.get(GhostHero.class, "hello", Messages.titleCase(Dungeon.hero.name())) );
						Sample.INSTANCE.play( Assets.Sounds.GHOST );
						firstSummon = true;
					}

					Invisibility.dispel(hero);
					Talent.onArtifactUsed(hero);
					charge = 0;
					partialCharge = 0;
					updateQuickslot();

				} else
					GLog.i( Messages.get(this, "no_space") );
			}

		} else if (action.equals(AC_DIRECT)){
			if (ghost == null && ghostID != 0){
				findGhost();
			}
			if (ghost != null && ghost != Stasis.getStasisAlly()){
				GameScene.selectAllyCommand(ghost, ghostDirector);
			}

		} else if (action.equals(AC_OUTFIT) && canOutfit() && hero.belongings.contains(this)) {
			GameScene.show(new WndGhostHero(this, hero));
		}
	}

	private void findGhost(){
		Actor a = Actor.findById(ghostID);
		if (a != null){
			ghost = (GhostHero)a;
		} else {
			if (Stasis.getStasisAlly() instanceof GhostHero){
				ghost = (GhostHero) Stasis.getStasisAlly();
				ghostID = ghost.id();
			} else if (ghostID <= 0 || !(Dungeon.level instanceof VaultLevel)) {
				// On vault exit the original floor and its ghost load after the rose.
				ghostID = 0;
			}
		}
	}
	
	public int ghostStrength(){
		return 13 + level()/2;
	}

	public boolean isMaxLevel() {
		return level() >= levelCap;
	}

	@Override
	public String desc() {
		if (!Ghost.Quest.completed()
				&& (ShatteredPixelDungeon.scene() instanceof GameScene || ShatteredPixelDungeon.scene() instanceof AlchemyScene)){
			return Messages.get(this, "desc_no_quest");
		}
		
		String desc = super.desc();

		if (isEquipped( Dungeon.hero )){
			if (!cursed){

				if (level() < levelCap)
					desc+= "\n\n" + Messages.get(this, "desc_hint");

			} else {
				desc += "\n\n" + Messages.get(this, "desc_cursed");
			}
		}

		if (weapon != null || armor != null) {
			desc += "\n";

			if (weapon != null) {
				desc += "\n" + Messages.get(this, "desc_weapon", Messages.titleCase(weapon.title()));
			}

			if (armor != null) {
				desc += "\n" + Messages.get(this, "desc_armor", Messages.titleCase(armor.title()));
			}

			desc += "\n" + Messages.get(this, "desc_strength", ghostStrength());

		}
		
		return desc;
	}
	
	@Override
	public int value() {
		if (weapon != null){
			return -1;
		}
		if (armor != null){
			return -1;
		}
		return super.value();
	}

	@Override
	public String status() {
		if (ghost == null && ghostID != 0){
			try {
				findGhost();
			} catch ( ClassCastException e ){
				ShatteredPixelDungeon.reportException(e);
				ghostID = 0;
			}
		}
		if (ghost == null){
			return super.status();
		} else {
			return ((ghost.HP*100) / ghost.HT) + "%";
		}
	}

	@Override
	public String statusForObservation() {
		GhostHero observed = ghost;
		if (observed == null && ghostID != 0) {
			Actor actor = Actor.findById(ghostID);
			if (actor instanceof GhostHero) observed = (GhostHero) actor;
			else if (actor == null && Stasis.getStasisAlly() instanceof GhostHero) {
				observed = (GhostHero) Stasis.getStasisAlly();
			}
		}
		return observed == null || observed.HT <= 0 ? super.status() : ((observed.HP * 100) / observed.HT) + "%";
	}
	
	@Override
	protected ArtifactBuff passiveBuff() {
		return new roseRecharge();
	}
	
	@Override
	public void chargeOverTime(Hero target, float amount) {
		if (ghost == null) super.chargeOverTime(target, amount);
		else charge(target, amount);
	}

	@Override
	public void charge(Hero target, float amount) {
		if (cursed || target.buff(MagicImmune.class) != null) return;

		if (ghost == null){
			if (charge < chargeCap) {
				partialCharge += 4*amount;
				while (partialCharge >= 1f){
					charge++;
					partialCharge--;
				}
				if (charge >= chargeCap) {
					charge = chargeCap;
					partialCharge = 0;
					GLog.p(Messages.get(DriedRose.class, "charged"));
				}
				updateQuickslot();
			}else{
                charge = chargeCap;
                partialCharge = 0;

            }
		} else if (ghost.HP < ghost.HT) {
			int heal = Math.round((1 + level()/3f)*amount);
			if (ghost.sprite != null) {
                ghost.heal(heal);
			}else{
                ghost.heal(heal,false);
            }
			updateQuickslot();
		}
	}
	
	@Override
	public Item upgrade() {
		if (level() >= 9)
			image = ItemSpriteSheet.ARTIFACT_ROSE3;
		else if (level() >= 4)
			image = ItemSpriteSheet.ARTIFACT_ROSE2;

		//For upgrade transferring via well of transmutation
		droppedPetals = Math.max( level(), droppedPetals );
		
		if (ghost != null){
			ghost.updateRose();

            ghost.heal(8,false);
		}

		return super.upgrade();
	}
	
	public Weapon ghostWeapon(){
		return weapon;
	}
	
	public Armor ghostArmor(){
		return armor;
	}

	public void resetGhostForNewCycle() {
		ghost = null;
		ghostID = 0;
	}

	/** Keep the already summoned ghost alive while its rose is in the vault snapshot. */
	public void suspendGhostForVault() {
		GhostHero existing = vaultGhost();
		if (existing != null) {
			existing.rose = this;
			existing.vaultRoseSuspended = true;
		}
	}

	/** The equipment snapshot restores a new rose instance, so the ghost must follow it. */
	public void reconnectGhostAfterVault() {
		GhostHero existing = vaultGhost();
		if (existing != null) {
			ghost = existing;
			ghostID = existing.id();
			existing.rose = this;
			existing.vaultRoseSuspended = false;
			existing.updateRose();
		}
	}

	private GhostHero vaultGhost() {
		if (ghostID <= 0) return null;
		if (Dungeon.level != null && Dungeon.level.mobs != null) {
			for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs) {
				if (mob instanceof GhostHero && mob.id() == ghostID) return (GhostHero) mob;
			}
		}
		Char held = com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis.getStasisAlly();
		if (held instanceof GhostHero && held.id() == ghostID) return (GhostHero) held;
		Actor active = Actor.findById(ghostID);
		return active instanceof GhostHero ? (GhostHero) active : null;
	}

	public boolean ownsGhost(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob) {
		return mob instanceof GhostHero && ghostID > 0 && mob.id() == ghostID;
	}

	private static final String TALKEDTO =      "talkedto";
	private static final String FIRSTSUMMON =   "firstsummon";
	private static final String GHOSTID =       "ghostID";
	private static final String PETALS =        "petals";
	
	private static final String WEAPON =        "weapon";
	private static final String ARMOR =         "armor";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle(bundle);

		bundle.put( TALKEDTO, talkedTo );
		bundle.put( FIRSTSUMMON, firstSummon );
		bundle.put( GHOSTID, ghostID );
		bundle.put( PETALS, droppedPetals );
		
		if (weapon != null) bundle.put( WEAPON, weapon );
		if (armor != null)  bundle.put( ARMOR, armor );
	}

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle(bundle);

		talkedTo = bundle.getBoolean( TALKEDTO );
		firstSummon = bundle.getBoolean( FIRSTSUMMON );
		ghostID = bundle.getInt( GHOSTID );
		droppedPetals = bundle.getInt( PETALS );
		
		if (bundle.contains(WEAPON)) weapon = (MeleeWeapon)bundle.get( WEAPON );
		if (bundle.contains(ARMOR))  armor = (Armor)bundle.get( ARMOR );
	}

	public class roseRecharge extends ArtifactBuff {

		@Override
		public boolean act() {
			
			spend( TICK );
			
			if (ghost == null && ghostID != 0){
				findGhost();
			}

			if (ghost != null && !ghost.isAlive()){
				ghost = null;
			}
			
			//rose does not charge while ghost hero is alive
			if (ghost != null && !cursed && target.buff(MagicImmune.class) == null){
				
				//heals to full over 500 turns
				int cnt=hero.pointsInTalent(Talent.ENERGY_CONVERSION);

				if (ghost.HP < ghost.HT && Regeneration.regenOn()) {
					partialCharge += (ghost.HT / 500f) * RingOfEnergy.artifactChargeMultiplier(target);
					updateQuickslot();
					
					while (partialCharge > 1) {
						int h=ghost.heal((int)partialCharge);
						partialCharge-=(int)partialCharge;
					}
				} else {
					partialCharge = 0;
				}
				
				return true;
			}
			
			if (charge < chargeCap
					&& !cursed
					&& target.buff(MagicImmune.class) == null
					&& Regeneration.regenOn()) {
				int cnt=hero.pointsInTalent(Talent.ENERGY_CONVERSION);
				//500 turns to a full charge
				partialCharge += (float)(1/5f * RingOfEnergy.continuousArtifactChargeMultiplier(target));
				while (partialCharge > 1){
					charge++;
					partialCharge--;
					if (charge == chargeCap){
						partialCharge = 0f;
						GLog.p( Messages.get(DriedRose.class, "charged") );
					}
				}
			} else if (cursed && Random.Int(100) == 0) {

				ArrayList<Integer> spawnPoints = new ArrayList<>();

				for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
					int p = target.pos + PathFinder.NEIGHBOURS8[i];
					if (Actor.findChar(p) == null && (Dungeon.level.passable[p] || Dungeon.level.avoid[p])) {
						spawnPoints.add(p);
					}
				}

				if (spawnPoints.size() > 0) {
					Wraith.spawnAt(Random.element(spawnPoints), Wraith.class);
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}

			}

			updateQuickslot();

			return true;
		}
	}
	
	public CellSelector.Listener ghostDirector = new CellSelector.Listener(){
		
		@Override
		public void onSelect(Integer cell) {
			if (cell == null) return;
			
			Sample.INSTANCE.play( Assets.Sounds.GHOST );

			ghost.directTocell(cell);

		}
		
		@Override
		public String prompt() {
			return  "\"" + Messages.get(GhostHero.class, "direct_prompt") + "\"";
		}
	};

	public static class Petal extends Item {

		{
			stackable = true;
			dropsDownHeap = true;
			
			image = ItemSpriteSheet.PETAL;
		}

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
			DriedRose rose = hero.belongings.getItem( DriedRose.class );

			if (rose == null){
				GLog.w( Messages.get(this, "no_rose") );
				return false;
			} if ( rose.level() >= rose.levelCap ){
				GLog.i( Messages.get(this, "no_room") );
				hero.spendAndNext(pickupDelay());
				return true;
			} else {

				rose.upgrade();
				Catalog.countUse(rose.getClass());
				if (rose.level() == rose.levelCap) {
					GLog.p( Messages.get(this, "maxlevel") );
				} else
					GLog.i( Messages.get(this, "levelup") );

				Sample.INSTANCE.play( Assets.Sounds.DEWDROP );
				GameScene.pickUp(this, pos);
				hero.spendAndNext(pickupDelay());
				return true;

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

	}

	public static class GhostHero extends DirectableAlly {

		{
			spriteClass = GhostSprite.class;

			flying = true;
			
			state = HUNTING;
			
			properties.add(Property.UNDEAD);
			properties.add(Property.INORGANIC);
		}
		
		private DriedRose rose = null;
		private boolean vaultRoseSuspended;

		private static final String VAULT_ROSE_SUSPENDED = "vault_rose_suspended";
		private static final String VAULT_ROSE = "vault_rose";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(VAULT_ROSE_SUSPENDED, vaultRoseSuspended);
			if (vaultRoseSuspended && rose != null) bundle.put(VAULT_ROSE, rose);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			vaultRoseSuspended = bundle.getBoolean(VAULT_ROSE_SUSPENDED);
			if (vaultRoseSuspended && bundle.contains(VAULT_ROSE)) rose = (DriedRose) bundle.get(VAULT_ROSE);
		}
		
		public GhostHero(){
			super();
		}

		public GhostHero(DriedRose rose){
			super();
			this.rose = rose;
			updateRose();
			HP = HT;
		}

		@Override
		public void defendPos(int cell) {
			yell(Messages.get(this, "directed_position_" + Random.IntRange(1, 5)));
			super.defendPos(cell);
		}

		@Override
		public void followHero() {
			yell(Messages.get(this, "directed_follow_" + Random.IntRange(1, 5)));
			super.followHero();
		}

		@Override
		public void targetChar(Char ch) {
			yell(Messages.get(this, "directed_attack_" + Random.IntRange(1, 5)));
			super.targetChar(ch);
		}

		@Override
		public void wander(Char ch) {
			yell(Messages.get(this, "directed_wander_"+ Random.IntRange(1, 4)));
			super.wander(ch);
		}
		private void updateRose(){
			if (rose == null) {
				rose = Dungeon.hero.belongings.getItem(DriedRose.class);
				if (rose != null) {
					rose.ghost = this;
					rose.ghostID = id();
				}
			}
			
			//same dodge as the hero
			defenseSkill = (Dungeon.hero.lvl+4);
			if (rose == null) return;
			HT = 40 + 10*rose.level();
		}

		public Weapon weapon(){
			if (rose != null)   return rose.weapon;
			else                return null;
		}

		public Armor armor(){
			if (rose != null)   return rose.armor;
			else                return null;
		}

		@Override public Weapon primaryWeapon() {
			return weapon();
		}

		@Override
		protected boolean act() {
			updateRose();
			if (!(vaultRoseSuspended && VaultLevel.isActive())
					&& (rose == null || !rose.isEquipped(Dungeon.hero))
					|| Dungeon.hero.buff(MagicImmune.class) != null){
				damage(1, new NoRoseDamage());
			}
			
			if (!isAlive()) {
				return true;
			}
			return super.act();
		}

		public static class NoRoseDamage implements Char.NonCombatDamageSource {}

		@Override
		public int attackSkill(Char target) {
			
			//same accuracy as the hero.
			int acc = Dungeon.hero.lvl + 9;
			
			if (weapon() != null){
				acc *= weapon().accuracyFactor( this, target );
			}
			
			return acc;
		}
		
		@Override
		public float attackDelay() {
			float delay = super.attackDelay();
			if (weapon() != null){
				delay *= weaponAttackDelay(weapon());
			}
			return delay;
		}
		
		@Override
		protected boolean canAttack(Char enemy) {
			return super.canAttack(enemy) || (weapon() != null && weapon().canReach(this, enemy.pos));
		}
		
		@Override
		public int damageRoll() {
			int dmg = 0;
			if (weapon() != null){
				dmg += weapon().damageRoll(this);
				if (rose != null){
					int excessStr = rose.ghostStrength()-weapon().STRReq();
					if (excessStr > 0) {
						dmg += Random.NormalIntRange(0, excessStr);
					}
				}
			} else if (rose != null) {
				dmg += Random.NormalIntRange(1, rose.ghostStrength()-8);
			}
			
			return dmg;
		}
		
		@Override
		public int attackProc(Char enemy, int damage, DamageTag... damageTags) {
			damage = super.attackProc(enemy, damage, damageTags);

			if (weapon() != null) {
				damage = weapon().proc(this, enemy, damage);
				if (!enemy.isAlive() && enemy == Dungeon.hero) {
					Dungeon.fail(this);
					GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
				}
			}

			return damage;
		}
		
		@Override
		public int defenseProc(Char enemy, int damage, DamageTag... damageTags) {
			if (armor() != null) {
				damage = armor().proc( enemy, this, damage );
			}
			return super.defenseProc(enemy, damage, damageTags);
		}
		
		@Override
		public void damage(int dmg, Object src, DamageTag... damageTags) {
			super.damage(dmg, src, damageTags);
			
			//for the rose status indicator
			Item.updateQuickslot();
		}
		
		@Override
		public float speed() {
			float speed = super.speed();

			//moves 2 tiles at a time when returning to the hero
			if (state == WANDERING
					&& defendingPos == -1
					&& Dungeon.level.distance(pos, Dungeon.hero.pos) > 1){
				speed *= 2;
			}
			
			return speed;
		}
		
		@Override
		public int defenseSkill(Char enemy) {
			int defense = super.defenseSkill(enemy);

			if (defense != 0 && armor() != null ){
				defense = Math.round(armor().evasionFactor( this, defense ));
			}
			
			return defense;
		}

		@Override
		public int drRoll() {
			int dr = super.drRoll();
			if (armor() != null){
				dr += Random.NormalIntRange( armor().DRMin(), armor().DRMax());
			}
			if (weapon() != null){
				dr += Random.NormalIntRange( 0, weapon().defenseFactor( this ));
			}
			return dr;
		}

		@Override
		public int glyphLevel(Class<? extends Armor.Glyph> cls) {
			if (armor() != null && armor().hasGlyph(cls, this)){
				return Math.max(super.glyphLevel(cls), armor().buffedLvl());
			} else {
				return super.glyphLevel(cls);
			}
		}

		@Override
		public boolean interact(Char c) {
			updateRose();
			if (c == Dungeon.hero && rose != null && !rose.talkedTo){
				DriedRose sourceRose = rose;
				showConversation(() -> {
					if (rose != sourceRose || sourceRose.talkedTo || !heroShouldInteract()
							|| Actor.findChar(pos) != this) return null;
					WndQuest introduction = new WndQuest(this, Messages.get(this, "introduce"));
					sourceRose.talkedTo = true;
					return introduction;
				});
				return true;
			} else {
				return super.interact(c);
			}
		}

		@Override
		public void die(Object cause) {

			sayDefeated();
			super.die(cause);
		}

		@Override
		public void destroy() {
			updateRose();
			//TODO stasis?
			if (rose != null) {
				rose.ghost = null;
				rose.charge = 0;
				rose.partialCharge = 0;
				rose.ghostID = -1;
			}
			super.destroy();
		}

		@Override
		public void destroyWithoutRewards() {
			updateRose();
			if (rose != null) {
				rose.ghost = null;
				rose.charge = 0;
				rose.partialCharge = 0;
				rose.ghostID = -1;
			}
			super.destroyWithoutRewards();
		}
		
		public void sayAppeared(){
			if (Dungeon.branch == TowerLevel.BRANCH) {
				yell(Messages.get(this, "dialogue_tower_" + Random.IntRange(1, 12)));
			} else if (ExtractionRaidLevel.isRaidLocation(Dungeon.depth, Dungeon.branch)) {
				yell(Messages.get(this, "dialogue_ruins_" + Random.IntRange(1, 6)));
			} else if (Dungeon.hero.buff(AscensionChallenge.class) != null){
				yell( Messages.get( this, "dialogue_ascension_" + Random.IntRange(1, 6) ));

			} else {

				int depth = (Dungeon.depth - 1) / 5;

				//only some lines are said on the first floor of a depth
				int variant = Dungeon.depth % 5 == 1 ? Random.IntRange(1, 3) : Random.IntRange(1, 6);
				if(Dungeon.depth % 5 != 1 && Random.Int(5)==1 && hero.hasTalent(Talent.MAGIC_GIRL) && !hero.buffs(HeroDisguise.class).isEmpty()){
					switch (Random.Int(3)){
						case 0:
							yell(Messages.get(this, "magic_girl1" ));
							break;
						case 1:
							yell(Messages.get(this, "magic_girl2" ));
							break;
						case 3:
							yell(Messages.get(this, "magic_girl3" ));
							break;
					}
				}

				switch (depth) {
					case 0:
						yell(Messages.get(this, "dialogue_sewers_" + variant));
						break;
					case 1:
						yell(Messages.get(this, "dialogue_prison_" + variant));
						break;
					case 2:
						yell(Messages.get(this, "dialogue_caves_" + variant));
						break;
					case 3:
						yell(Messages.get(this, "dialogue_city_" + variant));
						break;
					case 4:
					default:
						yell(Messages.get(this, "dialogue_halls_" + variant));
						break;
				}
			}
			if (ShatteredPixelDungeon.scene() instanceof GameScene) {
				Sample.INSTANCE.play( Assets.Sounds.GHOST );
			}
		}
		
		public void sayBoss(){
			for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (!mob.isAlive() || mob.alignment != Alignment.ENEMY) continue;
				String key = null;
				if (mob instanceof HuntressBoss) key = "seen_huntress_" + Random.IntRange(1, 3);
				else if (mob instanceof GreatDemon) key = "seen_greatdemon";
				else if (mob instanceof GreatShoper) key = "seen_greatshoper";
				else if (mob instanceof TowerBoss) key = "seen_" + ((TowerBoss) mob).towerBossId();
				if (key != null && Messages.canget(GhostHero.class, key)) {
					yell(Messages.get(this, key));
					Sample.INSTANCE.play(Assets.Sounds.GHOST);
					return;
				}
			}
			int depth = (Dungeon.depth - 1) / 5;
			
			switch(depth){
				case 0:
					for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
						if(mob instanceof Goo){
							yell( Messages.get( this, "seen_goo_" + Random.IntRange(1, 3) ));
							break;
						}else if(mob instanceof WarriorBoss){
							yell( Messages.get( this, "seen_warrior_" + Random.IntRange(1, 3) ));
							break;
						}
					}

					break;
				case 1:
					for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
						if(mob instanceof Tengu){
							yell( Messages.get( this, "seen_tengu_" + Random.IntRange(1, 3) ));
							break;
						}else if(mob instanceof RogueBoss){
							yell( Messages.get( this, "seen_rogue_" + Random.IntRange(1, 3) ));
							break;
						}
					}

					break;
				case 2:
					yell( Messages.get( this, "seen_dm300_" + Random.IntRange(1, 3) ));
					break;
				case 3:
					yell( Messages.get( this, "seen_king_" + Random.IntRange(1, 3) ));
					break;
				case 4: default:
					yell( Messages.get( this, "seen_yog_" + Random.IntRange(1, 3) ));
					break;
			}
			Sample.INSTANCE.play( Assets.Sounds.GHOST );
		}
		
		public void sayDefeated(){
			if (BossHealthBar.isAssigned()){
				yell( Messages.get( this, "defeated_by_boss_" + Random.IntRange(1, 3) ));
			} else {
				yell( Messages.get( this, "defeated_by_enemy_" + Random.IntRange(1, 3) ));
			}
			Sample.INSTANCE.play( Assets.Sounds.GHOST );
		}
		
		public void sayHeroKilled(){
			yell( Messages.get( this, "player_killed_" + Random.IntRange(1, 3) ));
			GLog.newLine();
			Sample.INSTANCE.play( Assets.Sounds.GHOST );
		}
		
		public void sayAnhk(){
			yell( Messages.get( this, "blessed_ankh_" + Random.IntRange(1, 3) ));
			Sample.INSTANCE.play( Assets.Sounds.GHOST );
		}
		
		{
			immunities.add( CorrosiveGas.class );
			immunities.add( Burning.class );
			immunities.add( ScrollOfRetribution.class );
			immunities.add( ScrollOfPsionicBlast.class );
			immunities.add( AllyBuff.class );
		}

	}
	
	private static class WndGhostHero extends Window implements AgentMinQuestOptions {

		private static final int SLOT_SIZE = 32;
		private static final int INFO_SIZE = 16;
		private static final int GAP = 2;
		private static final int SLOT_GAP = 12;
		private static final int WIDTH = 116;

		private final DriedRose rose;
		private final Hero owner;
		private final Level level;
		private final OutfitSlot weaponSlot;
		private final OutfitSlot armorSlot;

		WndGhostHero(DriedRose rose, Hero owner) {
			this.rose = rose;
			this.owner = owner;
			level = Dungeon.level;

			IconTitle titlebar = new IconTitle();
			titlebar.icon(new ItemSprite(rose));
			titlebar.label(Messages.get(this, "title"));
			titlebar.setRect(0, 0, WIDTH, 0);
			add(titlebar);

			RenderedTextBlock message =
					PixelScene.renderTextBlock(Messages.get(this, "desc", rose.ghostStrength()), 6);
			message.maxWidth(WIDTH);
			message.setPos(0, titlebar.bottom() + GAP);
			add(message);

			float y = message.bottom() + GAP;
			weaponSlot = new OutfitSlot(true, (WIDTH - SLOT_GAP) / 2f - SLOT_SIZE, y);
			armorSlot = new OutfitSlot(false, weaponSlot.right() + SLOT_GAP, y);
			resize(WIDTH, (int) Math.ceil(armorSlot.bottom() + GAP));
		}

		@Override
		public Button[] agentMinCliOptionButtons() {
			return new Button[] {weaponSlot.slot(), armorSlot.slot(), weaponSlot.info, armorSlot.info};
		}

		@Override
		public boolean agentMinCliQuestOptionCurrent(Button button) {
			return weaponSlot.accepts(button) || armorSlot.accepts(button);
		}

		private boolean current() {
			return parent != null && Dungeon.hero == owner && Dungeon.level == level
					&& owner.isAlive() && owner.belongings.contains(rose) && rose.canOutfit();
		}

		private class OutfitSlot extends ItemButton {
			private final boolean weapon;
			private final IconButton info;
			private Item shown;

			OutfitSlot(boolean weapon, float x, float y) {
				this.weapon = weapon;
				String key = weapon ? "weapon" : "armor";
				slot().agentMinControlId("selection.ghost.slot." + key);
				setRect(x, y, SLOT_SIZE, SLOT_SIZE);
				WndGhostHero.this.add(this);

				info = new IconButton(Icons.get(Icons.INFO)) {
					@Override protected void onClick() { showInfo(); }
					@Override protected String hoverText() { return shown == null ? null : shown.name(); }
				};
				info.agentMinControlId("selection.ghost.info." + key);
				float infoX = weapon ? x - GAP - INFO_SIZE : right() + GAP;
				info.setRect(infoX, y + (SLOT_SIZE - INFO_SIZE) / 2f, INFO_SIZE, INFO_SIZE);
				WndGhostHero.this.add(info);
				refresh();
			}

			private Item equipped() {
				return weapon ? rose.weapon : rose.armor;
			}

			private void equip(Item item) {
				if (weapon) rose.weapon = (MeleeWeapon) item;
				else rose.armor = (Armor) item;
				refresh();
			}

			private void refresh() {
				shown = equipped();
				item(shown != null ? shown : new WndBag.Placeholder(
						weapon ? ItemSpriteSheet.WEAPON_HOLDER : ItemSpriteSheet.ARMOR_HOLDER));
				info.visible = shown != null;
				info.enable(info.visible);
			}

			private boolean currentSlot() {
				return current() && shown == equipped();
			}

			private boolean accepts(Button button) {
				return (button == slot() || (button == info && shown != null)) && currentSlot();
			}

			@Override protected void onClick() {
				if (!currentSlot()) return;
				if (shown != null) {
					if (!shown.doPickUp(owner)) level.drop(shown, owner.pos);
					equip(null);
					return;
				}

				GameScene.selectItem(new WndBag.ItemSelector() {
					@Override public String textPrompt() {
						return Messages.get(WndGhostHero.class, weapon ? "weapon_prompt" : "armor_prompt");
					}

					@Override public Class<? extends Bag> preferredBag() {
						return Belongings.Backpack.class;
					}

					@Override public boolean itemSelectable(Item item) {
						return currentSlot() && shown == null
								&& (weapon ? item instanceof MeleeWeapon : item instanceof Armor);
					}

					@Override public void onSelect(Item item) {
						if (!itemSelectable(item) || !owner.belongings.contains(item)) return;
						String rejection = equipmentRejection(item);
						if (rejection != null) {
							GLog.w(Messages.get(WndGhostHero.class, rejection));
							hide();
						} else if (item.isEquipped(owner)) {
							if (((EquipableItem) item).doUnequip(owner, false, false)) equip(item);
						} else {
							Item detached = item.detach(owner.belongings.backpack);
							if (detached != null) equip(detached);
						}
					}
				});
			}

			private String equipmentRejection(Item item) {
				if (item.unique || (!weapon && ((Armor) item).checkSeal() != null)) return "cant_unique";
				if (item.cursed || !item.cursedKnown) return "cant_cursed";
				int strength = rose.ghostStrength();
				if (!item.levelKnown && (weapon ? ((MeleeWeapon) item).STRReq(0) : ((Armor) item).STRReq(0)) > strength) {
					return "cant_strength_unknown";
				}
				return (weapon ? ((MeleeWeapon) item).STRReq() : ((Armor) item).STRReq()) > strength
						? "cant_strength" : null;
			}

			@Override protected boolean onLongClick() {
				return showInfo();
			}

			private boolean showInfo() {
				if (!currentSlot() || shown == null) return false;
				GameScene.show(new OutfitInfo(shown));
				return true;
			}
		}

		private static class OutfitInfo extends WndInfoItem implements AgentMinQuestOptions {
			OutfitInfo(Item item) { super(item); }

			@Override public Button[] agentMinCliOptionButtons() { return new Button[0]; }
			@Override public boolean agentMinCliQuestOptionCurrent(Button button) { return false; }
		}
	}
}
