package com.silver.cards.games.hokm

import com.silver.cards.core.CardDeck
import com.silver.cards.core.PlayingCard
import com.silver.cards.core.Suit

data class TrickResult(
    val trickNumber: Int,
    val winnerIndex: Int,
    val winningCard: PlayingCard,
    val teamTricks: List<Int>,
    val winningTeam: Int?
)

/**
 * State machine for one complete Hokm hand.
 *
 * Seats 0 and 2 form team 0; seats 1 and 3 form team 1.
 * The selected hakem leads the first trick. The winner of each
 * trick leads the next one.
 */
class HokmRound private constructor(
    initialHands: List<List<PlayingCard>>,
    val trump: Suit,
    firstPlayerIndex: Int
) {
    private val playerHands = initialHands.map { it.toMutableList() }
    private val currentTrick = mutableListOf<PlayedCard>()
    private val completedTrick = mutableListOf<PlayedCard>()
    private val trickScores = mutableListOf(0, 0)
    private var completedTricks = 0

    var currentPlayerIndex: Int = firstPlayerIndex
        private set

    val hands: List<List<PlayingCard>>
        get() = playerHands.map { it.toList() }

    val tableCards: List<PlayedCard>
        get() = currentTrick.toList()

    /** The most recently completed trick, retained for the table display. */
    val lastTrick: List<PlayedCard>
        get() = completedTrick.toList()

    val teamTricks: List<Int>
        get() = trickScores.toList()

    val isFinished: Boolean
        get() = trickScores.any { it >= TRICKS_TO_WIN } || completedTricks == HokmRules.CARDS_PER_PLAYER

    val tricksPlayed: Int
        get() = completedTricks

    fun legalCardsForCurrentPlayer(): List<PlayingCard> {
        check(!isFinished) { "This Hokm hand has finished" }
        val ledSuit = currentTrick.firstOrNull()?.card?.suit
        return HokmRules.legalCards(playerHands[currentPlayerIndex], ledSuit)
    }

    /**
     * Plays a card for the player whose turn it currently is.
     * Returns null until the fourth card completes the trick.
     */
    fun playCard(playerIndex: Int, card: PlayingCard): TrickResult? {
        check(!isFinished) { "This Hokm hand has finished" }
        require(playerIndex == currentPlayerIndex) { "It is not this player's turn" }

        val hand = playerHands[playerIndex]
        require(card in hand) { "The player does not hold this card" }
        require(card in legalCardsForCurrentPlayer()) {
            "A player must follow the led suit when possible"
        }

        hand.remove(card)
        currentTrick += PlayedCard(playerIndex, card)

        if (currentTrick.size < HokmRules.PLAYER_COUNT) {
            currentPlayerIndex = (currentPlayerIndex + 1) % HokmRules.PLAYER_COUNT
            return null
        }

        val winningPlay = HokmRules.winningPlay(currentTrick, trump)
        val winner = winningPlay.playerIndex
        val winningTeam = HokmRules.teamOf(winner)
        trickScores[winningTeam] += 1
        completedTricks += 1

        val result = TrickResult(
            trickNumber = completedTricks,
            winnerIndex = winner,
            winningCard = winningPlay.card,
            teamTricks = trickScores.toList(),
            winningTeam = if (trickScores[winningTeam] >= TRICKS_TO_WIN) winningTeam else null
        )

        completedTrick.clear()
        completedTrick.addAll(currentTrick)
        currentTrick.clear()
        currentPlayerIndex = winner
        return result
    }

    companion object {
        const val TRICKS_TO_WIN = 7

        fun start(
            hakemIndex: Int,
            trump: Suit,
            shuffle: Boolean = true
        ): HokmRound {
            require(hakemIndex in 0 until HokmRules.PLAYER_COUNT)
            val hands = CardDeck(shuffle).deal(
                cardsPerPlayer = HokmRules.CARDS_PER_PLAYER,
                playerCount = HokmRules.PLAYER_COUNT
            )
            return HokmRound(hands, trump, hakemIndex)
        }

        /** Useful for deterministic games and rule tests. */
        fun fromHands(
            hands: List<List<PlayingCard>>,
            hakemIndex: Int,
            trump: Suit
        ): HokmRound {
            require(hakemIndex in 0 until HokmRules.PLAYER_COUNT)
            require(hands.size == HokmRules.PLAYER_COUNT)
            require(hands.all { it.size == HokmRules.CARDS_PER_PLAYER })
            require(hands.flatten().toSet().size == 52) {
                "A Hokm hand must contain all 52 unique cards"
            }
            return HokmRound(hands, trump, hakemIndex)
        }
    }
}
