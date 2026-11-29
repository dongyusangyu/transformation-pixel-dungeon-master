package com.shatteredpixel.shatteredpixeldungeon.services.llm;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;

/** Provider envelopes only; the game validates the extracted command separately. */
public final class LlmAdapter {
    static final int HTTP_BYTES = 32 * 1024, OBSERVATION_BYTES = 12 * 1024, TEXT_BYTES = 2048;
    private static final int INSTRUCTION_BYTES = 16 * 1024;
    static final String CLAUDE_VERSION = "2026-10-21";
    private static final int OUTPUT_TOKENS = 256;
    private static final double NARRATION_TEMPERATURE = 1.2;
    private static final String QWEN_TEMPLATE_MODEL = "qwen3.8-27b-coder390-Q4LynnStyle-Mtp";

    enum Purpose { STANDARD, DIRECT, NARRATION }

    static String narrationRequestBody(LlmProfile profile, String instructions, String observation) {
        return requestBody(profile, instructions, observation, Purpose.NARRATION);
    }

    public static String requestBody(LlmProfile profile, String instructions, String observation) {
        return requestBody(profile, instructions, observation, Purpose.STANDARD);
    }

    public static String directRequestBody(LlmProfile profile, String instructions, String observation) {
        return requestBody(profile, instructions, observation, Purpose.DIRECT);
    }

    static String requestBody(LlmProfile profile, String instructions, String observation, Purpose purpose) {
        if (instructions == null || observation == null || bytes(instructions) > INSTRUCTION_BYTES
                || bytes(observation) > OBSERVATION_BYTES) {
            throw new IllegalArgumentException("Invalid model request size");
        }
        JsonValue root = object();
        if (profile.protocol() != LlmProfile.Protocol.GEMINI) {
            value(root, "model", profile.model());
            root.addChild("stream", new JsonValue(false));
        }
        String host = profile.endpoint().getHost();
        String model = profile.model().toLowerCase(Locale.ROOT);
        boolean deepSeek = "api.deepseek.com".equals(host);
        boolean direct = purpose == Purpose.DIRECT;
        boolean openAiReasoning = "api.openai.com".equals(host) && !model.contains("-pro")
                && (((model.startsWith("gpt-5") || model.startsWith("gpt-6")) && !model.contains("-chat"))
                || model.matches("o(?:1|3|4-mini)(?:-[0-9].*)?") || model.startsWith("o3-mini"));
        switch (profile.protocol()) {
            case CHAT_COMPLETIONS:
                root.addChild("messages", array(message("system", instructions), message("user", observation)));
                root.addChild(deepSeek || profile.legacyChatTokens() ? "max_tokens" : "max_completion_tokens",
                        new JsonValue(OUTPUT_TOKENS));
                // Flash can spend the entire 256-token budget on hidden thinking, leaving no
                // visible command or dialogue. Only its verified official Chat route needs this.
                if (deepSeek || openAiReasoning) {
                    boolean flash = "deepseek-flash".equals(model) || direct && (
                            "deepseek-v4-flash".equals(model) || "deepseek-v4-flash-vision-exp".equals(model));
                    value(root, "reasoning_effort", deepSeek && flash ? "none" : "low");
                }
                if (deepSeek && direct) root.addChild("response_format", messageField("type", "json_object"));
                if (!deepSeek && purpose != Purpose.STANDARD && ("qwen3.8".equals(profile.model())
                        || QWEN_TEMPLATE_MODEL.equals(profile.model()))) {
                    // A verified gateway/model extension, not part of standard Chat Completions.
                    JsonValue template = object();
                    template.addChild("enable_thinking", new JsonValue(false));
                    root.addChild("chat_template_kwargs", template);
                }
                break;
            case RESPONSES:
                value(root, "instructions", instructions);
                value(root, "input", observation);
                root.addChild("max_output_tokens", new JsonValue(OUTPUT_TOKENS));
                root.addChild("store", new JsonValue(false));
                if (deepSeek || openAiReasoning) root.addChild("reasoning", messageField("effort", "low"));
                break;
            case CLAUDE_MESSAGES:
                value(root, "system", instructions);
                root.addChild("messages", array(message("user", observation)));
                root.addChild("max_tokens", new JsonValue(OUTPUT_TOKENS));
                if (deepSeek || "api.anthropic.com".equals(host)
                        && (model.matches("claude-(?:opus|sonnet|haiku|fable|mythos)-5(?:-.*)?")
                        || model.matches("claude-(?:opus|sonnet)-4-[6-9](?:-.*)?"))) {
                    root.addChild("output_config", messageField("effort", "low"));
                }
                break;
            case GEMINI:
                root.addChild("systemInstruction", geminiContent(null, instructions));
                root.addChild("contents", array(geminiContent("user", observation)));
                JsonValue generation = object();
                generation.addChild("maxOutputTokens", new JsonValue(OUTPUT_TOKENS));
                if ("generativelanguage.googleapis.com".equals(host)) {
                    if ((model.startsWith("gemini-2.5-flash") && !model.contains("image"))
                            || model.startsWith("gemini-2.5-pro")) {
                        JsonValue thinking = object();
                        thinking.addChild("thinkingBudget", new JsonValue(model.startsWith("gemini-2.5-pro") ? 128 : 0));
                        generation.addChild("thinkingConfig", thinking);
                    } else if ((model.startsWith("gemini-3") && !model.contains("image"))
                            || model.matches("gemini-4-(?:carbon|argon|neon|hydrogen)(?:-.*)?")) {
                        generation.addChild("thinkingConfig", messageField("thinkingLevel", "LOW"));
                    }
                }
                root.addChild("generationConfig", generation);
                break;
        }
        if (purpose == Purpose.NARRATION && supportsNarrationTemperature(profile.protocol(), model, deepSeek)) {
            root.addChild("temperature", new JsonValue(NARRATION_TEMPERATURE));
        }
        return root.toJson(JsonWriter.OutputType.json);
    }

