package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class MagicDice extends Trinket {

	private static final int PERIOD = 150;
	private static final int EFFECT_TURNS = 125;
	private static final long ROLL_STREAM = 0x4d61676963446963L;

	static final List<Class<? extends Trinket>> POOL = Collections.unmodifiableList(Arrays.asList(
			RatSkull.class, ParchmentScrap.class, PetrifiedSeed.class, ExoticCrystals.class,
			MossyClump.class, DimensionalSundial.class, ThirteenLeafClover.class, TrapMechanism.class,
			MimicTooth.class, WondrousResin.class, EyeOfNewt.class, SaltCube.class, VialOfBlood.class,
			ShardOfOblivion.class, ChaoticCenser.class, GoldIngot.class, FerretTuft.class,
			BronzeWatch.class, CrackedSpyglass.class, MagicFeather.class, TwinDemonEyes.class,
			SpearShield.class, CatalyticReagent.class));

	{
		image = EXItemSpriteSheet.MAGIC_DICE;
	}

	@Override protected int upgradeEnergyCost() {
		return 10 + 5 * level();
	}

	@Override public String statsDesc() {
		return isIdentified()
				? Messages.get(this, "stats_desc", PERIOD, slots(buffedLvl()), EFFECT_TURNS)
				: Messages.get(this, "typical_stats_desc", PERIOD, EFFECT_TURNS);
	}

	private static int slots(int level) {
		return 1 + Math.max(0, Math.min(3, level));
	}

	@Override public boolean collect(Bag container) {
		boolean collected = super.collect(container);
		if (collected && Dungeon.hero != null && Dungeon.hero.randomMode
				&& Dungeon.hero.belongings.backpack.contains(this)
				&& Dungeon.hero.buff(RollClock.class) == null) {
			RollClock clock = new RollClock();
			if (clock.attachTo(Dungeon.hero)) clock.spendFirstTurn();
		}
		return collected;
	}

	@Override public ArrayList<String> actions(Hero hero) {
		ArrayList<String> result = super.actions(hero);
		if (usable(hero) && TrinketEffects.activeSource(hero, ShardOfOblivion.class) != null
				&& TrinketEffects.bestPhysical(hero, ShardOfOblivion.class) == null) {
			result.add(ShardOfOblivion.AC_IDENTIFY);
		}
		if (usable(hero) && TrinketEffects.activeSource(hero, SpearShield.class) != null
				&& TrinketEffects.bestPhysical(hero, SpearShield.class) == null) {
			result.add(SpearShield.AC_SWITCH_MODE);
		}
		return result;
	}

	@Override public void execute(Hero hero, String action) {
		if (ShardOfOblivion.AC_IDENTIFY.equals(action) || SpearShield.AC_SWITCH_MODE.equals(action)) {
			if (!actions(hero).contains(action)) return;
			if (ShardOfOblivion.AC_IDENTIFY.equals(action)) {
				TrinketEffects.activeSource(hero, ShardOfOblivion.class).execute(hero, action);
			} else {
				TrinketEffects.activeSource(hero, SpearShield.class).execute(hero, action);
			}
			return;
		}
		super.execute(hero, action);
	}

	private boolean usable(Hero hero) {
		return hero != null && hero == Dungeon.hero && hero.isAlive() && hero.randomMode
				&& TrinketEffects.bestPhysical(hero, MagicDice.class) == this;
	}

	@Override public String actionName(String action, Hero hero) {
		if (ShardOfOblivion.AC_IDENTIFY.equals(action)) return Messages.get(ShardOfOblivion.class, "ac_identify");
		if (SpearShield.AC_SWITCH_MODE.equals(action)) return Messages.get(SpearShield.class, "ac_switch_mode");
		return super.actionName(action, hero);
	}

	/** Eligibility for drawing uses actual storage, even when LostInventory hides an item. */
	static List<Class<? extends Trinket>> draw(Hero hero, int count, java.util.Random random) {
		HashSet<Class<?>> blocked = new HashSet<>();
		blocked.add(MagicDice.class);
		for (Item item : hero.belongings.backpack) {
			if (item instanceof Trinket && item.quantity() > 0) blocked.add(item.getClass());
		}
		for (RolledEffect buff : hero.buffs(RolledEffect.class)) {
			if (buff.effect != null) blocked.add(buff.effect.getClass());
		}
		ArrayList<Class<? extends Trinket>> candidates = new ArrayList<>();
		for (Class<? extends Trinket> kind : POOL) {
			boolean excluded = false;
			for (Class<?> held : blocked) {
				if (kind.isAssignableFrom(held)) {
					excluded = true;
					break;
				}
			}
			if (!excluded) candidates.add(kind);
		}
		Collections.shuffle(candidates, random);
		return new ArrayList<>(candidates.subList(0, Math.min(count, candidates.size())));
	}

	public static class RollClock extends Buff {
		private int remaining = PERIOD;
		private long rollNumber;
		private final LevelFeelings mossDeck = new LevelFeelings();
		private final LevelFeelings trapDeck = new LevelFeelings();

		{
			revivePersists = true;
			actPriority = HERO_PRIO + 1;
		}

		private void spendFirstTurn() {
			spendConstant(TICK);
		}

		@Override public boolean act() {
			Hero hero = (Hero) target;
			MagicDice dice = hero.randomMode ? TrinketEffects.bestPhysical(hero, MagicDice.class) : null;
			if (dice != null && hero.isAlive()) {
				if (--remaining == 1) GLog.w(Messages.get(MagicDice.class, "warning"));
				if (remaining <= 0) {
					remaining = PERIOD;
					roll(hero, dice);
				}
			}
			spendConstant(TICK);
			return true;
		}

		private void roll(Hero hero, MagicDice dice) {
			java.util.Random random = new java.util.Random(Dungeon.seed ^ ROLL_STREAM
					^ (++rollNumber * 0x9e3779b97f4a7c15L));
			int level = Math.max(0, Math.min(3, dice.buffedLvl()));
			int count = slots(level);
			ArrayList<String> names = new ArrayList<>();
			for (Class<? extends Trinket> kind : draw(hero, count, random)) {
				RolledEffect buff = new RolledEffect();
				buff.init(kind, level, random);
				if (buff.effect instanceof MossyClump) ((MossyClump) buff.effect).levelFeelings.copyFrom(mossDeck);
				if (buff.effect instanceof TrapMechanism) ((TrapMechanism) buff.effect).levelFeelings.copyFrom(trapDeck);
				if (buff.attachTo(hero)) {
					buff.startDuration();
					names.add(buff.effect.name());
				}
			}
			if (names.isEmpty()) {
				GLog.i(Messages.get(MagicDice.class, "empty"));
			} else {
				String joined = "";
				for (String name : names) {
					joined = joined.isEmpty() ? name : Messages.get(MagicDice.class, "join_names", joined, name);
				}
				if (names.size() == count) GLog.p(Messages.get(MagicDice.class, "rolled", count, joined));
				else GLog.p(Messages.get(MagicDice.class, "partial", count, joined));
				BuffIndicator.refreshHero();
			}
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("remaining", remaining);
			bundle.put("roll_number", rollNumber);
			Bundle moss = new Bundle(), trap = new Bundle();
			mossDeck.storeInBundle(moss);
			trapDeck.storeInBundle(trap);
			bundle.put("moss_deck", moss);
			bundle.put("trap_deck", trap);
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains("remaining")) remaining = Math.max(1, Math.min(PERIOD, bundle.getInt("remaining")));
			rollNumber = bundle.getLong("roll_number");
			if (bundle.contains("moss_deck")) mossDeck.restoreFromBundle(bundle.getBundle("moss_deck"));
			if (bundle.contains("trap_deck")) trapDeck.restoreFromBundle(bundle.getBundle("trap_deck"));
		}
	}

	public static class RolledEffect extends Buff {
		// A private state adapter for the existing effect logic, never a backpack item.
		private Trinket effect;

		{
			revivePersists = true;
			actPriority = HERO_PRIO + 1;
		}

		void init(Class<? extends Trinket> kind, int level, java.util.Random random) {
			effect = kind == TwinDemonEyes.class ? new TwinDemonEyes(TwinDemonEyes.randomMode(random))
					: Reflection.newInstance(kind);
			effect.level(level);
			effect.levelKnown = effect.cursedKnown = true;
			if (effect instanceof SpearShield) ((SpearShield) effect).initializeRollMode(random);
		}

		void startDuration() {
			spendConstant(EFFECT_TURNS);
		}

		<T extends Trinket> T source(Class<T> kind) {
			return kind.isInstance(effect) ? kind.cast(effect) : null;
		}

		@Override public boolean act() {
			detach();
			return true;
		}

		@Override public int icon() {
			if (effect == null) return BuffIndicator.NONE;
			if (effect instanceof MagicFeather) return BuffIndicator.DICE_ROLL_FEATHER;
			if (effect instanceof TwinDemonEyes) return BuffIndicator.DICE_ROLL_TWIN_EYES;
			if (effect instanceof SpearShield) return BuffIndicator.DICE_ROLL_SPEAR_SHIELD;
			if (effect instanceof CatalyticReagent) return BuffIndicator.DICE_ROLL_REAGENT;
			return BuffIndicator.DICE_ROLL;
		}

		@Override public void tintIcon(Image icon) {
			if (effect == null) return;
			int index = POOL.indexOf(effect.getClass());
			if (index >= 0 && index < TINTS.length) icon.hardlight(TINTS[index]);
		}

		@Override public String name() {
			return effect == null ? Messages.get(MagicDice.class, "name")
					: Messages.get(MagicDice.class, "effect_name", effect.name());
		}

		@Override public String desc() {
			if (effect == null) return "";
			String description = Messages.get(MagicDice.class, "effect_desc",
					effect.name(), effect.statsDesc(), dispTurns(Math.max(0, cooldown())));
			if (target instanceof Hero && TrinketEffects.activeSource((Hero) target, effect.getClass()) != effect) {
				description += "\n\n" + Messages.get(MagicDice.class, "suppressed");
			}
			return description;
		}

		@Override public String iconTextDisplay() {
			return Integer.toString((int) Math.ceil(Math.max(0, cooldown())));
		}

		@Override public void detach() {
			Hero owner = target instanceof Hero ? (Hero) target : null;
			if (owner != null && effect instanceof TwinDemonEyes) {
				((TwinDemonEyes) effect).cancelSourceLock(owner);
			}
			RollClock clock = owner == null ? null : owner.buff(RollClock.class);
			if (clock != null && effect instanceof MossyClump) clock.mossDeck.copyFrom(((MossyClump) effect).levelFeelings);
			if (clock != null && effect instanceof TrapMechanism) clock.trapDeck.copyFrom(((TrapMechanism) effect).levelFeelings);
			super.detach();
		}

		@Override public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			if (effect != null) {
				bundle.put("kind", effect.getClass());
				Bundle state = new Bundle();
				effect.storeInBundle(state);
				bundle.put("state", state);
			}
		}

		@Override public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			effect = null;
			Class<?> kind = bundle.getClass("kind");
			if (!POOL.contains(kind) || !bundle.contains("state")) return;
			effect = kind == TwinDemonEyes.class ? new TwinDemonEyes(TwinDemonEyes.Mode.FLAME_EYE)
					: Reflection.newInstance(kind.asSubclass(Trinket.class));
			effect.restoreFromBundle(bundle.getBundle("state"));
		}
	}

	private static final int[] TINTS = {
			0xe5e2cf, 0xc5bc9f, 0x9ca68a, 0xff4cd2, 0x008800, 0x998673, 0x00bb00, 0xf94037,
			0xebd7b8, 0x3e9eff, 0xdd8800, 0xffffff, 0xbb001c, 0x515151, 0xffd64d, 0xffd400,
			0x99ff34, 0x3fd0a0, 0x544734, 0xba76ff
	};
}
