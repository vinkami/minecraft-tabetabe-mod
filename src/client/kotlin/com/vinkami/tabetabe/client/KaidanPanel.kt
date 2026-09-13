package com.vinkami.tabetabe.client

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

/**
 * The overlay shown inside a container screen. It reports what the helper will do and, just as
 * importantly, why it may currently be doing nothing, and carries two buttons: cycle mode and open
 * settings.
 *
 * Drag the title bar to move it. The position lives in [Kaidan] so it survives screen changes.
 */
class KaidanPanel(
	private val kaidan: Kaidan,
	private val font: Font,
	x: Int,
	y: Int,
	private val screenWidth: Int,
	private val screenHeight: Int,
) : AbstractWidget(x, y, WIDTH, panelHeight(kaidan.showHint), Component.translatable("text.vktabe.kaidan.overlay.title")) {
	private val modeButton = Button.builder(Component.translatable("text.vktabe.kaidan.overlay.button")) {
		kaidan.changeState()
	}.size(BUTTON_WIDTH, BUTTON_HEIGHT).build()

	private val settingsButton = Button.builder(Component.translatable("text.vktabe.kaidan.overlay.settings")) {
		kaidan.openSettings()
	}.size(BUTTON_WIDTH, BUTTON_HEIGHT).build()

	/** Everything that must be added to the screen for this panel to work. */
	val children: List<AbstractWidget>
		get() = listOf(this, modeButton, settingsButton)

	init {
		modeButton.setTooltip(Tooltip.create(Component.translatable("text.vktabe.kaidan.overlay.button.tooltip")))
		settingsButton.setTooltip(Tooltip.create(Component.translatable("text.vktabe.kaidan.overlay.settings.tooltip")))
		repositionChildren()
	}

	/** Only a click target where it does not sit underneath its own buttons. */
	override fun isMouseOver(mouseX: Double, mouseY: Double): Boolean {
		if (modeButton.isMouseOver(mouseX, mouseY) || settingsButton.isMouseOver(mouseX, mouseY)) {
			return false
		}
		return super.isMouseOver(mouseX, mouseY)
	}

	override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
		// the hint line can be toggled from the settings screen while this panel is on screen
		val wantedHeight = panelHeight(kaidan.showHint)
		if (wantedHeight != this.height) {
			setHeight(wantedHeight)
			clampToScreen()
			repositionChildren()
		}

		graphics.fill(x, y, x + WIDTH, y + height, COLOR_PANEL)
		graphics.fill(x, y, x + WIDTH, y + 1, COLOR_ACCENT)

		val right = x + WIDTH - PADDING
		var textY = y + TEXT_Y0

		graphics.text(font, Component.translatable("text.vktabe.kaidan.overlay.title"), x + PADDING, textY, COLOR_TEXT, false)
		if (kaidan.clickCount > 0) {
			val clicks = Component.translatable("text.vktabe.kaidan.overlay.clicks", kaidan.clickCount)
			graphics.text(font, clicks, right - font.width(clicks), textY, COLOR_DIM, false)
		}

		textY += LINE_HEIGHT
		graphics.text(
			font,
			Component.translatable("text.vktabe.kaidan.status.${kaidan.status}"),
			x + PADDING, textY,
			when (kaidan.state) {
				Kaidan.STATE_AUTO -> COLOR_OK
				Kaidan.STATE_TEXT -> COLOR_WARN
				else -> COLOR_DIM
			},
			false,
		)

		textY += LINE_HEIGHT
		val doLeftClick = kaidan.doLeftClick
		if (kaidan.state == Kaidan.STATE_STOP) {
			graphics.text(font, Component.translatable("text.vktabe.kaidan.overlay.stopped"), x + PADDING, textY, COLOR_DIM, false)
		} else if (kaidan.setup == Kaidan.Setup.READY && doLeftClick != null) {
			graphics.text(
				font,
				Component.translatable("text.vktabe.kaidan.click.${if (doLeftClick) "left" else "right"}"),
				x + PADDING, textY, COLOR_OK, false,
			)
		} else {
			graphics.text(font, Component.translatable(kaidan.setup.key), x + PADDING, textY, COLOR_ALERT, false)
		}

		textY += LINE_HEIGHT
		graphics.text(
			font,
			Component.translatable("text.vktabe.kaidan.overlay.delay", kaidan.delayText),
			x + PADDING, textY, COLOR_DIM, false,
		)

		if (kaidan.showHint) {
			textY += LINE_HEIGHT
			graphics.text(
				font,
				Component.translatable("text.vktabe.kaidan.overlay.hint", kaidan.keybindLabel),
				x + PADDING, textY, COLOR_DIM, false,
			)
		}
	}

	override fun onClick(event: MouseButtonEvent, doubleClick: Boolean) {
		// grabbing the title bar moves the panel; the rest of it only swallows clicks
		dragging = event.y() - this.getY() <= TITLE_BAR_HEIGHT
		if (dragging) {
			grabOffsetX = event.x() - this.getX()
			grabOffsetY = event.y() - this.getY()
		}
	}

	/** The panel only swallows clicks and gets dragged, so it must not click like a button. */
	override fun playDownSound(soundManager: net.minecraft.client.sounds.SoundManager) {
	}

	override fun onDrag(event: MouseButtonEvent, dx: Double, dy: Double) {
		if (!dragging) return
		setRectangle(WIDTH, height, (event.x() - grabOffsetX).toInt(), (event.y() - grabOffsetY).toInt())
		clampToScreen()
		repositionChildren()
	}

	override fun onRelease(event: MouseButtonEvent) {
		dragging = false
		super.onRelease(event)
	}

	private fun clampToScreen() {
		setX(this.getX().coerceIn(0, (screenWidth - WIDTH).coerceAtLeast(0)))
		setY(this.getY().coerceIn(0, (screenHeight - height).coerceAtLeast(0)))
		kaidan.panelX = this.getX()
		kaidan.panelY = this.getY()
	}

	private fun repositionChildren() {
		val buttonsY = y + height - PADDING - BUTTON_HEIGHT
		modeButton.setX(x + PADDING)
		modeButton.setY(buttonsY)
		settingsButton.setX(x + WIDTH - PADDING - BUTTON_WIDTH)
		settingsButton.setY(buttonsY)
	}

	override fun updateWidgetNarration(output: NarrationElementOutput) {
		return
	}

	private var dragging = false
	private var grabOffsetX = 0.0
	private var grabOffsetY = 0.0

	companion object {
		const val WIDTH = 160
		private const val TEXT_LINES = 4
		private const val PADDING = 4
		private const val LINE_HEIGHT = 10
		private const val TEXT_Y0 = 5
		private const val TITLE_BAR_HEIGHT = 14
		private const val BUTTON_WIDTH = 72
		private const val BUTTON_HEIGHT = 20

		/** Default spot: clear of a centred container GUI, vertically centred. */
		fun defaultX(screenWidth: Int): Int =
			(screenWidth / 2 - WIDTH - 8).coerceAtLeast(4)

		fun defaultY(screenHeight: Int, showHint: Boolean): Int =
			(screenHeight - panelHeight(showHint)) / 2

		private fun panelHeight(showHint: Boolean): Int =
			TEXT_Y0 + (TEXT_LINES + if (showHint) 1 else 0) * LINE_HEIGHT + PADDING + BUTTON_HEIGHT + PADDING

		private const val COLOR_PANEL = 0xC0101010.toInt()
		private const val COLOR_ACCENT = 0xFF6CAC4D.toInt()
		private const val COLOR_TEXT = -1
		private const val COLOR_DIM = 0xFFA0A0A0.toInt()
		private const val COLOR_OK = 0xFF55FF55.toInt()
		private const val COLOR_WARN = 0xFFFFFF55.toInt()
		private const val COLOR_ALERT = 0xFFFF5555.toInt()
	}
}
