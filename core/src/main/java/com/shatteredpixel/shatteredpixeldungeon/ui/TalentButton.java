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



import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ShopBoss;
import com.shatteredpixel.shatteredpixeldungeon.custom.agentMin.AgentMinRewardTracker;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.custom.testmode.generator.TestTalent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.items.ScrollOfSublimation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.TransformSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.MetamorphosisPrism;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.journal.TalentCatalog;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoTalent;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndNegative;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public class TalentButton extends Button {

	public static final int WIDTH = 20;
	public static final int HEIGHT = 26;

	int tier;
	Talent talent;
	int pointsInTalent;
	Mode mode;

	TalentIcon icon;
	Image bg;


	ColorBlock fill;

	public enum Mode {
		INFO,
		UPGRADE,
		METAMORPH_CHOOSE,
		METAMORPH_REPLACE,
		BOSS_METAMORPH_CHOOSE,
		BOSS_METAMORPH_REPLACE,
		SUBLIMATION,
		NEGATIVE,
		METAMORPH_ALL,
		TEST_NEGATIVE,
	}

	public TalentButton(int tier, Talent talent, int points, Mode mode){
		super();
		hotArea.blockLevel = PointerArea.NEVER_BLOCK;

		this.tier = tier;
		this.talent = talent;
		this.pointsInTalent = points;
		this.mode = mode;
        if(talent.maxPoints()==0){
            bg.frame(0, 0, WIDTH, HEIGHT);
        }else{
            bg.frame(20*(talent.maxPoints()-1), 0, WIDTH, HEIGHT);
        }


		icon = new TalentIcon( talent );
		add(icon);
	}

	@Override
	protected void createChildren() {
		super.createChildren();

		fill = new ColorBlock(0, 4, 0xFFFFFF44);
		add(fill);

		bg = new Image(Assets.Interfaces.talentButton());
		add(bg);
	}

	@Override
	protected void layout() {
		width = WIDTH;
		height = HEIGHT;

		super.layout();

		fill.x = x+2;
		fill.y = y + WIDTH - 1;
		fill.size( pointsInTalent/(float)talent.maxPoints() * (WIDTH-4), 5);

		bg.x = x;
		bg.y = y;

		icon.x = x + 2;
		icon.y = y + 2;
		PixelScene.align(icon);
	}

	@Override
	protected void onClick() {
		super.onClick();

		Window toAdd;
		if (mode == Mode.UPGRADE
				&& Dungeon.hero != null
				&& Dungeon.hero.isAlive()
				&& Dungeon.hero.talentPointsAvailable(tier) > 0
				&& Dungeon.hero.canUpgradeTalent(talent)){
			toAdd = new Upgrade(Dungeon.hero, tier, talent).window(this::upgradeTalent);
		} else if (mode == Mode.METAMORPH_CHOOSE && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			ScrollOfMetamorphosis.WndMetamorphChoose owner = ScrollOfMetamorphosis.WndMetamorphChoose.INSTANCE;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {

				@Override public String agentMinCliControlId() {
					return owner != null && agentMinControlId() != null ? "selection.metamorph.confirm_source" : null;
				}

				@Override public boolean agentMinCliEnabled() { return owner.agentMinCliOptionEnabled(TalentButton.this); }

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, "metamorphose_talent"));
				}

				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					if (ScrollOfMetamorphosis.WndMetamorphChoose.INSTANCE != null){
						ScrollOfMetamorphosis.WndMetamorphChoose.INSTANCE.hide();
					}
					if (Dungeon.hero.randomMode){
						GameScene.show(new ScrollOfMetamorphosis.WndMetamorphReplace(talent, tier, Random.element(ScrollOfMetamorphosis.commonTypes())));
					} else {
						GameScene.show(new ScrollOfMetamorphosis.WndType(tier,talent));
					}

				}
			});
		}else if (mode == Mode.METAMORPH_ALL && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			TestTalent.WndMetamorphChoose owner = TestTalent.WndMetamorphChoose.INSTANCE;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {
				@Override public String agentMinCliControlId() {
					return owner != null && agentMinControlId() != null ? "selection.transform.confirm_source" : null;
				}

				@Override public boolean agentMinCliEnabled() {
					return owner != null && owner.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, "metamorphose_talent"));
				}

				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					if (owner == null || owner != TestTalent.WndMetamorphChoose.INSTANCE) return;
					owner.hide();
					GameScene.show(new TestTalent.WndType(tier,talent));

				}
			});
		} else if (mode == Mode.METAMORPH_REPLACE && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Window ancestor = enclosingWindow();
			final ScrollOfMetamorphosis.WndMetamorphReplace owner = ancestor instanceof ScrollOfMetamorphosis.WndMetamorphReplace
					? (ScrollOfMetamorphosis.WndMetamorphReplace) ancestor : null;
			final TestTalent.WndMetamorphReplace transform = ancestor instanceof TestTalent.WndMetamorphReplace
					? (TestTalent.WndMetamorphReplace) ancestor : null;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {

				@Override public String agentMinCliControlId() {
					if (agentMinControlId() == null) return null;
					if (owner != null) return "selection.metamorph.confirm_replacement";
					return transform != null ? "selection.transform.confirm_replacement" : null;
				}

				@Override public boolean agentMinCliEnabled() {
					return owner != null ? owner == ScrollOfMetamorphosis.WndMetamorphReplace.INSTANCE
							&& owner.agentMinCliOptionEnabled(TalentButton.this)
							: transform != null && transform.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(ScrollOfMetamorphosis.class, "metamorphose_talent"));
				}
				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					Talent replacing;
					int slot;
					if (owner != null && owner == ScrollOfMetamorphosis.WndMetamorphReplace.INSTANCE) {
						replacing = owner.replacing;
						slot = owner.tier;
					} else if (transform != null && transform == TestTalent.WndMetamorphReplace.INSTANCE) {
						replacing = transform.replacing;
						slot = transform.tier;
					} else {
						return;
					}
					for (LinkedHashMap<Talent, Integer> tier : Dungeon.hero.talents){
						if (tier.containsKey(replacing)){
							LinkedHashMap<Talent, Integer> newTier = new LinkedHashMap<>();
							for (Talent t : tier.keySet()){
								if (t == replacing){
									newTier.put(talent, tier.get(replacing));

									if (!Dungeon.hero.metamorphedTalents.containsValue(replacing)){
										Dungeon.hero.metamorphedTalents.put(replacing, talent);

									//if what we're replacing is already a value, we need to simplify the data structure
									} else {
										//a->b->a, we can just remove the entry entirely
										if (Dungeon.hero.metamorphedTalents.get(talent) == replacing){
											Dungeon.hero.metamorphedTalents.remove(talent);

										//a->b->c, we need to simplify to a->c
										} else {
											for (Talent t2 : Dungeon.hero.metamorphedTalents.keySet()){
												if (Dungeon.hero.metamorphedTalents.get(t2) == replacing){
													Dungeon.hero.metamorphedTalents.put(t2, talent);
												}
											}
										}
									}

								} else {
									newTier.put(t, tier.get(t));
								}
							}
							Dungeon.hero.talents.set(slot - 1, newTier);
							break;

						}
					}

					ScrollOfMetamorphosis.TalentSource source = owner != null ? ScrollOfMetamorphosis.TalentSource.METAMORPHOSIS
							: ScrollOfMetamorphosis.TalentSource.TRANSFORM_SPELL;
					ScrollOfMetamorphosis.onMetamorph(replacing, talent, source);

					Statistics.metamorphosis++;
					Badges.validateFreemanUnlock();

					if (owner != null) owner.hide();
					else transform.hide();

				}
			});
		} else if (mode == Mode.BOSS_METAMORPH_CHOOSE
				&& Dungeon.hero != null && Dungeon.hero.isAlive()) {
			MetamorphosisPrism.WndBossTalentChoose window = MetamorphosisPrism.WndBossTalentChoose.INSTANCE;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {
				@Override public String agentMinCliControlId() { return "selection.prism.confirm_source"; }
				@Override public boolean agentMinCliEnabled() {
					return window != null && window.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(MetamorphosisPrism.class, "metamorphose_talent"));
				}

				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					MetamorphosisPrism.chooseReplacement(window.prism, talent, tier);
				}
			});
		} else if (mode == Mode.BOSS_METAMORPH_REPLACE
				&& Dungeon.hero != null && Dungeon.hero.isAlive()) {
			MetamorphosisPrism.WndBossTalentReplace window = MetamorphosisPrism.WndBossTalentReplace.INSTANCE;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {
				@Override public String agentMinCliControlId() { return "selection.prism.confirm_replacement"; }
				@Override public boolean agentMinCliEnabled() {
					return window != null && window.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(MetamorphosisPrism.class, "metamorphose_talent"));
				}

				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					MetamorphosisPrism.completeReplacement(window.prism, window.replacing, talent);
				}
			});
		} else if (mode == Mode.SUBLIMATION && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			Window ancestor = enclosingWindow();
			ScrollOfSublimation.WndSublimation window = ancestor instanceof ScrollOfSublimation.WndSublimation
					? (ScrollOfSublimation.WndSublimation) ancestor : null;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {
				@Override public String agentMinCliControlId() { return "selection.sublimation.confirm"; }

				@Override public boolean agentMinCliEnabled() {
					return window != null && window.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override public String prompt() {
					return Messages.titleCase(Messages.get(ScrollOfSublimation.class, "metamorphose_talent"));
				}

				@Override public boolean metamorphDesc() { return true; }

				@Override public void call() { window.select(talent); }
			});
		}else if (mode == Mode.NEGATIVE && Dungeon.hero != null && Dungeon.hero.isAlive()) {
			WndNegative owner = WndNegative.INSTANCE;
			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {

				@Override public String agentMinCliControlId() {
					return owner != null && agentMinControlId() != null ? "selection.negative.confirm" : null;
				}

				@Override public boolean agentMinCliEnabled() {
					return owner != null && owner.agentMinCliOptionEnabled(TalentButton.this);
				}

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(ScrollOfSublimation.class, "metamorphose_talent"));
				}

				@Override
				public boolean metamorphDesc() {
					return true;
				}

				@Override
				public void call() {
					if (owner != null && owner == WndNegative.INSTANCE){
						owner.select(talent);
					}

				}
			});
		}else if (mode == Mode.TEST_NEGATIVE && Dungeon.hero != null && Dungeon.hero.isAlive()) {

			toAdd = new WndInfoTalent(talent, pointsInTalent, new WndInfoTalent.TalentButtonCallback() {

				@Override
				public String prompt() {
					return Messages.titleCase(Messages.get(TestTalent.class, "add_negative_talent"));
				}

				@Override
				public void call() {
					TestTalent.addOrReplaceTestNegativeTalent(talent);
					if (TestTalent.WndNegativeChoose.INSTANCE != null){
						TestTalent.WndNegativeChoose.INSTANCE.hide();
					}
				}
			});
		} else {
			String controlId = agentMinControlId();
			toAdd = new WndInfoTalent(talent, pointsInTalent, null, mode == Mode.INFO && controlId != null
					&& (controlId.startsWith("selection.metamorph.catalog.")
					|| controlId.startsWith("selection.subclass.preview.talent.")));
		}

		String controlId = agentMinControlId();
		if (toAdd instanceof WndInfoTalent && controlId != null && controlId.startsWith("hero.")) {
			((WndInfoTalent) toAdd).agentMinCliHeroOwner(enclosingWindow());
		}
		if (ShatteredPixelDungeon.scene() instanceof GameScene){
			GameScene.show(toAdd);
		} else {
			ShatteredPixelDungeon.scene().addToFront(toAdd);
		}
	}
	public static void addTalent(Talent talent,int pointsInTalent,int tier){
		int cnt=1;
		for (LinkedHashMap<Talent, Integer> tiers : Dungeon.hero.talents){
			if(cnt==tier){
				LinkedHashMap<Talent, Integer> newTier = new LinkedHashMap<>();
				for (Talent t : tiers.keySet()){
					newTier.put(t,  tiers.get(t));
				}
				newTier.put(talent, pointsInTalent);
				Dungeon.hero.talents.set(tier-1, newTier);
				Dungeon.hero.negativeTalents.put(talent,tier-1);
				Statistics.negativetalents[tier-1]=true;
				TalentCatalog.countUse(talent);
				Talent.onTalentUpgraded(Dungeon.hero,talent);
				//Dungeon.hero.updateHT(true);
				GameScene.updateFog();
				break;
			}else{cnt++;}
		}
	}

	@Override
	protected void onPointerDown() {
		icon.brightness( 1.5f );
		bg.brightness( 1.5f );
		Sample.INSTANCE.play( Assets.Sounds.CLICK );
	}

	@Override
	protected void onPointerUp() {
		icon.resetColor();
		bg.resetColor();
	}

	@Override
	protected String hoverText() {
		return Messages.titleCase(talent.title());
	}

	private Window enclosingWindow() {
		Gizmo ancestor = parent;
		while (ancestor != null && !(ancestor instanceof Window)) ancestor = ancestor.parent;
		return (Window) ancestor;
	}

	public void agentMinCliTagTalentOption(String prefix) {
		agentMinControlId(prefix + "." + tier + "." + talent.name());
	}

	public boolean agentMinCliMetamorphTalentOwned() {
		return Dungeon.hero != null && tier > 0 && tier <= Dungeon.hero.talents.size()
				&& Dungeon.hero.talents.get(tier - 1).containsKey(talent);
	}

	public void enable(boolean value ) {
		active = value;
		icon.alpha( value ? 1.0f : 0.3f );
		bg.alpha( value ? 1.0f : 0.3f );
	}

	public void upgradeTalent(){
		if (parent != null && new Upgrade(Dungeon.hero, tier, talent).apply()) {
			float oldWidth = fill.width();
			pointsInTalent++;
			layout();
			Sample.INSTANCE.play(Assets.Sounds.LEVELUP, 0.7f, 1.2f);
			Emitter emitter = (Emitter) parent.recycle(Emitter.class);
			emitter.revive();
			emitter.pos(fill.x + (fill.width() + oldWidth) / 2f, fill.y + fill.height() / 2f);
			emitter.burst(Speck.factory(Speck.STAR), 12);
		}
	}

	/** A native upgrade decision, invalidated when its owner, tier, or allocation changes. */
	public static final class Upgrade {
		public final int tier, points, available;
		public final Talent talent;
		private final Hero hero;
		private final Level level;
		private final int heroLevel;
		private final HeroClass heroClass;
		private final HeroSubClass subClass;
		private final Object armorAbility;
		private final long challenges;
		private final ArrayList<LinkedHashMap<Talent, Integer>> allocation = new ArrayList<>();
		private final LinkedHashMap<Talent, Talent> replacements;
		private final LinkedHashMap<Talent, String> sublimations;

		public Upgrade(Hero hero, int tier, Talent talent) {
			this.hero = hero;
			this.tier = tier;
			this.talent = talent;
			level = Dungeon.level;
			heroLevel = hero.lvl;
			heroClass = hero.heroClass;
			subClass = hero.subClass;
			armorAbility = hero.armorAbility;
			challenges = Dungeon.challenges;
			replacements = new LinkedHashMap<>(hero.metamorphedTalents);
			sublimations = new LinkedHashMap<>(hero.sublimationTalents);
			for (LinkedHashMap<Talent, Integer> row : hero.talents) allocation.add(new LinkedHashMap<>(row));
			points = tier > 0 && tier <= allocation.size() ? allocation.get(tier-1).getOrDefault(talent, -1) : -1;
			available = points >= 0 && tier <= Talent.MAX_TALENT_TIERS ? hero.talentPointsAvailable(tier) : 0;
		}

		public boolean same(Upgrade other) {
			return other != null && hero == other.hero && level == other.level && tier == other.tier
					&& talent == other.talent && heroLevel == other.heroLevel && heroClass == other.heroClass
					&& subClass == other.subClass && armorAbility == other.armorAbility && challenges == other.challenges
					&& available == other.available && allocation.equals(other.allocation)
					&& replacements.equals(other.replacements) && sublimations.equals(other.sublimations);
		}

		public String reason() {
			if (hero != Dungeon.hero || level != Dungeon.level) return "STALE_WORLD";
			if (!hero.isAlive()) return "HERO_DEAD";
			if (points < 0 || tier > Talent.MAX_TALENT_TIERS || heroLevel != hero.lvl || heroClass != hero.heroClass
					|| subClass != hero.subClass || armorAbility != hero.armorAbility || challenges != Dungeon.challenges
					|| !allocation.equals(hero.talents) || !replacements.equals(hero.metamorphedTalents)
					|| !sublimations.equals(hero.sublimationTalents)) return "INVALID_TALENT";
			if (hero.lvl+1 < Talent.tierLevelThresholds[tier]
					|| tier >= 3 && hero.subClass.is(HeroSubClass.NONE) && hero.heroClass != HeroClass.FREEMAN
					|| tier >= 4 && hero.armorAbility == null) return "LEVEL_LOCKED";
			if (Talent.isBossTalentPlaceholder(talent)) return "TALENT_LOCKED";
			if (!hero.canUpgradeTalent(talent)) return "TALENT_MAXED";
			if (hero.talentPointsAvailable(tier) <= 0) return "NO_TALENT_POINTS";
			return available == hero.talentPointsAvailable(tier) ? "" : "INVALID_TALENT";
		}

		public boolean apply() {
			if (!reason().isEmpty()) return false;
			hero.upgradeTalent(talent);
			AgentMinRewardTracker.onTalentUpgradeDecision(true);
			return true;
		}

		public WndInfoTalent window(Runnable nativeUpgrade) {
			return new WndInfoTalent(talent, points, new WndInfoTalent.TalentButtonCallback() {
				@Override public String prompt() { return Messages.titleCase(Messages.get(WndInfoTalent.class, "upgrade")); }
				@Override public String agentMinCliControlId() { return "selection.talent.upgrade"; }
				@Override public boolean agentMinCliEnabled() { return reason().isEmpty(); }
				@Override public void call() {
					if (!reason().isEmpty()) return;
					if (nativeUpgrade != null) nativeUpgrade.run();
					else if (apply()) Sample.INSTANCE.play(Assets.Sounds.LEVELUP, 0.7f, 1.2f);
				}
			});
		}
	}
}
