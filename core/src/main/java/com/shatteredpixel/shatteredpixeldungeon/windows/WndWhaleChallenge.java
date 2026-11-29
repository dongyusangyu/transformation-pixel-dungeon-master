package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Dongyusangyu;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleBattleSettings;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeSession.Mode;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleOpeningNarration;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmNetworkSettings;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile.Auth;
import com.shatteredpixel.shatteredpixeldungeon.services.llm.LlmProfile.Protocol;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.TextInput;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/** The battle order and its private draft live only as long as this modal. */
public final class WndWhaleChallenge extends Window implements AgentMinQuestOptions {
    private static final String[] PROTOCOL_NAMES = {"OpenAI Chat", "OpenAI Responses", "Claude Messages", "Gemini"};
    private static final int ROW = 17;

    private final WhaleChallengeRun.Admission admission;
    private final ScrollPane pane;
    private final CheckBox action, yell;
    private final RedButton start, modeButton, protocolButton, authButton, baseButton, modelButton,
            keyButton, cardButton;
    private final IconButton close;
    private final List<FormRow> rows = new ArrayList<>();
    private boolean closed;

    private Mode actionMode;
    private Protocol protocol = Protocol.CHAT_COMPLETIONS;
    private Auth auth = Auth.DEFAULT;
    // Non-secret first-use draft only; an existing saved binding always replaces these defaults.
    private String base = "https://api.deepseek.com/v1", model = "deepseek-flash",
            card = WhaleBattleSettings.cardOverride();
    private final boolean legacyChatTokens;
    private char[] draftKey;
    private WhaleOpeningNarration opening;
    private WndOptions openingWait;

    public WndWhaleChallenge(Dongyusangyu npc) { this(WhaleChallengeRun.offerFromNpc(npc)); }

    public static boolean openFromDebugScroll() {
        if (!(Game.scene() instanceof GameScene)) return false;
        for (Gizmo element : Game.scene().members) {
            if (element instanceof WndWhaleChallenge && element.exists) return true;
        }
        WhaleChallengeRun.Admission admission = WhaleChallengeRun.offerFromDebugScroll();
        if (admission == null) return false;
        GameScene.show(new WndWhaleChallenge(admission)); // Scroll text is submitted on the render thread.
        return true;
    }

    private WndWhaleChallenge(WhaleChallengeRun.Admission admission) {
        this.admission = admission;
        LlmProfile profile = LlmNetworkSettings.profile();
        legacyChatTokens = profile != null && profile.legacyChatTokens();
        if (profile != null) {
            protocol = profile.protocol();
            auth = profile.auth();
            base = profile.baseUrl();
            model = profile.model();
        }
        Mode saved = WhaleBattleSettings.mode();
        actionMode = saved == Mode.DIRECT ? Mode.DIRECT : Mode.TACTICAL;

        int width = Math.min(144, PixelScene.uiCamera.width - 12);
        RenderedTextBlock title = PixelScene.renderTextBlock(msg("title"), 8);
        title.maxWidth(width - ROW - 3);
        title.hardlight(TITLE_COLOR);
        title.setPos(1, 2);
        add(title);
        close = new IconButton(Icons.CLOSE.get()) {
            @Override protected void onClick() { hide(); }
            @Override protected String hoverText() { return msg("cancel"); }
        };
        close.agentMinControlId("whale.confirm.cancel");
        close.setRect(width - ROW, 0, ROW, ROW);
        add(close);

        Component content = new Component();
        int rowWidth = width - 4;
        RenderedTextBlock intro = PixelScene.renderTextBlock(msg("intro"), 6);
        intro.maxWidth(rowWidth);
        intro.setPos(1, 1);
        content.add(intro);
        float y = intro.bottom() + 3;
        action = checkBox(content, rowWidth, y, "ai_action", "whale.config.ai_action", saved != Mode.LOCAL);
        yell = checkBox(content, rowWidth, y += ROW, "ai_yell", "whale.config.ai_yell", WhaleBattleSettings.yellEnabled());
        modeButton = row(content, rowWidth, y += ROW, "", this::chooseActionMode);
        protocolButton = row(content, rowWidth, y += ROW, "", this::chooseProtocol);
        baseButton = row(content, rowWidth, y += ROW, "", () -> editProfile("base", base, 384, v -> base = v));
        modelButton = row(content, rowWidth, y += ROW, "", () -> editProfile("model", model, 160, v -> model = v));
        authButton = row(content, rowWidth, y += ROW, "", this::chooseAuth);
        keyButton = row(content, rowWidth, y += ROW, "", this::editKey);
        cardButton = row(content, rowWidth, y += ROW, "", this::editCard);
        row(content, rowWidth, y += ROW, msg("card_reset"), () -> { card = ""; refresh(); });

        int paneTop = Math.max(ROW, (int) Math.ceil(title.bottom())) + 2;
        int contentHeight = (int) Math.ceil(y + ROW);
        int paneHeight = Math.min(contentHeight, Math.max(20, PixelScene.uiCamera.height - paneTop - ROW - 17));
        resize(width, paneTop + paneHeight + ROW + 3);
        content.setSize(rowWidth, contentHeight);
        pane = new ScrollPane(content) {
            @Override public void onClick(float x, float y) {
                for (FormRow row : rows) {
                    if (row.button.isActive() && row.button.inside(x, y)) {
                        row.click.run();
                        return;
                    }
                }
            }
        };
        add(pane);
        pane.setRect(0, paneTop, width, paneHeight);

        start = new RedButton(msg("enter")) { @Override protected void onClick() { start(); } };
        start.agentMinControlId("whale.confirm.enter");
        start.setRect(0, pane.bottom() + 2, width, ROW);
        start.enable(admission != null);
        add(start);
        refresh();
    }

