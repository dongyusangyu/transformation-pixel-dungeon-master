package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinCommand;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinCommandResult;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinControlService;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinGameplayDiagnostics;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Local transport only. Published status must contain copied data, never game entities. */
public final class AgentMinCliServer implements AutoCloseable {
    static final int MAX_WORLD_PAGE = 1024;
    static final int DEFAULT_WORLD_PAGE = 128;
    private static final int MAX_BODY = 65536;
    private final HttpServer server;
    private final ThreadPoolExecutor workers;
    private final AgentMinControlService service;
    private final byte[] authorization;
    private final Supplier<Map<String, String>> publishedStatus;
    private final Set<String> operations;
    private final Supplier<String> publishedUi;
    private final Supplier<String> publishedRunOptions, publishedSaves;
    private final Supplier<String> publishedState, publishedMap, publishedInventory, publishedSelection, publishedAbilities, publishedTalents;
    private final AgentMinCliKnowledge knowledge;
    private final AgentMinCliEvidence evidence;
    private final AgentMinCliReplay replay;
    private final java.util.concurrent.Semaphore exportSlot = new java.util.concurrent.Semaphore(1);

    public AgentMinCliServer(AgentMinControlService service, int port, String token,
                             Supplier<Map<String, String>> publishedStatus, Set<String> operations) throws IOException {
        this(service, port, token, publishedStatus, operations, () -> "{\"supported\":false,\"controls\":[],\"windows\":[]}");
    }

