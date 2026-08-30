package com.vinkami.tabetabe.client.generator

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class EnglishLangProvider(dataOutput: FabricPackOutput, registryLookup: CompletableFuture<HolderLookup.Provider>):
    FabricLanguageProvider(dataOutput, "en_us", registryLookup) {

    override fun generateTranslations(holderLookup: HolderLookup.Provider, translationBuilder: TranslationBuilder) {
        translationBuilder.add("key.category.vinkami-tabetabe.tabetabe", "Tabetabe")
        translationBuilder.add("key.tabetabe.kaidan", "Activate/Deactivate auto infinite stairs")
    }
}