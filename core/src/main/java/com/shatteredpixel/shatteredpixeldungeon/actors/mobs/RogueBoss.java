/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.DamageTag;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.level;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS;
import static com.shatteredpixel.shatteredpixeldungeon.actors.Char.Property.BOSS_MINION;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Preparation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.rogue.ShadowClone;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells.Resurrection;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.DirectableAlly;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Sheep;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.journal.GuidePage;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.IronKey;
import com.shatteredpixel.shatteredpixeldungeon.items.remains.CloakScrap;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Grim;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.PrisonNewBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.LaboratoryRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GooSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RogueBossSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.TargetHealthIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class RogueBoss extends Mob implements PhysicalRangedAttack {

    {
        HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 250 : 200;
        EXP = 20;
        defenseSkill = 15;//待改进：此处数值仍待设计
        spriteClass = RogueBossSprite.class;

        properties.add(Property.BOSS);
        properties.add(Property.DEMONIC);

    }
    {
        immunities.add( Roots.class );
        immunities.add( Blindness.class );
        immunities.add( Dread.class );
        immunities.add( Terror.class );
    }

    private int phase = 0;
    private int InvisibilityCoolDown = 0;

    @Override
    public int damageRoll() {
        //待改进：此处伤害仍待设计
        int min = 6;
        int max = (HP*2 <= HT) ? 10 : 12;
        int dmg = Random.NormalIntRange( min, max );
        if(!this.buffs(Invisibility.class).isEmpty()){
            dmg *= 2;
        }
        if(this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){
            //若有逸动加30%伤害
            dmg = (int) (dmg*1.3f);
        }
        return dmg;
    }

    @Override
    public int attackSkill( Char target ) {
        //待改进：此处命中数值仍待设计
        int attack = 10;
        if (HP*2 <= HT) attack = 15;
        if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){
            //若有逸动加5命中
            attack += 5;
        }
        return attack;
    }

    @Override
    public int defenseSkill(Char enemy) {
        //待改进：此处数值仍待设计
        int defense = super.defenseSkill(enemy);
        if (HP*2 <= HT) {
            defense = (int) (defense * 1.5);
        }
        if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){
            //若有逸动加5闪避
            defense += 5;
        }
        return defense;
    }

    @Override
    public int drRoll() {
        return super.drRoll() + Random.NormalIntRange(0, 2);
    }

    @Override
    public boolean act() {
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
        }
        if(!level.passable[pos]){
            int count = 0;
            int p=-1;
            do {
                count+=1;
                p = Random.Int( level.length() );
            } while ((!isValidRelocationCell(p) || count < 100) && count < 1000);
            if (isValidRelocationCell(p)) {
                relocateWithSpriteSync(p);
            }
        }

        //GLog.p("隐身冷却"+InvisibilityCoolDown);
        if (shouldResetInvisibilityCooldown(state == HUNTING, state == SLEEPING, paralysed)){
            InvisibilityCoolDown = 0;
            sprite.idle();
        }
        if (enemy != null){
            if (this.buffs(AbsoluteInvisibility.class).isEmpty()) {
                InvisibilityCoolDown = advanceSpecialCounter(
                        InvisibilityCoolDown, paralysed, state == SLEEPING);
            } else if (!this.buffs(AbsoluteInvisibility.class).isEmpty() && HP > HT/2) {
                AbsoluteInvisibility invisibility = this.buff(AbsoluteInvisibility.class);
                invisibility.InvisibilityAttack = advanceSpecialCounter(
                        invisibility.InvisibilityAttack, paralysed, state == SLEEPING);
            }
        }
        if(InvisibilityCoolDown >= 8){

            //8回合隐身16回合
            Buff.affect(this, AbsoluteInvisibility.class, 16f);
            if(TargetHealthIndicator.instance !=null){
                TargetHealthIndicator.instance.target(null);
            }
            InvisibilityCoolDown = 0;
            yell( Messages.get(this, "invisibility") );
            int newPos =-1;
            int turns=1000;
            do {
                newPos = Random.Int(Dungeon.level.length());
                turns--;
            } while ((!isValidRelocationCell(newPos) ||
                    Dungeon.level.distance(newPos, enemy.pos) < 2 ||
                    Dungeon.level.distance(newPos, enemy.pos) > 3 ||
                    Dungeon.level.distance(newPos, Dungeon.hero.pos) < 2 ||
                    Dungeon.level.distance(newPos, Dungeon.hero.pos) > 3 ||
                            Actor.findChar(newPos) != null) && turns>0);
            if (isValidRelocationCell(newPos)) {
                relocateWithSpriteSync(newPos);
            }

        }
        if (!this.buffs(AbsoluteInvisibility.class).isEmpty() && this.buff(AbsoluteInvisibility.class).InvisibilityAttack >= 10){
            //隐身10回合斩杀玩家
            if (enemy!=null && enemySeen) {
                int executionCell = findExecutionCell(enemy);
                if (executionCell != -1) {
                    execute(executionCell);
                    spend(TICK);
                    return true;
                }
                // A blocked execution still consumes a turn. Otherwise this actor
                // remains at the same timestamp and prevents the whole dungeon
                // from advancing.
                spend(TICK);
                return true;
            }

        }



        if (state != SLEEPING){
            Dungeon.level.seal();
        }

        return super.act();
    }

    private boolean relocateWithSpriteSync(int destination) {
        if (!isValidRelocationCell(destination)) {
            return false;
        }

        if (sprite != null) {
            sprite.interruptMotion();
        }
        move(destination, false);
        if (sprite != null) {
            sprite.interruptMotion();
            sprite.place(destination);
            sprite.idle();
        }
        GameScene.sortMobSprites();
        return pos == destination;
    }

    private boolean isValidRelocationCell(int cell) {
        if (cell < 0 || cell >= level.length()) {
            return false;
        }
        return isValidRelocationCell(cell, level.length(), level.passable[cell],
                Actor.findChar(cell) != null)
                && (!properties().contains(Property.LARGE) || level.openSpace[cell]);
    }

    public static boolean isValidRelocationCell(int cell, int levelLength,
                                                boolean passable, boolean occupied) {
        return cell >= 0 && cell < levelLength && passable && !occupied;
    }

    static boolean canAdvanceSpecialCounter(int paralysed, boolean sleeping) {
        return paralysed <= 0 && !sleeping;
    }

    static int advanceSpecialCounter(int current, int paralysed, boolean sleeping) {
        if (current >= 10) return 10;
        return canAdvanceSpecialCounter(paralysed, sleeping) ? current + 1 : current;
    }

    static float advanceSpecialCounter(float current, int paralysed, boolean sleeping) {
        if (current >= 10f) return 10f;
        return canAdvanceSpecialCounter(paralysed, sleeping) ? current + 1 : current;
    }

    private int findExecutionCell(Char target) {
        int sheepCell = -1;
        for (int i : PathFinder.NEIGHBOURS8) {
            int candidate = target.pos + i;
            if (isValidRelocationCell(candidate)
                    && Dungeon.level.distance(candidate, target.pos) == 1) {
                return candidate;
            }
            if (candidate >= 0 && candidate < Dungeon.level.length()
                    && Dungeon.level.passable[candidate]
                    && Dungeon.level.distance(candidate, target.pos) == 1
                    && (!properties().contains(Property.LARGE) || Dungeon.level.openSpace[candidate])
                    && Actor.findChar(candidate) instanceof Sheep) {
                sheepCell = candidate;
            }
        }
        if (sheepCell != -1) {
            Char blocker = Actor.findChar(sheepCell);
            if (blocker instanceof Sheep) {
                blocker.die(null);
            }
            if (isValidRelocationCell(sheepCell)) {
                return sheepCell;
            }
        }
        return -1;
    }

    static boolean shouldResetInvisibilityCooldown(boolean hunting, boolean sleeping,
            int paralysed) {
        return paralysed <= 0 && !hunting && !sleeping;
    }

    @Override
    protected boolean canAttack( Char enemy ) {
        if (HP > HT/2) {
            if (!this.buffs(AbsoluteInvisibility.class).isEmpty()) {
                return false;
            }
            return super.canAttack(enemy);
        }else {
            if (distance(enemy) <=2){
                return false;
            }else{
                return super.canAttack(enemy) || new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
            }
        }
    }

    @Override
    public int attackProc( Char enemy, int damage , DamageTag... damageTags) {
        damage = super.attackProc(enemy, damage, damageTags);
        if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left<=0){
            damage = (int) (damage*1.33f);
        }
        return damage;
    }

    @Override
    public int defenseProc( Char enemy, int damage , DamageTag... damageTags) {

        return super.defenseProc(enemy, damage, damageTags);
    }

    @Override
    protected boolean getCloser( int target ) {
        if(HP <= HT/2){
            return super.getFurther( target );
        }else if (!this.buffs(AbsoluteInvisibility.class).isEmpty()){
            return super.getFurther( target );
        }
        return super.getCloser( target );
    }

    @Override
    public void damage(int dmg, Object src, DamageTag... damageTags) {
        /*
        if (!BossHealthBar.isAssigned()){
            BossHealthBar.assignBoss( this );
            Dungeon.level.seal();
        }

         */
        if (!this.buffs(AbsoluteInvisibility.class).isEmpty()){
            //隐身受击破隐并麻痹
            AbsoluteInvisibility.dispel(this);
            if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES) && Dungeon.isChallenged(Challenges.EXTREME_ENVIRONMENT)){
                Buff.affect(this, Adrenaline.class,1f);
            }else{
                Buff.affect(this, Paralysis.class, 3f);
            }
        }
        MomentumTime momentum = this.buff(MomentumTime.class);
        if (momentum!=null){
            momentum.minus(3);
            if (momentum.left<=0 && momentum.recovery==10){
                yell( Messages.get(this, "momentum-recovery") );
            }else if(momentum.left<=0 && momentum.recovery==5 &&Dungeon.isChallenged(Challenges.STRONGER_BOSSES)
                    && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT) ){
                yell( Messages.get(this, "momentum-recovery") );

            }
        }

        boolean bleeding = (HP*2 <= HT);

        dmg = Math.min(25,dmg);
        super.damage(dmg, src, damageTags);

        if (phase == 0 && HP<100) {
            //转阶段锁血
            HP = 100;
            phase = 1;
            if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
                int spawnCell = findShadowSpawnCell();
                if (spawnCell >= 0) {
                    Mob s = new ShadowRogue();
                    s.pos = spawnCell;
                    s.alignment = alignment;
                    s.updateSpriteState();
                    GameScene.add(s);
                    int levelLength = Dungeon.level.length();
                    int targetCell = summonTargetCell(
                            enemy == null ? -1 : enemy.pos,
                            enemy != null && enemy != this && enemy.isAlive(),
                            Dungeon.hero == null ? -1 : Dungeon.hero.pos,
                            Dungeon.hero != null && Dungeon.hero.isAlive(),
                            levelLength);
                    if (targetCell >= 0) s.beckon(targetCell);
                }
            }
        }
        if ((HP <= HT/2) && !bleeding){
            BossHealthBar.bleed(true);
            sprite.showStatus(CharSprite.WARNING, Messages.get(this, "enraged"));
            yell( Messages.get(this, "angered") );
            Buff.affect(this, MomentumTime.class);
            if(buff(MomentumTime.class)!=null && Dungeon.isChallenged(Challenges.STRONGER_BOSSES)
                    && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)){
                buff(MomentumTime.class).recovery=5;
            }

            yell( Messages.get(this, "momentum") );
        }
        LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
        if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
            if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmg*0.67f);
            else                                                    lock.addTime(dmg);
        }

        //phase 2 of the fight is over
        if (HP == 0) {
            //let full attack action complete first
            Actor.add(new Actor() {

                {
                    actPriority = VFX_PRIO;
                }

                @Override
                protected boolean act() {
                    Actor.remove(this);
                    ((PrisonNewBossLevel)Dungeon.level).onWon();
                    return true;
                }
            });
            return;
        }
    }

    static int summonTargetCell(int primaryCell, boolean primaryValid,
                                int fallbackCell, boolean fallbackValid,
                                int levelLength) {
        if (levelLength <= 0) return -1;
        if (primaryValid && primaryCell >= 0 && primaryCell < levelLength) {
            return primaryCell;
        }
        if (fallbackValid && fallbackCell >= 0 && fallbackCell < levelLength) {
            return fallbackCell;
        }
        return -1;
    }

    private int findShadowSpawnCell() {
        if (Dungeon.level == null) return -1;

        int[] candidates = new int[PathFinder.NEIGHBOURS8.length + 1];
        candidates[0] = pos;
        for (int i = 0; i < PathFinder.NEIGHBOURS8.length; i++) {
            int candidate = pos + PathFinder.NEIGHBOURS8[i];
            candidates[i + 1] = Dungeon.level.adjacent(pos, candidate) ? candidate : -1;
        }

        int length = Dungeon.level.length();
        boolean[] passable = new boolean[length];
        boolean[] occupied = new boolean[length];
        for (int cell : candidates) {
            if (cell >= 0 && cell < length) {
                passable[cell] = Dungeon.level.passable[cell]
                        && (!properties().contains(Property.LARGE) || Dungeon.level.openSpace[cell]);
                occupied[cell] = Actor.findChar(cell) != null;
            }
        }
        int adjacentCell = firstValidSpawnCell(candidates, length, passable, occupied);
        return adjacentCell >= 0 ? adjacentCell : Dungeon.level.randomRespawnCell(this);
    }

    static int firstValidSpawnCell(int[] candidates, int levelLength,
                                   boolean[] passable, boolean[] occupied) {
        if (candidates == null || passable == null || occupied == null || levelLength <= 0) {
            return -1;
        }
        for (int cell : candidates) {
            if (cell >= 0 && cell < levelLength
                    && cell < passable.length && cell < occupied.length
                    && passable[cell] && !occupied[cell]) {
                return cell;
            }
        }
        return -1;
    }

    @Override
    public float speed() {
        float speed=super.speed();
        if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0) speed*=2;
        return speed;
    }

    @Override
    public void die( Object cause ) {

        if(((PrisonNewBossLevel)Dungeon.level).state==PrisonNewBossLevel.State.WON){
            GuidePage.dropMetamorphosisGuide(pos);
            if(!Statistics.subLimation[1]){
                Statistics.subLimation[1] = true;
                Dungeon.level.drop( new ScrollOfSublimation().type("ROGUE"), pos ).sprite.drop();
            }
            Badges.validateHeroBossSlain(Badges.BossIdentity.ROGUE_HERO);
            if (Statistics.qualifiedForBossChallengeBadge){
                Badges.validateBossChallengeCompleted();
            }
            if (!Dungeon.level.dropContentRewards(RogueBoss.class, pos)) {
                Dungeon.level.drop( new TengusMask(), pos).sprite.drop();
                Dungeon.level.drop( new CloakScrap(), pos).sprite.drop();
            }
            //Dungeon.level.drop( new IronKey(10), pos).sprite.drop();
            Dungeon.level.unseal();

            GameScene.bossSlain();


            Statistics.bossScores[1] += 2000;

            yell( Messages.get(this, "defeated") );
        }

        if(hero.buff(BLiness.class)!=null){
            hero.buff(BLiness.class).detach();
        }

        super.die( cause );


    }

    @Override
    public void notice() {
        super.notice();
        if (!BossHealthBar.isAssigned()) {
            BossHealthBar.assignBoss(this);
            Dungeon.level.seal();
            yell(Messages.get(this, "notice"));
            for (Char ch : Actor.chars()){
                if (ch instanceof DriedRose.GhostHero){
                    ((DriedRose.GhostHero) ch).sayBoss();
                }
            }
        }
    }

    public void execute(Integer target) {
        if (target == null || !isValidRelocationCell(target)) {
            return;
        }

        //传送至玩家身边
        ShadowRogue.appear(this, target);
        int damage = (int) (enemy.HT*0.9);
        if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
            Buff.affect(enemy, Grim.GrimTracker.class).maxChance=1;
        }
        enemy.damage(damage, RogueBoss.this, DamageTag.PHYSICAL);
        yell( Messages.get(this, "execute") );
        if (enemy == hero && !enemy.isAlive()) {
            Dungeon.fail( this );
            if (Dungeon.hero.heroClass == HeroClass.NINJA){
                GLog.n( Messages.capitalize(Messages.get(RogueBoss.class, "executeninja")) );
            }
            GLog.n( Messages.get(RogueBoss.this, "spkill") );
        }
        if(enemy == hero){
            //何意味的代码
            Statistics.bossScores[0] -= 100;
        }
        RogueBoss.this.sprite.idle();
        PixelScene.shake(2, 0.5f);
        AbsoluteInvisibility.dispel(this);
    }
    private final String PHASE = "phrase";

    private final String INVIS_CD = "invisibilitycooldown";

    @Override
    public void storeInBundle( Bundle bundle ) {

        super.storeInBundle( bundle );
        bundle.put( INVIS_CD, InvisibilityCoolDown );
        bundle.put( PHASE, phase );

    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {

        super.restoreFromBundle( bundle );
        InvisibilityCoolDown = bundle.getInt(INVIS_CD);
        phase = bundle.getInt(PHASE);
        BossHealthBar.assignBoss(this);
        if ((HP*2 <= HT)) BossHealthBar.bleed(true);
    }

    public static class AbsoluteInvisibility extends Invisibility{

        public static final float DURATION = 16f;
        public float InvisibilityAttack = 1;


        public static void dispel() {
            if (Dungeon.hero == null) return;
            dispel(Dungeon.hero);
        }

        @Override
        public int icon() {
            if (target.HP > target.HT/2) {
                return BuffIndicator.PREPARATION;
            }else{
                return BuffIndicator.INVISIBLE;
            }
        }

        @Override
        public void tintIcon(Image icon) {
            if (target.HP > target.HT/2) {
                if (InvisibilityAttack<=2)      icon.hardlight(0f, 1f, 0f);
                else if (InvisibilityAttack<=4) icon.hardlight(1f, 1f, 0f);
                else if (InvisibilityAttack<=8) icon.hardlight(1f, 0.6f, 0f);
                else if (InvisibilityAttack<=9) icon.hardlight(1f, 0f, 0f);
            } else {
                icon.brightness(0.6f);
            }
        }

        @Override
        public float iconFadePercent() {
            if (target.HP > target.HT/2) {
                return 0f;
            } else {
                return super.iconFadePercent();
            }
        }

        @Override
        public String name() {
            if (target.HP > target.HT/2) {
                return Messages.get(this, "spname");
            } else {
                return Messages.get(this, "name");
            }
        }

        @Override
        public String desc() {
            if (target.HP > target.HT/2) {
                return Messages.get(this, "spdesc", InvisibilityAttack, InvisibilityAttack);
            } else {
                return Messages.get(this, "desc", visualcooldown());
            }
        }

        private final String INVIS_ATTACK = "invisibilityattack";

        @Override
        public void storeInBundle( Bundle bundle ) {

            super.storeInBundle( bundle );
            bundle.put( INVIS_ATTACK, InvisibilityAttack );

        }

        @Override
        public void restoreFromBundle( Bundle bundle ) {

            super.restoreFromBundle( bundle );
            InvisibilityAttack = bundle.getInt(INVIS_ATTACK);


        }
    }

    public static class MomentumTime extends Buff {

        private static final float STEP = 1f;
        public float left = 20f;
        public float recovery = 10;

        public static final float DURATION	= 20f;

        @Override
        public boolean act() {
            if (left<=0){
                if(recovery >= 10f){
                    ((Mob)target).yell( Messages.get(RogueBoss.class, "momentum-recovery") );
                }else if(recovery>=5 && Dungeon.isChallenged(Challenges.STRONGER_BOSSES)
                        && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT) ){
                    ((Mob)target).yell( Messages.get(RogueBoss.class, "momentum-recovery") );
                }
                recovery--;
                if (recovery <= 0){
                    left = 20f;
                    if(Dungeon.isChallenged(Challenges.STRONGER_BOSSES) && Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT)){
                        recovery=5;
                    }else{
                        recovery=10;
                    }
                    ((Mob)target).yell( Messages.get(RogueBoss.class, "momentum") );
                }
            }
            if (target.buffs(AbsoluteInvisibility.class).isEmpty() && left>0){
                left--;
            }
            spend( STEP );
            return true;
        }
        public void minus(int time) {
            left = Math.max(0, left-time);
        }

        @Override
        public int icon() {
            return BuffIndicator.MOMENTUM;
        }

        @Override
        public void tintIcon(Image icon) {
            if (left>0){
                icon.hardlight(1,1,0);
            } else {
                icon.hardlight(0.5f,0.5f,1);
            }
        }

        @Override
        public float iconFadePercent() {
            if (left>0){
                return ((DURATION-left) / DURATION);
            } else {
                return super.iconFadePercent();
            }
        }

        @Override
        public String name() {
            if (left>0){
                return Messages.get(this, "name");
            }else{
                return Messages.get(this, "spname");
            }
        }
        @Override
        public String desc() {
            if (left>0){
                return Messages.get(this, "desc", left);
            }else{
                return Messages.get(this, "spdesc", recovery);
            }
        }

        private static final String LEFT = "left";
        private static final String RECOVERY = "recovery";

        @Override
        public void storeInBundle( Bundle bundle ) {
            super.storeInBundle( bundle );
            bundle.put( LEFT, left );
            bundle.put( RECOVERY, recovery );
        }

        @Override
        public void restoreFromBundle( Bundle bundle ) {
            super.restoreFromBundle( bundle );
            left = bundle.getInt( LEFT );
            recovery = bundle.getInt( RECOVERY );

        }
    }

    public static class BLiness extends Buff {
        @Override
        public int icon() {
            return BuffIndicator.NONE;
        }

    }

    public static class ShadowRogue extends Mob {

        {
            spriteClass = ShadowClone.ShadowSprite.class;

            HP = HT = 60;
            baseSpeed = 2f;
            maxLvl = -2;
            defenseSkill = 15;
            properties.add(Property.BOSS);
            properties.add(Property.INORGANIC);
        }
        @Override
        public int damageRoll() {
            //待改进：此处伤害仍待设计
            int min = 6;
            int max = (HP*2 <= HT) ? 10 : 12;
            int dmg = Random.NormalIntRange( min, max );
            if(!this.buffs(Invisibility.class).isEmpty()){
                dmg *= 2;
            }
            if(this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){
                //若有逸动加30%伤害
                dmg = (int) (dmg*1.3f);
            }
            return dmg;
        }

        @Override
        public int attackSkill( Char target ) {
            int attack = 10;
            if (HP*2 <= HT) attack = 15;
            if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){

                attack += 5;
            }
            return attack;
        }

        @Override
        public int defenseSkill(Char enemy) {
            int defense = super.defenseSkill(enemy);
            if (HP*2 <= HT) {
                defense = (int) (defense * 1.5);
            }
            if (this.buff(MomentumTime.class)!=null && this.buff(MomentumTime.class).left>0){
                //若有逸动加5闪避
                defense += 5;
            }
            return defense;
        }
        {
            immunities.add( Roots.class );
            immunities.add( Blindness.class );
            immunities.add( Dread.class );
            immunities.add( Terror.class );
        }
        private static void appear( Char ch, int pos ) {

            ch.sprite.interruptMotion();

            if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[ch.pos]){
                Sample.INSTANCE.play(Assets.Sounds.PUFF);
            }

            if (pos < 0 || pos >= Dungeon.level.length()
                    || !isValidRelocationCell(pos, Dungeon.level.length(),
                    Dungeon.level.passable[pos], Actor.findChar(pos) != null)) {
                return;
            }

            ch.move(pos, false);
            if (ch.pos == pos) {
                ch.sprite.interruptMotion();
                ch.sprite.place(pos);
            }

            if (Dungeon.level.heroFOV[pos] || ch == Dungeon.hero ) {
                ch.sprite.emitter().burst(SmokeParticle.FACTORY, 10);
            }
        }
    }



}
