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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Combo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Callable;

public class BrokenSeal extends Item {

	public static final String AC_AFFIX = "AFFIX";

	//only to be used from the quickslot, for tutorial purposes mostly.
	public static final String AC_INFO = "INFO_WINDOW";

	{
		image = ItemSpriteSheet.SEAL;

		cursedKnown = levelKnown = true;
		unique = true;
		bones = false;

		defaultAction = AC_INFO;
	}

	private Armor.Glyph glyph;

	public boolean canTransferGlyph(){
		if (glyph == null){
			return false;
		}
		if (Dungeon.hero.pointsInTalent(Talent.RUNIC_TRANSFERENCE) == 2){
			return true;
		} else if (Dungeon.hero.pointsInTalent(Talent.RUNIC_TRANSFERENCE) == 1
			&& (Arrays.asList(Armor.Glyph.common).contains(glyph.getClass())
				|| Arrays.asList(Armor.Glyph.uncommon).contains(glyph.getClass()))){
			return true;
		} else {
			return false;
		}
	}

	public Armor.Glyph getGlyph(){
		return glyph;
	}

	public void setGlyph( Armor.Glyph glyph ){
		this.glyph = glyph;
	}

	public int maxShield( int armTier, int armLvl ){
		return shieldCap(armTier, armLvl, Dungeon.hero.pointsInTalent(Talent.IRON_WILL));
	}

