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
			"key.tabetabe.kaidan",  // translation key
			InputConstants.Type.KEYSYM,  // KEYSYM for keyboard, MOUSE for mouse
			InputConstants.KEY_K,
			this.KEY_CATEGORY
		)
	)

	override fun onInitializeClient() {
		val kaidan = Kaidan()
		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while (this.kaidan_key.consumeClick()) {
				kaidan.running = !kaidan.running
				client.player?.sendSystemMessage(Component.literal("Auto infinite stairs ${if (kaidan.running) "activated" else "deactivated"}"))
			}
		}
		ClientTickEvents.END_CLIENT_TICK.register { client ->
			val player = client.player?: return@register
			if (!kaidan.running) return@register
			if (player.inventory.getItem(5).itemName.string == "Lever") {
				if (kaidan.isReset) {
					player.sendSystemMessage(Component.literal("Running infinite stairs"))
				}
				kaidan.run(client)
			} else if (!kaidan.isReset){
				player.sendSystemMessage(Component.literal("Reset infinite stairs"))
				kaidan.reset()
			}

		}
	}
}