    private static final class FormRow {
        final Button button;
        final Runnable click;
        FormRow(Button button, Runnable click) { this.button = button; this.click = click; }
    }

    private void addRow(Component owner, int width, float y, Button button, Runnable click) {
        owner.add(button);
        button.setRect(0, y, width, ROW - 1);
        rows.add(new FormRow(button, click));
    }

    private CheckBox checkBox(Component owner, int width, float y, String label, String id, boolean selected) {
        CheckBox box = new CheckBox(msg(label)) {
            @Override protected void onClick() { super.onClick(); refresh(); }
        };
        box.agentMinControlId(id);
        box.checked(selected);
        addRow(owner, width, y, box, box::agentMinActivate);
        return box;
    }

    private RedButton row(Component owner, int width, float y, String label, Runnable click) {
        RedButton button = new RedButton(label) { @Override protected void onClick() { click.run(); } };
        addRow(owner, width, y, button, click);
        return button;
    }

    @Override public boolean inheritsPreviousOffset() { return false; }

    @Override public Button[] agentMinCliOptionButtons() { return new Button[]{start, close, action, yell}; }
    @Override public ScrollPane agentMinCliQuestScrollPane() { return pane; }
    @Override public boolean agentMinCliQuestOptionCurrent(Button button) {
        if (closed || opening != null) return false;
        if (button == close) return true;
        if (admission == null || !admission.current()) return false;
        return button == start || ((button == action || button == yell) && pane.agentMinCliFullyShows(button));
    }

    private void refresh() {
        modeButton.text(msg(actionMode == Mode.DIRECT ? "direct" : "tactical"));
        modeButton.enable(action.checked());
        protocolButton.text(PROTOCOL_NAMES[protocol.ordinal()]);
        LlmProfile profile = profileDraft();
        baseButton.text(profile == null ? network("base") : preview(network("base"), profile.authority()));
        modelButton.text(preview(network("model"), model));
        authButton.text(network(auth == Auth.ANONYMOUS ? "auth_anonymous" : auth == Auth.CLAUDE_X_API_KEY ? "auth_x" : "auth_default"));
        keyButton.enable(auth != Auth.ANONYMOUS);
        String keyLabel = "key";
        if (auth == Auth.ANONYMOUS) keyLabel = "key_anonymous";
        else if (draftKey != null) keyLabel = "key_draft";
        else if (LlmNetworkSettings.hasKey(profile)) {
            keyLabel = LlmNetworkSettings.keyRemembered(profile) ? "key_set" : "key_session";
        }
        keyButton.text(msg(keyLabel));
        cardButton.text(msg(card.isEmpty() ? "card_edit" : "card_custom"));
    }

    private static String preview(String label, String value) {
        if (value.isEmpty()) return label;
        return label + ": " + (value.length() > 17 ? value.substring(0, 17) + "…" : value);
    }

    private void chooseActionMode() {
        WndOptions options = new WndOptions(msg("ai_action"), msg("action_help"), msg("tactical"), msg("direct")) {
            @Override protected void onSelect(int index) {
                actionMode = index == 0 ? Mode.TACTICAL : Mode.DIRECT;
                refresh();
            }
        };
        options.optionControlId(0, "whale.mode.tactical");
        options.optionControlId(1, "whale.mode.direct");
        show(options);
    }

