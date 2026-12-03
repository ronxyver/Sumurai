# Project File Map

This map describes the files currently tracked in the repository. Runtime
saves in `data/` and compiled output in `out/` are local and gitignored.

```text
Sumurai/
├── .github/
│   ├── dependabot.yml
│   ├── pull_request_template.md
│   └── workflows/ci.yml
├── .vscode/                  # Shared Java launch, build, and editor settings
├── assets/
│   ├── fonts/YoruKaze-WpYa9.otf
│   ├── gifs/Ink-WashRoninInFallingLeaves.gif
│   └── images/               # Backgrounds, character sprites, and move frames
├── docs/
│   ├── Project Proposal.pdf
│   ├── map.md
│   └── project-blueprint.md
├── screenshots/
├── scripts/
│   └── check-package-boundaries.ps1
├── src/com/sumurai/
│   ├── Main.java
│   ├── engine/               # BattleEngine, ProblemGenerator
│   ├── gui/                  # Swing panels, navigation, and presentation
│   ├── leaderboard/          # Leaderboard categories, entries, and service
│   ├── model/                # Characters, moves, profiles, and game values
│   └── storage/              # Account and battle-history persistence
├── tests/com/sumurai/
│   ├── Test.java
│   └── leaderboard/LeaderboardServiceTest.java
├── CLAUDE.md
├── CONTRIBUTING.md
└── README.md
```

The runtime uses only JDK APIs, including Swing and PBKDF2. There are no
third-party Java library dependencies. JDK 25 is the supported build version.
