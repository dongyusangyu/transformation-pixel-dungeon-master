package com.shatteredpixel.shatteredpixeldungeon.journal;

import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import java.util.Map;
import java.util.TreeMap;

/** Display overrides stay separate from the discovery records in journal.dat. */
public final class InternalCatalog {
    private static final String ENTRIES = "internal_catalog_entries";
    private static String cached = "";
    private static final Map<String, Boolean> entries = new TreeMap<>();

    private InternalCatalog() { }

    public static boolean canManage() {
        if (!SPDSettings.isInternalTester() || com.watabou.noosa.Game.instance == null) return false;
        Object scene = com.watabou.noosa.Game.scene();
        return scene instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.TitleScene
                || scene instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.JournalScene
                || scene instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.StartScene;
    }

    public static String state() {
        return SPDSettings.cloudPlayerUUID() + ":" + SPDSettings.internalCatalogMode() + ":"
                + SPDSettings.getString(ENTRIES, "") + ":" + Journal.reloadVersion;
    }

    public static int visibleCount(Iterable<Class<?>> types, boolean bestiary) {
        int count = 0;
        for (Class<?> type : types) {
            if (visible((bestiary ? "entity:" : "item:") + type.getName(),
                    bestiary ? Bestiary.isSeen(type) : Catalog.isSeen(type))) count++;
        }
        return count;
    }

    private static void load() {
        String saved = SPDSettings.getString(ENTRIES, "");
        if (saved.equals(cached)) return;
        entries.clear();
        for (String entry : saved.split(";")) {
            int split = entry.lastIndexOf('=');
            if (split > 0 && split == entry.length()-2) {
                char value = entry.charAt(split+1);
                if (value == '0' || value == '1') entries.put(entry.substring(0, split), value == '1');
            }
        }
        cached = saved;
    }

    public static boolean visible(String id, boolean actual) {
        if (!SPDSettings.isInternalTester()) return actual;
        load();
        if (entries.containsKey(id)) return entries.get(id);
        int mode = SPDSettings.internalCatalogMode();
        return mode == 0 ? actual : mode == 1;
    }

    public static void override(String id, Boolean value) {
        if (!SPDSettings.isInternalTester() || id.indexOf(';') >= 0 || id.indexOf('=') >= 0) return;
        load();
        if (value == null) entries.remove(id); else entries.put(id, value);
        StringBuilder saved = new StringBuilder();
        for (Map.Entry<String, Boolean> entry : entries.entrySet()) {
            if (saved.length() > 0) saved.append(';');
            saved.append(entry.getKey()).append('=').append(entry.getValue() ? '1' : '0');
        }
        SPDSettings.put(ENTRIES, saved.toString());
        cached = saved.toString();
    }

    public static boolean setSeen(Class<?> type, boolean bestiary, boolean value) {
        if (!canManage()) return false;
        Journal.loadGlobal();
        if (bestiary) type = Bestiary.canonicalClass(type);
        boolean previous = bestiary ? Bestiary.isSeen(type) : Catalog.isSeen(type);
        if (!(bestiary ? Bestiary.setSeen(type, value) : Catalog.setSeen(type, value))) return false;
        Journal.saveGlobal();
        if (Journal.saveNeeded) {
            if (bestiary) Bestiary.setSeen(type, previous); else Catalog.setSeen(type, previous);
            return false;
        }
        override((bestiary ? "entity:" : "item:") + type.getName(),
                SPDSettings.internalCatalogMode() == 0 ? null : value);
        return true;
    }

    public static boolean command(String text) {
        if (!canManage() || text == null) return false;
        switch (text.trim()) {
            case "图鉴全开":
                if (!com.shatteredpixel.shatteredpixeldungeon.Badges.setAllUnlocked(true)) return false;
                SPDSettings.internalCatalogMode(1); return true;
            case "图鉴全关":
                if (!com.shatteredpixel.shatteredpixeldungeon.Badges.setAllUnlocked(false)) return false;
                SPDSettings.internalCatalogMode(2); return true;
            case "图鉴恢复": SPDSettings.internalCatalogMode(0); return true;
            default: return false;
        }
    }
}
