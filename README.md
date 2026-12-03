# Sumurai

**Master arithmetic. Defeat opponents. Become a ronin legend.**

Sumurai is a Java Swing math-combat game. Players solve generated arithmetic
questions to use combat moves, survive timed battles, and progress through a
100-stage Journey.

## Project Features

- Guest play and account registration/login with salted PBKDF2 password hashes
- Addition, subtraction, multiplication, and exact-division questions
- Journey progression with locked stages and level-scaled questions/opponents
- A winding 100-stage path that focuses the latest unlocked stage and supports
  scrolling or dragging from stage nodes and labels
- Apprentice, Ronin, and Shogun opponents
- Basic Attack, Special Attack, Shield, Heal, Buff, and Debuff moves
- Timed battles with health, shield, answer, result, and battle-log displays
- Experience, progression, answer-accuracy, and answer-time tracking
- Battle history shown in a dedicated Swing screen, plus leaderboards for level,
  accuracy, and average answer time
- Practice battles that do not unlock Journey stages
- Animated character sprites and a Japanese-inspired Swing interface
- A centralized parchment, crimson, gold, and navy theme for panels and Swing controls

## Requirements and Dependencies

- JDK 25 (includes the Java compiler, runtime, Swing, and required Java APIs)
- Visual Studio Code is optional; the repository includes launch and task
  configurations under `.vscode/`
- No third-party Java libraries, Maven, or Gradle are required

## OOP Principles Applied

- **Encapsulation:** [`GameCharacter`](src/com/sumurai/model/GameCharacter.java)
  keeps health and shield state private and validates updates in `takeDamage`,
  `heal`, and `addShield`. [`UserProfile`](src/com/sumurai/model/UserProfile.java)
  validates progression in its constructor and `addExperience`. Account
  storage and password hashing are private implementation details of
  [`UserRepository`](src/com/sumurai/storage/UserRepository.java).
- **Inheritance:** [`Player`](src/com/sumurai/model/Player.java) and the
  abstract [`Opponent`](src/com/sumurai/model/Opponent.java) extend
  [`GameCharacter`](src/com/sumurai/model/GameCharacter.java). `Apprentice`,
  `Ronin`, and `Shogun` extend `Opponent`. `BasicAttack`, `SpecialAttack`,
  `Heal`, `Shield`, `Buff`, and `Debuff` extend the abstract
  [`Move`](src/com/sumurai/model/Move.java).
- **Polymorphism:** [`BattleEngine.createStandardMoves`](src/com/sumurai/engine/BattleEngine.java)
  returns the different move objects through the common `Move` type.
  `BattleEngine.applyMove` chooses behavior based on each move's runtime type.
  [`BattlePanel`](src/com/sumurai/gui/BattlePanel.java) builds its labeled
  buttons from that shared move list, so labels follow each move's `getName()`.
- **Abstraction:** [`ProblemGenerator`](src/com/sumurai/engine/ProblemGenerator.java)
  hides arithmetic-question generation; [`BattleEngine`](src/com/sumurai/engine/BattleEngine.java)
  owns combat rules and turn transitions. `UserRepository` and
  [`BattleHistoryRepository`](src/com/sumurai/storage/BattleHistoryRepository.java)
  hide persistence behind explicit methods. Swing panels handle display and
  input without owning the core combat rules.

## Project Structure and UML

```text
Sumurai/
├── .vscode/                 # Optional editor, launch, and task settings
├── assets/
│   ├── fonts/
│   ├── gifs/
│   └── images/              # Backgrounds, character sprites, move animations
├── data/                    # Runtime account and battle-history files (ignored)
├── docs/                    # Project proposal, file map, and blueprint
├── screenshots/
├── src/com/sumurai/
│   ├── Main.java
│   ├── engine/              # BattleEngine, ProblemGenerator
│   ├── gui/                 # Swing screens, history, arena, dialogs, theme
│   ├── leaderboard/         # Leaderboard categories, entries, service
│   ├── model/               # Characters, moves, profiles, stats, math values
│   └── storage/             # UserRepository, BattleHistoryRepository
├── CLAUDE.md
├── LESSONS.md
├── PRESENTATION.md
├── README.md
└── SCRIPT.md
```

The diagram shows the main domain fields and APIs, inheritance, and the links
between the engine, GUI, and persistence services.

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
    GameCharacter <|-- Player
    GameCharacter <|-- Opponent
    Opponent <|-- Apprentice
    Opponent <|-- Ronin
    Opponent <|-- Shogun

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
        -int correctAnswers
        -int measuredAnswers
        -int measuredCorrectAnswers
        -long totalAnswerTimeMillis
        +recordAnswer(boolean, long)
        +recordBattle(BattleOutcome)
        +getAccuracy()
        +getAverageTime()
    }
    class MathProblem {
        -int leftOperand
        -int rightOperand
        -OperationType operation
        -int correctAnswer
        +getPrompt()
        +isCorrect(int)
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
    }
    class InvalidAnswerException {
        +InvalidAnswerException(String)
        +InvalidAnswerException(String, Throwable)
    }
    UserProfile o-- BattleStats
    MathProblem --> OperationType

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
        +submitAnswer(String, Move)
        +endBattleByTimeout()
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
        -UserRepository userRepository
        -BattleHistoryRepository historyRepository
        -UserProfile currentProfile
        +showLogin()
        +showHome(UserProfile)
        +showResults(BattleOutcome)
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

## How to Run the Program

Run the following commands in PowerShell from the repository root. JDK 25 must
be installed and available on `PATH` (`java -version` and `javac -version`).

```powershell
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src\com\sumurai -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
javac --release 25 -encoding UTF-8 -d out $sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
New-Item -ItemType Directory -Force out\images | Out-Null
Copy-Item -Recurse -Force assets\images\* out\images
java -cp out com.sumurai.Main
```

In VS Code, open the repository root and press **F5** to launch the game. To
compile without launching it, run **Terminal → Run Task → Sumurai: compile**.

## Sample Output and Highlights

Launching the program opens the Sumurai login screen. Choose **PLAY AS GUEST**
to reach the Journey without preparing an account. A correct answer applies
the selected move; an incorrect answer lets the opponent attack. Winning a
Journey stage awards experience and unlocks the next stage. The login-screen preview is
[screenshots/LoginUI_v1.png](screenshots/LoginUI_v1.png).

No pre-loaded account is required for a presentation. If you demonstrate
account registration, the repositories create runtime files in `data/`.
Completed guest battles also add history there. Do not commit or share those
local saves.

## Team Members

- **Ron Xyver Atienza** - Core model and battle engine
- **John Efrain V. Manalo** - Storage, persistence, and battle history
- **Franchesca Denise B. Manila** - Swing UI, presentation, and navigation

## Thank You

Thank you for using Sumurai and supporting our learning journey.

## Acknowledgments

We acknowledge our instructors, classmates, and everyone who provided feedback,
testing, and resources during the development of this project.
