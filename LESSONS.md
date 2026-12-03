# Sumurai Developer Study Guide

This guide describes the code currently in the repository. The latest GUI
update centralizes Swing styling in `ThemeManager` and gives the battle screen
a compact top-center timer and question display. Earlier GUI fixes let players
drag the Journey path from both stage nodes and their labels, added a dedicated
battle-history screen, and replaced battle-menu move pictures with text labels.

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

- `ProblemGenerator` hides how random operands and exact divisions are chosen.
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
move is supported. It parses the answer as an integer before incrementing the
turn count:

- **Malformed text** (for example, `not-a-number`) throws
  `InvalidAnswerException`; no turn or answer metric is consumed.
- **A whole-number wrong answer** is valid input: the engine records the
  answer, increments the turn, and lets the opponent attack.
- **A correct answer** records the answer and calls `applyMove` for the
  selected action.

After resolving a turn, the engine checks whether either character has been
defeated. Otherwise, it generates a new question and resets the answer timer.
Submitting after the battle ends raises `IllegalStateException`.

When the battle countdown expires, the engine compares current HP and records
a player win, opponent win, or draw. A forfeit always records an opponent win.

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
The application initializes both repositories at startup. Saving a guest
profile is a no-op, but completed guest battles are still appended to battle
history.
User records now persist a separate draw count; legacy record formats remain
readable and default that count to zero.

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

The engine parses the submitted text before incrementing the turn. Text that
cannot be parsed as a whole number throws `InvalidAnswerException` and does not
consume the turn. A parsed integer that differs from the correct answer is a
valid attempt, so the turn is recorded and the opponent attacks.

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

## Checks to Run Before Presenting

From PowerShell at the repository root, compile the JDK 25 sources using the
commands in [README.md](README.md). Then launch the game and manually walk
through a correct answer, malformed answer, and incorrect answer. This
repository does not currently include automated tests. Use **PLAY AS GUEST**
without relying on existing saved account data.
