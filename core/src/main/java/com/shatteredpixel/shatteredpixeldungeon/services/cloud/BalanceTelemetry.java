package com.shatteredpixel.shatteredpixeldungeon.services.cloud;

import com.badlogic.gdx.utils.JsonReader;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinBridgeConfig;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinCliPolicy;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedFinder;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

/** Optional, pseudonymous observations. Neither the queue nor consent is part of global_data. */
public final class BalanceTelemetry {
    private static final String CONSENT = "balance_consent_v1";
    private static final String QUEUE = "balance_queue_v1";
    private static final String RUN = "balance_run_v1";
    private static final String ORDER = "balance_order";
    private static String run, session, sending;
    private static int order;

    private BalanceTelemetry() {}

    private static String id() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private static String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes("UTF-8"));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : digest) hex.append(Integer.toHexString((b & 255) | 256).substring(1));
            return hex.toString();
        } catch (Exception unavailable) {
            return "";
        }
    }

    private static String actor() {
        String uid = CloudSyncService.currentPlayerUUID();
        return uid.length() == 36 ? hash("tpd-balance-v1:" + uid) : "";
    }

    private static String consent() {
        if (AgentMinCliPolicy.cloudDisabled() || AgentMinBridgeConfig.ENABLED) return "";
        String value = SPDSettings.getString(CONSENT, "");
        return value.length() == 96 && value.substring(0, 64).equals(actor()) ? value : "";
    }

    public static boolean enabled() {
        try {
            return !consent().isEmpty();
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static synchronized void enable(boolean on) {
        run = session = sending = null;
        SPDSettings.put(CONSENT, "");
        SPDSettings.put(QUEUE, "");
        if (on && !actor().isEmpty()) SPDSettings.put(CONSENT, actor() + id());
    }

    private static boolean eligible() {
        return Dungeon.hero != null && !Dungeon.dailyReplay && !SeedFinder.isSearching()
                && (Dungeon.challenges & Challenges.TEST_MODE) == 0
                && (Dungeon.daily || Dungeon.customSeedText == null || Dungeon.customSeedText.isEmpty());
    }

    public static synchronized void start() {
        run = session = null;
        if (!enabled() || !eligible()) return;
        begin(Dungeon.hero.heroClass.name(), mode(), Dungeon.challenges);
    }

    private static String mode() {
        return Dungeon.daily ? "daily" : Dungeon.newCycle ? "cycle" : Dungeon.hero.randomMode ? "random" : "normal";
    }

    static synchronized void begin(String hero, String mode, int mask) {
        if (!enabled() || mask < 0 || mask > 32767) return;
        session = consent();
        run = id();
        order = 0;
        Bundle e = event("start");
        e.put("hero", hero);
        e.put("mode", mode);
        e.put("mask", mask);
        e.put("rules", Dungeon.rulesVersion);
        e.put("generation", Dungeon.generationVersion);
        enqueue(e, true);
    }

    public static synchronized void save(Bundle b) {
        if (run != null && enabled() && session.equals(consent())) {
            // The nonce prevents an old slot from being reassigned after a change of consent.
            b.put(RUN, session.substring(64) + run);
            b.put(ORDER, order);
        }
    }

    public static synchronized void load(Bundle b) {
        run = session = null;
        if (!b.contains(RUN) || !enabled() || !eligible()) return;
        String saved = b.getString(RUN);
        String current = consent();
        if (saved != null && saved.matches("[0-9a-f]{64}") && saved.startsWith(current.substring(64))) {
            session = current;
            run = saved.substring(32);
            order = b.getInt(ORDER);
        }
    }

    private static boolean active() {
        return run != null && enabled() && session.equals(consent()) && eligible();
    }

    private static Bundle event(String kind) {
        Bundle e = new Bundle();
        e.put("kind", kind);
        e.put("run", run);
        e.put("id", id());
        e.put("build", Math.max(Game.versionCode, 0));
        return e;
    }

    public static synchronized String offer(int tier, Collection<Talent> candidates, boolean prism) {
        if (!active() || tier < 1 || tier > Dungeon.hero.talents.size()) return null;
        ArrayList<Talent> options = new ArrayList<>(candidates);
        options.removeAll(Dungeon.hero.talents.get(tier - 1).keySet());
        if (options.isEmpty() || options.size() > 16) return null;
        String round = id();
        Bundle e = event("offer");
        String[] names = new String[options.size()];
        int index = 0;
        for (Talent option : options) names[index++] = option.name();
        e.put("round", round);
        e.put("source", prism ? "prism" : "scroll");
        e.put("options", names);
        e.put("tier", tier);
        e.put("depth", Dungeon.depth);
        e.put("branch", Dungeon.branch);
        e.put("order", ++order);
        enqueue(e, false);
        return round;
    }

    public static synchronized void decide(String round, Talent chosen) {
        if (round == null || !active()) return;
        Bundle e = event(chosen == null ? "cancel" : "pick");
        e.put("round", round);
        if (chosen != null) e.put("choice", chosen.name());
        enqueue(e, true);
    }

    public static synchronized void target(Talent chosen) {
        if (chosen == null || !active()) return;
        Bundle e = event("target");
        e.put("choice", chosen.name());
        enqueue(e, true);
    }

    public static synchronized void finish(boolean won, String sub, Class<?> cause, String game) {
        if (!active()) return;
        Bundle e = event("result");
        String name = cause == null ? "" : cause.getSimpleName();
        e.put("cause", name.matches("[A-Za-z][A-Za-z0-9_]{0,70}") ? name : "UNKNOWN");
        e.put("won", won);
        e.put("sub", sub.isEmpty() ? "UNKNOWN" : sub);
        e.put("mode", mode());
        e.put("rules", Dungeon.rulesVersion);
        e.put("depth", Dungeon.depth);
        e.put("branch", Dungeon.branch);
        e.put("game", game.replace("-", ""));
        run = session = null;
        enqueue(e, true);
    }

    // Only append while a batch is in flight. A successful response removes exactly its prefix.
    private static void enqueue(Bundle e, boolean send) {
        try {
            String pending = SPDSettings.getString(QUEUE, "");
            if (pending.length() < 52000 && pending.split("\n").length < 64) {
                SPDSettings.put(QUEUE, pending + e + "\n");
            }
            if (send) flush();
        } catch (RuntimeException ignored) {
            // Optional telemetry must not interrupt a turn or ranking submission.
        }
    }

    public static synchronized void flush() {
        if (sending != null || !enabled()) return;
        try {
            String batch = SPDSettings.getString(QUEUE, "");
            if (batch.isEmpty() || !batch.endsWith("\n")) return;
            String owner = consent();
            String body = "{\"schema\":1,\"actor\":\"" + owner.substring(0, 64)
                    + "\",\"events\":[" + batch.trim().replace('\n', ',') + "]}";
            sending = owner;
            CloudSyncService.sendBalanceBatch(body, () -> owner.equals(consent()), new CloudHttpClient.Listener() {
                @Override public void onResponse(int status, String response) {
                    boolean accepted = false;
                    try {
                        accepted = status == 200 && new JsonReader().parse(response).getBoolean("ok", false);
                    } catch (RuntimeException ignored) {}
                    complete(owner, batch, accepted);
                }

                @Override public void onFailure(CloudHttpClient.Failure failure) {
                    complete(owner, batch, false);
                }
            });
        } catch (RuntimeException ignored) {
            sending = null;
        }
    }

    private static synchronized void complete(String owner, String batch, boolean accepted) {
        if (!owner.equals(sending)) return;
        sending = null;
        try {
            if (!accepted || !owner.equals(consent())) return;
            String pending = SPDSettings.getString(QUEUE, "");
            if (!pending.startsWith(batch)) return;
            SPDSettings.put(QUEUE, pending.substring(batch.length()));
            if (pending.length() > batch.length()) flush();
        } catch (RuntimeException ignored) {
            // Retain the same ids for an idempotent retry.
        }
    }
}
