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

        translationBuilder.add("text.vktabe.kaidan.status.stop", "Auto infinite stairs: Stopped")
        translationBuilder.add("text.vktabe.kaidan.status.auto", "Auto infinite stairs: Automatic")
        translationBuilder.add("text.vktabe.kaidan.status.text", "Auto infinite stairs: Text Hint")
        translationBuilder.add("text.vktabe.kaidan.status.both", "Auto infinite stairs: Auto+Text")

        translationBuilder.add("text.vktabe.kaidan.running", "Running infinite stairs")
        translationBuilder.add("text.vktabe.kaidan.reset", "Resetting infinite stairs")
        translationBuilder.add("text.vktabe.kaidan.click.left", "Click Left")
        translationBuilder.add("text.vktabe.kaidan.click.right", "Click Right")

        // Inventory/container overlay
        translationBuilder.add("text.vktabe.kaidan.overlay.title", "Kaidan Helper")
        translationBuilder.add("text.vktabe.kaidan.overlay.hint", "Use the button or press K to cycle mode")
        translationBuilder.add("text.vktabe.kaidan.overlay.button.toggle", "Mode")
        translationBuilder.add("narration.vktabe.kaidan", "Kaidan helper overlay")
    }
}