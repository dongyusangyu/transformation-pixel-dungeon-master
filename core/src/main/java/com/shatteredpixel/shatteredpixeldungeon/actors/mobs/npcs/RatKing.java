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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.items.KingsCrown;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatKingSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.Holiday;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Random;

public class RatKing extends NPC {

	{
		spriteClass = RatKingSprite.class;
		
		state = SLEEPING;
	}
	
	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}
	
	@Override
	public float speed() {
		return 2f * com.shatteredpixel.shatteredpixeldungeon.actors.buffs
				.SwampEntanglement.movementMultiplier(this);
	}
	
	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	public void damage(int dmg, Object src, DamageTag... damageTags) {
		//do nothing
	}

	@Override
	public boolean add( Buff buff ) {
		return false;
	}
	
	@Override
	public boolean reset() {
		return true;
	}

	//***This functionality is for when rat king may be summoned by a distortion trap

	@Override
	protected void onAdd() {
		super.onAdd();
		if (firstAdded && Dungeon.depth != 5){
			yell(Messages.get(this, "confused"));
		}
	}

	@Override
	public Notes.Landmark landmark() {
		return Dungeon.depth == 5 ? Notes.Landmark.RAT_KING : null;
	}

	@Override
	protected boolean act() {
		if (Dungeon.depth < 5){
			if (pos == Dungeon.level.exit()){
				destroy();
				sprite.killAndErase();
			} else {
				target = Dungeon.level.exit();
			}
		} else if (Dungeon.depth > 5){
			if (pos == Dungeon.level.entrance()){
				destroy();
				sprite.killAndErase();
			} else {
				target = Dungeon.level.entrance();
			}
		}
		return super.act();
	}

	//***

	@Override
	public boolean interact(Char c) {
		sprite.turnTo( pos, c.pos );

		if (c != Dungeon.hero){
			return super.interact(c);
		}

		Hero visitor = Dungeon.hero;
		KingsCrown crown = visitor.belongings.getItem(KingsCrown.class);
		if (state == SLEEPING) {
			notice();
			yell( Messages.get(this, "not_sleeping") );
			state = WANDERING;
		} else if (crown != null){
			Armor armor = visitor.belongings.armor();
			if (armor == null){
				yell( Messages.get(RatKing.class, "crown_clothes") );
			} else {
				offerCrown(visitor, Dungeon.level, crown, armor);
			}
		} else if (visitor.armorAbility instanceof Ratmogrify) {
			yell( Messages.get(RatKing.class, "crown_after") );
		} else {
			yell( Messages.get(this, "what_is_it") );
		}
		return true;
	}

	private void offerCrown(Hero visitor, Level level, KingsCrown crown, Armor armor) {
		ArmorAbility ability = visitor.randomMode ? randomCrownArmorAbility() : new Ratmogrify();
		if (ability instanceof Ratmogrify) Badges.validateRatmogrify();
		GameScene.showOnRenderThread(() -> {
			if (!crownOfferCurrent(visitor, level, crown, armor)) return null;
			return new WndOptions(sprite(), Messages.titleCase(name()),
					Messages.get(RatKing.class, "crown_desc"),
					Messages.get(RatKing.class, "crown_yes"),
					Messages.get(RatKing.class, "crown_info"),
					Messages.get(RatKing.class, "crown_no")) {
				{
					optionControlId(0, "quest.ratking.crown.confirm");
					optionControlId(1, "quest.ratking.crown.inspect");
					optionControlId(2, "quest.ratking.crown.decline");
				}

				@Override protected boolean optionCurrent(int index) {
					return index == 2 || crownOfferCurrent(visitor, level, crown, armor);
				}

				@Override protected void onSelect(int index) {
					if (index == 0) {
						crown.upgradeArmor(visitor, armor, ability);
						((RatKingSprite) sprite).resetAnims();
						yell(Messages.get(RatKing.class, "crown_thankyou"));
					} else if (index == 1) {
						GameScene.show(new WndInfoArmorAbility(visitor.heroClass, ability));
					} else if (Dungeon.level == level && level.mobs.contains(RatKing.this)) {
						yell(Messages.get(RatKing.class, "crown_fine"));
					}
				}
			};
		});
	}

	private boolean crownOfferCurrent(Hero visitor, Level level, KingsCrown crown, Armor armor) {
		return Dungeon.level == level && Dungeon.hero == visitor && visitor.isAlive()
				&& isAlive() && level.mobs.contains(this) && canInteract(visitor)
				&& visitor.belongings.getItem(KingsCrown.class) == crown && visitor.belongings.armor() == armor;
	}

	private static ArmorAbility randomCrownArmorAbility() {
		HeroClass[] classes = HeroClass.values();
		int classCount = Math.min(12, classes.length);
		int abilityCount = 0;
		for (int i = 0; i < classCount; i++) {
			abilityCount += classes[i].armorAbilities().length;
		}
		if (abilityCount == 0) {
			return new Ratmogrify();
		}

		int selected = Random.Int(abilityCount);
		for (int i = 0; i < classCount; i++) {
			for (ArmorAbility ability : classes[i].armorAbilities()) {
				if (selected-- == 0) {
					return ability;
				}
			}
		}
		return new Ratmogrify();
	}
	
	@Override
	public String description() {
		if (Dungeon.hero != null && Dungeon.hero.armorAbility instanceof Ratmogrify){
			return Messages.get(this, "desc_crown");
		} else if (Holiday.getCurrentHoliday() == Holiday.APRIL_FOOLS){
			return Messages.get(this, "desc_birthday");
		} else if (Holiday.getCurrentHoliday() == Holiday.WINTER_HOLIDAYS){
			return Messages.get(this, "desc_winter");
		} else {
			return super.description();
		}
	}
}
