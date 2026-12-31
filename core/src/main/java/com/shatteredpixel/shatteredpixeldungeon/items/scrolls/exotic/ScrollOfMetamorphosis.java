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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.services.cloud.BalanceTelemetry;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.TalentCatalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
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
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.Callable;

public class ScrollOfMetamorphosis extends Scroll {
	
	{
		image = ItemSpriteSheet.SCROLL_META;
		icon = ItemSpriteSheet.Icons.SCROLL_META;
		talentFactor = 1f;
		anonymous = true;
		unique = true;
	}

	public boolean isIdentified() {
		return true;
	}
	
	@Override
	public void doRead() {
		Hero reader = curUser;
		boolean identifiedByUse = !isKnown();
		if (identifiedByUse) {
			identify();
			curItem = detach(reader.belongings.backpack);
		}
		GameScene.show(new WndMetamorphChoose(new MetamorphContext(reader, curItem,
				TalentSource.METAMORPHOSIS, identifiedByUse)));
	}

	public static void openCursedMetamorphosis(Hero user, Item origin) {
		MetamorphContext context = new MetamorphContext(user, origin, TalentSource.CURSED_ZAP, false);
		GameScene.showOnRenderThread(() -> context.isCurrent() ? new WndMetamorphChoose(context) : null);
	}

	public static Talent.TalentType[] commonTypes() {
		return Talent.COMMON_TYPES;
	}

    public enum TalentSource {
        METAMORPHOSIS,
        TRANSFORM_SPELL,
        CURSED_ZAP
    }

	public static void onMetamorph( Talent oldTalent, Talent newTalent, TalentSource source ){
		onMetamorph(curUser, curItem, oldTalent, newTalent, source);
	}

	private static void onMetamorph(Hero hero, Item item, Talent oldTalent, Talent newTalent, TalentSource source) {
		if (source == TalentSource.METAMORPHOSIS && item instanceof ScrollOfMetamorphosis) {
			((ScrollOfMetamorphosis) item).readAnimation(hero);
			Sample.INSTANCE.play(Assets.Sounds.READ);
		}
		hero.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		Transmuting.show(hero, oldTalent, newTalent);
        if (source == TalentSource.METAMORPHOSIS){
		    TalentCatalog.countUse(newTalent);
        } else if (source == TalentSource.TRANSFORM_SPELL){
            TalentCatalog.countTransformSpellUse(newTalent);
            BalanceTelemetry.target(newTalent);
        }
        Badges.validateTalent(newTalent);
        if (source == TalentSource.METAMORPHOSIS){
            Catalog.countUse(ScrollOfMetamorphosis.class);
            Talent.onScrollUsed(hero,hero.pos,1f, ScrollOfMetamorphosis.class);
        }
		if (hero.hasTalent(newTalent)) {
			Talent.onTalentUpgraded(hero, newTalent);
		}else{
            Talent.onTalentUpgraded(hero,null);
        }
	}

	private static void confirmCancellation(MetamorphWindow window) {
		MetamorphContext context = window.context;
		GameScene.show( new WndOptions(new ItemSprite(context.item),
				Messages.titleCase(context.item.name()),
				Messages.get(ScrollOfMetamorphosis.class, "cancel_warn"),
				Messages.get(InventoryScroll.class, "yes"),
				Messages.get(InventoryScroll.class, "no") ) {
			@Override
			protected void onSelect( int index ) {
				if (index == 0 && window.agentMinCliCurrent()) {
					BalanceTelemetry.decide(context.round, null);
					window.hide();
					context.owner.spendAndNext(TIME_TO_READ);
				}
			}
			public void onBackPressed() {}
		} );
	}

	private static final class MetamorphContext {
		final Hero owner;
		final Level level = Dungeon.level;
		final Item item;
		final TalentSource source;
		final boolean identifiedByUse;
		String round;

		MetamorphContext(Hero owner, Item item, TalentSource source, boolean identifiedByUse) {
			this.owner = owner;
			this.item = item;
			this.source = source;
			this.identifiedByUse = identifiedByUse;
		}

		boolean isCurrent() {
			return level != null && level == Dungeon.level && owner != null && owner == Dungeon.hero && owner.isAlive();
		}

		boolean isScrollRead() {
			return source == TalentSource.METAMORPHOSIS;
		}

		boolean sourceAvailable() {
			return !isScrollRead() || item instanceof ScrollOfMetamorphosis
					&& (identifiedByUse || owner.belongings.backpack.contains(item));
		}

