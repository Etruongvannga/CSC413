package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.Position;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Displays the game as a bordered grid, drawn with plain ASCII box-drawing.
 *
 * <p>Like {@link ConsoleView}, this is loop-driven: it is happy to be asked
 * what to do next, so {@link #start} simply lets the controller run the game
 * loop. The difference from {@link ConsoleView}/{@link EmojiView} is not the
 * glyph table but the layout itself — a bordered table instead of plain rows.
 */
public class BorderedView implements BoardView {

    private final PrintStream out;
    private final Scanner in;
    private final Color perspective;

    public BorderedView() {
        this(System.out, new Scanner(System.in), Color.WHITE);
    }

    public BorderedView(PrintStream out, Scanner in, Color perspective) {
        this.out = out;
        this.in = in;
        this.perspective = perspective;
    }

    @Override
    public void render(Game game) {
        out.println();
        out.println(renderBoard(game));
        out.println();
        out.println(game.sideToMove() + " to move  |  " + game.status());
    }

    private String renderBoard(Game game) {
        boolean flipped = perspective == Color.BLACK;
        String border = "   " + "+---".repeat(8) + "+\n";
        StringBuilder text = new StringBuilder();

        text.append(border);
        for (int row = 0; row < 8; row++) {
            int rank = flipped ? row : 7 - row;
            text.append(" ").append(rank + 1).append(" ");
            for (int column = 0; column < 8; column++) {
                int file = flipped ? 7 - column : column;
                Piece piece = game.board().pieceAt(new Position(file, rank));
                text.append("| ").append(PieceGlyphs.LETTERS.glyphFor(piece)).append(" ");
            }
            text.append("|\n");
            text.append(border);
        }

        text.append("    ");
        for (int column = 0; column < 8; column++) {
            int file = flipped ? 7 - column : column;
            text.append(" ").append((char) ('a' + file)).append("  ");
        }
        return text.toString();
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void start(GameController controller) {
        controller.runLoop();
    }

    @Override
    public PlayerAction nextAction(Game game) {
        out.print("Your move (e.g. e2e4, 'undo', 'moves', 'quit'): ");
        out.flush();
        return PlayerAction.parse(in.hasNextLine() ? in.nextLine() : "quit");
    }
}
