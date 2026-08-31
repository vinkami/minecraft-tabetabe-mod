package com.vinkami.tabetabe.client.generator

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.minecraft.core.HolderLookup
import java.util.concurrent.CompletableFuture

class JapaneseLangProvider(dataOutput: FabricPackOutput, registryLookup: CompletableFuture<HolderLookup.Provider>):
    FabricLanguageProvider(dataOutput, "ja_jp", registryLookup) {

    override fun generateTranslations(holderLookup: HolderLookup.Provider, translationBuilder: TranslationBuilder) {
        translationBuilder.add("key.category.vktabe.tabetabe", "たべたべ")
        translationBuilder.add("key.vktabe.kaidan", "無限階段アシスト")

        translationBuilder.add("text.vktabe.kaidan.status.stop", "自動無限階段: 停止")
        translationBuilder.add("text.vktabe.kaidan.status.auto", "自動無限階段: 自動実行")
        translationBuilder.add("text.vktabe.kaidan.status.text", "自動無限階段: テキストのみ")
        translationBuilder.add("text.vktabe.kaidan.status.both", "自動無限階段: 自動+テキスト")

        translationBuilder.add("text.vktabe.kaidan.running", "無限階段実行中")
        translationBuilder.add("text.vktabe.kaidan.reset", "無限階段リセット")
        translationBuilder.add("text.vktabe.kaidan.click.left", "左クリック")
        translationBuilder.add("text.vktabe.kaidan.click.right", "右クリック")

        // Inventory/container overlay
        translationBuilder.add("text.vktabe.kaidan.overlay.title", "階段ヘルパー")
        translationBuilder.add("text.vktabe.kaidan.overlay.hint", "ボタンまたはKキーでモード切替")
        translationBuilder.add("text.vktabe.kaidan.overlay.button.toggle", "モード")
        translationBuilder.add("narration.vktabe.kaidan", "階段ヘルパーオーバーレイ")
    }
}