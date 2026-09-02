package com.vinkami.tabetabe.client

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component
import kotlin.math.min


class KaidanWidget(val kaidan: Kaidan, val font: Font, x: Int, y: Int, width: Int, height: Int) : AbstractWidget(x, y, width, height, Component.empty()) {
    val button = Button.builder(Component.translatable("text.vktabe.kaidan.overlay.button")) { kaidan.changeState() }
        .bounds(x, y+40, min(width / 2, 60), 20).build()

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        graphics.text(font, Component.translatable("text.vktabe.kaidan.overlay.title"), x, y, -1, false)
        graphics.text(font, Component.translatable("text.vktabe.kaidan.status.${kaidan.status}"), x, y+10, -1, false)
        if (kaidan.state > 0 && kaidan.doLeftClick != null) {
            graphics.text(font, Component.translatable("text.vktabe.kaidan.click.${if (kaidan.doLeftClick!!) "left" else "right"}"), x, y+20, -1, false)
        }
    }

    override fun updateWidgetNarration(output: NarrationElementOutput) {
        return
    }
}