package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.QuestGenerationState;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.RatKingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.DemonSpawnerRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.PitRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.ShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Selects v6 main-dungeon room and quest sources using only owned progress and randomness.
 * Fixed boss supplies, encounter drops, bones and layout-only rooms are not enumerated here.
 * An imp task selection makes its future shop eligible; it does not assert quest completion.
 */
public final class ContentSources {
    public static final int CONTENT_VERSION = ContentPlan.VERSION;

    private ContentSources() { }

    public static final class Selection {
        public final Level.Feeling feeling;
        public final List<Class<?>> standards;
        public final List<Class<?>> specials;
        public final List<Class<?>> secrets;
        public final Map<Class<?>, QuestGenerationState> quests;

        private Selection(Level.Feeling feeling, List<Class<?>> standards, List<Class<?>> specials,
                List<Class<?>> secrets, Map<Class<?>, QuestGenerationState> quests) {
            this.feeling = feeling;
            this.standards = Collections.unmodifiableList(new ArrayList<>(standards));
            this.specials = Collections.unmodifiableList(new ArrayList<>(specials));
            this.secrets = Collections.unmodifiableList(new ArrayList<>(secrets));
            this.quests = Collections.unmodifiableMap(new LinkedHashMap<>(quests));
        }
    }

    /** Advances source pools and quest progress, but never constructs rooms or draws rewards. */
    public static Selection select(GenerationPlan.Context context, int challenges, GenerationPlan.Run state,
            java.util.Random rng) {
        if (context == null || context.generationVersion != CONTENT_VERSION || context.branch != 0
                || context.depth < 1 || context.depth > 25 || state == null || rng == null) {
            throw new IllegalArgumentException("Version 6 main dungeon context, owned state and RNG are required");
        }

        int depth = context.depth;
        List<Class<?>> standards = new ArrayList<>();
        List<Class<?>> specials = new ArrayList<>();
        List<Class<?>> secrets = new ArrayList<>();
        Map<Class<?>, QuestGenerationState> quests = new LinkedHashMap<>();

        if (depth % 5 == 0) {
            // Only the sewer boss has ordinary source slots and a rat king treasury.
            if (depth == 5) {
                for (int slot = 0; slot < 3; slot++) standards.add(StandardRoom.selectRoom(depth, rng));
                secrets.add(RatKingRoom.class);
            }
            return new Selection(Level.Feeling.NONE, standards, specials, secrets, quests);
        }

        Level.Feeling feeling = depth == 1 ? Level.Feeling.NONE
                : new GenerationPlan.Atmosphere(challenges, 0f, 0f, null, null).next(context.seed, rng);
        boolean large = feeling == Level.Feeling.LARGE;
        int count = StandardRoom.roomCount(depth / 5, large, rng);
        if (large) count = (int) Math.ceil(count * 1.5f);
        for (int slot = 0; slot < count; slot++) standards.add(StandardRoom.selectRoom(depth, rng));

        if (depth == 6 || depth == 11 || depth == 16) specials.add(ShopRoom.class);
        count = SpecialRoom.roomCount(depth / 5, large, rng) + (large ? 1 : 0);
        state.specialRooms.initForFloor(depth, rng);
        for (int slot = 0; slot < count; slot++) {
            Class<?> type = state.specialRooms.nextRoom(depth, (depth + 1) % 5 == 0, rng);
            specials.add(type);
            if (type == PitRoom.class) count++;
        }

        count = state.secretRooms.secretsForFloor(depth, rng) + (feeling == Level.Feeling.SECRETS ? 1 : 0);
        for (int slot = 0; slot < count; slot++) secrets.add(state.secretRooms.nextRoom(rng));
        if (depth > 20) specials.add(DemonSpawnerRoom.class);

        QuestGenerationState.State progress = state.quests;
        if (depth < 5) {
            addQuest(quests, Ghost.class, progress.selectNpc(Ghost.class, depth, context.branch, rng, event -> { }));
        } else if (depth < 10) {
            progress.selectRoom(Wandmaker.class, depth, context.branch, rng, event -> { });
            // Consume the pending room stage now; publish only the combined task event.
            addQuest(quests, Wandmaker.class,
                    progress.selectNpc(Wandmaker.class, depth, context.branch, rng, event -> { }));
        } else if (depth < 15) {
            addQuest(quests, BlacksmithRoom.class,
                    progress.selectRoom(BlacksmithRoom.class, depth, context.branch, rng, event -> { }));
        } else if (depth < 20) {
            if (progress.oldImpQuest) {
                addQuest(quests, Imp.class, progress.selectNpc(Imp.class, depth, context.branch, rng, event -> { }));
            } else {
                addQuest(quests, AmbitiousImpRoom.class,
                        progress.selectRoom(AmbitiousImpRoom.class, depth, context.branch, rng, event -> { }));
            }
        }

        return new Selection(feeling, standards, specials, secrets, quests);
    }

    private static void addQuest(Map<Class<?>, QuestGenerationState> quests, Class<?> source,
            QuestGenerationState event) {
        if (event.spawn) quests.put(source, event);
    }
}
