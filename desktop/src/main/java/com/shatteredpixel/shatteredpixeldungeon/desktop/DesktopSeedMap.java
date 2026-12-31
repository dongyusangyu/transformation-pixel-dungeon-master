package com.shatteredpixel.shatteredpixeldungeon.desktop;

import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedMap;
import com.shatteredpixel.shatteredpixeldungeon.custom.seedfinder.SeedMapWorker;
import com.watabou.noosa.Game;

import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;

/** Isolate game and Noosa statics, sharing only the platform and libGDX assets. */
final class DesktopSeedMap implements SeedMap.Loader {
    private Method generate;

    @Override public synchronized byte[] generate(long seed, int depth, int hero, boolean random,
                                                  int challenges) throws Exception {
        if (generate == null) {
            URL[] roots = {SeedMapWorker.class.getProtectionDomain().getCodeSource().getLocation(),
                    Game.class.getProtectionDomain().getCodeSource().getLocation()};
            ClassLoader isolated = new URLClassLoader(roots, getClass().getClassLoader()) {
                @Override protected synchronized Class<?> loadClass(String name, boolean resolve)
                        throws ClassNotFoundException {
                    if (!name.startsWith("com.shatteredpixel.") && !name.startsWith("com.watabou."))
                        return super.loadClass(name, resolve);
                    Class<?> type = findLoadedClass(name);
                    if (type == null) type = findClass(name);
                    if (resolve) resolveClass(type);
                    return type;
                }
            };
            generate = isolated.loadClass(SeedMapWorker.class.getName()).getMethod("generate",
                    long.class, int.class, int.class, boolean.class, int.class);
        }
        return (byte[]) generate.invoke(null, seed, depth, hero, random, challenges);
    }
}
