package edu.sfsu.csc413.chess.model;

// captured/promotesTo/capturedSquare/rookFrom/rookTo/rook are null when they don't apply.
public record Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo,
                    Position capturedSquare, Position rookFrom, Position rookTo, Piece rook) {

    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null, null, null, null, null);
    }

    public static Move capture(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null, to, null, null, null);
    }

    public static Move promotion(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        return new Move(from, to, moved, captured, promotesTo, captured == null ? null : to, null, null, null);
    }

    /** An en passant capture: the captured pawn sits beside {@code to}, not on it. */
    public static Move enPassant(Position from, Position to, Piece moved, Piece captured, Position capturedSquare) {
        return new Move(from, to, moved, captured, null, capturedSquare, null, null, null);
    }

    /** Castling: the king's move, plus where the rook comes from and goes to. */
    public static Move castle(Position kingFrom, Position kingTo, Piece king,
                               Position rookFrom, Position rookTo, Piece rook) {
        return new Move(kingFrom, kingTo, king, null, null, null, rookFrom, rookTo, rook);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    public boolean isEnPassant() {
        return captured != null && capturedSquare != null && !capturedSquare.equals(to);
    }

    public boolean isCastle() {
        return rookFrom != null;
    }

    // e.g. "e2e4", "e7e8q", or "e1g1" for a castle
    @Override
    public String toString() {
        String notation = from.toString() + to.toString();
        if (promotesTo != null) {
            notation += Character.toLowerCase(promotesTo.symbol());
        }
        return notation;
    }
}
