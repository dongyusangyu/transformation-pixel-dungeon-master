package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Ghost;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Wandmaker;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.Key;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.AmbitiousImpRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.BlacksmithRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.MassGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.GrassyGraveRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.PlantsRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RingRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.RitualRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StudyRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.SuspiciousChestRoom;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Value-only carrier contract for ContentPlan v6, indexed exactly like Source.rewards.
 * This table does not place anything; live consumers are admitted separately by ContentBuild.
 * GROUND includes loose pedestal rewards; it does not promise immediate accessibility.
 * CONTAINER describes the contained item, not a portable item such as a Honeypot.
 * These are base roles before carrier conversion; ContentContainers owns concrete variants,
 * monster-held rewards, carrier bonus loot and external support items where implemented.
 * CONTAINER does not disable mimic conversion or remove monster-carried rewards.
 * Choice/quest obtainability remains owned by Source.options and Source.conditional.
 */
public final class ContentCarriers {
    private ContentCarriers() { }

    public enum Role { GROUND, CONTAINER, PLANT, EQUIPMENT, SHOP, OFFER, DEFERRED }

    // Explicit whitelist: a newly supported reward recipe must receive a reviewed carrier rule.
    private static final Set<Class<?>> GROUND_ROOMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            StudyRoom.class, RitualRoom.class, RingRoom.class, ArmoryRoom.class,
            LaboratoryRoom.class, LibraryRoom.class, StorageRoom.class, RunestoneRoom.class,
            MagicWellRoom.class, MagicalFireRoom.class, CrystalPathRoom.class, SacrificeRoom.class,
            SecretHoneypotRoom.class, SecretLaboratoryRoom.class, SecretLibraryRoom.class,
            SecretArtilleryRoom.class, SecretRunestoneRoom.class, SecretHoardRoom.class,
            RatKingRoom.class, BlacksmithRoom.class,
            com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RitualSiteRoom.class,
            com.shatteredpixel.shatteredpixeldungeon.levels.rooms.quest.RotGardenRoom.class)));

    /** Immutable roles; no Room, Item or Level construction and no random source access. */
    public static List<Role> roles(ContentPlan.Source source) {
        Objects.requireNonNull(source, "source");
        int size = source.rewards.size();
        if (size == 0) return Collections.emptyList();
        switch (source.kind) {
            case OBJECTIVE:
                if (source.objective == null) throw unsupported(source);
                return Collections.nCopies(size, Role.DEFERRED);
            case NATURAL:
            case SUPPLY:
                return Collections.nCopies(size, Role.GROUND);
            case QUEST:
                if (source.carrier == Ghost.class || source.carrier == Wandmaker.class
                        || source.carrier == Imp.class || source.carrier == AmbitiousImpRoom.class
                        || source.carrier == BlacksmithRoom.class) {
                    // Includes the smith's conditional second batch, not only the current options.
                    return Collections.nCopies(size, Role.OFFER);
                }
                throw unsupported(source);
            case SHOP:
                if (source.carrier == ShopRoom.class || source.carrier == ImpShopRoom.class) {
                    return Collections.nCopies(size, Role.SHOP);
                }
                throw unsupported(source);
            case ROOM:
            case QUEST_ROOM:
                return roomRoles(source);
            default:
                throw unsupported(source);
        }
    }

    private static List<Role> roomRoles(ContentPlan.Source source) {
        Class<?> room = source.carrier;
        int size = source.rewards.size();
        if (GROUND_ROOMS.contains(room)) {
            // Sacrifice's fire eventually releases a loose reward; this is not an NPC offer.
            return Collections.nCopies(size, Role.GROUND);
        }
        if (room == PlantsRoom.class || room == SecretGardenRoom.class) {
            return Collections.nCopies(size, Role.PLANT);
        }
        if (room == GrassyGraveRoom.class || room == SuspiciousChestRoom.class
                || room == SecretSummoningRoom.class || room == SecretMazeRoom.class
                || room == PitRoom.class) {
            // SuspiciousChest's base reward belongs to its container; a later planned
            // mimic conversion must preserve that reward and any separately rolled bonus loot.
            // Pit's final crystal key joins the same skeleton heap as its other rewards.
            return Collections.nCopies(size, Role.CONTAINER);
        }

        List<Role> result = new ArrayList<>(Collections.nCopies(size, Role.GROUND));
        if (room == GardenRoom.class) {
            prefix(result, size - 1, Role.PLANT);
        } else if (room == SecretLarderRoom.class) {
            result.set(0, Role.PLANT); // Only the central blandfruit seed is planted; food is loose.
        } else if (room == StatueRoom.class) {
            prefix(result, size - 1, Role.EQUIPMENT); // Weapon, optional armor, then external door key.
        } else if (room == CryptRoom.class || room == TrapsRoom.class || room == SentryRoom.class
                || room == PoolRoom.class || room == ToxicGasRoom.class || room == MassGraveRoom.class) {
            prefix(result, size - 1, Role.CONTAINER);
            // Counter-potions and keys are final auxiliary slots, not inferred from item types.
            // MassGrave's final flame supply stays loose even after challenge conversion;
            // all preceding slots, including any randomly rolled potion, belong to remains.
        } else if (room == TreasuryRoom.class) {
            // Main rewards use the base CONTAINER role; ContentContainers owns the
            // heap/chest/mimic choice without changing these stable base-slot indices.
            // Optional six scattered coin piles and the final door key are loose.
            if (size != 3 && size != 4 && size != 9 && size != 10) {
                throw new IllegalArgumentException("Invalid treasury reward budget: " + size);
            }
            prefix(result, size - 1 - (size >= 9 ? 6 : 0), Role.CONTAINER);
        } else if (room == CrystalChoiceRoom.class) {
            // Consumables are loose behind a crystal door. Only the last non-key
            // candidate is inside a chest; one/two crystal keys and the iron key are loose.
            int hidden = size - 1;
            while (hidden >= 0 && Key.class.isAssignableFrom(source.rewards.get(hidden).type)) hidden--;
            if (hidden < 0) throw new IllegalArgumentException("Missing crystal-choice candidate");
            result.set(hidden, Role.CONTAINER);
        } else if (room == CrystalVaultRoom.class) {
            // Both candidates have a base crystal-container role; the second may still
            // become a mimic. Its variant and bonus loot require separate planning.
            // This role neither grants both alternatives nor puts keys inside a chest.
            prefix(result, 2, Role.CONTAINER);
        } else if (room == SecretChestChasmRoom.class) {
            prefix(result, 4, Role.CONTAINER); // Four locked chests, four loose keys, traversal potion.
        } else {
            throw unsupported(source);
        }
        return Collections.unmodifiableList(result);
    }

    private static void prefix(List<Role> roles, int count, Role role) {
        if (count < 0 || count > roles.size()) throw new IllegalArgumentException("Invalid carrier reward budget");
        Collections.fill(roles.subList(0, count), role);
    }

    private static IllegalArgumentException unsupported(ContentPlan.Source source) {
        return new IllegalArgumentException("Unsupported content carrier: " + source.kind + "/"
                + (source.carrier == null ? "null" : source.carrier.getName()));
    }
}
