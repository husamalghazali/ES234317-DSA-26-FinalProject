/**
 * ES234317-Algorithm and Data Structures
 * Semester Ganjil, 2026/2027
 * Group Capstone Project
 * Group #5
 * 1 - 5026251019 - Alberto Marcelo Payong Dahe Belolu (Bartsdentt)
 * 2 - 5026251121 - Husam Al Ghazali Putra Slamwa (husamalghazali)
 * 3 - 5026251066 - Chandika Daffa Aqil Radhitya (chandikadaffa)
 */

package maze;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Layar permainan. Dibuat oleh MazeGame untuk satu level. */
public final class MazeApp extends JPanel {
    private final GameState game;
    private final Level level;
    private final Runnable onMenu;
    private final TilePanel[][] tiles;
    private final JPanel board;
    private final JLabel movesLabel = new JLabel();
    private final JLabel shiftLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final JPanel shiftChip;
    private final Timer animTimer;
    private Cell hint;
    private Cell explosionCell;
    private boolean exploding = false;
    private Timer explosionTimer;
    private double phase = 0;   // fase animasi: ombak, kapal naik-turun, kilau, ripple hint

    public MazeApp(GameState game, Level level, Runnable onMenu) {
        super(new BorderLayout(16, 16));
        this.game = game;
        this.level = level;
        this.onMenu = onMenu;
        setOpaque(true);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        Maze maze = game.maze();
        tiles = new TilePanel[maze.height()][maze.width()];

        // ----- Header: judul + stat chips + tombol Menu -----
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("MAZE ESCAPE");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("<html><font color='" + Ui.hex(level.accent) + "'><b>"
                + level.label.toUpperCase() + "</b></font><font color='#94a3b8'> \u00b7 Reach the treasure."
                + " Avoid the bombs.</font></html>");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(title);
        titleBox.add(sub);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(chip(movesLabel));
        shiftChip = chip(shiftLabel);
        right.add(shiftChip);
        Ui.RoundButton menuBtn = new Ui.RoundButton("\u2190 Menu", Ui.BTN_GLASS, Color.WHITE);
        menuBtn.addActionListener(e -> onMenu.run());
        right.add(menuBtn);
        bindKey("ESCAPE", "MENU_KEY", onMenu);

        header.add(titleBox, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        // ----- Papan (ukuran petak menyesuaikan layar) -----
        int rows = maze.height();
        int cols = maze.width();
        Dimension screen = GraphicsEnvironment.isHeadless()
                ? new Dimension(1920, 1080) : Toolkit.getDefaultToolkit().getScreenSize();
        int fitH = (int) ((screen.height * 0.88 - 300 - 28 - (rows - 1) * 6) / rows);
        int fitW = (int) ((screen.width * 0.92 - 80 - 28 - (cols - 1) * 6) / cols);
        int tile = Math.max(32, Math.min(level.tile, Math.min(fitH, fitW)));

        board = new Ui.Card(new GridLayout(rows, cols, 6, 6), Ui.GLASS, Ui.GLASS_LINE, 26);
        board.setBorder(new EmptyBorder(14, 14, 14, 14));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                TilePanel t = new TilePanel(r, c);
                t.setPreferredSize(new Dimension(tile, tile));
                tiles[r][c] = t;
                board.add(t);
            }
        }

        // ----- Kontrol: D-pad + legend + aksi -----
        Ui.Card bar = new Ui.Card(new BorderLayout(16, 0), Ui.GLASS, Ui.GLASS_LINE, 24);
        bar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel dpad = new JPanel(new GridLayout(2, 3, 6, 6));
        dpad.setOpaque(false);
        dpad.add(spacer());
        dpad.add(direction("\u25B2", "UP", "W", -1, 0));
        dpad.add(spacer());
        dpad.add(direction("\u25C0", "LEFT", "A", 0, -1));
        dpad.add(direction("\u25BC", "DOWN", "S", 1, 0));
        dpad.add(direction("\u25B6", "RIGHT", "D", 0, 1));

        JLabel legend = new JLabel("<html><center><font color='#94a3b8' size='2'>"
                + "WASD / Arrows<br>H hint &nbsp;&middot;&nbsp; R restart<br>Esc menu</font></center></html>");
        legend.setHorizontalAlignment(SwingConstants.CENTER);

