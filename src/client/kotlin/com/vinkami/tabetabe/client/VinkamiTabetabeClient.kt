package com.vinkami.tabetabe.client

import com.mojang.blaze3d.platform.InputConstants
import com.vinkami.tabetabe.VinkamiTabetabe.MOD_ID
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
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
	private var kaidanScreen: KaidanScreen? = null

	override fun onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while (this.kaidanKey.consumeClick()) {
				kaidanScreen = if (kaidanScreen == null) KaidanScreen(Component.translatable("screen.vktabe.kaidan")) else null
				client.gui.setScreen(kaidanScreen)
			}
			kaidan.runWithResetCheck(client)
		}

		ScreenEvents.AFTER_INIT.register { client, screen, scaledWidth, scaledHeight ->
			if (screen is AbstractContainerScreen<*>) {
				kaidan.injectWidget(client, screen, scaledWidth, scaledHeight)
			}
		}
	}
}