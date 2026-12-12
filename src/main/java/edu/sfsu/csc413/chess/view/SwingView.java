package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * A clickable 8x8 Swing board: click a piece, then click where it goes.
 *
 * <p>Event-driven: {@link #start} builds the window and returns; every move
 * comes from a button's click handler calling back into
 * {@link GameController#handle}. Clicking a piece highlights every square
 * {@link Game#legalMoves()} says that piece may legally move to. On
 * promotion, a dialog lets the player pick queen, rook, bishop, or knight
 * instead of always defaulting to queen (an idea pulled in from the
 * {@code m7-run-2} variant).
 */
public class SwingView implements BoardView {

    private static final java.awt.Color LIGHT_SQUARE = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color DARK_SQUARE = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color SELECTED_HIGHLIGHT = new java.awt.Color(186, 202, 68);
    private static final java.awt.Color MOVE_HIGHLIGHT = new java.awt.Color(130, 151, 105);

    private final JFrame frame = new JFrame("Chess");
    private final JButton[][] squares = new JButton[8][8];
    private final JLabel statusLabel = new JLabel(" ", JLabel.CENTER);
    private final JLabel messageLabel = new JLabel(" ", JLabel.CENTER);

    private GameController controller;
    private Game game;
    private Position selected;
    private final List<Position> highlightedDestinations = new ArrayList<>();

    public SwingView() {
        buildBoard();
        buildFrame();
    }

    private void buildBoard() {
        JPanel board = new JPanel(new GridLayout(8, 8));
        for (int rank = 0; rank <= 7; rank++) {
            for (int file = 7; file >= 0; file--) {
                Position position = new Position(file, rank);
                JButton square = new JButton();
                square.setFont(new Font("SansSerif", Font.PLAIN, 36));
                square.setFocusPainted(false);
                square.setOpaque(true);
                square.setContentAreaFilled(true);
                square.setBorderPainted(false);
                square.setBackground(squareColor(file, rank));
                square.addActionListener(event -> onSquareClicked(position));
                squares[file][rank] = square;
                board.add(square);
            }
        }
        frame.add(board, BorderLayout.CENTER);
    }

    private void buildFrame() {
        JButton undo = new JButton("Undo");
        undo.addActionListener(event -> controller.handle(new PlayerAction.Undo()));

        JPanel south = new JPanel(new BorderLayout());
        south.add(messageLabel, BorderLayout.CENTER);
        south.add(undo, BorderLayout.EAST);

        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(south, BorderLayout.SOUTH);
        frame.setSize(560, 640);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);
    }

    private static java.awt.Color squareColor(int file, int rank) {
        return (file + rank) % 2 == 0 ? DARK_SQUARE : LIGHT_SQUARE;
    }

    private void onSquareClicked(Position position) {
        if (game == null) {
            return;
        }
        if (selected == null) {
            if (!game.board().isEmpty(position)) {
                select(position);
            }
            return;
        }
        Position from = selected;
        clearHighlights();
        if (from.equals(position)) {
            return;
        }
        controller.handle(new PlayerAction.Move(from.toString() + position.toString()));
    }

    // highlights the clicked square and every square game.legalMoves() lets it reach
    private void select(Position position) {
        selected = position;
        squares[position.file()][position.rank()].setBackground(SELECTED_HIGHLIGHT);
        for (Move move : game.legalMoves()) {
            if (move.from().equals(position)) {
                Position to = move.to();
                highlightedDestinations.add(to);
                squares[to.file()][to.rank()].setBackground(MOVE_HIGHLIGHT);
            }
        }
    }

    // restores every square's normal color before the next selection
    private void clearHighlights() {
        squares[selected.file()][selected.rank()].setBackground(squareColor(selected.file(), selected.rank()));
        for (Position to : highlightedDestinations) {
            squares[to.file()][to.rank()].setBackground(squareColor(to.file(), to.rank()));
        }
        highlightedDestinations.clear();
        selected = null;
    }

    @Override
    public void render(Game game) {
        this.game = game;
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Position position = new Position(file, rank);
                Piece piece = game.board().pieceAt(position);
                squares[file][rank].setText(piece == null ? "" : glyph(piece));
            }
        }
        statusLabel.setText(game.sideToMove() + " to move  |  " + game.status());
    }

    @Override
    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    @Override
    public void start(GameController controller) {
        this.controller = controller;
        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    @Override
    public void close() {
        // The window stays open so the final position and result message
        // stay visible; the player closes it themselves when they're done.
    }

    // lets the player pick the promotion piece instead of always a queen
    @Override
    public PieceType promotionChoice(Game game) {
        Object[] options = {"Queen", "Rook", "Bishop", "Knight"};
        int choice = JOptionPane.showOptionDialog(
                frame,
                "Promote pawn to:",
                "Pawn Promotion",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        return switch (choice) {
            case 1 -> PieceType.ROOK;
            case 2 -> PieceType.BISHOP;
            case 3 -> PieceType.KNIGHT;
            default -> PieceType.QUEEN;
        };
    }

    private static String glyph(Piece piece) {
        boolean white = piece.color() == Color.WHITE;
        return switch (piece.type()) {
            case KING -> white ? "\u2654" : "\u265A";
            case QUEEN -> white ? "\u2655" : "\u265B";
            case ROOK -> white ? "\u2656" : "\u265C";
            case BISHOP -> white ? "\u2657" : "\u265D";
            case KNIGHT -> white ? "\u2658" : "\u265E";
            case PAWN -> white ? "\u2659" : "\u265F";
        };
    }
}
