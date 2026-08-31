package com.vinkami.tabetabe.client

import com.vinkami.tabetabe.client.generator.EnglishLangProvider
import com.vinkami.tabetabe.client.generator.JapaneseLangProvider
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator

class TabetabeDataGenerator: DataGeneratorEntrypoint {
    override fun onInitializeDataGenerator(fabricDataGenerator: FabricDataGenerator) {
        val pack = fabricDataGenerator.createPack()
        pack.addProvider { dataOutput, registryLookup -> EnglishLangProvider(dataOutput, registryLookup) }
        pack.addProvider { dataOutput, registryLookup -> JapaneseLangProvider(dataOutput, registryLookup) }
    }
}