# 🎰 Professional Blackjack (21) - Android Game

A fully functional, casino-style Blackjack game built with Kotlin for Android, featuring professional MVVM architecture, clean UI, and authentic casino rules.

![Package](https://img.shields.io/badge/package-com.ricky.nov.project.game-blue)
![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/language-Kotlin-purple)
![Architecture](https://img.shields.io/badge/architecture-MVVM-orange)

---

## 📋 Quick Start

```bash
# Build the project
./gradlew clean build

# Install on device
./gradlew installDebug
```

Or open in Android Studio and click **Run** ▶️

---

## ✨ Features

### 💰 Complete Betting System
- Start with **$1,000** balance
- Bet **$10 - $500** per round
- Interactive bet slider
- Real-time balance tracking
- Win/loss calculations

### 🎴 Full Casino Rules
- ✅ Hit / Stand
- ✅ Double Down (2x bet, one card)
- ✅ Split Pairs
- ✅ Blackjack pays 1.5x
- ✅ Dealer hits until 17
- ✅ Dealer stands on soft 17
- ✅ Smart Ace handling (1 or 11)

### 🎨 Professional UI
- 🟢 Green felt casino table background
- 🏆 Gold accent colors
- 🎬 Smooth card dealing animations
- 📱 Fullscreen immersive mode
- 🎯 Clean, modern design

### 🏗️ Clean Architecture
- **MVVM Pattern** - ViewModel + LiveData
- **Reactive Programming** - Observer pattern
- **Separation of Concerns** - Clean code structure
- **Well-Documented** - Comments throughout

---

## 📂 Project Structure

```
com.ricky.nov.project.game/
├── Card.kt              # Card data class (Rank, Suit)
├── Deck.kt              # 52-card deck management
├── Hand.kt              # Hand logic (value calculation, blackjack detection)
├── GameViewModel.kt     # Game state & logic (MVVM)
├── MainActivity.kt      # Start screen
└── GameActivity.kt      # Main game UI
```

---

## 🎮 How It Works

### 1. Data Layer
**Card, Deck, Hand** classes manage game data:
- Cards have rank (2-K, A) and suit (♠♥♦♣)
- Deck shuffles and deals cards
- Hand calculates optimal value with smart Ace handling

### 2. ViewModel Layer
**GameViewModel** manages all game logic:
- Player/dealer hands
- Betting system
- Game state machine
- LiveData for UI updates

### 3. View Layer
**GameActivity** observes ViewModel:
- Displays cards with animations
- Updates UI reactively
- Handles user input
- Renders game state

---

## 🎯 Game Rules

| Card | Value |
|------|-------|
| 2-10 | Face value |
| J, Q, K | 10 points |
| Ace | 1 or 11 (auto-optimized) |

**Winning:**
- Closer to 21 than dealer → Win bet
- Blackjack (Ace + 10) → Win 1.5x bet
- Dealer busts → Win bet

**Losing:**
- Over 21 → Bust, lose bet
- Dealer closer to 21 → Lose bet

**Push:** Same total = tie (no win/loss)

---

## 🛠️ Technical Details

### Dependencies
```gradle
// ViewModel & LiveData for MVVM
implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2")
implementation("androidx.activity:activity-ktx:1.8.1")
```

### Package Name
```
com.ricky.nov.project.game
```

### Build Configuration
- **compileSdk:** 36
- **minSdk:** 24
- **targetSdk:** 36
- **Kotlin JVM:** 11

---

## 📱 Screenshots & UI

### Main Screen
- Professional title with card symbols (♠ ♥ ♦ ♣)
- Gold "START GAME" button
- Rules summary
- Green felt background

### Game Screen
- **Top Bar:** Balance ($) and Current Bet
- **Dealer Section:** Label, cards, total
- **Message Area:** Win/loss/push notifications
- **Player Section:** Label, cards, total
- **Action Buttons:** 
  - Red "HIT" button
  - Blue "STAND" button
  - Orange "DOUBLE DOWN" (when available)
  - Purple "SPLIT" (when available)
- **Betting Panel:**
  - Bet amount display
  - Slider ($10-$500)
  - Gold "DEAL" button

---

## 🎬 Animations

- **Card Dealing:** Smooth scale & fade-in (300ms)
- **Staggered Timing:** Cards appear one by one
- **Dealer Card Reveal:** Flip animation when appropriate

---

## 💡 Code Highlights

### Smart Ace Handling
```kotlin
fun getValue(): Int {
    var total = 0
    var aceCount = 0
    
    for (card in cards) {
        total += card.rank.value
        if (card.rank.isAce) aceCount++
    }
    
    // Convert Ace from 11 to 1 if busting
    while (total > 21 && aceCount > 0) {
        total -= 10
        aceCount--
    }
    
    return total
}
```

### MVVM with LiveData
```kotlin
// ViewModel
private val _balance = MutableLiveData(1000)
val balance: LiveData<Int> = _balance

// Activity observes
viewModel.balance.observe(this) { balance ->
    tvBalance.text = "Balance: $$$balance"
}
```

---

## 📚 Documentation

See **[GAME_GUIDE.md](GAME_GUIDE.md)** for:
- Detailed architecture explanation
- Complete API reference
- Strategy tips
- Troubleshooting guide

---

## ✅ What's Implemented

- ✅ Complete MVVM architecture
- ✅ Proper blackjack rules (casino-standard)
- ✅ Betting system with $1000 starting balance
- ✅ Hit, Stand, Double Down, Split
- ✅ Dealer AI (hits until 17)
- ✅ Blackjack detection & 1.5x payout
- ✅ Smart Ace handling (1 or 11)
- ✅ Card dealing animations
- ✅ Professional casino-style UI
- ✅ Green felt background
- ✅ Reactive UI with LiveData
- ✅ Balance tracking & validation
- ✅ Win/loss calculations
- ✅ Push (tie) handling
- ✅ Game over detection
- ✅ Clean, documented code
- ✅ No linter errors

---

## 🎉 Ready to Play!

Your professional Blackjack game is complete and ready to run. Build it, install it, and enjoy authentic casino-style gameplay!

**Good luck at the tables!** 🍀🎰

---

## 👨‍💻 Developer

Package: `com.ricky.nov.project.game`  
Architecture: MVVM (Model-View-ViewModel)  
Language: Kotlin  
Platform: Android  

---

*Built with ❤️ following professional Android development practices*
