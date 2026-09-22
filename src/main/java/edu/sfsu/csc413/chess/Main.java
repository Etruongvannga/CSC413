package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;
import edu.sfsu.csc413.chess.view.PieceGlyphs;
import edu.sfsu.csc413.chess.view.TextBoardRenderer;

public final class Main {

    private static final PieceType[] BACK_RANK = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
    };

    public static void main(String[] args) {
        Board board = new Board();

        for (int file = 0; file < Position.BOARD_SIZE; file++) {
            board.place(new Position(file, 0), new Piece(Color.WHITE, BACK_RANK[file]));
            board.place(new Position(file, Color.WHITE.pawnStartRank()), new Piece(Color.WHITE, PieceType.PAWN));
            board.place(new Position(file, Color.BLACK.pawnStartRank()), new Piece(Color.BLACK, PieceType.PAWN));
            board.place(new Position(file, Position.BOARD_SIZE - 1), new Piece(Color.BLACK, BACK_RANK[file]));
        }

        System.out.println(new TextBoardRenderer(PieceGlyphs.LETTERS).render(board));
    }
}
