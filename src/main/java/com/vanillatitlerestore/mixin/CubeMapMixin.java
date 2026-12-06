package com.vanillatitlerestore.mixin;

import com.vanillatitlerestore.texture.TextureRestorer;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Takes over the panorama texture registration so the mod can point the
 * cubemap at its vanilla-only texture instead of the pack-aware one.
 */
@Mixin(CubeMap.class)
public abstract class CubeMapMixin {
	@Shadow
	@Final
	private Identifier location;

	@Inject(method = "registerTextures", at = @At("HEAD"), cancellable = true)
	private void vanillaTitleRestore$registerTextures(TextureManager textureManager, CallbackInfo callbackInfo) {
		TextureRestorer.registerPanoramaTextures(textureManager, this.location);
		callbackInfo.cancel();
	}
}
