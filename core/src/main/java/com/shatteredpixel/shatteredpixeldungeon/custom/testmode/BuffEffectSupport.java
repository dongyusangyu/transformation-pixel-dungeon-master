package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.Infection;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.duelist.Challenge;
import com.shatteredpixel.shatteredpixeldungeon.custom.buffs.DeathCounter;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Blocking;
import com.watabou.utils.Reflection;
import java.util.*;

/** Explicit native semantics, deliberately separate from class discovery. */
public final class BuffEffectSupport {
    private BuffEffectSupport() { }

    public static final class Parameter {
        public final String key;
        public final float initial, min, max;
        public final boolean integer;
        Parameter(String key, float initial, float min, float max, boolean integer) {
            this.key = key; this.initial = initial; this.min = min; this.max = max; this.integer = integer;
        }
        public boolean accepts(float value) {
            return !Float.isNaN(value) && !Float.isInfinite(value) && value >= min && value <= max
                    && (!integer || value == Math.floor(value));
        }
    }
    private interface Apply { Buff run(Char target, Char source, float[] values); }
    public static final class Spec {
        public final Class<? extends Buff> type;
        public final Parameter[] parameters;
        public final boolean needsSource, heroOnly, risky;
        private final Apply apply;
        Spec(Class<? extends Buff> type, boolean source, boolean hero, boolean risky,
             Apply apply, Parameter... parameters) {
            this.type = type; this.parameters = parameters; this.needsSource = source;
            this.heroOnly = hero; this.risky = risky; this.apply = apply;
        }
        public Buff preview() { return Reflection.newInstance(type); }
    }
    public static final class Result {
        public final Buff buff;
        public final String reason;
        Result(Buff buff, String reason) { this.buff = buff; this.reason = reason; }
        public boolean success() { return buff != null && reason == null; }
    }
    private static final Map<String, Spec> SPECS = new LinkedHashMap<>();
    private static Parameter turns(float initial) { return new Parameter("turns", initial, 0.1f, 10000, false); }
    private static Parameter amount(String key, int initial) { return new Parameter(key, initial, 1, 10000, true); }
    private static <T extends FlavourBuff> void timed(Class<T> type, float initial) {
        add(type, false, false, false, (t, s, v) -> Buff.affect(t, type, v[0]), turns(initial));
    }
    private static void add(Class<? extends Buff> type, boolean source, boolean hero, boolean risky,
                            Apply apply, Parameter... parameters) {
        SPECS.put(type.getName(), new Spec(type, source, hero, risky, apply, parameters));
    }
    static {
        timed(Weakness.class, 20); timed(Vulnerable.class, 20); timed(Chill.class, 10);
        timed(Blindness.class, 10); timed(Paralysis.class, 10); timed(Roots.class, 5);
        timed(Haste.class, 20); timed(Invisibility.class, 20); timed(Bless.class, 20);
        timed(Hex.class, 20); timed(Slow.class, 10); timed(Vertigo.class, 10);
        timed(Cripple.class, 10); timed(Amok.class, 10); timed(Levitation.class, 20);
        timed(MagicImmune.class, 10); timed(Recharging.class, Recharging.DURATION);
        add(MindVision.class, false, true, false, (t,s,v) -> {
            MindVision b = Buff.affect(t,MindVision.class,v[0]);
            if (attached(t,b)) Dungeon.observe();
            return b;
        }, turns(MindVision.DURATION));
        add(MagicalSight.class, false, true, false, (t,s,v) -> {
            MagicalSight b = Buff.affect(t,MagicalSight.class,v[0]);
            if (attached(t,b)) Dungeon.observe();
            return b;
        }, turns(MagicalSight.DURATION));
        add(Light.class, false, false, false,
                (t,s,v) -> Buff.affect(t,Light.class,Light.durationWithTalentBonus(t,v[0])), turns(Light.DURATION));
        timed(Adrenaline.class, Adrenaline.DURATION); timed(Stamina.class, Stamina.DURATION);
        timed(Daze.class, Daze.DURATION); timed(Drowsy.class, Drowsy.DURATION);
        timed(BlobImmunity.class, BlobImmunity.DURATION);
        timed(Invulnerability.class, Invulnerability.DURATION);
        add(DeathCounter.class, false, false, true,
                (t,s,v) -> Buff.count(t,DeathCounter.class,v[0]), amount("count",10));
        add(Burning.class, false, false, true, (t,s,v) -> {
            Burning b = Buff.affect(t, Burning.class); if (attached(t,b)) b.reignite(t,v[0]); return b;
        }, turns(8));
        add(Poison.class, false, false, false, (t,s,v) -> {
            Poison b = Buff.affect(t, Poison.class); if (attached(t,b)) b.set(v[0]); return b;
        }, turns(6));
        add(Corrosion.class, false, false, false, (t,s,v) -> {
            Corrosion b = Buff.affect(t, Corrosion.class); if (attached(t,b)) b.set(v[0],(int)v[1]); return b;
        }, turns(6), amount("damage", 3));
        add(Bleeding.class, false, false, false, (t,s,v) -> {
            Bleeding b = Buff.affect(t, Bleeding.class); if (attached(t,b)) b.set(v[0]); return b;
        }, new Parameter("severity", 5, 0.1f, 1000, false));
        add(Ooze.class, false, false, false, (t,s,v) -> {
            Ooze b = Buff.affect(t, Ooze.class); if (attached(t,b)) b.set(v[0]); return b;
        }, turns(20));
        add(CursedBurning.class, false, false, true, (t,s,v) -> CursedBurning.apply(t,v[0]), turns(4));
        add(Neurotoxin.class, false, false, false, (t,s,v) -> Neurotoxin.apply(t,v[0]), turns(4));
        add(ToxicImbue.class, false, false, true, (t,s,v) -> {
            ToxicImbue b = Buff.affect(t, ToxicImbue.class); if (attached(t,b)) b.set(v[0]); return b;
        }, turns(10));
        add(Healing.class, false, false, false, (t,s,v) -> {
            Healing b = Buff.affect(t, Healing.class); if (attached(t,b)) b.setHeal((int)v[0],v[1],(int)v[2]); return b;
        }, amount("healing",20), new Parameter("percent",0.25f,0,1,false),
                new Parameter("flat",1,0,1000,true));
        add(Barrier.class, false, false, false, (t,s,v) -> {
            Barrier b = Buff.affect(t, Barrier.class); if (attached(t,b)) b.setShield((int)v[0]); return b;
        }, amount("shield",20));
        add(Blocking.BlockBuff.class, false, false, false, (t,s,v) -> {
            Blocking.BlockBuff b = Buff.affect(t, Blocking.BlockBuff.class); if (attached(t,b)) b.setShield((int)v[0]); return b;
        }, amount("shield",10));
        add(Barkskin.class, false, false, false, (t,s,v) -> {
            Barkskin b = Buff.affect(t, Barkskin.class); if (attached(t,b)) b.set((int)v[0],(int)v[1]); return b;
        }, amount("level",5), amount("interval",1));
        add(ArcaneArmor.class, false, false, false, (t,s,v) -> {
            ArcaneArmor b = Buff.affect(t, ArcaneArmor.class); if (attached(t,b)) b.set((int)v[0],(int)v[1]); return b;
        }, amount("level",5), amount("interval",1));
        add(PhysicalEmpower.class, false, true, false, (t,s,v) -> {
            PhysicalEmpower b = Buff.affect(t, PhysicalEmpower.class); if (attached(t,b)) b.set((int)v[0],(int)v[1]); return b;
        }, amount("damage",5), new Parameter("hits",3,1,100,true));
        add(Infection.class, false, false, true, (t,s,v) -> {
            Infection.set(t,(int)v[0]); return t.buff(Infection.class);
        }, new Parameter("stacks",1,1,5,true));
        add(Charm.class, true, false, false, (t,s,v) -> {
            Charm b = Buff.affect(t,Charm.class,v[0]); if (attached(t,b)) b.object = s.id(); return b;
        }, turns(10));
        add(Terror.class, true, false, false, (t,s,v) -> {
            Terror b = Buff.affect(t,Terror.class,v[0]); if (attached(t,b)) b.object = s.id(); return b;
        }, turns(10));
        add(LifeLink.class, true, false, false, (t,s,v) -> {
            LifeLink first = Buff.append(t,LifeLink.class,v[0]);
            if (!attached(t,first)) return null;
            first.object = s.id();
            LifeLink second = Buff.append(s,LifeLink.class,v[0]);
            if (!attached(s,second)) { first.detach(); return null; }
            second.object = t.id(); return first;
        }, turns(10));
    }

