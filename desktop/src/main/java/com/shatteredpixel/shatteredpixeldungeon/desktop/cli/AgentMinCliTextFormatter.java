package com.shatteredpixel.shatteredpixeldungeon.desktop.cli;

import com.badlogic.gdx.utils.JsonValue;
import java.util.Locale;

/** Read-only terminal presentation; protocol serialization stays at the call sites. */
final class AgentMinCliTextFormatter {
    private AgentMinCliTextFormatter() {}

    static String format(JsonValue value) {
        StringBuilder out = new StringBuilder();
        boolean receipt = value != null && value.isObject() && value.has("requestId") && value.has("state");
        if (receipt) {
            for (JsonValue child = value.child; child != null; child = child.next) {
                if ("createdAt".equals(child.name) || "updatedAt".equals(child.name)
                        || "effectsStarted".equals(child.name)) continue;
                append(out, child, child.name, 0);
            }
            out.append("完整回执请使用 --json\n");
        } else
        append(out, value, "", 0);
        if (out.length() == 0) return "无";
        return out.substring(0, out.length() - 1);
    }

    private static void append(StringBuilder out, JsonValue value, String key, int depth) {
        String normalized = key.toLowerCase(Locale.ROOT).replace("_", "").replace("-", "");
        if (normalized.contains("token") || normalized.contains("password")
                || normalized.contains("secret") || normalized.contains("authorization")
                || normalized.contains("credential")) return;
        String label = label(key);
        for (int i = 0; i < depth; i++) out.append("  ");
        if (!label.isEmpty()) out.append(safe(label)).append(": ");
        if (value == null || value.isNull()) { out.append("无\n"); return; }
        if (value.isObject() || value.isArray()) {
            if (value.size == 0) { out.append("无\n"); return; }
            if (value.isArray()) {
                if (numeric(value) && value.size > 16) {
                    out.append(value.size).append(" 项；原始数据请使用 --json\n");
                    return;
                }
                out.append(value.size).append(" 项\n");
                int row = 0;
                for (JsonValue child = value.child; child != null; child = child.next) {
                    for (int i = 0; i <= depth; i++) out.append("  ");
                    out.append('[').append(row++).append("] ");
                    inline(out, child, "");
                    out.append('\n');
                }
                out.append("完整列表信息请使用 --json\n");
                return;
            }
            if (!label.isEmpty()) out.append('\n');
            int index = 0;
            for (JsonValue child = value.child; child != null; child = child.next) {
                append(out, child, value.isArray() ? "[" + index++ + "]" : child.name,
                        depth + (label.isEmpty() ? 0 : 1));
            }
        } else out.append(safe(value.asString())).append('\n');
    }

    private static boolean numeric(JsonValue value) {
        for (JsonValue child = value.child; child != null; child = child.next)
            if (!child.isNumber()) return false;
        return true;
    }

    private static void inline(StringBuilder out, JsonValue value, String key) {
        String normalized = key.toLowerCase(Locale.ROOT);
        if (normalized.contains("token") || normalized.contains("password") || normalized.contains("secret")
                || normalized.contains("authorization") || normalized.contains("credential")) return;
        if (value.isObject() || value.isArray()) {
            if (value.isArray() && numeric(value) && value.size > 16) {
                out.append(safe(key)).append(": ").append(value.size).append(" 项（--json）; ");
                return;
            }
            for (JsonValue child = value.child; child != null; child = child.next)
                inline(out, child, key.isEmpty() ? (child.name == null ? "" : child.name)
                        : key + "." + (child.name == null ? "[]" : child.name));
        } else {
            if (!key.isEmpty()) out.append(safe(label(key))).append(": ");
            String text = value.isNull() ? "无" : safe(value.asString());
            if (text.length() > 240 && !key.toLowerCase(Locale.ROOT).endsWith("id")
                    && !key.endsWith("handle")) text = text.substring(0, 240) + "…（--json）";
            out.append(text).append("; ");
        }
    }

    private static String label(String key) {
        switch (key) {
            case "state": return "状态";
            case "requestId": return "请求编号";
            case "selectionId": return "选择编号";
            case "parentRequestId": return "父请求编号";
            case "error": return "错误";
            case "message": return "说明";
            case "phase": return "阶段";
            default: return key;
        }
    }

    private static String safe(String text) {
        if (text == null) return "无";
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT
                    || Character.getType(c) == Character.LINE_SEPARATOR
                    || Character.getType(c) == Character.PARAGRAPH_SEPARATOR) result.append(' ');
            else result.append(c);
        }
        return result.toString();
    }
}
