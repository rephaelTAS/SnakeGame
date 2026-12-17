package com.ossobo.snake.ui.screens;

import com.ossobo.snake.core.Cell;
import com.ossobo.snake.core.GameLogic;
import com.ossobo.snake.core.Skin;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.components.BoardRenderer;
import com.ossobo.snake.ui.components.FoodRenderer;
import com.ossobo.snake.ui.components.SnakeRenderer;
import com.ossobo.snake.ui.theme.Theme;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Deque;
import java.util.Random;

/**
 * Tela de jogo: HUD (pontos, modo, recorde) + tabuleiro.
 * Responsabilidade única: desenhar o campo, cobra, comida e efeitos de fundo.
 */
public class GameScreen {
    private final Theme theme;
    private final BoardRenderer boardRenderer;
    private final FoodRenderer foodRenderer;
    private final SnakeRenderer snakeRenderer;
    private final Profile profile;
    private final Random random = new Random();

    public GameScreen(Theme theme, Profile profile, Skin skin) {
        this.theme = theme;
        this.profile = profile;
        this.boardRenderer = new BoardRenderer(theme);
        this.foodRenderer = new FoodRenderer(theme);
        this.snakeRenderer = new SnakeRenderer(theme, skin);
    }

    public void draw(Graphics2D g, GameLogic game, int width, int height, double alpha, double scoreScale) {
        int size = GameLogic.GRID_SIZE;
        int cellSize = Math.min((height - 150) / size, (width - 140) / size);
        int board = cellSize * size;
        int left = (width - board) / 2;
        int top = (height - board) / 2 + 25;

        drawHud(g, game, left, top, board, width, scoreScale);

        long now = System.currentTimeMillis();
        int ox = left, oy = top;

        // Moldura do tabuleiro
        g.setColor(new Color(25, 36, 43));
        g.fill(new RoundRectangle2D.Double(ox - 8, oy - 8, board + 16, board + 16, 22, 22));
        g.setColor(new Color(16, 25, 32));
        g.fillRoundRect(ox, oy, board, board, 14, 14);

        boardRenderer.draw(g, ox, oy, board, cellSize, size, game.maze());
        foodRenderer.drawFood(g, ox, oy, cellSize, game.food());

        // Ouro: precisa de goldUntil; GameLogic guarda isso internamente
        if (game.gold() != null) {
            foodRenderer.drawGold(g, ox, oy, cellSize, game.gold(), game.goldUntil(), now);
        }

        snakeRenderer.draw(g, ox, oy, cellSize, game.snake(), game.previousSnake(),
            alpha, GameLogic.GRID_SIZE);

        // Efeitos (partículas, pops, shake, flash) são desenhados pelo painel
    }

    private void drawHud(Graphics2D g, GameLogic game, int left, int top, int board, int width, double scoreScale) {
        g.setColor(Theme.MUTED);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("PONTOS", left, top - 32);

        g.setColor(Theme.TEXT);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        java.awt.geom.AffineTransform original = g.getTransform();
        g.translate(left, top - 8);
        g.scale(scoreScale, scoreScale);
        g.translate(-left, -(top - 8));
        g.drawString("" + game.score(), left, top - 8);
        g.setTransform(original);

        g.setColor(Theme.GREEN);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        String center = game.mode().title.toUpperCase() + " · " + game.difficulty().title.toUpperCase();
        int cx = width / 2 - g.getFontMetrics().stringWidth(center) / 2;
        g.drawString(center, cx, top - 21);

        g.setColor(Theme.GOLD);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        g.drawString("RECORDE", left + board - 75, top - 32);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        int best = Math.max(profile.best(game.mode(), game.difficulty()), (int) game.score());
        g.drawString("" + best, left + board - 75, top - 8);
    }

    public SnakeRenderer getSnakeRenderer() {
        return snakeRenderer;
    }
}
