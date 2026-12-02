package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    private static final PieceType[] PROMOTION_CHOICES = { PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT };

    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        int direction = color().pawnDirection();

        Position oneStep = from.offsetOrNull(0, direction);
        if (oneStep != null && board.isEmpty(oneStep)) {
            addAdvance(moves, from, oneStep, null);
            if (from.rank() == color().pawnStartRank()) {
                Position twoStep = from.offsetOrNull(0, 2 * direction);
                if (twoStep != null && board.isEmpty(twoStep)) {
                    addAdvance(moves, from, twoStep, null);
                }
            }
        }

        for (int fileOffset : new int[] { -1, 1 }) {
            Position captureSquare = from.offsetOrNull(fileOffset, direction);
            if (captureSquare == null) {
                continue;
            }
            Piece occupant = board.pieceAt(captureSquare);
            if (occupant != null && occupant.color() != color()) {
                addAdvance(moves, from, captureSquare, occupant);
            }
        }

        return moves;
    }

    // quiet, capture, or promote
    private void addAdvance(List<Move> moves, Position from, Position to, Piece captured) {
        if (to.rank() == color().promotionRank()) {
            for (PieceType choice : PROMOTION_CHOICES) {
                moves.add(Move.promotion(from, to, this, captured, choice));
            }
        } else if (captured == null) {
            moves.add(Move.quiet(from, to, this));
        } else {
            moves.add(Move.capture(from, to, this, captured));
        }
    }

    // attack squares differ from move squares
    @Override
    public boolean attacks(Board board, Position from, Position target) {
        int direction = color().pawnDirection();
        Position left = from.offsetOrNull(-1, direction);
        Position right = from.offsetOrNull(1, direction);
        return target.equals(left) || target.equals(right);
    }
}
