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

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfKing;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Stylus extends Item {
	
	private static final float TIME_TO_INSCRIBE = 2;
	
	private static final String AC_INSCRIBE = "INSCRIBE";
	
	{
		image = ItemSpriteSheet.STYLUS;
		
		stackable = true;

		defaultAction = AC_INSCRIBE;

		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_INSCRIBE );
		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals(AC_INSCRIBE)) {

			curUser = hero;
			GameScene.selectItem( itemSelector );
			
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
	
	private void inscribe( Armor armor ) {

		if (!armor.cursedKnown){
			GLog.w( Messages.get(this, "identify"));
			return;
		} else if (armor.cursed || armor.hasCurseGlyph()){
			GLog.w( Messages.get(this, "cursed"));
			return;
		}
		
		detach(curUser.belongings.backpack);
		Catalog.countUse(getClass());

		GLog.w( Messages.get(this, "inscribed"));

		armor.inscribe();
		if(hero.pointsNegative(Talent.CURSEDMAN)>0){
			armor.inscribe(Armor.Glyph.randomCurse());
			armor.cursed=true;
		}
		
		curUser.sprite.operate(curUser.pos);
		curUser.sprite.centerEmitter().start(PurpleParticle.BURST, 0.05f, 10);
		Enchanting.show(curUser, armor);
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		
		curUser.spend(TIME_TO_INSCRIBE);
		curUser.busy();
	}

	private void enchant( Weapon weapon ) {

		if (!weapon.cursedKnown){
			GLog.w( Messages.get(this, "identify"));
			return;
		} else if (weapon.cursed || weapon.hasCurseEnchant()){
			GLog.w( Messages.get(this, "cursed"));
			return;
		}

		detach(curUser.belongings.backpack);
		Catalog.countUse(getClass());

		GLog.w( Messages.get(this, "inscribed"));


        if(hero.pointsNegative(Talent.CURSEDMAN)>0){
            weapon.enchant(Weapon.Enchantment.randomCurse());
            weapon.cursed=true;
        }else{
            weapon.enchant();
        }

		curUser.sprite.operate(curUser.pos);
		curUser.sprite.centerEmitter().start(PurpleParticle.BURST, 0.05f, 10);
		Enchanting.show(curUser, weapon);
		Sample.INSTANCE.play(Assets.Sounds.BURNING);

		curUser.spend(TIME_TO_INSCRIBE);
		curUser.busy();
	}
	
	@Override
    public int value() {
        return value(quantity);
    }

    public static int value(int quantity) {
		return 30 * quantity;
	}

	private final WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(Stylus.class, "prompt");
		}

		@Override
		public Class<?extends Bag> preferredBag(){
			return Belongings.Backpack.class;
		}

		@Override
		public boolean itemSelectable(Item item) {
			if(hero.hasTalent(Talent.KEBI)){
				return item instanceof Armor || item instanceof Weapon || item instanceof RingOfKing;
			}else{
				return item instanceof Armor || item instanceof RingOfKing;
			}

		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && item instanceof Armor) {
				Stylus.this.inscribe( (Armor)item );
			}else if(item != null && item instanceof Weapon) {
				Stylus.this.enchant((Weapon) item);
			}else if(item != null && item instanceof RingOfKing){
                if(hero.hasTalent(Talent.KEBI)){
                    ((RingOfKing)item).enchant(Stylus.this);
                }else{
                    if(((RingOfKing)item).glyph != null)
                        ((RingOfKing)item).glyph=Armor.Glyph.random(((RingOfKing)item).glyph.getClass());
                    else
                        ((RingOfKing)item).glyph=Armor.Glyph.random();
                    GLog.p(Messages.get(StoneOfEnchantment.class, "ring"));
                }
                detach(curUser.belongings.backpack);
                Catalog.countUse(getClass());
                curUser.sprite.operate(curUser.pos);
                curUser.sprite.centerEmitter().start(PurpleParticle.BURST, 0.05f, 10);
                Enchanting.show(curUser, item);
                Sample.INSTANCE.play(Assets.Sounds.BURNING);

                curUser.spend(TIME_TO_INSCRIBE);
                curUser.busy();
            }
		}
	};
}
