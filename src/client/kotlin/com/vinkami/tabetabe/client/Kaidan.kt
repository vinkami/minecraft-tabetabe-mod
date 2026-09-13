package com.vinkami.tabetabe.client

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.fabricmc.fabric.api.client.screen.v1.Screens
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.world.inventory.ContainerInput
import java.lang.Thread.sleep
import kotlin.random.Random


class Kaidan {
    companion object {
        const val STATE_STOP = 0
        const val STATE_AUTO = 1
        const val STATE_TEXT = 2

        val STATE_VALUES = listOf(STATE_STOP, STATE_AUTO, STATE_TEXT)
        val STATUS_KEYS = listOf("stop", "auto", "text")

        const val DELAY_NONE = 0
        const val DELAY_FIXED = 1
        const val DELAY_RANDOM = 2

        val DELAY_VALUES = listOf(DELAY_NONE, DELAY_FIXED, DELAY_RANDOM)
        val DELAY_KEYS = listOf("none", "fixed", "random")

        const val MIN_SLEEP_MS = 0
        const val MAX_SLEEP_MS = 1000
    }

    enum class Setup {
        /** Lever, carpet and head all found next to each other. */
        READY,

        NO_LEVER,
        NO_CARPET,
        NO_HEAD,
        NOT_ADJACENT,
        ;

        val key get() = "text.vktabe.kaidan.setup.${name.lowercase()}"
    }

    // Settings
    var delayMode = DELAY_RANDOM  // 0: no delay; 1: fixed delay; 2: random delay
    var sleepTimeFixed = 60
    var sleepTimeMin = 10
    var sleepTimeMax = 120
    var state = STATE_STOP  // 0: Stop; 1: Work; 2: Text Only
    var showHint = true  // draw the keybind hint on the overlay
    val status get() = STATUS_KEYS[state]

    /** Rendered label of the settings keybind, e.g. "K". */
    val keybindLabel: Component
        get() = cachedKeybindLabel ?: keybindLabelProvider().also { cachedKeybindLabel = it }

    /** What the overlay shows: why the helper is idle, or that it is armed. */
    var setup = Setup.NO_LEVER
        private set

    /** How many lever clicks the helper has sent since the game started. */
    var clickCount = 0
        private set

    /** Where the player dropped the overlay panel; shared by every container screen. */
    var panelX = -1
    var panelY = -1

    /** Set by the client initializer; the panel's settings button calls this. */
    var openSettings: () -> Unit = {}

    /** Short description of the configured delay, for the overlay. */
    val delayText: Component
        get() = when (delayMode) {
            DELAY_NONE -> Component.translatable("text.vktabe.kaidan.delay.none")
            DELAY_FIXED -> Component.translatable(
                "text.vktabe.kaidan.delay.fixed",
                Component.literal("${sleepTimeFixed}ms"),
            )
            else -> Component.translatable(
                "text.vktabe.kaidan.delay.random",
                Component.literal("${sleepTimeMin}ms"),
                Component.literal("${sleepTimeMax}ms"),
            )
        }

    // Keep sleepTimeMin < sleepTimeMax so Random.nextInt never throws
    fun setSleepMin(value: Int) {
        sleepTimeMin = value.coerceIn(MIN_SLEEP_MS, MAX_SLEEP_MS - 1)
        if (sleepTimeMax <= sleepTimeMin) {
            sleepTimeMax = (sleepTimeMin + 1).coerceAtMost(MAX_SLEEP_MS)
        }
    }

    fun setSleepMax(value: Int) {
        sleepTimeMax = value.coerceIn(MIN_SLEEP_MS + 1, MAX_SLEEP_MS)
        if (sleepTimeMin >= sleepTimeMax) {
            sleepTimeMin = (sleepTimeMax - 1).coerceAtLeast(MIN_SLEEP_MS)
        }
    }

    fun setSleepFixed(value: Int) {
        sleepTimeFixed = value.coerceIn(MIN_SLEEP_MS, MAX_SLEEP_MS)
    }

