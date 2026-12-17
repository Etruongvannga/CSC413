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

    /** color's king, or null. */
    public Position kingPosition(Color color) {
        for (Position position : positionsOf(color)) {
            if (pieceAt(position).type() == PieceType.KING) {
                return position;
            }
        }
        return null;
    }

    // no checks — storage trusts Game
    public void apply(Move move) {
        Piece landing = move.isPromotion() ? promoted(move) : move.moved();
        place(move.from(), null);
        if (move.isEnPassant()) {
            place(move.capturedSquare(), null);
        }
        place(move.to(), landing);
        if (move.isCastle()) {
            place(move.rookFrom(), null);
            place(move.rookTo(), move.rook());
        }
    }

    // undoes apply
    public void undo(Move move) {
        place(move.from(), move.moved());
        if (move.isEnPassant()) {
            place(move.to(), null);
            place(move.capturedSquare(), move.captured());
        } else {
            place(move.to(), move.captured());
        }
        if (move.isCastle()) {
            place(move.rookTo(), null);
            place(move.rookFrom(), move.rook());
        }
    }

    // keeps model independent of factory
    private Piece promoted(Move move) {
        Color color = move.moved().color();
        return switch (move.promotesTo()) {
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
            default -> throw new IllegalStateException("Cannot promote to " + move.promotesTo());
        };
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
