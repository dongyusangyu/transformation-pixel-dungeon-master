package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Camera;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/** Four optional constraints, each bound to its original pair in the shuffled table. */
public class WndSeedNegativeTalents extends Window {
    private static String text(String key, Object... args) {
        return Messages.get(WndSeedNegativeTalents.class, key, args);
    }
    private final String[] slots = {"", "", "", ""};
    private final List<RedButton> buttons = new ArrayList<>();
    private final ScrollPane pane;

    public WndSeedNegativeTalents(List<String> selected, Consumer<List<String>> listener) {
        int w = Math.min(180, Camera.main.width - 16);
        int h = Math.min(185, Camera.main.height - 18);
        resize(w, h);
        RenderedTextBlock heading = PixelScene.renderTextBlock(text("heading"), 6);
        heading.hardlight(TITLE_COLOR);
        heading.setPos(3, 3);
        add(heading);
        Component content = new Component();
        pane = new ScrollPane(content);
        add(pane);
        pane.setRect(3, heading.bottom() + 8, w - 6, h - heading.bottom() - 32);
        for (int i = 0; i < 4; i++) {
            final int slot = i;
            if (selected != null && i < selected.size() && selected.get(i) != null && !"**".equals(selected.get(i))) slots[i] = selected.get(i);
            RenderedTextBlock label = PixelScene.renderTextBlock(text("group", i + 1, i * 2 + 1, i * 2 + 2), 5);
            content.add(label);
            label.setPos(0, i * 24+2);
            RedButton button = new RedButton(slots[i].isEmpty() ? text("unlimited") : emphasize(slots[i]), 6) {
                { hotArea.blockLevel = PointerArea.NEVER_BLOCK; }
                @Override protected void onClick() {
                    if (parent == null || WndSeedNegativeTalents.this.parent == null) return;
                    WndSeedNegativeTalents.this.parent.addToFront(new WndSeedIconSelection(
                            WndSeedNegativeTalents.text("group_title", slot + 1), WndSeedIconSelection.negativeTalents(), slots[slot], value -> {
                        slots[slot] = value;
                        text(value.isEmpty() ? WndSeedNegativeTalents.text("unlimited") : emphasize(value));
                    }));
                }
            };
            button.multiline = true;
            content.add(button);
            button.setRect(0, label.bottom() + 2, pane.width() - 3, 17);
            buttons.add(button);
        }
        content.setSize(pane.width(), 152);
        pane.setSize(pane.width(), pane.height());
        RedButton confirm = new RedButton(text("confirm"), 7) {
            @Override protected void onClick() {
                hide();
                listener.accept(new ArrayList<>(Arrays.asList(slots)));
            }
        };
        confirm.setRect(3, h - 20, (w - 8) / 2f, 17);
        add(confirm);
        RedButton cancel = new RedButton(text("cancel"), 7) {
            @Override protected void onClick() { hide(); }
        };
        cancel.setRect(confirm.right() + 2, h - 20, (w - 8) / 2f, 17);
        add(cancel);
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

    private static String emphasize(String value) {
        return "_" + value + "_";
    }
}
