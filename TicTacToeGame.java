import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * TicTacToeGame.java  -  Main file. Run this.
 *
 * DSA CONCEPTS USED (summary of all files):
 *   1. 2D Array           -> Board grid                  (Board.java)
 *   2. Linear Search      -> Win checking, threat scan   (Board.java, Bot.java)
 *   3. Singly Linked List -> Nodes inside MoveStack      (MoveStack.java)
 *   4. Stack (LIFO)       -> Move history / Undo         (MoveStack.java)
 *   5. Bubble Sort        -> Rank moves by score (Medium)(Bot.java)
 *   6. Game Tree          -> Minimax recursion (Hard)    (Bot.java)
 *   7. Hash Table         -> Remembers solved boards,
 *                            hash function + linear probing (HashTable.java)
 */
public class TicTacToeGame extends JFrame {

    // -- Colour palette (dark premium theme) ----------------------------------
    private static final Color BG         = new Color(13,  17,  23);
    private static final Color PANEL_BG   = new Color(22,  27,  34);
    private static final Color CELL_BG    = new Color(30,  37,  48);
    private static final Color CELL_HOVER = new Color(40,  50,  65);
    private static final Color X_COLOR    = new Color(88, 166, 255);  // blue
    private static final Color O_COLOR    = new Color(255, 123, 114); // red-pink
    private static final Color ACCENT     = new Color(56, 189, 248);
    private static final Color TEXT_MAIN  = new Color(230, 237, 243);
    private static final Color TEXT_DIM   = new Color(125, 133, 144);
    private static final Color WIN_GLOW   = new Color(56, 189, 248, 60);

    // -- Ego-hurt loss messages (shown when human loses) -----------------------
    private static final String[] LOSS_MSGS = {
        "That was embarrassing. Try again?",
        "The bot doesn't even feel bad for you.",
        "My grandma plays better. REMATCH!",
        "Absolutely cooked. You sure you want to quit?",
        "Bro... just one more game. Redeem yourself.",
        "The bot used 0.001% of its brain. Ouch.",
        "You're not leaving like this, are you?",
        "Even the bot felt that was too easy.",
        "Surrendering already? Pathetic.",
        "Bot: 1. Your ego: 0."
    };

    // -- State -----------------------------------------------------------------
    private Board      board;
    private Bot        bot;
    private MoveStack  moveStack;   // DSA: Stack for undo
    private char       humanMark  = 'X';
    private char       botMark    = 'O';
    private boolean    gameOver   = false;
    private boolean    humanTurn  = true;
    private int        humanScore = 0;
    private int        botScore   = 0;
    private int        draws      = 0;
    private Bot.Difficulty currentDifficulty = Bot.Difficulty.MEDIUM;

    // -- UI components ---------------------------------------------------------
    private CellButton[][] cells;
    private JLabel  statusLabel;
    private JLabel  humanScoreLabel;
    private JLabel  botScoreLabel;
    private JLabel  drawsLabel;
    private JButton undoButton;
    private JButton resetButton;
    private JPanel  boardPanel;
    private JPanel  diffPanel;

    // -- Winning cells (highlighted after game ends) ---------------------------
    private int[][] winningCells = null;

    // -------------------------------------------------------------------------
    //  CONSTRUCTOR
    // -------------------------------------------------------------------------
    public TicTacToeGame() {
        board     = new Board();
        bot       = new Bot(botMark, humanMark, currentDifficulty);
        moveStack = new MoveStack();

        setTitle("Tic-Tac-Toe vs Bot");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        buildUI();

        pack();
        setLocationRelativeTo(null);
    }

    // -------------------------------------------------------------------------
    //  UI BUILDER
    // -------------------------------------------------------------------------
    private void buildUI() {
        add(buildHeader(),   BorderLayout.NORTH);
        add(buildCenter(),   BorderLayout.CENTER);
        add(buildFooter(),   BorderLayout.SOUTH);
    }

    // -- Header: title + scores ------------------------------------------------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_BG);
        header.setBorder(new EmptyBorder(18, 24, 14, 24));

        JLabel title = new JLabel("TIC-TAC-TOE", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_MAIN);

