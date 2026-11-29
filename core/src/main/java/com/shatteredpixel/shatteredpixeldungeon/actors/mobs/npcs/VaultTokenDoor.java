/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.DwarfToken;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VaultTokenDoorSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;

public class VaultTokenDoor extends NPC {

	/** The floor owns its doors, even while the actor scheduler is being rebuilt. */
	public static VaultTokenDoor findAt(int cell) {
		if (Dungeon.level == null || Dungeon.level.map[cell] != Terrain.LOCKED_DOOR) return null;
		for (Mob mob : Dungeon.level.mobs) {
			if (mob instanceof VaultTokenDoor && mob.pos == cell) return (VaultTokenDoor) mob;
		}
		return null;
	}

	{
		spriteClass = VaultTokenDoorSprite.class;

		properties.add(Property.IMMOVABLE);
		properties.add(Property.OBJECT);
	}

	@Override
	protected void throwItems() {
		Heap heap = Dungeon.level.heaps.get( pos );
		if (heap != null) {
			Dungeon.level.drop( heap.pickUp(), pos+Dungeon.level.width() ).sprite.drop( pos );
		}
	}

	@Override
	public boolean interact(Char c) {
		if (!(c instanceof Hero) || c != Dungeon.hero) return false;
		Hero hero = (Hero) c;
		Level level = Dungeon.level;
		int doorCell = pos;
		showConversation(() -> {
			if (pos != doorCell || level.map[doorCell] != Terrain.LOCKED_DOOR) return null;
			DwarfToken tokens = hero.belongings.getItem(DwarfToken.class);
			int amount = tokens == null ? 0 : tokens.quantity();
			String title = Messages.titleCase(name());
			String message = description() + "\n\n" + Messages.get(this,
					tokens == null ? "no_tokens" : amount < 10 ? "too_few_tokens" : "enough_tokens");
			if (amount < 10) return new WndTitledMessage(sprite(), title, message);

			return new WndOptions(sprite(), title, message, Messages.get(this, "open"), Messages.get(this, "not_yet")) {
				{
					optionControlId(0, "selection.vault.tokens.open");
					optionControlId(1, "selection.vault.tokens.later");
				}

				@Override
				protected boolean optionCurrent(int index) {
					return index != 0 || (canContinueConversation(hero, level) && pos == doorCell
							&& level.map[doorCell] == Terrain.LOCKED_DOOR
							&& hero.belongings.getItem(DwarfToken.class) == tokens && tokens.quantity() == amount);
				}

				@Override
				protected void onSelect(int index) {
					if (index != 0) return;
					hero.sprite.operate(doorCell);
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
					Sample.INSTANCE.playDelayed(Assets.Sounds.UNLOCK, 0.25f);
					GLog.p(Messages.get(VaultTokenDoor.class, "unlocked"));
					VaultTokenDoor.this.destroy();
					Level.set(doorCell, Terrain.DOOR);
					GameScene.updateMap(doorCell);
					ScrollOfMagicMapping.discover(doorCell);
					sprite.killAndErase();
					tokens.detachAll(hero.belongings.backpack);
				}
			};
		});
		return false;
	}

	@Override
	public int defenseSkill( Char enemy ) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage( int dmg, Object src, DamageTag... damageTags) {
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
}
