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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndUseItem;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.function.BooleanSupplier;

//this is contained in its own class as custom notes have a lot of messy window UI logic
public class CustomNoteButton extends IconButton {
	private WndNoteTypeSelect typePicker;
	private Window choice;
	private WndTextInput draft;

	public CustomNoteButton () {
		super(Icons.PLUS.get());
		agentMinControlId("journal.notes.add");

		width = 11;
		height = 11;
	}

	@Override
	protected void onClick() {
		super.onClick();

		if (Notes.getRecords(Notes.CustomRecord.class).size() >= Notes.customRecordLimit()){
			showChoice(new WndTitledMessage.WndTitledMessage1(Icons.INFO.get(),
					Messages.get(this, "limit_title"),
					Messages.get(this, "limit_text")));
			return;
		}

		typePicker = new WndNoteTypeSelect();
		GameScene.show(typePicker);

	}

	@Override
	protected String hoverText() {
		return Messages.get(this, "title");
	}

	private void showChoice(Window window) {
		choice = window;
		GameScene.show(window);
	}

	private boolean ownsBag(Window window) {
		return typePicker != null && typePicker.parent != null
				&& window instanceof WndBag && ((WndBag) window).getSelector() == itemSelector;
	}

	public boolean agentMinCliOwns(Window window) {
		return window != null && (window == typePicker || window == choice || window == draft || ownsBag(window));
	}

	private class WndNoteTypeSelect extends WndOptions {

		public WndNoteTypeSelect(){
			super(Icons.SCROLL_COLOR.get(),
					Messages.get(CustomNoteButton.class, "title"),
					Messages.get(CustomNoteButton.class, "desc"),
					Messages.get(CustomNoteButton.class, "new_text"),
					Messages.get(CustomNoteButton.class, "new_floor"),
					Messages.get(CustomNoteButton.class, "new_inv"),
					Messages.get(CustomNoteButton.class, "new_type"));
			optionControlId(0, "journal.notes.kind.text");
			optionControlId(1, "journal.notes.kind.floor");
			optionControlId(2, "journal.notes.kind.inventory");
			optionControlId(3, "journal.notes.kind.item_type");
		}

		@Override
		protected void onSelect(int index) {
			if (index == 0){
				Notes.CustomRecord custom = new Notes.CustomRecord("", "");
				addNote(null, custom,
						Messages.get(CustomNoteButton.class, "new_text"),
						Messages.get(CustomNoteButton.class, "new_text_title"));
			} else if (index == 1){
				showChoice(new WndDepthSelect());
			} else if (index == 2){
				GameScene.selectItem(itemSelector);
			} else {
				showChoice(new WndItemtypeSelect());
			}
		}

		@Override
		public void hide() {
			//do nothing, prevents window closing when user steps back in note creation process
		}

		@Override
		public void onBackPressed() {
			super.hide(); //actually hide in this case
			typePicker = null;
			choice = null;
			draft = null;
		}
	}

	private class WndDepthSelect extends WndTitledMessage.WndTitledMessage1 {

		public WndDepthSelect(){
			super(Icons.STAIRS.get(),
					Messages.get(CustomNoteButton.class, "new_floor"),
					Messages.get(CustomNoteButton.class, "new_floor_prompt"));

			int top = height+2;
			int left = 0;

			for (int i = Statistics.deepestFloor; i > 0; i --){
				if (i % 5 == 0 && left > 0){
					left = 0;
					top += 17;
				}
				int finalI = i;
				RedButton btnDepth = new RedButton(Integer.toString(finalI)){
					@Override
					protected void onClick() {
						addNote(WndDepthSelect.this, new Notes.CustomRecord(finalI, "", ""),
								Messages.get(CustomNoteButton.class, "new_floor"),
								Messages.get(CustomNoteButton.class, "new_floor_title", finalI));
					}
				};
				btnDepth.agentMinControlId("journal.notes.floor.pick." + finalI);
				btnDepth.setRect(left, top, 23, 16);
				left += 24;
				add(btnDepth);
			}

			//resize(width, top + (left == 0 ? 0 : 16));
            resize(width, top + (left == 0 ? 0 : 16) + 16);

		}

	}

