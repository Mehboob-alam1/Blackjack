package com.ricky.nov.project.game

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Main Game Activity for Blackjack
 * Implements MVVM pattern with GameViewModel
 */
class GameActivity : AppCompatActivity() {

    private val viewModel: GameViewModel by viewModels()
    
    // UI Elements
    private lateinit var tvBalance: TextView
    private lateinit var tvBet: TextView
    private lateinit var tvPlayerTotal: TextView
    private lateinit var tvDealerTotal: TextView
    private lateinit var tvMessage: TextView
    private lateinit var llPlayerCards: LinearLayout
    private lateinit var llDealerCards: LinearLayout
    private lateinit var btnDeal: Button
    private lateinit var btnHit: ImageButton
    private lateinit var btnStand: ImageButton
    private lateinit var btnDouble: Button
    private lateinit var btnSplit: Button
    private lateinit var betSeekBar: SeekBar
    private lateinit var tvBetAmount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Fullscreen mode
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        
        setContentView(R.layout.activity_game)

        initializeViews()
        setupObservers()
        setupClickListeners()
    }
    
    /**
     * Initialize all UI views
     */
    private fun initializeViews() {
        tvBalance = findViewById(R.id.tvBalance)
        tvBet = findViewById(R.id.tvBet)
        tvPlayerTotal = findViewById(R.id.tvPlayerTotal)
        tvDealerTotal = findViewById(R.id.tvDealerTotal)
        tvMessage = findViewById(R.id.tvMessage)
        llPlayerCards = findViewById(R.id.llPlayerCards)
        llDealerCards = findViewById(R.id.llDealerCards)
        btnDeal = findViewById(R.id.btnDeal)
        btnHit = findViewById(R.id.btnHit)
        btnStand = findViewById(R.id.btnStand)
        btnDouble = findViewById(R.id.btnDouble)
        btnSplit = findViewById(R.id.btnSplit)
        betSeekBar = findViewById(R.id.betSeekBar)
        tvBetAmount = findViewById(R.id.tvBetAmount)
    }
    
    /**
     * Setup observers for ViewModel LiveData
     */
    private fun setupObservers() {
        // Balance
        viewModel.balance.observe(this) { balance ->
            tvBalance.text = "Points: $balance"
            
            // Update bet seekbar max
            betSeekBar.max = balance.coerceAtMost(500)
        }
        
        // Current bet
        viewModel.currentBet.observe(this) { bet ->
            tvBet.text = "Bet: $bet"
        }
        
        // Player cards
        viewModel.playerCards.observe(this) { cards ->
            renderHand(llPlayerCards, cards, false)
        }
        
        // Dealer cards
        viewModel.dealerCards.observe(this) { cards ->
            val hideFirst = viewModel.dealerCardHidden.value ?: true
            renderHand(llDealerCards, cards, hideFirst)
        }
        
        // Player total
        viewModel.playerTotal.observe(this) { total ->
            tvPlayerTotal.text = "Player: $total"
        }
        
        // Dealer total
        viewModel.dealerTotal.observe(this) { total ->
            val hideFirst = viewModel.dealerCardHidden.value ?: true
            if (hideFirst && total > 0) {
                tvDealerTotal.text = "Dealer: ?"
            } else {
                tvDealerTotal.text = "Dealer: $total"
            }
        }
        
        // Message
        viewModel.message.observe(this) { message ->
            tvMessage.text = message
            tvMessage.visibility = if (message.isEmpty()) View.GONE else View.VISIBLE
        }
        
        // Button states
        viewModel.canDeal.observe(this) { enabled ->
            btnDeal.isEnabled = enabled
            btnDeal.alpha = if (enabled) 1.0f else 0.5f
            betSeekBar.isEnabled = enabled
        }
        
        viewModel.canHit.observe(this) { enabled ->
            btnHit.isEnabled = enabled
            btnHit.alpha = if (enabled) 1.0f else 0.5f
        }
        
        viewModel.canStand.observe(this) { enabled ->
            btnStand.isEnabled = enabled
            btnStand.alpha = if (enabled) 1.0f else 0.5f
        }
        
        viewModel.canDouble.observe(this) { enabled ->
            btnDouble.isEnabled = enabled
            btnDouble.visibility = if (enabled) View.VISIBLE else View.GONE
        }
        
        viewModel.canSplit.observe(this) { enabled ->
            btnSplit.isEnabled = enabled
            btnSplit.visibility = if (enabled) View.VISIBLE else View.GONE
        }
    }
    
    /**
     * Setup click listeners for all buttons
     */
    private fun setupClickListeners() {
        btnDeal.setOnClickListener {
            viewModel.deal()
        }
        
        btnHit.setOnClickListener {
            viewModel.hit()
        }
        
        btnStand.setOnClickListener {
            viewModel.stand()
        }
        
        btnDouble.setOnClickListener {
            viewModel.doubleDown()
        }
        
        btnSplit.setOnClickListener {
            viewModel.split()
        }
        
        // Bet slider
        betSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val bet = progress.coerceAtLeast(100)
                tvBetAmount.text = "$$bet"
                if (fromUser) {
                    viewModel.setBet(bet)
                }
            }
            
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        
        // Initialize bet slider
        betSeekBar.progress = 100
    }
    
    /**
     * Renders a hand of cards in the specified container
     */
    private fun renderHand(container: LinearLayout, cards: List<Card>, hideFirstCard: Boolean) {
        container.removeAllViews()
        
        val density = resources.displayMetrics.density
        val cardWidth = (70 * density).toInt()
        val cardHeight = (100 * density).toInt()
        val spacing = (8 * density).toInt()
        
        cards.forEachIndexed { index, card ->
            val cardView = ImageView(this)
            val params = LinearLayout.LayoutParams(cardWidth, cardHeight)
            
            if (index < cards.size - 1) {
                params.rightMargin = spacing
            }
            
            cardView.layoutParams = params
            cardView.scaleType = ImageView.ScaleType.FIT_XY
            
            // Determine which image to show
            val resourceName = if (hideFirstCard && index == 0) {
                "card_back"
            } else {
                card.getResourceName()
            }
            
            val resId = resources.getIdentifier(resourceName, "drawable", packageName)
            if (resId != 0) {
                cardView.setImageResource(resId)
            } else {
                // Fallback to card back if image not found
                val backId = resources.getIdentifier("card_back", "drawable", packageName)
                if (backId != 0) cardView.setImageResource(backId)
            }
            
            // Add card with animation
            cardView.alpha = 0f
            cardView.scaleX = 0.5f
            cardView.scaleY = 0.5f
            container.addView(cardView)
            
            // Animate card appearance
            animateCard(cardView, index * 100L)
        }
    }
    
    /**
     * Animates a card appearing
     */
    private fun animateCard(view: View, delay: Long) {
        val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 0.5f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 0.5f, 1.0f)
        val alpha = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f)
        
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleX, scaleY, alpha)
        animatorSet.duration = 300
        animatorSet.startDelay = delay
        animatorSet.interpolator = AccelerateInterpolator()
        animatorSet.start()
    }
}