    public AgentMinCliServer(AgentMinControlService service, int port, String token,
                            Supplier<Map<String, String>> publishedStatus, Set<String> operations,
                            Supplier<String> publishedUi) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi,
                () -> "{\"available\":false}", () -> "{\"available\":false,\"slots\":[]}");
    }

    public AgentMinCliServer(AgentMinControlService service, int port, String token,
                            Supplier<Map<String, String>> publishedStatus, Set<String> operations,
                            Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                            Supplier<String> publishedSaves) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                () -> "{\"phase\":\"booting\"}", () -> "{\"phase\":\"booting\"}");
    }

    AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                      Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                      Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                publishedState, publishedMap, () -> "{\"phase\":\"booting\"}");
    }

    AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                      Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                      Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap,
                      Supplier<String> publishedInventory) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                publishedState, publishedMap, publishedInventory, () -> "{\"available\":false,\"supported\":false}");
    }

    public AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                            Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                            Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap,
                            Supplier<String> publishedInventory, Supplier<String> publishedSelection) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                publishedState, publishedMap, publishedInventory, publishedSelection,
                () -> "{\"phase\":\"booting\",\"available\":false,\"abilities\":[]}");
    }

    public AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                            Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                            Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap,
                            Supplier<String> publishedInventory, Supplier<String> publishedSelection,
                            Supplier<String> publishedAbilities) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                publishedState, publishedMap, publishedInventory, publishedSelection, publishedAbilities,
                () -> "{\"phase\":\"booting\",\"available\":false,\"talents\":[]}");
    }

    public AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                            Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                            Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap,
                            Supplier<String> publishedInventory, Supplier<String> publishedSelection,
                            Supplier<String> publishedAbilities, Supplier<String> publishedTalents) throws IOException {
        this(service, port, token, publishedStatus, operations, publishedUi, publishedRunOptions, publishedSaves,
                publishedState, publishedMap, publishedInventory, publishedSelection, publishedAbilities, publishedTalents, null, null, null);
    }

    AgentMinCliServer(AgentMinControlService service, int port, String token, Supplier<Map<String, String>> publishedStatus,
                     Set<String> operations, Supplier<String> publishedUi, Supplier<String> publishedRunOptions,
                     Supplier<String> publishedSaves, Supplier<String> publishedState, Supplier<String> publishedMap,
                     Supplier<String> publishedInventory, Supplier<String> publishedSelection,
                     Supplier<String> publishedAbilities, Supplier<String> publishedTalents, AgentMinCliKnowledge knowledge,
                     AgentMinCliEvidence evidence, AgentMinCliReplay replay) throws IOException {
        if (token == null || token.isEmpty() || token.length() > 256 || port < 0 || port > 65535) {
            throw new IllegalArgumentException("INVALID_CONFIGURATION");
        }
        this.service = Objects.requireNonNull(service);
        this.publishedStatus = Objects.requireNonNull(publishedStatus);
        this.publishedUi = Objects.requireNonNull(publishedUi);
        this.publishedRunOptions = Objects.requireNonNull(publishedRunOptions);
        this.publishedSaves = Objects.requireNonNull(publishedSaves);
        this.publishedState = Objects.requireNonNull(publishedState);
        this.publishedMap = Objects.requireNonNull(publishedMap);
        this.publishedInventory = Objects.requireNonNull(publishedInventory);
        this.publishedSelection = Objects.requireNonNull(publishedSelection);
        this.publishedAbilities = Objects.requireNonNull(publishedAbilities);
        this.publishedTalents = Objects.requireNonNull(publishedTalents);
        this.knowledge = knowledge;
        if (evidence != null && service.gameplayDiagnostics() == null) {
            throw new IllegalArgumentException("INVALID_DIAGNOSTICS_CONFIGURATION");
        }
        this.evidence = evidence;
        this.replay = replay;
        this.operations = Collections.unmodifiableSet(new TreeSet<>(operations));
        authorization = ("Bearer " + token).getBytes(StandardCharsets.UTF_8);
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 16);
        workers = new ThreadPoolExecutor(2, 2, 0, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(16), task -> {
            Thread thread = new Thread(task, "AgentMin CLI HTTP");
            thread.setDaemon(true);
            return thread;
        });
        server.setExecutor(workers);
        server.createContext("/", this::handle);
        server.start();
    }

    public int port() { return server.getAddress().getPort(); }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            if (!exchange.getRemoteAddress().getAddress().isLoopbackAddress()
                    || exchange.getRequestHeaders().containsKey("Origin")) {
                respond(exchange, 403, error("LOCAL_CLIENT_REQUIRED"));
                return;
            }
            String header = exchange.getRequestHeaders().getFirst("Authorization");
            if (header == null || !MessageDigest.isEqual(authorization, header.getBytes(StandardCharsets.UTF_8))) {
                respond(exchange, 401, error("UNAUTHORIZED"));
                return;
            }
            String path = exchange.getRequestURI().getRawPath();
            boolean post = path.equals("/v1/commands") || path.equals("/v1/control") || path.equals("/v1/cancel");
            if (!(post ? "POST" : "GET").equals(exchange.getRequestMethod())) {
                respond(exchange, 405, error("METHOD_NOT_ALLOWED"));
                return;
            }
            if (path.equals("/v1/status")) {
                JsonValue status = object();
                add(status, "phase", "booting");
                for (Map.Entry<String, String> entry : publishedStatus.get().entrySet()) {
                    if (entry.getKey().equals("frameNanos") || entry.getKey().equals("actorAtInput")) continue;
                    status.remove(entry.getKey());
                    add(status, entry.getKey(), entry.getValue());
                }
                add(status, "protocolVersion", 1);
                add(status, "sessionId", service.sessionId());
                add(status, "requestWindowId", service.requestWindowId());
                add(status, "owner", service.owner());
                String restRequestId = service.restRequestId();
                if (!restRequestId.isEmpty()) add(status, "restRequestId", restRequestId);
                add(status, "requestCapacity", service.capacity());
                add(status, "leaseMillis", service.leaseMillis());
                add(status, "requestWindowMillis", service.windowMillis());
                respond(exchange, 200, status);
            } else if (path.equals("/v1/events")) {
                Map<String, String> query = query(exchange, "after", "limit");
                long after = unsignedNumber(query.getOrDefault("after", "0"), Long.MAX_VALUE);
                int limit = (int) unsignedNumber(query.getOrDefault("limit", "100"), 256);
                if (limit < 1) throw new IllegalArgumentException("INVALID_LIMIT");
                JsonValue events = new JsonReader().parse(service.diagnostics().read(after, limit));
                add(events, "sessionId", service.sessionId());
                respond(exchange, 200, events);
            } else if (path.equals("/v1/diag/status")) {
                query(exchange);
                respond(exchange, 200, diagnosticStatus());
            } else if (path.equals("/v1/log/tail") || path.equals("/v1/diag/threads")
                    || path.equals("/v1/diag/screenshot") || path.equals("/v1/diag/bundle")) {
                if (evidence == null) respond(exchange, 403, error("DIAGNOSTICS_NOT_ENABLED"));
                else respondEvidence(exchange, path);
            } else if (path.equals("/v1/diag/actors") || path.equals("/v1/diag/damage")) {
                AgentMinGameplayDiagnostics gameplay = service.gameplayDiagnostics();
                if (gameplay == null) {
                    respond(exchange, 403, error("DIAGNOSTICS_NOT_ENABLED"));
                    return;
                }
                JsonValue result;
                if (path.endsWith("/actors")) {
                    query(exchange);
                    Map<String, String> frame = publishedStatus.get();
                    result = gameplay.actors("true".equals(frame.get("actorAtInput")), "game".equals(frame.get("phase")),
                            frameAgeMillis(frame.get("frameNanos")));
                } else {
                    Map<String, String> params = query(exchange, "after", "limit");
                    long after = unsignedNumber(params.getOrDefault("after", "0"), Long.MAX_VALUE);
                    int limit = (int) unsignedNumber(params.getOrDefault("limit", "100"), 256);
                    result = new JsonReader().parse(gameplay.damage(after, limit));
                }
                add(result, "sessionId", service.sessionId());
                respond(exchange, 200, result);
            } else if (path.equals("/v1/map") || path.equals("/v1/inventory")) {
                boolean map = path.equals("/v1/map");
                Map<String, String> args = query(exchange, "offset", "limit", "revision");
                JsonValue snapshot = new JsonReader().parse((map ? publishedMap : publishedInventory).get());
                if (!args.isEmpty()) pageWorld(snapshot, map, args);
                add(snapshot, "sessionId", service.sessionId());
                respond(exchange, 200, snapshot);
            } else if (path.equals("/v1/inspect") || path.equals("/v1/actions")) {
                readObservation(exchange, path.equals("/v1/inspect"));
            } else if (path.equals("/v1/state")
                    || path.equals("/v1/selection") || path.equals("/v1/abilities") || path.equals("/v1/talents")) {
                query(exchange);
                JsonValue snapshot = new JsonReader().parse((path.equals("/v1/state") ? publishedState
                        : path.equals("/v1/abilities") ? publishedAbilities : path.equals("/v1/talents") ? publishedTalents : publishedSelection).get());
                add(snapshot, "sessionId", service.sessionId());
                respond(exchange, 200, snapshot);
            } else if (knowledge != null && (path.equals("/v1/kb/search") || path.equals("/v1/kb/show"))) {
                String raw = exchange.getRequestURI().getRawQuery();
                if (raw != null && raw.length() > 4096) throw new IllegalArgumentException();
                boolean search = path.endsWith("/search");
                Map<String, String> args = search ? query(exchange, "q", "category", "section", "offset", "limit", "revision")
                        : query(exchange, "id", "revision");
                JsonValue result = knowledge.read(search, args);
                if (result == null) { respond(exchange, 404, error("KNOWLEDGE_ENTRY_NOT_FOUND")); return; }
                add(result, "sessionId", service.sessionId());
                respond(exchange, 200, result);
            } else if (path.equals("/v1/rankings")) {
                query(exchange);
                JsonValue snapshot = new JsonReader().parse(publishedUi.get()).get("rankings");
                if (snapshot == null) { respond(exchange, 409, error("SNAPSHOT_UNAVAILABLE")); return; }
                add(snapshot, "sessionId", service.sessionId());
                respond(exchange, 200, snapshot);
            } else if (path.equals("/v1/ui")) {
                JsonValue tree = new JsonReader().parse(publishedUi.get());
                add(tree, "sessionId", service.sessionId());
                respond(exchange, 200, tree);
            } else if (path.equals("/v1/run/options") || path.equals("/v1/saves") || path.matches("/v1/saves/[0-9]{1,2}")) {
                JsonValue snapshot = new JsonReader().parse(path.equals("/v1/run/options")
                        ? publishedRunOptions.get() : publishedSaves.get());
                if (!snapshot.getBoolean("available", false)) {
                    respond(exchange, 409, error("SNAPSHOT_UNAVAILABLE"));
                    return;
                }
                if (path.startsWith("/v1/saves/")) {
                    int slot = Integer.parseInt(path.substring("/v1/saves/".length()));
                    JsonValue selected = null;
                    for (JsonValue entry : snapshot.get("slots")) if (entry.getInt("slot") == slot) selected = entry;
                    if (selected == null) { respond(exchange, 404, error("INVALID_SLOT")); return; }
                    snapshot = selected;
                }
                add(snapshot, "sessionId", service.sessionId());
                respond(exchange, 200, snapshot);
            } else if (path.equals("/v1/capabilities")) {
                JsonValue result = object();
                JsonValue actions = new JsonValue(JsonValue.ValueType.array);
                for (String operation : operations) actions.addChild(new JsonValue(operation));
                actions.addChild(new JsonValue("request.cancel"));
                result.addChild("operations", actions);
                JsonValue queries = new JsonValue(JsonValue.ValueType.array);
                for (String name : Arrays.asList("status", "capabilities", "state", "map", "inventory", "inspect", "actions", "ui.tree",
                        "selection.show", "ability.list", "talent.list", "ranking.list", "run.options", "save.list", "save.info", "request.get", "watch")) {
                    queries.addChild(new JsonValue(name));
                }
                if (knowledge != null) {
                    queries.addChild(new JsonValue("kb.search"));
                    queries.addChild(new JsonValue("kb.show"));
                }
                result.addChild("queries", queries);
                JsonValue paging = object();
                add(paging, "defaultLimit", DEFAULT_WORLD_PAGE);
                add(paging, "maxLimit", MAX_WORLD_PAGE);
                JsonValue pagedQueries = new JsonValue(JsonValue.ValueType.array);
                for (String name : Arrays.asList("map", "inventory")) pagedQueries.addChild(new JsonValue(name));
                paging.addChild("queries", pagedQueries);
                result.addChild("snapshotPaging", paging);
                JsonValue diagnostics = new JsonValue(JsonValue.ValueType.array);
                diagnostics.addChild(new JsonValue("diag.status"));
                if (service.gameplayDiagnostics() != null) {
                    diagnostics.addChild(new JsonValue("diag.actors"));
                    diagnostics.addChild(new JsonValue("diag.damage"));
                }
                if (evidence != null) for (String command : Arrays.asList("log.tail", "diag.threads", "diag.screenshot", "diag.bundle")) {
                    diagnostics.addChild(new JsonValue(command));
                }
                if (replay != null) diagnostics.addChild(new JsonValue("diag.bundle.replay"));
                result.addChild("diagnostics", diagnostics);
                add(result, "protocolVersion", 1);
                respond(exchange, 200, result);
            } else if (path.matches("/v1/requests/[A-Za-z0-9_.:-]{1,128}")) {
                respond(exchange, 200, result(service.request(path.substring("/v1/requests/".length()))));
            } else if (post) {
                JsonValue input = readObject(exchange);
                if (path.equals("/v1/control")) {
                    fields(input, "sessionId", "action", "client", "controlToken");
                    if (!service.sessionId().equals(required(input, "sessionId"))) throw new IllegalStateException("SESSION_CHANGED");
                    String action = required(input, "action");
                    JsonValue response = object();
                    if (action.equals("acquire")) add(response, "controlToken", service.acquire(required(input, "client")));
                    else if (action.equals("renew")) service.renew(required(input, "controlToken"));
                    else if (action.equals("release")) service.release(required(input, "controlToken"));
                    else throw new IllegalArgumentException("UNKNOWN_CONTROL_ACTION");
                    add(response, "owner", service.owner());
                    respond(exchange, 200, response);
                } else if (path.equals("/v1/cancel")) {
                    fields(input, "requestId", "controlToken", "sessionId");
                    if (!service.sessionId().equals(required(input, "sessionId"))) throw new IllegalStateException("SESSION_CHANGED");
                    respond(exchange, 200, result(service.cancel(required(input, "requestId"), required(input, "controlToken"))));
                } else {
                    fields(input, "requestId", "sessionId", "requestWindowId", "controlToken", "operation", "arguments");
                    String operation = required(input, "operation");
                    if (!operations.contains(operation)) throw new IllegalArgumentException("UNSUPPORTED_OPERATION");
                    Map<String, String> args = new TreeMap<>();
                    JsonValue values = input.get("arguments");
                    if (values != null) {
                        if (!values.isObject()) throw new IllegalArgumentException("INVALID_ARGUMENTS");
                        for (JsonValue value = values.child; value != null; value = value.next) {
                            if (!value.isString() || args.put(value.name, value.asString()) != null) {
                                throw new IllegalArgumentException("INVALID_ARGUMENTS");
                            }
                        }
                    }
                    AgentMinCommand command = new AgentMinCommand(required(input, "requestId"), required(input, "sessionId"),
                            required(input, "requestWindowId"), required(input, "controlToken"), operation, args);
                    respond(exchange, 200, result(service.submit(command)));
                }
            } else respond(exchange, 404, error("NOT_FOUND"));
        } catch (BodyTooLarge failure) {
            respond(exchange, 413, error("BODY_TOO_LARGE"));
        } catch (IllegalArgumentException failure) {
            respond(exchange, 400, error("INVALID_REQUEST"));
        } catch (IllegalStateException failure) {
            respond(exchange, 409, error(failure.getMessage()));
        } catch (RuntimeException failure) {
            respond(exchange, 500, error("INTERNAL_ERROR"));
        } finally { exchange.close(); }
    }

    static void validateObservation(boolean inspect, Map<String, String> args) {
        if (args.containsKey("revision")) unsignedNumber(args.get("revision"), Long.MAX_VALUE);
        int selectors = args.size() - (args.containsKey("revision") ? 1 : 0);
        if (selectors != (inspect ? 1 : 0)) throw new IllegalArgumentException("INVALID_SELECTOR");
        if (args.containsKey("cell")) unsignedNumber(args.get("cell"), Integer.MAX_VALUE);
        if (args.containsKey("item") && !args.get("item").matches("item-[0-9]{1,19}")
                || args.containsKey("target") && !args.get("target").matches("mob-[0-9]{1,19}")) {
            throw new IllegalArgumentException("INVALID_HANDLE");
        }
    }

    private void readObservation(HttpExchange exchange, boolean inspect) throws IOException {
        Map<String, String> args = inspect ? query(exchange, "item", "target", "cell", "revision") : query(exchange, "revision");
        validateObservation(inspect, args);
        String selector = args.containsKey("item") ? "item" : args.containsKey("cell") ? "cell" : "target";
        Supplier<String> publication = !inspect || selector.equals("target") ? publishedState
                : selector.equals("item") ? publishedInventory : publishedMap;
        JsonValue snapshot = new JsonReader().parse(publication.get());
        long revision = snapshot.getLong("snapshotRevision", -1);
        if (args.containsKey("revision") && revision != Long.parseLong(args.get("revision"))) {
            throw new IllegalStateException("STALE_SNAPSHOT");
        }
        JsonValue result = object();
        if (inspect) {
            if (snapshot.getString("runId", "").isEmpty()) throw new IllegalStateException("SNAPSHOT_UNAVAILABLE");
            JsonValue inventory = snapshot.get("inventory");
            JsonValue value = selector.equals("cell") ? inspectCell(snapshot, Integer.parseInt(args.get("cell")))
                    : selector.equals("target") ? takeEntry(snapshot.get("enemies"), "handle", args.get("target"))
                    : takeEntry(inventory == null ? null : inventory.get("items"), "handle", args.get("item"));
            if (value == null) {
                respond(exchange, 404, error("INSPECTION_NOT_AVAILABLE"));
                return;
            }
            result.addChild(selector, value);
        } else {
            JsonValue actions = "ready".equals(snapshot.getString("phase", "")) && !snapshot.getBoolean("stale", true)
                    ? snapshot.remove("legalMapActions") : null;
            result.addChild("available", new JsonValue(actions != null));
            result.addChild("actions", actions == null ? new JsonValue(JsonValue.ValueType.array) : actions);
            JsonValue queries = new JsonValue(JsonValue.ValueType.array);
            for (String name : Arrays.asList("item.actions", "ability.list", "talent.list", "selection.show", "ui.tree")) {
                queries.addChild(new JsonValue(name));
            }
            result.addChild("inspectWith", queries);
        }
        for (String field : Arrays.asList("phase", "stale", "runId", "runEpoch", "worldRevision", "snapshotRevision", "levelId")) {
            JsonValue value = snapshot.remove(field);
            if (value != null) result.addChild(field, value);
        }
        add(result, "sessionId", service.sessionId());
        respond(exchange, 200, result);
    }

    private static JsonValue inspectCell(JsonValue snapshot, int cell) {
        JsonValue tiles = snapshot.get("tiles");
        if (tiles == null || cell >= tiles.size) return null;
        int tile = tiles.getInt(cell);
        if (tile == -1) return null;
        JsonValue result = object();
        add(result, "index", cell);
        boolean visible = tile >= 0;
        result.addChild("visible", new JsonValue(visible));
        result.addChild("terrain", tile == -2 ? new JsonValue(JsonValue.ValueType.nullValue) : new JsonValue(visible ? tile : -3 - tile));
        if (visible) {
            String index = Integer.toString(cell);
            JsonValue objects = snapshot.get("objects");
            if (objects != null) {
                JsonValue heap = takeEntry(objects.get("heaps"), "cell", index);
                JsonValue interactable = takeEntry(objects.get("interactables"), "cell", index);
                if (heap != null) result.addChild("heap", heap);
                if (interactable != null) result.addChild("interactable", interactable);
            }
            JsonValue enemy = takeEntry(snapshot.get("enemies"), "pos", index);
            if (enemy != null) result.addChild("target", enemy);
        }
        return result;
    }

    private static JsonValue takeEntry(JsonValue entries, String key, String match) {
        if (entries == null) return null;
        int index = 0;
        for (JsonValue row : entries) {
            if (match.equals(row.getString(key, null))) return entries.remove(index);
            index++;
        }
        return null;
    }

    static void validateWorldPage(int offset, int limit, String revision) {
        if (offset < 0 || limit < 1 || limit > MAX_WORLD_PAGE || offset > 0 && revision == null
                || revision != null && !revision.matches("[A-Za-z0-9-]{1,128}")) throw new IllegalArgumentException("INVALID_PAGE");
    }

    private void pageWorld(JsonValue snapshot, boolean map, Map<String, String> args) {
        int offset = (int) unsignedNumber(args.getOrDefault("offset", "0"), Integer.MAX_VALUE);
        int limit = (int) unsignedNumber(args.getOrDefault("limit", Integer.toString(DEFAULT_WORLD_PAGE)), MAX_WORLD_PAGE);
        String expected = args.get("revision");
        validateWorldPage(offset, limit, expected);
        String revision = (map ? "map-" : "inventory-") + service.sessionId() + "-" + snapshot.getLong("snapshotRevision", 0);
        if (expected != null && !expected.equals(revision)) throw new IllegalStateException("STALE_SNAPSHOT");

        JsonValue parent = map ? snapshot : snapshot.get("inventory");
        String arrayKey = map ? "tiles" : "items";
        JsonValue entries = parent == null ? null : parent.get(arrayKey);
        int total = entries == null ? 0 : entries.size;
        if (offset > total) throw new IllegalStateException("PAGE_OUT_OF_RANGE");
        int count = Math.min(limit, total - offset);
        if (entries != null) {
            JsonValue pageEntries = new JsonValue(JsonValue.ValueType.array);
            JsonValue entry = entries.get(offset);
            for (int i = 0; i < count; i++) {
                JsonValue next = entry.next;
                entry.remove();
                entry.next = entry.prev = null;
                pageEntries.addChild(entry);
                entry = next;
            }
            parent.remove(arrayKey);
            parent.addChild(arrayKey, pageEntries);
        }
        JsonValue page = object();
        add(page, "revision", revision);
        add(page, "offset", offset);
        add(page, "limit", limit);
        add(page, "total", total);
        page.addChild("nextOffset", count < total - offset ? new JsonValue(offset + count) : new JsonValue(JsonValue.ValueType.nullValue));
        snapshot.addChild("page", page);
    }

    private void respondEvidence(HttpExchange exchange, String path) throws IOException {
        if (path.equals("/v1/log/tail")) {
            Map<String, String> args = query(exchange, "after", "limit", "player");
            Long after = args.containsKey("after") ? unsignedNumber(args.get("after"), Long.MAX_VALUE) : null;
            JsonValue result = evidence.logTail(after, (int) unsignedNumber(args.getOrDefault("limit", "100"), 256),
                    flag(args, "player"));
            add(result, "sessionId", service.sessionId());
            respond(exchange, 200, result);
            return;
        }
        if (path.equals("/v1/diag/threads")) {
            query(exchange);
            JsonValue result = evidence.threads();
            add(result, "sessionId", service.sessionId());
            respond(exchange, 200, result);
            return;
        }
        Map<String, String> args = path.endsWith("/bundle") ? query(exchange, "threads", "screenshot", "saveRequest") : query(exchange);
        boolean stacks = flag(args, "threads"), screenshot = flag(args, "screenshot");
        String saveRequest = args.get("saveRequest");
        if (saveRequest != null && !saveRequest.matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException("INVALID_REQUEST_ID");
        if (!exportSlot.tryAcquire()) {
            respond(exchange, 409, error("DIAGNOSTIC_EXPORT_BUSY"));
            return;
        }
        try {
            if (path.endsWith("/screenshot")) {
                AgentMinCliEvidence.Frame frame = evidence.screenshot();
                if (frame == null) respond(exchange, 503, error("SCREENSHOT_UNAVAILABLE"));
                else respondBytes(exchange, "image/png", frame.png, frame.metadata);
                return;
            }
            JsonValue status = diagnosticStatus();
            JsonValue manifest = object();
            add(manifest, "protocolVersion", 1);
            add(manifest, "bundleVersion", 1);
            add(manifest, "gameVersion", status.getString("gameVersion", ""));
            add(manifest, "gameVersionCode", status.getString("gameVersionCode", ""));
            add(manifest, "exportedAtMillis", System.currentTimeMillis());
            AgentMinCliReplay.Copy save = null;
            if (saveRequest != null) {
                if (replay == null) {
                    respond(exchange, 403, error("DIAGNOSTICS_NOT_ENABLED"));
                    return;
                }
                String revision = service.completedSaveRevision(saveRequest);
                if (revision == null) {
                    respond(exchange, 409, error("REPLAY_SAVE_REQUIRED"));
                    return;
                }
                try { save = replay.copy(saveRequest, revision); }
                catch (AgentMinCliReplay.Failure failure) {
                    respond(exchange, 409, error(failure.getMessage()));
                    return;
                }
            }
            respondBytes(exchange, "application/zip", evidence.bundle(manifest, publishedState.get(), status,
                    service.diagnostics().recent(128), service.gameplayDiagnostics().recentDamage(128), stacks, screenshot, save), null);
        } finally {
            exportSlot.release();
        }
    }

    private static boolean flag(Map<String, String> args, String key) {
        if (!args.containsKey(key)) return false;
        if (!args.get(key).equals("1")) throw new IllegalArgumentException("INVALID_FLAG");
        return true;
    }

    private void respondBytes(HttpExchange exchange, String type, byte[] bytes, JsonValue metadata) throws IOException {
        if (bytes.length > AgentMinCliEvidence.MAX_EXPORT_BYTES) {
            respond(exchange, 413, error("DIAGNOSTIC_EXPORT_TOO_LARGE"));
            return;
        }
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-AgentMin-Session", service.sessionId());
        if (metadata != null) exchange.getResponseHeaders().set("X-AgentMin-Frame",
                Base64.getEncoder().encodeToString(metadata.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8)));
        exchange.sendResponseHeaders(200, bytes.length);
        try (java.io.OutputStream output = exchange.getResponseBody()) { output.write(bytes); }
    }

    private JsonValue diagnosticStatus() {
        // Both inputs are copies; do not call the maintenance-bearing status/owner APIs here.
        Map<String, String> published = new LinkedHashMap<>(publishedStatus.get());
        String frameNanos = published.get("frameNanos");
        Map<String, String> status = new LinkedHashMap<>(service.diagnosticState());
        for (String field : Arrays.asList("scene", "sceneEpoch", "runId", "phase", "gameVersion", "gameVersionCode")) {
            if (published.containsKey(field)) status.put(field, published.get(field));
        }
        status.put("sessionId", service.sessionId());
        status.put("coverage", "requests/render");
        JsonValue result = object();
        for (Map.Entry<String, String> entry : status.entrySet()) add(result, entry.getKey(), entry.getValue());
        long age = frameAgeMillis(frameNanos);
        if (age < 0) add(result, "frameAgeMillis", (String) null);
        else add(result, "frameAgeMillis", age);
        return result;
    }

    private static long frameAgeMillis(String frameNanos) {
        if (frameNanos != null) {
            try {
                long elapsed = System.nanoTime() - Long.parseLong(frameNanos);
                if (elapsed >= 0) return elapsed / 1_000_000L;
            } catch (NumberFormatException invalid) { /* An invalid heartbeat is unavailable, not fresh. */ }
        }
        return -1;
    }

    private static Map<String, String> query(HttpExchange exchange, String... allowed) throws IOException {
        Map<String, String> values = new HashMap<>();
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null) return values;
        Set<String> names = new HashSet<>(Arrays.asList(allowed));
        for (String part : raw.split("&", -1)) {
            String[] pair = part.split("=", -1);
            if (pair.length != 2) throw new IllegalArgumentException("INVALID_QUERY");
            String name = URLDecoder.decode(pair[0], "UTF-8");
            if (!names.remove(name)) throw new IllegalArgumentException("UNKNOWN_OR_DUPLICATE_QUERY");
            values.put(name, URLDecoder.decode(pair[1], "UTF-8"));
        }
        return values;
    }

    private static long unsignedNumber(String value, long max) {
        if (!value.matches("[0-9]{1,19}")) throw new IllegalArgumentException("INVALID_NUMBER");
        long number = Long.parseLong(value);
        if (number > max) throw new IllegalArgumentException("INVALID_NUMBER");
        return number;
    }

    private static JsonValue readObject(HttpExchange exchange) throws IOException {
        String type = exchange.getRequestHeaders().getFirst("Content-Type");
        if (type == null || !type.split(";", 2)[0].trim().equalsIgnoreCase("application/json")) {
            throw new IllegalArgumentException("JSON_REQUIRED");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream stream = exchange.getRequestBody()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = stream.read(buffer)) != -1) {
                if (bytes.size() + read > MAX_BODY) throw new BodyTooLarge();
                bytes.write(buffer, 0, read);
            }
        }
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes.toByteArray())).toString();
        } catch (java.nio.charset.CharacterCodingException invalid) { throw new IllegalArgumentException("INVALID_UTF8"); }
        int depth = 0;
        boolean quoted = false, escaped = false;
        for (char c : text.toCharArray()) {
            if (quoted) {
                if (escaped) escaped = false;
                else if (c == '\\') escaped = true;
                else if (c == '"') quoted = false;
            } else if (c == '"') quoted = true;
            else if (c == '{' || c == '[') { if (++depth > 16) throw new IllegalArgumentException("JSON_TOO_DEEP"); }
            else if (c == '}' || c == ']') depth--;
        }
        try {
            JsonValue value = new JsonReader().parse(text);
            if (value == null || !value.isObject()) throw new IllegalArgumentException("OBJECT_REQUIRED");
            return value;
        } catch (RuntimeException invalid) { throw new IllegalArgumentException("INVALID_JSON"); }
    }

    private static void fields(JsonValue input, String... allowed) {
        Set<String> names = new HashSet<>(Arrays.asList(allowed));
        for (JsonValue field = input.child; field != null; field = field.next) {
            if (!names.remove(field.name)) throw new IllegalArgumentException("UNKNOWN_OR_DUPLICATE_FIELD");
        }
    }

    private static String required(JsonValue value, String field) {
        JsonValue child = value.get(field);
        if (child == null || !child.isString() || child.asString().isEmpty()) throw new IllegalArgumentException("MISSING_FIELD");
        return child.asString();
    }

    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void add(JsonValue value, String key, String text) { value.addChild(key, new JsonValue(text)); }
    private static void add(JsonValue value, String key, long number) { value.addChild(key, new JsonValue(number)); }
    private static JsonValue error(String code) { JsonValue value = object(); add(value, "error", code); return value; }

    private static JsonValue result(AgentMinCommandResult result) {
        JsonValue value = object();
        add(value, "requestId", result.requestId);
        add(value, "state", result.state);
        add(value, "error", result.error);
        value.addChild("effectsStarted", new JsonValue(result.effectsStarted));
        JsonValue data = object();
        for (Map.Entry<String, String> entry : result.data.entrySet()) add(data, entry.getKey(), entry.getValue());
        value.addChild("data", data);
        return value;
    }

    private static void respond(HttpExchange exchange, int status, JsonValue value) throws IOException {
        byte[] bytes = value.toJson(JsonWriter.OutputType.json).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    @Override public void close() {
        server.stop(0);
        workers.shutdownNow();
        service.manualTakeover();
    }

    private static final class BodyTooLarge extends IOException { }
}
