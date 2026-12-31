package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

import java.util.Locale;

public class WndDictionaryCategoryPicker extends Window {

    public WndDictionaryCategoryPicker(final DictionaryPane owner) {
        super();
        int width = PixelScene.landscape() ? 150 : 126;
        int height = 132;
        resize(width, height);

        RedButton all = new RedButton(Messages.get(WndDictionaryCategoryPicker.class, "all"), 7) {
            @Override
            protected void onClick() {
                hide();
                owner.setCategory(null);
            }
        };
        all.agentMinControlId("journal.dictionary.category.all");
        add(all);
        all.setRect(2, 2, width - 4, 16);

        DictionaryJournal[] categories = DictionaryIndex.legacyCategoryOrder();
        float top = 20;
        float buttonWidth = (width - 6) / 2f;
        for (int i = 0; i < categories.length; i++) {
            final DictionaryJournal category = categories[i];
            RedButton button = new RedButton(WndDictionaryIndex.categoryLabel(category), 7) {
                @Override
                protected void onClick() {
                    hide();
                    owner.setCategory(category);
                }
            };
            button.agentMinControlId("journal.dictionary.category." + category.name().toLowerCase(Locale.ROOT));
            add(button);
            button.setRect(2 + (i % 2) * (buttonWidth + 2), top + (i / 2) * 20,
                    buttonWidth, 18);
        }
    }

    public WndDictionaryCategoryPicker(WndDictionaryIndex owner) {
        this(owner.pane());
    }
}
