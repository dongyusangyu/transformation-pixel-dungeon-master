package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/** Semantic control client; credentials stay in private files, never command arguments or output. */
final class AgentMinCliUiClient {
    private final int port, timeout;
    private final String authorization, session;
    private int responseCode;

    private AgentMinCliUiClient(JsonValue connection, int timeout) throws IOException {
        if (!"127.0.0.1".equals(connection.getString("host"))) throw new IOException("LOCAL_ONLY");
        port = connection.getInt("port");
        if (port < 1 || port > 65535) throw new IOException("INVALID_PORT");
        authorization = connection.getString("token");
        session = connection.getString("sessionId");
        this.timeout = timeout;
    }

    static int cancelRequest(Map<String, String> options, boolean json, PrintStream output) throws IOException {
        if (!Arrays.asList("--connection", "--request-id", "--session-id", "--timeout-ms", "--control-file")
                .containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        String id = options.getOrDefault("--request-id", "");
        String expectedSession = options.get("--session-id");
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (!id.matches("[A-Za-z0-9_.:-]{1,128}") || timeout < 1 || timeout > 300000
                || expectedSession != null && !expectedSession.matches("[A-Za-z0-9_-]{1,128}")) {
            throw new IllegalArgumentException();
        }
        Path connection = Paths.get(options.get("--connection")).toAbsolutePath();
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(connection), timeout);
        if (expectedSession != null && !expectedSession.equals(client.session)) {
            JsonValue result = object();
            add(result, "requestId", id);
            add(result, "sessionId", expectedSession);
            add(result, "state", "unknown");
            add(result, "error", "SESSION_CHANGED");
            return print(result, 403, json, output);
        }
        Path lease = options.containsKey("--control-file") ? Paths.get(options.get("--control-file"))
                : connection.resolveSibling("cli-control.json");
        JsonValue command = object();
        add(command, "requestId", id);
        add(command, "sessionId", client.session);
        add(command, "controlToken", client.readLease(lease).getString("controlToken"));
        JsonValue result;
        try {
            result = client.request("/v1/cancel", command);
        } catch (IOException failure) {
            JsonValue uncertain = object();
            tagRequest(uncertain, client.session, id);
            add(uncertain, "state", "unknown");
            add(uncertain, "error", "RESPONSE_UNAVAILABLE");
            print(uncertain, 200, json, output);
            throw failure;
        }
        tagRequest(result, client.session, id);
        int code = print(result, client.responseCode, json, output);
        return client.responseCode == 200 && "cancelled".equals(result.getString("state", "")) ? 0 : code;
    }

    static int diagnosticRead(List<String> words, Map<String, String> options, boolean json, PrintStream output)
            throws IOException {
        boolean watch = words.equals(Collections.singletonList("watch"));
        boolean damage = words.equals(Arrays.asList("diag", "damage"));
        boolean actors = words.equals(Arrays.asList("diag", "actors"));
        boolean log = words.equals(Arrays.asList("log", "tail"));
        boolean threads = words.equals(Arrays.asList("diag", "threads"));
        boolean screenshot = words.equals(Arrays.asList("diag", "screenshot"));
        boolean bundle = words.equals(Arrays.asList("diag", "bundle"));
        if (!watch && !damage && !actors && !log && !threads && !screenshot && !bundle
                && !words.equals(Arrays.asList("diag", "status"))) throw new IllegalArgumentException();
        Set<String> allowed = new HashSet<>(Arrays.asList("--connection", "--timeout-ms"));
        if (watch || damage || log) allowed.addAll(Arrays.asList("--after", "--limit"));
        if (screenshot || bundle) allowed.add("--output");
        if (bundle) allowed.addAll(Arrays.asList("--threads", "--screenshot", "--save-request-id"));
        if (!allowed.containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
        String path = actors ? "/v1/diag/actors" : threads ? "/v1/diag/threads" : "/v1/diag/status";
        if (watch || damage || log) {
            String after = options.getOrDefault("--after", "0"), limit = options.getOrDefault("--limit", "100");
            if (!after.matches("[0-9]{1,19}") || !limit.matches("[0-9]{1,19}")) throw new IllegalArgumentException();
            long cursor = Long.parseLong(after), count = Long.parseLong(limit);
            if (count < 1 || count > 256) throw new IllegalArgumentException();
            path = (watch ? "/v1/events" : log ? "/v1/log/tail" : "/v1/diag/damage")
                    + "?" + (!log || options.containsKey("--after") ? "after=" + cursor + "&" : "") + "limit=" + count;
        }
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(Paths.get(options.get("--connection"))), timeout);
        if (screenshot || bundle) {
            if (!options.containsKey("--output") || options.get("--output").isEmpty()) throw new IllegalArgumentException();
            Path destination = Paths.get(options.get("--output")).toAbsolutePath().normalize();
            String params = (options.containsKey("--threads") ? "&threads=1" : "")
                    + (options.containsKey("--screenshot") ? "&screenshot=1" : "");
            if (options.containsKey("--save-request-id")) {
                requireId(options, "save-request-id");
                params += "&saveRequest=" + java.net.URLEncoder.encode(options.get("--save-request-id"), "UTF-8");
            }
            String route = screenshot ? "/v1/diag/screenshot" : "/v1/diag/bundle"
                    + (params.isEmpty() ? "" : "?" + params.substring(1));
            return client.export(route, screenshot, destination, json, output);
        }
        return print(client.request(path, null), client.responseCode, json, output);
    }

