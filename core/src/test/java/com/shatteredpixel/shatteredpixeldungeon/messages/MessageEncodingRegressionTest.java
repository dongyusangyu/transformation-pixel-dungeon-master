package com.shatteredpixel.shatteredpixeldungeon.messages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.watabou.utils.GameSettings;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.lang.reflect.Proxy;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.*;

public class MessageEncodingRegressionTest {
    private static final Path ROOT = Paths.get("src/main/assets/messages");
    private static final Pattern UNICODE_ESCAPE = Pattern.compile(
            Pattern.quote(Character.toString((char) 92) + "u") + "[0-9a-fA-F]{4}");
    private static Languages previousLanguage;
    private static com.badlogic.gdx.Files previousFiles;

    @BeforeClass public static void resources() {
        previousFiles = Gdx.files;
        Gdx.files = (com.badlogic.gdx.Files) Proxy.newProxyInstance(
                com.badlogic.gdx.Files.class.getClassLoader(), new Class[]{com.badlogic.gdx.Files.class},
                (proxy, method, args) -> args != null && args.length > 0 && args[0] instanceof String
                        ? new FileHandle(Paths.get("src/main/assets", (String) args[0]).toFile()) : null);
        Preferences preferences = (Preferences) Proxy.newProxyInstance(
                Preferences.class.getClassLoader(), new Class[]{Preferences.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("contains")) return false;
                    if (method.getName().startsWith("get") && args != null && args.length > 1) {
                        return args[1];
                    }
                    return null;
                });
        GameSettings.set(preferences);
        previousLanguage = Messages.lang();
        Messages.setup(Languages.CHI_SMPL);
    }

    @AfterClass public static void restoreLanguage() {
        Messages.setup(previousLanguage);
        Gdx.files = previousFiles;
        GameSettings.set(null);
    }

    @Test public void allMessageFilesAreStrictUtf8() throws Exception {
        for (Path path : messageFiles()) {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(path)));
        }
    }

    @Test public void messageFilesNeverStoreUnicodeEscapedText() throws Exception {
        List<String> escapedFiles = new ArrayList<>();
        for (Path path : messageFiles()) {
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            if (UNICODE_ESCAPE.matcher(text).find()) escapedFiles.add(ROOT.relativize(path).toString());
        }
        assertTrue("Use literal UTF-8 text instead of Unicode escapes: " + escapedFiles,
                escapedFiles.isEmpty());
    }

    @Test public void chineseBundlesStillLoadThroughTheGameMessageLoader() {
        assertEquals("奥术炸弹", Messages.get("custom.dict.dict.bomb_arcane"));
        assertEquals("添加自定义备注", Messages.get("ui.customnotebutton.title"));
    }

    @Test public void resourceNewlinesAndFormatPlaceholdersRemainUsable() {
        assertTrue(Messages.get("ui.customnotebutton.desc").contains("\n\n"));
        assertEquals("为_第%d层_的记录写上标题：", Messages.get("ui.customnotebutton.new_floor_title"));
        assertEquals("为_第5层_的记录写上标题：", Messages.get("ui.customnotebutton.new_floor_title", 5));
    }

    private static List<Path> messageFiles() throws Exception {
        try (Stream<Path> files = Files.walk(ROOT)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".properties"))
                    .sorted().collect(Collectors.toList());
        }
    }
}
