package com.silver.cards.games.hokm

import com.silver.cards.core.PlayingCard
import com.silver.cards.core.Rank
import com.silver.cards.core.Suit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HokmRulesTest {

    @Test
    fun teamsAreOppositeSeats() {
        assertEquals(0, HokmRules.teamOf(0))
        assertEquals(1, HokmRules.teamOf(1))
        assertEquals(0, HokmRules.teamOf(2))
        assertEquals(1, HokmRules.teamOf(3))
    }

    @Test
    fun playerMustFollowLedSuitWhenPossible() {
        val hand = listOf(
            card(Suit.HEARTS, Rank.TWO),
            card(Suit.HEARTS, Rank.ACE),
            card(Suit.CLUBS, Rank.KING)
        )

        assertEquals(
            listOf(card(Suit.HEARTS, Rank.TWO), card(Suit.HEARTS, Rank.ACE)),
            HokmRules.legalCards(hand, Suit.HEARTS)
        )
    }

    @Test
    fun anySuitIsLegalWhenPlayerCannotFollow() {
        val hand = listOf(card(Suit.CLUBS, Rank.TWO), card(Suit.SPADES, Rank.ACE))
        assertEquals(hand, HokmRules.legalCards(hand, Suit.HEARTS))
    }

    @Test
    fun highestTrumpWinsEvenWhenAnotherSuitWasLed() {
        val plays = listOf(
            PlayedCard(0, card(Suit.HEARTS, Rank.ACE)),
            PlayedCard(1, card(Suit.SPADES, Rank.TWO)),
            PlayedCard(2, card(Suit.SPADES, Rank.KING)),
            PlayedCard(3, card(Suit.CLUBS, Rank.ACE))
        )

        assertEquals(2, HokmRules.winningPlay(plays, Suit.SPADES).playerIndex)
    }

    @Test
    fun highestCardOfLedSuitWinsWhenNoTrumpWasPlayed() {
        val plays = listOf(
            PlayedCard(0, card(Suit.HEARTS, Rank.TEN)),
            PlayedCard(1, card(Suit.CLUBS, Rank.ACE)),
            PlayedCard(2, card(Suit.HEARTS, Rank.KING)),
            PlayedCard(3, card(Suit.DIAMONDS, Rank.ACE))
        )

        assertEquals(2, HokmRules.winningPlay(plays, Suit.SPADES).playerIndex)
    }

    @Test
    fun offSuitNonTrumpCannotBeatLedSuit() {
        val plays = listOf(
            PlayedCard(0, card(Suit.HEARTS, Rank.TWO)),
            PlayedCard(1, card(Suit.CLUBS, Rank.ACE)),
            PlayedCard(2, card(Suit.DIAMONDS, Rank.KING)),
            PlayedCard(3, card(Suit.HEARTS, Rank.THREE))
        )

        assertTrue(HokmRules.winningPlay(plays, Suit.SPADES).playerIndex != 1)
        assertEquals(3, HokmRules.winningPlay(plays, Suit.SPADES).playerIndex)
    }

    private fun card(suit: Suit, rank: Rank) = PlayingCard(suit, rank)
}
