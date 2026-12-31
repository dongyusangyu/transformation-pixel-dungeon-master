package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PlatformSupport;
import com.watabou.utils.RectF;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Keeps the running search modal until its worker has actually stopped. */
public class WndSeedSearch extends Window {
    private static String message(String key, Object... args) {
        return Messages.get(WndSeedSearch.class, key, args);
    }
    private final ScrollPane pane;
    private final RenderedTextBlock body;
    private WndSeedResult illustratedBy;
    private String report;
    private Component illustratedBody;
    private final RedButton action;
    private final RedButton copy;
    private boolean running = true;
    private String seedCode;
    SeedFinder.SearchState lastState;

    public WndSeedSearch(String initial, Runnable stop) {
        int w = Math.min(260, Camera.main.width - 16);
        int h = Math.min(220, Camera.main.height - 18);
        resize(w, h);
        Component content = new Component();
        pane = new ScrollPane(content);
        add(pane);
        pane.setRect(3, 3, w - 6, h - 27);
        body = PixelScene.renderTextBlock(6);
        content.add(body);
        action = new RedButton(message("stop_search"), 7) {
            @Override protected void onClick() {
                if (running) {
                    enable(false);
                    text(WndSeedSearch.message("stopping"));
                    stop.run();
                } else {
                    hide();
                }
            }
        };
        action.setRect(3, h - 21, (w - 8) / 2f, 18);
        add(action);
        copy = new RedButton(message("copy_seed"), 7) {
            @Override protected void onClick() {
                if (seedCode != null) {
                    Gdx.app.getClipboard().setContents(seedCode);
                    text(WndSeedSearch.message("copied"));
                }
            }
        };
        copy.icon(Icons.COPY.get());
        copy.setRect(action.right() + 2, h - 21, (w - 8) / 2f, 18);
        copy.enable(false);
        add(copy);
        showText(initial);
        onSafeInsetsChanged(Game.platform.getSafeInsets(PlatformSupport.INSET_BLK));
    }

    @Override
    public void onSafeInsetsChanged(RectF insets) {
        if (pane != null && copy != null) {
            float scroll = pane.content().camera.scroll.y;
            int w = Math.min(260, (int) ((Game.width - insets.left - insets.right) / camera.zoom) - 16);
            int h = Math.min(220, (int) ((Game.height - insets.top - insets.bottom) / camera.zoom) - 18);
            resize(w, h);
            pane.setRect(3, 3, w - 6, h - 27);
            action.setRect(3, h - 21, (w - 8) / 2f, 18);
            copy.setRect(action.right() + 2, h - 21, (w - 8) / 2f, 18);
            showText(illustratedBy == null ? body.text() : report);
            pane.scrollTo(0, scroll);
        }
        super.onSafeInsetsChanged(insets);
    }

    @Override
    public boolean inheritsPreviousOffset() {
        return false;
    }

    @Override
    public void offset(int xOffset, int yOffset) {
        super.offset(xOffset, yOffset);
        pane.setPos(pane.left(), pane.top());
    }

    public void progress(SeedFinder.SearchState state) {
        if (!running || !exists) return;
        if (state.currentSeed == null) {
            lastState = state; // finish() renders the final totals and report together.
            return;
        }
        seedCode = state.bestCode;
        copy.enable(seedCode != null);
        showText(state.summary());
    }

    void finish(String result, WndSeedResult owner) {
        illustratedBy = owner;
        finish(result);
    }

    public void finish(String result) {
        if (!exists) return;
        running = false;
        seedCode = extractSeedCode(result);
        copy.enable(seedCode != null);
        action.text(message("close"));
        action.enable(true);
        String statistics = lastState == null ? "" : Messages.get(SeedFinder.class, "searched") + lastState.searched
                + "\n" + message("precise_searched") + lastState.preciseSearched
                + "\n" + message("query_time") + lastState.elapsedMillis / 1000f
                + message("seconds") + "\n\n";
        showText(statistics + (result == null ? message("query_failed") : result));
        pane.scrollTo(0, 0);
    }

    public boolean running() { return running; }

    void complete() {
        running = false;
        hide();
    }

    private void showText(String text) {
        float bottom;
        if (illustratedBy == null) {
            body.maxWidth((int) pane.width() - 6);
            body.text(text);
            body.setPos(3, 3);
            bottom = body.bottom();
        } else {
            if (illustratedBody != null) {
                pane.content().erase(illustratedBody);
                illustratedBody.destroy();
            }
            body.visible = false;
            report = text;
            illustratedBody = new Component();
            pane.content().add(illustratedBody);
            bottom = illustratedBy.drawReport(illustratedBody, (int)pane.width() - 6, text);
        }
        pane.content().setSize(pane.width(), Math.max(pane.height(), bottom + 6));
        pane.setSize(pane.width(), pane.height());
    }

    @Override public void onBackPressed() {
        if (!running) super.onBackPressed();
    }

    @Override public void hide() {
        if (!running) super.hide();
    }

    static String extractSeedCode(String result) {
        if (result == null) return null;
        Matcher matcher = Pattern.compile("(?<![A-Z])[A-Z]{3}-[A-Z]{3}-[A-Z]{3}(?![A-Z])").matcher(result);
        if (matcher.find()) return matcher.group();
        matcher = Pattern.compile(Pattern.quote(Messages.get(SeedFinder.class, "seed")) + "\\s*([A-Z]{9})").matcher(result);
        return matcher.find() ? matcher.group(1) : null;
    }
}
