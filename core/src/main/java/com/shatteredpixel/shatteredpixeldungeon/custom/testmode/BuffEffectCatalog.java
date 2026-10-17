package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ToxicImbue;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import java.lang.reflect.Modifier;
import java.util.*;

public final class BuffEffectCatalog {
    private static List<Entry> cached;
    private BuffEffectCatalog() { }
    public static final class Entry {
        public final Class<? extends Buff> type;
        Entry(Class<? extends Buff> type) { this.type = type; }
        public String name() {
            String name = Messages.get(type,"name");
            if (!name.contains("!!!NO TEXT FOUND!!!") && !name.endsWith(".name")) return name;
            String simple = type.getSimpleName();
            if (!simple.isEmpty()) return simple;
            Class<?> enclosing = type.getEnclosingClass();
            String owner = enclosing == null ? "" : enclosing.getSimpleName();
            String binary = type.getName();
            return owner.isEmpty() ? binary : owner + binary.substring(binary.lastIndexOf('$'));
        }
        public boolean supported() { return BuffEffectSupport.spec(type) != null; }
        public Class<? extends Item> ownerType() {
            Class<?> owner = type.getEnclosingClass();
            if (Modifier.isStatic(type.getModifiers()) || owner == null || !Item.class.isAssignableFrom(owner)) return null;
            return owner.asSubclass(Item.class);
        }
        public String reason() {
            if (Modifier.isAbstract(type.getModifiers()) || type == Buff.class) return "abstract_type";
            if (type.isMemberClass() && !Modifier.isStatic(type.getModifiers())) return "owner_required";
            try { if (type.getMethod("icon").getDeclaringClass() == Buff.class) return "no_icon"; }
            catch (NoSuchMethodException impossible) { return "unsupported"; }
            return "unsupported";
        }
        public Buff preview() { return supported() ? BuffEffectSupport.spec(type).preview() : null; }
        public int icon() {
            if (type == ToxicImbue.class) return BuffIndicator.IMBUE;
            Buff preview = preview(); return preview == null ? BuffIndicator.NONE : preview.icon();
        }
        public boolean matches(String query) {
            String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
            return name().toLowerCase(Locale.ROOT).contains(q) || type.getName().toLowerCase(Locale.ROOT).contains(q);
        }
    }
    public static synchronized List<Entry> entries() {
        if (cached != null) return cached;
        TreeMap<String,Entry> found = new TreeMap<>();
        try {
            for (Class<?> type : PackageTrie.getClassesForPackage("com.shatteredpixel.shatteredpixeldungeon").getAllClasses()) {
                if (Buff.class.isAssignableFrom(type)) {
                    @SuppressWarnings("unchecked") Class<? extends Buff> buff = (Class<? extends Buff>)type;
                    found.put(type.getName(),new Entry(buff));
                }
            }
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Buff discovery failed",failure);
        }
        // Missing platform discovery must not silently masquerade as a complete catalog.
        for (BuffEffectSupport.Spec spec : BuffEffectSupport.specs()) {
            if (!found.containsKey(spec.type.getName())) throw new IllegalStateException("Missing Buff: " + spec.type.getName());
        }
        cached = Collections.unmodifiableList(new ArrayList<>(found.values()));
        return cached;
    }
}
