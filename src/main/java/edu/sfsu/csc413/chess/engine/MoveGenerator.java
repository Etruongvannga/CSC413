package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/** Generates the moves a side may play in a given position. */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    // M5 adds king safety here; same list for now
    public static List<Move> legalMoves(Board board, Color color) {
        return pseudoLegalMoves(board, color);
    }

    // package-private: only Game and this class's tests call it
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        for (Position from : board.positionsOf(color)) {
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
        }
        return moves;
    }
}
