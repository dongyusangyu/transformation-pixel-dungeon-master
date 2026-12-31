package com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Only plain data crosses the process/class loader boundary. */
public final class SeedMap {
    public interface Loader {
        byte[] generate(long seed, int depth, int hero, boolean random, int challenges) throws Exception;
    }
    public static Loader loader;

    static final int DOOR = 1, TRAP = 2, ROOM = 3, SECRET = 4, HEAP = 5, MIMIC = 6,
            STATUE = 7, NPC = 8, PLANT = 9;
    final int width, height, entrance, exit;
    final String tiles, features;
    final short[] ground, decor, walls;
    final List<Mark> marks = new ArrayList<>();

    static final class Mark {
        final int cell, kind, image;
        final String source;
        Mark(DataInputStream in) throws IOException {
            cell = in.readInt();
            kind = in.readByte();
            image = in.readInt();
            source = in.readUTF();
        }
    }

    public SeedMap(byte[] data) throws IOException {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            width = in.readInt();
            height = in.readInt();
            entrance = in.readInt();
            exit = in.readInt();
            tiles = in.readUTF();
            features = in.readUTF();
            ground = new short[width * height];
            decor = new short[ground.length];
            walls = new short[ground.length];
            for (int i = 0; i < ground.length; i++) {
                ground[i] = in.readShort();
                decor[i] = in.readShort();
                walls[i] = in.readShort();
            }
            while (in.available() > 0) marks.add(new Mark(in));
        }
    }
}
