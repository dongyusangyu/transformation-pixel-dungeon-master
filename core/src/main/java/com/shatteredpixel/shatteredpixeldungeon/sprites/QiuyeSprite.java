package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.glwrap.Quad;
import com.watabou.noosa.TextureFilm;

public class QiuyeSprite extends MobSprite {

	public QiuyeSprite() {
		texture(Assets.Sprites.QIUYE);
		TextureFilm frames = new TextureFilm(texture, 16, 16);

		idle = new Animation(2, true);
		idle.frames(frames, 0, 1);
		run = idle.clone();
		attack = idle.clone();
		zap = idle.clone();
		die = new Animation(1, false);
		die.frames(frames, 0);
		play(idle);
	}

	@Override
	protected void updateVertices() {
		// Both frames have their feet centered at x=6 in a 16px cell.
		float offset = flipHorizontal ? -2 : 2;
		Quad.fillXY(vertices, offset, width + offset, 0, height);
		dirty = true;
	}
}
