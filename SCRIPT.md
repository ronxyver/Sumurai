# Sumurai Speaker Script

**Target length:** About 5 minutes. Follow the slide order in
[PRESENTATION.md](PRESENTATION.md).

## Introduction — Slide 1

[ACTION / SCREEN CUE: Show Slide 1, then the Sumurai login screen.]

“Hello, our project is Sumurai, a Java Swing math-combat game. We wanted to
make arithmetic practice more interactive. A player solves a math problem to
use a move, and victories help them progress through a 100-stage Journey.
All game screens share one borderless window, and the timed prompt and message
dialogs are borderless too. The Home screen's Exit action or Alt+F4 closes the
app.
The system soundtrack starts automatically and loops. Entering battle switches
to the battle soundtrack, which continues through the result screen; returning
Home switches back to the system soundtrack.
All five fighters use generated 16-frame sprite-sheet animations, enlarged to
240 pixels with nearest-neighbor scaling so the pixel art remains crisp. Their
frames are cached for reuse, and the fighters stand close enough to overlap a
little in the battle arena.
Students can play as a guest, so a saved account is not needed to try the game.
Winning requires reducing the opponent's HP to zero. If the timer expires or
the player forfeits, the result is a defeat regardless of remaining HP.”

## OOP Implementation — Slides 2–5

### Encapsulation — Slide 2

[ACTION / SCREEN CUE: Switch to Slide 2. Open
`src/com/sumurai/model/GameCharacter.java` and point to the private fields and
`takeDamage` method.]

“Encapsulation keeps important state inside the class that owns it. Character
health and shield points are private, and callers change them through methods
that validate damage and healing. `UserProfile` similarly guards progression,
while `UserRepository` hides account-file and password-hashing details.”

### Inheritance — Slide 3

[ACTION / SCREEN CUE: Switch to Slide 3. Point to `Apprentice.java`, then
`Opponent.java` and `GameCharacter.java`.]

“Inheritance lets related classes reuse common behavior. Both the player and
opponents are game characters. The Apprentice, Ronin, Shogun, and Emperor
inherit opponent behavior and provide their own stats. The Emperor appears in
the final 20 Journey stages. The move classes also share their name and power
validation through the abstract `Move` class.”

### Abstraction — Slide 4

[ACTION / SCREEN CUE: Switch to Slide 4. Point to
`ProblemGenerator.generateForLevel`, `BattleEngine.requestNewProblem`, and
`BattleEngine.submitAnswer`.]

“The UI does not need to know how questions are generated or how a turn is
resolved. `ProblemGenerator` creates eight kinds of questions, including
fraction conversions. `MathProblem` checks the answer format, and
`BattleEngine` owns the combat rules. Multiplication answers are capped at 99,
and invalid input does not consume a turn. Every move click generates a fresh
prompt; an unanswered prompt is replaced without using a turn. Prompts stay
compact, such as a comparison with a blank between 13 and 9 or a conversion
prompt asking to convert 1.5 to a fraction.”

### Polymorphism — Slide 5

[ACTION / SCREEN CUE: Switch to Slide 5. Show the move list and the text labels
in the battle menu; point to `BattlePanel.createActionArea`.]

“The engine supplies different move objects using the common `Move` type. The
battle panel gets each button label from that move’s name, so it displays
Basic Attack, Special Attack, Shield, Heal, Buff, and Debuff. The engine
dispatches by the concrete move type; in this version that is done with
`instanceof`, rather than overridden execute methods. The engine also enforces
cooldowns after a well-formed answer is evaluated, whether it is right or
wrong: Special Attack waits 2 seconds, Heal and Shield wait 15 seconds, and
Buff and Debuff wait at least 5 seconds.
Basic Attack has no cooldown. A successful Buff or Debuff stays disabled until
its effect charges are used and that minimum cooldown has passed.”

## Libraries — Slide 6

[ACTION / SCREEN CUE: Switch to Slide 6.]

