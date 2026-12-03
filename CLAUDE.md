# Sumurai AI and contributor contract

Sumurai is a Java Swing math-combat game. This file and [`docs/project-blueprint.md`](docs/project-blueprint.md) define the shared architecture. The blueprint contains the full file responsibilities, method contracts, and team workflow.

## Project Name

**Sumurai**

**Tagline:** Master arithmetic. Defeat opponents. Become a ronin legend.

Sumurai is a Java Swing math-combat game that combines timed math challenges with turn-based combat. Players answer generated arithmetic, comparison, and fraction/decimal problems to activate attacks or support moves.

## Project Features

- Secure account registration and login with PBKDF2 password hashing
- Guest and authenticated player modes
- 100-stage Journey with level-scaled problems
- Addition, subtraction, multiplication, exact division, numerical comparison,
  fraction simplification, and fraction/decimal conversion questions
- Multiplication answers are capped at 99; every move click replaces an
  unanswered prompt without consuming a turn
- Apprentice, Ronin, and Shogun opponents
- Basic attacks, special attacks, healing, shields, buffs, and debuffs
- Timed battles with health, shield, and battle-result displays
- Player progression, experience, battle statistics, and answer accuracy
- Battle history and ranked leaderboards
- Japanese-inspired Swing interface with animated character sprites
- Practice battles that do not unlock progression stages

## OOP Principles Applied

- **Encapsulation:** `GameCharacter`, `UserProfile`, `BattleStats`, and related classes keep state private and expose validated methods.
- **Inheritance:** `Player` and `Opponent` inherit shared character behavior from `GameCharacter`; Apprentice, Ronin, and Shogun inherit from `Opponent`.
- **Polymorphism:** The abstract `Move` contract is implemented by attacks, healing, shield, buff, and debuff moves. `BattleEngine` resolves behavior through polymorphic move objects.
- **Abstraction:** `ProblemGenerator` owns question creation, `BattleEngine` owns combat rules, repositories own persistence, and Swing panels handle presentation and input.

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
    BattleEngine --> MathProblem
    MathProblem --> ProblemType
```

## Package structure

```text
src/com/sumurai/
├── Main.java
├── model/       # GameCharacter, Player, Opponent + variants, abstract Move + moves,
│                # Buff, Debuff, MathProblem, ProblemType, OperationType, Difficulty,
│                # BattleOutcome, BattleStats, UserProfile, InvalidAnswerException
├── engine/      # BattleEngine, ProblemGenerator
├── storage/     # UserRepository, BattleHistoryRepository
├── leaderboard/ # LeaderboardCategory, LeaderboardEntry, LeaderboardService
└── gui/         # GameWindow, LoginPanel, HomePanel, BattlePanel,
                 # ResultPanel, DashboardPanel, LeaderboardPanel, LevelPathPanel,
                 # BattleArenaPanel, MathPromptDialog, BattleResultMetrics, ThemeManager
