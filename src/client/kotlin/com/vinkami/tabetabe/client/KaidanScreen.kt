package com.vinkami.tabetabe.client

import com.vinkami.tabetabe.client.Kaidan.Companion.DELAY_FIXED
import com.vinkami.tabetabe.client.Kaidan.Companion.DELAY_KEYS
import com.vinkami.tabetabe.client.Kaidan.Companion.DELAY_RANDOM
import com.vinkami.tabetabe.client.Kaidan.Companion.DELAY_VALUES
import com.vinkami.tabetabe.client.Kaidan.Companion.MAX_SLEEP_MS
import com.vinkami.tabetabe.client.Kaidan.Companion.MIN_SLEEP_MS
import com.vinkami.tabetabe.client.Kaidan.Companion.STATE_VALUES
import com.vinkami.tabetabe.client.Kaidan.Companion.STATUS_KEYS
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Checkbox
import net.minecraft.client.gui.components.CycleButton
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.StringWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

/**
 * Settings screen of the Infinite Stairs helper, opened with the `key.vktabe.kaidan` keybind or the
 * settings button on the overlay. Every change is written straight into [kaidan] and takes effect
 * immediately.
 *
 * Each delay is editable both by dragging a slider and by typing an exact number in the box to the
 * right of it; the two are kept in sync.
 */
