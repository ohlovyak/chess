package com.example.chess.ui;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import com.example.chess.PieceType;
import com.example.chess.ai.SimpleAI;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.PauseTransition;
import org.apache.batik.transcoder.TranscoderException;
import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.ImageTranscoder;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;

public class ChessApplication extends Application {

    private static final int TILE_SIZE = 64;

    private Board board;
    private GridPane boardGrid;
    private Label statusLabel;
    private Color toMove = Color.WHITE;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private java.util.List<int[]> validMoves = new java.util.ArrayList<>();
    private Map<String, Image> pieceImages = new HashMap<>();
    private SimpleAI ai = new SimpleAI();
    private boolean isAITurn = false;
    private boolean playAgainstAI = false;
    private boolean gameOver = false;

    @Override
    public void start(Stage primaryStage) {
        // Show game mode selection dialog
        Alert modeDialog = new Alert(Alert.AlertType.CONFIRMATION);
        modeDialog.setTitle("Choose Game Mode");
        modeDialog.setHeaderText("Select your opponent");
        modeDialog.setContentText("Choose how you want to play:");

        ButtonType aiButton = new ButtonType("Play against AI");
        ButtonType humanButton = new ButtonType("Play against Human");
        ButtonType cancelButton = new ButtonType("Cancel");

        modeDialog.getButtonTypes().setAll(aiButton, humanButton, cancelButton);

        modeDialog.showAndWait().ifPresent(buttonType -> {
            if (buttonType == aiButton) {
                playAgainstAI = true;
                initializeGame(primaryStage);
            } else if (buttonType == humanButton) {
                playAgainstAI = false;
                initializeGame(primaryStage);
            } else {
                // User cancelled, exit
                Platform.exit();
            }
        });
    }

