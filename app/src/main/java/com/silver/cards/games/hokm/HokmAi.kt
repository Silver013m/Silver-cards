package com.silver.cards.games.hokm

import com.silver.cards.core.PlayingCard
import com.silver.cards.core.Suit

/**
 * Lightweight rule-based Hokm opponent.
 *
 * It follows suit, avoids overtaking a partner who is already winning,
 * and otherwise tries to win with the cheapest card that can take the trick.
 * This is a deterministic first-release AI, not a learning model.
 */
object HokmAi {

    fun chooseCard(
        hand: List<PlayingCard>,
        table: List<PlayedCard>,
        trump: Suit,
        playerIndex: Int
    ): PlayingCard {
        require(playerIndex in 0 until HokmRules.PLAYER_COUNT)
        require(hand.isNotEmpty()) { "AI hand cannot be empty" }
        require(table.size < HokmRules.PLAYER_COUNT) { "The trick is already complete" }
        require(table.all { it.playerIndex != playerIndex }) {
            "AI player has already played in this trick"
        }

        val ledSuit = table.firstOrNull()?.card?.suit
        val legal = HokmRules.legalCards(hand, ledSuit)
        if (table.isEmpty()) return chooseLead(legal, trump)

        val currentWinner = winningPlaySoFar(table, trump)
        val partnerIsWinning = HokmRules.teamOf(currentWinner.playerIndex) ==
            HokmRules.teamOf(playerIndex)

        if (partnerIsWinning) return legal.minWithOrNull(cardCostComparator(trump))!!

        val winningChoices = legal.filter { candidate ->
            beats(
                candidate,
                currentWinner.card,
                ledSuit!!,
                trump
            )
        }

        return winningChoices.minWithOrNull(cardCostComparator(trump))
            ?: legal.minWithOrNull(cardCostComparator(trump))!!
    }

    private fun chooseLead(cards: List<PlayingCard>, trump: Suit): PlayingCard {
        // Prefer a low non-trump lead; preserve high cards and trump where possible.
        val nonTrump = cards.filter { it.suit != trump }
        return (nonTrump.ifEmpty { cards })
            .minWithOrNull(cardCostComparator(trump))!!
    }

    private fun winningPlaySoFar(
        plays: List<PlayedCard>,
        trump: Suit
    ): PlayedCard {
        val ledSuit = plays.first().card.suit
        return plays.reduce { best, candidate ->
            if (beats(candidate.card, best.card, ledSuit, trump)) candidate else best
        }
    }

    private fun beats(
        candidate: PlayingCard,
        incumbent: PlayingCard,
        ledSuit: Suit,
        trump: Suit
    ): Boolean {
        val candidateTrump = candidate.suit == trump
        val incumbentTrump = incumbent.suit == trump
        if (candidateTrump != incumbentTrump) return candidateTrump

        val candidateInLedSuit = candidate.suit == ledSuit
        val incumbentInLedSuit = incumbent.suit == ledSuit
        if (candidateInLedSuit != incumbentInLedSuit) return candidateInLedSuit

        if (candidate.suit != incumbent.suit) return false
        return candidate.rank.value > incumbent.rank.value
    }

    private fun cardCostComparator(trump: Suit): Comparator<PlayingCard> =
        compareBy<PlayingCard> { if (it.suit == trump) 1 else 0 }
            .thenBy { it.rank.value }
            .thenBy { it.suit.ordinal }
}
