package com.shatteredpixel.shatteredpixeldungeon.custom.testmode;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.WaterOfAwareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestAlignment;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.levels.TestArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.custom.utils.Constants;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TimekeepersHourglass;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.minigame.whale.WhaleChallengeRun;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.PathFinder;
import com.watabou.utils.RectF;

import java.util.ArrayList;

import javax.swing.Icon;

public class LevelTeleporter extends TestItem {
    private static final int MAX_TOWER_TEST_DEPTH = 1000;

    {
        image = ItemSpriteSheet.AMULET;
        defaultAction = AC_DESCEND;
        changeDefAct = true;
    }

    private static final String AC_ASCEND = "ascend";
    private static final String AC_DESCEND = "descend";
    private static final String AC_VIEW = "view";
    private static final String AC_TP = "teleport";
    private static final String AC_INTER_TP = "interlevel_tp";
    private static final String AC_CLEAR = "clear";
    private static final String AC_COLLECT_ITEMS = "collect_items";

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions( hero );
        boolean whaleFight = WhaleChallengeRun.protectsHero(hero);
        if (!whaleFight) {
            actions.add(AC_ASCEND);
            actions.add(AC_DESCEND);
        }
        actions.add(AC_VIEW);
        actions.add(AC_TP);
        if (!whaleFight) actions.add(AC_INTER_TP);
        actions.add(AC_CLEAR);
        actions.add(AC_COLLECT_ITEMS);
        return actions;
    }

    @Override
    protected boolean allowChange(String action){
        return !action.equals(AC_VIEW) && !action.equals(AC_INTER_TP) && super.allowChange(action);
    }

    @Override
    public void execute( Hero hero, String action ) {
        boolean floorTravel = AC_ASCEND.equals(action) || AC_DESCEND.equals(action) || AC_INTER_TP.equals(action);
        if (floorTravel && WhaleChallengeRun.protectsHero(hero)) return;
        super.execute( hero, action );
        if (TestArenaLevel.isCurrentLevel() && floorTravel) {
            GLog.w(Messages.get(TestAlignment.class, "arena_only"));
            return;
        }
        if(action.equals(AC_DESCEND)) {
            int maxDepth = Dungeon.branch == TowerLevel.BRANCH
                    ? MAX_TOWER_TEST_DEPTH : Constants.MAX_DEPTH;
            if(Dungeon.hero.buff(LockedFloor.class) != null || Dungeon.depth >= maxDepth || (Dungeon.branch == 1 && Dungeon.depth >= 14)) {
                GLog.w(Messages.get(this,"cannot_send"));
                return;
            }

            TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
            if (timeFreeze != null) timeFreeze.disarmPresses();
            Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
            if (timeBubble != null) timeBubble.disarmPresses();
            InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
            InterlevelScene.curTransition = new LevelTransition();
            InterlevelScene.curTransition.destDepth = Dungeon.depth + 1;
            InterlevelScene.curTransition.destType = LevelTransition.Type.REGULAR_ENTRANCE;
            InterlevelScene.curTransition.destBranch = Dungeon.branch;
            InterlevelScene.curTransition.type = LevelTransition.Type.REGULAR_EXIT;
            InterlevelScene.curTransition.centerCell  = -1;
            Game.switchScene( InterlevelScene.class );
        } else if(action.equals(AC_ASCEND)){
            if(Dungeon.hero.buff(LockedFloor.class) != null || Dungeon.depth<=1 || (Dungeon.branch == 1 && Dungeon.depth <= 11)) {
                GLog.w(Messages.get(this,"cannot_send"));
                return;
            }
            TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
            if (timeFreeze != null) timeFreeze.disarmPresses();
            Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
            if (timeBubble != null) timeBubble.disarmPresses();
            InterlevelScene.mode = InterlevelScene.Mode.RETURN;
            InterlevelScene.returnDepth = Dungeon.depth - 1;
            InterlevelScene.returnPos = -1;
            InterlevelScene.returnBranch = Dungeon.branch;
            Game.switchScene( InterlevelScene.class );
        } else if(action.equals(AC_VIEW)){
            WaterOfAwareness.affectHeros(hero);
            Buff.affect( hero, MindVision.class, MindVision.DURATION );
            Dungeon.observe();


            ScrollOfMagicMapping som = new ScrollOfMagicMapping();
            som.doRead();


        } else if(action.equals(AC_TP)){
            empoweredRead();
        }else if(action.equals(AC_INTER_TP)){
            if(Dungeon.hero.buff(LockedFloor.class) != null || Dungeon.branch == 1) {
                GLog.w(Messages.get(this,"cannot_send"));
                return;
            }
            GameScene.show(new WndSelectLevel());
        }else if(action.equals(AC_CLEAR)){
            for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
                mob.die(null);
            }
        }else if(action.equals(AC_COLLECT_ITEMS)){
            collectFloorItems(hero);

        }
    }

    private void collectFloorItems(Hero hero) {
        int collected = 0;
        int skipped = 0;

        for (Heap heap : new ArrayList<>(Dungeon.level.heaps.valueList())) {
            if (heap == null || heap.type != Heap.Type.HEAP || heap.items.isEmpty()) {
                continue;
            }

            int from = heap.pos;
            for (Item item : heap.items.toArray(new Item[0])) {
                if (item == null || !heap.items.contains(item)) {
                    continue;
                }

                if (item.doPickUp(hero, from)) {
                    heap.remove(item);
                    collected++;
                } else {
                    skipped++;
                }
            }
        }

        Item.updateQuickslot();
        if (collected + skipped > 0) {
            GLog.i(Messages.get(this, "collected_items", collected, skipped));
        } else {
            GLog.i(Messages.get(this, "no_collectable_items"));
        }
    }

    public static class WndSelectLevel extends Window{
        private static final int WIDTH = 120;
        private static final int GAP = 2;
        private static final int BTN_SIZE = 16;
        private static final int PANE_MAX_HEIGHT = 96;

        private int selectedLevel = 0;
        private ArrayList<DepthButton> btns = new ArrayList<>();
        private StyledButton icb;
        private ScrollPane pane;

        public WndSelectLevel(){
            super();
            resize(WIDTH, 0);
            RenderedTextBlock ttl = PixelScene.renderTextBlock(8);
            ttl.text(M.L(LevelTeleporter.class, "interlevel_teleport_title"));
            add(ttl);
            ttl.setPos(WIDTH/2f-ttl.width()/2f, GAP);
            PixelScene.align(ttl);
            pane = new ScrollPane(new Component()){
                @Override
                public void onClick(float x, float y) {
                    super.onClick(x, y);
                    for(DepthButton db: btns){
                        if(db.click(x, y)){
                            break;
                        }
                    }
                }
            };
            add(pane);
            Component content = pane.content();
            float xpos = (WIDTH - 5*BTN_SIZE - GAP*8)/2f;
            float ypos = 0;
            float each = GAP*2 + BTN_SIZE;
            int selectorDepth = selectorMaxDepth();
            int unlockedDepth = Dungeon.branch == TowerLevel.BRANCH
                    ? selectorDepth : Math.min(Constants.MAX_DEPTH, Math.max(0, Statistics.deepestFloor));
            for(int i=0; i< selectorDepth; ++i){
                int column = i % 5;
                int row = i / 5;
                final int j = i+1;
                DepthButton db = new DepthButton(j){
                    @Override
                    protected void onClick() {
                        super.onClick();
                        setSelectedLevel(j);
                    }
                };
                db.enable(j <= unlockedDepth);
                db.setRect(xpos + column * each, ypos + row * each, BTN_SIZE, BTN_SIZE);
                PixelScene.align(db);
                content.add(db);
                btns.add(db);
            }

            content.setSize(WIDTH, btns.get(btns.size() - 1).bottom());
            pane.setRect(0, ttl.bottom() + GAP * 2, WIDTH, Math.min(btns.get(btns.size()-1).bottom(), PANE_MAX_HEIGHT));

            icb = new StyledButton(Chrome.Type.RED_BUTTON, M.L(LevelTeleporter.class, "interlevel_teleport_go", selectedLevel)){
                @Override
                protected void onClick() {
                    super.onClick();
                    if (!validSelection(selectedLevel)) return;
                    TimekeepersHourglass.timeFreeze timeFreeze = Dungeon.hero.buff(TimekeepersHourglass.timeFreeze.class);
                    if (timeFreeze != null) timeFreeze.disarmPresses();
                    Swiftthistle.TimeBubble timeBubble = Dungeon.hero.buff(Swiftthistle.TimeBubble.class);
                    if (timeBubble != null) timeBubble.disarmPresses();
                    InterlevelScene.curTransition = Dungeon.level.getTransition(Dungeon.hero.pos);
                    InterlevelScene.mode = InterlevelScene.Mode.RETURN;
                    InterlevelScene.returnDepth = selectedLevel;
                    InterlevelScene.returnPos = -1;
                    InterlevelScene.returnBranch = Dungeon.branch;
                    Game.switchScene( InterlevelScene.class );
                }
            };
            add(icb);
            icb.icon(Icons.get(Icons.DEPTH));
            icb.setRect(0, pane.bottom() + GAP * 2, WIDTH, BTN_SIZE);
            setSelectedLevel(0);

            resize(WIDTH, (int) (icb.bottom()));
            pane.scrollTo(0, 0);
            refreshNestedPane();
        }

        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            refreshNestedPane();
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }

        private void refreshNestedPane() {
            if (pane != null) {
                pane.setPos(pane.left(), pane.top());
            }
        }

        private void setSelectedLevel(int lvl){
            this.selectedLevel = lvl;
            icb.text(M.L(LevelTeleporter.class, "interlevel_teleport_go", selectedLevel));
            icb.enable(validSelection(selectedLevel));
        }

        private static int selectorMaxDepth() {
            if (Dungeon.branch != TowerLevel.BRANCH) return Constants.MAX_DEPTH;

            int progress = Math.max(0, Math.min(MAX_TOWER_TEST_DEPTH, Statistics.deepestTowerFloor));
            int current = Math.max(0, Math.min(MAX_TOWER_TEST_DEPTH, Dungeon.depth));
            int next = current < MAX_TOWER_TEST_DEPTH ? current + 1 : current;
            return Math.max(1, Math.max(progress, next));
        }

        private static boolean validSelection(int depth) {
            if (depth < 1 || Dungeon.hero == null || Dungeon.level == null
                    || Dungeon.hero.buff(LockedFloor.class) != null
                    || Dungeon.branch == 1 || TestArenaLevel.isCurrentLevel()) {
                return false;
            }
            if (Dungeon.branch == TowerLevel.BRANCH) {
                return depth <= selectorMaxDepth();
            }
            return depth <= Constants.MAX_DEPTH && depth <= Statistics.deepestFloor;
        }
    }

    public static class DepthButton extends StyledButton{
        private int depth;
        public DepthButton(int depth){
            super(Chrome.Type.GEM, String.valueOf(depth), 8);
            this.depth = depth;
        }

        @Override
        protected void layout() {
            super.layout();
            hotArea.width = 0;
            hotArea.height = 0;
        }

        public int getDepth() {
            return depth;
        }

        public boolean click(float x, float y){
            if(active && x > left() && x < right() && y > top() && y < bottom()){
                onClick();
                return true;
            }
            return false;
        }

    }









    public void empoweredRead() {

        GameScene.selectCell(new CellSelector.Listener() {
            @Override
            public void onSelect(Integer target) {
                if (target != null) {
                    //time isn't spent
                    ((HeroSprite)curUser.sprite).read();
                    teleportToLocation(curUser, target);

                }
            }

            @Override
            public String prompt() {
                return Messages.get(ScrollOfTeleportation.class, "prompt");
            }
        });
    }

    public static void teleportToLocation(Hero hero, int pos){
        if (Dungeon.level.avoid[pos] || !Dungeon.level.passable[pos]
                || Actor.findChar(pos) != null){
            GLog.w( Messages.get(ScrollOfTeleportation.class, "cant_reach") );
            return;
        }

        appear( hero, pos );
        Dungeon.level.occupyCell(hero );
        Dungeon.observe();
        GameScene.updateFog();

    }

    public static void appear(Char ch, int pos ) {

        ch.sprite.interruptMotion();

        if (Dungeon.level.heroFOV[pos] || Dungeon.level.heroFOV[ch.pos]){
            Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
        }

        ch.move( pos );
        if (ch.pos == pos) ch.sprite.place( pos );

        if (ch.invisible == 0) {
            ch.sprite.alpha( 0 );
            ch.sprite.parent.add( new AlphaTweener( ch.sprite, 1, 0.4f ) );
        }

        if (Dungeon.level.heroFOV[pos] || ch == Dungeon.hero ) {
            ch.sprite.emitter().start(Speck.factory(Speck.LIGHT), 0.2f, 3);
        }
    }
}