    private int export(String route, boolean screenshot, Path destination, boolean json, PrintStream output) throws IOException {
        if (Files.exists(destination, LinkOption.NOFOLLOW_LINKS)) {
            JsonValue error = object();
            add(error, "error", "OUTPUT_EXISTS");
            return print(error, 409, json, output);
        }
        HttpURLConnection http = connect(route, 5000);
        try {
            int code = http.getResponseCode();
            if (code != 200) {
                try (InputStream input = http.getErrorStream()) {
                    return print(AgentMinCliMain.parse(AgentMinCliMain.read(input, 65536)), code, json, output);
                }
            }
            if (!session.equals(http.getHeaderField("X-AgentMin-Session"))) throw new IOException("SESSION_CHANGED");
            if (!(screenshot ? "image/png" : "application/zip").equals(http.getContentType())) {
                throw new IOException("INVALID_DIAGNOSTIC_FORMAT");
            }
            int length = http.getContentLength();
            if (length < 1 || length > AgentMinCliEvidence.MAX_EXPORT_BYTES) throw new IOException("INVALID_DIAGNOSTIC_SIZE");
            JsonValue report = object();
            if (screenshot) {
                String header = http.getHeaderField("X-AgentMin-Frame");
                if (header == null || header.length() > 8192) throw new IOException("INVALID_FRAME_METADATA");
                report = AgentMinCliMain.parse(new String(Base64.getDecoder().decode(header), StandardCharsets.UTF_8));
            }
            Path temporary = Files.createTempFile(destination.getParent(), ".cli-evidence-", ".tmp");
            try {
                AgentMinCliProfile.restrict(temporary, false);
                try (InputStream input = http.getInputStream(); OutputStream file = Files.newOutputStream(temporary)) {
                    byte[] buffer = new byte[8192];
                    for (int remaining = length; remaining > 0;) {
                        int read = input.read(buffer, 0, Math.min(remaining, buffer.length));
                        if (read < 0) throw new EOFException("TRUNCATED_DIAGNOSTIC");
                        file.write(buffer, 0, read);
                        remaining -= read;
                    }
                }
                Files.move(temporary, destination);
            } finally { Files.deleteIfExists(temporary); }
            add(report, "output", destination.toString());
            report.addChild("bytes", new JsonValue(length));
            return print(report, 200, json, output);
        } finally { http.disconnect(); }
    }

    static int worldRead(String view, Map<String, String> options, boolean json, PrintStream output) throws IOException {
        if (!Arrays.asList("--connection", "--timeout-ms", "--offset", "--limit", "--revision")
                .containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
        String path = "/v1/" + view;
        if (options.containsKey("--offset") || options.containsKey("--limit") || options.containsKey("--revision")) {
            String revision = options.get("--revision");
            int offset = Integer.parseInt(options.getOrDefault("--offset", "0"));
            int limit = Integer.parseInt(options.getOrDefault("--limit", Integer.toString(AgentMinCliServer.DEFAULT_WORLD_PAGE)));
            AgentMinCliServer.validateWorldPage(offset, limit, revision);
            path += "?offset=" + offset + "&limit=" + limit + (revision == null ? "" : "&revision=" + revision);
        }
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(Paths.get(options.get("--connection"))), timeout);
        return print(client.request(path, null), client.responseCode, json, output);
    }

    static int observe(String view, Map<String, String> options, boolean json, PrintStream output) throws IOException {
        boolean inspect = view.equals("inspect");
        Set<String> allowed = new HashSet<>(Arrays.asList("--connection", "--timeout-ms", "--revision"));
        Map<String, String> args = new LinkedHashMap<>();
        if (inspect) {
            for (String key : Arrays.asList("item", "target", "cell")) {
                allowed.add("--" + key);
                if (options.containsKey("--" + key)) args.put(key, options.get("--" + key));
            }
        }
        if (!allowed.containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        if (options.containsKey("--revision")) args.put("revision", options.get("--revision"));
        AgentMinCliServer.validateObservation(inspect, args);
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
        StringJoiner params = new StringJoiner("&");
        args.forEach((key, value) -> params.add(key + "=" + value));
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(Paths.get(options.get("--connection"))), timeout);
        return print(client.request("/v1/" + view + (params.length() == 0 ? "" : "?" + params), null),
                client.responseCode, json, output);
    }

