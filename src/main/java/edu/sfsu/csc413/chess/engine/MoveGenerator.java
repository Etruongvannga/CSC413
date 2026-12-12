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

    // keep moves that don't leave your own king in check
    public static List<Move> legalMoves(Board board, Color color) {
        List<Move> legal = new ArrayList<>();
        for (Move candidate : pseudoLegalMoves(board, color)) {
            board.apply(candidate);
            boolean safe = !isInCheck(board, color);
            board.undo(candidate);
            if (safe) {
                legal.add(candidate);
            }
        }
        return legal;
    }

    /** How the game stands for sideToMove: in progress, check, checkmate, or stalemate. */
    public static GameStatus status(Board board, Color sideToMove) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMove = !legalMoves(board, sideToMove).isEmpty();
        if (hasLegalMove) {
            return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
        }
        return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
    }

    /** true if color's king is attacked. */
    public static boolean isInCheck(Board board, Color color) {
        Position king = board.kingPosition(color);
        if (king == null) {
            return false;
        }
        return isAttacked(board, king, color.opposite());
    }

    /** true if attacker attacks target. */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        for (Position from : board.positionsOf(attacker)) {
            if (board.pieceAt(from).attacks(board, from, target)) {
                return true;
            }
        }
        return false;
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
