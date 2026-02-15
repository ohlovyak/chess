package com.example.chess;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Board board = new Board();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Simple Java Chess (kings only for now).");
        System.out.println("Enter moves in format e2e4, or 'quit' to exit.");

        Color toMove = Color.WHITE;

        while (true) {
            board.print();
            System.out.print(toMove + " to move > ");
            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("quit")) {
                System.out.println("Goodbye!");
                break;
            }

            if (input.length() != 4) {
                System.out.println("Invalid move format. Use e2e4.");
                continue;
            }

            int fromCol = input.charAt(0) - 'a';
            int fromRow = 8 - Character.getNumericValue(input.charAt(1));
            int toCol = input.charAt(2) - 'a';
            int toRow = 8 - Character.getNumericValue(input.charAt(3));

            if (!isOnBoard(fromRow, fromCol) || !isOnBoard(toRow, toCol)) {
                System.out.println("Move out of board bounds.");
                continue;
            }

            Piece piece = board.getPiece(fromRow, fromCol);
            if (piece == null) {
                System.out.println("No piece at source square.");
                continue;
            }

            if (piece.getColor() != toMove) {
                System.out.println("It's " + toMove + " turn.");
                continue;
            }

            // For now, no rules checking – just move the piece.
            board.move(fromRow, fromCol, toRow, toCol);
            toMove = (toMove == Color.WHITE) ? Color.BLACK : Color.WHITE;
        }
    }

    private static boolean isOnBoard(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
}

