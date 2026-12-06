package com.vanillatitlerestore;

import com.vanillatitlerestore.config.Config;
import com.vanillatitlerestore.config.ConfigManager;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entry point of Vanilla Title Restore.
 *
 * <p>The mod is deliberately tiny: it only swaps the title screen textures for
 * ones that are read straight from the vanilla resource pack and adjusts the
 * splash text colour. Everything else (cubemap rotation, splash animation,
 * layout, ...) keeps running through the untouched vanilla code paths.</p>
 */
public final class VanillaTitleRestore implements ClientModInitializer {
	public static final String MOD_ID = "vanilla_title_restore";
	public static final Logger LOGGER = LoggerFactory.getLogger("Vanilla Title Restore");

	@Override
	public void onInitializeClient() {
		// Creates the default file on first launch and loads an existing one.
		ConfigManager.load();
	}

	/**
	 * @return the currently active configuration, reloading the JSON file
	 *         automatically when it changed on disk.
	 */
	public static Config config() {
		return ConfigManager.get();
	}
}
