package com.vinkami.tabetabe.client

import com.mojang.blaze3d.platform.InputConstants
import com.vinkami.tabetabe.VinkamiTabetabe.MOD_ID
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.resources.Identifier

object VinkamiTabetabeClient : ClientModInitializer {
	private val kaidan = Kaidan()

	private val tabeCategory = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(MOD_ID, "tabetabe")
	)
	private val kaidanKey = KeyMappingHelper.registerKeyMapping(
		KeyMapping(
			"key.vktabe.kaidan",  // translation key
			InputConstants.Type.KEYSYM,  // KEYSYM for keyboard, MOUSE for mouse
			InputConstants.KEY_K,
			this.tabeCategory
		)
	)

	override fun onInitializeClient() {
		// the overlay shows the bound key, and its settings button needs a way to open the screen.
		// note: the display name must not be read here, see Kaidan.setKeybind
		kaidan.setKeybind(kaidanKey)
		kaidan.openSettings = { openSettings() }

		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while (this.kaidanKey.consumeClick()) {
				// vanilla never counts keybind clicks while a screen is open, so the settings screen
				// closes itself; here we only ever open it
				openSettings()
			}
			kaidan.runWithResetCheck(client)
		}

		ScreenEvents.AFTER_INIT.register { _, screen, scaledWidth, scaledHeight ->
			if (screen is AbstractContainerScreen<*>) {
				kaidan.injectPanel(screen, scaledWidth, scaledHeight)
			}
		}
	}

	private fun openSettings() {
		val current = Minecraft.getInstance().gui.screen()
		if (current is KaidanScreen) return
		// Gui.setScreen only calls removed() on the old screen, so a container screen is never closed
		// server side and can safely be shown again when the settings screen closes
		Minecraft.getInstance().gui.setScreen(KaidanScreen(kaidan, current, kaidanKey))
	}
}