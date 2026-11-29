package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Thin client entry point: never initializes the game or an OpenGL context. */
public final class AgentMinCliMain {
    private AgentMinCliMain() { }

    public static void main(String[] args) throws Exception {
        System.exit(run(args, new PrintStream(System.out, true, "UTF-8"), new PrintStream(System.err, true, "UTF-8")));
    }

    public static int run(String[] args, PrintStream output, PrintStream errors) {
        java.nio.file.Path receiptConnection = null;
        String receiptSession = null, receiptRequest = null;
        JsonValue lastRequest = null;
        boolean json = false;
        try {
            Map<String, String> options = new HashMap<>();
            List<String> words = new ArrayList<>();
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if (arg.equals("--help")) {
                    output.println("AgentMin CLI（建设中）");
                    output.println("launch [--profile cli-test|player] [--root <测试资料根目录>] [--port 8766] [--hidden] [--debug-diagnostics]");
                    output.println("--connection <cli-connection.json> [--json] status | capabilities");
                    output.println("--connection <file> request get|wait --request-id <id> [--session-id <id>] [--timeout-ms 10000]");
                    output.println("--connection <file> request cancel --request-id <id> [--session-id <id>] [--control-file <file>]（仅取消未执行的请求）");
                    output.println("--connection <file> control acquire|renew|release [--control-file <私有控制文件>]");
                    output.println("--connection <file> ui tree");
                    output.println("--connection <file> ui back --scene-id <id> --ui-revision <n> [--instance-id <窗口实例>] [--wait]（返回当前受支持的界面）");
                    output.println("--connection <file> ranking list");
                    output.println("--connection <file> kb search [--query <关键词>] [--category <类别>] [--section <章节>] [--limit 20] [--offset 0 --revision <索引版本>]");
                    output.println("--connection <file> kb show --id <条目ID> [--revision <索引版本>]（只读资料，不修改阅读记录）");
                    output.println("--connection <file> ranking open --kind normal|hall|new-cycle --ranking-revision <n> --scene-id <id> --ui-revision <n> [--record-id <记录ID>] [--wait]");
                    output.println("--connection <file> state | map | inventory");
                    output.println("map 或 inventory 可附加 --limit <页大小> [--offset <偏移> --revision <page.revision>]；不带参数时返回全量。");
                    output.println("inspect --item <句柄> | --target <句柄> | --cell <格号>；actions 查看当前可提交的地图操作。");
                    output.println("inspect 和 actions 可附加 --revision <snapshotRevision> 固定观察版本。");
                    output.println("--connection <file> watch [--after N] [--limit N]");
                    output.println("watch 单次有界读取（默认 after=0、limit=100，limit 为 1 到 256）；连续观察由脚本按 nextCursor 轮询。");
                    output.println("gap=true 表示事件缺失，需刷新全量状态；watch 不自动循环，也不推进游戏。");
                    output.println("--connection <file> diag status");
                    output.println("--connection <file> diag actors | diag damage [--after N] [--limit N]（启动时需加 --debug-diagnostics）");
                    output.println("--connection <file> log tail [--after N] [--limit N] | diag threads");
                    output.println("--connection <file> diag screenshot --output <新 PNG 文件>");
                    output.println("--connection <file> diag bundle --output <新 ZIP 文件> [--threads] [--screenshot] [--save-request-id <已完成的 run save 请求>]");
                    output.println("--connection <file> act wait | act move --dx <-1到1> --dy <-1到1> [--wait]");
                    output.println("--connection <file> act rest [--wait] | act stop [--parent-request-id <休息请求ID>] [--wait]");
                    output.println("--connection <file> act attack --target <state 中的敌人句柄> [--wait]");
                    output.println("--connection <file> act interact --cell <格号> [--wait]");
                    output.println("--connection <file> act pickup|descend|ascend|search|stop [--wait]");
                    output.println("--connection <file> act stairs --direction up|down [--wait]");
                    output.println("--connection <file> item actions --item <inventory 中的物品句柄>");
                    output.println("--connection <file> item use --item <inventory 中的物品句柄> --action <动作ID> [--wait]");
                    output.println("--connection <file> ability list");
                    output.println("--connection <file> talent list");
                    output.println("--connection <file> talent upgrade --talent <天赋句柄> [--wait]，打开原生升级确认，再用 selection option 确认或 selection cancel 取消。");
                    output.println("--connection <file> ability use --ability <能力句柄> [--wait]，调用当前动作按钮，不自动换绑能力。");
                    output.println("--connection <file> ability choose --ability <主能力句柄> [--wait]，打开原生能力列表，再用 selection option 显式换绑。");
                    output.println("行动默认读取最新状态一次；可同时指定 --run-id、--run-epoch、--world-revision 核对预期版本。");
                    output.println("--connection <file> selection show");
                    output.println("--connection <file> selection cell|item|option|tab|scroll|cancel --selection-id <选择编号> --parent-request-id <父请求编号> [--wait]");
                    output.println("选择参数：cell 必须带 --cell，item 必须带 --item，option 必须带 --index；cancel 不带目标参数。");
                    output.println("selection scroll --pane <scrolls 中的 id> --direction left|right|up|down：按区域方向翻页，不自动点击隐藏选项。");
                    output.println("selection tab --tab <tabs 中的 id>：切换原生背包页签，不提交物品选择。");
                    output.println("选择写入默认读取一次选择快照；也可同时指定 --run-id、--run-epoch、--world-revision、--scene-id、--ui-revision。");
                    output.println("--connection <file> ui activate --scene-id <id> --ui-revision <n> --control-id <id> --instance-id <id> [--wait]");
                    output.println("ui open --target inventory | ui tab --instance-id <背包实例> --tab <页签ID> | ui back --instance-id <背包实例>");
                    output.println("局内菜单通过 ui activate 打开 game.menu；关闭其窗口时用 ui back 并附上当前窗口的 --instance-id。");
                    output.println("标题页通过 ui activate 打开 menu.journal；全局日志无弹窗时返回不带 --instance-id。");
                    output.println("普通背包命令都需要 ui tree 中的 --scene-id 和 --ui-revision；选物时请改用 selection 命令。");
                    output.println("ui scroll --pane <scrolls 中的 id> --direction up|down --scene-id <id> --ui-revision <n> [--wait]：滚动当前窗口的指定区域。");
                    output.println("ui input --instance-id <inputs 中的实例> --scene-id <id> --ui-revision <n> [--text <文本>] [--submit] [--wait]：填写、确认或填写后确认。");
                    output.println("ui set --control-id <控件ID> --instance-id <实例> --scene-id <id> --ui-revision <n> --value <整数> [--wait]：设置原生滑块或预览改绑键码。");
                    output.println("--connection <file> run options | save list | save info --slot <槽位>");
                    output.println("--connection <file> run new --slot <槽位> --class <职业ID> --scene-id <id> --ui-revision <n> [--wait]");
                    output.println("--connection <file> run new-cycle --kind normal|hall --record-id <记录ID> --ranking-revision <n> --slot <槽位> --expected-revision <slotRevision> --scene-id <id> --ui-revision <n> [--wait]");
                    output.println("--connection <file> run save|menu --run-id <id> --scene-id <id> --ui-revision <n> [--wait]");
                    output.println("--connection <file> run quit --scene-id <id> --ui-revision <n> [--run-id <局内必需>] [--wait]");
                    output.println("退出后可用 request get --request-id <id> --session-id <原会话> 核对正常退出回执。");
                    output.println("--connection <file> run continue --slot <槽位> --expected-revision <slotRevision> --scene-id <id> --ui-revision <n> [--wait]");
                    output.println("--connection <file> save delete --slot <槽位> --expected-revision <slotRevision> --confirm --scene-id <id> --ui-revision <n> [--wait]");
                    output.println("开局可选：--skin <编号> --seed <种子> --challenges <掩码> --random true --confirm-random");
                    output.println("每日挑战：run new 加 --daily today|replay；先用 run options 查询当前可用模式，不与 --seed 同用。");
                    output.println("章节介绍需用 ui activate --parent-request-id <开局请求编号> 显式继续，再查询原请求。");
                    output.println("读取独立资料索引时，回执的 actionRoute 为 ui；使用 ui activate、input、scroll 或 back，并附上 --parent-request-id <物品请求编号>。");
                    output.println("护符界面使用 ui activate 选择 amulet.stay 或 amulet.exit；由 CLI 打开时附上 --parent-request-id，再等待原请求结算。");
                    output.println("launch 默认使用独立测试资料。--profile player 直接操作正式存档，不可与 --root 同用；请先关闭普通桌面游戏。");
                    output.println("开局默认无挑战、非随机模式、默认皮肤和随机种子。");
                    return 0;
                } else if (arg.equals("--json")) json = true;
                else if (arg.equals("--hidden") || arg.equals("--debug-diagnostics") || arg.equals("--wait")
                        || arg.equals("--confirm-random") || arg.equals("--confirm") || arg.equals("--submit")
                        || arg.equals("--threads") || arg.equals("--screenshot")) {
                    if (options.put(arg, "true") != null) throw new IllegalArgumentException();
                } else if (arg.equals("--connection") || arg.equals("--request-id") || arg.equals("--timeout-ms")
                        || arg.equals("--profile") || arg.equals("--root") || arg.equals("--port")
                        || arg.equals("--control-file") || arg.equals("--scene-id") || arg.equals("--ui-revision")
                        || arg.equals("--control-id") || arg.equals("--instance-id") || arg.equals("--slot") || arg.equals("--value")
                        || arg.equals("--class") || arg.equals("--skin") || arg.equals("--seed")
                        || arg.equals("--challenges") || arg.equals("--random") || arg.equals("--daily") || arg.equals("--parent-request-id")
                        || arg.equals("--run-id") || arg.equals("--expected-revision") || arg.equals("--session-id")
                        || arg.equals("--run-epoch") || arg.equals("--world-revision") || arg.equals("--dx") || arg.equals("--dy")
                        || arg.equals("--target") || arg.equals("--item") || arg.equals("--action") || arg.equals("--ability") || arg.equals("--talent")
                        || arg.equals("--selection-id") || arg.equals("--cell") || arg.equals("--index") || arg.equals("--tab") || arg.equals("--pane") || arg.equals("--direction")
                        || arg.equals("--after") || arg.equals("--limit") || arg.equals("--kind")
                        || arg.equals("--record-id") || arg.equals("--ranking-revision")
                        || arg.equals("--query") || arg.equals("--category") || arg.equals("--section")
                        || arg.equals("--offset") || arg.equals("--revision") || arg.equals("--id") || arg.equals("--output")
                        || arg.equals("--save-request-id") || arg.equals("--text")) {
                    if (++i >= args.length || options.put(arg, args[i]) != null) throw new IllegalArgumentException();
                } else if (arg.startsWith("--")) throw new IllegalArgumentException();
                else words.add(arg);
            }
            if (words.size() == 1 && words.get(0).equals("launch")) {
                try { return AgentMinCliLaunch.run(options, json, output, errors); }
                catch (IOException failure) {
                    errors.println("无法启动游戏：" + failure.getMessage());
                    return 3;
                }
            }
            if (options.containsKey("--hidden") || options.containsKey("--debug-diagnostics") || options.containsKey("--profile")
                    || options.containsKey("--root") || options.containsKey("--port")) throw new IllegalArgumentException();
            if (!words.isEmpty() && java.util.Arrays.asList("watch", "diag", "log").contains(words.get(0))) {
                return AgentMinCliUiClient.diagnosticRead(words, options, json, output);
            }
            if (!words.isEmpty() && words.get(0).equals("kb")) {
                return AgentMinCliUiClient.knowledgeRead(words, options, json, output);
            }
            if (words.size() == 1 && java.util.Arrays.asList("map", "inventory").contains(words.get(0))) {
                return AgentMinCliUiClient.worldRead(words.get(0), options, json, output);
            }
            if (words.size() == 1 && java.util.Arrays.asList("inspect", "actions").contains(words.get(0))) {
                return AgentMinCliUiClient.observe(words.get(0), options, json, output);
            }
            if (words.equals(java.util.Arrays.asList("request", "cancel"))) {
                return AgentMinCliUiClient.cancelRequest(options, json, output);
            }
            if (words.size() == 2 && java.util.Arrays.asList("ui", "control", "run", "save", "act", "item", "selection", "ability", "talent", "ranking").contains(words.get(0))) {
                return AgentMinCliUiClient.run(words, options, json, output, errors);
            }
            for (String key : options.keySet()) {
                if (!java.util.Arrays.asList("--connection", "--request-id", "--session-id", "--timeout-ms").contains(key)) {
                    throw new IllegalArgumentException();
                }
            }
            String path;
            boolean wait = false;
            if (words.size() == 1 && java.util.Arrays.asList("status", "capabilities", "state").contains(words.get(0))) {
                if (options.containsKey("--session-id")) throw new IllegalArgumentException();
                path = "/v1/" + words.get(0);
            } else if (words.size() == 2 && words.get(0).equals("request")
                    && (words.get(1).equals("get") || words.get(1).equals("wait"))) {
                String id = options.get("--request-id");
                if (id == null || !id.matches("[A-Za-z0-9_.:-]{1,128}")) throw new IllegalArgumentException();
                receiptRequest = id;
                receiptSession = options.get("--session-id");
                if (receiptSession != null && !receiptSession.matches("[A-Za-z0-9_-]{1,128}")) throw new IllegalArgumentException();
                path = "/v1/requests/" + id;
                wait = words.get(1).equals("wait");
            } else throw new IllegalArgumentException();
            if (!options.containsKey("--connection")) throw new IllegalArgumentException();
            receiptConnection = Paths.get(options.get("--connection"));
            int timeout = Integer.parseInt(options.getOrDefault("--timeout-ms", "10000"));
            if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException();
            JsonValue connection;
            try (InputStream input = Files.newInputStream(Paths.get(options.get("--connection")))) {
                connection = parse(read(input, 65536));
            }
            if (!connection.getString("host").equals("127.0.0.1")) throw new IOException("LOCAL_ONLY");
            int port = connection.getInt("port");
            if (port < 1 || port > 65535) throw new IOException("INVALID_PORT");
            String token = connection.getString("token");
            String session = connection.getString("sessionId");
            if (receiptSession != null && !session.equals(receiptSession)) {
                reportRequestFallback(output, json, null, receiptRequest, receiptSession, "SESSION_CHANGED");
                errors.println("游戏会话已变化，请重新连接。");
                return 3;
            }
            receiptSession = session;
            long deadline = System.nanoTime() + timeout * 1_000_000L;
            do {
                int remaining = (int) ((deadline - System.nanoTime()) / 1_000_000L);
                if (wait && lastRequest != null && remaining <= 0) {
                    reportRequestFallback(output, json, lastRequest, receiptRequest, receiptSession, "RESPONSE_UNAVAILABLE");
                    errors.println("等待超时；请求可能仍在执行，请使用同一请求 ID 查询，不要重复提交。");
                    return 6;
                }
                remaining = Math.max(1, remaining);
                HttpURLConnection http = (HttpURLConnection) new URL("http://127.0.0.1:" + port + path).openConnection();
                http.setInstanceFollowRedirects(false);
                http.setConnectTimeout(Math.min(remaining, 2000));
                http.setReadTimeout(Math.min(remaining, 2000));
                http.setRequestProperty("Authorization", "Bearer " + token);
                JsonValue value;
                int code;
                try {
                    code = http.getResponseCode();
                    try (InputStream input = code >= 400 ? http.getErrorStream() : http.getInputStream()) {
                        value = parse(read(input, 4 * 1024 * 1024));
                    }
                } finally { http.disconnect(); }
                if (code != 200) {
                    print(value, json, output);
                    errors.println("连接请求失败：HTTP " + code);
                    return code == 401 || code == 403 ? 3 : 4;
                }
                // Per-read socket timeouts do not bound a trickled response's total duration.
                if (wait && System.nanoTime() >= deadline) throw new java.net.SocketTimeoutException("REQUEST_DEADLINE");
                if (value.has("sessionId") && !session.equals(value.getString("sessionId"))) {
                    reportRequestFallback(output, json, null, receiptRequest, receiptSession, "SESSION_CHANGED");
                    errors.println("游戏会话已变化，请重新连接。");
                    return 3;
                }
                if (receiptRequest != null) {
                    if (!receiptRequest.equals(value.getString("requestId", null))) throw new IOException("WRONG_REQUEST");
                    if (!value.has("sessionId")) value.addChild("sessionId", new JsonValue(session));
                    lastRequest = value;
                }
                String state = value.getString("state", "completed");
                if (!wait || (!state.equals("accepted") && !state.equals("running"))) {
                    print(value, json, output);
                    if (state.equals("failed")) return 5;
                    return state.equals("rejected") || state.equals("cancelled") ? 4 : 0;
                }
                if (System.nanoTime() >= deadline) {
                    reportRequestFallback(output, json, lastRequest, receiptRequest, receiptSession, "RESPONSE_UNAVAILABLE");
                    errors.println("等待超时；请求可能仍在执行，请使用同一请求 ID 查询，不要重复提交。");
                    return 6;
                }
                Thread.sleep(Math.min(100, Math.max(1, (deadline - System.nanoTime()) / 1_000_000L)));
            } while (true);
        } catch (IllegalArgumentException failure) {
            errors.println("参数无效，请使用 --help 查看当前支持的命令。");
            return 2;
        } catch (IOException failure) {
            JsonValue receipt = AgentMinCliProfile.quitReceipt(receiptConnection, receiptSession, receiptRequest);
            if (receipt != null) {
                print(receipt, json, output);
                return 0;
            }
            reportRequestFallback(output, json, lastRequest, receiptRequest, receiptSession, "RESPONSE_UNAVAILABLE");
            if (failure instanceof java.net.SocketTimeoutException) {
                errors.println("连接等待超时；这不表示游戏请求已取消。");
                return 6;
            }
            errors.println("无法连接本机游戏，请检查连接文件和游戏运行状态。");
            return 3;
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            reportRequestFallback(output, json, lastRequest, receiptRequest, receiptSession, "RESPONSE_UNAVAILABLE");
            errors.println("停止等待；未取消游戏内请求。");
            return 6;
        } catch (RuntimeException failure) {
            errors.println("连接文件或服务响应格式无效。");
            return 3;
        }
    }

    private static void reportRequestFallback(PrintStream output, boolean json, JsonValue latest, String request,
                                              String session, String error) {
        if (request == null) return;
        if (latest == null) {
            latest = new JsonValue(JsonValue.ValueType.object);
            latest.addChild("requestId", new JsonValue(request));
            if (session != null) latest.addChild("sessionId", new JsonValue(session));
            latest.addChild("state", new JsonValue("unknown"));
            latest.addChild("error", new JsonValue(error));
        }
        print(latest, json, output);
    }

    private static void print(JsonValue value, boolean json, PrintStream output) {
        output.println(json ? value.toJson(JsonWriter.OutputType.json) : AgentMinCliTextFormatter.format(value));
    }

    static String read(InputStream input, int maxBytes) throws IOException {
        if (input == null) throw new IOException("EMPTY_RESPONSE");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = input.read(buffer)) != -1) {
            if (bytes.size() + count > maxBytes) throw new IOException("RESPONSE_TOO_LARGE");
            bytes.write(buffer, 0, count);
        }
        return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes.toByteArray())).toString();
    }

    static JsonValue parse(String text) throws IOException {
        try {
            JsonValue value = new JsonReader().parse(text);
            if (value == null || !value.isObject()) throw new IOException("OBJECT_REQUIRED");
            return value;
        } catch (RuntimeException invalid) { throw new IOException("INVALID_JSON"); }
    }
}
