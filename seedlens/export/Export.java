import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.GdxNativesLoader;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroRandomizer;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentPlan;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretLibraryRoom;
import com.watabou.noosa.Game;

import java.io.DataOutputStream;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Build-time only. Export the game's initialized tables, never a live save or a translated catalog. */
public final class Export {
    private static final String PREFIX = "com.shatteredpixel.shatteredpixeldungeon.";
    // Rewards outside Generator.Category (quest items, fixed supplies, room rewards).
    private static final String[] EXTRA = {
            "items.Amulet", "items.Ankh",
            "items.EnergyCrystal", "items.Honeypot",
            "items.Honeypot$ShatteredPot", "items.KingsCrown",
            "items.Stylus", "items.TengusMask",
            "items.Torch", "items.bags.HikingBackpack",
            "items.bombs.Bomb", "items.bombs.Bomb$DoubleBomb",
            "items.food.ChargrilledMeat", "items.food.SmallRation",
            "items.keys.CrystalKey", "items.keys.GoldenKey",
            "items.keys.IronKey", "items.keys.WornKey",
            "items.quest.CeremonialCandle", "items.quest.CorpseDust",
            "items.quest.Embers", "items.quest.GooBlob",
            "items.quest.MetalShard", "items.remains.BowFragment",
            "items.remains.CloakScrap", "items.remains.SealShard",
            "items.scrolls.exotic.ScrollOfMetamorphosis", "items.spells.Alchemize",
            "items.spells.RubbingsTome", "items.trinkets.TrinketCatalyst",
            "items.wands.WandOfRegrowth$Dewcatcher$Seed", "items.wands.WandOfRegrowth$Seedpod$Seed",
            "items.weapon.missiles.darts.BlindingDart",
            "plants.BlandfruitBush$Seed"
    };

    private static final List<Class<?>> items = new ArrayList<>();
    private static PrintWriter out;

    private static String key(Class<?> type) {
        return type.getName().substring(PREFIX.length());
    }

    private static int id(Class<?> type) {
        if (type == null) return 0;
        int index = items.indexOf(type);
        if (index < 0) throw new IllegalArgumentException(type.getName());
        return index;
    }

    private static int weight(float w) {
        if (w != (int) w || w < 0 || w > 255) throw new IllegalStateException("Invalid weight: " + w);
        return (int) w;
    }

    static String weights(float[] ws) {
        if (ws == null) return "&[]";
        int[] values = new int[ws.length];
        for (int i = 0; i < ws.length; i++) values[i] = weight(ws[i]);
        return "&" + Arrays.toString(values);
    }

    private static <T> void emit(String name, String type, T[] rows, Function<T, ?> value) {
        String body = Arrays.stream(rows).map(value).map(Object::toString).collect(Collectors.joining(","));
        out.printf("pub const %s: [%s; %d] = [%s];%n", name, type, rows.length, body);
    }

    private static void secret(String prefix, Map<? extends Class<?>, ? extends Number> weights) {
        if (weights.values().stream().filter(v -> v.floatValue() > 0).count() < 3)
            throw new IllegalStateException("Secret room needs three distinct rewards: " + prefix);
        emit(prefix + "S", "u16", weights.keySet().toArray(new Class<?>[0]), Export::id);
        emit(prefix + "W", "u8", weights.values().toArray(new Number[0]), v -> weight(v.floatValue()));
    }

    private static void profiles() throws Exception {
        Method talents = HeroRandomizer.class.getDeclaredMethod("randomClassTalentPool", int.class);
        Method subs = HeroRandomizer.class.getDeclaredMethod("subClassChoiceCount", HeroClass.class);
        Method abilities = HeroRandomizer.class.getDeclaredMethod("armorAbilityChoiceCount", HeroClass.class);
        Field salt = HeroRandomizer.class.getDeclaredField("RANDOMIZER_SEED");
        talents.setAccessible(true);
        subs.setAccessible(true);
        abilities.setAccessible(true);
        salt.setAccessible(true);
        int[] sizes = new int[Talent.MAX_TALENT_TIERS];
        for (int i = 0; i < sizes.length; i++) sizes[i] = ((List<?>) talents.invoke(null, i + 1)).size();
        out.printf("pub const SHUFFLES: [usize; %d] = %s;%n", sizes.length, Arrays.toString(sizes));
        out.printf("pub const PROFILE_SEED: u64 = %d;%n", salt.getLong(null));
        out.printf("pub const RAT_KING: usize = %d;%n", HeroClass.RATKING.ordinal());
        out.printf("pub const CHOICES: [(usize,usize); %d] = [", HeroClass.values().length);
        for (HeroClass hero : HeroClass.values()) {
            out.printf("(%d,%d),", subs.invoke(null, hero), abilities.invoke(null, hero));
        }
        out.println("];");
    }

