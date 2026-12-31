package com.shatteredpixel.shatteredpixeldungeon.items.bombs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Rime;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;

public class RimeBomb extends FrostBomb {

	{
		image = EXItemSpriteSheet.RIME_BOMB;
	}

	@Override
	protected void freeze(int cell) {
		GameScene.add(Blob.seed(cell, 20, Freezing.class));
		Char ch = Actor.findChar(cell);
		if (ch != null && ch.isAlive()) Buff.affect(ch, Rime.class, 20f);
	}

	@Override
	public int value() {
		return super.value() + 30 * quantity;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {
		{
			inputs = new Class[]{FrostBomb.class, PotionOfFrost.class};
			inQuantity = new int[]{1, 1};
			cost = 0;
			output = RimeBomb.class;
			outQuantity = 1;
		}
	}
}
