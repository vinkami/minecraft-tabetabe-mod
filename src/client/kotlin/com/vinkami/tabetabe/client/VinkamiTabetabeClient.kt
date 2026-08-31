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

//	/** Overlay widgets we injected, kept per-screen so re-init doesn't duplicate them. */
//	private val injectedOverlays = WeakHashMap<Screen, List<AbstractWidget>>()

	override fun onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register { client ->
			while (this.kaidanKey.consumeClick()) {
				kaidan.changeState()
				val status = arrayOf("stop", "auto", "text", "both")[kaidan.state]
				client.player?.sendSystemMessage(Component.translatable("text.vktabe.kaidan.status.$status"))
			}
			kaidan.run(client)
		}

		ScreenEvents.AFTER_INIT.register { client, screen, scaledWidth, scaledHeight ->
			if (screen is AbstractContainerScreen<*>) {
				kaidan.injectWidget(client, screen, scaledWidth, scaledHeight)
			}
		}
	}

//	private fun injectKaidanOverlay(screen: AbstractContainerScreen<*>, kaidan: Kaidan) {
//		// Remove a previously injected overlay for this screen instance (re-init / resize).
//		injectedOverlays.remove(screen)?.forEach { Screens.getWidgets(screen).remove(it) }
//
//		// --- Text widget: shows the current kaidan status --------------------
//		val lines = KaidanWidget(screen.getFont()) { kaidanLines(kaidan) }
//		lines.setPosition(screen.width - 172, 8)
//
//		// --- Button: cycle the kaidan mode without needing the keyboard ------
//		val toggleButton = Button.builder(
//			Component.translatable("text.vktabe.kaidan.overlay.button.toggle"),
//			Button.OnPress {
//				kaidan.changeState()
//			}
//		)
//			.bounds(screen.width - 172, 8 + lines.height + 4, 60, 20)
//			.build()
//
//		// Screens.getWidgets returns a live list backed by the screen's
//		// renderables + children + narratables, so the injected widget is
//		// drawn and receives mouse/keyboard input automatically.
//		Screens.getWidgets(screen).add(lines)
//		Screens.getWidgets(screen).add(toggleButton)
//		injectedOverlays[screen] = listOf(lines, toggleButton)
//	}
//
//	private fun kaidanLines(kaidan: Kaidan): List<Component> {
//		val status = arrayOf("stop", "auto", "text", "both")[kaidan.state]
//		return listOf(
//			Component.translatable("text.vktabe.kaidan.overlay.title"),
//			Component.translatable("text.vktabe.kaidan.status.$status"),
//			Component.translatable("text.vktabe.kaidan.overlay.hint")
//		)
//	}
}