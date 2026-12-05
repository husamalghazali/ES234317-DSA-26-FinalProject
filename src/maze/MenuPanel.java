package maze;

import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Menu awal: Home (Play / How to Play / Exit), pilih level, dan bantuan. */
final class MenuPanel extends JPanel {
    private final Consumer<Level> onStart;
    private final Runnable onExit;
    private final CardLayout pages = new CardLayout();
    private final JPanel stack = new JPanel(pages);
    private final Timer timer;
    private double phase = 0;

    MenuPanel(Consumer<Level> onStart, Runnable onExit, boolean openLevels) {
        super(new BorderLayout());
        this.onStart = onStart;
        this.onExit = onExit;
        setOpaque(true);
        setPreferredSize(new Dimension(560, 680));

        stack.setOpaque(false);
        stack.add(homePage(), "home");
        stack.add(levelsPage(), "levels");
        stack.add(helpPage(), "help");
        add(stack, BorderLayout.CENTER);
        pages.show(stack, openLevels ? "levels" : "home");

        timer = new Timer(40, e -> {
            phase += 0.08;
            repaint();
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Ui.paintBackground(g2, getWidth(), getHeight());
        Ui.paintWaves(g2, getWidth(), getHeight(), phase);
        g2.dispose();
    }

    // ===== Halaman =====

    private JComponent homePage() {
        JPanel col = column();
        col.add(new Hero());
        col.add(Box.createVerticalStrut(4));
        col.add(label("MAZE ESCAPE", Font.BOLD, 44, Color.WHITE));
        col.add(Box.createVerticalStrut(8));
        col.add(label("Sail the shifting sea. Find the treasure. Dodge the bombs.",
                Font.PLAIN, 13, Ui.MUTED));
        col.add(Box.createVerticalStrut(36));
        col.add(button("PLAY", new Color(14, 165, 233), Color.WHITE, 270, 56, 16,
                () -> pages.show(stack, "levels")));
        col.add(Box.createVerticalStrut(12));
        col.add(button("How to Play", Ui.BTN_GLASS, Color.WHITE, 270, 46, 13,
                () -> pages.show(stack, "help")));
        col.add(Box.createVerticalStrut(10));
        col.add(button("Exit", Ui.BTN_GLASS, Color.WHITE, 270, 46, 13, onExit));
        col.add(Box.createVerticalStrut(34));
        col.add(label("ES234317 \u00b7 Group #5 \u00b7 Algorithm and Data Structures",
                Font.PLAIN, 11, new Color(100, 116, 139)));
        return centered(col);
    }

    private JComponent levelsPage() {
        JPanel col = column();
        col.add(label("SELECT DIFFICULTY", Font.BOLD, 26, Color.WHITE));
        col.add(Box.createVerticalStrut(6));
        col.add(label("Harder seas shift faster and hide more bombs.", Font.PLAIN, 13, Ui.MUTED));
        col.add(Box.createVerticalStrut(24));
        for (Level lv : Level.values()) {
            col.add(levelCard(lv));
            col.add(Box.createVerticalStrut(14));
        }
        col.add(Box.createVerticalStrut(6));
        col.add(button("\u2190 Back", Ui.BTN_GLASS, Color.WHITE, 130, 42, 13,
                () -> pages.show(stack, "home")));
        return centered(col);
    }

    private JComponent helpPage() {
        JPanel col = column();
        col.add(label("HOW TO PLAY", Font.BOLD, 26, Color.WHITE));
        col.add(Box.createVerticalStrut(20));

        Ui.Card card = new Ui.Card(new GridLayout(5, 1, 0, 12), Ui.GLASS, Ui.GLASS_LINE, 24);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(440, 380));
        card.setMaximumSize(new Dimension(440, 380));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(helpRow(Icons.TileType.SHIP, "Your ship",
                "Move with Arrow keys or WASD."));
        card.add(helpRow(Icons.TileType.TREASURE, "The treasure",
                "Reach it to win. It can drift when the sea shifts."));
        card.add(helpRow(Icons.TileType.BOMB, "Bombs",
                "Touch one and you are sent back to the start."));
        card.add(helpRow(Icons.TileType.HINT, "Hint (H)",
                "Shows the next step of the shortest safe route."));
        card.add(helpRow(Icons.TileType.EXPLOSION, "Shifting sea",
                "Every few moves bombs move, but a route always exists."));
        col.add(card);

        col.add(Box.createVerticalStrut(22));
        col.add(button("\u2190 Back", Ui.BTN_GLASS, Color.WHITE, 130, 42, 13,
                () -> pages.show(stack, "home")));
        return centered(col);
    }

    // ===== Komponen =====

    private JComponent levelCard(Level lv) {
        Color accent = lv.accent;
        Ui.Card card = new Ui.Card(new BorderLayout(16, 0), Ui.GLASS, Ui.GLASS_LINE, 22);
        card.setBorder(new EmptyBorder(12, 14, 12, 18));
        Dimension size = new Dimension(450, 102);
        card.setPreferredSize(size);
        card.setMaximumSize(size);
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setOpaque(false);
        iconBox.add(new IconTile(lv.icon, 72));

        JLabel text = new JLabel("<html><font color='" + Ui.hex(accent) + "' size='5'><b>" + lv.label
                + "</b></font><br><font color='#cbd5e1' size='2'>" + lv.blurb
                + "</font><br><font color='#64748b' size='1'>" + lv.stats() + "</font></html>");

        String dots = "\u25CF".repeat(lv.stars);
        String off = "\u25CF".repeat(3 - lv.stars);
        JLabel level = new JLabel("<html><div align='right'><font color='" + Ui.hex(accent) + "' size='4'>"
                + dots + "</font><font color='#475569' size='4'>" + off + "</font></div></html>");

        card.add(iconBox, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        card.add(level, BorderLayout.EAST);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                card.setColors(Ui.GLASS_HOVER, accent);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                card.setColors(Ui.GLASS, Ui.GLASS_LINE);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                if (card.contains(e.getPoint())) {
                    onStart.accept(lv);
                }
            }
        });
        return card;
    }

    private JComponent helpRow(Icons.TileType type, String title, String body) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setOpaque(false);
        JPanel iconBox = new JPanel(new GridBagLayout());
        iconBox.setOpaque(false);
        iconBox.add(new IconTile(type, 52));
        JLabel text = new JLabel("<html><font color='#ffffff' size='4'><b>" + title + "</b></font><br>"
                + "<font color='#94a3b8' size='2'>" + body + "</font></html>");
        row.add(iconBox, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static JPanel centered(JComponent content) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(content);
        return p;
    }

    private static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private static Ui.RoundButton button(String text, Color bg, Color fg, int w, int h, int fontSize,
                                         Runnable action) {
        Ui.RoundButton b = new Ui.RoundButton(text, bg, fg);
        b.setFont(b.getFont().deriveFont((float) fontSize));
        Dimension d = new Dimension(w, h);
        b.setPreferredSize(d);
        b.setMaximumSize(d);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.addActionListener(e -> action.run());
        return b;
    }

    /** Ikon petak kecil (dipakai di kartu level dan halaman bantuan). */
    private final class IconTile extends JComponent {
        private final Icons.TileType type;

        IconTile(Icons.TileType type, int size) {
            this.type = type;
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Icons.paintTile(g2, type, getWidth(), getHeight(), phase, type.ordinal() * 1.3);
            g2.dispose();
        }
    }

    /** Kapal besar yang naik-turun di atas judul. */
    private final class Hero extends JComponent {
        Hero() {
            Dimension d = new Dimension(160, 140);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            float r = Math.min(w, h) * 0.48f;
            g2.setPaint(new RadialGradientPaint(w / 2f, h / 2f, r, new float[]{0f, 1f},
                    new Color[]{new Color(34, 211, 238, 70), new Color(34, 211, 238, 0)}));
            g2.fillOval((int) (w / 2f - r), (int) (h / 2f - r), (int) (r * 2), (int) (r * 2));

            g2.setColor(new Color(255, 255, 255, 40));
            g2.fillOval(w / 2 - 50, h - 24, 100, 10);

            g2.translate(0, Math.sin(phase) * 5);
            Icons.drawShip(g2, w, h - 10);
            g2.dispose();
        }
    }
}
