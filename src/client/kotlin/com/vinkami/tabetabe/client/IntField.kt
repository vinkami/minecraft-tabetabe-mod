package com.vinkami.tabetabe.client

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component

/**
 * A number box for typing an exact value instead of dragging a [IntSlider].
 *
 * Invalid or out-of-range text is simply not applied (and is drawn red) until it becomes a valid
 * number; [commit] additionally normalises what is displayed, which the screen calls on Enter and
 * when the player clicks away.
 */
class IntField(
	font: Font,
	x: Int,
	y: Int,
	width: Int,
	private val minValue: Int,
	private val maxValue: Int,
	initialValue: Int,
	narration: Component,
	private val onValueCommit: (Int) -> Unit,
) {
	val box = EditBox(font, x, y, width, HEIGHT, narration)
	private var syncing = false

	init {
		box.setMaxLength(MAX_DIGITS)
		box.setCanLoseFocus(true)
		box.setValue(initialValue.coerceIn(minValue, maxValue).toString())
		box.setResponder { text -> onEdited(text) }
	}

	private fun onEdited(text: String) {
		if (syncing) return
		val parsed = text.toIntOrNull()
		val inRange = parsed != null && parsed in minValue..maxValue
		box.setTextColor(if (inRange) COLOR_VALID else COLOR_INVALID)
		if (parsed != null) {
			onValueCommit(parsed)
		}
	}

	/** Apply the typed text and reset the display to the authoritative [currentValue]. */
	fun commit(currentValue: Int) {
		val clamped = currentValue.coerceIn(minValue, maxValue)
		writeText(clamped.toString(), clamped)
		onValueCommit(clamped)
	}

	/** Push a value that changed elsewhere (the slider) into the box, unless the player is typing. */
	fun sync(currentValue: Int) {
		if (box.isFocused) return
		val clamped = currentValue.coerceIn(minValue, maxValue)
		if (box.value != clamped.toString()) {
			writeText(clamped.toString(), clamped)
		}
	}

	fun setPosition(x: Int, y: Int) {
		box.setX(x)
		box.setY(y)
	}

	fun visible(visible: Boolean) {
		box.visible = visible
	}

	private fun writeText(value: String, parsed: Int) {
		syncing = true
		try {
			box.setValue(value)
		} finally {
			syncing = false
		}
		box.setTextColor(if (parsed in minValue..maxValue) COLOR_VALID else COLOR_INVALID)
	}

	companion object {
		const val HEIGHT = 20
		private const val MAX_DIGITS = 4  // 0..1000
		private const val COLOR_VALID = EditBox.DEFAULT_TEXT_COLOR
		private const val COLOR_INVALID = -65536  // red
	}
}
