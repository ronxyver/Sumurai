<div align="center">

# ⚔️ SUMURAI 🥷

### **Master arithmetic. Defeat opponents. Become a ronin legend.**

*A Japanese-inspired Java Swing math-combat RPG where rapid mental calculation fuels your blade.*

![Java](https://img.shields.io/badge/Java-JDK%2025-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/UI-Java%20Swing-8B0000?style=for-the-badge)
![Stages](https://img.shields.io/badge/Journey-100%20Stages-D4AF37?style=for-the-badge)
![Architecture](https://img.shields.io/badge/Design-OOP%20%26%20MVC-1D2951?style=for-the-badge)

---

[✨ Features](#-project-features) • [⚔️ Combat & Mechanics](#%EF%B8%8F-battle-timing-and-opponent-stats) • [🧠 OOP Architecture](#-oop-principles-applied) • [📁 Structure](#-project-structure) • [🖥️ Quick Start](#%EF%B8%8F-how-to-run-the-program) • [🎮 Gallery](#-sample-screenshots)

</div>

---

## 📖 Overview

**Sumurai** blends fast-paced, turn-based RPG combat with timed mental math. Players solve dynamically generated arithmetic and number-format challenges within a 10-second window to execute attacks, raise shields, heal wounds, and apply tactical buffs or debuffs across a **100-stage Journey**.

---

## ✨ Project Features

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>⚔️ Combat & Math Engine</h3>
      <ul>
        <li><strong>8 Question Types:</strong> Addition, subtraction, multiplication (capped at 99), exact division, numerical comparison, fraction simplification, and fraction/decimal conversions.</li>
        <li><strong>6 Tactical Moves:</strong> Basic Attack, Special Attack, Shield, Heal, Buff, and Debuff—each governed by backend-enforced cooldowns.</li>
        <li><strong>10-Second Pressure:</strong> Each selected move generates a fresh problem with a 10s timer; letting it expire or swapping moves consumes no turn.</li>
        <li><strong>60-Second Duels:</strong> Win by depleting opponent HP to zero before time expires; timeouts and forfeits count as defeats.</li>
      </ul>
    </td>
    <td width="50%" valign="top">
      <h3>🗺️ Progression & Modes</h3>
      <ul>
        <li><strong>100-Stage Winding Path:</strong> Interactive, draggable journey map scaling from Novice Apprentices to the Emperor.</li>
        <li><strong>Practice Arena:</strong> Hone your speed and accuracy against specific tiers without affecting Journey progression.</li>
        <li><strong>Analytics & Leaderboards:</strong> Track win/loss records, answer accuracy, and response speed across global leaderboards.</li>
        <li><strong>Flexible Accounts:</strong> Instant session-based Guest play, salted PBKDF2 local accounts, and an optional seeded <code>admin</code> demo mode.</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td colspan="2" valign="top">
      <h3>🎨 Aesthetics, Audio & Polish</h3>
      <ul>
        <li><strong>Hand-Crafted Pixel Sprites:</strong> Five distinct fighters rendered from <code>2560×1440</code> (9×16) sprite sheets with cached nearest-neighbor scaling (<code>240×240</code>) for idle, attack, support, and hurt loops.</li>
        <li><strong>Cohesive Japanese Palette:</strong> Borderless Swing window and dialogs styled in a centralized parchment, crimson, gold, and navy theme.</li>
        <li><strong>Dynamic Dual Soundtrack:</strong> Seamless looping MP3 audio switching between tranquil menu themes (<em>Mysterious Kyoto</em>) and high-tempo combat tracks (<em>Shamisen Samurai Rock</em>).</li>
      </ul>
    </td>
  </tr>
</table>

---

## ⚔️ Battle Timing and Opponent Stats

Every duel lasts **60 seconds**, with the player starting at **100 HP**. Opponent action intervals scale linearly from **10 seconds at Stage 1** down to **5 seconds at Stage 100** (with their opening strike occurring **3 seconds** after battle start).

### 🏯 Journey Tiers

| Journey Stages | Opponent | Max HP | Base Action Interval |
| :---: | :--- | :---: | :---: |
| **1 – 25** | 🥋 **Apprentice** | `70 HP` | `10.0s → 8.8s` |
| **26 – 60** | 🗡️ **Ronin** | `90 HP` | `8.7s → 7.0s` |
| **61 – 80** | ⛩️ **Shogun** | `120 HP` | `6.9s → 6.0s` |
| **81 – 100** | 👑 **Emperor** | `150 HP` | `5.9s → 5.0s` |

### 📜 Combat Arsenal & Cooldowns

Both players and opponents share the same six-move toolkit. Player cooldowns trigger immediately upon submitting a well-formed answer (whether right or wrong):

| Move | Effect | Cooldown | Special Mechanics |
| :--- | :--- | :---: | :--- |
| **Basic Attack** | Deals `12` damage | `None` | Always available; scales with active Buffs/Debuffs |
| **Special Attack** | Deals `22` damage | `2s` | High burst damage with a short recovery window |
| **Shield** | Grants `+15` Shield | `15s` | Absorbs incoming damage before HP is reduced |
| **Heal** | Restores `+18` HP | `15s` | Capped at maximum character HP (`100`) |
| **Buff** | `+5` attack damage | `5s + Charges` | Lasts for **3 attacks**; stays locked until charges are spent |
| **Debuff** | `-4` enemy attack damage | `5s + Charges` | Lasts for **3 opponent attacks**; stays locked until charges are spent |

> **Note:** Incorrect answers apply no move effect and trigger no immediate counterattack—opponents act strictly on their own independent timer. Wrong Buff/Debuff answers incur only the flat `5s` cooldown.

---

## 🧠 OOP Principles Applied

<details>
<summary><strong>💊 1. Encapsulation — State Protection & Validation</strong></summary>
<br>

[`GameCharacter`](src/com/sumurai/model/GameCharacter.java) keeps `health` and `shieldPoints` strictly private, enforcing invariants inside `takeDamage`, `heal`, and `addShield`. Similarly, [`UserProfile`](src/com/sumurai/model/UserProfile.java) guards level/XP calculations, while [`UserRepository`](src/com/sumurai/storage/UserRepository.java) encapsulates salted PBKDF2 password hashing.

```java
package com.sumurai.model;

public abstract class GameCharacter {
    private final String name;
    private final int maxHealth;
    private int health;
    private int shieldPoints;

    protected GameCharacter(String name, int maxHealth) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Character name is required.");
        }
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("Maximum health must be positive.");
        }
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public int getShieldPoints() { return shieldPoints; }
    public boolean isAlive() { return health > 0; }

    public int takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative.");
        }
        int remaining = amount;
        int shieldDamage = Math.min(shieldPoints, remaining);
        shieldPoints -= shieldDamage;
        remaining -= shieldDamage;
        int oldHealth = health;
        health = Math.max(0, health - remaining);
        return oldHealth - health;
    }

    public int heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Healing cannot be negative.");
        }
        int oldHealth = health;
        health = (amount >= maxHealth - health) ? maxHealth : health + amount;
        return health - oldHealth;
    }

    public void addShield(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Shield cannot be negative.");
        }
        if (amount > Integer.MAX_VALUE - shieldPoints) {
            throw new IllegalArgumentException("Shield points overflow.");
        }
        shieldPoints += amount;
    }
}
```
</details>

<details>
<summary><strong>🧬 2. Inheritance — Hierarchical Domain Modeling</strong></summary>
<br>

[`Player`](src/com/sumurai/model/Player.java) and abstract [`Opponent`](src/com/sumurai/model/Opponent.java) inherit core combat state from [`GameCharacter`](src/com/sumurai/model/GameCharacter.java). `Apprentice`, `Ronin`, `Shogun`, and `Emperor` specialize `Opponent`, while `BasicAttack`, `SpecialAttack`, `Heal`, `Shield`, `Buff`, and `Debuff` extend [`Move`](src/com/sumurai/model/Move.java).

```java
package com.sumurai.model;

import java.util.Objects;

public final class Player extends GameCharacter {
    private final UserProfile profile;

    public Player(UserProfile profile, int maxHealth) {
        super(Objects.requireNonNull(profile, "profile").getUsername(), maxHealth);
        this.profile = profile;
    }
}
```
</details>

<details>
<summary><strong>🎭 3. Polymorphism — Unified Move Collections</strong></summary>
<br>

[`BattleEngine.createStandardMoves`](src/com/sumurai/engine/BattleEngine.java) stores concrete move subclasses inside a unified `List<Move>`, allowing UI components like [`BattlePanel`](src/com/sumurai/gui/BattlePanel.java) to render move controls polymorphically via `getName()` while the engine resolves concrete effects.

```java
public static List<Move> createStandardMoves() {
    return Collections.unmodifiableList(Arrays.<Move>asList(
            new BasicAttack(12),
            new SpecialAttack(22),
            new Shield(15),
            new Heal(18),
            new Buff(5, 3),
            new Debuff(4, 3)));
}
```
</details>

<details>
<summary><strong>💡 4. Abstraction — Decoupled Engine & Generation</strong></summary>
<br>

[`ProblemGenerator`](src/com/sumurai/engine/ProblemGenerator.java) abstracts operand scaling, uniform selection across eight problem types, exact division constraints, and answer validation behind clean `generate` and `generateForLevel` APIs—keeping Swing views completely decoupled from math and combat rules.

```java
public abstract class Move {
    private final String name;
    private final int power;

    protected Move(String name, int power) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Move name is required.");
        }
        if (power <= 0) {
            throw new IllegalArgumentException("Move power must be positive.");
        }
        this.name = name;
        this.power = power;
    }

    public final String getName() { return name; }
    public final int getPower() { return power; }
}
```
</details>

---

## 📁 Project Structure

```text
Sumurai/
├── .vscode/                        # Editor launch & compile task configurations
├── assets/
│   ├── audio/                      # Looping Kyoto & Shamisen Rock MP3 tracks
│   ├── fonts/                      # Custom Japanese display font (YoruKaze)
│   ├── gifs/                       # Atmospheric ink-wash animations
│   └── images/
│       ├── Screenshots/            # UI gallery captures
│       └── sprites/                # 2560×1440 (9×16) fighter sprite sheets
├── data/                           # Local user & battle history storage (gitignored)
├── docs/
│   └── uml.html                    # Interactive draggable UML diagram
├── lib/                            # MP3SPI, JLayer, and Tritonus decoder JARs
├── src/com/sumurai/
│   ├── Main.java                   # Application entry point
│   ├── engine/                     # BattleEngine & ProblemGenerator
│   ├── gui/                        # Swing panels, arena renderer, audio & theme
│   ├── leaderboard/                # Ranking categories & sorting service
│   ├── model/                      # Fighters, moves, profiles, stats & math models
│   └── storage/                    # PBKDF2 UserRepository & BattleHistoryRepository
├── CLAUDE.md
├── LESSONS.md
├── PRESENTATION.md
├── README.md
└── SCRIPT.md
```

### 📐 Architecture & Class Diagram

> 💡 **Interactive Version:** Open [`docs/uml.html`](docs/uml.html) in any browser for draggable class boxes and dynamic connectors.

```mermaid
classDiagram
    class GameCharacter {
        -String name
        -int maxHealth
        -int health
        -int shieldPoints
        +getName()
        +getHealth()
        +takeDamage(int)
        +heal(int)
        +addShield(int)
    }
    class Player {
        -UserProfile profile
        +Player(UserProfile, int)
        +getProfile()
    }
    class Opponent {
        -Difficulty difficulty
        -int damagePerTurn
        +getDifficulty()
        +getDamagePerTurn()
    }
    class Apprentice
    class Ronin
    class Shogun
    class Emperor
    GameCharacter <|-- Player
    GameCharacter <|-- Opponent
    Opponent <|-- Apprentice
    Opponent <|-- Ronin
    Opponent <|-- Shogun
    Opponent <|-- Emperor

    class Move {
        -String name
        -int power
        +getName()
        +getPower()
    }
    class BasicAttack
    class SpecialAttack
    class Heal
    class Shield
    class Buff {
        -int remainingTurns
        +getMagnitude()
        +getRemainingTurns()
    }
    class Debuff {
        -int remainingTurns
        +getMagnitude()
        +getRemainingTurns()
    }
    Move <|-- BasicAttack
    Move <|-- SpecialAttack
    Move <|-- Heal
    Move <|-- Shield
    Move <|-- Buff
    Move <|-- Debuff

    class UserProfile {
        -String username
        -String passwordHash
        -BattleStats stats
        -boolean guest
        -int level
        -long experience
        -int highestUnlockedStage
        +guest()
        +recordStageVictory(int)
        +addExperience(long)
    }
    class BattleStats {
        -int battlesPlayed
        -int wins
        -int losses
        -int draws
        -int correctAnswers
        -int measuredAnswers
        -int measuredCorrectAnswers
        -long totalAnswerTimeMillis
        +recordAnswer(boolean, long)
        +recordBattle(BattleOutcome)
        +getDraws()
        +getAccuracy()
        +getAverageTime()
    }
    class MathProblem {
        -ProblemType problemType
        -int leftOperand
        -int rightOperand
        -OperationType operation
        -int correctAnswer
        -String prompt
        -String correctTextAnswer
        +getProblemType()
        +getPrompt()
        +isCorrect(int)
        +isCorrect(String)
        +validateAnswer(String)
    }
    class ProblemType {
        <<enumeration>>
        ADDITION
        SUBTRACTION
        MULTIPLICATION
        DIVISION
        NUMERICAL_COMPARISON
        FRACTION_SIMPLIFICATION
        FRACTION_TO_DECIMAL
        DECIMAL_TO_FRACTION
    }
    class OperationType {
        <<enumeration>>
        ADD
        SUBTRACT
        MULTIPLY
        DIVIDE
        +calculate(int, int)
    }
    class Difficulty {
        <<enumeration>>
        EASY
        MEDIUM
        HARD
        +getMaxOperand()
    }
    class BattleOutcome {
        <<enumeration>>
        IN_PROGRESS
        PLAYER_WON
        OPPONENT_WON
        DRAW
    }
    class InvalidAnswerException {
        +InvalidAnswerException(String)
        +InvalidAnswerException(String, Throwable)
    }
    UserProfile o-- BattleStats
    MathProblem --> OperationType
    MathProblem --> ProblemType

    class ProblemGenerator {
        -Random random
        +generate(Difficulty)
        +generateForLevel(int)
    }
    class BattleEngine {
        -ProblemGenerator problemGenerator
        -Player player
        -Opponent opponent
        -MathProblem currentProblem
        -BattleOutcome outcome
        -int turns
        -int battleLevel
        +startBattle(Player, Opponent)
        +requestNewProblem()
        +submitAnswer(String, Move)
        +endBattleByTimeout()
        +endBattleByForfeit()
        +createStandardMoves()
    }
    BattleEngine --> ProblemGenerator
    BattleEngine o-- Player
    BattleEngine o-- Opponent
    BattleEngine --> MathProblem
    BattleEngine ..> Move

    class UserRepository {
        -Path dataFile
        +register(String, char[])
        +authenticate(String, char[])
        +save(UserProfile)
        +findLeaderboard(int)
    }
    class BattleHistoryRepository {
        -Path dataFile
        +appendResult(String, BattleOutcome, int, Instant)
        +findRecent(String, int)
    }
    class LeaderboardEntry {
        -String username
        -int level
        -double accuracy
        -double averageTime
        -boolean accuracyAvailable
        -boolean timingAvailable
        +getStars()
        +getSortTime()
    }
    class LeaderboardCategory {
        <<enumeration>>
        -String label
        -String description
        HIGHEST_LEVEL
        BEST_ACCURACY
        FASTEST_AVERAGE
        +getComparator()
    }
    UserRepository ..> UserProfile
    BattleHistoryRepository ..> BattleOutcome

    class Main {
        +main(String[])
    }
    class GameWindow {
        -BackgroundMusicPlayer backgroundMusic
        -UserRepository userRepository
        -BattleHistoryRepository historyRepository
        -UserProfile currentProfile
        +showLogin()
        +showHome(UserProfile)
        +showResults(BattleOutcome)
    }
    class BackgroundMusicPlayer {
        -Clip activeClip
        ~playSystemMusic()
        ~playBattleMusic()
        ~close()
    }
    class BattlePanel {
        -BattleEngine battleEngine
        -BattleArenaPanel arena
        +refreshBattleView()
    }
    class LoginPanel {
        -UserRepository userRepository
        +clearFields()
    }
    class HomePanel
    class ResultPanel
    class DashboardPanel
    class LeaderboardPanel {
        -LeaderboardService service
    }
    class LevelPathPanel
    class BattleArenaPanel {
        -Timer animationTimer
        +playPlayerMove(Move)
        +setIdle()
    }
    class MathPromptDialog {
        +show(Component, String)
    }
    class BattleResultMetrics {
        -int secondsRemaining
        -int answeredTurns
        -int correctAnswers
        -long totalAnswerTimeMillis
        -int longestStreak
        +getAccuracyPercent()
        +getAverageAnswerTimeMillis()
    }
    class ThemeManager {
        +backgroundColor()
        +headingFont(float)
        +loadIcon(String)
    }
    class LeaderboardService {
        -List~LeaderboardEntry~ entries
        +fromProfiles(List)
        +getTop(LeaderboardCategory, int)
    }
    Main ..> GameWindow
    GameWindow *-- BackgroundMusicPlayer
    GameWindow ..> UserRepository
    GameWindow ..> BattleHistoryRepository
    GameWindow ..> LoginPanel
    GameWindow ..> HomePanel
    GameWindow ..> BattlePanel
    GameWindow ..> ResultPanel
    GameWindow ..> DashboardPanel
    GameWindow ..> LeaderboardPanel
    BattlePanel o-- BattleEngine
    BattlePanel *-- BattleArenaPanel
    BattlePanel ..> MathPromptDialog
    BattlePanel ..> BattleResultMetrics
    LoginPanel ..> UserRepository
    LevelPathPanel ..> UserProfile
    LeaderboardPanel o-- LeaderboardService
    LeaderboardService ..> UserProfile
    LeaderboardService ..> LeaderboardEntry
    LeaderboardCategory ..> LeaderboardEntry
```

---

## 🖥️ How to Run the Program

### Prerequisites

- **JDK 25** installed and configured on your system `PATH`
- **No external build tools required** (all MP3 decoder JARs are bundled in [`lib/`](lib/README.md) under [LGPL-2.1](lib/LICENSE-LGPL-2.1.txt))
- **Working Directory:** Always launch from the repository root so `assets/audio/` MP3 tracks resolve properly

### Compile & Launch (PowerShell)

```powershell
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src\com\sumurai -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
javac --release 25 -encoding UTF-8 -cp 'lib\*' -d out $sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
New-Item -ItemType Directory -Force out\images | Out-Null
Copy-Item -Recurse -Force assets\images\* out\images
java -cp 'out;lib\*' com.sumurai.Main
```

> **VS Code Shortcut:** Open the repository root and press **`F5`** to build and run, or execute **Terminal → Run Task → `Sumurai: compile`**.  
> **Optional Admin Demo:** Set `$env:SUMURAI_ADMIN_PASSWORD = "your_password"` before first launch to seed an `admin` account with all 100 Journey stages unlocked.

---

## 🎮 Sample Screenshots

> *Note: Screenshots below display sample demo-account statistics and battle logs. Fresh guest sessions start with an empty battle history.*

### 🏯 Navigation & Progression

<table>
  <tr>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/LoginUI.png" alt="Login Screen" /><br />
      <strong>Login & Guest Entry</strong><br />
      <sub>Sign in, register with PBKDF2 security, or jump straight in via <b>PLAY AS GUEST</b>.</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/HomePageUI.png" alt="Home and Journey Map" /><br />
      <strong>Home & 100-Stage Journey</strong><br />
      <sub>Scrollable, draggable stage path with instant access to Practice, Stats, and Leaderboards.</sub>
    </td>
  </tr>
</table>

### ⚔️ Combat Tiers

<table>
  <tr>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/PlayerVsApprentice.png" alt="Battle vs Apprentice" /><br />
      <strong>Stages 1–25: Apprentice (70 HP)</strong><br />
      <sub>Foundational arithmetic and core combat controls.</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/PlayerVsRonin.png" alt="Battle vs Ronin" /><br />
      <strong>Stages 26–60: Ronin (90 HP)</strong><br />
      <sub>Faster opponent timers and numerical comparison prompts.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/PlayerVsShogun.png" alt="Battle vs Shogun" /><br />
      <strong>Stages 61–80: Shogun (120 HP)</strong><br />
      <sub>Fraction simplification and tactical cooldown management.</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/PlayerVsEmperor.png" alt="Battle vs Emperor" /><br />
      <strong>Stages 81–100: Emperor (150 HP)</strong><br />
      <sub>Endgame duels featuring active shields, buffs, and 5-second enemy intervals.</sub>
    </td>
  </tr>
</table>

### 📊 Analytics & Results

<table>
  <tr>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/BattleResult.png" alt="Battle Results" /><br />
      <strong>Victory & Star Rating</strong><br />
      <sub>Displays remaining time, star performance, and quick replay/continue actions.</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/DashboardUI.png" alt="Player Dashboard" /><br />
      <strong>Player Dashboard</strong><br />
      <sub>Tracks win rate, accuracy percentage, current rank, and XP progress.</sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/HistoryUI.png" alt="Battle History" /><br />
      <strong>Battle History</strong><br />
      <sub>Chronological log of recent duels, turn counts, and outcomes.</sub>
    </td>
    <td align="center" width="50%">
      <img src="assets/images/Screenshots/LeaderboardsUI.png" alt="Leaderboards" /><br />
      <strong>Global Leaderboards</strong><br />
      <sub>Sortable by Highest Level, Best Accuracy, or Fastest Average Time.</sub>
    </td>
  </tr>
</table>

---

<div align="center">

## 👥 Team Members

<table>
  <tr>
    <td align="center" width="33%">
      <img src="assets/images/Denise-outlined.png" alt="Franchesca Denise B. Manila" width="160" /><br />
      <strong>Franchesca Denise B. Manila</strong><br />
      <sub>User Interface Design & Development</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/images/John-outlined.png" alt="John Efrain V. Manalo" width="160" /><br />
      <strong>John Efrain V. Manalo</strong><br />
      <sub>Software Architecture & Engineering</sub>
    </td>
    <td align="center" width="33%">
      <img src="assets/images/Ron-outlined.png" alt="Ron Xyver Atienza" width="160" /><br />
      <strong>Ron Xyver Atienza</strong><br />
      <sub>Game Mechanics & Gameplay Systems</sub>
    </td>
  </tr>
</table>

---

### 💖 Gratitude and Acknowledgment 💖

Thank you for playing **Sumurai** and supporting our learning journey.  
We sincerely thank our instructors, classmates, and testers for their invaluable feedback and guidance throughout development.

</div>