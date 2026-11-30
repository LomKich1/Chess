package com.example.chess.domain

enum class BotDifficulty(val title: String, val stockfishDepth: Int) {
    EASY("Лёгкий", 4), MEDIUM("Средний", 8), HARD("Сложный", 12), EXPERT("Эксперт", 18);
    companion object { fun fromName(value: String?) = entries.firstOrNull { it.name == value } ?: MEDIUM }
}
