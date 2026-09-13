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
        translationBuilder.add("text.vktabe.kaidan.overlay.button.tooltip", "モード切替: 停止、執行、テキストのみ")
        translationBuilder.add("text.vktabe.kaidan.overlay.settings", "設定")
        translationBuilder.add("text.vktabe.kaidan.overlay.settings.tooltip", "設定画面を開きます")
        translationBuilder.add("text.vktabe.kaidan.overlay.stopped", "次の行動: なし（モードが停止中）")
        translationBuilder.add("text.vktabe.kaidan.overlay.delay", "間隔: %s")
        translationBuilder.add("text.vktabe.kaidan.overlay.hint", "%s で設定を開く - タイトルをドラッグで移動")
        translationBuilder.add("text.vktabe.kaidan.overlay.clicks", "%d 回クリック")

        translationBuilder.add("text.vktabe.kaidan.setup.ready", "準備: OK")
        translationBuilder.add("text.vktabe.kaidan.setup.no_lever", "不足: 中央スロットのレバー")
        translationBuilder.add("text.vktabe.kaidan.setup.no_carpet", "不足: ホットバー5-9のカーペット")
        translationBuilder.add("text.vktabe.kaidan.setup.no_head", "不足: ホットバー5-9のプレイヤーの頭")
        translationBuilder.add("text.vktabe.kaidan.setup.not_adjacent", "カーペットと頭は隣同士の必要あり")

        translationBuilder.add("text.vktabe.kaidan.delay.none", "なし")
        translationBuilder.add("text.vktabe.kaidan.delay.fixed", "%s")
        translationBuilder.add("text.vktabe.kaidan.delay.random", "%s - %s")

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
        translationBuilder.add("option.vktabe.kaidan.show_hint", "オーバーレイにキー表示")
    }
}

