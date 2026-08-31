package com.vinkami.tabetabe.client

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.ContainerInput
import java.lang.Thread.sleep
import kotlin.random.Random


class Kaidan {
    var state = 0  // 0: Stop; 1: Auto run; 2: Text hint; 3: Both
    private var isReset = true
    private var oldHeadPos = 0

    fun reset() {
        oldHeadPos = 0
        isReset = true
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
}