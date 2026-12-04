# ⚔️ Sumurai 🥷

**Master arithmetic. Defeat opponents. Become a ronin legend.**

Sumurai is a Java Swing math-combat game. Players solve generated arithmetic
and number-format questions to use combat moves, survive timed battles, and
progress through a 100-stage Journey.

---

## ✨ Project Features

- Guest play and account registration/login with salted PBKDF2 password hashes
- Optional local `admin` demo account with all 100 Journey stages unlocked;
  its password is supplied at startup and stored only as a salted PBKDF2 hash
- Addition, subtraction, multiplication, exact division, numerical comparison,
  fraction simplification, and fraction/decimal conversion questions
- Multiplication answers are capped at 99; operands scale with difficulty or
  Journey stage, and division questions remain exact
- Every move click generates a fresh problem; replacing an unanswered question
  does not consume a turn
- Each selected move gives the player 10 seconds to answer. Letting the prompt
  expire uses no move, records no answer, and consumes no turn
- Journey progression with locked stages and level-scaled questions/opponents
- A winding 100-stage path that focuses the latest unlocked stage and supports
  scrolling or dragging from stage nodes and labels
- Apprentice, Ronin, Shogun, and Emperor opponents
- Basic Attack, Special Attack, Shield, Heal, Buff, and Debuff moves
- Backend-enforced player move cooldowns: 2 seconds for Special Attack,
  15 seconds for Heal and Shield, and 5 seconds for Buff and Debuff; Basic
  Attack has no cooldown
- Correct Buff/Debuff moves stay disabled until their effect charges are used,
  with a minimum 5-second cooldown; wrong Buff/Debuff answers receive the
  5-second cooldown without applying an effect
- Opponents randomly use Basic Attack, Special Attack, Heal, Shield, Buff, or
  Debuff; their first action comes after 3 seconds, then every 10 seconds at
  stage 1 down to every 5 seconds at stage 100
- Incorrect answers do not apply move effects or trigger immediate
  counterattacks; opponents act independently on their timer
- Defeats show gold Retry Level and Home buttons; retries reset opponent HP,
  Shield, and timed effects
- Leaving a battle through Home requires confirmation and does not record that
  battle; forfeiting ends the battle as a defeat and is recorded
- The Home screen has an Exit button, while Dashboard provides only Home
- Battle status chips show remaining Buff/Debuff attack counts
- Timed battles with health, shield, answer, result, and battle-log displays
- Battle and animation timers stop when leaving the arena, preventing old
  screens from continuing background work
- Every battle lasts 60 seconds; timeout and forfeiting are defeats regardless
  of remaining HP
- Experience, progression, answer-accuracy, and answer-time tracking
- Battle history shown in a dedicated Swing screen, plus leaderboards for level,
  accuracy, and average answer time
- Guest battle history starts empty for each guest session and is kept only for
  that session; older guest records are not loaded or saved
- Practice battles that do not unlock Journey stages
- Animated character sprites and a Japanese-inspired Swing interface
- Two looping MP3 soundtracks: system music starts on launch; battle music
  takes over in battle and continues through the result page until returning
  Home
- All five fighters use their 9×16 sprite sheets with 160×160 frames for idle,
  attacks, support moves, and hurt animations; frames are nearest-neighbor
  scaled to 240×240 in the battle arena and cached for animation reuse
- Shield, Heal, Buff, and Debuff animations play while the enemy's idle loop
  continues
- Fighters face one another from very close lanes, with noticeable sprite
  overlap; Emperor appears in Journey stages 81–100
- A centralized parchment, crimson, gold, and navy theme for panels and Swing controls
- Borderless main game window and dialogs; all game screens share the frame

---

## Battle Timing and Opponent Stats

Every battle lasts 60 seconds, and the player starts with 100 HP. Journey
opponent HP is constant within each opponent's stage range:

| Journey stages | Opponent | HP |
| --- | --- | ---: |
| 1–25 | Apprentice | 70 |
| 26–60 | Ronin | 90 |
| 61–80 | Shogun | 120 |
| 81–100 | Emperor | 150 |

