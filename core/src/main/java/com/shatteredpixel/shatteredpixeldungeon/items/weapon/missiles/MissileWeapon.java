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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarCommander;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.WarVictory;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Berserk;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightEquipmentSeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Momentum;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ninja_Energy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.RevealedArea;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.AscendedForm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.KnightsLance;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinDatasetRecorder;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.GenerationPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Shuriken_Box;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.MagicalHolster;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfSharpshooting;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ParchmentScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ShardOfOblivion;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TwinDemonEyes;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfDisintegration;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.CrystalState;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.curses.Explosive;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Projecting;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.TwoHandedGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.InventoryPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

abstract public class MissileWeapon extends Weapon {

	/** Caller-owned validity at the native item impact boundary. */
	public interface ExecutionValidity {
		boolean isValid();
	}

	public interface Completion {
		void complete(boolean cancelled);
	}

	public static final class SourceScope implements Bundlable {
		private int ownerID;
		private String encounterToken;
		private int waveIndex;
		private int casterID;
		private long heldLoanID;

		public SourceScope() { this(0, null, -1, 0, 0L); }

		@Override public void storeInBundle(Bundle bundle) {
			bundle.put("schema", 1);
			bundle.put("owner_id", ownerID);
			bundle.put("encounter_token", encounterToken);
			bundle.put("wave_index", waveIndex);
			bundle.put("caster_id", casterID);
			bundle.put("held_loan_id", heldLoanID);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			ownerID = casterID = 0;
			encounterToken = null;
			waveIndex = -1;
			heldLoanID = 0;
			for (String key : new String[]{"schema", "owner_id", "encounter_token", "wave_index", "caster_id", "held_loan_id"}) {
				if (!bundle.contains(key)) return;
			}
			if (bundle.getInt("schema") != 1) return;
			ownerID = bundle.getInt("owner_id");
			encounterToken = bundle.getString("encounter_token");
			waveIndex = bundle.getInt("wave_index");
			casterID = bundle.getInt("caster_id");
			heldLoanID = bundle.getLong("held_loan_id");
		}

		public SourceScope(int ownerID, String encounterToken, int waveIndex, int casterID, long heldLoanID) {
			this.ownerID = ownerID;
			this.encounterToken = encounterToken;
			this.waveIndex = waveIndex;
			this.casterID = casterID;
			this.heldLoanID = heldLoanID;
		}

		public int ownerId() { return ownerID; }
		public String encounterToken() { return encounterToken; }
		public int waveIndex() { return waveIndex; }
		public int casterId() { return casterID; }
		public long heldLoanId() { return heldLoanID; }

		public boolean isWellFormed() {
			return ownerID > 0 && encounterToken != null && !encounterToken.isEmpty()
					&& waveIndex >= 0 && casterID > 0 && heldLoanID > 0;
		}

		SourceScope snapshot() {
			return new SourceScope(ownerID, encounterToken, waveIndex, casterID, heldLoanID);
		}

		@Override public boolean equals(Object other) {
			if (!(other instanceof SourceScope)) return false;
			SourceScope scope = (SourceScope) other;
			return ownerID == scope.ownerID && waveIndex == scope.waveIndex && casterID == scope.casterID
					&& heldLoanID == scope.heldLoanID && java.util.Objects.equals(encounterToken, scope.encounterToken);
		}

		@Override public int hashCode() {
			return java.util.Objects.hash(ownerID, encounterToken, waveIndex, casterID, heldLoanID);
		}
	}

	public interface SourceValidity {
		boolean isValid(SourceScope source, Char caster,
				com.shatteredpixel.shatteredpixeldungeon.levels.Level level);
	}

	/** One noncollectible native item use; it never owns the caller's action timing. */
	public static final class CharExecution {
		private final Char caster;
		private final int effectiveLevel;
		private final int targetCell;
		private final com.shatteredpixel.shatteredpixeldungeon.levels.Level sourceLevel;
		private final int sourceDepth;
		private final int sourceBranch;
		private final ExecutionValidity validity;
		private final boolean scoped;
		private final SourceScope sourceScope;
		private final SourceValidity sourceValidity;
		private Completion completion;
		private final MissileWeapon projectile;
		private boolean entering;
		private boolean started;
		private boolean finished;
		private boolean continuationAttack;
		private NativeContinuation continuation;

		private CharExecution(MissileWeapon source, Char caster, int effectiveLevel, int targetCell,
				ExecutionValidity validity, Completion completion) {
			this(source, caster, effectiveLevel, targetCell, validity, false, null, null, completion);
		}

		private CharExecution(MissileWeapon source, Char caster, int effectiveLevel, int targetCell,
				ExecutionValidity validity, boolean scoped, SourceScope sourceScope,
				SourceValidity sourceValidity, Completion completion) {
			this.caster = caster;
			this.effectiveLevel = effectiveLevel;
			this.targetCell = targetCell;
			this.validity = validity;
			this.scoped = scoped;
			this.sourceScope = sourceScope == null ? null : sourceScope.snapshot();
			this.sourceValidity = sourceValidity;
			this.completion = completion;
			sourceLevel = Dungeon.level;
			sourceDepth = Dungeon.depth;
			sourceBranch = Dungeon.branch;
			projectile = (MissileWeapon) source.duplicate();
			if (projectile != null) {
				projectile.charExecution = this;
				projectile.parent = null;
				projectile.sharedEnchantmentSnapshot = null;
				projectile.spawnedForEffect = true;
				projectile.setID = UNASSIGNED_SET_ID;
				projectile.quantity(0);
			}
		}

		private boolean nativeSourceValid() {
			return projectile != null && caster != null && caster.isAlive()
					&& Actor.findById(caster.id()) == caster
					&& sourceLevel != null && Dungeon.level == sourceLevel
					&& Dungeon.depth == sourceDepth && Dungeon.branch == sourceBranch
					&& sourceLevel.insideMap(targetCell);
		}

		private boolean sourceValid() {
			if (!nativeSourceValid() || !projectile.canStartCharExecution(caster)
					|| (projectile.requiresSourceScope() && !scoped)) return false;
			if (scoped) {
				return sourceScope != null && sourceScope.isWellFormed() && sourceScope.casterID == caster.id()
						&& sourceValidity != null && sourceValidity.isValid(sourceScope.snapshot(), caster, sourceLevel)
						&& nativeSourceValid() && projectile.canStartCharExecution(caster);
			}
			return validity != null && validity.isValid() && projectile.canStartCharExecution(caster);
		}

		public void impact() {
			if (finished || started || entering) return;
			entering = true;
			try {
				if (!sourceValid()) {
					finish(true);
					return;
				}
				if (finished) return; // caller validation may re-enter cancellation
				started = true;
				projectile.onThrow(targetCell);
			} catch (RuntimeException | Error failure) {
				try {
					finish(true);
				} catch (RuntimeException | Error completionFailure) {
					if (completionFailure != failure) failure.addSuppressed(completionFailure);
				}
				throw failure;
			} finally {
				entering = false;
			}
			finish(false);
		}

		public void cancel() {
			// A committed native resolution owns its effects; cancellation cannot roll it back.
			if (!started) finish(true);
		}

		private void finish(boolean cancelled) {
			if (finished) return;
			finished = true;
			Completion done = completion;
			completion = null;
			if (done != null) done.complete(cancelled);
		}

		/** Only the synchronous native delegate may install this context on its actual caster. */
		public boolean canAttackFrom(Char source) {
			return source == caster && ((started && !finished) || continuationAttack);
		}

		public int damageRoll() {
			return projectile.damageRoll(caster);
		}

		public float accuracyFactor(Char target) {
			return projectile.accuracyFactor(caster, target);
		}

		public int proc(Char target, int damage) {
			return projectile.proc(caster, target, damage);
		}

		/** Final native death evidence, delivered only while this actual attack is bound. */
		public void onNativeDeath(Char deceased, Object cause) {
			if (cause == caster && canAttackFrom(caster)) projectile.onNativeDeath(caster, deceased, cause);
		}

		/** Rebind only the decoded execution snapshot; initial use is already finished. */
		private CharExecution(MissileWeapon projectile, Char caster, int effectiveLevel, int targetCell,
				com.shatteredpixel.shatteredpixeldungeon.levels.Level sourceLevel, int depth, int branch,
				SourceScope source, SourceValidity sourceValidity) {
			this.projectile = projectile;
			this.caster = caster;
			this.effectiveLevel = effectiveLevel;
			this.targetCell = targetCell;
			this.sourceLevel = sourceLevel;
			this.sourceDepth = depth;
			this.sourceBranch = branch;
			this.validity = null;
			this.scoped = true;
			this.sourceScope = source.snapshot();
			this.sourceValidity = sourceValidity;
			started = finished = true;
			projectile.charExecution = this;
			projectile.parent = null;
			projectile.sharedEnchantmentSnapshot = null;
			projectile.spawnedForEffect = true;
			projectile.setID = UNASSIGNED_SET_ID;
			projectile.quantity(0);
		}
	}

	/** Runtime permission for one committed native return, never an actor or a second item. */
	protected static final class NativeContinuation {
		private final CharExecution execution;
		private boolean retired;
		private boolean attackClaimed;

		private NativeContinuation(CharExecution execution) { this.execution = execution; }

		SourceScope sourceScope() { return execution.sourceScope.snapshot(); }
		int effectiveLevel() { return execution.effectiveLevel; }

		boolean hasSource() { return !retired && execution.nativeSourceValid(); }

		boolean isValid() { return !retired && execution.sourceValid() && !retired; }

		boolean shoot(Char target) {
			if (retired || attackClaimed) return false;
			attackClaimed = true; // claim before caller authorization can re-enter
			if (!isValid()) return false;
			boolean previous = execution.continuationAttack;
			execution.continuationAttack = true;
			try {
				return execution.caster.attackWithMissileExecution(target, execution);
			} finally {
				execution.continuationAttack = previous;
			}
		}

		void retire() { retired = true; }
	}

	private transient CharExecution charExecution;

	public CharExecution prepareCharExecution(Char caster, int effectiveLevel, int targetCell,
			ExecutionValidity validity, Completion completion) {
		return new CharExecution(this, caster, effectiveLevel, targetCell, validity, completion);
	}

	public CharExecution prepareCharExecution(Char caster, int effectiveLevel, int targetCell,
			SourceScope source, SourceValidity validity, Completion completion) {
		return new CharExecution(this, caster, effectiveLevel, targetCell, null, true, source, validity, completion);
	}

	protected boolean requiresSourceScope() { return false; }

	protected final SourceScope executionSourceScope() {
		return charExecution != null && charExecution.scoped && charExecution.sourceScope != null
				? charExecution.sourceScope.snapshot() : null;
	}

	protected final boolean isExecutionSourceValid() {
		return charExecution != null && charExecution.scoped && charExecution.sourceValid();
	}

	protected boolean canStartCharExecution(Char caster) { return true; }

	protected void onNativeDeath(Char caster, Char deceased, Object cause) { }

	protected final NativeContinuation retainNativeContinuation() {
		if (charExecution == null || !charExecution.started || charExecution.finished) return null;
		if (charExecution.continuation == null) charExecution.continuation = new NativeContinuation(charExecution);
		return charExecution.continuation;
	}

