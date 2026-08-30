package com.vinkami.tabetabe.client

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component


class Kaidan {
    var running = false
    var isReset = true
    private var oldHeadPos = 0
    private var facingRight = true

    fun reset() {
        oldHeadPos = 0
        facingRight = true
        isReset = true
    }

    fun run(client: Minecraft) {
        val player = client.player?: return
        if (!running) return
        isReset = false
        var carpetPos = 0
        var headPos = 0

        val inventory = player.inventory

        for (i in 19..25) {
            val item = inventory.getItem(i)
            if (item.itemName.string.contains("Carpet")) {
                carpetPos = i - 18
            }
            if (item.itemName.string.contains("Head")) {
                headPos = i - 18
            }
        }
        if (carpetPos == 0 || headPos == 0) return  // invalid config
        if (carpetPos != headPos - 1 && carpetPos != headPos + 1) return  // invalid config
        if (headPos == oldHeadPos) return  // already reported

        val goRight = carpetPos == headPos + 1
        val doLeftClick = (goRight && facingRight) || (!goRight && !facingRight)
        if (doLeftClick) {
            player.sendSystemMessage(Component.literal("1"))
        } else {
            player.sendSystemMessage(Component.literal("9"))
            facingRight = !facingRight
        }

        oldHeadPos = headPos
    }
}