# Sumurai Presentation and Demo Guide

**Suggested duration:** 5 minutes  
**Project tagline:** Master arithmetic. Defeat opponents. Become a ronin legend.

## Slide 1: Project Introduction

- **Project:** Sumurai, a Java Swing math-combat game.
- **Problem solved:** Makes arithmetic and number-format practice interactive
  by connecting correct answers to turn-based combat and visible progression.
- **Target users:** Students practicing arithmetic and instructors introducing
  object-oriented design.
- **Core loop:** Choose a move, solve a generated question, see the combat
  result, and progress through the Journey. Victory requires reducing opponent
  HP to zero; timeout and forfeiting result in defeat.
- The game screens share one borderless main window without minimize,
  maximize, or close buttons; Home's Exit action and Alt+F4 remain available.
- The timed math prompt, confirmation dialogs, and message dialogs are also
  borderless.
- All five fighters use 9×16 sheets of 160px frames, nearest-neighbor scaled
  to 240px in the arena and cached for reuse during animation.
- Fighters stand close enough for their sprite frames to overlap.
- Clicking a move always shows a fresh problem. Clicking again replaces an
  unanswered prompt without consuming a turn.
- Battle navigation returns Home; Home has an Exit button and Dashboard has
  only Home.
- A new guest session starts with empty battle history; current-session guest
  results are not persisted.
- System music starts on launch, battle music starts on battle entry and
  continues through the result, and returning Home restores the system track.
- **Source tour:** `src/com/sumurai/Main.java`,
  `src/com/sumurai/gui/GameWindow.java`.

## Slide 2: Encapsulation

- `GameCharacter` stores `name`, `maxHealth`, `health`, and `shieldPoints` as
  private fields.
- Public methods (`takeDamage`, `heal`, `addShield`) validate values and keep
  health and shield state consistent.
- `UserProfile` validates progression and only unlocks the next stage after a
  victory on the current stage.
- `UserRepository` hides file formats and password-hashing details behind
  `register`, `authenticate`, and `save`.

```java
private int health;
private int shieldPoints;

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
```

**Code:** `src/com/sumurai/model/GameCharacter.java`,
`src/com/sumurai/model/UserProfile.java`.

## Slide 3: Inheritance

- `Player` and abstract `Opponent` reuse character state and behavior from
  `GameCharacter`.
- `Apprentice`, `Ronin`, `Shogun`, and `Emperor` configure opponent name, health,
  difficulty, and base damage through `Opponent`.
- Journey stages 81–100 feature the Emperor; every fighter's 9×16 sheet is
  sliced and nearest-neighbor scaled for animation.
- The six combat moves share validation and `getName`/`getPower` through the
  abstract `Move` class.

```java
public final class Apprentice extends Opponent {
    public Apprentice() {
        super("Apprentice", 70, Difficulty.EASY, 7);
    }
}
```

**Code:** `src/com/sumurai/model/GameCharacter.java`,
`src/com/sumurai/model/Opponent.java`,
`src/com/sumurai/model/Apprentice.java`.

## Slide 4: Abstraction

- `ProblemGenerator` exposes `generate` and `generateForLevel`; it selects
  addition, subtraction, multiplication, division, comparison, fraction
  simplification, or fraction/decimal conversion questions.
- Operands follow difficulty or Journey-stage bounds. Multiplication results
  never exceed 99, and division and fraction-to-decimal questions are exact.
- Prompts use compact forms such as `Compare 13 __ 9`, `Simplify 18/9`, and
  `Convert 1.5 to fraction`.
- `BattleEngine` exposes battle operations such as `startBattle`,
  `requestNewProblem`, `submitAnswer`, and `endBattleByTimeout`; the Swing
  screens do not calculate battle damage.
- `UserRepository` and `BattleHistoryRepository` provide persistence methods
  while hiding text-file parsing and writes.
- `BattlePanel` handles presentation and input, delegating combat decisions to
  `BattleEngine`.

```java
try {
    numericAnswer = Integer.parseInt(answer == null ? "" : answer.trim());
} catch (NumberFormatException exception) {
    throw new InvalidAnswerException("Enter a whole-number answer.", exception);
}
```

After parsing, the engine increments the turn and applies the selected move only
on a correct answer. An incorrect answer has no move effect and triggers no
immediate counterattack. Opponents independently choose from the player's six
moves on a level-scaled timer; the first move happens after 3 seconds, then the
interval ranges from 10 seconds at stage 1 to 5 seconds at stage 100.
`MathProblem.validateAnswer` checks the format for the current question before
the engine increments the turn. Answers may be whole numbers, `<`, `>`, `=`,
reduced fractions, or decimals. A well-formed wrong answer consumes a turn;
malformed input does not.

**Code:** `src/com/sumurai/engine/ProblemGenerator.java`,
`src/com/sumurai/engine/BattleEngine.java`,
`src/com/sumurai/storage/UserRepository.java`.

## Slide 5: Polymorphism

- `BattleEngine.createStandardMoves()` provides a collection of different
  concrete moves through the shared `Move` type.
- The engine applies each move according to its runtime class: attacks damage
  the opponent, `Heal` restores health, `Shield` grants defense, while `Buff`
  and `Debuff` adjust later turns.
- `BattleEngine` also enforces cooldowns after each well-formed answer:
  Special Attack 2 seconds, Heal and Shield 15 seconds, and Buff/Debuff at
  least 5 seconds. Basic Attack remains available.
- A correct Buff or Debuff stays unavailable until its effect charges are used
  and the 5-second minimum has passed; a wrong answer applies no effect and
  only starts the 5-second cooldown.