    public static Spec spec(Class<?> type) { return type == null ? null : SPECS.get(type.getName()); }
    public static Spec spec(String name) { return SPECS.get(name); }
    public static Collection<Spec> specs() { return Collections.unmodifiableCollection(SPECS.values()); }
    public static boolean valid(BuffEffectConfig config) {
        Spec spec = config == null ? null : spec(config.typeName);
        if (spec == null || config.values == null || config.values.length != spec.parameters.length) return false;
        for (int i=0; i<config.values.length; i++) if (!spec.parameters[i].accepts(config.values[i])) return false;
        return true;
    }
    public static String rejection(BuffEffectConfig config, Char target, Char source) {
        if (!valid(config)) return "invalid_config";
        Spec spec = spec(config.typeName);
        if (target == null || !target.isAlive()) return "invalid_target";
        if (spec.heroOnly && !(target instanceof Hero)) return "hero_only";
        if (spec.needsSource && (source == null || !source.isAlive() || source == target)) return "invalid_source";
        String blocked = protection(target,spec.type,spec.preview().type);
        if (blocked != null) return blocked;
        if (spec.type == Roots.class && target.flying) return "flying";
        if (spec.type == Drowsy.class && target.isImmune(Sleep.class)) return "immune";
        if (spec.type == Infection.class && !Infection.infectionTargetAllowed(target.getClass())) return "not_applicable";
        if (spec.type == Neurotoxin.class && (target.properties().contains(Char.Property.INORGANIC)
                || target.isImmune(Poison.class) || target.isImmune(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class))) return "immune";
        if (spec.type == LifeLink.class) {
            blocked = protection(source,LifeLink.class,Buff.buffType.POSITIVE);
            if (blocked != null) return blocked;
            for (LifeLink link : target.buffs(LifeLink.class)) {
                if (link.object == source.id()) return "already_linked";
            }
            for (LifeLink link : source.buffs(LifeLink.class)) {
                if (link.object == target.id()) return "already_linked";
            }
        }
        return null;
    }
    private static String protection(Char target, Class<? extends Buff> type, Buff.buffType tone) {
        if (target.isImmune(type)) return "immune";
        if (target.sprite != null && target.buff(Challenge.SpectatorFreeze.class) != null) return "spectator_frozen";
        if (target instanceof Hero && target.buff(ImmortalShieldAffecter.Purification.class) != null) return "purified";
        if (tone == Buff.buffType.NEGATIVE && target.buff(PotionOfCleansing.Cleanse.class) != null) return "cleansed";
        return null;
    }
    public static Result apply(BuffEffectConfig config, Char target, Char source) {
        String reason = rejection(config,target,source);
        if (reason != null) return new Result(null,reason);
        Buff buff = spec(config.typeName).apply.run(target,source,config.values);
        if (!attached(target,buff)) return new Result(null,"not_applied");
        return new Result(buff,null);
    }
    static boolean attached(Char target, Buff buff) {
        return buff != null && buff.target == target && target.buffs().contains(buff);
    }
    public static boolean removable(Buff buff) {
        return buff != null && spec(buff.getClass()) != null;
    }
    public static boolean remove(Buff buff) {
        if (!removable(buff) || buff.target == null || !attached(buff.target,buff)) return false;
        Char target = buff.target;
        if (buff instanceof Infection) Infection.clear(target);
        else if (buff instanceof LifeLink) {
            Actor other = Actor.findById(((LifeLink)buff).object);
            // Remove this endpoint first, so native death cleanup cannot recurse back into it.
            buff.detach();
            if (other instanceof Char) for (LifeLink link : ((Char)other).buffs(LifeLink.class)) {
                if (link.object == target.id()) { link.detach(); break; }
            }
        } else buff.detach();
        return !target.buffs().contains(buff);
    }
}
