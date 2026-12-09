# Design — M5

## Class diagram: `engine` and `model`

```mermaid
classDiagram
    class Position {
        +BOARD_SIZE$ int
        +file() int
        +rank() int
        +parse(String)$ Position
        +offsetOrNull(int, int) Position
    }

    class Color {
        <<enumeration>>
        WHITE
        BLACK
        +opposite() Color
        +pawnDirection() int
        +pawnStartRank() int
        +promotionRank() int
    }

    class PieceType {
        <<enumeration>>
        PAWN
        KNIGHT
        BISHOP
        ROOK
        QUEEN
        KING
        +symbol() char
        +fromSymbol(char)$ PieceType
    }

    class Piece {
        <<abstract>>
        +color() Color
        +type() PieceType
        +symbol() char
        +pseudoLegalMoves(Board, Position)* List~Move~
        +attacks(Board, Position, Position) boolean
    }

    class Pawn {
        +pseudoLegalMoves(Board, Position) List~Move~
        +attacks(Board, Position, Position) boolean
    }
    class Knight {
        +pseudoLegalMoves(Board, Position) List~Move~
    }
    class Bishop {
        +pseudoLegalMoves(Board, Position) List~Move~
    }
    class Rook {
        +pseudoLegalMoves(Board, Position) List~Move~
    }
    class Queen {
        +pseudoLegalMoves(Board, Position) List~Move~
    }
    class King {
        +pseudoLegalMoves(Board, Position) List~Move~
    }

    class Move {
        +from() Position
        +to() Position
        +moved() Piece
        +captured() Piece
        +promotesTo() PieceType
        +quiet(Position, Position, Piece)$ Move
        +capture(Position, Position, Piece, Piece)$ Move
        +promotion(Position, Position, Piece, Piece, PieceType)$ Move
        +isCapture() boolean
        +isPromotion() boolean
    }

    class Board {
        +pieceAt(Position) Piece
        +isEmpty(Position) boolean
        +place(Position, Piece) void
        +positionsOf(Color) List~Position~
        +kingPosition(Color) Position
        +apply(Move) void
        +undo(Move) void
    }

    class Game {
        +board() Board
        +sideToMove() Color
        +history() List~Move~
        +legalMoves() List~Move~
        +findLegalMove(String) Optional~Move~
        +play(Move) void
        +undoLastMove() Optional~Move~
    }

    class MoveGenerator {
        +legalMoves(Board, Color)$ List~Move~
        +isInCheck(Board, Color)$ boolean
        +isAttacked(Board, Position, Color)$ boolean
    }

    Piece <|-- Pawn
    Piece <|-- Knight
    Piece <|-- Bishop
    Piece <|-- Rook
    Piece <|-- Queen
    Piece <|-- King

    Piece --> Color
    Piece --> PieceType
    Piece ..> Move : creates
    Piece ..> Board : uses
    Piece ..> Position : uses

    Board "1" *-- "0..64" Piece : squares
    Board ..> Move : uses
    Board ..> Position : uses
    Board ..> Color : uses
    Board ..> PieceType : uses

    Move --> Position : from, to
    Move --> Piece : moved, captured
    Move --> PieceType : promotesTo

    Game "1" *-- "1" Board
    Game "1" *-- "many" Move : history
    Game --> Color : sideToMove
    Game ..> MoveGenerator : uses

    MoveGenerator ..> Board : uses
    MoveGenerator ..> Color : uses
    MoveGenerator ..> Move : uses
    MoveGenerator ..> Position : uses
    MoveGenerator ..> Piece : uses
```

## Sequence diagram: `game.legalMoves()`

```mermaid
sequenceDiagram
    participant Caller
    participant Game
    participant MoveGenerator
    participant Board
    participant Piece

    Caller->>Game: legalMoves()
    Game->>MoveGenerator: legalMoves(board, sideToMove)

    MoveGenerator->>Board: positionsOf(color)
    Board-->>MoveGenerator: positions

    loop each position
        MoveGenerator->>Board: pieceAt(position)
        Board-->>MoveGenerator: piece
        MoveGenerator->>Piece: pseudoLegalMoves(board, position)
        Piece-->>MoveGenerator: candidate moves
    end

    loop each candidate
        MoveGenerator->>Board: apply(candidate)
        MoveGenerator->>Board: kingPosition(color)
        Board-->>MoveGenerator: king position
        MoveGenerator->>Board: positionsOf(opposite color)
        Board-->>MoveGenerator: enemy positions
        MoveGenerator->>Piece: attacks(board, from, king)
        Piece-->>MoveGenerator: true or false
        MoveGenerator->>Board: undo(candidate)
        alt king not attacked
            MoveGenerator->>MoveGenerator: keep candidate
        else king attacked
            MoveGenerator->>MoveGenerator: drop candidate
        end
    end

    MoveGenerator-->>Game: legal moves
    Game-->>Caller: legal moves
```
