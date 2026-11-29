package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

import java.util.ArrayList;
import java.util.List;

public abstract class TalentChoiceWindow extends Window {
    protected final Hero talentOwner = Dungeon.hero;
    protected final List<Button> cliOptions = new ArrayList<>();

    public boolean agentMinCliCurrent() {
        return talentOwner != null && talentOwner == Dungeon.hero && talentOwner.isAlive() && exists && parent != null;
    }

    public final Button[] agentMinCliOptionButtons() {
        return cliOptions.toArray(new Button[0]);
    }

    public boolean agentMinCliOptionEnabled(Button button) {
        if (!agentMinCliCurrent() || !cliOptions.contains(button)) return false;
        ScrollPane pane = agentMinCliScrollPane();
        if (pane == null) return true;
        if (pane.content().camera == null || !pane.content().camera.visible) return false;
        float top = pane.content().camera.scroll.y;
        return button.top() >= top && button.bottom() <= top + pane.height()
                && button.left() >= 0 && button.right() <= pane.width();
    }

    public ScrollPane agentMinCliScrollPane() {
        return null;
    }
}
