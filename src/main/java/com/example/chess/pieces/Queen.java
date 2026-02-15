package com.example.chess.pieces;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import com.example.chess.PieceType;
import java.util.ArrayList;
import java.util.List;

public class Queen extends Piece {
    public Queen(Color color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "Q" : "q";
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
            for (int i = 1; i < 8; i++) {
                int newRow = row + dir[0] * i;
                int newCol = col + dir[1] * i;
                
                if (!board.isValidSquare(newRow, newCol)) {
                    break;
                }
                
                Piece target = board.getPiece(newRow, newCol);
                if (target == null) {
                    moves.add(new int[]{newRow, newCol});
                } else {
                    if (target.getColor() != getColor()) {
                        moves.add(new int[]{newRow, newCol});
                    }
                    break;
                }
            }
        }
        
        return moves;
    }
}
