# Project File Map

This map describes the project files. Runtime saves in `data/` and compiled
output in `out/` are local and gitignored.

```text
Sumurai/
├── .gitignore
├── .vscode/                  # Optional VS Code launch, build, and editor settings
├── assets/
│   ├── fonts/YoruKaze-WpYa9.otf
│   ├── gifs/Ink-WashRoninInFallingLeaves.gif
│   └── images/               # Backgrounds, character sprites, and move frames
├── docs/
│   ├── Project Proposal.pdf
│   ├── map.md
│   └── project-blueprint.md
├── screenshots/
├── src/com/sumurai/
│   ├── Main.java
│   ├── engine/               # BattleEngine, ProblemGenerator
│   ├── gui/                  # Swing panels, navigation, and presentation
│   ├── leaderboard/          # Leaderboard categories, entries, and service
│   ├── model/                # Characters, moves, profiles, and game values
│   └── storage/              # Account and battle-history persistence
├── CLAUDE.md                 # Project architecture and maintenance rules
├── LESSONS.md                # Code study guide and defense Q&A
├── PRESENTATION.md           # Slide outline and live demo scenarios
├── README.md                 # Project, OOP, UML, and run instructions
└── SCRIPT.md                 # Presenter speaking script
```

The runtime uses only JDK APIs, including Swing and PBKDF2. There are no
third-party Java library dependencies. JDK 25 is the supported build version.
Runtime saves are created in the gitignored `data/` folder; compiled classes go
in the gitignored `out/` folder.
