package com.watabou.input;

/** Non-consuming notification before queued player input reaches UI listeners. */
public final class InputActivity {
    private static volatile Runnable listener;
    private InputActivity() { }
    public static void setListener(Runnable value) { listener = value; }
    static void notifyInput() {
        Runnable current = listener;
        if (current != null) current.run();
    }
}
