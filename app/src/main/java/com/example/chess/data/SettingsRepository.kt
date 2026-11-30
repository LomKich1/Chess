package com.example.chess.data

import android.content.Context
import com.example.chess.domain.BotDifficulty

class SettingsRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("chess_settings", Context.MODE_PRIVATE)
    var flipped: Boolean
        get() = prefs.getBoolean("board_flipped", false)
        set(value) { prefs.edit().putBoolean("board_flipped", value).apply() }
    var difficulty: BotDifficulty
        get() = BotDifficulty.fromName(prefs.getString("bot_difficulty", BotDifficulty.MEDIUM.name))
        set(value) { prefs.edit().putString("bot_difficulty", value.name).apply() }
}
