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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class WndOptions extends Window {

	protected static final int WIDTH_P = 120;
	protected static final int WIDTH_L = 144;

	protected static final int MARGIN 		= 2;
	protected static final int BUTTON_HEIGHT	= 18;

	private int agentMinOptionCount;
	private final ArrayList<RedButton> agentMinCliButtons = new ArrayList<>();
	private LinkedHashMap<IconButton, Integer> agentMinCliInfoButtons;

	public WndOptions(Image icon, String title, String message, String... options) {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		float pos = 0;
		if (title != null) {
			IconTitle tfTitle = new IconTitle(icon, title);
			tfTitle.setRect(0, pos, width, 0);
			add(tfTitle);

			pos = tfTitle.bottom() + 2*MARGIN;
		}

		layoutBody(pos, message, options);
	}
	
	public WndOptions( String title, String message, String... options ) {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		float pos = MARGIN;
		if (title != null) {
			RenderedTextBlock tfTitle = PixelScene.renderTextBlock(title, 9);
			tfTitle.hardlight(TITLE_COLOR);
			tfTitle.setPos(MARGIN, pos);
			tfTitle.maxWidth(width - MARGIN * 2);
			add(tfTitle);

			pos = tfTitle.bottom() + 2*MARGIN;
		}
		
		layoutBody(pos, message, options);
	}


	protected void layoutBody(float pos, String message, String... options){
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		agentMinOptionCount = options == null ? 0 : options.length;

		RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
		tfMesage.text(message, width);
		tfMesage.setPos( 0, pos );
		add( tfMesage );

		pos = tfMesage.bottom() + 2*MARGIN;

		for (int i=0; i < options.length; i++) {
			final int index = i;
			RedButton btn = new RedButton( options[i] ) {
				@Override
				protected void onClick() {
					if (!optionCurrent(index)) return;
					hide();
					onSelect( index );
				}
			};
			if (hasIcon(i)) btn.icon(getIcon(i));
			btn.agentMinControlId("selection.option." + i);
			agentMinCliButtons.add(btn);
			btn.enable(enabled(i));
			add( btn );

			if (!hasInfo(i)) {
				btn.setRect(0, pos, width, BUTTON_HEIGHT);
			} else {
				btn.setRect(0, pos, width - BUTTON_HEIGHT, BUTTON_HEIGHT);
				addInfoButton(index, options[i], width, pos);
			}

			pos += BUTTON_HEIGHT + MARGIN;
		}

		resize( width, (int)(pos - MARGIN) );
	}

	public WndOptions( String title, String message, ArrayList<String> options ) {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		float pos = MARGIN;
		if (title != null) {
			RenderedTextBlock tfTitle = PixelScene.renderTextBlock(title, 9);
			tfTitle.hardlight(TITLE_COLOR);
			tfTitle.setPos(MARGIN, pos);
			tfTitle.maxWidth(width - MARGIN * 2);
			add(tfTitle);

			pos = tfTitle.bottom() + 2*MARGIN;
		}

		layoutBody(pos, message, options);
	}


	protected void layoutBody(float pos, String message, ArrayList<String> options){
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		agentMinOptionCount = options == null ? 0 : options.size();

		RenderedTextBlock tfMesage = PixelScene.renderTextBlock( 6 );
		tfMesage.text(message, width);
		tfMesage.setPos( 0, pos );
		add( tfMesage );

		pos = tfMesage.bottom() + 2*MARGIN;

		for (int i=0; i < options.size(); i++) {
			final int index = i;
			RedButton btn = new RedButton( options.get(i) ) {
				@Override
				protected void onClick() {
					if (!optionCurrent(index)) return;
					hide();
					onSelect( index );
				}
			};
			if (hasIcon(i)) btn.icon(getIcon(i));
			btn.agentMinControlId("selection.option." + i);
			agentMinCliButtons.add(btn);
			btn.enable(enabled(i));
			add( btn );

			if (!hasInfo(i)) {
				btn.setRect(0, pos, width, BUTTON_HEIGHT);
			} else {
				btn.setRect(0, pos, width - BUTTON_HEIGHT, BUTTON_HEIGHT);
				addInfoButton(index, options.get(i), width, pos);
			}

			pos += BUTTON_HEIGHT + MARGIN;
		}

		resize( width, (int)(pos - MARGIN) );
	}

	private void addInfoButton(int index, String label, int width, float pos) {
		IconButton info = new IconButton(Icons.get(Icons.INFO)) {
			@Override
			protected void onClick() {
				if (infoCurrent(index)) onInfo(index);
			}

			@Override
			public String agentMinControlText() {
				return label;
			}
		};
		String id = optionInfoControlId(index);
		if (id != null) {
			info.agentMinControlId(id);
			if (agentMinCliInfoButtons == null) agentMinCliInfoButtons = new LinkedHashMap<>();
			agentMinCliInfoButtons.put(info, index);
		}
		info.setRect(width - BUTTON_HEIGHT, pos, BUTTON_HEIGHT, BUTTON_HEIGHT);
		add(info);
	}

	protected boolean enabled( int index ){
		return true;
	}

	/** Live check for options whose target can change while the window is open. */
	protected boolean optionCurrent(int index) {
		return true;
	}

	protected void optionControlId(int index, String id) {
		agentMinCliButtons.get(index).agentMinControlId(id);
	}

	protected void setOptionEnabled(int index, boolean enabled) {
		agentMinCliButtons.get(index).enable(enabled);
	}

	protected String optionInfoControlId(int index) {
		return null;
	}

	protected boolean infoCurrent(int index) {
		return true;
	}
	
	protected void onSelect( int index ) {}

	protected boolean hasInfo( int index ) {
		return false;
	}

	protected void onInfo( int index ) {}

	protected boolean hasIcon( int index ) {
		return false;
	}

	protected Image getIcon( int index ) {
		return null;
	}

	public int agentMinOptionCount() {
		return agentMinOptionCount;
	}

	/** Actual controls, including their current enabled state; training helpers remain separate. */
	public Button[] agentMinCliOptionButtons() {
		if (agentMinCliInfoButtons == null) return agentMinCliButtons.toArray(new Button[0]);
		ArrayList<Button> buttons = new ArrayList<>(agentMinCliButtons);
		buttons.addAll(agentMinCliInfoButtons.keySet());
		return buttons.toArray(new Button[0]);
	}

	public boolean agentMinCliOptionCurrent(Button button) {
		int index = agentMinCliButtons.indexOf(button);
		if (index >= 0) return optionCurrent(index);
		if (agentMinCliInfoButtons == null) return false;
		Integer info = agentMinCliInfoButtons.get(button);
		return info != null && infoCurrent(info);
	}

	public boolean agentMinCliCanCancel() {
		// Custom Back handlers must opt in; some are mandatory or perform a different action.
		try {
			return getClass().getMethod("onBackPressed").getDeclaringClass() == Window.class;
		} catch (ReflectiveOperationException failure) {
			return false;
		}
	}

	public boolean agentMinSelectOption(int index) {
		if (index < 0 || index >= agentMinOptionCount || !enabled(index) || !optionCurrent(index)) {
			return false;
		}
		hide();
		onSelect(index);
		return true;
	}
}
