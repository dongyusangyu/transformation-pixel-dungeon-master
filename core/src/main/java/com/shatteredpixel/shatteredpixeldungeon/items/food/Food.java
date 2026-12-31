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

package com.shatteredpixel.shatteredpixeldungeon.items.food;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroDisguise;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MostDegrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinDatasetRecorder;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HornOfPlenty;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class Food extends Item {

	public static final float TIME_TO_EAT	= 3f;
	
	public static final String AC_EAT	= "EAT";
	
	public float energy = Hunger.HUNGRY;
	
	{
		stackable = true;
		image = ItemSpriteSheet.RATION;

		defaultAction = AC_EAT;

		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.add( AC_EAT );
		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {

		super.execute( hero, action );

		if (action.equals( AC_EAT )) {
			AgentMinDatasetRecorder.onFoodEaten(this);
			AgentMinRewardTracker.onFoodEaten(hero);
			
			detach( hero.belongings.backpack );
			Catalog.countUse(getClass());
			
			satisfy(hero);
			GLog.i( Messages.get(this, "eat_msg") );
			
			hero.sprite.operate( hero.pos );
			hero.busy();
			SpellSprite.show( hero, SpellSprite.FOOD );
			eatSFX();
			
			spendEatingTime(hero);
			if (Dungeon.level != null) {
				Dungeon.level.onHeroConsumableUsed(hero, this);
			}

			Talent.onFoodEaten(hero, energy, this);
			
			Statistics.foodEaten++;
			Badges.validateFoodEaten();
			//Buff.affect(hero, HeroDisguise.class,10);
			//Buff.affect(hero, Awareness.class,10);
		}
	}

	protected void eatSFX(){
		Sample.INSTANCE.play( Assets.Sounds.EAT );
	}

	protected void spendEatingTime(Hero hero) {
		hero.spend(eatingTime());
	}

	protected float eatingTime() {
		return hero.hasTalent(Talent.EATEN_SLOWLY) ? 13 : eatingTime(hero, TIME_TO_EAT);
	}

	// The horn and one-turn snacks share the fast meal talents, but not EATEN_SLOWLY.
	public static float eatingTime(Hero hero, float baseTime) {
		int overMeal = hero.pointsInTalent(Talent.OVER_MEAL);
		if (overMeal > 0) return Math.max(0, baseTime - 2 - overMeal * 0.5f);
		if (hero.hasTalent(Talent.IRON_STOMACH, Talent.ENERGIZING_MEAL, Talent.MYSTICAL_MEAL,
				Talent.INVIGORATING_MEAL, Talent.FOCUSED_MEAL, Talent.BLESS_MEAL,
				Talent.ENLIGHTENING_MEAL, Talent.YUNYING_MEAL, Talent.WHISPERING_MEAL,
				Talent.ICE_MEAL, Talent.ROYAL_MEAL, Talent.TOUGH_MEAL)) {
			return Math.max(0, baseTime - 2);
		}
		return baseTime;
	}
	
	protected void satisfy( Hero hero ){
		float foodVal = energy;

		if(hero.hasTalent(Talent.VEGETARIANISM)){
			foodVal*=0.7f;
		}
		if(hero.hasTalent(Talent.EATEN_SLOWLY)){
			foodVal*=1+0.3*hero.pointsInTalent(Talent.EATEN_SLOWLY);
		}
		if(hero.pointsInTalent(Talent.AID_STOMACH)==2 && this instanceof MysteryMeat){
			foodVal*=4/3f;
		}

		Artifact.ArtifactBuff buff = hero.buff( HornOfPlenty.hornRecharge.class );
		if (buff != null && buff.isCursed()){
			foodVal *= 0.67f;
			GLog.n( Messages.get(Hunger.class, "cursedhorn") );
		}

        if (Dungeon.isChallenged(Challenges.NO_FOOD)){
            foodVal /= 3f;
        }

		Buff.affect(hero, Hunger.class).satisfy(foodVal);
	}
	
	@Override
	public boolean isUpgradable() {
		return false;
	}
	
	@Override
	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public int value() {
		return 10 * quantity;
	}
}
