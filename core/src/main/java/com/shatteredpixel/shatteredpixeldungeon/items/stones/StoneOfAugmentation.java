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

package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;

import java.util.ArrayList;
import java.util.List;

public class StoneOfAugmentation extends InventoryStone {
	
	{
		preferredBag = Belongings.Backpack.class;
		image = ItemSpriteSheet.STONE_AUGMENTATION;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return ScrollOfEnchantment.enchantable(item) && !(item instanceof RingOfKing);
	}

	@Override
	protected void onItemSelected(Item item) {
		GameScene.show(new WndAugment(item));
	}
	
	@Override
    public int value() {
        return value(quantity);
    }

    public static int value(int quantity) {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}
	
	public class WndAugment extends Window implements AgentMinQuestOptions {
		
		private static final int WIDTH			= 120;
		private static final int MARGIN 		= 2;
		private static final int BUTTON_WIDTH	= WIDTH - MARGIN * 2;
		private static final int BUTTON_HEIGHT	= 20;

		private final List<Button> choices = new ArrayList<>();
		private final RedButton cancel;
		private final Hero user;
		private final Level level = Dungeon.level;
		private final Item target;
		private final Enum<?> initialAugment;

		public WndAugment(Item toAugment) {
			user = curUser;
			target = toAugment;
			initialAugment = currentAugment();

			IconTitle titlebar = new IconTitle( toAugment );
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );
			
			String message = Messages.get(this, "choice");
			if (initialAugment != null && initialAugment != Weapon.Augment.NONE && initialAugment != Armor.Augment.NONE) {
				message += "\n\n" + Messages.get(this, "already");
			}
			RenderedTextBlock tfMesage = PixelScene.renderTextBlock(message, 6);
			tfMesage.maxWidth(WIDTH - MARGIN * 2);
			tfMesage.setPos(MARGIN, titlebar.bottom() + MARGIN);
			add( tfMesage );
			
			float pos = tfMesage.top() + tfMesage.height();
			
			if (toAugment instanceof Weapon) {
				Weapon weapon = (Weapon) toAugment;
				for (Weapon.Augment aug : Weapon.Augment.values()) {
					if (aug != Weapon.Augment.MAGIC && aug != initialAugment) {
						pos = addChoice("weapon", aug, pos, () -> weapon.augment = aug);
					}
				}
			} else if (toAugment instanceof Armor) {
				Armor armor = (Armor) toAugment;
				for (Armor.Augment aug : Armor.Augment.values()) {
					if (aug != initialAugment) pos = addChoice("armor", aug, pos, () -> armor.augment = aug);
				}
			}

			cancel = new RedButton( Messages.get(this, "cancel") ) {
				@Override
				protected void onClick() {
					hide();
				}
			};
			cancel.setRect( MARGIN, pos + MARGIN, BUTTON_WIDTH, BUTTON_HEIGHT );
			cancel.agentMinControlId("selection.augment.cancel");
			add(cancel);
			choices.add(cancel);
			resize( WIDTH, (int)cancel.bottom() + MARGIN );
		}

		private float addChoice(String category, Enum<?> augment, float pos, Runnable apply) {
			RedButton button = new RedButton(Messages.get(this, augment.name())) {
				@Override
				protected void onClick() {
					if (!canAugment()) return;
					if (!anonymous && StoneOfAugmentation.this.detach(user.belongings.backpack) == null) return;
					hide();
					apply.run();
					useAnimation(user);
					ScrollOfUpgrade.upgrade(user);
					if (!anonymous) {
						Catalog.countUse(StoneOfAugmentation.this.getClass());
						Talent.onRunestoneUsed(user, user.pos, StoneOfAugmentation.this.getClass());
					}
				}
			};
			button.agentMinControlId("selection.augment." + category + "." + augment.name());
			button.setRect(MARGIN, pos + MARGIN, BUTTON_WIDTH, BUTTON_HEIGHT);
			add(button);
			choices.add(button);
			return button.bottom();
		}

		private Enum<?> currentAugment() {
			if (target instanceof Weapon) return ((Weapon) target).augment;
			if (target instanceof Armor) return ((Armor) target).augment;
			return null;
		}

		private boolean canAugment() {
			return exists && parent != null && user != null && user == Dungeon.hero && user.isAlive()
					&& level == Dungeon.level && user.belongings.contains(target) && currentAugment() == initialAugment
					&& (anonymous || quantity() > 0 && user.belongings.contains(StoneOfAugmentation.this));
		}

		@Override
		public Button[] agentMinCliOptionButtons() {
			return choices.toArray(new Button[0]);
		}

		@Override
		public boolean agentMinCliQuestOptionCurrent(Button button) {
			return button == cancel || canAugment();
		}
	}
}
