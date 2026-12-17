package edu.sfsu.csc413.chess.model;

/**
 * Which sides still have the right to castle which way.
 *
 * <p>A right is given up the moment a king moves (both rights for that
 * color) or a rook leaves or is captured on its home corner (just that one
 * right) — and it is never regained, even if the piece later comes back.
 */
public record CastlingRights(boolean whiteKingside, boolean whiteQueenside,
                              boolean blackKingside, boolean blackQueenside) {

    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);
    public static final CastlingRights NONE = new CastlingRights(false, false, false, false);
}