	public static int shieldCap(int armTier, int armLvl, int ironWillPoints) {
		return 5 + armTier + armLvl + ironWillPoints;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return glyph != null ? glyph.glowing() : null;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions =  super.actions(hero);
		actions.add(AC_AFFIX);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {

		super.execute(hero, action);

		if (action.equals(AC_AFFIX)){
			GameScene.selectItem(new ArmorSelector(hero, Dungeon.level));
		} else if (action.equals(AC_INFO)) {
			GameScene.show(new WndUseItem(null, this));
		}
	}

	@Override
	public String name() {
		return glyph != null ? glyph.name( super.name() ) : super.name();
	}

	@Override
	public String info() {
		String info = super.info();
		if (glyph != null){
			info += "\n\n" + Messages.get(this, "inscribed", glyph.name());
			info += " " + glyph.desc();
		}
		info += subclassEffectDescription();
		return info;
	}

	public static String subclassEffectDescription() {
		if (Dungeon.hero == null) return "";
		if (Dungeon.hero.subClass.is(HeroSubClass.BERSERKER)) {
			return "\n\n" + Messages.get(BrokenSeal.class, "berserker_desc");
		}
		if (Dungeon.hero.subClass.is(HeroSubClass.GLADIATOR)) {
			return "\n\n" + Messages.get(BrokenSeal.class, "gladiator_desc");
		}
		return "";
	}

	@Override
	//scroll of upgrade can be used directly once, same as upgrading armor the seal is affixed to then removing it.
	public boolean isUpgradable() {
		return level() == 0;
	}
	public void offerTransfer(Hero user, Armor oldArmor, Armor newArmor) {
		GameScene.show(new Affix(user, Dungeon.level, newArmor, oldArmor).transferWindow());
	}

	private boolean inBackpack(Hero user, Level floor) {
		return Dungeon.hero == user && Dungeon.level == floor && user.isAlive()
				&& user.belongings.contains(this) && user.belongings.backpack.contains(this);
	}

	private final class Affix {
		private final Hero user;
		private final Level floor;
		private final Armor armor, previous;
		private final Armor.Glyph armorGlyph, sealGlyph;
		private final Heap droppedArmor;

		private Affix(Hero user, Level floor, Armor armor, Armor previous) {
			this.user = user;
			this.floor = floor;
			this.armor = armor;
			this.previous = previous;
			armorGlyph = armor.glyph;
			sealGlyph = glyph;
			droppedArmor = findDroppedArmor();
		}

		private Heap findDroppedArmor() {
			if (previous != null && !user.belongings.contains(previous)) {
				// Unequipping can drop the old armor if the backpack has no space.
				for (Heap heap : floor.heaps.valueList()) if (heap.items.contains(previous)) return heap;
			}
			return null;
		}

		private boolean current() {
			if (Dungeon.hero != user || Dungeon.level != floor || !user.isAlive()
					|| armor.checkSeal() != null || armor.glyph != armorGlyph || glyph != sealGlyph) return false;
			if (previous == null) return inBackpack(user, floor) && user.belongings.contains(armor);
			return armor.isEquipped(user) && previous.checkSeal() == BrokenSeal.this
					&& (user.belongings.contains(previous) || droppedArmor != null
					&& floor.heaps.get(droppedArmor.pos) == droppedArmor && droppedArmor.items.contains(previous));
		}

		private boolean canAttach() {
			return current() && armor.cursedKnown && (!armor.cursed || sealGlyph != null && sealGlyph.curse());
		}

		private void begin() {
			if (current()) {
				if (!armor.cursedKnown) {
					GLog.w(Messages.get(BrokenSeal.class, "unknown_armor"));
				} else if (!canAttach()) {
					GLog.w(Messages.get(BrokenSeal.class, "cursed_armor"));
				} else if (armorGlyph != null && canTransferGlyph() && armorGlyph.getClass() != sealGlyph.getClass()) {
					GameScene.show(glyphWindow());
					return;
				} else {
					attach(false);
				}
			}
			finish();
		}

		private WndOptions transferWindow() {
			return new WndOptions(new ItemSprite(ItemSpriteSheet.SEAL), Messages.titleCase(title()),
					Messages.get(Armor.class, "seal_transfer"), Messages.get(Armor.class, "seal_transfer_yes"),
					Messages.get(Armor.class, "seal_transfer_no")) {
				@Override protected boolean optionCurrent(int index) { return index == 1 || canAttach(); }
				@Override public boolean agentMinCliCanCancel() { return false; }
				@Override public void hide() { /* Must answer the prompt after equipping. */ }

				@Override protected void onSelect(int index) {
					if (!optionCurrent(index)) return;
					super.hide();
					if (index == 0) begin();
					else finish();
				}

				@Override protected Callable<? extends WndOptions> sceneRestoreFactory() { return Affix.this::transferWindow; }
			};
		}

		private WndOptions glyphWindow() {
			return new WndOptions(new ItemSprite(ItemSpriteSheet.SEAL), Messages.get(BrokenSeal.class, "choose_title"),
					Messages.get(BrokenSeal.class, "choose_desc", armorGlyph.name(), sealGlyph.name()),
					armorGlyph.name(), sealGlyph.name()) {
				@Override protected boolean optionCurrent(int index) { return canAttach() && canTransferGlyph(); }
				@Override public boolean agentMinCliCanCancel() { return true; }
				@Override public void hide() { /* Finish the action after applying the choice. */ }

				@Override protected void onSelect(int index) {
					if (!optionCurrent(index)) return;
					attach(index == 0);
					onBackPressed();
				}

				@Override public void onBackPressed() {
					super.hide();
					finish();
				}

				@Override protected Callable<? extends WndOptions> sceneRestoreFactory() { return Affix.this::glyphWindow; }
			};
		}

		private void attach(boolean keepArmorGlyph) {
			if (previous == null) detach(user.belongings.backpack);
			else previous.detachSeal();
			if (keepArmorGlyph) setGlyph(null);

			armor.affixSeal(BrokenSeal.this);
			GLog.p(Messages.get(BrokenSeal.class, "affix"));
			user.sprite.operate(user.pos);
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			updateQuickslot();
		}

		private void finish() {
			if (Dungeon.hero == user && Dungeon.level == floor) {
				if (previous != null) user.busy();
				user.next();
			}
		}
	}

	private final class ArmorSelector extends WndBag.ItemSelector {
		private final Hero user;
		private final Level floor;

		private ArmorSelector(Hero user, Level floor) {
			this.user = user;
			this.floor = floor;
		}

		@Override
		public String textPrompt() {
			return  Messages.get(BrokenSeal.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item instanceof Armor && ((Armor) item).checkSeal() == null && inBackpack(user, floor);
		}

		@Override
		public void onSelect( Item item ) {
			if (itemSelectable(item) && user.belongings.contains(item)) {
				new Affix(user, floor, (Armor) item, null).begin();
			}
		}
	}

	private static final String GLYPH = "glyph";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GLYPH, glyph);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		glyph = (Armor.Glyph)bundle.get(GLYPH);
	}

	public static class WarriorShield extends ShieldBuff {

		private Armor armor;
		private float partialShield;

