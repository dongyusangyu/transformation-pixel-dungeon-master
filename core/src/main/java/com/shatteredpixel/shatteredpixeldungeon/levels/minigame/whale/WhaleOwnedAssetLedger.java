package com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.PinCushion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.WarOwned;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.cleric.PowerOfMany;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.huntress.SpiritHawk;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ninja.Decoy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.MirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.PrismaticImage;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.InstructionTool;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrostbinding;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfWarding;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.tier6.ChainMace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Identities only: items and allies are always serialized by their actual holder, never as entry copies. */
public final class WhaleOwnedAssetLedger implements Bundlable {
    private static final String SESSION = "session", ALLIES = "allies", ITEMS = "items", NEXT_ITEM = "next_item";
    private final TreeMap<Integer, Ally> allies = new TreeMap<>();
    private final TreeMap<Integer, Integer> quantities = new TreeMap<>();
    private long sessionId;
    private int nextItem = 1;

    private static final class Ally {
        final int home, entryHP;
        boolean traveling;
        boolean down;
        Ally(int home, int entryHP, boolean traveling) {
            this.home = home; this.entryHP = entryHP; this.traveling = traveling;
        }
    }

    public WhaleOwnedAssetLedger() { }
    public WhaleOwnedAssetLedger(long sessionId) {
        if (sessionId <= 0) throw new IllegalArgumentException("Invalid whale asset owner");
        this.sessionId = sessionId;
    }

    public void capture(Hero hero, Level origin) {
        if (hero == null || origin == null || sessionId <= 0) throw new IllegalArgumentException("Missing whale source");
        for (Item item : hero.belongings) registerItem(item);
        for (Mob mob : orderedMobs(origin)) {
            if (playerAlly(hero, mob) && !allies.containsKey(mob.id())) {
                allies.put(mob.id(), new Ally(mob.pos, mob.HP, false));
            }
        }
    }

    public boolean containsAlly(int actorId) { return allies.containsKey(actorId) && allies.get(actorId).traveling; }
    public boolean ownsParticipant(int actorId) { return containsAlly(actorId); }

    public boolean isDown(int actorId) { return containsAlly(actorId) && allies.get(actorId).down; }

    /** Keep the original participant and its native state; a donor snapshot must not create a second one. */
    public boolean suspendInitialAllyOnDefeat(Mob mob) {
        if (mob == null || mob.HP > 0) return false;
        Ally ally = allies.get(mob.id());
        if (ally == null || !ally.traveling || ally.home < 0) return false;
        ally.down = true;
        markDown(mob);
        return true;
    }

    private static void markDown(Mob mob) {
        mob.HP = 1;
        mob.alignment = Char.Alignment.NEUTRAL;
        mob.state = mob.PASSIVE;
    }

    public void reapplySuspendedAllies(Level arena) {
        for (Mob mob : orderedMobs(arena)) if (isDown(mob.id())) markDown(mob);
    }

    public boolean registerAlly(Mob mob) {
        return registerAlly(Dungeon.hero, mob);
    }

    private boolean registerAlly(Hero hero, Mob mob) {
        if (!playerAlly(hero, mob)) return false;
        Ally existing = allies.get(mob.id());
        if (existing != null) return existing.traveling;
        allies.put(mob.id(), new Ally(-1, 0, true));
        return true;
    }

    public void registerItem(Item item) {
        if (sessionId <= 0 || item == null || item.quantity() <= 0 || ownsItem(item)) return;
        if (nextItem == Integer.MAX_VALUE) throw new IllegalStateException("Whale asset identifier exhausted");
        quantities.put(nextItem, item.quantity());
        item.markWhaleOwner(sessionId, nextItem++);
    }

    public boolean ownsItem(Item item) {
        return sessionId > 0 && item != null && item.whaleOwner() == sessionId && quantities.containsKey(item.whaleAssetId());
    }

    /** If PREPARED never commits, no challenge marks may remain on the original inventory. */
    public void clearMarks(Hero hero) {
        if (hero == null) return;
        for (Item item : hero.belongings) if (ownsItem(item)) item.markWhaleOwner(0, 0);
        clearQuickslotMarks(hero);
    }

