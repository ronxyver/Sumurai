# Sumurai Developer Study Guide

This guide describes the code currently in the repository. The latest update
adds timer-driven random opponent moves with level-scaled intervals and removes
immediate counterattacks for wrong answers. Recent updates also integrated
generated sprite sheets, added Emperor as the final Journey opponent, and
introduced fresh questions on every move click, eight question types, and a
two-digit multiplication-answer cap. Earlier GUI updates centralized Swing styling in
`ThemeManager`, revised the battle-screen layout, let players drag the Journey
path from stage labels, added a dedicated battle-history screen, and 
replacedbattle-menu move pictures with text labels.


## Latest GUI Update: Borderless Game Window

`GameWindow` is the application's only main frame; the login, Journey, battle,
results, dashboard, leaderboard, and history screens are cards inside it.
Calling `setUndecorated(true)` in the frame constructor removes the operating
system title bar and its minimize, maximize, and close buttons. The timed math
prompt is also an undecorated `JDialog`. Message and confirmation dialogs use
shared helpers in `ThemeManager`, which builds undecorated modal `JDialog`s
around `JOptionPane` content and keeps the existing buttons, results, and
Escape-key behavior. The Home screen's Exit action still closes the
application, and Alt+F4 remains available as a system shortcut.

This is a presentation choice in the GUI layer; it does not change screen
navigation or battle behavior. When demonstrating the app, use the Home Exit
action or Alt+F4 rather than looking for the removed title-bar controls.

## Latest Update: Scaled Problems and Move Refresh

`ProblemGenerator` now selects evenly among addition, subtraction,
multiplication, division, numerical comparison, fraction simplification,
fraction-to-decimal, and decimal-to-fraction questions. Difficulty-based
questions use the selected difficulty's maximum operand; Journey questions use
`level * 10`, up to the 1000 operand limit at stage 100.

Multiplication selects operands whose product is at most 99, regardless of
difficulty or stage. Division remains exact. Fraction-to-decimal generation
uses denominators that produce terminating decimals, and decimal-to-fraction
questions use tenths or hundredths when permitted by the current operand
maximum. Fraction simplification prompts are generated from a fraction with a
common factor.

`ProblemType` identifies each question category. `MathProblem` owns the prompt,
expected answer, and format validation: comparisons accept `<`, `>`, or `=`;
fraction answers must use reduced `numerator/denominator`; decimal answers are
compared numerically, so trailing zeroes are accepted. `BattleEngine` validates
the answer before incrementing the turn, preserving the rule that malformed
input consumes no turn.

The battle UI calls `BattleEngine.requestNewProblem()` on every move click.
The engine replaces the unanswered problem and resets its answer-time
measurement; the panel clears the previous text and restarts the answer
countdown. Replacing an unanswered question does not increment turns, record
an answer, or apply damage. Prompts stay short to fit the question area:
`Compare 13 __ 9`, `Simplify 18/9`, `Convert 6/4 to decimal`, and
`Convert 1.5 to fraction`.

## Latest Battle Update: Timed Opponent Moves

The opponent chooses uniformly from Basic Attack (12), Special Attack (22),
Heal (18), Shield (15), Buff (+5 attack damage for three attacks), and Debuff
(4 less player attack damage for three player attacks). These are the same
move powers used by the player. Heal and Shield affect the opponent; Buff
increases its attack damage, and Debuff reduces the player's outgoing damage.

`BattlePanel` starts the opponent timer on battle entry. Its first move occurs
after 3 seconds. `BattleEngine.getOpponentMoveIntervalMillis()` then provides
a linearly scaled repeat interval: 10 seconds at stage 1 down to 5 seconds at
stage 100. Battles still have a 60-second clock. The opponent tiers have fixed
HP: Apprentice 70 (stages 1–25), Ronin 90 (26–60), Shogun 120 (61–80), and
Emperor 150 (81–100).

A well-formed wrong answer still consumes a turn and records the answer, but
does not apply the selected move or cause HP damage. The scheduled opponent
timer continues independently, so a timed move may occur shortly after any
answer. The timer is paused for confirmation dialogs and stopped when the
battle ends or is left.

