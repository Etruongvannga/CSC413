package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

/**
 * Counts legal move sequences from a position, as a correctness check: the
 * count at each depth is compared against a published reference value.
 *
 * <p>Make/unmake: every move tried is undone before the next is tried, so
 * {@code game} is in exactly the state it started in once {@code count}
 * returns, at every depth, for every recursive call.
 */
public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {
        if (depth == 0) {
            return 1L;
        }
        long nodes = 0;
        for (Move move : game.legalMoves()) {
            game.play(move);
            nodes += count(game, depth - 1);
            game.undoLastMove();
        }
        return nodes;
    }
}
