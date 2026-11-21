package snownee.textanimator;

import org.jetbrains.annotations.NotNull;

public enum TypewriterMode {
	BY_CHAR("byChar"), BY_WORD("byWord");

	private static final TypewriterMode[] BY_ID = values();
	private final String key;

	TypewriterMode(String key) {
		this.key = "options.textanimator.typewriterMode." + key;
	}

	public static TypewriterMode byId(int i) {
		return BY_ID[i];
	}

	public int getId() {
		return ordinal();
	}

	public @NotNull String getKey() {
		return key;
	}
}
