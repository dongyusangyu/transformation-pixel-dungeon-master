package com.shatteredpixel.shatteredpixeldungeon.messages;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss.TowerPlagueAndIllusionRegressionTest;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.nio.ByteBuffer;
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

    @BeforeClass public static void resources() {
        TowerPlagueAndIllusionRegressionTest.initializeHeadlessGameResources();
        previousLanguage = Messages.lang();
        Messages.setup(Languages.CHI_SMPL);
    }

    @AfterClass public static void restoreLanguage() {
        Messages.setup(previousLanguage);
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
