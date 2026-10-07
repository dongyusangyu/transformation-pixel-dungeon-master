package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.tboss;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightEquipmentSeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightConsumedProtection;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightDegradeLease;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightMagicLease;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightOverburden;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightPotionPressure;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightPressure;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.tboss.HungerKnightTalentSeal;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.MailArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ScaleArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Brimstone;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossGenerator;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerBossRewardGenerator;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.tboss.HungerKnightSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.IntPredicate;

/**
 * The tower's famine rider. Its combat panel is driven by a private random
 * tier-six weapon and a private suit of armor; neither item is dropped.
 */
public class HungerKnight extends TowerBoss {

    public enum Phase { AWAKENING, DEPLETION, EXHAUSTION }
    public enum Adaptation { NONE, ATTACK, MAGIC, EFFECT, RESOURCE, SPELL, ASSIST, OTHER }
    enum Skill { NONE, HEAVY, THRUST, QUAKE, COMBO, PULL }
    private enum Transition { NONE, ARMED }

    public static final int FINAL_DAMAGE_CAP = 150;
    public static final int FIRST_LOCK_HP = 1000;
    public static final int SECOND_LOCK_HP = 500;
    private static final int[] EQUIPMENT_LEVEL_WEIGHTS = {0, 0, 15, 20, 25};
    private static final int EQUIPMENT_LEVEL_WEIGHT_TOTAL = 60;
    private static final int LEGACY_MAX_EQUIPMENT_LEVEL = 5;

    private static final long EQUIPMENT_SALT = 0x48554E4745524B4EL;
    private static final String WEAPON = "weapon";
    private static final String ARMOR = "armor";
    private static final String PHASE = "phase";
    private static final String PHASE_LOCKS = "phase_locks";
    private static final String TRANSITION = "transition";
    private static final String WEAPON_CLASS = "weapon_class";
    private static final String WEAPON_LEVEL = "weapon_level";
    private static final String WEAPON_ENCHANT = "weapon_enchant";
    private static final String ARMOR_CLASS = "armor_class";
    private static final String ARMOR_LEVEL = "armor_level";
    private static final String ARMOR_GLYPH = "armor_glyph";
    private static final String ENCOUNTER_INITIALIZED = "encounter_initialized";
    private static final String TALENT_PHASE_BITS = "talent_phase_bits";
    private static final String SEALED_TALENTS = "sealed_talents";
    private static final String ADAPTATION = "adaptation";
    private static final String BOSS_ACTIONS = "boss_actions";
    private static final String ADAPTATION_ACTIONS = "adaptation_actions";
    private static final String REWARD_DROPPED = "reward_dropped";
    private static final String NOTICE_ANNOUNCED = "notice_announced";
    private static final String PENDING_SKILL = "pending_skill";
    private static final String PENDING_CELLS = "pending_cells";
    private static final String PENDING_TARGET_ID = "pending_target_id";
    private static final String PENDING_TARGET_CELL = "pending_target_cell";
    private static final String PENDING_TURNS = "pending_turns";
    private static final String PENDING_PAUSED = "pending_paused";
    private static final String HEAVY_COOLDOWN = "heavy_cooldown";
    private static final String THRUST_COOLDOWN = "thrust_cooldown";
    private static final String QUAKE_COOLDOWN = "quake_cooldown";
    private static final String COMBO_TRIGGER_BITS = "combo_trigger_bits";
    private static final String COMBO_STRIKE_INDEX = "combo_strike_index";
    private static final String TALENT_ANNOUNCEMENT_PENDING = "talent_announcement_pending";
    private static final String PENDING_ORDINARY_TALENT = "pending_ordinary_talent";
    private static final String PENDING_BOSS_TALENT = "pending_boss_talent";
    private static final String THROWN_RESISTANCE_HITS = "thrown_resistance_hits";
    private static final String RED_HUNGER_REMAINDER = "red_hunger_remainder";
    private static final String SKILL_MARKED_TARGETS = "skill_marked_targets";
    private static final String PENDING_THRUST_ATTACK_COUNT = "pending_thrust_attack_count";
    private static final String PENDING_PULL_CELL = "pending_pull_cell";
    private static final String PULL_COOLDOWN_UNTIL = "pull_cooldown_until";
    private static final String THIRD_PHASE_CLEANUP_DONE = "third_phase_cleanup_done";

    private Weapon weapon;
    private Armor armor;
    private Class<? extends MeleeWeapon> weaponClass;
    private int weaponLevel;
    private Class<? extends Weapon.Enchantment> weaponEnchantClass;
    private Class<? extends Armor> armorClass;
    private int armorLevel;
    private Class<? extends Armor.Glyph> armorGlyphClass;
    private Phase phase = Phase.AWAKENING;
    private int phaseLocks;
    private Transition transition = Transition.NONE;
    private boolean encounterInitialized;
    private int talentPhaseBits;
    private final ArrayList<String> sealedTalentNames = new ArrayList<>();
    private Adaptation adaptation = Adaptation.NONE;
    private int bossActions;
    private int adaptationActions;
    private boolean rewardDropped;
    private boolean noticeAnnounced;
    private Skill pendingSkill = Skill.NONE;
    private int[] pendingCells = new int[0];
    private transient ArrayList<TargetedCell> pendingWarnings = new ArrayList<>();
    private int pendingTargetId = -1;
    private int pendingTargetCell = -1;
    private int pendingTurns;
    private boolean pendingPaused;
    private int pendingThrustAttackCount = 2;
    private int pendingPullCell = -1;
    private float pullCooldownUntil;
    private boolean thirdPhaseCleanupDone;
    private int heavyCooldown;
    private int thrustCooldown;
    private int quakeCooldown;
    private int comboTriggerBits;
    private int comboStrikeIndex;
    private boolean talentAnnouncementPending;
    private String pendingOrdinaryTalent = "";
    private String pendingBossTalent = "";
    private int thrownResistanceHits;
    private float redHungerRemainder;
    private final ArrayList<Integer> skillMarkedTargets = new ArrayList<>();
    private transient boolean restoreGrace;
    private transient boolean waitingForAttackCompletion;
    private transient boolean thrustResolving;
    private transient boolean comboResolving;
    private transient boolean comboCompletionHandled;
    private transient Skill resolvingSkill = Skill.NONE;

    public HungerKnight() {
        HT = HP = 1500;
        viewDistance = 8;
        defenseSkill = 25;
        EXP = 0;
        maxLvl = 30;
        loot = null;
        lootChance = 0f;
        spriteClass = HungerKnightSprite.class;
        properties.add(Property.BOSS);
        properties.add(Property.UNSLEEP);
        rollEquipmentBlueprint();
    }

    @Override
    public String towerBossId() {
        return TowerBossGenerator.HUNGER_KNIGHT_ID;
    }

    @Override
    public boolean prepareArena(TowerBossLevel level, int spawnCell) {
        ensureEquipment();
        initializeEncounter();
        return true;
    }

    private void initializeEncounter() {
        if (Dungeon.hero == null) return;
        if (!encounterInitialized) {
            encounterInitialized = true;
            enterPhase(phase);
        } else {
            reconcileEncounterEffects();
        }
    }

    private void enterPhase(Phase entered) {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        HungerKnightPotionPressure.release(hero, id());
        HungerKnightPressure.acquire(hero, id());
        if (entered == Phase.AWAKENING) {
            HungerKnightEquipmentSeal.attach(hero, id());
        } else {
            HungerKnightEquipmentSeal.release(hero, id());
            HungerKnightOverburden.attach(hero, id());
        }
        if (entered != Phase.AWAKENING) acquirePlayerSideMagicLeases();
        if (entered == Phase.EXHAUSTION) {
            HungerKnightDegradeLease.acquire(hero, id());
            clearArenaMobsOnce();
        }
        selectPhaseTalents(entered.ordinal() + 1);
        adaptationActions = 0;
        applyAdaptationOpening();
    }

