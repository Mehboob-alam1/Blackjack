package com.ricky.nov.project.game

import kotlin.random.Random

/**
 * Represents a standard 52-card deck
 */
class Deck {
    private val cards = mutableListOf<Card>()
    private var currentIndex = 0
    
    init {
        reset()
    }
    
    /**
     * Creates a fresh deck of 52 cards and shuffles it
     */
    fun reset() {
        cards.clear()
        currentIndex = 0
        
        // Create all 52 cards
        for (suit in Card.Suit.values()) {
            for (rank in Card.Rank.values()) {
                cards.add(Card(rank, suit))
            }
        }
        
        shuffle()
    }
    
    /**
     * Shuffles the deck using Fisher-Yates algorithm
     */
    fun shuffle() {
        cards.shuffle(Random(System.currentTimeMillis()))
        currentIndex = 0
    }
    
    /**
     * Draws a card from the deck
     * If deck runs out, it automatically resets and shuffles
     */
    fun draw(): Card {
        if (currentIndex >= cards.size) {
            reset() // Reshuffle when we run out
        }
        return cards[currentIndex++]
    }
    
    /**
     * Returns number of cards remaining in deck
     */
    fun cardsRemaining(): Int = cards.size - currentIndex
}