Opponent action intervals scale linearly from 10 seconds at stage 1 to 5
seconds at stage 100. The first random action always occurs 3 seconds after
entering battle. The opponent uses the same move set as the player: Basic
Attack (12), Special Attack (22), Heal (18), Shield (15), Buff (+5 damage for 3
attacks), and Debuff (4 damage reduction for 3 player attacks).

Player cooldowns begin after a well-formed answer is evaluated, whether it is
right or wrong. Special Attack waits 2 seconds; Heal and Shield wait 15 seconds.
Buff and Debuff wait at least 5 seconds after a correct answer and remain
unavailable until their effect charges are also used. A wrong Buff/Debuff answer
waits 5 seconds without applying an effect. Basic Attack has no cooldown.

## 🧠 OOP Principles Applied

### 💊 Encapsulation

[`GameCharacter`](src/com/sumurai/model/GameCharacter.java)
keeps health and shield state private and validates updates in `takeDamage`,
`heal`, and `addShield`. [`UserProfile`](src/com/sumurai/model/UserProfile.java)
validates progression in its constructor and `addExperience`. Account
storage and password hashing are private implementation details of
[`UserRepository`](src/com/sumurai/storage/UserRepository.java).

**Actual class from [`GameCharacter.java`](src/com/sumurai/model/GameCharacter.java):**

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

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getShieldPoints() {
        return shieldPoints;
    }

    public boolean isAlive() {
        return health > 0;
    }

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
        int healedHealth = amount >= maxHealth - health
                ? maxHealth
                : health + amount;
        health = healedHealth;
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

The class keeps character state private and exposes controlled methods to read
or update it. Damage, healing, and shield changes are validated, and health
cannot fall below zero or exceed its maximum.

### 🧬 Inheritance

[`Player`](src/com/sumurai/model/Player.java) and the
abstract [`Opponent`](src/com/sumurai/model/Opponent.java) extend
[`GameCharacter`](src/com/sumurai/model/GameCharacter.java). `Apprentice`,
`Ronin`, `Shogun`, and `Emperor` extend `Opponent`. `BasicAttack`, `SpecialAttack`,
`Heal`, `Shield`, `Buff`, and `Debuff` extend the abstract
[`Move`](src/com/sumurai/model/Move.java).

**Actual class from [`Player.java`](src/com/sumurai/model/Player.java):**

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

`Player` reuses the shared character state and behavior from `GameCharacter`,
while adding its own `UserProfile`.

### 🎭 Polymorphism

The move classes share the abstract [`Move`](src/com/sumurai/model/Move.java)
parent. [`BattleEngine.createStandardMoves`](src/com/sumurai/engine/BattleEngine.java)
stores different concrete move objects in a `List<Move>`, and
[`BattlePanel`](src/com/sumurai/gui/BattlePanel.java) can use their shared
`getName()` method. The current engine chooses move effects with `instanceof`
checks in `applyMove`; the move subclasses do not override a shared effect
method.

**Actual class from [`BasicAttack.java`](src/com/sumurai/model/BasicAttack.java):**

```java
package com.sumurai.model;

public final class BasicAttack extends Move {
    public BasicAttack(int damage) {
        super("Basic Attack", damage);
    }
}
```

**Actual method from [`BattleEngine.java`](src/com/sumurai/engine/BattleEngine.java):**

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

### 💡 Abstraction

[`ProblemGenerator`](src/com/sumurai/engine/ProblemGenerator.java)
hides question-type selection, operand generation, and answer-format rules;
[`BattleEngine`](src/com/sumurai/engine/BattleEngine.java)
owns combat rules and turn transitions. `UserRepository` and
[`BattleHistoryRepository`](src/com/sumurai/storage/BattleHistoryRepository.java)
hide persistence behind explicit methods. Swing panels handle display and
input without owning the core combat rules.

[`Move`](src/com/sumurai/model/Move.java) is an abstract base class for the
different combat moves. This actual class declaration shows `public abstract`
and defines shared move data and behavior:

```java
package com.sumurai.model;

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

    public final String getName() {
        return name;
    }

    public final int getPower() {
        return power;
    }
}
```

**Actual method from [`BattleEngine.java`](src/com/sumurai/engine/BattleEngine.java):**

```java
private MathProblem generateNextProblem() {
    return levelScaledQuestions
            ? problemGenerator.generateForLevel(battleLevel)
            : problemGenerator.generate(opponent.getDifficulty());
}
```

