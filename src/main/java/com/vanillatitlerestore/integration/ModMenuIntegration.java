package com.vanillatitlerestore.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import com.vanillatitlerestore.client.ConfigScreen;

/**
 * Optional Mod Menu entry point. Fabric only loads this class when Mod Menu is
 * installed, so the mod keeps working without it.
 */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return ConfigScreen::new;
	}
}
