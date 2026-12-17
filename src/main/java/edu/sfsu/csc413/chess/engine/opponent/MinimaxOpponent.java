package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The stretch goal's main opponent: a fixed-depth negamax search over a pure
 * material-count evaluation. "Negamax" means there is one recursive method,
 * not a separate max-for-White/min-for-Black pair -- at every node the method
 * scores the position from the current side to move's own point of view, and
 * a parent combines a child's score by negating it, since "good for my
 * opponent" and "good for me" are opposites at every ply.
 *
 * <p>The search looks {@link #DEPTH} plies ahead, deep enough to see "my
 * move, their best reply, my best reply to that" -- a full move and a half --
 * where {@link GreedyOpponent}'s single ply cannot look past its own move at
 * all. Depth is fixed, not configurable, per the pitch.
 *
 * <p>This is deliberately still shallow by real engine standards: there is no
 * alpha-beta pruning (every leaf at the fixed depth is actually scored, not
 * skipped), no transposition table, and no positional evaluation beyond raw
 * material count. None of that was needed to find the forced mates this class
 * is tested against, and the pitch scoped evaluation to material only for v1.
 */
public class MinimaxOpponent implements Opponent {

    private static final int DEPTH = 3;

    // Any checkmate found in the tree scores as a loss this large for whoever
    // is to move there -- large enough that no material count could ever
    // compete with it, so mate is always preferred (or avoided) over any
    // material swing, however favorable.
    private static final int MATE_SCORE = 1_000_000;

    private final Random random;

    /** Ties among equally-good moves are broken using a fresh {@link Random}. */
    public MinimaxOpponent() {
        this(new Random());
    }

    /** Ties among equally-good moves are broken using the given {@link Random}. */
    public MinimaxOpponent(Random random) {
        this.random = random;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> legal = game.legalMoves();

        int best = Integer.MIN_VALUE;
        List<Move> bestMoves = new ArrayList<>();
        for (Move move : legal) {
            game.play(move);
            int score = -negamax(game, DEPTH - 1);
            game.undoLastMove();

            if (score > best) {
                best = score;
                bestMoves.clear();
                bestMoves.add(move);
            } else if (score == best) {
                bestMoves.add(move);
            }
        }

        return bestMoves.get(random.nextInt(bestMoves.size()));
    }

    // the best score the side to move in game's CURRENT position can force,
    // looking `depth` plies further ahead
    private static int negamax(Game game, int depth) {
        GameStatus status = game.status();
        if (status == GameStatus.CHECKMATE) {
            return -MATE_SCORE;
        }
        if (status == GameStatus.STALEMATE) {
            return 0;
        }
        if (depth == 0) {
            return materialScore(game.board(), game.sideToMove());
        }

        int best = Integer.MIN_VALUE;
        for (Move move : game.legalMoves()) {
            game.play(move);
            int score = -negamax(game, depth - 1);
            game.undoLastMove();
            if (score > best) {
                best = score;
            }
        }
        return best;
    }

    // toMove's total material minus the opponent's -- positive is good for toMove
    private static int materialScore(Board board, Color toMove) {
        int score = 0;
        for (Position position : board.positionsOf(toMove)) {
            score += value(board.pieceAt(position).type());
        }
        for (Position position : board.positionsOf(toMove.opposite())) {
            score -= value(board.pieceAt(position).type());
        }
        return score;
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
