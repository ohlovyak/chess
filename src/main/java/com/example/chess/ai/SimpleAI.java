package com.example.chess.ai;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SimpleAI {
    private final Random random = new Random();
    
    /**
     * Selects a move for the AI player (black).
     * Uses a simple strategy: prioritize captures, then random valid moves.
     */
    public int[] selectMove(Board board) {
        List<int[]> allMoves = getAllValidMoves(board, Color.BLACK);
        
        if (allMoves.isEmpty()) {
            return null; // No valid moves available
        }
        
        // Separate captures from regular moves
        List<int[]> captures = new ArrayList<>();
        List<int[]> regularMoves = new ArrayList<>();
        
        for (int[] move : allMoves) {
            int fromRow = move[0];
            int fromCol = move[1];
            int toRow = move[2];
            int toCol = move[3];
            
            Piece target = board.getPiece(toRow, toCol);
            if (target != null && target.getColor() == Color.WHITE) {
                captures.add(move);
            } else {
                regularMoves.add(move);
            }
        }
        
        // Prefer captures, but sometimes make a random move for variety
        if (!captures.isEmpty() && random.nextDouble() > 0.2) {
            // 80% chance to capture if available
            int[] selected = captures.get(random.nextInt(captures.size()));
            return new int[]{selected[0], selected[1], selected[2], selected[3]};
        } else if (!regularMoves.isEmpty()) {
            // Otherwise make a random move
            int[] selected = regularMoves.get(random.nextInt(regularMoves.size()));
            return new int[]{selected[0], selected[1], selected[2], selected[3]};
        } else if (!captures.isEmpty()) {
            // Fallback to capture if no regular moves
            int[] selected = captures.get(random.nextInt(captures.size()));
            return new int[]{selected[0], selected[1], selected[2], selected[3]};
        }
        
        return null;
    }
    
    /**
     * Gets all valid moves for a given color.
     * Returns a list of [fromRow, fromCol, toRow, toCol] arrays.
     */
    private List<int[]> getAllValidMoves(Board board, Color color) {
        List<int[]> moves = new ArrayList<>();
        
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPiece(row, col);
                if (piece != null && piece.getColor() == color) {
                    List<int[]> validMoves = board.getValidMoves(row, col);
                    for (int[] move : validMoves) {
                        moves.add(new int[]{row, col, move[0], move[1]});
                    }
                }
            }
        }
        
        return moves;
    }
}
