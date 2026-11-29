package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;

/** Only the crystal's native, dismiss-only errors opt in; ordinary errors remain manual. */
public final class WndEscapeCrystalError extends WndError implements AgentMinQuestOptions {
    public WndEscapeCrystalError(String message) {
        super(message);
    }

    @Override public Button[] agentMinCliOptionButtons() {
        return new Button[0];
    }

    @Override public boolean agentMinCliQuestOptionCurrent(Button button) {
        return false;
    }

    @Override public ScrollPane agentMinCliQuestScrollPane() {
        return sp;
    }
}
