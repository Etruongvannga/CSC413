# Decisions — M8

## 1. Castling rights

**Context.** The engine had no notion of castling at all: no way to know
whether a king or either rook had already moved, so no way to tell a legal
castle from an illegal one.

**Options.** (a) Store rights on `Board`, recomputed by scanning king/rook
positions every call. (b) Store rights on `Game`, as an explicit
`CastlingRights` record updated incrementally on each `play`/`undo`.

**Decision.** (b). `Board`'s own javadoc already says side-to-move and
castling rights belong to `Game`, not the board — `BoardFactory.fromFen`
only reads the placement field on purpose. `Game` now holds a
`CastlingRights` (in `model/CastlingRights.java`) and updates it in
`Game.afterMove`: a king move clears both of that color's rights; a rook
that moves from, or is captured on, its home corner (a1/h1/a8/h8) clears
just that one. A `Deque<CastlingRights>` is pushed before each move and
popped on `undoLastMove`, mirroring how `history` already works.

**How we'd know it's wrong.** Any Kiwipete perft count being off — that
position has castling rights on both sides and is reachable by both methods
of losing a right (king move and rook capture).

## 2. En passant availability

**Context.** The pawn's move generation never offered a diagonal capture
onto an empty square, so a double pawn push could never be answered with
en passant.

**Options.** (a) Scan the move history every time legal moves are needed,
looking for "did the last move played leave a pawn capturable en passant."
(b) Track a single `Position enPassantTarget` on `Game`, set after every
move and cleared (set to null) unless that move was a two-square pawn
advance.

**Decision.** (b), in `Game.enPassantTargetAfter`: a quiet two-square pawn
move sets the target to the square it skipped; everything else clears it.
`MoveGenerator.enPassantMoves` then looks for an enemy-colored... no, a
same-colored pawn beside that square and offers the capture. Kept as
`Game` state rather than `Board` state for the same reason as rights above.

**How we'd know it's wrong.** The start-position perft counts would stay
correct (no en passant is possible there in the first few plies), but
Kiwipete and Position 3 — which both reach en passant positions within the
tested depths — would be off specifically at the depths where an en
passant capture first becomes available.

## 3. Special moves and undo

