package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.CastlingRights;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

/** One game of chess: the board, whose turn it is, and the moves played so far. */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();
    private final Deque<CastlingRights> rightsHistory = new ArrayDeque<>();
    // LinkedList, not ArrayDeque: ArrayDeque refuses null elements, and "no en
    // passant target" is represented as null, which is the common case.
    private final Deque<Position> enPassantHistory = new LinkedList<>();

    private Color sideToMove;
    private CastlingRights castlingRights;
    private Position enPassantTarget;

    public Game() {
        this(BoardFactory.standard(), Color.WHITE);
    }

    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, CastlingRights.ALL, null);
    }

    public Game(Board board, Color sideToMove, CastlingRights castlingRights, Position enPassantTarget) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Position enPassantTarget() {
        return enPassantTarget;
    }

    // a copy
    public List<Move> history() {
        return List.copyOf(history);
    }

    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(board, sideToMove, castlingRights, enPassantTarget);
    }

    /** How the game currently stands for the side to move. */
    public GameStatus status() {
        return MoveGenerator.status(board, sideToMove, castlingRights, enPassantTarget);
    }

    /** True once the game has ended (checkmate or stalemate). */
    public boolean isGameOver() {
        return status().isGameOver();
    }

    // first match
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        rightsHistory.push(castlingRights);
        enPassantHistory.push(enPassantTarget);
        board.apply(move);
        history.add(move);
        castlingRights = afterMove(castlingRights, move);
        enPassantTarget = enPassantTargetAfter(move);
        sideToMove = sideToMove.opposite();
    }

    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        Move last = history.remove(history.size() - 1);
        board.undo(last);
        sideToMove = sideToMove.opposite();
        castlingRights = rightsHistory.pop();
        enPassantTarget = enPassantHistory.pop();
        return Optional.of(last);
    }

    // a king move gives up both of that side's rights; a rook that leaves, or
    // is captured on, its home corner gives up that one right
    private static CastlingRights afterMove(CastlingRights rights, Move move) {
        boolean wk = rights.whiteKingside();
        boolean wq = rights.whiteQueenside();
        boolean bk = rights.blackKingside();
        boolean bq = rights.blackQueenside();

        if (move.moved().type() == PieceType.KING) {
            if (move.moved().color() == Color.WHITE) {
                wk = false;
                wq = false;
            } else {
                bk = false;
                bq = false;
            }
        }
        wk = wk && !touches(move, new Position(7, 0));
        wq = wq && !touches(move, new Position(0, 0));
        bk = bk && !touches(move, new Position(7, 7));
        bq = bq && !touches(move, new Position(0, 7));
        return new CastlingRights(wk, wq, bk, bq);
    }

    private static boolean touches(Move move, Position corner) {
        return move.from().equals(corner) || move.to().equals(corner);
    }

    // a two-square pawn advance makes the square it skipped available next move
    private static Position enPassantTargetAfter(Move move) {
        if (move.moved().type() != PieceType.PAWN || move.from().file() != move.to().file()) {
            return null;
        }
        int rankDiff = move.to().rank() - move.from().rank();
        if (Math.abs(rankDiff) != 2) {
            return null;
        }
        return new Position(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
    }
}