    private void initializeGame(Stage primaryStage) {
        this.board = new Board();
        loadPieceImages();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(0);
        boardGrid.setVgap(0);

        statusLabel = new Label("Turn: " + toMove);
        statusLabel.setFont(Font.font(16));
        statusLabel.setPadding(new Insets(10));

        root.setCenter(boardGrid);
        root.setBottom(statusLabel);
        BorderPane.setAlignment(statusLabel, Pos.CENTER);

        initBoardUI();
        refreshBoardUI();

        Scene scene = new Scene(root);
        primaryStage.setTitle("Java Chess");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private void loadPieceImages() {
        // Load all piece images using Batik to convert SVG to JavaFX Image
        String[] pieces = {"king", "queen", "rook", "bishop", "knight", "pawn"};
        String[] colors = {"w", "b"};
        
        for (String piece : pieces) {
            for (String color : colors) {
                String filename = "pieces-basic-svg/" + piece + "-" + color + ".svg";
                File file = new File(filename);
                if (file.exists()) {
                    try {
                        Image image = loadSVGImage(file, TILE_SIZE - 8);
                        if (image != null) {
                            pieceImages.put(piece + "-" + color, image);
                        }
                    } catch (Exception e) {
                        System.err.println("Failed to load SVG image: " + filename + " - " + e.getMessage());
                        // Will fall back to text symbols
                    }
                } else {
                    System.err.println("Image file not found: " + filename);
                }
            }
        }
    }

    private Image loadSVGImage(File svgFile, double size) throws FileNotFoundException, TranscoderException {
        SVGImageTranscoder transcoder = new SVGImageTranscoder();
        transcoder.addTranscodingHint(ImageTranscoder.KEY_WIDTH, (float) size);
        transcoder.addTranscodingHint(ImageTranscoder.KEY_HEIGHT, (float) size);
        
        TranscoderInput input = new TranscoderInput(new FileInputStream(svgFile));
        transcoder.transcode(input, null);
        
        return transcoder.getImage();
    }

    private static class SVGImageTranscoder extends ImageTranscoder {
        private BufferedImage bufferedImage;

        @Override
        public BufferedImage createImage(int width, int height) {
            bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            return bufferedImage;
        }

        @Override
        public void writeImage(BufferedImage img, TranscoderOutput output) {
            this.bufferedImage = img;
        }

        public Image getImage() {
            if (bufferedImage == null) {
                return null;
            }
            // Convert BufferedImage to JavaFX Image
            WritableImage writableImage = new WritableImage(
                bufferedImage.getWidth(), 
                bufferedImage.getHeight()
            );
            PixelWriter pixelWriter = writableImage.getPixelWriter();
            for (int x = 0; x < bufferedImage.getWidth(); x++) {
                for (int y = 0; y < bufferedImage.getHeight(); y++) {
                    pixelWriter.setArgb(x, y, bufferedImage.getRGB(x, y));
                }
            }
            return writableImage;
        }
    }

    private void initBoardUI() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane stackPane = new StackPane();
                Button tile = new Button();
                tile.setMinSize(TILE_SIZE, TILE_SIZE);
                tile.setMaxSize(TILE_SIZE, TILE_SIZE);
                tile.setPrefSize(TILE_SIZE, TILE_SIZE);
                tile.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
                tile.setPickOnBounds(true); // Ensure entire button area is clickable
                
                stackPane.getChildren().add(tile);
                stackPane.setMinSize(TILE_SIZE, TILE_SIZE);
                stackPane.setMaxSize(TILE_SIZE, TILE_SIZE);
                stackPane.setPickOnBounds(true); // Ensure entire stack pane area is clickable
                
                final int r = row;
                final int c = col;
                tile.setOnAction(e -> handleTileClick(r, c));
                boardGrid.add(stackPane, col, row);
            }
        }
    }

    private void handleTileClick(int row, int col) {
        // Don't allow moves if game is over
        if (gameOver) {
            return;
        }
        
        // Don't allow moves during AI's turn
        if (isAITurn || (toMove == Color.BLACK && playAgainstAI)) {
            return;
        }
        
        if (selectedRow == -1) {
            Piece piece = board.getPiece(row, col);
            if (piece == null) {
                updateStatus("No piece selected.");
                return;
            }
            if (piece.getColor() != toMove) {
                updateStatus("It's " + toMove + " to move.");
                return;
            }
            selectedRow = row;
            selectedCol = col;
            // Filter valid moves to only show legal moves (ones that don't leave king in check)
            validMoves = filterLegalMoves(row, col, board.getValidMoves(row, col));
            updateStatus("Selected: " + squareName(row, col) + ". Choose a destination.");
            refreshBoardUI();
        } else {
            if (row == selectedRow && col == selectedCol) {
                selectedRow = -1;
                selectedCol = -1;
                validMoves.clear();
                updateStatus("Selection cleared. Turn: " + toMove);
                refreshBoardUI();
                return;
            }

            // Check if move is valid
            if (!board.isMoveValid(selectedRow, selectedCol, row, col)) {
                updateStatus("Invalid move! Try again.");
                return;
            }

            board.move(selectedRow, selectedCol, row, col);
            selectedRow = -1;
            selectedCol = -1;
            validMoves.clear();
            
            // Check for game over conditions
            if (checkGameOver()) {
                return;
            }
            
            toMove = (toMove == Color.WHITE) ? Color.BLACK : Color.WHITE;
            updateStatus("Turn: " + toMove);
            refreshBoardUI();
            
            // If it's now black's turn and playing against AI, trigger AI move
            if (toMove == Color.BLACK && playAgainstAI) {
                makeAIMove();
            }
        }
    }
    
    private boolean checkGameOver() {
        // Check if a king was captured
        boolean whiteKingExists = false;
        boolean blackKingExists = false;
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getType() == PieceType.KING) {
                    if (piece.getColor() == Color.WHITE) {
                        whiteKingExists = true;
                    } else {
                        blackKingExists = true;
                    }
                }
            }
        }
        
        if (!whiteKingExists) {
            gameOver = true;
            showGameOverDialog("Black wins! White king was captured.");
            return true;
        }
        
        if (!blackKingExists) {
            gameOver = true;
            showGameOverDialog("White wins! Black king was captured.");
            return true;
        }
        
        // Check for checkmate
        if (board.isInCheckmate(Color.WHITE)) {
            gameOver = true;
            showGameOverDialog("Black wins! White is in checkmate.");
            return true;
        }
        
        if (board.isInCheckmate(Color.BLACK)) {
            gameOver = true;
            showGameOverDialog("White wins! Black is in checkmate.");
            return true;
        }
        
        // Check for stalemate
        if (board.isInStalemate(toMove)) {
            gameOver = true;
            showGameOverDialog("Stalemate! The game is a draw.");
            return true;
        }
        
        return false;
    }
    
    private void showGameOverDialog(String message) {
        Platform.runLater(() -> {
            Alert gameOverAlert = new Alert(Alert.AlertType.INFORMATION);
            gameOverAlert.setTitle("Game Over");
            gameOverAlert.setHeaderText(message);
            gameOverAlert.setContentText("The game has ended.");
            gameOverAlert.showAndWait();
        });
    }
    
    private void makeAIMove() {
        if (gameOver) {
            return;
        }
        
        isAITurn = true;
        updateStatus("AI is thinking...");
        
        // Add a small delay so the white move is visible
        PauseTransition pause = new PauseTransition(Duration.millis(500));
        pause.setOnFinished(e -> {
            Platform.runLater(() -> {
                int[] aiMove = ai.selectMove(board);
                
                if (aiMove == null) {
                    updateStatus("AI has no valid moves. Game over!");
                    isAITurn = false;
                    gameOver = true;
                    return;
                }
                
                int fromRow = aiMove[0];
                int fromCol = aiMove[1];
                int toRow = aiMove[2];
                int toCol = aiMove[3];
                
                board.move(fromRow, fromCol, toRow, toCol);
                
                // Check for game over after AI move
                if (checkGameOver()) {
                    isAITurn = false;
                    return;
                }
                
                toMove = Color.WHITE;
                updateStatus("AI moved: " + squareName(fromRow, fromCol) + " to " + squareName(toRow, toCol) + ". Your turn!");
                refreshBoardUI();
                isAITurn = false;
            });
        });
        pause.play();
    }

    private void refreshBoardUI() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                StackPane stackPane = (StackPane) getNodeFromGrid(row, col);
                Button tile = (Button) stackPane.getChildren().get(0);
                
                // Remove old image view if it exists
                if (stackPane.getChildren().size() > 1) {
                    stackPane.getChildren().remove(1);
                }
                
                Piece piece = board.getPiece(row, col);
                
                // Add piece image if piece exists
                if (piece != null) {
                    String imageKey = piece.getType().name().toLowerCase() + "-" 
                        + (piece.getColor() == Color.WHITE ? "w" : "b");
                    Image image = pieceImages.get(imageKey);
                    if (image != null) {
                        ImageView imageView = new ImageView(image);
                        imageView.setFitWidth(TILE_SIZE - 8);
                        imageView.setFitHeight(TILE_SIZE - 8);
                        imageView.setPreserveRatio(true);
                        imageView.setMouseTransparent(true); // Allow clicks to pass through to Button
                        stackPane.getChildren().add(imageView);
                    } else {
                        // Fallback to text if image not found
                        tile.setText(piece.getSymbol());
                    }
                } else {
                    tile.setText("");
                }

                boolean isLight = (row + col) % 2 == 0;
                javafx.scene.paint.Color baseColor = isLight 
                    ? javafx.scene.paint.Color.web("#f0d9b5") 
                    : javafx.scene.paint.Color.web("#b58863");
                
                javafx.scene.paint.Color finalColor;
                if (row == selectedRow && col == selectedCol) {
                    // Blend yellow highlight (60% opacity) with base color
                    javafx.scene.paint.Color highlight = javafx.scene.paint.Color.web("#f6f669");
                    finalColor = blendColors(baseColor, highlight, 0.6);
                } else if (isValidMoveSquare(row, col)) {
                    // Check if this is a capture (enemy piece on this square)
                    Piece targetPiece = board.getPiece(row, col);
                    Piece selectedPiece = board.getPiece(selectedRow, selectedCol);
                    boolean isCapture = targetPiece != null && selectedPiece != null 
                        && targetPiece.getColor() != selectedPiece.getColor();
                    
                    if (isCapture) {
                        // Blend red highlight (50% opacity) for captures
                        javafx.scene.paint.Color highlight = javafx.scene.paint.Color.web("#ff6b6b");
                        finalColor = blendColors(baseColor, highlight, 0.5);
                    } else {
                        // Blend green highlight (50% opacity) for empty squares
                        javafx.scene.paint.Color highlight = javafx.scene.paint.Color.web("#90ee90");
                        finalColor = blendColors(baseColor, highlight, 0.5);
                    }
                } else {
                    finalColor = baseColor;
                }

                String colorString = toHexString(finalColor);
                tile.setStyle(
                        "-fx-background-color: " + colorString + ";" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
                );
            }
        }
    }

    private javafx.scene.paint.Color blendColors(javafx.scene.paint.Color base, javafx.scene.paint.Color overlay, double overlayAlpha) {
        double r = base.getRed() * (1 - overlayAlpha) + overlay.getRed() * overlayAlpha;
        double g = base.getGreen() * (1 - overlayAlpha) + overlay.getGreen() * overlayAlpha;
        double b = base.getBlue() * (1 - overlayAlpha) + overlay.getBlue() * overlayAlpha;
        return new javafx.scene.paint.Color(r, g, b, 1.0);
    }

    private String toHexString(javafx.scene.paint.Color color) {
        return String.format("#%02x%02x%02x",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    private boolean isValidMoveSquare(int row, int col) {
        for (int[] move : validMoves) {
            if (move[0] == row && move[1] == col) {
                return true;
            }
        }
        return false;
    }

    private javafx.scene.Node getNodeFromGrid(int row, int col) {
        for (javafx.scene.Node node : boardGrid.getChildren()) {
            Integer rowIndex = GridPane.getRowIndex(node);
            Integer colIndex = GridPane.getColumnIndex(node);
            if (rowIndex != null && colIndex != null && rowIndex == row && colIndex == col) {
                return node;
            }
        }
        throw new IllegalStateException("No node at row " + row + ", col " + col);
    }

    private void updateStatus(String text) {
        statusLabel.setText(text);
    }

    private String squareName(int row, int col) {
        char file = (char) ('a' + col);
        int rank = 8 - row;
        return "" + file + rank;
    }
    
    /**
     * Filters moves to only include legal ones (ones that don't leave the king in check).
     */
    private java.util.List<int[]> filterLegalMoves(int fromRow, int fromCol, java.util.List<int[]> moves) {
        java.util.List<int[]> legalMoves = new java.util.ArrayList<>();
        for (int[] move : moves) {
            if (board.isMoveValid(fromRow, fromCol, move[0], move[1])) {
                legalMoves.add(move);
            }
        }
        return legalMoves;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