    private static boolean supportsNarrationTemperature(LlmProfile.Protocol protocol, String model, boolean deepSeek) {
        if (deepSeek || (protocol != LlmProfile.Protocol.CHAT_COMPLETIONS && protocol != LlmProfile.Protocol.RESPONSES)) {
            return false;
        }
        // Keep default sampling for known reasoning families, including provider-prefixed model IDs.
        String id = model.substring(model.lastIndexOf('/') + 1);
        return !id.startsWith("deepseek-") && !id.startsWith("gpt-5") && !id.startsWith("gpt-6")
                && !id.matches("o[134](?:-.*)?");
    }

    private static JsonValue messageField(String name, String content) {
        JsonValue field = object();
        value(field, name, content);
        return field;
    }

    public static String visibleText(LlmProfile.Protocol protocol, String body) {
        return visibleResponse(protocol, body).text;
    }

    enum DiagnosticCode {
        OK, MALFORMED_ENVELOPE, PROVIDER_ERROR, LENGTH, EMPTY_CONTENT, REFUSAL, TOOL_CALL,
        UNEXPECTED_FINISH, CONTENT_TOO_LARGE, INVALID_ENCODING
    }

    static final class VisibleResponse {
        final String text;
        final DiagnosticCode code;

        private VisibleResponse(String text, DiagnosticCode code) {
            this.text = text;
            this.code = code;
        }
    }

    private static VisibleResponse rejected(DiagnosticCode code) { return new VisibleResponse(null, code); }

    private static VisibleResponse completedText(String text) {
        if (text == null) return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
        if (bytes(text) > TEXT_BYTES) return rejected(DiagnosticCode.CONTENT_TOO_LARGE);
        String trimmed = text.trim();
        return trimmed.isEmpty() ? rejected(DiagnosticCode.EMPTY_CONTENT)
                : new VisibleResponse(trimmed, DiagnosticCode.OK);
    }

    static VisibleResponse visibleResponse(LlmProfile.Protocol protocol, String body) {
        if (body == null) return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
        if (bytes(body) > HTTP_BYTES) return rejected(DiagnosticCode.CONTENT_TOO_LARGE);
        try {
            JsonValue root = new JsonReader().parse(body);
            if (root == null || !root.isObject() || !uniqueKeys(root, 0)) return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
            if (present(root, "error")) return rejected(DiagnosticCode.PROVIDER_ERROR);
            switch (protocol) {
                case CHAT_COMPLETIONS: return chat(root);
                case RESPONSES: return completedText(responses(root));
                case CLAUDE_MESSAGES: return completedText(claude(root));
                case GEMINI: return completedText(gemini(root));
                default: return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
            }
        } catch (RuntimeException ex) {
            return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
        }
    }

