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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.BodyForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.ClericSpell;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.MindForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.SpiritForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CapeOfThorns;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ChaliceOfBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.EtherealChains;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MasterThievesArmband;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrecognitiveEye;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SkeletonKey;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.UnstableSpellbook;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfSirensSong;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.CrystalState;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class Trinity extends ArmorAbility {

	{
		baseChargeUse = 25;
	}

	private Bundlable bodyForm = null;
	private Bundlable mindForm = null;
	private Bundlable spiritForm = null;
	private CrystalState bodyCrystalState;

	void activateBodyForm(Hero owner, Bundlable effect) {
		BodyForm.BodyFormBuff buff = Buff.prolong(owner, BodyForm.BodyFormBuff.class, BodyForm.duration());
		if (effect instanceof Crystal) {
			if (bodyCrystalState == null) {
				bodyCrystalState = buff.crystalStateForTrinity();
				if (bodyCrystalState == null) bodyCrystalState = new CrystalState();
			}
			buff.setEffect(effect);
			buff.setCrystalStateFromTrinity(bodyCrystalState);
		} else {
			if (buff.enchant() instanceof Crystal) syncBodyFormState(buff);
			buff.setEffect(effect);
		}
	}

	public void syncBodyFormState(BodyForm.BodyFormBuff buff) {
		if (buff == null || !(buff.enchant() instanceof Crystal)) return;
		if (bodyCrystalState == null) bodyCrystalState = buff.crystalStateForTrinity();
		if (bodyCrystalState == null) bodyCrystalState = new CrystalState();
		buff.setCrystalStateFromTrinity(bodyCrystalState);
	}

	@Override
	protected void activate(ClassArmor armor, Hero hero, Integer target) {

		if (bodyForm == null && mindForm == null && spiritForm == null){
			GLog.w(Messages.get(this, "no_imbue"));
		} else {
			GameScene.show(new WndUseTrinity(armor));
		}

	}

	@Override
	public int targetedPos(Char user, int dst) {
		if (mindForm != null){
			return ((Item)mindForm).targetingPos((Hero)user, dst);
		}
		return super.targetedPos(user, dst);
	}

	public class WndUseTrinity extends WndTitledMessage implements AgentMinQuestOptions {

		private final ArrayList<Button> cliButtons = new ArrayList<>();
		private final LinkedHashMap<Button, Bundlable> cliEffects = new LinkedHashMap<>();
		private final Hero owner = hero;
		private final Bundlable bodyAtOpen = bodyForm, mindAtOpen = mindForm, spiritAtOpen = spiritForm;
		private final ClassArmor armor;
		private boolean resolved;

		public WndUseTrinity(ClassArmor armor) {
			super(new HeroIcon(Trinity.this),
					Messages.titleCase(Trinity.this.name()),
					Messages.get(WndUseTrinity.class, "text"));
			this.armor = armor;

			int top = height;

			ArrayList<Component> toAdd = new ArrayList<>();

			if (bodyForm != null){
				RedButton btnBody = null;
				if (bodyForm instanceof Weapon.Enchantment){

					btnBody = new RedButton(Messages.get(WndUseTrinity.class, "body",
							Messages.titleCase(((Weapon.Enchantment)bodyForm).name()))
							+ " " + trinityItemUseText(bodyForm.getClass()), 6){
						@Override
						protected void onClick() {
							if (!agentMinCliQuestOptionCurrent(this)) return;
							RingOfKing ringOfKing = hero.belongings.getItem(RingOfKing.class);
							if (duplicatesBodyFormEffect((Weapon) hero.belongings.weapon(), hero.belongings.armor(),
									kingsRingEnchantment(hero, ringOfKing), kingsRingGlyph(hero, ringOfKing), bodyForm)){
								GLog.w(Messages.get(Trinity.class, "no_duplicate"));
								hide();
							} else {
								activateBodyForm(hero, bodyForm);
								Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
								Weapon w = new WornShortsword();
								if (Dungeon.hero.belongings.weapon() != null) {
									w.image = Dungeon.hero.belongings.weapon().image;
								}
								w.enchant((Weapon.Enchantment) bodyForm);
								Enchanting.show(Dungeon.hero, w);
								Dungeon.hero.sprite.operate(Dungeon.hero.pos);
								Dungeon.hero.spendAndNext(1f);
								armor.charge -= trinityChargeUsePerEffect(bodyForm.getClass());
								Talent.onArmorAbility(hero, chargeUse(hero));
								armor.updateQuickslot();
								Invisibility.dispel();
								hide();
							}
						}
					};
					if (Dungeon.hero.belongings.weapon() != null) {
						btnBody.icon(new ItemSprite(Dungeon.hero.belongings.weapon().image, ((Weapon.Enchantment) bodyForm).glowing()));
					} else {
						btnBody.icon(new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD, ((Weapon.Enchantment) bodyForm).glowing()));
					}
				} else if (bodyForm instanceof Armor.Glyph){
					btnBody = new RedButton(Messages.get(WndUseTrinity.class, "body",
							Messages.titleCase(((Armor.Glyph)bodyForm).name()))
							+ " " + trinityItemUseText(bodyForm.getClass()), 6){
						@Override
						protected void onClick() {
							if (!agentMinCliQuestOptionCurrent(this)) return;
							RingOfKing ringOfKing = hero.belongings.getItem(RingOfKing.class);
							if (duplicatesBodyFormEffect((Weapon) hero.belongings.weapon(), hero.belongings.armor(),
									kingsRingEnchantment(hero, ringOfKing), kingsRingGlyph(hero, ringOfKing), bodyForm)){
								GLog.w(Messages.get(Trinity.class, "no_duplicate"));
								hide();
							} else {
								activateBodyForm(hero, bodyForm);
								Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
								Armor a = new ClothArmor();
								if (hero.belongings.armor() != null) {
									a.image = hero.belongings.armor().image;
								}
								a.inscribe((Armor.Glyph) bodyForm);
								Enchanting.show(hero, a);
								hero.sprite.operate(hero.pos);
								hero.spendAndNext(1f);
								armor.charge -= trinityChargeUsePerEffect(bodyForm.getClass());
								Talent.onArmorAbility(hero, chargeUse(hero));
								armor.updateQuickslot();
								Invisibility.dispel();
								hide();
							}
						}
					};
					if (hero.belongings.armor() != null) {
						btnBody.icon(new ItemSprite(hero.belongings.armor().image, ((Armor.Glyph) bodyForm).glowing()));
					} else {
						btnBody.icon(new ItemSprite(ItemSpriteSheet.ARMOR_CLOTH, ((Armor.Glyph) bodyForm).glowing()));
					}
				}
				btnBody.multiline = true;
				register(btnBody, "body", bodyForm);
				btnBody.setSize(width, 100); //for text layout
				btnBody.setRect(0, top + 2, width, btnBody.reqHeight());
				toAdd.add(btnBody);
				top = (int)btnBody.bottom();

				btnBody.enable(hero.buff(MagicImmune.class) == null && armor.charge >= trinityChargeUsePerEffect(bodyForm.getClass()));
			}

			if (mindForm != null){
				RedButton btnMind = new RedButton(Messages.get(WndUseTrinity.class, "mind",
						Messages.titleCase(((Item)mindForm).name()))
						+ " " + trinityItemUseText(mindForm.getClass()), 6){
					@Override
					protected void onClick() {
						if (!agentMinCliQuestOptionCurrent(this)) return;
						hide();
						MindForm.targetSelector mindEffect = new MindForm.targetSelector();
						mindEffect.setEffect(mindForm, armor);
						GameScene.selectCell(mindEffect);
						Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
						Enchanting.show(hero, (Item)mindForm);
						hero.sprite.operate(hero.pos);

						if (((Item) mindForm).usesTargeting && Dungeon.quickslot.contains(armor)){
							QuickSlotButton.useTargeting(Dungeon.quickslot.getSlot(armor));
						}
					}
				};
				btnMind.icon(new ItemSprite((Item)mindForm));
				register(btnMind, "mind", mindForm);
				btnMind.multiline = true;
				btnMind.setSize(width, 100); //for text layout
				btnMind.setRect(0, top + 2, width, btnMind.reqHeight());
				toAdd.add(btnMind);
				top = (int)btnMind.bottom();

				btnMind.enable(armor.charge >= trinityChargeUsePerEffect(mindForm.getClass()));
				if (mindForm instanceof Wand && hero.buff(MagicImmune.class) != null){
					btnMind.enable(false);
				}
			}

			if (spiritForm != null){
				RedButton btnSpirit = new RedButton(Messages.get(WndUseTrinity.class, "spirit",
						Messages.titleCase(((Item)spiritForm).name()))
						+ " " + trinityItemUseText(spiritForm.getClass()), 6){
					@Override
					protected void onClick() {
						if (!agentMinCliQuestOptionCurrent(this)) return;
						if ((hero.belongings.ring() != null && hero.belongings.ring().getClass().equals(spiritForm.getClass()))
								|| (hero.belongings.misc() != null && hero.belongings.misc().getClass().equals(spiritForm.getClass()))
								|| (hero.belongings.artifact() != null && hero.belongings.artifact().getClass().equals(spiritForm.getClass()))){
							GLog.w(Messages.get(Trinity.class, "no_duplicate"));
							hide();
							return;
						}
						//Rings and the Chalice specifically get their passive effects for 20 turns
						if (spiritForm instanceof Ring || spiritForm instanceof ChaliceOfBlood) {
							Invisibility.dispel();
							Buff.prolong(hero, SpiritForm.SpiritFormBuff.class, SpiritForm.SpiritFormBuff.DURATION).setEffect(spiritForm);
							hero.spendAndNext(1f);
						} else {
							boolean targetedEffect = SpiritForm.activeArtifactNeedsTarget(spiritForm.getClass());
							boolean dispelBeforeEffect = spiritForm instanceof TimekeepersHourglass
									|| spiritForm instanceof CloakOfShadows
									|| spiritForm instanceof CapeOfThorns;
							if (targetedEffect) {
								Invisibility.dispelForTargeting();
							} else if (dispelBeforeEffect) {
								Invisibility.dispel();
							}
							if (!SpiritForm.applyActiveArtifactEffect(armor, (Artifact) spiritForm)){
								return;
							}
							if (!targetedEffect && !dispelBeforeEffect) {
								Invisibility.dispel();
							}
							//turn spending is handled within the application of the artifact effect
						}
						Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
						Enchanting.show(hero, (Item) spiritForm);
						hero.sprite.operate(hero.pos);
						armor.charge -= trinityChargeUsePerEffect(spiritForm.getClass());
						Talent.onArmorAbility(hero, chargeUse(hero));
						armor.updateQuickslot();
						hide();
					}
				};
				if (spiritForm instanceof Artifact){
					((Artifact) spiritForm).resetForTrinity(SpiritForm.artifactLevel());
				}

				btnSpirit.icon(new ItemSprite((Item)spiritForm));
				register(btnSpirit, "spirit", spiritForm);
				btnSpirit.multiline = true;
				btnSpirit.setSize(width, 100); //for text layout
				btnSpirit.setRect(0, top + 2, width, btnSpirit.reqHeight());
				toAdd.add(btnSpirit);
				top = (int)btnSpirit.bottom();

				btnSpirit.enable(hero.buff(MagicImmune.class) == null && armor.charge >= trinityChargeUsePerEffect(spiritForm.getClass()));
			}
			addToBottom(toAdd.toArray(new Component[0]));
			resize(width, top);

		}

		private void register(Button button, String form, Bundlable effect) {
			button.agentMinControlId("selection.trinity.use." + form);
			cliButtons.add(button);
			cliEffects.put(button, effect);
		}

		@Override public Button[] agentMinCliOptionButtons() { return cliButtons.toArray(new Button[0]); }

		@Override public boolean agentMinCliQuestOptionCurrent(Button button) {
			Bundlable effect = cliEffects.get(button);
			return exists && !resolved && hero == owner && owner.isAlive() && owner.armorAbility == Trinity.this
					&& owner.belongings.armor() == armor && effect != null
					&& bodyForm == bodyAtOpen && mindForm == mindAtOpen && spiritForm == spiritAtOpen
					&& armor.charge >= trinityChargeUsePerEffect(effect.getClass())
					&& (effect == mindForm && !(effect instanceof Wand) || owner.buff(MagicImmune.class) == null);
		}

		@Override public void hide() {
			resolved = true;
			super.hide();
		}

	}

	private static final String BODY = "body_form";
	private static final String MIND = "mind_form";
	private static final String SPIRIT = "spirit_form";
	private static final String BODY_CRYSTAL_STATE = "body_crystal_state";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (bodyForm != null)   bundle.put(BODY, bodyForm);
		if (mindForm != null)   bundle.put(MIND, mindForm);
		if (spiritForm != null) bundle.put(SPIRIT, spiritForm);
		if (bodyCrystalState != null) bundle.put(BODY_CRYSTAL_STATE, bodyCrystalState);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(BODY))  bodyForm = bundle.get(BODY);
		if (bundle.contains(MIND))  mindForm = bundle.get(MIND);
		if (bundle.contains(SPIRIT))spiritForm = bundle.get(SPIRIT);
		bodyCrystalState = bundle.contains(BODY_CRYSTAL_STATE)
				? (CrystalState) bundle.get(BODY_CRYSTAL_STATE) : null;
	}

	@Override
	public int icon() {
		return HeroIcon.TRINITY;
	}

	@Override
	public Talent[] talents() {
		return new Talent[]{Talent.BODY_FORM, Talent.MIND_FORM, Talent.SPIRIT_FORM, Talent.HEROIC_ENERGY};
	}

	public static class WndItemtypeSelect extends Window implements AgentMinQuestOptions {
		private final LinkedHashMap<Button, Item> cliCandidates = new LinkedHashMap<>();
		private final Hero owner = hero;
		private final ArmorAbility ability = hero.armorAbility;
		private final HolyTome tome;
		private final ClericSpell spell;
		private static final int WIDTH		= 100;
		private static final int TTL_HEIGHT = 16;
		private static final int BUTTON_HEIGHT = 20;
		private static final int GAP        = 1;
		protected static final int MARGIN 		= 2;
		protected static final int BUTTON_WIDTH	= 20;
        ScrollPane pane;

		//probably want a callback here?
		public WndItemtypeSelect(HolyTome tome, ClericSpell spell) {
			super();
			this.tome = tome;
			this.spell = spell;
			float pos = 0;

			IconTitle tfTitle = new IconTitle(new HeroIcon(spell), Messages.titleCase(spell.name()));
			tfTitle.setRect(0, pos, WIDTH, 0);
			add(tfTitle);

			pos = tfTitle.bottom() + 2*MARGIN;

			RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
			tfMesage.text(Messages.get(WndItemtypeSelect.class, "text"), WIDTH);
			tfMesage.setPos( 0, pos );
			add( tfMesage );


			pos = tfMesage.bottom() + 2*MARGIN;
			resize( WIDTH, (int)pos+80+MARGIN);
			float x = 0;


			//start by filtering and sorting
			ArrayList<Class<?>> discoveredClasses = new ArrayList<>();
			if (spell == BodyForm.INSTANCE) {
				for (Class<?> cls : Catalog.ENCHANTMENTS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
				for (Class<?> cls : Catalog.GLYPHS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
			} else if (spell == MindForm.INSTANCE){
				for (Class<?> cls : Catalog.WANDS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
				for (Class<?> cls : Catalog.THROWN_WEAPONS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
				for (Class<?> cls : Catalog.TIPPED_DARTS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
			} else if (spell == SpiritForm.INSTANCE){
				for (Class<?> cls : Catalog.RINGS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls) && supportsEffect(cls)) {
						discoveredClasses.add(cls);
					}
				}
				for (Class<?> cls : Catalog.ARTIFACTS.items()) {
					if (Statistics.itemTypesDiscovered.contains(cls)) {
						discoveredClasses.add(cls);
					}
					//no tome specifically
					discoveredClasses.remove(HolyTome.class);
				}
			}

			ArrayList<Item> options = new ArrayList<>();
			for (Class<?> cls : discoveredClasses){
				if (Weapon.Enchantment.class.isAssignableFrom(cls)){
					MeleeWeapon w = new WornShortsword(){
						@Override
						public String name() {
							//for button tooltips
							return enchantment.name();
						}
					};
					if (Dungeon.hero.belongings.weapon() != null){
						w.image = Dungeon.hero.belongings.weapon().image;
					}
					w.enchant((Weapon.Enchantment) Reflection.newInstance(cls));
					w.cursedKnown = true;
					options.add(w);
				} else if (Armor.Glyph.class.isAssignableFrom(cls)) {
					Armor a = new ClothArmor(){
						@Override
						public String name() {
							//for button tooltips
							return glyph.name();
						}
					};
					if (Dungeon.hero.belongings.armor() != null){
						a.image = Dungeon.hero.belongings.armor().image;
					}
					a.inscribe((Armor.Glyph) Reflection.newInstance(cls));
					a.cursedKnown = true;
					options.add(a);
				} else {
					options.add((Item) Reflection.newInstance(cls));
				}
			}


			int left = 0;
			pane = new ScrollPane(new Component()){
                public void onClick(float x, float y) { WndItemtypeSelect.this.onClick(x, y);}
            };;
			add(pane);
            pane.setRect(0, pos,WIDTH,80);
			Component content = pane.content();
			int top = 0;
			for (Item item : options){
				ItemButton btn = new ItemButton(){
					@Override
					protected void onClick() {
                        if (!candidateCurrent(item)) return;
                        super.onClick();
						GameScene.show(new WndItemConfirm(WndItemtypeSelect.this, item, tome, spell));
					}
				};

				btn.item(item);
				btn.slot().agentMinControlId("selection.trinity.configure." + effectClass(item).getSimpleName());
				cliCandidates.put(btn.slot(), item);
				btn.slot().textVisible(false);
				//btn.setRect(left, top, 19, 19);
				//add(btn);
                content.add(btn);
				btn.setRect(left, top, 18, 18);
				left += 20;
				if (left >= width - 19){
					top += 20;
					left = 0;
				}
			}

			if (left > 0){
				top += 20;
				left = 0;
			}

			content.setRect(0,0,width, top+20);
            pane.setRect(0, pos,width,80);
			pane.update();
            pane.scrollTo(0, 0);

		}

		@Override public Button[] agentMinCliOptionButtons() { return cliCandidates.keySet().toArray(new Button[0]); }

		@Override public ScrollPane agentMinCliQuestScrollPane() { return pane; }

		@Override public boolean agentMinCliQuestOptionCurrent(Button button) {
			Item item = cliCandidates.get(button);
			if (item == null || !candidateCurrent(item) || pane.content().camera == null
					|| !pane.content().camera.visible) return false;
			float top = pane.content().camera.scroll.y;
			return button.top() >= top && button.bottom() <= top + pane.height();
		}

		private boolean candidateCurrent(Item item) {
			return exists && hero == owner && owner.isAlive() && owner.armorAbility == ability
					&& ability instanceof Trinity && tome.canCast(owner, spell)
					&& Statistics.itemTypesDiscovered.contains(effectClass(item));
		}
        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            // refresh the scrollbar pane
            pane.setPos(pane.left(), pane.top());
        }
        protected void onClick(float x, float y) {/* do nothing */}

	}

	public static class WndItemConfirm extends WndTitledMessage implements AgentMinQuestOptions {
		private final Window parentWnd;
		private final Item item;
		private final HolyTome tome;
		private final ClericSpell spell;
		private final Hero owner = hero;
		private final ArmorAbility ability = hero.armorAbility;
		private final RedButton btnConfirm;
		private boolean resolved;

		public WndItemConfirm(Window parentWnd, Item item, HolyTome tome, ClericSpell spell){
			super(new ItemSprite(item),  Messages.titleCase(getName(item)), getText(item));
			this.parentWnd = parentWnd;
			this.item = item;
			this.tome = tome;
			this.spell = spell;

			String text;
			if (spell == BodyForm.INSTANCE){
				text = Messages.get(this, "body");
			} else if (spell == MindForm.INSTANCE){
				text = Messages.get(this, "mind");
			} else {
				text = Messages.get(this, "spirit");
			}

			btnConfirm = new RedButton(text){
				@Override
				protected void onClick() {
					if (!agentMinCliQuestOptionCurrent(this)) return;
					resolved = true;
					parentWnd.hide();
					WndItemConfirm.this.hide();

					if (item instanceof MeleeWeapon) {
						((Trinity) hero.armorAbility).bodyForm = ((MeleeWeapon) item).enchantment;
					} else if (item instanceof Armor) {
						((Trinity) hero.armorAbility).bodyForm = ((Armor) item).glyph;
					} else if (item instanceof Wand || item instanceof MissileWeapon){
						((Trinity) hero.armorAbility).mindForm = item;
					} else {
						((Trinity) hero.armorAbility).spiritForm = item;
					}
					spell.onSpellCast(tome, hero);

					hero.sprite.operate(hero.pos);
					Enchanting.show(hero, item);
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				}
			};
			btnConfirm.agentMinControlId("selection.trinity.confirm");
			btnConfirm.setRect(0, height+2, width, 16);
			addToBottom(btnConfirm);

			resize(width, (int)btnConfirm.bottom());

		}

		@Override public Button[] agentMinCliOptionButtons() { return new Button[]{btnConfirm}; }

		@Override public boolean agentMinCliQuestOptionCurrent(Button button) {
			return button == btnConfirm && exists && !resolved && parentWnd.exists
					&& hero == owner && owner.isAlive() && owner.armorAbility == ability
					&& ability instanceof Trinity && tome.canCast(owner, spell)
					&& Statistics.itemTypesDiscovered.contains(effectClass(item))
					&& (!(parentWnd instanceof WndItemtypeSelect)
						|| ((WndItemtypeSelect) parentWnd).candidateCurrent(item));
		}

		private static String getName(Item item){
			if (item instanceof MeleeWeapon){
				return ((MeleeWeapon) item).enchantment.name();
			} else if (item instanceof Armor){
				return (((Armor) item).glyph.name());
			}
			return item.name();
		}

		private static String getText(Item item){
			if (item instanceof MeleeWeapon){
				return ((MeleeWeapon) item).enchantment.desc((Weapon) item) + "\n\n" + trinityItemUseText(((MeleeWeapon) item).enchantment.getClass());
			} else if (item instanceof Armor){
				return ((Armor) item).glyph.desc() + "\n\n" + trinityItemUseText(((Armor) item).glyph.getClass());
			} else {
				return item.desc() + "\n\n" + trinityItemUseText(item.getClass());
			}
		}

	}

	private static Class<?> effectClass(Item item) {
		if (item instanceof MeleeWeapon) return ((MeleeWeapon) item).enchantment.getClass();
		if (item instanceof Armor) return ((Armor) item).glyph.getClass();
		return item.getClass();
	}

	private enum EffectText {
		BODY, RARE_BODY, WAND, WAND_MULTI, THROWN, RING, ARTIFACT, PRECOGNITIVE_EYE
	}

	private static final class TrinityEffectSpec {
		private final EffectText text;
		private final float chargeMultiplier;
		private final boolean needsTarget;

		private TrinityEffectSpec(EffectText text, float chargeMultiplier, boolean needsTarget) {
			this.text = text;
			this.chargeMultiplier = chargeMultiplier;
			this.needsTarget = needsTarget;
		}
	}

	private static TrinityEffectSpec effectSpec(Class<?> cls) {
		if (cls == null) return null;
		if (Weapon.Enchantment.class.isAssignableFrom(cls)) {
			for (Class<?> rare : Weapon.Enchantment.rare) {
				if (rare.equals(cls)) return new TrinityEffectSpec(EffectText.RARE_BODY, 2f, false);
			}
			return new TrinityEffectSpec(EffectText.BODY, 1f, false);
		}
		if (Armor.Glyph.class.isAssignableFrom(cls)) {
			for (Class<?> rare : Armor.Glyph.rare) {
				if (rare.equals(cls)) return new TrinityEffectSpec(EffectText.RARE_BODY, 2f, false);
			}
			return new TrinityEffectSpec(EffectText.BODY, 1f, false);
		}
		if (MissileWeapon.class.isAssignableFrom(cls)) {
			return new TrinityEffectSpec(EffectText.THROWN, 1f, true);
		}
		if (Wand.class.isAssignableFrom(cls)) {
			boolean multi = cls.equals(WandOfFireblast.class) || cls.equals(WandOfRegrowth.class);
			return new TrinityEffectSpec(multi ? EffectText.WAND_MULTI : EffectText.WAND,
					multi ? 2f : 1f, true);
		}
		if (Ring.class.isAssignableFrom(cls)) {
			return new TrinityEffectSpec(EffectText.RING, 1f, false);
		}
		if (Artifact.class.isAssignableFrom(cls) && isSupportedArtifact(cls)) {
			if (cls.equals(DriedRose.class) || cls.equals(UnstableSpellbook.class)
					|| cls.equals(SkeletonKey.class) || cls.equals(PrecognitiveEye.class)
					|| cls.equals(LloydsBeacon.class)) {
				return new TrinityEffectSpec(cls.equals(PrecognitiveEye.class)
						? EffectText.PRECOGNITIVE_EYE : EffectText.ARTIFACT, 2f,
						cls.equals(SkeletonKey.class) || cls.equals(LloydsBeacon.class));
			}
			if (cls.equals(EtherealChains.class) || cls.equals(TalismanOfForesight.class)
					|| cls.equals(TimekeepersHourglass.class)) {
				return new TrinityEffectSpec(EffectText.ARTIFACT, 1.4f,
						!cls.equals(TimekeepersHourglass.class));
			}
			return new TrinityEffectSpec(EffectText.ARTIFACT, 1f,
					cls.equals(MasterThievesArmband.class) || cls.equals(SandalsOfNature.class)
							|| cls.equals(TalismanOfForesight.class) || cls.equals(Shuriken_Box.class));
		}
		return null;
	}

	private static boolean isSupportedArtifact(Class<?> cls) {
		return cls.equals(AlchemistsToolkit.class) || cls.equals(ChaliceOfBlood.class)
				|| cls.equals(CloakOfShadows.class) || cls.equals(DriedRose.class)
				|| cls.equals(EtherealChains.class) || cls.equals(HornOfPlenty.class)
				|| cls.equals(MasterThievesArmband.class) || cls.equals(SandalsOfNature.class)
				|| cls.equals(SkeletonKey.class) || cls.equals(TalismanOfForesight.class)
				|| cls.equals(TimekeepersHourglass.class) || cls.equals(UnstableSpellbook.class)
				|| cls.equals(Shuriken_Box.class) || cls.equals(InstructionTool.class)
				|| cls.equals(CapeOfThorns.class) || cls.equals(LloydsBeacon.class)
				|| cls.equals(PrecognitiveEye.class);
	}

	public static boolean supportsEffect(Class<?> cls) {
		return effectSpec(cls) != null && !cls.equals(HolyTome.class);
	}

	public static String trinityItemUseText(Class<?> cls ){
		TrinityEffectSpec spec = effectSpec(cls);
		if (spec == null) return Messages.get(Trinity.class, "unsupported_use");
		String charge = Messages.decimalFormat("#.##", trinityChargeUsePerEffect(cls));
		switch (spec.text) {
			case BODY:
				return Messages.get(Trinity.class, "ench_glyph_use", BodyForm.duration(), charge);
			case RARE_BODY:
				return Messages.get(Trinity.class, "rare_ench_glyph_use", BodyForm.duration(), charge);
			case WAND:
				return Messages.get(Trinity.class, "wand_use", MindForm.itemLevel(), charge);
			case WAND_MULTI:
				return Messages.get(Trinity.class, "wand_multi_use", MindForm.itemLevel(), charge);
			case THROWN:
				return Messages.get(Trinity.class, "thrown_use", MindForm.itemLevel(), charge);
			case RING:
				return Messages.get(Trinity.class, "ring_use", SpiritForm.ringLevel(), charge);
			case PRECOGNITIVE_EYE:
				return Messages.get(Trinity.class, "precognitiveeye_use",
						PrecognitiveEye.trinityDodgeUses(hero.pointsInTalent(Talent.SPIRIT_FORM)), charge);
			case ARTIFACT:
			default:
				return Messages.get(Trinity.class, cls.getSimpleName() + "_use",
						SpiritForm.artifactLevel(), charge);
		}
	}

	public static float trinityChargeUsePerEffect(Class<?> cls){
		float chargeUse = hero.armorAbility.chargeUse(hero);
		TrinityEffectSpec spec = effectSpec(cls);
		return spec == null ? chargeUse : spec.chargeMultiplier * chargeUse;
	}

	public static boolean activeArtifactNeedsTarget(Class<?> artifactClass) {
		TrinityEffectSpec spec = effectSpec(artifactClass);
		return spec != null && spec.needsTarget;
	}

	static boolean duplicatesBodyFormEffect(Weapon weapon, Armor armor,
											Weapon.Enchantment kingsRingEnchantment, Armor.Glyph kingsRingGlyph,
											Bundlable bodyForm){
		if (bodyForm instanceof Weapon.Enchantment){
			Class<?> effectClass = bodyForm.getClass();
			return weapon != null && weapon.enchantment != null && weapon.enchantment.getClass().equals(effectClass)
					|| kingsRingEnchantment != null && kingsRingEnchantment.getClass().equals(effectClass);
		}
		if (bodyForm instanceof Armor.Glyph){
			Class<?> effectClass = bodyForm.getClass();
			return armor != null && armor.glyph != null && armor.glyph.getClass().equals(effectClass)
					|| kingsRingGlyph != null && kingsRingGlyph.getClass().equals(effectClass);
		}
		return false;
	}

	private static Weapon.Enchantment kingsRingEnchantment(Hero hero, RingOfKing ring){
		return ring != null && ring.isEquipped(hero) ? ring.enchantment : null;
	}

	private static Armor.Glyph kingsRingGlyph(Hero hero, RingOfKing ring){
		return ring != null && ring.isEquipped(hero) ? ring.glyph : null;
	}

}
