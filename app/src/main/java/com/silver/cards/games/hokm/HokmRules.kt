package com.silver.cards.games.hokm

import com.silver.cards.core.PlayingCard
import com.silver.cards.core.Suit

data class PlayedCard(
    val playerIndex: Int,
    val card: PlayingCard
)

object HokmRules {
    const val PLAYER_COUNT = 4
    const val CARDS_PER_PLAYER = 13

    fun teamOf(playerIndex: Int): Int {
        require(playerIndex in 0 until PLAYER_COUNT)
        return playerIndex % 2
    }

    /**
     * In Hokm, a player must follow the suit led when possible.
     * If they do not hold that suit, any card may be played.
     */
    fun legalCards(hand: List<PlayingCard>, ledSuit: Suit?): List<PlayingCard> {
        if (ledSuit == null) return hand
        val matchingSuit = hand.filter { it.suit == ledSuit }
        return if (matchingSuit.isNotEmpty()) matchingSuit else hand
    }

    /**
     * Resolves a complete four-player trick.
     * Highest trump wins; if no trump was played, highest card
     * of the suit led wins. Rank strength follows Rank.value.
     */
    fun winningPlay(plays: List<PlayedCard>, trump: Suit): PlayedCard {
        require(plays.size == PLAYER_COUNT) { "A Hokm trick must contain four cards" }
        require(plays.map { it.playerIndex }.toSet().size == PLAYER_COUNT) {
            "Each player must contribute exactly one card"
        }

        val ledSuit = plays.first().card.suit
        val trumps = plays.filter { it.card.suit == trump }
        val candidates = if (trumps.isNotEmpty()) {
            trumps
        } else {
            plays.filter { it.card.suit == ledSuit }
        }
        return candidates.maxBy { it.card.rank.value }
    }

    fun nextPlayer(winnerIndex: Int): Int {
        require(winnerIndex in 0 until PLAYER_COUNT)
        return winnerIndex
    }
}
