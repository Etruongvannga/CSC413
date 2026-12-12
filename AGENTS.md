# Instructions for an AI agent working in this repository

This file governs anything an AI agent or chat generates for M7 and later.

## Do
- Add new views as new classes under `src/main/java/edu/sfsu/csc413/chess/view/`.
- Implement the `BoardView` interface for each new view.
- Read the game only through the `Game` object passed to `render`/`nextAction`/`promotionChoice` — never reach into `engine` or `model` internals beyond what `Game` already exposes (`legalMoves()`, `status()`, `isGameOver()`, `sideToMove()`, `board()`).
- Send every player decision to `GameController` as a `PlayerAction` (`Move`, `Undo`, `ShowMoves`, `Quit`) — the same way `ConsoleView`/`EmojiView` do.
- Add one new branch to the view-selection logic in `Main.main` (the `args[0].equals(...)` chain), choosing the new view on a new command-line word.
- Run `./mvnw test` after every change and report the result before going further.

## Don't
- Don't change anything under `model/`, `engine/`, or `factory/`.
- Don't change `GameController.java`, `BoardView.java`, `PlayerAction.java`, `ConsoleView.java`, or `EmojiView.java`.
- Don't change `pom.xml`.
- Don't call `game.play(...)` or `game.undoLastMove()` directly from a view — only `GameController.handle` does that.
- Don't re-implement any chess rule (legality, check, checkmate, stalemate) in a view. Always ask `game.legalMoves()` / `game.status()` / `game.isGameOver()`.
- Don't call `controller.runLoop()` from an event-driven view's `start`. `start` builds the UI and returns immediately; `runLoop()` is only for views that block waiting for input, like `ConsoleView`.
  - This rule is about the game loop, not about ever blocking at all: a modal dialog that asks one question — e.g. a `JOptionPane` for a promotion choice — is the normal Swing approach and is fine.
- Don't add third-party dependencies; use only the JDK.
- Don't modify or delete any existing test.

## Check your work
- `./mvnw test` must stay at 83 or more green, with no existing test changed or deleted.
- `git diff --stat submit-m6 HEAD` should only show new files under `view/` (and new tests under `src/test/.../view/`), plus `Main.java`.
- Search the new view's source for `game.play` and `undoLastMove`: there should be no matches.
- Search the Swing view for `runLoop`: there should be no matches.

## Stop and ask
If it looks like a protected file (anything in `model/`, `engine/`, `factory/`, `pom.xml`, `GameController.java`, `BoardView.java`, `PlayerAction.java`, `ConsoleView.java`, `EmojiView.java`) needs to change to make something work, stop and explain why instead of changing it.
