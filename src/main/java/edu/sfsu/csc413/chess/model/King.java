package edu.sfsu.csc413.chess.model;

import java.util.List;

public class King extends Piece {

    private static final int[][] OFFSETS = { { 0, 1 }, { 1, 1 }, { 1, 0 }, { 1, -1 }, { 0, -1 }, { -1, -1 }, { -1, 0 }, { -1, 1 } };

    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        return steppingMoves(board, from, OFFSETS);
    }
}
