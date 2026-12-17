package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

/**
 * Something that can play a side of a game without a person at the keyboard.
 *
 * <p>This is the M9 analogue of {@code BoardView}: {@link
 * edu.sfsu.csc413.chess.view.GameController} asks an {@code Opponent} for a
 * move the same way it asks a view, and neither the view nor the rest of the
 * engine needs to know the difference. An implementation should assume
 * {@code game} has at least one legal move -- {@code GameController} never
 * asks otherwise.
 */
public interface Opponent {

    /** The move this opponent plays next, chosen from {@code game.legalMoves()}. */
    Move chooseMove(Game game);
}
