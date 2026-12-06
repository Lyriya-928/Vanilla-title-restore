package com.vanillatitlerestore.config;

/**
 * Small helper for parsing the {@code "#RRGGBB"} / {@code "#AARRGGBB"} colours
 * used by the config file.
 */
public final class Colors {
	/** The vanilla splash text colour ({@code -256} as an ARGB int). */
	public static final int VANILLA_YELLOW = 0xFFFFFF00;

	private Colors() {
	}

	/**
	 * Parses a hex colour. A leading {@code #} or {@code 0x} is optional.
	 *
	 * @param value    the raw config value, may be {@code null}
	 * @param fallback value returned when the input cannot be parsed
	 * @return the colour as an ARGB int (alpha {@code 0xFF} when no alpha was given)
	 */
	public static int parse(String value, int fallback) {
		if (value == null) {
			return fallback;
		}

		String text = value.trim();
		if (text.startsWith("#")) {
			text = text.substring(1);
		} else if (text.startsWith("0x") || text.startsWith("0X")) {
			text = text.substring(2);
		}

		try {
			if (text.length() == 6) {
				return 0xFF000000 | Integer.parseInt(text, 16);
			}

			if (text.length() == 8) {
				return (int) Long.parseLong(text, 16);
			}
		} catch (NumberFormatException ignored) {
			// Fall through to the default value below.
		}

		return fallback;
	}

	/**
	 * Formats an ARGB colour back into the config notation. Fully opaque colours
	 * are written as {@code #RRGGBB}, translucent ones as {@code #AARRGGBB}.
	 */
	public static String toHex(int argb) {
		int alpha = argb >>> 24;

		if (alpha == 0xFF) {
			return String.format("#%06X", argb & 0xFFFFFF);
		}

		return String.format("#%08X", argb & 0xFFFFFFFFL);
	}
}
