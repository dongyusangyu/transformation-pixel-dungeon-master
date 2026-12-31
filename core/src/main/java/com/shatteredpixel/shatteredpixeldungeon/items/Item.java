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

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MostDegrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinDatasetRecorder;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.TowerPotionRules;
import com.shatteredpixel.shatteredpixeldungeon.items.treasures.Treasures;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.TwoHandedGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ForceCube;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Item implements Bundlable {

	protected static final String TXT_TO_STRING_LVL		= "%s %+d";
	protected static final String TXT_TO_STRING_X		= "%s x%d";
	
	protected static final float TIME_TO_THROW		= 1.0f;
	protected static final float TIME_TO_PICK_UP	= 1.0f;
	protected static final float TIME_TO_DROP		= 1.0f;
	
	public static final String AC_DROP		= "DROP";
	public static final String AC_THROW		= "THROW";
	public static final String AC_INSPECT	= "INSPECT";
	
	protected String defaultAction;
	public boolean usesTargeting;

	//TODO should these be private and accessed through methods?
	public int image = 0;
	public int icon = -1; //used as an identifier for items with randomized images
	
	public boolean stackable = false;
	protected int quantity = 1;
	public boolean dropsDownHeap = false;

	private long extractionRaidId = 0L;
	private long whaleOwner;
	private int whaleAssetId;
	private List<GenerationSource> generationSources = Collections.emptyList();

	/** Immutable generated-unit ranges; merging stacks does not merge their origins. */
	public static final class GenerationSource {
		public final String id;
		public final int first, quantity;

		GenerationSource(String id, int first, int quantity) {
			this.id = id;
			this.first = first;
			this.quantity = quantity;
		}
	}

	final void setGenerationSource(String id) {
		generationSources = quantity > 0 ? Collections.singletonList(new GenerationSource(id, 0, quantity))
				: Collections.emptyList();
	}

	public final List<GenerationSource> generationSources() {
		return sourceSlice(0, quantity);
	}

	private List<GenerationSource> sourceSlice(int first, int count) {
		if (generationSources.isEmpty() || count <= 0) return Collections.emptyList();
		ArrayList<GenerationSource> result = new ArrayList<>();
		long end = (long) first + count;
		long position = 0;
		for (GenerationSource source : generationSources) {
			long from = Math.max(first, position), to = Math.min(end, position + source.quantity);
			if (from < to) result.add(new GenerationSource(source.id,
					source.first + (int) (from - position), (int) (to - from)));
			position += source.quantity;
			if (position >= end) break;
		}
		return Collections.unmodifiableList(result);
	}
	
	private int level = 0;
	public int upgradeScrollUses = 0;

	public boolean levelKnown = false;
	
	public boolean cursed;
	public boolean cursedKnown;
	
	// Unique items persist through revival
	public boolean unique = false;

	// These items are preserved even if the hero's inventory is lost via unblessed ankh
	// this is largely set by the resurrection window, items can override this to always be kept
	public boolean keptThoughLostInvent = false;

	// whether an item can be included in heroes remains
	public boolean bones = false;

	public int customNoteID = -1;

	public boolean canNoteOnGround() {
		return false;
	}

	public static final Comparator<Item> itemComparator = new Comparator<Item>() {
		@Override
		public int compare( Item lhs, Item rhs ) {
			return Generator.Category.order( lhs ) - Generator.Category.order( rhs );
		}
	};
	
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = new ArrayList<>();
		actions.add( AC_DROP );
		actions.add( AC_THROW );
		if (Talent.canRavensEyeInspect(hero, this)){
			actions.add( AC_INSPECT );
		}
		return actions;
	}

	public String actionName(String action, Hero hero){
		if (action.equals(AC_INSPECT)){
			return Messages.get(this, "ac_inspect");
		}
		return Messages.get(this, "ac_" + action);
	}

	public final boolean doPickUp( Hero hero ) {
		return doPickUp( hero, hero.pos );
	}

	public boolean doPickUp(Hero hero, int pos) {
		if (hero != null && hero.belongings != null) {
			int accepted = TowerPotionRules.pickupAmount(this, hero.belongings.backpack);
			if (accepted > 0 && accepted < quantity()) {
				Item part = split(accepted);
				if (part != null) {
					if (part.doPickUp(hero, pos)) {
						Dungeon.level.drop(this, pos);
						return true;
					}
					quantity(quantity() + accepted);
					return false;
				}
			}
		}
		if (hero!=null && hero.belongings!=null && collect( hero.belongings.backpack )) {
			finishPickup(hero, pos);
			return true;
			
		} else {
			AgentMinRewardTracker.onPickupFailed(this, pos);
			return false;
		}
	}

	protected void finishPickup(Hero hero, int pos) {
		GameScene.pickUp( this, pos );
		if(hero.pointsNegative(Talent.ENDLESS_MALICE)>0 && Random.Int(10)<2+hero.pointsNegative(Talent.ENDLESS_MALICE)){
			hero.damage((int)(hero.HT*hero.pointsNegative(Talent.ENDLESS_MALICE)*0.05), Talent.ENDLESS_MALICE, DamageTag.PHYSICAL, DamageTag.ENDLESS_MALICE);
			if (!hero.isAlive()) {
				Dungeon.fail( Talent.ENDLESS_MALICE );
				GLog.n( Messages.get(Talent.ENDLESS_MALICE, Talent.ENDLESS_MALICE.name()+".kill") );
			}
		}

		Sample.INSTANCE.play( Assets.Sounds.ITEM );
		AgentMinRewardTracker.onPickup(this, pos);
		hero.spendAndNext( pickupDelay() );
	}

	
	public void doDrop( Hero hero ) {
		hero.spendAndNext(TIME_TO_DROP);
		int pos = hero.pos;
		AgentMinRewardTracker.onDrop(this, pos);
		Dungeon.level.drop(detachAll(hero.belongings.backpack), pos).sprite.drop(pos);
	}

	//resets an item's properties, to ensure consistency between runs
	public void reset(){
		keptThoughLostInvent = false;
	}

	public boolean keptThroughLostInventory(){
		return keptThoughLostInvent;
	}

	public void doThrow( Hero hero ) {
		GameScene.selectCell(thrower);
	}
	
	public void execute( Hero hero, String action ) {
		if (WarCommander.protects(hero)) return;

		GameScene.cancel();
		curUser = hero;
		curItem = this;
		
		if (action.equals( AC_DROP )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doDrop(hero);
			}
			
		} else if (action.equals( AC_THROW )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				doThrow(hero);
			}
			
		} else if (action.equals( AC_INSPECT )) {
			
			if (hero.belongings.backpack.contains(this) || isEquipped(hero)) {
				Talent.doRavensEyeInspect(hero, this);
			}
			
		}
	}

	//can be overridden if default action is variable
	public String defaultAction(){
		return defaultAction;
	}
	
	public void execute( Hero hero ) {
		String action = defaultAction();
		if (action != null) {
			execute(hero, defaultAction());
		}
	}
	
	protected void onThrow( int cell ) {
		onThrow( this, cell );
	}

	/** Runs the ordinary landing animation and throw-related effects for a replacement item. */
	protected void onThrow( Item thrownItem, int cell ) {
		Heap heap = Dungeon.level.drop( thrownItem, cell );
		if (!heap.isEmpty() && heap.sprite != null) {
			heap.sprite.drop( cell );
		}
		if(!(this instanceof Weapon) && hero.hasTalent(Talent.FEINT) && curUser==hero && hero.buff(Talent.FeintCooldown.class)==null){
			for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
				if (mob.alignment != Char.Alignment.ALLY && Dungeon.level.heroFOV[mob.pos]) {
					if (mob.state != mob.PASSIVE) {
						mob.state = mob.WANDERING;
					}
					mob.beckon( cell );
				}
			}
			Buff.affect(hero,Talent.FeintCooldown.class,25-hero.pointsInTalent(Talent.FEINT)*5);
		}
	}
	
	//takes two items and merges them (if possible)
	public Item merge( Item other ){
		if (hasSameStackOrigins(other) && isSimilar( other )){
			List<GenerationSource> sources = generationSources();
			List<GenerationSource> incoming = other.generationSources();
			generationSources = sources;
			if (!incoming.isEmpty()) {
				ArrayList<GenerationSource> combined = new ArrayList<>(sources);
				combined.addAll(incoming);
				generationSources = Collections.unmodifiableList(combined);
			}
			quantity += other.quantity;
			other.quantity = 0;
			other.generationSources = Collections.emptyList();
		}
		return this;
	}

	protected void onCollectedByMerge(Item destination, int sourceQuantityBefore,
			int destinationQuantityBefore) {
	}
	
	public boolean collect( Bag container ) {

		if (quantity <= 0){
			return true;
		}

		ArrayList<Item> items = container.items;

		if (items.contains( this )) {
			return true;
		}
		if (!TowerPotionRules.canCollect(this, container)) {
			return false;
		}

		Bag fallback = null;
		for (Item item:items) {
			if (item instanceof Bag) {
				Bag bag = (Bag) item;
				if (bag.isFallbackStorage()) {
					fallback = bag;
				} else if (bag.canHold(this) && collect(bag)) {
					return true;
				}
			}
		}

		if (!container.canHold(this)){
			return fallback != null && fallback.canHold(this) && collect(fallback);
		}
		
		if (stackable) {
			for (Item item:items) {
				if (hasSameStackOrigins(item) && isSimilar( item )) {
					int sourceQuantityBefore = quantity;
					int destinationQuantityBefore = item.quantity;
					item.merge( this );
					onCollectedByMerge(item, sourceQuantityBefore, destinationQuantityBefore);
					item.updateQuickslot();
					if (hero != null && hero.isAlive()) {
						Badges.validateItemLevelAquired( this );
						Talent.onItemCollected(hero, item);
						if (isIdentified()) {
							Catalog.setSeen(getClass());
							Statistics.itemTypesDiscovered.add(getClass());
						}
					}
					if (TippedDart.lostDarts > 0){
						Dart d = new Dart();
						d.quantity(TippedDart.lostDarts);
						TippedDart.lostDarts = 0;
					if (!d.collect(container)){
						if (container.isLoading()) {
							// Rankings restore a hero before assigning it to Dungeon.hero.
							container.items.add(d);
						} else {
							//have to handle this in an actor as we can't manipulate the heap during pickup
							Actor.add(new Actor() {
								{ actPriority = VFX_PRIO; }
								@Override
								protected boolean act() {
									Dungeon.level.drop(d, hero.pos).sprite.drop();
									Actor.remove(this);
									return true;
								}
							});
						}
					}
					}
					return true;
				}
			}
		}

		if (hero != null && hero.isAlive()) {
			Badges.validateItemLevelAquired( this );
			Talent.onItemCollected( hero, this );
			if (isIdentified()){
				Catalog.setSeen(getClass());
				Statistics.itemTypesDiscovered.add(getClass());
			}
			if (this instanceof Treasures) {
				Catalog.countUse(getClass());
			}
		}

		items.add( this );
		Dungeon.quickslot.replacePlaceholder(this);
		Collections.sort( items, itemComparator );
		updateQuickslot();
		return true;

	}
	
	public final boolean collect() {
		return collect( hero.belongings.backpack );
	}
	
	//returns a new item if the split was sucessful and there are now 2 items, otherwise null
	public Item split( int amount ){
		if (amount <= 0 || amount >= quantity()) {
			return null;
		} else {
			//pssh, who needs copy constructors?
			Item split = Reflection.newInstance(getClass());
			
			if (split == null){
				return null;
			}
			
			Bundle copy = new Bundle();
			this.storeInBundle(copy);
			split.restoreFromBundle(copy);
			split.quantity(amount);
			generationSources = sourceSlice(amount, quantity - amount);
			quantity -= amount;
			
			return split;
		}
	}

	public Item duplicate(){
		Item dupe = Reflection.newInstance(getClass());
		if (dupe == null){
			return null;
		}
		Bundle copy = new Bundle();
		this.storeInBundle(copy);
		dupe.restoreFromBundle(copy);
		return dupe;
	}
	
	public final Item detach( Bag container ) {
		
		if (quantity <= 0) {
			
			return null;
			
		} else
		if (quantity == 1) {

			if (stackable){
				Dungeon.quickslot.convertToPlaceholder(this);
			}

			return detachAll( container );
			
		} else {
			
			
			Item detached = split(1);
			updateQuickslot();
			if (detached != null) detached.onDetach( );
			return detached;
			
		}
	}
	
	public final Item detachAll( Bag container ) {
		Dungeon.quickslot.clearItem( this );

		for (Item item : container.items) {
			if (item == this) {
				container.items.remove(this);
				item.onDetach();
				container.grabItems(); //try to put more items into the bag as it now has free space
				updateQuickslot();
				return this;
			} else if (item instanceof Bag) {
				Bag bag = (Bag)item;
				if (bag.contains( this )) {
					return detachAll( bag );
				}
			}
		}

		updateQuickslot();
		return this;
	}
	
	public boolean isSimilar( Item item ) {
		return item != null
				&& hasSameStackOrigins(item)
				&& getClass() == item.getClass();
	}

	public final void markWhaleOwner(long owner, int assetId) {
		whaleOwner = owner > 0 && assetId > 0 ? owner : 0;
		whaleAssetId = whaleOwner != 0 ? assetId : 0;
	}

	public final long whaleOwner() { return whaleOwner; }
	public final int whaleAssetId() { return whaleAssetId; }

	public final boolean hasSameStackOrigins(Item other) {
		return hasSameExtractionRaidOrigin(other) && whaleOwner == other.whaleOwner && whaleAssetId == other.whaleAssetId;
	}

	public Item markForExtractionRaid(long raidId) {
		extractionRaidId = Math.max(0L, raidId);
		return this;
	}

	public void clearExtractionRaidMark() {
		extractionRaidId = 0L;
	}

	public long extractionRaidId() {
		return extractionRaidId;
	}

	public boolean isExtractionRaidLoot() {
		return extractionRaidId > 0L;
	}

	public boolean isExtractionRaidLoot(long raidId) {
		return raidId > 0L && extractionRaidId == raidId;
	}

	public boolean hasSameExtractionRaidOrigin(Item other) {
		return other != null && extractionRaidId == other.extractionRaidId;
	}

	protected void onDetach(){}

	/** Ends inventory-owned effects before a vault snapshot replaces the inventory. */
	public void suspendForVault(Hero owner) {
		onDetach();
	}

	//returns the true level of the item, ignoring all modifiers aside from upgrades
	public final int trueLevel(){
		return level;
	}

	//returns the persistant level of the item, only affected by modifiers which are persistent (e.g. curse infusion)
	public int level(){
		return level;
	}
	
	//returns the level of the item, after it may have been modified by temporary boosts/reductions
	//note that not all item properties should care about buffs/debuffs! (e.g. str requirement)
	public int buffedLvl(){
		return buffedLvl(level());
	}

	protected final int buffedLvl(int persistentLevel) {
		int minlvl=0;
		if(hero!=null && hero.pointsNegative(Talent.MAL_CURSE)>0 && this.cursed){
			minlvl-=hero.pointsNegative(Talent.MAL_CURSE);
		}
		//only the hero can be affected by Degradation
		if(hero != null && hero.buff( MostDegrade.class) != null
				&& (isEquipped( hero ) || hero.belongings.contains( this ))){
			return minlvl;
		}else if (hero != null && hero.buff( Degrade.class ) != null
			&& (isEquipped( hero ) || hero.belongings.contains( this ))) {
			return Degrade.reduceLevel(persistentLevel)+minlvl;
		}else if(this instanceof EquipableItem || this instanceof Wand){
			return persistentLevel+minlvl;
		}else{
			return persistentLevel;
		}

	}

	public void level( int value ){
		level = value;

		updateQuickslot();
	}

	public void resetUpgradeStateForNewCycle() {
		level(0);
		upgradeScrollUses = 0;
	}
	
	public Item upgrade() {
		
		this.level++;

		updateQuickslot();
		
		return this;
	}

	public void recordUpgradeScrollUse() {
		upgradeScrollUses++;
	}
	
	final public Item upgrade( int n ) {
		for (int i=0; i < n; i++) {
			upgrade();
		}
		
		return this;
	}
	
	public Item degrade() {
		
		this.level--;
		
		return this;
	}
	
	final public Item degrade( int n ) {
		for (int i=0; i < n; i++) {
			degrade();
		}
		
		return this;
	}
	
	public int visiblyUpgraded() {
		return levelKnown ? level() : 0;
	}

	public int buffedVisiblyUpgraded() {
		return levelKnown ? buffedLvl() : 0;
	}
	
	public boolean visiblyCursed() {
		return cursed && cursedKnown;
	}
	
	public boolean isUpgradable() {
		return true;
	}
	
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	public boolean isEquipped( Hero hero ) {
		return false;
	}

	public final Item identify(){
		return identify(true);
	}

	public Item identify( boolean byHero ) {

		if (byHero && hero != null && hero.isAlive()){
			Catalog.setSeen(getClass());
			Statistics.itemTypesDiscovered.add(getClass());
			if (!isIdentified()) Talent.onItemIdentified(hero, this);
		}

		levelKnown = true;
		cursedKnown = true;
		Item.updateQuickslot();
		
		return this;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		//do nothing by default
	}
	
	public static void evoke( Hero hero ) {
		hero.sprite.emitter().burst( Speck.factory( Speck.EVOKE ), 5 );
	}

	public String title() {

		String name = name();

		if (visiblyUpgraded() != 0)
			name = Messages.format( TXT_TO_STRING_LVL, name, visiblyUpgraded()  );

		if (quantity > 1)
			name = Messages.format( TXT_TO_STRING_X, name, quantity );

		return name;

	}
	
	public String name() {
		return trueName();
	}
	
	public final String trueName() {
		return Messages.get(this, "name");
	}
	
	public int image() {
		return image;
	}
	
	public ItemSprite.Glowing glowing() {
		return null;
	}

	public Emitter emitter() { return null; }
	
	public String info() {
		return infoWithDesc(desc());
	}

	protected String infoWithDesc(String description) {
		if (hero != null) {
			Notes.CustomRecord note = Notes.findCustomRecord(customNoteID);
			if (note != null) {
				//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
				return Messages.get(this, "custom_note", note.title().replace('_', 'ˍ')) + "\n\n" + description;
			} else {
				note = Notes.findCustomRecord(getClass());
				if (note != null) {
					//we swap underscore(0x5F) with low macron(0x2CD) here to avoid highlighting in the item window
					return Messages.get(this, "custom_note_type", note.title().replace('_', 'ˍ')) + "\n\n" + description;
				}
			}
		}

		return description;
	}
	
	public String desc() {
		return Messages.get(this, "desc");
	}
	
	public int quantity() {
		return quantity;
	}
	
	public Item quantity( int value ) {
		if (value < quantity) generationSources = sourceSlice(0, value);
		quantity = value;
		return this;
	}

	//item's value in gold coins
	public int value() {
		return 0;
	}

	//item's value in energy crystals
	public int energyVal() {
		return 0;
	}
	
	public Item virtual(){
		Item item = Reflection.newInstance(getClass());
		if (item == null) return null;
		
		item.quantity = 0;
		item.level = level;
		item.extractionRaidId = extractionRaidId;
		item.markWhaleOwner(whaleOwner, whaleAssetId);
		return item;
	}
	
	public Item random() {
		return this;
	}
	
	public String status() {
		return quantity != 1 ? Integer.toString( quantity ) : null;
	}

	/** Player-visible status without repairing or advancing live item state. */
	public String statusForObservation() {
		return status();
	}

	public static void updateQuickslot() {
		GameScene.updateItemDisplays = true;
	}
	
	private static final String QUANTITY		= "quantity";
	private static final String LEVEL			= "level";
	private static final String LEVEL_KNOWN		= "levelKnown";
	private static final String CURSED			= "cursed";
	private static final String CURSED_KNOWN	= "cursedKnown";
	private static final String QUICKSLOT		= "quickslotpos";
	private static final String KEPT_LOST       = "kept_lost";
	private static final String CUSTOM_NOTE_ID = "custom_note_id";
	private static final String UPGRADE_SCROLL_USES = "upgrade_scroll_uses";
	private static final String EXTRACTION_RAID_ID = "extraction_raid_id";
	private static final String WHALE_OWNER = "whale_owner", WHALE_ASSET = "whale_asset";
	private static final String GENERATION_SOURCES = "generation_sources";
	private static final String GENERATION_SOURCE_FIRST = "generation_source_first";
	private static final String GENERATION_SOURCE_QUANTITY = "generation_source_quantity";

	@Override
	public void storeInBundle( Bundle bundle ) {
		bundle.put( QUANTITY, quantity );
		bundle.put( LEVEL, level );
		bundle.put( UPGRADE_SCROLL_USES, upgradeScrollUses );
		if (extractionRaidId != 0L) bundle.put(EXTRACTION_RAID_ID, extractionRaidId);
		if (whaleOwner != 0L) {
			bundle.put(WHALE_OWNER, whaleOwner);
			bundle.put(WHALE_ASSET, whaleAssetId);
		}
		List<GenerationSource> sources = generationSources();
		if (!sources.isEmpty()) {
			String[] ids = new String[sources.size()];
			int[] first = new int[ids.length], counts = new int[ids.length];
			for (int i = 0; i < ids.length; i++) {
				GenerationSource source = sources.get(i);
				ids[i] = source.id;
				first[i] = source.first;
				counts[i] = source.quantity;
			}
			bundle.put(GENERATION_SOURCES, ids);
			bundle.put(GENERATION_SOURCE_FIRST, first);
			bundle.put(GENERATION_SOURCE_QUANTITY, counts);
		}
		bundle.put( LEVEL_KNOWN, levelKnown );
		bundle.put( CURSED, cursed );
		bundle.put( CURSED_KNOWN, cursedKnown );
		if (Dungeon.quickslot.contains(this)) {
			bundle.put( QUICKSLOT, Dungeon.quickslot.getSlot(this) );
		}
		bundle.put( KEPT_LOST, keptThoughLostInvent );
		if (customNoteID != -1)     bundle.put(CUSTOM_NOTE_ID, customNoteID);
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		quantity	= bundle.getInt( QUANTITY );
		generationSources = Collections.emptyList();
		if (bundle.contains(GENERATION_SOURCES)) {
			String[] ids = bundle.getStringArray(GENERATION_SOURCES);
			int[] first = bundle.getIntArray(GENERATION_SOURCE_FIRST);
			int[] counts = bundle.getIntArray(GENERATION_SOURCE_QUANTITY);
			if (ids == null || first == null || counts == null || ids.length != first.length || ids.length != counts.length)
				throw new IllegalArgumentException("Invalid generation source arrays");
			ArrayList<GenerationSource> sources = new ArrayList<>();
			long total = 0;
			for (int i = 0; i < ids.length; i++) {
				if (ids[i] == null || ids[i].isEmpty() || first[i] < 0 || counts[i] <= 0
						|| (long) first[i] + counts[i] > Integer.MAX_VALUE || (total += counts[i]) > quantity)
					throw new IllegalArgumentException("Invalid generated-unit range");
				sources.add(new GenerationSource(ids[i], first[i], counts[i]));
			}
			generationSources = Collections.unmodifiableList(sources);
		}
		levelKnown	= bundle.getBoolean( LEVEL_KNOWN );
		cursedKnown	= bundle.getBoolean( CURSED_KNOWN );
		upgradeScrollUses = bundle.contains(UPGRADE_SCROLL_USES)
				? bundle.getInt(UPGRADE_SCROLL_USES)
				: 0;
		extractionRaidId = bundle.contains(EXTRACTION_RAID_ID)
				? bundle.getLong(EXTRACTION_RAID_ID)
				: 0L;
		markWhaleOwner(bundle.getLong(WHALE_OWNER), bundle.getInt(WHALE_ASSET));
		
		int level = bundle.getInt( LEVEL );
		if (level > 0) {
			upgrade( level );
		} else if (level < 0) {
			degrade( -level );
		}
		
		cursed	= bundle.getBoolean( CURSED );

		//only want to populate slot on first load.
		if (hero == null) {
			if (bundle.contains(QUICKSLOT)) {
				Dungeon.quickslot.setSlot(bundle.getInt(QUICKSLOT), this);
			}
		}

		keptThoughLostInvent = bundle.getBoolean( KEPT_LOST );
		if (bundle.contains(CUSTOM_NOTE_ID))    customNoteID = bundle.getInt(CUSTOM_NOTE_ID);
	}

	public int targetingPos( Hero user, int dst ){
		return throwPos( user, dst );
	}

	public int throwPos( Hero user, int dst){
		return new Ballistica( user.pos, dst, Ballistica.PROJECTILE ).collisionPos;
	}

	public void throwSound(){
		Sample.INSTANCE.play(Assets.Sounds.MISS, 0.6f, 0.6f, 1.5f);
	}

	/** Plays projectile-specific audio when its existing flight animation completes. */
	protected void projectileImpactSound() {
		// Most thrown items have no separate impact sound.
	}
	
	public void cast( final Hero user, final int dst ) {
		if (WarCommander.protects(user)) return;
		AgentMinDatasetRecorder.onItemCast(this, user, dst);
		
		final int cell = throwPos( user, dst );
		user.sprite.zap( cell );
		user.beginRangedAction();

		throwSound();

		Char enemy = Actor.findChar( cell );
		QuickSlotButton.target(enemy);
		
		final float delay = castDelay(user, cell)
				+ (this instanceof MissileWeapon ? TwoHandedGreatsword.extraActionDelay(user) : 0f);

		if (enemy != null) {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							enemy.sprite,
							this,
							new Callback() {
						@Override
						public void call() {
							if (WarCommander.protects(user)) { user.next(); return; }
							projectileImpactSound();
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							if (i != null) i.onThrow(cell);
							if (curUser.hasTalent(Talent.IMPROVISED_PROJECTILES)
									&& !(Item.this instanceof MissileWeapon)
									&& curUser.buff(Talent.ImprovisedProjectileCooldown.class) == null){
								if (enemy != null && enemy.alignment != curUser.alignment){
									Sample.INSTANCE.play(Assets.Sounds.HIT);
									Buff.affect(enemy, Blindness.class, 1f + curUser.pointsInTalent(Talent.IMPROVISED_PROJECTILES));
									Buff.affect(curUser, Talent.ImprovisedProjectileCooldown.class, 20f);
								}
							}

							finishAttackThrow(user, delay);
						}
					});
		} else {
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).
					reset(user.sprite,
							cell,
							this,
							new Callback() {
						@Override
						public void call() {
							if (WarCommander.protects(user)) { user.next(); return; }
							projectileImpactSound();
							curUser = user;
							Item i = Item.this.detach(user.belongings.backpack);
							if (i instanceof ForceCube) {
								// An empty landing cell can still yield a lethal hit on a neighbour.
								i.onThrow(cell);
								finishAttackThrow(user, delay);
							} else {
								user.spend(delay);
								if (i != null) i.onThrow(cell);
								user.next();
							}
						}
					});
		}
	}
	
	private static void finishAttackThrow(Hero user, float delay) {
		Talent.LethalMomentumTracker momentum = user.buff(Talent.LethalMomentumTracker.class);
		if (momentum != null) {
			momentum.detach();
			user.next();
		} else {
			user.spendAndNext(delay);
		}
	}

	public float castDelay( Char user, int cell ){
		return TIME_TO_THROW;
	}
	
	protected static Hero curUser = null;
	protected static Item curItem = null;
	public void setCurrent( Hero hero ){
		curUser = hero;
		curItem = this;
	}

	public float pickupDelay(){
		float picktime = TIME_TO_PICK_UP;
		if(hero.pointsInTalent(Talent.AUTO_PICK)==2){
			picktime = 0f;
		}else if(hero.pointsInTalent(Talent.AUTO_PICK)==1) {
			picktime /= 2f;
		}
		return picktime;
	}

	protected static CellSelector.Listener thrower = new CellSelector.Listener() {
		@Override
		public void onSelect( Integer target ) {
			if (target != null && !WarCommander.protects(curUser)) {
				curItem.cast( curUser, target );
			}
		}
		@Override
		public String prompt() {
			return Messages.get(Item.class, "prompt");
		}
	};
}
