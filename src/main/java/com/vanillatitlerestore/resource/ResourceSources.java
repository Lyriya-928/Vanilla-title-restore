package com.vanillatitlerestore.resource;

import com.vanillatitlerestore.VanillaTitleRestore;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Access to the currently enabled resource packs.
 *
 * <p>Reading a specific pack's files directly (instead of reordering the pack
 * stack) keeps the visual result deterministic: only the selected category is
 * taken from that pack, everything else keeps following the normal pack
 * priority.</p>
 */
public final class ResourceSources {
	/** Id of the built-in pack, which is exposed as {@link com.vanillatitlerestore.config.SourceMode#VANILLA}. */
	public static final String VANILLA_PACK_ID = "vanilla";

	private ResourceSources() {
	}

	/** @return the enabled resource packs, lowest priority first, without the vanilla pack */
	public static List<Pack> enabledPacks() {
		Minecraft minecraft = Minecraft.getInstance();

		if (minecraft == null) {
			return List.of();
		}

		List<Pack> packs = new ArrayList<>();

		for (Pack pack : minecraft.getResourcePackRepository().getSelectedPacks()) {
			if (isSelectable(pack)) {
				packs.add(pack);
			}
		}

		return packs;
	}

	/**
	 * Whether a pack should be offered in the config screen.
	 *
	 * <p>Fabric registers every mod that ships assets as an automatically enabled
	 * resource pack whose title is {@code Fabric Mod "..."}. Those entries appear
	 * in {@code getSelectedPacks()} but are not resource packs the user selected,
	 * so they must not show up in the pack selector.</p>
	 */
	private static boolean isSelectable(Pack pack) {
		if (VANILLA_PACK_ID.equals(pack.getId())) {
			return false;
		}

		if (isFabricProvided(pack)) {
			return false;
		}

		return true;
	}

	private static boolean isFabricProvided(Pack pack) {
		try {
			// Fabric's mod packs and built-in packs use their own PackSource
			// implementation from the net.fabricmc packages; vanilla packs do not.
			if (pack.getPackSource().getClass().getName().startsWith("net.fabricmc.")) {
				return true;
			}
		} catch (RuntimeException ignored) {
			// Fall through to the id based check below.
		}

		try {
			// Fabric mod packs are named after the mod id.
			return FabricLoader.getInstance().getModContainer(pack.getId()).isPresent();
		} catch (RuntimeException ignored) {
			return false;
		}
	}

	/** @return the ids of {@link #enabledPacks()}, used to keep the config screen up to date */
	public static List<String> enabledPackIds() {
		List<Pack> packs = enabledPacks();
		List<String> ids = new ArrayList<>(packs.size());

		for (Pack pack : packs) {
			ids.add(pack.getId());
		}

		return ids;
	}

	/**
	 * Builds a resource manager that only contains the given pack.
	 *
	 * @return the manager, or {@code null} when the pack is not enabled (or
	 *         cannot be opened), in which case callers fall back to the normal
	 *         pack priority
	 */
	public static ResourceManager pack(String packId) {
		if (packId == null || packId.isBlank()) {
			return null;
		}

		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null) {
			return null;
		}

		Pack pack;
		boolean selected;

		try {
			selected = minecraft.getResourcePackRepository().getSelectedIds().contains(packId);
			pack = selected ? minecraft.getResourcePackRepository().getPack(packId) : null;
		} catch (RuntimeException exception) {
			// The pack repository can be mid-reload while textures are loading.
			return null;
		}

		Method open = PackOpen.METHOD;

		if (pack == null || open == null) {
			return null;
		}

		FallbackResourceManager manager = new FallbackResourceManager(PackType.CLIENT_RESOURCES, "minecraft");

		try {
			Object opened = open.invoke(pack);

			// 26.3 returns a stream of pack layers, 26.1/26.2 return the pack itself.
			if (opened instanceof PackResources resources) {
				manager.push(resources);
			} else if (opened instanceof Stream<?> stream) {
				stream.filter(PackResources.class::isInstance)
					.map(PackResources.class::cast)
					.forEach(manager::push);
			} else {
				return null;
			}
		} catch (ReflectiveOperationException exception) {
			VanillaTitleRestore.LOGGER.warn("Could not read resource pack {}", packId, exception);
			return null;
		}

		return manager;
	}

	/** Lazily resolved because {@code Pack#open()} changed its return type in 26.3. */
	private static final class PackOpen {
		private static final Method METHOD = find();

		private static Method find() {
			try {
				return Pack.class.getMethod("open");
			} catch (NoSuchMethodException | SecurityException ignored) {
				return null;
			}
		}
	}
}
