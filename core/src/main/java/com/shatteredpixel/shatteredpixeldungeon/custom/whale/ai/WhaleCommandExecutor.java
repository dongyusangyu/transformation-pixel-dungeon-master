package com.shatteredpixel.shatteredpixeldungeon.custom.whale.ai;

import java.util.function.BooleanSupplier;

/** Caller is the game thread; network callbacks never see the executor's World. */
public final class WhaleCommandExecutor {
    private WhaleCommandExecutor() {}

    public interface World extends WhaleCommandRules.Context {
        /** Apply the primary action and its optional mode change together after revalidation and claim. */
        boolean implement(WhaleCommandRules.Intent intent);
    }

    public static boolean commit(World world, WhaleCommandRules.Intent intent, BooleanSupplier claim) {
        return WhaleCommandRules.revalidate(world, intent) && claim.getAsBoolean() && world.implement(intent);
    }
}