    /**
     * Reading a keybind display name goes through `GLFW.glfwGetKeyName`, so it must not happen during
     * mod init: before GLFW is up that call only records a "library not initialized" error, which
     * then crashes the game when it initialises GLFW a moment later.
     */
    fun setKeybind(keybind: KeyMapping) {
        keybindLabelProvider = { keybind.translatedKeyMessage }
        cachedKeybindLabel = null
    }

    private var keybindLabelProvider: () -> Component = { Component.literal("K") }
    private var cachedKeybindLabel: Component? = null

    private var widgets = HashMap<Screen, List<AbstractWidget>>()
    private var isReset = true
    private var oldHeadPos = 0
    var doLeftClick: Boolean? = null  // pass to KaidanPanel

    fun reset() {
        oldHeadPos = 0
        doLeftClick = null
        isReset = true
    }

    fun changeState() {
        state = STATE_VALUES[(STATE_VALUES.indexOf(state) + 1).mod(STATE_VALUES.size)]
    }

    fun runWithResetCheck(client: Minecraft) {
        val player = client.player?: return
        val canDoReset = !run(client)
        if (canDoReset && !isReset) {
            player.sendSystemMessage(Component.translatable("text.vktabe.kaidan.reset"))
            reset()
        }
    }

    private fun run(client: Minecraft): Boolean {
        // Return: true if successfully determined left/right click (in game), false otherwise (outside game, can reset)
        val player = client.player?: return false

        if (state == STATE_STOP) return false
        if (client.gui.screen() == null) return false
        // center lever will be picked up, check other slots instead
        val hasLever = player.inventory.getItem(5).item.descriptionId.contains("lever")
        val leverMenuSlot = player.containerMenu.findSlot(player.inventory, 4)
        if (!hasLever || leverMenuSlot.isEmpty) {  // leverMenuSlot.isEmpty also means an opened inventory, not a container
            setup = Setup.NO_LEVER
            return false
        }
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
        if (carpetPos == 0) {
            setup = Setup.NO_CARPET
            return false
        }
        if (headPos == 0) {
            setup = Setup.NO_HEAD
            return false
        }
        if (carpetPos != headPos - 1 && carpetPos != headPos + 1) {
            setup = Setup.NOT_ADJACENT
            return false
        }
        setup = Setup.READY
        if (headPos == oldHeadPos) return true  // already reported, don't reset

        // Game start
        if (isReset) {
            player.sendSystemMessage(Component.translatable("text.vktabe.kaidan.running"))
        }
        isReset = false

        val goRight = carpetPos == headPos + 1
        doLeftClick = goRight == facingRight  // both true (go right) or both false (go left)

        if (state == STATE_AUTO) {
            // Waiting a bit
            val sleepTime = when (delayMode) {
                DELAY_FIXED -> sleepTimeFixed.toLong()
                DELAY_RANDOM -> Random.nextInt(sleepTimeMin, sleepTimeMax).toLong()
                else -> 0L
            }
            if (sleepTime > 0L) {
                sleep(sleepTime)
            }
            // Actual clicking
            val buttonNum = if (doLeftClick!!) 0 else 1
            client.gameMode?.handleContainerInput(player.containerMenu.containerId, leverMenuSlot.asInt, buttonNum, ContainerInput.PICKUP, player)
            clickCount++
        }

        oldHeadPos = headPos  // avoid spamming
        return true
    }

    fun injectPanel(screen: AbstractContainerScreen<*>, scaledWidth: Int, scaledHeight: Int) {
        cachedKeybindLabel = null  // the player may have rebound the key since we last looked
        val x = if (panelX >= 0) panelX.coerceAtMost((scaledWidth - KaidanPanel.WIDTH).coerceAtLeast(0)) else KaidanPanel.defaultX(scaledWidth)
        val y = if (panelY >= 0) panelY else KaidanPanel.defaultY(scaledHeight, showHint)
        val panel = KaidanPanel(this, screen.font, x, y, scaledWidth, scaledHeight)

        widgets.remove(screen)?.forEach { Screens.getWidgets(screen).remove(it) }
        widgets[screen] = panel.children
        Screens.getWidgets(screen).addAll(panel.children)
        // drop our reference when the screen dies, so the map cannot retain closed screens
        ScreenEvents.remove(screen).register { this.widgets.remove(it) }
    }
}