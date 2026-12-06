package com.vanillatitlerestore.resource;

import com.vanillatitlerestore.config.Config;
import com.vanillatitlerestore.config.SourceMode;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A resolved resource source: the mode plus the pack id used for
 * {@link SourceMode#SPECIFIC_PACK}.
 */
public record ResourceSource(SourceMode mode, String packId) {
	public static final ResourceSource VANILLA = new ResourceSource(SourceMode.VANILLA, "");
	public static final ResourceSource FOLLOW = new ResourceSource(SourceMode.FOLLOW, "");

	public static ResourceSource from(Config.Source source) {
		if (source == null) {
			return VANILLA;
		}

		SourceMode mode = source.mode();
		String pack = mode == SourceMode.SPECIFIC_PACK && source.pack != null ? source.pack : "";
		return new ResourceSource(mode, pack);
	}

	/**
	 * @param fallback the normal, pack-aware resource manager
	 * @return the manager to read this category from; never {@code null}
	 */
	public ResourceManager resolve(ResourceManager fallback) {
		return switch (this.mode) {
			case VANILLA -> VanillaResources.get();
			case FOLLOW -> fallback;
			case SPECIFIC_PACK -> {
				ResourceManager manager = ResourceSources.pack(this.packId);
				yield manager != null ? manager : fallback;
			}
		};
	}
}
