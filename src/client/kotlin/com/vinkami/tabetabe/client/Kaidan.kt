package com.vinkami.tabetabe.client

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.ContainerInput
import java.lang.Thread.sleep
import kotlin.random.Random


class Kaidan {
    var state = 0  // 0: Stop; 1: Auto run; 2: Text hint; 3: Both
    var isReset = true
    private var oldHeadPos = 0
    private var facingRight = true

    fun reset() {
        oldHeadPos = 0
        facingRight = true
        isReset = true
    }

    fun call(client: Minecraft) {
        val player = client.player?: return
        val screen = client.gui.screen()

        if (state == 0) return
        if (screen == null) return

        if (player.inventory.getItem(5).itemName.string == "Lever") {
            if (isReset) {
                player.sendSystemMessage(Component.literal("Running infinite stairs"))
            }
            run(client)
        } else if (!isReset){
            player.sendSystemMessage(Component.literal("Reset infinite stairs"))
            reset()
        }
    }

    fun run(client: Minecraft) {
        val player = client.player?: return

        isReset = false
        var carpetPos = 0
        var headPos = 0

        for (i in 19..25) {
            val item = player.inventory.getItem(i)
            if (item.itemName.string.contains("Carpet")) {
                carpetPos = i - 18
            }
            if (item.itemName.string.contains("Head")) {
                headPos = i - 18
                facingRight = item.displayName.string.contains(">")
            }
        }
        if (carpetPos == 0 || headPos == 0) return  // invalid config
        if (carpetPos != headPos - 1 && carpetPos != headPos + 1) return  // invalid config
        if (headPos == oldHeadPos) return  // already reported

        val goRight = carpetPos == headPos + 1
        val doLeftClick = (goRight && facingRight) || (!goRight && !facingRight)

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
            player.sendSystemMessage(Component.literal(if (doLeftClick) "Left" else "Right"))
        }

        // Avoid spamming
        oldHeadPos = headPos
    }
}