	protected final NativeContinuation restoreNativeContinuation(Char caster, int effectiveLevel, int targetCell,
			com.shatteredpixel.shatteredpixeldungeon.levels.Level level, int depth, int branch,
			SourceScope source, SourceValidity validity) {
		CharExecution restored = new CharExecution(this, caster, effectiveLevel, targetCell, level, depth, branch, source, validity);
		restored.continuation = new NativeContinuation(restored);
		return restored.continuation;
	}

	protected final Char executionCaster() {
		return charExecution != null ? charExecution.caster : curUser;
	}

	protected final boolean isContextualExecution() {
		return charExecution != null;
	}

	protected final boolean shootNative(Char target) {
		return charExecution != null
				? charExecution.caster.attackWithMissileExecution(target, charExecution)
				: curUser.shoot(target, this);
	}

	{
		stackable = true;
		quantity = defaultQuantity();
		
		bones = true;

		defaultAction = AC_THROW;
		usesTargeting = true;
	}

	public static final long UNASSIGNED_SET_ID = Long.MIN_VALUE;
	public static final float CRYSTAL_MAX_DURABILITY = 50f;

	public float crystalDurabilityCapacity() {
		float cost = durabilityPerUse(trueLevel());
		return cost <= 0f ? CRYSTAL_MAX_DURABILITY
				: Math.min(CRYSTAL_MAX_DURABILITY, Math.max(1f, (float) Math.ceil(MAX_DURABILITY / cost)));
	}

	@Override
	protected float crystalMaxDurability() {
		return crystalDurabilityCapacity();
	}
	private static final SecureRandom SET_ID_RANDOM = new SecureRandom();

	public long setID = newSetID();

	/*
	 * The bow's shared enchantment is resolved once for each physical throw.
	 * It is deliberately transient: it describes an attack in progress, not
	 * an item property that should be saved or shown in inventory information.
	 */
	private SharedEnchantmentSnapshot sharedEnchantmentSnapshot;
	private transient boolean crystalSourceWearHandled;

	static final class SharedEnchantmentSnapshot {
		private final Weapon.Enchantment enchantment;
		private final Weapon sourceWeapon;

		private SharedEnchantmentSnapshot(Weapon.Enchantment enchantment, Weapon sourceWeapon) {
			this.enchantment = enchantment;
			this.sourceWeapon = sourceWeapon;
		}

		boolean matches(Class<? extends Weapon.Enchantment> type) {
			return enchantment != null && enchantment.getClass() == type;
		}
	}

	static boolean sharedEnchantmentRollSucceeds(int talentPoints, int roll) {
		return talentPoints > 0 && roll >= 0 && roll < 3 && roll < talentPoints;
	}

	static SharedEnchantmentSnapshot createSharedEnchantmentSnapshot(
			Weapon.Enchantment enchantment, int talentPoints, int roll) {
		return createSharedEnchantmentSnapshot(enchantment, null, talentPoints, roll);
	}

	static SharedEnchantmentSnapshot createSharedEnchantmentSnapshot(
			Weapon.Enchantment enchantment, Weapon sourceWeapon, int talentPoints, int roll) {
		return enchantment != null && sharedEnchantmentRollSucceeds(talentPoints, roll)
				? new SharedEnchantmentSnapshot(enchantment, sourceWeapon) : null;
	}

	private void prepareSharedEnchantment(Hero user) {
		sharedEnchantmentSnapshot = null;
		if (user == null || user != Dungeon.hero || this instanceof SpiritBow.SpiritArrow
				|| user.buff(MagicImmune.class) != null
				|| HungerKnightEquipmentSeal.isActive(user)) {
			return;
		}

		SpiritBow bow = user.belongings.getItem(SpiritBow.class);
		int talentPoints = user.pointsInTalent(Talent.SHARED_ENCHANTMENT);
		if (bow != null && bow.enchantment != null && talentPoints > 0) {
			sharedEnchantmentSnapshot = createSharedEnchantmentSnapshot(
					bow.enchantment, bow, talentPoints, Random.Int(3));
		}
	}

	private void clearSharedEnchantment() {
		sharedEnchantmentSnapshot = null;
	}

	protected final boolean hasSharedEnchantment(Class<? extends Weapon.Enchantment> type,
			Char owner) {
		return owner == Dungeon.hero && owner != null
				&& owner.buff(MagicImmune.class) == null
				&& !HungerKnightEquipmentSeal.isActive(owner)
				&& sharedEnchantmentSnapshot != null
				&& sharedEnchantmentSnapshot.matches(type);
	}

	//whether or not this instance of the item exists purely to trigger its effect. i.e. no dropping
	public boolean spawnedForEffect = false;
	//A phantom projectile repeats the attack pipeline without recursively spawning another phantom.
	protected boolean phantomProjectile = false;

	public enum QianfaVolleyMode {
		STACK,
		REPEAT_THREE,
		REPEAT_RESOURCE
	}

	public interface QianfaRepeatProjectile {
	}

	public QianfaVolleyMode qianfaVolleyMode() {
		return this instanceof QianfaRepeatProjectile
				? QianfaVolleyMode.REPEAT_THREE
				: QianfaVolleyMode.STACK;
	}

	/** Number of effect-only projectiles available to a resource-backed volley. */
	public int qianfaResourceCount() {
		return 1;
	}

	/** Called only after targeting and projectile validation, immediately before launch. */
	protected boolean beginProjectileLaunch(Hero user) {
		return true;
	}

	public static int qianfaVolleyCount(MissileWeapon weapon, int talentPoints,
			int roll, boolean hasCharTarget) {
		if (weapon == null || !hasCharTarget || talentPoints <= 0 || roll >= talentPoints) {
			return 1;
		}
		if (weapon.qianfaVolleyMode() == QianfaVolleyMode.REPEAT_THREE) {
			return 3;
		} else if (weapon.qianfaVolleyMode() == QianfaVolleyMode.REPEAT_RESOURCE) {
			return Math.max(1, weapon.qianfaResourceCount());
		}
		return Math.max(1, weapon.quantity());
	}

	public static int phantomShooterChance(int talentPoints) {
		return Math.min(3, Math.max(0, talentPoints)) * 15;
	}

	public static boolean shouldTriggerPhantomShooter(int talentPoints, int roll) {
		return roll >= 0 && roll < phantomShooterChance(talentPoints);
	}

	protected final MissileWeapon markAsPhantom(MissileWeapon projectile) {
		if (projectile != null) {
			projectile.phantomProjectile = true;
			projectile.spawnedForEffect = true;
			projectile.parent = null;
		}
		return projectile;
	}

	protected MissileWeapon createPhantomProjectile() {
		Item item = duplicate();
		if (!(item instanceof MissileWeapon)) {
			return null;
		}
		item.quantity(0);
		return markAsPhantom((MissileWeapon) item);
	}

	protected boolean sticky = true;
	
	public static final float MAX_DURABILITY = 100;
	public static final int DURABILITY_WARNING_USES = 3;
	protected float durability = MAX_DURABILITY;
	//Crystal stacks represent per-item wear; keep that representation if re-enchanted.
	private boolean averagedDurability;

	public static int remainingDurabilityUses(float durability, float durabilityPerUse) {
		if (durabilityPerUse <= 0f) return Integer.MAX_VALUE;
		return Math.max(0, (int) Math.ceil(Math.max(0f, durability) / durabilityPerUse));
	}

	public static int durabilityWarningThreshold(float durabilityPerUse) {
		if (durabilityPerUse <= 0f) return 0;
		int maxUses = remainingDurabilityUses(MAX_DURABILITY, durabilityPerUse);
		return maxUses <= 1 ? 0 : Math.min(DURABILITY_WARNING_USES, maxUses - 1);
	}

	public static boolean isNearBreaking(float durability, float durabilityPerUse) {
		int threshold = durabilityWarningThreshold(durabilityPerUse);
		int remaining = remainingDurabilityUses(durability, durabilityPerUse);
		return threshold > 0 && remaining > 0 && remaining <= threshold;
	}

	public static boolean crossedDurabilityWarning(float durabilityBefore,
			float durabilityAfter, float durabilityPerUse) {
		if (durabilityAfter >= durabilityBefore) return false;
		int threshold = durabilityWarningThreshold(durabilityPerUse);
		if (threshold <= 0) return false;
		int usesBefore = remainingDurabilityUses(durabilityBefore, durabilityPerUse);
		int usesAfter = remainingDurabilityUses(durabilityAfter, durabilityPerUse);
		return usesBefore > threshold && usesAfter > 0 && usesAfter <= threshold;
	}

	/**
	 * Validates a throw that is triggered by another throw, such as Qianfa or
	 * Phantom Shooter. This must not perform targeting or consume an action.
	 */
	protected boolean canPerformTriggeredThrow(Hero user, Char target, boolean notify) {
		return true;
	}
	protected float baseUses = 10;
	
	public boolean holster;
	
	//used to reduce durability from the source weapon stack, rather than the one being thrown.
	public MissileWeapon parent;
	
	public int tier;

	protected int usesToID(){
		return 10; //half of a melee weapon
	}

	@Override
	public int min() {
		if (charExecution != null) return Math.max(0, min(charExecution.effectiveLevel));
		if (hasNativeExecutionContext()) return Math.max(0, min(buffedLvl()));
		if (hero != null){
			int ringBonus = benefitsFromSharpshooting()
					? RingOfSharpshooting.levelDamageBonus(hero) : 0;
			return Math.max(0, min(buffedLvl() + ringBonus));
		} else {
			return Math.max(0 , min( buffedLvl() ));
		}
	}
	
	@Override
	public int min(int lvl) {
		return  2 * tier +                      //base
				(tier == 1 ? lvl : 2*lvl);      //level scaling
	}
	
	@Override
	public int max() {
		if (charExecution != null) return Math.max(0, max(charExecution.effectiveLevel));
		if (hasNativeExecutionContext()) return Math.max(0, max(buffedLvl()));
		if (hero != null){
			int ringBonus = benefitsFromSharpshooting()
					? RingOfSharpshooting.levelDamageBonus(hero) : 0;
			return Math.max(0, max(buffedLvl() + ringBonus));
		} else {
			return Math.max(0 , max( buffedLvl() ));
		}
	}

	public boolean benefitsFromSharpshooting() {
		return true;
	}
	
	@Override
	public int max(int lvl) {
		return  5 * tier +                      //base
				tier*lvl;                       //level scaling
	}
	
	public int STRReq(int lvl){
		int req = STRReq(tier, lvl) - 1; //1 less str than normal for their tier
		if (masteryPotionBonus){
			req -= 2;
		}
		return req;
	}

	//use the parent item if this has been thrown from a parent
	public int buffedLvl(){
		if (charExecution != null) return charExecution.effectiveLevel;
		if (hasNativeExecutionContext()) return super.buffedLvl();
		if (isCrystalExhausted()) return 0;
		int level = parent != null && !hasCrystalEnchantment()
				? TowerEquipmentRules.readLinkedLevel(this, parent) : super.buffedLvl();
		if (hero != null && hero.hasTalent(Talent.LIGHT_BOX) && hero.buff(Talent.LightBox.class) != null) {
			level += hero.pointsInTalent(Talent.LIGHT_BOX);
		}
		return effectiveWeaponLevel(level);
	}

