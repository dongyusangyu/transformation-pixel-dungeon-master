package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.ElfWineCupSprite;

/** Neutral, one-hit objective used by the second phase. */
public class ElfWineCup extends Mob {
	public interface Listener { void onCupDestroyed(ElfWineCup cup, Char lastHit); }
	private Char lastHit;
	private transient Char pendingDirectAttacker;
	private transient Listener listener;

	static int directDamageAtDistance(int damage, int distance) {
		float multiplier = distance <= 1 ? 0.7f : distance == 2 ? 0.4f
				: distance == 3 ? 0.1f : 0f;
		return Math.max(0, (int) (damage * multiplier));
	}
	static Char directAttacker(Object source, Hero hero) {
		if (source instanceof Char) return (Char) source;
		if ((source instanceof Weapon || source instanceof Wand)
				&& source instanceof Item && hero != null && hero.belongings.contains((Item) source)) return hero;
		return null;
	}

	public ElfWineCup() {
		HT = HP = 30; defenseSkill = 0; EXP = 0; maxLvl = 0;
		loot = null; lootChance = 0f; spriteClass = ElfWineCupSprite.class;
		alignment = Alignment.NEUTRAL;
		state = HUNTING;
		properties.add(Property.IMMOVABLE);
		properties.add(Property.UNSLEEP);
        properties.add(Property.BOSS);
	}
	@Override protected boolean act() { spend(TICK); return true; }
	@Override public int attackSkill(Char target) { return 0; }
	@Override public int damageRoll() { return 0; }
	@Override public int drRoll() { return 0; }
	@Override public void damage(int damage, Object source, DamageTag... tags) {
		Char attacker = directAttacker(source, Dungeon.hero);
		if (attacker == null) lastHit = null;
		if (attacker != null && damage > 0 && Dungeon.level != null)
			damage = directDamageAtDistance(damage, Dungeon.level.distance(pos, attacker.pos));
		if (damage <= 0) return;
		int previousHP = HP;
		pendingDirectAttacker = attacker;
		super.damage(damage, source, tags);
		pendingDirectAttacker = null;
		if (HP < previousHP && attacker != null) lastHit = attacker;
	}
	@Override public boolean heroShouldInteract() { return false; }
	@Override public void die(Object cause) {
		if (pendingDirectAttacker != null) lastHit = pendingDirectAttacker;
		super.die(cause);
		if (listener != null) listener.onCupDestroyed(this, lastHit);
	}
	/** Removes the cup and always starts its visual death lifecycle. */
	public void dismiss() {
		if (Dungeon.level != null) destroy();
		else {
			HP = 0;
			Actor.remove(this);
		}
		if (sprite != null) sprite.die();
	}
	public Char lastHit() { return lastHit; }
	public void listener(Listener value) { listener = value; }
}