        JLabel sub = new JLabel("You vs Bot", JLabel.CENTER);
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(TEXT_DIM);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(sub);

        // Score row
        humanScoreLabel = scoreLabel("YOU", "0", X_COLOR);
        botScoreLabel   = scoreLabel("BOT", "0", O_COLOR);
        drawsLabel      = scoreLabel("DRAW", "0", TEXT_DIM);

        JPanel scoreRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
        scoreRow.setOpaque(false);
        scoreRow.add(humanScoreLabel);
        scoreRow.add(drawsLabel);
        scoreRow.add(botScoreLabel);

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(scoreRow,   BorderLayout.SOUTH);
        return header;
    }

    private JLabel scoreLabel(String who, String val, Color color) {
        JLabel lbl = new JLabel("<html><center><span style='font-size:9px;color:#7d8590'>"
                + who + "</span><br><span style='font-size:22px;font-weight:bold;color:"
                + toHex(color) + "'>" + val + "</span></center></html>", JLabel.CENTER);
        lbl.setPreferredSize(new Dimension(72, 48));
        return lbl;
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private void refreshScores() {
        humanScoreLabel.setText("<html><center><span style='font-size:9px;color:#7d8590'>YOU</span>"
                + "<br><span style='font-size:22px;font-weight:bold;color:" + toHex(X_COLOR) + "'>"
                + humanScore + "</span></center></html>");
        botScoreLabel.setText("<html><center><span style='font-size:9px;color:#7d8590'>BOT</span>"
                + "<br><span style='font-size:22px;font-weight:bold;color:" + toHex(O_COLOR) + "'>"
                + botScore + "</span></center></html>");
        drawsLabel.setText("<html><center><span style='font-size:9px;color:#7d8590'>DRAW</span>"
                + "<br><span style='font-size:22px;font-weight:bold;color:#7d8590'>"
                + draws + "</span></center></html>");
    }

    // -- Center: difficulty tabs + board --------------------------------------
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(16, 24, 8, 24));

        center.add(buildDifficultyTabs(), BorderLayout.NORTH);
        center.add(buildBoard(),          BorderLayout.CENTER);
        center.add(buildStatus(),         BorderLayout.SOUTH);

        return center;
    }

    private JPanel buildDifficultyTabs() {
        diffPanel = new JPanel(new GridLayout(1, 3, 6, 0));
        diffPanel.setOpaque(false);

        String[] labels = { "EASY", "MEDIUM", "HARD" };
        Bot.Difficulty[] diffs = { Bot.Difficulty.EASY, Bot.Difficulty.MEDIUM, Bot.Difficulty.HARD };

        for (int i = 0; i < 3; i++) {
            final Bot.Difficulty d = diffs[i];
            final String lbl = labels[i];
            JButton btn = new JButton(lbl) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    boolean active = (d == currentDifficulty);
                    g2.setColor(active ? ACCENT : CELL_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.setColor(active ? BG : TEXT_DIM);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(lbl,
                        (getWidth() - fm.stringWidth(lbl)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            btn.setPreferredSize(new Dimension(0, 32));
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                if (!gameOver && !humanTurn) return; // mid-bot-move
                currentDifficulty = d;
                bot.setDifficulty(d);
                diffPanel.repaint();
                resetGame();
            });
            diffPanel.add(btn);
        }
        return diffPanel;
    }

    private JPanel buildBoard() {
        boardPanel = new JPanel(new GridLayout(3, 3, 8, 8));
        boardPanel.setBackground(BG);
        boardPanel.setBorder(new EmptyBorder(4, 0, 4, 0));
        cells = new CellButton[3][3];

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                CellButton cb = new CellButton(r, c);
                cells[r][c] = cb;
                boardPanel.add(cb);
            }
        }
        return boardPanel;
    }

    private JPanel buildStatus() {
        statusLabel = new JLabel("Your turn - place X", JLabel.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        statusLabel.setForeground(TEXT_DIM);
        statusLabel.setBorder(new EmptyBorder(4, 0, 0, 0));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(statusLabel, BorderLayout.CENTER);
        return p;
    }

    // -- Footer: undo + new game -----------------------------------------------
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new GridLayout(1, 2, 10, 0));
        footer.setBackground(BG);
        footer.setBorder(new EmptyBorder(8, 24, 20, 24));

        undoButton  = styledButton("Undo",     CELL_BG,   TEXT_MAIN);
        resetButton = styledButton("New Game",   ACCENT,    BG);

        undoButton.addActionListener(e  -> undoMove());
        resetButton.addActionListener(e -> resetGame());

        footer.add(undoButton);
        footer.add(resetButton);
        return footer;
    }

    private JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setFont(getFont());
                g2.setColor(fg);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(text,
                    (getWidth() - fm.stringWidth(text)) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(0, 42));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // -------------------------------------------------------------------------
    //  CUSTOM CELL BUTTON
    // -------------------------------------------------------------------------
    private class CellButton extends JButton {
        int row, col;
        boolean hovered = false;

        CellButton(int row, int col) {
            this.row = row;
            this.col = col;
            setPreferredSize(new Dimension(110, 110));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
                public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
            });

            addActionListener(e -> handleCellClick(row, col));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            boolean isWinCell = isWinningCell(row, col);
            Color bg = isWinCell ? new Color(30, 60, 80) : (hovered && isEnabled() ? CELL_HOVER : CELL_BG);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            // Win glow
            if (isWinCell) {
                g2.setColor(WIN_GLOW);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }

            // Draw X or O
            char mark = board.getCell(row, col);
            if (mark == 'X') {
                drawX(g2);
            } else if (mark == 'O') {
                drawO(g2);
            }

            g2.dispose();
        }

        private void drawX(Graphics2D g2) {
            g2.setColor(X_COLOR);
            g2.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = 26;
            g2.drawLine(pad, pad, getWidth()-pad, getHeight()-pad);
            g2.drawLine(getWidth()-pad, pad, pad, getHeight()-pad);
        }

        private void drawO(Graphics2D g2) {
            g2.setColor(O_COLOR);
            g2.setStroke(new BasicStroke(5.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = 22;
            g2.drawOval(pad, pad, getWidth()-pad*2, getHeight()-pad*2);
        }
    }

    private boolean isWinningCell(int r, int c) {
        if (winningCells == null) return false;
        for (int[] wc : winningCells)
            if (wc[0] == r && wc[1] == c) return true;
        return false;
    }

    // -------------------------------------------------------------------------
    //  GAME LOGIC
    // -------------------------------------------------------------------------
    private void handleCellClick(int row, int col) {
        if (gameOver || !humanTurn) return;
        if (board.getCell(row, col) != Board.EMPTY) return;

        // Human move
        board.placeMove(row, col, humanMark);
        moveStack.push(row, col, humanMark);  // DSA: push to stack
        cells[row][col].repaint();
        humanTurn = false;

        if (checkEndGame()) return;

        // Bot's turn (slight delay so it feels natural)
        statusLabel.setText("Bot is thinking...");
        statusLabel.setForeground(O_COLOR);
        disableBoard();

        Timer delay = new Timer(400, e -> {
            int[] botMove = bot.chooseMove(board);
            if (botMove != null) {
                board.placeMove(botMove[0], botMove[1], botMark);
                moveStack.push(botMove[0], botMove[1], botMark); // DSA: push
                cells[botMove[0]][botMove[1]].repaint();
            }
            humanTurn = true;
            enableBoard();
            if (!checkEndGame()) {
                statusLabel.setText("Your turn - place X");
                statusLabel.setForeground(TEXT_DIM);
            }
        });
        delay.setRepeats(false);
        delay.start();
    }

    /**
     * Check if the game has ended. Returns true if over.
     * Uses DSA Linear Search from Board.checkWinner()
     */
    private boolean checkEndGame() {
        char winner = board.checkWinner();
        if (winner != Board.EMPTY) {
            gameOver = true;
            winningCells = findWinningCells(winner);
            repaintAll();
            if (winner == humanMark) {
                humanScore++;
                statusLabel.setText("You win! Well done.");
                statusLabel.setForeground(X_COLOR);
            } else {
                botScore++;
                refreshScores();
                showEgoHurtDialog();
            }
            refreshScores();
            disableBoard();
            return true;
        }
        if (board.isFull()) {
            gameOver = true;
            draws++;
            statusLabel.setText("It's a draw!");
            statusLabel.setForeground(ACCENT);
            refreshScores();
            return true;
        }
        return false;
    }

    /** Linear search over all win patterns to find which 3 cells won */
    private int[][] findWinningCells(char mark) {
        int[][][] patterns = {
            {{0,0},{0,1},{0,2}}, {{1,0},{1,1},{1,2}}, {{2,0},{2,1},{2,2}}, // rows
            {{0,0},{1,0},{2,0}}, {{0,1},{1,1},{2,1}}, {{0,2},{1,2},{2,2}}, // cols
            {{0,0},{1,1},{2,2}}, {{0,2},{1,1},{2,0}}                        // diags
        };
        for (int[][] pattern : patterns) {
            if (board.getCell(pattern[0][0], pattern[0][1]) == mark &&
                board.getCell(pattern[1][0], pattern[1][1]) == mark &&
                board.getCell(pattern[2][0], pattern[2][1]) == mark) {
                return pattern;
            }
        }
        return null;
    }

    /** Pop 2 moves off the stack (bot + human) to undo the last turn */
    private void undoMove() {
        if (moveStack.size() < 2 || gameOver) return;

        // Pop bot's move (DSA: Stack pop)
        int[] botMove = moveStack.pop();
        if (botMove != null) board.undoMove(botMove[0], botMove[1]);

        // Pop human's move (DSA: Stack pop)
        int[] humanMove = moveStack.pop();
        if (humanMove != null) board.undoMove(humanMove[0], humanMove[1]);

        winningCells = null;
        gameOver     = false;
        humanTurn    = true;
        repaintAll();
        enableBoard();
        statusLabel.setText("Your turn - place X");
        statusLabel.setForeground(TEXT_DIM);
    }

    private void resetGame() {
        board.reset();
        moveStack.clear();   // DSA: clear stack
        gameOver     = false;
        humanTurn    = true;
        winningCells = null;
        repaintAll();
        enableBoard();
        statusLabel.setText("Your turn - place X");
        statusLabel.setForeground(TEXT_DIM);
    }

    // -- Ego-hurt popup --------------------------------------------------------
    private void showEgoHurtDialog() {
        String msg = LOSS_MSGS[(int)(Math.random() * LOSS_MSGS.length)];
        statusLabel.setText("Bot wins! " + msg);
        statusLabel.setForeground(O_COLOR);

        // Custom dialog
        JDialog dialog = new JDialog(this, "Ouch.", true);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0,0,0,0));

        JPanel panel = new JPanel(new BorderLayout(0, 16)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PANEL_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(O_COLOR.darker());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(28, 32, 24, 32));

        JLabel icon = new JLabel("BOT WINS", JLabel.CENTER);
        icon.setFont(new Font("SansSerif", Font.BOLD, 26));
        icon.setForeground(O_COLOR);

        JLabel msgLabel = new JLabel("<html><center>" + msg + "</center></html>", JLabel.CENTER);
        msgLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        msgLabel.setForeground(TEXT_MAIN);
        msgLabel.setPreferredSize(new Dimension(260, 60));

        JButton rematch = styledButton("REMATCH", ACCENT, BG);
        rematch.setPreferredSize(new Dimension(200, 44));
        rematch.addActionListener(e -> { dialog.dispose(); resetGame(); });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(rematch);

        panel.add(icon,     BorderLayout.NORTH);
        panel.add(msgLabel, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // -- Board enable/disable helpers ------------------------------------------
    private void enableBoard() {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                cells[r][c].setEnabled(board.getCell(r, c) == Board.EMPTY);
    }

    private void disableBoard() {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                cells[r][c].setEnabled(false);
    }

    private void repaintAll() {
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                cells[r][c].repaint();
    }

    // -------------------------------------------------------------------------
    //  MAIN ENTRY POINT
    // -------------------------------------------------------------------------
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new TicTacToeGame().setVisible(true));
    }
}