    private void clearQuickslotMarks(Hero hero) {
        if (hero != Dungeon.hero || Dungeon.quickslot == null) return;
        for (Item item : Dungeon.quickslot.getItems()) if (ownsItem(item)) item.markWhaleOwner(0, 0);
    }

    public int transferIn(Level origin, Level arena, int[] entryCells) {
        if (origin == null || arena == null || entryCells == null) return 0;
        int count = 0;
        for (Mob mob : orderedMobs(origin)) {
            Ally ally = allies.get(mob.id());
            // Incompatible or short-lived guests stay in the unchanged Surface shard.
            if (ally == null || ally.traveling || !canTravel(mob)) continue;
            for (int cell : entryCells) {
                if (!safe(arena, cell, mob) || arena.findMob(cell) != null) continue;
                origin.mobs.remove(mob);
                relocate(mob, arena, cell);
                ally.traveling = true;
                count++;
                break;
            }
        }
        return count;
    }

    public void rollbackEntry(Level origin, Level arena) {
        for (Mob mob : orderedMobs(arena)) {
            Ally ally = allies.get(mob.id());
            if (ally == null || !ally.traveling || ally.home < 0) continue;
            arena.mobs.remove(mob);
            mob.pos = ally.home;
            mob.fieldOfView = null;
            origin.mobs.add(mob);
            ally.traveling = false;
        }
    }

    /** Preflights all placements before moving objects. A repeated call finds nothing left to migrate. */
    public boolean restoreAssets(Hero hero, Level arena, Level destination, int returnCell) {
        if (hero == null || arena == null || destination == null || arena == destination
                || !safe(destination, returnCell, null)) return false;
        List<Mob> present = orderedMobs(arena);
        List<Mob> moving = new ArrayList<>();
        for (Mob mob : present) {
            if (mob instanceof LittleWhale) continue;
            if (containsAlly(mob.id()) || registerAlly(hero, mob)) moving.add(mob);
        }
        for (Map.Entry<Integer, Ally> e : allies.entrySet()) {
            if (e.getValue().traveling && e.getValue().home >= 0 && !hasId(present, e.getKey())
                    && !hasId(orderedMobs(destination), e.getKey())) return false;
        }
        List<Integer> nearby = nearby(destination, returnCell);
        Set<Integer> reserved = new HashSet<>();
        reserved.add(returnCell);
        for (Mob mob : orderedMobs(destination)) reserved.add(mob.pos);
        Map<Mob, Integer> placements = new HashMap<>();
        // Space-constrained large actors first, then stable identity order.
        moving.sort(Comparator.comparing((Mob mob) -> !Char.hasProp(mob, Char.Property.LARGE)).thenComparingInt(Mob::id));
        for (Mob mob : moving) {
            if (hasId(orderedMobs(destination), mob.id())) return false;
            int cell = -1;
            for (int candidate : nearby) {
                if (!reserved.contains(candidate) && safe(destination, candidate, mob)) { cell = candidate; break; }
            }
            if (cell < 0) return false;
            reserved.add(cell);
            placements.put(mob, cell);
        }

        List<Asset> loose = new ArrayList<>();
        List<Heap> heaps = new ArrayList<>(arena.heaps.valueList());
        heaps.sort(Comparator.comparingInt(h -> h.pos));
        for (Heap heap : heaps) for (Item item : new ArrayList<>(heap.items)) {
            if (ownsItem(item)) loose.add(new Asset(item, () -> {
                heap.items.remove(item);
                if (heap.isEmpty()) heap.destroy(arena);
                else if (heap.sprite != null) heap.sprite.view(heap).place(heap.pos);
            }));
        }
        for (Mob mob : present) collectStuck(mob, loose);
        collectStuck(hero, loose);
        List<Item> held = new ArrayList<>();
        for (Item item : hero.belongings) if (ownsItem(item)) held.add(item);
        if (!conserved(held, loose)) return false;

        for (Mob mob : moving) {
            Ally ally = allies.get(mob.id());
            if (ally.home >= 0) mob.HP = Math.max(1, Math.min(mob.HT, ally.entryHP));
            if (ally.down) {
                mob.alignment = Char.Alignment.ALLY;
                ally.down = false;
            }
            arena.mobs.remove(mob);
            relocate(mob, destination, placements.get(mob));
        }
        for (Item item : held) item.markWhaleOwner(0, 0);
        clearQuickslotMarks(hero);
        for (Asset asset : loose) {
            asset.remove.run();
            asset.item.markWhaleOwner(0, 0);
            if (!storeWithoutRewards(hero.belongings.backpack, asset.item)) {
                putReturnHeap(destination, returnCell, asset.item);
            }
        }
        return true;
    }

