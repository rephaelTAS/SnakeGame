package com.ossobo.snake.fx;

import java.awt.Color;

/**
 * Pop de pontuação (+1, +5).
 * Sobe e desaparece em ~0.8s.
 */
public class ScorePop {
    final String text;
    final double x, y;
    final long born;
    final Color color;

    public ScorePop(String text, double x, double y, long born, Color color) {
        this.text = text;
        this.x = x;
        this.y = y;
        this.born = born;
        this.color = color;
    }

    public boolean isAlive(long currentTime) {
        return (currentTime - born) < 800;
    }

    public void draw(java.awt.Graphics2D g, int ox, int oy, int cellSize, long currentTime) {
        if (!isAlive(currentTime)) return;
        float t = (float) ((currentTime - born) / 800.0);
        float alpha = 1.0f - t;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(255 * alpha)));
        g.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 18));
        g.drawString(text, (int) (ox + x * cellSize), (int) (oy + y * cellSize - t * 32));
    }
}
