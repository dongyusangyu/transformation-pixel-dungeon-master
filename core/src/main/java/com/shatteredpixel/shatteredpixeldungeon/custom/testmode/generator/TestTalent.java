package com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TransformSpell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentChoiceWindow;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.journal.TalentCatalog;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;

public class TestTalent  extends TestGenerator {
    private static final String AC_NEGATIVE = "NEGATIVE";

    {
        image = ItemSpriteSheet.TRANSFORMATION_ELE;
    }
    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_NEGATIVE);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_GIVE)) {
            GameScene.show(new WndMetamorphChoose());
        } else if (action.equals(AC_NEGATIVE)) {
            GameScene.show(new WndNegativeType());
        }
    }

    public static void addOrReplaceTestNegativeTalent(Talent talent){
        if (hero == null || !hero.isAlive() || !isTestNegativeCandidate(talent)){
            return;
        }

        Talent oldTalent = hero.testModeNegativeTalent;
        if (oldTalent != null && oldTalent != talent){
            hero.negativeTalents.remove(oldTalent);
            if (!hero.talents.isEmpty()){
                hero.talents.get(0).remove(oldTalent);
            }
        }

        if (hero.talents.isEmpty()){
            Talent.initClassTalents(hero);
        }

        hero.talents.get(0).put(talent, 0);
        hero.negativeTalents.put(talent, 0);
        hero.testModeNegativeTalent = talent;
        TalentCatalog.countUse(talent);
        Talent.onTalentUpgraded(hero, talent);
        GameScene.updateFog();
    }

    private static boolean isTestNegativeCandidate(Talent talent){
        return talent == hero.testModeNegativeTalent || !hero.negativeTalents.containsKey(talent);
    }
    public abstract static class TransformWindow extends TalentChoiceWindow {
        private final Item castItem = curItem;

        protected boolean fromTransformSpell() {
            return castItem instanceof TransformSpell;
        }

        @Override
        public boolean agentMinCliCurrent() {
            return fromTransformSpell() && super.agentMinCliCurrent() && curItem == castItem && curUser == talentOwner
                    && castItem.quantity() > 0 && talentOwner.belongings.backpack.contains(castItem);
        }

        protected boolean ownsSource(Talent talent, int tier) {
            return tier > 0 && tier <= talentOwner.talents.size() && talentOwner.talents.get(tier - 1).containsKey(talent);
        }
    }

    public static class WndMetamorphChoose extends TransformWindow {

        public static WndMetamorphChoose INSTANCE;

        TalentsPane pane;

        public WndMetamorphChoose() {
            super();

            INSTANCE = this;

            float top = 0;

            IconTitle title = new IconTitle(curItem);
            title.color(TITLE_COLOR);
            title.setRect(0, 0, 120, 0);
            add(title);

            top = title.bottom() + 2;

            RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(ScrollOfMetamorphosis.class, "choose_desc"), 6);
            text.maxWidth(120);
            text.setPos(0, top);
            add(text);

            top = text.bottom() + 2;

            ArrayList<LinkedHashMap<Talent, Integer>> talents = Talent.metamorphSources(hero);


            pane = new TalentsPane(TalentButton.Mode.METAMORPH_ALL, talents);
            if (fromTransformSpell()) pane.agentMinCliTalentOptions("selection.transform.source", cliOptions);
            add(pane);
            pane.setPos(0, top);
            pane.setSize(120, pane.content().height());
            resize((int)pane.width(), (int)Math.ceil(pane.bottom()));
            pane.setPos(0, top);
        }

        @Override
        public boolean agentMinCliOptionEnabled(Button button) {
            return INSTANCE == this && super.agentMinCliOptionEnabled(button)
                    && ((TalentButton) button).agentMinCliMetamorphTalentOwned();
        }

        @Override
        public void hide() {
            super.hide();
            if (INSTANCE == this) INSTANCE = null;
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
        }

        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }
    }


    public static class WndMetamorphReplace extends TransformWindow {

        public static WndMetamorphReplace INSTANCE;
        private static final int WIDTH		= 120;

        public Talent replacing;
        public int tier;
        public int number= Statistics.metamorphosis;
        private static final int BUTTON_HEIGHT = 26;
        private static final int GAP        = 1;
        protected static final int MARGIN 		= 2;
        protected static final int BUTTON_WIDTH	= 20;
        private ScrollPane pane;
        LinkedHashMap<Talent, Integer> replaceOptions;

        //for window restoring
        public WndMetamorphReplace(){
            super();

            if (INSTANCE != null){
                replacing = INSTANCE.replacing;
                tier = INSTANCE.tier;
                replaceOptions = INSTANCE.replaceOptions;
                INSTANCE = this;
                setup(replacing, tier, replaceOptions);
            } else {
                hide();
            }
        }

        public WndMetamorphReplace(Talent replacing, int tier, Talent.TalentType preferredType){
            super();
            INSTANCE = this;
            this.replacing = replacing;
            this.tier = tier;

            LinkedHashMap<Talent, Integer> options = new LinkedHashMap<>();
            HashSet<Talent> curTalentsAtTier = new HashSet<>(hero.talents.get(tier-1).keySet());
            for (Talent talent : typedMetamorphOptions(tier, preferredType, curTalentsAtTier)) {
                options.put(talent, hero.pointsInTalent(replacing));
            }

            replaceOptions = options;
            setup(replacing, tier, options);
        }

        private void setup(Talent replacing, int tier, LinkedHashMap<Talent, Integer> replaceOptions){
            if(INSTANCE==null){
                INSTANCE = this;
            }
            float top = 0;

            this.replacing = replacing;
            IconTitle title = new IconTitle( curItem );
            title.color( TITLE_COLOR );
            title.setRect(0, 0, WIDTH, 0);
            add(title);

            top = title.bottom() + 2;

            RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(ScrollOfMetamorphosis.class, "replace_desc"), 6);
            text.maxWidth(WIDTH);
            text.setPos(0, top);
            add(text);
            int bottom=(int)Math.ceil(text.bottom());
            resize(WIDTH, bottom+82);
            float x = 0;
            pane = new ScrollPane(new Component()){
                public void onClick(float x, float y) { WndMetamorphReplace.this.onClick(x, y);}
            };
            add(pane);



            Component content = pane.content();
            int pos = 2 ;

            for (Talent talent: replaceOptions.keySet()){

                TalentButton gridItem = new TalentButton(tier,talent,0,TalentButton.Mode.METAMORPH_REPLACE);
                if (fromTransformSpell()) {
                    gridItem.agentMinCliTagTalentOption("selection.transform.candidate");
                    cliOptions.add(gridItem);
                }
                //content.add(gridItem);
                content.add(gridItem);
                gridItem.setRect(x,pos,BUTTON_WIDTH,BUTTON_HEIGHT);
                gridItem.setPos(x,pos);
                x += BUTTON_WIDTH;
                if(x >= WIDTH){
                    x=0;
                    pos+=BUTTON_HEIGHT;
                }
            }
            content.setRect(0,0,WIDTH, pos+BUTTON_HEIGHT);
            pane.setRect(0, text.bottom()+2,WIDTH,80);
            pane.scrollTo(0, 0);
            pane.update();
            //resize(120, (int)pane.bottom());
        }
        protected void onClick(float x, float y) {/* do nothing */}

        @Override
        public ScrollPane agentMinCliScrollPane() { return pane; }

        @Override
        public boolean agentMinCliOptionEnabled(Button button) {
            return INSTANCE == this && super.agentMinCliOptionEnabled(button) && ownsSource(replacing, tier)
                    && !((TalentButton) button).agentMinCliMetamorphTalentOwned();
        }

        @Override
        public void hide() {
            if(curItem instanceof TransformSpell && number<Statistics.metamorphosis && hero.pointsInTalent(Talent.MORE_CHANCE)<=Random.Int(10)){
                curItem.detach(curUser.belongings.backpack);
            }
            super.hide();

            if (INSTANCE == this) {
                INSTANCE = null;
            }
        }
        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            // refresh the scrollbar pane
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }

        @Override
        public void onBackPressed() {

            super.onBackPressed();
            /*
            if(curItem instanceof TransformSpell){
                ((TransformSpell)curItem).confirmCancelation(this);
            }else{
                super.onBackPressed();
            }

             */

        }
    }

    private static List<Talent> typedMetamorphOptions(int tier, Talent.TalentType preferredType, HashSet<Talent> curTalentsAtTier) {
        ArrayList<Talent> options = new ArrayList<>();
        for (Talent talent : Talent.talentsByTierAndType(tier, preferredType)) {
            if (!curTalentsAtTier.contains(talent) && !Talent.excludedFromMetamorphosis(talent)) {
                options.add(talent);
            }
        }
        return options;
    }


    public static class WndType extends TransformWindow {

        private static final int WIDTH		= 120;
        private static final int TTL_HEIGHT = 16;
        private static final int BTN_HEIGHT = 16;
        private static final int GAP        = 1;
        protected static final int MARGIN 		= 2;
        protected static final int BUTTON_HEIGHT	= 18;

        private boolean editable;
        private ArrayList<RedButton> boxes;
        private final int sourceTier;
        private final Talent sourceTalent;

        public WndType( int tier,Talent talent ) {

            super();
            sourceTier = tier;
            sourceTalent = talent;

            float pos = 0;

            IconTitle tfTitle = new IconTitle(new TalentIcon( talent ), Messages.get(ScrollOfMetamorphosis.class, "type_name"));
            tfTitle.setRect(0, pos, WIDTH, 0);
            add(tfTitle);

            pos = tfTitle.bottom() + 2*MARGIN;

            RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
            tfMesage.text(Messages.get(ScrollOfMetamorphosis.class, "type_desc"), WIDTH);
            tfMesage.setPos( 0, pos );
            add( tfMesage );

            pos = tfMesage.bottom() + 2*MARGIN;

            boxes = new ArrayList<>();

            for (Talent.TalentType type : ScrollOfMetamorphosis.commonTypes()) {

                RedButton cb = new RedButton( Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, type.messageKey())) ){
                    @Override
                    protected void onClick() {
                        hide();
                        GameScene.show(new WndMetamorphReplace(talent, tier, type));
                    }
                };
                if (fromTransformSpell()) {
                    cb.agentMinControlId("selection.transform.category." + type.name());
                    cliOptions.add(cb);
                }

                if (!boxes.isEmpty()) {
                    pos += GAP;
                }
                cb.setRect( 0, pos, WIDTH, BTN_HEIGHT );

                add( cb );
                boxes.add( cb );
                /*
                IconButton info = new IconButton(Icons.get(Icons.INFO)){
                    @Override
                    protected void onClick() {
                        super.onClick();
                        GameScene.show(new WndShowTalent(tier, type, talent));
                    }
                };
                info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
                add(info);

                 */

                pos = cb.bottom();
            }

            resize( WIDTH, (int)pos );
        }

        @Override
        public boolean agentMinCliOptionEnabled(Button button) {
            return super.agentMinCliOptionEnabled(button) && ownsSource(sourceTalent, sourceTier);
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
        }
    }

    public static class WndNegativeType extends Window {

        private static final int WIDTH		= 120;
        private static final int BTN_HEIGHT = 16;
        private static final int GAP        = 1;
        protected static final int MARGIN 		= 2;

        public WndNegativeType() {

            super();

            float pos = 0;

            IconTitle tfTitle = new IconTitle(new ItemSprite(curItem), Messages.get(TestTalent.class, "negative_type_name"));
            tfTitle.setRect(0, pos, WIDTH, 0);
            add(tfTitle);

            pos = tfTitle.bottom() + 2*MARGIN;

            RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
            tfMesage.text(Messages.get(TestTalent.class, "negative_type_desc"), WIDTH);
            tfMesage.setPos( 0, pos );
            add( tfMesage );

            pos = tfMesage.bottom() + 2*MARGIN;

            for (int group = 0; group < Talent.negativeTalent.size(); group++) {
                if (negativeTalentsForGroup(group).isEmpty()) {
                    continue;
                }

                final int selectedGroup = group;
                RedButton cb = new RedButton( Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, negativeTypeMessageKey(group))) ){
                    @Override
                    protected void onClick() {
                        hide();
                        GameScene.show(new WndNegativeChoose(selectedGroup));
                    }
                };

                cb.setRect( 0, pos, WIDTH, BTN_HEIGHT );
                add( cb );
                pos = cb.bottom() + GAP;
            }

            resize( WIDTH, (int)(pos - GAP) );
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
        }
    }

    public static class WndNegativeChoose extends Window{

        public static WndNegativeChoose INSTANCE;

        private static final int WIDTH		= 100;
        private static final int BUTTON_HEIGHT = 26;
        private static final int GAP        = 1;
        protected static final int MARGIN 		= 2;
        protected static final int BUTTON_WIDTH	= 20;

        private ScrollPane pane;

        public WndNegativeChoose(int group){
            super();

            INSTANCE = this;

            float pos = 0;

            IconTitle tfTitle = new IconTitle(new ItemSprite(curItem), Messages.get(ScrollOfMetamorphosis.class, negativeTypeMessageKey(group)));
            tfTitle.setRect(0, pos, WIDTH, 0);
            add(tfTitle);

            pos = tfTitle.bottom() + 2*MARGIN;

            RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
            tfMesage.text(Messages.get(TestTalent.class, "negative_choose_desc"), WIDTH);
            tfMesage.setPos( 0, pos );
            add( tfMesage );

            pos = tfMesage.bottom() + 2*MARGIN;
            resize( WIDTH, (int)Math.ceil(pos+80));

            float x = 0;
            pane = new ScrollPane(new Component()){
                public void onClick(float x, float y) { WndNegativeChoose.this.onClick(x, y);}
            };
            add(pane);
            pane.setRect(0, pos,WIDTH,80);
            Component content = pane.content();
            int gridPos = 2 ;
            for (Talent talent : negativeTalentsForGroup(group)){

                TalentButton gridItem = new TalentButton(1,talent,0,TalentButton.Mode.TEST_NEGATIVE);
                content.add(gridItem);
                gridItem.setPos(x,gridPos);
                x += BUTTON_WIDTH;
                if(x >= WIDTH){
                    x=0;
                    gridPos+=BUTTON_HEIGHT;
                }
            }
            content.setRect(0,0,WIDTH, gridPos+BUTTON_HEIGHT);
            pane.update();
        }

        protected void onClick(float x, float y) {/* do nothing */}

        @Override
        public void hide() {
            super.hide();
            if (INSTANCE == this) {
                INSTANCE = null;
            }
        }

        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
        }
    }

    private static String negativeTypeMessageKey(int group) {
        return group == 0 ? "negative_common" : "negative_limited_" + group;
    }

    private static List<Talent> negativeTalentsForGroup(int group) {
        ArrayList<Talent> talents = new ArrayList<>();
        if (group < 0 || group >= Talent.negativeTalent.size()){
            return talents;
        }
        for (Talent talent : Talent.negativeTalent.get(group)) {
            if (isTestNegativeCandidate(talent)) {
                talents.add(talent);
            }
        }
        return talents;
    }

    public static class WndShowTalent extends Window{
        private final ScrollPane pane;
        private static final int WIDTH		= 100;
        private static final int TTL_HEIGHT = 16;
        private static final int BUTTON_HEIGHT = 26;
        private static final int GAP        = 1;
        protected static final int MARGIN 		= 2;
        protected static final int BUTTON_WIDTH	= 20;

        private boolean editable;
        private ArrayList<RedButton> boxes;


        public WndShowTalent(int tier, Talent.TalentType type, Talent talent0){
            super();

            float pos = 0;

            IconTitle tfTitle = new IconTitle(new TalentIcon( talent0 ), Messages.get(ScrollOfMetamorphosis.class, type.messageKey()));
            tfTitle.setRect(0, pos, WIDTH, 0);
            add(tfTitle);

            pos = tfTitle.bottom() + 2*MARGIN;

            RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
            tfMesage.text(Messages.get(ScrollOfMetamorphosis.class, "intype"), WIDTH);
            tfMesage.setPos( 0, pos );
            add( tfMesage );


            pos = tfMesage.bottom() + 2*MARGIN;
            resize( WIDTH, (int)Math.ceil(pos+80));
            List<Talent> talents = new ArrayList<>();
            for (Talent talent : Talent.talentsByTierAndType(tier, type)) {
                if (!Talent.forbiddenInCatalogOrMetamorphosis(talent)) {
                    talents.add(talent);
                }
            }
            float x = 0;
            pane = new ScrollPane(new Component());
            add(pane);
            pane.setRect(0, pos,WIDTH,80);
            Component content = pane.content();
            pos = 2 ;
            for (Talent talent : talents){

                TalentButton gridItem = new TalentButton(tier,talent,0,TalentButton.Mode.INFO);
                //content.add(gridItem);
                content.add(gridItem);
                gridItem.setPos(x,pos);
                x += BUTTON_WIDTH;
                if(x >= WIDTH){
                    x=0;
                    pos+=BUTTON_HEIGHT;
                }
            }
            content.setRect(0,0,WIDTH, pos+BUTTON_HEIGHT);
            pane.update();
        }
        @Override
        public boolean inheritsPreviousOffset() {
            return false;
        }

        @Override
        public void offset(int xOffset, int yOffset) {
            super.offset(xOffset, yOffset);
            if (pane != null) pane.setPos(pane.left(), pane.top());
        }

        @Override
        public void onSafeInsetsChanged(RectF insets) {
            super.onSafeInsetsChanged(insets);
            offset(xOffset, yOffset);
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
        }
    }
}
