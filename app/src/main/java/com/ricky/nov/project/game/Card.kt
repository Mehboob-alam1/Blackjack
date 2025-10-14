package com.ricky.nov.project.game

/**
 * Represents a playing card in the deck
 */
data class Card(
    val rank: Rank,
    val suit: Suit
) {
    enum class Rank(val value: Int, val displayName: String) {
        TWO(2, "2"),
        THREE(3, "3"),
        FOUR(4, "4"),
        FIVE(5, "5"),
        SIX(6, "6"),
        SEVEN(7, "7"),
        EIGHT(8, "8"),
        NINE(9, "9"),
        TEN(10, "10"),
        JACK(10, "J"),
        QUEEN(10, "Q"),
        KING(10, "K"),
        ACE(11, "A"); // Ace is 11 by default, can be counted as 1
        
        val isAce: Boolean get() = this == ACE
    }
    
    enum class Suit(val symbol: String) {
        CLUBS("♣"),
        DIAMONDS("♦"),
        HEARTS("♥"),
        SPADES("♠")
    }
    
    /**
     * Returns the resource name for this card's image
     * Format: card_[rank][suit] e.g., card_as (ace of spades)
     */
    fun getResourceName(): String {
        val rankShort = when (rank) {
            Rank.ACE -> "a"
            Rank.JACK -> "j"
            Rank.QUEEN -> "q"
            Rank.KING -> "k"
            else -> rank.value.toString()
        }
        val suitShort = when (suit) {
            Suit.CLUBS -> "c"
            Suit.DIAMONDS -> "d"
            Suit.HEARTS -> "h"
            Suit.SPADES -> "s"
        }
        return "card_$rankShort$suitShort"
    }
    
    override fun toString(): String = "${rank.displayName}${suit.symbol}"
}


