package com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.RankingRestart;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.watabou.noosa.Scene;
import com.watabou.utils.Bundle;

import java.util.*;

/** Render-thread ranking summaries. Historical heroes are loaded only by the native detail window. */
public final class AgentMinRankingFlow {
    private final Map<String, Rankings.Record> records = new HashMap<>();
    private final Map<String, Bundle> data = new HashMap<>();
    private long revision;
    private String signature = "";
    private String frozen;

    public JsonValue capture(Scene scene, boolean activeRun, boolean transition, boolean modal) {
        if (activeRun || transition || !menuScene(scene)) {
            JsonValue result = new JsonReader().parse(frozen == null
                    ? "{\"available\":false,\"rankingRevision\":\"0\",\"normal\":[],\"hall\":[],\"new-cycle\":[]}" : frozen);
            result.remove("canOpen");
            result.addChild("canOpen", new JsonValue(false));
            result.addChild("stale", new JsonValue(true));
            return result;
        }
        JsonValue result = new JsonValue(JsonValue.ValueType.object);
        result.addChild("available", new JsonValue(Rankings.INSTANCE.records != null));
        result.addChild("canOpen", new JsonValue(Rankings.INSTANCE.records != null && !modal));
        Map<String, Rankings.Record> next = new HashMap<>();
        Map<String, Bundle> nextData = new HashMap<>();
        for (String kind : Arrays.asList("normal", "hall", "new-cycle")) {
            JsonValue rows = new JsonValue(JsonValue.ValueType.array);
            for (Rankings.Record record : list(kind)) {
                JsonValue row = new JsonValue(JsonValue.ValueType.object);
                row.addChild("recordId", new JsonValue(record.gameID == null ? "" : record.gameID));
                row.addChild("class", new JsonValue(record.heroClass == null ? "" : record.heroClass.name()));
                row.addChild("level", new JsonValue(record.herolevel));
                row.addChild("depth", new JsonValue(record.depth));
                row.addChild("score", new JsonValue(record.score));
                row.addChild("win", new JsonValue(record.win));
                row.addChild("newCycle", new JsonValue(record.newCycle));
                row.addChild("restarted", new JsonValue(record.restarted));
                row.addChild("eligibleNewCycle", new JsonValue(RankingRestart.canBegin(record)));
                row.addChild("date", new JsonValue(record.date == null ? "" : record.date));
                row.addChild("version", new JsonValue(record.version == null ? "" : record.version));
                rows.addChild(row);
                String key = key(kind, record.gameID);
                // Ambiguous/absent IDs cannot be used as a positional fallback.
                if (next.containsKey(key)) next.put(key, null);
                else next.put(key, record);
                nextData.put(key, record.gameData);
            }
            result.addChild(kind, rows);
        }
        String current = result.toJson(JsonWriter.OutputType.json);
        if (!current.equals(signature) || !sameReferences(records, next) || !sameReferences(data, nextData)) {
            revision++;
            signature = current;
        }
        records.clear(); records.putAll(next);
        data.clear(); data.putAll(nextData);
        result.addChild("rankingRevision", new JsonValue(Long.toString(revision)));
        frozen = result.toJson(JsonWriter.OutputType.json);
        return result;
    }

    public String validate(Map<String, String> args, Scene scene, boolean activeRun) {
        if (args.size() != (args.containsKey("recordId") ? 5 : 4) || !args.keySet().containsAll(
                Arrays.asList("sceneId", "uiRevision", "kind", "rankingRevision"))) return "INVALID_ARGUMENTS";
        if (!Arrays.asList("normal", "hall", "new-cycle").contains(args.get("kind"))) return "INVALID_RANKING_KIND";
        if (activeRun || !menuScene(scene)) return "RANKING_NOT_AVAILABLE";
        if (!Long.toString(revision).equals(args.get("rankingRevision"))) return "STALE_RANKING";
        if (Rankings.INSTANCE.records == null) return "RANKING_UNAVAILABLE";
        return args.containsKey("recordId") && resolve(args.get("kind"), args.get("recordId")) == null
                ? "RECORD_NOT_FOUND" : null;
    }

    public Rankings.Record resolve(String kind, String id) {
        if (id == null || id.isEmpty()) return null;
        String key = key(kind, id);
        Rankings.Record record = records.get(key);
        if (record == null || record.gameData != data.get(key)) return null;
        int matches = 0;
        boolean same = false;
        for (Rankings.Record live : list(kind)) if (id.equals(live.gameID)) {
            matches++;
            same |= live == record;
        }
        return matches == 1 && same ? record : null;
    }

    public RecordRef pin(String kind, String id) {
        Rankings.Record record = resolve(kind, id);
        return record == null ? null : new RecordRef(kind, id, record);
    }

    public Rankings.Record resolve(RecordRef requested) {
        if (requested == null) return null;
        Rankings.Record current = resolve(requested.kind, requested.id);
        return current == requested.record && current.gameData == requested.data ? current : null;
    }

    public static final class RecordRef {
        private final String kind, id;
        private final Rankings.Record record;
        private final Bundle data;

        private RecordRef(String kind, String id, Rankings.Record record) {
            this.kind = kind;
            this.id = id;
            this.record = record;
            this.data = record.gameData;
        }
    }

    public static boolean menuScene(Scene scene) {
        return scene instanceof TitleScene || scene instanceof StartScene
                || scene instanceof RankingsScene || scene instanceof HeroHallScene;
    }

    public static Class<? extends PixelScene> sceneType(String kind) {
        return kind.equals("hall") ? HeroHallScene.class
                : kind.equals("new-cycle") ? NewCycleRankingsScene.class : RankingsScene.class;
    }

    private static List<Rankings.Record> list(String kind) {
        if (Rankings.INSTANCE.records == null) return Collections.emptyList();
        return kind.equals("hall") ? Rankings.INSTANCE.heroHallRecords()
                : Rankings.INSTANCE.recordsForCycle(kind.equals("new-cycle"));
    }

    private static boolean sameReferences(Map<String, ?> left, Map<String, ?> right) {
        if (!left.keySet().equals(right.keySet())) return false;
        for (String key : left.keySet()) if (left.get(key) != right.get(key)) return false;
        return true;
    }

    private static String key(String kind, String id) { return kind + ":" + id; }
}
