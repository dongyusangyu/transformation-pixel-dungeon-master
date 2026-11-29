package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile.Auth;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile.Protocol;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmTransport;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextInput;
import com.watabou.noosa.ui.Component;

import java.util.Arrays;
import java.util.function.Consumer;

/** Device network drafts are separate from session mode selection and from saving the game. */
public final class WndWhaleNetwork extends Window {
    private static final String[] PROTOCOL_NAMES = {"OpenAI Chat", "OpenAI Responses", "Claude Messages", "Gemini"};
    private static final int ROW = 17;
    private Protocol protocol = Protocol.CHAT_COMPLETIONS;
    private Auth auth = Auth.DEFAULT;
    private String base = "", model = "";
    private boolean legacy, closed;
    private RedButton protocolButton, authButton, legacyButton, enableButton, keyButton;
    private LlmTransport.Request test;

    public WndWhaleNetwork() {
        LlmProfile saved = LlmNetworkSettings.profile();
        if (saved != null) {
            protocol = saved.protocol(); auth = saved.auth(); base = saved.baseUrl();
            model = saved.model(); legacy = saved.legacyChatTokens();
        }
        int width = Math.min(148, Math.max(100, PixelScene.uiCamera.width - 18));
        Component content = new Component();
        RenderedTextBlock title = PixelScene.renderTextBlock(msg("title"), 9);
        title.hardlight(TITLE_COLOR);
        title.setPos((width - title.width()) / 2f, 1);
        content.add(title);
        RenderedTextBlock info = PixelScene.renderTextBlock(msg("info"), 6);
        info.maxWidth(width - 5);
        info.setPos(1, title.bottom() + 2);
        content.add(info);
        float y = info.bottom() + 2;
        protocolButton = addRow(content, width, y, this::selectProtocol);
        addRow(content, width, y += ROW, msg("base"), () -> edit("base", base, 384, value -> base = value));
        addRow(content, width, y += ROW, msg("model"), () -> edit("model", model, 160, value -> model = value));
        authButton = addRow(content, width, y += ROW, this::selectAuth);
        legacyButton = addRow(content, width, y += ROW, () -> { legacy = !legacy; refresh(); });
        addRow(content, width, y += ROW, msg("save"), this::save);
        keyButton = addRow(content, width, y += ROW, this::editKey);
        addRow(content, width, y += ROW, msg("clear_key"), () -> { LlmNetworkSettings.clearKey(); refresh(); });
        enableButton = addRow(content, width, y += ROW, this::toggleEnabled);
        addRow(content, width, y += ROW, msg("test"), this::testConnection);
        addRow(content, width, y += ROW, msg("close"), this::hide);
        int contentHeight = (int) Math.ceil(y + ROW);
        int displayHeight = Math.min(contentHeight, Math.max(55, PixelScene.uiCamera.height - 28));
        resize(width, displayHeight);
        content.setSize(width, contentHeight);
        ScrollPane scroll = new ScrollPane(content);
        add(scroll);
        scroll.setRect(0, 0, width, displayHeight);
        refresh();
    }

    private RedButton addRow(Component content, int width, float y, Runnable click) {
        return addRow(content, width, y, "", click);
    }

    private RedButton addRow(Component content, int width, float y, String label, Runnable click) {
        RedButton button = new RedButton(label) { @Override protected void onClick() { click.run(); } };
        content.add(button);
        button.setRect(0, y, width - 4, ROW - 1);
        return button;
    }

    private void refresh() {
        LlmProfile saved = LlmNetworkSettings.profile();
        protocolButton.text(PROTOCOL_NAMES[protocol.ordinal()]);
        authButton.text(msg(auth == Auth.ANONYMOUS ? "auth_anonymous" : auth == Auth.CLAUDE_X_API_KEY ? "auth_x" : "auth_default"));
        legacyButton.enable(protocol == Protocol.CHAT_COMPLETIONS);
        legacyButton.text(msg(legacy ? "legacy_tokens" : "modern_tokens"));
        enableButton.text(msg(saved != null && saved.enabled() ? "disable" : "enable"));
        keyButton.text(msg(LlmNetworkSettings.hasKey(draft()) ? "key_set" : "key"));
    }

    private void selectProtocol() {
        show(new WndOptions(msg("protocol"), "", PROTOCOL_NAMES) {
            @Override protected void onSelect(int index) {
                protocol = Protocol.values()[index];
                legacy = false;
                if (auth == Auth.CLAUDE_X_API_KEY && protocol != Protocol.CLAUDE_MESSAGES) auth = Auth.DEFAULT;
                refresh();
            }
        });
    }

    private void selectAuth() {
        String[] options = protocol == Protocol.CLAUDE_MESSAGES
                ? new String[]{msg("auth_default"), msg("auth_anonymous"), msg("auth_x")}
                : new String[]{msg("auth_default"), msg("auth_anonymous")};
        show(new WndOptions(msg("auth"), protocol == Protocol.CLAUDE_MESSAGES ? msg("claude_note") : "", options) {
            @Override protected void onSelect(int index) { auth = Auth.values()[index]; refresh(); }
        });
    }

    private void edit(String label, String current, int max, Consumer<String> accept) {
        show(new WndTextInput(msg(label), msg(label + "_help"), current, max, false, msg("confirm"), msg("cancel")) {
            @Override public void onSelect(boolean positive, String text) {
                if (positive) { accept.accept(text); refresh(); }
            }
        });
    }

