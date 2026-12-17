package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for the stretch goal's checkpoint opponent: material-greedy, one ply. */
class GreedyOpponentTest {

    @ParameterizedTest(name = "seed {0}")
    @ValueSource(longs = {0, 1, 2, 3, 4})
    @DisplayName("takes the only capture on offer over any quiet move")
    void takesTheOnlyCapture(long seed) {
        // White queen e4 can capture a lone black pawn on d5; every other
        // legal move (queen elsewhere, the king) is quiet.
        Game game = new Game(
                BoardFactory.fromFen("4k3/8/8/3p4/4Q3/8/8/4K3"), Color.WHITE);

        Move chosen = new GreedyOpponent(new Random(seed)).chooseMove(game);

        assertEquals("e4d5", chosen.toString());
    }

    @ParameterizedTest(name = "seed {0}")
    @ValueSource(longs = {0, 1, 2, 3, 4})
    @DisplayName("promotes to a queen over a lesser piece when nothing else is in play")
    void promotesToQueen(long seed) {
        // A lone pawn one step from promoting, with the king's quiet moves
        // as the only competition. Queening swings material by +8 (9 - 1);
        // rook/bishop/knight swing by less, so queen must win every time.
        Game game = new Game(
                BoardFactory.fromFen("k7/4P3/8/8/8/8/8/4K3"), Color.WHITE);

        Move chosen = new GreedyOpponent(new Random(seed)).chooseMove(game);

        assertEquals("e7e8q", chosen.toString());
    }

    @Test
    @DisplayName("breaks ties among equally-good (quiet) moves at random, not by list order")
    void breaksTiesAtRandom() {
        // Only the kings are on the board, so every legal move is quiet and
        // every move ties at a material swing of zero.
        Game game = new Game(BoardFactory.fromFen("8/8/8/4k3/8/8/8/4K3"), Color.WHITE);

        Set<String> chosen = new HashSet<>();
        for (long seed = 0; seed < 20; seed++) {
            chosen.add(new GreedyOpponent(new Random(seed)).chooseMove(game).toString());
        }

        assertTrue(chosen.size() > 1,
                "20 seeds all picked the same tied move -- tie-breaking isn't random: " + chosen);
    }
}
