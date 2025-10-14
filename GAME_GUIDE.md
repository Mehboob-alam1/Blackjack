# 🎰 Blackjack (21) - Professional Casino Edition

## 🎮 Game Overview

A fully functional, casino-style Blackjack game for Android built with Kotlin using MVVM architecture.

**Package Name:** `com.ricky.nov.project.game`

---

## ✨ Features

### 🏗️ Architecture
- **MVVM Pattern** - Proper separation of concerns with ViewModel
- **LiveData Observers** - Reactive UI updates
- **Clean Code** - Well-documented, readable Kotlin code

### 💰 Betting System
- **Starting Balance:** $1,000
- **Adjustable Bets:** $10 - $500 (or current balance)
- **Interactive Slider:** Easy bet adjustment before each round
- **Balance Tracking:** Real-time balance updates

### 🎴 Game Features
- **Full Blackjack Rules** - Authentic casino gameplay
- **Hit / Stand** - Standard player actions
- **Double Down** - Double your bet, take one card
- **Split Pairs** - Split matching cards into two hands
- **Dealer AI** - Hits until 17, stands on soft 17
- **Blackjack Payout** - Natural blackjack pays 1.5x bet

### 🎨 Visual Design
- **Green Felt Background** - Authentic casino table (#0B5A2D)
- **Gold Accents** - Professional color scheme (#FFD700)
- **Card Animations** - Smooth dealing animations
- **Responsive Layout** - Works on all screen sizes
- **Fullscreen Mode** - Immersive gaming experience

### 🃏 Card System
- **Standard 52-Card Deck** - All suits and ranks
- **Automatic Reshuffling** - Never runs out of cards
- **Smart Ace Handling** - Aces count as 1 or 11 automatically
- **Hidden Dealer Card** - Revealed at appropriate time

---

## 🎲 How to Play

### Starting a Game
1. **Launch the app** - Tap "START GAME" on main screen
2. **Set your bet** - Use the slider to choose bet amount ($10-$500)
3. **Tap DEAL** - Cards are dealt to you and dealer

### During Your Turn
- **HIT** - Draw another card
- **STAND** - Keep your current hand, dealer plays
- **DOUBLE DOWN** - Double your bet and take exactly one more card (only available with 2 cards)
- **SPLIT** - If you have a pair, split into two hands (only available with matching cards)

### Winning
- **Get closer to 21 than dealer** - Win your bet amount
- **Blackjack (Ace + 10-value)** - Win 1.5x your bet
- **Dealer busts (over 21)** - Win your bet
- **Same total as dealer** - Push (tie), no money lost/won

### Losing
- **Go over 21** - Bust, lose your bet
- **Dealer closer to 21** - Lose your bet
- **Dealer gets blackjack** - Lose your bet

---

## 🏛️ Code Architecture

### Data Classes

#### `Card.kt`
- Represents a single playing card
- Enums for Rank and Suit
- Resource name generation for images
```kotlin
data class Card(val rank: Rank, val suit: Suit)
enum class Rank { TWO, THREE, ..., ACE }
enum class Suit { CLUBS, DIAMONDS, HEARTS, SPADES }
```

#### `Deck.kt`
- Manages 52-card deck
- Fisher-Yates shuffle algorithm
- Auto-reshuffle when depleted
```kotlin
class Deck {
    fun draw(): Card
    fun shuffle()
    fun reset()
}
```

#### `Hand.kt`
- Manages collection of cards
- Smart value calculation (Ace handling)
- Blackjack detection
- Bust checking
```kotlin
class Hand {
    fun addCard(card: Card)
    fun getValue(): Int  // Optimal total
    fun isBlackjack(): Boolean
    fun isBust(): Boolean
    fun canSplit(): Boolean
}
```

### ViewModel

#### `GameViewModel.kt`
- Central game logic and state management
- LiveData for reactive UI
- Complete game flow implementation
- Betting system logic

**Key Methods:**
- `deal()` - Start new round
- `hit()` - Player draws card
- `stand()` - End player turn, dealer plays
- `doubleDown()` - Double bet and draw one card
- `split()` - Split pair into two hands

**LiveData Observables:**
- `balance` - Current player balance
- `currentBet` - Current round bet
- `playerCards` - Player's cards
- `dealerCards` - Dealer's cards
- `playerTotal` - Player's hand value
- `dealerTotal` - Dealer's hand value
- `message` - Result messages
- `can[Action]` - Button enable states

### Views

#### `MainActivity.kt`
- Start screen
- Game launch

#### `GameActivity.kt`
- Main game interface
- Observes ViewModel LiveData
- Renders cards with animations
- Handles user input

---

## 🎯 Game Rules (Casino Standard)

### Card Values
| Card | Value |
|------|-------|
| 2-10 | Face value |
| J, Q, K | 10 |
| Ace | 1 or 11 (whichever is better) |

### Dealer Rules
- Must hit on 16 or less
- Must stand on 17 or higher
- Stands on soft 17 (Ace counted as 11)

### Special Situations
- **Blackjack:** Ace + 10-value card as first two cards
- **Soft Hand:** Hand with Ace counted as 11
- **Hard Hand:** No Ace or Ace counted as 1
- **Push:** Player and dealer tie
- **Bust:** Total exceeds 21

---

## 🛠️ Technical Details

### Dependencies
```gradle
// ViewModel and LiveData
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")
implementation("androidx.activity:activity-ktx:1.8.1")
```

### Animations
- Card dealing: Scale and fade-in animation
- Staggered timing for realistic card dealing
- 300ms duration with AccelerateInterpolator

### Resource Management
- Card images: `drawable/card_[rank][suit].png`
  - Example: `card_as.png` (Ace of Spades)
  - Example: `card_kh.png` (King of Hearts)
- Card back: `drawable/card_back.jpeg`

### Color Scheme
- **Table Green:** #0B5A2D
- **Gold Accent:** #FFD700  
- **Dark Green Panel:** #1A4A2D
- **Red Button:** #C41E3A
- **Blue Button:** #0066CC
- **Orange Button:** #FF8C00
- **Purple Button:** #9932CC

---

## 🎪 Game Flow

```
START
  ↓
Place Bet
  ↓
Deal Cards (2 to player, 2 to dealer, one hidden)
  ↓
Check for Blackjack
  ├─ Yes → End round with payout
  └─ No → Player's turn
           ↓
       Player Actions (Hit/Stand/Double/Split)
           ↓
       Player Bust? 
         ├─ Yes → Lose
         └─ No → Dealer's turn
                   ↓
               Dealer hits until 17+
                   ↓
               Compare hands
                   ↓
               Award winnings
                   ↓
               New Round
```

---

## 📱 Building & Running

### Build the App
```bash
cd /Users/mac/Documents/blackjack
./gradlew clean
./gradlew build
```

### Install on Device
```bash
./gradlew installDebug
```

### Run from Android Studio
1. Open project in Android Studio
2. Click the green "Run" button
3. Select your device/emulator

---

## 🎨 UI Components

### Main Screen (`activity_main.xml`)
- Title with card suit symbols
- Start game button
- Rules summary
- Decorative elements

### Game Screen (`activity_game.xml`)
- Balance display (top-left)
- Current bet (top-right)
- Dealer section with cards
- Message area for results
- Player section with cards
- Action buttons (Hit, Stand, Double, Split)
- Bet slider
- Deal button

---

## 🏆 Best Practices Implemented

- ✅ **MVVM Architecture** - Separation of concerns
- ✅ **LiveData Observers** - Reactive programming
- ✅ **Immutable State** - Thread-safe operations
- ✅ **Clean Code** - Documented and readable
- ✅ **Error Handling** - Bet validation, balance checks
- ✅ **Responsive UI** - Adapts to screen sizes
- ✅ **Professional Design** - Casino-quality visuals
- ✅ **Smooth Animations** - Polished user experience

---

## 💡 Tips for Players

1. **Start with small bets** to learn the game
2. **Double down** when you have 10 or 11 and dealer shows weak card
3. **Split Aces and 8s** - classic blackjack strategy
4. **Never split 10s** - already have 20!
5. **Stand on 17+** - High risk of bust
6. **Manage your bankroll** - Don't bet everything at once

---

## 🎉 Enjoy Your Game!

Your professional Blackjack game is ready to play. Have fun and may the cards be in your favor! 🍀

---

**Developer Notes:**
- All casino rules properly implemented
- Dealer AI follows standard casino rules
- Blackjack detection and 1.5x payout working
- Ace handling is automatic and optimal
- Clean MVVM architecture for easy maintenance


