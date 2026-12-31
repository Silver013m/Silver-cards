package com.silver.cards.core

enum class Suit(val symbol: String, val labelFa: String) {
    CLUBS("♣", "گشنیز"),
    DIAMONDS("♦", "خشت"),
    HEARTS("♥", "دل"),
    SPADES("♠", "پیک")
}

enum class Rank(val value: Int, val label: String) {
    TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
    SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"),
    TEN(10, "10"), JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"),
    ACE(14, "A")
}

data class PlayingCard(
    val suit: Suit,
    val rank: Rank
) {
    val shortLabel: String get() = "${rank.label}${suit.symbol}"
    val isRed: Boolean get() = suit == Suit.HEARTS || suit == Suit.DIAMONDS
}

/**
 * Standard 52-card deck. A fresh deck is shuffled by default.
 * Jokers are intentionally excluded from the first-release ruleset.
 */
class CardDeck(shuffleOnCreate: Boolean = true) {
    private val cards = Suit.entries.flatMap { suit ->
        Rank.entries.map { rank -> PlayingCard(suit, rank) }
    }.toMutableList()

    init {
        if (shuffleOnCreate) cards.shuffle()
    }

    val remaining: Int get() = cards.size

    fun draw(): PlayingCard? =
        if (cards.isEmpty()) null else cards.removeAt(cards.lastIndex)

    fun deal(cardsPerPlayer: Int, playerCount: Int): List<List<PlayingCard>> {
        require(cardsPerPlayer >= 0) { "cardsPerPlayer cannot be negative" }
        require(playerCount > 0) { "playerCount must be positive" }
        require(cardsPerPlayer * playerCount <= cards.size) {
            "Not enough cards remaining to complete the deal"
        }

        return List(playerCount) {
            List(cardsPerPlayer) { draw()!! }
        }
    }

    fun reset(shuffle: Boolean = true) {
        cards.clear()
        cards += Suit.entries.flatMap { suit ->
            Rank.entries.map { rank -> PlayingCard(suit, rank) }
        }
        if (shuffle) cards.shuffle()
    }
}
