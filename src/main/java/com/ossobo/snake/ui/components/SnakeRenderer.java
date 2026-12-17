package com.ossobo.snake.ui.components;

import com.ossobo.snake.core.Cell;
import com.ossobo.snake.core.Skin;
import com.ossobo.snake.ui.theme.Theme;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Deque;
import java.util.List;

/**
 * Renderiza a cobra com base na skin selecionada.
 * Suporta as 4 skins:
 * - CLASSIC: Google (img1) - azul arredondado
 * - SUNGLASSES: branca/creme (img2) - minimalista
 * - SUNFLOWER: retrô (img3) - pixelizado preto/oliva
 * - PRIDE: neon (img4) - vermelho neon sobre preto
 */
public class SnakeRenderer {
    private final Theme theme;
    private final Skin skin;

    public SnakeRenderer(Theme theme, Skin skin) {
        this.theme = theme;
        this.skin = skin;
    }

    public void draw(Graphics2D g, int ox, int oy, int cellSize, Deque<Cell> snake, double alpha) {
        draw(g, ox, oy, cellSize, snake, List.copyOf(snake), alpha, 22);
    }

    public void draw(Graphics2D g, int ox, int oy, int cellSize, Deque<Cell> snake,
                     List<Cell> previous, double alpha, int gridSize) {
        if (snake.isEmpty()) return;
        int index = 0;
        for (Cell cell : snake) {
            Cell old = index < previous.size() ? previous.get(index) : cell;
            double dx = cell.x() - old.x(), dy = cell.y() - old.y();
            if (dx > 1) dx -= gridSize;
            if (dx < -1) dx += gridSize;
            if (dy > 1) dy -= gridSize;
            if (dy < -1) dy += gridSize;
            double px = old.x() + dx * alpha;
            double py = old.y() + dy * alpha;
            int x = ox + (int) Math.round(px * cellSize);
            int y = oy + (int) Math.round(py * cellSize);
            boolean isHead = (index == 0);
            drawSegment(g, x, y, cellSize, isHead, index, skin);
            if (px < 0) drawSegment(g, x + gridSize * cellSize, y, cellSize, isHead, index, skin);
            if (px >= gridSize) drawSegment(g, x - gridSize * cellSize, y, cellSize, isHead, index, skin);
            if (py < 0) drawSegment(g, x, y + gridSize * cellSize, cellSize, isHead, index, skin);
            if (py >= gridSize) drawSegment(g, x, y - gridSize * cellSize, cellSize, isHead, index, skin);
            index++;
        }
    }

    private void drawSegment(Graphics2D g, int x, int y, int cellSize, boolean head, int index, Skin skin) {
        Color color = segmentColor(skin, index, head);
        g.setColor(color);
        int gap = Math.max(1, cellSize / 12);
        int size = cellSize - 2 * gap;

        g.fillRoundRect(x + gap, y + gap, size, size, cellSize / 3, cellSize / 3);

        if (head) {
            drawHeadDetails(g, x, y, cellSize, skin);
        }
    }

    private void drawHeadDetails(Graphics2D g, int x, int y, int cellSize, Skin skin) {
        int eyeSize = Math.max(2, cellSize / 7);
        int centerX = x + cellSize / 2;

        switch (skin) {
            case CLASSIC, SUNGLASSES -> {
                // Olhos expressivos (Google style)
                int eyeY = y + cellSize / 3;
                g.setColor(Color.WHITE);
                g.fillOval(centerX - eyeSize * 2, eyeY - eyeSize, eyeSize, eyeSize);
                g.fillOval(centerX + eyeSize, eyeY - eyeSize, eyeSize, eyeSize);
                g.setColor(Color.BLACK);
                g.fillOval(centerX - eyeSize * 2 + 1, eyeY - eyeSize + 1, Math.max(1, eyeSize / 2), Math.max(1, eyeSize / 2));
                g.fillOval(centerX + eyeSize + 1, eyeY - eyeSize + 1, Math.max(1, eyeSize / 2), Math.max(1, eyeSize / 2));
                if (skin == Skin.SUNGLASSES) {
                    g.setColor(new Color(20, 30, 42));
                    g.fillRoundRect(centerX - eyeSize * 2 - 2, eyeY - eyeSize, eyeSize * 2 + 3, eyeSize + 2, 4, 4);
                    g.fillRoundRect(centerX + eyeSize - 1, eyeY - eyeSize, eyeSize * 2 + 3, eyeSize + 2, 4, 4);
                    g.drawLine(centerX, eyeY - eyeSize / 2, centerX + eyeSize, eyeY - eyeSize / 2);
                }
            }
            case SUNFLOWER, PRIDE -> {
                // Pixel eyes (quadrados)
                g.setColor(skin == Skin.PRIDE ? Color.YELLOW : Color.WHITE);
                int eyeY = y + cellSize / 3;
                int eyeX1 = centerX - eyeSize * 2;
                int eyeX2 = centerX + eyeSize;
                g.fillRect(eyeX1, eyeY, eyeSize, eyeSize);
                g.fillRect(eyeX2, eyeY, eyeSize, eyeSize);
            }
        }
        // Língua bifurcada presente em todas as skins.
        g.setColor(new Color(255, 92, 112));
        int tongueY = y + cellSize * 3 / 4;
        g.drawLine(centerX, tongueY, centerX, y + cellSize - 1);
        g.drawLine(centerX, y + cellSize - 1, centerX - 2, y + cellSize - 3);
        g.drawLine(centerX, y + cellSize - 1, centerX + 2, y + cellSize - 3);
        if (skin == Skin.SUNFLOWER) {
            int fx = centerX, fy = y + cellSize / 6, petal = Math.max(2, cellSize / 7);
            g.setColor(new Color(255, 196, 64));
            for (int a = 0; a < 8; a++) {
                double angle = a * Math.PI / 4;
                g.fillOval(fx + (int) (Math.cos(angle) * petal) - petal / 2,
                    fy + (int) (Math.sin(angle) * petal) - petal / 2, petal, petal);
            }
            g.setColor(new Color(115, 76, 37));
            g.fillOval(fx - petal / 2, fy - petal / 2, petal, petal);
        }
    }

    Color segmentColor(Skin skin, int index, boolean head) {
        return switch (skin) {
            case CLASSIC -> head ? new Color(112, 239, 150) : new Color(58, 194, 112);
            case SUNGLASSES -> head ? new Color(91, 171, 247) : new Color(52, 127, 208);
            case SUNFLOWER -> head ? new Color(255, 143, 184) : new Color(220, 91, 143);
            case PRIDE -> new Color[]{new Color(240, 75, 75), new Color(255, 155, 65),
                new Color(245, 215, 76), new Color(75, 194, 115), new Color(70, 147, 235),
                new Color(172, 100, 220)}[Math.floorMod(index, 6)];
        };
    }

    public void drawPreview(Graphics2D g, int cx, int cy, Skin skin) {
        for (int i = 0; i < 4; i++) {
            Color c = segmentColor(skin, i, i == 0);
            g.setColor(c);
            g.fillRoundRect(cx - 38 + i * 20, cy - 8, 17, 17, 8, 8);
        }
        Color headColor = segmentColor(skin, 0, true);
        g.setColor(headColor);
        g.fillRoundRect(cx + 25, cy - 9, 20, 19, 8, 8);
    }
}