- This implementation uses explicit `instanceof` dispatch in
  `BattleEngine.applyMove`; it does not use an overridden `execute()` method.
- `BattlePanel` displays the corresponding text label using `move.getName()`.

```java
List<Move> availableMoves = BattleEngine.createStandardMoves();
for (int index = 0; index < availableMoves.size(); index++) {
    Move move = availableMoves.get(index);
    JButton button = createMoveButton(move.getName());
}
```

**Code:** `src/com/sumurai/engine/BattleEngine.java`,
`src/com/sumurai/gui/BattlePanel.java`,
`src/com/sumurai/model/Move.java`.

## Slide 6: External Libraries and Components

The game uses JDK 25 and Java's built-in Swing and Sound APIs. MP3 decoding is
provided by bundled MP3SPI 1.9.5.4, with JLayer 1.0.1.4 and tritonus-share
0.3.7.4; these LGPL-2.1 libraries are stored in `lib/`. The project continues
to build with `javac`; Maven and Gradle are not required. Other imported Java
package families include:

- `java.awt`, `java.awt.event`, `java.awt.image` — Swing layouts, drawing, and
  input events
- `java.math` — exact decimal and fraction calculations for generated
  conversion questions
- `javax.swing`, `javax.swing.table`, `javax.imageio` — UI controls, tables,
  timers, dialogs, and image loading
- `java.io`, `java.net`, `java.nio.charset`, `java.nio.file` — resource access
  and UTF-8 text-file persistence
- `java.security`, `javax.crypto`, `javax.crypto.spec` — secure random salts,
  PBKDF2 password hashing, and constant-time hash comparison
- `java.time` — battle completion timestamps
- `java.util`, `java.util.concurrent`, `java.util.function` — collections,
  random problem generation, Swing workers, and callbacks
- `javax.sound.sampled` — decoded PCM clips and continuous background loops
- `com.sumurai.*` — the project's own model, engine, storage, leaderboard, and
  GUI packages
- `ThemeManager` — centralizes the parchment, crimson, gold, navy, and ink
  Swing defaults so standard controls match the dojo-style custom panels

**Development tools:** `javac` and `java` from JDK 25; PowerShell commands in
the documented build instructions; VS Code is optional. The decoder jars are
bundled, so no Maven or Gradle build is required.

## Slide 7: Live Demo Scenarios

### Preparation and data

- Start the app from the repository root using the README's JDK 25 PowerShell
  commands, or launch it with **F5** in VS Code.
- No pre-loaded user or account is required. Select **PLAY AS GUEST** so the
  demo does not depend on existing local account data.
- For full-stage testing, an optional local `admin` account can be seeded by
  setting `SUMURAI_ADMIN_PASSWORD` before startup; all 100 Journey stages are
  unlocked for that profile.
- On the Journey path, the latest unlocked stage is brought into view; use the
  mouse wheel or drag a stage node or its label to navigate.
- For a registration demo instead, use a throwaway username and password.
  Runtime saves are created under `data/`; do not display or share those files.
- The account and battle-history repositories create their files when
  initialized. Guest history is kept in memory for the active session only;
  guest results are not appended to persistent history. No network service is
  used.
- The **History** navigation option opens a dedicated recent-battles screen
  instead of displaying battle records in a popup dialog.
- The system soundtrack loops from launch. Starting a battle switches to the
  battle soundtrack, which continues through victory or defeat until Home is
  selected.

### Happy Case: Correct answer and winning move

1. Choose **PLAY AS GUEST**, then start unlocked Journey stage 1.
2. Select **Special Attack** and answer the displayed question in its requested
   format. Optionally click another move first to show the unanswered prompt
   being replaced without taking a turn.
3. Repeat with correct answers until the Apprentice is defeated (70 HP; each
   Special Attack deals 22 damage).
4. Show the victory result and return to the Journey.

**Expected:** The correct move reduces opponent health, plays the matching
player move animation, and shows the Apprentice hurt animation. Character
sheets play 16 frames per action before returning to idle; the fighters stand
close enough for a noticeable overlap. Shield, Heal, Buff, and Debuff play their
own animation while the enemy's idle animation continues. An incorrect answer
does not apply the selected move or trigger an immediate counterattack. The
opponent acts independently on its timer. Leaving the arena stops its timers
before the result screen appears. The game records the win, awards 25
experience, and unlocks stage 2 for this guest
session.

### Timeout and Forfeit

Timeout and forfeiting both result in defeat, regardless of remaining HP.
Victory is awarded only when the opponent's HP reaches zero.

### Edge Case: Malformed answer

1. Start a battle and select **Basic Attack**.
2. Enter an answer that does not match the displayed format (for example,
   `not-a-number`).

**Expected:** The battle log explains the required format. Invalid input does
not consume a turn, change health, or count as a measured answer.

### Timed Opponent Actions

1. Start a Journey battle and submit a valid but incorrect answer.
2. Observe that the wrong answer itself does not cause an immediate attack.
3. Wait for the opponent's first random move after 3 seconds.

**Expected:** The wrong answer has no move effect and causes no immediate
damage. The opponent independently performs one of its six available moves
after 3 seconds and then follows the stage-scaled interval. The battle lasts
60 seconds unless either fighter is defeated first. Buff and Debuff status
chips display remaining attacks. A defeat shows gold Retry Level and Home
buttons; retrying clears the opponent's Shield and combat effects.

### Compile fallback

If the live UI demo is unavailable, compile the project using the PowerShell
commands in the README and confirm that `javac` exits successfully. The
repository does not currently include an automated test suite.
