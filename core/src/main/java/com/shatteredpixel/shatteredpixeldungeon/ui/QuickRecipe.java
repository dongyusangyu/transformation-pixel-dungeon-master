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
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.ArcaneResin;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.LiquidMetal;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.Stylus;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Necronomicon;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.CursedFlameBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.RimeBomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Blandfruit;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MeatPie;
import com.shatteredpixel.shatteredpixeldungeon.items.food.MysteryMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Pasty;
import com.shatteredpixel.shatteredpixeldungeon.items.food.StewedMeat;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.AquaBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.CausticBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.InfernalBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.ShockingBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.UnstableBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfAquaticRejuvenation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfArcaneArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfDragonsBlood;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfHoneyedHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfIcyTouch;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfMight;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfToxicEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.BeaconOfReturning;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.CurseInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicalInfusion;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MetamorphosisPrism;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.PhaseShift;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ReclaimTrap;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Recycle;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.RubbingsTome;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TelekineticGrab;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TransformSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.UnstableSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WildEnergy;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfCursedFlame;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrostbinding;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFrost;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLivingEarth;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.EternalPower;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;

public class QuickRecipe extends Component {
	
	private ArrayList<Item> ingredients;
	private boolean quickAlchemyEnabled = true;

	static boolean enablesQuickAlchemyForWeaponRecipe(Item sampleOutput) {
		return sampleOutput instanceof Weapon;
	}
	
	private ArrayList<ItemSlot> inputs;
	private QuickRecipe.arrow arrow;
	private ItemSlot output;
	private WndInfoItem openInfo;

	public void agentMinCliTag(int page, int index) {
		String prefix = "journal.alchemy.recipe." + page + "." + index + ".";
		for (int i = 0; i < inputs.size(); i++) {
			ItemSlot slot = inputs.get(i);
			if (slot.agentMinControlText() != null) slot.agentMinControlId(prefix + "input." + i);
		}
		output.agentMinControlId(prefix + "output");
		if (quickAlchemyEnabled && ShatteredPixelDungeon.scene() instanceof AlchemyScene) {
			arrow.agentMinControlId(prefix + "populate");
		}
	}

	public void agentMinCliAddButtons(ArrayList<Button> buttons) {
		for (ItemSlot slot : inputs) if (slot.agentMinControlId() != null) buttons.add(slot);
		buttons.add(output);
		if (arrow.agentMinControlId() != null) buttons.add(arrow);
	}

	public boolean agentMinCliOwns(Window window) { return window == openInfo; }

	private void openInfo(Item item) {
		openInfo = new WndInfoItem(item);
		ShatteredPixelDungeon.scene().addToFront(openInfo);
	}
	
	public QuickRecipe(Recipe.SimpleRecipe r){
		this(r, r.getIngredients(), r.sampleOutput(null));
	}
	
	public QuickRecipe(Recipe r, ArrayList<Item> inputs, final Item output) {
		this(r, inputs, output, inputs);
	}

