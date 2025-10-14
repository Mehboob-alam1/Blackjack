package com.ricky.nov.project.game

/**
 * Represents a hand of cards with proper Blackjack value calculation
 */
class Hand {
    private val cards = mutableListOf<Card>()
    
    /**
     * Adds a card to the hand
     */
    fun addCard(card: Card) {
        cards.add(card)
    }
    
    /**
     * Clears all cards from the hand
     */
    fun clear() {
        cards.clear()
    }
    
    /**
     * Returns all cards in the hand
     */
    fun getCards(): List<Card> = cards.toList()
    
    /**
     * Returns the number of cards in hand
     */
    fun size(): Int = cards.size
    
    /**
     * Calculates the best total value for this hand
     * Aces are counted as 11 or 1 to give the best score without busting
     */
    fun getValue(): Int {
        var total = 0
        var aceCount = 0
        
        // First pass: count all cards (Aces as 11)
        for (card in cards) {
            total += card.rank.value
            if (card.rank.isAce) {
                aceCount++
            }
        }
        
        // Adjust Aces from 11 to 1 if needed to avoid busting
        while (total > 21 && aceCount > 0) {
            total -= 10  // Change an Ace from 11 to 1
            aceCount--
        }
        
        return total
    }
    
    /**
     * Checks if this hand is a Blackjack (Ace + 10-value card as first 2 cards)
     */
    fun isBlackjack(): Boolean {
        if (cards.size != 2) return false
        
        val hasAce = cards.any { it.rank.isAce }
        val hasTenValue = cards.any { it.rank.value == 10 && !it.rank.isAce }
        
        return hasAce && hasTenValue
    }
    
    /**
     * Checks if hand is bust (over 21)
     */
    fun isBust(): Boolean = getValue() > 21
    
    /**
     * Checks if this is a "soft" hand (has an Ace counted as 11)
     */
    fun isSoft(): Boolean {
        if (!cards.any { it.rank.isAce }) return false
        
        var total = 0
        for (card in cards) {
            total += card.rank.value
        }
        
        return total <= 21 // If we can use Ace as 11 without busting, it's soft
    }
    
    /**
     * Checks if this hand can be split (two cards of same rank)
     */
    fun canSplit(): Boolean {
        return cards.size == 2 && cards[0].rank == cards[1].rank
    }
    
    override fun toString(): String {
        return cards.joinToString(", ") { it.toString() } + " = ${getValue()}"
    }
}


