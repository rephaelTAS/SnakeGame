package com.ossobo.snake.util;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Helpers de desenho compartilhados entre telas.
 * Responsabilidade única: elementos visuais reutilizáveis (cards, botões, pills, header).
 */
public class Draw {
    public static void card(Graphics2D g, int x, int y, int w, int h, Color panel) {
        g.setColor(panel);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
        g.setColor(new Color(255, 255, 255, 12));
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 18, 18));
    }

    public static void button(Graphics2D g, String key, int x, int y, int w, int h,
                               String label, boolean danger,
                               java.util.Map<String, Rectangle> hits) {
        if (!label.isEmpty()) {
            g.setColor(danger ? new Color(105, 39, 44) : new Color(34, 48, 58));
            g.fillRoundRect(x, y, w, h, 12, 12);
            g.setColor(danger ? new Color(255, 120, 120) : new Color(89, 224, 147));
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            center(g, label, x + w / 2, y + h / 2 + 5);
        }
        hits.put(key, new Rectangle(x, y, w, h));
    }

    public static void pill(Graphics2D g, int x, int y, int w, int h, String label,
                             boolean active) {
        g.setColor(active ? new Color(38, 96, 72) : new Color(34, 48, 58));
        g.fillRoundRect(x, y, w, h, 14, 14);
        g.setColor(active ? new Color(89, 224, 147) : new Color(139, 157, 169));
        g.setFont(new Font("SansSerif", Font.BOLD, 10));
        center(g, label, x + w / 2, y + h / 2 + 4);
    }

    public static Font font(int style, int size) {
        return new Font("SansSerif", style, size);
    }

    public static void center(Graphics2D g, String s, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(s, x - fm.stringWidth(s) / 2, y);
    }

    public static void header(Graphics2D g, String title, String subtitle, int width,
                               Color green, Color text, Color muted) {
        g.setColor(green);
        g.setFont(font(Font.BOLD, 12));
        center(g, "SNAKE · ARCADE", width / 2, 76);
        g.setColor(text);
        g.setFont(font(Font.BOLD, 36));
        center(g, title, width / 2, 122);
        g.setColor(muted);
        g.setFont(font(Font.PLAIN, 15));
        center(g, subtitle, width / 2, 151);
    }
}