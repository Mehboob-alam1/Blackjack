package com.ricky.nov.project.game

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel for managing Blackjack game state and logic
 */
class GameViewModel : ViewModel() {
    
    // Game state
    private val deck = Deck()
    private val playerHand = Hand()
    private val dealerHand = Hand()
    private var splitHand: Hand? = null
    private var playingSplitHand = false
    
    // Betting and balance
    private val _balance = MutableLiveData(1000) // Starting balance $1000
    val balance: LiveData<Int> = _balance
    
    private val _currentBet = MutableLiveData(100) // Default bet
    val currentBet: LiveData<Int> = _currentBet
    
    // Game flow
    private val _gameState = MutableLiveData(GameState.BETTING)
    val gameState: LiveData<GameState> = _gameState
    
    private val _message = MutableLiveData("")
    val message: LiveData<String> = _message
    
    // Hands (for UI)
    private val _playerCards = MutableLiveData<List<Card>>(emptyList())
    val playerCards: LiveData<List<Card>> = _playerCards
    
    private val _dealerCards = MutableLiveData<List<Card>>(emptyList())
    val dealerCards: LiveData<List<Card>> = _dealerCards
    
    private val _dealerCardHidden = MutableLiveData(true)
    val dealerCardHidden: LiveData<Boolean> = _dealerCardHidden
    
    private val _playerTotal = MutableLiveData(0)
    val playerTotal: LiveData<Int> = _playerTotal
    
    private val _dealerTotal = MutableLiveData(0)
    val dealerTotal: LiveData<Int> = _dealerTotal
    
    // Action buttons enabled state
    private val _canHit = MutableLiveData(false)
    val canHit: LiveData<Boolean> = _canHit
    
    private val _canStand = MutableLiveData(false)
    val canStand: LiveData<Boolean> = _canStand
    
    private val _canDouble = MutableLiveData(false)
    val canDouble: LiveData<Boolean> = _canDouble
    
    private val _canSplit = MutableLiveData(false)
    val canSplit: LiveData<Boolean> = _canSplit
    
    private val _canDeal = MutableLiveData(true)
    val canDeal: LiveData<Boolean> = _canDeal
    
    enum class GameState {
        BETTING,      // Player can place bet and deal
        PLAYING,      // Player is making decisions (hit/stand/etc)
        DEALER_TURN,  // Dealer is playing
        ROUND_END     // Round finished, showing results
    }
    
    init {
        updateUi()
    }
    
    /**
     * Sets the bet amount
     */
    fun setBet(amount: Int) {
        if (amount <= _balance.value ?: 0 && amount > 0) {
            _currentBet.value = amount
        }
    }
    
    /**
     * Deals initial cards to start a new round
     */
    fun deal() {
        val bet = _currentBet.value ?: 100
        val currentBalance = _balance.value ?: 0
        
        if (bet > currentBalance) {
            _message.value = "Insufficient balance!"
            return
        }
        
        // Reset hands
        playerHand.clear()
        dealerHand.clear()
        splitHand = null
        playingSplitHand = false
        
        // Deal cards
        playerHand.addCard(deck.draw())
        dealerHand.addCard(deck.draw())
        playerHand.addCard(deck.draw())
        dealerHand.addCard(deck.draw())
        
        _dealerCardHidden.value = true
        _gameState.value = GameState.PLAYING
        _message.value = ""
        
        // Check for blackjack
        if (playerHand.isBlackjack()) {
            if (dealerHand.isBlackjack()) {
                // Push
                endRound(RoundResult.PUSH)
            } else {
                // Player blackjack wins 1.5x
                endRound(RoundResult.BLACKJACK)
            }
        } else if (dealerHand.isBlackjack()) {
            // Dealer blackjack
            revealDealerCard()
            endRound(RoundResult.DEALER_BLACKJACK)
        }
        
        updateUi()
    }
    
    /**
     * Player hits (draws a card)
     */
    fun hit() {
        if (_gameState.value != GameState.PLAYING) return
        
        val currentHand = if (playingSplitHand) splitHand!! else playerHand
        currentHand.addCard(deck.draw())
        
        updateUi()
        
        if (currentHand.isBust()) {
            if (playingSplitHand || splitHand == null) {
                // Bust
                endRound(RoundResult.BUST)
            } else {
                // Main hand busted, switch to split hand
                playingSplitHand = true
                updateUi()
            }
        }
    }
    
    /**
     * Player stands (ends their turn)
     */
    fun stand() {
        if (_gameState.value != GameState.PLAYING) return
        
        if (!playingSplitHand && splitHand != null) {
            // Switch to split hand
            playingSplitHand = true
            updateUi()
        } else {
            // Dealer's turn
            dealerPlay()
        }
    }
    
    /**
     * Player doubles down (doubles bet, gets one card, then stands)
     */
    fun doubleDown() {
        if (_gameState.value != GameState.PLAYING) return
        
        val bet = _currentBet.value ?: 100
        val currentBalance = _balance.value ?: 0
        
        if (bet > currentBalance) {
            _message.value = "Cannot double - insufficient points"
            return
        }
        
        _currentBet.value = bet * 2
        
        val currentHand = if (playingSplitHand) splitHand!! else playerHand
        currentHand.addCard(deck.draw())
        
        updateUi()
        
        if (currentHand.isBust()) {
            endRound(RoundResult.BUST)
        } else {
            stand()
        }
    }
    