`GameCharacter.resetForBattle()` restores opponent HP and clears Shield points
when a battle is started again; `BattleEngine.startBattle()` also resets timed
effects. Timeout and forfeiting always produce a defeat. Victory is recorded
only when the opponent's HP reaches zero. The defeat result screen displays a
gold **Retry Level** button and a **Home** button; it hides Play Again.

The battle's former Menu control is labeled **Home** and returns to the Journey
after confirmation. Buff and Debuff status chips display their remaining attack
uses rather than seconds. The Home screen has an **Exit** action; the Dashboard
has only its **Home** action.

## Latest Update: Backend-Enforced Player Move Cooldowns

`BattleEngine` now owns each player's move cooldown deadline, measured with
`System.nanoTime()` so wall-clock changes cannot shorten or extend a wait.
After a well-formed answer is evaluated, Special Attack starts a 2-second
cooldown; Heal and Shield start 15-second cooldowns. Basic Attack remains
available. Wrong answers still trigger the selected move's cooldown, but do
not apply its effect. Malformed answers are rejected before they consume a turn
or start a cooldown.

Buff and Debuff start a 5-second minimum cooldown after either a correct or
wrong answer. A correct answer also applies the effect, so the button stays
disabled until both the minimum wait has elapsed and all effect charges have
been used: Buff charges are consumed by the player's attacks, while Debuff
charges are consumed by the opponent's attacks. A wrong answer applies no
effect and therefore only waits for the 5-second minimum. The engine exposes
readiness and remaining-time queries, and `submitAnswer` rejects cooldown
bypasses with `IllegalStateException`.

`BattlePanel` refreshes the move controls every 100 milliseconds from the
engine's state, disables and grays moves during cooldown, and displays the
remaining seconds. Once the minimum time expires, a still-active Buff or Debuff
shows an effect status instead of a countdown. The UI timer is stopped together
with the battle, answer, and opponent timers when the panel is disposed.

## Latest GUI Update: Looping Background Music

`BackgroundMusicPlayer` owns the two music tracks for the lifetime of
`GameWindow`. It plays `Mysterious Kyoto (edited).mp3` from startup on every
non-battle screen. Entering a battle switches to `Shamisen Samurai Rock
(edited).mp3`; showing victory or defeat does not switch tracks, so battle
music continues through the result page. Returning Home switches back to the
system track. Both clips use `Clip.LOOP_CONTINUOUSLY`, and repeated screen
actions do not restart the currently selected track.

The player loads and decodes audio on a dedicated daemon executor so MP3
decoding and clip creation do not block Swing's Event Dispatch Thread. The
MP3SPI Java Sound provider, JLayer, and Tritonus convert both files to signed
16-bit PCM before opening a `Clip`. A request version prevents a slow decode
from starting an outdated track after a screen transition. Closing the window
stops the clip and shuts down the worker. Missing files, decoder errors, and
audio-device failures are reported in a Swing error dialog rather than being
silently ignored.

Java Sound in the JDK does not itself decode MP3. The bundled
`lib/mp3spi-1.9.5.4.jar`, `lib/jlayer-1.0.1.4.jar`, and
`lib/tritonus-share-0.3.7.4.jar` provide that support; their upstream
Soundlibs distribution identifies them as LGPL-2.1. They are separate jars,
not shaded into the application, and are included on the runtime classpath.
The source tracks remain under `assets/audio/`.

## Latest GUI Update: Generated Character Sprite Sheets

`BattleArenaPanel` looks for each 2560×1440 sheet in either
`assets/images/sprites/<character>/` or directly in `assets/images/sprites/`.
It validates the expected size and slices the sheet into 9 rows by 16 columns
of 160×160 frames. The rows map to idle, basic attack, attack, special attack,
shield, heal, buff, debuff, and hurt. The player, Apprentice, Ronin, Shogun,
and Emperor sheets are all supported. Idle rows loop, and an action plays its
row before the arena returns to idle.

The arena scales each generated 160×160 frame to 240×240 with Java's nearest-
neighbor interpolation. Fighter lane centers now leave only about 15% of arena
width between them, producing visible sprite overlap.

