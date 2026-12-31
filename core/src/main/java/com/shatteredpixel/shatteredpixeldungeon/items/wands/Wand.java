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

package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArcaneConfluence;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FocusedCasting;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MostDegrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Regeneration;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RuneMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ScrollEmpower;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulMark;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mage.WildMagic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.DivineSense;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.GuidingLight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bee;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GoldBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MagicFeather;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.TwoHandedGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinDatasetRecorder;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.CursedFlameTrapConversion;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;

public abstract class Wand extends Item implements Char.DeathAttribution {

	/** Explicit inputs for one resource-free native execution; no class-specific defaults. */
	public static final class CastContext {
		public final Char caster;
		public final int effectiveLevel, targetCell, availableCharges, growthLevel, wardCapacity;
		public final EffectState state;
		public final java.util.function.BooleanSupplier valid;
		public final java.util.function.Consumer<CastOutcome> completion;
		public CastContext(Char caster, int effectiveLevel, int targetCell, int availableCharges,
		                   int growthLevel, int wardCapacity, EffectState state,
		                   java.util.function.BooleanSupplier valid,
		                   java.util.function.Consumer<CastOutcome> completion) {
			this.caster = caster; this.effectiveLevel = effectiveLevel; this.targetCell = targetCell;
			this.availableCharges = availableCharges; this.growthLevel = growthLevel;
			this.wardCapacity = wardCapacity; this.state = state; this.valid = valid;
			this.completion = completion;
		}
	}

	public enum CastOutcome { COMPLETED, REJECTED, CANCELLED }

	/** Caller-owned cross-cast history, never a second serialized Item. */
	public static final class EffectState implements com.watabou.utils.Bundlable {
		int regenerationUsed, regenerationOver;
		boolean transfusionFree;
		public int regenerationChargesUsed() { return regenerationUsed; }
		public int regenerationChargesOverLimit() { return regenerationOver; }
		@Override public void storeInBundle(Bundle bundle) {
			bundle.put("regeneration_used", regenerationUsed); bundle.put("regeneration_over", regenerationOver);
			bundle.put("transfusion_free", transfusionFree);
		}
		@Override public void restoreFromBundle(Bundle bundle) {
			regenerationUsed = bundle.getInt("regeneration_used"); regenerationOver = bundle.getInt("regeneration_over");
			transfusionFree = bundle.getBoolean("transfusion_free");
		}
	}

	public static final class CastPreview {
		public final boolean legal;
		public final int targetCell, chargeCost;
		private CastPreview(boolean legal, int targetCell, int chargeCost) {
			this.legal = legal; this.targetCell = targetCell; this.chargeCost = chargeCost;
		}
	}

	public static final class CastHandle {
		private final CastContext context;
		private boolean finished;
		private CastHandle(CastContext context) { this.context = context; }
		private void finish(CastOutcome outcome) {
			if (finished) return;
			finished = true;
			if (context != null && context.completion != null) context.completion.accept(outcome);
		}
		public void cancel() { finish(CastOutcome.CANCELLED); }
		public boolean isFinished() { return finished; }
	}

	private transient CastContext castContext;
	private transient int castChargeCost;
	private transient Char zapEffectCaster;

	@Override
	public final Char responsibleChar(Char victim) {
		return attributedZapCaster();
	}

	protected final Char attributedZapCaster() { return zapEffectCaster; }

	private void applyZapEffect(Ballistica bolt, Char acceptedCaster) {
		Char previous = zapEffectCaster;
		zapEffectCaster = acceptedCaster;
		try {
			onZap(bolt);
		} finally {
			zapEffectCaster = previous;
		}
	}

	private static boolean validContext(CastContext context) {
		return context != null && context.caster != null && context.caster.isAlive()
				&& Dungeon.level != null && Actor.findById(context.caster.id()) == context.caster
				&& Dungeon.level.insideMap(context.caster.pos) && Dungeon.level.insideMap(context.targetCell)
				&& context.targetCell != context.caster.pos && context.availableCharges > 0
				&& context.growthLevel >= 0 && context.wardCapacity >= 0 && context.state != null
				&& !WarCommander.protects(context.caster)
				&& (context.valid == null || context.valid.getAsBoolean());
	}

	private Wand executionCopy(CastContext context) {
		Wand copy = (Wand) duplicate();
		if (copy == null) throw new IllegalStateException("Cannot duplicate native wand");
		copy.castContext = context;
		copy.importEffectState(context.state);
		copy.curCharges = context.availableCharges;
		copy.castChargeCost = copy.chargesPerCast();
		return copy;
	}

	private CastPreview previewExecution() {
		Ballistica bolt = new Ballistica(castContext.caster.pos, castContext.targetCell,
				collisionProperties(castContext.targetCell));
		boolean legal = castChargeCost > 0 && castChargeCost <= castContext.availableCharges
				&& bolt.collisionPos != castContext.caster.pos
				&& !WarCommander.protects(Actor.findChar(bolt.collisionPos)) && canCastAt(bolt);
		return new CastPreview(legal, castTarget(bolt), castChargeCost);
	}

	public final CastPreview preview(CastContext context) {
		if (!validContext(context)) return new CastPreview(false, -1, 0);
		return executionCopy(context).previewExecution();
	}

	public final CastHandle cast(CastContext context) {
		final CastHandle handle = new CastHandle(context);
		if (!validContext(context)) { handle.finish(CastOutcome.REJECTED); return handle; }
		final Wand execution = executionCopy(context);
		if (!execution.previewExecution().legal) { handle.finish(CastOutcome.REJECTED); return handle; }
		final com.shatteredpixel.shatteredpixeldungeon.levels.Level floor = Dungeon.level;
		final Ballistica bolt = new Ballistica(context.caster.pos, context.targetCell,
				execution.collisionProperties(context.targetCell));
		execution.fx(bolt, new Callback() {
			private boolean applied;
			@Override public void call() {
				if (handle.isFinished() || applied) return;
				if (Dungeon.level != floor || !validContext(context)) { handle.cancel(); return; }
				applied = true;
				try {
					execution.applyZapEffect(bolt, context.caster);
					execution.exportEffectState(context.state);
				} catch (RuntimeException | Error failure) {
					handle.cancel();
					throw failure;
				}
				handle.finish(CastOutcome.COMPLETED);
			}
		});
		return handle;
	}

	public final EffectState snapshotEffectState() { EffectState state = new EffectState(); exportEffectState(state); return state; }
	protected void importEffectState(EffectState state) { }
	protected void exportEffectState(EffectState state) { }
	protected boolean canCastAt(Ballistica bolt) { return true; }
	protected int castTarget(Ballistica bolt) { return bolt.collisionPos; }
	protected final CastContext castInputs() { return castContext; }
	protected final int growthLevel() { return castContext == null ? hero.lvl : castContext.growthLevel; }
	/** Native world actor lifetime is independent from the disposable execution item. */
	protected final void addCastSummon(Mob summon, float delay) {
		if (caster() instanceof Mob)
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned.inherit(summon, (Mob)caster());
		if (delay == 0) GameScene.add(summon); else GameScene.add(summon, delay);
		if (castContext != null && Actor.findById(summon.id()) != summon) {
			if (delay == 0) Actor.add(summon);
			else {
				Actor.addDelayed(summon, delay);
				summon.spendToWhole();
			}
		}
	}
	protected final Char caster() { return castContext == null ? curUser : castContext.caster; }
	protected final boolean nonHeroCast() { return castContext != null && !(castContext.caster instanceof Hero); }
	/** Receiver-side spell hooks must use this source's provenance, not mutable Item globals. */
	public final boolean allowsHeroSpellTalents() { return !nonHeroCast(); }
	protected final Hero heroCaster() { return nonHeroCast() ? null : (castContext == null ? hero : (Hero)castContext.caster); }
	protected final boolean hasCastVisuals() {
		Char caster = caster();
		return castContext == null || caster != null && caster.sprite != null
				&& com.watabou.noosa.Game.instance != null
				&& com.watabou.noosa.Game.scene() instanceof GameScene
				&& caster.sprite.parent != null && (caster.sprite.visible
				|| Dungeon.level.heroFOV[castContext.targetCell]);
	}