		IconTitle title() {
			return item != null ? new IconTitle(item)
					: new IconTitle(new ItemSprite(ItemSpriteSheet.SCROLL_META),
							Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, "name")));
		}
	}

	public abstract static class MetamorphWindow extends TalentChoiceWindow {
		final MetamorphContext context;

		private MetamorphWindow(MetamorphContext context) {
			this.context = context;
		}

		@Override
		public boolean agentMinCliCurrent() {
			return super.agentMinCliCurrent() && context.isCurrent();
		}

		boolean ownsTalent(Talent talent, int tier) {
			return tier > 0 && tier <= context.owner.talents.size()
					&& context.owner.talents.get(tier - 1).containsKey(talent);
		}
	}

	public static class WndMetamorphChoose extends MetamorphWindow {

		TalentsPane pane;

		private WndMetamorphChoose(MetamorphContext context) {
			super(context);

			float top = 0;

			IconTitle title = context.title();
			title.color(TITLE_COLOR);
			title.setRect(0, 0, 120, 0);
			add(title);

			top = title.bottom() + 2;

			RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(ScrollOfMetamorphosis.class, "choose_desc"), 6);
			text.maxWidth(120);
			text.setPos(0, top);
			add(text);

			top = text.bottom() + 2;

			ArrayList<LinkedHashMap<Talent, Integer>> talents = Talent.metamorphSources(context.owner);
			if (Dungeon.isChallenged(Challenges.MAX_WHEAT)){
				for (LinkedHashMap<Talent, Integer> tier : talents) {
					for (Talent talent : context.owner.metamorphedTalents.values()) {
						if (tier.containsKey(talent)) {
							tier.remove(talent);
						}
					}
				}
			}

			pane = new TalentsPane(TalentButton.Mode.METAMORPH_CHOOSE, talents);
			pane.agentMinCliTalentOptions("selection.metamorph.source", cliOptions);
			add(pane);
			pane.setPos(0, top);
			pane.setSize(120, pane.content().height());
			resize((int)pane.width(), (int)pane.bottom());
			pane.setPos(0, top);
		}

		@Override
		public boolean agentMinCliCurrent() {
			return super.agentMinCliCurrent() && context.sourceAvailable();
		}

		@Override
		public boolean agentMinCliOptionEnabled(Button button) {
			return super.agentMinCliOptionEnabled(button) && ((TalentButton) button).agentMinCliMetamorphTalentOwned();
		}

		public void chooseTalent(Talent talent, int tier) {
			if (!agentMinCliCurrent() || !ownsTalent(talent, tier)) return;
			hide();
			if (context.owner.randomMode) {
				GameScene.show(new WndMetamorphReplace(context, talent, tier, Random.element(commonTypes())));
			} else {
				GameScene.show(new WndType(context, tier, talent));
			}
		}

		@Override
		protected Callable<? extends Window> sceneRestoreFactory() {
			MetamorphContext source = context;
			return () -> source.isCurrent() && source.sourceAvailable() ? new WndMetamorphChoose(source) : null;
		}

		@Override
		public boolean inheritsPreviousOffset() {
			return false;
		}

		@Override
		public void onBackPressed() {

			if (context.isScrollRead() && context.identifiedByUse && agentMinCliCurrent()) {
				confirmCancellation(this);
			} else {
				super.onBackPressed();
			}
		}

		@Override
		public void offset(int xOffset, int yOffset) {
			super.offset(xOffset, yOffset);
			pane.setPos(pane.left(), pane.top()); //triggers layout
		}
	}


	public static class WndMetamorphReplace extends MetamorphWindow {

		public final Talent replacing;
		public final int tier;
		private final LinkedHashMap<Talent, Integer> replaceOptions;

		private WndMetamorphReplace(MetamorphContext context, Talent replacing, int tier,
									LinkedHashMap<Talent, Integer> options) {
			super(context);
			this.replacing = replacing;
			this.tier = tier;
			this.replaceOptions = options;
			setup(tier);
		}

		private WndMetamorphReplace(MetamorphContext context, Talent replacing, int tier,
									Talent.TalentType preferredType) {
			this(context, replacing, tier, candidates(context, replacing, tier, preferredType));
		}

		private static LinkedHashMap<Talent, Integer> candidates(MetamorphContext context, Talent replacing,
																 int tier, Talent.TalentType preferredType) {
			Hero hero = context.owner;
			if (context.isScrollRead() && !context.identifiedByUse
					&& hero.pointsInTalent(Talent.MORE_CHANCE) <= Random.Int(10)) {
				context.item.detach(hero.belongings.backpack);
			}

			LinkedHashMap<Talent, Integer> options = new LinkedHashMap<>();
			HashSet<Talent> curTalentsAtTier = new HashSet<>(hero.talents.get(tier-1).keySet());
			int beilv = 6;
			if(Dungeon.isChallenged(Challenges.HARSH_ENVIRONMENT) && Dungeon.isChallenged(Challenges.MAX_WHEAT)){
				beilv = 3;
			}
			if(hero!=null && hero.buff(Pasty.TranCake.class)!=null){
                GLog.p(Messages.get(Pasty.class, "tran_up"));
				beilv *= 2;
                hero.buff(Pasty.TranCake.class).detach();
			}
			boolean randomMode = hero != null && hero.randomMode;
			List<Talent> availableTalents = Talent.metamorphCandidatePool(tier, preferredType, curTalentsAtTier, randomMode ? 1 : beilv);
			int cnt=4;

			if(hero.pointsInTalent(Talent.MORE_TALENT)>Random.Int(2)){
				cnt+=1;
			}
			cnt-=hero.pointsNegative(Talent.FATE_DECISION);

			List<Talent> selectedTalents = new ArrayList<>();
			while (selectedTalents.size() < cnt && !availableTalents.isEmpty()) {
				Talent randomTalent = Random.element(availableTalents);
				if(!selectedTalents.contains(randomTalent)){
					selectedTalents.add(randomTalent);
					availableTalents.remove(randomTalent);
				}else{
					availableTalents.remove(randomTalent);
				}

			}
			for (Talent talent : selectedTalents) {
				options.put(talent, hero.pointsInTalent(replacing));
				if (context.isScrollRead()) TalentCatalog.countAppearance(talent);
			}
			if (context.isScrollRead()) {
				context.round = BalanceTelemetry.offer(tier, options.keySet(), false);
			}

			return options;
		}

		private void setup(int tier){
			float top = 0;

			IconTitle title = context.title();
			title.color( TITLE_COLOR );
			title.setRect(0, 0, 120, 0);
			add(title);

			top = title.bottom() + 2;

			RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(ScrollOfMetamorphosis.class, "replace_desc"), 6);
			text.maxWidth(120);
			text.setPos(0, top);
			add(text);

			top = text.bottom() + 2;

			TalentsPane.TalentTierPane optionsPane = new TalentsPane.TalentTierPane(replaceOptions, tier, TalentButton.Mode.METAMORPH_REPLACE);
			optionsPane.agentMinCliTalentOptions("selection.metamorph.candidate", cliOptions);
			add(optionsPane);
			optionsPane.title.text(" ");
			optionsPane.setPos(0, top);
			optionsPane.setSize(120, optionsPane.height());
			resize((int)optionsPane.width(), (int)optionsPane.bottom());

			resize(120, (int)optionsPane.bottom());
		}

		@Override
		public boolean agentMinCliCurrent() {
			return super.agentMinCliCurrent() && ownsTalent(replacing, tier);
		}

		@Override
		public boolean agentMinCliOptionEnabled(Button button) {
			return super.agentMinCliOptionEnabled(button) && !((TalentButton) button).agentMinCliMetamorphTalentOwned();
		}

		public void applyMetamorphEffects(Talent replacement) {
			onMetamorph(context.owner, context.item, replacing, replacement, context.source);
			BalanceTelemetry.decide(context.round, replacement);
		}

		@Override
		protected Callable<? extends Window> sceneRestoreFactory() {
			MetamorphContext source = context;
			Talent talent = replacing;
			int slot = tier;
			LinkedHashMap<Talent, Integer> options = replaceOptions;
			return () -> source.isCurrent() ? new WndMetamorphReplace(source, talent, slot, options) : null;
		}

		@Override
		public boolean inheritsPreviousOffset() {
			return false;
		}

		@Override
		public void onBackPressed() {
			if (context.isScrollRead() && agentMinCliCurrent()) {
				confirmCancellation(this);
			} else {
				super.onBackPressed();
			}
		}
	}

	public static class WndType extends MetamorphWindow {

		private static final int WIDTH		= 120;
		private static final int TTL_HEIGHT = 16;
		private static final int BTN_HEIGHT = 16;
		private static final int GAP        = 1;
		protected static final int MARGIN 		= 2;
		protected static final int BUTTON_HEIGHT	= 18;

		private boolean editable;
		private ArrayList<RedButton> boxes;
		private final int tier;
		private final Talent source;

		private WndType(MetamorphContext context, int tier, Talent talent) {

			super(context);
			this.tier = tier;
			source = talent;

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

				String category = Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, type.messageKey()));
				RedButton cb = new RedButton(category){
					@Override
					protected void onClick() {
						if (!agentMinCliCurrent()) return;
						hide();
						GameScene.show(new WndMetamorphReplace(context, talent, tier, type));
					}
				};

				if (!boxes.isEmpty()) {
					pos += GAP;
				}
				cb.setRect( 0, pos, WIDTH-16, BTN_HEIGHT );

				add( cb );
				boxes.add( cb );
				cb.agentMinControlId("selection.metamorph.category." + type.name());
				cliOptions.add(cb);

				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
					public String agentMinControlText() { return category; }

					@Override
					protected void onClick() {
						if (!agentMinCliCurrent()) return;
						super.onClick();
						GameScene.show(new WndShowTalent(context, tier, type, talent));
					}
				};
				info.setRect(cb.right(), pos, 16, BTN_HEIGHT);
				info.agentMinControlId("selection.metamorph.info." + type.name());
				add(info);
				cliOptions.add(info);

				pos = cb.bottom();
			}

			resize( WIDTH, (int)pos );
		}

		@Override
		public boolean agentMinCliCurrent() {
			return super.agentMinCliCurrent() && ownsTalent(source, tier) && context.sourceAvailable();
		}

		@Override
		protected Callable<? extends Window> sceneRestoreFactory() {
			MetamorphContext context = this.context;
			int slot = tier;
			Talent talent = source;
			return () -> context.isCurrent() && context.sourceAvailable() ? new WndType(context, slot, talent) : null;
		}

		@Override
		public void onBackPressed() {
			super.onBackPressed();
		}

		@Override
		public boolean inheritsPreviousOffset() {
			return false;
		}
	}

    @Override
    public int energyVal() {
        return 0;
    }
    @Override
    public int value() {
        return value(quantity);
    }

    public static int value(int quantity) {
        return 0;
    }

    public static class WndShowTalent extends MetamorphWindow {
		private static final int WIDTH		= 100;
		private static final int TTL_HEIGHT = 16;
		private static final int BUTTON_HEIGHT = 26;
		private static final int GAP        = 1;
		protected static final int MARGIN 		= 2;
		protected static final int BUTTON_WIDTH	= 20;

		private boolean editable;
		private ArrayList<RedButton> boxes;
		ScrollPane pane;


		private WndShowTalent(MetamorphContext context, int tier, Talent.TalentType type, Talent talent0) {
			super(context);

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
			resize( WIDTH, (int)pos+80);
			List<Talent> talents = new ArrayList<>();
			for (Talent talent : Talent.talentsByTierAndType(tier, type)) {
				if (!Talent.forbiddenInCatalogOrMetamorphosis(talent)) {
					talents.add(talent);
				}
			}
			float x = 0;
			/*
			for (Talent talent : talents){
				TalentButton gridItem = new TalentButton(tier,talent,0,TalentButton.Mode.INFO);

				gridItem.setPos(x,pos);
				add(gridItem);
				x += BUTTON_HEIGHT;
				if(x > WIDTH){
					x=0;
					pos+=BUTTON_HEIGHT;
				}
			}
			resize( WIDTH, (int)pos+BUTTON_HEIGHT + 5 );
			 */
			//Component content=new Component();
			//ScrollPane pane = new ScrollPane(content);
			pane = new ScrollPane(new Component()){
				public void onClick(float x, float y) { WndShowTalent.this.onClick(x, y);}
			};;
			add(pane);
			pane.setRect(0, pos,WIDTH,80);
			Component content = pane.content();
			pos = 2 ;
			for (Talent talent : talents){

				TalentButton gridItem = new TalentButton(tier,talent,0,TalentButton.Mode.INFO);
				//content.add(gridItem);
				content.add(gridItem);
				gridItem.agentMinCliTagTalentOption("selection.metamorph.catalog");
				cliOptions.add(gridItem);
				gridItem.setPos(x,pos);
				x += BUTTON_WIDTH;
				if(x >= WIDTH){
					x=0;
					pos+=BUTTON_HEIGHT;
				}
			}
			content.setRect(0,0,WIDTH, pos+BUTTON_HEIGHT);
			pane.setRect(0, tfMesage.bottom() + 2*MARGIN,WIDTH,80);
			pane.scrollTo(0, 0);
			pane.update();
		}

		@Override
		public ScrollPane agentMinCliScrollPane() { return pane; }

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
			// refresh the scrollbar pane
			pane.setPos(pane.left(), pane.top());
		}
		protected void onClick(float x, float y) {/* do nothing */}
	}


}
