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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;


public abstract class SecretRoom extends SpecialRoom {
	
	
	private static final ArrayList<Class<? extends SecretRoom>> ALL_SECRETS = new ArrayList<>( Arrays.asList(
			SecretGardenRoom.class, SecretLaboratoryRoom.class, SecretLibraryRoom.class,
			SecretLarderRoom.class, SecretWellRoom.class, SecretRunestoneRoom.class,
			SecretArtilleryRoom.class, SecretChestChasmRoom.class, SecretHoneypotRoom.class,
			SecretHoardRoom.class, SecretMazeRoom.class, SecretSummoningRoom.class));
	
	public static ArrayList<Class<? extends SecretRoom>> runSecrets = new ArrayList<>();

	//this is the number of secret rooms per region (whole value),
	// plus the chance for an extra secret room (fractional value)
	private static float[] baseRegionSecrets = new float[]{2f, 2.25f, 2.5f, 2.75f, 3.0f};
	private static int[] regionSecretsThisRun = new int[5];
	
	public static void initForRun(){
		State state = initialState(null);
		runSecrets = state.run;
		regionSecretsThisRun = state.remaining;
	}
	
	public static int secretsForFloor(int depth){
		return currentState().secretsForFloor(depth, null);
	}

	public static SecretRoom createRoom(){
		return Reflection.newInstance(currentState().nextRoom(null));
	}

	/** Local hidden-room queue and regional quota state. */
	public static final class State {
		private final ArrayList<Class<? extends SecretRoom>> run;
		private final int[] remaining;

		private State(ArrayList<Class<? extends SecretRoom>> run, int[] remaining) {
			this.run = run;
			this.remaining = remaining;
		}

		public State copy() {
			return new State(new ArrayList<>(run), remaining.clone());
		}

		public int secretsForFloor(int depth, java.util.Random generator) {
			if (depth == 1) return 0;
			int region = depth / 5;
			int floorsLeft = 5 - depth % 5;
			float secrets;
			if (floorsLeft == 0) {
				secrets = remaining[region];
			} else {
				secrets = remaining[region] / (float) floorsLeft;
				float roll = generator == null ? Random.Float() : generator.nextFloat();
				secrets = roll < secrets % 1f ? (float) Math.ceil(secrets) : (float) Math.floor(secrets);
			}
			remaining[region] -= (int) secrets;
			return (int) secrets;
		}

		public Class<? extends SecretRoom> nextRoom(java.util.Random generator) {
			if (run.isEmpty()) throw new IllegalStateException("No eligible secret rooms");
			int index = Random.chances(new float[]{6, 3, 1}, generator);
			while (index >= run.size()) index--;
			Class<? extends SecretRoom> type = run.remove(index);
			run.add(type);
			return type;
		}
	}

	public static State initialState(java.util.Random generator) {
		int[] remaining = new int[baseRegionSecrets.length];
		for (int i = 0; i < remaining.length; i++) {
			remaining[i] = (int) baseRegionSecrets[i];
			float roll = generator == null ? Random.Float() : generator.nextFloat();
			if (roll < baseRegionSecrets[i] % 1f) remaining[i]++;
		}
		ArrayList<Class<? extends SecretRoom>> run = new ArrayList<>(ALL_SECRETS);
		if (generator == null) Random.shuffle(run); else Collections.shuffle(run, generator);
		return new State(run, remaining);
	}

	private static State currentState() {
		return new State(runSecrets, regionSecretsThisRun);
	}

	public static State snapshotSecrets() {
		return currentState().copy();
	}

	public static void restoreSecrets(State state) {
		State copy = state.copy();
		runSecrets = copy.run;
		regionSecretsThisRun = copy.remaining;
	}
	
	private static final String ROOMS	= "secret_rooms";
	private static final String REGIONS	= "region_secrets";
	
	public static void restoreRoomsFromBundle( Bundle bundle ) {
		runSecrets.clear();
		if (bundle.contains( ROOMS )) {
			for (Class<? extends SecretRoom> type : bundle.getClassArray(ROOMS)) {
				if (type != null) runSecrets.add(type);
			}
			regionSecretsThisRun = bundle.getIntArray(REGIONS);
		} else {
			initForRun();
			ShatteredPixelDungeon.reportException(new Exception("secrets array didn't exist!"));
		}
	}
	
	public static void storeRoomsInBundle( Bundle bundle ) {
		bundle.put( ROOMS, runSecrets.toArray(new Class[0]) );
		bundle.put( REGIONS, regionSecretsThisRun );
	}

}
