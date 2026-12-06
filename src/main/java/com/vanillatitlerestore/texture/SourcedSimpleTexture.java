package com.vanillatitlerestore.texture;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.resource.ResourceSource;
import java.io.IOException;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A {@link SimpleTexture} that reads its image from a configurable
 * {@link ResourceSource}. Used for {@code panorama_overlay.png}.
 */
public final class SourcedSimpleTexture extends SimpleTexture {
	private final ResourceSource source;

	public SourcedSimpleTexture(Identifier location, ResourceSource source) {
		super(location);
		this.source = source;
	}

	@Override
	public TextureContents loadContents(ResourceManager resourceManager) throws IOException {
		ResourceManager manager = this.source.resolve(resourceManager);

		if (manager == resourceManager) {
			return super.loadContents(resourceManager);
		}

		try {
			return super.loadContents(manager);
		} catch (Exception exception) {
			VanillaTitleRestore.LOGGER.warn("Falling back to the resource pack texture {}", resourceId(), exception);
			return super.loadContents(resourceManager);
		}
	}
}
