# Contributing to Sumurai

Thanks for helping improve Sumurai. Keep changes focused, preserve the public
contracts in [CLAUDE.md](CLAUDE.md) and
[docs/project-blueprint.md](docs/project-blueprint.md), and coordinate before
changing shared APIs.

## Getting started

1. Install JDK 25 and verify `java -version` and `javac -version`.
2. Clone the repository, or fork it if you do not have write access:
   `https://github.com/ronxyver/Sumurai`
3. Open the repository root in VS Code or your preferred Java editor. The game
   has no third-party Java dependencies.

## Make a change

1. Create a focused branch from `master`, for example `feature/new-move`,
   `fix/login-validation`, or `docs/setup`.
2. Follow the file ownership and package boundaries in
   [docs/project-blueprint.md](docs/project-blueprint.md). Coordinate API
   changes with the other owners before implementation.
3. Run both test suites and the package-boundary check. The VS Code task
   **Sumurai: test** runs all checks. From PowerShell, run
   `powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts\check-package-boundaries.ps1`
   for the package-boundary check. The CI workflow runs all checks on Windows
   and Linux.
4. Review `git diff` and ensure `data/`, `out/`, credentials, and generated
   files are not included.
5. Push your branch and open a pull request against `master`. If you do not
   have repository write access, push to your fork and open the PR from there.

Keep pull requests small, describe the behavior changed, and include relevant
test results. Do not commit runtime saves or add third-party dependencies
without team agreement.
