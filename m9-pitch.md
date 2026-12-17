# M9 Pitch — Computer Opponent

## 1. Group

- Ethan Truong Nga (@Etruongvannga) — owns the Opponent interface and the search/evaluation implementations (random, greedy, minimax)

Submitting solo for now — raising the group requirement with the professor before the deadline.

## 2. The idea

A computer opponent that picks the best legal move available, avoiding bad trades when possible, that a person can play against by clicking around in the Swing window.

## 3. Why it's interesting

I want to use this project to get better at writing real code — building something like a chess engine, the way I have so far with M0 through M8, is how I actually improve as a programmer.

## 4. Base goal

A RandomOpponent that chooses uniformly at random among game.legalMoves(), playable against a human (or another RandomOpponent) through the console or Swing view, by giving GameController an Opponent for one or both sides instead of always asking BoardView for a human move.

## 5. Stretch goal

A MinimaxOpponent: fixed-depth minimax search (2-3 ply) over a material-count evaluation function (standard piece values, no positional heuristics for v1), falling back to a GreedyOpponent (one-ply lookahead, take the best immediate material swing) as the checkpoint if minimax doesn't land in time.

## 6. How you'll know it works

- Base: self-play N games between two RandomOpponents; assert every move played was present in game.legalMoves() at the moment it was chosen, and that each game reaches CHECKMATE or STALEMATE rather than running forever.
- Stretch: a parameterized test of hand-picked FENs with known mate-in-1 and mate-in-2 solutions (same style as GameTest's Fool's Mate); assert MinimaxOpponent.chooseMove returns the mating move. For greedy as the fallback checkpoint: a position with one clearly best capture, asserting greedy finds it.

## 7. What it breaks

The assumption challenged: that every move in a game comes from BoardView.nextAction / a human typing into the console. GameController currently only knows how to ask a view for a move -- it does not know how to ask an opponent. Classes expected to be touched:

- New: Opponent interface, RandomOpponent, GreedyOpponent, MinimaxOpponent (new package, e.g. edu.sfsu.csc413.chess.engine.opponent)
- Touched: GameController (to delegate to an Opponent for a side instead of calling view.nextAction, when one is configured) and Main (to wire up human-vs-computer or computer-vs-computer at startup)
- Untouched (by design): MoveGenerator, Game, Board, Move -- the opponent only ever calls game.legalMoves() and game.play(...), the same public surface a human player uses

## 8. Risk

Working solo means less double-checking: there's no one else reviewing the code or catching mistakes, and fewer people means fewer ideas and perspectives going into the design. If that becomes a real problem, I'll fall back to a smaller, more carefully tested scope (e.g. shipping greedy as the proven result) rather than a bigger feature with unreviewed edge cases.
