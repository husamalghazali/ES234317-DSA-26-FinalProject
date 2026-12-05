package maze;

import java.awt.*;
import java.awt.geom.Path2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Palet warna dan komponen UI bersama (dark glass + aksen cyan). */
final class Ui {
    private Ui() {}

    static final Color BG_TOP = new Color(8, 11, 26);
    static final Color BG_BOTTOM = new Color(22, 26, 58);
    static final Color GLASS = new Color(255, 255, 255, 14);
    static final Color GLASS_HOVER = new Color(255, 255, 255, 30);
    static final Color GLASS_LINE = new Color(255, 255, 255, 34);
    static final Color BTN_GLASS = new Color(255, 255, 255, 24);
    static final Color ACCENT = new Color(34, 211, 238);
    static final Color MUTED = new Color(148, 163, 184);
    static final Color SEA_TOP = new Color(56, 163, 232);
    static final Color SEA_BOTTOM = new Color(37, 88, 198);
    static final Color BOMB_TOP = new Color(38, 36, 58);
    static final Color BOMB_BOTTOM = new Color(16, 15, 28);
    static final Color TEXT_WIN = new Color(74, 222, 128);
    static final Color TEXT_BOOM = new Color(248, 113, 113);
    static final Color TEXT_SHIFT = new Color(167, 139, 250);

    static Color mix(Color c, Color o, double t) {
        return new Color(
                (int) Math.round(c.getRed() + (o.getRed() - c.getRed()) * t),
                (int) Math.round(c.getGreen() + (o.getGreen() - c.getGreen()) * t),
                (int) Math.round(c.getBlue() + (o.getBlue() - c.getBlue()) * t),
                c.getAlpha());
    }

    static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    static GradientPaint vgrad(double y1, Color c1, double y2, Color c2) {
        return new GradientPaint(0, (float) y1, c1, 0, (float) y2, c2);
    }

    static void paintBackground(Graphics2D g2, int w, int h) {
        g2.setPaint(new GradientPaint(0, 0, BG_TOP, 0, h, BG_BOTTOM));
        g2.fillRect(0, 0, w, h);
    }

    /** Tiga lapis ombak dekoratif di bagian bawah layar. */
    static void paintWaves(Graphics2D g2, int w, int h, double phase) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int k = 0; k < 3; k++) {
            Path2D p = new Path2D.Double();
            p.moveTo(0, h);
            for (int x = 0; x <= w; x += 4) {
                double y = h - 64 + k * 20
                        + Math.sin(x * 0.012 + phase * (1 + k * 0.3) + k * 2) * (10 + k * 3);
                p.lineTo(x, y);
            }
            p.lineTo(w, h);
            p.closePath();
            g2.setColor(new Color(56, 163, 232, 36 + k * 22));
            g2.fill(p);
        }
    }

    /** Kartu kaca (glass) dengan sudut membulat. */
    static class Card extends JPanel {
        private Color fill, line;
        private final int arc;

        Card(LayoutManager lm, Color fill, Color line, int arc) {
            super(lm);
            this.fill = fill;
            this.line = line;
            this.arc = arc;
            setOpaque(false);
        }

        void setColors(Color fill, Color line) {
            this.fill = fill;
            this.line = line;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(line);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
        }
    }

    /** Tombol pill dengan gradient halus dan efek hover / pressed. */
    static final class RoundButton extends JButton {
        private final Color base;
        private boolean hover, pressed;

        RoundButton(String text, Color base, Color fg) {
            super(text);
            this.base = base;
            setForeground(fg);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; pressed = false; repaint(); }
                @Override public void mousePressed(java.awt.event.MouseEvent e) { pressed = true; repaint(); }
                @Override public void mouseReleased(java.awt.event.MouseEvent e) { pressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = pressed ? mix(base, Color.BLACK, 0.2) : hover ? mix(base, Color.WHITE, 0.22) : base;
            g2.setPaint(new GradientPaint(0, 0, mix(c, Color.WHITE, 0.10), 0, getHeight(), c));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            if (base.getAlpha() < 255) {
                g2.setColor(new Color(255, 255, 255, 40));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
