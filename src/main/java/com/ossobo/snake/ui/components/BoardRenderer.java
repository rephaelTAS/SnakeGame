package com.ossobo.snake.ui.components;

import com.ossobo.snake.core.Cell;
import com.ossobo.snake.ui.theme.Theme;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Set;

/**
 * Renderiza o tabuleiro: fundo xadrez, moldura e labirinto.
 * Responsabilidade única: desenhar a base do campo de jogo.
 */
public class BoardRenderer {
    private final Theme theme;

    public BoardRenderer(Theme theme) {
        this.theme = theme;
    }

    public void draw(Graphics2D g, int ox, int oy, int board, int cellSize, int size, Set<Cell> maze) {
        // Fundo xadrez (Google style)
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                g.setColor(((x + y) % 2 == 0) ? theme.grid1() : theme.grid2());
                g.fillRect(ox + x * cellSize, oy + y * cellSize, cellSize, cellSize);
            }
        }
        // Labirinto
        for (Cell c : maze) {
            g.setColor(new Color(102, 127, 140));
            g.fillRoundRect(ox + c.x() * cellSize + 2, oy + c.y() * cellSize + 2,
                cellSize - 4, cellSize - 4, 5, 5);
        }
    }
}