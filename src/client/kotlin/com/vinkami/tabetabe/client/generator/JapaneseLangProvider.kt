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
        translationBuilder.add("text.vktabe.kaidan.status.auto", "自動無限階段: 執行")
        translationBuilder.add("text.vktabe.kaidan.status.text", "自動無限階段: テキストのみ")

        translationBuilder.add("text.vktabe.kaidan.running", "無限階段執行中")
        translationBuilder.add("text.vktabe.kaidan.reset", "無限階段リセット")

        translationBuilder.add("text.vktabe.kaidan.click.left", "行動：左クリック")
        translationBuilder.add("text.vktabe.kaidan.click.right", "行動：右クリック")

        translationBuilder.add("text.vktabe.kaidan.overlay.title", "無限階段アシスト")
        translationBuilder.add("text.vktabe.kaidan.overlay.button", "モード")

        translationBuilder.add("screen.vktabe.kaidan", "無限階段アシスト")

        translationBuilder.add("option.vktabe.kaidan.mode", "モード")
        translationBuilder.add("option.vktabe.kaidan.mode.stop", "停止")
        translationBuilder.add("option.vktabe.kaidan.mode.auto", "執行")
        translationBuilder.add("option.vktabe.kaidan.mode.text", "テキストのみ")

        translationBuilder.add("option.vktabe.kaidan.delay", "クリック間隔")
        translationBuilder.add("option.vktabe.kaidan.delay.none", "なし")
        translationBuilder.add("option.vktabe.kaidan.delay.fixed", "固定")
        translationBuilder.add("option.vktabe.kaidan.delay.random", "ランダム")

        translationBuilder.add("option.vktabe.kaidan.sleep_time.fixed", "間隔")
        translationBuilder.add("option.vktabe.kaidan.sleep_time.min", "最小間隔")
        translationBuilder.add("option.vktabe.kaidan.sleep_time.max", "最大間隔")
    }
}