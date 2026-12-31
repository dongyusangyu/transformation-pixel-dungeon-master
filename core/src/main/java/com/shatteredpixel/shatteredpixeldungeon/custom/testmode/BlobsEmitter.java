package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blizzard;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ConfusionGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Foliage;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.GooWarn;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Inferno;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ParalyticGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Regrowth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SacrificialFire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StormCloud;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfHealth;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Web;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ColorBlock;

import java.util.ArrayList;
import java.util.Arrays;

public class BlobsEmitter extends TestItem {

    {
        image = ItemSpriteSheet.CHAOTIC_CENSER;
        defaultAction = AC_PLACE;
    }

    private static ArrayList<Class<? extends Blob>> blobs = new ArrayList<>(Arrays.asList(
            Alchemy.class, Blizzard.class, ConfusionGas.class, CorrosiveGas.class,
            Electricity.class, Fire.class, Foliage.class, Freezing.class, GooWarn.class,
            Inferno.class, ParalyticGas.class, Regrowth.class, SacrificialFire.class,
            SmokeScreen.class, StenchGas.class, StormCloud.class, ToxicGas.class,
            WaterOfAwareness.class, WaterOfHealth.class, Web.class
    ));
//    private static ArrayList<Image> blobImages = new ArrayList<>(Arrays.asList(
//            new Speck().image(Speck.HEALING)
//    ));

    private static int previewColor(Class<? extends Blob> blobClass) {
        if (blobClass == Electricity.class) return 0xB8EAFF;
        if (blobClass == Fire.class) return 0xEE7722;
        if (blobClass == Foliage.class) return 0xD9F6B1;
        if (blobClass == Freezing.class) return 0xBBE8FF;
        if (blobClass == GooWarn.class) return 0xCF6750;
        if (blobClass == Regrowth.class) return 0x72D676;
        if (blobClass == SacrificialFire.class) return 0x4488EE;
        if (blobClass == Web.class) return 0xCCCCCC;
        if (blobClass == ToxicGas.class) return 0x50FF60;
        if (blobClass == CorrosiveGas.class) return 0xAAAAAA;
        if (blobClass == ConfusionGas.class) return 0x8900FF;
        if (blobClass == ParalyticGas.class) return 0xFFFF66;
        if (blobClass == StenchGas.class) return 0x003300;
        if (blobClass == StormCloud.class) return 0x8AD8D8;
        if (blobClass == Inferno.class) return 0xEE7722;
        if (blobClass == Blizzard.class) return 0xFFFFFF;
        if (blobClass == SmokeScreen.class) return 0x000000;
        return -1;
    }

    private static Image blobImage(int blobIndex) {
        Image image;
        switch (blobIndex) {
            case 0: image = new Speck().image(Speck.BUBBLE); break;
            case 1: image = new Speck().image(Speck.BLIZZARD); break;
            case 2: image = new Speck().image(Speck.CONFUSION); break;
            case 3: image = new Speck().image(Speck.CORROSION); break;
            case 4: image = new Speck().image(Speck.LIGHT); break;
            case 5: image = new Speck().image(Speck.JET); break;
            case 6: image = new Speck().image(Speck.LIGHT); break;
            case 7: image = new Speck().image(Speck.STAR); break;
            case 8: image = new Speck().image(Speck.BUBBLE); break;
            case 9: image = new Speck().image(Speck.INFERNO); break;
            case 10: image = new Speck().image(Speck.PARALYSIS); break;
            case 11: image = new Speck().image(Speck.STAR); break;
            case 12: image = new Speck().image(Speck.JET); break;
            case 13: image = new Speck().image(Speck.SMOKE); break;
            case 14: image = new Speck().image(Speck.STENCH); break;
            case 15: image = new Speck().image(Speck.STORM); break;
            case 16: image = new Speck().image(Speck.TOXIC); break;
            case 17: image = new Speck().image(Speck.QUESTION); break;
            case 18: image = new Speck().image(Speck.HEALING); break;
            case 19: image = new Speck().image(Speck.WOOL); break;
            default: image = new Speck().image(Speck.BUBBLE); break;
        }
        restorePreviewColor(image, blobIndex);
        return image;
    }

    private static void restorePreviewColor(Image image, int blobIndex) {
        int color = previewColor(blobs.get(blobIndex));
        if (color >= 0) image.hardlight(color);
    }

    private static int index = 0;
    private RenderedTextBlock name;
    private RenderedTextBlock desc;

    private static final String AC_PLACE = "place";
    private static final String AC_SET = "set";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_PLACE);
        actions.add(AC_SET);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_PLACE)) {
            GameScene.selectCell(new CellSelector.Listener() {
                @Override
                public void onSelect(Integer cell) {
                    if (cell!= null) {
                        GameScene.add(Blob.seed(cell, 50,blobs.get(index)));
//                        GLog.i(blobs.get(index).getSimpleName());
                    }
                }
                @Override
                public String prompt() {
                   return M.L(BlobsEmitter.class,"prompt");
                }
            });

        } else if (action.equals(AC_SET)) {
            GameScene.show(new SettingsWindow());
        }
    }

    public class SettingsWindow extends Window {
        public SettingsWindow() {
            BlobButton button;
            int x, y;

            for (int i = 0;i < blobs.size();i++) {
                button = new BlobButton(i);
                x = i % 6 * 18 + 2;
                y = i / 6 * 18 + 2;
                button.setRect(x,y,16,16);
                add(button);
            }

            name = PixelScene.renderTextBlock(Messages.get(BlobsEmitter.class, "alchemy"),9);
            name.setPos(5,84);
            name.hardlight(Window.TITLE_COLOR);
            add(name);

            desc = PixelScene.renderTextBlock(Messages.get(BlobsEmitter.class, "alchemy_desc"),7);
            desc.maxWidth(100);
            desc.setPos(5,name.bottom() + 2);
            add(desc);

            resize(110,(int) (desc.top() + desc.height() + 10));
        }

        private class BlobButton extends IconButton {

            private int blobIndex;
            private ColorBlock backdrop;

            public BlobButton(int blobIndex) {
                this.blobIndex = blobIndex;
                icon(blobImage(blobIndex));
                backdrop = new ColorBlock(16, 16, blobs.get(blobIndex) == SmokeScreen.class
                        ? 0xFFB8B8B8 : 0xFF303238);
                addToBack(backdrop);
            }

            @Override
            protected void layout() {
                super.layout();
                if (backdrop != null) {
                    backdrop.x = x + (width - 16) / 2f;
                    backdrop.y = y + (height - 16) / 2f;
                }
            }

            @Override
            protected void onPointerUp() {
                super.onPointerUp();
                restorePreviewColor(icon, blobIndex);
            }

            @Override
            public void onClick() {
                super.onClick();
                index = blobIndex;
                name.text(blobs.get(index).getSimpleName());
                name.text(M.L(BlobsEmitter.class,blobs.get(index).getSimpleName()));
                if (index == 0) {
                    desc.text(Messages.get(BlobsEmitter.class, "alchemy_desc"));
                } else if (index == 11) {
                    desc.text(Messages.get(BlobsEmitter.class, "regrowth_desc"));
                } else {
                    desc.text(M.L(blobs.get(index),"desc"));
                }

                if (parent instanceof SettingsWindow && ((SettingsWindow)parent).height < (desc.top() + desc.height() + 10)) {
                    resize(110,(int) (desc.top() + desc.height() + 10));
                }
            }
        }
    }
    

}
