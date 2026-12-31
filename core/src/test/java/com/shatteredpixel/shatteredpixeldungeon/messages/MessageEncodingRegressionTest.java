package com.shatteredpixel.shatteredpixeldungeon.messages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightPotionPressure;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryJournal;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.DictionaryPane;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.WndDictionaryIndex;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.DungeonDoctorAnswerRegistry;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.DungeonDoctorQuiz;
import com.shatteredpixel.shatteredpixeldungeon.custom.quiz.QuizQuestion;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.StrengthSetting;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrecognitiveEye;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.ShadowCavalryLance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.HolyCavalryLance;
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
        com.badlogic.gdx.utils.GdxNativesLoader.load();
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

    @Test public void dungeonDoctorLoadsEveryExplanationByQuestionId() {
        List<QuizQuestion> questions = DungeonDoctorQuiz.questions();
        assertEquals(200, questions.size());
        for (QuizQuestion question : questions) {
            String id = question.id();
            assertTrue(id, Messages.canget(DungeonDoctorAnswerRegistry.class, id));
            assertFalse(id, question.explanation().trim().isEmpty());
            assertEquals(id, Messages.get(DungeonDoctorAnswerRegistry.class, id), question.explanation());
            assertEquals(id, DungeonDoctorAnswerRegistry.answers().get(id).correctIndex(), question.correctIndex());
        }
    }

    @Test public void dictionaryLabelsAndToolValuesResolveThroughTheGameLoader() {
        assertEquals("全部类", WndDictionaryIndex.categoryLabel(null));
        for (DictionaryJournal category : DictionaryJournal.values()) {
            assertTrue(category.name(), Messages.canget(DictionaryPane.class, "category_" + category.name()));
            assertEquals(Messages.get(DictionaryPane.class, "category_" + category.name()),
                    WndDictionaryIndex.categoryLabel(category));
        }
        for (String section : new String[]{"all", "tower", "boss", "missile", "melee", "enchant", "quest", "info"}) {
            assertTrue(section, Messages.canget(DictionaryPane.class, "section_" + section));
        }
        assertEquals("共有23条资料内容", Messages.get(DictionaryPane.class, "count", 23));
        assertEquals("力量: 12，等级: 8", Messages.get(StrengthSetting.class, "summary", 12, 8));
    }

    @Test public void bossEffectsAndSublimationUseLocalizedNames() {
        HungerKnightPotionPressure pressure = new HungerKnightPotionPressure();
        assertEquals("恐药异症", pressure.name());
        assertTrue(pressure.desc().endsWith("回合。"));
        assertFalse(pressure.desc().contains("%s"));
        ScrollOfSublimation scroll = new ScrollOfSublimation();
        assertEquals(Messages.get("actors.mobs.goo.name"), scroll.getBoss("GOO"));
        assertEquals(Messages.get("actors.mobs.warriorboss.name"), scroll.getBoss("WARRIOR"));
        assertEquals(Messages.get("actors.mobs.yogdzewa.name"), scroll.getBoss("YOG"));
    }

    @Test public void resourceNewlinesAndFormatPlaceholdersRemainUsable() {
        assertTrue(Messages.get("ui.customnotebutton.desc").contains("\n\n"));
        assertEquals("为_第%d层_的记录写上标题：", Messages.get("ui.customnotebutton.new_floor_title"));
        assertEquals("为_第5层_的记录写上标题：", Messages.get("ui.customnotebutton.new_floor_title", 5));
    }

    @Test public void lanceAbilityTextShowsTypicalOrActualValuesWithoutLeakingUpgrades() {
        ShadowCavalryLance shadow = new ShadowCavalryLance();
        HolyCavalryLance holy = new HolyCavalryLance();
        shadow.level(5);
        holy.level(3);
        assertTrue(shadow.abilityInfo().contains("一般可直接刺中额外_2格_"));
        assertTrue(holy.abilityInfo().contains("并一般给予_2回合体力充沛_"));
        shadow.levelKnown = shadow.cursedKnown = true;
        holy.levelKnown = holy.cursedKnown = true;
        assertTrue(shadow.abilityInfo().contains("可直接刺中额外_3格_"));
        assertTrue(holy.abilityInfo().contains("并给予_5回合体力充沛_"));
    }

    @Test public void catalyticReagentDescriptionsFormatPercentagesInChinese() {
        String prefix = "items.trinkets.catalyticreagent.";
        assertEquals("催化试剂", Messages.get(prefix + "name"));
        assertTrue(Messages.get(prefix + "typical_stats_desc", (Object) "12.5").contains("_12.5%_"));
        String identified = Messages.get(prefix + "stats_desc", (Object) "25");
        assertTrue(identified.contains("_25%_"));
        assertTrue(identified.contains("\n\n"));
        assertEquals("催化试剂", Messages.get("custom.dict.dict.trinket_catalytic_reagent"));
    }

    @Test public void towerHintsResolveForTheStatueItsFollowersAndTheSwarmRange() {
        for (String mob : new String[]{"meditationboss", "enticedgnolltrickster", "enticedripperdemon", "enticedspinner"}) {
            assertEquals("你可在高塔中随机遭遇该敌人。", Messages.get("actors.mobs.tboss." + mob + ".discover_hint"));
        }
        assertEquals("集群号召", Messages.get("actors.buffs.swarminteltracker.name"));
        assertTrue(Messages.get("actors.buffs.swarminteltracker.desc", 8).endsWith("当前最大吸引距离：8格"));
    }

    @Test public void precognitiveEyeWornDescriptionFormatsChargeAndStacks() {
        String worn = Messages.get(PrecognitiveEye.class, "desc_worn", 6,
                PrecognitiveEye.naturalChargePerTurn(5));
        assertTrue(worn.contains("20%"));
        assertTrue(worn.endsWith("_6层_。"));
        assertEquals(0.65f, PrecognitiveEye.naturalChargePerTurn(5), 0.0001f);
        assertTrue(Messages.get("custom.dict.dict.artifact_eye_d").contains("_0.4+实际等级*0.05_"));
    }

    private static List<Path> messageFiles() throws Exception {
        try (Stream<Path> files = Files.walk(ROOT)) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".properties"))
                    .sorted().collect(Collectors.toList());
        }
    }
}
