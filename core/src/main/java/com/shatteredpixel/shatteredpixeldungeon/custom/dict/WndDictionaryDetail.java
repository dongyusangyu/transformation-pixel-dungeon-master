package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.RectF;

public class WndDictionaryDetail extends Window {

    private final ScrollPane pane;
    private final IconTitle title;

    public WndDictionaryDetail(DictionaryIndex.Entry entry) {
        this(entry, null);
    }

    public WndDictionaryDetail(DictionaryIndex.Entry entry, RectF screenBounds) {
        super();
        boolean desktop = DeviceCompat.isDesktop();
        int width = desktop || PixelScene.landscape() ? 200 : 126;
        int height = desktop ? 170 : PixelScene.landscape() ? 130 : 180;
        if (screenBounds != null) {
            width = Math.max(1, (int) (screenBounds.width() / camera.zoom) - chrome.marginHor());
            height = Math.max(1, (int) (screenBounds.height() / camera.zoom) - chrome.marginVer());
        } else if (desktop) {
            width = Math.min(width, Math.max(1, (int) PixelScene.uiCamera.width - chrome.marginHor()));
            height = Math.min(height, Math.max(1, (int) PixelScene.uiCamera.height - chrome.marginVer()));
        }
        resize(width, height);
        if (screenBounds != null) {
            // Keep the old fractional frame size; only the camera viewport needs whole pixels.
            chrome.size(screenBounds.width() / camera.zoom, screenBounds.height() / camera.zoom);
            camera.resize((int) Math.ceil(chrome.width()), (int) Math.ceil(chrome.height()));
            camera.x = Math.round(screenBounds.left);
            camera.y = Math.round(screenBounds.top);
            shadow.boxRect(camera.x / camera.zoom, camera.y / camera.zoom, chrome.width(), chrome.height());
        }

        Component content = new Component();
        pane = new ScrollPane(content);
        add(pane);

        title = new IconTitle(DictSpriteSheet.createImage(entry.imageSheet), entry.title);
        content.add(title);
        title.setRect(0, 0, width, 0);

        RenderedTextBlock body = PixelScene.renderTextBlock(6);
        body.text(entry.body, width - 4);
        content.add(body);
        body.setPos(2, title.bottom() + 2);
        content.setSize(width, body.bottom() + 2);

        float buttonTop = screenBounds == null ? height - 17 : chrome.height() - chrome.marginVer() - 15;
        pane.setRect(0, 0, width, buttonTop - 1);

        RedButton favorite = new RedButton(Messages.get(WndDictionaryDetail.class, IndexedDictBook.HISTORY.favorites.contains(entry.key) ? "unfavorite" : "favorite"), 6) {
            @Override
            protected void onClick() {
                IndexedDictBook.HISTORY.toggleFavorite(entry.key);
                text(Messages.get(WndDictionaryDetail.class, IndexedDictBook.HISTORY.favorites.contains(entry.key) ? "unfavorite" : "favorite"));
            }
        };
        favorite.agentMinControlId("journal.dictionary.detail.favorite");
        add(favorite);
        float padding = screenBounds == null ? 2 : 0;
        DetailButtonLayout buttons = detailButtonLayout(width - padding * 2);
        favorite.setRect(padding + buttons.favoriteLeft, buttonTop, buttons.favoriteWidth, 15);

        RedButton close = new RedButton(Messages.get(WndDictionaryDetail.class, "close"), 6) {
            @Override
            protected void onClick() {
                hide();
            }
        };
        close.agentMinControlId("journal.dictionary.detail.close");
        add(close);
        close.setRect(padding + buttons.closeLeft, buttonTop, buttons.closeWidth, 15);
    }

    public ScrollPane agentMinCliScrollPane() { return pane; }
    public IconTitle agentMinCliTitlebar() { return title; }

    static final class DetailButtonLayout {
        final float favoriteLeft;
        final float closeLeft;
        final float favoriteWidth;
        final float closeWidth;
        final float favoriteTop = 0;
        final float closeTop = 0;
        final boolean overlaps;

        private DetailButtonLayout(float buttonWidth, float gap) {
            favoriteLeft = 0;
            closeLeft = buttonWidth + gap;
            favoriteWidth = closeWidth = buttonWidth;
            overlaps = favoriteLeft + favoriteWidth > closeLeft;
        }
    }

    static DetailButtonLayout detailButtonLayout(float innerWidth) {
        float gap = 2f;
        return new DetailButtonLayout(Math.max(1f, (innerWidth - gap) / 2f), gap);
    }

    @Override
    public void onBackPressed() {
        // Details stay open when the inherited outside-click blocker calls this.
    }

    @Override
    public boolean inheritsPreviousOffset() {
        return false;
    }

    @Override
    public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        pane.setSize(pane.width(), pane.height());
    }

    @Override
    public void onSafeInsetsChanged(RectF insets) {
        super.onSafeInsetsChanged(insets);
        pane.setSize(pane.width(), pane.height());
    }

}
