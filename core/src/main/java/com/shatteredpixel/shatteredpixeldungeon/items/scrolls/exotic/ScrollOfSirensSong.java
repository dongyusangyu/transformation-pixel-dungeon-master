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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.Game;
import com.watabou.noosa.Scene;

public class ScrollOfSirensSong extends ExoticScroll {
	
	{
		icon = ItemSpriteSheet.Icons.SCROLL_SIREN;
	}

	private CellSelector.Listener targeter;
	
	@Override
	public void doRead() {
		Hero user = curUser;
		boolean identifiedByUse = !isKnown();
		if (identifiedByUse) {
			identify();
			if (detach(user.belongings.backpack) == null) return;
		}
		targeter = new SongRead(user, identifiedByUse);
		GameScene.selectCell(targeter);
	}

	private final class SongRead extends CellSelector.Listener {
		private final Hero user;
		private final Level level = Dungeon.level;
		private final boolean identifiedByUse;
		private Scene scene = Game.scene();
		private boolean finished;

		SongRead(Hero user, boolean identifiedByUse) {
			this.user = user;
			this.identifiedByUse = identifiedByUse;
		}

		private boolean current() {
			return !finished && targeter == this && Dungeon.hero == user && Dungeon.level == level
					&& user.isAlive() && (anonymous || identifiedByUse
					|| user.belongings.contains(ScrollOfSirensSong.this) && quantity() > 0);
		}

		private Mob target(int cell) {
			if (!current() || cell < 0 || cell >= level.length() || !level.heroFOV[cell]) return null;
			Char ch = Actor.findChar(cell);
			if (!(ch instanceof Mob)) return null;
			Mob mob = (Mob) ch;
			return level.mobs.contains(mob) && mob.isAlive() && mob.invisible == 0
					&& mob.isVisibleEnemyForHero() && mob.alignment != Char.Alignment.ALLY ? mob : null;
		}

		@Override
		public boolean agentMinCliCanSelect(int cell) {
			return target(cell) != null;
		}

		@Override
		public boolean canRestoreAfterSceneReset() {
			return current();
		}

		@Override
		public void onSelect(Integer cell) {
			if (!current()) return;
			if (cell == null){
				// The rebuilt scene's first Actor ready() resets its cell listener once more.
				if (!Actor.threadIdle() && Game.scene() != scene && Game.scene() instanceof GameScene) {
					scene = Game.scene();
					GameScene.runInputOnRenderThread(() -> {
						if (current() && GameScene.agentMinCliCellListener() == null) GameScene.selectCell(this);
					});
					return;
				}
				finished = true;
				return;
			}

			Mob target = target(cell);
			finished = true;
			if (target == null && !anonymous && !identifiedByUse) {
				GLog.w(Messages.get(ScrollOfSirensSong.class, "cancel"));
				return;
			}
			if (!anonymous && !identifiedByUse) detach(user.belongings.backpack);

			user.sprite.centerEmitter().start( Speck.factory( Speck.HEART ), 0.2f, 5 );
			Sample.INSTANCE.play( Assets.Sounds.CHARMS );
			Sample.INSTANCE.playDelayed( Assets.Sounds.LULLABY, 0.1f );

			for (Mob mob : level.mobs.toArray( new Mob[0] )) {
				if (mob.pos >= 0 && mob.pos < level.length() && level.heroFOV[mob.pos]
						&& mob.isAlive() && mob.invisible == 0 && mob.isVisibleEnemyForHero()
						&& mob != target && mob.alignment != Char.Alignment.ALLY) {
					Buff.affect( mob, Charm.class, Charm.DURATION ).object = user.id();
					mob.sprite.centerEmitter().start( Speck.factory( Speck.HEART ), 0.2f, 5 );
				}
			}

			if (target != null) {
				if (target.isImmune(Enthralled.class)
						|| !AllyBuff.affectAndLoot(target, user, Enthralled.class)) {
					Buff.affect( target, Charm.class, Charm.DURATION ).object = user.id();
				}
				target.sprite.centerEmitter().burst( Speck.factory( Speck.HEART ), 10 );
			}

			readAnimation(user);
		}

		@Override
		public String prompt() {
			return Messages.get(ScrollOfSirensSong.class, "prompt");
		}

	}

	public static class Enthralled extends AllyBuff {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		@Override
		public boolean attachTo(Char target) {
			if (super.attachTo(target)) {
				if (target instanceof Mob) {
					Necronomicon.clearSoulBound((Mob) target);
				}
				return true;
			}
			return false;
		}

		@Override
		public void fx(boolean on) {
            if (on) target.sprite.add(CharSprite.State.HEARTS);
            else    target.sprite.remove(CharSprite.State.HEARTS);

		}

		@Override
		public int icon() {
			return BuffIndicator.HEART;
		}
	}
	
}
