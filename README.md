# Java Chess

A full chess game with a JavaFX GUI, standard rules, and an optional AI opponent.

## Features

- **GUI** – 8×8 board with piece images (SVG via Apache Batik), click-to-select and click-to-move
- **Rules** – All six piece types with correct movement; moves that leave your king in check are disallowed
- **Game end** – Checkmate, stalemate, and king-capture detection
- **Modes** – Play vs human (two players) or vs AI (you play white, AI plays black)
- **AI** – Simple strategy: prefers captures when available, otherwise random legal moves

## Requirements

- **Java 17+** (with JavaFX — included in JDK 17+ on most platforms, or use a JDK that bundles it)
- **Maven 3.6+**

## Build and run

From the project root:

```bash
mvn compile
mvn javafx:run
```

On startup you choose **Play against AI** or **Play against Human**. White moves first.

### How to play (GUI)

1. Click a piece of the current player to select it; valid destinations are highlighted (green = empty, red = capture).
2. Click a highlighted square to move, or click the same piece again to cancel.
3. Status text at the bottom shows whose turn it is and the last move (in AI mode).

## Project structure

```
chess/
├── pom.xml                          # Maven config (Java 17, JavaFX, Batik)
├── pieces-basic-svg/                # SVG piece images (white/black)
├── src/main/java/com/example/chess/
│   ├── Board.java                   # Board state, move validation, check/checkmate/stalemate
│   ├── Piece.java                   # Abstract piece (color, type, valid moves)
│   ├── PieceType.java, Color.java   # Enums
│   ├── Main.java                    # Legacy console entry (optional)
│   ├── ui/
│   │   └── ChessApplication.java    # JavaFX app: board UI, game mode, AI turn
│   ├── ai/
│   │   └── SimpleAI.java            # AI: picks legal moves, prefers captures
│   └── pieces/
│       ├── King.java, Queen.java, Rook.java, Bishop.java, Knight.java, Pawn.java
```

- **Board** – Initial position, `getPiece`, `move`, `isMoveValid` (includes “no moving into check”), `isInCheck`, `isInCheckmate`, `isInStalemate`.
- **Pieces** – Each implements `getValidMoves(Board, row, col)` (e.g. pawn push/capture, knight L-shape, sliding for rook/bishop/queen, king one-square moves). Castling, en passant, and pawn promotion are not implemented.
- **ChessApplication** – Renders board, loads SVGs, handles clicks, enforces turn and game-over; in AI mode runs `SimpleAI.selectMove(board)` for black.
- **SimpleAI** – Collects all legal moves for black, splits into captures vs non-captures, then chooses (with a bias toward captures) and returns `[fromRow, fromCol, toRow, toCol]`.

## License

Use and modify as you like.
