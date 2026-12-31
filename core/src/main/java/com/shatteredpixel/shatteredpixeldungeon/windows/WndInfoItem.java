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

import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.ScrollOfDebug;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemJournalButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

public class WndInfoItem extends Window {
	
	private static final float GAP	= 2;

	private static final int WIDTH_MIN = 120;
	private static final int WIDTH_MAX = 220;
	private static final float SCROLLABLE_MAX_HEIGHT = 0.7f;
	private static final int SCROLLBAR_GUTTER = 6;

	//only one WndInfoItem can appear at a time
	private static WndInfoItem INSTANCE;
	private ScrollPane infoPane;
	private IconTitle infoTitle;
	private Heap groundHeap;

	public WndInfoItem refreshGroundItem() {
		return new WndInfoItem(groundHeap);
	}

	public IconTitle agentMinCliTitlebar() { return infoTitle; }
	public ScrollPane agentMinCliScrollPane() { return infoPane; }

	private static int maxHeight() {
		return (int)(PixelScene.uiCamera.height * SCROLLABLE_MAX_HEIGHT);
	}

	public WndInfoItem( Heap heap ) {

		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		if (heap.type == Heap.Type.HEAP) {
			groundHeap = heap;
			fillFields( heap.peek() );

		} else {
			fillFields( heap );

		}
	}
	
	public WndInfoItem( Item item ) {
		super();

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;
		
		fillFields( item );
	}

	@Override
	public void hide() {
		super.hide();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}

	private void fillFields(Heap heap ) {
		
		IconTitle titlebar = new IconTitle( heap );
		titlebar.color( TITLE_COLOR );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( heap.info(), 6 );

		layoutFields(titlebar, txtInfo, false);
	}
	
	private void fillFields( Item item ) {
		
		int color = TITLE_COLOR;
		if (item instanceof Weapon && ((Weapon) item).isCrystalExhausted()) {
			color = ItemSlot.DEGRADED;
		} else if (item.levelKnown && item.level() > 0) {
			color = ItemSlot.UPGRADED;
		} else if (item.levelKnown && item.level() < 0) {
			color = ItemSlot.DEGRADED;
		}

		IconTitle titlebar = new IconTitle( item );
		titlebar.color( color );
		
		RenderedTextBlock txtInfo = PixelScene.renderTextBlock( item.info(), 6 );
		
		layoutFields(titlebar, txtInfo, item instanceof ScrollOfDebug);
	}

	private void layoutFields(IconTitle title, RenderedTextBlock info, boolean scrollable){
		infoTitle = title;
		int width = WIDTH_MIN;

		info.maxWidth(infoWidth(width, scrollable));

		//window can go out of the screen on landscape, so widen it as appropriate
		while (PixelScene.landscape()
				&& info.height() > 100
				&& width < WIDTH_MAX){
			width += 20;
			info.maxWidth(infoWidth(width, scrollable));
		}

		boolean groundNote = groundHeap != null && groundHeap.peek().canNoteOnGround();
		if (groundNote) {
			ItemJournalButton button = new ItemJournalButton(groundHeap.peek(), this);
			button.setRect(width - 16, 0, 16, 16);
			add(button);
		}
		title.setRect(0, 0, groundNote || this instanceof WndUseItem ? width - 16 : width, 0);
		add( title );

		if (scrollable){
			Component content = new Component();
			content.add(info);
			info.setPos(0, GAP);
			content.setSize(infoWidth(width, true), info.height() + GAP * 2);

			float paneTop = title.bottom() + GAP;
			float paneHeight = Math.min(content.height(), maxHeight() - paneTop - 2);
			if (paneHeight < 1) paneHeight = 1;

			resize(width, (int)Math.min(maxHeight(), paneTop + paneHeight + 2));
			add(infoPane = new ScrollPane(content));
			infoPane.setRect(title.left(), paneTop, width, paneHeight);
			bringToFront(title);
		} else {
			info.setPos(title.left(), title.bottom() + GAP);
			add( info );

			resize( width, (int)(info.bottom() + 2) );
		}
	}

	private int infoWidth(int windowWidth, boolean scrollable){
		return scrollable ? windowWidth - SCROLLBAR_GUTTER : windowWidth;
	}

	protected boolean hasScrollableInfo(){
		return infoPane != null;
	}

	protected float fitScrollableInfoAbove(float bottomControlsHeight){
		if (infoPane == null){
			return height;
		}

		float paneHeight = Math.min(
				infoPane.content().height(),
				maxHeight() - infoPane.top() - bottomControlsHeight);
		if (paneHeight < 1) paneHeight = 1;

		infoPane.setRect(infoPane.left(), infoPane.top(), width, paneHeight);
		resize(width, (int)Math.min(maxHeight(), infoPane.top() + paneHeight + bottomControlsHeight));
		return infoPane.bottom();
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (infoPane != null){
			infoPane.setPos(infoPane.left(), infoPane.top());
		}
	}
}
