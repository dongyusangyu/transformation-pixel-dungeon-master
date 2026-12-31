package com.shatteredpixel.shatteredpixeldungeon.items.bombs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CursedFlame;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.CursedFlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;

public class CursedFlameBomb extends Firebomb {

	{
		image = EXItemSpriteSheet.CURSED_FLAME_BOMB;
	}

	@Override
	protected void ignite(int cell) {
		if (!CursedFlame.canIgnite(Dungeon.level, cell)) return;
		GameScene.add(Blob.seed(cell, Dungeon.level.pit[cell] ? 4 : 20, CursedFlame.class));
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			CellEmitter.get(cell).burst(CursedFlameParticle.FACTORY, 5);
		}
	}

	@Override
	public int value() {
		return super.value() + 30 * quantity;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{
			inputs = new Class[]{Firebomb.class, PotionOfLiquidFlame.class};
			inQuantity = new int[]{1, 1};
			cost = 0;
			output = CursedFlameBomb.class;
			outQuantity = 1;
		}
	}
}
