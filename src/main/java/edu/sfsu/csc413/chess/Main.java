package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.BorderedView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

public class Main {

    public static void main(String[] args) {
        Game game = new Game();
        BoardView view = args.length > 0 && args[0].equals("emoji")
                ? new EmojiView()
                : args.length > 0 && args[0].equals("swing")
                ? new SwingView()
                : args.length > 0 && args[0].equals("bordered")
                ? new BorderedView()
                : new ConsoleView();
        GameController controller = new GameController(game, view);
        controller.start();
    }
}
