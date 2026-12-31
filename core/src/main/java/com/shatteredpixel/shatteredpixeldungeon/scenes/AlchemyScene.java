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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.badlogic.gdx.utils.JsonValue;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Reason;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerGenerationRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.towers.TowerLevel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RadialMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Toolbar;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndEnergizeItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.input.ControllerHandler;
import com.watabou.input.GameAction;
import com.watabou.input.KeyBindings;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;
import com.watabou.utils.RectF;

import java.io.IOException;
import java.util.ArrayList;

public class AlchemyScene extends PixelScene {

	private static final InputButton[] inputs = new InputButton[3];
	private static final CombineButton[] combines = new CombineButton[4];
	private static final OutputSlot[] outputs = new OutputSlot[combines.length];

	private IconButton cancel;
	private IconButton repeat;
	private static ArrayList<Item> lastIngredients = new ArrayList<>();
	private static Recipe lastRecipe = null;

	private Emitter smokeEmitter;
	private Emitter bubbleEmitter;
	private Emitter sparkEmitter;
	
	private Emitter lowerBubbles;
	private SkinnedBlock water;

	private Image energyIcon;
	private RenderedTextBlock energyLeft;
	private IconButton energyAdd;
	private StyledButton btnGuide;
	private ExitButton btnExit;
	private IconTitle title;
	private RenderedTextBlock desc;
	private NinePatch inputBG;
	private NinePatch guideBG;
	private RectF layoutInsets;
	private boolean energyAddBlinking = false;

	private static boolean splitAlchGuide = false;
	private WndJournal.AlchemyTab alchGuide = null;
	private GuideWindow guideWindow;
	private static float centerW;

	private static final int BTN_SIZE	= 28;
	private long agentMinRevision;

	/** A read-only boundary: never wakes the scheduler or recalculates recipes. */
	public boolean agentMinCliReady() {
		return Game.scene() == this && !Game.switchingScene() && GameScene.agentMinActorIdle()
				&& hero != null && hero.isAlive() && hero.ready && hero.curAction == null && Dungeon.level != null;
	}

	public Button[] agentMinCliOptionButtons() {
		return new Button[]{inputs[0] == null ? null : inputs[0].slot,
				inputs[1] == null ? null : inputs[1].slot, inputs[2] == null ? null : inputs[2].slot,
				combines[0] == null ? null : combines[0].button,
				combines[1] == null ? null : combines[1].button,
				combines[2] == null ? null : combines[2].button, cancel, repeat, energyAdd, btnExit, btnGuide,
				combines[3] == null ? null : combines[3].button};
	}

	public WndJournal.AlchemyTab agentMinCliGuide(Window window) {
		if (window == null) return alchGuide;
		return window == guideWindow && window.parent == this ? guideWindow.tab : null;
	}

	public boolean agentMinCliOwnsGuideInfo(Window window) {
		return alchGuide != null && alchGuide.agentMinCliOwns(window)
				|| guideWindow != null && guideWindow.parent == this && guideWindow.tab.agentMinCliOwns(window);
	}

	public boolean agentMinCliOptionEnabled(Button button) {
		for (int i = 0; i < combines.length; i++) {
			if (combines[i] != null && button == combines[i].button) {
				return outputs[i].preview != null && combines[i].agentMinCost <= Dungeon.energy
						+ (toolkit == null ? 0 : toolkit.availableEnergy());
			}
		}
		return true;
	}

	public void agentMinCliBack() {
		onBackPressed();
	}

	/** Publishes the UI's cached preview, not Recipe.findRecipes/sampleOutput. */
	public JsonValue agentMinCliSnapshot() {
		JsonValue json = new JsonValue(JsonValue.ValueType.object);
		json.addChild("revision", new JsonValue(agentMinRevision));
		json.addChild("energy", new JsonValue(Dungeon.energy));
		json.addChild("toolkitEnergy", new JsonValue(toolkit == null ? 0 : toolkit.availableEnergy()));
		JsonValue materials = new JsonValue(JsonValue.ValueType.array);
		JsonValue recipes = new JsonValue(JsonValue.ValueType.array);
		for (int i = 0; i < inputs.length; i++) {
			if (inputs[i] != null && inputs[i].item != null) {
				materials.addChild(agentMinItem(i, inputs[i].item));
			}
		}
		for (int i = 0; i < outputs.length; i++) {
			if (outputs[i] != null && outputs[i].isVisible() && outputs[i].preview != null) {
				JsonValue row = agentMinItem(i, outputs[i].preview);
				row.addChild("cost", new JsonValue(combines[i].agentMinCost));
				row.addChild("enabled", new JsonValue(combines[i].button.isActive()
						&& agentMinCliOptionEnabled(combines[i].button)));
				recipes.addChild(row);
			}
		}
		json.addChild("inputs", materials);
		json.addChild("recipes", recipes);
		return json;
	}

	private static JsonValue agentMinItem(int slot, Item item) {
		JsonValue row = new JsonValue(JsonValue.ValueType.object);
		row.addChild("slot", new JsonValue(slot));
		row.addChild("name", new JsonValue(item.name()));
		row.addChild("quantity", new JsonValue(item.quantity()));
		return row;
	}

	{
		inGameScene = true;
	}
	
