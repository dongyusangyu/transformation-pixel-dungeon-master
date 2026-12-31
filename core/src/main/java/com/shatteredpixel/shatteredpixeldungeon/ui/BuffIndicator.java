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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoBuff;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.tweeners.AlphaTweener;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.GameMath;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;

public class BuffIndicator extends Component {
	
	//transparent icon
	public static final int NONE    = 127;
	/** Reserved tower-boss state icons; 127 remains the transparent NONE cell. */
	public static final int DRUNKENNESS = 149;
	public static final int EXHILARATION = 150;

	//FIXME this is becoming a mess, should do a big cleaning pass on all of these
	//and think about tinting options
	public static final int MIND_VISION = 0;
	public static final int LEVITATION  = 1;
	public static final int FIRE        = 2;
	public static final int POISON      = 3;
	public static final int PARALYSIS   = 4;
	public static final int HUNGER      = 5;
	public static final int STARVATION  = 6;
	public static final int TIME        = 7;
	public static final int OOZE        = 8;
	public static final int AMOK        = 9;
	public static final int TERROR      = 10;
	public static final int ROOTS       = 11;
	public static final int INVISIBLE   = 12;
	public static final int SHADOWS     = 13;
	public static final int WEAKNESS    = 14;
	public static final int FROST       = 15;
	public static final int BLINDNESS   = 16;
	public static final int COMBO       = 17;
	public static final int FURY        = 18;
	public static final int HERB_HEALING= 19;
	public static final int ARMOR       = 20;
	public static final int HEART       = 21;
	public static final int LIGHT       = 22;
	public static final int CRIPPLE     = 23;
	public static final int BARKSKIN    = 24;
	public static final int IMMUNITY    = 25;
	public static final int BLEEDING    = 26;
	public static final int MARK        = 27;
	public static final int DEFERRED    = 28;
	public static final int DROWSY      = 29;
	public static final int MAGIC_SLEEP = 30;
	public static final int THORNS      = 31;
	public static final int FORESIGHT   = 32;
	public static final int VERTIGO     = 33;
	public static final int RECHARGING  = 34;
	public static final int LOCKED_FLOOR= 35;
	public static final int CORRUPT     = 36;
	public static final int BLESS       = 37;
	public static final int RAGE        = 38;
	public static final int SACRIFICE   = 39;
	public static final int BERSERK     = 40;
	public static final int HASTE       = 41;
	public static final int PREPARATION = 42;
	public static final int WELL_FED    = 43;
	public static final int HEALING     = 44;
	public static final int WEAPON      = 45;
	public static final int VULNERABLE  = 46;
	public static final int HEX         = 47;
	public static final int DEGRADE     = 48;
	public static final int PINCUSHION  = 49;
	public static final int UPGRADE     = 50;
	public static final int MOMENTUM    = 51;
	public static final int ANKH        = 52;
	public static final int NOINV       = 53;
	public static final int TARGETED    = 54;
	public static final int IMBUE       = 55;
	public static final int ENDURE      = 56;
	public static final int INVERT_MARK = 57;
	public static final int NATURE_POWER= 58;
	public static final int AMULET      = 59;
	public static final int DUEL_CLEAVE = 60;
	public static final int DUEL_GUARD  = 61;
	public static final int DUEL_SPIN   = 62;
	public static final int DUEL_EVASIVE= 63;
	public static final int DUEL_DANCE  = 64;
	public static final int DUEL_BRAWL  = 65;
	public static final int DUEL_XBOW   = 66;
	public static final int CHALLENGE   = 67;
	public static final int MONK_ENERGY = 68;
	public static final int DUEL_COMBO  = 69;
	public static final int DAZE        = 70;
	public static final int DISGUISE    = 71;
	public static final int WAND        = 72;
	public static final int HOLY_WEAPON = 73;
	public static final int HOLY_ARMOR  = 74;
	public static final int SPELL_FOOD  = 75;
	public static final int LIGHT_SHIELD= 76;
	public static final int HOLY_SIGHT  = 77;
	public static final int GLYPH_RECALL= 78;
	public static final int ASCEND      = 79;
	public static final int PROT_AURA   = 80;
	public static final int ILLUMINATED = 81;
	public static final int TRINITY_FORM= 82;
	public static final int MANY_POWER  = 83;


	public static final int SIZE_SMALL  = 7;
	public static final int SIZE_LARGE  = 16;
	public static final int MELEESDEFENCE = 84;
	public static final int MISSILESDEFENCE =  85;
	public static final int RESURRECTION =  86;

