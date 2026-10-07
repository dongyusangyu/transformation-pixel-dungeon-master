package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.watabou.utils.Bundle;

import com.badlogic.gdx.Gdx;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Properties;

public class CustomRatSpawner extends TestItem {

    private static final String AC_PLACE = "place";
    private static final String AC_SETTINGS = "settings";
    private static final String[] FIELDS = {
            "health", "armor_min", "armor_max", "damage_min", "damage_max",
            "accuracy", "evasion", "range", "attack_delay", "move_speed", "vision"
    };
    private final Settings settings = new Settings();

    {
        image = ItemSpriteSheet.TRINKET_HOLDER;
        defaultAction = AC_PLACE;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_PLACE);
        actions.add(AC_SETTINGS);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (AC_SETTINGS.equals(action)) {
            GameScene.show(new SettingsWindow());
        } else if (AC_PLACE.equals(action)) {
            GameScene.selectCell(new CellSelector.Listener() {
                @Override
                public void onSelect(Integer cell) {
                    if (cell == null) return;
                    if (settings.damageMin > settings.damageMax
                            || settings.armorMin > settings.armorMax) {
                        GLog.w(M.L(CustomRatSpawner.class, "range_order"));
                        return;
                    }
                    try {
                        MobPlacementService.placePrepared(settings.createRat(),
                                MobPlacementCatalog.SpawnMode.STANDARD, cell,
                                settings.eliteOptions, settings.miniBoss);
                        curUser.next();
                    } catch (MobPlacementService.PlacementException exception) {
                        MobPlacementService.logFailure(MobPlacer.class, exception.failure());
                    }
                }

                @Override
                public String prompt() {
                    return M.L(CustomRatSpawner.class, "prompt");
                }
            });
        }
    }

    static int parseInteger(String text) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value >= 0) return value;
        } catch (RuntimeException ignored) {
            // Invalid input is reported by the caller.
        }
        throw new IllegalArgumentException();
    }

    static float parseDecimal(String text) {
        try {
            float value = Float.parseFloat(text.trim());
            if (Float.isFinite(value) && value >= 0 && !text.trim().startsWith("-")) return value;
        } catch (RuntimeException ignored) {
            // Invalid input is reported by the caller.
        }
        throw new IllegalArgumentException();
    }

    static Class<? extends Item> findDropItem(String name) {
        String sought = normalizeName(name);
        if (sought.isEmpty()) return null;
        PackageTrie trie = ScrollOfDebug.getTrie();
        Class<?> direct = trie.findClass(name.trim(), Item.class);
        if (direct != null && ScrollOfDebug.canInstantiate(direct)) {
            return direct.asSubclass(Item.class);
        }
        Properties english = itemNames("messages/items/items.properties", "messages/custom/custom.properties");
        Properties chinese = itemNames("messages/items/items_zh.properties", "messages/custom/custom_zh.properties");
        ArrayList<Class> classes = trie.getAllClasses();
        classes.sort(Comparator.comparing(Class::getName));
        for (Class<?> type : classes) {
            if (!Item.class.isAssignableFrom(type) || !ScrollOfDebug.canInstantiate(type)) continue;
            String key = type.getName().replace("com.shatteredpixel.shatteredpixeldungeon.", "")
                    .toLowerCase(Locale.ROOT) + ".name";
            if (sought.equals(normalizeName(english.getProperty(key)))
                    || sought.equals(normalizeName(chinese.getProperty(key)))) {
                return type.asSubclass(Item.class);
            }
        }
        return null;
    }

    private static String normalizeName(String name) {
        return name == null ? "" : name.replaceAll("[\\p{P}\\p{Z}\\s]+", "")
                .toLowerCase(Locale.ROOT);
    }

    private static Properties itemNames(String... paths) {
        Properties names = new Properties();
        for (String path : paths) {
            try (InputStreamReader reader = new InputStreamReader(
                    Gdx.files.internal(path).read(), StandardCharsets.UTF_8)) {
                names.load(reader);
            } catch (IOException exception) {
                throw new IllegalStateException("Cannot load item names: " + path, exception);
            }
        }
        return names;
    }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        settings.store(bundle);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        settings.restore(bundle);
    }

    static class Settings {
        int health = 8;
        int damageMin = 1, damageMax = 4;
        int armorMin, armorMax = 1;
        int accuracy = 8, evasion = 2;
        int range = 1, vision = 8;
        float attackDelay = 1f, moveSpeed = 1f;
        int expLevel = 5, experience = 1;
        float dropChance;
        String dropItemClassName;
        int eliteOptions;
        boolean miniBoss;

        CustomRat createRat() {
            CustomRat rat = new CustomRat();
            rat.configure(this);
            return rat;
        }

        void normalizeElites() {
            if (miniBoss) eliteOptions = 0;
        }

        String value(String key) {
            switch (key) {
                case "exp_level": return Integer.toString(expLevel);
                case "experience": return Integer.toString(experience);
                case "drop_chance": return Float.toString(dropChance);
                case "drop_item": return dropItemClass() == null
                        ? M.L(CustomRatSpawner.class, "none")
                        : Messages.get(dropItemClass(), "name");
                case "health": return Integer.toString(health);
                case "damage_min": return Integer.toString(damageMin);
                case "damage_max": return Integer.toString(damageMax);
                case "armor_min": return Integer.toString(armorMin);
                case "armor_max": return Integer.toString(armorMax);
                case "accuracy": return Integer.toString(accuracy);
                case "evasion": return Integer.toString(evasion);
                case "range": return Integer.toString(range);
                case "vision": return Integer.toString(vision);
                case "attack_delay": return Float.toString(attackDelay);
                case "move_speed": return Float.toString(moveSpeed);
                default: throw new IllegalArgumentException(key);
            }
        }

        void set(String key, String text) {
            if ("exp_level".equals(key)) {
                try {
                    expLevel = Integer.parseInt(text.trim());
                    return;
                } catch (RuntimeException exception) {
                    throw new IllegalArgumentException(exception);
                }
            }
            if ("experience".equals(key)) {
                experience = parseInteger(text);
                return;
            }
            if ("drop_chance".equals(key)) {
                dropChance = Math.min(1f, parseDecimal(text));
                return;
            }
            if ("attack_delay".equals(key) || "move_speed".equals(key)) {
                float value = parseDecimal(text);
                if ("attack_delay".equals(key)) attackDelay = value;
                else moveSpeed = value;
                return;
            }
            int value = parseInteger(text);
            switch (key) {
                case "health": health = value; break;
                case "damage_min": damageMin = value; break;
                case "damage_max": damageMax = value; break;
                case "armor_min": armorMin = value; break;
                case "armor_max": armorMax = value; break;
                case "accuracy": accuracy = value; break;
                case "evasion": evasion = value; break;
                case "range": range = value; break;
                case "vision": vision = value; break;
                default: throw new IllegalArgumentException(key);
            }
        }

        Class<? extends Item> dropItemClass() {
            if (dropItemClassName == null) return null;
            try {
                return Class.forName(dropItemClassName).asSubclass(Item.class);
            } catch (ClassNotFoundException | ClassCastException exception) {
                return null;
            }
        }

        boolean setDropItem(String name) {
            if (name.trim().isEmpty()) {
                dropItemClassName = null;
                return true;
            }
            Class<? extends Item> found = findDropItem(name);
            if (found == null) return false;
            dropItemClassName = found.getName();
            return true;
        }

        void store(Bundle bundle) {
            for (String key : FIELDS) {
                if ("attack_delay".equals(key) || "move_speed".equals(key))
                    bundle.put("rat_" + key, Float.parseFloat(value(key)));
                else bundle.put("rat_" + key, Integer.parseInt(value(key)));
            }
            bundle.put("rat_elites", eliteOptions);
            bundle.put("rat_mini", miniBoss);
            bundle.put("rat_exp_level", expLevel);
            bundle.put("rat_experience", experience);
            bundle.put("rat_drop_chance", dropChance);
            if (dropItemClassName != null) bundle.put("rat_drop_item", dropItemClassName);
        }

        void restore(Bundle bundle) {
            if (!bundle.contains("rat_health")) return;
            for (String key : FIELDS) {
                set(key, "attack_delay".equals(key) || "move_speed".equals(key)
                        ? Float.toString(bundle.getFloat("rat_" + key))
                        : Integer.toString(bundle.getInt("rat_" + key)));
            }
            eliteOptions = bundle.getInt("rat_elites");
            miniBoss = bundle.getBoolean("rat_mini");
            if (bundle.contains("rat_exp_level")) expLevel = bundle.getInt("rat_exp_level");
            if (bundle.contains("rat_experience")) experience = bundle.getInt("rat_experience");
            if (bundle.contains("rat_drop_chance")) dropChance = bundle.getFloat("rat_drop_chance");
            dropItemClassName = bundle.contains("rat_drop_item")
                    ? bundle.getString("rat_drop_item") : null;
            normalizeElites();
        }
    }

    private class SettingsWindow extends Window {
        SettingsWindow() {
            resize(120, 110);
            addSectionButton("survival", 0, 3, 0);
            addSectionButton("combat", 3, 7, 20);
            addSectionButton("movement", 7, 11, 40);
            RedButton elites = new RedButton(M.L(CustomRatSpawner.class, "elite"), 8) {
                @Override
                protected void onClick() {
                    GameScene.show(new EliteWindow());
                }
            };
            elites.setRect(2, 60, 116, 18);
            add(elites);
            RedButton drops = new RedButton(M.L(CustomRatSpawner.class, "drops"), 8) {
                @Override
                protected void onClick() {
                    GameScene.show(new DropWindow());
                }
            };
            drops.setRect(2, 80, 116, 18);
            add(drops);
        }

        private void addSectionButton(String title, int from, int to, int y) {
            RedButton button = new RedButton(M.L(CustomRatSpawner.class, title), 8) {
                @Override
                protected void onClick() {
                    GameScene.show(new NumberWindow(from, to));
                }
            };
            button.setRect(2, y, 116, 18);
            add(button);
        }
    }

    private class NumberWindow extends Window {
        NumberWindow(int from, int to) {
            resize(140, (to - from) * 20 + 4);
            for (int i = from; i < to; i++) {
                final String key = FIELDS[i];
                final RedButton[] buttonRef = new RedButton[1];
                RedButton button = new RedButton(label(key), 7) {
                    @Override
                    protected void onClick() {
                        GameScene.show(new WndTextInput(M.L(CustomRatSpawner.class, key), null,
                                settings.value(key), 24, false,
                                M.L(CustomRatSpawner.class, "confirm"),
                                M.L(CustomRatSpawner.class, "cancel")) {
                            @Override
                            public void onSelect(boolean positive, String text) {
                                if (!positive) return;
                                try {
                                    settings.set(key, text);
                                    buttonRef[0].text(label(key));
                                } catch (IllegalArgumentException exception) {
                                    GLog.w(M.L(CustomRatSpawner.class, "invalid_number"));
                                }
                            }
                        });
                    }
                };
                buttonRef[0] = button;
                button.setRect(2, 2 + (i - from) * 20, 136, 18);
                add(button);
            }
        }

        private String label(String key) {
            return M.L(CustomRatSpawner.class, key) + ": " + settings.value(key);
        }
    }

    private class DropWindow extends Window {
        DropWindow() {
            resize(140, 84);
            String[] fields = {"exp_level", "experience", "drop_chance", "drop_item"};
            for (int i = 0; i < fields.length; i++) {
                final String key = fields[i];
                RedButton button = new RedButton(label(key), 7) {
                    @Override
                    protected void onClick() {
                        GameScene.show(new WndTextInput(M.L(CustomRatSpawner.class, key), null,
                                "drop_item".equals(key) ? "" : settings.value(key), 80, false,
                                M.L(CustomRatSpawner.class, "confirm"),
                                M.L(CustomRatSpawner.class, "cancel")) {
                            @Override
                            public void onSelect(boolean positive, String text) {
                                if (!positive) return;
                                if ("drop_item".equals(key)) {
                                    if (!settings.setDropItem(text)) {
                                        GLog.w(M.L(CustomRatSpawner.class, "item_not_found"));
                                        return;
                                    }
                                } else {
                                    try {
                                        settings.set(key, text);
                                    } catch (IllegalArgumentException exception) {
                                        GLog.w(M.L(CustomRatSpawner.class, "invalid_number"));
                                        return;
                                    }
                                }
                                DropWindow.this.refresh();
                            }
                        });
                    }
                };
                button.setRect(2, 2 + i * 20, 136, 18);
                add(button);
                buttons.add(button);
            }
        }

        private final ArrayList<RedButton> buttons = new ArrayList<>();

        private String label(String key) {
            return M.L(CustomRatSpawner.class, key) + ": " + settings.value(key);
        }

        private void refresh() {
            String[] fields = {"exp_level", "experience", "drop_chance", "drop_item"};
            for (int i = 0; i < fields.length; i++) buttons.get(i).text(label(fields[i]));
        }
    }

    private class EliteWindow extends Window {
        EliteWindow() {
            resize(140, 113);
            CheckBox mini = new CheckBox(M.L(CustomRatSpawner.class, "mini_boss")) {
                @Override
                protected void onClick() {
                    super.onClick();
                    settings.miniBoss = checked();
                    if (checked()) settings.eliteOptions = 0;
                    for (CheckBox check : checks) check.checked(false);
                }
            };
            mini.checked(settings.miniBoss);
            mini.setRect(2, 1, 136, 16);
            add(mini);
            for (int i = 0; i < MobPlacementService.ELITE_BUFFS.size(); i++) {
                final int option = i;
                CheckBox check = new CheckBox(M.L(MobPlacer.class, "elite_name" + i)) {
                    @Override
                    protected void onClick() {
                        super.onClick();
                        if (checked()) {
                            settings.miniBoss = false;
                            mini.checked(false);
                            settings.eliteOptions |= 1 << option;
                        } else settings.eliteOptions &= ~(1 << option);
                    }
                };
                check.checked((settings.eliteOptions & (1 << i)) != 0);
                check.setRect(2 + (i % 2) * 69, 18 + (i / 2) * 18, 69, 16);
                add(check);
                checks.add(check);
            }
        }

        private final ArrayList<CheckBox> checks = new ArrayList<>();
    }
}
