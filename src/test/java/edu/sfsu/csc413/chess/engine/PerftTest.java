package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The published perft counts for three positions, through Fen.load and Perft.count. */
class PerftTest {

    private static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";
    private static final String POSITION_3 =
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";

    private static Stream<Arguments> counts() {
        return Stream.of(
                Arguments.of(START, 1, 20L),
                Arguments.of(START, 2, 400L),
                Arguments.of(START, 3, 8902L),
                Arguments.of(START, 4, 197281L),
                Arguments.of(KIWIPETE, 1, 48L),
                Arguments.of(KIWIPETE, 2, 2039L),
                Arguments.of(KIWIPETE, 3, 97862L),
                Arguments.of(POSITION_3, 1, 14L),
                Arguments.of(POSITION_3, 2, 191L),
                Arguments.of(POSITION_3, 3, 2812L),
                Arguments.of(POSITION_3, 4, 43238L)
        );
    }

    @ParameterizedTest(name = "depth {1} = {2}")
    @MethodSource("counts")
    void matchesPublishedCounts(String fen, int depth, long expected) {
        Game game = Fen.load(fen);
        String placementBefore = game.board().toString();
        Color sideBefore = game.sideToMove();

        long actual = Perft.count(game, depth);

        assertEquals(expected, actual);
        assertEquals(placementBefore, game.board().toString(), "perft must leave the board unchanged");
        assertEquals(sideBefore, game.sideToMove(), "perft must leave the side to move unchanged");
        assertEquals(0, game.history().size(), "perft must leave no move history behind");
    }
}
