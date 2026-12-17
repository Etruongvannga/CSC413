package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for the stretch goal's main opponent: fixed-depth negamax search. */
class MinimaxOpponentTest {

    @Test
    @DisplayName("finds the only mate-in-1 on the board")
    void findsMateInOne() {
        // Black king boxed in by its own pawns on f7/g7/h7; Ra1-a8 is the
        // only legal White move that is checkmate. Verified independently
        // (every legal White move checked for immediate checkmate) before
        // being written here.
        Game game = new Game(
                BoardFactory.fromFen("6k1/5ppp/8/8/8/8/8/R3K3"), Color.WHITE);

        Move chosen = new MinimaxOpponent(new Random(0)).chooseMove(game);

        assertEquals("a1a8", chosen.toString());
    }

    @Test
    @DisplayName("finds the forced mate-in-2 when the only win is a quiet move")
    void findsMateInTwo() {
        // White Qc8, Kg5; Black Kh7. Kf6 isn't even a check -- it's a quiet
        // move -- but it leaves Black with exactly one legal reply (Kh6),
        // after which Qh8 is mate. Verified independently (every White first
        // move checked against every Black reply for a forced mate) before
        // being written here: Kf6 is the only first move that forces it
        // regardless of what Black plays.
        Game game = new Game(
                BoardFactory.fromFen("2Q5/7k/8/6K1/8/8/8/8"), Color.WHITE);

        Move chosen = new MinimaxOpponent(new Random(0)).chooseMove(game);

        assertEquals("g5f6", chosen.toString());
    }

    @Test
    @DisplayName("always returns a legal move, even from the opening position")
    void choosesALegalMoveFromTheOpening() {
        Game game = new Game();

        Move chosen = new MinimaxOpponent(new Random(0)).chooseMove(game);

        assertTrue(game.legalMoves().contains(chosen),
                "chose a move that wasn't legal: " + chosen);
    }
}