class KaidanScreen(
	private val kaidan: Kaidan,
	val parent: Screen?,
	private val closeKey: KeyMapping,
) : Screen(Component.translatable("screen.vktabe.kaidan")) {
	private var titleWidget: StringWidget? = null
	private var modeButton: CycleButton<Int>? = null
	private var delayButton: CycleButton<Int>? = null
	private var hintCheckbox: Checkbox? = null
	private var doneButton: Button? = null
	private val rows = LinkedHashMap<String, DelayRow>()

	// computed by init(), reused by relayout()
	private var panelLeft = 0
	private var panelWidth = 0
	private var sliderX = 0
	private var sliderWidth = 0
	private var fieldX = 0

	/** The key that opened this screen must be released before it can close it again. */
	private var closeKeyReleased = false

	override fun init() {
		panelWidth = (width * 0.8f).toInt().coerceIn(220, 300)
		panelLeft = width / 2 - panelWidth / 2
		sliderWidth = panelWidth - LABEL_WIDTH - FIELD_WIDTH - GAP * 2
		sliderX = panelLeft + LABEL_WIDTH + GAP
		fieldX = panelLeft + panelWidth - FIELD_WIDTH

		titleWidget = addRenderableWidget(StringWidget(0, 0, font.width(title), 9, title, font))

		modeButton = addRenderableWidget(
			cycleButton("mode", Component.translatable("option.vktabe.kaidan.mode"), STATE_VALUES, kaidan.state) { value ->
				kaidan.state = value
			}
		)
		delayButton = addRenderableWidget(
			cycleButton("delay", Component.translatable("option.vktabe.kaidan.delay"), DELAY_VALUES, kaidan.delayMode) { value ->
				if (kaidan.delayMode != value) {
					kaidan.delayMode = value
					relayout()
				}
			}
		)

		rows["fixed"] = delayRow(
			"fixed",
			Component.translatable("option.vktabe.kaidan.sleep_time.fixed"),
			MIN_SLEEP_MS, MAX_SLEEP_MS, kaidan.sleepTimeFixed,
		) { value -> kaidan.setSleepFixed(value) }
		rows["min"] = delayRow(
			"min",
			Component.translatable("option.vktabe.kaidan.sleep_time.min"),
			MIN_SLEEP_MS, MAX_SLEEP_MS - 1, kaidan.sleepTimeMin,
		) { value -> kaidan.setSleepMin(value) }
		rows["max"] = delayRow(
			"max",
			Component.translatable("option.vktabe.kaidan.sleep_time.max"),
			MIN_SLEEP_MS + 1, MAX_SLEEP_MS, kaidan.sleepTimeMax,
		) { value -> kaidan.setSleepMax(value) }

		val hint = Checkbox.builder(Component.translatable("option.vktabe.kaidan.show_hint"), font)
			.maxWidth(panelWidth)
			.selected(kaidan.showHint)
			.onValueChange { _, value ->
				kaidan.showHint = value
				relayout()
			}
			.build()
		hintCheckbox = hint
		addRenderableWidget(hint)

		doneButton = addRenderableWidget(
			Button.builder(CommonComponents.GUI_DONE) { onClose() }.size(panelWidth, ROW).build()
		)

		relayout()
	}

	/**
	 * Places the widgets instead of rebuilding them: rebuilding would mutate the child list while
	 * the click that triggered it is still being dispatched.
	 */
	private fun relayout() {
		val visibleKeys = when (kaidan.delayMode) {
			DELAY_FIXED -> listOf("fixed")
			DELAY_RANDOM -> listOf("min", "max")
			else -> emptyList()
		}
		val hintHeight = hintCheckbox?.height ?: ROW
		val totalHeight = TITLE_GAP + ROW + GAP + ROW + GAP + visibleKeys.size * (ROW + GAP) + hintHeight + GAP + ROW
		var y = ((height - totalHeight) / 2).coerceAtLeast(8)

		titleWidget?.let {
			it.setX(width / 2 - it.width / 2)
			it.setY(y)
		}
		y += TITLE_GAP

		modeButton?.let { it.setX(panelLeft); it.setY(y) }
		y += ROW + GAP
		delayButton?.let { it.setX(panelLeft); it.setY(y) }
		y += ROW + GAP

		for ((key, row) in rows) {
			val visible = key in visibleKeys
			row.setVisible(visible)
			if (visible) {
				row.setPosition(sliderX, fieldX, y)
				y += ROW + GAP
			}
		}

		hintCheckbox?.let {
			it.setX(panelLeft)
			it.setY(y)
		}
		y += hintHeight + GAP

		doneButton?.let { it.setX(panelLeft); it.setY(y) }
	}

	private fun delayRow(
		key: String,
		label: Component,
		minValue: Int,
		maxValue: Int,
		initialValue: Int,
		apply: (Int) -> Unit,
	): DelayRow {
		val slider = IntSlider(label, minValue, maxValue, sliderX, 0, sliderWidth, initialValue) { value ->
			apply(value)
			resync()
		}
		val field = IntField(font, fieldX, 0, FIELD_WIDTH, minValue, maxValue, initialValue, label) { value ->
			apply(value)
			resync()
		}
		val labelWidget = StringWidget(panelLeft, 0, LABEL_WIDTH, 9, label, font)
		addRenderableWidget(slider)
		addRenderableWidget(field.box)
		addRenderableWidget(labelWidget)
		return DelayRow(slider, field, labelWidget)
	}

	/** min and max clamp each other, so either one changing can move the other. */
	private fun resync() {
		for ((key, row) in rows) {
			row.slider.setSilently(kaidanValueOf(key))
			row.field.sync(kaidanValueOf(key))
		}
	}

	override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
		// clicking away from a number box normalises what it shows; clicking inside it must still
		// just move the cursor
		for ((key, row) in rows) {
			if (row.field.box.isFocused && !row.field.box.isMouseOver(event.x(), event.y())) {
				row.field.commit(kaidanValueOf(key))
			}
		}
		return super.mouseClicked(event, doubleClick)
	}

	override fun keyPressed(event: KeyEvent): Boolean {
		val typing = focused is EditBox
		if (closeKey.matches(event) && closeKeyReleased && !typing) {
			onClose()
			return true
		}
		// Enter also activates focused buttons, so only treat it as "commit" for a number box
		if (event.key == KEY_ENTER && typing) {
			commitFocusedFields()
			setFocused(null)
			return true
		}
		return super.keyPressed(event)
	}

	override fun keyReleased(event: KeyEvent): Boolean {
		if (closeKey.matches(event)) {
			closeKeyReleased = true
		}
		return super.keyReleased(event)
	}

	private fun commitFocusedFields() {
		for ((key, row) in rows) {
			if (row.field.box.isFocused) {
				row.field.commit(kaidanValueOf(key))
			}
		}
	}

	private fun kaidanValueOf(key: String): Int = when (key) {
		"min" -> kaidan.sleepTimeMin
		"max" -> kaidan.sleepTimeMax
		else -> kaidan.sleepTimeFixed
	}

	private fun cycleButton(
		key: String,
		name: Component,
		values: List<Int>,
		initialValue: Int,
		onChanged: (Int) -> Unit,
	): CycleButton<Int> {
		val suffixes = if (key == "delay") DELAY_KEYS else STATUS_KEYS
		return CycleButton.builder<Int>(
			{ value -> Component.translatable("option.vktabe.kaidan.$key.${suffixes.getOrElse(value) { suffixes.first() }}") },
			initialValue.coerceIn(0, suffixes.lastIndex),
		)
			.withValues(values)
			.create(panelLeft, 0, panelWidth, ROW, name) { _, value -> onChanged(value) }
	}

	override fun onClose() {
		minecraft.gui.setScreen(parent)
	}

	override fun isPauseScreen(): Boolean = false

	/** One `label | slider | number box` row. */
	private inner class DelayRow(
		val slider: IntSlider,
		val field: IntField,
		val label: StringWidget,
	) {
		fun setVisible(visible: Boolean) {
			slider.visible = visible
			label.visible = visible
			field.visible(visible)
			if (!visible && field.box.isFocused) {
				setFocused(null)
			}
		}

		fun setPosition(sliderX: Int, fieldX: Int, y: Int) {
			label.setY(y + (ROW - 9) / 2)
			slider.setX(sliderX)
			slider.setY(y)
			field.setPosition(fieldX, y)
		}
	}

	companion object {
		private const val ROW = Button.DEFAULT_HEIGHT
		private const val GAP = 6
		private const val LABEL_WIDTH = 66
		private const val FIELD_WIDTH = 44
		private const val TITLE_GAP = 20
		private const val KEY_ENTER = 257
	}
}
