package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopLauncher;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopProfileLock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Launches a real desktop child, then authenticates its published connection, never an old process. */
final class AgentMinCliLaunch {
    private AgentMinCliLaunch() { }

    static List<String> command(AgentMinCliOptions options, String java, String classpath, String os) {
        List<String> result = new ArrayList<>();
        result.add(java);
        if (os.toLowerCase(Locale.ROOT).contains("mac")) result.add("-XstartOnFirstThread");
        result.add("-Dfile.encoding=UTF-8");
        result.add("-Duser.home=" + System.getProperty("user.home"));
        for (String property : Arrays.asList("Specification-Title", "Specification-Version", "Implementation-Title", "Implementation-Version")) {
            String value = System.getProperty(property);
            if (value != null) result.add("-D" + property + "=" + value);
        }
        result.addAll(Arrays.asList("-cp", classpath,
                "com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopLauncher",
                "--cli-enable", "--cli-profile", options.profile,
                "--cli-port", Integer.toString(options.port), "--cli-launch-id", options.launchId));
        if (!options.player) result.addAll(Arrays.asList("--cli-root", options.root.toString()));
        if (options.hidden) result.add("--cli-hidden");
        if (options.debugDiagnostics) result.add("--cli-debug-diagnostics");
        return result;
    }

    static int run(Map<String, String> values, boolean json, PrintStream output, PrintStream errors)
            throws IOException, InterruptedException {
        for (String key : values.keySet()) {
            if (!Arrays.asList("--root", "--profile", "--port", "--hidden", "--debug-diagnostics", "--timeout-ms").contains(key)) {
                throw new IllegalArgumentException("INVALID_LAUNCH_OPTION");
            }
        }
        List<String> launchArgs = new ArrayList<>();
        launchArgs.add("--cli-enable");
        for (String key : Arrays.asList("root", "profile", "port")) {
            if (values.containsKey("--" + key)) {
                launchArgs.add("--cli-" + key);
                launchArgs.add(values.get("--" + key));
            }
        }
        if (values.containsKey("--hidden")) launchArgs.add("--cli-hidden");
        if (values.containsKey("--debug-diagnostics")) launchArgs.add("--cli-debug-diagnostics");
        AgentMinCliOptions options = AgentMinCliOptions.parse(launchArgs.toArray(new String[0]));
        int timeout = Integer.parseInt(values.getOrDefault("--timeout-ms", "30000"));
        if (timeout < 1 || timeout > 300000) throw new IllegalArgumentException("INVALID_TIMEOUT");
        Path log;
        if (options.player) {
            Path directory = DesktopLauncher.playerDataDirectory();
            if (directory == null) throw new IOException("PLAYER_DIRECTORY_UNAVAILABLE");
            try (DesktopProfileLock lock = DesktopProfileLock.acquire(directory)) {
                log = prepareLog(lock.directory(), options.launchId);
            }
        } else {
            try (AgentMinCliProfile profile = AgentMinCliProfile.open(options.root, options.profile)) {
                log = prepareLog(profile.directory(), options.launchId);
            }
        }
        Path connection = log.resolveSibling("cli-connection.json");
        String os = System.getProperty("os.name");
        String java = Paths.get(System.getProperty("java.home"), "bin",
                os.toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java").toString();
        Process child = new ProcessBuilder(command(options, java, System.getProperty("java.class.path"), os))
                .redirectErrorStream(true).redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile())).start();
        child.getOutputStream().close();
        long deadline = System.nanoTime() + timeout * 1_000_000L;
        while (child.isAlive()) {
            if (Files.isRegularFile(connection)) {
                ByteArrayOutputStream received = new ByteArrayOutputStream();
                try (PrintStream capture = new PrintStream(received, true, "UTF-8");
                     PrintStream ignored = new PrintStream(new ByteArrayOutputStream())) {
                    int remaining = (int) Math.max(1, Math.min(1000, (deadline - System.nanoTime()) / 1_000_000L));
                    int result = AgentMinCliMain.run(new String[]{"--connection", connection.toString(), "--json",
                            "status", "--timeout-ms", Integer.toString(remaining)}, capture, ignored);
                    if (result == 0) {
                        JsonValue status = new JsonReader().parse(received.toString("UTF-8"));
                        String phase = status.getString("phase");
                        if (options.launchId.equals(status.getString("launchId", ""))
                                && (phase.equals("menu") || phase.equals("game"))) {
                            JsonValue response = new JsonValue(JsonValue.ValueType.object);
                            response.addChild("connection", new JsonValue(connection.toString()));
                            response.addChild("launchId", new JsonValue(options.launchId));
                            response.addChild("sessionId", new JsonValue(status.getString("sessionId")));
                            response.addChild("processId", new JsonValue(status.getString("processId", "")));
                            response.addChild("phase", new JsonValue(status.getString("phase")));
                            response.addChild("profileMode", new JsonValue(status.getString("profileMode")));
                            response.addChild("log", new JsonValue(log.toString()));
                            printResponse(response, json, output);
                            return 0;
                        }
                    }
                }
            }
            if (System.nanoTime() >= deadline) {
                errors.println("启动等待超时，未终止或重新启动游戏。请查询连接文件：" + connection);
                errors.println("本次启动标识：" + options.launchId + "；启动日志：" + log);
                return 6;
            }
            Thread.sleep(100);
        }
        errors.println("游戏启动失败（退出码 " + child.exitValue() + "），日志：" + log);
        return 5;
    }

    static void printResponse(JsonValue response, boolean json, PrintStream output) {
        output.println(json ? response.toJson(JsonWriter.OutputType.json)
                : AgentMinCliTextFormatter.format(response));
    }

    private static Path prepareLog(Path directory, String launchId) throws IOException {
        // Save recovery also removes empty files; open the child log in append mode after this header.
        Path log = directory.resolve("cli-launch-" + launchId + ".log");
        Files.write(log, ("AgentMin CLI launch " + launchId + "\n").getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        try {
            AgentMinCliProfile.restrict(log, false);
            return log;
        } catch (IOException | RuntimeException failure) {
            try { Files.deleteIfExists(log); }
            catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
    }
}
