package com.vanillatitlerestore.texture;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.config.Config;
import com.vanillatitlerestore.resource.ResourceSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Panorama;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/**
 * Registers the panorama textures and keeps them in sync with the config file.
 *
 * <p>Textures are only replaced, never re-rendered: the vanilla cubemap and its
 * overlay keep using their original ids, so the vanilla render code, rotation,
 * scaling and layout are left completely untouched. Which pack the pixels come
 * from is decided by the configured {@link ResourceSource}.</p>
 */
public final class TextureRestorer {
	/** Base id of the six cubemap faces, as used by {@code GuiRenderer}. */
	public static final Identifier PANORAMA =
		Identifier.withDefaultNamespace("textures/gui/title/background/panorama");

	private static boolean initialised;
	private static ResourceSource panoramaSource = ResourceSource.VANILLA;
	private static ResourceSource overlaySource = ResourceSource.VANILLA;

	private TextureRestorer() {
	}

	/**
	 * Registers the panorama textures. Called from the vanilla registration hook,
	 * i.e. before the initial resource reload, so the textures are loaded by that
	 * reload.
	 */
	public static void registerPanoramaTextures(TextureManager textureManager, Identifier panorama) {
		Config config = VanillaTitleRestore.config();
		panoramaSource = panoramaSource(config);
		overlaySource = overlaySource(config);

		textureManager.register(panorama, new SourcedCubeMapTexture(panorama, panoramaSource));
		textureManager.register(Panorama.PANORAMA_OVERLAY, new SourcedSimpleTexture(Panorama.PANORAMA_OVERLAY, overlaySource));
		initialised = true;
	}

	/**
	 * Applies config changes made while the game is running. Only touches the
	 * texture manager when a source actually changed; must run on the render
	 * thread (it uploads textures).
	 */
	public static void refresh() {
		Minecraft minecraft = Minecraft.getInstance();
		TextureManager textureManager = minecraft.getTextureManager();
		Config config = VanillaTitleRestore.config();
		ResourceSource panorama = panoramaSource(config);
		ResourceSource overlay = overlaySource(config);

		if (!initialised) {
			registerPanoramaTextures(textureManager, PANORAMA);
			upload(textureManager, PANORAMA);
			upload(textureManager, Panorama.PANORAMA_OVERLAY);
			return;
		}

		if (!panorama.equals(panoramaSource)) {
			textureManager.register(PANORAMA, new SourcedCubeMapTexture(PANORAMA, panorama));
			upload(textureManager, PANORAMA);
			panoramaSource = panorama;
		}

		if (!overlay.equals(overlaySource)) {
			textureManager.register(Panorama.PANORAMA_OVERLAY, new SourcedSimpleTexture(Panorama.PANORAMA_OVERLAY, overlay));
			upload(textureManager, Panorama.PANORAMA_OVERLAY);
			overlaySource = overlay;
		}
	}

	private static ResourceSource panoramaSource(Config config) {
		return config.panorama.enabled ? ResourceSource.from(config.panorama.textureSource) : ResourceSource.FOLLOW;
	}

	private static ResourceSource overlaySource(Config config) {
		return config.panorama.enabled && config.panorama.restoreOverlay
			? ResourceSource.from(config.panorama.overlaySource)
			: ResourceSource.FOLLOW;
	}

	private static void upload(TextureManager textureManager, Identifier location) {
		if (!(textureManager.getTexture(location) instanceof ReloadableTexture texture)) {
			return;
		}

		try {
			texture.apply(texture.loadContents(Minecraft.getInstance().getResourceManager()));
		} catch (Exception exception) {
			VanillaTitleRestore.LOGGER.warn("Failed to load {}", location, exception);
		}
	}
}
