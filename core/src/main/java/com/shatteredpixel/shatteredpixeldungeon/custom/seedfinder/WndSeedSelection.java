package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Scrollable selector used by the seed finder for global random-mode pools. */
public class WndSeedSelection extends Window {

    private final ScrollPane pane;

    private static String text(String key, Object... args) {
        return Messages.get(WndSeedSelection.class, key, args);
    }

    public interface Listener {
        void onSelected(List<String> values);
    }

    public WndSeedSelection(String title, List<String> options, List<String> selected, Listener listener) {
        this(title, options, selected, false, listener);
    }

    public WndSeedSelection(String title, List<String> options, List<String> selected,
                            boolean singleChoice, Listener listener) {
        int width = Math.min(PixelScene.landscape() ? 160 : 135, com.watabou.noosa.Camera.main.width - 14);
        int height = Math.min(PixelScene.landscape() ? 150 : 180, com.watabou.noosa.Camera.main.height - 16);
        resize(width, height);

        RenderedTextBlock heading = PixelScene.renderTextBlock(title, 6);
        heading.hardlight(TITLE_COLOR);
        heading.maxWidth(width - 6);
        heading.setPos(3, 3);
        add(heading);

        Set<String> selectedSet = new HashSet<>(selected == null ? new ArrayList<String>() : selected);
        ArrayList<CheckBox> boxes = new ArrayList<>();
        Component content = new Component();
        pane = new ScrollPane(content);
        float top = heading.bottom() + 2;
        float buttonHeight = 16;
        for (String option : options) {
            CheckBox box = new CheckBox(option) {
                { hotArea.blockLevel = com.watabou.noosa.PointerArea.NEVER_BLOCK; }
                @Override
                protected void onClick() {
                    super.onClick();
                    if (singleChoice && checked()) {
                        for (CheckBox other : boxes) {
                            if (other != this) {
                                other.checked(false);
                            }
                        }
                    }
                }
            };
            box.checked(selectedSet.contains(option));
            box.setRect(0, boxes.size() * (buttonHeight + 1), width - 6, buttonHeight);
            content.add(box);
            boxes.add(box);
        }
        content.setSize(width - 6, Math.max(1, boxes.size() * (buttonHeight + 1)));
        add(pane);
        pane.setRect(3, top, width - 6, height - top - 21);

        RedButton confirm = new RedButton(text("confirm"), 7) {
            @Override
            protected void onClick() {
                ArrayList<String> values = new ArrayList<>();
                for (int i = 0; i < boxes.size(); i++) {
                    if (boxes.get(i).checked()) {
                        values.add(options.get(i));
                    }
                }
                hide();
                listener.onSelected(values);
            }
        };
        confirm.setRect(3, height - 18, width - 6, 16);
        add(confirm);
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
}