	public Item upgrade( boolean enchant ) {
		if (!bundleRestoring) {
			ensureSetIDAssigned();
			durability = MAX_DURABILITY;
			extraThrownLeft = false;
			quantity = defaultQuantity();
			UpgradedSetTracker.setCanonicalLevel(Dungeon.hero, this, trueLevel()+1);
		}
		//thrown weapons don't get curse weakened
		boolean wasCursed = cursed;
		super.upgrade( enchant );
		if (hasCrystalEnchantment()) setCrystalDurability(crystalDurabilityCapacity());
		if (wasCursed && hasCurseEnchant()){
			cursed = wasCursed;
		}
		sanitizeAfterUpgrade();
		return this;
	}

	@Override
	//FIXME some logic here assumes the items are in the player's inventory. Might need to adjust
	public Item upgrade() {
		if (!bundleRestoring) {
			ensureSetIDAssigned();
			durability = MAX_DURABILITY;
			extraThrownLeft = false;
			quantity = defaultQuantity();
			UpgradedSetTracker.setCanonicalLevel(Dungeon.hero, this, trueLevel()+1);
		}
		Item upgraded = super.upgrade();
		if (hasCrystalEnchantment()) setCrystalDurability(crystalDurabilityCapacity());
		return upgraded;
	}

	@Override
	public void recordUpgradeScrollUse() {
		if (Dungeon.hero != null && hasAssignedSetID()) {
			UpgradedSetTracker.recordUpgradeScrollUse(Dungeon.hero, this);
		} else {
			super.recordUpgradeScrollUse();
		}
	}

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		actions.remove( AC_EQUIP );
		return actions;
	}
	
	@Override
	public boolean collect(Bag container) {
		if (isContextualExecution()) return false;
		if (container != null && container.owner instanceof Hero){
			ensureSetIDAssigned();
			if (!UpgradedSetTracker.pickupValid((Hero) container.owner, this)) {
				logDust(this);
				quantity(0);
				return true;
			}
		}
		if (container instanceof MagicalHolster) holster = true;
		boolean collected = super.collect(container);
		if (collected && container != null && container.owner instanceof Hero) {
			sanitizeInventorySets((Hero) container.owner, this);
		}
		return collected;
	}

	@Override
	public boolean isSimilar( Item item ) {
		if (!hasSameExtractionRaidOrigin(item) || !(item instanceof MissileWeapon)) return false;
		MissileWeapon other = (MissileWeapon) item;
		if (!usesIndependentSetID() || !other.usesIndependentSetID()){
			return getClass() == other.getClass() && trueLevel() == other.trueLevel();
		}

		boolean thisAssigned = hasAssignedSetID();
		boolean otherAssigned = other.hasAssignedSetID();
		return thisAssigned && otherAssigned && setID == other.setID;
	}

	/** Identifies all backpack missiles in the same independently tracked set. */
	public static void identifyMatchingBackpackSet(MissileWeapon source) {
		if (source == null || Dungeon.hero == null || Dungeon.hero.belongings == null
				|| !source.hasAssignedSetID()) {
			return;
		}
		identifyMatchingBackpackSet(Dungeon.hero.belongings.backpack, source);
	}

	private static void identifyMatchingBackpackSet(Bag bag, MissileWeapon source) {
		if (bag == null) return;
		for (Item item : bag.items.toArray(new Item[0])) {
			if (item instanceof MissileWeapon) {
				MissileWeapon missile = (MissileWeapon) item;
				if (missile != source && missile.hasAssignedSetID()
						&& missile.setID == source.setID) {
					missile.identify();
					Badges.validateItemLevelAquired(missile);
				}
			} else if (item instanceof Bag) {
				identifyMatchingBackpackSet((Bag) item, source);
			}
		}
	}

	@Override
	protected void onCollectedByMerge(Item destination, int sourceQuantityBefore,
			int destinationQuantityBefore) {
		if (!bundleRestoring && collectionLoss(sourceQuantityBefore, destinationQuantityBefore,
				quantity, destination.quantity()) > 0) {
			logDuplicateDust(this);
		}
	}

	static int collectionLoss(int sourceQuantityBefore, int destinationQuantityBefore,
			int sourceQuantityAfter, int destinationQuantityAfter) {
		return Math.max(0, sourceQuantityBefore + destinationQuantityBefore
				- sourceQuantityAfter - destinationQuantityAfter);
	}
	
	@Override
	public int throwPos(Hero user, int dst) {

		int penetration = user.pointsInTalent(Talent.ARROW_PENETRATION);
		int reach = penetration >= 2 ? 12 : penetration == 1 ? 8 : 0;
		if (user.pointsInTalent(Talent.HUNTING_TECHNIQUE) >= 2) {
			int extraReach = user.hasAccumulatedReach() ? 1 : 0;
			extraReach += KnightsLance.reachBonus(user);
			if (user.buff(AscendedForm.AscendBuff.class) != null) extraReach += 2;
			Berserk rage = user.buff(Berserk.class);
			if (rage != null && rage.isBerserking() && user.hasTalent(Talent.BLOODTHIRSTY_BERSERK)) extraReach++;

			KindOfWeapon staff = user.belongings.weapon();
			if (!(staff instanceof MagesStaff)) staff = user.belongings.secondWep();
			if (staff instanceof MagesStaff) {
				MagesStaff equipped = (MagesStaff) staff;
				if (user.hasTalent(Talent.LONG_ARM)) {
					extraReach += MagesStaff.longArmReachBonus(user.STR() - equipped.STRReq(),
							user.pointsInTalent(Talent.LONG_ARM));
				}
				if (user.subClass.is(HeroSubClass.BATTLEMAGE) && equipped.wand() instanceof WandOfDisintegration) {
					extraReach += Math.round(Wand.procChanceMultiplier(user));
				}
			}
			reach = Math.max(reach, 4 * extraReach);
		}

		boolean projecting = hasEnchant(Projecting.class, user);
		if ((reach > 0 || projecting)
				&& (Dungeon.level.passable[dst] || Dungeon.level.avoid[dst] || Actor.findChar(dst) != null)) {
			int distance = Dungeon.level.distance(user.pos, dst);
			if (reach > 0 && distance <= reach) return dst;
			if (projecting && distance <= Math.round(4 * Enchantment.genericProcChanceMultiplier(user))) return dst;
		}
		return super.throwPos(user, dst);
	}

	@Override
	public void cast(final Hero user, final int dst) {
		if (WarCommander.protects(user)) return;
		clearSharedEnchantment();
		prepareSharedEnchantment(user);
		final int cell = throwPos(user, dst);
		final Char enemy = Actor.findChar(cell);
		final boolean hasCharTarget = enemy != null && enemy != user;
		final int talentPoints = user.pointsInTalent(Talent.QIANFA_THROWING);
		final int roll = talentPoints > 0 && hasCharTarget ? Random.Int(10) : 10;
		final int volleyCount = qianfaVolleyCount(this, talentPoints, roll, hasCharTarget);

		if (volleyCount <= 1) {
			if (!beginProjectileLaunch(user)) {
				clearSharedEnchantment();
				return;
			}
			super.cast(user, dst);
			return;
		}

		AgentMinDatasetRecorder.onItemCast(this, user, dst);
		QuickSlotButton.target(enemy);
		float delay = castDelay(user, cell) + TwoHandedGreatsword.extraActionDelay(user);
		castQianfaVolley(user, enemy, cell, volleyCount, delay);
	}

	private void castQianfaVolley(Hero user, Char enemy, int firstCell,
			int volleyCount, float delay) {
		user.beginRangedAction();
		new QianfaVolley(user, enemy, firstCell, volleyCount, delay).launchNext();
	}

	private final class QianfaVolley {

		private final Hero user;
		private final Char enemy;
		private final int firstCell;
		private final float delay;
		private int remaining;
		private boolean firstShot = true;
		private Actor continuationActor;

		private QianfaVolley(Hero user, Char enemy, int firstCell,
				int volleyCount, float delay) {
			this.user = user;
			this.enemy = enemy;
			this.firstCell = firstCell;
			this.remaining = volleyCount;
			this.delay = delay;
		}

		private boolean cancelProtectedVolley() {
			if (!WarCommander.protects(user)) return false;
			MissileWeapon.this.clearSharedEnchantment();
			if (continuationActor != null) releaseContinuationActor(); else user.next();
			return true;
		}

		private void launchNext() {
			if (cancelProtectedVolley()) return;
			if (remaining <= 0 || enemy == null || !enemy.isAlive()) {
				MissileWeapon.this.clearSharedEnchantment();
				finishQianfaVolley(user, delay);
				releaseContinuationActor();
				return;
			}
			if (!MissileWeapon.this.canPerformTriggeredThrow(user, enemy, true)) {
				MissileWeapon.this.clearSharedEnchantment();
				finishQianfaVolley(user, delay);
				releaseContinuationActor();
				return;
			}

			if (!firstShot) {
				MissileWeapon.this.prepareSharedEnchantment(user);
			}
			final int shotCell = firstShot ? firstCell : throwPos(user, enemy.pos);
			firstShot = false;
			if (Actor.findChar(shotCell) != enemy) {
				MissileWeapon.this.clearSharedEnchantment();
				finishQianfaVolley(user, delay);
				releaseContinuationActor();
				return;
			}
			if (!MissileWeapon.this.beginProjectileLaunch(user)) {
				MissileWeapon.this.clearSharedEnchantment();
				finishQianfaVolley(user, delay);
				releaseContinuationActor();
				return;
			}

			user.sprite.zap(shotCell);
			throwSound();
			((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).reset(
					user.sprite, enemy.sprite, MissileWeapon.this, new Callback() {
						@Override
						public void call() {
							if (cancelProtectedVolley()) return;
							curUser = user;
							MissileWeapon projectile = qianfaVolleyMode() == QianfaVolleyMode.STACK
									? detachVolleyProjectile(user)
									: MissileWeapon.this;
							(projectile == null ? MissileWeapon.this : projectile).projectileImpactSound();
							if (projectile != null) {
								projectile.onThrow(shotCell);
								MissileWeapon.this.clearSharedEnchantment();
								remaining--;
							} else {
								MissileWeapon.this.clearSharedEnchantment();
								remaining = 0;
							}

							Actor actorToRelease = continuationActor;
							continuationActor = null;
							if (remaining > 0 && enemy.isAlive()) {
								scheduleNext();
							} else {
								finishQianfaVolley(user, delay);
							}
							if (actorToRelease != null) actorToRelease.next();
						}
					});
		}

		private MissileWeapon detachVolleyProjectile(Hero user) {
			Item detached = MissileWeapon.this.detach(user.belongings.backpack);
			return detached instanceof MissileWeapon ? (MissileWeapon) detached : null;
		}

		private void scheduleNext() {
			Actor.add(new Actor() {
				{
					actPriority = VFX_PRIO - 1;
				}

				@Override
				protected boolean act() {
					continuationActor = this;
					launchNext();
					Actor.removeButKeepCurrent(this);
					return false;
				}
			});
			user.next();
		}

		private void releaseContinuationActor() {
			if (continuationActor != null) {
				Actor actor = continuationActor;
				continuationActor = null;
				actor.next();
			}
		}
	}

	private void finishQianfaVolley(Hero user, float delay) {
		if (user.buff(Talent.LethalMomentumTracker.class) != null) {
			user.buff(Talent.LethalMomentumTracker.class).detach();
			if (WarVictory.heavenPunishment(user)) user.spendAndNext(WarVictory.attackDelay(user, 0f));
			else user.next();
		} else {
			user.spendAndNext(delay);
		}
	}

	@Override
	public float accuracyFactor(Char owner, Char target) {
		float accFactor = super.accuracyFactor(owner, target);

		accFactor *= adjacentAccFactor(owner, target);

		return accFactor;
	}

	protected float adjacentAccFactor(Char owner, Char target){
		if (Dungeon.level.adjacent( owner.pos, target.pos )) {
			if (owner instanceof Hero){
				return (0.5f + 0.25f*((Hero) owner).pointsInTalent(Talent.POINT_BLANK));
			} else {
				return 0.5f;
			}
		} else {
			return 1.5f;
		}
	}

	@Override
	public void doThrow(Hero hero) {
		parent = null; //reset parent before throwing, just in case
		if (((levelKnown && level() > 0) || hasGoodEnchant() || masteryPotionBonus || enchantHardened)
				&& !extraThrownLeft && quantity() == 1 && durabilityLeft() <= durabilityPerUse()){
			GameScene.show(new WndOptions(new ItemSprite(this), Messages.titleCase(title()),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_desc"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_yes"),
					Messages.get(MissileWeapon.class, "break_upgraded_warn_no")){
				@Override
				protected void onSelect(int index) {
					if (index == 0){
						MissileWeapon.super.doThrow(hero);
					} else {
						QuickSlotButton.cancel();
						InventoryPane.cancelTargeting();
					}
				}

				@Override
				public void onBackPressed() {
					super.onBackPressed();
					QuickSlotButton.cancel();
					InventoryPane.cancelTargeting();
				}
			});

		} else {
			super.doThrow(hero);
		}
	}

	@Override
	protected void onThrow( int cell ) {
		MissileWeapon source = parent;
		Crystal.AttackWear crystalWear = prepareCrystalSourceUse();
		Crystal.AttackWear sharedCrystalWear = prepareSharedCrystalSourceUse();
		boolean previousWearHandled = crystalSourceWearHandled;
		crystalSourceWearHandled = true;
		try {
		Char enemy = Actor.findChar( cell );
		if (enemy == null || enemy == executionCaster()) {
			parent = null;

			triggerSeerShot(cell);

			if (!spawnedForEffect) super.onThrow( cell );
		} else {
			if (!shootNative(enemy)) {
				rangedMiss( cell );
			} else {
				consumeCrystalSource(crystalWear);
				consumeCrystalSource(sharedCrystalWear);
				rangedHit( enemy, cell );
				onSuccessfulThrow(enemy);

			}
		}
		} finally {
			crystalSourceWearHandled = previousWearHandled;
			clearSharedEnchantment();
			if (source != null) source.clearSharedEnchantment();
		}
	}

	protected void onSuccessfulThrow(final Char enemy) {
		if (isContextualExecution()) return;
		final Hero user = curUser;
		if (phantomProjectile || user == null || user != Dungeon.hero
				|| enemy == null || !enemy.isAlive()) {
			return;
		}

		TwinDemonEyes.onSuccessfulRangedHit(user, enemy);

		int talentPoints = user.pointsInTalent(Talent.PHANTOM_SHOOTER);
		if (talentPoints <= 0
				|| !shouldTriggerPhantomShooter(talentPoints, Random.Int(100))) {
			return;
		}
		if (!canPerformTriggeredThrow(user, enemy, true)) {
			return;
		}

		MissileWeapon phantom = createPhantomProjectile();
		if (phantom == null) {
			return;
		}
		schedulePhantomThrow(user, enemy, phantom);
	}

	private void schedulePhantomThrow(final Hero user, final Char enemy,
			final MissileWeapon phantom) {
		if (userSpriteUnavailable(user, enemy)) {
			curUser = user;
			phantom.throwSound();
			phantom.projectileImpactSound();
			phantom.prepareSharedEnchantment(user);
			phantom.onThrow(enemy.pos);
			return;
		}

		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				if (!enemy.isAlive() || Actor.findChar(enemy.pos) != enemy) {
					Actor.remove(this);
					return true;
				}
				if (!canPerformTriggeredThrow(user, enemy, true)) {
					Actor.remove(this);
					return true;
				}
				if (userSpriteUnavailable(user, enemy)) {
					curUser = user;
					phantom.throwSound();
					phantom.projectileImpactSound();
					phantom.prepareSharedEnchantment(user);
					phantom.onThrow(enemy.pos);
					Actor.remove(this);
					return true;
				}

				final Actor continuation = this;
				phantom.throwSound();
				((MissileSprite) user.sprite.parent.recycle(MissileSprite.class)).reset(
						user.sprite, enemy.sprite, phantom, new Callback() {
							@Override
							public void call() {
								curUser = user;
								phantom.projectileImpactSound();
								if (enemy.isAlive() && Actor.findChar(enemy.pos) == enemy) {
									phantom.prepareSharedEnchantment(user);
									phantom.onThrow(enemy.pos);
								}
								continuation.next();
							}
						});
				Actor.remove(this);
				return false;
			}
		});
	}

	private boolean userSpriteUnavailable(Hero user, Char enemy) {
		return user.sprite == null || user.sprite.parent == null || enemy.sprite == null;
	}

	protected void triggerSeerShot(int cell) {
		if (isContextualExecution()) return;
		Talent.onRangedAttackLanded(curUser, cell, this);
		if (curUser.hasTalent(Talent.SEER_SHOT)
				&& curUser.heroClass != HeroClass.HUNTRESS
				&& curUser.buff(Talent.SeerShotCooldown.class) == null
				&& Actor.findChar(cell) == null) {
			RevealedArea a = Buff.affect(curUser, RevealedArea.class, 5 * curUser.pointsInTalent(Talent.SEER_SHOT));
			a.depth = Dungeon.depth;
			a.pos = cell;
			Buff.affect(curUser, Talent.SeerShotCooldown.class, 20f);
		}
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		damage = procSharedEnchantment(attacker, defender, damage);

		if ((cursed || hasCurseEnchant()) && !cursedKnown){
			GLog.n(Messages.get(this, "curse_discover"));
		}
		cursedKnown = true;
		if (parent != null) parent.cursedKnown = true;

		//instant ID with the right talent
		if (attacker == Dungeon.hero && Dungeon.hero.pointsInTalent(Talent.HUNTING_INTUITION) == 2 && !((this instanceof Shuriken_Box.SmallShuriken)|| (this instanceof Tatteki.Tamaru) || (this instanceof SpiritBow.SpiritArrow))){
			usesLeftToID = Math.min(usesLeftToID, 0);
			availableUsesToID =  Math.max(usesLeftToID, 0);
		}

		int result = procWeaponEffects(attacker, defender, damage);

		//handle ID progress over parent/child
		if (parent != null && parent.usesLeftToID > usesLeftToID){
			float diff = parent.usesLeftToID - usesLeftToID;
			parent.usesLeftToID -= diff;
			parent.availableUsesToID -= diff;
			if (usesLeftToID <= 0) {
				if (ShardOfOblivion.passiveIDDisabled()){
					parent.setIDReady();
				} else {
					parent.identify();
				}
			}
		}

		if (!isIdentified() && ShardOfOblivion.passiveIDDisabled()){
			Buff.prolong(curUser, ShardOfOblivion.ThrownUseTracker.class, 50f);
		}
		if(attacker == hero && hero.pointsInTalent(Talent.SURPRISE_THROW)>0 && ((Hero) attacker).justMoved){
			result *=1.0f+0.2f* hero.pointsInTalent(Talent.SURPRISE_THROW);
		}

		if(attacker == hero && hero.hasTalent(Talent.STRENGTH_GREATEST)){
			result+=hero.pointsInTalent(Talent.STRENGTH_GREATEST);
		}


		return result;
	}

	protected int procSharedEnchantment(Char attacker, Char defender, int damage) {
		if (attacker == Dungeon.hero && sharedEnchantmentSnapshot != null
				&& attacker.buff(MagicImmune.class) == null
				&& !HungerKnightEquipmentSeal.isActive(attacker)) {
			Weapon effectSource = sharedEnchantmentSnapshot.enchantment instanceof Crystal
					&& sharedEnchantmentSnapshot.sourceWeapon != null
					? sharedEnchantmentSnapshot.sourceWeapon : this;
			return sharedEnchantmentSnapshot.enchantment.proc(effectSource, attacker, defender, damage);
		}
		return damage;
	}

	@Override
	public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
		return hasSharedEnchantment(type, owner) || super.hasEnchant(type, owner);
	}

	@Override
	public Item virtual() {
		Item item = super.virtual();

		((MissileWeapon)item).setID = setID;

		return item;
	}

	public int defaultQuantity(){
		return defaultQuantity(getClass());
	}

	public static int defaultQuantity(Class<?> type) {
		if (RuneString.class.isAssignableFrom(type)) return 1;
		if (com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart.class.isAssignableFrom(type)) return 2;
		return 3;
	}

	//mainly used to track warnings relating to throwing the last upgraded one, not super accurate
	public boolean extraThrownLeft = false;

	@Override
	public Item random() {
		if (Dungeon.generationVersion < GenerationPlan.SHARED_RULES_VERSION) {
			int n = 0;
			if (Random.Int(4) == 0) {
				n++;
				if (Random.Int(5) == 0) n++;
			}
			level(n);
			if (Dungeon.hero != null && Dungeon.hero.randomMode) quantity(Random.chances(new float[]{5, 20, 75}) + 1);
			Random.pushGenerator(Random.Long());
			float effectRoll = Random.Float();
			if (effectRoll < 0.3f * ParchmentScrap.curseChanceMultiplier()) {
				enchant(Enchantment.randomCurse());
				cursed = true;
			} else if (effectRoll >= 1f - (0.1f * ParchmentScrap.enchantChanceMultiplier())) enchant();
			Random.popGenerator();
			return this;
		}
		boolean randomMode = Dungeon.hero != null && Dungeon.hero.randomMode;
		GenerationPlan.Equipment result = GenerationPlan.equipment(
				com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category.MISSILE,
				randomMode, Dungeon.seed, null,
				ParchmentScrap.curseChanceMultiplier(),
				ParchmentScrap.enchantChanceMultiplier(),
				hero != null && hero.pointsInTalent(Talent.KEBI) > 1,
				enchantment == null ? null : enchantment.getClass());
		return result.applyTo(this);
	}

	public String status() {
		//show quantity even when it is 1
		return Integer.toString( quantity );
	}
	
	@Override
	public float castDelay(Char user, int cell) {
		if (Actor.findChar(cell) != null && Actor.findChar(cell) != user){
			float delay = user instanceof Hero && ((Hero) user).justMoved && ((Hero) user).hasTalent(Talent.SURPRISE_THROW)
					? 0f : adjustAttackDelay(user, delayFactor(user));
			return WarVictory.attackDelay(user, delay);
		} else {
			//忍者技能
			if(user instanceof Hero && hero.buff(Ninja_Energy.Throw_Skill.class)!=null && Dungeon.level.water[user.pos]){
				if(hero.buff(Ninja_Energy.Gas_Storage.class)!=null){
					Ninja_Energy.Gas_Storage gas_storage=hero.buff(Ninja_Energy.Gas_Storage.class);
					for(Blob blob:gas_storage.blobs.values()){
						GameScene.add(Blob.seed(cell,10,blob.getClass()));
					}
					gas_storage.detach();
				}
				Ninja_Energy.Throw_Skill b = hero.buff(Ninja_Energy.Throw_Skill.class);
				b.detach();
				Ninja_Energy.NinjaAbility.Throw_Water(user.pos,cell);
			}
			return super.castDelay(user, cell);
		}
	}

	protected void rangedHit( Char enemy, int cell ){
		decrementDurability();
		if (durabilityLeft() > 0 && !spawnedForEffect){
			//attempt to stick the missile weapon to the enemy, just drop it if we can't.
			if ((sticky || enemy instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.quest.vault.VaultBossElemental) && enemy != null && enemy.isActive() && enemy.alignment != Char.Alignment.ALLY){
				PinCushion p = Buff.affect(enemy, PinCushion.class);
				if (p.target == enemy){
					p.stick(this);
					return;
				}
			}
			Heap dropped = Dungeon.level.drop( this, cell );
			if (dropped.sprite != null) {
				dropped.sprite.drop();
			}
		}
	}

	protected void rangedMiss( int cell ) {
		parent = null;
		if (!spawnedForEffect) super.onThrow(cell);
	}

	public float durabilityLeft(){
		return hasCrystalEnchantment() ? crystalDurability() : durability;
	}

	@Override
	public Weapon crystalSourceWeapon() {
		if (hasCrystalEnchantment()) return this;
		if (this instanceof SpiritBow.SpiritArrow) {
			return ((SpiritBow.SpiritArrow) this).sourceBow();
		}
		if (sharedEnchantmentSnapshot != null
				&& sharedEnchantmentSnapshot.enchantment instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal
				&& sharedEnchantmentSnapshot.sourceWeapon != null) {
			return sharedEnchantmentSnapshot.sourceWeapon;
		}
		if (parent != null && parent.hasCrystalEnchantment()) return parent;
		return this;
	}

	public float normalDurabilityLeft() {
		return durability;
	}

	public void setNormalDurability(float value) {
		durability = Math.max(0f, Math.min(MAX_DURABILITY, value));
	}

	public float crystalStartingDurability() {
		float normalDurability = averagedDurability || quantity <= 1 ? durability
				: ((quantity - 1) * MAX_DURABILITY + durability) / quantity;
		return normalDurability * crystalDurabilityCapacity() / MAX_DURABILITY;
	}

	@Override
	public void copyCrystalStateFrom(Weapon source) {
		super.copyCrystalStateFrom(source);
		if (source instanceof MissileWeapon) {
			MissileWeapon missile = (MissileWeapon) source;
			if (missile.hasCrystalEnchantment() || missile.averagedDurability) {
				durability = missile.durability;
				averagedDurability = missile.averagedDurability;
			}
		}
	}

	public void inheritCrystalDurability(float value) {
		averagedDurability = true;
		setNormalDurability(durabilityPerUse(level()) <= 0f ? MAX_DURABILITY : value);
	}

	public void restoreOrdinaryDurability(float value) {
		averagedDurability = false;
		extraThrownLeft = false;
		setNormalDurability(value);
	}

	public void repair( float amount ){
		if (hasCrystalEnchantment()) {
			repairCrystal(amount);
			return;
		}
		durability += amount;
		durability = Math.min(durability, MAX_DURABILITY);
	}

	public void damage( float amount ){
		if (hasCrystalEnchantment()) {
			applyCrystalWear(amount);
			return;
		}
		durability -= amount;
		durability = Math.max(durability, 1); //cannot break from doing this
	}

	public final float durabilityPerUse(){
		return hasCrystalEnchantment() ? 1f : durabilityPerUse(level());
	}

	//classes that add steps onto durabilityPerUse can turn rounding off, to do their own rounding after more logic
	protected boolean useRoundingInDurabilityCalc = true;

	public float durabilityPerUse( int level ){
		float usages = baseUses * (float)(Math.pow(2f, level));

		//+50%/75% durability
		if (Dungeon.hero != null && Dungeon.hero.hasTalent(Talent.DURABLE_PROJECTILES)){
			usages *= 1f + (1+Dungeon.hero.pointsInTalent(Talent.DURABLE_PROJECTILES))/4f;
		}
		if (holster) {
			usages *= MagicalHolster.HOLSTER_DURABILITY_FACTOR;
		}

		//+50% durability on speed aug, -33% durability on damage aug
		usages /= augment.delayFactor(1f);

		if (Dungeon.hero != null && benefitsFromSharpshooting()) {
			usages *= RingOfSharpshooting.durabilityMultiplier(Dungeon.hero);
		}

		//at 100 uses, items just last forever.
		if (usages >= 100f) return 0;

		// Cursed rings can bring a dart below one use, even before rounding.
		if (usages < 1f) return MAX_DURABILITY;

		if (useRoundingInDurabilityCalc){
			usages = Math.round(usages);
			//add a tiny amount to account for rounding error for calculations like 1/3
			return (MAX_DURABILITY/usages) + 0.001f;
		} else {
			//rounding can be disabled for classes that override durability per use
			return MAX_DURABILITY/usages;
		}
	}
	
	protected void decrementDurability(){
		//Virtual projectiles (for example Phantom Shooter's extra throw) must not
		//consume or break the real weapon stack that they mirror.
		if (isContextualExecution() || spawnedForEffect) return;

		if (!crystalSourceWearHandled) consumeCrystalSource();

		if (hasCrystalEnchantment()) {
			if (parent != null) {
				MissileWeapon source = parent;
				if (source.crystalDurability() <= 1f) {
					setCrystalDurability(0f);
					quantity(0);
					source.setCrystalDurability(source.crystalDurabilityCapacity());
					source.extraThrownLeft = false;
					Crystal.showWearMessage(CrystalState.Change.EXHAUSTED, curUser, this);
				} else {
					CrystalState.Change change = source.applyCrystalWear(1f);
					Crystal.showWearMessage(change, curUser, source);
					setCrystalDurability(crystalDurabilityCapacity());
				}
				parent = null;
			} else {
				CrystalState.Change change = applyCrystalWear(1f);
				if (crystalDurability() <= 0f) {
					if (quantity > 0) Crystal.showWearMessage(CrystalState.Change.EXHAUSTED, curUser, this);
					quantity(0);
					updateQuickslot();
				} else {
					Crystal.showWearMessage(change, curUser, this);
				}
				parent = null;
			}
			return;
		}
		if (averagedDurability) {
			float before = durability;
			float cost = durabilityPerUse();
			durability = Math.max(0f, durability - cost);
			parent = null;
			if (crossedDurabilityWarning(before, durability, cost)) {
				GLog.w(Messages.get(this, "about_to_break"));
			} else if (before > 0f && durability <= 0f && cost > 0f) {
				GLog.n(Messages.get(this, "has_broken"));
			}
			updateQuickslot();
			return;
		}

		//if this weapon was thrown from a source stack, degrade that stack.
		//unless a weapon is about to break, then break the one being thrown
		if (parent != null){
			float parentDurabilityBefore = parent.durability;
			float parentDurabilityPerUse = parent.durabilityPerUse();
			if (parentDurabilityBefore <= parentDurabilityPerUse){
				durability = 0;
				parent.durability = MAX_DURABILITY;
				parent.extraThrownLeft = false;
				if (parentDurabilityPerUse < 100f) {
					GLog.n(Messages.get(this, "has_broken"));
				}
			} else {
				parent.durability -= parentDurabilityPerUse;
				if (crossedDurabilityWarning(parentDurabilityBefore,
						parent.durability, parentDurabilityPerUse)){
					GLog.w(Messages.get(this, "about_to_break"));
				}
			}
			parent = null;
		} else {
			float durabilityBefore = durability;
			float durabilityPerUse = durabilityPerUse();
			durability -= durabilityPerUse;
			if (crossedDurabilityWarning(durabilityBefore, durability, durabilityPerUse)){
				GLog.w(Messages.get(this, "about_to_break"));
			} else if (durabilityPerUse < 100f && durability <= 0){
				GLog.n(Messages.get(this, "has_broken"));
			}
		}
		updateQuickslot();
	}

	/** Source-bound projectiles retain missile talents while using their weapon's enchantments. */
	protected int procWeaponEffects(Char attacker, Char defender, int damage) {
		return super.proc(attacker, defender, damage);
	}

	/** Temporary arrows and bullets use this after a landed shot instead of item durability. */
	protected void consumeCrystalSource() {
		consumeCrystalSource(prepareCrystalSourceUse());
	}

	protected Crystal.AttackWear prepareCrystalSourceUse() {
		if (isContextualExecution() || phantomProjectile) return null;
		Weapon source = crystalWearSource();
		return source != null && source != this ? Crystal.prepareAttack(source, curUser) : null;
	}

	private Weapon crystalWearSource() {
		Weapon source = crystalSourceWeapon();
		if (source == this && sharedEnchantmentSnapshot != null
				&& sharedEnchantmentSnapshot.enchantment instanceof Crystal) {
			source = sharedEnchantmentSnapshot.sourceWeapon;
		}
		return source;
	}

	private Crystal.AttackWear prepareSharedCrystalSourceUse() {
		if (isContextualExecution() || phantomProjectile || sharedEnchantmentSnapshot == null
				|| !(sharedEnchantmentSnapshot.enchantment instanceof Crystal)
				|| sharedEnchantmentSnapshot.sourceWeapon == crystalWearSource()) return null;
		return Crystal.prepareAttack(sharedEnchantmentSnapshot.sourceWeapon, curUser);
	}

	protected void consumeCrystalSource(Crystal.AttackWear wear) {
		if (!isContextualExecution() && !phantomProjectile && wear != null) wear.consume(curUser);
	}
	
	@Override
	public int damageRoll(Char owner) {
		if (isContextualExecution()) {
			return augment.damageFactor(Random.NormalIntRange(min(), max()));
		}
		int damage = augment.damageFactor(super.damageRoll( owner ));
		
		if (owner instanceof Hero) {
			int exStr = ((Hero)owner).STR() - STRReq();
			if (exStr > 0) {
				damage += Hero.heroDamageIntRange( 0, exStr );
			}
			if (owner.buff(Momentum.class) != null && owner.buff(Momentum.class).freerunning()) {
				damage = Math.round(damage * (1f + 0.15f * ((Hero) owner).pointsInTalent(Talent.PROJECTILE_MOMENTUM)));
			}
		}
		
		return damage;
	}

	/**
	 * Rolls missile damage with an explicit effective-level bonus. This avoids
	 * consulting the global hero when another actor is temporarily using a
	 * read-only reference to the hero's missile weapon.
	 */
	public int damageRollWithLevelBonus(Char owner, int levelBonus) {
		int level = buffedLvl() + levelBonus;
		return augment.damageFactor(Random.NormalIntRange(
				Math.max(0, min(level)), Math.max(0, max(level))));
	}
	
	@Override
	public void reset() {
		super.reset();
		durability = MAX_DURABILITY;
		averagedDurability = false;
	}
	
	@Override
	public Item merge(Item other) {
		MissileWeapon source = other instanceof MissileWeapon ? (MissileWeapon) other : null;
		boolean canMerge = source != null && hasSameExtractionRaidOrigin(other) && isSimilar(other);
		boolean averageMerge = canMerge && (hasCrystalEnchantment() || averagedDurability
				|| source.hasCrystalEnchantment() || source.averagedDurability);
		int totalQuantity = source == null ? quantity : quantity + source.quantity;
		float totalDurability = averageMerge
				? durabilityResource(this) + durabilityResource(source) : 0f;
		float crystalResource = averageMerge && source != null
				? crystalDurabilityResource(this) + crystalDurabilityResource(source) : 0f;
		super.merge(other);
		if (hasSameExtractionRaidOrigin(other) && isSimilar(other)) {
			extraThrownLeft = false;

			if (!averageMerge) {
				durability += ((MissileWeapon)other).durability;
				durability -= MAX_DURABILITY;
				while (durability <= 0){
					quantity -= 1;
					durability += MAX_DURABILITY;
				}
			}

			if (quantity > defaultQuantity() && hasAssignedSetID()){
				quantity = defaultQuantity();
				durability = MAX_DURABILITY;
			}

			masteryPotionBonus = masteryPotionBonus || ((MissileWeapon) other).masteryPotionBonus;
			levelKnown = levelKnown || other.levelKnown;
			cursedKnown = cursedKnown || other.cursedKnown;
			enchantHardened = enchantHardened || ((MissileWeapon) other).enchantHardened;

			//if other has a curse/enchant status that's a higher priority, copy it. in the following order:
			//curse infused
			if (!curseInfusionBonus && ((MissileWeapon) other).curseInfusionBonus && ((MissileWeapon) other).hasCurseEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				curseInfusionBonus = true;
				cursed = cursed || other.cursed;
			//enchanted
			} else if (!curseInfusionBonus && !hasGoodEnchant() && ((MissileWeapon) other).hasGoodEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				cursed = other.cursed;
			//nothing
			} else if (!curseInfusionBonus && hasCurseEnchant() && !((MissileWeapon) other).hasCurseEnchant()){
				enchantment = ((MissileWeapon) other).enchantment;
				cursed = other.cursed;
			}
			//cursed (no copy as other cannot have a higher priority status)

			//special case for explosive, as it tracks a variable
			if (((MissileWeapon) other).enchantment instanceof Explosive
				&& enchantment instanceof Explosive){
				((Explosive) enchantment).merge((Explosive) ((MissileWeapon) other).enchantment);
			}

			//merge level to the lower level (backpack's level standard)
			if (other.level() < level()){
				level(other.level());
			}
		} else if (hasAssignedSetID() && other instanceof MissileWeapon
				&& ((MissileWeapon) other).hasAssignedSetID()
				&& setID == ((MissileWeapon) other).setID){
			//different class but same setID: merge quantities and use backpack level
			extraThrownLeft = false;
			if (!averageMerge) {
				durability += ((MissileWeapon)other).durability;
				durability -= MAX_DURABILITY;
				while (durability <= 0){
					quantity -= 1;
					durability += MAX_DURABILITY;
				}
			}
			if (quantity > defaultQuantity() && hasAssignedSetID()){
				quantity = defaultQuantity();
				durability = MAX_DURABILITY;
			}
			levelKnown = levelKnown || other.levelKnown;
			cursedKnown = cursedKnown || other.cursedKnown;
			if (other.level() < level()){
				level(other.level());
			}
			enchantHardened = enchantHardened || ((MissileWeapon) other).enchantHardened;
			masteryPotionBonus = masteryPotionBonus || ((MissileWeapon) other).masteryPotionBonus;
		}
		if (averageMerge && totalQuantity > 0) {
			if (hasCrystalEnchantment()) {
				float capacity = crystalDurabilityCapacity();
				int mergedQuantity = crystalResource <= 0f ? 0
						: Math.min(defaultQuantity(), (int)Math.ceil(
								crystalResource - 1e-6f));
				float mergedDurability = mergedQuantity == 0 ? 0f
						: (crystalResource - (mergedQuantity - 1)) * capacity;
				if (mergedQuantity == defaultQuantity()
						&& crystalResource > mergedQuantity) {
					mergedDurability = capacity;
				}
				quantity(mergedQuantity);
				setCrystalDurability(mergedDurability, false);
			} else {
				inheritCrystalDurability(totalDurability / totalQuantity);
			}
		}
		return this;
	}

	private static float crystalDurabilityResource(MissileWeapon weapon) {
		if (weapon == null || weapon.quantity <= 0) return 0f;
		if (weapon.hasCrystalEnchantment()) {
			return (weapon.quantity - 1) + weapon.crystalDurability() / weapon.crystalDurabilityCapacity();
		}
		float ordinary = weapon.averagedDurability
				? weapon.quantity * weapon.durability
				: (weapon.quantity - 1) * MAX_DURABILITY + weapon.durability;
		return ordinary / MAX_DURABILITY;
	}

	private static float durabilityResource(MissileWeapon weapon) {
		if (weapon.quantity <= 0) return 0f;
		if (weapon.hasCrystalEnchantment()) {
		return weapon.quantity * weapon.crystalDurability()
					* MAX_DURABILITY / weapon.crystalDurabilityCapacity();
		}
		if (weapon.averagedDurability) return weapon.quantity * weapon.durability;
		return (weapon.quantity - 1) * MAX_DURABILITY + weapon.durability;
	}
	
	@Override
	public Item split(int amount) {
		return splitNative(amount, true);
	}

	/** Moves real quantity into custody without preparing an attack or spending durability. */
	public Item splitForTransfer(int amount) {
		MissileWeapon transferred = (MissileWeapon) splitNative(amount, false);
		if (transferred != null) transferred.onDetach();
		return transferred;
	}

	private Item splitNative(int amount, boolean forThrow) {
		boolean previousRestoring = bundleRestoring;
		Item split;
		bundleRestoring = true;
		try { split = super.split(amount); }
		finally { bundleRestoring = previousRestoring; }

		//unless the thrown weapon will break, split off a max durability item and
		//have it reduce the durability of the main stack. Cleaner to the player this way
		if (split != null){
			MissileWeapon m = (MissileWeapon)split;
			if (m.hasCrystalEnchantment()) m.setCrystalDurability(m.crystalDurabilityCapacity());
			else if (!m.averagedDurability) m.durability = MAX_DURABILITY;
			if (forThrow) {
				m.sharedEnchantmentSnapshot = sharedEnchantmentSnapshot;
				m.parent = this;
				extraThrownLeft = m.extraThrownLeft = true;
			} else {
				m.parent = null;
				m.sharedEnchantmentSnapshot = null;
				m.extraThrownLeft = false;
			}
		}
		
		return split;
	}
	
	@Override
	public boolean doPickUp(Hero hero, int pos) {
		parent = null;
		ensureSetIDAssigned();
		if (!UpgradedSetTracker.pickupValid(hero, this)){
			Sample.INSTANCE.play( Assets.Sounds.ITEM );
			hero.spendAndNext(pickupDelay());
			logDust(this);
			quantity(0);
			return true;
		} else {
			extraThrownLeft = false;
			boolean pickedUp = super.doPickUp(hero, pos);
			if (pickedUp){
				sanitizeInventorySets(hero, this);
			}
			return pickedUp;
		}
	}
	
	@Override
	public boolean isIdentified() {
		return levelKnown && cursedKnown;
	}
	
	@Override
	public String info() {

		String info = super.info();

		if (levelKnown) {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_known", tier, augment.damageFactor(min()), augment.damageFactor(max()), STRReq());
			if (Dungeon.hero != null) {
				if (STRReq() > Dungeon.hero.STR()) {
					info += " " + Messages.get(Weapon.class, "too_heavy");
				} else if (Dungeon.hero.STR() > STRReq()) {
					info += " " + Messages.get(Weapon.class, "excess_str", Dungeon.hero.STR() - STRReq());
				}
			}
		} else {
			info += "\n\n" + Messages.get(MissileWeapon.class, "stats_unknown", tier, min(0), max(0), STRReq(0));
			if (Dungeon.hero != null && STRReq(0) > Dungeon.hero.STR()) {
				info += " " + Messages.get(MissileWeapon.class, "probably_too_heavy");
			}
		}

		info += RingOfForce.weaponBonusInfo(this);

		if (enchantment != null && (cursedKnown || !enchantment.curse())){
			info += "\n\n" + Messages.get(Weapon.class, "enchanted", enchantment.name());
			if (enchantHardened) info += " " + Messages.get(Weapon.class, "enchant_hardened");
			info += " " + enchantment.desc(this);
		} else if (enchantHardened){
			info += "\n\n" + Messages.get(Weapon.class, "hardened_no_enchant");
		}

		if (cursedKnown && cursed) {
			info += "\n\n" + Messages.get(Weapon.class, "cursed");
		} else if (!isIdentified() && cursedKnown){
			info += "\n\n" + Messages.get(Weapon.class, "not_cursed");
		}

		info += "\n\n";
		String statsInfo = Messages.get(this, "stats_desc");
		if (!statsInfo.equals("")) info += statsInfo + " ";
		info += Messages.get(MissileWeapon.class, "distance");

		switch (augment) {
			case SPEED:
				info += " " + Messages.get(Weapon.class, "faster");
				break;
			case DAMAGE:
				info += " " + Messages.get(Weapon.class, "stronger");
				break;
			case MAGIC:
				info += " " + Messages.get(Weapon.class, "magical", weaponTier());
				break;
			case NONE:
		}

		if (levelKnown) {
			if (durabilityPerUse() > 0) {
				float maxDurability = hasCrystalEnchantment() ? crystalDurabilityCapacity() : MAX_DURABILITY;
				info += "\n\n" + Messages.get(this, "uses_left",
						(int) Math.ceil(durabilityLeft() / durabilityPerUse()),
						(int) Math.ceil(maxDurability / durabilityPerUse()));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}  else {
			float typicalCost = hasCrystalEnchantment() ? 1f : durabilityPerUse(0);
			if (typicalCost > 0) {
				float maxDurability = hasCrystalEnchantment() ? crystalDurabilityCapacity() : MAX_DURABILITY;
				info += "\n\n" + Messages.get(this, "unknown_uses", (int) Math.ceil(maxDurability / typicalCost));
			} else {
				info += "\n\n" + Messages.get(this, "unlimited_uses");
			}
		}
		
		
		return info;
	}
	
	@Override
	public int value() {
		return enchantmentValueBonus(valueWithoutEnchantmentBonus());
	}

    public static int halfValue(long value, int bonusNumerator) {
        return Weapon.enchantmentValueBonus(Math.round(value / 2d), bonusNumerator);
    }

	protected long valueWithoutEnchantmentBonus() {
        return valueWithoutEnchantmentBonus(tier, quantity, level(), levelKnown, cursed, cursedKnown, hasCurseEnchant());
    }

    public static long valueWithoutEnchantmentBonus(int tier, int quantity, int level,
            boolean levelKnown, boolean cursed, boolean cursedKnown, boolean curseEnchant) {
		if (quantity <= 0) return 0;
		long price = 5L * tier * quantity;
		if (cursedKnown && (cursed || curseEnchant)) {
			price /= 2;
		}
		if (levelKnown && level > 0) {
			long multiplier = level + 1L;
			price = price > Long.MAX_VALUE / multiplier ? Long.MAX_VALUE : price * multiplier;
		}
		if (price < 1) {
			price = 1;
		}
		return price;
	}

	private static final String SET_ID = "set_id";

	private static final String SPAWNED = "spawned";
	private static final String DURABILITY = "durability";
	private static final String EXTRA_LEFT = "extra_left";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SET_ID, setID);
		bundle.put(SPAWNED, spawnedForEffect);
		bundle.put(DURABILITY, durability);
		bundle.put("averaged_durability", averagedDurability);
		bundle.put(EXTRA_LEFT, extraThrownLeft);
	}
	
	private static boolean bundleRestoring = false;
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		bundleRestoring = true;
		super.restoreFromBundle(bundle);
		bundleRestoring = false;

		if (bundle.contains(SET_ID)){
			setID = bundle.getLong(SET_ID);
		//pre v3.2.0 logic
		} else {
			if (level() > 0){
				quantity = defaultQuantity();
			}
			if (usesIndependentSetID()){
				setID = UNASSIGNED_SET_ID;
			}
		}

		spawnedForEffect = bundle.getBoolean(SPAWNED);
		durability = bundle.contains(DURABILITY) ? bundle.getFloat(DURABILITY) : MAX_DURABILITY;
		if (Float.isNaN(durability) || Float.isInfinite(durability)) durability = MAX_DURABILITY;
		durability = Math.max(0f, Math.min(MAX_DURABILITY, durability));
		averagedDurability = bundle.getBoolean("averaged_durability");
		if (hasCrystalEnchantment() && crystalState != null
				&& !bundle.contains("crystal_state")) {
			setCrystalDurability(crystalStartingDurability());
		}
		// The effect can stay exhausted below 10% even after a partial repair.
		if (hasCrystalEnchantment() && crystalDurability() <= 0f) {
			if (quantity > 1) {
				quantity(quantity - 1);
				setCrystalDurability(crystalDurabilityCapacity());
			} else {
				quantity(0);
			}
		}
		extraThrownLeft = bundle.getBoolean(EXTRA_LEFT);
		ensureSetIDAssigned();
	}

	public static class PlaceHolder extends MissileWeapon {

		{
			image = ItemSpriteSheet.MISSILE_HOLDER;
		}

		@Override
		public boolean isSimilar(Item item) {
			//yes, even though it uses a dart outline
			return hasSameExtractionRaidOrigin(item)
					&& item instanceof MissileWeapon
					&& !(item instanceof Dart);
		}

		@Override
		public String status() {
			return null;
		}

		@Override
		public String info() {
			return "";
		}
	}

	//also used by liquid metal crafting to track when a set is consumed
	public static class UpgradedSetTracker extends Buff {

		public static final int ACTIVE = 0;
		public static final int MERCHANT_HELD = 1;
		public static final int CONSUMED = 2;

		public HashMap<Long, Integer> levelThresholds = new HashMap<>();
		public HashMap<Long, Integer> upgradeScrollCredits = new HashMap<>();
		private HashMap<Long, Integer> setStates = new HashMap<>();
		private HashSet<Long> unresolvedLegacyCredits = new HashSet<>();
		private boolean legacyCreditLedger;
		private boolean rejectUntrackedLocalCredits;

		public static boolean pickupValid(Hero h, MissileWeapon w){
			if (h == null || w == null) return true;
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			return tracker == null || tracker.synchronizeMember(w);
		}

		/** Pure preflight: custody must not call the destructive pickup path on an invalid set. */
		public static boolean custodyReturnValid(Hero h, MissileWeapon w) {
			if (h == null || w == null) return false;
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			if (tracker == null || !w.hasAssignedSetID()) return true;
			Integer canonical = tracker.levelThresholds.get(w.setID);
			return tracker.stateFor(w.setID) == ACTIVE && (canonical == null || canonical == w.trueLevel());
		}

		public static void markSold(Hero h, MissileWeapon w, boolean buybackable) {
			if (h == null || w == null || !w.hasAssignedSetID()) return;
			UpgradedSetTracker tracker = Buff.affect(h, UpgradedSetTracker.class);
			if (tracker != null) tracker.markSold(w, buybackable);
		}

		public static void restoreFromMerchant(Hero h, MissileWeapon w) {
			if (h == null || w == null || !w.hasAssignedSetID()) return;
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			if (tracker != null) tracker.restoreFromMerchant(w);
		}

		public static int availableUpgradeScrollUses(Hero h, MissileWeapon w) {
			if (h == null || w == null || !w.hasAssignedSetID()) {
				return w == null ? 0 : Math.max(0, w.upgradeScrollUses);
			}
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			return tracker == null
					? Math.max(0, w.upgradeScrollUses)
					: tracker.availableUpgradeScrollUses(w);
		}

		public static int consumeUpgradeScrollUses(Hero h, MissileWeapon w) {
			if (w == null) return 0;
			if (h == null || !w.hasAssignedSetID()) {
				int credits = Math.max(0, w.upgradeScrollUses);
				w.upgradeScrollUses = 0;
				return credits;
			}
			UpgradedSetTracker tracker = Buff.affect(h, UpgradedSetTracker.class);
			if (tracker == null) {
				int credits = Math.max(0, w.upgradeScrollUses);
				w.upgradeScrollUses = 0;
				return credits;
			}
			return tracker.consumeUpgradeScrollUses(w);
		}

		public static void recordUpgradeScrollUse(Hero h, MissileWeapon w) {
			if (w == null) return;
			if (h == null || !w.hasAssignedSetID()) {
				w.upgradeScrollUses++;
				return;
			}
			UpgradedSetTracker tracker = Buff.affect(h, UpgradedSetTracker.class);
			if (tracker == null) {
				w.upgradeScrollUses++;
				return;
			}
			tracker.recordUpgradeScrollUse(w);
		}

		public static void setCanonicalLevel(Hero h, MissileWeapon w, int level) {
			if (h == null || w == null || !w.hasAssignedSetID()) return;
			UpgradedSetTracker tracker = Buff.affect(h, UpgradedSetTracker.class);
			if (tracker != null) tracker.setCanonicalLevel(w, level);
		}

		public static void invalidateSet(Hero h, MissileWeapon w) {
			if (h == null || w == null || !w.hasAssignedSetID()) return;
			UpgradedSetTracker tracker = Buff.affect(h, UpgradedSetTracker.class);
			if (tracker != null) tracker.invalidateSet(w);
		}

		public static void resetForNewCycle(Hero h) {
			if (h == null) return;
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			if (tracker != null) {
				tracker.resetLedger(true);
			}
		}

		public static void resetLegacyForNewCycle(Hero h) {
			if (h == null) return;
			UpgradedSetTracker tracker = h.buff(UpgradedSetTracker.class);
			if (tracker != null) tracker.resetLegacyForNewCycle();
		}

		public void resetLegacyForNewCycle() {
			if (legacyCreditLedger) resetLedger(true);
		}

		private void resetLedger(boolean rejectUntrackedLocalCredits) {
			levelThresholds.clear();
			upgradeScrollCredits.clear();
			setStates.clear();
			unresolvedLegacyCredits.clear();
			legacyCreditLedger = false;
			this.rejectUntrackedLocalCredits = rejectUntrackedLocalCredits;
		}

		public int availableUpgradeScrollUses(MissileWeapon w) {
			return w == null ? 0 : resolveUpgradeScrollCredits(w);
		}

		public int consumeUpgradeScrollUses(MissileWeapon w) {
			if (w == null) return 0;
			if (stateFor(w.setID) != ACTIVE) {
				w.upgradeScrollUses = 0;
				return 0;
			}
			int credits = resolveUpgradeScrollCredits(w);
			upgradeScrollCredits.put(w.setID, 0);
			unresolvedLegacyCredits.remove(w.setID);
			w.upgradeScrollUses = 0;
			return credits;
		}

		public void recordUpgradeScrollUse(MissileWeapon w) {
			if (w == null) return;
			if (stateFor(w.setID) != ACTIVE) {
				w.upgradeScrollUses = 0;
				return;
			}
			int credits = resolveUpgradeScrollCredits(w) + 1;
			upgradeScrollCredits.put(w.setID, credits);
			w.upgradeScrollUses = credits;
		}

		public void setCanonicalLevel(MissileWeapon w, int level) {
			Integer currentLevel = w == null ? null : levelThresholds.get(w.setID);
			if (w != null && stateFor(w.setID) != CONSUMED
					&& (currentLevel == null || currentLevel != Integer.MAX_VALUE)) {
				levelThresholds.put(w.setID, level);
			}
		}

		public void invalidateSet(MissileWeapon w) {
			if (w == null || !w.hasAssignedSetID()) return;
			setStates.put(w.setID, CONSUMED);
			levelThresholds.put(w.setID, Integer.MAX_VALUE);
			upgradeScrollCredits.put(w.setID, 0);
			unresolvedLegacyCredits.remove(w.setID);
			w.upgradeScrollUses = 0;
		}

		public void markSold(MissileWeapon w) {
			markSold(w, true);
		}

		public void markSold(MissileWeapon w, boolean buybackable) {
			if (w == null || !w.hasAssignedSetID()) return;
			if (stateFor(w.setID) == CONSUMED) return;
			if (!levelThresholds.containsKey(w.setID)) {
				levelThresholds.put(w.setID, w.trueLevel());
			}
			resolveUpgradeScrollCredits(w);
			if (buybackable) {
				setStates.put(w.setID, MERCHANT_HELD);
			} else {
				invalidateSet(w);
			}
		}

		public boolean restoreFromMerchant(MissileWeapon w) {
			if (w == null || !w.hasAssignedSetID()
					|| stateFor(w.setID) != MERCHANT_HELD) return false;
			setStates.put(w.setID, ACTIVE);
			return synchronizeMember(w);
		}

		private int stateFor(long setID) {
			Integer state = setStates.get(setID);
			if (state != null) return state;
			Integer level = levelThresholds.get(setID);
			return level != null && level == Integer.MAX_VALUE ? CONSUMED : ACTIVE;
		}

		private int resolveUpgradeScrollCredits(MissileWeapon w) {
			if (stateFor(w.setID) != ACTIVE) {
				return 0;
			}
			Integer canonicalLevel = levelThresholds.get(w.setID);
			if (canonicalLevel != null && canonicalLevel == Integer.MAX_VALUE) {
				upgradeScrollCredits.put(w.setID, 0);
				unresolvedLegacyCredits.remove(w.setID);
				return 0;
			}
			if (unresolvedLegacyCredits.remove(w.setID)) {
				int credits = canonicalLevel != null
						&& canonicalLevel != Integer.MAX_VALUE
						&& w.trueLevel() == canonicalLevel
						? Math.max(0, w.upgradeScrollUses)
						: 0;
				upgradeScrollCredits.put(w.setID, credits);
			} else if (!upgradeScrollCredits.containsKey(w.setID)) {
				upgradeScrollCredits.put(w.setID, rejectUntrackedLocalCredits
						? 0 : Math.max(0, w.upgradeScrollUses));
			}
			return upgradeScrollCredits.get(w.setID);
		}

		public boolean synchronizeMember(MissileWeapon w) {
			if (w == null) return false;
			if (stateFor(w.setID) != ACTIVE) {
				w.upgradeScrollUses = 0;
				return false;
			}
			Integer canonicalLevel = levelThresholds.get(w.setID);
			if (canonicalLevel != null) {
				if (w.trueLevel() < canonicalLevel) {
					w.upgradeScrollUses = 0;
					return false;
				}
				int credits = resolveUpgradeScrollCredits(w);
				if (w.trueLevel() != canonicalLevel) {
					w.level(canonicalLevel);
				}
				w.upgradeScrollUses = credits;
			} else {
				w.upgradeScrollUses = resolveUpgradeScrollCredits(w);
			}
			return true;
		}

		public static final String SET_IDS = "set_ids";
		public static final String SET_LEVELS = "set_levels";
		private static final String CREDIT_SET_IDS = "credit_set_ids";
		private static final String CREDIT_USES = "credit_uses";
		private static final String UNRESOLVED_CREDIT_SET_IDS = "unresolved_credit_set_ids";
		private static final String REJECT_UNTRACKED_LOCAL_CREDITS =
				"reject_untracked_local_credits";
		private static final String SET_STATES = "set_states";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			long[] IDs = new long[levelThresholds.size()];
			int[] levels = new int[levelThresholds.size()];
			int i = 0;
			for (Long ID : levelThresholds.keySet()){
				IDs[i] = ID;
				levels[i] = levelThresholds.get(ID);
				i++;
			}
			bundle.put(SET_IDS, IDs);
			bundle.put(SET_LEVELS, levels);

			long[] creditIDs = new long[upgradeScrollCredits.size()];
			int[] credits = new int[upgradeScrollCredits.size()];
			i = 0;
			for (Long ID : upgradeScrollCredits.keySet()) {
				creditIDs[i] = ID;
				credits[i] = upgradeScrollCredits.get(ID);
				i++;
			}
			bundle.put(CREDIT_SET_IDS, creditIDs);
			bundle.put(CREDIT_USES, credits);

			long[] unresolvedIDs = new long[unresolvedLegacyCredits.size()];
			i = 0;
			for (Long ID : unresolvedLegacyCredits) unresolvedIDs[i++] = ID;
			bundle.put(UNRESOLVED_CREDIT_SET_IDS, unresolvedIDs);
			bundle.put(REJECT_UNTRACKED_LOCAL_CREDITS, rejectUntrackedLocalCredits);

			long[] stateIDs = new long[setStates.size()];
			int[] states = new int[setStates.size()];
			i = 0;
			for (Long ID : setStates.keySet()) {
				stateIDs[i] = ID;
				states[i] = setStates.get(ID);
				i++;
			}
			bundle.put(SET_STATES + "_ids", stateIDs);
			bundle.put(SET_STATES, states);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			long[] IDs = bundle.getLongArray(SET_IDS);
			int[] levels = bundle.getIntArray(SET_LEVELS);
			levelThresholds.clear();
			for (int i = 0; IDs != null && levels != null
					&& i < Math.min(IDs.length, levels.length); i++){
				levelThresholds.put(IDs[i], levels[i]);
			}

			upgradeScrollCredits.clear();
			setStates.clear();
			if (bundle.contains(SET_STATES + "_ids") && bundle.contains(SET_STATES)) {
				long[] stateIDs = bundle.getLongArray(SET_STATES + "_ids");
				int[] states = bundle.getIntArray(SET_STATES);
				for (int i = 0; stateIDs != null && states != null
						&& i < Math.min(stateIDs.length, states.length); i++) {
					int state = states[i];
					if (state >= ACTIVE && state <= CONSUMED) {
						setStates.put(stateIDs[i], state);
					}
				}
			}
			unresolvedLegacyCredits.clear();
			if (bundle.contains(CREDIT_SET_IDS) && bundle.contains(CREDIT_USES)) {
				legacyCreditLedger = false;
				rejectUntrackedLocalCredits = bundle.getBoolean(
						REJECT_UNTRACKED_LOCAL_CREDITS);
				long[] creditIDs = bundle.getLongArray(CREDIT_SET_IDS);
				int[] credits = bundle.getIntArray(CREDIT_USES);
				for (int i = 0; creditIDs != null && credits != null
						&& i < Math.min(creditIDs.length, credits.length); i++) {
					upgradeScrollCredits.put(creditIDs[i], Math.max(0, credits[i]));
				}
				if (bundle.contains(UNRESOLVED_CREDIT_SET_IDS)) {
					long[] unresolvedIDs = bundle.getLongArray(UNRESOLVED_CREDIT_SET_IDS);
					if (unresolvedIDs != null) {
						for (long ID : unresolvedIDs) unresolvedLegacyCredits.add(ID);
					}
				}
			} else {
				legacyCreditLedger = true;
				rejectUntrackedLocalCredits = false;
				unresolvedLegacyCredits.addAll(levelThresholds.keySet());
			}
			for (Long ID : levelThresholds.keySet()) {
				if (levelThresholds.get(ID) == Integer.MAX_VALUE) {
					setStates.put(ID, CONSUMED);
				} else if (!setStates.containsKey(ID)) {
					setStates.put(ID, ACTIVE);
				}
			}
		}
	}

	private boolean usesIndependentSetID(){
		return isUpgradable() && defaultQuantity() > 1;
	}

	private boolean hasAssignedSetID(){
		return usesIndependentSetID() && setID != UNASSIGNED_SET_ID;
	}

	public void ensureSetIDAssigned(){
		if (usesIndependentSetID() && setID == UNASSIGNED_SET_ID){
			setID = newSetID();
		}
	}

	static float adjustAttackDelay(Char user, float delay) {
		if (user instanceof Hero) {
			return delay / ((Hero) user).attackSpeedMultiplier(false);
		}
		return delay;
	}

	private static long newSetID(){
		long id;
		do {
			id = SET_ID_RANDOM.nextLong();
		} while (id == UNASSIGNED_SET_ID);
		return id;
	}

	public static void sanitizeInventorySets(Hero hero, Item preferredSource){
		if (hero == null || hero.belongings == null || hero.belongings.backpack == null){
			return;
		}
		UpgradedSetTracker tracker = hero.buff(UpgradedSetTracker.class);
		if (tracker != null) {
			reconcileInventoryMembers(hero.belongings.backpack, tracker, true, new boolean[]{false});
		}
		sanitizeInventorySets(hero.belongings.backpack, preferredSource, true);
	}

	public static void prepareIncomingBag(Hero hero, Bag bag) {
		if (hero == null || bag == null) return;
		UpgradedSetTracker tracker = hero.buff(UpgradedSetTracker.class);
		if (tracker == null) return;
		reconcileInventoryMembers(bag, tracker, true, new boolean[]{false});
		sanitizeInventorySets(bag, null, true);
	}

	private static void reconcileInventoryMembers(Bag bag, UpgradedSetTracker tracker,
			boolean showWarning, boolean[] warned) {
		for (Item item : bag.items.toArray(new Item[0])) {
			if (item instanceof MissileWeapon) {
				MissileWeapon missile = (MissileWeapon) item;
				missile.ensureSetIDAssigned();
				if (!tracker.synchronizeMember(missile)) {
					if (showWarning && !warned[0]) {
						logDust(missile);
						warned[0] = true;
					}
					missile.detachAll(bag);
					missile.quantity(0);
				}
			} else if (item instanceof Bag) {
				reconcileInventoryMembers((Bag) item, tracker, showWarning, warned);
			}
		}
	}

	static void sanitizeInventorySets(Bag inventory, Item preferredSource, boolean showWarning){
		HashMap<Long, ArrayList<MissileSetEntry>> grouped = new HashMap<>();
		collectMissileEntries(inventory, preferredSource, grouped);

		for (ArrayList<MissileSetEntry> entries : grouped.values()){
			if (entries.isEmpty()) continue;

			MissileWeapon sample = entries.get(0).weapon;
			if (!sample.hasAssignedSetID()) continue;

			int totalQuantity = 0;
			for (MissileSetEntry entry : entries){
				totalQuantity += entry.weapon.quantity();
			}

			if (totalQuantity <= sample.defaultQuantity()) continue;

			MissileSetEntry survivor = selectSurvivor(entries);
			boolean warned = false;

			for (MissileSetEntry entry : entries){
				if (entry == survivor) continue;

				MissileWeapon weapon = entry.weapon;
				if (weapon.quantity() <= 0) continue;

				if (showWarning && !warned){
					logDuplicateDust(weapon);
					warned = true;
				}

				survivor.weapon.merge(weapon);
				weapon.detachAll(entry.container);
				weapon.quantity(0);
			}
		}
	}

	private static void logDust(MissileWeapon weapon) {
		if (Gdx.app != null && Gdx.files != null) {
			GLog.w(Messages.get(weapon, "dust"));
		}
	}

	private static void logDuplicateDust(MissileWeapon weapon) {
		if (Gdx.app != null && Gdx.files != null) {
			GLog.w(Messages.get(weapon, "duplicate_dust"));
		}
	}

	private void sanitizeAfterUpgrade(){
		Hero hero = Dungeon.hero;
		if (!bundleRestoring && hero != null && hero.belongings != null
				&& hero.belongings.backpack != null && hero.belongings.backpack.contains(this)){
			sanitizeAfterUpgrade(hero.belongings.backpack, true);
		}
	}

	void sanitizeAfterUpgrade(Bag inventory, boolean showWarning){
		sanitizeInventorySets(inventory, this, showWarning);
	}

	private static void collectMissileEntries(Bag bag, Item preferredSource,
			HashMap<Long, ArrayList<MissileSetEntry>> grouped){
		for (Item item : bag.items.toArray(new Item[0])){
			if (item instanceof MissileWeapon){
				MissileWeapon weapon = (MissileWeapon) item;
				if (!weapon.hasAssignedSetID()) continue;
				ArrayList<MissileSetEntry> entries = grouped.get(weapon.setID);
				if (entries == null) {
					entries = new ArrayList<>();
					grouped.put(weapon.setID, entries);
				}
				entries.add(new MissileSetEntry(weapon, bag, isPreferredSource(item, preferredSource)));
			} else if (item instanceof Bag){
				collectMissileEntries((Bag) item, preferredSource, grouped);
			}
		}
	}

	private static boolean isPreferredSource(Item item, Item preferredSource){
		if (preferredSource == null) return false;
		if (item == preferredSource) return true;
		return preferredSource instanceof Bag && ((Bag) preferredSource).contains(item);
	}

	private static MissileSetEntry selectSurvivor(ArrayList<MissileSetEntry> entries){
		MissileSetEntry survivor = entries.get(0);
		for (int i = 1; i < entries.size(); i++){
			MissileSetEntry candidate = entries.get(i);
			if (candidate.weapon.quantity() > survivor.weapon.quantity()){
				survivor = candidate;
			} else if (candidate.weapon.quantity() == survivor.weapon.quantity()){
				if (candidate.weapon.trueLevel() > survivor.weapon.trueLevel()){
					survivor = candidate;
				} else if (candidate.weapon.trueLevel() == survivor.weapon.trueLevel()
						&& survivor.preferred && !candidate.preferred){
					survivor = candidate;
				}
			}
		}
		return survivor;
	}

	private static class MissileSetEntry {
		private final MissileWeapon weapon;
		private final Bag container;
		private final boolean preferred;

		private MissileSetEntry(MissileWeapon weapon, Bag container, boolean preferred) {
			this.weapon = weapon;
			this.container = container;
			this.preferred = preferred;
		}
	}
}
