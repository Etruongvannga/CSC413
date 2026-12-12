# M6 submission

**1. Who decides, who shows.**
Checkmate is detected in `MoveGenerator.status`, which is a *rule*: it
looks at `isInCheck` and `legalMoves` for the side to move and returns
`GameStatus.CHECKMATE`. `Game.status()` and `Game.isGameOver()` expose
that answer to the rest of the program. It is announced in
`GameController.announceResult()`, the class that takes a request, runs
the rule, and tells the view — after `handle` sees `game.isGameOver()`,
it calls `view.showMessage` with the result text.

**2. The dependency rule.**
Only classes in `edu.sfsu.csc413.chess.view` (`GameController`,
`ConsoleView`, `EmojiView`, `BoardView`, `PlayerAction`) import
`engine`/`model` types for their own purposes. `engine` (`Game`,
`MoveGenerator`, `GameStatus`) and `model` must never import `view`,
because the rules of chess can't depend on how a game gets displayed —
that's what lets the same `Game` be driven by a console, an emoji
console, or a future Swing window without any of them changing.

**3. Test 2 on your engine.**
For a Swing view in M7 I'd expect to add one new class, something like
`view/SwingView implements BoardView`, plus a one-line change in `Main`
to pick it from the command line. I don't expect `GameController` or
anything in `engine` to change, since the controller only ever talks to
the `BoardView` interface — `render`, `showMessage`, `start`,
`nextAction`, `promotionChoice`, `close` — never a concrete view class.
A Swing view would override `start` to set up the window and return
immediately instead of calling `runLoop()`, and override
`promotionChoice` to pop a dialog; both are already part of the
interface.
