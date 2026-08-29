package dev.kaizer.icetimize;

import com.mojang.blaze3d.platform.InputConstants;
import dev.kaizer.icetimize.gui.IcetimizeScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IcetimizeClient implements ClientModInitializer {
	public static final String MOD_ID = "icetimize";
	public static final Logger LOGGER = LoggerFactory.getLogger("Icetimize");

	private static KeyMapping openMenuKey;
	/** Saved FPS cap so we can restore it after an unfocused period. */
	private static Integer savedFpsCap = null;

	@Override
	public void onInitializeClient() {
		IcetimizeConfig.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.icetimize.open_menu",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_U,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				client.setScreen(new IcetimizeScreen(client.screen));
			}
			tickDynamicFps(client);
			NetworkTuner.tick(client);
		});

		// Make sure we never quit with a temporarily-lowered FPS cap saved to options.txt
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			restoreFpsCap(client);
			IcetimizeConfig.save();
		});

		LOGGER.info("[Icetimize] Loaded. Press U in game to open the menu.");
	}

	private static void tickDynamicFps(Minecraft client) {
		IcetimizeConfig cfg = IcetimizeConfig.get();
		boolean shouldLimit = cfg.enabled && cfg.dynamicFps
				&& client.level != null
				&& !client.isWindowActive();

		if (shouldLimit) {
			if (savedFpsCap == null) {
				savedFpsCap = client.options.framerateLimit().get();
				client.options.framerateLimit().set(cfg.unfocusedFps);
			}
		} else {
			restoreFpsCap(client);
		}
	}

	private static void restoreFpsCap(Minecraft client) {
		if (savedFpsCap != null) {
			client.options.framerateLimit().set(savedFpsCap);
			savedFpsCap = null;
		}
	}
}