    static int knowledgeRead(List<String> words, Map<String, String> options, boolean json, PrintStream output) throws IOException {
        boolean search = words.equals(Arrays.asList("kb", "search"));
        if (!search && !words.equals(Arrays.asList("kb", "show"))) throw new IllegalArgumentException();
        String[] keys = search ? new String[]{"query", "category", "section", "offset", "limit", "revision"}
                : new String[]{"id", "revision"};
        Set<String> allowed = new HashSet<>(Arrays.asList("--connection", "--timeout-ms"));
        Map<String, String> query = new LinkedHashMap<>();
        for (String key : keys) {
            allowed.add("--" + key);
            if (options.containsKey("--" + key)) query.put(key.equals("query") ? "q" : key, options.get("--" + key));
        }
        if (!allowed.containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        AgentMinCliKnowledge.validate(search, query);
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
        StringJoiner params = new StringJoiner("&");
        for (Map.Entry<String, String> field : query.entrySet()) {
            params.add(field.getKey() + "=" + java.net.URLEncoder.encode(field.getValue(), "UTF-8"));
        }
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(Paths.get(options.get("--connection"))), timeout);
        String path = "/v1/kb/" + words.get(1) + (params.length() == 0 ? "" : "?" + params);
        return print(client.request(path, null), client.responseCode, json, output);
    }

