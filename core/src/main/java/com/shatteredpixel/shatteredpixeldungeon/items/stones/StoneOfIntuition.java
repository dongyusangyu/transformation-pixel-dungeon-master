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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.effects.Identification;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class StoneOfIntuition extends InventoryStone {
	
	{
		image = ItemSpriteSheet.STONE_INTUITION;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		if (item instanceof Ring){
			return !((Ring) item).isKnown();
		} else if (item instanceof Potion){
			return !((Potion) item).isKnown();
		} else if (item instanceof Scroll){
			return !((Scroll) item).isKnown();
		} else if (item instanceof Wand && Dungeon.hero != null && Dungeon.hero.randomMode){
			return !((Wand) item).isKnown();
		}
		return false;
	}
	
	@Override
	protected void onItemSelected(Item item) {

		GameScene.show( new WndGuess(item));

		
	}

	@Override
	public String desc() {
		String text = super.desc();
		if (Dungeon.hero != null){
			if (Dungeon.hero.buff(IntuitionUseTracker.class) == null){
				text += "\n\n" + Messages.get(this, "break_info");
			} else {
				text += "\n\n" + Messages.get(this, "break_warn");
			}
		}
		return text;
	}

	public static class IntuitionUseTracker extends Buff {{ revivePersists = true; }};
	
	public class WndGuess extends Window implements AgentMinQuestOptions {
		
		private static final int WIDTH = 120;
		private static final int BTN_SIZE = 20;
		private final Hero user = curUser;
		private final Level level = Dungeon.level;
		private final Item target;
		private final ArrayList<Class<? extends Item>> choices = new ArrayList<>();
		private final ArrayList<Button> candidateButtons = new ArrayList<>();
		private final RedButton confirm;
		private Class<? extends Item> previewedGuess;
		
		public WndGuess(final Item item){
			target = item;
			
			IconTitle titlebar = new IconTitle();
			titlebar.icon( new ItemSprite(item) );
			titlebar.label( Messages.titleCase(item.name()) );
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );
			
			RenderedTextBlock text = PixelScene.renderTextBlock(6);
			text.text( Messages.get(this, "text") );
			text.setPos(0, titlebar.bottom()+2);
			text.maxWidth( WIDTH );
			add(text);
			
			confirm = new RedButton(""){
				@Override
				protected void onClick() {
					submitGuess(previewedGuess);
				}
			};
			confirm.visible = false;
			confirm.icon( new ItemSprite(item) );
			confirm.enable(false);
			confirm.agentMinControlId("selection.intuition.confirm");
			add(confirm);
			
			final ArrayList<Class<?extends Item>> unIDed = new ArrayList<>();
			if (item.isIdentified()){
				hide();
				return;
			} else if (item instanceof Potion){
				if (item instanceof ExoticPotion) {
					for (Class<?extends Item> i : Potion.getUnknown()){
						unIDed.add(ExoticPotion.regToExo.get(i));
					}
				} else {
					unIDed.addAll(Potion.getUnknown());
				}
			} else if (item instanceof Scroll){
				if (item instanceof ExoticScroll) {
					for (Class<?extends Item> i : Scroll.getUnknown()){
						unIDed.add(ExoticScroll.regToExo.get(i));
					}
				} else {
					unIDed.addAll(Scroll.getUnknown());
				}
			} else if (item instanceof Ring) {
				unIDed.addAll(Ring.getUnknown());
			} else if (item instanceof Wand && Dungeon.hero != null && Dungeon.hero.randomMode) {
				unIDed.addAll(Wand.getUnknown());
			} else {
				hide();
				return;
			}
			
			unIDed.removeIf(type -> type == null);
			int maxPerRow = WIDTH / BTN_SIZE;
			int rows = unIDed.size() <= 5 ? 1 : Math.max(2, (unIDed.size() + maxPerRow - 1) / maxPerRow);
			int perRow = (unIDed.size() + rows - 1) / rows;
			float top = text.bottom() + 5 + (rows == 1 ? BTN_SIZE / 2f : 0);
			confirm.setRect(0, Math.max(80, top + rows * BTN_SIZE + 2), WIDTH, 20);
			
			for (final Class<?extends Item> i : unIDed){
				int index = choices.size();
				String label = Messages.titleCase(Messages.get(i, "name"));
				IconButton btn = new IconButton(){
					@Override
					public String agentMinControlText() {
						return label;
					}

					@Override
					protected void onClick() {
						if (!canGuess() || !candidateUnknown(i)) return;
						previewedGuess = i;
						confirm.visible = true;
						confirm.text(label);
						confirm.enable(true);
					}
				};
				btn.agentMinControlId("selection.intuition.candidate." + index);
				choices.add(i);
				candidateButtons.add(btn);
				Image im = new Image(Assets.Sprites.ITEM_ICONS);
				if (item instanceof Wand && Dungeon.hero != null && Dungeon.hero.randomMode) {
					im.frame(ItemSpriteSheet.Icons.film.get(Wand.randomModeIconForClass(i)));
				} else {
					im.frame(ItemSpriteSheet.Icons.film.get(Reflection.newInstance(i).icon));
				}
				im.scale.set(2f);
				btn.icon(im);
				int row = index / perRow;
				int count = Math.min(perRow, unIDed.size() - row * perRow);
				float left = (WIDTH - count * BTN_SIZE) / 2f;
				btn.setRect(left + (index % perRow) * BTN_SIZE, top + row * BTN_SIZE, BTN_SIZE, BTN_SIZE);
				add(btn);
			}
			
			resize(WIDTH, (int) Math.ceil(confirm.bottom()));
			
		}

		public int agentMinOptionCount() {
			return choices.size();
		}

		public boolean agentMinSelectOption(int index) {
			return index >= 0 && index < choices.size() && submitGuess(choices.get(index));
		}

		@Override
		public Button[] agentMinCliOptionButtons() {
			Button[] buttons = candidateButtons.toArray(new Button[candidateButtons.size() + (confirm.visible ? 1 : 0)]);
			if (confirm.visible) buttons[buttons.length - 1] = confirm;
			return buttons;
		}

		@Override
		public boolean agentMinCliQuestOptionCurrent(Button button) {
			int candidate = candidateButtons.indexOf(button);
			return canGuess() && (button == confirm ? candidateUnknown(previewedGuess)
					: candidate >= 0 && candidateUnknown(choices.get(candidate)));
		}

		private boolean canGuess() {
			return exists && parent != null && user != null && user == Dungeon.hero && user.isAlive()
					&& level == Dungeon.level && user.belongings.contains(target) && usableOnItem(target)
					&& (anonymous || quantity() > 0 && user.belongings.contains(StoneOfIntuition.this));
		}

		private boolean candidateUnknown(Class<? extends Item> type) {
			if (type == null) return false;
			if (target instanceof ExoticPotion) return !Potion.getKnown().contains(ExoticPotion.exoToReg.get(type));
			if (target instanceof ExoticScroll) return !Scroll.getKnown().contains(ExoticScroll.exoToReg.get(type));
			if (target instanceof Potion) return !Potion.getKnown().contains(type);
			if (target instanceof Scroll) return !Scroll.getKnown().contains(type);
			if (target instanceof Ring) return !Ring.getKnown().contains(type);
			return target instanceof Wand && !Wand.isKnown(type.asSubclass(Wand.class));
		}

		private boolean submitGuess(Class<? extends Item> guess) {
			if (!canGuess() || !candidateUnknown(guess)) return false;
			useAnimation(user);
			if (target.getClass() == guess){
				if (target instanceof Ring){
					((Ring) target).setKnown();
					Item.updateQuickslot();
				} else if (target instanceof Wand && user.randomMode){
					Wand.setKnown(target.getClass().asSubclass(Wand.class));
					Item.updateQuickslot();
				} else {
					target.identify();
				}
				GLog.p( Messages.get(WndGuess.class, "correct") );
				user.sprite.parent.add( new Identification( user.sprite.center().offset( 0, -16 ) ) );

				if(user.hasTalent(Talent.FLASH_GENIUS)){
					int cnt = 0;
					for (Mob mob : level.mobs.toArray( new Mob[0] )) {
						Buff.affect(mob, Blindness.class,user.pointsInTalent(Talent.FLASH_GENIUS));
						Buff.affect(mob, Vertigo.class,user.pointsInTalent(Talent.FLASH_GENIUS));
						cnt++;
					}
					if(cnt>0){
						GameScene.flash(0x80FFFFFF);
						Sample.INSTANCE.play( Assets.Sounds.BLAST );
					}
				}

			} else {
				GLog.w( Messages.get(WndGuess.class, "incorrect") );
			}
			if (!anonymous) {
				Catalog.countUse(StoneOfIntuition.class);
				IntuitionUseTracker tracker = user.buff(IntuitionUseTracker.class);
				if (tracker == null) {
					Buff.affect(user, IntuitionUseTracker.class);
				} else {
					StoneOfIntuition.this.detach(user.belongings.backpack);
					tracker.detach();
				}
				Talent.onRunestoneUsed(user, user.pos, StoneOfIntuition.class);
			}
			hide();
			return true;
		}

	}
}