	public static final int GOLDCURSE =  87;
	public static final int LUCKYCOIN =88;
	public static final int DARK_HOOK =  89;
	public static final int COMBO_PACKAGE =  90;
	public static final int THROWN_WEP = 91;
	public static final int REVELATION = 92;

	public  static  final  int EQUIPMENT_BLESS = 93;

	public  static  final  int XIA = 94;
	public  static  final  int FIX = 95;
	public  static  final  int WATER_SMOOTH = 96;
	public  static  final  int THROW_SKILL = 97;
	public  static  final  int DECOY = 98;
	public  static  final  int ONESWORD = 99;
	public  static  final  int SMOKEMASK = 100;
	public  static  final  int DM400MARK=101;
	public  static  final  int AT400MARK=102;
	public  static  final  int AU400MARK=103;

	public  static  final  int WEAKMARK=104;
	public  static  final  int OVERLOAD=105;
	public  static  final  int HONEYCOMB=106;
	public  static  final  int DMHUNGER=107;
	public  static  final  int DMSTARVATION=108;
	public  static  final  int DMWELL_FED=109;

	public  static  final  int SALESELF=110;
	public  static  final  int SLIMEMUCUS=111;
	public  static  final  int DHCOOL=112;
	public  static  final  int LOADCOOL=113;
    public  static  final  int RUNEMARK=114;
    public  static  final  int BALANCE=115;
    public  static  final  int INVASION=116;
    public  static  final  int PARRY=117;
    public  static  final  int STANCESTABILIZE=118;
    public  static  final  int STANCECOORDINATION=119;
    public  static  final  int FORWARD=120;
    public  static  final  int DISARM=121;
    public  static  final  int REASON=122;
    public  static  final  int SUFFERING=123;
    public  static  final  int VIRTUE=124;
    public  static  final  int ENERGY_SHIELD=125;
    public  static  final  int RITUAL=126;
    public  static  final  int HOLYPRAER=128;
    public  static  final  int DELAYEDSATISFACTION=129;
    public  static  final  int MINIBOSS=130;
	public static final int SEAL_COMBO = 131;
	public static final int ARCANE_CONFLUENCE = 132;
	public static final int FOCUSED_CASTING = 133;
	public static final int SKILLED_PARRY = 134;
	public static final int SKILLED_PARRY_COOLDOWN = 135;
	public static final int ALTERNATING_WEAPONS = 136;
	public static final int ORACLE_BLUNT = 140;
	public static final int ORACLE_SLASH = 141;
	public static final int ORACLE_THRUST = 142;
	public static final int ORACLE_SCYTHE = 143;

    public static final int HUXIFA = 144;
    public static final int JIASUWEILAI = 145;
    public static final int PRECOGNITIVE_EYE = 94;
    public static final int PRECOGNITIVE_OVERHEAT = NONE;
    public static final int MOMENTARY_FORESIGHT = PRECOGNITIVE_EYE;
    public static final int RAID_SESSION = 146;
    public static final int RAID_OVERBURDEN = 147;
    public static final int RAID_KEY_CARRIER = 148;
    public static final int MERCURY_SOLIDIFICATION = 151;
    public static final int SOUL_BLADE_DUSK = 152;
    public static final int MOUNTAIN_ENERGY = 153;
    public static final int MOUNTAIN_WALL = 154;
    public static final int NATURAL_CHILD = 155;
    public static final int SERPENT_STAFF_SPOON = 156;
    public static final int CURSE_BURNING = 157;
	public static final int PRECISE_LOCK = 158;
	public static final int AUXILIARY_CORE_BOOST = 159;
	public static final int NEUROTOXIN = POISON;
    public static final int DIVINEWOOD = 160;
    public static final int NEGATIVE_TALENT = 161;
    public static final int HUNGER_OVERBURDEN = 162;
    public static final int RADIATION = 163;
    public static final int WAR_SITUATION = 164;
	public static final int DICE_ROLL = 165;
	public static final int DICE_ROLL_FEATHER = DICE_ROLL;
	public static final int DICE_ROLL_TWIN_EYES = 166;
	public static final int DICE_ROLL_SPEAR_SHIELD = 167;
	public static final int DICE_ROLL_REAGENT = 168;
	public static final int RIME = 169;
	public static final int FROSTBOUND_ARMOR = 170;
	public static final int HOLY_LANCE_CHARGE = 171;
	public static final int MEDITATION_KARMA = 172;
	public static final int NINJA_NORMAL = 173;
	public static final int NINJA_GRASS = 174;
	public static final int NINJA_WATER = 175;
	public static final int PLANT_POWER = 176;
	public static final int SOLID_ARMOR = 177;
	public static final int SOLID_BLADE = 178;
	public static final int STARFLOWER_POWER = 180;
	public static final int STARFLOWER_TIME = 181;
	public static final int DIVINE_BODY = 137;
	public static final int HOLY_CHARGE = 139;
	public static final int HOLY_CHARGE_MOVEMENT = 138;



