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

package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RuneMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Resurrection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Stasis;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EnergyParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WardSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class WandOfWarding extends Wand {

	{
		image = ItemSpriteSheet.WAND_WARDING;
		usesTargeting = false; //player usually targets wards or spaces, not enemies
	}

	@Override
	public int collisionProperties(int target) {
		if (castInputs() != null) return caster().fieldOfView != null && caster().fieldOfView[target]
				? Ballistica.STOP_TARGET : Ballistica.PROJECTILE;
		if (cursed)                                 return super.collisionProperties(target);
		else if (!Dungeon.level.heroFOV[target])    return Ballistica.PROJECTILE;
		else                                        return Ballistica.STOP_TARGET;
	}

	@Override
	public void execute(Hero hero, String action) {
		//cursed warding does use targeting as it's just doing regular cursed zaps
		usesTargeting = cursed && cursedKnown;
		super.execute(hero, action);
	}

	private boolean wardAvailable = true;
	private boolean pendingUpgradeRefund;

	@Override protected int castTarget(Ballistica bolt) { return wardTarget(bolt); }
	@Override protected boolean canCastAt(Ballistica bolt) {
		int target = wardTarget(bolt);
		Char occupant = Actor.findChar(target);
		if (occupant != null && (!(occupant instanceof Ward) || !((Ward)occupant).ownedBy(caster()))) return false;
		if (occupant == null && !Dungeon.level.passable[target]) return false;
		int energy = 0;
		for (com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob mob : Dungeon.level.mobs)
			if (mob instanceof Ward && ((Ward)mob).ownedBy(caster())) energy += ((Ward)mob).tier;
		if (Stasis.getStasisAlly() instanceof Ward && ((Ward)Stasis.getStasisAlly()).ownedBy(caster()))
			energy += ((Ward)Stasis.getStasisAlly()).tier;
		wardAvailable = energy < castInputs().wardCapacity;
		return occupant instanceof Ward && ((Ward)occupant).tier > 3 || wardAvailable;
	}
	
	@Override
	public boolean tryToZap(Hero owner, int target) {
		pendingUpgradeRefund = false;
		if (cursed) {
			// Cursed warding performs a normal cursed zap and does not create a ward.
			return super.tryToZap(owner, target);
		}
		
		int currentWardEnergy = 0;
		for (Char ch : Actor.chars()){
			if (ch instanceof Ward && ((Ward)ch).ownedBy(owner)){
				currentWardEnergy += ((Ward) ch).tier;
			}
		}

		if (Stasis.getStasisAlly() instanceof Ward && ((Ward)Stasis.getStasisAlly()).ownedBy(owner)){
			currentWardEnergy += ((Ward) Stasis.getStasisAlly()).tier;
		}
		
		int maxWardEnergy = 0;
		for (Buff buff : owner.buffs()){
			if (buff instanceof Wand.Charger){
				if (((Charger) buff).wand() instanceof WandOfWarding){
					maxWardEnergy += 2 + ((Charger) buff).wand().persistentBenefitLevel() + wardEnergyBonus(owner);
				}
			}
		}
		
		wardAvailable = (currentWardEnergy < maxWardEnergy);
		
		Ballistica bolt = new Ballistica(owner.pos, target, collisionProperties(target));
		Char ch = Actor.findChar(wardTarget(bolt));
		if (ch instanceof Ward){
			if (!((Ward)ch).ownedBy(owner)) return false;
			if (!wardAvailable && ((Ward) ch).tier <= 3){
				GLog.w( Messages.get(this, "no_more_wards"));
				return false;
			}
		} else {
			int newWardEnergy = owner.hasTalent(Talent.RECONSTRUCT_CRYSTAL) ? 2 : 1;
			if ((currentWardEnergy + newWardEnergy) > maxWardEnergy){
				GLog.w( Messages.get(this, "no_more_wards"));
				return false;
			}
		}
		
		return super.tryToZap(owner, target);
	}

	private int wardTarget(Ballistica bolt) {
		Char ch = Actor.findChar(bolt.collisionPos);
		if (ch != null && !(ch instanceof Ward) && bolt.dist > 1) {
			return bolt.path.get(bolt.dist - 1);
		}
		return bolt.collisionPos;
	}
	
	@Override
	public void onZap(Ballistica bolt) {
		pendingUpgradeRefund = false;
		int target = wardTarget(bolt);
		Char ch = Actor.findChar(target);
		if (ch instanceof Ward && !((Ward)ch).ownedBy(caster())) return;
		if (ch != null && !(ch instanceof Ward)){
			GLog.w( Messages.get(this, "bad_location"));
			Dungeon.level.pressCell(bolt.collisionPos);
			return;
		}

		if (ch != null){
			if (ch instanceof Ward){
				if (wardAvailable) {
					int previousTier = ((Ward) ch).tier;
					((Ward) ch).upgrade( buffedLvl() );
					pendingUpgradeRefund = ((Ward) ch).tier > previousTier
							&& heroCaster() != null && heroCaster().pointsInTalent(Talent.RECONSTRUCT_CRYSTAL) >= 2
							&& Random.Float() < 0.3f;
				} else {
					((Ward) ch).wandHeal( buffedLvl() );
				}
				if (hasCastVisuals() && ch.sprite != null) ch.sprite.emitter().burst(MagicMissile.WardParticle.UP, ((Ward) ch).tier);
			} else {
				GLog.w( Messages.get(this, "bad_location"));
				Dungeon.level.pressCell(target);
			}
			
		} else if (!Dungeon.level.passable[target]){
			GLog.w( Messages.get(this, "bad_location"));
			Dungeon.level.pressCell(target);

		} else {
			Ward ward = new Ward();
			ward.ownerCasterId = caster() == Dungeon.hero ? 0 : caster().id();
			ward.alignment = caster().alignment;
			ward.pos = target;
			ward.wandLevel = buffedLvl();
			if (heroCaster() != null && heroCaster().hasTalent(Talent.RECONSTRUCT_CRYSTAL)) {
				ward.upgrade(buffedLvl());
			}
			addCastSummon(ward, 1f);
			Dungeon.level.occupyCell(ward);
			if (hasCastVisuals() && ward.sprite != null) ward.sprite.emitter().burst(MagicMissile.WardParticle.UP, ward.tier);
			Dungeon.level.pressCell(target);

		}
	}

	@Override
	public void finishChaosCast(float chargeBeforeUse) {
		if (pendingUpgradeRefund) {
			pendingUpgradeRefund = false;
			// Normal casts and Wild Magic both deduct charges before this callback.
			gainCharge(1f);
			if (curUser != null && curUser.sprite != null) {
				curUser.sprite.centerEmitter().burst(EnergyParticle.FACTORY, 10);
			}
		}
		super.finishChaosCast(chargeBeforeUse);
	}

	@Override
	public void fx(Ballistica bolt, Callback callback) {
		if (!hasCastVisuals()) { callback.call(); return; }
		MagicMissile m = MagicMissile.boltFromChar(caster().sprite.parent,
				MagicMissile.WARD,
				caster().sprite,
				bolt.collisionPos,
				callback);
		
		if (bolt.dist > 10){
			m.setSpeed(bolt.dist*20);
		}
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
	}

	@Override
	public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {
		int level = Math.max( 0, staff.buffedLvl() );

		// lvl 0 - 20%
		// lvl 1 - 33%
		// lvl 2 - 43%
		float procChance = (level+1f)/(level+5f) * procChanceMultiplier(attacker);
		if (Random.Float() < procChance) {

			float powerMulti = Math.max(1f, procChance);

			for (Char ch : Actor.chars()){
				if (ch instanceof Ward && ((Ward)ch).ownedBy(attacker)){
					((Ward) ch).wandHeal(staff.buffedLvl(), powerMulti);
					ch.sprite.emitter().burst(MagicMissile.WardParticle.UP, ((Ward) ch).tier);
				}
			}
		}
	}

	@Override
	public void staffFx(MagesStaff.StaffParticle particle) {
		particle.color( 0x8822FF );
		particle.am = 0.3f;
		particle.setLifespan(3f);
		particle.speed.polar(Random.Float(PointF.PI2), 0.3f);
		particle.setSize( 1f, 2f);
		particle.radiateXY(2.5f);
	}

	@Override
	public String statsDesc() {
		int capacity = (levelKnown ? persistentBenefitLevel() : 0) + 2 + wardEnergyBonus(hero);
		return Messages.get(this, "stats_desc", capacity);
	}

	@Override
	public String upgradeStat1(int level) {
		return 2+level + "-" + (8+4*level);
	}

	@Override
	public String upgradeStat2(int level) {
		return Integer.toString(level + 2 + wardEnergyBonus(hero));
	}

	private static int wardEnergyBonus(Hero owner) {
		return owner != null && owner.pointsInTalent(Talent.RECONSTRUCT_CRYSTAL) >= 2 ? 2 : 0;
	}

	public static class Ward extends NPC {
		private int ownerCasterId;
		private boolean ownedBy(Char owner) { return owner != null && (ownerCasterId == 0 ? owner == Dungeon.hero : ownerCasterId == owner.id()); }
		public final boolean allowsHeroSpellTalents() { return ownerCasterId == 0; }

		public int tier = 1;
		private int wandLevel = 1;

		public int totalZaps = 0;

		{
			spriteClass = WardSprite.class;

			alignment = Alignment.ALLY;

			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);

			viewDistance = 4;
			state = WANDERING;
		}

		@Override
		public String name() {
			return Messages.get(this, "name_" + tier );
		}

		public void upgrade(int wandLevel ){
			if (this.wandLevel < wandLevel){
				this.wandLevel = wandLevel;
			}

			switch (tier){
				case 1: case 2: default:
					break; //do nothing
				case 3:
					HT = 35;
					HP = 15 + (5-totalZaps)*4;
					break;
				case 4:
					HT = 54;
					HP += 19;
					break;
				case 5:
					HT = 84;
					HP += 30;
					break;
				case 6:
					wandHeal(wandLevel);
					break;
			}

			if (Actor.chars().contains(this) && tier >= 3){
				Bestiary.setSeen(WardSentry.class);
			}

			if (tier < 6){
				tier++;
				viewDistance++;
				if (sprite != null){
					((WardSprite)sprite).updateTier(tier);
					sprite.place(pos);
				}
				GameScene.updateFog(pos, viewDistance+1);
			}

		}

		//this class is used so that wards and sentries can have two entries in the Bestiary
		public static class WardSentry extends Ward{};

		public void wandHeal( int wandLevel ){
			wandHeal( wandLevel, 1f );
		}

		public void wandHeal( int wandLevel, float healFactor ){
			if (this.wandLevel < wandLevel){
				this.wandLevel = wandLevel;
			}

			int heal;
			switch(tier){
				default:
					return;
				case 2:
					heal = Math.round(1 * healFactor);
					break;
				case 3:
					heal = Math.round(Random.IntRange(1, 2) * healFactor);
					break;
				case 4:
					heal = Math.round(9 * healFactor);
					break;
				case 5:
					heal = Math.round(12 * healFactor);
					break;
				case 6:
					heal = Math.round(16 * healFactor);
					break;
			}

			if (tier <= 3){
				totalZaps = (Math.max(0, totalZaps-heal));
                if (sprite != null) sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
			} else {
                heal(heal);
			}


		}

		@Override
		public int defenseSkill(Char enemy) {
			if (tier > 3){
				defenseSkill = 4 + Dungeon.scalingDepth();
			}
			return super.defenseSkill(enemy);
		}

		@Override
		public int drRoll() {
			int dr = super.drRoll();
			if (tier > 3){
				return dr + Math.round(Random.NormalIntRange(0, 3 + Dungeon.scalingDepth()/2) / (7f - tier));
			} else {
				return dr;
			}
		}

		@Override
		protected boolean canAttack( Char enemy ) {
			return new Ballistica( pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
		}

		@Override
		protected boolean doAttack(Char enemy) {
			boolean visible = fieldOfView[pos] || fieldOfView[enemy.pos];
			if (visible) {
				sprite.zap( enemy.pos );
			} else {
				zap();
			}

			return !visible;
		}

		private void zap() {
			spend( 1f );

			Char enemy = this.enemy;
			if (!enemy.rejectsAttackDelivery(this)) {
				//always hits
				int dmg = ownerCasterId == 0 ? Hero.heroDamageIntRange( 2 + wandLevel, 8 + 4*wandLevel )
						: Random.NormalIntRange(2 + wandLevel, 8 + 4*wandLevel);
				if (ownerCasterId == 0) dmg = Talent.onWandDamage(null,enemy, dmg);
				enemy.damage( dmg, this , DamageTag.MAGICAL);
				if (enemy.isAlive() && ownerCasterId == 0){
					TwinDemonEyes.onSuccessfulRangedHit(Dungeon.hero, enemy);
					Wand.wandProc(enemy, wandLevel, 1);
					Talent.onWandProc(enemy, wandLevel, 1,dmg);
					if(enemy.buff(RuneMark.class)!=null){
						enemy.buff(RuneMark.class).explore(null);
					}
				}

				if (!enemy.isAlive() && enemy == Dungeon.hero) {
					if (ownerCasterId == 0) Badges.validateDeathFromFriendlyMagic();
					GLog.n(Messages.capitalize(Messages.get( this, "kill", name() )));
					Dungeon.fail( WandOfWarding.class );
				}
			}

			totalZaps++;
			switch(tier){
				case 1: case 2: case 3: default:
					if (totalZaps >= (2*tier-1)){
						die(this);
					}
					break;
				case 4:
					damage(5, this);
					break;
				case 5:
					damage(6, this);
					break;
				case 6:
					damage(7, this);
					break;
			}
		}

		public void onZapComplete() {
			zap();
			next();
		}

		@Override
		protected boolean getCloser(int target) {
			return false;
		}

		@Override
		protected boolean getFurther(int target) {
			return false;
		}

		@Override
		public CharSprite sprite() {
			WardSprite sprite = (WardSprite) super.sprite();
			sprite.linkVisuals(this);
			return sprite;
		}

		@Override
		public void updateSpriteState() {
			super.updateSpriteState();
			if (sprite == null) return;
			((WardSprite)sprite).updateTier(tier);
			sprite.place(pos);
		}
		
		@Override
		public void destroy() {
			super.destroy();
			Dungeon.observe();
			GameScene.updateFog(pos, viewDistance+1);
		}
		@Override
		public void die(Object cause) {
			if(ownerCasterId == 0 && hero.pointsInTalent(Talent.BEHEST)>=1){
				Buff.affect(hero, Adrenaline.class,hero.pointsInTalent(Talent.BEHEST)*5);}
			super.die(cause);
		}
		@Override
		public boolean canInteract(Char c) {
			return ownedBy(c);
		}

		@Override
		public boolean interact( Char c ) {
			if (c != Dungeon.hero || !ownedBy(c)){
				return true;
			}
			Hero visitor = (Hero) c;
			Level level = Dungeon.level;
			showConversation(() -> new WndOptions(sprite(),
					Messages.get(Ward.this, "dismiss_title"),
					Messages.get(Ward.this, "dismiss_body"),
					Messages.get(Ward.this, "dismiss_confirm"),
					Messages.get(Ward.this, "dismiss_cancel")) {
				{
					optionControlId(0, "selection.ward.dismiss");
					optionControlId(1, "selection.ward.keep");
				}

				@Override
				protected boolean optionCurrent(int index) {
					return index != 0 || (canContinueConversation(visitor, level) && Actor.findChar(pos) == Ward.this);
				}

				@Override
				protected void onSelect(int index) {
					if (index == 0 && optionCurrent(index)) die(null);
				}
			});
			return true;
		}

		@Override
		public String description() {
			if (!Actor.chars().contains(this)){
				//for viewing in the journal
				if (tier < 4){
					return Messages.get(this, "desc_generic_ward");
				} else {
					return Messages.get(this, "desc_generic_sentry");
				}
			} else {
				return Messages.get(this, "desc_" + tier, 2 + wandLevel, 8 + 4 * wandLevel, tier);
			}
		}
		
		{
			immunities.add( Sleep.class );
			immunities.add( Terror.class );
			immunities.add( Dread.class );
			immunities.add( Vertigo.class );
			immunities.add( AllyBuff.class );
		}

		private static final String TIER = "tier";
		private static final String WAND_LEVEL = "wand_level";
		private static final String TOTAL_ZAPS = "total_zaps";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TIER, tier);
			bundle.put(WAND_LEVEL, wandLevel);
			bundle.put(TOTAL_ZAPS, totalZaps);
			bundle.put("caster_id", ownerCasterId);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			tier = bundle.getInt(TIER);
			viewDistance = 3 + tier;
			wandLevel = bundle.getInt(WAND_LEVEL);
			totalZaps = bundle.getInt(TOTAL_ZAPS);
			ownerCasterId = bundle.getInt("caster_id");
		}
	}
}
