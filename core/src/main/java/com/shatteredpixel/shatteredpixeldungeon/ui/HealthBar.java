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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

public class HealthBar extends Component {

	private static final int COLOR_BG	= 0xFFCC0000;
	private static final int COLOR_HP	= 0xFF00EE00;
	private static final int COLOR_SHLD = 0xFFFFFFFF;
	
	private static final int HEIGHT	= 2;
	
	private ColorBlock Bg;
	private ColorBlock Shld;
	private ColorBlock Hp;
	private ColorBlock Dot;
	
	private float health;
	private float shield;
	protected float incomingDOT;
	
	@Override
	protected void createChildren() {
		Bg = new ColorBlock( 1, 1, COLOR_BG );
		add( Bg );

		Shld = new ColorBlock( 1, 1, COLOR_SHLD );
		add( Shld );
		
		Hp = new ColorBlock( 1, 1, COLOR_HP );
		add( Hp );

		Dot = new ColorBlock(1, 1, 0x80000000);
		add(Dot);
		
		height = HEIGHT;
	}
	
	@Override
	protected void layout() {
		
		Bg.x = Shld.x = Hp.x = Dot.x = x;
		Bg.y = Shld.y = Hp.y = Dot.y = y;
		
		Bg.size( width, height );
		
		//logic here rounds up to the nearest pixel
		float pixelWidth = width;
		if (camera() != null) pixelWidth *= camera().zoom;
		if (pixelWidth <= 0) pixelWidth = 1;
		Shld.size( width * (float)Math.ceil(shield * pixelWidth)/pixelWidth, height );
		Hp.size( width * (float)Math.ceil(health * pixelWidth)/pixelWidth, height );
		float dotFraction = clampDamageFraction(health, incomingDOT);
		float dotWidth = width * (float)Math.ceil(dotFraction * pixelWidth) / pixelWidth;
		dotWidth = Math.min(Hp.width(), dotWidth);
		Dot.size(dotWidth, height);
		Dot.x = x + Hp.width() - dotWidth;
		Dot.visible = dotWidth > 0;
	}
	
	public void level( float value ) {
		level( value, 0f, 0f );
	}

	public void level( float health, float shield ){
		level(health, shield, 0f);
	}

	public void level( float health, float shield, float incomingDOT ){
		this.health = health;
		this.shield = shield;
		this.incomingDOT = Math.max(0f, incomingDOT);
		layout();
	}

	public void level(Char c){
		if (c != null) {
			float health = c.HP;
			float shield = c.shielding();
			float max = Math.max(health+shield, c.HT);
			if (max <= 0) {
				level(0, 0, 0);
			} else {
				level(health/max, (health+shield)/max,
						c.estimatedTotalDOTDamage()/max);
			}
		}
	}

	protected int displayedHealthQuarter() {
		return width > 0f && Hp.width() > 0f ? Math.min(4, (int) Math.ceil(4f * Hp.width() / width)) : 0;
	}

	static float clampDamageFraction(float healthFraction, float damageFraction) {
		return Math.max(0f, Math.min(Math.max(0f, healthFraction), damageFraction));
	}
}
