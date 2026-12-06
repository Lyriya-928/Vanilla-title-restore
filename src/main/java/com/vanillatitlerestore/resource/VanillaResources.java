package com.vanillatitlerestore.resource;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Gives access to a {@link ResourceManager} that only contains the vanilla
 * resource pack, i.e. the unmodified base assets shipped with the game.
 *
 * <p>Reading through this manager makes the restored title screen immune to
 * resource packs that replace {@code assets/minecraft/textures/gui/title/...}
 * with their own images. Nothing is copied or redistributed: the bytes are
 * loaded from the game installation at runtime.</p>
 *
 * <p>{@code VanillaPackResources} changed shape between the supported game
 * versions (it used to be a {@code PackResources}, it now exposes
 * {@code asResourceManager()}), so the accessor is resolved reflectively. That
 * keeps one single JAR working on 26.1, 26.2 and 26.3.</p>
 */
public final class VanillaResources {
	private static volatile ResourceManager cached;

	private VanillaResources() {
	}

	/**
	 * @return a read-only resource manager for the vanilla pack
	 */
	public static ResourceManager get() {
		ResourceManager manager = cached;

		if (manager == null) {
			synchronized (VanillaResources.class) {
				manager = cached;

				if (manager == null) {
					manager = create();
					cached = manager;
				}
			}
		}

		return manager;
	}

	private static ResourceManager create() {
		Object vanillaPack = Minecraft.getInstance().getVanillaPackResources();

		// 26.3+: VanillaPackResources wraps the pack layers, ask it for a manager.
		Method asResourceManager = findMethod(vanillaPack.getClass(), "asResourceManager");
		if (asResourceManager != null) {
			try {
				return (ResourceManager) asResourceManager.invoke(vanillaPack);
			} catch (ReflectiveOperationException exception) {
				throw new IllegalStateException("Failed to open the vanilla resource pack", exception);
			}
		}

		// 26.1 / 26.2: VanillaPackResources is itself the full pack.
		FallbackResourceManager manager = new FallbackResourceManager(PackType.CLIENT_RESOURCES, "minecraft");
		manager.push((PackResources) vanillaPack);
		return manager;
	}

	private static Method findMethod(Class<?> type, String name) {
		try {
			return type.getMethod(name);
		} catch (NoSuchMethodException | SecurityException ignored) {
			return null;
		}
	}
}