	@Override
	public void create() {
		super.create();
		RectF insets = getCommonInsets();
		layoutInsets = insets;
		float safeWidth = Camera.main.width - insets.left - insets.right;
		float safeHeight = Camera.main.height - insets.top - insets.bottom;
		
		water = new SkinnedBlock(
				Camera.main.width, Camera.main.height,
				Dungeon.level.waterTex() ){
			
			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}
			
			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		add(water);
		
		Image im = new Image(TextureCache.createGradient(0x66000000, 0x88000000, 0xAA000000, 0xCC000000, 0xFF000000));
		im.angle = 90;
		im.x = Camera.main.width;
		im.scale.x = Camera.main.height/5f;
		im.scale.y = Camera.main.width;
		add(im);

		btnExit = new ExitButton(){
			@Override
			protected void onClick() {
				Game.switchScene(GameScene.class);
			}
		};
		btnExit.setPos( Camera.main.width - insets.right - btnExit.width(), insets.top );
		btnExit.agentMinControlId("selection.alchemy.back");
		add( btnExit );

		bubbleEmitter = new Emitter();
		add(bubbleEmitter);

		lowerBubbles = new Emitter();
		add(lowerBubbles);
		
		title = new IconTitle(Icons.ALCHEMY.get(), Messages.get(this, "title") );
		title.setSize(200, 0);
		title.setPos(
				insets.left + (safeWidth - title.reqWidth()) / 2f,
				insets.top + (20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		int w = Math.min(50 + (int)safeWidth/2, 150);
		int left = (int)(insets.left + (safeWidth - w)/2);

		centerW = left + w/2f;

		int pos = (int)(insets.top + (safeHeight - 120)/2);

		if (splitAlchGuide &&
				safeWidth >= 300 &&
				safeHeight >= PixelScene.MIN_HEIGHT_FULL){
			w = Math.min(150, (int)safeWidth/2);
			left = (int)(insets.left + safeWidth/2 - w);
			centerW = left + w/2f;

			guideBG = Chrome.get(Chrome.Type.TOAST);
			guideBG.size(126 + guideBG.marginHor(), Math.min(safeHeight - 18, 191 + guideBG.marginVer()));
			guideBG.y = Math.max(insets.top + 17, insets.top + (safeHeight - guideBG.height())/2f);
			guideBG.x = Camera.main.width - insets.right - (left - insets.left) - guideBG.width();
			add(guideBG);

			alchGuide = new WndJournal.AlchemyTab();
			add(alchGuide);
			alchGuide.setRect(guideBG.x + guideBG.marginLeft(),
					guideBG.y + guideBG.marginTop(),
					guideBG.width() - guideBG.marginHor(),
					guideBG.height() - guideBG.marginVer());

		} else {
			splitAlchGuide = false;
		}
		
		desc = PixelScene.renderTextBlock(6);
		desc.maxWidth(w);
		desc.text( Messages.get(AlchemyScene.class, "text") );
		desc.setPos(left + (w - desc.width())/2, pos);
		add(desc);
		
		pos += desc.height() + 6;

		inputBG = Chrome.get(Chrome.Type.TOAST_TR);
		inputBG.x = left + 6;
		inputBG.y = pos;
		inputBG.size(BTN_SIZE+8, 3*BTN_SIZE + 4 + 8);
		add(inputBG);

		pos += 4;

		synchronized (inputs) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] == null) {
					inputs[i] = new InputButton();
				} else {
					//in case the scene was reset without calling destroy() for some reason
					Item item = inputs[i].item();
					inputs[i] = new InputButton();
					if (item != null){
						inputs[i].item(item);
					}
				}
				inputs[i].setRect(left + 10, pos, BTN_SIZE, BTN_SIZE);
				inputs[i].slot.agentMinControlId("selection.alchemy.input." + i);
				add(inputs[i]);
				pos += BTN_SIZE + 2;
			}
		}

		Button invSelector = new Button(){
			@Override
			protected void onClick() {
						if (hero != null) {
							ArrayList<Bag> bags = hero.belongings.getBags();

							String[] names = new String[bags.size()];
							Image[] images = new Image[bags.size()];
							for (int i = 0; i < bags.size(); i++){
								names[i] = Messages.titleCase(bags.get(i).name());
								images[i] = new ItemSprite(bags.get(i));
							}
							String info = "";
							if (ControllerHandler.controllerActive){
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.LEFT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "container_select") + "\n";
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, true)) + ": " + Messages.get(Toolbar.class, "container_cancel");
							} else {
								info += Messages.get(WndKeyBindings.class, SPDAction.LEFT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "container_select") + "\n";
								info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, false)) + ": " + Messages.get(Toolbar.class, "container_cancel");
							}

							Game.scene().addToFront(new RadialMenu(Messages.get(Toolbar.class, "container_prompt"), info, names, images){
								@Override
								public void onSelect(int idx, boolean alt) {
									super.onSelect(idx, alt);
									Bag bag = bags.get(idx);
									ArrayList<Item> items = (ArrayList<Item>) bag.items.clone();

									for(Item i : bag.items){
										if (hero.belongings.lostInventory() && !i.keptThroughLostInventory()) items.remove(i);
										if (!Recipe.usableInRecipe(i)) items.remove(i);
									}

									if (items.size() == 0){
										ShatteredPixelDungeon.scene().addToFront(new WndMessage(Messages.get(AlchemyScene.class, "no_items")));
										return;
									}

									String[] itemNames = new String[items.size()];
									Image[] itemIcons = new Image[items.size()];
									for (int i = 0; i < items.size(); i++){
										itemNames[i] = Messages.titleCase(items.get(i).name());
										itemIcons[i] = new ItemSprite(items.get(i));
									}

									String info = "";
									if (ControllerHandler.controllerActive){
										info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.LEFT_CLICK, true)) + ": " + Messages.get(Toolbar.class, "item_select") + "\n";
										info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, true)) + ": " + Messages.get(Toolbar.class, "item_cancel");
									} else {
										info += Messages.get(WndKeyBindings.class, SPDAction.LEFT_CLICK.name()) + ": " + Messages.get(Toolbar.class, "item_select") + "\n";
										info += KeyBindings.getKeyName(KeyBindings.getFirstKeyForAction(GameAction.BACK, false)) + ": " + Messages.get(Toolbar.class, "item_cancel");
									}

									Game.scene().addToFront(new RadialMenu(Messages.get(Toolbar.class, "item_prompt"), info, itemNames, itemIcons){
										@Override
										public void onSelect(int idx, boolean alt) {
											super.onSelect(idx, alt);
											Item item = items.get(idx);
											synchronized (inputs) {
												if (item != null && inputs[0] != null) {
													for (int i = 0; i < inputs.length; i++) {
														if (inputs[i].item() == null) {
										inputs[i].item(detachIngredient(item, hero.belongings.backpack));
															break;
														}
													}
													updateState();
												}
											}

										}
									});
								}
							});
						}
			}

			@Override
			public GameAction keyAction() {
				return SPDAction.INVENTORY_SELECTOR;
			}
		};
		add(invSelector);

		cancel = new IconButton(Icons.CLOSE.get()){
			@Override
			protected void onClick() {
				super.onClick();
				clearSlots();
				updateState();
			}

			@Override
			public GameAction keyAction() {
				return SPDAction.BACK;
			}

			@Override
			protected String hoverText() {
				return Messages.get(AlchemyScene.class, "cancel");
			}
		};
		cancel.setRect(left + 8, pos + 2, 16, 16);
		cancel.enable(false);
		cancel.agentMinControlId("selection.alchemy.clear");
		add(cancel);

		repeat = new IconButton(Icons.REPEAT.get()){
			@Override
			protected void onClick() {
				super.onClick();
				if (lastRecipe != null){
					populate(lastIngredients, hero.belongings);
				}
			}

			@Override
			public GameAction keyAction() {
				return SPDAction.TAG_RESUME;
			}

			@Override
			protected String hoverText() {
				return Messages.get(AlchemyScene.class, "repeat");
			}
		};
		repeat.setRect(left + 24, pos + 2, 16, 16);
		repeat.enable(false);
		repeat.agentMinControlId("selection.alchemy.repeat");
		add(repeat);

		lastIngredients.clear();
		lastRecipe = null;

		for (int i = 0; i < combines.length; i++){
			combines[i] = new CombineButton(i);
			combines[i].button.agentMinControlId("selection.alchemy.craft." + i);
			combines[i].enable(false);

			outputs[i] = new OutputSlot();
			outputs[i].item(null);

			if (i == 0){
				//first ones are always visible
				combines[i].setRect(left + (w-30)/2f, inputs[1].top()+5, 30, inputs[1].height()-10);
				outputs[i].setRect(left + w - BTN_SIZE - 10, inputs[1].top(), BTN_SIZE, BTN_SIZE);
			} else {
				combines[i].visible = false;
				outputs[i].visible = false;
			}

			add(combines[i]);
			add(outputs[i]);
		}

		smokeEmitter = new Emitter();
		smokeEmitter.pos(outputs[0].left() + (BTN_SIZE-16)/2f, outputs[0].top() + (BTN_SIZE-16)/2f, 16, 16);
		smokeEmitter.autoKill = false;
		add(smokeEmitter);
		
		pos += 10;

		if (safeHeight >= 280){
			//last elements get centered even with a split alch guide UI, as long as there's enough height
			centerW = insets.left + safeWidth/2f;
		}

		bubbleEmitter.pos(0,
				0,
				2*centerW,
				Camera.main.height);
		bubbleEmitter.autoKill = false;

		lowerBubbles.pos(0,
				pos,
				2*centerW,
				Math.max(0, Camera.main.height-pos));
		lowerBubbles.pour(Speck.factory( Speck.BUBBLE ), 0.1f );

		String energyText = Messages.get(AlchemyScene.class, "energy") + " " + Dungeon.energy;
		if (toolkit != null){
			energyText += "+" + toolkit.availableEnergy();
		}

		energyLeft = PixelScene.renderTextBlock(energyText, 9);
		energyLeft.setPos(
				centerW - energyLeft.width()/2,
				energyRowTop(Camera.main.height, insets.bottom, energyLeft.height(), 16)
		);
		energyLeft.hardlight(0x44CCFF);
		add(energyLeft);

		energyIcon = new ItemSprite( toolkit != null ? ItemSpriteSheet.ARTIFACT_TOOLKIT : ItemSpriteSheet.ENERGY);
		energyIcon.x = energyLeft.left() - energyIcon.width();
		energyIcon.y = energyLeft.top() - (energyIcon.height() - energyLeft.height())/2;
		align(energyIcon);
		add(energyIcon);

		energyAdd = new IconButton(Icons.get(Icons.PLUS)){

			private float time = 0;

			@Override
			public void update() {
				super.update();
				if (energyAddBlinking){
					icon.brightness( 0.5f + (float)Math.abs(Math.cos( StatusPane.FLASH_RATE * (time += Game.elapsed) )));
				} else {
					if (time > 0){
						icon.resetColor();
					}
					time = 0;
				}
			}

			@Override
			protected void onClick() {
				if(hero!=null && hero.heroClass== HeroClass.FRIAR){
                    Reason r = hero.buff(Reason.class);
                    if(r!=null && r.reason>5){
                        ShatteredPixelDungeon.scene().addToFront(new WndOptions(new ItemSprite(ItemSpriteSheet.ENERGY),
                                Messages.titleCase(Messages.get(Reason.class, "energize_name")),
                                Messages.get(Reason.class, "energize_desc",r.reason),
                                Messages.get(Reason.class, "energize_item"),
                                Messages.get(Reason.class, "energize_1")){
                            @Override
                            protected void onSelect(int index) {
                                super.onSelect(index);

                                if (index == 0){
                                    WndEnergizeItem.openItemSelector();
                                } else if (index == 1){
                                    Dungeon.energy += 1;
                                    Reason.loseReason(hero,5);
                                    ((AlchemyScene) ShatteredPixelDungeon.scene()).createEnergy();
                                }
                            }
                            @Override
                            protected boolean hasIcon(int index) {
                                return true;
                            }
                            @Override
                            protected Image getIcon(int index) {
                                return new ItemSprite(ItemSpriteSheet.ENERGY);
                            }
                        });
                    }else{
                        WndEnergizeItem.openItemSelector();
                    }
                }else{
                    WndEnergizeItem.openItemSelector();
                }
			}

			@Override
			public GameAction keyAction() {
				return SPDAction.TAG_ACTION;
			}

			@Override
			protected String hoverText() {
				return Messages.get(AlchemyScene.class, "energize");
			}
		};
		energyAdd.setRect(energyLeft.right(), energyLeft.top() - (16 - energyLeft.height())/2, 16, 16);
		align(energyAdd);
		energyAdd.agentMinControlId("selection.alchemy.energize");
		add(energyAdd);

		sparkEmitter = new Emitter();
		sparkEmitter.pos(energyLeft.left(), energyLeft.top(), energyLeft.width(), energyLeft.height());
		sparkEmitter.autoKill = false;
		add(sparkEmitter);

		btnGuide = new StyledButton( Chrome.Type.TOAST_TR, Messages.get(AlchemyScene.class,"guide")){
			@Override
			protected void onClick() {
				super.onClick();
				RectF insets = getCommonInsets();
				if (Camera.main.width - insets.left - insets.right >= 300
						&& Camera.main.height - insets.top - insets.bottom >= PixelScene.MIN_HEIGHT_FULL){
					splitAlchGuide = !splitAlchGuide;
					ShatteredPixelDungeon.seamlessResetScene();
				} else {
					clearSlots();
					updateState();
					guideWindow = new GuideWindow();
					AlchemyScene.this.addToFront(guideWindow);
				}
			}

			@Override
			public GameAction keyAction() {
				return SPDAction.JOURNAL;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Document.ALCHEMY_GUIDE.title());
			}
		};
		btnGuide.agentMinControlId("selection.alchemy.guide");
		btnGuide.icon(new ItemSprite(ItemSpriteSheet.ALCH_PAGE));
		btnGuide.setSize(btnGuide.reqWidth()+4, 18);
		btnGuide.setPos(centerW - btnGuide.width()/2f, energyAdd.top()- btnGuide.height()-2);
		align(btnGuide);
		add(btnGuide);
		onSafeInsetsChanged();

		TrinketCatalyst cata = TrinketCatalyst.pendingChoice(hero);
		if (cata != null){
			addToFront(new TrinketCatalyst.WndTrinket(cata));
		}

		fadeIn();
		
		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
	}
	
	@Override
	public void update() {
		super.update();
		water.offset( 0, -5 * Game.elapsed );
	}

	static float energyRowTop(float screenHeight, float bottomInset,
			float textHeight, float buttonHeight) {
		return screenHeight - bottomInset - 8 - Math.max(textHeight, buttonHeight);
	}

	static float safeCenterShift(float oldLeading, float oldTrailing,
			float newLeading, float newTrailing) {
		return (newLeading - newTrailing - oldLeading + oldTrailing)/2f;
	}

	static float energyRowLeft(float center, float safeLeft, float safeRight,
			float iconWidth, float textWidth, float buttonWidth) {
		float rowWidth = iconWidth + textWidth + buttonWidth;
		return Math.max(safeLeft, Math.min(center - textWidth/2f - iconWidth,
				safeRight - rowWidth));
	}

	/** Called on the render thread when Android system bars change without resizing the surface. */
	@Override
	public void onSafeInsetsChanged() {
		super.onSafeInsetsChanged();
		if (energyLeft == null || energyIcon == null || energyAdd == null) return;

		RectF insets = getCommonInsets();
		float safeWidth = Camera.main.width - insets.left - insets.right;
		if (layoutInsets != null) {
			float dx = safeCenterShift(layoutInsets.left, layoutInsets.right,
					insets.left, insets.right);
			float dy = safeCenterShift(layoutInsets.top, layoutInsets.bottom,
					insets.top, insets.bottom);
			if (dx != 0 || dy != 0) {
				centerW += dx;
				if (desc != null) desc.setPos(desc.left() + dx, desc.top() + dy);
				if (inputBG != null) {
					inputBG.x += dx;
					inputBG.y += dy;
				}
				for (int i = 0; i < inputs.length; i++) {
					if (inputs[i] != null) inputs[i].setPos(inputs[i].left() + dx, inputs[i].top() + dy);
				}
				for (int i = 0; i < combines.length; i++) {
					if (combines[i] != null) combines[i].setPos(combines[i].left() + dx, combines[i].top() + dy);
					if (outputs[i] != null) outputs[i].setPos(outputs[i].left() + dx, outputs[i].top() + dy);
				}
				if (cancel != null) cancel.setPos(cancel.left() + dx, cancel.top() + dy);
				if (repeat != null) repeat.setPos(repeat.left() + dx, repeat.top() + dy);
				if (smokeEmitter != null && outputs[0] != null) {
					smokeEmitter.pos(outputs[0].left() + (BTN_SIZE-16)/2f,
							outputs[0].top() + (BTN_SIZE-16)/2f, 16, 16);
				}
				if (guideBG != null) {
					guideBG.x += dx;
					guideBG.y += dy;
					if (alchGuide != null) {
						alchGuide.moveKeepingScroll(guideBG.x + guideBG.marginLeft(),
								guideBG.y + guideBG.marginTop());
					}
				}
			}
		}
		layoutInsets = insets;
		if (btnExit != null) {
			btnExit.setPos(Camera.main.width - insets.right - btnExit.width(), insets.top);
		}
		if (title != null) {
			title.setPos(insets.left + (safeWidth - title.reqWidth())/2f,
					insets.top + (20 - title.height())/2f);
			align(title);
		}

		float rowHeight = Math.max(energyLeft.height(), Math.max(energyIcon.height(), energyAdd.height()));
		float rowTop = energyRowTop(Camera.main.height, insets.bottom, rowHeight, rowHeight);
		float rowLeft = energyRowLeft(centerW, insets.left,
				Camera.main.width - insets.right, energyIcon.width(),
				energyLeft.width(), energyAdd.width());
		energyIcon.x = rowLeft;
		energyIcon.y = rowTop + (rowHeight - energyIcon.height())/2f;
		align(energyIcon);
		energyLeft.setPos(rowLeft + energyIcon.width(),
				rowTop + (rowHeight - energyLeft.height())/2f);
		energyAdd.setRect(energyLeft.right(),
				rowTop + (rowHeight - energyAdd.height())/2f,
				energyAdd.width(), energyAdd.height());
		align(energyAdd);
		if (btnGuide != null) {
			btnGuide.setPos(Math.max(insets.left, Math.min(centerW - btnGuide.width()/2f,
					Camera.main.width - insets.right - btnGuide.width())),
					rowTop - btnGuide.height() - 2);
			align(btnGuide);
		}
		if (sparkEmitter != null) {
			sparkEmitter.pos(energyLeft.left(), energyLeft.top(),
					energyLeft.width(), energyLeft.height());
		}
	}
	
	@Override
	protected void onBackPressed() {
		Game.switchScene(GameScene.class);
	}
	
	protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

		@Override
		public String textPrompt() {
			return Messages.get(AlchemyScene.class, "select");
		}

		@Override
		public boolean itemSelectable(Item item) {
			return Recipe.usableInRecipe(item);
		}

		@Override
		public void onSelect( Item item ) {
			synchronized (inputs) {
				if (item != null && inputs[0] != null) {
					for (int i = 0; i < inputs.length; i++) {
						if (inputs[i].item() == null) {
							inputs[i].item(detachIngredient(item, hero.belongings.backpack));
							break;
						}
					}
					updateState();
				}
			}
		}
	};

	private static boolean shouldDetachWholeStack(Item item) {
		return item instanceof LiquidMetal
				|| item instanceof MissileWeapon
				|| item instanceof ScrollOfMetamorphosis
				|| Recipe.weaponRecipeRequiresWholeStack(item.getClass());
	}

	static Item detachIngredient(Item item, Bag container) {
		if (item instanceof CorpseDust) {
			return ((CorpseDust) item).detachForAlchemy(container);
		}
		if (shouldDetachWholeStack(item)) {
			return item.detachAll(container);
		}
		return item.detach(container);
	}
	
	private<T extends Item> ArrayList<T> filterInput(Class<? extends T> itemClass){
		ArrayList<T> filtered = new ArrayList<>();
		for (int i = 0; i < inputs.length; i++){
			Item item = inputs[i].item();
			if (item != null && itemClass.isInstance(item)){
				filtered.add((T)item);
			}
		}
		return filtered;
	}
	
	private void updateState(){
		agentMinRevision++;

		repeat.enable(false);

		ArrayList<Item> ingredients = filterInput(Item.class);
		ArrayList<Recipe> recipes = Recipe.findRecipes(ingredients);

		int visibleCount = Math.min(recipes.size(), outputs.length);
		//disables / hides unneeded buttons
		for (int i = visibleCount; i < combines.length; i++){
			combines[i].enable(false);
			outputs[i].item(null);

			if (i != 0){
				combines[i].visible = false;
				outputs[i].visible = false;
			}
		}

		cancel.enable(!ingredients.isEmpty());

		if (recipes.isEmpty()){
			combines[0].setPos(combines[0].left(), inputs[1].top()+5);
			outputs[0].setPos(outputs[0].left(), inputs[1].top());
			energyAddBlinking = false;
			return;
		}

		//positions active buttons
		float gap = visibleCount >= 4 ? 0 : visibleCount == 2 ? 6 : 2;

		float height = inputs[2].bottom() - inputs[0].top();
		height -= visibleCount*BTN_SIZE + (visibleCount-1)*gap;
		float top = inputs[0].top() + height/2;

		//positions and enables active buttons
		boolean promptToAddEnergy = false;
		for (int i = 0; i < visibleCount; i++){

			Recipe recipe = recipes.get(i);

			int cost = adjustedAlchemyCost(Talent.alchemyEnergyCost(hero, recipe.cost(ingredients)));
            /*
			if (toolkit != null){
				cost = Math.max(0, cost - toolkit.availableEnergy());
			}

             */

			outputs[i].visible = true;
			outputs[i].setRect(outputs[0].left(), top, BTN_SIZE, BTN_SIZE);
			outputs[i].item(recipe.sampleOutput(ingredients));
			top += BTN_SIZE+gap;


			int availableEnergy = Dungeon.energy;
            if(toolkit!=null)availableEnergy += toolkit.availableEnergy();


			combines[i].visible = true;
			combines[i].setRect(combines[0].left(), outputs[i].top()+5, 30, 20);
			combines[i].enable(cost <= availableEnergy, cost);

			if (cost > availableEnergy && recipe instanceof TrinketCatalyst.Recipe){
				promptToAddEnergy = true;
			}

		}

		energyAddBlinking = promptToAddEnergy;

		if (alchGuide != null){
			alchGuide.updateList();
		}

	}
	
	private void combine( int slot ){
		
		ArrayList<Item> ingredients = filterInput(Item.class);
		if (ingredients.isEmpty()) return;

		lastIngredients.clear();
		for (Item i : ingredients){
			lastIngredients.add(i.duplicate());
		}

		ArrayList<Recipe> recipes = Recipe.findRecipes(ingredients);
		if (recipes.size() <= slot) return;

		Recipe recipe = recipes.get(slot);
		
		Item result = null;
		
		if (recipe != null){
			int cost = adjustedAlchemyCost(Talent.alchemyEnergyCost(hero, recipe.cost(ingredients)));
			int alchemyCost = cost;
			if (toolkit != null){
				cost = toolkit.consumeEnergy(cost);
			}
			Catalog.countUses(EnergyCrystal.class, cost);
			Dungeon.energy -= cost;
			if (alchemyCost > 0){
				Talent.onAlchemyEnergyConsumed(hero);
			}

			String energyText = Messages.get(AlchemyScene.class, "energy") + " " + Dungeon.energy;
			if (toolkit != null){
				energyText += "+" + toolkit.availableEnergy();
			}
			energyLeft.text(energyText);
			onSafeInsetsChanged();
			
			result = recipe.brew(ingredients);
		}
		
		if (result != null){

			craftItem(ingredients, result);

		}

		// Weapon recipes can depend on input level and enchantment, while
		// Item.isSimilar only guarantees the same item class.
		boolean foundItems = !(recipe instanceof Recipe.WeaponRecipe);
		for (Item i : lastIngredients){
			if (!foundItems) break;
			Item found = hero.belongings.getSimilar(i);
			if (found == null){ //atm no quantity check as items are always loaded individually
				//currently found can be true if we need, say, 3x of an item but only have 2x of it
				foundItems = false;
			}
		}

		lastRecipe = recipe;
		repeat.enable(foundItems);

		cancel.enable(false);
		synchronized (inputs) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] != null && inputs[i].item() != null) {
					cancel.enable(true);
					break;
				}
			}
		}

		if (alchGuide != null){
			alchGuide.updateList();
		}
	}

	private int adjustedAlchemyCost(int baseCost) {
		if (Dungeon.level instanceof TowerLevel) {
			return TowerGenerationRules.alchemyCost(baseCost, Dungeon.level.feeling);
		}
		return baseCost;
	}

	public void craftItem( ArrayList<Item> ingredients, Item result ){
		bubbleEmitter.start(Speck.factory( Speck.BUBBLE ), 0.01f, 100 );
		smokeEmitter.burst(Speck.factory( Speck.WOOL ), 10 );
		Sample.INSTANCE.play( Assets.Sounds.PUFF );

		int resultQuantity = result.quantity();
		if (!result.collect()){
			Dungeon.level.drop(result, hero.pos);
		}


		Statistics.itemsCrafted++;
		Badges.validateItemsCrafted();

		saveNeeded = false;

		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}

		synchronized (inputs) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] != null && inputs[i].item() != null) {
					Item item = inputs[i].item();
					if (item.quantity() <= 0) {
						inputs[i].item(null);
					} else if (returnsRemainderAfterCraft(item.getClass())) {
						if (!item.collect()) {
							Dungeon.level.drop(item, hero.pos);
						}
						inputs[i].item(null);
					} else {
						inputs[i].slot.updateText();
					}
				}
			}
		}

		updateState();
		//we reset the quantity in case the result was merged into another stack in the backpack
		result.quantity(resultQuantity);
		if (shouldShowCraftedResult(Recipe.findRecipes(filterInput(Item.class)).size())) {
			outputs[0].item(result);
		}
		if(hero!=null && hero.pointsNegative(Talent.ALCHEMY_ACCIDENT)> Random.Int(10)){
			final int accidentPos = hero.pos;
			Game.switchScene(GameScene.class, new Game.SceneChangeCallback() {
				@Override
				public void beforeCreate() {
					//The explosion must wait until GameScene has rebuilt its visuals.
				}

				@Override
				public void afterCreate() {
					if (Dungeon.hero != null && Dungeon.hero.isAlive()
							&& Dungeon.level != null
							&& accidentPos >= 0 && accidentPos < Dungeon.level.length()) {
						new Bomb.ConjuredBomb().explode(accidentPos);
					}
				}
			});
		}
	}

	static boolean shouldShowCraftedResult(int remainingRecipeCount) {
		return remainingRecipeCount == 0;
	}

	static boolean returnsRemainderAfterCraft(Class<? extends Item> itemClass) {
		return ScrollOfMetamorphosis.class.isAssignableFrom(itemClass);
	}
	
	public void populate(ArrayList<Item> toFind, Belongings inventory){
		clearSlots();
		ArrayList<Item> selected = detachRecipeIngredients(toFind, inventory, inputs.length);
		for (int i = 0; i < selected.size(); i++) {
			inputs[i].item(selected.get(i));
		}
		updateState();
	}

	static ArrayList<Item> detachRecipeIngredients(ArrayList<Item> toFind,
			Belongings inventory, int capacity) {
		ArrayList<Item> selected = new ArrayList<>();
		for (Item finding : toFind){
			if (selected.size() >= capacity) break;
			int needed = finding.quantity();
			ArrayList<Item> found = Recipe.ingredientCandidates(finding, inventory);
			if (finding instanceof PotionOfStamina) {
				Item combined = detachStackedQuantity(needed, found, inventory.backpack);
				if (combined != null && selected.size() < capacity) {
					selected.add(combined);
				}
				continue;
			}
			while (!found.isEmpty() && needed > 0 && selected.size() < capacity){
				Item detached;
				detached = detachQuickRecipeIngredient(finding, found.get(0),
						inventory.backpack);
				if (detached == null || selected.size() >= capacity) break;
				selected.add(detached);
				needed -= detached.quantity();
				if (detached == found.get(0)) {
					found.remove(0);
				}
			}
		}
		return selected;
	}

	static Item detachQuickRecipeIngredient(Item finding, Item source, Bag container) {
		return detachIngredient(source, container);
	}

	static Item detachStackedQuantity(int needed, ArrayList<Item> found, Bag container) {
		Item combined = null;
		while (found != null && !found.isEmpty() && needed > 0) {
			Item stack = found.remove(0);
			int take = Math.min(needed, stack.quantity());
			Item detached = take < stack.quantity()
					? stack.split(take) : stack.detachAll(container);
			if (detached == null) continue;
			if (combined == null) combined = detached;
			else combined.merge(detached);
			needed -= take;
		}
		return combined;
	}

	private boolean saveNeeded = false;

	@Override
	public void onPause() {
		if (saveNeeded) {
			saveNeeded = false;
			clearSlots();
			updateState();
			try {
				Dungeon.saveAll();
				Badges.saveGlobal();
				Journal.saveGlobal();
			} catch (IOException e) {
				ShatteredPixelDungeon.reportException(e);
			}
		}
	}

	@Override
	public void destroy() {
		synchronized ( inputs ) {
			clearSlots();
			for (int i = 0; i < inputs.length; i++) {
				inputs[i] = null;
			}
		}

		saveNeeded = false;
		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			ShatteredPixelDungeon.reportException(e);
		}
		super.destroy();
	}
	
	public void clearSlots(){
		synchronized ( inputs ) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] != null && inputs[i].item() != null) {
					Item item = inputs[i].item();
					if (!item.collect()) {
						Dungeon.level.drop(item, hero.pos);
					}
					inputs[i].item(null);
				}
			}
		}
		cancel.enable(false);
		repeat.enable(lastRecipe != null);
		if (alchGuide != null){
			alchGuide.updateList();
		}
	}

	public void createEnergy(){
		String energyText = Messages.get(AlchemyScene.class, "energy") + " " + Dungeon.energy;
		if (toolkit != null){
			energyText += "+" + toolkit.availableEnergy();
		}
		energyLeft.text(energyText);
		onSafeInsetsChanged();

		bubbleEmitter.start(Speck.factory( Speck.BUBBLE ), 0.01f, 100 );
		sparkEmitter.burst(SparkParticle.FACTORY, 20);
		Sample.INSTANCE.play( Assets.Sounds.LIGHTNING );

		//queue a save here, as items may be in the input windows and we don't want to clear them
		// but if the game becomes paused we do this to prevent exploits
		saveNeeded = true;
		updateState();
	}

	public void showIdentify(Item item){
		if (item.isIdentified()) return;

		NinePatch BG = Chrome.get(Chrome.Type.TOAST);

		IconTitle oldName = new IconTitle(item){
			@Override
			public synchronized void update() {
				super.update();
				alpha(this.alpha()-Game.elapsed);
				if (this.alpha() <= 0){
					killAndErase();
				}
			}
		};
		item.identify();
		IconTitle newName = new IconTitle(item){

			boolean fading;

			@Override
			public synchronized void update() {
				super.update();
				if (!fading) {
					alpha(this.alpha() + Game.elapsed);
					if (this.alpha() >= 1) {
						fading = true;
					}
				} else {
					alpha(this.alpha() - Game.elapsed);
					BG.alpha(this.alpha());
					if (this.alpha() <= 0){
						killAndErase();
						BG.killAndErase();
					}
				}
			}
		};
		newName.alpha(-0.5f);

		oldName.setSize(200, oldName.height());
		newName.setSize(200, newName.height());

		int w = (int)Math.ceil(Math.max(oldName.reqWidth(), newName.reqWidth())+5);

		oldName.setSize(w, oldName.height());
		oldName.setPos(
				centerW - oldName.width()/2,
				energyAdd.top()
		);
		align(oldName);

		newName.setSize(w, oldName.height());
		newName.setPos(
				centerW - newName.width()/2,
				energyAdd.top()
		);
		align(newName);

		BG.x = oldName.left()-2;
		BG.y = oldName.top()-2;
		BG.size(oldName.width()+4, oldName.height()+4);

		add(BG);
		add(oldName);
		add(newName);

	}
	
	private class GuideWindow extends Window {
		private final WndJournal.AlchemyTab tab = new WndJournal.AlchemyTab();

		GuideWindow() {
			int w = landscape() ? WndJournal.WIDTH_L : WndJournal.WIDTH_P;
			int h = landscape() ? WndJournal.HEIGHT_L + 8 : WndJournal.HEIGHT_P + 10;
			resize(w, h);
			add(tab);
			tab.setRect(0, 0, w, h);
		}
	}

	private class InputButton extends Component {
		
		protected NinePatch bg;
		protected ItemSlot slot;
		
		private Item item = null;
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get( Chrome.Type.RED_BUTTON);
			add( bg );
			
			slot = new ItemSlot() {
				@Override
				protected void onPointerDown() {
					bg.brightness( 1.2f );
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
				}
				@Override
				protected void onPointerUp() {
					bg.resetColor();
				}
				@Override
				protected void onClick() {
					super.onClick();
					Item item = InputButton.this.item;
					if (item != null) {
						if (!item.collect()) {
							Dungeon.level.drop(item, hero.pos);
						}
						InputButton.this.item(null);
						updateState();
					}
					AlchemyScene.this.addToFront(WndBag.getBag( itemSelector ));
				}

				@Override
				protected boolean onLongClick() {
					Item item = InputButton.this.item;
					if (item != null){
						AlchemyScene.this.addToFront(new WndInfoItem(item));
						return true;
					}
					return false;
				}

				@Override
				//only the first empty button accepts key input
				public GameAction keyAction() {
					synchronized (inputs) {
						for (InputButton i : inputs) {
							if (i != null && (i.item == null || i.item instanceof WndBag.Placeholder)) {
								return i == InputButton.this ? SPDAction.INVENTORY : super.keyAction();
							}
						}
					}
					return super.keyAction();
				}

				@Override
				protected String hoverText() {
					if (item == null || item instanceof WndBag.Placeholder){
						return Messages.get(AlchemyScene.class, "add");
					}
					return super.hoverText();
				}

				@Override
				public GameAction secondaryTooltipAction() {
					return SPDAction.INVENTORY_SELECTOR;
				}
			};
			slot.enable(true);
			add( slot );
		}

		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			slot.setRect( x + 2, y + 2, width - 4, height - 4 );
		}

		public Item item(){
			return item;
		}

		public void item( Item item ) {
			if (item == null){
				this.item = null;
				slot.item(new WndBag.Placeholder(ItemSpriteSheet.SOMETHING));
			} else {
				slot.item(this.item = item);
			}
		}
	}

	private class CombineButton extends Component {
		private int agentMinCost;

		protected int slot;

		protected RedButton button;
		protected RenderedTextBlock costText;

		private CombineButton(int slot){
			super();

			this.slot = slot;
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			button = new RedButton(""){
				@Override
				protected void onClick() {
					super.onClick();
					combine(slot);
				}

				@Override
				protected String hoverText() {
					return Messages.get(AlchemyScene.class, "craft");
				}

				@Override
				public GameAction keyAction() {
					if (slot == 0 && !combines[1].active && !combines[2].active && !combines[3].active){
						return SPDAction.TAG_LOOT;
					}
					return super.keyAction();
				}
			};
			button.icon(Icons.get(Icons.ARROW));
			add(button);

			costText = PixelScene.renderTextBlock(6);
			add(costText);
		}

		@Override
		protected void layout() {
			super.layout();

			button.setRect(x, y, width(), height());

			costText.setPos(
					left() + (width() - costText.width())/2,
					top() - costText.height()
			);
		}

		public void enable( boolean enabled ){
			enable(enabled, 0);
		}

		public void enable( boolean enabled, int cost ){
			agentMinCost = cost;
			button.enable(enabled);
			if (enabled) {
				button.icon().tint(1, 1, 0, 1);
				button.alpha(1f);
				costText.hardlight(0x44CCFF);
			} else {
				button.icon().color(0, 0, 0);
				button.alpha(0.6f);
				costText.hardlight(0xFF0000);
			}

			if (cost == 0){
				costText.visible = false;
			} else {
				costText.visible = true;
				costText.text(Messages.get(AlchemyScene.class, "energy") + " " + cost);
			}

			layout();
			active = enabled;
		}

	}

	private class OutputSlot extends Component {
		private Item preview;

		protected NinePatch bg;
		protected ItemSlot slot;

		@Override
		protected void createChildren() {

			bg = Chrome.get(Chrome.Type.TOAST_TR);
			add(bg);

			slot = new ItemSlot() {
				@Override
				protected void onClick() {
					super.onClick();
					if (visible && item != null && item.trueName() != null){
						AlchemyScene.this.addToFront(new WndInfoItem(item));
					}
				}
			};
			slot.item(null);
			add( slot );
		}

		@Override
		protected void layout() {
			super.layout();

			bg.x = x;
			bg.y = y;
			bg.size(width(), height());

			slot.setRect(x+2, y+2, width()-4, height()-4);
		}

		public void item( Item item ) {
			preview = item;
			slot.item(item);
		}
	}

	private static AlchemistsToolkit toolkit;

	public static void assignToolkit( AlchemistsToolkit toolkit ){
		AlchemyScene.toolkit = toolkit;
	}

	public static void clearToolkit(){
		AlchemyScene.toolkit = null;
	}

}
