package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Strict, side-effect-free parsing before preferences or graphics initialization. */
public final class AgentMinCliOptions {
    public final boolean enabled;
    public final boolean hidden;
    public final boolean debugDiagnostics;
    public final boolean player;
    public final String profile;
    public final Path root;
    public final int port;
    public final String launchId;

    private AgentMinCliOptions(boolean enabled, boolean hidden, boolean debugDiagnostics, String profile, Path root, int port, String launchId) {
        this.enabled = enabled;
        this.hidden = hidden;
        this.debugDiagnostics = debugDiagnostics;
        this.player = "player".equals(profile);
        this.profile = profile;
        this.root = root.toAbsolutePath().normalize();
        this.port = port;
        this.launchId = launchId;
    }

    public static AgentMinCliOptions parse(String[] args) {
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < args.length; i++) {
            String key = args[i];
            if (!key.startsWith("--cli-")) continue; // Preserve unrelated legacy launch arguments.
            String value;
            if (key.equals("--cli-enable") || key.equals("--cli-hidden") || key.equals("--cli-debug-diagnostics")) value = "true";
            else if (key.equals("--cli-root") || key.equals("--cli-profile") || key.equals("--cli-port")
                    || key.equals("--cli-launch-id")) {
                if (++i >= args.length || args[i].startsWith("--")) throw new IllegalArgumentException("MISSING_CLI_VALUE");
                value = args[i];
            } else throw new IllegalArgumentException("UNKNOWN_CLI_OPTION");
            if (values.put(key, value) != null) throw new IllegalArgumentException("DUPLICATE_CLI_OPTION");
        }
        boolean enabled = values.containsKey("--cli-enable");
        if (!enabled && !values.isEmpty()) throw new IllegalArgumentException("CLI_NOT_ENABLED");
        String profile = values.getOrDefault("--cli-profile", "cli-test");
        if ("player".equalsIgnoreCase(profile)) {
            if (values.containsKey("--cli-root")) throw new IllegalArgumentException("PLAYER_PROFILE_FIXED_DIRECTORY");
            profile = "player";
        } else {
            AgentMinCliProfile.validateName(profile);
        }
        int port = Integer.parseInt(values.getOrDefault("--cli-port", "8766"));
        if (port < 0 || port > 65535) throw new IllegalArgumentException("INVALID_PORT");
        String launch = values.getOrDefault("--cli-launch-id", UUID.randomUUID().toString());
        if (!launch.matches("[A-Za-z0-9_-]{1,64}")) throw new IllegalArgumentException("INVALID_LAUNCH_ID");
        Path root = Paths.get(values.getOrDefault("--cli-root",
                Paths.get(System.getProperty("user.home"), ".tpd-cli", "profiles").toString()));
        return new AgentMinCliOptions(enabled, values.containsKey("--cli-hidden"), values.containsKey("--cli-debug-diagnostics"),
                profile, root, port, launch);
    }
}