**Context.** `Move` only ever described "a piece goes from here to there,
maybe capturing whatever was on `to`." Neither castling (two pieces move)
nor en passant (the captured piece isn't on `to`) fit that shape, and
`Board.undo` had no way to reverse either.

**Options.** (a) Add a `MoveKind` enum field and branch on it everywhere
a `Move` is consumed. (b) Keep `Move` a plain data record but add the
specific fields each special case needs (`capturedSquare` for en passant;
`rookFrom`/`rookTo`/`rook` for castling), defaulting to null/to-square for
ordinary moves, with `isCastle()`/`isEnPassant()` as convenience checks.

**Decision.** (b). `Board.apply`/`Board.undo` branch on those convenience
methods: `apply` additionally clears `capturedSquare` (en passant) or moves
the rook (castle); `undo` reverses the same two cases. Because a `Move`
always carries the actual captured `Piece`/`rook` object it displaced,
`undo` restores the exact prior board with no extra lookups — the same
pattern the existing quiet/capture moves already used.

**How we'd know it's wrong.** `legalMovesLeaveTheBoardAsFound`-style checks
in `PerftTest` assert the board, side to move, and history are identical
before and after `Perft.count` — any bug in `apply`/`undo` for a special
move would surface there immediately, and it would also surface as a wrong
perft count because `MoveGenerator.legalMoves` runs `apply`/`undo` to test
whether a candidate leaves its own king in check.

## 9. The Opponent seam (M9 -- Ethan Truong Van Nga)

**Context.** Every move in M0-M8 came from a human, typed into the console
(`BoardView.nextAction`) or clicked in the Swing view. `GameController` had no
notion of a move that wasn't entered by a person, so a computer opponent had
nowhere to plug in.

**Options.** (a) Give `Game` itself an "auto-play" mode that calls a strategy
object directly. (b) Add a new `Opponent` interface (`Move chooseMove(Game
game)`) and let `GameController` ask it for a move instead of asking the view,
for whichever side(s) are configured as computer-controlled -- the same shape
as M7's `BoardView` seam.

**Decision.** (b). `GameController` gained one new constructor taking a
`Map<Color, Opponent>`; the no-opponent constructor delegates to it with an
empty map, so every pre-M9 caller, including all 94 existing tests, is
unaffected. `runLoop()` checks the map for the side to move: if an `Opponent`
is configured, its `chooseMove(game)` result is turned into a
`PlayerAction.Move` and handed to the existing `handle(...)`, so the
redraw/game-over logic written for human moves is reused rather than
duplicated. `RandomOpponent` is the first implementation: it picks uniformly
among `game.legalMoves()`.

**How we'd know it's wrong.** `RandomOpponentTest` plays `RandomOpponent`
against itself over twenty fixed seeds and asserts, at every ply, that the
move chosen was present in `game.legalMoves()` at that moment, and that each
game reaches `CHECKMATE` or `STALEMATE` within 1000 plies rather than running
forever. A bug letting an opponent pick an illegal move, or a game that never
terminated, would fail there immediately. The existing `GameControllerTest`
suite passing unmodified is itself evidence the new constructor didn't change
behavior for the human-only path.

## 10. RandomOpponentTest's termination assertion (M9 -- Ethan Truong Van Nga)

**Context.** The base-goal oracle originally asserted that random self-play
between two `RandomOpponent`s always reaches `CHECKMATE` or `STALEMATE`
within 1000 plies. Running it for real showed that assumption was wrong: 16
of the 20 seeded games hit the 1000-ply cap without ending. Pure random play
has no reason to drive toward mate, and with no draw detection (no threefold
repetition, no fifty-move rule -- out of scope, see the pitch) a random game
can shuffle for a long time before anything decisive happens. 1000 plies was
nowhere near as "generous" as first assumed.

**Options.** (a) Raise the ply cap until all twenty seeds happen to
terminate -- but there's no principled number to pick, and a higher cap just
buys a slower, still-arbitrary test. (b) Keep asserting every move played is
legal for up to the ply budget (the actual safety property worth proving),
but only check the end status when the game actually ends on its own,
rather than requiring it to.

**Decision.** (b). `selfPlayStaysLegal` (renamed from
`selfPlayStaysLegalAndTerminates`, since it no longer claims to) still
asserts legality at every ply up to the budget -- that part was never the
problem; all 20 seeds passed it on the first run. The `GameStatus`
assertion now only runs when `game.isGameOver()` is true when the loop
exits, so a seed that runs out the budget without resolving is not a
failure; it is what unsteered random play actually looks like.

**How we'd know it's wrong.** If `RandomOpponent.chooseMove` ever returned
an illegal move, the per-ply assertion still catches it regardless of how
(or whether) the game ends. If a game does resolve, but to some status
other than `CHECKMATE`/`STALEMATE` (which shouldn't be reachable given
`Game`'s own API), that assertion
still fires too.

## 11. GreedyOpponent's material-swing scoring (M9 -- Ethan Truong Van Nga)

**Context.** The pitch's stretch-goal checkpoint is "a GreedyOpponent (one-ply
lookahead, best immediate material swing)," used as a fallback if
MinimaxOpponent doesn't land in time. "Material swing" needed a precise
definition before it could be code: what counts, and how ties are broken.

**Options.** (a) Score a move only by the piece it captures (0 for a quiet
move), using standard values (P=1, N=B=3, R=5, Q=9), and break ties by
picking whichever move comes first from `game.legalMoves()`. (b) Same
capture scoring, but also credit a promotion by the value gained (promoted
piece minus the pawn it replaces), and break ties uniformly at random via
an injected `Random` -- the same seam `RandomOpponent` already uses for
testability -- rather than by list order.

**Decision.** (b). Ignoring promotion value would make greedy indifferent
between queening and underpromoting to a knight, which doesn't match what
"best immediate material swing" is supposed to mean -- promoting is itself
a swing in material, not a capture, but it is one this move produces.
Breaking ties by `legalMoves()` order would make greedy's quiet-move
choice a deterministic artifact of move-generation order rather than a
real decision; since most positions have many zero-swing (quiet) moves,
that would make greedy's behavior look far more "designed" than it is.
`GreedyOpponent` is deliberately shallow otherwise: it does not check
whether its destination square is defended, so it can walk a piece into a
square where the opponent recaptures for nothing next move. Catching that
needs a look at the opponent's reply, which is exactly what the planned
minimax-based opponent adds on top of this -- greedy is the checkpoint, not
the final answer.

**How we'd know it's wrong.** `GreedyOpponentTest` covers three ways the
scoring could be wrong: a position with exactly one legal capture (and
otherwise only quiet moves) asserts greedy takes it, across several seeds,
which would fail if captures weren't being scored above quiet moves at
all; a position where the only interesting choice is which piece to
promote to asserts greedy always queens, which would fail if promotion
gain weren't part of the swing, or were computed with the wrong sign; and
a king-only endgame where every legal move ties at a swing of zero asserts
that twenty different seeds don't all pick the same move, which would fail
if tie-breaking silently fell back to list order instead of `Random`.

## 12. Depth, fallback semantics, and mate oracles for MinimaxOpponent (M9 -- Ethan Truong Van Nga)

**Context.** The pitch's stretch goal left two things underspecified before
code could be written: what "falling back to GreedyOpponent ... if minimax
doesn't land in time" meant, and what depth to fix the search at.

**Options.** On the fallback: (a) MinimaxOpponent times its own search
internally and calls GreedyOpponent.chooseMove(game) if it runs long, making
GreedyOpponent an internal runtime fallback; (b) GreedyOpponent is the
project-schedule fallback -- a complete, graded checkpoint already committed
on its own, usable as the submission as-is if MinimaxOpponent isn't finished
in time -- with no relationship between the two classes at compile time or
run time. On depth: (a) 2 ply, cheap, but MinimaxOpponent would only ever see
its own reply to its own candidate move, never the opponent's actual best
response to it; (b) 3 ply, deep enough to compare "my move, their best
reply, my best reply to that" the way GreedyOpponent's single ply cannot, at
a node count (~35^3 = 43,000 for a branching factor around 35) in the same
ballpark as the depth-4 perft searches already timed at ~7.5s in PerftTest.

**Decision.** Confirmed with the project owner: fallback is (b) --
GreedyOpponent stands alone; MinimaxOpponent has no dependency on it.
Depth is (b), 3 ply, fixed rather than configurable, per the pitch's
"fixed-depth minimax search (2-3 ply)." MinimaxOpponent is a negamax search:
one recursive method that always scores a position from the current side to
move's own point of view and negates a child's return value, rather than
separate min and max branches for White and Black. The evaluation at the
search horizon is pure material count (mover's total piece value minus the
opponent's, using the same standard values as GreedyOpponent -- not shared
as a method between the two classes, since GreedyOpponent is done and not
touched again). A checkmate found anywhere in the tree scores as a flat,
enormous loss for whoever is to move there, dwarfing any possible material
swing; stalemate scores 0. No bonus for a faster mate was added -- at a
fixed 3-ply depth there's no meaningful difference between "mate now" and
"mate in the position I can see 3 ply out," so the extra complexity wasn't
worth it for v1.

**How we'd know it's wrong.** `MinimaxOpponentTest` checks two
independently-verified forced positions: a mate-in-1
(`6k1/5ppp/8/8/8/8/8/R3K3`, Black boxed in by its own pawns, where
exhaustively checking every legal White move for immediate checkmate leaves
exactly one, Ra1-a8) and a mate-in-2 (`2Q5/7k/8/6K1/8/8/8/8`, White Qc8/Kg5
vs. Black Kh7, where exhaustively checking every White first move against
every Black reply leaves exactly one forced line: the quiet Kf6, Black's
only legal reply Kh6, then Qh8#) -- both checked independently with a
separate chess rules implementation before being written into the test,
rather than hand-derived and hoped correct. A wrong sign on the checkmate
score, a wrong material table, or an off-by-one in the depth countdown
would all plausibly make chooseMove miss one or both.