    private void collectStuck(Char target, List<Asset> loose) {
        PinCushion pin = target.buff(PinCushion.class);
        if (pin == null) return;
        for (MissileWeapon item : pin.getStuckItems()) {
            if (ownsItem(item)) loose.add(new Asset(item, () -> pin.takeStuck(item)));
        }
    }

    private static final class Asset {
        final Item item;
        final Runnable remove;
        Asset(Item item, Runnable remove) { this.item = item; this.remove = remove; }
    }

    private boolean conserved(List<Item> held, List<Asset> loose) {
        List<Item> all = new ArrayList<>(held);
        for (Asset asset : loose) all.add(asset.item);
        Set<Item> unique = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        Map<Integer, Long> counted = new HashMap<>();
        for (Item item : all) {
            int id = item.whaleAssetId();
            long sum = counted.getOrDefault(id, 0L) + item.quantity();
            if (item.quantity() <= 0 || !unique.add(item) || sum > quantities.get(id)) return false;
            counted.put(id, sum);
        }
        return true;
    }

    static boolean storeWithoutRewards(Bag bag, Item item) {
        for (Item candidate : bag.items) {
            if (candidate instanceof Bag && storeWithoutRewards((Bag) candidate, item)) return true;
            if (item.stackable && item.hasSameStackOrigins(candidate) && candidate.isSimilar(item)) {
                candidate.merge(item);
                return true;
            }
        }
        if (!bag.canHold(item)) return false;
        bag.items.add(item);
        return true;
    }

    private static void putReturnHeap(Level destination, int cell, Item item) {
        Heap heap = destination.heaps.get(cell);
        if (heap != null && heap.type == Heap.Type.HEAP) {
            heap.drop(item);
            return;
        }
        if (heap != null) {
            for (int candidate : nearby(destination, cell)) {
                if (destination.heaps.get(candidate) == null && safe(destination, candidate, null)) {
                    cell = candidate; heap = null; break;
                }
            }
        }
        if (heap == null) {
            heap = new Heap();
            heap.pos = cell;
            heap.seen = true;
            destination.heaps.put(cell, heap);
        }
        // Appending preserves an existing special heap's top if there is no separate reachable cell.
        if (heap.type == Heap.Type.HEAP) heap.drop(item); else heap.items.addLast(item);
    }

    private static List<Mob> orderedMobs(Level level) {
        Mob[] copy = level.mobs.toArray(new Mob[0]);
        Arrays.sort(copy, Comparator.comparingInt(Mob::id));
        return Arrays.asList(copy);
    }

    private static boolean hasId(List<Mob> mobs, int id) {
        for (Mob mob : mobs) if (mob.id() == id) return true;
        return false;
    }

    private static void relocate(Mob mob, Level level, int cell) {
        mob.pos = cell;
        mob.state = mob.WANDERING;
        mob.fieldOfView = null;
        if (mob instanceof DirectableAlly) ((DirectableAlly) mob).clearDefensingPos();
        level.mobs.add(mob);
    }

    private static boolean safe(Level level, int cell, Mob mob) {
        return level.insideMap(cell) && level.passable[cell] && !level.pit[cell] && !level.avoid[cell]
                && level.traps.get(cell) == null && level.getTransition(cell) == null
                && (mob == null || !Char.hasProp(mob, Char.Property.LARGE) || level.openSpace[cell]);
    }

