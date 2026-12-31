package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Neurotoxin;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Crystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.TowerEquipmentRules;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Crossbow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WeaponSpecialAction;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator1;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class AlchemyCarbine extends Crossbow implements WeaponSpecialAction {

	public static final String AC_SHOOT = "SHOOT";
	public static final String AC_ABILITY = MeleeWeapon.AC_ABILITY;
	private static final int SHOOT_INDICATOR_COLOR = 0x16A642;

	private static final String AMMO = "ammo";
	private static final String DART_PROGRESS = "dart_progress";

	private int ammo;
	private int dartProgress;

	{
		image = EXItemSpriteSheet.ALCHEMY_CARBINE;
		tier = 6;
		ACC = 1f;
		DLY = 1f;
		RCH = 1;
	}

	@Override
	public int max(int level) {
		return 28 + 6 * level;
	}

	@Override
	public int dartMin(int level) {
		return 4 + level;
	}

	@Override
	public int dartMax(int level) {
		return 14 + 4 * level;
	}

	public static int bulletMinForLevel(int level) {
		return 6 + 2 * level;
	}

	public static int bulletMaxForLevel(int level) {
		return 15 + 3 * level;
	}

	public static int ammoCapacityForLevel(int level) {
		return Math.min(6, 2 + Math.max(0, level) / 3);
	}

	public int ammoCount() {
		return ammo;
	}

	public int ammoCapacity() {
		return ammoCapacityForLevel(buffedLvl());
	}

	public int dartProgress() {
		return dartProgress;
	}

	@Override
	public void onDartFired(Hero shooter) {
		if (ammo >= ammoCapacity()) {
			dartProgress = 0;
			return;
		}

		if (++dartProgress < 2) return;
		dartProgress = 0;
		int previousAmmo = ammo++;
		if (previousAmmo < ammoCapacity() && ammo == ammoCapacity()
				&& shooter != null && shooter == com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero) {
			GLog.p(Messages.get(this, "magazine_full"));
		}
		refreshAmmoUi();
	}

	@Override
	public Crossbow typicalDartWeapon() {
		return new AlchemyCarbine();
	}

	public boolean consumeAmmo() {
		if (!canFireWithAmmo(ammo)) return false;
		ammo--;
		refreshAmmoUi();
		return true;
	}

	public boolean fillMagazine() {
		int capacity = ammoCapacity();
		if (ammo >= capacity) return false;
		ammo = capacity;
		dartProgress = 0;
		refreshAmmoUi();
		if (com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero != null) {
			GLog.p(Messages.get(this, "magazine_full"));
		}
		return true;
	}

	@Override
	public void level(int value) {
		super.level(value);
		clampMagazine();
	}

	@Override
	public Item degrade() {
		Item result = super.degrade();
		clampMagazine();
		return result;
	}

	private void clampMagazine() {
		int capacity = ammoCapacity();
		int previousAmmo = ammo;
		ammo = Math.max(0, Math.min(ammo, capacity));
		dartProgress = remainingDartProgress(ammo, capacity, dartProgress);
		if (ammo != previousAmmo) refreshAmmoUi();
	}

	private void refreshAmmoUi() {
		ActionIndicator1.refresh();
		updateQuickslot();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(AMMO, ammo);
		bundle.put(DART_PROGRESS, dartProgress);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ammo = bundle.getInt(AMMO);
		dartProgress = bundle.getInt(DART_PROGRESS);
		clampMagazine();
		dartProgress = Math.max(0, Math.min(1, dartProgress));
		// The clamped value may be unchanged, but the quickslot and action indicator
		// may have been reconstructed before this weapon's saved magazine was restored.
		refreshAmmoUi();
	}

	@Override
	public String specialActionId() {
		return AC_SHOOT;
	}

	@Override
	public int indicatorColor() {
		return SHOOT_INDICATOR_COLOR;
	}

	@Override
	public boolean supportsAutomaticTargeting() {
		return true;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_SHOOT.equals(action)) return Messages.get(this, "shoot_name");
		if (AC_ABILITY.equals(action)) return Messages.get(this, "ability_name");
		return super.actionName(action, hero);
	}

	@Override
	public Visual secondaryVisual() {
		BitmapText count = new BitmapText(com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.pixelFont);
		count.text(Integer.toString(ammoCount()));
		count.hardlight(CharSprite.POSITIVE);
		count.measure();
		return count;
	}

	@Override
	public int targetingPos(Hero user, int dst) {
		if (isEquipped(user)) return new PoisonBullet().targetingPos(user, dst);
		return super.targetingPos(user, dst);
	}

	@Override
	public void execute(final Hero hero, String action) {
		if (hero == null) return;
		usesTargeting = false;
		// Initialize the current item/user and cancel an earlier selection just as
		// ordinary projectile actions do, including when invoked from the quickslot.
		super.execute(hero, action);
		if (!AC_SHOOT.equals(action)) {
			return;
		}
		if (hero.belongings == null || hero.belongings.weapon() != this) return;
		if (!hasEnoughStrength(hero)) {
			GLog.w(Messages.get(WeaponSpecialAction.class, "insufficient_strength"));
			return;
		}
		if (!canFireWithAmmo(ammoCount())) {
			GLog.w(Messages.get(this, "empty_magazine"));
			return;
		}
		usesTargeting = true;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell != null) shoot(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(AlchemyCarbine.this, "shoot_prompt");
			}
		});
	}

	private void shoot(Hero hero, int dst) {
		if (hero == null || hero.belongings == null || hero.belongings.weapon() != this
				|| !canShootAt(hero.pos, dst)) return;
		if (!canFireWithAmmo(ammoCount())) {
			GLog.w(Messages.get(this, "empty_magazine"));
			return;
		}
		PoisonBullet bullet = new PoisonBullet();
		bullet.cast(hero, dst);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (ammo >= ammoCapacity()) {
			GLog.w(Messages.get(this, "magazine_already_full"));
			return;
		}
		beforeAbilityUsed(hero, null);
		fillMagazine();
		if (hero.sprite != null) {
			// Cosmetic only: the zero-time action is completed below, so a late
			// animation must not invoke Hero.onOperateComplete for a newer action.
			CharSprite sprite = hero.sprite;
			sprite.operate(hero.pos, () -> {
				if (hero.sprite == sprite) sprite.finishOperateAnimation();
			});
		}
		afterAbilityUsed(hero);
		// Zero-time abilities still release the hero's scheduler turn exactly once.
		hero.next();
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		return 1;
	}

	@Override
	public String abilityInfo() {
		int level = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, levelKnown ? "ability_desc" : "typical_ability_desc",
				ammoCapacityForLevel(level));
	}

	@Override
	public ArrayList<UpgradeAbilityStat> upgradeFeatureStats(int level) {
		ArrayList<UpgradeAbilityStat> result = new ArrayList<>();
		result.add(abilityStat(UpgradeAbilityStatType.DART_DAMAGE,
				dartMin(level) + "-" + dartMax(level)));
		result.add(abilityStat(UpgradeAbilityStatType.BULLET_DAMAGE,
				augment.damageFactor(bulletMinForLevel(level)) + "-"
						+ augment.damageFactor(bulletMaxForLevel(level))));
		result.add(abilityStat(UpgradeAbilityStatType.MAGAZINE_CAPACITY,
				Integer.toString(ammoCapacityForLevel(level))));
		return result;
	}

	@Override
	public ArrayList<UpgradeAbilityStat> upgradeAbilityStats(int level) {
		ArrayList<UpgradeAbilityStat> result = new ArrayList<>();
		if (Dungeon.hero != null && canUseWeaponAbility(Dungeon.hero)) {
			result.add(abilityStat(UpgradeAbilityStatType.ABILITY_AMMO_CAPACITY,
					Integer.toString(ammoCapacityForLevel(level))));
		}
		return result;
	}

	public static boolean actionUsesTargeting(String action) {
		return AC_SHOOT.equals(action);
	}

	public static boolean canShootAt(int userPos, int targetPos) {
		return userPos != targetPos;
	}

	public String statsInfo() {
		int level = levelKnown ? buffedLvl() : 0;
		return Messages.get(this, levelKnown ? "stats_desc" : "typical_stats_desc",
				dartMin(level), dartMax(level),
				augment.damageFactor(bulletMinForLevel(level)),
				augment.damageFactor(bulletMaxForLevel(level)), ammoCount(), ammoCapacityForLevel(level));
	}

	public static boolean canFireWithAmmo(int ammo) {
		return ammo > 0;
	}

	public static int remainingDartProgress(int ammo, int capacity, int currentProgress) {
		return ammo >= capacity ? 0 : Math.max(0, Math.min(1, currentProgress));
	}

	public class PoisonBullet extends MissileWeapon {

		{
			image = EXItemSpriteSheet.ALCHEMY_CARBINE_BULLET;
			tier = 6;
			setID = 0;
			quantity = 1;
			spawnedForEffect = true;
			// Accuracy curses still inspect this field; crystal state belongs only to the gun.
			enchantment = AlchemyCarbine.this.enchantment instanceof Crystal ? null : AlchemyCarbine.this.enchantment;
			augment = AlchemyCarbine.this.augment;
			hitSound = Assets.Sounds.HIT_ARROW;
			hitSoundPitch = 1f;
		}

		@Override
		public Emitter emitter() {
			Emitter emitter = new Emitter();
			emitter.pos(4f, 4f, 0f, 0f);
			emitter.fillTarget = false;
			emitter.startDelayed(PoisonBulletTrail.FACTORY, 0.025f, 0, 0f);
			return emitter;
		}

		@Override
		public void throwSound() {
			Sample.INSTANCE.play(Assets.Sounds.ATK_BULLET);
		}

		@Override
		public void hitSound(float pitch) {
			// The projectile-flight callback plays the impact sound on hit and miss.
		}

		@Override
		protected void projectileImpactSound() {
			Sample.INSTANCE.play(Assets.Sounds.HIT_ARROW, 1f, 1f, 1f);
		}

		@Override
		public int defaultQuantity() {
			return 1;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public int min(int level) {
			return bulletMinForLevel(level);
		}

		@Override
		public int max(int level) {
			return bulletMaxForLevel(level);
		}

		@Override
		public int buffedLvl() {
			return TowerEquipmentRules.readLinkedLevel(this, AlchemyCarbine.this);
		}

		@Override
		public Weapon crystalSourceWeapon() {
			return AlchemyCarbine.this;
		}

		@Override
		protected int procWeaponEffects(Char attacker, Char defender, int damage) {
			return AlchemyCarbine.this.proc(attacker, defender, damage);
		}

		@Override
		public boolean benefitsFromSharpshooting() {
			return false;
		}

		@Override
		public int STRReq(int level) {
			return AlchemyCarbine.this.STRReq(level);
		}

		@Override
		public int STRReq() {
			return AlchemyCarbine.this.STRReq();
		}

		@Override
		protected float adjacentAccFactor(Char owner, Char target) {
			// Hero.attackSkill already applies the projectile distance modifier.
			return owner instanceof Hero ? 1f : super.adjacentAccFactor(owner, target);
		}

		@Override
		public float delayFactor(Char user) {
			return AlchemyCarbine.this.delayFactor(user);
		}

		@Override
		public boolean hasEnchant(Class<? extends Enchantment> type, Char owner) {
			// Keep the gun's effective enchantment rules, but also retain the
			// projectile's per-shot shared enchantment (notably Projecting).
			return AlchemyCarbine.this.hasEnchant(type, owner) || hasSharedEnchantment(type, owner);
		}

		@Override
		public Enchantment getEnchant() {
			return AlchemyCarbine.this.getEnchant();
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			return AlchemyCarbine.this.proc(attacker, defender, damage);
		}

		@Override
		protected boolean beginProjectileLaunch(Hero user) {
			enchantment = AlchemyCarbine.this.enchantment instanceof Crystal ? null : AlchemyCarbine.this.enchantment;
			return phantomProjectile || AlchemyCarbine.this.consumeAmmo();
		}

		@Override
		public QianfaVolleyMode qianfaVolleyMode() {
			return QianfaVolleyMode.REPEAT_RESOURCE;
		}

		@Override
		public int qianfaResourceCount() {
			return AlchemyCarbine.this.ammoCount();
		}

		@Override
		protected MissileWeapon createPhantomProjectile() {
			return markAsPhantom(AlchemyCarbine.this.new PoisonBullet());
		}

		@Override
		protected void rangedHit(Char enemy, int cell) {
			super.rangedHit(enemy, cell);
			applyNeurotoxinIfSurvived(enemy);
		}

		void applyNeurotoxinIfSurvived(Char enemy) {
			if (enemy != null && enemy.isAlive()) Neurotoxin.apply(enemy, Neurotoxin.DURATION);
		}
	}

	public static class PoisonBulletTrail extends PixelParticle {
		private static final Emitter.Factory FACTORY = new Emitter.Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				((PoisonBulletTrail) emitter.recycle(PoisonBulletTrail.class)).reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		private void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			color(0.086f, 0.651f, 0.259f);
			size(2f);
			left = lifespan = 0.18f;
			speed.set(0f);
			acc.set(0f);
		}

		@Override
		public void update() {
			super.update();
			am = left / lifespan;
		}
	}
}
