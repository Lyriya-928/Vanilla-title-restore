package com.vanillatitlerestore.mixin;

import com.vanillatitlerestore.VanillaTitleRestore;
import com.vanillatitlerestore.config.Colors;
import com.vanillatitlerestore.config.Config;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Re-colours the splash text without touching its position, rotation, scaling,
 * fade animation or random text: only the {@link Component} handed to the text
 * renderer is replaced with a coloured copy.
 */
@Mixin(SplashRenderer.class)
public abstract class SplashRendererMixin {
	@ModifyArg(
		method = "extractRenderState",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/ActiveTextCollector;accept(Lnet/minecraft/client/gui/TextAlignment;IILnet/minecraft/client/gui/ActiveTextCollector$Parameters;Lnet/minecraft/network/chat/Component;)V"
		),
		index = 4
	)
	private Component vanillaTitleRestore$colourSplash(Component splash) {
		Config config = VanillaTitleRestore.config();
		if (!config.splashText.enabled) {
			return splash;
		}

		int colour = Colors.parse(config.splashText.color, Colors.VANILLA_YELLOW);
		return splash.copy().withStyle(style -> style.withColor(colour));
	}
}