	QuickRecipe(Recipe r, ArrayList<Item> inputs, final Item output,
			ArrayList<Item> displayInputs) {
		if (inputs == null || displayInputs == null || inputs.size() != displayInputs.size()) {
			throw new IllegalArgumentException("Recipe input and display input counts must match");
		}
		
		ingredients = inputs;
		int cost = r.cost(inputs);
		boolean hasInputs = true;
		IdentityHashMap<Item, Integer> reserved = new IdentityHashMap<>();
		this.inputs = new ArrayList<>();
		for (int i = 0; i < inputs.size(); i++) {
			final Item in = inputs.get(i);
			final Item display = displayInputs.get(i);
			final boolean showsDetails = display == in || in instanceof EternalPower.Recipe.KineticWeaponPlaceholder;
			anonymize(in);
			ItemSlot curr;
			curr = new ItemSlot(display) {
				{
					hotArea.blockLevel = PointerArea.NEVER_BLOCK;
				}

				@Override
				protected void onClick() {
					if (showsDetails) openInfo(in);
				}

				@Override
				public String agentMinControlText() { return showsDetails ? in.title() : null; }
			};

			if (Dungeon.hero != null) {
				ArrayList<Item> similar = Recipe.ingredientCandidates(in, Dungeon.hero.belongings);
				if (!reserveIngredient(in, similar, reserved)) {
					curr.sprite.alpha(0.3f);
					hasInputs = false;
				}
			} else {
				hasInputs = false;
			}

			curr.showExtraInfo(false);
			add(curr);
			this.inputs.add(curr);
		}
		
		if (cost > 0) {
			arrow = new arrow(Icons.get(Icons.ARROW), cost);
			arrow.hardlightText(0x44CCFF);
		} else {
			arrow = new arrow(Icons.get(Icons.ARROW));
		}
		if (hasInputs) {
			arrow.icon.tint(1, 1, 0, 1);
			if (!(ShatteredPixelDungeon.scene() instanceof AlchemyScene)) {
				arrow.enable(false);
			}
		} else {
			arrow.icon.color(0, 0, 0);
			arrow.enable(false);
		}
		add(arrow);
		
		anonymize(output);
		this.output = new ItemSlot(output){
			@Override
			protected void onClick() {
				openInfo(output);
			}

			@Override
			public String agentMinControlText() { return output.title(); }
		};
		if (Dungeon.hero != null && !hasInputs){
			this.output.sprite.alpha(0.3f);
		}
		this.output.showExtraInfo(false);
		add(this.output);
		
		layout();
	}

	static boolean reserveIngredient(Item required, ArrayList<Item> candidates,
			IdentityHashMap<Item, Integer> reserved) {
		if (required instanceof EternalPower.Recipe.ThrowingHammerMaterial
				|| required instanceof EternalPower.Recipe.KineticWeaponPlaceholder) {
			for (Item candidate : candidates) {
				boolean usedSet = false;
				for (Item previous : reserved.keySet()) {
					if (EternalPower.Recipe.sameMissileSet(previous, candidate)) {
						usedSet = true;
						break;
					}
				}
				int needed = required instanceof EternalPower.Recipe.KineticWeaponPlaceholder
						? EternalPower.Recipe.kineticMaterialQuantity(candidate) : required.quantity();
				if (!usedSet && reserved.getOrDefault(candidate, 0) == 0 && candidate.quantity() >= needed) {
					reserved.put(candidate, candidate instanceof MissileWeapon ? candidate.quantity() : needed);
					return true;
				}
			}
			return false;
		}
		return reserveQuantity(required.quantity(), candidates, reserved);
	}

	static boolean reserveQuantity(int required, ArrayList<Item> candidates,
			IdentityHashMap<Item, Integer> reserved) {
		IdentityHashMap<Item, Integer> next = new IdentityHashMap<>(reserved);
		for (Item candidate : candidates) {
			int available = candidate.quantity() - next.getOrDefault(candidate, 0);
			int take = Math.min(required, Math.max(0, available));
			if (take > 0) {
				next.put(candidate, next.getOrDefault(candidate, 0) + take);
				required -= take;
			}
			if (required == 0) {
				reserved.putAll(next);
				return true;
			}
		}
		return false;
	}

	private QuickRecipe disableQuickAlchemy() {
		quickAlchemyEnabled = false;
		arrow.enable(false);
		return this;
	}

	static class GuideRecipe {
		final Recipe recipe;
		final Class<? extends Item>[] ingredientTypes;
		final Class<? extends Item> outputType;
		private IngredientDisplay[] randomModeDisplays;
		private int[] ingredientQuantities;
		private boolean useRecipeSampleOutput;

		static class IngredientDisplay {
			final int image;
			final int icon;

			IngredientDisplay(int image, int icon) {
				this.image = image;
				this.icon = icon;
			}
		}

		@SafeVarargs
		GuideRecipe(Recipe recipe, Class<? extends Item> outputType,
				Class<? extends Item>... ingredientTypes) {
			this.recipe = recipe;
			this.ingredientTypes = ingredientTypes;
			this.outputType = outputType;
		}

