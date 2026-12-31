package com.shatteredpixel.shatteredpixeldungeon.android;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.android.DefaultAndroidFiles;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedMap;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedMapWorker;

import java.io.IOException;

/** Private on-demand process; never installs an activity or runs a game scene. */
public final class SeedMapProvider extends ContentProvider {
    static SeedMap.Loader loader(Context context) {
        Uri uri = Uri.parse("content://" + context.getPackageName() + ".seedmap");
        return (seed, depth, hero, random, challenges) -> {
            Bundle args = new Bundle();
            args.putLong("seed", seed);
            args.putInt("depth", depth);
            args.putInt("hero", hero);
            args.putBoolean("random", random);
            args.putInt("challenges", challenges);
            Bundle result = context.getContentResolver().call(uri, "generate", null, args);
            if (result == null || result.getByteArray("map") == null) throw new IOException();
            return result.getByteArray("map");
        };
    }

    @Override public boolean onCreate() {
        System.loadLibrary("gdx");
        Gdx.files = new DefaultAndroidFiles(getContext().getAssets(), new ContextWrapper(getContext()), false);
        return true;
    }

    @Override public Bundle call(String method, String arg, Bundle args) {
        if (!"generate".equals(method) || args == null) return null;
        try {
            Bundle result = new Bundle();
            result.putByteArray("map", SeedMapWorker.generate(args.getLong("seed"), args.getInt("depth"),
                    args.getInt("hero"), args.getBoolean("random"), args.getInt("challenges")));
            return result;
        } catch (IOException | RuntimeException | LinkageError e) {
            android.util.Log.e("SeedMap", "Map preview failed", e);
            return null;
        }
    }

    @Override public Cursor query(Uri uri, String[] fields, String selection, String[] args, String order) { return null; }
    @Override public String getType(Uri uri) { return null; }
    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException(); }
    @Override public int delete(Uri uri, String selection, String[] args) { throw new UnsupportedOperationException(); }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { throw new UnsupportedOperationException(); }
}
