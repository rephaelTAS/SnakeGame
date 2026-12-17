package com.ossobo.snake.ui.screens;

import com.ossobo.snake.core.Difficulty;
import com.ossobo.snake.core.Mode;
import com.ossobo.snake.storage.Profile;
import com.ossobo.snake.ui.theme.Theme;
import com.ossobo.snake.util.Draw;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Map;

/**
 * Tela de seleção de dificuldade.
 */
public class DifficultyScreen {
    private final Profile profile;

    public DifficultyScreen(Profile profile) {
        this.profile = profile;
    }

    public void draw(Graphics2D g, Map<String, Rectangle> hits, int width, int height, Mode mode, int focused) {
        Draw.header(g, "ESCOLHE A DIFICULDADE", mode.title + " · melhor placar por nível", width,
            Theme.GREEN, Theme.TEXT, Theme.MUTED);
        for (int i = 0; i < 4; i++) {
            int x = 120 + i * 180;
            Difficulty d = Difficulty.values()[i];
            Draw.card(g, x, 320, 160, 170, Theme.PANEL);
            if (i == focused) {
                g.setColor(Theme.GREEN);
                g.drawRoundRect(x, 320, 160, 170, 18, 18);
            }
            g.setColor(Theme.GREEN);
            g.setFont(Draw.font(Font.BOLD, 18));
            Draw.center(g, d.title, x + 80, 365);
            g.setColor(Theme.MUTED);
            g.setFont(Draw.font(Font.PLAIN, 14));
            Draw.center(g, "Recorde", x + 80, 410);
            g.setColor(Theme.GOLD);
            g.setFont(Draw.font(Font.BOLD, 26));
            Draw.center(g, "" + profile.best(mode, d), x + 80, 450);
            Draw.button(g, "diff:" + i, x, 320, 160, 170, "", false, hits);
        }
        Draw.button(g, "back", width / 2 - 95, 550, 190, 48, "Voltar", false, hits);
    }
}
