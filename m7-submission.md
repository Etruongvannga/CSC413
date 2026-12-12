# M7 Submission

## 1. Group
Alone.

## 2. Tools
A chat with Claude (Anthropic) — not an autonomous in-repo coding agent. I ran every
command myself in the terminal and typed or pasted every file change in by hand;
Claude proposed code and instructions in the chat window alongside it.
Model: Claude Sonnet 5.

## 3. Other view
`bordered` — starts `BorderedView` from the command line
(`src/main/java/edu/sfsu/csc413/chess/Main.java:19-20`).

## 4. Runs
*(Reconstructed from what changed between runs — I didn't save the exact wording I
typed, so these are my best recollection. Edit the quoted text if you remember it
differently.)*

- **Branch `m7-run-1`** — baseline Swing view. Request given (reconstructed):
  "Build a Swing `BoardView` for this chess game: an 8x8 clickable board, click a
  piece then click the destination square to move it, show whose turn it is and the
  game status, and an Undo button. Don't touch the model or engine, and don't
  reimplement any chess rules — use `Game`'s existing methods." First run, so
  nothing to change from a previous one.
- **Branch `m7-run-2`** — Request given (reconstructed): "On top of that Swing view,
  show a dialog when a pawn promotes so the player can choose queen, rook, bishop,
  or knight instead of always defaulting to queen." Changed from Run 1: added the
  promotion dialog (`promotionChoice`, now `SwingView.java:166-184`).
- **Branch `m7-run-3`** — Request given (reconstructed): "On top of that Swing view,
  when a piece is clicked, highlight every square it can legally move to, using
  `Game`'s `legalMoves()`, before the player clicks the destination." Changed from
  Run 1: added click-to-highlight legal destinations (`select()`, now
  `SwingView.java:113-123`).

## 5. AGENTS.md
Changed the rule in the "Do" list that originally pointed at a `chooseView` method
(from the session-17 template) to instead say: "Add one new branch to the
view-selection logic in `Main.main` (the `args[0].equals(...)` chain)"
(`AGENTS.md:10`). This project's `Main` never had a `chooseView` method — view
selection is a ternary chain in `main` itself — so the original wording would have
sent an agent looking for a method that doesn't exist in this repo.

## 6. Review
- **`SwingView.java:113-123` (`select()`).** Highlights every square the clicked
  piece can legally reach by iterating `game.legalMoves()` and keeping the moves
  whose `from()` matches. Checked by clicking pawns, knights, and bishops in the
  running window and confirming only true legal squares lit up, including a pinned
  piece showing no destinations past defending the king. Kept — it asks `Game` for
  legality rather than working it out itself.
- **`SwingView.java:166-184` (`promotionChoice()`).** Shows a modal `JOptionPane`
  with Queen/Rook/Bishop/Knight and returns the matching `PieceType`, defaulting to
  `QUEEN` if the dialog is closed without a choice. Checked by promoting a pawn and
  picking each of the four options in turn, confirming the right piece appeared
  each time. Kept — matches the handout's "a promotion doesn't crash" requirement
  and the default-queen fallback.
- **`SwingView.java:159-163` (`close()`).** Originally called `frame.dispose()`;
  changed to a no-op. See section 9 for the bug this fixed.

## 7. Comparison
Comparing the Run 2 and Run 3 Swing variants (both built on the Run 1 baseline):

- **Selected-square state** lives in the `selected` field
  (`SwingView.java:47`, plus `highlightedDestinations` at line 48) in both variants —
  this didn't change between runs.
- **Legal moves:** both ultimately rely on `game.legalMoves()`. Run 3 calls it
  immediately when a piece is clicked, in `select()` (`SwingView.java:113-123`), to
  highlight destinations in advance; Run 2 didn't highlight anything — illegal
  destinations were only caught after the fact when `GameController.handle` rejected
  the move.
- **Promotion:** Run 1/Run 3's baseline just took the `BoardView` default
  (`PieceType.QUEEN`, never overridden); Run 2 overrode `promotionChoice()` with the
  `JOptionPane` dialog (`SwingView.java:166-184`).
- **Easier to change:** the promotion dialog is easier — it's one self-contained
  method override with no shared mutable state. The highlighting feature touches
  three things at once (`selected`, `highlightedDestinations`, and `clearHighlights()`
  at `SwingView.java:125-133`), so a change there has more to keep in sync. Run 3's
  highlighting was kept as the base, with Run 2's promotion dialog applied on top.

## 8. Applied
Took the promotion dialog from the `m7-run-2` variant and applied it on top of the
kept `m7-run-3` highlighting view. It's `promotionChoice()` at
`SwingView.java:166-184`, and noted in the class's own javadoc at
`SwingView.java:29-31`.

## 9. Debugger evidence
Found by running and watching, not by attaching a debugger. Symptom: after
checkmate, the Swing window closed itself immediately, so the final position and
the checkmate message were never visible. Evidence: playing a full game to
checkmate and watching the window disappear the instant the game ended. Cause:
`close()` called `frame.dispose()`, and `GameController` calls `view.close()` once
the game reaches a terminal state — before the player has a chance to look at the
board. Fix: changed `close()` to a no-op (`SwingView.java:159-163`) so the window
stays open until the player closes it themselves.

## 10. By hand
Commit `86a9383`, "M7 by hand: flip the board to draw from Black's side." Had to
read `buildBoard()`'s two nested `for` loops (`SwingView.java:56-72`) and how
`Position(file, rank)` maps to `squares[file][rank]` to work out which loop
controls which axis, so I could flip the iteration order without changing how
`Position` or the model work.
