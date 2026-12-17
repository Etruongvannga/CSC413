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
