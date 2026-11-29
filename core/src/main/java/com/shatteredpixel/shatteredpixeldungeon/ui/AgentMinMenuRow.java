package com.shatteredpixel.shatteredpixeldungeon.ui;

/** A native scroll row whose pointer callback is handled by its containing pane. */
public interface AgentMinMenuRow {
    String agentMinCliId();
    String agentMinCliText();
    boolean agentMinCliAvailable();
    void agentMinCliOpen();
}
