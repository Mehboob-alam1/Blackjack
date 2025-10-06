package com.mehboob.blackjack

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var tvPoints: TextView
    private lateinit var tvBet: TextView
    private lateinit var tvStatus: TextView
    private lateinit var llPlayerCards: LinearLayout
    private lateinit var llDealerCards: LinearLayout
    private lateinit var btnHit: Button
    private lateinit var btnStand: Button
    private lateinit var btnNewRound: Button

    private var playerPoints: Int = 1
    private var currentBet: Int = 1

    data class Card(val rank: Int, val suit: Suit)
    enum class Suit { CLUBS, DIAMONDS, HEARTS, SPADES }

    private val deck: MutableList<Card> = mutableListOf()
    private var deckIndex: Int = 0

    private val playerHand: MutableList<Card> = mutableListOf()
    private val dealerHand: MutableList<Card> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)

        tvPoints = findViewById(R.id.tvPoints)
        tvBet = findViewById(R.id.tvBet)
        tvStatus = findViewById(R.id.tvStatus)
        llPlayerCards = findViewById(R.id.llPlayerCards)
        llDealerCards = findViewById(R.id.llDealerCards)
        btnHit = findViewById(R.id.btnHit)
        btnStand = findViewById(R.id.btnStand)
        btnNewRound = findViewById(R.id.btnNewRound)

        playerPoints = intent.getIntExtra(EXTRA_START_POINTS, 1)

        setupClicks()
        startRound()
    }

    private fun setupClicks() {
        btnHit.setOnClickListener {
            playerHand.add(drawCard())
            updateUi()
            if (handValue(playerHand) > 21) {
                endRound(result = Result.LOSE)
            }
        }
        btnStand.setOnClickListener {
            dealerPlay()
            settleRound()
        }
        btnNewRound.setOnClickListener {
            startRound()
        }
    }

    private fun startRound() {
        currentBet = 1
        tvStatus.text = ""
        playerHand.clear()
        dealerHand.clear()
        buildAndShuffleDeck()
        playerHand.add(drawCard())
        playerHand.add(drawCard())
        dealerHand.add(drawCard())
        dealerHand.add(drawCard())
        updateUi()
    }

    private fun dealerPlay() {
        while (handValue(dealerHand) < 17) {
            dealerHand.add(drawCard())
        }
        updateUi()
    }

    private fun settleRound() {
        val player = handValue(playerHand)
        val dealer = handValue(dealerHand)
        val result = when {
            player > 21 -> Result.LOSE
            dealer > 21 -> Result.WIN
            player > dealer -> Result.WIN
            player < dealer -> Result.LOSE
            else -> Result.PUSH
        }
        endRound(result)
    }

    private fun endRound(result: Result) {
        when (result) {
            Result.WIN -> {
                playerPoints += currentBet
                tvStatus.text = "You won"
            }
            Result.LOSE -> {
                playerPoints -= currentBet
                tvStatus.text = "You lost"
            }
            Result.PUSH -> {
                tvStatus.text = "Push"
            }
        }
        updateUi()

        val gameOver = playerPoints <= 0 || playerPoints >= 10
        btnNewRound.isEnabled = !gameOver
        btnHit.isEnabled = !gameOver
        btnStand.isEnabled = !gameOver

        if (gameOver) {
            tvStatus.text = if (playerPoints >= 10) "You reached 10 points!" else "Game over"
        }
    }

    private fun updateUi() {
        tvPoints.text = "Point ${playerPoints}"
        tvBet.text = "Bet ${currentBet}"

        renderHand(llPlayerCards, playerHand)
        renderHand(llDealerCards, dealerHand)
    }

    private fun buildAndShuffleDeck() {
        deck.clear()
        for (s in Suit.values()) {
            for (r in 1..13) {
                deck.add(Card(r, s))
            }
        }
        // Simple shuffle
        deck.shuffle(Random(System.currentTimeMillis()))
        deckIndex = 0
    }

    private fun drawCard(): Card {
        if (deckIndex >= deck.size) buildAndShuffleDeck()
        return deck[deckIndex++]
    }

    private fun handValue(cards: List<Card>): Int {
        var total = 0
        var aceCount = 0
        for (c in cards) {
            when (c.rank) {
                1 -> {
                    aceCount += 1
                    total += 11
                }
                in 11..13 -> total += 10
                else -> total += c.rank
            }
        }
        // Downgrade Aces from 11 to 1 while busting
        while (total > 21 && aceCount > 0) {
            total -= 10
            aceCount -= 1
        }
        return total
    }

    private fun cardResId(card: Card): Int {
        val rankShort = when (card.rank) {
            1 -> "a"
            11 -> "j"
            12 -> "q"
            13 -> "k"
            else -> card.rank.toString()
        }
        val suitShort = when (card.suit) {
            Suit.CLUBS -> "c"
            Suit.DIAMONDS -> "d"
            Suit.HEARTS -> "h"
            Suit.SPADES -> "s"
        }
        val rankName = when (card.rank) {
            1 -> "ace"
            2 -> "two"
            3 -> "three"
            4 -> "four"
            5 -> "five"
            6 -> "six"
            7 -> "seven"
            8 -> "eight"
            9 -> "nine"
            10 -> "ten"
            11 -> "jack"
            12 -> "queen"
            13 -> "king"
            else -> card.rank.toString()
        }
        val suitName = when (card.suit) {
            Suit.CLUBS -> "clubs"
            Suit.DIAMONDS -> "diamonds"
            Suit.HEARTS -> "hearts"
            Suit.SPADES -> "spades"
        }

        // Try multiple common filename patterns (all lowercase underscores)
        val candidates = listOf(
            // Our default
            "card_${rankShort}${suitShort}",
            // Descriptive names
            "${rankName}_of_${suitName}",
            "${rankShort}_of_${suitName}",
            "${rankName}_${suitName}",
            // Without separators
            "${rankName}${suitName}",
            // Prefixed variants
            "card_${rankName}_of_${suitName}",
            "card_${rankName}_${suitName}"
        )

        for (name in candidates) {
            val id = resources.getIdentifier(name, "drawable", packageName)
            if (id != 0) return id
        }

        // Fallback to a generic card back if provided
        val backId = resources.getIdentifier("card_back", "drawable", packageName)
        return backId
    }

    private fun renderHand(container: ViewGroup, cards: List<Card>) {
        container.removeAllViews()
        val density = resources.displayMetrics.density
        val width = (72 * density).toInt()
        val height = (96 * density).toInt()
        val margin = (6 * density).toInt()
        for ((index, card) in cards.withIndex()) {
            val iv = ImageView(this)
            iv.layoutParams = ViewGroup.MarginLayoutParams(width, height).apply {
                rightMargin = margin
            }
            val res = if (container === llDealerCards && index == 0 && tvStatus.text.isEmpty()) {
                // Hide dealer's first card until round ends
                resources.getIdentifier("card_back", "drawable", packageName)
            } else {
                cardResId(card)
            }
            if (res != 0) iv.setImageResource(res)
            container.addView(iv)
        }
    }

    enum class Result { WIN, LOSE, PUSH }

    companion object {
        const val EXTRA_START_POINTS = "extra_start_points"
    }
}


