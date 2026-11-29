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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnchantmentChoice;

public class StoneOfEnchantment extends InventoryStone {
	
	{
		preferredBag = Belongings.Backpack.class;
		image = ItemSpriteSheet.STONE_ENCHANT;

		unique = true;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return ScrollOfEnchantment.enchantable(item);
	}
	
	@Override
	protected void onItemSelected(Item item) {
		if (!anonymous) {
			curItem.detach(curUser.belongings.backpack);
			Catalog.countUse(getClass());
			Talent.onRunestoneUsed(curUser, curUser.pos, getClass());
		}

		if (item instanceof Weapon) {
			if(hero.hasTalent(Talent.STR_RUNE)){
                final Weapon.Enchantment enchants[] = new Weapon.Enchantment[3];
                Class<? extends Weapon.Enchantment> existing = ((Weapon) item).enchantment != null ? ((Weapon) item).enchantment.getClass() : null;
                enchants[1] = Weapon.Enchantment.randomCommon( existing );
                enchants[2] = Weapon.Enchantment.randomUncommon( existing );
                enchants[0] = Weapon.Enchantment.random( existing, enchants[1].getClass(), enchants[2].getClass());

				GameScene.show(WndEnchantmentChoice.weapon(curUser, item, null, enchants, ((Weapon) item)::enchant));
			} else {
				((Weapon)item).enchant();
                curUser.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.1f, 5 );
                GLog.p(Messages.get(this, "weapon"));
                Enchanting.show( curUser, item );
			}
		}else if(item instanceof RingOfKing){
            ((RingOfKing) item).enchant(this);
        } else {
            if(hero.hasTalent(Talent.STR_RUNE)){
                final Armor.Glyph glyphs[] = new Armor.Glyph[3];
                Class<? extends Armor.Glyph> existing = ((Armor) item).glyph != null ? ((Armor) item).glyph.getClass() : null;
                glyphs[1] = Armor.Glyph.randomCommon( existing );
                glyphs[2] = Armor.Glyph.randomUncommon( existing );
                glyphs[0] = Armor.Glyph.random( existing, glyphs[1].getClass(), glyphs[2].getClass());
                GameScene.show(WndEnchantmentChoice.glyph(curUser, item, null, glyphs, ((Armor) item)::inscribe));
            } else {
                ((Armor)item).inscribe();
                curUser.sprite.emitter().start( Speck.factory( Speck.LIGHT ), 0.1f, 5 );
                Enchanting.show( curUser, item );
                GLog.p(Messages.get(this, "armor"));
            }
			
		}


		if(hero.pointsNegative(Talent.CURSEDMAN)>0){
			if (item instanceof Weapon) {
				Weapon w = (Weapon) item;
				w.enchant(Weapon.Enchantment.randomCurse());
			} else if (item instanceof Armor){
				Armor a = (Armor) item;
				a.inscribe(Armor.Glyph.randomCurse());
			}
			item.cursed=true;

		}
		
		useAnimation();
		
	}
	
	@Override
	public int value() {
		return 30 * quantity;
	}

	@Override
	public int energyVal() {
		return 5 * quantity;
	}

}
