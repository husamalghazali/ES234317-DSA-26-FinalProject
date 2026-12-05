package maze;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Semua gambar vektor flat: petak laut, kapal, bom, harta karun, ledakan, hint. */
final class Icons {
    private Icons() {}

    enum TileType {
        SEA, BOMB, SHIP, TREASURE, START, HINT, EXPLOSION
    }

    /** Menggambar satu petak lengkap (background + ikon) ke area (0,0,w,h). */
    static void paintTile(Graphics2D g, TileType type, int w, int h, double phase, double off) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, 16, 16));

        switch (type) {
            case BOMB -> g2.setPaint(Ui.vgrad(0, Ui.BOMB_TOP, h, Ui.BOMB_BOTTOM));
            case EXPLOSION -> g2.setPaint(Ui.vgrad(0, new Color(251, 146, 60), h, new Color(185, 28, 28)));
            default -> g2.setPaint(Ui.vgrad(0, Ui.SEA_TOP, h, Ui.SEA_BOTTOM));
        }
        g2.fillRect(0, 0, w, h);

        if (type != TileType.BOMB && type != TileType.EXPLOSION) {
            drawWaves(g2, w, h, phase, off);
        }

        // Highlight tipis di atas (kesan kaca)
        g2.setPaint(Ui.vgrad(0, new Color(255, 255, 255, 38), h * 0.45, new Color(255, 255, 255, 0)));
        g2.fillRect(0, 0, w, (int) (h * 0.45));

        switch (type) {
            case SHIP -> {
                g2.setColor(new Color(0, 0, 0, 38));
                g2.fill(new Ellipse2D.Double(w * 0.22, h * 0.80, w * 0.56, h * 0.09));
                g2.translate(0, Math.sin(phase + off) * (h / 32.0));
                drawShip(g2, w, h);
            }
            case BOMB -> drawBomb(g2, w, h, phase, off);
            case TREASURE -> drawTreasureChest(g2, w, h, phase);
            case START -> drawPortMarker(g2, w, h);
            case HINT -> drawHintBeacon(g2, w, h, phase);
            case EXPLOSION -> drawExplosion(g2, w, h);
            case SEA -> { }
        }
        g2.dispose();
    }

    private static void drawWaves(Graphics2D g2, int w, int h, double phase, double off) {
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = 0; k < 2; k++) {
            Path2D wave = new Path2D.Double();
            double baseY = h * (0.66 + 0.18 * k);
            for (int x = 0; x <= w; x += 3) {
                double y = baseY + Math.sin(x * 0.16 + phase * (k == 0 ? 1 : -0.8) + off + k) * 2.4;
                if (x == 0) wave.moveTo(x, y); else wave.lineTo(x, y);
            }
            g2.setColor(new Color(255, 255, 255, k == 0 ? 70 : 38));
            g2.draw(wave);
        }
    }

    /** Bintang 4 sudut (kilau). */
    static void drawSpark(Graphics2D g2, double cx, double cy, double size, Color color) {
        Path2D star = new Path2D.Double();
        star.moveTo(cx, cy - size);
        star.quadTo(cx, cy, cx + size, cy);
        star.quadTo(cx, cy, cx, cy + size);
        star.quadTo(cx, cy, cx - size, cy);
        star.quadTo(cx, cy, cx, cy - size);
        g2.setColor(color);
        g2.fill(star);
    }

    /** Kapal layar flat: layar putih, jib koral, lambung navy dengan garis aksen. */
    static void drawShip(Graphics2D g2, int w, int h) {
        double s = Math.min(w, h) / 64.0;
        double cx = w / 2.0;
        double cy = h / 2.0 + 1 * s;

        g2.setColor(new Color(226, 232, 240));
        g2.fill(new RoundRectangle2D.Double(cx - 1.2 * s, cy - 24 * s, 2.4 * s, 32 * s, 2 * s, 2 * s));

        Path2D sail = new Path2D.Double();
        sail.moveTo(cx + 2.5 * s, cy - 22 * s);
        sail.quadTo(cx + 20 * s, cy - 6 * s, cx + 22 * s, cy + 6 * s);
        sail.lineTo(cx + 2.5 * s, cy + 6 * s);
        sail.closePath();
        g2.setPaint(Ui.vgrad(cy - 22 * s, Color.WHITE, cy + 6 * s, new Color(203, 213, 225)));
        g2.fill(sail);

        Path2D jib = new Path2D.Double();
        jib.moveTo(cx - 2.5 * s, cy - 16 * s);
        jib.quadTo(cx - 11 * s, cy - 3 * s, cx - 18 * s, cy + 6 * s);
        jib.lineTo(cx - 2.5 * s, cy + 6 * s);
        jib.closePath();
        g2.setPaint(Ui.vgrad(cy - 16 * s, new Color(251, 113, 133), cy + 6 * s, new Color(225, 29, 72)));
        g2.fill(jib);

        Path2D flag = new Path2D.Double();
        flag.moveTo(cx + 1 * s, cy - 24 * s);
        flag.lineTo(cx + 9 * s, cy - 21 * s);
        flag.lineTo(cx + 1 * s, cy - 18 * s);
        flag.closePath();
        g2.setColor(new Color(251, 191, 36));
        g2.fill(flag);

        Path2D hull = new Path2D.Double();
        hull.moveTo(cx - 25 * s, cy + 9 * s);
        hull.lineTo(cx + 25 * s, cy + 9 * s);
        hull.quadTo(cx + 21 * s, cy + 21 * s, cx + 12 * s, cy + 21 * s);
        hull.lineTo(cx - 12 * s, cy + 21 * s);
        hull.quadTo(cx - 21 * s, cy + 21 * s, cx - 25 * s, cy + 9 * s);
        hull.closePath();
        g2.setPaint(Ui.vgrad(cy + 9 * s, new Color(51, 65, 120), cy + 21 * s, new Color(15, 23, 60)));
        g2.fill(hull);

        g2.setColor(Ui.ACCENT);
        g2.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(cx - 21 * s, cy + 13 * s, cx + 21 * s, cy + 13 * s));
    }

    /** Bom flat modern: bola gelap dengan rim merah neon, sumbu, dan percikan berkilau. */
    private static void drawBomb(Graphics2D g2, int w, int h, double phase, double off) {
        double cx = w / 2.0;
        double cy = h / 2.0 + 4;
        double r = Math.min(w, h) * 0.26;

        float glowR = (float) (r * 2.0);
        int ga = 55 + (int) (25 * Math.sin(phase * 2 + off));
        g2.setPaint(new RadialGradientPaint((float) cx, (float) cy, glowR, new float[]{0f, 1f},
                new Color[]{new Color(239, 68, 68, ga), new Color(239, 68, 68, 0)}));
        g2.fill(new Ellipse2D.Double(cx - glowR, cy - glowR, glowR * 2, glowR * 2));

        g2.setPaint(new RadialGradientPaint((float) (cx - r * 0.35), (float) (cy - r * 0.4), (float) (r * 1.7),
                new float[]{0f, 1f}, new Color[]{new Color(100, 108, 140), new Color(12, 14, 28)}));
        g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

        g2.setColor(new Color(248, 113, 113, 150));
        g2.setStroke(new BasicStroke(1.6f));
        g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

        g2.setColor(new Color(255, 255, 255, 95));
        g2.fill(new Ellipse2D.Double(cx - r * 0.62, cy - r * 0.68, r * 0.5, r * 0.28));

        g2.setColor(new Color(100, 116, 139));
        g2.fill(new RoundRectangle2D.Double(cx - r * 0.3, cy - r - 2, r * 0.6, 7, 4, 4));

        Path2D fuse = new Path2D.Double();
        fuse.moveTo(cx, cy - r - 2);
        fuse.quadTo(cx + r * 0.4, cy - r - r * 0.75, cx + r * 0.8, cy - r - r * 0.45);
        g2.setColor(new Color(251, 191, 36));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(fuse);

        double sp = 4.5 + 2.0 * Math.sin(phase * 3 + off);
        drawSpark(g2, cx + r * 0.8, cy - r - r * 0.45, sp, new Color(254, 240, 138));
    }

    /** Peti harta flat: tutup kubah emas, badan kayu, gembok, kilau berkelap-kelip. */
    private static void drawTreasureChest(Graphics2D g2, int w, int h, double phase) {
        double s = Math.min(w, h) / 64.0;
        double cx = w / 2.0;
        double cy = h / 2.0 + 3 * s;
        double cw = 38 * s;
        double x = cx - cw / 2;

        float radius = (float) (Math.min(w, h) * (0.5 + 0.05 * Math.sin(phase * 1.5)));
        g2.setPaint(new RadialGradientPaint((float) cx, (float) cy, radius, new float[]{0f, 1f},
                new Color[]{new Color(250, 204, 21, 120), new Color(250, 204, 21, 0)}));
        g2.fill(new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2));

        g2.setPaint(Ui.vgrad(cy, new Color(180, 83, 9), cy + 16 * s, new Color(120, 53, 15)));
        g2.fill(new RoundRectangle2D.Double(x, cy, cw, 16 * s, 6 * s, 6 * s));

        Path2D lid = new Path2D.Double();
        lid.moveTo(x, cy + 1 * s);
        lid.lineTo(x, cy - 7 * s);
        lid.curveTo(x, cy - 19 * s, x + cw, cy - 19 * s, x + cw, cy - 7 * s);
        lid.lineTo(x + cw, cy + 1 * s);
        lid.closePath();
        g2.setPaint(Ui.vgrad(cy - 16 * s, new Color(251, 191, 36), cy, new Color(202, 110, 8)));
        g2.fill(lid);

        g2.setColor(new Color(253, 224, 71));
        g2.fill(new RoundRectangle2D.Double(x - 1 * s, cy - 2 * s, cw + 2 * s, 5 * s, 2 * s, 2 * s));
        g2.setColor(new Color(253, 224, 71, 210));
        g2.fill(new RoundRectangle2D.Double(x + 5 * s, cy + 3 * s, 3.5 * s, 13 * s, 2 * s, 2 * s));
        g2.fill(new RoundRectangle2D.Double(x + cw - 8.5 * s, cy + 3 * s, 3.5 * s, 13 * s, 2 * s, 2 * s));

        g2.setColor(new Color(254, 240, 138));
        g2.fill(new RoundRectangle2D.Double(cx - 4.5 * s, cy - 4 * s, 9 * s, 10 * s, 3 * s, 3 * s));
        g2.setColor(new Color(120, 53, 15));
        g2.fill(new Ellipse2D.Double(cx - 1.4 * s, cy - 0.8 * s, 2.8 * s, 2.8 * s));
        g2.fill(new RoundRectangle2D.Double(cx - 0.6 * s, cy + 1 * s, 1.2 * s, 3.2 * s, 1 * s, 1 * s));

        double k1 = (4 + 2 * Math.sin(phase * 2)) * s;
        double k2 = (3 + 1.8 * Math.sin(phase * 2 + 2)) * s;
        drawSpark(g2, cx - 16 * s, cy - 18 * s, k1, new Color(255, 251, 235));
        drawSpark(g2, cx + 17 * s, cy - 14 * s, k2, new Color(255, 251, 235));
    }

    /** Ledakan: bintang bergerigi + gradient api. */
    private static void drawExplosion(Graphics2D g2, int w, int h) {
        double cx = w / 2.0;
        double cy = h / 2.0;
        double R = Math.min(w, h) / 2.0 - 3;

        g2.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) R, new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(254, 240, 138), new Color(251, 146, 60), new Color(239, 68, 68, 0)}));
        g2.fill(new Ellipse2D.Double(cx - R, cy - R, R * 2, R * 2));

        Path2D star = new Path2D.Double();
        int pts = 10;
        for (int i = 0; i < pts * 2; i++) {
            double a = Math.PI * i / pts - Math.PI / 2;
            double rr = (i % 2 == 0) ? R * 0.95 : R * 0.5;
            double px = cx + Math.cos(a) * rr;
            double py = cy + Math.sin(a) * rr;
            if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
        }
        star.closePath();
        g2.setColor(new Color(253, 224, 71));
        g2.fill(star);
        g2.setColor(new Color(255, 255, 255, 220));
        g2.fill(new Ellipse2D.Double(cx - R * 0.28, cy - R * 0.28, R * 0.56, R * 0.56));
    }

    private static void drawPortMarker(Graphics2D g2, int w, int h) {
        g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(8, Math.min(11, w / 5))));
        FontMetrics fm = g2.getFontMetrics();
        String label = "START";
        int tw = fm.stringWidth(label);
        int px = (w - tw) / 2 - 9;
        int py = h / 2 - 11;
        g2.setColor(new Color(255, 255, 255, 55));
        g2.fillRoundRect(px, py, tw + 18, 22, 22, 22);
        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRoundRect(px, py, tw + 18, 22, 22, 22);
        g2.setColor(Color.WHITE);
        g2.drawString(label, (w - tw) / 2, py + 15);
    }

    /** Hint: titik kuning dengan ripple yang melebar dan memudar. */
    private static void drawHintBeacon(Graphics2D g2, int w, int h, double phase) {
        double cx = w / 2.0;
        double cy = h / 2.0;
        double u = Math.min(w, h) / 64.0;
        for (int k = 0; k < 2; k++) {
            double t = ((phase / 3) + k * 0.5) % 1.0;
            double r = (7 + 17 * t) * u;
            g2.setColor(new Color(253, 224, 71, (int) (200 * (1 - t))));
            g2.setStroke(new BasicStroke(2.4f));
            g2.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        }
        g2.setColor(new Color(253, 224, 71));
        g2.fill(new Ellipse2D.Double(cx - 6 * u, cy - 6 * u, 12 * u, 12 * u));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(cx - 2.5 * u, cy - 2.5 * u, 5 * u, 5 * u));
    }
}
