package edu.sfsu.csc413.chess.model;

/** The six kinds of piece, each carrying the FEN letter it prints as. */
public enum PieceType {
    PAWN('P'),
    KNIGHT('N'),
    BISHOP('B'),
    ROOK('R'),
    QUEEN('Q'),
    KING('K');

    private final char symbol;

    PieceType(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    /** The inverse of {@link #symbol()}, accepting either case. */
    public static PieceType fromSymbol(char letter) {
        char upper = Character.toUpperCase(letter);
        for (PieceType type : values()) {
            if (type.symbol == upper) {
                return type;
            }
        }
        throw new IllegalArgumentException("No piece type for symbol: " + letter);
    }
}
