package com.example.chess;

import com.example.chess.pieces.*;
import java.util.List;

public class Board {
    private final Piece[][] squares = new Piece[8][8];

    public Board() {
        setupInitialPosition();
    }

    private void setupInitialPosition() {
        // Black pieces (row 0-1)
        squares[0][0] = new Rook(Color.BLACK);
        squares[0][1] = new Knight(Color.BLACK);
        squares[0][2] = new Bishop(Color.BLACK);
        squares[0][3] = new Queen(Color.BLACK);
        squares[0][4] = new King(Color.BLACK);
        squares[0][5] = new Bishop(Color.BLACK);
        squares[0][6] = new Knight(Color.BLACK);
        squares[0][7] = new Rook(Color.BLACK);
        
        for (int col = 0; col < 8; col++) {
            squares[1][col] = new Pawn(Color.BLACK);
        }
        
        // White pieces (row 6-7)
        for (int col = 0; col < 8; col++) {
            squares[6][col] = new Pawn(Color.WHITE);
        }
        
        squares[7][0] = new Rook(Color.WHITE);
        squares[7][1] = new Knight(Color.WHITE);
        squares[7][2] = new Bishop(Color.WHITE);
        squares[7][3] = new Queen(Color.WHITE);
        squares[7][4] = new King(Color.WHITE);
        squares[7][5] = new Bishop(Color.WHITE);
        squares[7][6] = new Knight(Color.WHITE);
        squares[7][7] = new Rook(Color.WHITE);
    }

    public Piece getPiece(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            return null;
        }
        return squares[row][col];
    }

    public boolean isValidSquare(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public boolean isMoveValid(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = getPiece(fromRow, fromCol);
        if (piece == null) {
            return false;
        }
        
        Color pieceColor = piece.getColor();
        
        // Check if the move is in the piece's valid moves
        List<int[]> validMoves = piece.getValidMoves(this, fromRow, fromCol);
        boolean inValidMoves = false;
        for (int[] move : validMoves) {
            if (move[0] == toRow && move[1] == toCol) {
                inValidMoves = true;
                break;
            }
        }
        
        if (!inValidMoves) {
            return false;
        }
        
        // Try the move and check if it leaves the king in check
        Piece captured = squares[toRow][toCol];
        squares[toRow][toCol] = piece;
        squares[fromRow][fromCol] = null;
        
        boolean inCheck = isInCheck(pieceColor);
        
        // Undo the move
        squares[fromRow][fromCol] = piece;
        squares[toRow][toCol] = captured;
        
        // Move is valid only if it doesn't leave the king in check
        return !inCheck;
    }

    public List<int[]> getValidMoves(int row, int col) {
        Piece piece = getPiece(row, col);
        if (piece == null) {
            return List.of();
        }
        return piece.getValidMoves(this, row, col);
    }

    public void move(int fromRow, int fromCol, int toRow, int toCol) {
        Piece piece = squares[fromRow][fromCol];
        squares[fromRow][fromCol] = null;
        squares[toRow][toCol] = piece;
    }

    public void print() {
        for (int row = 0; row < 8; row++) {
            System.out.print(8 - row + " ");
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                System.out.print(piece == null ? ". " : piece.getSymbol() + " ");
            }
            System.out.println();
        }
        System.out.println("  a b c d e f g h");
    }
    
    /**
     * Finds the position of the king for a given color.
     */
    private int[] findKing(Color color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == color) {
                    return new int[]{row, col};
                }
            }
        }
        return null; // King not found (captured)
    }
    
    /**
     * Checks if a king of the given color is in check.
     */
    public boolean isInCheck(Color color) {
        int[] kingPos = findKing(color);
        if (kingPos == null) {
            return false; // King doesn't exist
        }
        
        Color opponentColor = (color == Color.WHITE) ? Color.BLACK : Color.WHITE;
        
        // Check if any opponent piece can attack the king
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getColor() == opponentColor) {
                    List<int[]> moves = piece.getValidMoves(this, row, col);
                    for (int[] move : moves) {
                        if (move[0] == kingPos[0] && move[1] == kingPos[1]) {
                            return true; // King is under attack
                        }
                    }
                }
            }
        }
        
        return false;
    }
    
    /**
     * Checks if a color is in checkmate.
     */
    public boolean isInCheckmate(Color color) {
        if (!isInCheck(color)) {
            return false; // Not in check, so not checkmate
        }
        
        // Try all possible moves to see if any can get out of check
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getColor() == color) {
                    List<int[]> moves = piece.getValidMoves(this, row, col);
                    for (int[] move : moves) {
                        // Try the move
                        Piece captured = squares[move[0]][move[1]];
                        squares[move[0]][move[1]] = piece;
                        squares[row][col] = null;
                        
                        boolean stillInCheck = isInCheck(color);
                        
                        // Undo the move
                        squares[row][col] = piece;
                        squares[move[0]][move[1]] = captured;
                        
                        if (!stillInCheck) {
                            return false; // Found a move that gets out of check
                        }
                    }
                }
            }
        }
        
        return true; // No moves can get out of check
    }
    
    /**
     * Checks if a color is in stalemate (no legal moves but not in check).
     */
    public boolean isInStalemate(Color color) {
        if (isInCheck(color)) {
            return false; // In check, so not stalemate
        }
        
        // Check if there are any legal moves
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getColor() == color) {
                    List<int[]> moves = piece.getValidMoves(this, row, col);
                    for (int[] move : moves) {
                        // Try the move to see if it's legal (doesn't leave king in check)
                        Piece captured = squares[move[0]][move[1]];
                        squares[move[0]][move[1]] = piece;
                        squares[row][col] = null;
                        
                        boolean inCheckAfterMove = isInCheck(color);
                        
                        // Undo the move
                        squares[row][col] = piece;
                        squares[move[0]][move[1]] = captured;
                        
                        if (!inCheckAfterMove) {
                            return false; // Found a legal move
                        }
                    }
                }
            }
        }
        
        return true; // No legal moves available
    }
}

