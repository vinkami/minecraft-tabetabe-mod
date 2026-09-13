package com.vinkami.tabetabe.client

import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import kotlin.math.roundToInt

/**
 * A plain integer slider. Unlike the vanilla option sliders it needs no `OptionInstance`,
 * so it can read/write mod settings directly.
 */
class IntSlider(
	private val label: Component,
	private val minValue: Int,
	private val maxValue: Int,
	x: Int,
	y: Int,
	width: Int,
	initialValue: Int,
	private val onValueChanged: (Int) -> Unit,
) : AbstractSliderButton(x, y, width, DEFAULT_HEIGHT, Component.empty(), fractionOf(initialValue, minValue, maxValue)) {
	var currentValue: Int = clamp(initialValue)
		private set

	init {
		updateMessage()
	}

	override fun updateMessage() {
		setMessage(Component.literal("$currentValue ms"))
	}

	override fun createNarrationMessage(): MutableComponent {
		return Component.translatable("gui.narrate.slider", CommonComponents.optionNameValue(label, message))
	}

	override fun applyValue() {
		currentValue = (minValue + this.value * (maxValue - minValue)).roundToInt().coerceIn(minValue, maxValue)
		onValueChanged(currentValue)
	}

	/** Redraw the slider without notifying [onValueChanged]. */
	fun setSilently(value: Int) {
		currentValue = clamp(value)
		this.value = fractionOf(currentValue, minValue, maxValue)
		updateMessage()
	}

	private fun clamp(value: Int): Int = value.coerceIn(minValue, maxValue)

	companion object {
		private fun fractionOf(value: Int, minValue: Int, maxValue: Int): Double {
			val span = maxValue - minValue
			return if (span <= 0) 0.0 else (value.coerceIn(minValue, maxValue) - minValue).toDouble() / span
		}
	}
}
