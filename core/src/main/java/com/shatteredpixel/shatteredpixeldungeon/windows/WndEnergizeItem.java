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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.function.BooleanSupplier;

public class WndEnergizeItem extends WndInfoItem {

	private static final float GAP		= 2;
	private static final int BTN_HEIGHT	= 18;

	private WndBag owner;
	private final ArrayList<Button> agentMinButtons = new ArrayList<>();
	private final Hero agentMinHero;
	private final Item agentMinItem;
	private final int agentMinQuantity, agentMinEnergy;

	public Button[] agentMinCliOptionButtons() {
		return agentMinButtons.toArray(new Button[0]);
	}

	public boolean agentMinCliQuoteValid() {
		return Dungeon.hero == agentMinHero && agentMinHero != null && agentMinHero.isAlive()
				&& agentMinHero.belongings.contains(agentMinItem) && agentMinItem.quantity() == agentMinQuantity
				&& agentMinItem.energyVal() == agentMinEnergy && agentMinEnergy > 0;
	}

	private void registerCliButton(Button button, String id) {
		button.agentMinControlId("selection.energize." + id);
		agentMinButtons.add(button);
	}

	public WndEnergizeItem(Item item, WndBag owner) {
		super(item);

		this.owner = owner;
		agentMinHero = Dungeon.hero;
		agentMinItem = item;
		agentMinQuantity = item.quantity();
		agentMinEnergy = item.energyVal();

		float pos = height;

		if (item.quantity() == 1) {

			RedButton btnEnergize = new RedButton( Messages.get(this, "energize", item.energyVal()) ) {
				@Override
				protected void onClick() {
					confirmEnergize(item, () -> {
						energizeAll(item);
						hide();
					});
				}
			};
			btnEnergize.setRect( 0, pos + GAP, width, BTN_HEIGHT );
			btnEnergize.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			registerCliButton(btnEnergize, "all");
			add( btnEnergize );

			pos = btnEnergize.bottom();

		} else {

			int energyAll = item.energyVal();
			RedButton btnEnergize1 = new RedButton( Messages.get(this, "energize_1", energyAll / item.quantity()) ) {
				@Override
				protected void onClick() {
					energizeOne( item );
					hide();
				}
			};
			btnEnergize1.setRect( 0, pos + GAP, width, BTN_HEIGHT );
			btnEnergize1.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			registerCliButton(btnEnergize1, "one");
			add( btnEnergize1 );
			RedButton btnEnergizeAll = new RedButton( Messages.get(this, "energize_all", energyAll ) ) {
				@Override
				protected void onClick() {
					energizeAll( item );
					hide();
				}
			};
			btnEnergizeAll.setRect( 0, btnEnergize1.bottom() + 1, width, BTN_HEIGHT );
			btnEnergizeAll.icon(new ItemSprite(ItemSpriteSheet.ENERGY));
			registerCliButton(btnEnergizeAll, "all");
			add( btnEnergizeAll );

			pos = btnEnergizeAll.bottom();

		}

		resize( width, (int)pos );

	}

	@Override
	public void hide() {

		super.hide();

		if (owner != null) {
			owner.hide();
			openItemSelector();
		}
	}

	public static void confirmEnergize(Item item, Runnable onConfirm) {
		confirmEnergize(item, null, onConfirm);
	}

	public static void confirmEnergize(Item item, BooleanSupplier current, Runnable onConfirm) {
		if (current != null && !current.getAsBoolean()) return;
		if (item instanceof Trinket) {
			ShatteredPixelDungeon.scene().addToFront(trinketWarning(item, current, onConfirm));
		} else {
			onConfirm.run();
		}
	}

	private static WndOptions trinketWarning(Item item, BooleanSupplier current, Runnable onConfirm) {
		return new WndOptions(new ItemSprite(item), Messages.titleCase(item.name()),
				Messages.get(WndEnergizeItem.class, "trinket_warn"),
				Messages.get(WndEnergizeItem.class, "trinket_yes"),
				Messages.get(WndEnergizeItem.class, "trinket_no")) {
			@Override protected boolean optionCurrent(int index) {
				return index != 0 || current == null || current.getAsBoolean();
			}

			@Override protected void onSelect(int index) {
				if (index == 0 && optionCurrent(index)) onConfirm.run();
			}

			@Override protected Callable<? extends WndOptions> sceneRestoreFactory() {
				return current == null ? null : () -> trinketWarning(item, current, onConfirm);
			}
		};
	}

	public static void energizeAll(Item item ) {

		if (item.isEquipped( Dungeon.hero ) && !((EquipableItem)item).doUnequip( Dungeon.hero, false )) {
			return;
		}
		item.detachAll( Dungeon.hero.belongings.backpack );
		energize(item);
	}

	public static void energizeOne( Item item ) {

		if (item.quantity() <= 1) {
			energizeAll( item );
		} else {
			energize(item.detach( Dungeon.hero.belongings.backpack ));
		}
	}

	private static void energize(Item item){
		Hero hero = Dungeon.hero;

		if (ShatteredPixelDungeon.scene() instanceof AlchemyScene){

			Dungeon.energy += item.energyVal();
			((AlchemyScene) ShatteredPixelDungeon.scene()).createEnergy();
			if (!item.isIdentified()){
				((AlchemyScene) ShatteredPixelDungeon.scene()).showIdentify(item);
			}

		} else {

			//energizing items doesn't spend time
			hero.spend(-hero.cooldown());
			new EnergyCrystal(item.energyVal()).doPickUp(hero);
			item.identify();
			GLog.h(Messages.get(WndEnergizeItem.class, "energized", item.name()));

		}
	}

	public static WndBag openItemSelector(){
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			return GameScene.selectItem( selector );
		} else {
			WndBag window = WndBag.getBag( selector );
			ShatteredPixelDungeon.scene().addToFront(window);
			return window;
		}
	}

	public static WndBag.ItemSelector selector = new WndBag.ItemSelector() {
		@Override
		public String textPrompt() {
			return Messages.get(WndEnergizeItem.class, "prompt");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return item.energyVal() > 0;
		}

		@Override
		public void onSelect(Item item) {
			if (item != null) {
				WndBag parentWnd = openItemSelector();
				if (ShatteredPixelDungeon.scene() instanceof GameScene) {
					GameScene.show(new WndEnergizeItem(item, parentWnd));
				} else {
					ShatteredPixelDungeon.scene().addToFront(new WndEnergizeItem(item, parentWnd));
				}
			}
		}
	};

}
