package com.vanillatitlerestore.mixin;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Restores the vanilla background blur for menus shown on top of the panorama.
 *
 * <p>Vanilla requests that blur pass once per frame in
 * {@code extractBackground}; a UI overhaul that replaces the background can
 * drop it. This hook re-adds the pass, but only when vanilla would have blurred
 * as well (same screen kind, same "Menu Background Blurriness" setting) and only
 * when nothing has blurred this frame yet, so a vanilla client is unaffected.</p>
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	@Shadow
	@Final
	protected Minecraft minecraft;

	@Inject(method = "extractBackground", at = @At("TAIL"))
	private void vanillaTitleRestore$restoreBackgroundBlur(
		GuiGraphicsExtractor graphics,
		int mouseX,
		int mouseY,
		float partialTick,
		CallbackInfo callbackInfo
	) {
		Config config = VanillaTitleRestore.config();

		if (!config.panorama.enabled || !config.panorama.restoreBlur) {
			return;
		}

		// Only screens rendered over the panorama are affected; the title screen
		// itself draws no blur in vanilla either.
		if (this.minecraft.level != null || (Object) this instanceof TitleScreen) {
			return;
		}

		if (this.minecraft.options.getMenuBackgroundBlurriness() < 1) {
			return;
		}

		GuiRenderState renderState = ((GuiGraphicsExtractorAccessor) graphics).vanillaTitleRestore$guiRenderState();
		if (((GuiRenderStateAccessor) renderState).vanillaTitleRestore$firstStratumAfterBlur() != Integer.MAX_VALUE) {
			return;
		}

		graphics.blurBeforeThisStratum();
	}
}
