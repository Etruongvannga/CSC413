# M8 Submission — Special Moves, Proved by Perft

## 1. Group

Ethan Truong (alone)

## 2. Tools

JDK 25 (Temurin/OpenJDK), Maven 3.9.9 via the Maven Wrapper (`./mvnw`),
JUnit 5 (Jupiter) with parameterized tests, Surefire as the test runner,
and Claude (Anthropic) to check the code as it was written.

## 3. The gap

Before changing anything, `Game` had no way to remember whether the king
or relevant rook had moved (castling rights) or whether the last move
was a two-square pawn push (en passant) -- both are history, not board
state, so they couldn't live on `Board`.

I expected the change to touch `Game` (new state, updated on
`play`/`undoLastMove`), `MoveGenerator` (castling/en passant generation
using that state), and `Fen`/`Perft`. What I didn't expect: `Move`
couldn't stay a generic "from, to, maybe captured" shape, since
`Board.apply`/`undo` actually moves pieces, and a castle moves two
pieces while en passant removes a piece off the destination square. So
`Move` needed `isCastle()`/`isEnPassant()` and extra fields, and `Board`
needed to branch on them -- the part of the diff I hadn't planned for.

## 4. Requests

1. Scaffold `Fen.load` and `Perft.count` with the required signatures
   and a make/unmake perft.
2. Write `PerftTest`, parameterized, with all eleven published counts.
3. Add castling rights tracking and castling move generation.
4. Add en passant target tracking and en passant move generation.
5. Extend `Move` and `Board.apply`/`undo` for castling and en passant.
6. Debug the `NullPointerException` that broke 25 tests.
7. Help introduce, then find, a deliberate castling bug for the write-up.
8. Verify castling and en passant work in `ConsoleView`.
9. Draft `DECISIONS.md` entries.
10. Draft `m8-submission.md` section by section.

## 5. The first red

`PerftTest`'s first run didn't even compile (missing `Color` import).
After fixing that, 25 of 94 tests threw `NullPointerException` in
`ArrayDeque.push` -- `Game` stored the en passant target in an
`ArrayDeque<Position>`, which rejects the `null` used for "no target."
Switching that field to `LinkedList` (still typed `Deque<Position>`)
fixed it, and the full suite passed clean on the first numeric run,
Kiwipete's 2039/97862 included. So the real early bug was structural,
not a wrong move count -- which is why section 6 below uses a
deliberately introduced bug instead of an organic one.

## 6. A bug perft found

To actually exercise "no castling through check," I removed the
`!isAttacked(...)` guards in `MoveGenerator.castlingMoves`. Kiwipete's
depth 2 and 3 immediately went wrong (2043/98196 vs. 2039/97862); the
start position and Position 3 were unaffected, since neither exposes a
king that early. Dividing at depth 1 by checking `isAttacked` on
f8/g8/d8/c8 after each White move isolated it to the e5 knight landing
on f7, c6, g6, or d7 -- each newly attacks a pass-through square (d8 or
f8) that the generic post-move check never covers. (`e2a6` also attacks
c8, but c8 is the landing square, already caught generically -- hence
+4, not +5.) Restoring the guards fixed both counts.

I also confirmed castling (`e1g1`: king to g1, rook to f1) and en
passant (`e5d6` capturing a pawn that had just played `d7d5`) work
correctly in `ConsoleView`.

**Timing:** all eleven cases, including both depth-4 searches (197281
and 43238 nodes), ran in 7.740s of a 9.032s total build.

## 7. Review

- `castlingMoves` checks the pass-through squares but not the landing
  square (that's `legalMoves`'s job) -- worth a comment so no one later
  "fixes" it with a redundant check.
- `Game`'s undo-history fields mix `ArrayDeque` and `LinkedList` on
  purpose (the null en passant target) -- the comment explaining why is
  load-bearing.
- `PerftTest` doesn't separately assert `castlingRights`/
  `enPassantTarget` are restored -- implied by push/pop symmetry, but an
  explicit check would localize a future regression faster.
- `Fen.load` silently ignores the halfmove/fullmove fields -- correct,
  but deserves a one-line comment saying so.

## 8. Comparison

The alternative to `CastlingRights` on `Game` is a `hasMoved` flag on
each `King`/`Rook`; the alternative to `Game.enPassantTarget` is
deriving it from the last history entry on demand.

I'd keep what I built. A piece-level flag ties game history to an
object that gets placed, copied, or promoted away, and `undo` would have
to remember to unset it too. Deriving en passant on demand recomputes
the same check every call, where a field is O(1) and already lives next
to `castlingRights` in the same push/pop lifecycle -- and keeps
`MoveGenerator`'s signature self-contained instead of needing the full
history.
