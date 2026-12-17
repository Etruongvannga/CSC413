package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.opponent.Opponent;
import edu.sfsu.csc413.chess.engine.opponent.RandomOpponent;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.BorderedView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;

import java.util.Map;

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

        // A second argument of "computer" plays black with a RandomOpponent,
        // e.g. `java ... Main swing computer`. With no second argument, both
        // sides are played through the view, exactly as before M9.
        Map<Color, Opponent> opponents = args.length > 1 && args[1].equals("computer")
                ? Map.of(Color.BLACK, new RandomOpponent())
                : Map.of();

        GameController controller = new GameController(game, view, opponents);
        controller.start();
    }
}
