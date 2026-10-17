package com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Tatteki;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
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

public class TestMissile extends TestGenerator {
    {
        image = ItemSpriteSheet.MISSILE_HOLDER;
    }

    private int tier = 1;
    private boolean cursed = false;
    private int item_quantity = 1;
    private int levelToGen = 0;
    private int enchant_id = 0;
    private int enchant_rarity = 0;
    private int weapon_id = 0;
    private boolean bowGenerated = false;
    private boolean tattekiGenerated = false;

    private static final String AC_BOW = "bow";
    private static final String AC_TATTEKI = "tatteki";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (!bowGenerated) actions.add(AC_BOW);
        if (!tattekiGenerated) actions.add(AC_TATTEKI);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_GIVE)) {
            GameScene.show(new SettingsWindow());
        } else if (action.equals(AC_BOW)) {
            SpiritBow bow = new SpiritBow();
            bow.identify().collect();
            bowGenerated = true;
        } else if (action.equals(AC_TATTEKI)) {
            Tatteki tatteki = new Tatteki();
            tatteki.identify().collect();
            tattekiGenerated = true;
        }
    }

    private MissileWeapon modifyWeapon(MissileWeapon m) {
        m.level(levelToGen);
        Class<? extends Weapon.Enchantment> ench = generateEnchant(enchant_rarity, enchant_id);
        if (ench == null) {
            m.enchant(null);
        } else {
            m.enchant(Reflection.newInstance(ench));
        }
        m.cursed = cursed;
        return m;
    }

    private void createMissiles(){
        MissileWeapon m = Reflection.newInstance(missileListForTier(tier)[weapon_id]);
        m = modifyWeapon(m);
        m.quantity(item_quantity);
        m.identify();
        if(m.collect()){
            GLog.i(Messages.get(this, "collect_success", m.name()));
        }else{
            m.doDrop(curUser);
        }
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put("tier", tier);
        bundle.put("is_cursed", cursed);
        bundle.put("item_quantity", item_quantity);
        bundle.put("level_to_gen", levelToGen);
        bundle.put("enchant_rarity", enchant_rarity);
        bundle.put("enchant_id", enchant_id);
        bundle.put("weapon_id", weapon_id);
        bundle.put("bow_generated", bowGenerated);
        bundle.put("tatteki_generated", tattekiGenerated);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        tier = bundle.contains("tier") ? Math.max(1, Math.min(bundle.getInt("tier"), 6)) : 1;
        cursed = bundle.getBoolean("is_cursed");
        item_quantity = bundle.contains("item_quantity")
                ? Math.max(1, Math.min(bundle.getInt("item_quantity"), 10)) : 1;
        levelToGen = Math.max(0, Math.min(bundle.getInt("level_to_gen"), 12));
        enchant_rarity = bundle.getInt("enchant_rarity");
        enchant_id = bundle.getInt("enchant_id");
        enchant_rarity = Math.max(0, Math.min(enchant_rarity, 4));
        enchant_id = clampEnchantSelection(enchant_id, enchant_rarity);
        weapon_id = bundle.contains("weapon_id") ? bundle.getInt("weapon_id") : bundle.getInt("selected");
        weapon_id = Math.max(0, Math.min(weapon_id, maxSlots(tier) - 1));
        bowGenerated = bundle.getBoolean("bow_generated");
        tattekiGenerated = bundle.contains("tatteki_generated") ? bundle.getBoolean("tatteki_generated") : bundle.getBoolean("bow_tatteki");
    }

    static Class<? extends Weapon.Enchantment>[] enchantmentList(int category) {
        return TestMelee.enchantmentList(category);
    }

    private Class<? extends Weapon.Enchantment> generateEnchant(int category, int id) {
        Class<? extends Weapon.Enchantment>[] enchantments = enchantmentList(category);
        return id >= 0 && id < enchantments.length ? enchantments[id] : null;
    }

    static int clampEnchantSelection(int selection, int category) {
        return Math.max(0, Math.min(selection, enchantmentList(category).length - 1));
    }

    @SuppressWarnings("unchecked")
    static Class<? extends MissileWeapon>[] missileListForTier(int tier) {
        int index = Math.max(0, Math.min(tier - 1, Generator.misTiers.length - 1));
        return (Class<? extends MissileWeapon>[]) Generator.misTiers[index].classes.clone();
    }

    static int clampWeaponSelection(int selection, int itemCount) {
        return itemCount <= 0 ? 0 : Math.max(0, Math.min(selection, itemCount - 1));
    }

    private String currentEnchName(Class<? extends Weapon.Enchantment> ench) {
        if (enchant_rarity < 4)
            return currentEnchName(ench, Messages.get(Weapon.Enchantment.class, "enchant"));
        else
            return currentEnchName(ench, Messages.get(Item.class, "curse"));
    }

    private String currentEnchName(Class<? extends Weapon.Enchantment> ench, String wepName) {
        return Messages.get(ench, "name", wepName);
    }

    private int maxSlots(int t){
        return missileListForTier(t).length;
    }

    private class SettingsWindow extends Window {
        private static final int WIDTH = 120;
        private static final int BTN_SIZE = 16;
        private static final int GAP = 2;
        private static final int WEAPON_COLUMNS = 7;
        private static final int ENCHANT_COLUMNS = 2;
        private static final int ENCHANT_CELL_HEIGHT = 16;
        private OptionSlider o_tier;
        private OptionSlider o_level;
        private OptionSlider o_quantity;
        private OptionSlider o_enchant_rarity;
        private CheckBox c_curse;
        private RenderedTextBlock t_selectedMissile;
        private Component weaponContent;
        private Component enchantContent;
        private ScrollPane weaponPane;
        private ScrollPane enchantPane;
        private Class<? extends MissileWeapon>[] all;
        private Class<? extends Weapon.Enchantment>[] enchantments;
        private final ArrayList<SelectionCell> weaponCells = new ArrayList<>();
        private final ArrayList<SelectionCell> enchantCells = new ArrayList<>();
        private RedButton b_create;
        private int weaponPaneHeight;
        private int enchantPaneHeight;

        private void createMissileArray() {
            all = missileListForTier(tier);
            weapon_id = clampWeaponSelection(weapon_id, all.length);
        }

        public SettingsWindow() {
            super();
            createMissileArray();
            o_tier = new OptionSlider(Messages.get(this, "tier"), "1", "6", 1, 6) {
                @Override
                protected void onChange() {
                    tier = getSelectedValue();
                    createMissileArray();
                    rebuildWeaponCells(true);
                    updateSelectedMissileText();
                }
            };
            o_tier.setSelectedValue(tier);
            add(o_tier);
            o_tier.setRect(0, GAP, WIDTH, 24);

            weaponContent = new Component();
            weaponPane = new ScrollPane(weaponContent) {
                @Override
                public void onClick(float x, float y) {
                    int index = TestMelee.gridIndexAt(x - weaponGridLeft(), y, all.length,
                            WEAPON_COLUMNS, BTN_SIZE, BTN_SIZE);
                    if (index >= 0) {
                        weapon_id = index;
                        refreshWeaponSelection();
                        updateSelectedMissileText();
                    }
                }
            };
            add(weaponPane);
            rebuildWeaponCells(false);

            t_selectedMissile = PixelScene.renderTextBlock("", 6);
            t_selectedMissile.text(selectedMissileText());
            t_selectedMissile.maxWidth(WIDTH);
            add(t_selectedMissile);

            o_level = new OptionSlider(Messages.get(this, "level"), "0", "12", 0, 12) {
                @Override
                protected void onChange() {
                    levelToGen = getSelectedValue();
                }
            };
            o_level.setSelectedValue(levelToGen);
            add(o_level);

            o_quantity = new OptionSlider(Messages.get(this, "quantity"), "1", "10", 1, 10) {
                @Override
                protected void onChange() {
                    item_quantity = getSelectedValue();
                }
            };
            o_quantity.setSelectedValue(item_quantity);
            add(o_quantity);

            o_enchant_rarity = new OptionSlider(Messages.get(this, "enchant_rarity"), "0", "4", 0, 4) {
                @Override
                protected void onChange() {
                    enchant_rarity = getSelectedValue();
                    enchant_id = clampEnchantSelection(enchant_id, enchant_rarity);
                    rebuildEnchantCells(true);
                }
            };
            o_enchant_rarity.setSelectedValue(enchant_rarity);
            add(o_enchant_rarity);

            enchantContent = new Component();
            enchantPane = new ScrollPane(enchantContent) {
                @Override
                public void onClick(float x, float y) {
                    int index = TestMelee.gridIndexAt(x, y, enchantments.length,
                            ENCHANT_COLUMNS, WIDTH / (float) ENCHANT_COLUMNS,
                            ENCHANT_CELL_HEIGHT);
                    if (index >= 0) {
                        enchant_id = index;
                        refreshEnchantSelection();
                    }
                }
            };
            add(enchantPane);
            rebuildEnchantCells(false);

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
                    createMissiles();
                }
            };
            add(b_create);

            layout();
        }

        private float weaponGridLeft() {
            return (WIDTH - WEAPON_COLUMNS * BTN_SIZE) / 2f;
        }

        private void rebuildWeaponCells(boolean resetScroll) {
            for (SelectionCell cell : weaponCells) cell.destroy();
            weaponContent.clear();
            weaponCells.clear();
            for (int i = 0; i < all.length; i++) {
                Image icon = new ItemSprite(Reflection.newInstance(all[i]));
                icon.scale.set(1f);
                SelectionCell cell = new SelectionCell(icon, null);
                cell.setRect(weaponGridLeft() + (i % WEAPON_COLUMNS) * BTN_SIZE,
                        (i / WEAPON_COLUMNS) * BTN_SIZE, BTN_SIZE, BTN_SIZE);
                weaponContent.add(cell);
                weaponCells.add(cell);
            }
            weaponContent.setRect(0, 0, WIDTH,
                    Math.max(BTN_SIZE, TestMelee.gridContentHeight(all.length, WEAPON_COLUMNS, BTN_SIZE)));
            refreshWeaponSelection();
            if (resetScroll) weaponPane.scrollTo(0, 0);
        }

        private void rebuildEnchantCells(boolean resetScroll) {
            enchantments = enchantmentList(enchant_rarity);
            enchant_id = clampEnchantSelection(enchant_id, enchant_rarity);
            for (SelectionCell cell : enchantCells) cell.destroy();
            enchantContent.clear();
            enchantCells.clear();
            float cellWidth = WIDTH / (float) ENCHANT_COLUMNS;
            for (int i = 0; i < enchantments.length; i++) {
                Class<? extends Weapon.Enchantment> enchantment = enchantments[i];
                String name = enchantment == null
                        ? Messages.get(TestMelee.class, "null_enchant")
                        : currentEnchName(enchantment);
                SelectionCell cell = new SelectionCell(null, name);
                cell.setRect((i % ENCHANT_COLUMNS) * cellWidth,
                        (i / ENCHANT_COLUMNS) * ENCHANT_CELL_HEIGHT,
                        cellWidth, ENCHANT_CELL_HEIGHT);
                enchantContent.add(cell);
                enchantCells.add(cell);
            }
            enchantContent.setRect(0, 0, WIDTH,
                    Math.max(ENCHANT_CELL_HEIGHT, TestMelee.gridContentHeight(
                            enchantments.length, ENCHANT_COLUMNS, ENCHANT_CELL_HEIGHT)));
            refreshEnchantSelection();
            if (resetScroll) {
                enchantPane.setSize(enchantPane.width(), enchantPane.height());
                enchantPane.scrollTo(0, 0);
            }
        }

        private void layout() {
            float availableHeight = PixelScene.uiCamera.height - chrome.marginVer() - 2 * GAP;
            weaponPaneHeight = 2 * BTN_SIZE;
            enchantPaneHeight = PixelScene.uiCamera.height < 230 ? 2 * ENCHANT_CELL_HEIGHT
                    : 3 * ENCHANT_CELL_HEIGHT;
            float normalControlsHeight = 4 * 24 + 16 + t_selectedMissile.height() + 8 * GAP;
            while (enchantPaneHeight > ENCHANT_CELL_HEIGHT
                    && normalControlsHeight + weaponPaneHeight + enchantPaneHeight > availableHeight) {
                enchantPaneHeight -= ENCHANT_CELL_HEIGHT;
            }
            boolean compact = normalControlsHeight + weaponPaneHeight + enchantPaneHeight > availableHeight;
            if (compact) {
                weaponPaneHeight = BTN_SIZE;
                enchantPaneHeight = ENCHANT_CELL_HEIGHT;
            }

            o_tier.setRect(0, GAP, WIDTH, 24);
            float weaponPaneTop = o_tier.bottom() + GAP;
            float selectedTop = weaponPaneTop + weaponPaneHeight + GAP;
            // Keep the selected name unless even the compact layout cannot fit it.
            t_selectedMissile.visible = !compact || 3 * 24 + 16 + t_selectedMissile.height()
                    + 8 * GAP + weaponPaneHeight + enchantPaneHeight <= availableHeight;
            t_selectedMissile.setPos(0, selectedTop);
            if (compact) {
                float controlsTop = t_selectedMissile.visible ? t_selectedMissile.bottom() + GAP : selectedTop;
                o_level.setRect(0, controlsTop, WIDTH / 2f - GAP / 2f, 24);
                o_quantity.setRect(WIDTH / 2f + GAP / 2f, controlsTop,
                        WIDTH / 2f - GAP / 2f, 24);
                o_enchant_rarity.setRect(0, o_level.bottom() + GAP, WIDTH, 24);
            } else {
                o_level.setRect(0, t_selectedMissile.bottom() + GAP, WIDTH, 24);
                o_quantity.setRect(0, o_level.bottom() + GAP, WIDTH, 24);
                o_enchant_rarity.setRect(0, o_quantity.bottom() + GAP, WIDTH, 24);
            }
            float enchantPaneTop = o_enchant_rarity.bottom() + GAP;
            float actionsTop = enchantPaneTop + enchantPaneHeight + GAP;
            c_curse.setRect(0, actionsTop, WIDTH/2f - GAP/2f, 16);
            b_create.setRect(WIDTH/2f+GAP/2f, c_curse.top(), WIDTH/2f - GAP/2f, 16);

            resize(WIDTH, (int) Math.ceil(c_curse.bottom() + GAP));
            weaponPane.setRect(0, weaponPaneTop, WIDTH, weaponPaneHeight);
            enchantPane.setRect(0, enchantPaneTop, WIDTH, enchantPaneHeight);
        }

        private void updateSelectedMissileText() {
            t_selectedMissile.text(selectedMissileText());
            refreshWeaponSelection();
            layout();
        }

        private String selectedMissileText() {
            return Messages.get(TestMissile.class, "select",
                    Messages.get(all[clampWeaponSelection(weapon_id, all.length)], "name"));
        }

        private void refreshWeaponSelection() {
            for (int i = 0; i < weaponCells.size(); i++) {
                weaponCells.get(i).selected(i == weapon_id);
            }
        }

        private void refreshEnchantSelection() {
            for (int i = 0; i < enchantCells.size(); i++) {
                enchantCells.get(i).selected(i == enchant_id);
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
            weaponPane.setPos(weaponPane.left(), weaponPane.top());
            enchantPane.setPos(enchantPane.left(), enchantPane.top());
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
