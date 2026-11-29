package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;

/** Opt-in only: expose the actual buttons and recheck quest state before using them. */
public interface AgentMinQuestOptions {
    Button[] agentMinCliOptionButtons();

    boolean agentMinCliQuestOptionCurrent(Button button);

    default ScrollPane agentMinCliQuestScrollPane() { return null; }

    static boolean attending(NPC npc) {
        return npc != null && npc.isAlive() && Dungeon.level != null && Dungeon.level.mobs.contains(npc);
    }
}