    static int run(List<String> words, Map<String, String> options, boolean json, PrintStream output, PrintStream errors)
            throws IOException, InterruptedException {
        boolean control = words.get(0).equals("control");
        String group = words.get(0);
        String requestedAction = words.get(1);
        boolean stairs = group.equals("act") && requestedAction.equals("stairs");
        String direction = stairs ? options.get("--direction") : null;
        if (stairs && !"up".equals(direction) && !"down".equals(direction)) throw new IllegalArgumentException();
        String action = stairs ? ("up".equals(direction) ? "ascend" : "descend") : requestedAction;
        List<String> actions = control ? Arrays.asList("acquire", "renew", "release")
                : group.equals("selection") ? Arrays.asList("show", "cell", "item", "option", "tab", "scroll", "cancel")
                : group.equals("item") ? Arrays.asList("actions", "use")
                : group.equals("ability") ? Arrays.asList("list", "use", "choose")
                : group.equals("talent") ? Arrays.asList("list", "upgrade")
                : group.equals("act") ? Arrays.asList("move", "wait", "rest", "attack", "pickup", "interact", "descend", "ascend", "search", "stop")
                : group.equals("ui") ? Arrays.asList("tree", "open", "activate", "tab", "scroll", "input", "set", "back")
                : group.equals("ranking") ? Arrays.asList("list", "open")
                : group.equals("run") ? Arrays.asList("options", "new", "new-cycle", "save", "menu", "continue", "quit") : Arrays.asList("list", "info", "delete");
        if (!actions.contains(action)) throw new IllegalArgumentException();
        boolean saving = action.equals("save") || action.equals("menu");
        boolean loading = action.equals("continue");
        boolean newCycle = group.equals("run") && action.equals("new-cycle");
        boolean deleting = action.equals("delete");
        boolean quitting = action.equals("quit");
        boolean itemUse = group.equals("item") && action.equals("use");
        boolean itemActions = group.equals("item") && action.equals("actions");
        boolean abilityUse = group.equals("ability") && (action.equals("use") || action.equals("choose"));
        boolean talentUpgrade = group.equals("talent") && action.equals("upgrade");
        boolean rankingOpen = group.equals("ranking") && action.equals("open");
        boolean back = group.equals("ui") && action.equals("back");
        boolean uiOpen = group.equals("ui") && action.equals("open");
        boolean uiTab = group.equals("ui") && action.equals("tab");
        boolean uiScroll = group.equals("ui") && action.equals("scroll");
        boolean uiInput = group.equals("ui") && action.equals("input");
        boolean uiSet = group.equals("ui") && action.equals("set");
        boolean selectionWrite = group.equals("selection") && !action.equals("show");
        boolean cellAction = group.equals("act") && action.equals("interact");
        boolean stop = group.equals("act") && action.equals("stop");
        boolean playerAction = group.equals("act") || itemUse || abilityUse || talentUpgrade;
        boolean pinWorld = options.containsKey("--run-id") || options.containsKey("--run-epoch") || options.containsKey("--world-revision");
        boolean pinSelection = pinWorld || options.containsKey("--scene-id") || options.containsKey("--ui-revision");
        boolean write = playerAction || selectionWrite || rankingOpen || back || uiOpen || uiTab || uiScroll || uiInput || uiSet
                || action.equals("activate") || action.equals("new") || newCycle || saving || loading || deleting || quitting;
        Set<String> allowed = new HashSet<>(Arrays.asList("--connection", "--timeout-ms"));
        if (control || write) allowed.add("--control-file");
        if (write) allowed.addAll(Arrays.asList("--wait", "--request-id"));
        if (write && !playerAction) allowed.addAll(Arrays.asList("--scene-id", "--ui-revision"));
        if (playerAction || selectionWrite) allowed.addAll(Arrays.asList("--run-id", "--run-epoch", "--world-revision"));
        if (selectionWrite) {
            allowed.addAll(Arrays.asList("--selection-id", "--parent-request-id"));
            if (action.equals("cell")) allowed.add("--cell");
            if (action.equals("item")) allowed.add("--item");
            if (action.equals("option")) allowed.add("--index");
            if (action.equals("tab")) allowed.add("--tab");
            if (action.equals("scroll")) allowed.addAll(Arrays.asList("--pane", "--direction"));
        }
        if (cellAction) allowed.add("--cell");
        if (stairs) allowed.add("--direction");
        if (stop) allowed.add("--parent-request-id");
        if (action.equals("move")) allowed.addAll(Arrays.asList("--dx", "--dy"));
        if (playerAction && action.equals("attack")) allowed.add("--target");
        if (itemUse) allowed.addAll(Arrays.asList("--item", "--action"));
        if (itemActions) allowed.add("--item");
        if (abilityUse) allowed.add("--ability");
        if (talentUpgrade) allowed.add("--talent");
        if (rankingOpen || newCycle) allowed.addAll(Arrays.asList("--kind", "--record-id", "--ranking-revision"));
        boolean uiChild = group.equals("ui") && (action.equals("activate") || uiScroll || uiInput || back);
        if (uiChild) allowed.add("--parent-request-id");
        if (action.equals("activate") || uiSet) allowed.addAll(Arrays.asList("--control-id", "--instance-id"));
        if (uiSet) allowed.add("--value");
        if (uiOpen) allowed.add("--target");
        if (uiTab) allowed.addAll(Arrays.asList("--instance-id", "--tab"));
        if (uiScroll) allowed.addAll(Arrays.asList("--pane", "--direction"));
        if (uiInput) allowed.addAll(Arrays.asList("--instance-id", "--text", "--submit"));
        if (back) allowed.add("--instance-id");
        if (action.equals("new")) allowed.addAll(Arrays.asList("--slot", "--class", "--skin", "--seed", "--challenges", "--random", "--confirm-random", "--daily"));
        if (saving || quitting) allowed.add("--run-id");
        if (loading || deleting || newCycle) allowed.addAll(Arrays.asList("--expected-revision", "--slot"));
        if (deleting) allowed.add("--confirm");
        if (group.equals("save") && action.equals("info")) allowed.add("--slot");
        if (!allowed.containsAll(options.keySet()) || !options.containsKey("--connection")) throw new IllegalArgumentException();
        if ((stop || uiChild) && options.containsKey("--parent-request-id")) requireId(options, "parent-request-id");
        if (uiOpen) requireId(options, "target");
        if (uiTab || back && options.containsKey("--instance-id")) requireId(options, "instance-id");
        if (uiTab) requireId(options, "tab");
        if (uiScroll && (!options.getOrDefault("--pane", "").matches("ui-[0-9]{1,19}")
                || !Arrays.asList("up", "down").contains(options.get("--direction")))) throw new IllegalArgumentException();
        if (uiInput) {
            requireId(options, "instance-id");
            if (!options.containsKey("--text") && !options.containsKey("--submit")
                    || options.getOrDefault("--text", "").length() > 4096) throw new IllegalArgumentException();
        }
        if (uiSet) Integer.parseInt(options.get("--value"));
        int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
        if (itemUse || itemActions || selectionWrite && action.equals("item")) {
            if (!options.getOrDefault("--item", "").matches("item-[0-9]{1,19}")) throw new IllegalArgumentException();
        }
        if (selectionWrite) {
            requireId(options, "selection-id");
            requireId(options, "parent-request-id");
            if (pinSelection) {
                requireId(options, "run-id");
                requireId(options, "scene-id");
                for (String key : Arrays.asList("run-epoch", "world-revision", "ui-revision")) requireNumber(options, key, Long.MAX_VALUE);
            }
            if (action.equals("cell")) requireNumber(options, "cell", Integer.MAX_VALUE);
            if (action.equals("option")) requireNumber(options, "index", Integer.MAX_VALUE);
            if (action.equals("tab") && !options.getOrDefault("--tab", "").matches("bag-[0-9]{1,9}")) throw new IllegalArgumentException();
            if (action.equals("scroll") && (!options.getOrDefault("--pane", "").matches("scroll-[0-9]{1,9}")
                    || !Arrays.asList("left", "right", "up", "down").contains(options.get("--direction")))) throw new IllegalArgumentException();
        }
        if (cellAction) requireNumber(options, "cell", Integer.MAX_VALUE);
        if (abilityUse) requireId(options, "ability");
        if (talentUpgrade) requireId(options, "talent");
        if (rankingOpen || newCycle) {
            List<String> kinds = newCycle ? Arrays.asList("normal", "hall") : Arrays.asList("normal", "hall", "new-cycle");
            if (!kinds.contains(options.get("--kind"))) throw new IllegalArgumentException();
            requireNumber(options, "ranking-revision", Long.MAX_VALUE);
            if (newCycle || options.containsKey("--record-id")) requireId(options, "record-id");
        }
        if (playerAction) {
            if (itemUse && (!options.getOrDefault("--item", "").matches("item-[0-9]{1,19}")
                    || options.getOrDefault("--action", "").isEmpty() || options.get("--action").length() > 128))
                throw new IllegalArgumentException();
            if (action.equals("attack") && !options.getOrDefault("--target", "").matches("mob-[A-Za-z0-9-]{1,64}")) throw new IllegalArgumentException();
            if (pinWorld) {
                requireNumber(options, "run-epoch", Long.MAX_VALUE);
                requireNumber(options, "world-revision", Long.MAX_VALUE);
            }
            if (action.equals("move") && (!options.getOrDefault("--dx", "").matches("-1|0|1") || !options.getOrDefault("--dy", "").matches("-1|0|1")
                    || ("0".equals(options.get("--dx")) && "0".equals(options.get("--dy"))))) throw new IllegalArgumentException();
        }
        if (write && !playerAction && !selectionWrite) {
            for (String name : action.equals("activate") || uiSet ? Arrays.asList("scene-id", "control-id", "instance-id") : Collections.singletonList("scene-id")) {
                if (!options.getOrDefault("--" + name, "").matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException();
            }
            if (!options.getOrDefault("--ui-revision", "").matches("[0-9]{1,19}")) throw new IllegalArgumentException();
        }
        if (write && !options.getOrDefault("--request-id", "auto").matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException();
        if (action.equals("new") || loading || deleting || newCycle || group.equals("save") && action.equals("info")) {
            int slot = Integer.parseInt(options.getOrDefault("--slot", "0"));
            if (slot < 1 || slot > com.shatteredpixel.shatteredpixeldungeon.SaveManager.MAX_SLOTS) throw new IllegalArgumentException();
        }
        if (action.equals("new") && !options.containsKey("--class")) throw new IllegalArgumentException();
        if (options.containsKey("--daily") && (!Arrays.asList("today", "replay").contains(options.get("--daily"))
                || options.containsKey("--seed"))) throw new IllegalArgumentException();
        if ((playerAction && pinWorld || saving || quitting && options.containsKey("--run-id")) && !options.getOrDefault("--run-id", "").matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException();
        if ((loading || deleting || newCycle) && !options.getOrDefault("--expected-revision", "").matches("[A-Za-z0-9_-]{1,128}")) throw new IllegalArgumentException();
        Path connectionPath = Paths.get(options.get("--connection")).toAbsolutePath();
        AgentMinCliUiClient client = new AgentMinCliUiClient(readFile(connectionPath), timeout);
        Path leasePath = options.containsKey("--control-file") ? Paths.get(options.get("--control-file")).toAbsolutePath()
                : connectionPath.resolveSibling("cli-control.json");
        if (control) return client.control(action, leasePath, json, output);
        if (action.equals("tree")) return print(client.request("/v1/ui", null), client.responseCode, json, output);
        if (group.equals("ranking") && !rankingOpen) return print(client.request("/v1/rankings", null), client.responseCode, json, output);
        if (group.equals("selection") && !selectionWrite) return print(client.request("/v1/selection", null), client.responseCode, json, output);
        if (itemActions) return client.itemActions(options.get("--item"), json, output);
        if (group.equals("ability") && !abilityUse) return print(client.request("/v1/abilities", null), client.responseCode, json, output);
        if (group.equals("talent") && !talentUpgrade) return print(client.request("/v1/talents", null), client.responseCode, json, output);
        if (!write) {
            String path = group.equals("run") ? "/v1/run/options" : "/v1/saves";
            if (action.equals("info")) path += "/" + options.get("--slot");
            return print(client.request(path, null), client.responseCode, json, output);
        }
        JsonValue lease = client.readLease(leasePath);
        boolean waitForResult = options.containsKey("--wait");
        long deadline = waitForResult ? System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeout) : 0;
        JsonValue status = client.request("/v1/status", null, deadline);
        if (client.responseCode != 200) return print(status, client.responseCode, json, output);
        String id = options.getOrDefault("--request-id", UUID.randomUUID().toString());
        JsonValue command = object();
        add(command, "requestId", id);
        add(command, "sessionId", client.session);
        add(command, "requestWindowId", status.getString("requestWindowId"));
        add(command, "controlToken", lease.getString("controlToken"));
        add(command, "operation", group + "." + action);
        JsonValue arguments = object();
        if (!playerAction && !selectionWrite) {
            add(arguments, "sceneId", options.get("--scene-id"));
            add(arguments, "uiRevision", options.get("--ui-revision"));
        }
        if (selectionWrite) {
            JsonValue snapshot = pinSelection ? null : client.request("/v1/selection", null, deadline);
            if (snapshot != null && client.responseCode != 200) return print(snapshot, client.responseCode, json, output);
            String[][] guards = {{"run-id", "runId"}, {"run-epoch", "runEpoch"}, {"world-revision", "worldRevision"},
                    {"scene-id", "sceneId"}, {"ui-revision", "uiRevision"}};
            for (String[] guard : guards) {
                String value = pinSelection ? options.get("--" + guard[0]) : snapshot.getString(guard[1], null);
                if (value == null) return rejected("SNAPSHOT_UNAVAILABLE", json, output);
                add(arguments, guard[1], value);
            }
            // Identity is always explicit: a newer snapshot must never retarget the user's choice.
            add(arguments, "selectionId", options.get("--selection-id"));
            add(arguments, "parentRequestId", options.get("--parent-request-id"));
            if (action.equals("cell")) add(arguments, "cell", options.get("--cell"));
            if (action.equals("item")) add(arguments, "item", options.get("--item"));
            if (action.equals("option")) add(arguments, "index", options.get("--index"));
            if (action.equals("tab")) add(arguments, "tab", options.get("--tab"));
            if (action.equals("scroll")) {
                add(arguments, "pane", options.get("--pane"));
                add(arguments, "direction", options.get("--direction"));
            }
        } else if (playerAction) {
            String restParent = stop ? options.getOrDefault("--parent-request-id", status.getString("restRequestId", null)) : null;
            JsonValue state = pinWorld ? null : client.request(abilityUse ? "/v1/abilities" : talentUpgrade ? "/v1/talents" : "/v1/state",
                    null, deadline);
            if (state != null && client.responseCode != 200) return print(state, client.responseCode, json, output);
            if (state != null && !state.getString("phase", "").equals("ready")
                    && (restParent == null || !state.getString("phase", "").equals("busy"))) {
                JsonValue refused = object();
                add(refused, "state", "rejected");
                add(refused, "error", "NOT_READY");
                return print(refused, 409, json, output);
            }
            add(arguments, "runId", pinWorld ? options.get("--run-id") : state.getString("runId"));
            add(arguments, "runEpoch", pinWorld ? options.get("--run-epoch") : state.getString("runEpoch"));
            add(arguments, "worldRevision", pinWorld ? options.get("--world-revision") : state.getString("worldRevision"));
            if (restParent != null) add(arguments, "parentRequestId", restParent);
            if (action.equals("move")) {
                add(arguments, "dx", options.get("--dx"));
                add(arguments, "dy", options.get("--dy"));
            }
            if (action.equals("attack")) add(arguments, "target", options.get("--target"));
            if (cellAction) add(arguments, "cell", options.get("--cell"));
            if (abilityUse) add(arguments, "ability", options.get("--ability"));
            if (talentUpgrade) add(arguments, "talent", options.get("--talent"));
            if (itemUse) {
                add(arguments, "item", options.get("--item"));
                add(arguments, "action", options.get("--action"));
            }
        } else if (action.equals("activate") || uiSet) {
            add(arguments, "controlId", options.get("--control-id"));
            add(arguments, "instanceId", options.get("--instance-id"));
            if (uiSet) add(arguments, "value", options.get("--value"));
        } else if (uiOpen) {
            add(arguments, "target", options.get("--target"));
        } else if (uiScroll) {
            add(arguments, "pane", options.get("--pane"));
            add(arguments, "direction", options.get("--direction"));
        } else if (uiInput) {
            add(arguments, "instanceId", options.get("--instance-id"));
            if (options.containsKey("--text")) add(arguments, "text", options.get("--text"));
            if (options.containsKey("--submit")) add(arguments, "submit", "true");
        } else if (uiTab || back) {
            if (options.containsKey("--instance-id")) add(arguments, "instanceId", options.get("--instance-id"));
            if (uiTab) add(arguments, "tab", options.get("--tab"));
        } else if (rankingOpen || newCycle) {
            add(arguments, "kind", options.get("--kind"));
            add(arguments, "rankingRevision", options.get("--ranking-revision"));
            if (options.containsKey("--record-id")) add(arguments, "recordId", options.get("--record-id"));
            if (newCycle) {
                add(arguments, "slot", options.get("--slot"));
                add(arguments, "expectedRevision", options.get("--expected-revision"));
            }
        } else if (saving || quitting) {
            if (options.containsKey("--run-id")) add(arguments, "runId", options.get("--run-id"));
        } else if (loading || deleting) {
            add(arguments, "slot", options.get("--slot"));
            add(arguments, "expectedRevision", options.get("--expected-revision"));
            if (deleting) add(arguments, "confirm", options.getOrDefault("--confirm", "false"));
        } else {
            for (String key : Arrays.asList("slot", "class", "skin", "seed", "challenges", "random", "daily")) {
                if (options.containsKey("--" + key)) add(arguments, key, options.get("--" + key));
            }
            if (options.containsKey("--confirm-random")) add(arguments, "confirmRandom", "true");
        }
        if (uiChild && options.containsKey("--parent-request-id")) add(arguments, "parentRequestId", options.get("--parent-request-id"));
        command.addChild("arguments", arguments);
        if (waitForResult) remainingNanos(deadline);
        JsonValue lastReceipt = null;
        try {
            lastReceipt = client.request("/v1/commands", command, deadline);
            tagRequest(lastReceipt, client.session, id);
            if (!waitForResult || client.responseCode != 200) return print(lastReceipt, client.responseCode, json, output);
            while (Arrays.asList("accepted", "running").contains(lastReceipt.getString("state", ""))) {
                TimeUnit.NANOSECONDS.sleep(Math.min(TimeUnit.MILLISECONDS.toNanos(50), remainingNanos(deadline)));
                JsonValue poll = client.request("/v1/requests/" + id, null, deadline);
                if (client.responseCode != 200) {
                    errors.println("无法查询请求进度：HTTP " + client.responseCode + "；已保留最后确认的回执。");
                    return print(lastReceipt, client.responseCode, json, output);
                }
                if (!id.equals(poll.getString("requestId", null))) throw new IOException("WRONG_REQUEST");
                tagRequest(poll, client.session, id);
                lastReceipt = poll;
            }
            return print(lastReceipt, client.responseCode, json, output);
        } catch (IOException | InterruptedException failure) {
            if ((quitting || selectionWrite && action.equals("option")) && failure instanceof IOException) {
                JsonValue receipt = AgentMinCliProfile.quitReceipt(connectionPath, client.session, id);
                if (receipt != null) return print(receipt, 200, json, output);
            }
            if (lastReceipt == null) {
                lastReceipt = object();
                tagRequest(lastReceipt, client.session, id);
                add(lastReceipt, "state", "unknown");
                add(lastReceipt, "error", "RESPONSE_UNAVAILABLE");
            }
            print(lastReceipt, 200, json, output);
            throw failure;
        }
    }

    private int itemActions(String handle, boolean json, PrintStream output) throws IOException {
        JsonValue snapshot = request("/v1/inventory", null);
        if (responseCode != 200) return print(snapshot, responseCode, json, output);
        JsonValue inventory = snapshot.get("inventory");
        JsonValue items = inventory == null ? null : inventory.get("items");
        if (items == null || !items.isArray()) return rejected("SNAPSHOT_UNAVAILABLE", json, output);
        for (JsonValue item : items) {
            if (!handle.equals(item.getString("handle", ""))) continue;
            JsonValue actions = item.get("actions");
            if (actions == null || !actions.isArray()) return rejected("SNAPSHOT_UNAVAILABLE", json, output);
            JsonValue result = object();
            for (String field : Arrays.asList("sessionId", "phase", "stale", "runId", "runEpoch", "worldRevision")) {
                JsonValue value = snapshot.remove(field);
                if (value != null) result.addChild(field, value);
            }
            add(result, "item", handle);
            result.addChild("actions", item.remove("actions"));
            return print(result, 200, json, output);
        }
        return rejected("UNKNOWN_ITEM", json, output);
    }

    private static int rejected(String error, boolean json, PrintStream output) {
        JsonValue result = object();
        add(result, "state", "rejected");
        add(result, "error", error);
        return print(result, 409, json, output);
    }

    private static void requireId(Map<String, String> options, String key) {
        if (!options.getOrDefault("--" + key, "").matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException();
    }

    private static void requireNumber(Map<String, String> options, String key, long max) {
        String value = options.getOrDefault("--" + key, "");
        if (!value.matches("[0-9]{1,19}") || Long.parseLong(value) > max) throw new IllegalArgumentException();
    }

    private int control(String action, Path path, boolean json, PrintStream output) throws IOException {
        if (action.equals("acquire") && Files.exists(path, LinkOption.NOFOLLOW_LINKS)) {
            JsonValue error = object();
            add(error, "error", "CONTROL_FILE_EXISTS");
            return print(error, 409, json, output);
        }
        JsonValue command = object();
        add(command, "sessionId", session);
        add(command, "action", action);
        if (action.equals("acquire")) add(command, "client", "cli-" + UUID.randomUUID());
        else add(command, "controlToken", readLease(path).getString("controlToken"));
        JsonValue result = request("/v1/control", command);
        if (responseCode != 200) {
            // Explicit release also forgets a credential revoked by manual input or lease expiry.
            if (action.equals("release") && responseCode == 409 && "NO_CONTROL".equals(result.getString("error", ""))) {
                Files.delete(path);
                result = object();
                add(result, "state", "released");
                add(result, "reason", "NO_CONTROL");
                return print(result, 200, json, output);
            }
            return print(result, responseCode, json, output);
        }
        if (action.equals("acquire")) {
            String controlToken = result.getString("controlToken");
            JsonValue credential = object();
            add(credential, "sessionId", session);
            add(credential, "controlToken", controlToken);
            try { writePrivate(path, credential); }
            catch (IOException failure) {
                JsonValue release = object();
                add(release, "sessionId", session);
                add(release, "action", "release");
                add(release, "controlToken", controlToken);
                try { request("/v1/control", release); } catch (IOException ignored) { /* Lease also expires. */ }
                throw failure;
            }
            result.remove("controlToken");
        } else if (action.equals("release")) Files.delete(path);
        add(result, "controlFile", path.toString());
        return print(result, 200, json, output);
    }

    private JsonValue readLease(Path path) throws IOException {
        JsonValue lease = readFile(path);
        if (!session.equals(lease.getString("sessionId"))) throw new IOException("SESSION_CHANGED");
        return lease;
    }

    private HttpURLConnection connect(String path, int maxReadTimeout) throws IOException {
        return connect(path, maxReadTimeout, timeout);
    }

    private HttpURLConnection connect(String path, int maxReadTimeout, int budgetMillis) throws IOException {
        HttpURLConnection http = (HttpURLConnection) new URL("http://127.0.0.1:" + port + path).openConnection();
        http.setInstanceFollowRedirects(false);
        http.setConnectTimeout(Math.min(budgetMillis, 2000));
        http.setReadTimeout(Math.min(budgetMillis, maxReadTimeout));
        http.setRequestProperty("Authorization", "Bearer " + authorization);
        return http;
    }

    private JsonValue request(String path, JsonValue body) throws IOException {
        return request(path, body, 0);
    }

    private static long remainingNanos(long deadline) throws SocketTimeoutException {
        long remaining = deadline - System.nanoTime();
        if (remaining <= 0) throw new SocketTimeoutException("REQUEST_DEADLINE");
        return remaining;
    }

    private JsonValue request(String path, JsonValue body, long deadline) throws IOException {
        int budget = deadline == 0 ? timeout : (int) (TimeUnit.NANOSECONDS.toMillis(remainingNanos(deadline) - 1) + 1);
        HttpURLConnection http = connect(path, 2000, budget);
        try {
            if (body != null) {
                byte[] bytes = body.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8);
                http.setRequestMethod("POST");
                http.setDoOutput(true);
                http.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                http.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream stream = http.getOutputStream()) { stream.write(bytes); }
            }
            responseCode = http.getResponseCode();
            try (InputStream stream = responseCode >= 400 ? http.getErrorStream() : http.getInputStream()) {
                JsonValue result = AgentMinCliMain.parse(AgentMinCliMain.read(stream, 4 * 1024 * 1024));
                if (deadline != 0) remainingNanos(deadline);
                if (result.has("sessionId") && !session.equals(result.getString("sessionId"))) throw new IOException("SESSION_CHANGED");
                return result;
            }
        } finally { http.disconnect(); }
    }

    private static JsonValue readFile(Path path) throws IOException {
        try (InputStream stream = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS)) {
            return AgentMinCliMain.parse(AgentMinCliMain.read(stream, 65536));
        }
    }

    private static void writePrivate(Path path, JsonValue value) throws IOException {
        Path temporary = Files.createTempFile(path.getParent(), ".cli-control-", ".tmp");
        try {
            AgentMinCliProfile.restrict(temporary, false);
            Files.write(temporary, value.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8));
            // No replacement: a racing client must not overwrite another controller's credential.
            Files.move(temporary, path);
        } finally { Files.deleteIfExists(temporary); }
    }

    private static int print(JsonValue value, int code, boolean json, PrintStream output) {
        output.println(json ? value.toJson(JsonWriter.OutputType.json) : AgentMinCliTextFormatter.format(value));
        if (code == 401 || code == 403) return 3;
        String state = value.getString("state", "completed");
        if (state.equals("failed")) return 5;
        return code != 200 || state.equals("rejected") || state.equals("cancelled") ? 4 : 0;
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void add(JsonValue value, String name, String text) { value.addChild(name, new JsonValue(text)); }
    private static void tagRequest(JsonValue value, String session, String id) {
        if (!value.has("sessionId")) add(value, "sessionId", session);
        if (!value.has("requestId")) add(value, "requestId", id);
    }
}