	private static BuffIndicator heroInstance;
	private static BuffIndicator bossInstance;
	
	private LinkedHashMap<Buff, BuffButton> buffButtons = new LinkedHashMap<>();
	private boolean needsRefresh;
	private Char ch;

	private boolean large = false;
	private boolean registeredHeroInstance = false;

	//in some cases we want to limit some rows but not all by just reducing width
	public float[] rowWidthLimits = new float[9]; //0 = no limit
	//sometimes we also need to slightly lower a row, to avoid having to cut off width
	public float[] rowHeightAdjusts = new float[9]; //0 = default adjust of 1

	public BuffIndicator( Char ch, boolean large ) {
		this(ch, large, true);
	}

	public BuffIndicator( Char ch, boolean large, boolean registerHeroInstance ) {
		super();
		
		this.ch = ch;
		this.large = large;
		if (registerHeroInstance && ch == Dungeon.hero) {
			heroInstance = this;
			registeredHeroInstance = true;
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		
		if (registeredHeroInstance && this == heroInstance) {
			heroInstance = null;
		}
	}

	@Override
	public synchronized void update() {
		super.update();
		if (needsRefresh){
			needsRefresh = false;
			layout();
		}
	}

	private boolean buffsHidden = false;
	public int maxBuffs = 14; //by default

	@Override
	protected void layout() {

		ArrayList<Buff> newBuffs = new ArrayList<>();
		for (Buff buff : ch.buffs()) {
			if (buff.icon() != NONE) {
				newBuffs.add(buff);
			}
		}

		int size = large ? SIZE_LARGE : SIZE_SMALL;

		//remove any icons no longer present
		for (Buff buff : buffButtons.keySet().toArray(new Buff[0])){
			if (!newBuffs.contains(buff)){
				Image icon = buffButtons.get( buff ).icon;
				icon.originToCenter();
				icon.alpha(0.6f);
				add( icon );
				add( new AlphaTweener( icon, 0, 0.6f ) {
					@Override
					protected void updateValues( float progress ) {
						super.updateValues( progress );
						image.scale.set( 1 + 5 * progress );
					}
					
					@Override
					protected void onComplete() {
						image.killAndErase();
					}
				} );
				
				buffButtons.get( buff ).destroy();
				remove(buffButtons.get( buff ));
				buffButtons.remove( buff );
			}
		}
		
		//add new icons
		for (Buff buff : newBuffs) {
			if (!buffButtons.containsKey(buff)) {
				BuffButton icon = new BuffButton(buff, large);
				add(icon);
				buffButtons.put( buff, icon );
			}
		}
		
		//layout
		int row = 1;
		float rowTop = 0;
		int pos = 0;
		float lastIconRight = 0;
		int total = 0;
		for (BuffButton icon : buffButtons.values()){
			if (total >= maxBuffs){
				icon.visible = false;
				continue;
			}
			icon.visible = true;

			//offset is needed to handle adjusting oversized click boxes on multiple rows
			icon.topOffset = (row > 1 && !large) ? -1 : 0;
			icon.updateIcon();
			//button areas are slightly oversized, especially on small buttons
			icon.setRect(x + pos * (size + 1), y + rowTop-icon.topOffset, size + 1, size + (large ? 0 : 5));
			PixelScene.align(icon);
			pos++;

			lastIconRight = icon.right()-1;

			//if we're out of overall width but have more height, or this row has hits its limit
			if ((rowTop+2*size+2 <= height && (pos * (size + 1) + size > width))
					|| (rowWidthLimits[row] != 0 && pos * (size + 1) + size > rowWidthLimits[row])){
				row++;
				rowTop += size+1 + rowHeightAdjusts[row];
				pos = 0;
			}
			total++;
		}

		buffsHidden = false;
		//squish buff icons together if there isn't enough room
		float excessWidth = lastIconRight - right();

		if (excessWidth > 0) {
			//if multiple rows, only compress last row
			ArrayList<BuffButton> buttons = new ArrayList<>();
			float lastRowY = PixelScene.align(y + rowTop);
			int i = 1;
			for (BuffButton button : buffButtons.values()){
				if (i > maxBuffs){
					button.visible = false;
					buffsHidden = true;
					continue;
				}
				if (button.top()+button.topOffset == lastRowY){
					buttons.add(button);
				}
				i++;
			}

			float leftAdjust = excessWidth/(buttons.size()-1);
			//can't squish by more than 50%
			if (leftAdjust >= size*0.48f) leftAdjust = size*0.5f;
			float cumulativeAdjust = leftAdjust * (buttons.size()-1);

			Collections.reverse(buttons);
			for (BuffButton icon : buttons) {
				icon.setPos(icon.left() - cumulativeAdjust, icon.top());
				icon.visible = icon.right() <= right()+1;
				if (!icon.visible) buffsHidden = true;
				PixelScene.align(icon);
				bringToFront(icon);
				icon.givePointerPriority();
				cumulativeAdjust -= leftAdjust;
			}
		}
		if (this == heroInstance && buffButtons.size() >= 10){
			Badges.validateManyBuffs();
		}
	}

	public boolean allBuffsVisible(){
		return !buffsHidden;
	}

	List<Buff> displayedBuffs(Char owner) {
		if (ch != owner || !isVisible() || buffButtons.isEmpty()) return Collections.emptyList();
		ArrayList<Buff> displayed = new ArrayList<>();
		for (BuffButton button : buffButtons.values()) {
			if (button.visible) displayed.add(button.buff);
		}
		return displayed;
	}

	private static class BuffButton extends IconButton {

		private Buff buff;

		private boolean large;
		private int topOffset = 0;

		public Image grey;
		public BitmapText text; //only for large

		public BuffButton( Buff buff, boolean large ){
			super( new BuffIcon(buff, large));
			this.buff = buff;
			this.large = large;

			bringToFront(grey);
			bringToFront(text);
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			grey = new Image( TextureCache.createSolid(0xCC666666));
			add( grey );

			text = new BitmapText(PixelScene.pixelFont);
			add( text );
		}

		public void updateIcon(){
			((BuffIcon)icon).refresh(buff);
			String iconText = large ? buff.iconTextDisplay() : "";
			text.visible = large && !iconText.isEmpty();
			grey.visible = !text.visible || buff.showIconFadeWithText();
			//round up to the nearest pixel if <50% faded, otherwise round down
			if (grey.visible) {
				float fadeHeight = GameMath.gate(0, buff.iconFadePercent(), 1) * icon.height();
				float zoom = (camera() != null) ? camera().zoom : 1;
				if (fadeHeight < icon.height() / 2f) {
					grey.scale.set(icon.width(), (float) Math.ceil(zoom * fadeHeight) / zoom);
				} else {
					grey.scale.set(icon.width(), (float) Math.floor(zoom * fadeHeight) / zoom);
				}
			}
			if (text.visible) {
				if (buff.type == Buff.buffType.POSITIVE)        text.hardlight(CharSprite.POSITIVE);
				else if (buff.type == Buff.buffType.NEGATIVE)   text.hardlight(CharSprite.NEGATIVE);
				text.alpha(0.7f);

				text.text(iconText);
				text.measure();
			}
		}

		@Override
		protected void layout() {
			super.layout();
			grey.x = icon.x = this.x + (large ? 0 : 1);
			grey.y = icon.y = this.y + (large ? 0 : 2) + topOffset;

			if (text.width > width()){
				text.scale.set(PixelScene.align(0.5f));
			} else {
				text.scale.set(1f);
			}
			text.x = this.x + width() - text.width() - 1;
			text.y = this.y + width() - text.baseLine() - 2;
		}

		@Override
		protected void onClick() {
			if (buff.icon() != NONE) GameScene.show(new WndInfoBuff(buff));
		}

		@Override
		protected void onPointerDown() {
			//don't affect buff color
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			//don't affect buff color
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(buff.name());
		}
	}
	
	public static void refreshHero() {
		if (heroInstance != null) {
			heroInstance.needsRefresh = true;
		}
	}

	public static void refreshBoss(){
		if (bossInstance != null) {
			bossInstance.needsRefresh = true;
		}
	}

	public static void setBossInstance(BuffIndicator boss){
		bossInstance = boss;
	}
}
