package com.vinkami.tabetabe.client.generator

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class EnglishLangProvider(dataOutput: FabricPackOutput, registryLookup: CompletableFuture<HolderLookup.Provider>):
    FabricLanguageProvider(dataOutput, "en_us", registryLookup) {

    override fun generateTranslations(holderLookup: HolderLookup.Provider, translationBuilder: TranslationBuilder) {
        translationBuilder.add("key.category.vktabe.tabetabe", "Tabetabe")
        translationBuilder.add("key.vktabe.kaidan", "Infinite Stairs Helper")

        translationBuilder.add("text.vktabe.kaidan.status.stop", "Auto Infinite Stairs: Stopped")
        translationBuilder.add("text.vktabe.kaidan.status.auto", "Auto Infinite Stairs: Working")
        translationBuilder.add("text.vktabe.kaidan.status.text", "Auto Infinite Stairs: Text Only")

        translationBuilder.add("text.vktabe.kaidan.running", "Running Infinite Stairs")
        translationBuilder.add("text.vktabe.kaidan.reset", "Resetting Infinite Stairs")

        translationBuilder.add("text.vktabe.kaidan.click.left", "Action: Left Click")
        translationBuilder.add("text.vktabe.kaidan.click.right", "Action: Right Click")

        translationBuilder.add("text.vktabe.kaidan.overlay.title", "Infinite Stairs Helper")
        translationBuilder.add("text.vktabe.kaidan.overlay.button", "Mode")
        translationBuilder.add("text.vktabe.kaidan.overlay.button.tooltip", "Cycle mode: stopped, working, text only")
        translationBuilder.add("text.vktabe.kaidan.overlay.settings", "Settings")
        translationBuilder.add("text.vktabe.kaidan.overlay.settings.tooltip", "Open the settings screen")
        translationBuilder.add("text.vktabe.kaidan.overlay.stopped", "Next action: nothing, mode is stopped")
        translationBuilder.add("text.vktabe.kaidan.overlay.delay", "Delay: %s")
        translationBuilder.add("text.vktabe.kaidan.overlay.hint", "%s opens settings - drag the title bar")
        translationBuilder.add("text.vktabe.kaidan.overlay.clicks", "%d clicks")

        translationBuilder.add("text.vktabe.kaidan.setup.ready", "Setup: ready")
        translationBuilder.add("text.vktabe.kaidan.setup.no_lever", "Missing: lever in the middle slot")
        translationBuilder.add("text.vktabe.kaidan.setup.no_carpet", "Missing: carpet in hotbar 5-9")
        translationBuilder.add("text.vktabe.kaidan.setup.no_head", "Missing: player head in hotbar 5-9")
        translationBuilder.add("text.vktabe.kaidan.setup.not_adjacent", "Carpet and head must be side by side")

        translationBuilder.add("text.vktabe.kaidan.delay.none", "none")
        translationBuilder.add("text.vktabe.kaidan.delay.fixed", "%s")
        translationBuilder.add("text.vktabe.kaidan.delay.random", "%s - %s")

        translationBuilder.add("screen.vktabe.kaidan", "Infinite Stairs Helper")
        translationBuilder.add("option.vktabe.kaidan.mode", "Mode")
        translationBuilder.add("option.vktabe.kaidan.mode.stop", "Stopped")
        translationBuilder.add("option.vktabe.kaidan.mode.auto", "Working")
        translationBuilder.add("option.vktabe.kaidan.mode.text", "Text Only")
        translationBuilder.add("option.vktabe.kaidan.delay", "Click delay")
        translationBuilder.add("option.vktabe.kaidan.delay.none", "No delay")
        translationBuilder.add("option.vktabe.kaidan.delay.fixed", "Fixed delay")
        translationBuilder.add("option.vktabe.kaidan.delay.random", "Random delay")
        translationBuilder.add("option.vktabe.kaidan.sleep_time.fixed", "Delay")
        translationBuilder.add("option.vktabe.kaidan.sleep_time.min", "Min delay")
        translationBuilder.add("option.vktabe.kaidan.sleep_time.max", "Max delay")
        translationBuilder.add("option.vktabe.kaidan.show_hint", "Show keybind hint on overlay")
    }
}

