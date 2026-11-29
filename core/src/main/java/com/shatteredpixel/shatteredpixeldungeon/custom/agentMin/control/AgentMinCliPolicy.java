package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

/** Process-scoped isolation: installed before game data is loaded, never toggled in a run. */
public final class AgentMinCliPolicy {
    private static volatile boolean cloudDisabled;

    private AgentMinCliPolicy() { }

    public static void disableCloudSync() { cloudDisabled = true; }

    public static boolean cloudDisabled() { return cloudDisabled; }
}
