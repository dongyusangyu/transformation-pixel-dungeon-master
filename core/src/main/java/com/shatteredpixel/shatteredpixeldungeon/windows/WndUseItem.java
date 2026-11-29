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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemJournalButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;

public class WndUseItem extends WndInfoItem {

	private static final float BUTTON_HEIGHT	= 16;
	
	private static final float GAP	= 2;

	public Window owner;
	public Item item;
	private final Hero agentMinCliHero = Dungeon.hero;
	private final Map<Button, String> agentMinCliActions = new IdentityHashMap<>();
	private Bag agentMinCliSourceBag;
	private boolean agentMinCliEquipped;
	private int agentMinCliQuantity;

	public boolean agentMinCliAvailable() {
		Hero hero = Dungeon.hero;
		return exists && parent != null && hero != null && hero == agentMinCliHero
				&& hero.isAlive() && hero.belongings.contains(item) && item.quantity() == agentMinCliQuantity
				&& (agentMinCliEquipped ? item.isEquipped(hero)
				: agentMinCliSourceBag != null && hero.belongings.getBags().contains(agentMinCliSourceBag)
						&& agentMinCliSourceBag.items.contains(item));
	}

	public boolean agentMinCliActionAvailable(Button button) {
		String action = agentMinCliActions.get(button);
		return agentMinCliAvailable() && action != null && button.parent == this
				&& button.exists && button.isVisible() && button.isActive()
				&& !WarCommander.protects(Dungeon.hero) && item.actions(Dungeon.hero).contains(action);
	}

	public String agentMinCliAction(Button button) {
		return agentMinCliActions.get(button);
	}

	public WndUseItem( final Window owner, final Item item ) {
		
		super(item);

		this.owner = owner;
		this.item = item;
		agentMinCliQuantity = item.quantity();
		agentMinCliEquipped = item.isEquipped(Dungeon.hero);
		for (Bag bag : Dungeon.hero.belongings.getBags()) {
			if (bag.items.contains(item)) {
				agentMinCliSourceBag = bag;
				break;
			}
		}

		float y = height;
		
		if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(item)) {
			y += GAP;
			ArrayList<RedButton> buttons = new ArrayList<>();
			for (final String action : item.actions(Dungeon.hero)) {

				RedButton btn = new RedButton(item.actionName(action, Dungeon.hero), 8) {
					@Override
					protected void onClick() {
						if (WarCommander.protects(Dungeon.hero)) return;
						if (com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleAiRuntime.worldInputBlocked()) return;
						if (!agentMinCliActionAvailable(this)) return;
						hide();
						if (owner != null && owner.parent != null) owner.hide();
						if (Dungeon.hero.isAlive() && Dungeon.hero.belongings.contains(item)) {
							item.execute(Dungeon.hero, action);
						}
						Item.updateQuickslot();
						if (action.equals(item.defaultAction()) && item.usesTargeting && owner == null) {
							InventoryPane.useTargeting();
						}
					}
				};
				btn.agentMinControlId("inventory.action." + action);
				agentMinCliActions.put(btn, action);
				btn.setSize(btn.reqWidth(), BUTTON_HEIGHT);
				buttons.add(btn);
				add(btn);

				if (action.equals(item.defaultAction())) {
					btn.textColor(TITLE_COLOR);
				}

			}
			if (hasScrollableInfo()){
				float buttonsHeight = layoutButtonsEvenly(buttons, width, 0);
				y = fitScrollableInfoAbove(GAP + buttonsHeight) + GAP;
				y = layoutButtonsEvenly(buttons, width, y);
			} else {
				y = layoutButtons(buttons, width, y);
			}

			ItemJournalButton btn = new ItemJournalButton(item, this);
			btn.setRect(width - 16, 0, 16, 16);
			add(btn);
		}

		resize( width, (int)Math.ceil(y) );
	}

	private static float layoutButtonsEvenly(ArrayList<RedButton> buttons, float width, float y){
		if (buttons.isEmpty()){
			return y;
		}

		for (int i = 0; i < buttons.size(); i++){
			float x = (float)Math.floor(i * (width + 1) / buttons.size());
			float right = (float)Math.floor((i + 1) * (width + 1) / buttons.size()) - 1;
			buttons.get(i).setRect(x, y, right - x, BUTTON_HEIGHT);
		}
		return y + BUTTON_HEIGHT;
	}

	private static float layoutButtons(ArrayList<RedButton> buttons, float width, float y){
		ArrayList<RedButton> curRow = new ArrayList<>();
		float widthLeftThisRow = width;
		
		while( !buttons.isEmpty() ){
			RedButton btn = buttons.get(0);
			
			widthLeftThisRow -= btn.width();
			if (curRow.isEmpty()) {
				curRow.add(btn);
				buttons.remove(btn);
			} else {
				widthLeftThisRow -= 1;
				if (widthLeftThisRow >= 0) {
					curRow.add(btn);
					buttons.remove(btn);
				}
			}
			
			//layout current row. Currently forces a max of 3 buttons but can work with more
			if (buttons.isEmpty() || widthLeftThisRow <= 0 || curRow.size() >= 3){
				
				//re-use this variable for laying out the buttons
				widthLeftThisRow = width - (curRow.size()-1);
				for (RedButton b : curRow){
					widthLeftThisRow -= b.width();
				}
				
				//while we still have space in this row, find the shortest button(s) and extend them
				while (widthLeftThisRow > 0){
					
					ArrayList<RedButton> shortest = new ArrayList<>();
					RedButton secondShortest = null;
					
					for (RedButton b : curRow) {
						if (shortest.isEmpty()) {
							shortest.add(b);
						} else {
							if (b.width() < shortest.get(0).width()) {
								secondShortest = shortest.get(0);
								shortest.clear();
								shortest.add(b);
							} else if (b.width() == shortest.get(0).width()) {
								shortest.add(b);
							} else if (secondShortest == null || secondShortest.width() > b.width()){
								secondShortest = b;
							}
						}
					}
					
					float widthToGrow;
					
					if (secondShortest == null){
						widthToGrow = widthLeftThisRow / shortest.size();
						widthLeftThisRow = 0;
					} else {
						widthToGrow = secondShortest.width() - shortest.get(0).width();
						if ((widthToGrow * shortest.size()) >= widthLeftThisRow){
							widthToGrow = widthLeftThisRow / shortest.size();
							widthLeftThisRow = 0;
						} else {
							widthLeftThisRow -= widthToGrow * shortest.size();
						}
					}
					
					for (RedButton toGrow : shortest){
						toGrow.setRect(0, 0, toGrow.width()+widthToGrow, toGrow.height());
					}
				}
				
				//finally set positions
				float x = 0;
				for (RedButton b : curRow){
					// Keep pixel-aligned bounds exact; the last button absorbs rounding.
					float buttonWidth = b == curRow.get(curRow.size() - 1)
							? width - x : Math.min((float)Math.floor(b.width()), width - x);
					b.setRect(x, y, buttonWidth, b.height());
					x += b.width() + 1;
				}
				
				//move to next line and reset variables
				y += BUTTON_HEIGHT+1;
				widthLeftThisRow = width;
				curRow.clear();
				
			}
			
		}
		
		return y - 1;
	}

}