    private static List<Integer> nearby(Level level, int start) {
        List<Integer> cells = new ArrayList<>();
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        boolean[] visited = new boolean[level.length()];
        int width = level.width();
        queue.add(start); visited[start] = true;
        while (!queue.isEmpty()) {
            int cell = queue.removeFirst(); cells.add(cell);
            int x = cell % width, y = cell / width;
            for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                int next = (y + dy) * width + x + dx;
                if (x + dx < 0 || x + dx >= width || next < 0 || next >= visited.length
                        || visited[next] || !safe(level, next, null)) continue;
                visited[next] = true; queue.addLast(next);
            }
        }
        return cells;
    }

    private static boolean playerAlly(Hero hero, Mob mob) {
        if (mob == null || mob instanceof LittleWhale || !mob.isAlive() || mob.alignment != Char.Alignment.ALLY
                || mob.buff(WarOwned.class) != null) return false;
        if (mob instanceof DriedRose.GhostHero) {
            if (hero == null) return false;
            for (Item item : hero.belongings) if (item instanceof DriedRose && ((DriedRose) item).ownsGhost(mob)) return true;
            return false;
        }
        if (mob instanceof ShadowClone.ShadowAlly || mob instanceof SpiritHawk.HawkAlly || mob instanceof Decoy.Decoyman
                || mob instanceof PowerOfMany.LightAlly || mob instanceof WandOfLivingEarth.EarthGuardian
                || mob instanceof WandOfFrostbinding.FrozenGuardian
                || mob instanceof MirrorImage || mob instanceof PrismaticImage || mob instanceof InstructionTool.Drone
                || mob instanceof ChainMace.BallFollower || mob instanceof WandOfWarding.Ward
                || mob.buff(PowerOfMany.PowerBuff.class) != null) return true;
        for (Buff buff : mob.buffs()) if (buff instanceof AllyBuff) return true;
        return false;
    }

    private static boolean canTravel(Mob mob) {
        return !(mob instanceof MirrorImage || mob instanceof PrismaticImage || mob instanceof SpiritHawk.HawkAlly
                || mob instanceof Decoy.Decoyman || mob instanceof PowerOfMany.LightAlly || mob instanceof WandOfWarding.Ward);
    }

    @Override public void storeInBundle(Bundle bundle) {
        bundle.put(SESSION, sessionId);
        bundle.put(NEXT_ITEM, nextItem);
        int[] participants = new int[4 * allies.size()], items = new int[2 * quantities.size()];
        int i = 0;
        for (Map.Entry<Integer, Ally> entry : allies.entrySet()) {
            Ally ally = entry.getValue();
            participants[i++] = entry.getKey(); participants[i++] = ally.home;
            participants[i++] = ally.entryHP; participants[i++] = (ally.traveling ? 1 : 0) | (ally.down ? 2 : 0);
        }
        i = 0;
        for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {
            items[i++] = entry.getKey(); items[i++] = entry.getValue();
        }
        bundle.put(ALLIES, participants); bundle.put(ITEMS, items);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        allies.clear(); quantities.clear();
        sessionId = bundle.getLong(SESSION);
        nextItem = Math.max(1, bundle.getInt(NEXT_ITEM));
        int[] participants = bundle.getIntArray(ALLIES), items = bundle.getIntArray(ITEMS);
        if (participants == null || items == null || participants.length % 4 != 0 || items.length % 2 != 0)
            throw new IllegalArgumentException("Invalid whale asset snapshot");
        for (int i = 0; i < participants.length; i += 4) {
            if (participants[i] <= 0 || participants[i + 1] < -1 || participants[i + 2] < 0
                    || participants[i + 3] != 0 && participants[i + 3] != 1 && participants[i + 3] != 3
                    || allies.containsKey(participants[i]))
                throw new IllegalArgumentException("Invalid whale ally identity");
            Ally ally = new Ally(participants[i + 1], participants[i + 2], (participants[i + 3] & 1) != 0);
            ally.down = (participants[i + 3] & 2) != 0;
            allies.put(participants[i], ally);
        }
        for (int i = 0; i < items.length; i += 2) {
            if (sessionId <= 0 || items[i] <= 0 || items[i] >= nextItem || items[i + 1] <= 0 || quantities.containsKey(items[i]))
                throw new IllegalArgumentException("Invalid whale item identity");
            quantities.put(items[i], items[i + 1]);
        }
    }
}
