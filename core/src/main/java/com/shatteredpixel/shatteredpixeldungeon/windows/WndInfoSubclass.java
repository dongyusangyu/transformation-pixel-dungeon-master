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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.control.AgentMinQuestOptions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.sprites.EXItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndInfoSubclass extends WndTitledMessage {

	private final PreviewHeader header;
	private final TalentPreview preview;

	public WndInfoSubclass(HeroClass cls, HeroSubClass subCls){
		this(cls, subCls, new PreviewHeader(subCls));
	}

	private WndInfoSubclass(HeroClass cls, HeroSubClass subCls, PreviewHeader header) {
		super(header, subCls.desc());
		this.header = header;

		ArrayList<LinkedHashMap<Talent, Integer>> talentList = new ArrayList<>();
		Talent.initClassTalents(cls, talentList);
		Talent.initSubclassTalents(subCls, talentList);

		ArrayList<LinkedHashMap<Talent, Integer>> subclassOnly = new ArrayList<>();
		Talent.initSubclassTalents(subCls, subclassOnly);
		LinkedHashMap<Talent, Integer> extraTalents = new LinkedHashMap<>();
		for (Talent talent : Talent.subclassTalentPool(subCls)) {
			if (!subclassOnly.get(2).containsKey(talent)
					&& !Talent.forbiddenInCatalogOrMetamorphosis(talent)) {
				extraTalents.put(talent, 0);
			}
		}
		LinkedHashMap<Talent, Integer> nativeTalents = talentList.get(2);
		LinkedHashMap<Talent, Integer> metamorphosed = new LinkedHashMap<>(nativeTalents);
		if (!extraTalents.isEmpty()) {
			metamorphosed.keySet().removeAll(subclassOnly.get(2).keySet());
			metamorphosed.putAll(extraTalents);
		}
		preview = new TalentPreview(nativeTalents, metamorphosed);
		addToBottom(preview, 5, 0);
		header.onToggle = () -> preview.showMetamorphosed(header.showingNew);
		// The header is constructed before the window's input blocker.
		header.toggle.givePointerPriority();
	}

	void agentMinCliTagHeroReference() {
		header.toggle.agentMinControlId("hero.reference.subclass.toggle");
		preview.nativePane.agentMinCliTalentOptions("hero.reference.subclass.native", null);
		if (preview.metamorphosedPane != preview.nativePane) {
			preview.metamorphosedPane.agentMinCliTalentOptions("hero.reference.subclass.metamorphosed", null);
		}
	}

	public ScrollPane agentMinCliHeroScrollPane() {
		return sp;
	}

	public static final class MaskPreview extends WndInfoSubclass implements AgentMinQuestOptions {
		private final PreviewHeader maskHeader;
		private final Button[] nativeOptions;
		private final Button[] metamorphosedOptions;

		MaskPreview(HeroClass cls, HeroSubClass subCls) {
			super(cls, subCls);
			WndInfoSubclass info = this;
			maskHeader = info.header;
			maskHeader.toggle.agentMinControlId("selection.subclass.preview.toggle");
			nativeOptions = options(info.preview.nativePane);
			metamorphosedOptions = info.preview.nativePane == info.preview.metamorphosedPane
					? nativeOptions : options(info.preview.metamorphosedPane);
		}

		private Button[] options(TalentsPane.TalentTierPane pane) {
			ArrayList<Button> buttons = new ArrayList<>();
			buttons.add(maskHeader.toggle);
			pane.agentMinCliTalentOptions("selection.subclass.preview.talent", buttons);
			return buttons.toArray(new Button[0]);
		}

		@Override public Button[] agentMinCliOptionButtons() {
			return maskHeader.showingNew ? metamorphosedOptions : nativeOptions;
		}

		@Override public boolean agentMinCliQuestOptionCurrent(Button button) {
			for (Button option : agentMinCliOptionButtons()) {
				if (option == button) return true;
			}
			return false;
		}

		public ScrollPane agentMinCliScrollPane() {
			return sp;
		}
	}

	private static class PreviewHeader extends Component {
		private final IconTitle title;
		private final IconButton toggle;
		private boolean showingNew;
		private Runnable onToggle;

		private PreviewHeader(HeroSubClass subCls) {
			title = new IconTitle(new HeroIcon(subCls), Messages.titleCase(subCls.title()));
			add(title);
			toggle = new IconButton(new ItemSprite(EXItemSpriteSheet.META_INFUSE)) {
				@Override protected void onClick() {
					showingNew = !showingNew;
					Image previous = icon();
					icon(new ItemSprite(showingNew ? ItemSpriteSheet.MASK : EXItemSpriteSheet.META_INFUSE));
					previous.destroy();
					if (onToggle != null) onToggle.run();
				}

				@Override protected String hoverText() {
					return Messages.get(WndInfoSubclass.class, showingNew ? "show_native" : "show_metamorphosis");
				}
			};
			add(toggle);
		}

		@Override protected void layout() {
			title.setRect(x, y, width - 24, 0);
			toggle.setRect(x + width - 20, y, 20, 20);
			height = Math.max(title.height(), toggle.height());
		}
	}

	private static class TalentPreview extends Component {
		private final TalentsPane.TalentTierPane nativePane;
		private final TalentsPane.TalentTierPane metamorphosedPane;

		private TalentPreview(LinkedHashMap<Talent, Integer> nativeTalents,
		                      LinkedHashMap<Talent, Integer> metamorphosed) {
			nativePane = pane(nativeTalents);
			add(nativePane);
			metamorphosedPane = nativeTalents.equals(metamorphosed) ? nativePane : pane(metamorphosed);
			if (metamorphosedPane != nativePane) add(metamorphosedPane);
			showMetamorphosed(false);
		}

		private static TalentsPane.TalentTierPane pane(LinkedHashMap<Talent, Integer> talents) {
			TalentsPane.TalentTierPane pane = new TalentsPane.TalentTierPane(talents, 3, TalentButton.Mode.INFO);
			pane.title.text(Messages.titleCase(Messages.get(WndHeroInfo.class, "talents")));
			return pane;
		}

		private void showMetamorphosed(boolean showNew) {
			nativePane.visible = nativePane.active = !showNew || nativePane == metamorphosedPane;
			if (nativePane != metamorphosedPane) {
				metamorphosedPane.visible = metamorphosedPane.active = showNew;
			}
		}

		@Override protected void layout() {
			nativePane.setRect(x, y, width, 0);
			metamorphosedPane.setRect(x, y, width, 0);
			height = Math.max(nativePane.height(), metamorphosedPane.height());
		}
	}

	@Override
	protected float targetHeight() {
		return super.targetHeight()-40;
	}

}
