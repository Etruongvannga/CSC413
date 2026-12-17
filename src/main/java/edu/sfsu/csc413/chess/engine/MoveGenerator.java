package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.CastlingRights;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/** Generates the moves a side may play in a given position. */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    // keep moves that don't leave your own king in check
    public static List<Move> legalMoves(Board board, Color color) {
        return legalMoves(board, color, CastlingRights.NONE, null);
    }

    /** Same, but aware of castling rights and the current en passant square. */
    public static List<Move> legalMoves(Board board, Color color, CastlingRights rights, Position enPassantTarget) {
        List<Move> legal = new ArrayList<>();
        for (Move candidate : pseudoLegalMoves(board, color, rights, enPassantTarget)) {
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
        return status(board, sideToMove, CastlingRights.NONE, null);
    }

    public static GameStatus status(Board board, Color sideToMove, CastlingRights rights, Position enPassantTarget) {
        boolean inCheck = isInCheck(board, sideToMove);
        boolean hasLegalMove = !legalMoves(board, sideToMove, rights, enPassantTarget).isEmpty();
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

    static List<Move> pseudoLegalMoves(Board board, Color color, CastlingRights rights, Position enPassantTarget) {
        List<Move> moves = new ArrayList<>(pseudoLegalMoves(board, color));
        moves.addAll(castlingMoves(board, color, rights));
        moves.addAll(enPassantMoves(board, color, enPassantTarget));
        return moves;
    }

    // the right must still exist, the squares between king and rook must be
    // empty, and the king may not start or pass through an attacked square
    // (landing on one is caught afterward by legalMoves' own safety check)
    private static List<Move> castlingMoves(Board board, Color color, CastlingRights rights) {
        List<Move> moves = new ArrayList<>();
        int rank = color == Color.WHITE ? 0 : 7;
        Position kingFrom = new Position(4, rank);
        Piece king = board.pieceAt(kingFrom);
        if (king == null || king.type() != PieceType.KING || king.color() != color) {
            return moves;
        }
        if (isAttacked(board, kingFrom, color.opposite())) {
            return moves;
        }

        boolean kingside = color == Color.WHITE ? rights.whiteKingside() : rights.blackKingside();
        if (kingside) {
            Position f = new Position(5, rank);
            Position g = new Position(6, rank);
            Position h = new Position(7, rank);
            Piece rook = board.pieceAt(h);
            if (board.isEmpty(f) && board.isEmpty(g)
                    && rook != null && rook.type() == PieceType.ROOK && rook.color() == color
                    && !isAttacked(board, f, color.opposite())
                    && !isAttacked(board, g, color.opposite())) {
                moves.add(Move.castle(kingFrom, g, king, h, f, rook));
            }
        }

        boolean queenside = color == Color.WHITE ? rights.whiteQueenside() : rights.blackQueenside();
        if (queenside) {
            Position d = new Position(3, rank);
            Position c = new Position(2, rank);
            Position b = new Position(1, rank);
            Position a = new Position(0, rank);
            Piece rook = board.pieceAt(a);
            if (board.isEmpty(d) && board.isEmpty(c) && board.isEmpty(b)
                    && rook != null && rook.type() == PieceType.ROOK && rook.color() == color
                    && !isAttacked(board, d, color.opposite())
                    && !isAttacked(board, c, color.opposite())) {
                moves.add(Move.castle(kingFrom, c, king, a, d, rook));
            }
        }
        return moves;
    }

    // the pawn(s) that can land on the skipped square and take the pawn beside it
    private static List<Move> enPassantMoves(Board board, Color color, Position target) {
        List<Move> moves = new ArrayList<>();
        if (target == null) {
            return moves;
        }
        int direction = color.pawnDirection();
        int rank = target.rank() - direction;
        if (rank < 0 || rank >= Position.BOARD_SIZE) {
            return moves;
        }
        for (int fileOffset : new int[] { -1, 1 }) {
            int file = target.file() + fileOffset;
            if (file < 0 || file >= Position.BOARD_SIZE) {
                continue;
            }
            Position from = new Position(file, rank);
            Piece piece = board.pieceAt(from);
            if (piece != null && piece.color() == color && piece.type() == PieceType.PAWN) {
                Position capturedSquare = new Position(target.file(), rank);
                Piece captured = board.pieceAt(capturedSquare);
                moves.add(Move.enPassant(from, target, piece, captured, capturedSquare));
            }
        }
        return moves;
    }
}