		QuickRecipe create() {
			return create(Dungeon.hero != null && Dungeon.hero.randomMode);
		}

		QuickRecipe create(boolean randomMode) {
			ArrayList<Item> inputs = createInputs();
			return new QuickRecipe(recipe, inputs, previewOutput(inputs),
					displayInputs(inputs, randomMode));
		}

		Item previewOutput(ArrayList<Item> inputs) {
			return useRecipeSampleOutput ? recipe.sampleOutput(inputs)
					: Reflection.newInstance(outputType);
		}

		ArrayList<Item> createInputs() {
			ArrayList<Item> inputs = new ArrayList<>();
			for (int i = 0; i < ingredientTypes.length; i++) {
				Item ingredient = Reflection.newInstance(ingredientTypes[i]);
				if (ingredientQuantities != null) ingredient.quantity(ingredientQuantities[i]);
				inputs.add(ingredient);
			}
			return inputs;
		}

		ArrayList<Item> displayInputs(ArrayList<Item> inputs, boolean randomMode) {
			if (inputs == null || inputs.size() != ingredientTypes.length) {
				throw new IllegalArgumentException("Recipe input count must match ingredient count");
			}

			ArrayList<Item> displayInputs = inputs;
			if (randomMode && randomModeDisplays != null) {
				displayInputs = new ArrayList<>();
				for (int i = 0; i < inputs.size(); i++) {
					IngredientDisplay display = randomModeDisplays[i];
					if (display == null) {
						displayInputs.add(inputs.get(i));
					} else {
						displayInputs.add(new DisplayItem(display.image, display.icon));
					}
				}
			}
			return displayInputs;
		}

		GuideRecipe randomModeDisplays(IngredientDisplay... displays) {
			if (displays == null || displays.length != ingredientTypes.length) {
				throw new IllegalArgumentException("Recipe display count must match ingredient count");
			}
			randomModeDisplays = displays;
			return this;
		}

		GuideRecipe ingredientQuantities(int... quantities) {
			if (quantities == null || quantities.length != ingredientTypes.length) {
				throw new IllegalArgumentException("Recipe quantity count must match ingredient count");
			}
			ingredientQuantities = quantities.clone();
			return this;
		}

		GuideRecipe useRecipeSampleOutput() {
			useRecipeSampleOutput = true;
			return this;
		}
	}

	private static class DisplayItem extends Item {
		DisplayItem(int image, int icon) {
			this.image = image;
			this.icon = icon;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public String info() {
			return "";
		}
	}

	static ArrayList<GuideRecipe> enhancedWeaponGuideRecipes() {
		ArrayList<GuideRecipe> recipes = new ArrayList<>();
		recipes.add(new GuideRecipe(new LiquidMetal.Recipe(), LiquidMetal.class,
				MissileWeapon.PlaceHolder.class));
		recipes.add(new GuideRecipe(new ArcaneResin.Recipe(), ArcaneResin.class,
				Wand.PlaceHolder.class));
		recipes.add(new GuideRecipe(new RubbingsTome.Recipe(), RubbingsTome.class,
				Scroll.PlaceHolder.class, Scroll.PlaceHolder.class, Stylus.class));
		return recipes;
	}