**Actual method from [`ProblemGenerator.java`](src/com/sumurai/engine/ProblemGenerator.java):**

```java
public MathProblem generate(Difficulty difficulty) {
    Objects.requireNonNull(difficulty, "difficulty");
    return generateWithMaximum(difficulty.getMaxOperand());
}
```

The caller requests a difficulty-based or level-scaled problem. The generator
selects uniformly from eight problem types, keeps multiplication answers at
99 or below, and creates exact divisions and terminating decimal conversions.
Every problem validates its own answer format before the engine consumes a
turn. Prompts stay compact, such as `Compare 13 __ 9`, `Simplify 18/9`, and
`Convert 1.5 to fraction`. Clicking a move requests a fresh problem, replacing
any unanswered one without recording a turn.

---

## 📁 Project Structure (Folder Structure)

```text
Sumurai/
├── .vscode/                 # Optional editor, launch, and task settings
├── assets/
│   ├── audio/
│   │   ├── Mysterious Kyoto (edited).mp3
│   │   └── Shamisen Samurai Rock (edited).mp3
│   ├── fonts/
│   │   └── YoruKaze-WpYa9.otf
│   ├── gifs/
│   │   └── Ink-WashRoninInFallingLeaves.gif
│   └── images/
│       ├── Ink-WashRoninInFallingLeaves.gif
│       ├── katana.png
│       ├── Screenshots/     # Captured UI examples linked below
│       └── sprites/         # One 2560×1440, 9×16 sheet per fighter
│           ├── apprentice/apprentice_spritesheet_2560x1440.png
│           ├── ronin/ronin_spritesheet_2560x1440.png
│           ├── shogun/shogun_spritesheet_2560x1440.png
│           ├── player/player_spritesheet_2560x1440.png
│           └── emperor_spritesheet_2560x1440.png
├── data/                    # Runtime account and battle-history files (ignored)
├── docs/                    # Proposal, file map, blueprint, interactive UML
│   └── uml.html              # Draggable class diagram (open in a browser)
├── lib/                     # MP3 decoder jars and LGPL-2.1 license notice
├── src/com/sumurai/
│   ├── Main.java
│   ├── engine/              # BattleEngine, ProblemGenerator
│   ├── gui/                 # Swing screens, audio playback, history, arena, theme
│   ├── leaderboard/         # Leaderboard categories, entries, service
│   ├── model/               # Characters, moves, profiles, stats, problem types
│   └── storage/             # UserRepository, BattleHistoryRepository
├── CLAUDE.md
├── LESSONS.md
├── PRESENTATION.md
├── README.md
└── SCRIPT.md
```

### UML Class Diagram

The diagram shows the main domain fields and APIs, inheritance, and the links
between the engine, GUI, and persistence services.

For a movable version with draggable class boxes and connectors that follow
them, open the [interactive UML diagram](docs/uml.html) in a browser. The
Mermaid diagram below remains available as a static overview.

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

### Requirements

- JDK 25 (includes the Java compiler, runtime, Swing, and required Java APIs)
- Bundled MP3 decoder jars in `lib/` (MP3SPI, JLayer, and Tritonus; LGPL-2.1;
  see [lib/README.md](lib/README.md) and [the included license](lib/LICENSE-LGPL-2.1.txt))
- Visual Studio Code is optional; the repository includes launch and task
  configurations under `.vscode/`
- No Maven or Gradle installation is required
- Keep the provided soundtrack files at
  `assets/audio/Mysterious Kyoto (edited).mp3` and
  `assets/audio/Shamisen Samurai Rock (edited).mp3`

### Compile and Launch

Run the following commands in PowerShell from the repository root. JDK 25 must
be installed and available on `PATH` (`java -version` and `javac -version`).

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

The application loads the MP3 files relative to the repository root. Start the
program from that directory so the audio assets can be found.

For the optional all-stages-unlocked `admin` account, set
`SUMURAI_ADMIN_PASSWORD` in the launching environment before starting the game.
On first startup, the app creates the account using the existing PBKDF2
password-hashing flow. The account is persisted under `data/`; the environment
variable can be removed after seeding. If an `admin` account already exists,
the supplied password must match it.