“We use JDK 25, including Swing for the interface, `java.math` for exact
fraction and decimal conversions, Java file APIs for local saves, and the
built-in cryptography APIs for PBKDF2 password hashing. Java Sound plays the
music; bundled MP3SPI, JLayer, and Tritonus libraries decode the MP3 tracks.
The project can still be compiled with `javac` and run with `java`; Maven and
Gradle are not required.”

## Live Demo — Slide 7

[ACTION / SCREEN CUE: Switch to Slide 7. Show the guest option.]

“No pre-loaded account is needed. I’ll enter as a guest so we don’t rely on or
show any local account data.”

“For full-stage testing, Sumurai can seed a local admin profile from a password
provided in the startup environment. It unlocks all 100 Journey stages, while
the repository stores only a salted PBKDF2 hash.”

[ACTION / SCREEN CUE: From the Home screen, select **History**.]

“History now appears as a dedicated screen. It is loaded in a background worker,
then shown in a table with each battle's outcome, turn count, and completion
timestamp. The Home button returns to the Journey.”

### Happy Case

[ACTION / SCREEN CUE: Click **PLAY AS GUEST**, start Journey stage 1, and choose
**Special Attack**. Solve each displayed question and submit the correct
answer. Point out the player move and Apprentice hurt animations.]

“A correct answer lets the selected move land. The battle arena plays the
selected player move and the Apprentice's hurt sequence. Full character sheets
return to idle after their 16-frame action. Four 22-point Special Attacks are
enough to defeat the 70-HP Apprentice. Shield, Heal, Buff, and Debuff also play
their dedicated animations while the opponent's idle loop continues. Correct
support moves help the player, except Debuff which weakens the opponent. An
incorrect answer applies no move effect and triggers no immediate
counterattack. The opponent independently chooses from the player's six moves
after a 3-second opening delay; its interval scales from 10 seconds at stage 1
to 5 seconds at stage 100. On defeat, the result screen offers only Retry
Level and Home; retrying resets the opponent's health, Shield, and timed
effects. The Buff and Debuff chips show remaining attacks, not seconds. The
Home screen has an Exit button, while the profile Dashboard keeps only Home.
Guest battle history starts empty and lasts only for the current guest session.
The battle's Menu control is labeled Home. The
fighters overlap to make the encounter feel closer. The result screen records
the victory, awards experience, and unlocks the next Journey stage. The arena's
timers stop when the result appears, so hidden battle screens don't keep
animating. Emperor battles appear in the final 20 Journey stages. Clicking a
move again before answering replaces the question but does not take a turn.”

[ACTION / SCREEN CUE: Return to the Journey and demonstrate scrolling by
dragging from a stage label as well as a node.]

“The Journey brings the latest unlocked stage into view. The path can be
navigated with the mouse wheel or by dragging either a stage node or its label.”

### Edge Case

[ACTION / SCREEN CUE: Start or replay a battle, choose **Basic Attack**, and
enter an answer that does not match the displayed format.]

“This input does not match the question's answer format. The battle log gives
the expected format, and the engine rejects it without consuming a turn.”

### Timed Opponent Move

[ACTION / SCREEN CUE: Start stage 1, submit a valid but incorrect answer, then
wait for the opponent's first move.]

“The incorrect answer does not apply the selected move. The opponent acts
independently after the 3-second opening delay, then repeats every 10 seconds
at this stage. At stage 100, that interval shortens to 5 seconds. Every battle
has a 60-second timer; reaching zero or forfeiting is a defeat, regardless of
remaining HP. The battle's Home button returns to the Journey, and the result
screen offers both Retry Level and Home after a defeat.”

### Closing

[ACTION / SCREEN CUE: Show the result screen, then return to Slide 7.]

“That concludes our demo. Sumurai combines arithmetic practice with object-
The GUI uses a centralized theme for consistent parchment, crimson, gold,
navy, and ink styling across custom panels and standard Swing controls.
Thank you.”
