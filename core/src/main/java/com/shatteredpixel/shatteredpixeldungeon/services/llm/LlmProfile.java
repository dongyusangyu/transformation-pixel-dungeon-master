package com.shatteredpixel.shatteredpixeldungeon.services.llm;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** User-confirmed, immutable, non-secret profile. No endpoint or model is preselected. */
public final class LlmProfile {
    public enum Protocol { CHAT_COMPLETIONS, RESPONSES, CLAUDE_MESSAGES, GEMINI }
    public enum Auth { DEFAULT, ANONYMOUS, CLAUDE_X_API_KEY }

    private static final Pattern VERSION_PATH = Pattern.compile("(?:/[A-Za-z0-9_.-]+)*/v[0-9][A-Za-z0-9_-]*");
    private static final Pattern MODEL = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._:/-]{0,159}");
    private static final Pattern GEMINI_MODEL = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,159}");

    private final boolean enabled, legacyChatTokens;
    private final Protocol protocol;
    private final Auth auth;
    private final URI base, endpoint;
    private final String model;

    public LlmProfile(boolean enabled, Protocol protocol, String baseUrl, String model, Auth auth, boolean legacyChatTokens) {
        this.enabled = enabled;
        this.protocol = Objects.requireNonNull(protocol);
        this.auth = Objects.requireNonNull(auth);
        if (auth == Auth.CLAUDE_X_API_KEY && protocol != Protocol.CLAUDE_MESSAGES
                || legacyChatTokens && protocol != Protocol.CHAT_COMPLETIONS) throw invalid();
        this.legacyChatTokens = legacyChatTokens;
        Pattern modelPattern = protocol == Protocol.GEMINI ? GEMINI_MODEL : MODEL;
        if (model == null || !modelPattern.matcher(model).matches()) throw invalid();
        this.model = model;
        base = canonical(baseUrl);
        String method;
        switch (protocol) {
            case CHAT_COMPLETIONS: method = "/chat/completions"; break;
            case RESPONSES: method = "/responses"; break;
            case CLAUDE_MESSAGES: method = "/messages"; break;
            case GEMINI: method = "/models/" + model + ":generateContent"; break;
            default: throw invalid();
        }
        endpoint = URI.create(base.toASCIIString() + method);
    }

    private static URI canonical(String text) {
        if (text == null || text.length() > 384 || text.indexOf('%') >= 0) throw invalid();
        try {
            URI raw = new URI(text);
            if (!"https".equalsIgnoreCase(raw.getScheme()) || raw.getHost() == null || raw.getRawUserInfo() != null
                    || raw.getRawQuery() != null || raw.getRawFragment() != null || raw.getPort() == 0 || raw.getPort() > 65535) {
                throw invalid();
            }
            String path = raw.getRawPath().replaceFirst("/+$", "");
            if (!VERSION_PATH.matcher(path).matches()) throw invalid();
            for (String segment : path.split("/")) if (".".equals(segment) || "..".equals(segment)) throw invalid();
            return new URI("https", null, raw.getHost().toLowerCase(Locale.ROOT), raw.getPort(), path, null, null);
        } catch (URISyntaxException ex) {
            // Do not include invalid URLs in an exception: a pasted value might carry a secret.
            throw invalid();
        }
    }

    private static IllegalArgumentException invalid() { return new IllegalArgumentException("Invalid model profile"); }

    public boolean enabled() { return enabled; }
    public Protocol protocol() { return protocol; }
    public Auth auth() { return auth; }
    public URI endpoint() { return endpoint; }
    public String baseUrl() { return base.toASCIIString(); }
    public String authority() { return base.getHost() + (base.getPort() >= 0 ? ":" + base.getPort() : ""); }
    public String model() { return model; }
    public boolean legacyChatTokens() { return legacyChatTokens; }

    public LlmProfile withEnabled(boolean value) {
        return enabled == value ? this : new LlmProfile(value, protocol, baseUrl(), model, auth, legacyChatTokens);
    }

    boolean sameBinding(LlmProfile other) {
        return other != null && protocol == other.protocol && auth == other.auth && base.equals(other.base)
                && model.equals(other.model) && legacyChatTokens == other.legacyChatTokens;
    }
}
