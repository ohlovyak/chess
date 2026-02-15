package com.example.chess.pieces;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import com.example.chess.PieceType;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {
    public Pawn(Color color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "P" : "p";
    }

    @Override
    public List<int[]> getValidMoves(Board board, int row, int col) {
        List<int[]> moves = new ArrayList<>();
        int direction = getColor() == Color.WHITE ? -1 : 1;
        int startRow = getColor() == Color.WHITE ? 6 : 1;
        
        // Move forward one square
        int newRow = row + direction;
        if (board.isValidSquare(newRow, col) && board.getPiece(newRow, col) == null) {
            moves.add(new int[]{newRow, col});
            
            // Move forward two squares from starting position
            if (row == startRow) {
                int newRow2 = row + 2 * direction;
                if (board.isValidSquare(newRow2, col) && board.getPiece(newRow2, col) == null) {
                    moves.add(new int[]{newRow2, col});
                }
            }
        }
        
        // Capture diagonally
        for (int colOffset : new int[]{-1, 1}) {
            int captureRow = row + direction;
            int captureCol = col + colOffset;
            
            if (board.isValidSquare(captureRow, captureCol)) {
                Piece target = board.getPiece(captureRow, captureCol);
                if (target != null && target.getColor() != getColor()) {
                    moves.add(new int[]{captureRow, captureCol});
                }
            }
        }
        
        return moves;
    }
}