Image reading and frame extraction run in a `SwingWorker`, so large images are
not decoded on the Swing Event Dispatch Thread. The worker's `done()` method
installs cached frame icons and refreshes the visible animation. Reusing the
icons instead of creating new ones on every animation tick reduces allocation
churn; legacy per-frame fallback icons are cached too. A missing full sheet
falls back to the matching legacy assets when they are available.
`BattlePanel` asks the arena to animate each timed opponent move; attack moves
show the player's hurt animation while opponent support actions play their
matching sprite rows.

Support moves intentionally have no opponent hit animation. The arena represents
that with a `null` opponent animation, so `spriteSheetRow` treats `null` as “no
sprite row.” The opponent idle frame now continues advancing during those
player-only actions instead of remaining stuck on the first frame.

On a correct answer, Heal, Shield, and Buff affect the player; Debuff reduces
enemy damage. An incorrect answer applies none of the selected move's effects.
Buffs and debuffs track remaining turns independently for both fighters, appear
in their HUD status chips, and adjust only the affected fighter's outgoing
attacks.

`BattleEngine.createOpponentForLevel()` maps Apprentice to stages 1–25, Ronin
to 26–60, Shogun to 61–80, and Emperor to 81–100. The new `Emperor` class
provides its own health, difficulty, and damage values through `Opponent`.
Presentation and animation timing remain in `BattleArenaPanel`; move selection
and combat outcomes remain owned by `BattlePanel` and `BattleEngine`.

## Battle Screen Lifecycle

Each battle creates Swing timers for the battle clock, answer clock, and
opponent moves; the arena owns a separate sprite-animation timer.
`BattlePanel.dispose()` stops the three battle timers and stops the arena
animation timer. It runs when a battle ends, when the player leaves, and when
`GameWindow.showCard()` replaces or hides the battle screen. The arena also
prevents image-loader callbacks from restarting animation after disposal.
Without this cleanup, removed battle panels remain reachable through Swing's
timer queue, and each replay leaves more animation timers and decoded sprite
frames alive, eventually causing sluggishness or freezes.

## Latest GUI Update: Centralized Theme and Battle Layout

`ThemeManager.applyApplicationTheme()` sets Swing `UIManager` defaults for
standard controls such as buttons, text fields, tables, and tooltips. The
application applies these defaults before constructing its window, and
`GameWindow` also applies them in its constructor. Custom-painted screens
continue to use `ThemeManager` color and font methods directly.

`BattlePanel` places the timer in a compact top-center plaque and the math
question in a separate scroll below it. The question scroll leaves more of the
dojo arena visible; the level and difficulty scrolls and fighter status panels
remain at the sides. `ThemeManager` owns reusable presentation choices, while
`BattlePanel` owns battle-screen layout and `BattleEngine` continues to own
combat rules.

## Latest GUI Fix: Dragging the Journey Path

`LevelPathPanel` attaches the same `DragScroller` mouse and mouse-motion
listeners to each stage label as to each stage node. Swing sends mouse events
to the component under the pointer; they do not automatically bubble from a
label to its parent path. Registering the listeners on labels makes dragging
from their text scroll the viewport just like dragging from a node. Wheel
scrolling and level selection behavior are unchanged.

The label is still only a label: selecting a stage remains the responsibility
of its button. The panel delegates a selected stage through its
`IntConsumer` callback, while `DragScroller` only updates the Swing viewport.

## Latest GUI Update: Dedicated Battle History

Battle history is no longer displayed in a generic `JOptionPane` popup.
`GameWindow.showBattleHistory()` loads the player's recent records in a
`SwingWorker` and replaces the loading card with a `HistoryPanel`. The panel
reads display-ready strings from `BattleHistoryRepository.findRecent`, presents
them in a table, and returns to Home with a dedicated button.

This change keeps file I/O outside the Swing Event Dispatch Thread and gives
history its own screen. A table with no rows is replaced by an explicit
“No completed battles yet.” state.

## What Changed

The battle menu now creates its six move buttons from
`BattleEngine.createStandardMoves()` and uses each move's `getName()` for the
button text. `BattlePanel.createMoveButton` no longer adds move icons. This
avoids maintaining a second, separate array of labels and keeps the button text
aligned with the move objects:

