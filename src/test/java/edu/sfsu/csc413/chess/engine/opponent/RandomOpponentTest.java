package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The base-goal oracle from the M9 pitch: plays two {@link RandomOpponent}s
 * against each other and checks that every move played is legal.
 *
 * <p>Fixed seeds rather than true randomness, so a failure is reproducible --
 * the same seed always plays the same game.
 *
 * <p><strong>On termination:</strong> an earlier version of this test also
 * asserted that every game reached {@code CHECKMATE} or {@code STALEMATE}
 * within the ply budget. Running it for real showed that assumption was
 * wrong: 16 of these 20 seeds ran out the budget without ending, because
 * unsteered random play has no reason to drive toward mate, and there is no
 * draw detection (threefold repetition, fifty-move rule -- out of scope) to
 * end a game some other way. See DECISIONS.md #10. So this test only checks
 * the status when a game ends on its own; running out the budget is not a
 * failure.
 */
class RandomOpponentTest {

    // Not a target to hit -- just a safety valve so a seed that never
    // resolves can't hang the test suite.
    private static final int PLY_BUDGET = 1000;

    @ParameterizedTest(name = "seed {0}")
    @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                          11, 12, 13, 14, 15, 16, 17, 18, 19, 20})
    @DisplayName("every move a RandomOpponent plays is legal")
    void selfPlayStaysLegal(long seed) {
        Game game = new Game();
        RandomOpponent white = new RandomOpponent(new Random(seed));
        RandomOpponent black = new RandomOpponent(new Random(seed + 1));

        int plies = 0;
        while (!game.isGameOver() && plies < PLY_BUDGET) {
            RandomOpponent toMove = game.sideToMove() == Color.WHITE ? white : black;
            List<Move> legalBefore = game.legalMoves();

            Move chosen = toMove.chooseMove(game);
            assertTrue(legalBefore.contains(chosen),
                    "seed " + seed + ": chose a move that wasn't legal: " + chosen);

            game.play(chosen);
            plies++;
        }

        if (game.isGameOver()) {
            GameStatus status = game.status();
            assertTrue(status == GameStatus.CHECKMATE || status == GameStatus.STALEMATE,
                    "seed " + seed + ": ended in " + status + " instead of checkmate/stalemate");
        }
        // else: ran out the ply budget without resolving -- expected for
        // unsteered random play with no draw detection, not a failure.
    }
}