        Ui.RoundButton ask = new Ui.RoundButton("Hint", new Color(245, 158, 11), new Color(30, 20, 0));
        ask.addActionListener(e -> showHint());
        bindKey("H", "HINT_KEY", this::showHint);

        Ui.RoundButton reset = new Ui.RoundButton("Restart", new Color(244, 63, 94), Color.WHITE);
        reset.addActionListener(e -> restartGame());
        bindKey("R", "RESTART_KEY", this::restartGame);

        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 8));
        actions.setOpaque(false);
        actions.add(ask);
        actions.add(reset);

        bar.add(dpad, BorderLayout.WEST);
        bar.add(legend, BorderLayout.CENTER);
        bar.add(actions, BorderLayout.EAST);

        // ----- Status -----
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setForeground(Color.WHITE);
        Ui.Card statusBar = new Ui.Card(new BorderLayout(), Ui.GLASS, Ui.GLASS_LINE, 20);
        statusBar.setBorder(new EmptyBorder(11, 18, 11, 18));
        statusBar.add(statusLabel, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 12));
        south.setOpaque(false);
        south.add(bar, BorderLayout.CENTER);
        south.add(statusBar, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        // Animasi ~25 fps (start/stop otomatis lewat addNotify/removeNotify)
        animTimer = new Timer(40, e -> {
            phase += 0.12;
            board.repaint();
        });

        draw("Sail to the treasure. Arrows / WASD to move, H for a hint.");
    }

    @Override
    public void addNotify() {
        super.addNotify();
        animTimer.start();
    }

    @Override
    public void removeNotify() {
        animTimer.stop();
        stopExplosion();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Ui.paintBackground(g2, getWidth(), getHeight());
        g2.dispose();
    }

    // ===== Helper UI =====

    private static JPanel spacer() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    private static JPanel chip(JLabel label) {
        Ui.Card c = new Ui.Card(new BorderLayout(), Ui.GLASS, Ui.GLASS_LINE, 18);
        c.setBorder(new EmptyBorder(6, 14, 6, 14));
        c.add(label, BorderLayout.CENTER);
        return c;
    }

    private static String stat(String label, String value) {
        return "<html><font color='#94a3b8' size='1'>" + label + "</font><br>"
                + "<font color='#ffffff' size='4'><b>" + value + "</b></font></html>";
    }

    private void bindKey(String keyStroke, String actionName, Runnable task) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyStroke), actionName);
        getActionMap().put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                task.run();
            }
        });
    }

    // ===== Logika UI =====

    private void stopExplosion() {
        if (explosionTimer != null && explosionTimer.isRunning()) {
            explosionTimer.stop();
        }
        exploding = false;
        explosionCell = null;
    }

    private void restartGame() {
        stopExplosion();
        game.reset();
        hint = null;
        draw("Voyage restarted.");
    }

    private void triggerBombExplosion(Cell target) {
        if (exploding) {
            return;
        }
        exploding = true;

        Sound.play("bump.wav");
        explosionCell = target;
        hint = null;
        draw("BOOM! You hit a bomb. Restarting from the start...");

        if (explosionTimer != null && explosionTimer.isRunning()) {
            explosionTimer.stop();
        }
        explosionTimer = new Timer(550, e -> {
            explosionTimer.stop();
            exploding = false;
            explosionCell = null;
            game.reset();
            draw("Exploded! Back at the start.");
        });
        explosionTimer.setRepeats(false);
        explosionTimer.start();
    }

    /** Sel tujuan langkah; kalau di dalam papan tapi wall = bom yang ditabrak. */
    private Cell findHitBomb(Cell from, int dr, int dc) {
        Maze maze = game.maze();
        Cell target = from.offset(dr, dc);
        boolean inside = target.row() >= 0 && target.row() < maze.height()
                && target.col() >= 0 && target.col() < maze.width();
        return inside && !maze.open(target) ? target : null;
    }

    private JButton direction(String label, String key, String altKey, int dr, int dc) {
        Action action = new AbstractAction(label) {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (exploding) {
                    return;
                }
                if (game.won()) {
                    draw("Treasure found! Press Restart to sail again.");
                    return;
                }
                boolean moved = game.move(dr, dc);
                if (moved) {
                    hint = null;
                    Sound.play(game.won() ? "win.wav" : "step.wav");
                    String msg = game.won() ? "Victory! Your ship found the treasure!" : "Smooth sailing...";
                    // [DYNAMIC] baca exitMoved() SEBELUM consumeShift(), karena consume menghapusnya
                    boolean exitDrifted = game.exitMoved();
                    if (game.consumeShift()) {
                        msg = "The sea shifts! Obstacles moved"
                                + (exitDrifted ? " and the treasure drifted!" : "!");
                    }
                    draw(msg);
                } else {
                    Cell hitBomb = findHitBomb(game.player(), dr, dc);
                    if (hitBomb != null) {
                        triggerBombExplosion(hitBomb);
                    } else {
                        Sound.play("bump.wav");
                        draw("Edge of the ocean. Cannot sail further.");
                    }
                }
            }
        };
        Ui.RoundButton btn = new Ui.RoundButton(label, Ui.BTN_GLASS, Color.WHITE);
        btn.setAction(action);
        btn.setText(label);
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setBorder(new EmptyBorder(9, 6, 9, 6));
        btn.setPreferredSize(new Dimension(48, 42));

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(altKey), key);
        getActionMap().put(key, action);
        return btn;
    }

    private void showHint() {
        if (exploding) {
            return;
        }
        if (game.won()) {
            draw("Already at the treasure chest.");
            return;
        }
        try {
            List<Cell> route = game.route();
            hint = route.size() > 1 ? route.get(1) : null;
            draw(hint == null ? "No safe route to the treasure." : "Radar locked. Follow the glowing marker.");
        } catch (UnsupportedOperationException unfinished) {
            draw(String.valueOf(unfinished.getMessage()));
        }
    }

    private void draw(String feedback) {
        Maze maze = game.maze();
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                Cell p = new Cell(r, c);
                Icons.TileType type;
                if (exploding && p.equals(explosionCell)) {
                    type = Icons.TileType.EXPLOSION;
                } else if (p.equals(game.player())) {
                    type = Icons.TileType.SHIP;
                } else if (p.equals(hint)) {
                    type = Icons.TileType.HINT;
                } else if (p.equals(maze.exit())) {
                    type = Icons.TileType.TREASURE;
                } else if (p.equals(maze.start())) {
                    type = Icons.TileType.START;
                } else if (maze.open(p)) {
                    type = Icons.TileType.SEA;
                } else {
                    type = Icons.TileType.BOMB;
                }
                tiles[r][c].setTileType(type);
            }
        }
        // [DYNAMIC] tampilkan countdown pergeseran bila mode dinamis aktif
        movesLabel.setText(stat("MOVES", String.valueOf(game.moves())));
        shiftLabel.setText(stat("SHIFT IN", String.valueOf(game.movesUntilShift())));
        shiftChip.setVisible(game.dynamic());

        Color dot = game.won() ? Ui.TEXT_WIN
                : (exploding || feedback.startsWith("Exploded")) ? Ui.TEXT_BOOM
                : feedback.startsWith("The sea shifts") ? Ui.TEXT_SHIFT : Ui.ACCENT;
        statusLabel.setText("<html><font color='" + Ui.hex(dot) + "'>&#9679;</font>&nbsp;&nbsp;"
                + "<font color='#e2e8f0'>" + feedback + "</font></html>");
    }

    /** Petak: delegasi gambar ke Icons.paintTile. */
    private final class TilePanel extends JPanel {
        private Icons.TileType type = Icons.TileType.SEA;
        private final double waveOffset;

        TilePanel(int row, int col) {
            setOpaque(false);
            waveOffset = row * 0.7 + col * 0.5;
        }

        void setTileType(Icons.TileType type) {
            this.type = type;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.paintTile(g2, type, getWidth(), getHeight(), phase, waveOffset);
            g2.dispose();
        }
    }

    /** Titik masuk lama tetap jalan: membuka menu awal. */
    public static void main(String[] args) {
        MazeGame.main(args);
    }
}
