/**
 * Board.java
 *
 * DSA CONCEPTS USED:
 *  1. 2D Array  - stores the 3x3 game board
 *  2. Linear Search - scans rows, columns, diagonals to check winner
 */
public class Board {

    // -- DSA: 2D Array (the game board) --------------------------------------
    private char[][] grid;
    public static final int SIZE = 3;
    public static final char EMPTY = '-';

    public Board() {
        grid = new char[SIZE][SIZE];
        reset();
    }

    /** Fill every cell with the EMPTY marker */
    public void reset() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                grid[r][c] = EMPTY;
    }

    /** Returns the char at a given cell */
    public char getCell(int row, int col) {
        return grid[row][col];
    }

    /** Place a mark if the cell is empty. Returns true if successful. */
    public boolean placeMove(int row, int col, char mark) {
        if (grid[row][col] == EMPTY) {
            grid[row][col] = mark;
            return true;
        }
        return false;
    }

    /** Remove a mark (used by minimax to undo a hypothetical move) */
    public void undoMove(int row, int col) {
        grid[row][col] = EMPTY;
    }

    // -- DSA: Linear Search ---------------------------------------------------
    /**
     * Checks every row, column, and diagonal for three-in-a-row.
     * This is a LINEAR SEARCH through all win conditions.
     * Returns the winner's char, or EMPTY if no winner yet.
     */
    public char checkWinner() {
        // Search rows
        for (int r = 0; r < SIZE; r++) {
            if (grid[r][0] != EMPTY &&
                grid[r][0] == grid[r][1] &&
                grid[r][1] == grid[r][2]) {
                return grid[r][0];
            }
        }
        // Search columns
        for (int c = 0; c < SIZE; c++) {
            if (grid[0][c] != EMPTY &&
                grid[0][c] == grid[1][c] &&
                grid[1][c] == grid[2][c]) {
                return grid[0][c];
            }
        }
        // Search diagonals
        if (grid[0][0] != EMPTY &&
            grid[0][0] == grid[1][1] &&
            grid[1][1] == grid[2][2]) {
            return grid[0][0];
        }
        if (grid[0][2] != EMPTY &&
            grid[0][2] == grid[1][1] &&
            grid[1][1] == grid[2][0]) {
            return grid[0][2];
        }
        return EMPTY; // no winner
    }

    /** True if no EMPTY cells remain (draw check) */
    public boolean isFull() {
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (grid[r][c] == EMPTY) return false;
        return true;
    }

    public boolean isGameOver() {
        return checkWinner() != EMPTY || isFull();
    }

    /** Count empty cells remaining */
    public int emptyCellCount() {
        int count = 0;
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                if (grid[r][c] == EMPTY) count++;
        return count;
    }
}
