package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.utils.DeviceCompat;

/** Window wrapper for the dictionary pane when a standalone view is needed. */
public class WndDictionaryIndex extends Window {

    public static final int PORTRAIT_WIDTH = 126;
    public static final int PORTRAIT_HEIGHT = 180;
    public static final int LANDSCAPE_WIDTH = 180;
    public static final int LANDSCAPE_HEIGHT = 140;

    private final DictionaryPane pane;

    public WndDictionaryIndex() {
        super();
        boolean landscape = PixelScene.landscape();
        int width = widthFor(landscape, DeviceCompat.isDesktop());
        int height = landscape ? LANDSCAPE_HEIGHT : PORTRAIT_HEIGHT;
        resize(width, height);

        pane = new DictionaryPane();
        add(pane);
        pane.setRect(0, 0, width, height);
        pane.updateList();
    }

    @Override
    public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        pane.layout();
    }

    @Override
    public void onSafeInsetsChanged() {
        super.onSafeInsetsChanged();
        pane.layout();
    }

    public static String categoryLabel(DictionaryJournal category) {
        return Messages.get(DictionaryPane.class, "category_" + (category == null ? "all" : category.name()));
    }

    public static LayoutSpec layoutSpec(boolean landscape) {
        return layoutSpec(landscape, false);
    }

    public static LayoutSpec layoutSpec(boolean landscape, boolean desktop) {
        DictionaryPane.LayoutSpec spec = DictionaryPane.layoutSpec(landscape, desktop);
        return new LayoutSpec(spec.width, spec.height, spec.resultTop, spec.previewHeight);
    }

    public static int widthFor(boolean landscape, boolean desktop) {
        return landscape || desktop ? LANDSCAPE_WIDTH : PORTRAIT_WIDTH;
    }

    public static class LayoutSpec {
        public final int width;
        public final int height;
        public final int resultTop;
        public final int previewHeight;

        private LayoutSpec(int width, int height, int resultTop, int previewHeight) {
            this.width = width;
            this.height = height;
            this.resultTop = resultTop;
            this.previewHeight = previewHeight;
        }
    }

    public DictionaryPane pane() {
        return pane;
    }
}
