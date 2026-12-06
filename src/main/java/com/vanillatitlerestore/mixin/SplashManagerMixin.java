package com.vanillatitlerestore.mixin;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.config.Config;
import com.vanillatitlerestore.resource.ResourceSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes {@link SplashManager} read {@code texts/splashes.txt} from the
 * configured {@link ResourceSource}, so the original random splash texts can
 * survive resource packs that replace or empty that file.
 */
@Mixin(SplashManager.class)
public abstract class SplashManagerMixin {
	@Redirect(
		method = "prepare",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/Minecraft;getResourceManager()Lnet/minecraft/server/packs/resources/ResourceManager;"
		)
	)
	private ResourceManager vanillaTitleRestore$splashResourceManager(Minecraft minecraft) {
		Config config = VanillaTitleRestore.config();

		if (!config.splashText.enabled) {
			return minecraft.getResourceManager();
		}

		return ResourceSource.from(config.splashText.source).resolve(minecraft.getResourceManager());
	}
}