	private WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return	Messages.get(CustomNoteButton.class, "new_inv_prompt");
		}

		@Override
		public boolean hideAfterSelecting() {
			return false;
		}

		@Override
		public String agentMinCliItemPrefix() {
			return "journal.notes.inventory.";
		}

		@Override
		public boolean itemSelectable(Item item) {
			if (item instanceof EquipableItem || item instanceof Wand || item instanceof Trinket){
				return (!(item instanceof Ring) || Notes.findCustomRecord(item.getClass()) == null) && (item.customNoteID == -1
						|| Notes.findCustomRecord(item.customNoteID) == null);
			} else {
				return Notes.findCustomRecord(item.getClass()) == null;
			}
		}

		@Override
		public void onSelect( Item item ) {
			if (item != null && itemSelectable(item)){
				boolean specific = item instanceof EquipableItem || item instanceof Wand || item instanceof Trinket;
				Notes.CustomRecord custom = specific ? new Notes.CustomRecord(item, "", "")
						: new Notes.CustomRecord(item.getClass(), "", "");
				addNote(null, custom, specific ? item : null,
						() -> Dungeon.hero != null && Dungeon.hero.belongings.contains(item) && itemSelectable(item),
						Messages.get(CustomNoteButton.class, "new_inv"),
						Messages.get(CustomNoteButton.class, "new_item_title", Messages.titleCase(item.name())));
			}
		}
	};

	private class WndItemtypeSelect extends WndTitledMessage.WndTitledMessage1 {

		public WndItemtypeSelect() {
			super(Icons.SCROLL_COLOR.get(),
					Messages.get(CustomNoteButton.class, "new_type"),
					Messages.get(CustomNoteButton.class, "new_type_prompt"));

			int top = height + 2;
			int left = 0;

			ArrayList<Item> items = new ArrayList<>();
			for (Class<?> potionCls : Generator.Category.POTION.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			for (Class<?> potionCls : Generator.Category.SCROLL.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			for (Class<?> potionCls : Generator.Category.RING.classes) {
				items.add((Item) Reflection.newInstance(potionCls));
			}
			Collections.sort(items, itemVisualcomparator);
			int index = 0;
			for (Item item : items) {
				ItemButton itemButton = new ItemButton(){
					@Override
					protected void onClick() {
						addNote(WndItemtypeSelect.this, new Notes.CustomRecord(item.getClass(), "", ""), null,
								() -> Notes.findCustomRecord(item.getClass()) == null,
								Messages.get(CustomNoteButton.class, "new_type"),
								Messages.get(CustomNoteButton.class, "new_item_title", Messages.titleCase(item.name())));
					}
				};
				itemButton.item(item);
				itemButton.slot().agentMinControlId("journal.notes.type.pick." + index++);
				itemButton.setRect(left, top, 19, 19);
				add(itemButton);

				if (Notes.findCustomRecord(item.getClass()) != null){
					itemButton.slot.enable(false);
				}

				left += 20;
				if (left >= width - 19){
					top += 20;
					left = 0;
				}
			}
			if (left > 0){
				top += 20;
				left = 0;
			}

			resize(width, top);
		}
	}

	//items are sorted first sorted potions -> scrolls -> rings, and then based on their sprites.
	private static Comparator<Item> itemVisualcomparator = new Comparator<Item>() {
		@Override
		public int compare(Item i1, Item i2) {
			int i1Idx = i1.image();
			int i2Idx = i2.image();

			if (i1 instanceof Scroll)   i1Idx += 1000;
			if (i1 instanceof Ring)     i1Idx += 2000;

			if (i2 instanceof Scroll)   i2Idx += 1000;
			if (i2 instanceof Ring)     i2Idx += 2000;

			return i1Idx - i2Idx;
		}
	};

	public static class CustomNoteWindow extends WndJournalItem.WndJournalItem1 {
		private final Notes.CustomRecord record;
		private Window prompt;

		public boolean agentMinCliOwns(Window window) {
			return window != null && window == prompt && current();
		}

		private boolean current() {
			return Notes.findCustomRecord(record.ID()) == record;
		}

		private void showEditor(WndTextInput editor, String id) {
			editor.agentMinCliExpose(id, "cancel");
			prompt = editor;
			GameScene.show(editor);
		}

		private void reopen(Window parentWindow) {
			hide();
			if (parentWindow instanceof WndJournal) ((WndJournal) parentWindow).showCustomNote(record);
			else GameScene.show(new CustomNoteWindow(record, parentWindow));
		}

		public CustomNoteWindow(Notes.CustomRecord rec, Window parentWindow) {
			super(rec.icon(), rec.title(), rec.desc());
			record = rec;

			RedButton title = new RedButton( Messages.get(CustomNoteWindow.class, "edit_title") ){
				@Override
				protected void onClick() {
					showEditor(new WndTextInput(Messages.get(CustomNoteWindow.class, "edit_title"),
							"",
							rec.title(),
							50,
							false,
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						@Override
						public void onSelect(boolean positive, String text) {
							if (positive && !text.isEmpty() && current()){
								rec.editText(text, rec.desc());
								if (parentWindow instanceof WndUseItem){
									WndUseItem newParent = new WndUseItem(((WndUseItem) parentWindow).owner, ((WndUseItem) parentWindow).item);
									GameScene.show(newParent);
									reopen(newParent);
								} else if (parentWindow instanceof WndInfoItem) {
									WndInfoItem newParent = ((WndInfoItem) parentWindow).refreshGroundItem();
									GameScene.show(newParent);
									reopen(newParent);
								} else {
									reopen(parentWindow);
								}
							}
						}
					}, "journal.notes.edit.title.text");
				}
			};
			title.agentMinControlId("journal.notes.edit.title");
			add(title);
			title.setRect(0, Math.min(height+2, PixelScene.uiCamera.height-50), width/2-1, 16);

			String editBodyText = rec.desc().isEmpty() ? Messages.get(CustomNoteWindow.class, "add_text") : Messages.get(CustomNoteWindow.class, "edit_text");
			RedButton body = new RedButton(editBodyText){
				@Override
				protected void onClick() {
					showEditor(new WndTextInput(editBodyText,
							"",
							rec.desc(),
							500,
							true,
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						@Override
						public void onSelect(boolean positive, String text) {
							if (positive && current()){
								rec.editText(rec.title(), text);
								reopen(parentWindow);
							}
						}
					}, "journal.notes.edit.body.text");
				}
			};
			body.agentMinControlId("journal.notes.edit.body");
			add(body);
			body.setRect(title.right()+2, title.top(), width/2-1, 16);

			RedButton delete = new RedButton( Messages.get(CustomNoteWindow.class, "delete") ){
				@Override
				protected void onClick() {
					prompt = new WndOptions(Icons.WARNING.get(),
							Messages.get(CustomNoteWindow.class, "delete"),
							Messages.get(CustomNoteWindow.class, "delete_warn"),
							Messages.get(CustomNoteWindow.class, "confirm"),
							Messages.get(CustomNoteWindow.class, "cancel")){
						{
							optionControlId(0, "journal.notes.delete.confirm");
							optionControlId(1, "journal.notes.delete.cancel");
						}
						@Override
						protected void onSelect(int index) {
							if (index == 0 && current() && Notes.remove(rec)){
								CustomNoteWindow.this.hide();
								if (parentWindow instanceof WndJournal || parentWindow == null){
									GameScene.show(new WndJournal());
								} else if (parentWindow instanceof WndUseItem){
									GameScene.show(new WndUseItem(((WndUseItem) parentWindow).owner, ((WndUseItem) parentWindow).item));
								} else if (parentWindow instanceof WndInfoItem) {
									GameScene.show(((WndInfoItem) parentWindow).refreshGroundItem());
								}
							}
						}
					};
					GameScene.show(prompt);
				}
			};
			delete.agentMinControlId("journal.notes.delete");
			add(delete);
			delete.setRect(0, title.bottom()+1, width, 16);

			resize(width, (int)delete.bottom());
		}

		@Override
		protected boolean useHighlighting() {
			return false;
		}
	}

	private void addNote(Window picker, Notes.CustomRecord note, String promptTitle, String promptText){
		addNote(picker, note, null, () -> true, promptTitle, promptText);
	}

	private void addNote(Window picker, Notes.CustomRecord note, Item boundItem, BooleanSupplier eligible,
						 String promptTitle, String promptText){
		Window bag = ownsBag(WndBag.INSTANCE) ? WndBag.INSTANCE : null;
		draft = new WndTextInput(promptTitle,
				promptText,
				"",
				50,
				false,
				Messages.get(CustomNoteWindow.class, "confirm"),
				Messages.get(CustomNoteWindow.class, "cancel")){
			@Override
			public void onSelect(boolean positive, String text) {
				if (positive && !text.isEmpty() && eligible.getAsBoolean()
						&& Notes.getRecords(Notes.CustomRecord.class).size() < Notes.customRecordLimit()
						&& Notes.add(note)){
					note.editText(text, "");
					if (boundItem != null) boundItem.customNoteID = note.ID();
					if (picker != null) picker.hide();
					if (bag != null) bag.hide();
					if (typePicker != null) typePicker.onBackPressed();
					hide();
					WndJournal wnd = new WndJournal();
					GameScene.show(wnd);
					wnd.showCustomNote(note);
				}
			}
		};
		draft.agentMinCliExpose("journal.notes.create.title", "cancel");
		GameScene.show(draft);
	}

}
