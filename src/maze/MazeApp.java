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
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");
    private final GameState game;
    private final TilePanel[][] tiles;
    private final JLabel movesLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private Cell hint;
    private Cell explosionCell;
    private boolean exploding = false;
    private Timer explosionTimer;

    // Palet warna tema samudra modern
    private static final Color BG_DARK = new Color(15, 23, 42);
    private static final Color PANEL_CARD = new Color(30, 41, 59);
    private static final Color SEA_LIGHT = new Color(224, 242, 254);
    private static final Color SEA_WAVE = new Color(186, 230, 253);
    private static final Color BOMB_BG = new Color(51, 65, 85);
    private static final Color HINT_BG = new Color(254, 240, 138);
    private static final Color EXIT_BG = new Color(254, 249, 195);
    private static final Color START_BG = new Color(219, 234, 254);
    private static final Color EXPLOSION_BG = new Color(254, 215, 170);

    public MazeApp(GameState game) {
        super(new BorderLayout(12, 12));
        this.game = game;
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        Maze maze = game.maze();
        tiles = new TilePanel[maze.height()][maze.width()];

        // Panel grid labirin
        JPanel grid = new JPanel(new GridLayout(maze.height(), maze.width(), 4, 4));
        grid.setBackground(BG_DARK);
        grid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 2, true),
                new EmptyBorder(8, 8, 8, 8)
        ));

        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                TilePanel tile = new TilePanel();
                tile.setPreferredSize(new Dimension(56, 56));
                tiles[r][c] = tile;
                grid.add(tile);
            }
        }

        // Panel atas (Kontrol)
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        bar.setBackground(PANEL_CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));

        direction(bar, "▲ Up", "UP", "W", -1, 0);
        direction(bar, "▼ Down", "DOWN", "S", 1, 0);
        direction(bar, "◀ Left", "LEFT", "A", 0, -1);
        direction(bar, "▶ Right", "RIGHT", "D", 0, 1);

        bar.add(Box.createHorizontalStrut(8));

        JButton ask = createStyledButton("💡 Hint", new Color(234, 179, 8), Color.BLACK);
        ask.addActionListener(e -> showHint());
        bar.add(ask);
        bindKey("H", "HINT_KEY", this::showHint);

        JButton reset = createStyledButton("↻ Restart", new Color(239, 68, 68), Color.WHITE);
        reset.addActionListener(e -> restartGame());
        bar.add(reset);
        bindKey("R", "RESTART_KEY", this::restartGame);

        // Panel bawah (HUD Status & Moves)
        JPanel statusBar = new JPanel(new BorderLayout(10, 0));
        statusBar.setBackground(PANEL_CARD);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));

        movesLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        movesLabel.setForeground(new Color(56, 189, 248));

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setForeground(new Color(226, 232, 240));
        statusLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        statusBar.add(movesLabel, BorderLayout.WEST);
        statusBar.add(statusLabel, BorderLayout.CENTER);

        add(bar, BorderLayout.NORTH);
        add(grid, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        draw("Sail the ship to the treasure! (Arrows / WASD)");
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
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
        draw("💥 BOOM! Hit a bomb! Restarting to start...");

        if (explosionTimer != null && explosionTimer.isRunning()) {
            explosionTimer.stop();
        }
        explosionTimer = new Timer(550, e -> {
            explosionTimer.stop();
            exploding = false;
            explosionCell = null;
            game.reset();
            draw("💥 Exploded! Back at the start.");
        });
        explosionTimer.setRepeats(false);
        explosionTimer.start();
    }

    private Cell findHitBomb(Cell from, int dr, int dc) {
        Maze maze = game.maze();
        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                Cell candidate = new Cell(r, c);
                if (!maze.open(candidate) && isAdjacentStep(from, candidate, dr, dc)) {
                    return candidate;
                }
            }
        }
        return null;
    }

    private boolean isAdjacentStep(Cell from, Cell candidate, int dr, int dc) {
        for (int r = 0; r < game.maze().height(); r++) {
            for (int c = 0; c < game.maze().width(); c++) {
                Cell origin = new Cell(r, c);
                if (origin.equals(from)) {
                    int targetR = r + dr;
                    int targetC = c + dc;
                    return candidate.equals(new Cell(targetR, targetC));
                }
            }
        }
        return false;
    }

    private void direction(JPanel bar, String label, String key, String altKey, int dr, int dc) {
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
                    String msg = game.won() ? "🎉 Victory! Ship found the treasure!" : "Smooth sailing...";
                    // [DYNAMIC] baca exitMoved() SEBELUM consumeShift(), karena consume menghapusnya
                    boolean exitDrifted = game.exitMoved();
                    if (game.consumeShift()) {
                        msg = "🌀 The sea shifts! Obstacles moved"
                                + (exitDrifted ? " and the treasure drifted!" : "!");
                    }
                    draw(msg);
                } else {
                    Cell hitBomb = findHitBomb(game.player(), dr, dc);
                    if (hitBomb != null) {
                        triggerBombExplosion(hitBomb);
                    } else {
                        Sound.play("bump.wav");
                        draw("🌊 Edge of the ocean! Cannot sail further.");
                    }
                }
            }
        };
        JButton btn = createStyledButton(label, new Color(51, 65, 85), Color.WHITE);
        btn.setAction(action);
        btn.setText(label);
        bar.add(btn);

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), key);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(altKey), key);
        getActionMap().put(key, action);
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
            draw(hint == null ? "No safe route to the treasure." : "Radar locked! Follow the glowing marker.");
        } catch (UnsupportedOperationException unfinished) {
            draw(unfinished.getMessage());
        }
    }

    private void draw(String feedback) {
        Maze maze = game.maze();
        for (int r = 0; r < tiles.length; r++) {
            for (int c = 0; c < tiles[r].length; c++) {
                Cell p = new Cell(r, c);
                TileType type;
                if (exploding && p.equals(explosionCell)) {
                    type = TileType.EXPLOSION;
                } else if (p.equals(game.player())) {
                    type = TileType.SHIP;
                } else if (p.equals(hint)) {
                    type = TileType.HINT;
                } else if (p.equals(maze.exit())) {
                    type = TileType.TREASURE;
                } else if (p.equals(maze.start())) {
                    type = TileType.START;
                } else if (maze.open(p)) {
                    type = TileType.SEA;
                } else {
                    type = TileType.BOMB;
                }
                tiles[r][c].setTileType(type);
            }
        }
        // [DYNAMIC] tampilkan countdown pergeseran bila mode dinamis aktif
        movesLabel.setText("⚓ Moves: " + game.moves()
                + (game.dynamic() ? "  |  🌀 Shift in: " + game.movesUntilShift() : ""));
        statusLabel.setText(feedback);
    }

    private enum TileType {
        SEA, BOMB, SHIP, TREASURE, START, HINT, EXPLOSION
    }

    /** Custom panel untuk menggambar vektor Kapal, Bom kecil, Peti Harta Karun, dan Ledakan */
    private static final class TilePanel extends JPanel {
        private TileType type = TileType.SEA;

        TilePanel() {
            setOpaque(false);
        }

        void setTileType(TileType type) {
            this.type = type;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // 1. Background petak dengan sudut membulat
            Color bg = switch (type) {
                case BOMB -> BOMB_BG;
                case HINT -> HINT_BG;
                case TREASURE -> EXIT_BG;
                case START -> START_BG;
                case EXPLOSION -> EXPLOSION_BG;
                default -> SEA_LIGHT;
            };
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            // Efek gelombang air tipis untuk petak laut
            if (type == TileType.SEA || type == TileType.SHIP || type == TileType.HINT || type == TileType.START) {
                g2.setColor(SEA_WAVE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawArc(w / 5, h / 2, w / 3, h / 5, 0, 180);
                g2.drawArc(w / 2, h * 2 / 3, w / 3, h / 5, 0, 180);
            }

            // 2. Gambar ikon sesuai tipe petak
            switch (type) {
                case SHIP -> drawShip(g2, w, h);
                case BOMB -> drawBomb(g2, w, h);
                case TREASURE -> drawTreasureChest(g2, w, h);
                case START -> drawPortMarker(g2, w, h);
                case HINT -> drawHintBeacon(g2, w, h);
                case EXPLOSION -> drawExplosion(g2, w, h);
                case SEA -> { /* Sudah tergambar air */ }
            }

            g2.dispose();
        }

        private void drawShip(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2 + 1;
            double s = Math.min(w, h) / 48.0; // Faktor skala agar proporsional dengan ukuran petak

            // Tiang layar
            g2.setColor(new Color(120, 53, 15));
            g2.fillRect(cx - (int) Math.round(2 * s), cy - (int) Math.round(23 * s),
                    Math.max(3, (int) Math.round(4 * s)), (int) Math.round(30 * s));

            // Layar utama (putih)
            Path2D sail = new Path2D.Double();
            sail.moveTo(cx + 2 * s, cy - 22 * s);
            sail.lineTo(cx + 21 * s, cy + 2 * s);
            sail.lineTo(cx + 2 * s, cy + 2 * s);
            sail.closePath();
            g2.setColor(Color.WHITE);
            g2.fill(sail);
            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(sail);

            // Layar kecil depan (merah)
            Path2D jib = new Path2D.Double();
            jib.moveTo(cx - 2 * s, cy - 17 * s);
            jib.lineTo(cx - 17 * s, cy + 2 * s);
            jib.lineTo(cx - 2 * s, cy + 2 * s);
            jib.closePath();
            g2.setColor(new Color(239, 68, 68));
            g2.fill(jib);

            // Lambung kapal (cokelat kayu)
            Path2D hull = new Path2D.Double();
            hull.moveTo(cx - 22 * s, cy + 4 * s);
            hull.lineTo(cx + 22 * s, cy + 4 * s);
            hull.lineTo(cx + 15 * s, cy + 16 * s);
            hull.lineTo(cx - 15 * s, cy + 16 * s);
            hull.closePath();
            g2.setColor(new Color(146, 64, 14));
            g2.fill(hull);
            g2.setColor(new Color(69, 26, 3));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(hull);

            // Garis air biru di bawah lambung
            g2.setColor(new Color(2, 132, 199));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(cx - (int) Math.round(20 * s), cy + (int) Math.round(19 * s),
                    cx + (int) Math.round(20 * s), cy + (int) Math.round(19 * s));
        }

        private void drawBomb(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2 + 2;
            int r = Math.max(7, Math.min(w, h) / 4 - 2);

            // Sumbu kecil
            g2.setColor(new Color(217, 119, 6));
            g2.setStroke(new BasicStroke(2f));
            g2.drawArc(cx - 1, cy - r - 7, 7, 7, 45, 160);

            // Percikan api kecil di ujung sumbu
            g2.setColor(new Color(239, 68, 68));
            g2.fillOval(cx + 4, cy - r - 8, 5, 5);
            g2.setColor(new Color(250, 204, 21));
            g2.fillOval(cx + 5, cy - r - 7, 3, 3);

            // Tutup sumbu logam kecil
            g2.setColor(new Color(100, 116, 139));
            g2.fillRect(cx - 3, cy - r - 2, 6, 3);

            // Badan bom bulat lebih kecil
            g2.setColor(new Color(15, 23, 42));
            g2.fillOval(cx - r, cy - r, r * 2, r * 2);

            // Kilap halus pada badan bom
            g2.setColor(new Color(148, 163, 184, 150));
            g2.fillOval(cx - r + 3, cy - r + 3, 3, 3);
        }

        private void drawTreasureChest(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2 + 2;
            double s = Math.min(w, h) / 48.0; // Skala proporsional dengan ukuran petak

            int chestW = (int) Math.round(36 * s);
            int x = cx - chestW / 2;

            // Kilau emas di atas peti
            int sparkle1 = Math.max(5, (int) Math.round(7 * s));
            int sparkle2 = Math.max(4, (int) Math.round(6 * s));
            g2.setColor(new Color(250, 204, 21));
            g2.fillOval(cx - (int) Math.round(14 * s), cy - (int) Math.round(22 * s), sparkle1, sparkle1);
            g2.fillOval(cx + (int) Math.round(8 * s), cy - (int) Math.round(20 * s), sparkle2, sparkle2);

            // Bagian bawah peti (kayu cokelat)
            int bodyTop = cy - (int) Math.round(2 * s);
            int bodyH = (int) Math.round(15 * s);
            g2.setColor(new Color(146, 64, 14));
            g2.fillRoundRect(x, bodyTop, chestW, bodyH, 5, 5);

            // Tutup peti melengkung
            int lidTop = cy - (int) Math.round(14 * s);
            int lidH = (int) Math.round(13 * s);
            g2.setColor(new Color(180, 83, 9));
            g2.fillRoundRect(x, lidTop, chestW, lidH, 10, 10);

            // Lis & kunci emas di tengah
            int strapW = Math.max(3, (int) Math.round(4 * s));
            g2.setColor(new Color(234, 179, 8));
            g2.fillRect(x + (int) Math.round(4 * s), lidTop + 2, strapW, lidH + bodyH - 4);
            g2.fillRect(x + chestW - (int) Math.round(4 * s) - strapW, lidTop + 2, strapW, lidH + bodyH - 4);
            g2.fillRect(x, cy - (int) Math.round(2 * s), chestW, Math.max(2, (int) Math.round(3 * s)));

            // Gembok / pengait tengah
            int lockW = Math.max(6, (int) Math.round(8 * s));
            int lockH = Math.max(8, (int) Math.round(10 * s));
            g2.setColor(new Color(250, 204, 21));
            g2.fillRoundRect(cx - lockW / 2, cy - (int) Math.round(5 * s), lockW, lockH, 3, 3);
            g2.setColor(new Color(120, 53, 15));
            g2.fillOval(cx - 1, cy - (int) Math.round(2 * s), 3, 4);

            // Garis tepi peti
            g2.setColor(new Color(69, 26, 3));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, bodyTop, chestW, bodyH, 5, 5);
            g2.drawRoundRect(x, lidTop, chestW, lidH, 10, 10);
        }

        private void drawExplosion(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2;
            int rOuter = Math.min(w, h) / 2 - 4;

            // Gelombang ledakan luar (merah-oranye)
            g2.setColor(new Color(239, 68, 68, 210));
            g2.fillOval(cx - rOuter, cy - rOuter, rOuter * 2, rOuter * 2);

            // Lapisan api tengah (oranye terang)
            int rMid = (int) Math.round(rOuter * 0.72);
            g2.setColor(new Color(249, 115, 22));
            g2.fillOval(cx - rMid, cy - rMid, rMid * 2, rMid * 2);

            // Inti ledakan (kuning terang)
            int rInner = (int) Math.round(rOuter * 0.42);
            g2.setColor(new Color(250, 204, 21));
            g2.fillOval(cx - rInner, cy - rInner, rInner * 2, rInner * 2);

            // Percikan sinar ledakan
            g2.setColor(new Color(127, 29, 29));
            g2.setStroke(new BasicStroke(2f));
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4.0;
                int x1 = cx + (int) Math.round(Math.cos(angle) * (rMid - 2));
                int y1 = cy + (int) Math.round(Math.sin(angle) * (rMid - 2));
                int x2 = cx + (int) Math.round(Math.cos(angle) * (rOuter + 2));
                int y2 = cy + (int) Math.round(Math.sin(angle) * (rOuter + 2));
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        private void drawPortMarker(Graphics2D g2, int w, int h) {
            g2.setColor(new Color(37, 99, 235));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            String label = "START";
            g2.drawString(label, (w - fm.stringWidth(label)) / 2, (h + fm.getAscent()) / 2 - 2);
        }

        private void drawHintBeacon(Graphics2D g2, int w, int h) {
            int cx = w / 2;
            int cy = h / 2;
            g2.setColor(new Color(234, 88, 12));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(cx - 11, cy - 11, 22, 22);
            g2.fillOval(cx - 4, cy - 4, 8, 8);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            // [DYNAMIC] wall bergeser tiap 4 langkah, exit pindah tiap 3 pergeseran
            frame.add(new MazeApp(new GameState(DEMO, new BfsFinder()).enableDynamic(4, 3)));
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}