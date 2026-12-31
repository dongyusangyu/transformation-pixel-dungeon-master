package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import com.badlogic.gdx.Preferences;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ArmoredStatue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.tiles.*;
import com.watabou.noosa.Game;
import com.watabou.utils.GameSettings;
import com.watabou.utils.Random;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.reflect.Proxy;

/** Called only inside the dedicated preview process or desktop child loader. */
public final class SeedMapWorker {
    public static synchronized byte[] generate(long seed, int depth, int hero, boolean random,
                                                 int challenges) throws IOException {
        if (Game.instance != null || depth < 1 || depth > 25) throw new IllegalStateException();
        Game.version = "seed-preview";
        GameSettings.set((Preferences) Proxy.newProxyInstance(Preferences.class.getClassLoader(),
                new Class<?>[]{Preferences.class}, (proxy, method, args) -> {
                    if (args != null && args.length > 0) {
                        if ("intro".equals(args[0])) return false;
                        if ("challenges".equals(args[0])) return challenges;
                        if (args.length == 2 && method.getName().startsWith("get")) return args[1];
                    }
                    return method.getReturnType() == boolean.class ? false : null;
                }));
        Runnable resume = Bones.suspend();
        try {
            Dungeon.level = null;
            Dungeon.seed = seed;
            Dungeon.depth = depth;
            Dungeon.branch = 0;
            Dungeon.challenges = challenges;
            Dungeon.rulesVersion = Dungeon.CURRENT_RULES_VERSION;
            Dungeon.generationVersion = ContentPlan.VERSION;
            Dungeon.generatedSupplyFloors = 0;
            Dungeon.LimitedDrops.reset();
            Actor.clear();
            Actor.resetNextID();
            Statistics.reset();
            Ghost.Quest.reset();
            Wandmaker.Quest.reset();
            Blacksmith.Quest.reset();
            Imp.Quest.reset();
            Random.resetGenerators();
            GenerationPlan.initialRun(seed, challenges, 0, ContentPlan.VERSION).apply();
            Dungeon.hero = new Hero();
            HeroClass type = HeroClass.values()[hero];
            Dungeon.hero.heroClass = type;
            Dungeon.hero.randomMode = random && type != HeroClass.RATKING;
            Dungeon.contentProfile = new ContentPlan.Profile(seed, challenges, type, Dungeon.hero.randomMode);
            Dungeon.level = Dungeon.newLevel();
            return encode(Dungeon.level);
        } finally {
            resume.run();
            Dungeon.level = null;
            Dungeon.hero = null;
            Dungeon.contentProfile = null;
            Actor.clear();
        }
    }

    private static byte[] encode(Level level) throws IOException {
        DungeonTileSheet.setupVariance(level.length(), Dungeon.seedCurDepth());
        int[] ground = new DungeonTerrainTilemap() { int[] cells() { return data; } }.cells();
        int[] decor = new TerrainFeaturesTilemap(level.plants, level.traps) { int[] cells() { return data; } }.cells();
        int[] walls = new DungeonWallsTilemap() { int[] cells() { return data; } }.cells();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeInt(level.width());
        out.writeInt(level.height());
        out.writeInt(level.entrance());
        out.writeInt(level.exit());
        out.writeUTF(level.tilesTex());
        out.writeUTF(EnvironmentVisualProfile.terrainFeaturesTexture(level.tilesTex()));
        for (int i = 0; i < level.length(); i++) {
            out.writeShort(level.discoverable[i] ? ground[i] : -1);
            out.writeShort(level.discoverable[i] ? decor[i] : -1);
            out.writeShort(level.discoverable[i] ? walls[i] : -1);
        }
        for (int i = 0; i < level.length(); i++) {
            if (level.map[i] == Terrain.SECRET_DOOR) mark(out, i, SeedMap.DOOR, -1, "");
            if (level.traps.get(i) != null && !level.traps.get(i).visible) mark(out, i, SeedMap.TRAP, -1, "");
            if (level.plants.get(i) != null) mark(out, i, SeedMap.PLANT, -1, "");
        }
        if (level instanceof RegularLevel) for (Room room : ((RegularLevel) level).rooms()) {
            if (room instanceof SpecialRoom) {
                int center = (room.left + room.right) / 2 + level.width() * ((room.top + room.bottom) / 2);
                mark(out, center, room instanceof SecretRoom ? SeedMap.SECRET : SeedMap.ROOM, -1, room.getClass().getName());
            }
        }
        for (Heap heap : level.heaps.valueList()) {
            for (Item item : heap.items) item(out, heap.pos, SeedMap.HEAP, item);
        }
        for (Mob mob : level.mobs) {
            if (mob instanceof Mimic && ((Mimic) mob).items != null) {
                for (Item item : ((Mimic) mob).items) item(out, mob.pos, SeedMap.MIMIC, item);
            } else if (mob instanceof Statue) {
                item(out, mob.pos, SeedMap.STATUE, ((Statue) mob).weapon());
                if (mob instanceof ArmoredStatue) item(out, mob.pos, SeedMap.STATUE, ((ArmoredStatue) mob).armor());
            } else if (mob instanceof NPC) {
                mark(out, mob.pos, SeedMap.NPC, -1, mob.getClass().getName());
            }
        }
        return bytes.toByteArray();
    }

    private static void item(DataOutputStream out, int cell, int kind, Item item) throws IOException {
        if (item == null) return;
        if (item.generationSources().isEmpty()) mark(out, cell, kind, item.image(), "");
        for (Item.GenerationSource source : item.generationSources()) mark(out, cell, kind, item.image(), source.id);
    }

    private static void mark(DataOutputStream out, int cell, int kind, int image, String source) throws IOException {
        out.writeInt(cell);
        out.writeByte(kind);
        out.writeInt(image);
        out.writeUTF(source);
    }
}