	static ArrayList<GuideRecipe> weaponCraftingGuideRecipes() {
		ArrayList<GuideRecipe> recipes = new ArrayList<>();
		// 新式装备：特殊预览按产物类别在组末追加，同组内排在固定配方之后。
		// 投掷
		recipes.add(new GuideRecipe(new EternalPower.Recipe(), EternalPower.class,
				EternalPower.Recipe.ThrowingHammerMaterial.class,
				EternalPower.Recipe.KineticWeaponPlaceholder.class,
				com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfStamina.class)
				.randomModeDisplays(null,
						new GuideRecipe.IngredientDisplay(ItemSpriteSheet.WEAPON_HOLDER,
								ItemSpriteSheet.Icons.SCROLL_ENCHANT),
					null)
				.ingredientQuantities(EternalPower.Recipe.THROWING_HAMMER_QUANTITY, 1,
						EternalPower.Recipe.STAMINA_POTION_QUANTITY)
				.useRecipeSampleOutput());

		// 法杖
		recipes.add(new GuideRecipe(new WandOfCursedFlame.Recipe(), WandOfCursedFlame.class,
				WandOfMagicMissile.class, WandOfFireblast.class, MetalShard.class)
				.randomModeDisplays(
						new GuideRecipe.IngredientDisplay(ItemSpriteSheet.WAND_HOLDER,
								ItemSpriteSheet.Icons.WAND_MAGIC_MISSILE),
						new GuideRecipe.IngredientDisplay(ItemSpriteSheet.WAND_HOLDER,
								ItemSpriteSheet.Icons.WAND_FIREBOLT),
						null));
		recipes.add(new GuideRecipe(new WandOfFrostbinding.Recipe(), WandOfFrostbinding.class,
				WandOfLivingEarth.class, WandOfFrost.class, MetalShard.class)
				.randomModeDisplays(
						new GuideRecipe.IngredientDisplay(ItemSpriteSheet.WAND_HOLDER,
								ItemSpriteSheet.Icons.WAND_LIVING_EARTH),
						new GuideRecipe.IngredientDisplay(ItemSpriteSheet.WAND_HOLDER,
								ItemSpriteSheet.Icons.WAND_FROST),
						null));

		// 神器
		recipes.add(new GuideRecipe(new Necronomicon.Recipe(), Necronomicon.class,
				CorpseDust.class, RubbingsTome.class,
				Necronomicon.AlchemyWandPlaceholder.class));
		return recipes;
	}
	
	@Override
	protected void layout() {
		
		height = 16;
		width = 0;

		int padding = inputs.size() == 1 ? 8 : 0;

		for (ItemSlot item : inputs){
			item.setRect(x + width + padding, y, 16, 16);
			width += 16 + padding;
		}
		
		arrow.setRect(x + width, y, 14, 16);
		width += 14;
		
		output.setRect(x + width, y, 16, 16);
		width += 16;

		width += padding;
	}
	
	//used to ensure that un-IDed items are not spoiled
	private void anonymize(Item item){
		if (item instanceof Potion){
			((Potion) item).anonymize();
		} else if (item instanceof Scroll){
			((Scroll) item).anonymize();
		}
	}
	
	public class arrow extends IconButton {
		
		BitmapText text;
		
		public arrow(){
			super();
		}
		
		public arrow( Image icon ){
			super( icon );
		}
		
		public arrow( Image icon, int count ){
			super( icon );
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;

			text = new BitmapText( Integer.toString(count), PixelScene.pixelFont);
			text.measure();
			add(text);
		}

		@Override
		public String agentMinControlText() { return output.agentMinControlText(); }

		public boolean agentMinCliIngredientsAvailable() {
			if (!quickAlchemyEnabled || Dungeon.hero == null) return false;
			IdentityHashMap<Item, Integer> reserved = new IdentityHashMap<>();
			for (Item item : ingredients) {
				if (!reserveIngredient(item, Recipe.ingredientCandidates(item, Dungeon.hero.belongings), reserved)) {
					return false;
				}
			}
			return true;
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			if (text != null){
				text.x = x;
				text.y = y;
				PixelScene.align(text);
			}
		}
		
		@Override
		protected void onPointerUp() {
			icon.brightness(1f);
		}

		@Override
		protected void onClick() {
			super.onClick();
			if (!quickAlchemyEnabled || !(ShatteredPixelDungeon.scene() instanceof AlchemyScene)) {
				return;
			}
			
			//find the window this is inside of and close it
			Group parent = this.parent;
			while (parent != null){
				if (parent instanceof Window){
					((Window) parent).hide();
					break;
				} else {
					parent = parent.parent;
				}
			}
			
			((AlchemyScene)ShatteredPixelDungeon.scene()).populate(ingredients, Dungeon.hero.belongings);
		}
		
