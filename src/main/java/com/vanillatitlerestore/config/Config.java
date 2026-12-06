package com.vanillatitlerestore.config;

/**
 * Plain JSON model of {@code config/vanilla-title-restore.json}.
 *
 * <p>Gson fills the fields by name, so unknown entries in the file are simply
 * ignored and missing entries keep the defaults below. The two
 * {@code restoreTexture} / {@code restoreOverlay} booleans are kept so files
 * written by older versions of the mod stay valid; they are only used to
 * migrate a file that has no {@code textureSource} / {@code overlaySource} yet
 * (see {@code ConfigManager}).</p>
 */
public final class Config {
	public SplashText splashText = new SplashText();
	public Panorama panorama = new Panorama();

	public Config copy() {
		Config copy = new Config();
		copy.splashText = this.splashText.copy();
		copy.panorama = this.panorama.copy();
		return copy;
	}

	/**
	 * Keeps the legacy booleans in sync so an older build of the mod can still
	 * make sense of a file written by this one. The modern source fields always
	 * take precedence when they are present.
	 */
	public void syncLegacyFlags() {
		this.panorama.restoreTexture = this.panorama.textureSource.mode() == SourceMode.VANILLA;
	}

	public static final class SplashText {
		/** Restores the vanilla splash text (vanilla text list + vanilla yellow). */
		public boolean enabled = true;
		/** Hex colour of the splash text, either {@code #RRGGBB} or {@code #AARRGGBB}. */
		public String color = "#FFFF00";
		/** Resource source of {@code texts/splashes.txt}. */
		public Source source = new Source();

		public SplashText copy() {
			SplashText copy = new SplashText();
			copy.enabled = this.enabled;
			copy.color = this.color;
			copy.source = this.source.copy();
			return copy;
		}
	}

	public static final class Panorama {
		/** Master switch for every panorama restoration. */
		public boolean enabled = true;
		/** Legacy mirror of {@code textureSource}; see {@link Config#syncLegacyFlags()}. */
		public boolean restoreTexture = true;
		/** Restores the vanilla background overlay. */
		public boolean restoreOverlay = true;
		/** Keeps the vanilla background blur on menus shown over the panorama. */
		public boolean restoreBlur = true;
		/** Resource source of the six cubemap faces. */
		public Source textureSource = new Source();
		/** Resource source of {@code panorama_overlay.png}. */
		public Source overlaySource = new Source();

		public Panorama copy() {
			Panorama copy = new Panorama();
			copy.enabled = this.enabled;
			copy.restoreTexture = this.restoreTexture;
			copy.restoreOverlay = this.restoreOverlay;
			copy.restoreBlur = this.restoreBlur;
			copy.textureSource = this.textureSource.copy();
			copy.overlaySource = this.overlaySource.copy();
			return copy;
		}
	}

	/**
	 * A resource source: a mode plus the pack id used when the mode is
	 * {@link SourceMode#SPECIFIC_PACK}.
	 */
	public static final class Source {
		public String mode = SourceMode.VANILLA.name();
		public String pack = "";

		public Source() {
		}

		public Source(String mode, String pack) {
			this.mode = mode;
			this.pack = pack;
		}

		public SourceMode mode() {
			return SourceMode.fromString(this.mode);
		}

		public Source copy() {
			return new Source(this.mode, this.pack);
		}
	}
}
