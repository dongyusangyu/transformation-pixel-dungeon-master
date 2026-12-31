import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.items.ContentRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.TippedDart;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.*;

import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Build-only adapter. Game tables own selection; Rust owns the corresponding reward procedures. */
final class Rules {
    private static final Map<Class<?>, String> RECIPES = new HashMap<>();
    static {
        RECIPES.put(RingRoom.class, "RingPile");
        RECIPES.put(RitualRoom.class, "Ritual");
        RECIPES.put(PlantsRoom.class, "Plants");
        RECIPES.put(GrassyGraveRoom.class, "Grave");
        RECIPES.put(StudyRoom.class, "Study");
        RECIPES.put(SuspiciousChestRoom.class, "Suspicious");
        RECIPES.put(CryptRoom.class, "Crypt");
        RECIPES.put(PoolRoom.class, "Pool");
        RECIPES.put(ArmoryRoom.class, "Armory");
        RECIPES.put(SentryRoom.class, "Sentry");
        RECIPES.put(StatueRoom.class, "Statue");
        RECIPES.put(CrystalVaultRoom.class, "Vault");
        RECIPES.put(CrystalChoiceRoom.class, "Choice");
        RECIPES.put(SacrificeRoom.class, "Sacrifice");
        RECIPES.put(RunestoneRoom.class, "Runestone");
        RECIPES.put(GardenRoom.class, "Garden");
        RECIPES.put(LibraryRoom.class, "Library");
        RECIPES.put(StorageRoom.class, "Storage");
        RECIPES.put(TreasuryRoom.class, "Treasury");
        RECIPES.put(MagicWellRoom.class, "Well");
        RECIPES.put(ToxicGasRoom.class, "Gas");
        RECIPES.put(MagicalFireRoom.class, "Fire");
        RECIPES.put(TrapsRoom.class, "Traps");
        RECIPES.put(CrystalPathRoom.class, "Path");
        RECIPES.put(SecretGardenRoom.class, "SGarden");
        RECIPES.put(SecretLaboratoryRoom.class, "SLab");
        RECIPES.put(SecretLibraryRoom.class, "SLibrary");
        RECIPES.put(SecretLarderRoom.class, "Larder");
        RECIPES.put(SecretRunestoneRoom.class, "SStone");
        RECIPES.put(SecretArtilleryRoom.class, "Artillery");
        RECIPES.put(SecretChestChasmRoom.class, "Chasm");
        RECIPES.put(SecretHoneypotRoom.class, "Honey");
        RECIPES.put(SecretHoardRoom.class, "Hoard");
        RECIPES.put(SecretMazeRoom.class, "Maze");
        RECIPES.put(SecretSummoningRoom.class, "Summon");
    }