	public static final String AC_ZAP	= "ZAP";

	private static final float TIME_TO_ZAP	= 1f;
	
	public int maxCharges = initialCharges();
	public int curCharges = maxCharges;
	public float partialCharge = 0f;

	/** The current charge limit used for recharge and spell benefits. Stored charges are unchanged. */
	public final int effectiveMaxCharges() {
		if (castContext != null || !TowerEquipmentRules.applies(Dungeon.hero)) return maxCharges;
		int persistentLevel = readPersistentLevel();
		int effectiveLevel = towerPersistentLevel(persistentLevel);
		if (persistentLevel == effectiveLevel) return maxCharges;
		int staffBonus = staffOwner != null && staffOwner.wand() == this ? 1 : 0;
		return Math.min(maxCharges, Math.min(10, capacityAtLevel(effectiveLevel) + staffBonus));
	}

	public final int usableCharges() {
		int capacity = effectiveMaxCharges();
		if (capacity == maxCharges) return curCharges;
		int overcharge = Math.max(0, curCharges - maxCharges);
		return Math.min(curCharges, capacity) + overcharge;
	}

	private int towerPersistentLevel(int persistentLevel) {
		Item source = staffOwner != null && staffOwner.wand() == this ? staffOwner : this;
		if (charger != null && charger.target != null) {
			return TowerEquipmentRules.levelForOwner(charger.target, source, persistentLevel);
		}
		return TowerEquipmentRules.levelForHeroItem(source, persistentLevel);
	}

	protected final int persistentBenefitLevel() {
		int level = level();
		return castContext == null ? towerPersistentLevel(level) : level;
	}

	/** Clears stored charge without changing the native charger or its owner. */
	public void clearBattleCharge() {
		curCharges = 0;
		partialCharge = 0;
		updateQuickslot();
	}

	/** Fills the current native capacity, not any temporary overcharge. */
	public void fillBattleCharge() {
		curCharges = maxCharges;
		partialCharge = 0;
		updateQuickslot();
	}

	// The actual returned wand keeps its provenance even when a full pack put it in a heap.
	private String warChargeReturn;

	public void markWarChargeReturn(String encounterToken) {
		warChargeReturn = encounterToken;
	}

	public boolean takeWarChargeReturn(String encounterToken) {
		if (!encounterToken.equals(warChargeReturn)) return false;
		warChargeReturn = null;
		return true;
	}

	@Override public Item duplicate() {
		Wand copy = (Wand) super.duplicate();
		if (copy != null) copy.warChargeReturn = null;
		return copy;
	}
	
	protected Charger charger;
	private transient MagesStaff staffOwner;

	public void setStaffOwner(MagesStaff staff) {
		staffOwner = staff;
	}
	
	public boolean curChargeKnown = false;
	
	public boolean curseInfusionBonus = false;
	public int resinBonus = 0;

	private static final int USES_TO_ID = 10;
	private float usesLeftToID = USES_TO_ID;
	private float availableUsesToID = USES_TO_ID/2f;
	private boolean randomModeNonCursedZapped = false;
	private transient LinkedHashSet<Char> zapHitTargets;
	private static transient Wand activeZapCollector;
	private static final long RANDOM_MODE_WAND_VISUAL_SEED = 0x6A4F9D35B3A12C7EL;
	private static final String PFX_KNOWN_TYPE = "_known_wand_type";

	protected int collisionProperties = Ballistica.MAGIC_BOLT;
	private static LinkedHashSet<Class<? extends Wand>> knownTypes = new LinkedHashSet<>();

	@SuppressWarnings("unchecked")
	private static final Class<? extends Wand>[] RANDOM_MODE_WAND_CLASSES = new Class[]{
			WandOfMagicMissile.class,
			WandOfFireblast.class,
			WandOfFrost.class,
			WandOfLightning.class,
			WandOfDisintegration.class,
			WandOfPrismaticLight.class,
			WandOfCorrosion.class,
			WandOfLivingEarth.class,
			WandOfBlastWave.class,
			WandOfCorruption.class,
			WandOfWarding.class,
			WandOfRegrowth.class,
			WandOfTransfusion.class
	};

	private static final int[] RANDOM_MODE_WAND_IMAGES = new int[]{
			ItemSpriteSheet.WAND_MAGIC_MISSILE,
			ItemSpriteSheet.WAND_FIREBOLT,
			ItemSpriteSheet.WAND_FROST,
			ItemSpriteSheet.WAND_LIGHTNING,
			ItemSpriteSheet.WAND_DISINTEGRATION,
			ItemSpriteSheet.WAND_PRISMATIC_LIGHT,
			ItemSpriteSheet.WAND_CORROSION,
			ItemSpriteSheet.WAND_LIVING_EARTH,
			ItemSpriteSheet.WAND_BLAST_WAVE,
			ItemSpriteSheet.WAND_CORRUPTION,
			ItemSpriteSheet.WAND_WARDING,
			ItemSpriteSheet.WAND_REGROWTH,
			ItemSpriteSheet.WAND_TRANSFUSION
	};

	private static final int[] RANDOM_MODE_WAND_ICONS = new int[]{
			ItemSpriteSheet.Icons.WAND_MAGIC_MISSILE,
			ItemSpriteSheet.Icons.WAND_FIREBOLT,
			ItemSpriteSheet.Icons.WAND_FROST,
			ItemSpriteSheet.Icons.WAND_LIGHTNING,
			ItemSpriteSheet.Icons.WAND_DISINTEGRATION,
			ItemSpriteSheet.Icons.WAND_PRISMATIC_LIGHT,
			ItemSpriteSheet.Icons.WAND_CORROSION,
			ItemSpriteSheet.Icons.WAND_LIVING_EARTH,
			ItemSpriteSheet.Icons.WAND_BLAST_WAVE,
			ItemSpriteSheet.Icons.WAND_CORRUPTION,
			ItemSpriteSheet.Icons.WAND_WARDING,
			ItemSpriteSheet.Icons.WAND_REGROWTH,
			ItemSpriteSheet.Icons.WAND_TRANSFUSION
	};
	
	{
		defaultAction = AC_ZAP;
		usesTargeting = true;
		bones = true;
	}
	
	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (curCharges > 0 || !curChargeKnown) {
			actions.add( AC_ZAP );
		}

