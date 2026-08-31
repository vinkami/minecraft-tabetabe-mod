package com.vinkami.tabetabe.client

import com.mojang.blaze3d.platform.InputConstants
import com.vinkami.tabetabe.VinkamiTabetabe.MOD_ID
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.minecraft.client.KeyMapping
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object VinkamiTabetabeClient : ClientModInitializer {
	private val KEY_CATEGORY = KeyMapping.Category.register(
		Identifier.fromNamespaceAndPath(MOD_ID, "tabetabe")
	)
	private val kaidan_key = KeyMappingHelper.registerKeyMapping(
		KeyMapping(
			"key.vktabe.kaidan",  // translation key
			InputConstants.Type.KEYSYM,  // KEYSYM for keyboard, MOUSE for mouse
			InputConstants.KEY_K,
			this.KEY_CATEGORY
		)
	)

	override fun onInitializeClient() {
		val kaidan = Kaidan()

		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while (this.kaidan_key.consumeClick()) {
				kaidan.state += 1
				kaidan.state %= 4
				val status = arrayOf("stop", "auto", "text", "both")[kaidan.state]
				client.player?.sendSystemMessage(Component.translatable("text.vktabe.kaidan.status.$status"))
			}
			kaidan.run(client)
		}

		ClientTickEvents.END_CLIENT_TICK.register { client ->
			val player = client.player?: return@register
			val screen = client.gui.screen()?: return@register
			// if player opens a container or inventory, inject a widget on gui to display text and buttons and stuff

		}
	}
}