		@Override
		public synchronized boolean act() {
			if (Regeneration.regenOn() && shielding() < maxShield()) {
				partialShield += 1f / recoveryInterval();
			}

			if (target instanceof Hero && ((Hero) target).subClass.is(HeroSubClass.GLADIATOR)) {
				Buff.affect(target, SealComboTracker.class);
			}
			
			while (partialShield >= 1){
				incShield();
				partialShield--;
			}
			
			if (shielding() <= 0 && maxShield() <= 0){
				detach();
			}
			
			spend(TICK);
			return true;
		}
		
		public synchronized void supercharge(int maxShield){
			if (maxShield > shielding()){
				setShield(maxShield);
			}
		}

		public synchronized void setArmor(Armor arm){
			armor = arm;
			if (target instanceof Hero && ((Hero) target).subClass.is(HeroSubClass.GLADIATOR)) {
				Buff.affect(target, SealComboTracker.class);
			}
		}

		private int recoveryInterval() {
			return target instanceof Hero && ((Hero) target).subClass.is(HeroSubClass.BERSERKER)
					? 15 : 30;
		}

		public synchronized void accelerateRecovery(int turns) {
			if (shielding() < maxShield()) {
				partialShield += turns / (float) recoveryInterval();
			}
		}

		public synchronized int maxShield() {
			Hero hero = (Hero)target;
			if (armor != null && armor.isEquipped(hero) && armor.checkSeal() != null) {
				return armor.checkSeal().maxShield(armor.tier, armor.level());
			}

			Armor equippedArmor = hero.belongings.armor();
			if (equippedArmor != null && equippedArmor.checkSeal() != null) {
				armor = equippedArmor;
				return equippedArmor.checkSeal().maxShield(equippedArmor.tier, equippedArmor.level());
			}

			//metamorphed iron will logic
			if (hero.heroClass != HeroClass.WARRIOR && hero.hasTalent(Talent.IRON_WILL)){
				return hero.pointsInTalent(Talent.IRON_WILL);
			}

			return 0;
		}
		
		@Override
		//logic edited slightly as buff should not detach
		public int absorbDamage(int dmg) {
			if (shielding() <= 0) return dmg;

			if (shielding() >= dmg){
				decShield(dmg);
				dmg = 0;
			} else {
				dmg -= shielding();
				decShield(shielding());
			}
			return dmg;
		}
	}

	public static class SealComboTracker extends Buff {

		private int cooldown;

		private static final String COOLDOWN = "cooldown";

		@Override
		public boolean act() {
			if (sealEquipped() && cooldown > 0) {
				cooldown--;
				BuffIndicator.refreshHero();
			}
			spend(TICK);
			return true;
		}

		private boolean sealEquipped() {
			if (!(target instanceof Hero) || !((Hero) target).subClass.is(HeroSubClass.GLADIATOR)) {
				return false;
			}
			Armor armor = ((Hero) target).belongings.armor();
			return armor != null && armor.checkSeal() != null;
		}

		public int consumeBonus() {
			if (!sealEquipped() || cooldown > 0 || target.shielding() <= 0) {
				return 0;
			}
			Hero hero = (Hero) target;
			int bonus = Math.min(target.shielding(),
					Combo.sealComboCap(hero.pointsInTalent(Talent.COMBO_MASTERY)));
			if (bonus > 0) {
				cooldown = Combo.sealComboCooldown(hero.pointsInTalent(Talent.COMBO_MASTERY));
				BuffIndicator.refreshHero();
			}
			return bonus;
		}

		@Override
		public int icon() {
			if (!sealEquipped()) return BuffIndicator.NONE;
			return cooldown > 0 ? BuffIndicator.TIME : BuffIndicator.SEAL_COMBO;
		}

		@Override
		public String iconTextDisplay() {
			return cooldown > 0 ? Integer.toString(cooldown) : "";
		}

		@Override
		public String name() {
			return Messages.get(this, cooldown > 0 ? "cooldown_name" : "name");
		}

		@Override
		public String desc() {
			if (cooldown > 0) {
				return Messages.get(this, "cooldown_desc", cooldown);
			}
			int bonus = target == null ? 0 : Math.min(target.shielding(),
					Combo.sealComboCap(((Hero) target).pointsInTalent(Talent.COMBO_MASTERY)));
			return Messages.get(this, "desc", bonus);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(COOLDOWN, cooldown);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			cooldown = bundle.getInt(COOLDOWN);
		}
	}
}
