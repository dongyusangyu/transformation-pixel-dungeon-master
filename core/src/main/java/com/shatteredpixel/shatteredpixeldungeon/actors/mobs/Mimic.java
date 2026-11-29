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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MimicTooth;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MimicSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class Mimic extends Mob {
	
	private int level;
	
	{
		spriteClass = MimicSprite.class;

		properties.add(Property.DEMONIC);

		EXP = 0;
		
		//mimics are neutral when hidden
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
	}
	
	public ArrayList<Item> items;

	private boolean stealthy = false;
	
	private static final String LEVEL	= "level";
	private static final String ITEMS	= "items";
	private static final String STEALTHY= "stealthy";
	@Override
	public float speed() {
		float speed=super.speed();
		if(hero.pointsNegative(Talent.FULLPASSION)>0){
			speed*=1+0.5f*hero.pointsNegative(Talent.FULLPASSION);
		}
		return speed * AscensionChallenge.enemySpeedModifier(this);
	}
	
	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		if (items != null) bundle.put( ITEMS, items );
		bundle.put( LEVEL, level );
		bundle.put( STEALTHY, stealthy );
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		if (bundle.contains( ITEMS )) {
			items = new ArrayList<>((Collection<Item>) ((Collection<?>) bundle.getCollection(ITEMS)));
		}
		level = bundle.getInt( LEVEL );
		adjustStats(level);
		stealthy = bundle.getBoolean(STEALTHY);
		super.restoreFromBundle(bundle);
		if (state != PASSIVE && alignment == Alignment.NEUTRAL){
			alignment = Alignment.ENEMY;
		}
	}

	@Override
	public boolean add(Buff buff) {
		if (super.add(buff)) {
			if (buff.type == Buff.buffType.NEGATIVE && alignment == Alignment.NEUTRAL) {
				alignment = Alignment.ENEMY;
				stopHiding();
				if (sprite != null) sprite.idle();
			}
			return true;
		}
		return false;
	}

	@Override
	public String name() {
		if (alignment == Alignment.NEUTRAL){
			return Messages.get(Heap.class, "chest");
		} else {
			return super.name();
		}
	}

	@Override
	public String description() {
		if (alignment == Alignment.NEUTRAL){
			if (stealthy()){
				return Messages.get(Heap.class, "chest_desc");
			} else {
				return Messages.get(Heap.class, "chest_desc") + "\n\n" + Messages.get(this, "hidden_hint");
			}
		} else {
			return super.description();
		}
	}

	@Override
	protected boolean act() {
		if (alignment == Alignment.NEUTRAL && state != PASSIVE){
			alignment = Alignment.ENEMY;
			if (sprite != null) sprite.idle();
			if (Dungeon.level.heroFOV[pos]) {
				GLog.w(Messages.get(this, "reveal") );
				CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 10);
				Sample.INSTANCE.play(Assets.Sounds.MIMIC);
			}
		}
		return super.act();
	}

	@Override
	public CharSprite sprite() {
		MimicSprite sprite = (MimicSprite) super.sprite();
		if (alignment == Alignment.NEUTRAL) sprite.hideMimic(this);
		return sprite;
	}

	@Override
	public boolean interact(Char c) {
		if (alignment != Alignment.NEUTRAL || c != hero){
			return super.interact(c);
		}
		stopHiding();

		hero.busy();
		hero.sprite.operate(pos);
		if (hero.invisible <= 0
				&& hero.buff(Swiftthistle.TimeBubble.class) == null
				&& hero.buff(TimekeepersHourglass.timeFreeze.class) == null){
			return doAttack(hero);
		} else {
			sprite.idle();
			alignment = Alignment.ENEMY;
			hero.spendAndNext(1f);
			return true;
		}
	}

	@Override
	public void onAttackComplete() {
		super.onAttackComplete();
		if (alignment == Alignment.NEUTRAL){
			alignment = Alignment.ENEMY;
			Dungeon.hero.spendAndNext(1f);
			enemySeen = true;
		}
	}

	@Override
	public int defenseProc(Char enemy, int damage, DamageTag... damageTags) {
		if (state == PASSIVE){
			alignment = Alignment.ENEMY;
			stopHiding();
		}
		return super.defenseProc(enemy, damage, damageTags);
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		if (state == PASSIVE){
			alignment = Alignment.ENEMY;
			stopHiding();
		}
		super.damage(dmg, src, damageTags);
	}

	@Override
	public void die(Object cause) {
		if (state == PASSIVE){
			alignment = Alignment.ENEMY;
			stopHiding();
		}
		super.die(cause);
	}

	public void stopHiding(){
		state = HUNTING;
		if (sprite != null) sprite.idle();
		if (Actor.chars().contains(this) && Dungeon.level.heroFOV[pos]) {
			enemy = hero;
			target = hero.pos;
			GLog.w(Messages.get(this, "reveal") );
			CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 10);
			Sample.INSTANCE.play(Assets.Sounds.MIMIC);
		}
	}

	//stealthy mimics have changes to visual behaviour that make them much harder to detect
	public boolean stealthy(){
		return stealthy;
	}

	@Override
	public int damageRoll() {
		if (alignment == Alignment.NEUTRAL){
			int damage=2+2*level;
			if(hero.pointsNegative(Talent.FULLPASSION)>0){
				damage=(int)(damage*(1+0.3*hero.pointsNegative(Talent.FULLPASSION)));
			}
			return damage;
		} else {
			return Random.NormalIntRange( 1 + level, 2 + 2*level);
		}
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1 + level/2);
	}

	@Override
	public void beckon( int cell ) {
		if (alignment != Alignment.NEUTRAL) {
			super.beckon(cell);
		}
	}

	@Override
	public int attackSkill( Char target ) {
		if (target != null && alignment == Alignment.NEUTRAL && target.invisible <= 0){
			return INFINITE_ACCURACY;
		} else {
			return 6 + level;
		}
	}

	public void setLevel( int level ){
		this.level = level;
		adjustStats(level);
	}
	
	public void adjustStats( int level ) {
		HP = HT = (1 + level) * 6;
		defenseSkill = 2 + level/2;
		
		enemySeen = true;
	}
	
	@Override
	public void rollToDropLoot(){
		
		if (items != null) {
			for (Item item : items) {
				Dungeon.level.drop( item, pos ).sprite.drop();
			}
			items = null;
		}
		super.rollToDropLoot();
	}

	@Override
	public float spawningWeight() {
		return 0f;
	}

	@Override
	public boolean reset() {
		if (state != PASSIVE) state = WANDERING;
		return true;
	}

	public static Mimic spawnAt( int pos, Item... items){
		return spawnAt(pos, Mimic.class, items);
	}

	/** Installs a finalized content inventory without drawing bonus loot or changing its attributes. */
	public static Mimic fromContent(int pos, Class<? extends Mimic> type, int scalingDepth, List<Item> inventory) {
		if (inventory == null || inventory.isEmpty() || inventory.contains(null)) {
			throw new IllegalArgumentException("Missing planned mimic inventory");
		}
		Mimic mimic;
		if (type == Mimic.class) mimic = new Mimic();
		else if (type == GoldenMimic.class) mimic = new GoldenMimic();
		else if (type == CrystalMimic.class) mimic = new CrystalMimic();
		else if (type == EbonyMimic.class) mimic = new EbonyMimic();
		else if (type == TransformMimic.class) mimic = new TransformMimic();
		else throw new IllegalArgumentException("Unsupported planned mimic type");
		mimic.items = new ArrayList<>(inventory);
		mimic.setLevel(scalingDepth);
		mimic.pos = pos;
		mimic.stealthy = MimicTooth.stealthyMimics();
		return mimic;
	}

	public static Mimic spawnAt( int pos, Class mimicType, Item... items){
		return spawnAt(pos, mimicType, true, items);
	}

	public static Mimic spawnAt( int pos, boolean useDecks, Item... items){
		return spawnAt(pos, Mimic.class, useDecks, items);
	}

	public static Mimic spawnAt( int pos, Class mimicType, boolean useDecks, Item... items){
		Mimic m;
		if (mimicType == GoldenMimic.class){
			m = new GoldenMimic();
		} else if (mimicType == CrystalMimic.class) {
			m = new CrystalMimic();
		} else if (mimicType == EbonyMimic.class) {
			m = new EbonyMimic();
		}else if (mimicType == TransformMimic.class) {
			m = new TransformMimic();
		} else {
			m = new Mimic();
		}

		m.items = new ArrayList<>( Arrays.asList(items) );
		m.setLevel( Dungeon.scalingDepth() );
		m.pos = pos;

		//generate an extra reward for killing the mimic

		m.generatePrize(useDecks);

		if (MimicTooth.stealthyMimics()){
			m.stealthy = true;
		}

		return m;
	}

	public static Mimic spawnAt(int pos, Class<? extends Mimic> mimicType, boolean useDecks,
			Level generatingLevel, Item... items) {
		java.util.Random source = generatingLevel.itemGenerationRandom();
		if (source == null) return spawnAt(pos, mimicType, useDecks, items);
		Generator.State itemState = Generator.snapshot();
		Mimic mimic = spawnAt(pos, mimicType, useDecks, GenerationPlan.Context.capture(),
				MimicTooth.stealthyMimics(), Dungeon.challenges, itemState, source, items);
		Generator.restore(itemState);
		return mimic;
	}

	/** Generation-only boundary: callers own the deck and the generating floor's item source. */
	public static Mimic spawnAt(int pos, Class<? extends Mimic> mimicType, boolean useDecks,
			GenerationPlan.Context context, boolean stealthy, int challenges,
			Generator.State itemState, java.util.Random itemSource, Item... items) {
		if (context == null || (itemState == null) != (itemSource == null)) {
			throw new IllegalArgumentException("Supply a context and paired item state/source");
		}
		if (mimicType != Mimic.class && mimicType != CrystalMimic.class
				&& mimicType != EbonyMimic.class && mimicType != GoldenMimic.class) {
			throw new IllegalArgumentException("Unsupported explicit mimic type");
		}
		if (items == null || Arrays.asList(items).contains(null)) {
			throw new IllegalArgumentException("Missing mimic carrier item");
		}
		if (context.generationVersion < GenerationPlan.SEPARATE_ITEM_RANDOM_VERSION) {
			return spawnAt(pos, mimicType, useDecks, items);
		}
		if (itemState == null) {
			throw new IllegalArgumentException("Separate item generation requires an owned state/source");
		}
		Mimic mimic = mimicType == CrystalMimic.class ? new CrystalMimic()
				: mimicType == EbonyMimic.class ? new EbonyMimic()
				: mimicType == GoldenMimic.class ? new GoldenMimic() : new Mimic();
		mimic.items = new ArrayList<>(Arrays.asList(items));
		mimic.setLevel(context.scalingDepth);
		mimic.pos = pos;
		java.util.Random rewardSource = mimicType == CrystalMimic.class
				? itemSource : Random.seeded(itemSource.nextLong());
		mimic.generatePrize(useDecks, context, stealthy, challenges, itemState, rewardSource);
		mimic.stealthy = stealthy;
		return mimic;
	}

	protected void generatePrize(boolean useDecks, GenerationPlan.Context context, boolean stealthy,
			int challenges, Generator.State itemState, java.util.Random itemSource) {
		for (GenerationPlan.Drop drop : GenerationPlan.mimicRewards(getClass(), context,
				useDecks, stealthy, challenges, itemState, itemSource)) {
			items.add(drop.create());
		}
	}

	protected void generatePrize( boolean useDecks ){
		if (Dungeon.generationVersion >= GenerationPlan.SHARED_RULES_VERSION) {
			for (GenerationPlan.Drop drop : GenerationPlan.mimicRewards(getClass(), GenerationPlan.Context.capture(),
					useDecks, MimicTooth.stealthyMimics(), Dungeon.challenges, null, null)) {
				items.add(drop.create());
			}
			return;
		}
		Item reward = null;
		do {
			switch (Random.Int(5)) {
				case 0:
					reward = new Gold().random();
					break;
				case 1:
					reward = Generator.randomMissile(!useDecks);
					break;
				case 2:
					reward = Generator.randomArmor();
					break;
				case 3:
					reward = Generator.randomWeapon(!useDecks);
					break;
				case 4:
					reward = useDecks ? Generator.random(Generator.Category.RING) : Generator.randomUsingDefaults(Generator.Category.RING);
					break;
			}
		} while (reward == null || Challenges.isItemBlocked(reward));
		items.add(reward);

		if (MimicTooth.stealthyMimics()){
			//add an extra random item if player has a mimic tooth
			items.add(Generator.randomUsingDefaults());
		}
	}

}
