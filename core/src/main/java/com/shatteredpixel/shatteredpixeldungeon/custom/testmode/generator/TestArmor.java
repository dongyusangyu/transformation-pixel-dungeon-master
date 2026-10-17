package com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.LeatherArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.SlimeArmor;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.OptionSlider;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class TestArmor extends TestGenerator {
    {
        image = ItemSpriteSheet.ARMOR_HOLDER;
    }

    private int armorId = 0;
    private boolean cursed = false;
    private int levelToGen = 0;
    private int enchant_id = 0;
    private int enchant_rarity = 0;

    @Override
    public ArrayList<String> actions(Hero hero) {
        return super.actions(hero);
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_GIVE)) {
            GameScene.show(new SettingsWindow());
        }
    }

    private void createArmor() {
        Class<? extends Armor>[] types = armorTypes();
        armorId = clampArmorSelection(armorId, types.length);
        Armor armor = Reflection.newInstance(types[armorId]);
        if (Challenges.isItemBlocked(armor)) {
            return;
        }
        armor = modifyArmor(armor);
        armor.identify();
        if (armor.collect()) {
            GLog.i(Messages.get(this, "collect_success", armor.name()));
        } else {
            armor.doDrop(curUser);
        }
    }

    private Armor modifyArmor(Armor armor) {
        if (levelToGen >= 0) armor.level(levelToGen);
        armor.cursed = cursed;
        Class<? extends Armor.Glyph> glyph = generateEnchant(enchant_rarity, enchant_id);
        if (glyph == null) {
            armor.inscribe(null);
        } else {
            armor.inscribe(Reflection.newInstance(glyph));
        }
        if (armor instanceof ClassArmor) {
            ((ClassArmor) armor).charge = 50;
        }
        return armor;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("armor_id", armorId);
        bundle.put("is_cursed", cursed);
        bundle.put("level_to_gen", levelToGen);
        bundle.put("enchant_rarity", enchant_rarity);
        bundle.put("enchant_id", enchant_id);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        cursed = bundle.getBoolean("is_cursed");
        levelToGen = Math.max(0, Math.min(bundle.getInt("level_to_gen"), 12));
        enchant_rarity = Math.max(0, Math.min(bundle.getInt("enchant_rarity"), 4));
        armorId = bundle.contains("armor_id")
                ? clampArmorSelection(bundle.getInt("armor_id"), armorTypes().length)
                : legacyArmorIdForTier(bundle.contains("tier") ? bundle.getInt("tier") : 1);
        enchant_id = bundle.getInt("enchant_id");
        clampEnchantSelection();
    }

    private String currentGlyphName(Class<? extends Armor.Glyph> glyph) {
        if (enchant_rarity < 4)
            return currentGlyphName(glyph, Messages.get(Armor.Glyph.class, "glyph"));
        else
            return currentGlyphName(glyph, Messages.get(Item.class, "curse"));
    }

    private String currentGlyphName(Class<? extends Armor.Glyph> glyph, String armorName) {
        return Messages.get(glyph, "name", armorName);
    }

    @SuppressWarnings("unchecked")
    static Class<? extends Armor.Glyph>[] glyphList(int category) {
        switch (category) {
            case 1:
                return (Class<? extends Armor.Glyph>[]) Armor.Glyph.common.clone();
            case 2:
                return (Class<? extends Armor.Glyph>[]) Armor.Glyph.uncommon.clone();
            case 3:
                return (Class<? extends Armor.Glyph>[]) Armor.Glyph.rare.clone();
            case 4:
                return (Class<? extends Armor.Glyph>[]) Armor.Glyph.curses.clone();
            default:
                return new Class[]{null};
        }
    }

    @SuppressWarnings("unchecked")
    static Class<? extends Armor>[] armorTypes() {
        return (Class<? extends Armor>[]) Generator.Category.ARMOR.classes.clone();
    }

    static int clampArmorSelection(int selection, int itemCount) {
        return itemCount <= 0 ? 0 : Math.max(0, Math.min(selection, itemCount - 1));
    }

    static int legacyArmorIdForTier(int legacyTier) {
        Class<?> type;
        switch (legacyTier) {
            case 0: type = SlimeArmor.class; break;
            case 2: type = LeatherArmor.class; break;
            case 3: type = MailArmor.class; break;
            case 4: type = ScaleArmor.class; break;
            case 5: type = PlateArmor.class; break;
            case 1:
            default: type = ClothArmor.class; break;
        }
        Class<? extends Armor>[] types = armorTypes();
        for (int i = 0; i < types.length; i++) {
            if (types[i] == type) return i;
        }
        return 0;
    }

    private void clampEnchantSelection() {
        if (enchant_rarity < 0 || enchant_rarity > 4) {
            enchant_rarity = 0;
        }
        enchant_id = TestMelee.clampSelection(enchant_id, glyphList(enchant_rarity).length);
    }

    private Class<? extends Armor.Glyph> generateEnchant(int enc_type, int enc_id) {
        Class<? extends Armor.Glyph>[] glyphs = glyphList(enc_type);
        if (enc_id < 0 || enc_id >= glyphs.length) {
            return null;
        }
        return glyphs[enc_id];
    }

    private class SettingsWindow extends Window {
        private static final int WIDTH = 120;
        private static final int GAP = 2;
        private static final int BTN_SIZE = 16;
        private static final int ARMOR_COLUMNS = 7;
        private static final int GLYPH_COLUMNS = 2;
        private static final int GLYPH_CELL_HEIGHT = 16;
        private CheckBox c_curse;
        private RenderedTextBlock t_selectedArmor;
        private OptionSlider o_level;
        private OptionSlider o_enchantRarity;
        private Component armorContent;
        private Component glyphContent;
        private ScrollPane armorPane;
        private ScrollPane glyphPane;
        private Class<? extends Armor>[] all;
        private Class<? extends Armor.Glyph>[] glyphs;
        private final ArrayList<SelectionCell> armorCells = new ArrayList<>();
        private final ArrayList<SelectionCell> glyphCells = new ArrayList<>();
        private RedButton b_create;
        private int armorPaneHeight;
        private int glyphPaneHeight;

        private void createArmorArray() {
            all = armorTypes();
            armorId = clampArmorSelection(armorId, all.length);
        }

        public SettingsWindow() {
            super();
            createArmorArray();

            armorContent = new Component();
            armorPane = new ScrollPane(armorContent) {
                @Override
                public void onClick(float x, float y) {
                    int index = TestMelee.gridIndexAt(x - armorGridLeft(), y, all.length,
                            ARMOR_COLUMNS, BTN_SIZE, BTN_SIZE);
                    if (index >= 0) {
                        armorId = index;
                        refreshArmorSelection();
                        updateSelectedArmorText();
                    }
                }
            };
            add(armorPane);
            rebuildArmorCells();

            t_selectedArmor = PixelScene.renderTextBlock("", 6);
            t_selectedArmor.maxWidth(WIDTH);
            t_selectedArmor.text(selectedArmorText());
            add(t_selectedArmor);

            o_level = new OptionSlider(Messages.get(this, "level"), "0", "12", 0, 12) {
                @Override
                protected void onChange() {
                    levelToGen = getSelectedValue();
                }
            };
            o_level.setSelectedValue(levelToGen);
            add(o_level);

            o_enchantRarity = new OptionSlider(Messages.get(this, "enchant_rarity"), "0", "4", 0, 4) {
                @Override
                protected void onChange() {
                    enchant_rarity = getSelectedValue();
                    clampEnchantSelection();
                    rebuildGlyphCells(true);
                }
            };
            o_enchantRarity.setSelectedValue(enchant_rarity);
            add(o_enchantRarity);

            glyphContent = new Component();
            glyphPane = new ScrollPane(glyphContent) {
                @Override
                public void onClick(float x, float y) {
                    int index = TestMelee.gridIndexAt(x, y, glyphs.length, GLYPH_COLUMNS,
                            WIDTH / (float) GLYPH_COLUMNS, GLYPH_CELL_HEIGHT);
                    if (index >= 0) {
                        enchant_id = index;
                        refreshGlyphSelection();
                    }
                }
            };
            add(glyphPane);
            rebuildGlyphCells(false);

            c_curse = new CheckBox(Messages.get(this, "curse")) {
                @Override
                protected void onClick() {
                    super.onClick();
                    cursed = checked();
                }
            };
            c_curse.checked(cursed);
            add(c_curse);

            b_create = new RedButton(Messages.get(this, "create_button")) {
                @Override
                protected void onClick() {
                    createArmor();
                }
            };
            add(b_create);

            layout();
        }

        private float armorGridLeft() {
            return (WIDTH - ARMOR_COLUMNS * BTN_SIZE) / 2f;
        }

        private void rebuildArmorCells() {
            for (SelectionCell cell : armorCells) cell.destroy();
            armorContent.clear();
            armorCells.clear();
            for (int i = 0; i < all.length; i++) {
                Image icon = new ItemSprite(Reflection.newInstance(all[i]));
                icon.scale.set(1f);
                SelectionCell cell = new SelectionCell(icon, null);
                cell.setRect(armorGridLeft() + (i % ARMOR_COLUMNS) * BTN_SIZE,
                        (i / ARMOR_COLUMNS) * BTN_SIZE, BTN_SIZE, BTN_SIZE);
                armorContent.add(cell);
                armorCells.add(cell);
            }
            armorContent.setRect(0, 0, WIDTH,
                    Math.max(BTN_SIZE, TestMelee.gridContentHeight(all.length, ARMOR_COLUMNS, BTN_SIZE)));
            refreshArmorSelection();
        }

        private void rebuildGlyphCells(boolean resetScroll) {
            glyphs = glyphList(enchant_rarity);
            clampEnchantSelection();
            for (SelectionCell cell : glyphCells) cell.destroy();
            glyphContent.clear();
            glyphCells.clear();
            float cellWidth = WIDTH / (float) GLYPH_COLUMNS;
            for (int i = 0; i < glyphs.length; i++) {
                Class<? extends Armor.Glyph> glyph = glyphs[i];
                String name = glyph == null
                        ? Messages.get(TestArmor.class, "null_glyph")
                        : currentGlyphName(glyph);
                SelectionCell cell = new SelectionCell(null, name);
                cell.setRect((i % GLYPH_COLUMNS) * cellWidth,
                        (i / GLYPH_COLUMNS) * GLYPH_CELL_HEIGHT,
                        cellWidth, GLYPH_CELL_HEIGHT);
                glyphContent.add(cell);
                glyphCells.add(cell);
            }
            glyphContent.setRect(0, 0, WIDTH,
                    Math.max(GLYPH_CELL_HEIGHT, TestMelee.gridContentHeight(
                            glyphs.length, GLYPH_COLUMNS, GLYPH_CELL_HEIGHT)));
            refreshGlyphSelection();
            if (resetScroll) {
                glyphPane.setSize(glyphPane.width(), glyphPane.height());
                glyphPane.scrollTo(0, 0);
            }
        }

        private void layout() {
            float availableHeight = PixelScene.uiCamera.height - chrome.marginVer() - 2 * GAP;
            armorPaneHeight = 3 * BTN_SIZE;
            glyphPaneHeight = 3 * GLYPH_CELL_HEIGHT;
            float controlsHeight = 2 * 24 + 16 + t_selectedArmor.height() + 7 * GAP;
            while (glyphPaneHeight > GLYPH_CELL_HEIGHT
                    && controlsHeight + armorPaneHeight + glyphPaneHeight > availableHeight) {
                glyphPaneHeight -= GLYPH_CELL_HEIGHT;
            }
            while (armorPaneHeight > BTN_SIZE
                    && controlsHeight + armorPaneHeight + glyphPaneHeight > availableHeight) {
                armorPaneHeight -= BTN_SIZE;
            }

            float armorPaneTop = GAP;
            t_selectedArmor.setPos(0, armorPaneTop + armorPaneHeight + GAP);
            o_level.setRect(0, t_selectedArmor.bottom() + GAP, WIDTH, 24);
            o_enchantRarity.setRect(0, o_level.bottom() + GAP, WIDTH, 24);
            float glyphPaneTop = o_enchantRarity.bottom() + GAP;
            float actionsTop = glyphPaneTop + glyphPaneHeight + GAP;
            c_curse.setRect(0, actionsTop, WIDTH / 2f - GAP / 2f, 16);
            b_create.setRect(WIDTH / 2f + GAP / 2f, actionsTop, WIDTH / 2f - GAP / 2f, 16);

            resize(WIDTH, (int) Math.ceil(b_create.bottom() + GAP));
            armorPane.setRect(0, armorPaneTop, WIDTH, armorPaneHeight);
            glyphPane.setRect(0, glyphPaneTop, WIDTH, glyphPaneHeight);
        }

        private String selectedArmorText() {
            Armor armor = Reflection.newInstance(all[armorId]);
            return Messages.get(this, "selected", Messages.get(all[armorId], "name"), armor.tier);
        }

        private void updateSelectedArmorText() {
            t_selectedArmor.text(selectedArmorText());
            layout();
        }

        private void refreshArmorSelection() {
            for (int i = 0; i < armorCells.size(); i++) {
                armorCells.get(i).selected(i == armorId);
            }
        }

        private void refreshGlyphSelection() {
            for (int i = 0; i < glyphCells.size(); i++) {
                glyphCells.get(i).selected(i == enchant_id);
            }
        }

        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            refreshPanePositions();
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            refreshPanePositions();
        }

        private void refreshPanePositions() {
            armorPane.setPos(armorPane.left(), armorPane.top());
            glyphPane.setPos(glyphPane.left(), glyphPane.top());
        }

        private class SelectionCell extends Component {
            private final NinePatch background = Chrome.get(Chrome.Type.RED_BUTTON);
            private final Image icon;
            private final RenderedTextBlock label;

            private SelectionCell(Image icon, String text) {
                this.icon = icon;
                label = text == null ? null : PixelScene.renderTextBlock(text, 6);
                add(background);
                if (icon != null) add(icon);
                if (label != null) add(label);
            }

            private void selected(boolean value) {
                background.resetColor();
                background.alpha(value ? 1f : 0.45f);
                if (label != null) {
                    if (value) label.hardlight(Window.TITLE_COLOR);
                    else label.resetColor();
                }
            }

            @Override
            protected void layout() {
                background.x = x;
                background.y = y;
                background.size(width, height);
                if (icon != null) {
                    icon.x = x + (width - icon.width()) / 2f;
                    icon.y = y + (height - icon.height()) / 2f;
                    PixelScene.align(icon);
                }
                if (label != null) {
                    label.maxWidth((int) width - 4);
                    label.setPos(x + (width - label.width()) / 2f,
                            y + (height - label.height()) / 2f);
                    PixelScene.align(label);
                }
            }
        }
    }
}