		return actions;
	}
	
	@Override
	public void execute( Hero hero, String action ) {
		if (WarCommander.protects(hero)) return;

		super.execute( hero, action );

		if (action.equals( AC_ZAP )) {
			
			curUser = hero;
			curItem = this;
			GameScene.selectCell( zapper );
			
		}
	}

	@Override
	public int targetingPos(Hero user, int dst) {


		if (cursed && cursedKnown){
			return new Ballistica(user.pos, dst, Ballistica.MAGIC_BOLT).collisionPos;
		} else {
			return new Ballistica(user.pos, dst, collisionProperties).collisionPos;
		}
	}

	public abstract void onZap(Ballistica attack);

	public abstract void onHit( MagesStaff staff, Char attacker, Char defender, int damage);

	//not affected by enchantment proc chance changers
	public static float procChanceMultiplier( Char attacker ){
		if (attacker.buff(Talent.EmpoweredStrikeTracker.class) != null){
			return 1f + ((Hero)attacker).pointsInTalent(Talent.EMPOWERED_STRIKE)/2f;
		}
		return 1f;
	}

	public boolean tryToZap( Hero owner, int target ){

		if (owner.buff(WildMagic.WildMagicTracker.class) == null && owner.buff(MagicImmune.class) != null){
			GLog.w( Messages.get(this, "no_magic") );
			return false;
		}

		//if we're using wild magic, then assume we have charges
		if (owner.buff(WildMagic.WildMagicTracker.class) != null || hasChargeForCast(owner)){
			Talent.ontryToZap(owner,target );
			return true;
		} else {
			GLog.w(Messages.get(this, "fizzles"));
			return false;
		}

	}

	@Override
	public boolean collect( Bag container ) {
		if (super.collect( container )) {
			if (container.owner != null) {
				if (container instanceof MagicalHolster)
					charge( container.owner, ((MagicalHolster) container).HOLSTER_SCALE_FACTOR );
				else
					charge( container.owner );
			}
			return true;
		} else {
			return false;
		}
	}

	public void gainCharge( float amt ){
		gainCharge( amt, false );
	}

	public void gainCharge( float amt, boolean overcharge ){
		int capacity = effectiveMaxCharges();
		int limit = overcharge ? capacity + (int) amt : capacity;
		if (capacity != maxCharges && curCharges >= limit) return;
		partialCharge += amt;
		while (partialCharge >= 1) {
			curCharges = Math.min(limit, curCharges+1);
			partialCharge--;
			updateQuickslot();
		}
	}
	
	public void charge( Char owner ) {
		if (charger == null) charger = new Charger();
		charger.attachTo( owner );
	}

	public void charge( Char owner, float chargeScaleFactor ){
		charge( owner );
		charger.setScaleFactor( chargeScaleFactor );
	}

	protected void wandProc(Char target, int chargesUsed){
		if (nonHeroCast()) return;
		if (zapHitTargets != null && target != null) {
			zapHitTargets.add(target);
		}
        if(target.buff(RuneMark.class)!=null){
            target.buff(RuneMark.class).explore(this);
        }
		if(this instanceof DamageWand){
			Talent.onWandProc( target,buffedLvl(),chargesUsed,((DamageWand)this).damageRoll());
		}else{
			Talent.onWandProc( target,buffedLvl(),chargesUsed,0);
		}
		wandProc(target, buffedLvl(), chargesUsed);

	}

	//TODO Consider externalizing char awareness buff
	protected static void wandProc(Char target, int wandLevel, int chargesUsed){
		if (activeZapCollector != null && activeZapCollector.zapHitTargets != null && target != null) {
			activeZapCollector.zapHitTargets.add(target);
		}

		if (Dungeon.hero.subClass.is(HeroSubClass.PRIEST) && target.buff(GuidingLight.Illuminated.class) != null) {
			target.buff(GuidingLight.Illuminated.class).detach();
			target.damage(Dungeon.hero.lvl, GuidingLight.INSTANCE, DamageTag.MAGICAL);
		}
		if (target != hero &&
				hero.subClass.is(HeroSubClass.WARLOCK) &&
				//standard 1 - 0.92^x chance, plus 7% and the talent bonus
				Random.Float() < SoulMark.markChance(wandLevel, chargesUsed,
				hero.pointsInTalent(Talent.BONE_DEEP))){
			SoulMark.prolong(target, SoulMark.class,
					SoulMark.markDuration(wandLevel, hero.pointsInTalent(Talent.BONE_DEEP)));
		}
	}





	@Override
	public void onDetach( ) {
		stopCharging();
	}

	public void stopCharging() {
		if (charger != null) {
			charger.detach();
			charger = null;
		}
	}

	private void beginZapHitCollection() {
		zapHitTargets = new LinkedHashSet<>();
		activeZapCollector = this;
	}

	private void completeZapHitCollection(Hero owner) {
		Char target = TwinDemonEyes.nearestZapTarget(zapHitTargets, owner);
		zapHitTargets = null;
		if (activeZapCollector == this) activeZapCollector = null;
		if (target != null && owner == Dungeon.hero) {
			TwinDemonEyes.onSuccessfulRangedHit(owner, target);
		}
	}


	@Override
	protected void onThrow(int cell) {
		Wand converted = CursedFlameTrapConversion.transformThrownWand(this, cell);
		if (converted == null) converted = WandOfFrostbinding.convert(this, cell);
		if (converted != null) {
			super.onThrow(converted, cell);
		} else {
			super.onThrow(cell);
		}
	}
	
	public void level( int value) {
		super.level( value );
		updateLevel();
	}
	
	@Override
	public Item identify( boolean byHero ) {
		
		curChargeKnown = true;
		super.identify(byHero);
		setKnown();
		applyRandomModeIcon();
		
		updateQuickslot();
		
		return this;
	}

	public void setIDReady(){
		usesLeftToID = -1;
	}

	public boolean readyToIdentify(){
		return !isIdentified() && usesLeftToID <= 0;
	}
	
	public void onHeroGainExp( float levelPercent, Hero hero ){
		levelPercent *= Talent.itemIDSpeedFactor(hero, this);
		if (!isIdentified() && availableUsesToID <= USES_TO_ID/2f) {
			//gains enough uses to ID over 1 level
			availableUsesToID = Math.min(USES_TO_ID/2f, availableUsesToID + levelPercent * USES_TO_ID/2f);
		}
	}

	@Override
	public String info() {
		return appendWandInfo(super.info(), !randomModeStatsHidden());
	}

	public String catalogInfo() {
		// A discovered catalog entry knows the type independently of the current run.
		return appendWandInfo(infoWithDesc(randomModeTypeDesc()), true);
	}

	private String appendWandInfo(String desc, boolean includeStats) {
		if (includeStats) {
			desc += "\n\n" + statsDesc();
		}

		if (resinBonus == 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_one");
		} else if (resinBonus > 1){
			desc += "\n\n" + Messages.get(Wand.class, "resin_many", resinBonus);
		}

		if (cursed && cursedKnown) {
			desc += "\n\n" + Messages.get(Wand.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			desc += "\n\n" + Messages.get(Wand.class, "not_cursed");
		}

		if (hero != null && hero.subClass.is(HeroSubClass.BATTLEMAGE)){
			desc += "\n\n" + Messages.get(this, "bmage_desc");
		}

		return desc;
	}

	public boolean hasChargeForCast(Hero owner) {
		int cost = chargesPerCast();
		FocusedCasting focus = owner == null ? null : owner.buff(FocusedCasting.class);
		if (focus != null && owner.hasTalent(Talent.FOCUSED_CASTING) && isStaffWand(owner)) {
			return FocusedCasting.canSpendCharge(usableCharges(), partialCharge, cost);
		}
		return usableCharges() >= cost;
	}

	private boolean isStaffWand(Hero owner) {
		MagesStaff staff = owner == null ? null : owner.belongings.getItem(MagesStaff.class);
		return staff != null && staff.wand() == this;
	}

	@Override
	public String desc() {
		if (hero != null && hero.randomMode) {
			if (!isIdentified() && !isKnown()) {
				return Messages.get(Wand.class, "random_unknown_desc");
			} else {
				return randomModeTypeDesc();
			}
		}
		return super.desc();
	}

	private String randomModeTypeDesc() {
		return Messages.get(Wand.class, "random_desc", trueName());
	}

	@Override
	public String name() {
		if (hero != null && hero.randomMode && !isIdentified() && !isKnown()) {
			return Messages.get(Wand.class, randomModeVisualNameKey(image()));
		}
		return super.name();
	}

	@Override
	public int image() {
		if (hero != null && hero.randomMode) {
			applyRandomModeIcon();
			if (randomModeWandIndex(getClass()) >= 0) return randomModeImageForClass(getClass());
		} else {
			icon = -1;
		}
		return super.image();
	}

	private boolean randomModeStatsHidden() {
		return hero != null && hero.randomMode && !isIdentified() && !isKnown() && !randomModeNonCursedZapped;
	}

	public boolean isKnown() {
		return isKnown(getClass());
	}

	public void setKnown() {
		setKnown(getClass());
		applyRandomModeIcon();
	}

	public static void setKnown(Class<? extends Wand> wandClass) {
		if (knownTypes == null) {
			knownTypes = new LinkedHashSet<>();
		}
		if (randomModeWandIndex(wandClass) >= 0 && !knownTypes.contains(wandClass)) {
			knownTypes.add(wandClass);
			Item.updateQuickslot();
		}
		if (hero != null && hero.isAlive() && wandClass != null) {
			Catalog.setSeen(wandClass);
			Statistics.itemTypesDiscovered.add(wandClass);
			for (Item item : hero.belongings) {
				if (item != null && item.getClass() == wandClass && item instanceof Wand) {
					((Wand) item).applyRandomModeIcon();
				}
			}
		}
	}

	public static boolean isKnown(Class<? extends Wand> wandClass) {
		// Crafted wands never take a shuffled appearance or a spot in the identification pool.
		if (wandClass == WandOfFrostbinding.class || wandClass == WandOfCursedFlame.class) return true;
		return wandClass != null && knownTypes != null && knownTypes.contains(wandClass);
	}

	public static HashSet<Class<? extends Wand>> getKnown() {
		return knownTypes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(knownTypes);
	}

	public static HashSet<Class<? extends Wand>> getUnknown() {
		LinkedHashSet<Class<? extends Wand>> result = new LinkedHashSet<>();
		for (Class<? extends Wand> wandClass : RANDOM_MODE_WAND_CLASSES) {
			if (!isKnown(wandClass)) {
				result.add(wandClass);
			}
		}
		return result;
	}

	public static boolean allKnown() {
		return knownTypes != null && knownTypes.size() >= RANDOM_MODE_WAND_CLASSES.length;
	}

	public static void initKnownTypes() {
		knownTypes = new LinkedHashSet<>();
	}

	public static void clearKnownTypes() {
		knownTypes = null;
	}

	public static void save(Bundle bundle) {
		if (knownTypes == null) {
			bundle.put("wand_known_types_absent", true);
			return;
		}
		bundle.remove("wand_known_types_absent");
		for (Class<? extends Wand> wandClass : RANDOM_MODE_WAND_CLASSES) {
			bundle.put(wandClass.getSimpleName() + PFX_KNOWN_TYPE, knownTypes.contains(wandClass));
		}
	}

	public static void saveSelectively(Bundle bundle, ArrayList<Item> items) {
		save(bundle);
	}

	public static void restore(Bundle bundle) {
		if (bundle.getBoolean("wand_known_types_absent")) {
			clearKnownTypes();
			return;
		}
		knownTypes = new LinkedHashSet<>();
		for (Class<? extends Wand> wandClass : RANDOM_MODE_WAND_CLASSES) {
			if (bundle.contains(wandClass.getSimpleName() + PFX_KNOWN_TYPE)
					&& bundle.getBoolean(wandClass.getSimpleName() + PFX_KNOWN_TYPE)) {
				knownTypes.add(wandClass);
			}
		}
	}

	public String statsDesc(){
		return Messages.get(this, "stats_desc");
	}

	public String upgradeStat1(int level){
		return null;
	}

	public String upgradeStat2(int level){
		return null;
	}

	public String upgradeStat3(int level){
		return null;
	}

	public String upgradeStat4(int level) { return null; }
	public String upgradeStat5(int level) { return null; }
	
	@Override
	public boolean isIdentified() {
		if (hero != null && hero.randomMode) {
			return super.isIdentified() && curChargeKnown && isKnown();
		}
		return super.isIdentified() && curChargeKnown;
	}
	
	@Override
	public String status() {
		if (levelKnown) {
			return (curChargeKnown ? usableCharges() : "?") + "/" + effectiveMaxCharges();
		} else {
			return null;
		}
	}
	
	@Override
	public int level() {
		if (castContext != null) return castContext.effectiveLevel;
		if (!cursed && curseInfusionBonus){
			curseInfusionBonus = false;
			updateLevel();
		}
		return readPersistentLevel();
	}

	private int readPersistentLevel() {
		int level = super.level();
		if (cursed && curseInfusionBonus) level += 1 + level/6;
		return level + resinBonus;
	}

	@Override
	public void resetUpgradeStateForNewCycle() {
		curseInfusionBonus = false;
		resinBonus = 0;
		super.resetUpgradeStateForNewCycle();
	}
	
	@Override
	public Item upgrade() {

		super.upgrade();

		if (Random.Int(3) == 0) {
			cursed = false;
		}

		if (resinBonus > 0){
			resinBonus--;
		}

		updateLevel();
		curCharges = Math.min( curCharges + 1, maxCharges );
		updateQuickslot();
		
		return this;
	}
	
	@Override
	public Item degrade() {
		super.degrade();
		
		updateLevel();
		updateQuickslot();
		
		return this;
	}

	@Override
	public int buffedLvl() {
		if (castContext != null) return castContext.effectiveLevel;
		if (chaosCastLevel != null) return chaosCastLevel;
		int lvl = super.buffedLvl(persistentBenefitLevel());
		boolean sharedStaffLevel = staffOwner != null && staffOwner.wand() == this;
		boolean sharedLevelAlreadyDegraded = sharedStaffLevel
				&& hero != null
				&& (staffOwner.isEquipped(hero) || hero.belongings.contains(staffOwner));
		if (sharedStaffLevel) {
			if (sharedLevelAlreadyDegraded && hero.buff(MostDegrade.class) != null) {
				lvl = 0;
			} else if (sharedLevelAlreadyDegraded && hero.buff(Degrade.class) != null) {
				lvl = Math.max(Degrade.reduceLevel(lvl), staffOwner.buffedLvl());
			} else {
				lvl = Math.max(lvl, staffOwner.buffedLvl());
			}
		}

		if (charger != null && charger.target != null) {

			//inside staff, still need to apply degradation
			if (charger.target == hero
					&& !hero.belongings.contains(this)
					&& !sharedLevelAlreadyDegraded
					&& hero.buff( MostDegrade.class ) != null){
				lvl = 0;
			}else if (charger.target == hero
					&& !hero.belongings.contains(this)
					&& !sharedLevelAlreadyDegraded
					&& hero.buff( Degrade.class ) != null){
				lvl = Degrade.reduceLevel(lvl);
			}

			if (charger.target.buff(ScrollEmpower.class) != null){
				lvl += 2;
			}

			if (usableCharges() == 1 && charger.target instanceof Hero && ((Hero)charger.target).hasTalent(Talent.DESPERATE_POWER)){
				lvl += ((Hero)charger.target).pointsInTalent(Talent.DESPERATE_POWER);
			}

			if (charger.target.buff(WildMagic.WildMagicTracker.class) != null){
				int bonus = 4 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (Random.Int(2) == 0) bonus++;
				bonus /= 2; // +2/+2.5/+3/+3.5/+4 at 0/1/2/3/4 talent points

				int maxBonusLevel = 3 + ((Hero)charger.target).pointsInTalent(Talent.WILD_POWER);
				if (lvl < maxBonusLevel) {
					lvl = Math.min(lvl + bonus, maxBonusLevel);
				}
			}

			if (charger.target instanceof Hero && isStaffWand((Hero) charger.target)) {
				FocusedCasting focusedCasting = charger.target.buff(FocusedCasting.class);
				if (focusedCasting != null) lvl += focusedCasting.levelBonus();
			}

			WandOfMagicMissile.MagicCharge buff = charger.target.buff(WandOfMagicMissile.MagicCharge.class);
			if (buff != null && buff.level() > lvl){
				lvl = buff.level();
			}

		}
		return sharedStaffLevel
				&& staffOwner.isCrystalEffectExhausted(charger == null ? hero : charger.target) ? 0 : lvl;
	}

	public void updateLevel() {
		maxCharges = capacityAtLevel(level());
		curCharges = Math.min( curCharges, maxCharges );
	}

	/** Native full capacity for an explicit execution level, without changing this item. */
	public final int capacityAtLevel(int effectiveLevel) {
		return Math.min(initialCharges() + effectiveLevel, 10);
	}
	
	public int initialCharges() {
		return 2;
	}

	protected int chargesPerCast() {
		return 1;
	}
	
	public void fx(Ballistica bolt, Callback callback) {
		if (!hasCastVisuals()) { callback.call(); return; }
		MagicMissile.boltFromChar( caster().sprite.parent,
				MagicMissile.MAGIC_MISSILE,
				caster().sprite,
				bolt.collisionPos,
				callback);
		Sample.INSTANCE.play( Assets.Sounds.ZAP );
	}

	public void staffFx( MagesStaff.StaffParticle particle ){
		particle.color(0xFFFFFF); particle.am = 0.3f;
		particle.setLifespan( 1f);
		particle.speed.polar( Random.Float(PointF.PI2), 2f );
		particle.setSize( 1f, 2f );
		particle.radiateXY(0.5f);
	}

	private boolean cancelProtectedZap() {
		Hero caster = chaosCaster != null ? chaosCaster : curUser;
		if (!WarCommander.protects(caster)) return false;
		if (!wandUseFinished) {
			wandUseFinished=true; chaosCastPending=false; chaosCastLevel=null; chaosCaster=null; chaosFloor=null;
			zapHitTargets=null;
			if (activeZapCollector == this) activeZapCollector=null;
			caster.next();
		}
		return true;
	}

	public void wandUsed() {
		if (wandUseFinished || cancelProtectedZap()) return;
		wandUseFinished = true;
		if (chaosCastPending && (chaosCaster != hero || chaosFloor != Dungeon.level)) {
			chaosCastPending = false;
			chaosCastLevel = null;
			chaosCaster = null;
			chaosFloor = null;
			return;
		}
		boolean staffCast = hero != null && isStaffWand(hero);
		FocusedCasting focusedCasting = hero == null ? null : hero.buff(FocusedCasting.class);
		boolean discountedStaffCast = staffCast && focusedCasting != null
				&& hero.hasTalent(Talent.FOCUSED_CASTING);
		ArcaneConfluence.cancel(hero);

		if (!cursed) {
			randomModeNonCursedZapped = true;
			if (hero != null && hero.randomMode) {
				setKnown();
			}
			applyRandomModeIcon();
		}
		if (!isIdentified()) {
			float uses = Math.min( availableUsesToID, Talent.itemIDSpeedFactor(hero, this) );
			availableUsesToID -= uses;
			usesLeftToID -= uses;
			if (usesLeftToID <= 0 || hero.pointsInTalent(Talent.SCHOLARS_INTUITION) == 2) {
				if (ShardOfOblivion.passiveIDDisabled()){
					if (usesLeftToID > -1){
						GLog.p(Messages.get(ShardOfOblivion.class, "identify_ready"), name());
					}
					setIDReady();
				} else {
					identify();
					GLog.p(Messages.get(Wand.class, "identify"));
					Badges.validateItemLevelAquired(this);
				}
			}
			if (ShardOfOblivion.passiveIDDisabled()){
				Buff.prolong(curUser, ShardOfOblivion.WandUseTracker.class, 50f);
			}
		}
		if(hero.pointsNegative(Talent.OUTCONTROL_MAGIC)>Random.Int(5)){
			new Bomb.ConjuredBomb().explode(curUser.pos);
		}

		//inside staff
		if (charger != null && charger.target == hero && !hero.belongings.contains(this)){
			if (hero.hasTalent(Talent.EXCESS_CHARGE) && usableCharges() >= effectiveMaxCharges()){
				int shieldToGive = Math.round(buffedLvl()*0.67f* hero.pointsInTalent(Talent.EXCESS_CHARGE));
				Buff.affect(hero, Barrier.class).setShield(shieldToGive);
				hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
			}
		}
		

		float chargeBeforeUse = curCharges + partialCharge;
		if(hero.pointsInTalent(Talent.MAGIC_RECYCLING)>0 && hero.pointsInTalent(Talent.MAGIC_RECYCLING)*5+5>Random.Int(100)){
			curCharges=curCharges;
		}else if(hero.hasTalent(Talent.MARKSMAN ) && hero.buff(WandOfMagicMissile.MagicCharge.class) != null && !(this instanceof WandOfMagicMissile)){
			//no charge lost

		}else{
			int c = chargesPerCast();
			if(this instanceof WandOfFireblast && hero != null && hero.pointsInTalent(Talent.DEVIL_FLAME)>1 && c>1){
				c--;
			}else if(this instanceof WandOfFireblast &&hero != null && hero.pointsInTalent(Talent.DEVIL_FLAME)>0 && c>2){
				c--;
			}
			int cost = cursed ? 1 : c;
			if (discountedStaffCast) {
				float remaining = FocusedCasting.remainingCharge(curCharges, partialCharge, cost);
				curCharges = (int) Math.floor(remaining + 0.0001f);
				partialCharge = Math.max(0f, remaining - curCharges);
			} else {
				curCharges -= cost;
			}
		}

		if (staffCast) FocusedCasting.onStaffCast(hero);

		//remove magic charge at a higher priority, if we are benefiting from it are and not the
		//wand that just applied it
		WandOfMagicMissile.MagicCharge buff = curUser.buff(WandOfMagicMissile.MagicCharge.class);
		if (buff != null
				&& buff.wandJustApplied() != this
				&& buff.level() == buffedLvl()
				&& buffedLvl() > super.buffedLvl()){
			buff.detach();
		} else {
			ScrollEmpower empower = curUser.buff(ScrollEmpower.class);
			if (empower != null){
				empower.use();
			}
		}

		//If hero owns wand but it isn't in belongings it must be in the staff
		if (hero.hasTalent(Talent.EMPOWERED_STRIKE)
				&& charger != null && charger.target == hero
				&& !hero.belongings.contains(this)){

			Buff.prolong(hero, Talent.EmpoweredStrikeTracker.class, 10f);
		}

		if (hero.hasTalent(Talent.LINGERING_MAGIC)
				&& charger != null && charger.target == hero){

			Buff.prolong(hero, Talent.LingeringMagicTracker.class, 5f);
		}

		/*
		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.DIVINE_SENSE)){
			Buff.prolong(Dungeon.hero, DivineSense.DivineSenseTracker.class, Dungeon.hero.cooldown()+1);
		}

		// 10/20/30%
		if (Dungeon.hero.heroClass != HeroClass.CLERIC
				&& Dungeon.hero.hasTalent(Talent.CLEANSE)
				&& Random.Int(10) < Dungeon.hero.pointsInTalent(Talent.CLEANSE)){
			boolean removed = false;
			for (Buff b : Dungeon.hero.buffs()) {
				if (b.type == Buff.buffType.NEGATIVE) {
					b.detach();
					removed = true;
				}
			}
			if (removed) new Flare( 6, 32 ).color(0xFF4CD2, true).show( Dungeon.hero.sprite, 2f );
		}

		 */

		Invisibility.dispel();
		updateQuickslot();
		finishChaosCast(chargeBeforeUse);
		int quickCasting = curUser.pointsInTalent(Talent.QUICK_CASTING);
		float castTime = quickCasting >= 2 ? 0.5f : quickCasting == 1 ? 0.67f : TIME_TO_ZAP;
		curUser.spendAndNext( castTime + TwoHandedGreatsword.extraActionDelay(curUser) );

	}

	private Integer chaosCastLevel;
	private Hero chaosCaster;
	private com.shatteredpixel.shatteredpixeldungeon.levels.Level chaosFloor;
	private int chaosTarget;
	private boolean chaosCastPending;
	private boolean wandUseFinished;

	public void beginChaosCast(Hero caster, int target) {
		wandUseFinished = false;
		chaosCastLevel = null;
		chaosCaster = caster;
		chaosFloor = Dungeon.level;
		chaosTarget = target;
		chaosCastPending = true;
		if (com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerChaosController.active() != null)
			chaosCastLevel = buffedLvl();
	}

	public void finishChaosCast(float chargeBeforeUse) {
		if (!chaosCastPending) return;
		chaosCastPending = false;
		wandUseFinished = true;
		Integer castLevel = chaosCastLevel;
		chaosCastLevel = null;
		Hero caster = chaosCaster;
		com.shatteredpixel.shatteredpixeldungeon.levels.Level castFloor = chaosFloor;
		chaosCaster = null;
		chaosFloor = null;
		if (caster == null || caster != hero || castFloor != Dungeon.level) return;
		com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerChaosController controller =
				com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerChaosController.active();
		if (controller != null && castLevel != null)
			controller.onWandCast(castLevel, Math.max(0, chargeBeforeUse - curCharges - partialCharge));
		if (caster.buff(WildMagic.WildMagicTracker.class) == null)
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChaosMagicFury
					.onCompletedCast(caster, chaosTarget);
	}
	
	@Override
	public Item random() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			int n = 0;
			if (Dungeon.hero != null && Dungeon.hero.randomMode) {
				n = Random.chances(new float[]{75, 20, 4, 1});
			} else if (Random.Int(3) == 0) {
				n++;
				if (Random.Int(5) == 0) n++;
			}
			level(n);
			curCharges += n;
			if (Dungeon.hero != null && Dungeon.hero.randomMode) {
				applyRandomModeImage();
				applyRandomModeIcon();
			}
			if (Random.Float() < 0.3f) cursed = true;
			return this;
		}
		GenerationPlan.Equipment result = GenerationPlan.equipment(
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.WAND,
				Dungeon.hero != null && Dungeon.hero.randomMode,
				Dungeon.seed, null, 1f, 1f, false, null);
		result.applyTo(this);
		applyGenerationVisuals(Dungeon.hero != null && Dungeon.hero.randomMode, Dungeon.seed);
		return this;
	}

	public void applyGenerationVisuals(boolean randomMode, long seed) {
		if (randomMode) {
			if (randomModeWandIndex(getClass()) >= 0) image = randomModeImageForClass(getClass(), seed);
			applyRandomModeIcon(true);
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (resinBonus == 0) return null;

		return new ItemSprite.Glowing(0xFFFFFF, 1f/(float)resinBonus);
	}

	@Override
    public int value() {
        return value(level(), levelKnown, cursed, cursedKnown);
    }

    public static int value(int level, boolean levelKnown, boolean cursed, boolean cursedKnown) {
		int price = 75;
		if (cursed && cursedKnown) {
			price /= 2;
		}
		if (levelKnown) {
			if (level > 0) {
				price *= (level + 1);
			} else if (level < 0) {
				price /= (1 - level);
			}
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}
	
	private static final String USES_LEFT_TO_ID     = "uses_left_to_id";
	private static final String AVAILABLE_USES      = "available_uses";
	private static final String CUR_CHARGES         = "curCharges";
	private static final String CUR_CHARGE_KNOWN    = "curChargeKnown";
	private static final String PARTIALCHARGE       = "partialCharge";
	private static final String CURSE_INFUSION_BONUS= "curse_infusion_bonus";
	private static final String RESIN_BONUS         = "resin_bonus";
	private static final String RANDOM_MODE_NON_CURSED_ZAPPED = "random_mode_non_cursed_zapped";

	@Override
	public void storeInBundle( Bundle bundle ) {
		super.storeInBundle( bundle );
		bundle.put( USES_LEFT_TO_ID, usesLeftToID );
		bundle.put( AVAILABLE_USES, availableUsesToID );
		bundle.put( CUR_CHARGES, curCharges );
		bundle.put( CUR_CHARGE_KNOWN, curChargeKnown );
		bundle.put( PARTIALCHARGE , partialCharge );
		bundle.put( CURSE_INFUSION_BONUS, curseInfusionBonus );
		bundle.put( RESIN_BONUS, resinBonus );
		bundle.put( RANDOM_MODE_NON_CURSED_ZAPPED, randomModeNonCursedZapped );
		if (warChargeReturn != null) bundle.put("war_charge_return", warChargeReturn);
	}
	
	@Override
	public void restoreFromBundle( Bundle bundle ) {
		super.restoreFromBundle( bundle );
		usesLeftToID = bundle.getInt( USES_LEFT_TO_ID );
		availableUsesToID = bundle.getInt( AVAILABLE_USES );
		curseInfusionBonus = bundle.getBoolean(CURSE_INFUSION_BONUS);
		resinBonus = bundle.getInt(RESIN_BONUS);
		randomModeNonCursedZapped = bundle.getBoolean(RANDOM_MODE_NON_CURSED_ZAPPED);
		warChargeReturn = bundle.contains("war_charge_return") ? bundle.getString("war_charge_return") : null;

		updateLevel();

		curCharges = bundle.getInt( CUR_CHARGES );
		curChargeKnown = bundle.getBoolean( CUR_CHARGE_KNOWN );
		partialCharge = bundle.getFloat( PARTIALCHARGE );
		if (Dungeon.hero != null && Dungeon.hero.randomMode) {
			applyRandomModeImage();
			applyRandomModeIcon();
		}
	}

	private void applyRandomModeImage() {
		if (randomModeWandIndex(getClass()) >= 0) {
			image = randomModeImageForClass(getClass());
		}
	}

	private void applyRandomModeIcon() {
		applyRandomModeIcon(Dungeon.hero != null && Dungeon.hero.randomMode);
	}

	private void applyRandomModeIcon(boolean randomMode) {
		if (randomMode && (isIdentified() || isKnown() || randomModeNonCursedZapped)) {
			icon = randomModeIconForClass(getClass());
		} else {
			icon = -1;
		}
	}

	public static Class<? extends Wand>[] randomModeWandClasses() {
		return RANDOM_MODE_WAND_CLASSES;
	}

	public static int randomModeIconForClass(Class<?> cl) {
		if (cl == WandOfCursedFlame.class) return ItemSpriteSheet.Icons.WAND_CURSED_FLAME;
		if (cl == WandOfFrostbinding.class) return ItemSpriteSheet.Icons.POTION_SNAPFREEZ;
		int index = randomModeWandIndex(cl);
		return index >= 0 ? RANDOM_MODE_WAND_ICONS[index] : -1;
	}

	public static int randomModeImageForClass(Class<?> cl) {
		return randomModeImageForClass(cl, Dungeon.seed);
	}

	private static int randomModeImageForClass(Class<?> cl, long seed) {
		if (cl == WandOfFrostbinding.class) return EXItemSpriteSheet.WAND_FROSTBINDING;
		if (cl == WandOfCursedFlame.class) return EXItemSpriteSheet.WAND_CURSED_FLAME;
		int index = randomModeWandIndex(cl);
		if (index < 0) return ItemSpriteSheet.WAND_MAGIC_MISSILE;

		ArrayList<Integer> images = new ArrayList<>();
		for (int image : RANDOM_MODE_WAND_IMAGES) {
			images.add(image);
		}
		Collections.shuffle(images, new java.util.Random(seed ^ RANDOM_MODE_WAND_VISUAL_SEED));
		return images.get(index);
	}

	private static int randomModeWandIndex(Class<?> cl) {
		return Arrays.asList(RANDOM_MODE_WAND_CLASSES).indexOf(cl);
	}

	private static String randomModeVisualNameKey(int image) {
		if (image == ItemSpriteSheet.WAND_BLAST_WAVE)      return "random_visual_blast_wave";
		if (image == ItemSpriteSheet.WAND_CORROSION)       return "random_visual_corrosion";
		if (image == ItemSpriteSheet.WAND_CORRUPTION)      return "random_visual_corruption";
		if (image == ItemSpriteSheet.WAND_DISINTEGRATION)  return "random_visual_disintegration";
		if (image == ItemSpriteSheet.WAND_FIREBOLT)        return "random_visual_firebolt";
		if (image == ItemSpriteSheet.WAND_FROST)           return "random_visual_frost";
		if (image == ItemSpriteSheet.WAND_LIGHTNING)       return "random_visual_lightning";
		if (image == ItemSpriteSheet.WAND_LIVING_EARTH)    return "random_visual_living_earth";
		if (image == ItemSpriteSheet.WAND_MAGIC_MISSILE)   return "random_visual_magic_missile";
		if (image == ItemSpriteSheet.WAND_PRISMATIC_LIGHT) return "random_visual_prismatic_light";
		if (image == ItemSpriteSheet.WAND_REGROWTH)        return "random_visual_regrowth";
		if (image == ItemSpriteSheet.WAND_TRANSFUSION)     return "random_visual_transfusion";
		if (image == ItemSpriteSheet.WAND_WARDING)         return "random_visual_warding";
		return "random_visual_magic_missile";
	}
	
	@Override
	public void reset() {
		super.reset();
		usesLeftToID = USES_TO_ID;
		availableUsesToID = USES_TO_ID/2f;
	}

	public int collisionProperties(int target){
		if (cursed)     return Ballistica.MAGIC_BOLT;
		else            return collisionProperties;
	}

	public static class PlaceHolder extends Wand {

		{
			image = ItemSpriteSheet.WAND_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			return item instanceof Wand;
		}

		@Override
		public void onZap(Ballistica attack) {}
		public void onHit(MagesStaff staff, Char attacker, Char defender, int damage) {}

		@Override
		public String info() {
			return "";
		}
	}
	
	protected static CellSelector.Listener zapper = new  CellSelector.Listener() {
		
		@Override
		public void onSelect( Integer target ) {
			if (WarCommander.protects(curUser)) return;
			
			if (target != null) {
				
				//FIXME this safety check shouldn't be necessary
				//it would be better to eliminate the curItem static variable.
				final Wand curWand;
				if (curItem instanceof Wand) {
					curWand = (Wand) Wand.curItem;
				} else {
					return;
				}

				final Ballistica shot = new Ballistica( curUser.pos, target, curWand.collisionProperties(target));
				int cell = shot.collisionPos;
				if (target == curUser.pos || cell == curUser.pos) {
					if (target == curUser.pos && curUser.hasTalent(Talent.SHIELD_BATTERY)){

						if (curUser.buff(MagicImmune.class) != null){
							GLog.w( Messages.get(Wand.class, "no_magic") );
							return;
						}

						if (curWand.usableCharges() == 0){
							GLog.w( Messages.get(Wand.class, "fizzles") );
							return;
						}

						int spentCharges = curWand.usableCharges();
						float shield = curUser.HT * (0.04f * spentCharges);
						if (curUser.pointsInTalent(Talent.SHIELD_BATTERY) == 2) shield *= 1.5f;
						Buff.affect(curUser, Barrier.class).setShield(Math.round(shield));
						curUser.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(Math.round(shield)), FloatingText.SHIELDING);
						curWand.curCharges -= spentCharges;
						curUser.sprite.operate(curUser.pos);
						Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
						ScrollOfRecharging.charge(curUser);
						updateQuickslot();
						curUser.spendAndNext(Actor.TICK);
						return;
					}
					GLog.i( Messages.get(Wand.class, "self_target") );
					return;
				}

				curUser.sprite.zap(cell);


				//attempts to target the cell aimed at if something is there, otherwise targets the collision pos.
				if (Actor.findChar(target) != null)
					QuickSlotButton.target(Actor.findChar(target));
				else
					QuickSlotButton.target(Actor.findChar(cell));
				
				if (curWand.tryToZap(curUser, target)) {
					AgentMinDatasetRecorder.onItemCast(curWand, curUser, target);

                    if(Dungeon.level.distance(curUser.pos, cell) < Dungeon.level.distance(curUser.pos, target)){
                        Talent.onToZap(curUser, cell);
                    }else{
                        Talent.onToZap(curUser, target);
                    }
					curUser.beginRangedAction();
					curWand.beginChaosCast(curUser, target);

					//backup barrier logic
					//This triggers before the wand zap, mostly so the barrier helps vs skeletons
					if (curUser.hasTalent(Talent.BACKUP_BARRIER)
							&& curWand.usableCharges() == curWand.chargesPerCast()
							&& curWand.charger != null && curWand.charger.target == curUser){

						//regular. If hero owns wand but it isn't in belongings it must be in the staff
						if (curUser.heroClass == HeroClass.MAGE && !curUser.belongings.contains(curWand)){
							//grants 3/5 shielding
							int shieldToGive = 1 + 2 * hero.pointsInTalent(Talent.BACKUP_BARRIER);
							Buff.affect(hero, Barrier.class).setShield(shieldToGive);
							hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);

						//metamorphed. Triggers if wand is highest level hero has
						} else if (curUser.heroClass != HeroClass.MAGE) {
							boolean highest = true;
							for (Item i : curUser.belongings.getAllItems(Wand.class)){
								if (i.level() > curWand.level()){
									highest = false;
								}
							}
							if (highest){
								//grants 3/5 shielding
								int shieldToGive = 1 + 2 * hero.pointsInTalent(Talent.BACKUP_BARRIER);
								Buff.affect(hero, Barrier.class).setShield(shieldToGive);
								hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(shieldToGive), FloatingText.SHIELDING);
							}
						}
					}
					
					if (curWand.cursed){
						curWand.beginZapHitCollection();
						if (!curWand.cursedKnown){
							GLog.n(Messages.get(Wand.class, "curse_discover", curWand.name()));
						}
						CursedWand.cursedZap(curWand,
								curUser,
								new Ballistica(curUser.pos, target, Ballistica.MAGIC_BOLT),
								new Callback() {
									@Override
									public void call() {
										if (curWand.cancelProtectedZap()) return;
										curWand.completeZapHitCollection(curUser);
										curWand.wandUsed();
									}
								});
					} else {
						final Hero acceptedCaster = curUser;
						final com.shatteredpixel.shatteredpixeldungeon.levels.Level acceptedFloor = Dungeon.level;
						curWand.fx(shot, new Callback() {
							public void call() {
								if (curWand.cancelProtectedZap()) return;
								curWand.beginZapHitCollection();
								curWand.applyZapEffect(shot, Dungeon.level == acceptedFloor ? acceptedCaster : null);
								if (Random.Float() < WondrousResin.extraCurseEffectChance()){
									WondrousResin.forcePositive = true;
									CursedWand.cursedZap(curWand,
											curUser,
											new Ballistica(curUser.pos, target, Ballistica.MAGIC_BOLT),
											new Callback() {
												@Override
												public void call() {
													WondrousResin.forcePositive = false;
													if (curWand.cancelProtectedZap()) return;
													curWand.completeZapHitCollection(curUser);
													curWand.wandUsed();
												}
											});
									} else {
										curWand.completeZapHitCollection(curUser);
										curWand.wandUsed();
								}
							}
						});

					}
					curWand.cursedKnown = true;
					
				}
				
			}
		}
		
		@Override
		public String prompt() {
			return Messages.get(Wand.class, "prompt");
		}
	};
	
	public class Charger extends Buff {
		
		private static final float BASE_CHARGE_DELAY = 10f;
		private static final float SCALING_CHARGE_ADDITION = 40f;
		private static final float NORMAL_SCALE_FACTOR = 0.875f;

		public static final float CHARGE_BUFF_BONUS = 0.25f;

		float scalingFactor = NORMAL_SCALE_FACTOR;

		@Override
		public boolean attachTo( Char target ) {
			if (super.attachTo( target )) {
				//if we're loading in and the hero has partially spent a turn, delay for 1 turn
				if (target instanceof Hero && hero == null && cooldown() == 0 && target.cooldown() > 0) {
					spend(TICK);
				}
				return true;
			}
			return false;
		}
		
		@Override
		public boolean act() {
			int capacity = effectiveMaxCharges();
			if (curCharges < capacity && target.buff(MagicImmune.class) == null)
				recharge(capacity);
			
			while (partialCharge >= 1 && curCharges < capacity) {
				partialCharge--;
				curCharges++;
				updateQuickslot();
			}
			
			if (curCharges == capacity){
				partialCharge = 0;
			}
			
			spend( TICK );
			
			return true;
		}

		private void recharge(int capacity){
			float chargeBefore = partialCharge;
			int missingCharges = capacity - curCharges;
			missingCharges = Math.max(0, missingCharges);

			float turnsToCharge = (float) (BASE_CHARGE_DELAY
					+ (SCALING_CHARGE_ADDITION * Math.pow(scalingFactor, missingCharges)));
			float gainCharge=1f/turnsToCharge;
			if(hero.hasTalent(Talent.EXTREME_CASTING)){
				gainCharge*=1f-0.10f*hero.pointsInTalent(Talent.EXTREME_CASTING);
			}
			if(hero.hasTalent(Talent.LIGHT_READING) && hero.heroClass!=HeroClass.CLERIC){
				gainCharge*=1f+0.2f/3*hero.pointsInTalent(Talent.LIGHT_READING);
			}
			//MagicFeather
			MagicFeather feather = TrinketEffects.activeSource(Dungeon.hero, MagicFeather.class);
			if (feather != null) {
				gainCharge*=1f+0.075f*(1+feather.buffedLvl());
			}
			Momentum momentum = target.buff(Momentum.class);
			if (momentum != null) {
				gainCharge *= momentum.wandChargeMultiplier();
			}
			if (Regeneration.regenOn())
				partialCharge += (gainCharge) * RingOfEnergy.wandChargeMultiplier(target);
			for (Recharging bonus : target.buffs(Recharging.class)){
				if (bonus != null && bonus.remainder() > 0f) {
					partialCharge += CHARGE_BUFF_BONUS * bonus.remainder();
				}
			}
			// Scale this cycle's natural and bonus increments once, not stored or immediate charge.
			partialCharge = chargeBefore + (partialCharge - chargeBefore)
					* com.shatteredpixel.shatteredpixeldungeon.actors.buffs.returnboss.MagicDisruption.multiplier(target);
		}
		
		public Wand wand(){
			return Wand.this;
		}

		public void gainCharge(float charge){
			int capacity = effectiveMaxCharges();
			if (curCharges < capacity) {
				partialCharge += charge;
				while (partialCharge >= 1f) {
					curCharges++;
					partialCharge--;
				}
				if (curCharges >= capacity){
					partialCharge = 0;
					curCharges = capacity;
				}
				updateQuickslot();
			}
		}

		private void setScaleFactor(float value){
			this.scalingFactor = value;
		}
	}
}
