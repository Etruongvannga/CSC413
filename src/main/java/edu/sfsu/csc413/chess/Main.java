package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;

public class Main {

    public static void main(String[] args) {
        Game game = new Game();
        BoardView view = args.length > 0 && args[0].equals("emoji")
                ? new EmojiView()
                : new ConsoleView();
        GameController controller = new GameController(game, view);
        controller.start();
    }
}