    private static VisibleResponse chat(JsonValue root) {
        JsonValue first = first(root.get("choices"));
        String finish = first == null ? null : string(first, "finish_reason");
        if (finish == null) return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
        switch (finish) {
            case "stop": break;
            case "length": return rejected(DiagnosticCode.LENGTH);
            case "content_filter": return rejected(DiagnosticCode.REFUSAL);
            case "tool_calls":
            case "function_call": return rejected(DiagnosticCode.TOOL_CALL);
            default: return rejected(DiagnosticCode.UNEXPECTED_FINISH);
        }
        JsonValue msg = first.get("message");
        if (msg == null || !msg.isObject() || !"assistant".equals(string(msg, "role"))) {
            return rejected(DiagnosticCode.MALFORMED_ENVELOPE);
        }
        if (present(msg, "refusal")) return rejected(DiagnosticCode.REFUSAL);
        JsonValue tools = msg.get("tool_calls");
        if (present(msg, "function_call") || tools != null && !tools.isNull() && !(tools.isArray() && tools.size == 0)) {
            return rejected(DiagnosticCode.TOOL_CALL);
        }
        JsonValue content = msg.get("content");
        return content == null || content.isNull() ? rejected(DiagnosticCode.EMPTY_CONTENT)
                : completedText(string(msg, "content"));
    }

    private static String responses(JsonValue root) {
        if (!"completed".equals(string(root, "status")) || present(root, "incomplete_details")) return null;
        JsonValue output = root.get("output");
        if (output == null || !output.isArray()) return null;
        JsonValue assistant = null;
        for (JsonValue item : output) {
            String type = string(item, "type");
            if ("reasoning".equals(type)) continue;
            if (!"message".equals(type) || assistant != null || !"assistant".equals(string(item, "role"))
                    || !"completed".equals(string(item, "status"))) return null;
            assistant = item;
        }
        return assistant == null ? null : blocks(assistant.get("content"), "output_text", false);
    }

    private static String claude(JsonValue root) {
        return "assistant".equals(string(root, "role")) && "end_turn".equals(string(root, "stop_reason"))
                ? blocks(root.get("content"), "text", true) : null;
    }

    private static String gemini(JsonValue root) {
        JsonValue feedback = root.get("promptFeedback");
        if (feedback != null && present(feedback, "blockReason")) return null;
        JsonValue first = first(root.get("candidates"));
        if (first == null || !"STOP".equals(string(first, "finishReason"))) return null;
        JsonValue content = first.get("content");
        if (content == null || !"model".equals(string(content, "role"))) return null;
        JsonValue parts = content.get("parts");
        if (parts == null || !parts.isArray()) return null;
        StringBuilder out = new StringBuilder();
        for (JsonValue part : parts) {
            for (JsonValue field : part) {
                if (!"text".equals(field.name) && !"thought".equals(field.name) && !"thoughtSignature".equals(field.name)) return null;
            }
            JsonValue thought = part.get("thought");
            if (thought != null && !thought.isBoolean()) return null;
            String text = string(part, "text");
            if (text == null) return null;
            if (thought == null || !thought.asBoolean()) out.append(text);
        }
        return out.toString();
    }

    private static String blocks(JsonValue parts, String textKind, boolean allowThinking) {
        if (parts == null || !parts.isArray()) return null;
        StringBuilder out = new StringBuilder();
        for (JsonValue part : parts) {
            String type = string(part, "type");
            if (allowThinking && ("thinking".equals(type) || "redacted_thinking".equals(type))) continue;
            String text = string(part, "text");
            if (!textKind.equals(type) || text == null) return null;
            out.append(text);
        }
        return out.toString();
    }

    private static boolean uniqueKeys(JsonValue node, int depth) {
        if (depth > 24) return false;
        HashSet<String> names = node.isObject() ? new HashSet<>() : null;
        for (JsonValue child = node.child; child != null; child = child.next) {
            if (names != null && !names.add(child.name.toLowerCase(Locale.ROOT)) || !uniqueKeys(child, depth + 1)) return false;
        }
        return true;
    }

    private static int bytes(String s) { return s.getBytes(StandardCharsets.UTF_8).length; }
    private static JsonValue first(JsonValue v) { return v != null && v.isArray() ? v.child : null; }
    private static boolean present(JsonValue v, String name) { return v.get(name) != null && !v.get(name).isNull(); }
    private static String string(JsonValue v, String k) {
        JsonValue value = v.get(k);
        return value != null && value.isString() ? value.asString() : null;
    }
    private static JsonValue object() { return new JsonValue(JsonValue.ValueType.object); }
    private static void value(JsonValue v, String k, String text) { v.addChild(k, new JsonValue(text)); }
    private static JsonValue array(JsonValue... children) {
        JsonValue out = new JsonValue(JsonValue.ValueType.array);
        for (JsonValue child : children) out.addChild(child);
        return out;
    }
    private static JsonValue message(String role, String text) {
        JsonValue out = object();
        value(out, "role", role);
        value(out, "content", text);
        return out;
    }
    private static JsonValue geminiContent(String role, String text) {
        JsonValue out = object(), part = object();
        if (role != null) value(out, "role", role);
        value(part, "text", text);
        out.addChild("parts", array(part));
        return out;
    }

    private LlmAdapter() { }
}