		public void hardlightText(int color ){
			if (text != null) text.hardlight(color);
		}
	}
	
	//gets recipes for a particular alchemy guide page
	//a null entry indicates a break in section
	public static ArrayList<QuickRecipe> getRecipes( int pageIdx ){
		ArrayList<QuickRecipe> result = new ArrayList<>();
		switch (pageIdx){
			case 0: default:
				result.add(new QuickRecipe( new Potion.SeedToPotion(), new ArrayList<>(Arrays.asList(new Plant.Seed.PlaceHolder().quantity(3))), new WndBag.Placeholder(ItemSpriteSheet.POTION_HOLDER){
					@Override
					public String name() {
						return Messages.get(Potion.SeedToPotion.class, "name");
					}

					@Override
					public String info() {
						return "";
					}
				}));
				return result;
			case 1:
				Recipe r = new Scroll.ScrollToStone();
				for (Class<?> cls : Generator.Category.SCROLL.classes){
					Scroll scroll = (Scroll) Reflection.newInstance(cls);
					if (!scroll.isKnown()) scroll.anonymize();
					ArrayList<Item> in = new ArrayList<Item>(Arrays.asList(scroll));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 2:
				result.add(new QuickRecipe( new StewedMeat.oneMeat() ));
				result.add(new QuickRecipe( new StewedMeat.twoMeat() ));
				result.add(new QuickRecipe( new StewedMeat.threeMeat() ));
				result.add(null);
				result.add(new QuickRecipe( new MeatPie.Recipe(),
						new ArrayList<Item>(Arrays.asList(new Pasty(), new Food(), new MysteryMeat.PlaceHolder())),
						new MeatPie()));
				result.add(null);
				result.add(new QuickRecipe( new Blandfruit.CookFruit(),
						new ArrayList<>(Arrays.asList(new Blandfruit(), new Plant.Seed.PlaceHolder())),
						new Blandfruit(){

							public String name(){
								return Messages.get(Blandfruit.class, "cooked");
							}
							
							@Override
							public String info() {
								return "";
							}
						}));
				return result;
			case 3:
				r = new ExoticPotion.PotionToExotic();
				for (Class<?> cls : Generator.Category.POTION.classes){
					Potion pot = (Potion) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(pot));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 4:
				r = new ExoticScroll.ScrollToExotic();
				for (Class<?> cls : Generator.Category.SCROLL.classes){
					Scroll scroll = (Scroll) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(scroll));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
				}
				return result;
			case 5:
				r = new Bomb.EnhanceBomb();
				int i = 0;
				for (Class<?> cls : Bomb.EnhanceBomb.validIngredients.keySet()){
					if (i == 2){
						result.add(null);
						i = 0;
					}
					Item item = (Item) Reflection.newInstance(cls);
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(new Bomb(), item));
					result.add(new QuickRecipe( r, in, r.sampleOutput(in)));
					i++;
				}
				// End the last regular pair and leave a gap before the second upgrades.
				result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new RimeBomb.Recipe()));
				result.add(new QuickRecipe(new CursedFlameBomb.Recipe()));
				return result;
			case 6:
				for (GuideRecipe recipe : enhancedWeaponGuideRecipes()) {
					result.add(recipe.create());
				}
				return result;
			case 7:
				result.add(new QuickRecipe(new UnstableBrew.Recipe(), new ArrayList<>(Arrays.asList(new Potion.PlaceHolder(), new  Plant.Seed.PlaceHolder())), new UnstableBrew()));
				result.add(new QuickRecipe(new CausticBrew.Recipe()));
				result.add(new QuickRecipe(new BlizzardBrew.Recipe()));
				result.add(new QuickRecipe(new ShockingBrew.Recipe()));
				result.add(new QuickRecipe(new InfernalBrew.Recipe()));
				result.add(new QuickRecipe(new AquaBrew.Recipe()));
				result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new ElixirOfHoneyedHealing.Recipe()));
				result.add(new QuickRecipe(new ElixirOfAquaticRejuvenation.Recipe()));
				result.add(new QuickRecipe(new ElixirOfArcaneArmor.Recipe()));
				result.add(new QuickRecipe(new ElixirOfIcyTouch.Recipe()));
				result.add(new QuickRecipe(new ElixirOfToxicEssence.Recipe()));
				result.add(new QuickRecipe(new ElixirOfDragonsBlood.Recipe()));
				result.add(new QuickRecipe(new ElixirOfFeatherFall.Recipe()));
				result.add(new QuickRecipe(new ElixirOfMight.Recipe()));
				return result;
			case 8:
				result.add(new QuickRecipe(new UnstableSpell.Recipe(), new ArrayList<>(Arrays.asList(new Scroll.PlaceHolder(), new  Runestone.PlaceHolder())), new UnstableSpell()));
				result.add(new QuickRecipe(new WildEnergy.Recipe()));
				result.add(new QuickRecipe(new TelekineticGrab.Recipe()));
				result.add(new QuickRecipe(new PhaseShift.Recipe()));
				result.add(new QuickRecipe(new TransformSpell.Recipe()));
				result.add(new QuickRecipe(new MetamorphosisPrism.Recipe()));
				/*
				if (!PixelScene.landscape()) result.add(null);
				result.add(null);

				 */
				result.add(new QuickRecipe(new Alchemize.Recipe(), new ArrayList<>(Arrays.asList(new Plant.Seed.PlaceHolder(), new Runestone.PlaceHolder())), new Alchemize().quantity(8)));
				result.add(new QuickRecipe(new CurseInfusion.Recipe()));
				result.add(new QuickRecipe(new MagicalInfusion.Recipe()));
				result.add(new QuickRecipe(new Recycle.Recipe()));
				if (!PixelScene.landscape()) result.add(null);
				result.add(null);
				result.add(new QuickRecipe(new ReclaimTrap.Recipe()));
				result.add(new QuickRecipe(new SummonElemental.Recipe()));
				result.add(new QuickRecipe(new BeaconOfReturning.Recipe()));
				return result;
			case 9:
				// 新式装备：近战、投掷、法杖、神器。组内保持登记顺序，不按配方下标分隔。
				ArrayList<QuickRecipe> missiles = new ArrayList<>();
				ArrayList<QuickRecipe> wands = new ArrayList<>();
				ArrayList<QuickRecipe> artifacts = new ArrayList<>();
				for (Recipe recipe : Recipe.allWeaponRecipes()) {
					if (recipe instanceof EternalPower.Recipe) continue;
					ArrayList<Item> inputs = recipe.getIngredients();
					Item sampleOutput = recipe.sampleOutput(inputs);
					QuickRecipe quickRecipe = new QuickRecipe(recipe, inputs, sampleOutput);
					if (!enablesQuickAlchemyForWeaponRecipe(sampleOutput)) quickRecipe.disableQuickAlchemy();
					if (sampleOutput instanceof MissileWeapon) missiles.add(quickRecipe);
					else result.add(quickRecipe);
				}
				for (GuideRecipe recipe : weaponCraftingGuideRecipes()) {
					if (MissileWeapon.class.isAssignableFrom(recipe.outputType)) missiles.add(recipe.create());
					else if (Wand.class.isAssignableFrom(recipe.outputType)) wands.add(recipe.create());
					else if (Artifact.class.isAssignableFrom(recipe.outputType)) artifacts.add(recipe.create());
					else result.add(recipe.create());
				}
				for (ArrayList<QuickRecipe> group : Arrays.asList(missiles, wands, artifacts)) {
					if (group.isEmpty()) continue;
					if (!result.isEmpty()) {
						// 手册用第一个空位结束当前行，第二个空位留出组间距。
						result.add(null);
						result.add(null);
					}
					result.addAll(group);
				}
				return result;
		}
	}
	
}
