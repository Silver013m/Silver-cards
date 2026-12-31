package com.silver.cards.core

enum class CardGame(
    val titleFa: String,
    val titleEn: String,
    val playersMin: Int,
    val playersMax: Int
) {
    HOKM("حکم", "HOKM", 4, 4),
    PASUR("چهاربرگ", "PASUR", 2, 4),
    SHELEM("شلم", "SHELEM", 4, 4),
    TEXAS_HOLDEM("پوکر تگزاس", "TEXAS HOLD'EM", 2, 9),
    BLACKJACK("بلک‌جک", "BLACKJACK", 1, 7),
    RUMMY("رامی", "RUMMY", 2, 6)
}

enum class PlayMode(val titleFa: String) {
    SOLO_AI("تک‌نفره با هوش مصنوعی"),
    PRIVATE_ONLINE("چندنفره آنلاین خصوصی")
}
