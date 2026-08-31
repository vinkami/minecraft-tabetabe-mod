package com.vinkami.tabetabe.client

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement
import net.minecraft.client.gui.Font

class DisplayHUD {
    var font: Font? = null
    var text: String = "Hello World"

    val render: HudElement = { graphics, deltaTracker ->
        graphics.text(font!!, text, 10, 200, 0xFFFFFF, false)
    }
}