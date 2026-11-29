package com.shatteredpixel.shatteredpixeldungeon.custom.dict;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

/** Selects one dictionary section without cycling through unrelated filters. */
public class WndDictionarySectionPicker extends Window {

    private static final String[] SECTIONS = {
            DictionaryIndex.ALL, "tower", "boss", "missile",
            "melee", "enchant", "quest", "info"
    };

    public WndDictionarySectionPicker(final DictionaryPane owner) {
        super();
        int width = PixelScene.landscape() ? 150 : 126;
        int height = 112;
        resize(width, height);

        RedButton all = new RedButton("全部章节", 7) {
            @Override
            protected void onClick() {
                hide();
                owner.setSection(DictionaryIndex.ALL);
            }
        };
        all.agentMinControlId("journal.dictionary.section.all");
        add(all);
        all.setRect(2, 2, width - 4, 16);

        float top = 20;
        float buttonWidth = (width - 6) / 2f;
        for (int i = 1; i < SECTIONS.length; i++) {
            final String section = SECTIONS[i];
            RedButton button = new RedButton(label(section), 7) {
                @Override
                protected void onClick() {
                    hide();
                    owner.setSection(section);
                }
            };
            button.agentMinControlId("journal.dictionary.section." + section);
            add(button);
            int index = i - 1;
            button.setRect(2 + (index % 2) * (buttonWidth + 2), top + (index / 2) * 20,
                    buttonWidth, 18);
        }
    }

    private static String label(String section) {
        if ("tower".equals(section)) return "高塔";
        if ("boss".equals(section)) return "Boss";
        if ("missile".equals(section)) return "投掷";
        if ("melee".equals(section)) return "近战";
        if ("enchant".equals(section)) return "附魔";
        if ("quest".equals(section)) return "任务";
        return "说明";
    }
}