assets/          # images, gifs, and fonts
data/            # runtime saves; never commit
out/             # build output; never commit
```

## Strict boundaries

- All Java packages start with `com.sumurai`; source paths mirror package names.
- `model/` and `engine/` must contain **no** `javax.swing`, `java.awt`, or file-I/O imports or behavior. In particular, keep `java.io` and `java.nio.file` out of both packages.
- `model/` contains domain data and small domain operations. `engine/` owns question generation and battle rules. `storage/` owns all persistence and reports `IOException` instead of hiding failures. `gui/` owns Swing display and input.
- GUI code calls the engine/repositories through their public contracts; it does not duplicate combat or persistence rules. Do not block the Swing Event Dispatch Thread on file I/O.
- Keep passwords out of plaintext storage. Keep generated files and runtime saves out of Git.

## Agreed contracts

Use the full signatures and responsibilities in `docs/project-blueprint.md`. Do not rename or change a public contract without team agreement.

- `ProblemGenerator.generate(Difficulty): MathProblem`
- `BattleEngine.startBattle(Player, Opponent): MathProblem`
- `BattleEngine.requestNewProblem(): MathProblem`
- `BattleEngine.submitAnswer(String, Move): BattleOutcome throws InvalidAnswerException`
- `BattleEngine.endBattleByTimeout(): BattleOutcome`
- `BattleEngine.getCurrentProblem(): MathProblem`
- `BattleEngine.getPlayer(): Player`
- `BattleEngine.getOpponent(): Opponent`
- `BattleEngine.getOutcome(): BattleOutcome`
- `UserRepository.authenticate(String, char[]): Optional<UserProfile> throws IOException`
- `UserRepository.register(String, char[]): UserProfile throws IOException`
- `BattleHistoryRepository.appendResult(String, BattleOutcome, int, Instant): void throws IOException`

A malformed answer raises `InvalidAnswerException` without consuming a turn. A well-formed incorrect answer triggers the opponent-attack rule; a correct answer applies the selected move. Finished battles reject further submissions with `IllegalStateException`.

Each move click requests a fresh problem. Replacing an unanswered question
resets its answer timer without consuming a turn, recording an answer, or
applying damage.

## Style and collaboration

- Prefer small, cohesive classes, explicit access modifiers, descriptive names, and focused methods. Validate constructor and public-method inputs; keep health, shield, counters, and difficulty bounds valid.
- Use standard Java formatting and the repository's chosen Java version/build command. Add no new library or configuration without team approval.
- Each member owns their assigned files. Use a focused branch/PR, coordinate contract changes first, and do not rewrite another member's changes.
- Use a focused manual walkthrough for behavior changes; do not recreate an automated test source tree unless requested.
- Before finishing, inspect the diff, compile the application, and manually review package boundaries. Report any check that could not be run.

## Required project documentation maintenance

Whenever code in this repository is written, modified, debugged, or refactored,
update these four root-level Markdown files in the same change:

- `README.md`: keep the current features, class-level OOP mapping, source tree,
  UML, prerequisites, build/run commands, sample output, team credits, and
  acknowledgments accurate.
- `PRESENTATION.md`: maintain the seven-slide project and demo outline against
  the current implementation.
- `SCRIPT.md`: keep the speaker notes and screen/test cues in the same order as
  the presentation.
- `LESSONS.md`: explain the latest code change, relevant OOP design and logic,
  and likely instructor questions with accurate answers.

Ground every example, class diagram, demo result, and code excerpt in the
current source; do not describe planned or removed behavior as
implemented. Preserve team credits and never copy runtime account data,
passwords, hashes, or other private values into documentation. For a
documentation-only request, update the directly relevant documents without
inventing code changes.

For the complete architecture, execution plan, and copy-paste session prompt, see [`docs/project-blueprint.md`](docs/project-blueprint.md).

## How to Run the Program

Run the project from PowerShell at the repository root:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem -Path src/com/sumurai -Recurse -Filter *.java |
    ForEach-Object { $_.FullName }
javac --release 25 -encoding UTF-8 -d out $sources
New-Item -ItemType Directory -Force out/images | Out-Null
Copy-Item -Recurse -Force assets/images/* out/images
java -cp out com.sumurai.Main
```

## Sample Screenshots/Output/Highlights

The login screen is available at [screenshots/LoginUI_v1.png](screenshots/LoginUI_v1.png).

The game highlights include:

- A themed login and account creation screen
- A 100-stage Journey with locked and unlocked level nodes
- Animated combat encounters with health, shield, countdown, and move controls
- Battle outcomes with accuracy and timing metrics
- Dashboard progression and leaderboard rankings

## Thank You Message

Thank you for using Sumurai and supporting our learning journey. We hope the
project makes math practice engaging and demonstrates the practical use of
object-oriented software design.

## Team Members

- **Ron Xyver Atienza** - Core model and battle engine
- **John Efrain V. Manalo** - Storage, persistence, and battle history
- **Franchesca Denise B. Manila** - Swing UI, presentation, and navigation

## Acknowledgment

We acknowledge our instructors, classmates, and everyone who provided feedback,
testing, and resources during the development of Sumurai.
