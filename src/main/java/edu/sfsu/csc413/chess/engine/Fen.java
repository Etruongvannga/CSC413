package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.CastlingRights;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Builds a {@link Game} from a full FEN string: placement, side to move,
 * castling rights, and the en passant target square. The halfmove clock and
 * fullmove number are read but not kept — M8 does not need them.
 */
public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {
        String[] fields = fen.trim().split("\\s+");
        Board board = BoardFactory.fromFen(fen);
        Color sideToMove = fields.length > 1 && fields[1].equalsIgnoreCase("b")
                ? Color.BLACK
                : Color.WHITE;
        CastlingRights rights = fields.length > 2 ? parseCastling(fields[2]) : CastlingRights.NONE;
        Position enPassant = fields.length > 3 ? parseEnPassant(fields[3]) : null;
        return new Game(board, sideToMove, rights, enPassant);
    }

    private static CastlingRights parseCastling(String field) {
        if (field.equals("-")) {
            return CastlingRights.NONE;
        }
        return new CastlingRights(
                field.contains("K"), field.contains("Q"),
                field.contains("k"), field.contains("q"));
    }

    private static Position parseEnPassant(String field) {
        return field.equals("-") ? null : Position.parse(field);
    }
}
