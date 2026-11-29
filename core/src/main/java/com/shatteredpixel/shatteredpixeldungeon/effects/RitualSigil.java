package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Image;

/** Four high-contrast single-tile silhouettes, readable without their warning colors. */
public enum RitualSigil {
    POINT, CROSS, DOUBLE_RING, INWARD_ARROWS;

    private static final int SIZE = 13;
    private static final String TEXTURE = "ritual-warning-sigils";

    Image image() {
        SmartTexture texture = TextureCache.create(TEXTURE, SIZE * values().length, SIZE);
        synchronized (texture) {
            Pixmap map = texture.bitmap;
            if (map.getPixel(SIZE / 2, SIZE / 2) == 0) {
                map.setColor(0xFFFFFFFF);
                for (RitualSigil shape : values()) shape.draw(map, SIZE * shape.ordinal());
                texture.filter(Texture.NEAREST, Texture.NEAREST);
            }
        }
        return new Image(texture, SIZE * ordinal(), 0, SIZE, SIZE);
    }

    private void draw(Pixmap map, int offset) {
        switch (this) {
            case POINT:
                map.fillCircle(offset + 6, 6, 3);
                break;
            case CROSS:
                map.drawLine(offset + 2, 2, offset + 10, 10);
                map.drawLine(offset + 2, 10, offset + 10, 2);
                break;
            case DOUBLE_RING:
                map.drawCircle(offset + 6, 6, 5);
                map.drawCircle(offset + 6, 6, 2);
                break;
            case INWARD_ARROWS:
                map.drawLine(offset + 0, 6, offset + 4, 6);
                map.drawLine(offset + 2, 4, offset + 4, 6);
                map.drawLine(offset + 2, 8, offset + 4, 6);
                map.drawLine(offset + 12, 6, offset + 8, 6);
                map.drawLine(offset + 10, 4, offset + 8, 6);
                map.drawLine(offset + 10, 8, offset + 8, 6);
                break;
        }
    }
}