In VS Code, open the repository root and press **F5** to launch the game. To
compile without launching it, run **Terminal → Run Task → Sumurai: compile**.

---

## 🎮 Sample Screenshots / Output / Highlights

Launching the program opens the Sumurai login screen. Choose **PLAY AS GUEST**
to reach the Journey without preparing an account. A correct answer applies
the selected move; an incorrect answer does not apply the move's effect or
trigger an immediate counterattack. Opponent moves run independently on a
level-scaled timer. Winning requires reducing opponent HP to zero. Winning a
Journey stage awards experience and unlocks the next stage. Timeout and
forfeiting always result in defeat, regardless of remaining HP. The game
screens share a borderless window with no minimize, maximize, or close buttons;
the timed prompt and message dialogs are also borderless. Use Home's **Exit**
action or **Alt+F4** to close the application.

### UI Screenshot Assets

The screenshots below are embedded so the screens are visible in this guide.
Some captures show demo-account names, battle history, and profile statistics;
these values are examples, not defaults for a new player.

### Login

Sign in with an existing account, register a new account, or choose **PLAY AS
GUEST** to enter without registering.

![Sumurai login screen with sign-in, sign-up, and guest options](assets/images/Screenshots/LoginUI.png)

### Home and Journey

The home screen provides navigation to Journey, Practice, History, Leaderboard,
Profile, and Exit. The Journey view shows the stage path and a profile summary.

![Journey screen with stage path, navigation, and profile stats](assets/images/Screenshots/HomePageUI.png)

### Battle: Apprentice

The Level 1 Apprentice battle shows the health bars, timer, math prompt, six
combat moves, battle log, and Home and Forfeit controls.

![Battle screen against the Apprentice](assets/images/Screenshots/PlayerVsApprentice.png)

### Battle: Ronin

The Level 26 Ronin battle demonstrates a comparison question, the answer
countdown, health bars, available moves, and the battle log.

![Battle screen against the Ronin](assets/images/Screenshots/PlayerVsRonin.png)

### Battle: Shogun

The Level 61 Shogun battle shows a fraction-simplification question and the
combat interface, including active move choices and status indicators.

![Battle screen against the Shogun](assets/images/Screenshots/PlayerVsShogun.png)

### Battle: Emperor

The Level 100 Emperor battle shows the highest-stage opponent, health bars,
combat moves, and active shield and buff indicators.

![Battle screen against the Emperor](assets/images/Screenshots/PlayerVsEmperor.png)

### Battle Results

The results screen presents the victory state, star rating, remaining time,
and options to continue, replay, or return home.

![Victory results screen](assets/images/Screenshots/BattleResult.png)

### Dashboard

The dashboard summarizes battles, wins and losses, answer accuracy, rank, level,
experience, and progress toward the next level.

![Player dashboard with combat and progression statistics](assets/images/Screenshots/DashboardUI.png)

### History

The history screen lists recent battle outcomes, turn counts, and completion
timestamps.

![Recent battle history](assets/images/Screenshots/HistoryUI.png)

### Leaderboard

The leaderboard can be sorted by highest level, best accuracy, or fastest
average time, and shows each player's rank and statistics.

![Leaderboard with player ranks and statistics](assets/images/Screenshots/LeaderboardsUI.png)

No pre-loaded account is required for a presentation. If you demonstrate
account registration, the repositories create runtime files in `data/`.
Guest sessions start with an empty history; battles completed during the
current guest session appear there but are not persisted. Do not commit or
share local saves.

---

<h2 align="center">💖 Thank You</h2>

<p align="center">
  Thank you for using Sumurai and supporting our learning journey.
</p>

---

<h2 align="center">👥 Team Members</h2>

<p align="center">
  <strong>Ron Xyver Atienza</strong> - Core model and battle engine<br>
  <strong>John Efrain V. Manalo</strong> - Storage, persistence, and battle history<br>
  <strong>Franchesca Denise B. Manila</strong> - Swing UI, presentation, and navigation
</p>

---

<h2 align="center">🙏 Acknowledgment</h2>

<p align="center">
  We acknowledge our instructors, classmates, and everyone who provided feedback,
  testing, and resources during the development of this project.
</p>
