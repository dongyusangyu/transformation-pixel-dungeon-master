package com.shatteredpixel.shatteredpixeldungeon;

import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The player's one-time choice for a new-cycle run. IDs are independent of dungeon challenge masks. */
public final class NewCycleChallenges {
	public enum Option {
		// Tower_Challenge_icons.png reserves slot 1. Slots stay with their IDs when rows move.
		CHAMPION_ENEMIES("champion_enemies", 0),
		NO_FOOD("no_food", 2),
		NO_ARMOR("no_armor", 3),
		NO_HEALING("no_healing", 4),
		NO_HERBALISM("no_herbalism", 5),
		SWARM_INTELLIGENCE("swarm_intelligence", 6),
		DARKNESS("darkness", 7),
		NO_SCROLLS("no_scrolls", 8),
		COGNITIVE_ANOMALY("cognitive_anomaly", 9);

		private final String id;
		private final int iconIndex;

		Option(String id, int iconIndex) {
			this.id = id;
			this.iconIndex = iconIndex;
		}

		public int iconIndex() {
			return iconIndex;
		}

		public String id() {
			return id;
		}

		public boolean playable() {
			return this != COGNITIVE_ANOMALY;
		}
	}

	private static final String SAVE_KEY = "new_cycle_challenge_ids";
	private static final String VERSIONS_KEY = "new_cycle_challenge_versions";
	private static final int RULE_VERSION = 1;
	private static final List<Option> OPTIONS = Collections.unmodifiableList(Arrays.asList(Option.values()));
	private static final NewCycleChallenges UNCONFIGURED = new NewCycleChallenges(false, Collections.emptySet(), null);

	private final boolean configured;
	private final Set<String> ids;
	private final Bundle versions;

	private NewCycleChallenges(boolean configured, Collection<String> ids, Bundle versions) {
		this.configured = configured;
		this.ids = Collections.unmodifiableSet(new LinkedHashSet<>(ids));
		this.versions = versions;
	}

	public static List<Option> options() {
		return OPTIONS;
	}

	public static NewCycleChallenges unconfigured() {
		return UNCONFIGURED;
	}

	public NewCycleChallenges confirm(Collection<String> selection) {
		if (confirmed()) throw new IllegalStateException("New-cycle challenges already confirmed");
		Set<String> chosen = new LinkedHashSet<>();
		Bundle confirmedVersions = new Bundle();
		for (Option option : OPTIONS) {
			if (option.playable() && selection.contains(option.id)) {
				chosen.add(option.id);
				confirmedVersions.put(option.id, RULE_VERSION);
			}
		}
		if (!chosen.containsAll(selection)) throw new IllegalArgumentException("Unavailable new-cycle challenge");
		for (String id : ids) {
			if (!playable(id)) chosen.add(id);
		}
		return new NewCycleChallenges(true, chosen, confirmedVersions);
	}

	public boolean configured() {
		return configured;
	}

	public boolean confirmed() {
		return versions != null;
	}

	public static Option find(String id) {
		for (Option option : OPTIONS) {
			if (option.id.equals(id)) return option;
		}
		return null;
	}

	public static boolean playable(String id) {
		Option option = find(id);
		return option != null && option.playable();
	}

	public boolean active(Option option) {
		return option.playable() && hasSupportedVersion(option.id);
	}

	public boolean active(String id) {
		return playable(id) && hasSupportedVersion(id);
	}

	private boolean hasSupportedVersion(String id) {
		if (!confirmed() || !ids.contains(id)) return false;
		Number version = versions.getTyped(id, Number.class);
		return (version instanceof Integer || version instanceof Long) && version.longValue() == RULE_VERSION;
	}

	public int activeCount() {
		int count = 0;
		for (Option option : OPTIONS) {
			if (active(option)) count++;
		}
		return count;
	}

	public Set<String> ids() {
		return ids;
	}

	public boolean contains(String id) {
		return ids.contains(id);
	}

	void store(Bundle bundle) {
		if (configured) {
			bundle.put(SAVE_KEY, ids.toArray(new String[0]));
		} else {
			bundle.remove(SAVE_KEY);
		}
		if (confirmed()) {
			bundle.put(VERSIONS_KEY, versions);
		} else {
			bundle.remove(VERSIONS_KEY);
		}
	}

	static NewCycleChallenges restore(Bundle bundle) {
		if (!bundle.contains(SAVE_KEY)) return UNCONFIGURED;
		String[] saved = bundle.getStringArray(SAVE_KEY);
		if (saved == null) throw new IllegalArgumentException("Invalid new-cycle challenge list");
		// A later release may have added options. Preserve their IDs when resaving.
		Bundle versions = bundle.contains(VERSIONS_KEY) ? bundle.getBundle(VERSIONS_KEY) : null;
		if (versions != null && versions.isNull()) throw new IllegalArgumentException("Invalid new-cycle challenge versions");
		return new NewCycleChallenges(true, Arrays.asList(saved), versions);
	}
}
