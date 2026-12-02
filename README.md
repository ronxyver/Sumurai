# Sumurai

**Master arithmetic. Defeat opponents. Become a ronin legend.**

Sumurai is a Java Swing math-combat game that combines timed arithmetic
challenges with turn-based combat. Solve addition, subtraction, multiplication,
and division problems to use attacks and support moves across a 100-stage
Journey.

## Project Features

- Secure registration and login with hashed passwords
- Guest and account-based play
- 100-stage progression and level-scaled questions
- Apprentice, Ronin, and Shogun opponent tiers
- Basic attacks, special attacks, healing, shields, buffs, and debuffs
- Timed battles with health, shield, answer, and result displays
- Experience, battle statistics, accuracy, and answer timing
- Battle history and category-based leaderboards
- Practice mode that does not unlock Journey stages
- Japanese-inspired interface with animated character sprites

## OOP Principles

- **Encapsulation:** Profile, battle, character, and repository state are
  protected and exposed through validated methods.
- **Inheritance:** `Player` and `Opponent` extend `GameCharacter`; all Journey
  opponents extend `Opponent`.
- **Polymorphism:** Every move extends the `Move` abstraction and is handled
  by combat logic according to its concrete type.
- **Abstraction:** The engine generates problems and resolves battles, storage
  repositories handle persistence, and Swing panels handle presentation.

## UML Diagram

```mermaid
classDiagram
    GameCharacter <|-- Player
    GameCharacter <|-- Opponent
    Opponent <|-- Apprentice
    Opponent <|-- Ronin
    Opponent <|-- Shogun
    Move <|-- BasicAttack
    Move <|-- SpecialAttack
    Move <|-- Heal
    Move <|-- Shield
    Move <|-- Buff
    Move <|-- Debuff
    BattleEngine *-- ProblemGenerator
    BattleEngine o-- Player
    BattleEngine o-- Opponent
    Player o-- UserProfile
    BattleEngine ..> Move
```

## Project Structure

```text
src/com/sumurai/
├── Main.java
├── model/       # Characters, moves, profile, statistics, and domain values
├── engine/      # Problem generation and battle rules
├── storage/     # Account and battle-history persistence
├── leaderboard/ # Leaderboard entries, categories, ranking, and service
└── gui/         # Login, Journey, battle, result, dashboard, and leaderboard UI

tests/
├── com/sumurai/Test.java
└── com/sumurai/leaderboard/LeaderboardServiceTest.java

assets/          # Images, animated GIFs, and fonts
screenshots/     # Saved UI previews
docs/            # Project proposal and architecture blueprint
data/            # Runtime account and history saves
out/             # Compiled Java output
```

## Run in VS Code

Open the repository root as the workspace and press **F5**. The `Sumurai` launch
configuration compiles the Java sources into `out/` before starting
`com.sumurai.Main`.

## Run from PowerShell

From the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src\com\sumurai -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
javac --release 25 -encoding UTF-8 -d out $sources
New-Item -ItemType Directory -Force out\images | Out-Null
Copy-Item -Recurse -Force assets\images\* out\images
java -cp out com.sumurai.Main
```

## Run the battle tests

In VS Code, run the **Sumurai: test battle** task from **Terminal: Run Task**.
From PowerShell at the repository root, run:

```powershell
$testSources = Get-ChildItem -Path tests\com\sumurai -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp out -d out $testSources
java -cp out com.sumurai.Test
javac --release 25 -encoding UTF-8 -cp out -d out tests\com\sumurai\leaderboard\LeaderboardServiceTest.java
java -cp out com.sumurai.leaderboard.LeaderboardServiceTest
```

Choose **Play as Guest** to start immediately, or **Sign Up** before logging in.
Runtime account and battle-history files are created under `data/`.

The Journey has 100 stages. Winning a stage unlocks the next one; Practice
starts at the highest unlocked stage without unlocking progression. Question
operands scale up to 1000 at level 100. Enemy damage scales from 1.0x at level
1 to 2.98x at level 100. Navigate the level path with its scrollbar, mouse
wheel, or by dragging it horizontally. Player profile level is also capped at
100.

## Sample Screenshot

![Sumurai login screen](screenshots/LoginUI_v1.png)

## Thank You

Thank you for using Sumurai and supporting our learning journey.

## Team Members

- **Ron Xyver Atienza** - Storage, persistence, and battle history
- **John Efrain V. Manalo** - Core model and battle engine
- **Franchesca Denise B. Manila** - Swing UI, presentation, and navigation

## Acknowledgment

We acknowledge our instructors, classmates, and everyone who provided feedback,
testing, and resources during the development of this project.