```java
List<Move> availableMoves = BattleEngine.createStandardMoves();
for (int index = 0; index < availableMoves.size(); index++) {
    final Move move = availableMoves.get(index);
    JButton button = createMoveButton(move.getName());
    button.addActionListener(event -> askForAnswer(move));
    moveButtons[index] = button;
    moves.add(button);
}
```

The button factory now styles text only:

```java
private JButton createMoveButton(String text) {
    JButton button = new JButton(text);
    button.setForeground(INK_COLOR);
    button.setBackground(CARD_COLOR);
    // Font, focus behavior, and border styling follow.
    return button;
}
```

The move icons and combat animations in `BattleArenaPanel` are separate from
these buttons; the battle menu change removes button icons, not character
sprites or attack animations.

## OOP Concepts in Action

### Encapsulation

`GameCharacter` keeps its name, maximum health, current health, and shield
points private. `takeDamage` validates its argument, applies damage to the
shield first, then clamps health at zero. `heal` prevents health from exceeding
the maximum. Other classes cannot directly assign these fields.

`UserProfile` keeps account identity and progression fields private. Its public
methods validate experience and stage values, cap the player level at 100, and
only unlock the next stage when the current unlocked stage is won.

`BattleStats` owns battle and answer totals. Callers record an answer or battle
through methods instead of setting counters directly.

### Inheritance

`Player` and `Opponent` extend the abstract `GameCharacter`, reusing character
health behavior. `Apprentice`, `Ronin`, and `Shogun` extend `Opponent` and
provide different names, health, difficulty, and base damage.

`Move` is also abstract. `BasicAttack`, `SpecialAttack`, `Heal`, `Shield`,
`Buff`, and `Debuff` reuse its validated name and power fields. The duration
fields belong only to `Buff` and `Debuff`, so those subclasses add their own
state.

### Abstraction and responsibility boundaries

- `ProblemGenerator` hides question selection, operand bounds, and exact
  division/decimal-conversion generation.
- `BattleEngine` hides combat state transitions, damage, buffs, debuffs, and
  progression rewards.
- `UserRepository` and `BattleHistoryRepository` hide file formats and report
  file errors as `IOException`.
- Swing classes collect input and display results; they delegate battle rules
  to the engine.

### Polymorphism: an implementation detail to explain accurately

Moves share the `Move` parent type and can be collected in one
`List<Move>`. `BattlePanel` can iterate that collection without hard-coding a
second list of move labels. `BattleEngine.applyMove` then checks the concrete
runtime type with `instanceof` and applies the matching behavior.

This is subtype-based polymorphism, but this code does **not** implement a
virtual `Move.execute()` method or override a common operation in each
subclass. If asked, describe the actual runtime type dispatch; do not claim
that the move classes override `execute()`.

## Syntax and Logic Explained

### Building the move buttons

1. `BattleEngine.createStandardMoves()` returns an unmodifiable list of six
   move instances in the battle-menu order.
2. `List<Move>` means each list item is accessible through the shared parent
   type, while each object retains its concrete move class and power.
3. The loop uses `availableMoves.size()` rather than a separate hard-coded
   labels array. If the standard move list changes, the button count follows
   the list.
4. `move.getName()` supplies the visible text. The same `move` is captured by
   the button action, so clicking the label submits that actual move to the
   battle flow.
5. `createMoveButton` applies Swing colors, font, and border without assigning
   an icon. Images remain available for the arena's character animations.

### Resolving an answer

`BattleEngine.submitAnswer` first checks that a battle is active and that the
move is supported. It asks the current `MathProblem` to validate the answer
format before incrementing the turn count:

- **Malformed text** (for example, `not-a-number`) throws
  `InvalidAnswerException`; no turn or answer metric is consumed.
  The valid format depends on the prompt: a whole number, a
  comparison symbol, a reduced fraction, or a decimal.
- **A well-formed wrong answer** is valid input: the engine records the
  answer and increments the turn, but does not apply the selected move or
  cause HP damage. Opponent actions remain timer-driven.
- **A correct answer** records the answer and calls `applyMove` for the
  selected action.

`MathProblem.isCorrect(String)` handles the accepted answer shape. Fraction
answers must be reduced; decimal answers are compared using `BigDecimal`, so
equivalent forms such as `0.5` and `0.50` are treated as the same value.

