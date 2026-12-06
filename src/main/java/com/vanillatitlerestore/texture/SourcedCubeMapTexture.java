package com.vanillatitlerestore.texture;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.resource.ResourceSource;
import java.io.IOException;
import net.minecraft.client.renderer.texture.CubeMapTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * A {@link CubeMapTexture} that reads its six faces from a configurable
 * {@link ResourceSource} instead of always using the merged pack stack.
 *
 * <p>The texture is registered under the usual
 * {@code minecraft:textures/gui/title/background/panorama} id, so the vanilla
 * cubemap renderer finds it without any change to the rendering code. Only the
 * source of the pixels is different.</p>
 */
public final class SourcedCubeMapTexture extends CubeMapTexture {
	private final ResourceSource source;

	public SourcedCubeMapTexture(Identifier location, ResourceSource source) {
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
			// Fall back to the normal (pack-aware) behaviour so a broken or
			// incomplete source shows the regular panorama instead of crashing.
			VanillaTitleRestore.LOGGER.warn("Falling back to the resource pack panorama", exception);
			return super.loadContents(resourceManager);
		}
	}
}
