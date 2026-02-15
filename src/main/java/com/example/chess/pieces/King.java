package com.example.chess.pieces;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import com.example.chess.PieceType;
import java.util.ArrayList;
import java.util.List;

public class King extends Piece {
    public King(Color color) {
        super(color, PieceType.KING);
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "K" : "k";
    }

    @Override
    public List<int[]> getValidMoves(Board board, int row, int col) {
        List<int[]> moves = new ArrayList<>();
        int[][] directions = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1},  {1, 0},  {1, 1}
        };
        
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            
            if (!board.isValidSquare(newRow, newCol)) {
                continue;
            }
            
            Piece target = board.getPiece(newRow, newCol);
            if (target == null || target.getColor() != getColor()) {
                moves.add(new int[]{newRow, newCol});
            }
        }
        
        return moves;
    }
}

