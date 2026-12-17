package edu.sfsu.csc413.chess.engine.opponent;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Random;

/** Plays a uniformly random legal move. The base goal of the M9 pitch. */
public class RandomOpponent implements Opponent {

    private final Random random;

    /** Uses a new, unseeded source of randomness -- for real play, not tests. */
    public RandomOpponent() {
        this(new Random());
    }

    /** Takes an explicit {@link Random} so tests can make a game reproducible. */
    public RandomOpponent(Random random) {
        this.random = random;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> legalMoves = game.legalMoves();
        if (legalMoves.isEmpty()) {
            throw new IllegalStateException(
                    "RandomOpponent asked to move with no legal moves available");
        }
        return legalMoves.get(random.nextInt(legalMoves.size()));
    }
}