    /**
     * Player splits their pair into two hands
     */
    fun split() {
        if (_gameState.value != GameState.PLAYING || !playerHand.canSplit()) return
        
        val bet = _currentBet.value ?: 100
        val currentBalance = _balance.value ?: 0
        
        if (bet > currentBalance) {
            _message.value = "Cannot split - insufficient points"
            return
        }
        
        // Create split hand
        splitHand = Hand()
        val secondCard = playerHand.getCards()[1]
        playerHand.clear()
        playerHand.addCard(playerHand.getCards()[0])
        splitHand!!.addCard(secondCard)
        
        // Deal new cards to each hand
        playerHand.addCard(deck.draw())
        splitHand!!.addCard(deck.draw())
        
        _currentBet.value = bet * 2
        
        updateUi()
    }
    
    /**
     * Dealer plays their hand (hits until 17 or higher)
     */
    private fun dealerPlay() {
        _gameState.value = GameState.DEALER_TURN
        revealDealerCard()
        
        // Dealer hits until 17 or higher
        while (dealerHand.getValue() < 17) {
            dealerHand.addCard(deck.draw())
        }
        
        // For soft 17 rule: dealer stands on soft 17
        updateUi()
        settleRound()
    }
    
    /**
     * Reveals the dealer's hidden card
     */
    private fun revealDealerCard() {
        _dealerCardHidden.value = false
    }
    
    /**
     * Settles the round and determines winner
     */
    private fun settleRound() {
        val dealerValue = dealerHand.getValue()
        val playerValue = playerHand.getValue()
        
        val result = when {
            dealerHand.isBust() -> RoundResult.DEALER_BUST
            playerValue > dealerValue -> RoundResult.WIN
            playerValue < dealerValue -> RoundResult.LOSE
            else -> RoundResult.PUSH
        }
        
        endRound(result)
    }
    
    /**
     * Ends the round with given result
     */
    private fun endRound(result: RoundResult) {
        _gameState.value = GameState.ROUND_END
        revealDealerCard()
        
        val bet = _currentBet.value ?: 100
        val currentBalance = _balance.value ?: 0
        
        when (result) {
            RoundResult.BLACKJACK -> {
                val winnings = (bet * 1.5).toInt()
                _balance.value = currentBalance + winnings
                _message.value = "🎉 BLACKJACK! Won $winnings"
            }
            RoundResult.WIN, RoundResult.DEALER_BUST -> {
                _balance.value = currentBalance + bet
                _message.value = if (result == RoundResult.DEALER_BUST) {
                    "🎉 Dealer Bust! Won $bet"
                } else {
                    "🎉 You Win! Won $bet"
                }
            }
            RoundResult.LOSE, RoundResult.BUST, RoundResult.DEALER_BLACKJACK -> {
                _balance.value = currentBalance - bet
                _message.value = when (result) {
                    RoundResult.BUST -> "💥 Bust! Lost $bet"
                    RoundResult.DEALER_BLACKJACK -> "Dealer Blackjack! Lost $bet"
                    else -> "Dealer Wins! Lost $bet"
                }
            }
            RoundResult.PUSH -> {
                _message.value = "🤝 Push (Tie)"
            }
        }
        
        // Check for game end conditions
        val newBalance = _balance.value ?: 0
        if (newBalance <= 0) {
            _message.value = "💸 GAME OVER - Out of Points!"
            _canDeal.value = false
        } else if (newBalance >= 2000) {
            _message.value = "🎊 YOU WIN! Reached 2000 Points!"
            _canDeal.value = false
        }
        
        updateUi()
    }
    
    /**
     * Updates all UI-related LiveData
     */
    private fun updateUi() {
        val currentHand = if (playingSplitHand) splitHand!! else playerHand
        
        _playerCards.value = currentHand.getCards()
        _dealerCards.value = dealerHand.getCards()
        _playerTotal.value = currentHand.getValue()
        _dealerTotal.value = dealerHand.getValue()
        
        val state = _gameState.value ?: GameState.BETTING
        val currentBalance = _balance.value ?: 0
        val bet = _currentBet.value ?: 100
        
        _canDeal.value = state == GameState.BETTING || state == GameState.ROUND_END
        _canHit.value = state == GameState.PLAYING
        _canStand.value = state == GameState.PLAYING
        _canDouble.value = state == GameState.PLAYING && 
                          currentHand.size() == 2 && 
                          currentBalance >= bet
        _canSplit.value = state == GameState.PLAYING && 
                         playerHand.canSplit() && 
                         splitHand == null &&
                         currentBalance >= bet
        
        // Disable deal if balance is too low
        if (currentBalance < 100) {
            _canDeal.value = false
            if (state == GameState.ROUND_END && currentBalance <= 0) {
                _message.value = "💸 Game Over - Out of points!"
            }
        }
    }
    
    /**
     * Resets the game state for betting
     */
    fun resetForNewRound() {
        _gameState.value = GameState.BETTING
        _message.value = ""
        updateUi()
    }
    
    enum class RoundResult {
        BLACKJACK,
        WIN,
        LOSE,
        PUSH,
        BUST,
        DEALER_BUST,
        DEALER_BLACKJACK
    }
}


