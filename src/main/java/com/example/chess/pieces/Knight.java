package com.example.chess.pieces;

import com.example.chess.Board;
import com.example.chess.Color;
import com.example.chess.Piece;
import com.example.chess.PieceType;
import java.util.ArrayList;
import java.util.List;

public class Knight extends Piece {
    public Knight(Color color) {
        super(color, PieceType.KNIGHT);
    }

    @Override
    public String getSymbol() {
        return getColor() == Color.WHITE ? "N" : "n";
    }

    @Override
    public List<int[]> getValidMoves(Board board, int row, int col) {
        List<int[]> moves = new ArrayList<>();
        int[][] knightMoves = {
            {-2, -1}, {-2, 1},
            {-1, -2}, {-1, 2},
            {1, -2},  {1, 2},
            {2, -1},  {2, 1}
        };
        
        for (int[] move : knightMoves) {
            int newRow = row + move[0];
            int newCol = col + move[1];
            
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
