package com.vanillatitlerestore.config;

/**
 * Where a restored resource category is read from.
 */
public enum SourceMode {
	/** Always read the unmodified Minecraft resource pack. */
	VANILLA,
	/** Use the normal resource pack priority (the merged resource manager). */
	FOLLOW,
	/** Read one specific, currently enabled resource pack. */
	SPECIFIC_PACK;

	/**
	 * Lenient parser for the JSON value: case-insensitive and falling back to
	 * {@link #VANILLA} instead of failing on a typo.
	 */
	public static SourceMode fromString(String value) {
		if (value != null) {
			String trimmed = value.trim();

			for (SourceMode mode : values()) {
				if (mode.name().equalsIgnoreCase(trimmed)) {
					return mode;
				}
			}
		}

		return VANILLA;
	}
}
