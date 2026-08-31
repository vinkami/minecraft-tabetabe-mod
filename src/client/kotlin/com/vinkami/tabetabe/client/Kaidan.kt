package com.vinkami.tabetabe.client

import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.PlainTextButton
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.ContainerInput
import java.lang.Thread.sleep
import kotlin.random.Random


class Kaidan {
    var state = 0  // 0: Stop; 1: Auto run; 2: Text hint; 3: Both
    val status get() = arrayOf("stop", "auto", "text", "both")[state]
    private var widgets = HashMap<Screen, List<AbstractWidget>>()
    private var isReset = true
    private var oldHeadPos = 0

    fun reset() {
        oldHeadPos = 0
        isReset = true
    }

    fun changeState() {
        state = (state + 1) % 4
    }

    fun run(client: Minecraft) {
        val player = client.player?: return

        if (state == 0) return
        if (client.gui.screen() == null) return
        if (!player.inventory.getItem(5).item.descriptionId.contains("lever")) return
        var carpetPos = 0
        var headPos = 0
        var facingRight = false
        for (i in 19..25) {
            val item = player.inventory.getItem(i)
            if (item.item.descriptionId.contains("carpet")) {
                carpetPos = i
            }
            if (item.item.descriptionId.contains("head")) {
                headPos = i
                facingRight = item.displayName.string.contains(">")
            }
        }
        if (headPos == oldHeadPos) return  // already reported
        if (carpetPos == 0 || headPos == 0) return
        if (carpetPos != headPos - 1 && carpetPos != headPos + 1) {
            if (!isReset) {
                player.sendSystemMessage(Component.translatable("text.vktabe.kaidan.reset"))
                reset()
            }
            return
        }

        // Game start
        if (isReset) {
            player.sendSystemMessage(Component.translatable("text.vktabe.kaidan.running"))
        }
        isReset = false

        val goRight = carpetPos == headPos + 1
        val doLeftClick = goRight == facingRight  // both true (go right) or both false (go left)

        if (state and 1 == 1) {
            // Waiting a bit
            val sleepTime = Random.nextInt(10, 120).toLong()
            sleep(sleepTime)
            // Actual clicking
            val leverMenuSlot = player.containerMenu.findSlot(player.inventory, 4).asInt
            val buttonNum = if (doLeftClick) 0 else 1
            client.gameMode?.handleContainerInput(player.containerMenu.containerId, leverMenuSlot, buttonNum, ContainerInput.PICKUP, player)
        }
        if (state and 2 == 2) {
            // Debug message / Manual
            player.sendSystemMessage(Component.translatable("text.vktabe.kaidan.click.${if (doLeftClick) "left" else "right"}"))
        }

        // Avoid spamming
        oldHeadPos = headPos
    }

    fun injectWidget(client: Minecraft, screen: AbstractContainerScreen<*>, scaledWidth: Int, scaledHeight: Int) {
        widgets.remove(screen)?.forEach { Screens.getWidgets(screen).remove(it) }
        val font = screen.font
        val title = StringWidget((scaledWidth * 0.2).toInt(), (scaledHeight * 0.5).toInt(), 160, 20, Component.translatable("text.vktabe.kaidan.overlay.title"), font)
        val status = StringWidget((scaledWidth * 0.2).toInt(), (scaledHeight * 0.5 + 10).toInt(), 160, 20, Component.translatable("text.vktabe.kaidan.status.$status"), font)
        val button = Button.builder(Component.translatable("text.vktabe.kaidan.overlay.button")) { changeState() }
            .bounds((scaledWidth * 0.2).toInt(), (scaledHeight * 0.5 + 30).toInt(), 60, 20).build()

        val test = StringWidget((scaledWidth * 0.2).toInt(), (scaledHeight * 0.5 + 50).toInt(), 160, 20, Component.literal("(${screen.width}x${screen.height})"), font)

        widgets[screen] = listOf(title, status, button, test)
        widgets[screen]!!.forEach { Screens.getWidgets(screen).add(it) }
    }
}