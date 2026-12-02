package edu.sfsu.csc413.chess.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Piece {

    private final Color color;
    private final PieceType type;

    protected Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color color() {
        return color;
    }

    public PieceType type() {
        return type;
    }

    public char symbol() {
        char letter = type.symbol();
        return color == Color.WHITE ? letter : Character.toLowerCase(letter);
    }

    @Override
    public String toString() {
        return String.valueOf(symbol());
    }

    public abstract List<Move> pseudoLegalMoves(Board board, Position from);

    // Default: can I reach it? Pawn overrides this since its attacks differ from its moves.
    public boolean attacks(Board board, Position from, Position target) {
        for (Move move : pseudoLegalMoves(board, from)) {
            if (move.to().equals(target)) {
                return true;
            }
        }
        return false;
    }

    // Knight, king: try each offset once.
    protected List<Move> steppingMoves(Board board, Position from, int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] offset : offsets) {
            Position to = from.offsetOrNull(offset[0], offset[1]);
            if (to == null) {
                continue;
            }
            Piece occupant = board.pieceAt(to);
            if (occupant == null) {
                moves.add(Move.quiet(from, to, this));
            } else if (occupant.color() != color) {
                moves.add(Move.capture(from, to, this, occupant));
            }
        }
        return moves;
    }

    // Rook, bishop, queen: slide until the edge, a friend, or one capture.
    protected List<Move> slidingMoves(Board board, Position from, int[][] directions) {
        List<Move> moves = new ArrayList<>();
        for (int[] direction : directions) {
            Position to = from;
            while ((to = to.offsetOrNull(direction[0], direction[1])) != null) {
                Piece occupant = board.pieceAt(to);
                if (occupant == null) {
                    moves.add(Move.quiet(from, to, this));
                    continue;
                }
                if (occupant.color() != color) {
                    moves.add(Move.capture(from, to, this, occupant));
                }
                break;
            }
        }
        return moves;
    }
}
