package com.example.chess;

import java.util.List;

public abstract class Piece {
    private final Color color;
    private final PieceType type;

    protected Piece(Color color, PieceType type) {
        this.color = color;
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public PieceType getType() {
        return type;
    }

    public abstract String getSymbol();
    
    public abstract List<int[]> getValidMoves(Board board, int row, int col);
    
    public String getImagePath() {
        String colorChar = color == Color.WHITE ? "w" : "b";
        String pieceName = type.name().toLowerCase();
        return "pieces-basic-svg/" + pieceName + "-" + colorChar + ".svg";
    }
}

