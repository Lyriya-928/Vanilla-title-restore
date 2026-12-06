package com.vanillatitlerestore.mixin;

import com.vanillatitlerestore.texture.TextureRestorer;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies config edits made while the game is running the next time the main
 * menu is opened. On a clean start this is a cheap no-op.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private void vanillaTitleRestore$refreshTextures(CallbackInfo callbackInfo) {
		TextureRestorer.refresh();
	}
}
