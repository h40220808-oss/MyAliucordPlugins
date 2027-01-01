package com.example.aliucord.fixthreads

import android.content.Context
import com.aliucord.annotations.AliucordPlugin
import com.aliucord.entities.Plugin
import com.aliucord.patcher.Hook
import com.discord.api.message.Message
import com.discord.models.message.Message as ModelMessage

@AliucordPlugin
class FixThreadMarkdown : Plugin() {

    override fun start(context: Context) {
        // Hookt in die Verarbeitung der Nachrichten-Inhalte ein, bevor sie gezeichnet werden
        patcher.patch(
            ModelMessage::class.java.getDeclaredMethod("getContent"),
            Hook { callFrame ->
                val original = callFrame.result as? String ?: return@Hook
                
                // Ersetzt Markdown-Überschriften (# Text, ## Text), die in 126.21 oft kaputt gehen
                var fixed = original.replace(Regex("(?m)^#{1,3}\\s+"), "")
                
                // Entfernt ggf. leere Bullet-Kombinationen (z. B. "- - " oder "• • ")
                fixed = fixed.replace(Regex("(?m)^[•\\-\\*]\\s+[•\\-\\*]\\s*"), "")
                
                callFrame.result = fixed
            }
        )
    }

    override fun stop(context: Context) {
        patcher.unpatchAll()
    }
}
