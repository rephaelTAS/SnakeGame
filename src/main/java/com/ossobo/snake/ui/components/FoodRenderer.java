package com.ossobo.snake.ui.components;

import com.ossobo.snake.core.Cell;
import com.ossobo.snake.ui.theme.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/**
 * Renderiza a comida (maçã) e a fruta dourada (bônus).
 * Responsabilidade única: desenhar frutas e anel de contagem regressiva.
 */
public class FoodRenderer {
    private final Theme theme;

    public FoodRenderer(Theme theme) {
        this.theme = theme;
    }

    public void drawFood(Graphics2D g, int ox, int oy, int cellSize, Cell food) {
        if (food == null) return;
        g.setColor(theme.apple());
        int p = cellSize / 5;
        int x = ox + food.x() * cellSize + p;
        int y = oy + food.y() * cellSize + p;
        int d = cellSize - 2 * p;
        g.fill(new Ellipse2D.Double(x, y, d, d));
        // Folhinha
        g.setColor(new Color(60, 170, 60));
        g.fillOval(x + d / 2, y - 2, Math.max(4, d / 3), 3);
    }

    public void drawGold(Graphics2D g, int ox, int oy, int cellSize, Cell gold, long goldUntil, long now) {
        if (gold == null) return;
        double remaining = Math.max(0, (goldUntil - now) / 9000.0);
        int p = cellSize / 7;
        int x = ox + gold.x() * cellSize + p;
        int y = oy + gold.y() * cellSize + p;
        int d = cellSize - 2 * p;
        g.setColor(theme.goldRing());
        g.fill(new Ellipse2D.Double(x, y, d, d));
        g.setStroke(new BasicStroke(2));
        g.draw(new Ellipse2D.Double(x - 1, y - 1, d + 2, d + 2));
        // Anel de contagem regressiva
        g.setColor(new Color(255, 202, 80, 130));
        g.drawArc(x - 2, y - 2, d + 4, d + 4, 90, (int) (360 * remaining));
    }
}