After resolving a turn, the engine checks whether either character has been
defeated. Otherwise, it generates a new question and resets the answer timer.
Submitting after the battle ends raises `IllegalStateException`.

When the battle countdown expires or the player forfeits, the engine records
an opponent win (a player defeat) regardless of remaining HP. A player win is
recorded only when the opponent's HP reaches zero.

### Persistence and password handling

`UserRepository` uses `Path` and `Files` to read and write UTF-8 data. Password
registration creates a random salt and derives a 256-bit key using the JDK's
`PBKDF2WithHmacSHA256` implementation. The saved field stores the iteration
count, salt, and derived hash—not the original password. Authentication derives
a candidate hash and compares it with `MessageDigest.isEqual`. Password
`char[]` buffers and `PBEKeySpec` password state are cleared in `finally`
blocks.

These are local text files, not a remote account service. Keep `data/` private,
ignored by Git, and out of screenshots or presentation materials.
The application initializes both repositories at startup. Guest sessions begin
with empty battle history and keep completed guest battles in memory only for
the active session. Guest results are not loaded from or appended to the
persistent history file.
User records now persist a separate draw count; legacy record formats remain
readable and default that count to zero.

An optional local admin/demo account is initialized only when
`SUMURAI_ADMIN_PASSWORD` is present at startup. `UserRepository` creates the
`admin` profile with all Journey stages unlocked and uses the same salted
PBKDF2 storage as normal registration. If that username already exists, the
configured password must match before its progression is raised; otherwise
startup reports the mismatch rather than replacing the account.

### Error handling and Swing

Public model operations reject invalid values with `IllegalArgumentException`.
The engine uses `InvalidAnswerException` for malformed submitted answers and
`IllegalStateException` if no battle is active. Storage surfaces I/O problems
as `IOException`; GUI code can report these failures to the player.

Login, leaderboard, and history repository work is run using `SwingWorker` so
file operations do not freeze Swing's Event Dispatch Thread. UI updates are
performed after the background worker completes.

## Potential Defense Q&A

### 1. Why are `GameCharacter` and `Move` abstract?

They represent shared concepts with common state and behavior, but the game
should create concrete players/opponents and specific moves. Making the base
classes abstract prevents creating a generic character or move without the
specific behavior and identity expected by the game.

### 2. Does each move override a method to implement polymorphism?

No. The concrete move classes inherit the common `Move` data and are passed
through a `List<Move>`. `BattleEngine.applyMove` currently uses `instanceof`
checks to choose behavior for each subtype. An overridden `execute` method
would be a possible future design, but it is not the current implementation.

### 3. How does the program distinguish malformed answers from wrong answers?

The current problem validates the submitted text before the engine increments
the turn. Text in the wrong format throws `InvalidAnswerException` and does
not consume the turn. A correctly formatted but incorrect answer is a valid
attempt, so the turn is recorded. It does not trigger an immediate attack;
opponent moves happen independently on the stage-scaled timer. No selected move
effect is applied for an incorrect answer.

### 4. Why does the path add drag listeners to stage labels?

Mouse events go to the component directly under the pointer; a parent panel
does not automatically receive a label's drag events. Attaching the shared
scroller to both labels and buttons lets users drag from either without
changing which control selects a stage.

### 5. Why use `ThemeManager` for Swing styling?

`ThemeManager` keeps shared colors and fonts in one GUI helper and installs
defaults through `UIManager`, so standard Swing controls use the same palette.
Custom-painted components can still request the same values directly. It does
not move screen layout or game rules out of their owning classes.

### 6. Does clicking another move consume or resolve the unanswered problem?

No. Each click requests a new problem and replaces the prompt. The engine does
not increment the turn or record an answer until a well-formed answer is
submitted.

### 7. How do you close the borderless game window?

The Home screen has an Exit action, and Alt+F4 can close the application. The
game screens share one undecorated `GameWindow`, so there are no native
minimize, maximize, or close buttons.

## Checks to Run Before Presenting

From PowerShell at the repository root, compile the JDK 25 sources using the
commands in [README.md](README.md). Then launch the game and manually walk
through a correct answer, malformed answer, and incorrect answer. This
repository does not currently include automated tests. Use **PLAY AS GUEST**
without relying on existing saved account data.