    private void chooseProtocol() {
        show(new WndOptions(network("protocol"), "", PROTOCOL_NAMES) {
            @Override protected void onSelect(int index) {
                Protocol next = Protocol.values()[index];
                if (next == protocol) return;
                changeProfile(() -> {
                    protocol = next;
                    if (auth == Auth.CLAUDE_X_API_KEY) auth = Auth.DEFAULT;
                });
            }
        });
    }

    private void chooseAuth() {
        String[] options = protocol == Protocol.CLAUDE_MESSAGES
                ? new String[]{network("auth_default"), network("auth_anonymous"), network("auth_x")}
                : new String[]{network("auth_default"), network("auth_anonymous")};
        show(new WndOptions(network("auth"), protocol == Protocol.CLAUDE_MESSAGES ? network("claude_note") : "", options) {
            @Override protected void onSelect(int index) {
                Auth next = Auth.values()[index];
                if (next == auth) return;
                changeProfile(() -> auth = next);
            }
        });
    }

    private void editProfile(String label, String value, int maxLength, Consumer<String> apply) {
        show(new WndTextInput(network(label), network(label + "_help"), value, maxLength, false,
                network("confirm"), msg("cancel")) {
            @Override public void onBackPressed() { hide(); }
            @Override public void onSelect(boolean positive, String text) {
                if (!positive || closed || value.equals(text)) return;
                changeProfile(() -> apply.accept(text));
            }
        });
    }

    private LlmProfile profileDraft() {
        try {
            return new LlmProfile(false, protocol, base, model, auth,
                    protocol == Protocol.CHAT_COMPLETIONS && legacyChatTokens);
        } catch (IllegalArgumentException invalid) { return null; }
    }

    private void changeProfile(Runnable change) {
        boolean hadBinding = draftKey != null && profileDraft() != null;
        change.run();
        // Keep a key entered on an incomplete form, but never reuse a bound draft for a changed profile.
        if (hadBinding || auth == Auth.ANONYMOUS) eraseDraftKey();
        refresh();
    }

    private void editCard() {
        String initial = card.isEmpty() ? WhaleBattleSettings.defaultCard() : card;
        show(new WndTextInput(msg("card_title"), msg("card_help"), initial, WhaleBattleSettings.CARD_BYTES, true,
                network("confirm"), msg("cancel")) {
            @Override public void onBackPressed() { hide(); }
            @Override public void onSelect(boolean positive, String text) {
                if (!positive || closed) return;
                card = WhaleBattleSettings.defaultCard().equals(text) ? "" : text.trim();
                refresh();
                if (!WhaleBattleSettings.validCard(card)) notice("card_invalid");
            }
        });
    }

    private void editKey() {
        LlmProfile draft = profileDraft();
        if (auth != Auth.ANONYMOUS) show(new SecretInput(draft == null ? null : draft.authority()));
    }

    private void eraseDraftKey() {
        if (draftKey != null) Arrays.fill(draftKey, '\0');
        draftKey = null;
    }

    private final class SecretInput extends Window {
        private final TextInput field;

        SecretInput(String authority) {
            int width = Math.min(120, PixelScene.uiCamera.width - 12);
            offset(0, -45);
            String detail = authority == null ? msg("key_help_pending") : msg("key_help", authority);
            RenderedTextBlock help = PixelScene.renderTextBlock(detail, 6);
            help.maxWidth(width);
            help.setPos(0, 1);
            add(help);
            float y = help.bottom() + 2;
            field = new TextInput(Chrome.get(Chrome.Type.TOAST_WHITE), false, (int) (9 * PixelScene.uiCamera.zoom), true) {
                @Override public void enterPressed() { submit(); }
            };
            field.setMaxLength(512);
            add(field);
            float buttonWidth = (width - 2) / 3f;
            RedButton paste = new RedButton(network("paste")) {
                @Override protected void onPointerDown() { super.onPointerDown(); PointerEvent.clearKeyboardThisPress = false; }
                @Override protected void onPointerUp() { super.onPointerUp(); PointerEvent.clearKeyboardThisPress = false; }
                @Override protected void onClick() { field.pasteFromClipboard(); }
            };
            RedButton apply = new RedButton(network("confirm")) { @Override protected void onClick() { submit(); } };
            RedButton cancel = new RedButton(msg("cancel")) { @Override protected void onClick() { hide(); } };
            paste.setRect(0, y + ROW, buttonWidth, ROW);
            apply.setRect(paste.right() + 1, y + ROW, buttonWidth, ROW);
            cancel.setRect(apply.right() + 1, y + ROW, buttonWidth, ROW);
            add(paste);
            add(apply);
            add(cancel);
            resize(width, (int) Math.ceil(cancel.bottom()));
            field.setRect(0, y, width, ROW - 1);
            PointerEvent.clearKeyboardThisPress = false;
        }

