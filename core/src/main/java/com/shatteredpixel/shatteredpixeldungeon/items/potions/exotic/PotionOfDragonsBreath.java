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

package com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class PotionOfDragonsBreath extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_DRGBREATH;
	}

	@Override
	//need to override drink so that time isn't spent right away
	protected void drink(final Hero hero) {
		if (Dungeon.hero != hero || !hero.isAlive() || !hero.belongings.contains(this)) return;
		boolean prepaid = !isKnown();
		if (prepaid) {
			identify();
			curItem = detach(hero.belongings.backpack);
			if (curItem == null) return;
		}
		GameScene.selectCell(new BreathTargeter(hero, Dungeon.level, prepaid));
	}

	private final class BreathTargeter extends CellSelector.Listener {
		private final Hero hero;
		private final Level level;
		private final boolean prepaid;
		private boolean showingWindow;
		private boolean resolved;

		private BreathTargeter(Hero hero, Level level, boolean prepaid) {
			this.hero = hero;
			this.level = level;
			this.prepaid = prepaid;
		}

		private boolean current() {
			return Dungeon.hero == hero && Dungeon.level == level && hero.isAlive();
		}

		@Override
		public void onSelect(final Integer cell) {
			if (showingWindow || resolved || !current()) return;
			if (cell == null) {
				if (prepaid) confirmDiscard();
				else resolved = true;
				return;
			}

			resolved = true;
			if (!prepaid && (!hero.belongings.contains(PotionOfDragonsBreath.this)
					|| detach(hero.belongings.backpack) == null)) return;
			breathe(cell);
		}

		private void confirmDiscard() {
			showingWindow = true;
			GameScene.showOnRenderThread(() -> current() ? new WndOptions(new ItemSprite(PotionOfDragonsBreath.this),
					Messages.titleCase(name()), Messages.get(ExoticPotion.class, "warning"),
					Messages.get(ExoticPotion.class, "yes"), Messages.get(ExoticPotion.class, "no")) {
				{
					optionControlId(0, "selection.dragon_breath.discard");
					optionControlId(1, "selection.dragon_breath.aim");
				}

				@Override
				protected boolean optionCurrent(int index) {
					return current();
				}

				@Override
				protected void onSelect(int index) {
					showingWindow = false;
					if (!current()) return;
					if (index == 0) {
						resolved = true;
						hero.spendAndNext(1f);
					} else {
						GameScene.selectCell(BreathTargeter.this);
					}
				}

				@Override
				public void onBackPressed() {}
			} : null);
		}

		private void breathe(int cell) {
			hero.busy();
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.sprite.operate(hero.pos, () -> {
				if (!current()) return;
				hero.sprite.idle();
				hero.sprite.zap(cell);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);

				Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.WONT_STOP);
				int dist = Math.min(bolt.dist, 6);
				ConeAOE cone = new ConeAOE(bolt, 6, 60,
						Ballistica.STOP_SOLID | Ballistica.STOP_TARGET | Ballistica.IGNORE_SOFT_SOLID);

				// Display only the outer rays rather than a missile for every cell.
				for (Ballistica ray : cone.outerRays) {
					((MagicMissile) hero.sprite.parent.recycle(MagicMissile.class)).reset(
							MagicMissile.FIRE_CONE, hero.sprite, ray.path.get(ray.dist), null);
				}
				MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.FIRE_CONE, hero.sprite,
						bolt.path.get(dist / 2), () -> ignite(bolt, cone));
			});
		}

		private void ignite(Ballistica bolt, ConeAOE cone) {
			if (!current()) return;
			ArrayList<Integer> adjacentCells = new ArrayList<>();
			for (int cell : cone.cells) {
				if (cell == bolt.sourcePos) continue;
				if (level.map[cell] == Terrain.DOOR) {
					Level.set(cell, Terrain.OPEN_DOOR);
					GameScene.updateMap(cell);
				}

				if (level.adjacent(bolt.sourcePos, cell) && !level.flamable[cell]) {
					adjacentCells.add(cell);
				} else {
					GameScene.add(Blob.seed(cell, 5, Fire.class));
				}

				Char ch = Actor.findChar(cell);
				if (ch != null) {
					Buff.affect(ch, Burning.class).reignite(ch);
					Buff.affect(ch, Cripple.class, 5f);
				}
			}

			// Let a short-range cast reach flammable barricades and bookshelves beyond those cells.
			for (int cell : adjacentCells) {
				for (int offset : PathFinder.NEIGHBOURS4) {
					int next = cell + offset;
					if (level.trueDistance(next, bolt.sourcePos) > level.trueDistance(cell, bolt.sourcePos)
							&& level.flamable[next] && Fire.volumeAt(next, Fire.class) == 0) {
						GameScene.add(Blob.seed(next, 5, Fire.class));
					}
				}
			}

			if (!anonymous) applyBackfired(hero);
			hero.spendAndNext(1f);
			if (!anonymous) {
				Catalog.countUse(PotionOfDragonsBreath.class);
				if (Random.Float() < talentChance) Talent.onPotionUsed(hero, hero.pos, talentFactor);
			}
		}
		
		@Override
		public String prompt() {
			return Messages.get(PotionOfDragonsBreath.class, "prompt");
		}
	}
}
