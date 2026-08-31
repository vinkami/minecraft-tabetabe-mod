package com.vinkami.tabetabe.client

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarratedElementType
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.network.chat.Component


class KaidanWidget(
    private val font: Font,
    private val lineSupplier: () -> List<Component>
) : AbstractWidget(0, 0, 160, 40, Component.empty()) {

    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        // Draw one line of text per component, 9px apart (default font height).
        var y = this.getY()
        for (line in lineSupplier()) {
            graphics.text(font, line, this.getX(), y, -1)  // -1 = 0xFFFFFFFF (white)
            y += 9
        }
    }

    override fun updateWidgetNarration(output: NarrationElementOutput) {
        output.add(NarratedElementType.TITLE, Component.translatable("narration.vktabe.kaidan"))
    }
}