package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The stretch goal's checkpoint opponent: among the legal moves, plays
 * whichever swings material the most in its own favor this move -- the
 * piece it captures, plus the gain from promoting a pawn, with no look
 * beyond this one ply. Ties (most moves swing material by zero) are broken
 * uniformly at random, the same way {@link RandomOpponent} picks among all
 * legal moves, so a quiet position doesn't turn into a deterministic
 * move-order artifact.
 *
 * <p>This is deliberately shallow: it never checks whether the square it
 * moves to is itself attacked, so it can walk a piece into a square where
 * the opponent immediately recaptures for nothing. Catching that needs a
 * look at the opponent's reply, which is exactly what the planned
 * minimax-based opponent adds on top of this -- per the pitch, greedy is
 * the fallback checkpoint, not the final answer.
 */
public class GreedyOpponent implements Opponent {

    private final Random random;

    /** Ties among equally-good moves are broken using a fresh {@link Random}. */
    public GreedyOpponent() {
        this(new Random());
    }

    /** Ties among equally-good moves are broken using the given {@link Random}. */
    public GreedyOpponent(Random random) {
        this.random = random;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> legal = game.legalMoves();

        int best = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();
        for (Move move : legal) {
            int swing = materialSwing(move);
            if (swing > best) {
                best = swing;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (swing == best) {
                bestMoves.add(move);
            }
        }

        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    // the piece captured, plus the gain from promoting -- not a recapture risk
    private static int materialSwing(Move move) {
        int swing = 0;
        if (move.isCapture()) {
            swing += value(move.captured().type());
        }
        if (move.isPromotion()) {
            swing += value(move.promotesTo()) - value(PieceType.PAWN);
        }
        return swing;
    }

    // standard values; the king is never actually captured
    private static int value(PieceType type) {
        return switch (type) {
            case PAWN -> 1;
            case KNIGHT, BISHOP -> 3;
            case ROOK -> 5;
            case QUEEN -> 9;
            case KING -> 0;
        };
    }
}