    private static Object field(Class<?> owner, String name) throws ReflectiveOperationException {
        Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    @SuppressWarnings("unchecked")
    private static List<Class<?>> pool(Class<?> owner, String name) throws ReflectiveOperationException {
        return (List<Class<?>>) field(owner, name);
    }

    private static String room(Class<?> type) {
        String recipe = RECIPES.get(type);
        if (ContentRewards.supports(type)) {
            if (recipe != null) return "crate::rooms::Room::" + recipe;
        } else if (recipe == null) {
            if (type == WeakFloorRoom.class) return "crate::rooms::Room::Weak";
            if (type == SecretWellRoom.class) return "crate::rooms::Room::SWell";
            if (StandardRoom.class.isAssignableFrom(type)) return "crate::rooms::Room::Ground";
        }
        throw new IllegalStateException("Check ContentRewards and SeedLens room recipe for " + type.getName());
    }

    // Power-of-two scaling keeps the same float rounding as Java's roll * sum.
    private static int[] slots(float[] weights) {
        for (int scale = 1; scale <= 4096; scale *= 2) {
            int size = 0;
            boolean exact = true;
            for (float weight : weights) {
                float n = weight * scale;
                if (!(n >= 0 && n <= 4096 - size)) throw new IllegalStateException("Invalid or oversized weighted table");
                if (n != (int) n) exact = false;
                size += (int) n;
            }
            if (!exact) continue;
            if (size == 0) throw new IllegalStateException("Empty weighted table");
            int[] result = new int[size];
            int start = 0;
            for (int i = 0; i < weights.length; i++) {
                int end = start + (int) (weights[i] * scale);
                Arrays.fill(result, start, end, i);
                start = end;
            }
            return result;
        }
        throw new IllegalStateException("Cannot expand weights exactly: " + Arrays.toString(weights));
    }

    private static void counts(PrintWriter out, Class<?> owner, String name) throws Exception {
        int[] min = (int[]) field(owner, "MIN_COUNTS");
        float[][] chances = (float[][]) field(owner, "COUNT_CHANCES");
        out.printf("pub static %s: [(usize, usize, &[u8]); 5] = [", name);
        for (int i = 0; i < min.length; i++)
            out.printf("(%d,%d,&%s),", min[i], chances[i].length, Arrays.toString(slots(chances[i])));
        out.println("];");
    }

    private static int group(Class<?> type, List<Class<?>> potions) {
        return (SpecialRoom.CRYSTAL_KEY_SPECIALS.contains(type) ? 1 : 0) | (potions.contains(type) ? 2 : 0);
    }

    private static void rooms(PrintWriter out) throws Exception {
        counts(out, StandardRoom.class, "STANDARD_COUNTS");
        counts(out, SpecialRoom.class, "SPECIAL_COUNTS");
        List<Class<?>> rooms = pool(StandardRoom.class, "rooms");
        float[][] chances = (float[][]) field(StandardRoom.class, "chances");
        out.println("pub static STANDARD: [&[crate::rooms::Room]; 25] = [");
        for (int depth = 1; depth <= 25; depth++) {
            float[] row = chances[depth];
            if (row.length != rooms.size()) throw new IllegalStateException("StandardRoom weights at depth " + depth);
            out.print("&[");
            for (int slot : slots(row)) out.print(room(rooms.get(slot)) + ",");
            out.println("],");
        }
        out.println("];");

        List<Class<?>> potions = pool(SpecialRoom.class, "POTION_SPAWN_ROOMS");
        for (String name : new String[]{"EQUIP_SPECIALS", "CONSUMABLE_SPECIALS"}) {
            List<Class<?>> slots = pool(SpecialRoom.class, name);
            out.printf("pub const %s: [(crate::rooms::Room,u8); %d] = [", name, slots.size());
            for (Class<?> type : slots) out.printf("(%s,%d),", room(type), group(type, potions));
            out.println("];");
        }
        out.printf("pub const PIT_GROUP: u8 = %d;%n", group(PitRoom.class, potions));
        out.printf("pub const LAB_GROUP: u8 = %d;%n", group(LaboratoryRoom.class, potions));
        List<Class<?>> secrets = pool(SecretRoom.class, "ALL_SECRETS");
        out.printf("pub const SECRETS: [crate::rooms::Room; %d] = [", secrets.size());
        for (Class<?> type : secrets) out.print(room(type) + ",");
        out.println("];");
        out.printf("pub const SECRET_QUOTA: [f32; 5] = %s;%n",
                Arrays.toString((float[]) field(SecretRoom.class, "baseRegionSecrets")));
    }

    private static void bounds(PrintWriter out, String name, Class<?>[]... groups) {
        int[] ends = new int[groups.length + 1];
        for (int i = 0; i < groups.length; i++) {
            if (groups[i].length == 0) throw new IllegalStateException("Empty effect group: " + name);
            ends[i + 1] = ends[i] + groups[i].length;
        }
        out.printf("pub const %s: [usize; 5] = %s;%n", name, Arrays.toString(ends));
    }

    private static int labels(Class<?> type, String name, Category category) throws Exception {
        int n = ((Map<?, ?>) field(type, name)).size();
        if (n < category.classes.length) throw new IllegalStateException("Missing labels for " + category);
        return n;
    }

    private static int tierRow(List<String> rows, float[] weights) {
        String key = "&" + Arrays.toString(slots(weights));
        if (!rows.contains(key)) rows.add(key);
        return rows.indexOf(key);
    }

    // Region can differ from depth / 5 for rooms offering better equipment and the smith.
    private static void tiers(PrintWriter out) throws Exception {
        Method weapon = Generator.class.getDeclaredMethod("weaponTierProbs", int.class, int.class, int.class, boolean.class);
        Method armor = Generator.class.getDeclaredMethod("armorTierProbs", int.class, int.class, int.class, boolean.class, float[].class);
        Method missile = Generator.class.getDeclaredMethod("availableMissileTier", int.class);
        weapon.setAccessible(true);
        armor.setAccessible(true);
        missile.setAccessible(true);
        List<String> rows = new ArrayList<>();
        int[] last = new int[Generator.wepTiers.length];
        int[] missiles = new int[last.length];
        for (int i = 0; i < last.length; i++) missiles[i] = (int) missile.invoke(null, i);
        out.printf("pub const MISSILE_TIERS: [usize; %d] = %s;%n", last.length, Arrays.toString(missiles));
        out.println("pub static TIERS: [[[(u8,u8); 5]; 25]; 2] = [");
        for (boolean random : new boolean[]{false, true}) {
            out.println("[");
            for (int depth = 1; depth <= 25; depth++) {
                out.print("[");
                for (int region = 0; region < 5; region++) {
                    float[] w = (float[]) weapon.invoke(null, region, depth, 0, random);
                    float[] a = (float[]) armor.invoke(null, region, depth, 0, random, Category.ARMOR.probs);
                    if (w.length != last.length || a.length > Category.ARMOR.classes.length)
                        throw new IllegalStateException("Equipment tier count mismatch");
                    out.printf("(%d,%d),", tierRow(rows, w), tierRow(rows, a));
                    if (!random && region >= depth / 5 && depth % 5 != 0) {
                        for (int i = 0; i < w.length; i++) if (w[i] > 0) last[i] = depth;
                    }
                }
                out.println("],");
            }
            out.println("],");
        }
        out.println("];");
        out.printf("pub static TIER_ROWS: [&[u8]; %d] = %s;%n", rows.size(), rows);
        out.printf("pub const LAST_WEAPON: [u8; %d] = %s;%n", last.length, Arrays.toString(last));
    }

    static void write(PrintWriter out) throws Exception {
        rooms(out);
        tiers(out);
        float[] seeds = Category.SEED.defaultProbsTotal != null ? Category.SEED.defaultProbsTotal : Category.SEED.defaultProbs;
        boolean canTip = false;
        for (int i = 0; i < seeds.length; i++) {
            if (seeds[i] > 0 && TippedDart.types.containsKey(Category.SEED.classes[i])) canTip = true;
        }
        if (!canTip) throw new IllegalStateException("No drawable seed can supply shop darts");
        out.printf("pub const SEED_DRAW: &[usize] = &%s;%n", Arrays.toString(slots(seeds)));
        bounds(out, "WE_BOUNDS", Weapon.Enchantment.common, Weapon.Enchantment.uncommon,
                Weapon.Enchantment.rare, Weapon.Enchantment.curses);
        bounds(out, "GL_BOUNDS", Armor.Glyph.common, Armor.Glyph.uncommon, Armor.Glyph.rare, Armor.Glyph.curses);
        out.printf("pub const LABELS: [(usize,usize); 3] = [(%d,%d),(%d,%d),(%d,%d)];%n",
                labels(Scroll.class, "runes", Category.SCROLL), Category.SCROLL.classes.length,
                labels(Potion.class, "colors", Category.POTION), Category.POTION.classes.length,
                labels(Ring.class, "gems", Category.RING), Category.RING.classes.length);
        Method scrolls = Generator.class.getDeclaredMethod("scrollDefaults", int.class);
        scrolls.setAccessible(true);
        if (!Arrays.equals((float[]) scrolls.invoke(null, 0), Category.SCROLL.defaultProbs))
            throw new IllegalStateException("Normal scroll defaults disagree with Generator.SCROLL");
        float[] harsh = (float[]) scrolls.invoke(null, Challenges.NO_SCROLLS | Challenges.HARSH_ENVIRONMENT);
        if (harsh.length != Category.SCROLL.classes.length) throw new IllegalStateException("Scroll deck size");
        out.printf("pub const HARSH: &[u8] = %s;%n", Export.weights(harsh));
        for (int i = 0; i < harsh.length; i++) harsh[i] += Category.SCROLL.defaultProbs2[i];
        out.printf("pub const HARSH_TOTAL: &[u8] = %s;%n", Export.weights(harsh));
    }
}
