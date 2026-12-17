# M9 Submission — Computer Opponent

## 1. Group

Ethan Truong Nga (alone). Group work is the default for M9, but the
professor confirmed solo submission is acceptable.

## 2. Tools

JDK 25 (Temurin/OpenJDK), Maven 3.9.9 via the Maven Wrapper (`./mvnw`),
JUnit 5 (Jupiter) with parameterized tests, Surefire as the test runner,
and Claude (Anthropic), used throughout M9 to help design the Opponent
seam, implement and test RandomOpponent, GreedyOpponent, and
MinimaxOpponent, debug the failing RandomOpponentTest termination
assumption, draft DECISIONS.md entries #9-12, and draft the
group-written parts (1-4) of this submission from the actual commands
run and tests written.

## 3. The gap

Before this milestone, every move in a game came from a person: either
typed into the console (`BoardView.nextAction`) or clicked in the
Swing view. `GameController` had no notion of a move that wasn't
entered by a human -- there was nowhere for a computer-generated move
to plug in.

I expected most of the work to be new code behind a single new seam.
That's roughly how it landed: one new constructor overload on
`GameController` (taking a `Map<Color, Opponent>`), one check added to
the top of `runLoop()`, and a two-line addition to `Main` to wire in a
`RandomOpponent` when asked. `MoveGenerator`, `Game`, `Board`, and
`Move` were untouched -- every opponent only ever calls
`game.legalMoves()` and `game.play(...)`/`game.undoLastMove()`, the
same API a human player's input already goes through.

The one assumption that turned out wrong: `RandomOpponentTest`'s
original oracle asserted that random self-play between two
`RandomOpponent`s would always reach checkmate or stalemate within a
generous ply budget. Running it showed otherwise -- see part 5.

## 4. Requests

1. Design the `Opponent` interface and the `GameController` seam that
   lets a side be played by an `Opponent` instead of asking the view
   for a move.
2. Implement `RandomOpponent` and `RandomOpponentTest` (self-play,
   legality oracle).
3. Debug `RandomOpponentTest`'s termination assumption once it failed
   on 16 of 20 seeded games.
4. Implement `GreedyOpponent` (material-swing scoring) and
   `GreedyOpponentTest`.
5. Implement `MinimaxOpponent` (fixed-depth negamax) and
   `MinimaxOpponentTest`, including independently verifying the
   mate-in-1 and mate-in-2 FENs used as oracles before writing them
   into the test.
6. Wire `Main` to support a `computer` argument.
7. Draft `DECISIONS.md` entries #9-12.
8. Review the finished opponent code, class by class, before deciding
   M9 was code-complete.
9. Draft `m9-submission.md` parts 1-4.

## 5. The first red

I expected that if two RandomOpponents played a full game, one side
would eventually win or the game would end in a draw. But random moves
don't push the game toward an ending, so it can just keep going
without ever reaching checkmate or stalemate. Raising the move limit
wouldn't have fixed this, because no matter how high I set it, the
game could still keep going past the new limit -- so raising it would
just be redundant. Instead of requiring the game to end, I changed the
test so that reaching checkmate or stalemate is now optional: if a
game runs out the move budget without ending, that's not a failure.

## 6. Proving the oracle before trusting it

Before I trusted the mate-in-1 and mate-in-2 FENs as test oracles, I set
them up on chess.com and played through the moves myself, by hand -- not
using an engine. For each one, I confirmed that my candidate move
actually led to checkmate, and I also checked the other legal moves to
confirm they didn't. That mattered because without it, the test would
just be comparing what my code says against what I guessed -- two
unverified answers that could happen to match even if both were wrong,
so a passing test wouldn't actually prove MinimaxOpponent finds real
mates.

## 7. Review

- GreedyOpponent gets trapped easily and loses pieces because it doesn't
  ask itself if there is any other piece watching the square it moves to.
- GreedyOpponent and MinimaxOpponent each have their own copy of the piece
  values instead of sharing one. That's worth fixing, because if someone
  changes one copy later and forgets the other, the two opponents end up
  not agreeing with each other on what a piece is worth.

## 8. Comparison

The alternative to negamax would have been two separate methods -- one
that maximizes the score for White and one that minimizes it for
Black. One advantage of that approach is that each method's name says
exactly what it's doing, so there's no sign-flipping to keep track of.
But I'd keep negamax: if I added a new value or changed how the search
worked later, two separate methods would mean repeating that change in
both places, which leaves more room for error and takes longer. The
sign-flipping itself didn't confuse me -- it felt normal once I got it
down.
