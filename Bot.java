import java.util.Random;

/**
 * Bot.java
 *
 * DSA CONCEPTS USED:
 *  5. Linear Search      - scan every empty cell for winning/blocking moves (Medium)
 *  6. Bubble Sort        - sort the scored moves so the best one is first (Medium)
 *  7. Game Tree          - Minimax explores every possible future board like a
 *                          decision tree, using recursion (Hard)
 *  8. Hash Table         - remembers boards already solved, with a hash function
 *                          and linear probing for collisions (Hard) - HashTable.java
 */
public class Bot {

    public enum Difficulty { EASY, MEDIUM, HARD }

    private char botMark;    // the bot's symbol  ('O')
    private char humanMark;  // the human's symbol ('X')
    private Difficulty level;
    private Random random;
    private HashTable memory = new HashTable();   // DSA: Hash Table

    public Bot(char botMark, char humanMark, Difficulty level) {
        this.botMark   = botMark;
        this.humanMark = humanMark;
        this.level     = level;
        this.random    = new Random();
    }

    public void setDifficulty(Difficulty level) { this.level = level; }

    // -- PUBLIC: pick a move ---------------------------------------------------
    /**
     * Returns int[]{row, col} for the bot's chosen cell.
     * Routes to the right algorithm based on difficulty.
     */
    public int[] chooseMove(Board board) {
        switch (level) {
            case EASY:   return easyMove(board);
            case MEDIUM: return mediumMove(board);
            case HARD:   return hardMove(board);
            default:     return easyMove(board);
        }
    }

    // -- EASY: random empty cell -----------------------------------------------
    private int[] easyMove(Board board) {
        // collect all empty cells
        int[][] empties = new int[9][2];
        int count = 0;
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                if (board.getCell(r, c) == Board.EMPTY)
                    empties[count++] = new int[]{r, c};

        if (count == 0) return null;
        return empties[random.nextInt(count)];
    }

    // -- MEDIUM: score moves, bubble-sort, pick best ---------------------------
    /**
     * DSA: Bubble Sort
     * Each empty cell gets a score:
     *   +10  = this cell wins the game for the bot
     *   +5   = this cell blocks a human win (threat)
     *   +1   = random filler
     * Bubble sort rearranges the scored moves so the highest score is first.
     */
    private int[] mediumMove(Board board) {
        int[][] moves  = new int[9][2];
        int[]   scores = new int[9];
        int count = 0;

        // -- Linear Search: score each empty cell -----------------------------
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board.getCell(r, c) != Board.EMPTY) continue;

                // Try placing bot mark
                board.placeMove(r, c, botMark);
                if (board.checkWinner() == botMark) {
                    board.undoMove(r, c);
                    scores[count] = 10; // winning move!
                } else {
                    board.undoMove(r, c);
                    // Try placing human mark (block threat)
                    board.placeMove(r, c, humanMark);
                    if (board.checkWinner() == humanMark) {
                        board.undoMove(r, c);
                        scores[count] = 5; // blocking move
                    } else {
                        board.undoMove(r, c);
                        scores[count] = 1; // neutral
                    }
                }
                moves[count][0] = r;
                moves[count][1] = c;
                count++;
            }
        }

        // -- Bubble Sort: sort moves by score descending -----------------------
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (scores[j] < scores[j + 1]) {
                    // swap scores
                    int tempScore = scores[j];
                    scores[j]     = scores[j + 1];
                    scores[j + 1] = tempScore;
                    // swap moves
                    int[] tempMove = moves[j];
                    moves[j]       = moves[j + 1];
                    moves[j + 1]   = tempMove;
                }
            }
        }

        if (count == 0) return null;

        // If there are ties at the top score, pick randomly among them
        int topScore = scores[0];
        int tieCount = 0;
        for (int i = 0; i < count; i++)
            if (scores[i] == topScore) tieCount++;

        return moves[random.nextInt(tieCount)];
    }

    // -- HARD: Minimax (Game Tree) ---------------------------------------------
    /**
     * DSA: Game Tree traversal using recursion.
     * The bot imagines EVERY possible sequence of moves as a tree:
     *   - Root = current board
     *   - Each child = one possible move
     *   - Leaves = game-over states (scored +10, -10, or 0)
     * Minimax picks the branch that leads to the best guaranteed outcome.
     * This makes HARD mode truly unbeatable.
     */
    private int[] hardMove(Board board) {
        memory.clear();   // fresh memory for each new decision
        int bestScore = Integer.MIN_VALUE;
        int bestRow   = -1;
        int bestCol   = -1;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board.getCell(r, c) != Board.EMPTY) continue;

                board.placeMove(r, c, botMark);
                int score = minimax(board, 0, false); // false = human's turn
                board.undoMove(r, c);

                if (score > bestScore) {
                    bestScore = score;
                    bestRow   = r;
                    bestCol   = c;
                }
            }
        }
        return new int[]{bestRow, bestCol};
    }

    /**
     * Recursive Minimax function.
     * isMaximizing = true  means it's the bot's turn (wants highest score)
     * isMaximizing = false means it's the human's turn (wants lowest score)
     * depth is used to prefer faster wins (smaller depth = quicker victory)
     */
    private int minimax(Board board, int depth, boolean isMaximizing) {
        // DSA: Hash Table lookup - have we already solved this exact board?
        int key = boardKey(board);
        if (memory.contains(key)) return memory.get(key);

        int result = minimaxSearch(board, depth, isMaximizing);
        memory.put(key, result);   // remember it for next time
        return result;
    }

    /**
     * Turns the board into ONE number (the hash key).
     * Each cell is a digit in base 3: empty = 0, bot = 1, human = 2.
     * Every different board gives a different number (0 to 19682).
     */
    private int boardKey(Board board) {
        int key = 0;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int digit = 0;
                if (board.getCell(r, c) == botMark)   digit = 1;
                if (board.getCell(r, c) == humanMark) digit = 2;
                key = key * 3 + digit;
            }
        }
        return key;
    }

    /** The real minimax work (called only when the board is not in memory) */
    private int minimaxSearch(Board board, int depth, boolean isMaximizing) {
        char winner = board.checkWinner();

        // -- Base cases (leaves of the game tree) -----------------------------
        if (winner == botMark)   return 10 - depth; // bot wins
        if (winner == humanMark) return depth - 10; // human wins
        if (board.isFull())      return 0;           // draw

        if (isMaximizing) {
            // Bot picks the move with the MAXIMUM score
            int best = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board.getCell(r, c) != Board.EMPTY) continue;
                    board.placeMove(r, c, botMark);
                    best = Math.max(best, minimax(board, depth + 1, false));
                    board.undoMove(r, c);
                }
            }
            return best;
        } else {
            // Human picks the move with the MINIMUM score
            int best = Integer.MAX_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board.getCell(r, c) != Board.EMPTY) continue;
                    board.placeMove(r, c, humanMark);
                    best = Math.min(best, minimax(board, depth + 1, true));
                    board.undoMove(r, c);
                }
            }
            return best;
        }
    }
}
