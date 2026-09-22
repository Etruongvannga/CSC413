package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

/** An 8x8 grid of squares, each holding a piece or nothing. */
public final class Board {

    private final Piece[][] squares = new Piece[Position.BOARD_SIZE][Position.BOARD_SIZE];

    public Board() {
    }

    public Piece pieceAt(Position position) {
        return squares[position.file()][position.rank()];
    }

    public boolean isEmpty(Position position) {
        return pieceAt(position) == null;
    }

    /** Replaces whatever is on this square; null clears it. */
    public void place(Position position, Piece piece) {
        squares[position.file()][position.rank()] = piece;
    }

    /** Every square holding a piece of the given color. */
    public List<Position> positionsOf(Color color) {
        List<Position> positions = new ArrayList<>();
        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            for (int rank = 0; rank < Position.BOARD_SIZE; rank++) {
                Piece piece = squares[file][rank];
                if (piece != null && piece.color() == color) {
                    positions.add(new Position(file, rank));
                }
            }
        }
        return positions;
    }

    /** The FEN placement field: rank 8 down to rank 1, digits for empty runs. */
    @Override
    public String toString() {
        StringBuilder fen = new StringBuilder();
        for (int rank = Position.BOARD_SIZE - 1; rank >= 0; rank--) {
            int emptyRun = 0;
            for (int file = 0; file < Position.BOARD_SIZE; file++) {
                Piece piece = squares[file][rank];
                if (piece == null) {
                    emptyRun++;
                    continue;
                }
                if (emptyRun > 0) {
                    fen.append(emptyRun);
                    emptyRun = 0;
                }
                fen.append(piece.symbol());
            }
            if (emptyRun > 0) {
                fen.append(emptyRun);
            }
            if (rank > 0) {
                fen.append('/');
            }
        }
        return fen.toString();
    }
}
