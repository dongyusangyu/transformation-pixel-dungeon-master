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

package com.shatteredpixel.shatteredpixeldungeon.plants;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Plant implements Bundlable {
	
	public int image;
	public int pos;

	protected Class<? extends Plant.Seed> seedClass;
	private Item generationSeed;

	public final List<Item.GenerationSource> generationSources() {
		return generationSeed == null ? Collections.emptyList() : generationSeed.generationSources();
	}

	public void trigger(){

		Char ch = Actor.findChar(pos);

		if (ch instanceof Hero){
			((Hero) ch).interrupt();
		}

		if (Dungeon.level.heroFOV[pos] && Dungeon.hero.hasTalent(Talent.NATURES_AID)){
			// 3/5 turns based on talent points spent
			Barkskin.conditionallyAppend(Dungeon.hero, 2, 1 + 2*(Dungeon.hero.pointsInTalent(Talent.NATURES_AID)));
		}

		wither();
		activate( ch );
		Bestiary.setSeen(getClass());
		Bestiary.countEncounter(getClass());
	}
	
	public abstract void activate( Char ch );
	
	public void wither() {
		Dungeon.level.uproot( pos );

		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get( pos ).burst( LeafParticle.GENERAL, 6 );
		}

		float seedChance = 0f;
		for (Char c : Actor.chars()){
			if (c instanceof WandOfRegrowth.Lotus){
				WandOfRegrowth.Lotus l = (WandOfRegrowth.Lotus) c;
				if (l.inRange(pos)){
					seedChance = Math.max(seedChance, l.seedPreservation());
				}
			}
		}
		if(Dungeon.hero.pointsInTalent(Talent.SEED_RECYCLING)>Random.Int(5)){
			if (seedClass != null && seedClass != Rotberry.Seed.class) {
				Dungeon.level.drop(Reflection.newInstance(seedClass), pos).sprite.drop();
			}
		}

		if (Random.Float() < seedChance){
			if (seedClass != null && seedClass != Rotberry.Seed.class) {
				Dungeon.level.drop(Reflection.newInstance(seedClass), pos).sprite.drop();
			}
		}
		
	}
	
	private static final String POS	= "pos";
	private static final String GENERATION_SEED = "generation_seed";

	@Override
	public void restoreFromBundle( Bundle bundle ) {
		pos = bundle.getInt( POS );
		generationSeed = bundle.contains(GENERATION_SEED) ? (Item) bundle.get(GENERATION_SEED) : null;
	}

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( POS, pos );
		if (generationSeed != null) bundle.put(GENERATION_SEED, generationSeed);
	}

	public String name(){
		return Messages.get(this, "name");
	}

	public String desc() {
		String desc = Messages.get(this, "desc");
		if (Dungeon.hero != null && Dungeon.hero.subClass.is(HeroSubClass.WARDEN)){
			desc += "\n\n" + Messages.get(this, "warden_desc");
		}
		return desc;
	}
	
	public static class Seed extends Item {

		public static final String AC_PLANT	= "PLANT";
		//史莱姆
		public static final String AC_PLANT_IN_BODY	= "PLANT_IN_BODY";
		public static final String AC_EAT	= "eat";
		
		private static final float TIME_TO_PLANT = 1f;
		private static final float TIME_TO_PLANT_IN_BODY = 1f;
		
		{
			stackable = true;
			defaultAction = AC_THROW;
		}
		
		protected Class<? extends Plant> plantClass;
		
		@Override
		public ArrayList<String> actions( Hero hero ) {
			ArrayList<String> actions = super.actions( hero );
			actions.add( AC_PLANT );
			//史莱姆
			if(hero.heroClass == HeroClass.SLIMEGIRL){
				actions.add( AC_PLANT_IN_BODY );
			}
			if(hero.heroClass !=HeroClass.SLIMEGIRL && hero.hasTalent(Talent.SLIME_GREENHOUSE)){
				actions.add( AC_EAT );
			}
			return actions;
		}
		
		@Override
		protected void onThrow( int cell ) {
			if (Dungeon.level.map[cell] == Terrain.ALCHEMY
					|| Dungeon.level.pit[cell]
					|| Dungeon.level.traps.get(cell) != null
					|| Dungeon.isChallenged(Challenges.NO_HERBALISM)) {
				super.onThrow( cell );
			} else {
				Catalog.countUse(getClass());
				Dungeon.level.plant( this, cell );
				if (Dungeon.hero.subClass.is(HeroSubClass.WARDEN)) {
					for (int i : PathFinder.NEIGHBOURS8) {
						int c = Dungeon.level.map[cell + i];
						if ( c == Terrain.EMPTY || c == Terrain.EMPTY_DECO
								|| c == Terrain.EMBERS || c == Terrain.GRASS){
							Level.set(cell + i, Terrain.FURROWED_GRASS);
							GameScene.updateMap(cell + i);
							CellEmitter.get( cell + i ).burst( LeafParticle.LEVEL_SPECIFIC, 4 );
						}
					}
				}
			}
		}
		
		@Override
		public void execute( Hero hero, String action ) {

			super.execute (hero, action );

			if (action.equals( AC_PLANT )) {

				hero.busy();
				((Seed)detach( hero.belongings.backpack )).onThrow( hero.pos );
				hero.spend( TIME_TO_PLANT );

				hero.sprite.operate( hero.pos );
				
			}else if (action.equals( AC_PLANT_IN_BODY )) {//史莱姆

				hero.busy();
				detach( hero.belongings.backpack );

				if(!hero.hasTalent(Talent.SLIME_GREENHOUSE)){
					if(Dungeon.isChallenged(Challenges.NO_HERBALISM)){
						hero.spend( TIME_TO_PLANT_IN_BODY*20 );
					}else{
						hero.spend( TIME_TO_PLANT_IN_BODY );
					}

				}else{
					if(Dungeon.isChallenged(Challenges.NO_HERBALISM)){
						hero.spend( TIME_TO_PLANT_IN_BODY*15 );
					}
				}
				if(hero.pointsInTalent(Talent.SLIME_GREENHOUSE) == 2){
					Buff.affect(hero, Hunger.class).satisfy(30);

				}

				//不知道什么原因但是成功达到效果
				Plant plant = this.couch( hero.pos, null );
				plant.activate(hero);
				//Reflection.newInstance(plantClass).activate(hero);

				hero.sprite.operate(hero.pos);
			}else if(action.equals( AC_EAT)){
				detach( hero.belongings.backpack );
				Buff.affect(hero, Hunger.class).satisfy(30);
				if(Dungeon.isChallenged(Challenges.NO_HERBALISM) && hero.pointsInTalent(Talent.SLIME_GREENHOUSE) ==2 ){
					hero.spend( TIME_TO_PLANT_IN_BODY*20 );
				}else{
					hero.spend( TIME_TO_PLANT_IN_BODY );
				}
				hero.busy();
				if(hero.pointsInTalent(Talent.SLIME_GREENHOUSE) ==2 ){
					//不知道什么原因但是成功达到效果
					Plant plant = this.couch( hero.pos, null );
					plant.activate(hero);
				}
				hero.sprite.operate( hero.pos );
				SpellSprite.show( hero, SpellSprite.FOOD );
				Sample.INSTANCE.play( Assets.Sounds.EAT );

			}
		}
		
		public Plant couch( int pos, Level level ) {
			if (level != null && level.heroFOV != null && level.heroFOV[pos]) {
				Sample.INSTANCE.play(Assets.Sounds.PLANT);
			}
			Plant plant = Reflection.newInstance(plantClass);
			plant.pos = pos;
			if (!generationSources().isEmpty()) {
				// Reuse Item's source codec without copying gameplay state or quickslot assignments.
				Bundle stored = new Bundle();
				super.storeInBundle(stored);
				Bundle sources = new Bundle();
				sources.put("quantity", stored.getInt("quantity"));
				sources.put("generation_sources", stored.getStringArray("generation_sources"));
				sources.put("generation_source_first", stored.getIntArray("generation_source_first"));
				sources.put("generation_source_quantity", stored.getIntArray("generation_source_quantity"));
				plant.generationSeed = Reflection.newInstance(getClass());
				plant.generationSeed.restoreFromBundle(sources);
			}
			return plant;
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

		@Override
		public int energyVal() {
			return 2 * quantity;
		}

		@Override
		public String desc() {
			String desc = Messages.get(plantClass, "desc");
			if (Dungeon.hero != null && Dungeon.hero.subClass.is(HeroSubClass.WARDEN)){
				desc += "\n\n" + Messages.get(plantClass, "warden_desc");
			}
			return desc;
		}

		@Override
		public String info() {
			return Messages.get( Seed.class, "info", super.info() );
		}
		
		public static class PlaceHolder extends Seed {
			
			{
				image = ItemSpriteSheet.SEED_HOLDER;
			}
			
			@Override
			public boolean isSimilar(Item item) {
				return item instanceof Plant.Seed;
			}
			
			@Override
			public String info() {
				return "";
			}
		}
	}
}