        private void submit() {
            String text = field.getText();
            if (text.isEmpty() || !field.canDisplayText(text)) { notice("key_invalid"); return; }
            if (!closed) {
                eraseDraftKey();
                draftKey = text.toCharArray();
                refresh();
            }
            hide();
        }

        @Override public void onSafeInsetsChanged() {
            super.onSafeInsetsChanged();
            if (field != null) field.setRect(field.left(), field.top(), field.width(), field.height());
        }
    }

    private void start() {
        if (closed || parent == null || opening != null) return;
        if (admission == null || !admission.current()) { stale(); return; }
        Mode mode = action.checked() ? actionMode : Mode.LOCAL;
        if (mode == Mode.DIRECT) {
            WndOptions consent = new WndOptions(msg("direct_title"), msg("direct_start_help"),
                    msg("enter"), msg("back")) {
                @Override protected void onSelect(int index) { if (index == 0) enter(); }
            };
            consent.optionControlId(0, "whale.direct.confirm_wait");
            consent.optionControlId(1, "whale.direct.cancel_wait");
            show(consent);
        } else {
            enter();
        }
    }

    private void enter() {
        if (closed || parent == null || opening != null) return;
        if (admission == null || !admission.current()) { stale(); return; }
        if (!WhaleBattleSettings.validCard(card)) { notice("card_invalid"); return; }
        Mode mode = action.checked() ? actionMode : Mode.LOCAL;
        boolean withYell = yell.checked();
        boolean online = WhaleOpeningNarration.requested(mode, withYell);
        LlmProfile profile = profileDraft();
        if (online && profile == null) { notice("network_invalid"); return; }
        if (online && profile.auth() != Auth.ANONYMOUS && draftKey == null && !LlmNetworkSettings.hasKey(profile)) {
            notice("key_missing");
            return;
        }
        Runnable savePreferences = () -> {
            if (profile != null) {
                LlmNetworkSettings.saveDraft(profile);
                if (draftKey != null) LlmNetworkSettings.replaceKey(profile, draftKey);
            }
            WhaleBattleSettings.save(mode, withYell, card);
            LlmNetworkSettings.setEnabled(online);
        };
        try {
            if (online) {
                // Confirmation already happened; only this validated, saved binding may send the opener.
                savePreferences.run();
                eraseDraftKey();
                beginOpening(mode, withYell);
            } else commitBattle(mode, withYell, savePreferences, null);
        } catch (RuntimeException rejected) {
            // Do not include exception text: a malformed or rejected draft may contain private data.
            notice("preferences_failed");
        }
    }

    private void beginOpening(Mode mode, boolean withYell) {
        WhaleOpeningNarration attempt = opening = new WhaleOpeningNarration();
        openingWait = new WndOptions(msg("opening_title"), msg("opening_wait"), msg("opening_skip")) {
            { optionControlId(0, "whale.opening.skip"); }
            @Override protected void onSelect(int index) { attempt.skip(); }
            @Override public void onBackPressed() { attempt.skip(); }
        };
        show(openingWait);
        attempt.start(WhaleBattleSettings.card(),
                () -> !closed && parent != null && opening == attempt && !Game.switchingScene(), result -> {
                    if (openingWait.parent != null) openingWait.hide();
                    openingWait = null;
                    opening = null;
                    // Recheck the same merchant/source before opening the transition after the async wait.
                    commitBattle(mode, withYell, () -> {}, result);
                });
    }

    private void commitBattle(Mode mode, boolean withYell, Runnable savePreferences, WhaleOpeningNarration.Result result) {
        if (!admission.confirm(mode, withYell, savePreferences, result)) { stale(); return; }
        hide();
    }

    @Override public void update() {
        super.update();
        if (opening != null) opening.poll();
    }

    @Override public void destroy() {
        closed = true;
        if (opening != null) opening.close();
        eraseDraftKey();
        super.destroy();
    }

    private void stale() { hide(); GLog.w(msg("unavailable")); }
    private static void show(Window window) { Game.scene().addToFront(window); }
    private static void notice(String key) { show(new WndMessage(msg(key))); }
    private static String msg(String key, Object... args) { return Messages.get(WndWhaleChallenge.class, key, args); }
    private static String network(String key) { return Messages.get(WndWhaleNetwork.class, key); }
}