    private void reconcileEncounterEffects() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;
        HungerKnightPressure.acquire(hero, id());
        HungerKnightTalentSeal seal = ownedTalentSeal(hero, true);
        if (seal == null) return;
        for (String name : sealedTalentNames) {
            try { seal.add(Talent.valueOf(name)); } catch (IllegalArgumentException ignored) {}
        }
        if (phase == Phase.AWAKENING) {
            HungerKnightEquipmentSeal.attach(hero, id());
        } else {
            HungerKnightEquipmentSeal.release(hero, id());
            HungerKnightOverburden.attach(hero, id());
        }
        if (phase != Phase.AWAKENING) acquirePlayerSideMagicLeases();
        if (phase == Phase.EXHAUSTION) HungerKnightDegradeLease.acquire(hero, id());
        if (phase == Phase.EXHAUSTION) clearArenaMobsOnce();
    }

    private void selectPhaseTalents(int tier) {
        int bit = 1 << (tier - 1);
        if ((talentPhaseBits & bit) != 0 || Dungeon.hero == null) return;
        talentPhaseBits |= bit;
        List<Talent> ordinary = new ArrayList<>();
        List<Talent> boss = new ArrayList<>();
        for (LinkedHashMap<Talent, Integer> map : Dungeon.hero.talents) {
            for (Talent talent : map.keySet()) {
                int points = Dungeon.hero.rawTalentPoints(talent);
                if (points <= 0 || talent.tier() != tier
                        || sealedTalentNames.contains(talent.name())
                        || Talent.isBossTalentPlaceholder(talent)) continue;
                if (Talent.isBossTalent(talent)) boss.add(talent);
                else if (talent.type().isCommon()) ordinary.add(talent);
            }
        }
        Comparator<Talent> byName = Comparator.comparing(Enum::name);
        ordinary.sort(byName);
        boss.sort(byName);
        Talent normal = deterministicTalent(ordinary, tier, 0x4F52444EL);
        Talent bossTalent = deterministicTalent(boss, tier, 0x424F5353L);
        HungerKnightTalentSeal seal = ownedTalentSeal(Dungeon.hero, true);
        if (seal == null) return;
        if (normal != null) {
            seal.add(normal);
            sealedTalentNames.add(normal.name());
            adaptation = adaptationFor(normal.type());
            if (adaptation == Adaptation.SPELL) {
                long rollSeed = mix64(Dungeon.seed ^ ((long) Dungeon.depth << 32)
                        ^ id() ^ ((long) tier << 48) ^ 0x5350454C4CL);
                adaptation = spellAdaptationForRoll((int) Math.floorMod(rollSeed, 6));
            }
        } else {
            adaptation = Adaptation.NONE;
        }
        if (bossTalent != null) {
            seal.add(bossTalent);
            sealedTalentNames.add(bossTalent.name());
        }
        refreshHeroDerivedState(Dungeon.hero);
        announceTalentSelection(normal, bossTalent);
    }

    private void announceTalentSelection(Talent normal, Talent bossTalent) {
        talentAnnouncementPending = true;
        pendingOrdinaryTalent = normal == null ? "" : normal.name();
        pendingBossTalent = bossTalent == null ? "" : bossTalent.name();
    }

    private String talentSelectionMessage(Talent normal, Talent bossTalent) {
        String none = Messages.get(this, "swallow_none");
        if (normal != null && bossTalent != null) {
            return Messages.get(this, "swallow_pair", normal.title(), bossTalent.title());
        } else if (normal != null || bossTalent != null) {
            Talent only = normal != null ? normal : bossTalent;
            return Messages.get(this, "swallow_single", only.title());
        } else {
            return none;
        }
    }

    private void clearPendingTalentAnnouncement() {
        talentAnnouncementPending = false;
        pendingOrdinaryTalent = "";
        pendingBossTalent = "";
    }

    private void flushPendingTalentAnnouncement() {
        if (!talentAnnouncementPending) return;
        Talent normal = talentByName(pendingOrdinaryTalent);
        Talent bossTalent = talentByName(pendingBossTalent);
        String message = talentSelectionMessage(normal, bossTalent);
        if (normal == null && bossTalent == null) GLog.p(message);
        else GLog.n(message);
        clearPendingTalentAnnouncement();
    }

    private Talent deterministicTalent(List<Talent> candidates, int tier, long salt) {
        if (candidates.isEmpty()) return null;
        long value = mix64(Dungeon.seed ^ ((long) Dungeon.depth << 32)
                ^ id() ^ ((long) tier << 48) ^ salt);
        return candidates.get(new java.util.Random(value).nextInt(candidates.size()));
    }

    private HungerKnightTalentSeal ownedTalentSeal(Hero hero, boolean create) {
        for (HungerKnightTalentSeal seal : hero.buffs(HungerKnightTalentSeal.class)) {
            if (seal.ownerId() == id()) return seal;
        }
        if (!create) return null;
        HungerKnightTalentSeal seal = new HungerKnightTalentSeal();
        seal.setOwnerId(id());
        return seal.attachTo(hero) ? seal : null;
    }

    static Adaptation adaptationFor(Talent.TalentType type) {
        if (type == null) return Adaptation.NONE;
        try { return Adaptation.valueOf(type.name()); }
        catch (IllegalArgumentException ignored) { return Adaptation.OTHER; }
    }

    private void applyAdaptationOpening() {
        ensureEquipment();
    }

    private void finishBossAction() {
        bossActions++;
        adaptationActions++;
        if (heavyCooldown > 0) heavyCooldown--;
        if (thrustCooldown > 0) thrustCooldown--;
        if (quakeCooldown > 0) quakeCooldown--;
    }

    @SuppressWarnings("unchecked")
    private void rollEquipmentBlueprint() {
        Random.pushGenerator(equipmentSeed());
        try {
            Class<?>[] choices = Generator.Category.WEP_T6.classes;
            if (choices == null || choices.length == 0) {
                throw new IllegalStateException("No tier-six weapons are registered");
            }
            weaponClass = (Class<? extends MeleeWeapon>) choices[Random.Int(choices.length)];
            weaponLevel = weightedEquipmentLevel();
            weaponEnchantClass = Weapon.Enchantment.random().getClass();

            int armorRoll = Random.Int(100);
            armorClass = armorRoll < 10 ? MailArmor.class
                    : armorRoll < 70 ? ScaleArmor.class : PlateArmor.class;
            armorLevel = weightedEquipmentLevel();
            armorGlyphClass = Armor.Glyph.random().getClass();
        } finally {
            Random.popGenerator();
        }
    }

    private void ensureEquipment() {
        if (weaponClass == null || armorClass == null
                || weaponEnchantClass == null || armorGlyphClass == null) {
            rollEquipmentBlueprint();
        }
        if (weapon == null) {
            weapon = Reflection.newInstance(weaponClass);
            weapon.cursed = false;
            weapon.enchant(Reflection.newInstance(weaponEnchantClass));
        }
        boolean towerAdapted = TowerBoss.towerRulesActive();
        weapon.level(effectiveEquipmentLevel(weaponLevel,
                towerAdapted && adaptation == Adaptation.ATTACK));
        if (armor == null) {
            armor = Reflection.newInstance(armorClass);
            armor.cursed = false;
            armor.inscribe(Reflection.newInstance(armorGlyphClass));
        }
        armor.level(effectiveEquipmentLevel(armorLevel,
                towerAdapted && adaptation == Adaptation.ASSIST));
    }

    private static int weightedEquipmentLevel() {
        return equipmentLevelForRoll(Random.Int(EQUIPMENT_LEVEL_WEIGHT_TOTAL));
    }

    private static int equipmentLevelForRoll(int roll) {
        int cumulative = 0;
        for (int level = 0; level < EQUIPMENT_LEVEL_WEIGHTS.length; level++) {
            cumulative += EQUIPMENT_LEVEL_WEIGHTS[level];
            if (roll < cumulative) return level;
        }
        return EQUIPMENT_LEVEL_WEIGHTS.length - 1;
    }

    static int effectiveEquipmentLevel(int baseLevel, boolean adapted) {
        return Math.max(0, baseLevel) + (adapted ? 3 : 0);
    }

    static Adaptation spellAdaptationForRoll(int roll) {
        Adaptation[] choices = {Adaptation.ATTACK, Adaptation.MAGIC, Adaptation.EFFECT,
                Adaptation.RESOURCE, Adaptation.ASSIST, Adaptation.OTHER};
        return choices[Math.floorMod(roll, choices.length)];
    }

    static int thrustAttackCount(boolean initiallyAdjacent) {
        return initiallyAdjacent ? 1 : 2;
    }

    static int pullCooldownForTarget(boolean heroTarget) {
        return heroTarget ? 30 : 5;
    }

    static int pullHealingForTarget(boolean heroTarget, int lifeLost) {
        int actual = Math.max(0, lifeLost);
        return heroTarget ? actual : actual / 2;
    }

    static int combineDamageCap(int cap, boolean consumedProtection) {
        return consumedProtection ? Math.min(Math.max(0, cap), 1) : Math.max(0, cap);
    }

    static boolean resetsThrownResistance(Object source, boolean melee, boolean physical,
                                          boolean effectiveDamage) {
        if (!effectiveDamage) return false;
        return source instanceof Wand || (source instanceof Class<?>
                && Wand.class.isAssignableFrom((Class<?>) source))
                || source instanceof Char && melee && physical;
    }

    static int[] heavyWarningCandidates(int width, int height, int center, int reach,
                                        IntPredicate canReach) {
        if (width <= 0 || height <= 0 || center < 0 || center >= width * height) {
            return new int[0];
        }
        int cx = center % width;
        int cy = center / width;
        int radius = Math.max(1, reach);
        ArrayList<Integer> cells = new ArrayList<>();
        for (int y = Math.max(0, cy - radius); y <= Math.min(height - 1, cy + radius); y++) {
            for (int x = Math.max(0, cx - radius); x <= Math.min(width - 1, cx + radius); x++) {
                int cell = x + y * width;
                if (cell == center || canReach.test(cell)) cells.add(cell);
            }
        }
        int[] result = new int[cells.size()];
        for (int i = 0; i < result.length; i++) result[i] = cells.get(i);
        return result;
    }

    private static long equipmentSeed() {
        long seed = Dungeon.seed ^ ((long) Dungeon.depth << 32)
                ^ TowerBossGenerator.HUNGER_KNIGHT_ID.hashCode() ^ EQUIPMENT_SALT;
        return mix64(seed);
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xbf58476d1ce4e5b9L;
        value = (value ^ (value >>> 27)) * 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }

    @Override
    public int damageRoll() {
        ensureEquipment();
        return weapon.damageRoll(this);
    }

    @Override
    public int attackSkill(Char target) {
        ensureEquipment();
        return Math.round(BASE_ACCURACY * weapon.accuracyFactor(this, target));
    }

    @Override
    public float attackDelay() {
        ensureEquipment();
        float delay = super.attackDelay() * weapon.delayFactor(this);
        return phase == Phase.EXHAUSTION ? delay * 0.75f : delay;
    }

    @Override
    protected boolean canAttack(Char enemy) {
        ensureEquipment();
        return super.canAttack(enemy)
                || weapon.canReach(this, enemy.pos, phaseClawReachBonus());
    }

    @Override
    protected boolean attackAlwaysHits(Char enemy, DamageTag... damageTags) {
        return alwaysHitsForSkill(resolvingSkill) || super.attackAlwaysHits(enemy, damageTags);
    }

    static boolean alwaysHitsForSkill(Skill skill) {
        return skill == Skill.PULL;
    }

    @Override
    protected int phaseClawReachBonus() {
        return super.phaseClawReachBonus()
                + (TowerBoss.towerRulesActive() && adaptation == Adaptation.MAGIC ? 1 : 0);
    }

    @Override
    protected boolean isSkillAttack() {
        return resolvingSkill != Skill.NONE;
    }

    @Override
    public int attackProc(Char enemy, int damage, DamageTag... damageTags) {
        ensureEquipment();
        damage = super.attackProc(enemy, damage, damageTags);
        damage = weapon.proc(this, enemy, damage);
        if (enemy != null && enemy.isAlive() && TowerBoss.towerRulesActive()
                && adaptation == Adaptation.EFFECT && resolvingSkill == Skill.NONE
                && containsTag(damageTags, DamageTag.PHYSICAL)
                && containsTag(damageTags, DamageTag.MELEE)) {
            Hunger hunger = enemy.buff(Hunger.class);
            enemy.damage(10, hunger == null ? Hunger.class : hunger, DamageTag.HUNGER);
        }
        return damage;
    }

    @Override
    protected void onAttackResolved(Char target, boolean hit, int damageDealt,
                                    DamageTag... damageTags) {
        super.onAttackResolved(target, hit, damageDealt, damageTags);
        if (hit && target != null && resolvingSkill != Skill.NONE
                && !skillMarkedTargets.contains(target.id())) {
            skillMarkedTargets.add(target.id());
            markSkillHit(target);
        }
        if (hit && resolvingSkill == Skill.HEAVY) {
            Buff.prolong(target, Cripple.class, 3f);
            Buff.prolong(target, Degrade.class, 6f);
        }
        if (hit && phase == Phase.EXHAUSTION && TowerBoss.towerRulesActive()
                && resolvingSkill == Skill.NONE) {
            Buff.prolong(target, Degrade.class, 6f);
        }
        if (hit && target == Dungeon.hero && target.isAlive()
                && containsTag(damageTags, DamageTag.MELEE)) {
            addHeroHunger(meleeHungerFor(resolvingSkill), resolvingSkill);
        }
    }

    private int meleeHungerFor(Skill skill) {
        int hunger = 0;
        if (skill == Skill.THRUST) hunger = 30;
        else if (skill == Skill.HEAVY) hunger = 40;
        else if (skill == Skill.NONE) hunger = 15;
        return hunger;
    }

    private void addHeroHunger(int amount, Skill skill) {
        if (Dungeon.hero == null || amount <= 0) return;
        Hunger hunger = Dungeon.hero.buff(Hunger.class);
        if (hunger == null) hunger = Buff.affect(Dungeon.hero, Hunger.class);
        if (hunger == null) return;
        float redFraction = hunger.drainForHungerKnight(amount);
        float damageRate = skill == Skill.THRUST ? 0.02f
                : skill == Skill.HEAVY ? 0.05f : 0.01f;
        redHungerRemainder += Dungeon.hero.HT * damageRate * redFraction;
        int redDamage = (int) redHungerRemainder;
        redHungerRemainder -= redDamage;
        if (redDamage > 0) Dungeon.hero.damage(redDamage, Hunger.class, DamageTag.HUNGER);
    }

    @Override
    public int drRoll() {
        ensureEquipment();
        return Random.NormalIntRange(armor.replicaDRMin(), armor.replicaDRMax());
    }

    @Override
    public int defenseProc(Char enemy, int damage, DamageTag... damageTags) {
        ensureEquipment();
        damage = armor.proc(enemy, this, damage);
        return super.defenseProc(enemy, damage, damageTags);
    }

    @Override
    public int glyphLevel(Class<? extends Armor.Glyph> glyphClass) {
        if (armor != null && armor.hasGlyph(glyphClass, this)) {
            return Math.max(super.glyphLevel(glyphClass), armor.buffedLvl());
        }
        return super.glyphLevel(glyphClass);
    }

    @Override
    public boolean isImmune(Class effect) {
        // Buff attachment asks this before prepareArena has necessarily materialized
        // the private equipment.  Do not force texture-backed Item initialization here.
        if (armor != null
                && effect == com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class
                && armor.hasGlyph(Brimstone.class, this)) return true;
        return super.isImmune(effect);
    }

    @Override
    public float speed() {
        ensureEquipment();
        float result = armor.speedFactor(this, super.speed());
        return phase == Phase.EXHAUSTION ? result * 1.5f : result;
    }

    @Override
    public float stealth() {
        ensureEquipment();
        return armor.stealthFactor(this, super.stealth());
    }

    @Override
    public int defenseSkill(Char enemy) {
        ensureEquipment();
        return Math.round(armor.evasionFactor(this, super.defenseSkill(enemy)));
    }

    @Override
    protected int damageCap(Object source, DamageTag... tags) {
        int cap = Math.max(0, FINAL_DAMAGE_CAP
                - (TowerBoss.towerRulesActive() && adaptation == Adaptation.OTHER ? 30 : 0));
        if (Dungeon.hero != null && Dungeon.hero.belongings != null
                && Dungeon.hero.belongings.thrownWeapon != null) {
            cap = thrownDamageCap(cap, thrownResistanceHits);
        }
        return combineDamageCap(cap, buff(HungerKnightConsumedProtection.class) != null
                && TowerBoss.towerRulesActive());
    }

    static int thrownDamageCap(int baseCap, int hits) {
        return Math.max(0, baseCap) >> Math.min(30, Math.max(0, hits));
    }

    public void onThrownWeaponResolved(boolean hit, int hpBefore, int shieldBefore) {
        if (hit && (HP < hpBefore || shielding() < shieldBefore)) {
            thrownResistanceHits = Math.min(30, thrownResistanceHits + 1);
        }
    }

    @Override
    public void damage(int damage, Object source, DamageTag... tags) {
        int hpBefore = HP;
        int shieldBefore = shielding();
        super.damage(damage, source, tags);
        boolean effectiveDamage = HP < hpBefore || shielding() < shieldBefore;
        if (resetsThrownResistance(source, containsTag(tags, DamageTag.MELEE),
                containsTag(tags, DamageTag.PHYSICAL), effectiveDamage)) {
            thrownResistanceHits = 0;
        }
    }

    @Override
    protected int modifyFinalDamage(int damage, Object source, DamageTag... tags) {
        if (transition != Transition.NONE) return 0;
        int result = Math.max(0, super.modifyFinalDamage(damage, source, tags));
        if (TowerBoss.towerRulesActive()) result = Math.min(damageCap(source, tags), result);
        int capped = result;
        int lock = nextUnfinishedLockHP();
        if (lock < 0) return capped;
        int untilLock = Math.max(0, HP - lock);
        if (capped >= untilLock) {
            transition = Transition.ARMED;
            return untilLock;
        }
        return capped;
    }

    @Override
    public float previewFinalDamage(float damage, Object source, DamageTag... tags) {
        if (transition != Transition.NONE) return 0f;
        float result = Math.max(0f, damage);
        if (TowerBoss.towerRulesActive()) result = Math.min(damageCap(source, tags), result);
        int lock = nextUnfinishedLockHP();
        return lock < 0 ? result : Math.min(result, Math.max(0, HP - lock));
    }

    @Override
    public boolean isInvulnerable(Class effect) {
        return transition != Transition.NONE || super.isInvulnerable(effect);
    }

    private int nextUnfinishedLockHP() {
        if ((phaseLocks & 1) == 0) return FIRST_LOCK_HP;
        if ((phaseLocks & 2) == 0) return SECOND_LOCK_HP;
        return -1;
    }

    private boolean advanceTransition() {
        if (transition == Transition.NONE) return false;
        clearPendingSkill();
        if ((phaseLocks & 1) == 0) {
            phaseLocks |= 1;
            phase = Phase.DEPLETION;
        } else if ((phaseLocks & 2) == 0) {
            phaseLocks |= 2;
            phase = Phase.EXHAUSTION;
        }
        transition = Transition.NONE;
        enterPhase(phase);
        finishBossAction();
        if (sprite instanceof HungerKnightSprite) {
            ((HungerKnightSprite) sprite).phaseTransition();
        }
        if (sprite != null) {
            String message = Messages.get(this,
                    phase == Phase.DEPLETION ? "phase_depletion" : "phase_exhaustion");
            yell(message);
        }
        flushPendingTalentAnnouncement();
        spend(TICK);
        return true;
    }

    @Override
    protected boolean act() {
        initializeEncounter();
        if (pendingSkill != Skill.NONE && (paralysed > 0 || state == SLEEPING)) {
            pendingPaused = true;
            showPendingTelegraph();
            return super.act();
        }
        if (transition != Transition.NONE && paralysed <= 0 && state != SLEEPING) {
            return advanceTransition();
        }
        if (restoreGrace) return consumeRestoreGrace();
        if (pendingPaused) return rearmPending();
        if (pendingSkill != Skill.NONE) return advancePending();

        Char target = specialTarget();
        int comboTrigger = nextComboTrigger();
        if (comboTrigger != 0 && validTarget(target)) {
            comboTriggerBits |= comboTrigger;
            return telegraph(Skill.COMBO, target, warningLine(target, 3));
        }
        if (pullCooldownReady()) {
            Char pullTarget = pullTarget(target);
            int pullCell = pullTarget == null ? -1 : pullCellFor(pullTarget);
            if (pullCell != -1) {
                pendingPullCell = pullCell;
                if (telegraph(Skill.PULL, pullTarget,
                        new int[]{pullTarget.pos, pullCell})) return true;
                pendingPullCell = -1;
            }
        }
        if (quakeCooldown <= 0 && canQuake()) return performQuake();
        if (heavyCooldown <= 0 && validTarget(target) && canAttack(target)) {
            return telegraph(Skill.HEAVY, target, heavyWarningCells());
        }
        if (thrustCooldown <= 0 && canThrust(target)) {
            return telegraph(Skill.THRUST, target, thrustLine(target));
        }
        boolean completed = super.act();
        if (completed) finishBossAction();
        else waitingForAttackCompletion = true;
        return completed;
    }

    private Char specialTarget() {
        if (validTarget(enemy)) return enemy;
        return validTarget(Dungeon.hero) ? Dungeon.hero : null;
    }

    private boolean validTarget(Char target) {
        return TowerBoss.isPlayerSideTarget(target) && target != this && target.isAlive()
                && Dungeon.level != null
                && target.pos >= 0 && target.pos < Dungeon.level.length();
    }

    private boolean pullCooldownReady() {
        return !TowerBoss.towerRulesActive() || Actor.absoluteTime() >= pullCooldownUntil;
    }

    private Char pullTarget(Char preferred) {
        if (!TowerBoss.towerRulesActive() || Dungeon.level == null
                || !prepareFieldOfViewForPathfinding()) return null;
        if (validPullTarget(preferred)) return preferred;
        ArrayList<Char> candidates = new ArrayList<>();
        for (Char candidate : Actor.chars()) {
            if (validPullTarget(candidate)) candidates.add(candidate);
        }
        candidates.sort(Comparator.comparingInt(ch -> Dungeon.level.distance(pos, ch.pos)));
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    private boolean validPullTarget(Char candidate) {
        return validTarget(candidate) && isPullTargetAllowed(candidate,
                fieldOfView != null && candidate.pos < fieldOfView.length
                        && fieldOfView[candidate.pos]);
    }

    static boolean isPullTargetAllowed(Char candidate, boolean visible) {
        return candidate != null && candidate.isAlive() && visible
                && candidate.alignment != null
                && candidate.alignment != Char.Alignment.NEUTRAL
                && !(candidate instanceof TowerBoss);
    }

    private int pullCellFor(Char target) {
        if (Dungeon.level == null || target == null) return -1;
        ArrayList<Integer> candidates = new ArrayList<>();
        int width = Dungeon.level.width();
        for (int offset : PathFinder.NEIGHBOURS8) {
            int cell = pos + offset;
            if (cell < 0 || cell >= Dungeon.level.length()) continue;
            int dx = Math.abs(cell % width - pos % width);
            int dy = Math.abs(cell / width - pos / width);
            if (dx > 1 || dy > 1 || (dx == 0 && dy == 0)
                    || !Dungeon.level.passable[cell] || Dungeon.level.solid[cell]
                    || Dungeon.level.pit[cell] || Actor.findChar(cell) != null) continue;
            candidates.add(cell);
        }
        candidates.sort(Comparator.comparingInt((Integer cell) -> Dungeon.level.distance(target.pos, cell))
                .thenComparingInt(Integer::intValue));
        return candidates.isEmpty() ? -1 : candidates.get(0);
    }

    private void resolvePull() {
        if (!TowerBoss.towerRulesActive() || Dungeon.level == null) return;
        Char target = Actor.findCharById(pendingTargetId);
        int destination = pendingPullCell;
        if (!validPullTarget(target) || destination < 0 || destination >= Dungeon.level.length()
                || !Dungeon.level.passable[destination] || Dungeon.level.solid[destination]
                || Dungeon.level.pit[destination] || Actor.findChar(destination) != null
                || !Dungeon.level.adjacent(pos, destination)) return;

        int oldPos = target.pos;
        target.move(destination, false);
        if (target.sprite != null) target.sprite.move(oldPos, destination);
        if (target == Dungeon.hero) Dungeon.observe();

        int healing;
        if (target == Dungeon.hero) {
            int hpBefore = target.HP;
            skillAttack(target, 1f, Skill.PULL);
            healing = pullHealingForTarget(true, Math.max(0, hpBefore - target.HP));
        } else {
            int remainingHP = Math.max(0, target.HP);
            Buff.detach(target, ChampionEnemy.class);
            target.dieWithoutRewards(this);
            healing = pullHealingForTarget(false, remainingHP);
            PotionOfCleansing.cleanse(this, 5f, false);
            Buff.affect(this, HungerKnightConsumedProtection.class, 5f).setOwnerId(id());
        }

        int ceiling = phase == Phase.AWAKENING ? HT
                : phase == Phase.DEPLETION ? FIRST_LOCK_HP : SECOND_LOCK_HP;
        HP = Math.min(ceiling, HP + healing);
        Buff.affect(this, Adrenaline.class, 10f);
        pullCooldownUntil = Actor.absoluteTime() + pullCooldownForTarget(target == Dungeon.hero);
    }

    public static void onPotionDrank(Hero hero, boolean challengeAlreadyPoisoned) {
        if (hero == null || !TowerBoss.towerRulesActive() || Dungeon.level == null) return;
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob instanceof HungerKnight && mob.isAlive()
                    && ((HungerKnight) mob).adaptation == Adaptation.RESOURCE) {
                HungerKnightPotionPressure.onPotionDrank(hero, mob.id(), challengeAlreadyPoisoned);
                return;
            }
        }
    }

    public static boolean hasResourceAdaptationOwner(int ownerId) {
        if (!TowerBoss.towerRulesActive() || Dungeon.level == null) return false;
        for (Mob mob : Dungeon.level.mobs) {
            if (mob instanceof HungerKnight && mob.id() == ownerId && mob.isAlive()) {
                return ((HungerKnight) mob).adaptation == Adaptation.RESOURCE;
            }
        }
        return false;
    }

    private void clearArenaMobsOnce() {
        if (thirdPhaseCleanupDone || !TowerBoss.towerRulesActive()
                || !(Dungeon.level instanceof TowerBossLevel)) return;
        thirdPhaseCleanupDone = true;
        for (Char character : Actor.chars().toArray(new Char[0])) {
            if (character == Dungeon.hero || character == this || !character.isAlive()
                    || Char.hasProp(character, Property.BOSS)) continue;
            character.dieWithoutRewards(this);
        }
    }

    private int nextComboTrigger() {
        if (phase != Phase.EXHAUSTION) return 0;
        if ((comboTriggerBits & 1) == 0) return 1;
        if (HP <= 200 && (comboTriggerBits & 2) == 0) return 2;
        if (HP <= 100 && (comboTriggerBits & 4) == 0) return 4;
        return 0;
    }

    private boolean telegraph(Skill skill, Char target, int[] cells) {
        if (skill == null || skill == Skill.NONE || !validTarget(target)
                || cells == null || cells.length == 0) return false;
        pendingSkill = skill;
        skillMarkedTargets.clear();
        pendingCells = cells.clone();
        pendingTargetId = target.id();
        pendingTargetCell = target.pos;
        if (skill == Skill.THRUST) {
            pendingThrustAttackCount = thrustAttackCount(Dungeon.level.adjacent(pos, target.pos));
        }
        pendingTurns = 1;
        pendingPaused = false;
        comboStrikeIndex = 0;
        announceSkill(skill);
        showPendingTelegraph();
        finishBossAction();
        spend(TICK);
        return true;
    }

    private boolean advancePending() {
        if (pendingSkill == Skill.NONE) return false;
        if (pendingTurns > 1) {
            pendingTurns--;
            showPendingTelegraph();
            finishBossAction();
            spend(TICK);
            return true;
        }
        Skill skill = pendingSkill;
        if (skill == Skill.THRUST && beginThrustResolution()) return false;
        if (skill == Skill.COMBO && beginComboResolution()) return false;
        switch (skill) {
            case HEAVY:
                resolveHeavy();
                break;
            case COMBO:
                resolveCombo();
                break;
            case PULL:
                resolvePull();
                break;
            default:
                break;
        }
        finishPendingSkill(skill);
        return true;
    }

    private void finishPendingSkill(Skill skill) {
        clearPendingSkill();
        finishBossAction();
        if (skill == Skill.HEAVY) heavyCooldown = heavyCooldownLength();
        else if (skill == Skill.THRUST) thrustCooldown = thrustCooldownLength();
        spend(TICK);
    }

    private void resolveHeavy() {
        Char target = Actor.findCharById(pendingTargetId);
        if (!validTarget(target) || !canAttack(target)) return;
        if (sprite instanceof HungerKnightSprite) ((HungerKnightSprite) sprite).charge();
        skillAttack(target, 1.5f, Skill.HEAVY);
    }

    private boolean canThrust(Char target) {
        if (!validTarget(target)) return false;
        int distance = Dungeon.level.distance(pos, target.pos);
        if (distance < 2 || distance > 6) return false;
        Ballistica shot = new Ballistica(pos, target.pos, Ballistica.PROJECTILE);
        return shot.collisionPos == target.pos;
    }

    private int[] thrustLine(Char target) {
        if (!validTarget(target)) return new int[0];
        Ballistica shot = new Ballistica(pos, target.pos, Ballistica.PROJECTILE);
        int size = Math.min(shot.dist, shot.path.size() - 1);
        int[] cells = new int[Math.max(0, size)];
        for (int i = 0; i < cells.length; i++) cells[i] = shot.path.get(i + 1);
        return cells;
    }

    private boolean beginThrustResolution() {
        if (Dungeon.level == null || pendingCells.length == 0) return false;
        clearPendingWarnings();
        HashSet<Integer> red = thrustWarningCells(false);
        HashSet<Integer> orange = thrustWarningCells(true);
        ArrayList<Char> victims = new ArrayList<>();
        for (Char target : Actor.chars()) {
            if (validTarget(target) && (red.contains(target.pos) || orange.contains(target.pos))) victims.add(target);
        }
        int destination = pos;
        int steps = 0;
        for (int cell : pendingCells) {
            if (steps >= 5 || cell < 0 || cell >= Dungeon.level.length()
                    || Dungeon.level.solid[cell] || !Dungeon.level.passable[cell]) break;
            Char occupant = Actor.findChar(cell);
            if (occupant != null) {
                break;
            }
            destination = cell;
            steps++;
        }
        boolean moving = false;
        if (destination != pos) {
            int oldPos = pos;
            move(destination, false);
            moving = safeMoveSprite(oldPos, destination);
        }
        // Start the attack after moveSprite selects its run animation so the
        // visible thrust remains active during the position tween.
        if (sprite instanceof HungerKnightSprite) ((HungerKnightSprite) sprite).thrust();
        for (Char target : victims) {
            boolean twice = red.contains(target.pos);
            skillAttack(target, 1f, Skill.THRUST);
            if (twice && validTarget(target)) skillAttack(target, 0.5f, Skill.THRUST);
        }
        if (moving) {
            thrustResolving = true;
            return true;
        }
        return false;
    }

    private HashSet<Integer> thrustWarningCells(boolean adjacent) {
        HashSet<Integer> red = new HashSet<>();
        if (Dungeon.level == null) return red;
        for (int cell : pendingCells) {
            if (cell < 0 || cell >= Dungeon.level.length() || Dungeon.level.solid[cell]) break;
            red.add(cell);
        }
        if (!adjacent) return red;
        HashSet<Integer> orange = new HashSet<>();
        for (int cell : red) for (int offset : PathFinder.NEIGHBOURS8) {
            int neighbor = cell + offset;
            if (neighbor >= 0 && neighbor < Dungeon.level.length()
                    && Dungeon.level.adjacent(cell, neighbor) && !Dungeon.level.solid[neighbor]
                    && !red.contains(neighbor)) orange.add(neighbor);
        }
        return orange;
    }

    private boolean canQuake() {
        if (Dungeon.level == null) return false;
        int count = 0;
        for (Char target : Actor.chars()) {
            if (validQuakeTarget(target) && Dungeon.level.distance(pos, target.pos) <= 1) count++;
        }
        return count >= 3;
    }

    private boolean performQuake() {
        skillMarkedTargets.clear();
        ArrayList<Char> victims = new ArrayList<>();
        for (Char target : Actor.chars()) {
            if (validQuakeTarget(target) && Dungeon.level.distance(pos, target.pos) <= 1) {
                victims.add(target);
            }
        }
        if (sprite instanceof HungerKnightSprite) ((HungerKnightSprite) sprite).charge();
        if (sprite != null) yell(Messages.get(this, "quake"));
        for (Char target : victims) {
            skillAttack(target, 0.75f, Skill.QUAKE);
            Buff.prolong(target, Vertigo.class, 3f);
            int aim = cellBeyond(target.pos, 3);
            if (aim != target.pos) {
                WandOfBlastWave.throwCharImmediately(target,
                        new Ballistica(target.pos, aim, Ballistica.MAGIC_BOLT),
                        2, false, false, this, null);
            }
        }
        finishBossAction();
        quakeCooldown = 6;
        spend(TICK);
        return true;
    }

    private boolean validQuakeTarget(Char target) {
        return target != null && target != this && target.isAlive() && Dungeon.level != null
                && target.pos >= 0 && target.pos < Dungeon.level.length();
    }

    private int cellBeyond(int from, int steps) {
        if (Dungeon.level == null) return from;
        int width = Dungeon.level.width();
        int dx = Integer.compare(from % width, pos % width);
        int dy = Integer.compare(from / width, pos / width);
        int x = Math.max(0, Math.min(width - 1, from % width + dx * steps));
        int y = Math.max(0, Math.min(Dungeon.level.height() - 1, from / width + dy * steps));
        return x + y * width;
    }

    private void resolveCombo() {
        Char target = Actor.findCharById(pendingTargetId);
        if (!validTarget(target) || target.pos != pendingTargetCell) return;
        approachForCombo(target, 3);
        if (!canAttack(target)) return;
        if (sprite instanceof HungerKnightSprite) ((HungerKnightSprite) sprite).thrust();
        for (; comboStrikeIndex < 3 && validTarget(target) && canAttack(target);
             comboStrikeIndex++) {
            skillAttack(target, 0.5f, Skill.COMBO);
        }
    }

    /**
     * Starts the animated combo and returns true only when Actor processing must
     * wait for its callback chain. Headless and detached-sprite paths resolve
     * synchronously through {@link #resolveCombo()}.
     */
    private boolean beginComboResolution() {
        Char target = comboTarget();
        if (target == null) return false;
        approachForCombo(target, 3);
        if (!canAttack(target) || !comboSpriteReady()) return false;
        comboResolving = true;
        comboCompletionHandled = false;
        playNextComboStrike();
        return true;
    }

    private Char comboTarget() {
        Char target = Actor.findCharById(pendingTargetId);
        return validTarget(target) && target.pos == pendingTargetCell ? target : null;
    }

    private boolean comboSpriteReady() {
        return sprite instanceof HungerKnightSprite && sprite.visible && sprite.parent != null;
    }

    private void playNextComboStrike() {
        if (!comboResolving || comboCompletionHandled) return;
        Char target = comboTarget();
        if (comboStrikeIndex >= 3 || target == null || !canAttack(target)) {
            finishComboResolution();
            return;
        }
        if (!comboSpriteReady()) {
            resolveRemainingComboWithoutAnimation(target);
            finishComboResolution();
            return;
        }
        final int expectedStrike = comboStrikeIndex;
        ((HungerKnightSprite) sprite).thrust(new Callback() {
            @Override
            public void call() {
                completeComboStrike(expectedStrike);
            }
        });
    }

    private void completeComboStrike(int expectedStrike) {
        if (!comboResolving || comboCompletionHandled || comboStrikeIndex != expectedStrike) return;
        Char target = comboTarget();
        if (target != null && canAttack(target)) {
            skillAttack(target, 0.5f, Skill.COMBO);
            comboStrikeIndex++;
        }
        playNextComboStrike();
    }

    private void resolveRemainingComboWithoutAnimation(Char target) {
        while (comboStrikeIndex < 3 && validTarget(target)
                && target.pos == pendingTargetCell && canAttack(target)) {
            skillAttack(target, 0.5f, Skill.COMBO);
            comboStrikeIndex++;
        }
    }

    private void finishComboResolution() {
        if (!comboResolving || comboCompletionHandled) return;
        comboCompletionHandled = true;
        comboResolving = false;
        clearPendingSkill();
        finishBossAction();
        spend(TICK);
        next();
    }

    private void skillAttack(Char target, float multiplier, Skill skill) {
        Skill previous = resolvingSkill;
        resolvingSkill = skill;
        try {
            attack(target, multiplier, 0f, 1f, DamageTag.PHYSICAL, DamageTag.MELEE);
        } finally {
            resolvingSkill = previous;
        }
    }

    private void approachForCombo(Char target, int maximumSteps) {
        if (!prepareFieldOfViewForPathfinding()) return;

        int oldPos = pos;
        for (int i = 0; i < maximumSteps && validTarget(target) && !canAttack(target); i++) {
            int step = Dungeon.findStep(this, target.pos, Dungeon.level.passable,
                    fieldOfView, true);
            if (step == -1 || step == pos || Actor.findChar(step) != null) break;
            move(step, false);
        }
        if (pos != oldPos) safeMoveSprite(oldPos, pos);
    }

    static boolean needsFieldOfViewRefresh(boolean[] fieldOfView, int levelLength) {
        return fieldOfView == null || fieldOfView.length != levelLength;
    }

    private boolean prepareFieldOfViewForPathfinding() {
        if (Dungeon.level == null || pos < 0 || pos >= Dungeon.level.length()) return false;

        int levelLength = Dungeon.level.length();
        if (needsFieldOfViewRefresh(fieldOfView, levelLength)) {
            fieldOfView = new boolean[levelLength];
        }
        Dungeon.level.updateFieldOfView(this, fieldOfView);
        return true;
    }

    private boolean safeMoveSprite(int from, int to) {
        if (sprite == null || from == to) return false;
        if (Dungeon.level != null && Dungeon.level.heroFOV != null) {
            moveSprite(from, to);
            return sprite.isMoving;
        } else {
            sprite.place(to);
            return false;
        }
    }

    private int[] warningLine(Char target, int maximumSteps) {
        if (!validTarget(target)) return new int[0];
        Ballistica line = new Ballistica(pos, target.pos, Ballistica.STOP_SOLID);
        int length = Math.min(maximumSteps, Math.min(line.dist, line.path.size() - 1));
        int[] cells = new int[Math.max(1, length)];
        if (length == 0) cells[0] = target.pos;
        else for (int i = 0; i < length; i++) cells[i] = line.path.get(i + 1);
        return cells;
    }

    private int[] heavyWarningCells() {
        if (Dungeon.level == null) return new int[0];
        ensureEquipment();
        int reach = Math.max(1, weapon.reachFactor(this) + phaseClawReachBonus());
        return heavyWarningCandidates(Dungeon.level.width(), Dungeon.level.height(), pos, reach,
                cell -> Dungeon.level.adjacent(pos, cell)
                        || weapon.canReach(this, cell, phaseClawReachBonus()));
    }

    private void clearPendingSkill() {
        clearPendingWarnings();
        skillMarkedTargets.clear();
        pendingSkill = Skill.NONE;
        pendingCells = new int[0];
        pendingTargetId = -1;
        pendingTargetCell = -1;
        pendingTurns = 0;
        pendingPaused = false;
        restoreGrace = false;
        comboStrikeIndex = 0;
        pendingThrustAttackCount = 2;
        pendingPullCell = -1;
    }

    private boolean rearmPending() {
        pendingPaused = false;
        showPendingTelegraph();
        GLog.w(Messages.get(this, "rearm"));
        finishBossAction();
        spend(TICK);
        return true;
    }

    private boolean consumeRestoreGrace() {
        restoreGrace = false;
        pendingPaused = false;
        showPendingTelegraph();
        finishBossAction();
        spend(TICK);
        return true;
    }

    private void announceSkill(Skill skill) {
        if (sprite instanceof HungerKnightSprite) {
            HungerKnightSprite hungerSprite = (HungerKnightSprite) sprite;
            if (skill == Skill.THRUST || skill == Skill.COMBO) hungerSprite.thrust();
            else hungerSprite.charge();
        }
        if (sprite != null) yell(Messages.get(this, skill.name().toLowerCase()));
    }

    private void showPendingTelegraph() {
        clearPendingWarnings();
        if (sprite == null || sprite.parent == null || Dungeon.level == null) return;
        if (pendingSkill == Skill.THRUST) {
            for (int cell : thrustWarningCells(true)) addThrustWarning(cell, 0xD98232);
            for (int cell : thrustWarningCells(false)) addThrustWarning(cell, 0xFF0000);
            return;
        }
        int color = pendingSkill == Skill.COMBO ? 0xE8C84A
                : pendingSkill == Skill.THRUST ? 0xD98232 : 0xD34B3F;
        for (int cell : pendingCells) {
            if (cell >= 0 && cell < Dungeon.level.length()) {
                TargetedCell warning = new TargetedCell(cell, color).ownedBy(this);
                sprite.parent.addToBack(warning);
                pendingWarnings.add(warning);
            }
        }
    }

    private void addThrustWarning(int cell, int color) {
        TargetedCell warning = new TargetedCell(cell, color).ownedBy(this);
        sprite.parent.addToBack(warning);
        pendingWarnings.add(warning);
    }

    private void clearPendingWarnings() {
        TargetedCell.clear(this);
        if (pendingWarnings == null) pendingWarnings = new ArrayList<>();
        for (TargetedCell warning : pendingWarnings) warning.killAndErase();
        pendingWarnings.clear();
    }

    private int heavyCooldownLength() { return phase == Phase.AWAKENING ? 8 : 7; }
    private int thrustCooldownLength() { return phase == Phase.AWAKENING ? 6 : 5; }

    @Override
    public void onMotionComplete() {
        super.onMotionComplete();
        if (thrustResolving) {
            thrustResolving = false;
            finishPendingSkill(Skill.THRUST);
            next();
        }
    }

    @Override
    public void onAttackComplete() {
        super.onAttackComplete();
        if (waitingForAttackCompletion) {
            waitingForAttackCompletion = false;
            finishBossAction();
        }
    }

    @Override
    public void notice() {
        super.notice();
        initializeEncounter();
        if (!noticeAnnounced) {
            noticeAnnounced = true;
            if (sprite != null) {
                yell(Messages.get(this, "notice"));
            }
        }
        flushPendingTalentAnnouncement();
    }

    @Override
    public void cleanupArena(TowerBossLevel level) {
        cleanupEncounterEffects();
    }

    private void cleanupEncounterEffects() {
        clearPendingSkill();
        comboResolving = false;
        comboCompletionHandled = true;
        if (sprite instanceof HungerKnightSprite) {
            ((HungerKnightSprite) sprite).cancelSpecialCallback();
        }
        Buff.detach(this, HungerKnightConsumedProtection.class);
        Hero hero = Dungeon.hero;
        boolean releasedMagicLease = releasePlayerSideMagicLeases();
        if (hero == null) return;
        HungerKnightEquipmentSeal.release(hero, id());
        HungerKnightOverburden.release(hero, id());
        HungerKnightDegradeLease.release(hero, id());
        HungerKnightPotionPressure.release(hero, id());
        if (!releasedMagicLease) {
            HungerKnightMagicLease.releaseAll(hero);
        }
        if (phase == Phase.EXHAUSTION) {
            HungerKnightMagicLease.cleanupLegacyOrphanedImmunity(hero);
        }
        HungerKnightTalentSeal.release(hero, id());
        HungerKnightPressure.release(hero, id());
        refreshHeroDerivedState(hero);
    }

    private void acquirePlayerSideMagicLeases() {
        if (!TowerBoss.towerRulesActive()) return;
        if (Dungeon.hero != null) HungerKnightMagicLease.acquire(Dungeon.hero, id());
        for (Char character : Actor.chars()) {
            if (TowerBoss.isPlayerAlly(character)) HungerKnightMagicLease.acquire(character, id());
        }
    }

    private boolean releasePlayerSideMagicLeases() {
        boolean released = false;
        for (Char character : Actor.chars().toArray(new Char[0])) {
            released |= HungerKnightMagicLease.release(character, id());
        }
        if (Dungeon.hero != null) {
            released |= HungerKnightMagicLease.release(Dungeon.hero, id());
        }
        return released;
    }

    private static void refreshHeroDerivedState(Hero hero) {
        if (hero == null) return;
        hero.updateHT(false);
        if (Dungeon.level != null && Dungeon.level.heroFOV != null) Dungeon.observe();
    }

    /** Removes every orphaned Hunger-Knight source after recovery finds no live owner. */
    public static void cleanupOrphanedEffects(Hero hero) {
        if (hero == null) return;
        LinkedHashSet<Integer> owners = new LinkedHashSet<>();
        for (HungerKnightTalentSeal buff : hero.buffs(HungerKnightTalentSeal.class)) {
            owners.add(buff.ownerId());
        }
        for (HungerKnightEquipmentSeal buff : hero.buffs(HungerKnightEquipmentSeal.class)) {
            owners.add(buff.ownerId());
        }
        for (HungerKnightOverburden buff : hero.buffs(HungerKnightOverburden.class)) {
            owners.add(buff.ownerId());
        }
        for (HungerKnightMagicLease buff : hero.buffs(HungerKnightMagicLease.class)) {
            owners.add(buff.ownerId());
        }
        for (Char character : Actor.chars()) {
            for (HungerKnightMagicLease buff : character.buffs(HungerKnightMagicLease.class)) {
                owners.add(buff.ownerId());
            }
        }
        for (HungerKnightDegradeLease buff : hero.buffs(HungerKnightDegradeLease.class)) {
            owners.add(buff.ownerId());
        }
        for (HungerKnightPotionPressure buff : hero.buffs(HungerKnightPotionPressure.class)) {
            owners.add(buff.ownerId());
        }
        for (HungerKnightPressure buff : hero.buffs(HungerKnightPressure.class)) {
            owners.add(buff.ownerId());
        }
        for (int owner : owners) {
            HungerKnightEquipmentSeal.release(hero, owner);
            HungerKnightOverburden.release(hero, owner);
            for (Char character : Actor.chars().toArray(new Char[0])) {
                HungerKnightMagicLease.release(character, owner);
            }
            HungerKnightMagicLease.release(hero, owner);
            HungerKnightDegradeLease.release(hero, owner);
            HungerKnightPotionPressure.release(hero, owner);
            HungerKnightPressure.release(hero, owner);
            HungerKnightTalentSeal.release(hero, owner);
        }
        HungerKnightMagicLease.cleanupLegacyOrphanedImmunity(hero);
        refreshHeroDerivedState(hero);
    }

    @Override
    public void die(Object cause) {
        if (!rewardDropped) {
            rewardDropped = true;
            if (Dungeon.level != null) {
                Dungeon.level.drop(TowerBossRewardGenerator.createReward(
                        Dungeon.seed, Dungeon.depth, towerBossId()), pos).sprite.drop(pos);
            }
            if (sprite != null) yell(Messages.get(this, "defeated"));
        }
        cleanupEncounterEffects();
        super.die(cause);
    }

    public Phase phase() {
        return phase;
    }

    @Override
    public String description() {
        ensureEquipment();
        return Messages.get(this, "desc") + "\n\n"
                + Messages.get(this, "equipment", weapon.name(), armor.name());
    }

    Weapon weaponForTest() {
        ensureEquipment();
        return weapon;
    }

    Armor armorForTest() {
        ensureEquipment();
        return armor;
    }

    int finalDamageForTest(int damage) {
        return modifyFinalDamage(damage, null);
    }

    boolean transitionArmedForTest() {
        return transition == Transition.ARMED;
    }

    void completeTransitionForTest() {
        if (transition == Transition.NONE) transition = Transition.ARMED;
        advanceTransition();
    }

    void initializeEncounterForTest() { initializeEncounter(); }
    void cleanupEncounterForTest() { cleanupEncounterEffects(); }
    int heavyCooldownLengthForTest() { return heavyCooldownLength(); }
    int thrustCooldownLengthForTest() { return thrustCooldownLength(); }
    float phaseAttackDelayMultiplierForTest() { return phase == Phase.EXHAUSTION ? 0.75f : 1f; }
    void setPendingForTest(Skill skill, int[] cells, int targetCell, int turns) {
        pendingSkill = skill;
        pendingCells = cells == null ? new int[0] : cells.clone();
        pendingTargetCell = targetCell;
        pendingTurns = turns;
    }
    void setPendingPausedForTest(boolean value) { pendingPaused = value; }
    boolean pendingPausedForTest() { return pendingPaused; }
    Skill pendingSkillForTest() { return pendingSkill; }
    int[] pendingCellsForTest() { return pendingCells.clone(); }
    int pendingTargetCellForTest() { return pendingTargetCell; }
    int pendingTurnsForTest() { return pendingTurns; }
    boolean restoreGraceForTest() { return restoreGrace; }
    boolean consumeRestoreGraceForTest() { return consumeRestoreGrace(); }
    void forcePhaseForTest(Phase value, int locks) { phase = value; phaseLocks = locks; }
    int nextComboTriggerForTest() { return nextComboTrigger(); }
    void consumeComboTriggerForTest(int trigger) { comboTriggerBits |= trigger; }
    void setCooldownsForTest(int heavy, int thrust, int quake) {
        heavyCooldown = heavy;
        thrustCooldown = thrust;
        quakeCooldown = quake;
    }
    void finishBossActionForTest() { finishBossAction(); }
    int[] cooldownsForTest() { return new int[]{heavyCooldown, thrustCooldown, quakeCooldown}; }
    void forceAdaptationForTest(Adaptation value) { adaptation = value; }
    void setResolvingSkillForTest(Skill value) { resolvingSkill = value; skillMarkedTargets.clear(); }
    void setPendingPullForTest(int pullCell, int targetCell, float cooldownUntil) {
        pendingSkill = Skill.PULL;
        pendingCells = new int[]{pos, targetCell, pullCell};
        pendingTargetId = 12345;
        pendingTargetCell = targetCell;
        pendingPullCell = pullCell;
        pullCooldownUntil = cooldownUntil;
    }
    boolean pendingPullForTest() { return pendingSkill == Skill.PULL; }
    int pendingPullCellForTest() { return pendingPullCell; }
    float pullCooldownUntilForTest() { return pullCooldownUntil; }
    int meleeHungerForTest(Skill skill) { return meleeHungerFor(skill); }
    void setComboStrikeIndexForTest(int value) { comboStrikeIndex = value; }
    int comboStrikeIndexForTest() { return comboStrikeIndex; }
    int adaptationActionsForTest() { return adaptationActions; }

    static int equipmentLevelForRollForTest(int roll) {
        return equipmentLevelForRoll(Math.max(0, Math.min(99, roll)));
    }
    void setEquipmentLevelsForTest(int weapon, int armor) {
        weaponLevel = weapon;
        armorLevel = armor;
    }
    void setThrustResolvingForTest(boolean value) { thrustResolving = value; }
    boolean thrustResolvingForTest() { return thrustResolving; }

    int baseAccuracyForTest() { return BASE_ACCURACY; }
    int baseEvasionForTest() { return 25; }
    Class<? extends MeleeWeapon> weaponClassForTest() { return weaponClass; }
    int weaponLevelForTest() { return weaponLevel; }
    Class<? extends Weapon.Enchantment> weaponEnchantClassForTest() { return weaponEnchantClass; }
    Class<? extends Armor> armorClassForTest() { return armorClass; }
    int armorLevelForTest() { return armorLevel; }
    Class<? extends Armor.Glyph> armorGlyphClassForTest() { return armorGlyphClass; }

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        if (weapon != null) bundle.put(WEAPON, weapon);
        if (armor != null) bundle.put(ARMOR, armor);
        bundle.put(WEAPON_CLASS, weaponClass.getName());
        bundle.put(WEAPON_LEVEL, weaponLevel);
        bundle.put(WEAPON_ENCHANT, weaponEnchantClass.getName());
        bundle.put(ARMOR_CLASS, armorClass.getName());
        bundle.put(ARMOR_LEVEL, armorLevel);
        bundle.put(ARMOR_GLYPH, armorGlyphClass.getName());
        bundle.put(PHASE, phase.ordinal());
        bundle.put(PHASE_LOCKS, phaseLocks);
        bundle.put(TRANSITION, transition.ordinal());
        bundle.put(ENCOUNTER_INITIALIZED, encounterInitialized);
        bundle.put(TALENT_PHASE_BITS, talentPhaseBits);
        bundle.put(SEALED_TALENTS, sealedTalentNames.toArray(new String[0]));
        bundle.put(ADAPTATION, adaptation.ordinal());
        bundle.put(BOSS_ACTIONS, bossActions);
        bundle.put(ADAPTATION_ACTIONS, adaptationActions);
        bundle.put(REWARD_DROPPED, rewardDropped);
        bundle.put(NOTICE_ANNOUNCED, noticeAnnounced);
        bundle.put(PENDING_SKILL, pendingSkill.ordinal());
        bundle.put(PENDING_CELLS, pendingCells);
        bundle.put(PENDING_TARGET_ID, pendingTargetId);
        bundle.put(PENDING_TARGET_CELL, pendingTargetCell);
        bundle.put(PENDING_TURNS, pendingTurns);
        bundle.put(PENDING_THRUST_ATTACK_COUNT, pendingThrustAttackCount);
        bundle.put(PENDING_PULL_CELL, pendingPullCell);
        bundle.put(PULL_COOLDOWN_UNTIL, pullCooldownUntil);
        bundle.put(THIRD_PHASE_CLEANUP_DONE, thirdPhaseCleanupDone);
        bundle.put(PENDING_PAUSED, pendingPaused);
        bundle.put(HEAVY_COOLDOWN, heavyCooldown);
        bundle.put(THRUST_COOLDOWN, thrustCooldown);
        bundle.put(QUAKE_COOLDOWN, quakeCooldown);
        bundle.put(COMBO_TRIGGER_BITS, comboTriggerBits);
        bundle.put(COMBO_STRIKE_INDEX, comboStrikeIndex);
        bundle.put(TALENT_ANNOUNCEMENT_PENDING, talentAnnouncementPending);
        bundle.put(PENDING_ORDINARY_TALENT, pendingOrdinaryTalent);
        bundle.put(PENDING_BOSS_TALENT, pendingBossTalent);
        bundle.put(THROWN_RESISTANCE_HITS, thrownResistanceHits);
        bundle.put(RED_HUNGER_REMAINDER, redHungerRemainder);
        int[] marked = new int[skillMarkedTargets.size()];
        for (int i = 0; i < marked.length; i++) marked[i] = skillMarkedTargets.get(i);
        bundle.put(SKILL_MARKED_TARGETS, marked);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        clearPendingWarnings();
        super.restoreFromBundle(bundle);
        Weapon restoredWeapon = bundle.contains(WEAPON) ? (Weapon) bundle.get(WEAPON) : null;
        Armor restoredArmor = bundle.contains(ARMOR) ? (Armor) bundle.get(ARMOR) : null;
        if (restoredWeapon != null) weapon = restoredWeapon;
        if (restoredArmor != null) armor = restoredArmor;
        weaponClass = classAt(bundle.getString(WEAPON_CLASS), MeleeWeapon.class, weaponClass);
        weaponLevel = clampLevel(bundle.getInt(WEAPON_LEVEL));
        weaponEnchantClass = classAt(bundle.getString(WEAPON_ENCHANT),
                Weapon.Enchantment.class, weaponEnchantClass);
        armorClass = classAt(bundle.getString(ARMOR_CLASS), Armor.class, armorClass);
        armorLevel = clampLevel(bundle.getInt(ARMOR_LEVEL));
        armorGlyphClass = classAt(bundle.getString(ARMOR_GLYPH),
                Armor.Glyph.class, armorGlyphClass);
        phase = enumAt(Phase.values(), bundle.getInt(PHASE), Phase.AWAKENING);
        phaseLocks = Math.max(0, Math.min(3, bundle.getInt(PHASE_LOCKS)));
        transition = enumAt(Transition.values(), bundle.getInt(TRANSITION), Transition.NONE);
        encounterInitialized = bundle.getBoolean(ENCOUNTER_INITIALIZED);
        talentPhaseBits = Math.max(0, Math.min(7, bundle.getInt(TALENT_PHASE_BITS)));
        sealedTalentNames.clear();
        String[] names = bundle.getStringArray(SEALED_TALENTS);
        if (names != null) {
            for (String name : names) {
                try {
                    Talent.valueOf(name);
                    if (!sealedTalentNames.contains(name)) sealedTalentNames.add(name);
                } catch (IllegalArgumentException ignored) {}
            }
        }
        adaptation = enumAt(Adaptation.values(), bundle.getInt(ADAPTATION), Adaptation.NONE);
        thrownResistanceHits = Math.max(0, Math.min(30, bundle.getInt(THROWN_RESISTANCE_HITS)));
        redHungerRemainder = Math.max(0f, Math.min(0.999f, bundle.getFloat(RED_HUNGER_REMAINDER)));
        skillMarkedTargets.clear();
        int[] marked = bundle.getIntArray(SKILL_MARKED_TARGETS);
        if (marked != null) for (int id : marked) skillMarkedTargets.add(id);
        bossActions = Math.max(0, bundle.getInt(BOSS_ACTIONS));
        adaptationActions = Math.max(0, bundle.getInt(ADAPTATION_ACTIONS));
        rewardDropped = bundle.getBoolean(REWARD_DROPPED);
        noticeAnnounced = bundle.getBoolean(NOTICE_ANNOUNCED);
        pendingSkill = enumAt(Skill.values(), bundle.getInt(PENDING_SKILL), Skill.NONE);
        pendingCells = bundle.getIntArray(PENDING_CELLS);
        if (pendingCells == null) pendingCells = new int[0];
        pendingTargetId = bundle.contains(PENDING_TARGET_ID)
                ? bundle.getInt(PENDING_TARGET_ID) : -1;
        pendingTargetCell = bundle.contains(PENDING_TARGET_CELL)
                ? bundle.getInt(PENDING_TARGET_CELL) : -1;
        pendingTurns = pendingSkill == Skill.NONE ? 0
                : Math.max(1, bundle.getInt(PENDING_TURNS));
        pendingThrustAttackCount = bundle.contains(PENDING_THRUST_ATTACK_COUNT)
                ? (bundle.getInt(PENDING_THRUST_ATTACK_COUNT) == 1 ? 1 : 2) : 2;
        pendingPullCell = bundle.contains(PENDING_PULL_CELL) ? bundle.getInt(PENDING_PULL_CELL) : -1;
        pullCooldownUntil = bundle.contains(PULL_COOLDOWN_UNTIL)
                ? Math.max(0f, bundle.getFloat(PULL_COOLDOWN_UNTIL)) : 0f;
        thirdPhaseCleanupDone = bundle.getBoolean(THIRD_PHASE_CLEANUP_DONE);
        pendingPaused = bundle.getBoolean(PENDING_PAUSED);
        heavyCooldown = Math.max(0, bundle.getInt(HEAVY_COOLDOWN));
        thrustCooldown = Math.max(0, bundle.getInt(THRUST_COOLDOWN));
        quakeCooldown = Math.max(0, bundle.getInt(QUAKE_COOLDOWN));
        comboTriggerBits = Math.max(0, Math.min(7, bundle.getInt(COMBO_TRIGGER_BITS)));
        comboStrikeIndex = Math.max(0, Math.min(3, bundle.getInt(COMBO_STRIKE_INDEX)));
        talentAnnouncementPending = bundle.getBoolean(TALENT_ANNOUNCEMENT_PENDING);
        pendingOrdinaryTalent = bundle.getString(PENDING_ORDINARY_TALENT);
        pendingBossTalent = bundle.getString(PENDING_BOSS_TALENT);
        if (pendingOrdinaryTalent == null) pendingOrdinaryTalent = "";
        if (pendingBossTalent == null) pendingBossTalent = "";
        if (pendingSkill == Skill.NONE || pendingCells.length == 0) clearPendingSkill();
        else restoreGrace = true;
    }

    private static <T> T enumAt(T[] values, int ordinal, T fallback) {
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : fallback;
    }

    private static int clampLevel(int level) {
        return Math.max(0, Math.min(LEGACY_MAX_EQUIPMENT_LEVEL, level));
    }

    private static boolean containsTag(DamageTag[] tags, DamageTag wanted) {
        if (tags == null) return false;
        for (DamageTag tag : tags) if (tag == wanted) return true;
        return false;
    }

    private static Talent talentByName(String name) {
        if (name == null || name.isEmpty()) return null;
        try { return Talent.valueOf(name); }
        catch (IllegalArgumentException ignored) { return null; }
    }

    @SuppressWarnings("unchecked")
    private static <T> Class<? extends T> classAt(String name, Class<T> base,
                                                  Class<? extends T> fallback) {
        if (name == null || name.isEmpty()) return fallback;
        try {
            Class<?> resolved = Class.forName(name);
            return base.isAssignableFrom(resolved) ? (Class<? extends T>) resolved : fallback;
        } catch (ClassNotFoundException ignored) {
            return fallback;
        }
    }
}
