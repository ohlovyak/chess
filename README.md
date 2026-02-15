## Java Chess Game (Console)

This is a simple Java chess game project. It currently supports a very minimal playable demo with just kings on the board to get you started, and you can extend it with all the standard chess rules and pieces.

### Requirements

- Java 17+
- Maven 3+

### Build and Run

From the project root:

```bash
mvn compile
mvn exec:java
```

You should see a simple ASCII board. Enter moves in the format `e2e4`, or type `quit` to exit.

### Project Structure

- `pom.xml` – Maven build configuration
- `src/main/java/com/example/chess` – core chess classes (`Board`, `Piece`, `Main`, etc.)
- `src/main/java/com/example/chess/pieces` – specific piece implementations (currently `King`)

### Next Steps / Ideas

- Add remaining pieces: pawn, rook, bishop, knight, queen
- Implement legal move generation and turn-based validation
- Detect check, checkmate, and stalemate
- Add move history and simple PGN-like notation
- Build a GUI using JavaFX or a web frontend (React) that talks to this core logic
- Implement a basic AI (minimax with simple evaluation)