    private LlmProfile draft() {
        try { return new LlmProfile(false, protocol, base, model, auth, legacy); }
        catch (IllegalArgumentException ex) { return null; }
    }

    private LlmProfile currentDraftAlreadySaved() {
        LlmProfile proposed = draft();
        if (proposed == null || !LlmNetworkSettings.matches(proposed)) {
            notice("save_first");
            return null;
        }
        return LlmNetworkSettings.profile();
    }

    private void save() {
        LlmProfile proposed = draft();
        if (proposed == null) { notice("invalid"); return; }
        LlmNetworkSettings.saveDraft(proposed);
        refresh();
        notice("saved");
    }

    private void editKey() {
        LlmProfile confirmed = currentDraftAlreadySaved();
        if (confirmed == null) return;
        if (confirmed.auth() == Auth.ANONYMOUS) { notice("anonymous_note"); return; }
        show(new SecretInput(confirmed, this::refresh));
    }

    private void toggleEnabled() {
        LlmProfile current = LlmNetworkSettings.profile();
        if (current != null && current.enabled()) {
            LlmNetworkSettings.setEnabled(false);
            refresh();
            return;
        }
        LlmProfile confirmed = currentDraftAlreadySaved();
        if (confirmed == null || !hasAuth(confirmed)) return;
        confirm(msg("enable_confirm", confirmed.authority()), () -> {
            if (LlmNetworkSettings.matches(confirmed)) LlmNetworkSettings.setEnabled(true);
            refresh();
        });
    }

    private boolean hasAuth(LlmProfile profile) {
        if (profile.auth() == Auth.ANONYMOUS || LlmNetworkSettings.hasKey(profile)) return true;
        notice("missing_key");
        return false;
    }

    private void testConnection() {
        if (Dungeon.level instanceof WhaleArenaLevel || test != null) { notice("test_busy"); return; }
        LlmProfile confirmed = currentDraftAlreadySaved();
        if (confirmed == null || !hasAuth(confirmed)) return;
        confirm(msg("test_confirm", confirmed.authority()), () -> {
            if (test != null || !LlmNetworkSettings.matches(confirmed) || Dungeon.level instanceof WhaleArenaLevel) return;
            long revision = LlmNetworkSettings.revision();
            test = LlmNetworkSettings.testConnection(revision, confirmed,
                    reply -> Game.runOnRenderThread(() -> {
                        test = null;
                        if (closed || revision != LlmNetworkSettings.revision()) return;
                        switch (reply.kind()) {
                            case OK: notice("A".equals(reply.visibleText()) ? "test_ok" : "test_invalid"); break;
                            case AUTH: notice("test_auth"); break;
                            case CONFIGURATION: notice("test_config"); break;
                            case RATE_LIMIT: notice("test_rate"); break;
                            case INVALID_RESPONSE: notice("test_invalid"); break;
                            case CANCELLED: break;
                            default: notice("test_unavailable"); break;
                        }
                    }));
            if (test == null) notice("test_unavailable");
        });
    }

    private void confirm(String detail, Runnable onConfirm) {
        show(new WndOptions(msg("title"), detail, msg("confirm"), msg("cancel")) {
            @Override protected void onSelect(int index) { if (index == 0) onConfirm.run(); }
        });
    }

    @Override public void destroy() {
        closed = true;
        if (test != null) test.cancel();
        super.destroy();
    }

    private static void show(Window window) { ShatteredPixelDungeon.scene().addToFront(window); }
    private static void notice(String key) { show(new WndMessage(msg(key))); }
    private static String msg(String key, Object... args) { return Messages.get(WndWhaleNetwork.class, key, args); }

    /** Unlike normal game text windows, this has no CLI exposure, copy path, or prefilled contents. */
    private static final class SecretInput extends Window {
        private final TextInput field;

        SecretInput(LlmProfile owner, Runnable saved) {
            final int width = 120;
            offset(0, -45);
            RenderedTextBlock help = PixelScene.renderTextBlock(msg("key_help", owner.authority()), 6);
            help.maxWidth(width);
            help.setPos(0, 1);
            add(help);
            float top = help.bottom() + 2;
            Runnable submit = () -> submit(owner, saved);
            field = new TextInput(Chrome.get(Chrome.Type.TOAST_WHITE), false, (int) (9 * PixelScene.uiCamera.zoom), true) {
                @Override public void enterPressed() { submit.run(); }
            };
            field.setMaxLength(512);
            add(field);
            RedButton paste = new RedButton(msg("paste")) { @Override protected void onClick() { field.pasteFromClipboard(); } };
            RedButton apply = new RedButton(msg("confirm")) { @Override protected void onClick() { submit.run(); } };
            add(paste); add(apply);
            paste.setRect(0, top + 18, 59, 16);
            apply.setRect(61, top + 18, 59, 16);
            resize(width, (int) apply.bottom() + 1);
            field.setRect(0, top, width, 16);
            com.watabou.input.PointerEvent.clearKeyboardThisPress = false;
        }

        private void submit(LlmProfile owner, Runnable onSaved) {
            char[] key = field.getText().toCharArray();
            try {
                LlmNetworkSettings.replaceKey(owner, key);
                hide();
                onSaved.run();
            } catch (IllegalArgumentException ex) {
                field.setText("");
                notice("invalid_key");
            } finally { Arrays.fill(key, '\0'); }
        }
    }
}