    private static void writeCatalog(Path tables, Path catalog, Path sources, Class<?>[] rows,
                                     List<Class<?>> effects) throws Exception {
        // Both halves must come from the same rule tables and native implementation.
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(Files.readAllBytes(tables));
        try (Stream<Path> files = Files.list(sources)) {
            for (Path source : files.filter(f -> f.toString().endsWith(".rs")).sorted().toArray(Path[]::new)) {
                digest.update(Files.readAllBytes(source));
            }
        }
        long revision = ByteBuffer.wrap(digest.digest()).getLong();
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(tables, StandardOpenOption.APPEND))) {
            writer.printf("pub const REVISION: i64 = %d;%n", revision);
            if (writer.checkError()) throw new IllegalStateException("Cannot write SeedLens revision");
        }
        Files.createDirectories(catalog.getParent());
        try (DataOutputStream data = new DataOutputStream(Files.newOutputStream(catalog))) {
            data.writeInt(ContentPlan.VERSION);
            data.writeLong(revision);
            data.writeInt(rows.length);
            for (Class<?> t : rows) data.writeUTF(t == null ? "" : t.getName());
            data.writeInt(effects.size());
            for (Class<?> t : effects) data.writeUTF(t == null ? "" : t.getName());
            data.writeInt(HeroClass.values().length);
            for (HeroClass hero : HeroClass.values()) data.writeUTF(hero.name());
        }
    }

    public static void main(String[] args) throws Exception {
        Game.version = args[1];
        // Potion and scroll tables initialize the item atlas. No scene or saves are needed.
        GdxNativesLoader.load();
        Gdx.files = (com.badlogic.gdx.Files) Proxy.newProxyInstance(Export.class.getClassLoader(),
                new Class<?>[]{com.badlogic.gdx.Files.class}, (proxy, method, params) ->
                        new FileHandle(Paths.get(args[2], (String) params[0]).toFile()));
        if (ContentPlan.VERSION != 6) throw new IllegalStateException("SeedLens requires generation v6");
        Category[] categories = Category.values();
        LinkedHashSet<Class<?>> types = new LinkedHashSet<>();
        for (String name : EXTRA) types.add(Class.forName(PREFIX + name, false, Export.class.getClassLoader()));
        types.addAll(TippedDart.types.values());
        for (Category c : categories) {
            if (c.classes != null) types.addAll(Arrays.asList(c.classes));
        }
        for (HeroClass h : HeroClass.values()) if (h.initialArtifact != null) types.add(h.initialArtifact);
        types.addAll(SecretLaboratoryRoom.potionWeights().keySet());
        types.addAll(SecretLibraryRoom.scrollWeights().keySet());
        types.addAll(ExoticPotion.regToExo.values());
        types.addAll(ExoticScroll.regToExo.values());

        // Reserve zero for "no artifact / no exotic"; it must never alias a real drop.
        items.add(null);
        items.addAll(types);
        Class<?>[] rows = items.toArray(new Class<?>[0]);
        Class<?>[] we = Stream.of(Weapon.Enchantment.common, Weapon.Enchantment.uncommon,
                Weapon.Enchantment.rare, Weapon.Enchantment.curses).flatMap(Arrays::stream).toArray(Class<?>[]::new);
        Class<?>[] gl = Stream.of(Armor.Glyph.common, Armor.Glyph.uncommon, Armor.Glyph.rare,
                Armor.Glyph.curses).flatMap(Arrays::stream).toArray(Class<?>[]::new);
        List<Class<?>> fx = Stream.concat(Arrays.stream(we), Arrays.stream(gl)).collect(Collectors.toList());
        if (fx.size() != new LinkedHashSet<>(fx).size()) throw new IllegalStateException("Duplicate effect");
        fx.add(0, null);
        if (fx.size() > 256 || rows.length > 65535 || categories.length > 31)
            throw new IllegalStateException("SeedLens item, effect or category ID exceeds native representation");
        Field initial = Category.class.getDeclaredField("initialProbs");
        initial.setAccessible(true);
        Files.createDirectories(Paths.get(args[0]).getParent());
        try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(Paths.get(args[0])))) {
            out = writer;
            for (Class<?> t : types) {
                String simple = key(t).substring(key(t).lastIndexOf('.') + 1).replace("$", "");
                if (simple.endsWith("Seed") && simple.startsWith("WandOfRegrowth")) simple = simple.substring(14);
                out.printf("pub const %s: u16 = %d;%n", simple, id(t));
            }
            int max = 0;
            List<String> base = new ArrayList<>();
            for (Category c : categories) {
                out.printf("pub const %s: usize = %d;%n", c.name(), c.ordinal());
                float[] p = (float[]) initial.get(c);
                if (p != null && (c.classes == null || p.length != c.classes.length
                        || c.defaultProbs2 != null && c.defaultProbs2.length != p.length))
                    throw new IllegalStateException("Category classes/weights mismatch: " + c);
                if (p != null) max = Math.max(max, p.length);
                base.add(weights(p));
            }
            out.printf("pub const MAX_DECK: usize = %d;%n", max);
            out.printf("pub const BASE: [&[u8]; %d] = %s;%n", categories.length, base);
            emit("IDS", "&[u16]", categories, c -> c.classes == null ? "&[]" :
                    "&" + Arrays.toString(Arrays.stream(c.classes).mapToInt(Export::id).toArray()));
            emit("SECOND", "&[u8]", categories, c -> weights(c.defaultProbs2));
            emit("TOTAL", "&[u8]", categories, c -> weights(c.defaultProbsTotal));
            emit("SEEDED", "bool", categories, c -> c.defaultProbs != null);
            emit("GENA", "u8", categories, c -> weight(c.firstProb));
            emit("GENB", "u8", categories, c -> weight(c.secondProb));
            emit("GENDEF", "u8", categories, c -> weight(c.firstProb + c.secondProb));
            emit("BUCKETS", "usize", Arrays.stream(categories).filter(c -> c.firstProb + c.secondProb > 0)
                    .toArray(Category[]::new), Category::ordinal);
            emit("WEAPONS", "usize", Generator.wepTiers, Category::ordinal);
            emit("MISSILES", "usize", Generator.misTiers, Category::ordinal);
            emit("CLAIM", "u16", HeroClass.values(), h -> id(h.initialArtifact));
            emit("CLAIM_SLOT", "i32", HeroClass.values(), h -> h.initialArtifact == null ? -1
                    : Arrays.asList(Category.ARTIFACT.classes).indexOf(h.initialArtifact));
            emit("WE", "u8", we, fx::indexOf);
            emit("GL", "u8", gl, fx::indexOf);
            emit("BAD", "bool", fx.toArray(new Class<?>[0]), t -> Arrays.asList(Weapon.Enchantment.curses).contains(t)
                    || Arrays.asList(Armor.Glyph.curses).contains(t));
            emit("KIND", "u8", rows, Export::kind);
            emit("DART_FOR_SEED", "u16", rows, t -> id(TippedDart.types.get(t)));
            emit("QTY", "u8", rows, t -> t != null && MissileWeapon.class.isAssignableFrom(t)
                    ? MissileWeapon.defaultQuantity(t) : 1);
            emit("CAPS", "u8", rows, t -> t != null && Artifact.class.isAssignableFrom(t)
                    ? Artifact.levelCap(t) : 0);
            emit("EXOTIC", "u16", rows, t -> id(ExoticScroll.regToExo.containsKey(t)
                    ? ExoticScroll.regToExo.get(t) : ExoticPotion.regToExo.get(t)));
            secret("POT", SecretLaboratoryRoom.potionWeights());
            secret("SCR", SecretLibraryRoom.scrollWeights());
            emit("ITEMS", "&str", rows, t -> '"' + (t == null ? "" : key(t)) + '"');
            emit("EFFECTS", "&str", fx.toArray(new Class<?>[0]), t -> '"' + (t == null ? "" : key(t)) + '"');
            emit("HEROES", "&str", HeroClass.values(), h -> '"' + h.name() + '"');
            Rules.write(out);
            profiles();
            if (out.checkError()) throw new IllegalStateException("Failed to write generation tables");
        }
        writeCatalog(Paths.get(args[0]), Paths.get(args[3]), Paths.get(args[4]), rows, fx);
    }

    private static int kind(Class<?> type) {
        if (type == null) return 0;
        if (MissileWeapon.class.isAssignableFrom(type)) return Category.MISSILE.ordinal();
        if (Weapon.class.isAssignableFrom(type)) return Category.WEAPON.ordinal();
        if (Potion.class.isAssignableFrom(type)) return Category.POTION.ordinal();
        if (Scroll.class.isAssignableFrom(type)) return Category.SCROLL.ordinal();
        if (Bomb.class.isAssignableFrom(type)) return Category.values().length;
        for (Category c : Category.values()) {
            if (c.classes != null && Arrays.asList(c.classes).contains(type)) return c.ordinal();
        }
        return 0;
    }
}
