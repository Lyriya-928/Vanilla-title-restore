package com.vanillatitlerestore.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.vanillatitlerestore.VanillaTitleRestore;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Loads, creates, saves and hot-reloads {@code config/vanilla-title-restore.json}.
 *
 * <p>The file is checked for changes at most once per second, so editing it
 * while the game is running takes effect without a restart (textures are
 * swapped the next time the main menu is opened, the splash colour applies
 * immediately).</p>
 */
public final class ConfigManager {
	private static final String FILE_NAME = "vanilla-title-restore.json";
	private static final long CHECK_INTERVAL_MS = 1_000L;
	private static final Gson GSON = new GsonBuilder()
		.setPrettyPrinting()
		.disableHtmlEscaping()
		.create();

	private static volatile Config config = new Config();
	private static volatile boolean loaded;
	private static long lastModified = -1L;
	private static long lastCheck;

	private ConfigManager() {
	}

	/**
	 * Returns the active configuration, creating or reloading the file when
	 * needed. Safe to call from any thread; the returned object is replaced as a
	 * whole, so callers always see a consistent snapshot.
	 */
	public static Config get() {
		if (!loaded) {
			load();
		} else {
			checkForChanges();
		}

		return config;
	}

	/** Creates the default file (if missing) and reads it. */
	public static synchronized void load() {
		Path path = path();

		try {
			if (Files.notExists(path)) {
				Files.createDirectories(path.getParent());
				writeDefault(path);
			}

			config = read(path);
			lastModified = Files.getLastModifiedTime(path).toMillis();
		} catch (Exception exception) {
			VanillaTitleRestore.LOGGER.warn("Could not read {}, using default settings", path, exception);
			config = new Config();
			lastModified = -1L;
		} finally {
			loaded = true;
			lastCheck = System.currentTimeMillis();
		}
	}

	/** Writes the given configuration to disk and makes it the active one. */
	public static synchronized void save(Config newConfig) {
		Path path = path();

		try {
			Files.createDirectories(path.getParent());
			newConfig.syncLegacyFlags();

			try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
				GSON.toJson(newConfig, writer);
			}

			config = newConfig;
			loaded = true;
			lastModified = Files.getLastModifiedTime(path).toMillis();
			lastCheck = System.currentTimeMillis();
			VanillaTitleRestore.LOGGER.info("Saved {}", path.getFileName());
		} catch (IOException exception) {
			VanillaTitleRestore.LOGGER.error("Could not save {}", path, exception);
		}
	}

	private static synchronized void checkForChanges() {
		long now = System.currentTimeMillis();
		if (now - lastCheck < CHECK_INTERVAL_MS) {
			return;
		}

		lastCheck = now;
		Path path = path();

		if (Files.notExists(path)) {
			// Deleted while playing: recreate the default file instead of spamming
			// warnings once per second.
			load();
			return;
		}

		try {
			long modified = Files.getLastModifiedTime(path).toMillis();
			if (modified == lastModified) {
				return;
			}

			config = read(path);
			lastModified = modified;
			VanillaTitleRestore.LOGGER.info("Reloaded {}", path.getFileName());
		} catch (Exception exception) {
			// A broken or half-written file must never crash the game.
			VanillaTitleRestore.LOGGER.warn("Could not reload {}, using default settings", path, exception);
			config = new Config();
			lastModified = -1L;
		}
	}

	private static Config read(Path path) throws IOException {
		try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			return migrate(root, sanitize(GSON.fromJson(root, Config.class)));
		}
	}

	/**
	 * Adds the new resource source settings to files written by older versions.
	 * A missing source is derived from the old restore booleans, so
	 * {@code "restoreTexture": false} keeps meaning "follow the resource packs".
	 */
	private static Config migrate(JsonObject root, Config config) {
		if (!hasSectionKey(root, "panorama", "textureSource")) {
			config.panorama.textureSource = new Config.Source(
				config.panorama.restoreTexture ? SourceMode.VANILLA.name() : SourceMode.FOLLOW.name(), "");
		}

		if (!hasSectionKey(root, "panorama", "overlaySource")) {
			config.panorama.overlaySource = new Config.Source(
				config.panorama.restoreOverlay ? SourceMode.VANILLA.name() : SourceMode.FOLLOW.name(), "");
		}

		if (!hasSectionKey(root, "splashText", "source")) {
			config.splashText.source = new Config.Source(SourceMode.VANILLA.name(), "");
		}

		return config;
	}

	private static boolean hasSectionKey(JsonObject root, String section, String key) {
		JsonElement element = root.get(section);
		return element != null && element.isJsonObject() && element.getAsJsonObject().has(key);
	}

	private static Config sanitize(Config parsed) {
		Config result = parsed == null ? new Config() : parsed;

		if (result.splashText == null) {
			result.splashText = new Config.SplashText();
		}

		if (result.panorama == null) {
			result.panorama = new Config.Panorama();
		}

		if (result.splashText.color == null) {
			result.splashText.color = new Config.SplashText().color;
		}

		result.splashText.source = sanitizeSource(result.splashText.source);
		result.panorama.textureSource = sanitizeSource(result.panorama.textureSource);
		result.panorama.overlaySource = sanitizeSource(result.panorama.overlaySource);
		return result;
	}

	private static Config.Source sanitizeSource(Config.Source source) {
		if (source == null) {
			return new Config.Source();
		}

		if (source.mode == null) {
			source.mode = SourceMode.VANILLA.name();
		}

		if (source.pack == null) {
			source.pack = "";
		}

		return source;
	}

	private static void writeDefault(Path path) throws IOException {
		try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
			GSON.toJson(new Config(), writer);
		}

		VanillaTitleRestore.LOGGER.info("Created default config at {}", path);
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}
}
